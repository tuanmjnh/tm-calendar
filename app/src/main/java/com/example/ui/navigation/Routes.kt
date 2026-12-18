package com.example.ui.navigation

import kotlinx.serialization.Serializable

sealed interface AppRoute {
    @Serializable data object Onboarding : AppRoute
    @Serializable data object Today : AppRoute
    @Serializable data object Calendar : AppRoute
    @Serializable data object GoodDayFinder : AppRoute
    @Serializable data object Events : AppRoute
    @Serializable data object Settings : AppRoute

    @Serializable data class DayDetail(val epochDay: Long) : AppRoute
    @Serializable data class ScoreBreakdown(val epochDay: Long) : AppRoute
    @Serializable data object DateConverter : AppRoute
    @Serializable data object Profiles : AppRoute
    @Serializable data object Quotes : AppRoute
    @Serializable data object ThemeAppearance : AppRoute
    @Serializable data object BackupRestore : AppRoute
    @Serializable data object About : AppRoute
}
