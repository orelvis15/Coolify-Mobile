package io.coollabs.screens.teams

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.coollabs.networking.teams.Team
import io.coollabs.screens.instances.CoolifyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TeamDetailUiState(
    val team: Team? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

class TeamDetailViewModel(
    private val teamsRepository: TeamsRepository = TeamsRepository(),
    private val coolifyRepository: CoolifyRepository = CoolifyRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeamDetailUiState())
    val uiState: StateFlow<TeamDetailUiState> = _uiState.asStateFlow()

    fun clearState() {
        _uiState.value = TeamDetailUiState()
    }

    fun loadTeam(instanceId: String, teamId: String) {

        viewModelScope.launch {
            val instance = coolifyRepository.getInstance(instanceId)
            if (instance == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Instance not found"
                )
                return@launch
            }

            val result = teamsRepository.getTeam(instance, teamId)
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    team = result.getOrNull(),
                    isLoading = false,
                    error = null
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Failed to load team",
                    team = null
                )
            }
        }
    }
}