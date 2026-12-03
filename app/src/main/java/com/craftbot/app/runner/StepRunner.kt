package com.craftbot.app.runner

import com.craftbot.app.accessibility.CraftBotService
import com.craftbot.app.accessibility.ScreenSnapshot
import com.craftbot.app.ai.AntigravityClient
import com.craftbot.app.calibration.CoordinateMapper
import com.craftbot.app.data.BotPreferences
import com.craftbot.app.data.LogStore
import com.craftbot.app.safety.SafetyGuard
import com.craftbot.app.spec.AutomationStep
import com.craftbot.app.spec.BotAction
import com.craftbot.app.spec.MapSpec
import com.craftbot.app.spec.SpecStepBuilder
import com.craftbot.app.spec.UiAnchors
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class RunnerStatus {
    IDLE, RUNNING, PAUSED, WAITING_APPROVAL, DONE, ERROR
}

data class PendingApproval(
    val reason: String,
    val actionDescription: String
)

data class RunnerState(
    val status: RunnerStatus = RunnerStatus.IDLE,
    val currentStepIndex: Int = 0,
    val totalSteps: Int = 0,
    val statusMessage: String = "Ready",
    val pendingApproval: PendingApproval? = null
)

object StepRunner {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var runJob: Job? = null
    private var approvalDeferred: CompletableDeferred<Boolean>? = null

    private val _state = MutableStateFlow(RunnerState())
    val state: StateFlow<RunnerState> = _state.asStateFlow()

    @Volatile
    private var paused = false

    fun start(
        spec: MapSpec,
        preferences: BotPreferences,
        anchors: UiAnchors = UiAnchors()
    ) {
        stop()
        paused = false
        val service = CraftBotService.instance.value
        if (service == null) {
            _state.value = RunnerState(
                status = RunnerStatus.ERROR,
                statusMessage = "AccessibilityService is not enabled"
            )
            LogStore.error("Cannot start: CraftBotService is not enabled")
            return
        }

        val mapper = CoordinateMapper(preferences.getCalibration())
        val aiMode = preferences.isAiModeEnabled()
        val bridgeUrl = preferences.getBridgeUrl()
        val bridgeToken = preferences.getBridgeToken()
        val speed = preferences.getSpeedMultiplier()

        if (aiMode) {
            runJob = scope.launch { runAiLoop(service, spec, bridgeUrl, bridgeToken, speed) }
        } else {
            val steps = SpecStepBuilder.buildSteps(spec, mapper, anchors)
            runJob = scope.launch { runSpecSteps(service, steps, anchors, speed) }
        }
    }

    fun pause() {
        if (_state.value.status == RunnerStatus.RUNNING) {
            paused = true
            _state.value = _state.value.copy(
                status = RunnerStatus.PAUSED,
                statusMessage = "Paused by user"
            )
            LogStore.info("Runner paused")
        }
    }

    fun resume() {
        if (_state.value.status == RunnerStatus.PAUSED) {
            paused = false
            _state.value = _state.value.copy(
                status = RunnerStatus.RUNNING,
                statusMessage = "Resumed"
            )
            LogStore.info("Runner resumed")
        }
    }

    fun resolveApproval(approved: Boolean) {
        approvalDeferred?.complete(approved)
        approvalDeferred = null
    }

    fun stop() {
        paused = false
        approvalDeferred?.complete(false)
        approvalDeferred = null
        runJob?.cancel()
        runJob = null
        _state.value = RunnerState(status = RunnerStatus.IDLE, statusMessage = "Stopped")
        LogStore.info("Runner stopped")
    }

    private suspend fun waitIfPaused() {
        while (paused) {
            delay(200)
        }
    }

    private suspend fun randomStepDelay(speedMultiplier: Float) {
        val base = Random.nextLong(300L, 701L)
        val scaled = (base / speedMultiplier).toLong().coerceAtLeast(150L)
        delay(scaled)
    }

