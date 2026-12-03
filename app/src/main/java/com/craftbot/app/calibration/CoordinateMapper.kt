package com.craftbot.app.calibration

import kotlin.math.abs

data class ScreenPoint(val x: Float, val y: Float)

data class CalibrationData(
    val p1GridX: Double = 0.0,
    val p1GridZ: Double = 0.0,
    val p1ScreenX: Float = 540f,
    val p1ScreenY: Float = 540f,
    val p2GridX: Double = 10.0,
    val p2GridZ: Double = 10.0,
    val p2ScreenX: Float = 840f,
    val p2ScreenY: Float = 840f,
    val isCalibrated: Boolean = false
)

/**
 * Maps relative Craftland grid coordinates (x, z) to screen pixel coordinates (px, py)
 * using 2 user-tapped reference points in the editor.
 */
class CoordinateMapper(val data: CalibrationData) {

    private val scaleX: Double
    private val scaleZ: Double

    init {
        val dGridX = data.p2GridX - data.p1GridX
        val dGridZ = data.p2GridZ - data.p1GridZ
        val dScreenX = (data.p2ScreenX - data.p1ScreenX).toDouble()
        val dScreenY = (data.p2ScreenY - data.p1ScreenY).toDouble()

        val rawScaleX = if (abs(dGridX) > 1e-6) dScreenX / dGridX else null
        val rawScaleZ = if (abs(dGridZ) > 1e-6) dScreenY / dGridZ else null

        scaleX = rawScaleX ?: rawScaleZ ?: 30.0
        scaleZ = rawScaleZ ?: rawScaleX ?: 30.0
    }

    fun gridToScreen(gridX: Double, gridZ: Double): ScreenPoint {
        val px = data.p1ScreenX + ((gridX - data.p1GridX) * scaleX).toFloat()
        val py = data.p1ScreenY + ((gridZ - data.p1GridZ) * scaleZ).toFloat()
        return ScreenPoint(px.coerceAtLeast(0f), py.coerceAtLeast(0f))
    }
}
