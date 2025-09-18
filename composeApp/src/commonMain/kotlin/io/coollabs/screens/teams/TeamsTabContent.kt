package io.coollabs.screens.teams

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

// Estados de navegación
sealed class TeamsNavigationState {
    object TeamsList : TeamsNavigationState()
    data class TeamDetail(val teamId: String) : TeamsNavigationState()
    data class TeamMembers(val teamId: String) : TeamsNavigationState()
}

@Composable
fun TeamsTabContent(
    instanceId: String,
    onNavigationStateChange: (TeamsNavigationState) -> Unit,
    onBackPressed: (() -> Unit) -> Unit, // Callback para setear el handler
    teamsViewModel: TeamsListViewModel = viewModel(),
    teamDetailViewModel: TeamDetailViewModel = viewModel(),
    teamMembersViewModel: TeamMembersViewModel = viewModel()
) {
    var navigationState by remember { mutableStateOf<TeamsNavigationState>(TeamsNavigationState.TeamsList) }

    // Estados de los ViewModels
    val teamsState by teamsViewModel.uiState.collectAsState()
    val teamDetailState by teamDetailViewModel.uiState.collectAsState()

    // Notificar cambios de estado al dashboard parent
    LaunchedEffect(navigationState) {
        onNavigationStateChange(navigationState)
    }

    // Cargar datos según el estado actual
    LaunchedEffect(instanceId, navigationState) {
        when (navigationState) {
            is TeamsNavigationState.TeamsList -> {
                teamsViewModel.loadTeams(instanceId)
            }
            is TeamsNavigationState.TeamDetail -> {
                val currentState = navigationState as TeamsNavigationState.TeamDetail
                teamDetailViewModel.loadTeam(instanceId, currentState.teamId)
            }
            is TeamsNavigationState.TeamMembers -> {
                // Los miembros se cargan con paging, no necesitamos trigger manual
            }
        }
    }

    // Función para manejar navegación hacia atrás
    val handleBackNavigation = {
        when (val currentState = navigationState) {
            is TeamsNavigationState.TeamDetail -> {
                teamDetailViewModel.clearState()
                navigationState = TeamsNavigationState.TeamsList
            }
            is TeamsNavigationState.TeamMembers -> {
                navigationState = TeamsNavigationState.TeamDetail(currentState.teamId)
            }
            else -> {}
        }
    }

    // Configurar el handler en el dashboard
    LaunchedEffect(Unit) {
        onBackPressed(handleBackNavigation)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (navigationState) {
            is TeamsNavigationState.TeamsList -> {
                TeamsListContent(
                    uiState = teamsState,
                    onTeamClick = { team ->
                        navigationState = TeamsNavigationState.TeamDetail(team.id)
                    },
                    onRefresh = { teamsViewModel.refreshTeams(instanceId) }
                )
            }

            is TeamsNavigationState.TeamDetail -> {
                val currentState = navigationState as TeamsNavigationState.TeamDetail
                TeamDetailContent(
                    uiState = teamDetailState,
                    onMembersClick = {
                        navigationState = TeamsNavigationState.TeamMembers(currentState.teamId)
                    }
                )
            }

            is TeamsNavigationState.TeamMembers -> {
                val currentState = navigationState as TeamsNavigationState.TeamMembers
                TeamMembersContent(
                    instanceId = instanceId,
                    teamId = currentState.teamId,
                    viewModel = teamMembersViewModel
                )
            }
        }
    }
}

// Función helper para obtener el título según el estado
fun getTeamsTitle(state: TeamsNavigationState, teamName: String?): String {
    return when (state) {
        is TeamsNavigationState.TeamsList -> "Teams"
        is TeamsNavigationState.TeamDetail -> "Team Details"
        is TeamsNavigationState.TeamMembers -> "Team Members"
    }
}

// Función helper para saber si mostrar botón atrás
fun shouldShowBackButton(state: TeamsNavigationState): Boolean {
    return state !is TeamsNavigationState.TeamsList
}

@Composable
fun ErrorCard(error: String, onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

@Composable
fun EmptyTeamsState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "No teams found",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "There are no teams configured for this instance",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EmptyMembersState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "No members found",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "This team doesn't have any members yet",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}