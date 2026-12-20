package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.example.core.calendar.HoNgocDucCalendar
import com.example.data.local.prefs.SettingsDataStore
import com.example.data.local.prefs.ThemeAndAppSettings
import com.example.ui.components.AppSplashOverlay
import com.example.ui.components.MetroGlassBackground
import com.example.ui.navigation.LichVietNavHost
import com.example.ui.theme.LichVietTheme
import com.example.widget.LichVietWidgetUpdater
import com.example.worker.AlarmScheduler
import com.example.worker.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

sealed interface MainSettingsLoadState {
    data object Loading : MainSettingsLoadState
    data class Ready(val initialOnboardingCompleted: Boolean) : MainSettingsLoadState
}

@HiltViewModel
class MainAppViewModel @Inject constructor(
    settingsDataStore: SettingsDataStore
) : ViewModel() {
    val settingsFlow: StateFlow<ThemeAndAppSettings> = settingsDataStore.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ThemeAndAppSettings()
        )

    private val _loadState = MutableStateFlow<MainSettingsLoadState>(MainSettingsLoadState.Loading)
    val loadState: StateFlow<MainSettingsLoadState> = _loadState

    init {
        viewModelScope.launch {
            val firstSettings = settingsDataStore.settingsFlow.first()
            _loadState.value = MainSettingsLoadState.Ready(
                initialOnboardingCompleted = firstSettings.onboardingCompleted
            )
        }
    }
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var pendingTargetEpochDay by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingTargetEpochDay = extractTargetEpochDay(intent)

        setContent {
            MainAppRoot(
                targetEpochDayFromNotification = pendingTargetEpochDay,
                onConsumedTargetEpochDay = { pendingTargetEpochDay = null }
            )
        }
    }

    @Inject lateinit var alarmScheduler: AlarmScheduler

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch(Dispatchers.IO) {
            if (LichVietWidgetUpdater.updateIfDateChanged(applicationContext)) {
                alarmScheduler.scheduleMidnightRefresh()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractTargetEpochDay(intent)?.let {
            pendingTargetEpochDay = it
        }
    }

    private fun extractTargetEpochDay(intent: Intent?): Long? {
        if (intent == null || !intent.hasExtra(NotificationHelper.EXTRA_TARGET_EPOCH_DAY)) return null
        val epochDay = intent.getLongExtra(NotificationHelper.EXTRA_TARGET_EPOCH_DAY, Long.MIN_VALUE)
        return if (epochDay == Long.MIN_VALUE) null else epochDay
    }
}

@Composable
private fun MainAppRoot(
    targetEpochDayFromNotification: Long?,
    onConsumedTargetEpochDay: () -> Unit,
    viewModel: MainAppViewModel = hiltViewModel()
) {
    val settings by viewModel.settingsFlow.collectAsStateWithLifecycle()
    val loadState by viewModel.loadState.collectAsStateWithLifecycle()

    val today = remember { LocalDate.now() }
    val seasonalTint = remember(today) {
        val jd = HoNgocDucCalendar.jdFromDate(today.dayOfMonth, today.monthValue, today.year)
        val tietKhi = HoNgocDucCalendar.getTietKhi(jd)
        when (tietKhi.seasonVi) {
            "Xuân" -> Color(0xFF071A19) to Color(0xFF0D2F2C)
            "Hạ" -> Color(0xFF1A0F0A) to Color(0xFF2D1910)
            "Thu" -> Color(0xFF131320) to Color(0xFF231F36)
            else -> Color(0xFF060B16) to Color(0xFF0D1E38)
        }
    }

    var splashIntroDone by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!splashIntroDone) {
            delay(1250L)
            splashIntroDone = true
        }
    }

    val isLoading = loadState is MainSettingsLoadState.Loading
    val showSplash = isLoading || !splashIntroDone

    LichVietTheme(
        settings = settings,
        seasonalTint = seasonalTint
    ) {
        MetroGlassBackground(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize()) {
                val readyState = loadState as? MainSettingsLoadState.Ready
                if (readyState != null) {
                    LichVietNavHost(
                        startOnOnboarding = !readyState.initialOnboardingCompleted,
                        targetEpochDayFromNotification = targetEpochDayFromNotification,
                        onConsumedTargetEpochDay = onConsumedTargetEpochDay
                    )
                }

                AnimatedVisibility(
                    visible = showSplash,
                    exit = fadeOut(animationSpec = tween(380)) + scaleOut(
                        targetScale = 1.06f,
                        animationSpec = tween(380)
                    )
                ) {
                    AppSplashOverlay()
                }
            }
        }
    }
}
