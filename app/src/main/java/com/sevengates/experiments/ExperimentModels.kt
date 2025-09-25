package com.sevengates.experiments

data class ExperimentVariant(
    val id: String,
    val flags: Map<String, String>,
)

data class ExperimentToggle(
    val id: String,
    val variants: List<ExperimentVariant>,
)

data class ExperimentAssignment(
    val toggleId: String,
    val variantId: String,
    val flags: Map<String, String>,
)