    private suspend fun runSpecSteps(
        service: CraftBotService,
        steps: List<AutomationStep>,
        anchors: UiAnchors,
        speed: Float
    ) {
        _state.value = RunnerState(
            status = RunnerStatus.RUNNING,
            currentStepIndex = 0,
            totalSteps = steps.size,
            statusMessage = "Starting ${steps.size} steps..."
        )
        LogStore.info("Starting spec runner (${steps.size} steps)")

        for ((idx, step) in steps.withIndex()) {
            if (!scope.isActive) return
            waitIfPaused()

            if (!service.isTargetAppActive()) {
                _state.value = _state.value.copy(
                    status = RunnerStatus.ERROR,
                    statusMessage = "Free Fire MAX (${SafetyGuard.ALLOWED_PACKAGE}) is not in foreground"
                )
                LogStore.error("Aborted: target app not in foreground")
                return
            }

            _state.value = _state.value.copy(
                status = RunnerStatus.RUNNING,
                currentStepIndex = idx + 1,
                statusMessage = step.description
            )
            LogStore.info("[${idx + 1}/${steps.size}] ${step.description}")

            val before = service.captureSnapshot(includeScreenshot = false)
            if (before != null) {
                val labelTrigger = before.visibleLabels.firstNotNullOfOrNull {
                    SafetyGuard.detectApprovalReason(it)
                }
                val stepTrigger = step.approvalReason ?: SafetyGuard.detectApprovalReason(step.description)
                val reason = labelTrigger ?: stepTrigger
                if (reason != null) {
                    val approved = requestUserApproval(reason, step.description)
                    if (!approved) {
                        _state.value = _state.value.copy(
                            status = RunnerStatus.IDLE,
                            pendingApproval = null,
                            statusMessage = "Cancelled by user at approval gate"
                        )
                        LogStore.warn("User rejected approval: $reason")
                        return
                    }
                }
            }

            val succeeded = executeWithSingleRetry(service, step.action, anchors, before)
            if (!succeeded) {
                _state.value = _state.value.copy(
                    status = RunnerStatus.ERROR,
                    statusMessage = "Step failed after 1 retry: ${step.description}"
                )
                LogStore.error("Failed after 1 retry: ${step.description}")
                return
            }

            randomStepDelay(speed)
        }

        _state.value = _state.value.copy(
            status = RunnerStatus.DONE,
            statusMessage = "Completed ${steps.size} steps"
        )
        LogStore.info("Spec runner completed")
    }

    private suspend fun executeWithSingleRetry(
        service: CraftBotService,
        action: BotAction,
        anchors: UiAnchors,
        before: ScreenSnapshot?
    ): Boolean {
        repeat(2) { attempt ->
            val dispatched = dispatchAction(service, action, anchors)
            if (!dispatched) {
                LogStore.warn("Attempt ${attempt + 1}: action dispatch returned false")
                delay(350)
                return@repeat
            }
            if (action is BotAction.Wait || action is BotAction.TestPlayCheckpoint) {
                return true
            }
            delay(350)
            val after = service.captureSnapshot(includeScreenshot = false)
            if (before == null || after == null || before.nodeSignature != after.nodeSignature) {
                return true
            }
            LogStore.warn("Attempt ${attempt + 1}: screen did not change; retrying once")
        }
        return false
    }

    private suspend fun dispatchAction(
        service: CraftBotService,
        action: BotAction,
        anchors: UiAnchors
    ): Boolean = when (action) {
        is BotAction.Tap -> service.tap(action.x, action.y)
        is BotAction.Drag -> service.drag(action.x1, action.y1, action.x2, action.y2, action.durationMs)
        is BotAction.TypeText -> service.typeText(action.text)
        is BotAction.Wait -> {
            delay(action.durationMs)
            true
        }
        is BotAction.TestPlayCheckpoint -> {
            val tx = anchors.testPlayButtonX
            val ty = anchors.testPlayButtonY
            if (tx != null && ty != null) {
                LogStore.info("Triggering Test Play for ${action.stageName}")
                service.tap(tx, ty)
            } else {
                // TODO: Calibrate Test Play button coordinates in UiAnchors
                LogStore.warn("Test Play checkpoint (${action.stageName}): TODO calibrate testPlayButtonX/Y")
                true
            }
        }
    }

