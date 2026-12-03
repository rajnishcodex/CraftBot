package com.craftbot.app.spec

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MapSpec(
    val name: String = "Untitled Map",
    val mode: String = "",
    @SerialName("base_map") val baseMap: String = "",
    val teams: TeamsSpec = TeamsSpec(),
    val spawns: List<SpawnSpec> = emptyList(),
    val objects: List<ObjectSpec> = emptyList(),
    @SerialName("object_budget") val objectBudget: Int? = null,
    val droptable: List<DropEntrySpec>? = null,
    val systems: List<SystemSpec> = emptyList()
)

@Serializable
data class TeamsSpec(
    val count: Int = 0,
    @SerialName("members_per_team") val membersPerTeam: Int = 0
)

@Serializable
data class SpawnSpec(
    val team: Int,
    val x: Double,
    val y: Double = 0.0,
    val z: Double = 0.0
)

@Serializable
data class ObjectSpec(
    val type: String,
    val x: Double,
    val y: Double = 0.0,
    val z: Double = 0.0,
    val rot: Double = 0.0
)

@Serializable
data class DropEntrySpec(
    val item: String,
    val weight: Double,
    val value: Double = 0.0
)

@Serializable
data class SystemSpec(
    val name: String,
    val spec: String
)
