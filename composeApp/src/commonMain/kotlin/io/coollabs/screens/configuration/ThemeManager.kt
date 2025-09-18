package io.coollabs.screens.configuration

import io.coollabs.storage.SettingKey
import io.coollabs.storage.SettingStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object ThemeManager {
    private val _themeMode = MutableStateFlow(getStoredThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        SettingStorage.saveData(SettingKey.THEME_MODE, mode)
    }

    private fun getStoredThemeMode(): ThemeMode {
        return SettingStorage.getData(SettingKey.THEME_MODE) ?: ThemeMode.SYSTEM
    }
}