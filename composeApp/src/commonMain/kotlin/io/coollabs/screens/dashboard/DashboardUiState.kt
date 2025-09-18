package io.coollabs.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.coollabs.screens.instances.CoolifyRepository
import io.coollabs.screens.teams.TeamsRepository
import io.coollabs.networking.teams.Team
import io.coollabs.storage.SettingStorage
import io.coollabs.storage.SettingKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardUiState(
    val currentTeam: Team? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class DashboardViewModel(
    private val teamsRepository: TeamsRepository = TeamsRepository(),
    private val coolifyRepository: CoolifyRepository = CoolifyRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun loadCurrentTeam(instanceId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            // Primero intentar cargar desde storage
            val storedTeam = SettingStorage.getData<Team>(SettingKey.CURRENT_TEAM)
            if (storedTeam != null) {
                _uiState.value = _uiState.value.copy(
                    currentTeam = storedTeam,
                    isLoading = false
                )
            }

            val instance = coolifyRepository.getInstance(instanceId)
            if (instance == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Instance not found"
                )
                return@launch
            }

            val result = teamsRepository.getCurrentTeam(instance)
            if (result.isSuccess) {
                val currentTeam = result.getOrNull()
                if (currentTeam != null) {
                    // Guardar en storage
                    SettingStorage.saveData(SettingKey.CURRENT_TEAM, currentTeam)
                    _uiState.value = _uiState.value.copy(
                        currentTeam = currentTeam,
                        isLoading = false
                    )
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Failed to load current team"
                )
            }
        }
    }
}