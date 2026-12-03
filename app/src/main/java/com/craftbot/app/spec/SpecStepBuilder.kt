package com.craftbot.app.spec

import com.craftbot.app.calibration.CoordinateMapper

enum class StepStage {
    BOUNDARY_BARRIERS,
    SPAWN_POINTS,
    OBJECTS_AND_TRIGGERS,
    TEST_PLAY
}

sealed class BotAction {
    data class Tap(val x: Float, val y: Float, val label: String) : BotAction()
    data class Drag(val x1: Float, val y1: Float, val x2: Float, val y2: Float, val durationMs: Long = 450L, val label: String) : BotAction()
    data class TypeText(val text: String, val label: String) : BotAction()
    data class Wait(val durationMs: Long, val label: String) : BotAction()
    data class TestPlayCheckpoint(val stageName: String) : BotAction()
}

data class AutomationStep(
    val id: Int,
    val stage: StepStage,
    val description: String,
    val action: BotAction,
    val requiresApproval: Boolean = false,
    val approvalReason: String? = null
)

/**
 * Holds UI anchor coordinates for Craftland editor chrome that cannot be derived
 * from the 2-point map grid calibration alone.
 *
 * TODO: Exact Craftland UI button positions vary by device resolution and game update.
 *  Verify on-device or enable AI Mode to resolve dynamic UI targets.
 */
data class UiAnchors(
    val objectPaletteDragOriginX: Float? = null, // TODO: Set via UI inspection on device
    val objectPaletteDragOriginY: Float? = null, // TODO: Set via UI inspection on device
    val testPlayButtonX: Float? = null,          // TODO: Set via UI inspection on device
    val testPlayButtonY: Float? = null           // TODO: Set via UI inspection on device
)

object SpecStepBuilder {

    fun buildSteps(
        spec: MapSpec,
        mapper: CoordinateMapper,
        anchors: UiAnchors = UiAnchors()
    ): List<AutomationStep> {
        val steps = mutableListOf<AutomationStep>()
        var nextId = 1

        val barriers = spec.objects.filter {
            it.type.contains("barrier", ignoreCase = true) || it.type.contains("boundary", ignoreCase = true)
        }
        val otherObjects = spec.objects - barriers.toSet()

        // Stage 1: Boundary barriers (hardest to move last)
        if (barriers.isNotEmpty()) {
            barriers.forEach { obj ->
                val target = mapper.gridToScreen(obj.x, obj.z)
                val originX = anchors.objectPaletteDragOriginX
                val originY = anchors.objectPaletteDragOriginY
                val action = if (originX != null && originY != null) {
                    BotAction.Drag(originX, originY, target.x, target.y, label = "Place ${obj.type}")
                } else {
                    // TODO: Replace Tap with Drag once objectPaletteDragOriginX/Y are calibrated
                    BotAction.Tap(target.x, target.y, label = "Place ${obj.type} (TODO: palette origin)")
                }
                steps += AutomationStep(
                    id = nextId++,
                    stage = StepStage.BOUNDARY_BARRIERS,
                    description = "Place barrier '${obj.type}' at (${obj.x}, ${obj.z}) -> (${target.x.toInt()}, ${target.y.toInt()})",
                    action = action
                )
            }
            steps += AutomationStep(
                id = nextId++,
                stage = StepStage.TEST_PLAY,
                description = "Test Play after Boundary Barriers stage",
                action = BotAction.TestPlayCheckpoint("Boundary Barriers")
            )
        }

        // Stage 2: Spawn points
        if (spec.spawns.isNotEmpty()) {
            spec.spawns.forEachIndexed { idx, spawn ->
                val target = mapper.gridToScreen(spawn.x, spawn.z)
                steps += AutomationStep(
                    id = nextId++,
                    stage = StepStage.SPAWN_POINTS,
                    description = "Place Team ${spawn.team} spawn #${idx + 1} at (${spawn.x}, ${spawn.z}) -> (${target.x.toInt()}, ${target.y.toInt()})",
                    action = BotAction.Tap(target.x, target.y, label = "Spawn T${spawn.team}")
                )
            }
            steps += AutomationStep(
                id = nextId++,
                stage = StepStage.TEST_PLAY,
                description = "Test Play after Spawn Points stage",
                action = BotAction.TestPlayCheckpoint("Spawn Points")
            )
        }

        // Stage 3: Remaining objects, pads, triggers
        if (otherObjects.isNotEmpty()) {
            otherObjects.forEach { obj ->
                val target = mapper.gridToScreen(obj.x, obj.z)
                steps += AutomationStep(
                    id = nextId++,
                    stage = StepStage.OBJECTS_AND_TRIGGERS,
                    description = "Place '${obj.type}' (rot=${obj.rot}) at (${obj.x}, ${obj.z}) -> (${target.x.toInt()}, ${target.y.toInt()})",
                    action = BotAction.Tap(target.x, target.y, label = "Place ${obj.type}")
                )
            }
            steps += AutomationStep(
                id = nextId++,
                stage = StepStage.TEST_PLAY,
                description = "Test Play after Objects & Triggers stage",
                action = BotAction.TestPlayCheckpoint("Objects & Triggers")
            )
        }

        return steps
    }
}
