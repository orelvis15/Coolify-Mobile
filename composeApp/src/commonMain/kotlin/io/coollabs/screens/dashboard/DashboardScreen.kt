package io.coollabs.screens.dashboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import io.coollabs.networking.teams.Team
import io.coollabs.screens.teams.TeamsNavigationState
import io.coollabs.screens.teams.TeamsTabContent
import io.coollabs.screens.teams.getTeamsTitle
import io.coollabs.screens.teams.shouldShowBackButton
import kotlinx.coroutines.launch

enum class DashboardTab {
    TEAMS
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun DashboardScreen(
    navController: NavHostController,
    instanceId: String?,
    viewModel: DashboardViewModel = viewModel()
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableStateOf(DashboardTab.TEAMS) }
    var teamsNavigationState by remember { mutableStateOf<TeamsNavigationState>(TeamsNavigationState.TeamsList) }
    val uiState by viewModel.uiState.collectAsState()

    if (instanceId == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Text("Instance not found")
        }
        return
    }

    LaunchedEffect(instanceId) {
        viewModel.loadCurrentTeam(instanceId)
    }

    var backPressHandler by remember { mutableStateOf<(() -> Unit)?>(null) }

    // Manejar botón atrás para teams navigation
    BackHandler(
        enabled = shouldShowBackButton(teamsNavigationState)
    ) {
        backPressHandler?.invoke()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                TeamsDrawerContent(
                    currentTeam = uiState.currentTeam,
                    onTeamsSelected = {
                        teamsNavigationState = TeamsNavigationState.TeamsList
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(getTeamsTitle(teamsNavigationState, null))
                            // Mostrar nombre del team actual solo cuando no estamos en drill-down
                            if (!shouldShowBackButton(teamsNavigationState)) {
                                uiState.currentTeam?.let { team ->
                                    Text(
                                        text = team.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        // Mostrar botón atrás cuando estamos en drill-down de teams
                        if (shouldShowBackButton(teamsNavigationState)) {
                            IconButton(
                                onClick = {
                                    backPressHandler?.invoke()
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        } else {
                            // Botón hamburguesa normal
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        if (drawerState.isClosed) {
                                            drawerState.open()
                                        } else {
                                            drawerState.close()
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Group, contentDescription = "Teams") },
                        label = { Text("Teams") },
                        selected = selectedTab == DashboardTab.TEAMS,
                        onClick = {
                            selectedTab = DashboardTab.TEAMS
                            teamsNavigationState = TeamsNavigationState.TeamsList
                        }
                    )
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                TeamsTabContent(
                    instanceId = instanceId,
                    onNavigationStateChange = { newState ->
                        teamsNavigationState = newState
                    },
                    onBackPressed = { handler ->
                        backPressHandler = handler
                    }
                )
            }
        }
    }
}

@Composable
fun TeamsDrawerContent(
    currentTeam: Team?,
    onTeamsSelected: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(280.dp)
            .padding(16.dp)
    ) {
        Text(
            text = "Teams",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        NavigationDrawerItem(
            label = { Text("Teams List") },
            selected = true,
            onClick = { onTeamsSelected() }
        )

        Spacer(modifier = Modifier.weight(1f))

        // Current team at bottom
        currentTeam?.let { team ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = "Current Team",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = team.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}