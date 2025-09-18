package io.coollabs.screens.teams

import androidx.lifecycle.ViewModel
import androidx.paging.PagingData
import io.coollabs.networking.teams.TeamMember
import io.coollabs.screens.instances.CoolifyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class TeamMembersViewModel(
    private val teamsRepository: TeamsRepository = TeamsRepository(),
    private val coolifyRepository: CoolifyRepository = CoolifyRepository()
) : ViewModel() {

    fun getMembers(instanceId: String, teamId: String): Flow<PagingData<TeamMember>> {
        val instance = coolifyRepository.getInstance(instanceId)
        return if (instance != null) {
            teamsRepository.getTeamMembersPaging(instance, teamId)
        } else {
            flowOf(PagingData.empty())
        }
    }
}