package com.android.eventeaseproject.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val HOME = "home"
    const val REGISTER = "register"
    const val ADD = "add"
    const val EDIT = "edit/{eventId}"
    const val DETAIL = "detail/{eventId}"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val ONBOARDING = "onboarding"

    fun editRoute(id: String) = "edit/$id"
    fun detailRoute(id: String) = "detail/$id"
}
