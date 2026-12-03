package com.craftbot.app.safety

import android.text.InputType

object SafetyGuard {
    const val ALLOWED_PACKAGE = "com.dts.freefiremax"

    private val sensitiveKeywords = listOf(
        "password", "passcode", "otp", "verification code", "pin code"
    )

    private val approvalTriggers = listOf(
        "publish" to "Publishing a map requires human confirmation.",
        "diamond" to "Action may spend diamonds.",
        "purchase" to "Purchase or confirm dialog detected.",
        "confirm" to "Confirmation dialog detected.",
        "buy" to "Purchase action detected.",
        "cover" to "Cover image/text submission requires human review."
    )

    fun isAllowedPackage(packageName: String?): Boolean {
        return packageName == ALLOWED_PACKAGE
    }

    fun isSensitiveField(isPassword: Boolean, inputType: Int, labelOrHint: String?): Boolean {
        if (isPassword) return true
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        val cls = inputType and InputType.TYPE_MASK_CLASS
        if (cls == InputType.TYPE_CLASS_TEXT && (
                variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            )
        ) {
            return true
        }
        if (cls == InputType.TYPE_CLASS_NUMBER && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD) {
            return true
        }
        val lower = labelOrHint?.lowercase().orEmpty()
        return sensitiveKeywords.any { lower.contains(it) }
    }

    fun detectApprovalReason(textOrAction: String): String? {
        val lower = textOrAction.lowercase()
        return approvalTriggers.firstOrNull { (keyword, _) -> lower.contains(keyword) }?.second
    }
}
