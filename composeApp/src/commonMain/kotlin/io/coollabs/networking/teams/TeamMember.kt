package io.coollabs.networking.teams

import kotlinx.serialization.Serializable

@Serializable
data class TeamMember(
    val id: String,
    val name: String,
    val email: String,
    val role: String? = null
)