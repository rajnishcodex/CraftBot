package com.craftbot.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Bitmap
import android.graphics.Path
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.util.Base64
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.craftbot.app.data.LogStore
import com.craftbot.app.safety.SafetyGuard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.ByteArrayOutputStream
import kotlin.coroutines.resume

data class ScreenSnapshot(
    val packageName: String,
    val nodeSignature: String,
    val visibleLabels: List<String>,
    val screenshotBase64: String? = null
)

class CraftBotService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        _instance.value = this
        LogStore.info("CraftBotService connected (target: ${SafetyGuard.ALLOWED_PACKAGE})")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Passive listener; actions are driven explicitly by StepRunner.
    }

    override fun onInterrupt() {
        LogStore.warn("CraftBotService interrupted")
    }

    override fun onDestroy() {
        if (_instance.value === this) {
            _instance.value = null
        }
        LogStore.info("CraftBotService disconnected")
        super.onDestroy()
    }

    fun isTargetAppActive(): Boolean {
        val pkg = rootInActiveWindow?.packageName?.toString()
        return SafetyGuard.isAllowedPackage(pkg)
    }

    suspend fun captureSnapshot(includeScreenshot: Boolean): ScreenSnapshot? {
        val root = rootInActiveWindow ?: return null
        val pkg = root.packageName?.toString().orEmpty()
        if (!SafetyGuard.isAllowedPackage(pkg)) {
            return null
        }

        val labels = mutableListOf<String>()
        val sigBuilder = StringBuilder()
        traverseNodes(root, labels, sigBuilder, depth = 0)

        val screenshot = if (includeScreenshot && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            takeScreenshotBase64()
        } else {
            null
        }

        return ScreenSnapshot(
            packageName = pkg,
            nodeSignature = sigBuilder.toString().hashCode().toString(),
            visibleLabels = labels.distinct().take(40),
            screenshotBase64 = screenshot
        )
    }

    private fun traverseNodes(
        node: AccessibilityNodeInfo,
        labels: MutableList<String>,
        sig: StringBuilder,
        depth: Int
    ) {
        if (depth > 14) return
        val hintOrText = node.text?.toString() ?: node.contentDescription?.toString()
        // Never read password or OTP fields
        if (SafetyGuard.isSensitiveField(node.isPassword, node.inputType, hintOrText)) {
            sig.append("[REDACTED];")
            return
        }

        val rect = Rect()
        node.getBoundsInScreen(rect)
        sig.append(node.className).append('@').append(rect.toShortString()).append(';')

        if (!hintOrText.isNullOrBlank()) {
            labels += hintOrText.trim()
            sig.append(hintOrText.take(24)).append(';')
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            traverseNodes(child, labels, sig, depth + 1)
        }
    }

    suspend fun tap(x: Float, y: Float): Boolean {
        if (!isTargetAppActive()) return false
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0L, 60L)
        return dispatchGestureSuspend(GestureDescription.Builder().addStroke(stroke).build())
    }

    suspend fun longPress(x: Float, y: Float, durationMs: Long = 700L): Boolean {
        if (!isTargetAppActive()) return false
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0L, durationMs.coerceAtLeast(500L))
        return dispatchGestureSuspend(GestureDescription.Builder().addStroke(stroke).build())
    }

    suspend fun drag(x1: Float, y1: Float, x2: Float, y2: Float, durationMs: Long = 450L): Boolean {
        if (!isTargetAppActive()) return false
        val path = Path().apply {
            moveTo(x1, y1)
            lineTo(x2, y2)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0L, durationMs.coerceIn(150L, 2000L))
        return dispatchGestureSuspend(GestureDescription.Builder().addStroke(stroke).build())
    }

    fun typeText(text: String): Boolean {
        if (!isTargetAppActive()) return false
        val root = rootInActiveWindow ?: return false
        val focused = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: return false
        val label = focused.hintText?.toString() ?: focused.text?.toString()
        if (SafetyGuard.isSensitiveField(focused.isPassword, focused.inputType, label)) {
            LogStore.warn("Blocked typing into sensitive/password field")
            return false
        }
        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        return focused.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
    }

    fun performBack(): Boolean = isTargetAppActive() && performGlobalAction(GLOBAL_ACTION_BACK)

    fun performHome(): Boolean = performGlobalAction(GLOBAL_ACTION_HOME)

    private suspend fun dispatchGestureSuspend(gesture: GestureDescription): Boolean =
        suspendCancellableCoroutine { cont ->
            val dispatched = dispatchGesture(
                gesture,
                object : GestureResultCallback() {
                    override fun onCompleted(gestureDescription: GestureDescription?) {
                        if (cont.isActive) cont.resume(true)
                    }

                    override fun onCancelled(gestureDescription: GestureDescription?) {
                        if (cont.isActive) cont.resume(false)
                    }
                },
                null
            )
            if (!dispatched && cont.isActive) {
                cont.resume(false)
            }
        }

    private suspend fun takeScreenshotBase64(): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return suspendCancellableCoroutine { cont ->
            takeScreenshot(
                Display.DEFAULT_DISPLAY,
                mainExecutor,
                object : TakeScreenshotCallback {
                    override fun onSuccess(screenshot: ScreenshotResult) {
                        val hwBuffer = screenshot.hardwareBuffer
                        val colorSpace = screenshot.colorSpace
                        val bitmap = Bitmap.wrapHardwareBuffer(hwBuffer, colorSpace)
                        val softBitmap = bitmap?.copy(Bitmap.Config.ARGB_8888, false)
                        hwBuffer.close()
                        bitmap?.recycle()
                        if (softBitmap == null) {
                            if (cont.isActive) cont.resume(null)
                            return
                        }
                        val out = ByteArrayOutputStream()
                        softBitmap.compress(Bitmap.CompressFormat.JPEG, 70, out)
                        softBitmap.recycle()
                        val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                        if (cont.isActive) cont.resume(b64)
                    }

                    override fun onFailure(errorCode: Int) {
                        LogStore.warn("takeScreenshot failed (code=$errorCode); falling back to node tree")
                        if (cont.isActive) cont.resume(null)
                    }
                }
            )
        }
    }

    companion object {
        private val _instance = MutableStateFlow<CraftBotService?>(null)
        val instance: StateFlow<CraftBotService?> = _instance.asStateFlow()
    }
}
