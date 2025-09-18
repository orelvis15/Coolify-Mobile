package io.coollabs.screens.instances

import io.coollabs.networking.CoolifyHttpClient
import io.coollabs.storage.SettingKey
import io.coollabs.storage.SettingStorage
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

class CoolifyRepository {
    
    fun getInstances(): List<CoolifyInstance> {
        return SettingStorage.getData<List<CoolifyInstance>>(SettingKey.COOLIFY_INSTANCES) ?: emptyList()
    }
    
    suspend fun saveInstance(instance: CoolifyInstance): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentInstances = getInstances().toMutableList()
            
            // Remove existing instance with same ID if updating
            currentInstances.removeAll { it.id == instance.id }
            currentInstances.add(instance)
            
            SettingStorage.saveData(SettingKey.COOLIFY_INSTANCES, currentInstances)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun removeInstance(instanceId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentInstances = getInstances().toMutableList()
            currentInstances.removeAll { it.id == instanceId }
            SettingStorage.saveData(SettingKey.COOLIFY_INSTANCES, currentInstances)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun getInstance(instanceId: String): CoolifyInstance? {
        return getInstances().find { it.id == instanceId }
    }
    
    suspend fun checkHealth(instance: CoolifyInstance): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = CoolifyHttpClient.createClient(instance).get("/api/v1/health") {
                headers {
                    append("Authorization", "Bearer ${instance.token}")
                }
            }
            
            if (response.status == HttpStatusCode.OK) {
                Result.success(true)
            } else {
                Result.success(false)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getVersion(instance: CoolifyInstance): Result<String> = withContext(Dispatchers.IO) {
        try {
            val response = CoolifyHttpClient.createClient(instance).get("/api/v1/version") {
                headers {
                    append("Authorization", "Bearer ${instance.token}")
                }
            }
            
            if (response.status == HttpStatusCode.OK) {
                val versionResponse = response.body<String>()
                Result.success(versionResponse)
            } else {
                Result.failure(Exception("Failed to get version: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}