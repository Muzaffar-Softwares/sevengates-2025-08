package com.sevengates.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ExerciseDemoAsset(
    val key: String,
    val title: String,
    val videoAssetPath: String? = null,
    val posterAssetPath: String? = null,
    val whatToNotice: String,
    val loopByDefault: Boolean = true,
)

data class ExerciseDemoCatalog(
    val foundationById: Map<String, ExerciseDemoAsset>,
    val strengthBySlug: Map<String, ExerciseDemoAsset>,
) {
    fun demoForDrill(drillId: String): ExerciseDemoAsset? = foundationById[drillId]

    fun demoForExerciseName(exerciseName: String): ExerciseDemoAsset? =
        strengthBySlug[ExerciseDemoSlug.normalize(exerciseName)]

    companion object {
        val Empty = ExerciseDemoCatalog(foundationById = emptyMap(), strengthBySlug = emptyMap())
    }
}

internal object ExerciseDemoSlug {
    fun normalize(value: String): String =
        value
            .trim()
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
}

class ExerciseDemoCatalogLoader {
    fun load(
        context: Context,
        assetPath: String = DEFAULT_ASSET_PATH,
    ): ExerciseDemoCatalog {
        val json = context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
        return parse(json)
    }

    fun parse(json: String): ExerciseDemoCatalog {
        val root = JSONObject(json)
        val foundation =
            root
                .optJSONArray("foundation")
                .mapAssets()
                .associateBy { it.key }
        val strength =
            root
                .optJSONArray("strength")
                .mapAssets()
                .associateBy { ExerciseDemoSlug.normalize(it.key) }
        return ExerciseDemoCatalog(
            foundationById = foundation,
            strengthBySlug = strength,
        )
    }

    private fun JSONArray?.mapAssets(): List<ExerciseDemoAsset> {
        if (this == null) return emptyList()
        return buildList(length()) {
            for (index in 0 until length()) {
                val obj = getJSONObject(index)
                add(
                    ExerciseDemoAsset(
                        key = obj.getString("key"),
                        title = obj.optString("title").ifBlank { obj.getString("key") },
                        videoAssetPath = obj.optString("videoAssetPath").ifBlank { null },
                        posterAssetPath = obj.optString("posterAssetPath").ifBlank { null },
                        whatToNotice = obj.getString("whatToNotice"),
                        loopByDefault = obj.optBoolean("loopByDefault", true),
                    ),
                )
            }
        }
    }

    companion object {
        const val DEFAULT_ASSET_PATH: String = "exercise_demo_catalog.json"
    }
}
