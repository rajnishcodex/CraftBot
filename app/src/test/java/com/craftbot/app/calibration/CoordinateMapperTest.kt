package com.craftbot.app.calibration

import org.junit.Assert.assertEquals
import org.junit.Test

class CoordinateMapperTest {

    @Test
    fun `maps grid coordinates linearly from two reference points`() {
        val cal = CalibrationData(
            p1GridX = 0.0,
            p1GridZ = 0.0,
            p1ScreenX = 500f,
            p1ScreenY = 500f,
            p2GridX = 10.0,
            p2GridZ = 10.0,
            p2ScreenX = 800f,
            p2ScreenY = 700f,
            isCalibrated = true
        )
        val mapper = CoordinateMapper(cal)
        val mid = mapper.gridToScreen(5.0, 5.0)
        assertEquals(650f, mid.x, 0.01f)
        assertEquals(600f, mid.y, 0.01f)
    }
}
