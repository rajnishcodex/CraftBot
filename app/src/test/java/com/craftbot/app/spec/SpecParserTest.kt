package com.craftbot.app.spec

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpecParserTest {

    @Test
    fun `parses lucky block rush spec correctly`() {
        val raw = """
            {
              "name": "Lucky Block Kick (starter)",
              "mode": "Custom/Parkour-style (confirm in editor)",
              "base_map": "Origin Land",
              "teams": {"count": 1, "members_per_team": 8},
              "spawns": [
                {"team": 1, "x": 0, "y": 0, "z": 0},
                {"team": 1, "x": 4, "y": 0, "z": 0},
                {"team": 1, "x": -4, "y": 0, "z": 0}
              ],
              "objects": [
                {"type": "lucky_block_pad", "x": 0, "y": 0, "z": 10, "rot": 0},
                {"type": "boundary_barrier", "x": 0, "y": 0, "z": 30, "rot": 0}
              ],
              "object_budget": 500,
              "droptable": [
                {"item": "common", "weight": 60, "value": 10}
              ]
            }
        """.trimIndent()

        val result = SpecParser.parse(raw)
        assertTrue(result.isSuccess)
        val spec = result.getOrThrow()
        assertEquals("Lucky Block Kick (starter)", spec.name)
        assertEquals(1, spec.teams.count)
        assertEquals(8, spec.teams.membersPerTeam)
        assertEquals(3, spec.spawns.size)
        assertEquals(2, spec.objects.size)
        assertEquals(500, spec.objectBudget)
    }

    @Test
    fun `invalid json returns failure`() {
        val result = SpecParser.parse("{ not valid json")
        assertTrue(result.isFailure)
    }
}
