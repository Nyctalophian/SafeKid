package com.example.safekid

object Routes {
    const val HOME = "home"
    const val ACTIVITY = "activity"
    const val FILTER = "filter"
    const val REPORT = "report"
    const val FAVORITES = "favorites"
    const val DETAIL = "detail/{itemId}"

    fun detail(itemId: String): String = "detail/$itemId"
}
