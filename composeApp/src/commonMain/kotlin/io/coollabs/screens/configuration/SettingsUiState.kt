package io.coollabs.screens.configuration

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class SettingsUiState(
    val selectedTheme: ThemeMode = ThemeMode.SYSTEM
)

class SettingsViewModel : ViewModel() {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    val uiState: StateFlow<SettingsUiState> = ThemeManager.themeMode
        .map { themeMode ->
            SettingsUiState(selectedTheme = themeMode)
        }.stateIn(
            scope = scope,
            started = SharingStarted.WhileSubscribed(),
            initialValue = SettingsUiState()
        )

    fun setTheme(mode: ThemeMode) {
        ThemeManager.setThemeMode(mode)
    }
}