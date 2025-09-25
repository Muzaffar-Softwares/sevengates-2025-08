package com.sevengates.experiments

import java.security.MessageDigest
import java.util.LinkedHashMap
import kotlin.text.Charsets

class ExperimentAssigner(toggles: List<ExperimentToggle>) {
    private val togglesById: Map<String, ExperimentToggle> = toggles.associateBy { it.id }

    fun assignmentFor(
        toggleId: String,
        deviceId: String,
    ): ExperimentAssignment {
        val toggle = requireNotNull(togglesById[toggleId]) { "Unknown toggle $toggleId" }
        require(toggle.variants.isNotEmpty()) { "Toggle $toggleId does not define any variants" }

        val index = indexFor(deviceId, toggleId, toggle.variants.size)
        val variant = toggle.variants[index]
        return ExperimentAssignment(
            toggleId = toggleId,
            variantId = variant.id,
            flags = variant.flags,
        )
    }

    fun plannerFlagsFor(deviceId: String): Map<String, String> {
        if (togglesById.isEmpty()) return emptyMap()

        val merged = LinkedHashMap<String, String>()
        togglesById.keys.sorted().forEach { toggleId ->
            val assignment = assignmentFor(toggleId, deviceId)
            merged.putAll(assignment.flags)
        }
        return merged.toMap()
    }

    private fun indexFor(
        deviceId: String,
        toggleId: String,
        variantCount: Int,
    ): Int {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$deviceId|$toggleId".toByteArray(Charsets.UTF_8))
        var raw = 0
        for (i in 0 until 4) {
            raw = (raw shl 8) or (bytes[i].toInt() and 0xFF)
        }
        return Math.floorMod(raw, variantCount)
    }
}
