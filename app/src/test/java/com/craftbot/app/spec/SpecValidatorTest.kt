package com.craftbot.app.spec

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpecValidatorTest {

    @Test
    fun `valid spec passes without errors`() {
        val spec = MapSpec(
            name = "Valid Arena",
            teams = TeamsSpec(count = 2, membersPerTeam = 1),
            spawns = listOf(
                SpawnSpec(team = 1, x = -10.0),
                SpawnSpec(team = 2, x = 10.0),
                SpawnSpec(team = 1, x = -12.0)
            ),
            objects = listOf(
                ObjectSpec(type = "crate", x = 0.0, y = 0.0, z = 0.0)
            ),
            objectBudget = 100
        )
        val res = SpecValidator.validate(spec)
        assertTrue(res.isValid)
        assertTrue(res.errors.isEmpty())
    }

    @Test
    fun `spawns must exceed teams`() {
        val spec = MapSpec(
            teams = TeamsSpec(count = 2, membersPerTeam = 1),
            spawns = listOf(
                SpawnSpec(team = 1, x = -10.0),
                SpawnSpec(team = 2, x = 10.0)
            )
        )
        val res = SpecValidator.validate(spec)
        assertFalse(res.isValid)
        assertTrue(res.errors.any { it.contains("must exceed teams") })
    }

    @Test
    fun `missing team spawn is reported`() {
        val spec = MapSpec(
            teams = TeamsSpec(count = 2, membersPerTeam = 1),
            spawns = listOf(
                SpawnSpec(team = 1, x = 0.0),
                SpawnSpec(team = 1, x = 2.0),
                SpawnSpec(team = 1, x = 4.0)
            )
        )
        val res = SpecValidator.validate(spec)
        assertFalse(res.isValid)
        assertTrue(res.errors.any { it.contains("team 2 has no spawn point") })
    }

    @Test
    fun `duplicate object is reported`() {
        val spec = MapSpec(
            teams = TeamsSpec(count = 1, membersPerTeam = 1),
            spawns = listOf(SpawnSpec(1, 0.0), SpawnSpec(1, 2.0)),
            objects = listOf(
                ObjectSpec("crate", 1.0, 0.0, 2.0),
                ObjectSpec("crate", 1.0, 0.0, 2.0)
            )
        )
        val res = SpecValidator.validate(spec)
        assertFalse(res.isValid)
        assertTrue(res.errors.any { it.contains("duplicate object") })
    }

    @Test
    fun `object budget exceeded is reported`() {
        val spec = MapSpec(
            teams = TeamsSpec(count = 1, membersPerTeam = 1),
            spawns = listOf(SpawnSpec(1, 0.0), SpawnSpec(1, 2.0)),
            objects = listOf(ObjectSpec("crate", 1.0, 0.0, 2.0)),
            objectBudget = 2
        )
        val res = SpecValidator.validate(spec)
        assertFalse(res.isValid)
        assertTrue(res.errors.any { it.contains("object budget exceeded") })
    }

    @Test
    fun `zero weight droptable is reported`() {
        val spec = MapSpec(
            teams = TeamsSpec(count = 1, membersPerTeam = 1),
            spawns = listOf(SpawnSpec(1, 0.0), SpawnSpec(1, 2.0)),
            droptable = listOf(DropEntrySpec("common", 0.0, 10.0))
        )
        val res = SpecValidator.validate(spec)
        assertFalse(res.isValid)
        assertTrue(res.errors.any { it.contains("droptable weights sum to zero") })
    }
}
