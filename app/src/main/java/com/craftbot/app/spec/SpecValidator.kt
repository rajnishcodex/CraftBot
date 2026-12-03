package com.craftbot.app.spec

data class ValidationIssue(
    val severity: Severity,
    val message: String
) {
    enum class Severity { ERROR, NOTE }
}

data class ValidationResult(
    val issues: List<ValidationIssue>
) {
    val isValid: Boolean
        get() = issues.none { it.severity == ValidationIssue.Severity.ERROR }

    val errors: List<String>
        get() = issues.filter { it.severity == ValidationIssue.Severity.ERROR }.map { it.message }

    val notes: List<String>
        get() = issues.filter { it.severity == ValidationIssue.Severity.NOTE }.map { it.message }
}

/**
 * Kotlin port of craftland-skills/tools/map_tool.py validate(spec).
 */
object SpecValidator {

    private data class ObjectKey(val type: String, val x: Double, val y: Double, val z: Double)

    fun validate(spec: MapSpec): ValidationResult {
        val issues = mutableListOf<ValidationIssue>()
        val teamCount = spec.teams.count
        val spawns = spec.spawns

        if (spawns.size <= teamCount) {
            issues += ValidationIssue(
                ValidationIssue.Severity.ERROR,
                "spawn points (${spawns.size}) must exceed teams ($teamCount)"
            )
        }

        val perTeam = spawns.groupingBy { it.team }.eachCount()
        for (team in 1..teamCount) {
            if ((perTeam[team] ?: 0) == 0) {
                issues += ValidationIssue(
                    ValidationIssue.Severity.ERROR,
                    "team $team has no spawn point"
                )
            }
        }

        val membersPerTeam = spec.teams.membersPerTeam
        val needed = teamCount * membersPerTeam
        if (needed > 0 && spawns.size < needed && membersPerTeam > 1) {
            issues += ValidationIssue(
                ValidationIssue.Severity.NOTE,
                "note: ${spawns.size} spawns for $needed players; check spawn capacity settings"
            )
        }

        val seen = HashSet<ObjectKey>()
        for (obj in spec.objects) {
            val key = ObjectKey(obj.type, obj.x, obj.y, obj.z)
            if (!seen.add(key)) {
                issues += ValidationIssue(
                    ValidationIssue.Severity.ERROR,
                    "duplicate object (${obj.type}, ${obj.x}, ${obj.y}, ${obj.z})"
                )
            }
        }

        val budget = spec.objectBudget
        if (budget != null && (spec.objects.size + spawns.size) > budget) {
            issues += ValidationIssue(
                ValidationIssue.Severity.ERROR,
                "object budget exceeded (${spec.objects.size + spawns.size} > $budget)"
            )
        }

        val droptable = spec.droptable
        if (!droptable.isNullOrEmpty() && droptable.sumOf { it.weight } <= 0.0) {
            issues += ValidationIssue(
                ValidationIssue.Severity.ERROR,
                "droptable weights sum to zero"
            )
        }

        return ValidationResult(issues)
    }
}
