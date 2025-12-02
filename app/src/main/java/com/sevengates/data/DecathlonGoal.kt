@file:Suppress("ktlint:standard:max-line-length", "MaxLineLength")

package com.sevengates.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Categories for Centenarian Decathlon functional goals.
 */
enum class DecathlonCategory(val displayName: String) {
    PHYSICAL_FUNCTION("Physical Function"),
    RECREATION_HOBBIES("Recreation & Hobbies"),
    TRAVEL_INDEPENDENCE("Travel & Independence"),
    PHILANTHROPY_ALTRUISM("Philanthropy & Altruism"),
    FAMILY_SOCIAL("Family & Social"),
}

/**
 * A functional task that represents a goal for the Centenarian Decathlon.
 */
@Parcelize
data class DecathlonTask(
    val id: String,
    val category: DecathlonCategory,
    val title: String,
    val description: String,
) : Parcelable

/**
 * User's selected Decathlon goals.
 */
@Parcelize
data class UserDecathlonGoals(
    val selectedTaskIds: Set<String> = emptySet(),
    val customTasks: List<String> = emptyList(),
) : Parcelable {
    val totalGoals: Int
        get() = selectedTaskIds.size + customTasks.size

    val hasMinimumGoals: Boolean
        get() = totalGoals >= MINIMUM_GOALS

    fun toStorageString(): String {
        val tasksPart = selectedTaskIds.joinToString(",")
        val customPart = customTasks.joinToString("|")
        return "$tasksPart;$customPart"
    }

    companion object {
        const val MINIMUM_GOALS = 3

        fun fromStorageString(value: String?): UserDecathlonGoals {
            if (value.isNullOrBlank()) return UserDecathlonGoals()
            val parts = value.split(";", limit = 2)
            val taskIds =
                parts.getOrNull(0)
                    ?.split(",")
                    ?.filter { it.isNotBlank() }
                    ?.toSet()
                    ?: emptySet()
            val custom =
                parts.getOrNull(1)
                    ?.split("|")
                    ?.filter { it.isNotBlank() }
                    ?: emptyList()
            return UserDecathlonGoals(selectedTaskIds = taskIds, customTasks = custom)
        }
    }
}

/**
 * Library of all predefined Centenarian Decathlon tasks (28 total).
 */
