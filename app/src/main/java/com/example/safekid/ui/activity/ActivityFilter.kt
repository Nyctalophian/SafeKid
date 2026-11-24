package com.example.safekid.ui.activity

import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.ActivityStatus

internal fun filterActivities(
    activities: List<ActivityItem>,
    searchQuery: String,
    filterIndex: Int
): List<ActivityItem> {
    val query = searchQuery.trim()
    return activities.filter { item ->
        val matchesQuery = query.isBlank() ||
                item.domainName.contains(query, ignoreCase = true) ||
                item.category.contains(query, ignoreCase = true)
        val matchesFilter = when (filterIndex) {
            1 -> item.status == ActivityStatus.PERLU_DITINJAU
            2 -> item.status == ActivityStatus.DIBLOKIR
            else -> true
        }
        matchesQuery && matchesFilter
    }
}
