package com.craftbot.app.spec

import android.content.Context
import kotlinx.serialization.json.Json

object SpecParser {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun parse(rawJson: String): Result<MapSpec> = runCatching {
        json.decodeFromString(MapSpec.serializer(), rawJson)
    }

    fun listAssetSpecs(context: Context): List<String> {
        return context.assets.list("templates")
            ?.filter { it.endsWith(".spec.json") }
            ?.sorted()
            ?: emptyList()
    }

    fun loadFromAssets(context: Context, fileName: String): Result<MapSpec> = runCatching {
        val raw = context.assets.open("templates/$fileName").bufferedReader().use { it.readText() }
        parse(raw).getOrThrow()
    }
}
