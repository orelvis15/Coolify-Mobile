package io.coollabs.screens.teams

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import io.coollabs.networking.CoolifyHttpClient
import io.coollabs.networking.teams.Team
import io.coollabs.networking.teams.TeamMember
import io.coollabs.screens.instances.CoolifyInstance
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class TeamsRepository {

    suspend fun getTeams(instance: CoolifyInstance): Result<List<Team>> = withContext(Dispatchers.IO) {
        try {
            val response = CoolifyHttpClient.createClient(instance).get("/api/v1/teams") {
                headers {
                    append("Authorization", "Bearer ${instance.token}")
                }
            }

            if (response.status == HttpStatusCode.OK) {
                val teams = response.body<List<Team>>()
                Result.success(teams)
            } else {
                Result.failure(Exception("Failed to get teams: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTeam(instance: CoolifyInstance, teamId: String): Result<Team> = withContext(Dispatchers.IO) {
        try {
            val response = CoolifyHttpClient.createClient(instance).get("/api/v1/teams/$teamId") {
                headers {
                    append("Authorization", "Bearer ${instance.token}")
                }
            }

            if (response.status == HttpStatusCode.OK) {
                val team = response.body<Team>()
                Result.success(team)
            } else {
                Result.failure(Exception("Failed to get team: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentTeam(instance: CoolifyInstance): Result<Team> = withContext(Dispatchers.IO) {
        try {
            val response = CoolifyHttpClient.createClient(instance).get("/api/v1/teams/current") {
                headers {
                    append("Authorization", "Bearer ${instance.token}")
                }
            }

            if (response.status == HttpStatusCode.OK) {
                val team = response.body<Team>()
                Result.success(team)
            } else {
                Result.failure(Exception("Failed to get current team: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentTeamMembers(instance: CoolifyInstance): Result<List<TeamMember>> = withContext(Dispatchers.IO) {
        try {
            val response = CoolifyHttpClient.createClient(instance).get("/api/v1/team/members") {
                headers {
                    append("Authorization", "Bearer ${instance.token}")
                }
            }

            if (response.status == HttpStatusCode.OK) {
                val members = response.body<List<TeamMember>>()
                Result.success(members)
            } else {
                Result.failure(Exception("Failed to get current team members: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTeamMembers(instance: CoolifyInstance, teamId: String): Result<List<TeamMember>> = withContext(Dispatchers.IO) {
        try {
            val response = CoolifyHttpClient.createClient(instance).get("/api/v1/teams/$teamId/members") {
                headers {
                    append("Authorization", "Bearer ${instance.token}")
                }
            }

            if (response.status == HttpStatusCode.OK) {
                val members = response.body<List<TeamMember>>()
                Result.success(members)
            } else {
                Result.failure(Exception("Failed to get team members: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getTeamMembersPaging(instance: CoolifyInstance, teamId: String): Flow<PagingData<TeamMember>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                TeamMembersPagingSource(instance, teamId, this)
            }
        ).flow
    }
}

class TeamMembersPagingSource(
    private val instance: CoolifyInstance,
    private val teamId: String,
    private val repository: TeamsRepository
) : PagingSource<Int, TeamMember>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, TeamMember> {
        return try {
            val result = repository.getTeamMembers(instance, teamId)

            if (result.isSuccess) {
                val members = result.getOrNull() ?: emptyList()
                LoadResult.Page(
                    data = members,
                    prevKey = null,
                    nextKey = null
                )
            } else {
                LoadResult.Error(result.exceptionOrNull() ?: Exception("Unknown error"))
            }
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, TeamMember>): Int? {
        return null
    }
}