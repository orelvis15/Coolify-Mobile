package io.coollabs.screens.teams

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.coollabs.networking.teams.Team
import io.coollabs.screens.instances.CoolifyRepository
import io.coollabs.storage.SettingStorage
import io.coollabs.storage.SettingKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TeamsListUiState(
    val teams: List<Team> = emptyList(),
    val currentTeam: Team? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class TeamsListViewModel(
    private val teamsRepository: TeamsRepository = TeamsRepository(),
    private val coolifyRepository: CoolifyRepository = CoolifyRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeamsListUiState())
    val uiState: StateFlow<TeamsListUiState> = _uiState.asStateFlow()

    fun loadTeams(instanceId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val instance = coolifyRepository.getInstance(instanceId)
            if (instance == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Instance not found"
                )
                return@launch
            }

            // Cargar current team desde storage primero
            val storedCurrentTeam = SettingStorage.getData<Team>(SettingKey.CURRENT_TEAM)

            // Obtener teams y current team en paralelo
            val teamsResult = teamsRepository.getTeams(instance)
            val currentTeamResult = teamsRepository.getCurrentTeam(instance)

            if (teamsResult.isSuccess) {
                val teams = teamsResult.getOrNull() ?: emptyList()
                var currentTeam = storedCurrentTeam

                // Actualizar current team si la request fue exitosa
                if (currentTeamResult.isSuccess) {
                    currentTeam = currentTeamResult.getOrNull()
                    if (currentTeam != null) {
                        SettingStorage.saveData(SettingKey.CURRENT_TEAM, currentTeam)
                    }
                }

                _uiState.value = _uiState.value.copy(
                    teams = teams,
                    currentTeam = currentTeam,
                    isLoading = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = teamsResult.exceptionOrNull()?.message ?: "Failed to load teams"
                )
            }
        }
    }

    fun refreshTeams(instanceId: String) {
        loadTeams(instanceId)
    }
}