@Suppress("ktlint:standard:argument-list-wrapping")
object DecathlonTaskLibrary {
    val allTasks: List<DecathlonTask> =
        buildList {
            // Physical Function (7 tasks)
            add(DecathlonTask("physical_hike", DecathlonCategory.PHYSICAL_FUNCTION, "Hike 1.5 miles on a hilly trail", "Cardiovascular and leg strength"))
            add(DecathlonTask("physical_pickup", DecathlonCategory.PHYSICAL_FUNCTION, "Pick up a great-grandchild (30 lbs)", "Hip hinge strength and mobility"))
            add(DecathlonTask("physical_carry", DecathlonCategory.PHYSICAL_FUNCTION, "Carry groceries for 5 blocks", "Grip strength and walking endurance"))
            add(DecathlonTask("physical_stairs", DecathlonCategory.PHYSICAL_FUNCTION, "Climb 4 flights of stairs", "Leg power and cardiovascular capacity"))
            add(DecathlonTask("physical_floor_rise", DecathlonCategory.PHYSICAL_FUNCTION, "Get up from the floor unassisted", "Full-body mobility and strength"))
            add(DecathlonTask("physical_balance", DecathlonCategory.PHYSICAL_FUNCTION, "Balance on one leg for 30 seconds", "Proprioception and fall prevention"))
            add(DecathlonTask("physical_grip", DecathlonCategory.PHYSICAL_FUNCTION, "Open a jar without assistance", "Grip strength for independence"))
            // Recreation & Hobbies (6 tasks)
            add(DecathlonTask("recreation_golf", DecathlonCategory.RECREATION_HOBBIES, "Play 18 holes of golf (walking)", "Walking endurance and rotation"))
            add(DecathlonTask("recreation_swim", DecathlonCategory.RECREATION_HOBBIES, "Swim half a mile", "Full-body cardiovascular fitness"))
            add(DecathlonTask("recreation_cycle", DecathlonCategory.RECREATION_HOBBIES, "Ride a bicycle for an hour", "Lower body endurance and balance"))
            add(DecathlonTask("recreation_racquet", DecathlonCategory.RECREATION_HOBBIES, "Play tennis or pickleball", "Agility and lateral movement"))
            add(DecathlonTask("recreation_garden", DecathlonCategory.RECREATION_HOBBIES, "Garden for 2 hours", "Varied movements and sustained activity"))
            add(DecathlonTask("recreation_dance", DecathlonCategory.RECREATION_HOBBIES, "Dance at a celebration", "Coordination and balance"))
            // Travel & Independence (4 tasks)
            add(DecathlonTask("travel_suitcase", DecathlonCategory.TRAVEL_INDEPENDENCE, "Lift suitcase into overhead bin", "Shoulder strength and overhead mobility"))
            add(DecathlonTask("travel_airport", DecathlonCategory.TRAVEL_INDEPENDENCE, "Walk through airport without rest", "Walking endurance with load"))
            add(DecathlonTask("travel_terrain", DecathlonCategory.TRAVEL_INDEPENDENCE, "Navigate uneven terrain", "Ankle stability and proprioception"))
            add(DecathlonTask("travel_boat", DecathlonCategory.TRAVEL_INDEPENDENCE, "Board a boat or kayak safely", "Dynamic balance and hip mobility"))
            // Philanthropy & Altruism (7 tasks)
            add(DecathlonTask("philanthropy_garden", DecathlonCategory.PHILANTHROPY_ALTRUISM, "Volunteer at a community garden", "Bending, lifting, walking"))
            add(DecathlonTask("philanthropy_mentor", DecathlonCategory.PHILANTHROPY_ALTRUISM, "Mentor youth in person", "Physical presence and engagement"))
            add(DecathlonTask("philanthropy_habitat", DecathlonCategory.PHILANTHROPY_ALTRUISM, "Habitat for Humanity builds", "Construction activities"))
            add(DecathlonTask("philanthropy_deliver", DecathlonCategory.PHILANTHROPY_ALTRUISM, "Deliver meals to neighbors", "Walking, carrying, stairs"))
            add(DecathlonTask("philanthropy_coach", DecathlonCategory.PHILANTHROPY_ALTRUISM, "Coach youth activities", "Active participation"))
            add(DecathlonTask("philanthropy_tours", DecathlonCategory.PHILANTHROPY_ALTRUISM, "Lead walking tours", "Extended standing and walking"))
            add(DecathlonTask("philanthropy_general", DecathlonCategory.PHILANTHROPY_ALTRUISM, "Stay capable to volunteer", "General fitness for altruism"))
            // Family & Social (4 tasks)
            add(DecathlonTask("family_playground", DecathlonCategory.FAMILY_SOCIAL, "Keep up with great-grandchildren", "Active play"))
            add(DecathlonTask("family_events", DecathlonCategory.FAMILY_SOCIAL, "Attend all-day family events", "Sustained energy"))
            add(DecathlonTask("family_travel", DecathlonCategory.FAMILY_SOCIAL, "Travel to visit family", "Long-distance travel"))
            add(DecathlonTask("family_host", DecathlonCategory.FAMILY_SOCIAL, "Host gatherings", "Extended activity"))
        }

    fun byCategory(category: DecathlonCategory): List<DecathlonTask> = allTasks.filter { it.category == category }

    fun findById(id: String): DecathlonTask? = allTasks.find { it.id == id }

    fun getSelectedTasks(goals: UserDecathlonGoals): List<DecathlonTask> =
        goals.selectedTaskIds.mapNotNull { findById(it) }
}
