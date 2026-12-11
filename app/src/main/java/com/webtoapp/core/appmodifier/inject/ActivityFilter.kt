package com.webtoapp.core.appmodifier.inject

object ActivityFilter {

    fun filter(
        activities: List<TargetActivity>,
        query: String,
        hideLibrary: Boolean
    ): List<TargetActivity> {
        val needle = query.trim()
        return activities.filter { activity ->
            val libraryAllowed = !hideLibrary || !activity.libraryOwned
            val matches = needle.isEmpty() ||
                activity.shortName.contains(needle, ignoreCase = true) ||
                activity.className.contains(needle, ignoreCase = true)
            libraryAllowed && matches
        }
    }

    fun toggle(selected: Set<String>, className: String): Set<String> =
        if (selected.contains(className)) selected - className else selected + className

    fun selectable(activities: List<TargetActivity>): List<String> =
        activities.map { it.className }

    fun defaults(activities: List<TargetActivity>): List<String> =
        activities.filter { it.launcher }.map { it.className }
}
