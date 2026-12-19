package com.devekene.happyplace.ui.navigation

enum class AppScreen {
    SPLASH,
    ONBOARDING,
    AGREEMENT,
    LOGIN,
    MAIN_TABS,
    ENCRYPTED_CHAT_THREAD,
    AFTERCARE,
    MASTER_DASHBOARD,
    ACCOUNT_RESTRICTED
}

enum class MainTab(val route: String, val label: String) {
    DASHBOARD("dashboard", "Home"),
    PLAY("play", "Play"),
    PROFILE("profile", "Profile"),
    NOTIFICATIONS("notifications", "Alerts"),
    SETTINGS("settings", "Settings")
}
