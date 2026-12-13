package com.klaudjoshkurta.wintertide

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.wintertide.domain.model.AdventCalendar
import com.klaudjoshkurta.wintertide.domain.model.ThemeMode
import com.klaudjoshkurta.wintertide.notifications.ReminderNotifier
import com.klaudjoshkurta.wintertide.ui.main.MainViewModel
import com.klaudjoshkurta.wintertide.ui.navigation.AppNavigation
import com.klaudjoshkurta.wintertide.ui.theme.WintertideTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isDarkTheme = when (uiState.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            WintertideTheme(darkTheme = isDarkTheme) {
                AppNavigation(
                    snowfallEnabled = uiState.snowfallEnabled,
                    isDarkTheme = isDarkTheme,
                    pendingSurpriseDay = uiState.pendingSurpriseDay,
                    onPendingSurpriseHandled = viewModel::onPendingSurpriseHandled,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val openDay = intent?.getIntExtra(ReminderNotifier.EXTRA_OPEN_DAY, -1) ?: -1
        if (openDay in 1..AdventCalendar.TOTAL_DOORS) {
            viewModel.onNotificationOpened(openDay)
            intent?.removeExtra(ReminderNotifier.EXTRA_OPEN_DAY)
        }
    }
}
