package com.example.safekid

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val ACTIVITY = "activity"
    const val FILTER = "filter"
    const val REPORT = "report"
    const val FAVORITES = "favorites"
    const val NOTIFICATIONS = "notifications"
    const val DETAIL = "detail/{itemId}"

    fun detail(itemId: String): String = "detail/$itemId"
}