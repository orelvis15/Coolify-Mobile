package io.coollabs.screens.instances

import kotlinx.serialization.Serializable

@Serializable
data class CoolifyInstance(
    val id: String,
    val name: String,
    val url: String,
    val token: String
)

data class CoolifyInstanceWithStatus(
    val instance: CoolifyInstance,
    val status: InstanceStatus,
    val version: String? = null
)

enum class InstanceStatus {
    LOADING,
    HEALTHY,
    UNHEALTHY,
    ERROR
}