    private suspend fun runAiLoop(
        service: CraftBotService,
        spec: MapSpec,
        bridgeUrl: String,
        bridgeToken: String,
        speed: Float
    ) {
        val maxAiSteps = 50
        _state.value = RunnerState(
            status = RunnerStatus.RUNNING,
            totalSteps = maxAiSteps,
            statusMessage = "Antigravity AI Mode active for ${spec.name}"
        )
        LogStore.info("Starting Antigravity AI Mode for '${spec.name}'")

        for (stepNum in 1..maxAiSteps) {
            if (!scope.isActive) return
            waitIfPaused()

            if (!service.isTargetAppActive()) {
                _state.value = _state.value.copy(
                    status = RunnerStatus.ERROR,
                    statusMessage = "Free Fire MAX is not in foreground"
                )
                return
            }

            val snap = service.captureSnapshot(includeScreenshot = true) ?: continue
            val labelTrigger = snap.visibleLabels.firstNotNullOfOrNull {
                SafetyGuard.detectApprovalReason(it)
            }
            if (labelTrigger != null && !requestUserApproval(labelTrigger, "AI screen check")) {
                _state.value = _state.value.copy(status = RunnerStatus.IDLE, statusMessage = "Cancelled")
                return
            }

            val goal = "Build Craftland map '${spec.name}' (${spec.mode}, ${spec.spawns.size} spawns, ${spec.objects.size} objects)"
            val aiResult = AntigravityClient.requestNextAction(
                bridgeUrl = bridgeUrl,
                token = bridgeToken,
                goal = goal,
                visibleLabels = snap.visibleLabels,
                screenshotBase64 = snap.screenshotBase64
            )
            val aiAction = aiResult.getOrElse { err ->
                _state.value = _state.value.copy(
                    status = RunnerStatus.ERROR,
                    statusMessage = "Antigravity error: ${err.message}"
                )
                LogStore.error("Antigravity error: ${err.message}")
                return
            }

            val approvalReason = SafetyGuard.detectApprovalReason(aiAction.reason)
                ?: SafetyGuard.detectApprovalReason(aiAction.text.orEmpty())
            if (approvalReason != null && !requestUserApproval(approvalReason, aiAction.reason)) {
                _state.value = _state.value.copy(status = RunnerStatus.IDLE, statusMessage = "Cancelled")
                return
            }

            _state.value = _state.value.copy(
                currentStepIndex = stepNum,
                statusMessage = "AI: ${aiAction.action} - ${aiAction.reason}"
            )
            LogStore.info("AI[$stepNum]: ${aiAction.action} (${aiAction.reason})")

            when (aiAction.action.lowercase()) {
                "done" -> {
                    _state.value = _state.value.copy(status = RunnerStatus.DONE, statusMessage = aiAction.reason)
                    return
                }
                "wait" -> delay(800)
                "tap" -> {
                    val x = aiAction.x ?: 0f
                    val y = aiAction.y ?: 0f
                    if (!service.tap(x, y)) {
                        LogStore.warn("AI tap failed")
                    }
                }
                "drag" -> {
                    service.drag(
                        aiAction.x ?: 0f,
                        aiAction.y ?: 0f,
                        aiAction.x2 ?: aiAction.x ?: 0f,
                        aiAction.y2 ?: aiAction.y ?: 0f
                    )
                }
                "type" -> service.typeText(aiAction.text.orEmpty())
            }
            randomStepDelay(speed)
        }

        _state.value = _state.value.copy(status = RunnerStatus.DONE, statusMessage = "AI step limit reached")
    }

    private suspend fun requestUserApproval(reason: String, actionDesc: String): Boolean {
        val deferred = CompletableDeferred<Boolean>()
        approvalDeferred = deferred
        _state.value = _state.value.copy(
            status = RunnerStatus.WAITING_APPROVAL,
            pendingApproval = PendingApproval(reason, actionDesc),
            statusMessage = "Approval needed: $reason"
        )
        LogStore.warn("Waiting for human approval: $reason")
        val approved = deferred.await()
        _state.value = _state.value.copy(
            status = RunnerStatus.RUNNING,
            pendingApproval = null
        )
        return approved
    }
}
