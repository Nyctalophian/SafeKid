package com.example.safekid.navigation

sealed class ScreenRoute(val route: String, val title: String) {
    object Home : ScreenRoute("home", "Beranda")
    object Activity : ScreenRoute("activity", "Aktivitas")
    object Filter : ScreenRoute("filter", "Penyaringan")
    object Report : ScreenRoute("report", "Laporan")
    object Favorites : ScreenRoute("favorites", "Favorit")
    object Detail : ScreenRoute("detail/{itemId}", "Detail") {
        fun createRoute(itemId: String) = "detail/$itemId"
    }
}
