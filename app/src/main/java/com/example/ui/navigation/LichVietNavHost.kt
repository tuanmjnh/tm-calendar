package com.example.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.prefs.AppUiStyle
import com.example.data.local.prefs.PageTransitionStyle
import com.example.feature.calendar.CalendarScreen
import com.example.feature.calendar.DateConverterScreen
import com.example.feature.daydetail.DayDetailScreen
import com.example.feature.daydetail.ScoreBreakdownScreen
import com.example.feature.events.EventsScreen
import com.example.feature.finder.GoodDayFinderScreen
import com.example.feature.onboarding.OnboardingScreen
import com.example.feature.profiles.ProfilesScreen
import com.example.feature.quotes.QuotesScreen
import com.example.feature.settings.AboutScreen
import com.example.feature.settings.BackupRestoreScreen
import com.example.feature.settings.SettingsScreen
import com.example.feature.settings.ThemeAppearanceScreen
import com.example.feature.today.TodayScreen
import com.example.ui.theme.LocalAppThemeConfig

private data class TopNavItem(
    val route: AppRoute,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

private val topNavItems = listOf(
    TopNavItem(AppRoute.Today, "Hôm nay", Icons.Default.Today, "nav_today"),
    TopNavItem(AppRoute.Calendar, "Lịch", Icons.Default.CalendarMonth, "nav_calendar"),
    TopNavItem(AppRoute.GoodDayFinder, "Tìm ngày", Icons.Default.Search, "nav_finder"),
    TopNavItem(AppRoute.Events, "Sự kiện", Icons.AutoMirrored.Filled.EventNote, "nav_events"),
    TopNavItem(AppRoute.Settings, "Cài đặt", Icons.Default.Settings, "nav_settings")
)

@Composable
fun LichVietNavHost(
    startOnOnboarding: Boolean,
    targetEpochDayFromNotification: Long?,
    onConsumedTargetEpochDay: () -> Unit
) {
    val navController = rememberNavController()
    val config = LocalAppThemeConfig.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val isTopLevel = topNavItems.any { item ->
        currentDestination?.hasRoute(item.route::class) == true
    }

    LaunchedEffect(targetEpochDayFromNotification) {
        if (targetEpochDayFromNotification != null) {
            navController.navigate(AppRoute.DayDetail(targetEpochDayFromNotification))
            onConsumedTargetEpochDay()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (isTopLevel && !useRail) {
                    MetroSquareBottomBar(
                        navController = navController,
                        isSelected = { route -> currentDestination?.hasRoute(route::class) == true }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevel && useRail) {
                    MetroSquareNavRail(
                        navController = navController,
                        isSelected = { route -> currentDestination?.hasRoute(route::class) == true }
                    )
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val effectiveTransition = if (config.settings.reduceMotion) {
                        PageTransitionStyle.NONE
                    } else {
                        config.pageTransitionStyle
                    }
                    val dur = config.transitionDurationMs.coerceIn(80, 360)
                    val ease = FastOutSlowInEasing

                    NavHost(
                        navController = navController,
                        startDestination = if (startOnOnboarding) AppRoute.Onboarding else AppRoute.Today,
                        enterTransition = {
                            when (effectiveTransition) {
                                PageTransitionStyle.NONE -> EnterTransition.None
                                PageTransitionStyle.FADE -> fadeIn(tween(dur, easing = ease))
                                PageTransitionStyle.SLIDE -> fadeIn(tween(dur, easing = ease)) +
                                    slideInHorizontally(tween(dur, easing = ease)) { (it * 0.08f).toInt() }
                                PageTransitionStyle.FADE_SCALE -> fadeIn(tween(dur, easing = ease)) +
                                    scaleIn(initialScale = 0.96f, animationSpec = tween(dur, easing = ease))
                            }
                        },
                        exitTransition = {
                            when (effectiveTransition) {
                                PageTransitionStyle.NONE -> ExitTransition.None
                                PageTransitionStyle.FADE -> fadeOut(tween((dur * 0.85f).toInt().coerceAtLeast(60), easing = ease))
                                PageTransitionStyle.SLIDE -> fadeOut(tween((dur * 0.85f).toInt().coerceAtLeast(60), easing = ease)) +
                                    slideOutHorizontally(tween(dur, easing = ease)) { -(it * 0.06f).toInt() }
                                PageTransitionStyle.FADE_SCALE -> fadeOut(tween((dur * 0.85f).toInt().coerceAtLeast(60), easing = ease)) +
                                    scaleOut(targetScale = 1.02f, animationSpec = tween(dur, easing = ease))
                            }
                        },
                        popEnterTransition = {
                            when (effectiveTransition) {
                                PageTransitionStyle.NONE -> EnterTransition.None
                                PageTransitionStyle.FADE -> fadeIn(tween(dur, easing = ease))
                                PageTransitionStyle.SLIDE -> fadeIn(tween(dur, easing = ease)) +
                                    slideInHorizontally(tween(dur, easing = ease)) { -(it * 0.08f).toInt() }
                                PageTransitionStyle.FADE_SCALE -> fadeIn(tween(dur, easing = ease)) +
                                    scaleIn(initialScale = 0.97f, animationSpec = tween(dur, easing = ease))
                            }
                        },
                        popExitTransition = {
                            when (effectiveTransition) {
                                PageTransitionStyle.NONE -> ExitTransition.None
                                PageTransitionStyle.FADE -> fadeOut(tween((dur * 0.85f).toInt().coerceAtLeast(60), easing = ease))
                                PageTransitionStyle.SLIDE -> fadeOut(tween((dur * 0.85f).toInt().coerceAtLeast(60), easing = ease)) +
                                    slideOutHorizontally(tween(dur, easing = ease)) { (it * 0.06f).toInt() }
                                PageTransitionStyle.FADE_SCALE -> fadeOut(tween((dur * 0.85f).toInt().coerceAtLeast(60), easing = ease)) +
                                    scaleOut(targetScale = 0.96f, animationSpec = tween(dur, easing = ease))
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 980.dp)
                    ) {
                        composable<AppRoute.Onboarding> {
                            OnboardingScreen(
                                onFinished = {
                                    navController.navigate(AppRoute.Today) {
                                        popUpTo<AppRoute.Onboarding> { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable<AppRoute.Today> {
                            TodayScreen(
                                onOpenDayDetail = { epochDay ->
                                    navController.navigate(AppRoute.DayDetail(epochDay))
                                },
                                onOpenScoreBreakdown = { epochDay ->
                                    navController.navigate(AppRoute.ScoreBreakdown(epochDay))
                                },
                                onOpenProfiles = { navController.navigate(AppRoute.Profiles) },
                                onOpenQuotes = { navController.navigate(AppRoute.Quotes) },
                                onOpenConverter = { navController.navigate(AppRoute.DateConverter) },
                                onOpenFinder = {
                                    navController.navigate(AppRoute.GoodDayFinder) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }

                        composable<AppRoute.Calendar> {
                            CalendarScreen(
                                onOpenDayDetail = { epochDay ->
                                    navController.navigate(AppRoute.DayDetail(epochDay))
                                },
                                onOpenConverter = { navController.navigate(AppRoute.DateConverter) },
                                onAddEventForDate = {
                                    navController.navigate(AppRoute.Events) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }

                        composable<AppRoute.GoodDayFinder> {
                            GoodDayFinderScreen(
                                onOpenDayDetail = { epochDay ->
                                    navController.navigate(AppRoute.DayDetail(epochDay))
                                },
                                onOpenProfiles = { navController.navigate(AppRoute.Profiles) }
                            )
                        }

                        composable<AppRoute.Events> {
                            EventsScreen(
                                onOpenDayDetail = { epochDay ->
                                    navController.navigate(AppRoute.DayDetail(epochDay))
                                }
                            )
                        }

                        composable<AppRoute.Settings> {
                            SettingsScreen(
                                onOpenThemeAppearance = { navController.navigate(AppRoute.ThemeAppearance) },
                                onOpenProfiles = { navController.navigate(AppRoute.Profiles) },
                                onOpenQuotes = { navController.navigate(AppRoute.Quotes) },
                                onOpenConverter = { navController.navigate(AppRoute.DateConverter) },
                                onOpenBackupRestore = { navController.navigate(AppRoute.BackupRestore) },
                                onOpenAbout = { navController.navigate(AppRoute.About) }
                            )
                        }

                        composable<AppRoute.DayDetail> {
                            DayDetailScreen(
                                onBack = { navController.popBackStack() },
                                onOpenScoreBreakdown = { epochDay ->
                                    navController.navigate(AppRoute.ScoreBreakdown(epochDay))
                                }
                            )
                        }

                        composable<AppRoute.ScoreBreakdown> {
                            ScoreBreakdownScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<AppRoute.DateConverter> {
                            DateConverterScreen(
                                onBack = { navController.popBackStack() },
                                onOpenDayDetail = { epochDay ->
                                    navController.navigate(AppRoute.DayDetail(epochDay))
                                }
                            )
                        }

                        composable<AppRoute.Profiles> {
                            ProfilesScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<AppRoute.Quotes> {
                            QuotesScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<AppRoute.ThemeAppearance> {
                            ThemeAppearanceScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<AppRoute.BackupRestore> {
                            BackupRestoreScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<AppRoute.About> {
                            AboutScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetroSquareBottomBar(
    navController: NavHostController,
    isSelected: (AppRoute) -> Boolean
) {
    val config = LocalAppThemeConfig.current
    val isFloating = config.uiStyle == AppUiStyle.LINEAR_GLASS ||
        config.uiStyle == AppUiStyle.BENTO_UI ||
        config.uiStyle == AppUiStyle.MATERIAL_TONAL
    val barShape = if (isFloating) config.cardShape else config.controlShape
    val bgColor = when (config.uiStyle) {
        AppUiStyle.LINEAR_GLASS -> if (config.isDark) Color(0xFF0A101D).copy(alpha = 0.88f) else Color.White.copy(alpha = 0.90f)
        AppUiStyle.BENTO_UI -> if (config.isDark) Color(0xFF101622).copy(alpha = 0.92f) else Color(0xFFFDFEFF).copy(alpha = 0.94f)
        else -> if (config.isDark) Color(0xFF070E1B).copy(alpha = 0.95f) else Color.White.copy(alpha = 0.97f)
    }
    val borderWidth = config.borderWidthDp.coerceAtLeast(0.75f).dp
    val borderColor = if (config.uiStyle == AppUiStyle.LINEAR_GLASS || config.uiStyle == AppUiStyle.BENTO_UI) {
        val alpha = (config.borderOpacityFraction + 0.08f).coerceIn(0.10f, 0.65f)
        if (config.isDark) Color.White.copy(alpha = alpha) else Color(0xFF0F172A).copy(alpha = alpha * 0.78f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                horizontal = if (isFloating) 12.dp else 0.dp,
                vertical = if (isFloating) 8.dp else 0.dp
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(barShape)
                .background(bgColor, barShape)
                .border(borderWidth, borderColor, barShape)
                .height(64.dp)
                .padding(horizontal = if (isFloating) 4.dp else 0.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            topNavItems.forEach { item ->
                val selected = isSelected(item.route)
                val tint = if (selected) config.accent else MaterialTheme.colorScheme.onSurfaceVariant
                val itemShape = if (isFloating) config.controlShape else config.cardShape
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(vertical = if (isFloating) 4.dp else 0.dp, horizontal = if (isFloating) 2.dp else 0.dp)
                        .clip(itemShape)
                        .background(
                            if (selected) config.accent.copy(alpha = 0.18f) else Color.Transparent,
                            itemShape
                        )
                        .clickable {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                        .testTag(item.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (!isFloating) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(if (selected) config.accent else Color.Transparent)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(item.icon, contentDescription = item.label, tint = tint)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MetroSquareNavRail(
    navController: NavHostController,
    isSelected: (AppRoute) -> Boolean
) {
    val config = LocalAppThemeConfig.current
    val bgColor = if (config.isDark) {
        Color(0xFF0A162B).copy(alpha = 0.90f)
    } else {
        Color(0xFFFFFFFF).copy(alpha = 0.94f)
    }
    val railShape = config.cardShape

    Column(
        modifier = Modifier
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .width(88.dp)
            .fillMaxHeight()
            .clip(railShape)
            .background(bgColor, railShape)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), railShape)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        topNavItems.forEach { item ->
            val selected = isSelected(item.route)
            val tint = if (selected) config.accent else MaterialTheme.colorScheme.onSurfaceVariant
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(config.controlShape)
                    .background(
                        if (selected) config.accent.copy(alpha = 0.18f) else Color.Transparent,
                        config.controlShape
                    )
                    .clickable {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                    .testTag(item.testTag),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(item.icon, contentDescription = item.label, tint = tint)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
