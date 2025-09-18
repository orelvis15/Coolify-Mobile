package io.coollabs.screens.instances

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class InstancesUiState(
    val instances: List<CoolifyInstanceWithStatus> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class InstancesViewModel(
    private val repository: CoolifyRepository = CoolifyRepository()
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(InstancesUiState())
    val uiState: StateFlow<InstancesUiState> = _uiState.asStateFlow()
    
    fun loadInstances() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val instances = repository.getInstances()
            val instancesWithStatus = instances.map { instance ->
                CoolifyInstanceWithStatus(
                    instance = instance,
                    status = InstanceStatus.LOADING
                )
            }
            
            _uiState.value = _uiState.value.copy(
                instances = instancesWithStatus,
                isLoading = false
            )
            
            // Check health status for each instance
            checkInstancesHealth(instancesWithStatus)
        }
    }
    
    private fun checkInstancesHealth(instances: List<CoolifyInstanceWithStatus>) {
        instances.forEach { instanceWithStatus ->
            viewModelScope.launch {
                val healthResult = repository.checkHealth(instanceWithStatus.instance)
                val versionResult = repository.getVersion(instanceWithStatus.instance)
                
                val updatedStatus = when {
                    healthResult.isSuccess && healthResult.getOrNull() == true -> InstanceStatus.HEALTHY
                    healthResult.isSuccess -> InstanceStatus.UNHEALTHY
                    else -> InstanceStatus.ERROR
                }
                
                val version = versionResult.getOrNull()
                
                updateInstanceStatus(instanceWithStatus.instance.id, updatedStatus, version)
            }
        }
    }
    
    private fun updateInstanceStatus(instanceId: String, status: InstanceStatus, version: String?) {
        val currentInstances = _uiState.value.instances
        val updatedInstances = currentInstances.map { instanceWithStatus ->
            if (instanceWithStatus.instance.id == instanceId) {
                instanceWithStatus.copy(status = status, version = version)
            } else {
                instanceWithStatus
            }
        }
        
        _uiState.value = _uiState.value.copy(instances = updatedInstances)
    }
    
    fun refreshInstances() {
        loadInstances()
    }
}