package io.coollabs.networking.teams

import kotlinx.serialization.Serializable

@Serializable
data class Team(
    val id: String,
    val name: String,
    val description: String? = null,
    val personalTeam: String? = null,
    val showBoarding: String? = null,
    val updatedAt: String? = null
)