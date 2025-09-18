package io.coollabs.storage

import com.russhwolf.settings.Settings
import kotlinx.serialization.json.Json

object SettingStorage {

    val settings: Settings = Settings()
    val json = Json { ignoreUnknownKeys = true }

    inline fun <reified T> saveData(key: SettingKey, data: T) {
        settings.putString(key.name, json.encodeToString(data))
    }

    inline fun <reified T> getData(key: SettingKey): T? {
        try {
            val data = settings.getString(key.name, "")
            return json.decodeFromString<T>(data)
        } catch (_: Exception) {
            return null
        }
    }

    fun saveBoolean(key: SettingKey, value: Boolean) {
        settings.putBoolean(key.name, value)
    }

    fun getBoolean(key: SettingKey, defaultValue: Boolean = false): Boolean {
        return settings.getBoolean(key.name, defaultValue)
    }

    fun saveString(key: SettingKey, value: String) {
        settings.putString(key.name, value)
    }

    fun getString(key: SettingKey, defaultValue: String = ""): String {
        return settings.getString(key.name, defaultValue)
    }

    fun removeData(key: SettingKey) {
        settings.remove(key.name)
    }
}

enum class SettingKey {
    COOLIFY_INSTANCES,
    AUTH_TOKEN,
    USER,
    SESSION,
    IS_PREMIUM_USER,
    USER_PREMIUM_PLAN,
    THEME_MODE,
    CURRENT_TEAM
}