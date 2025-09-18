package io.coollabs.screens.instances

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EditInstanceUiState(
    val name: String = "",
    val url: String = "",
    val token: String = "",
    val isLoading: Boolean = false,
    val isInstanceSaved: Boolean = false,
    val isInstanceDeleted: Boolean = false,
    val error: String? = null,
    val nameError: String? = null,
    val urlError: String? = null,
    val tokenError: String? = null
)

class EditInstanceViewModel(
    private val repository: CoolifyRepository = CoolifyRepository()
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(EditInstanceUiState())
    val uiState: StateFlow<EditInstanceUiState> = _uiState.asStateFlow()
    
    private var instanceId: String? = null
    
    fun loadInstance(id: String) {
        instanceId = id
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val instance = repository.getInstance(id)
            if (instance != null) {
                _uiState.value = _uiState.value.copy(
                    name = instance.name,
                    url = instance.url,
                    token = instance.token,
                    isLoading = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    error = "Instance not found",
                    isLoading = false
                )
            }
        }
    }
    
    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(
            name = name,
            nameError = null
        )
    }
    
    fun updateUrl(url: String) {
        _uiState.value = _uiState.value.copy(
            url = url,
            urlError = null,
            error = null
        )
    }
    
    fun updateToken(token: String) {
        _uiState.value = _uiState.value.copy(
            token = token,
            tokenError = null,
            error = null
        )
    }
    
    fun saveInstance() {
        if (!validateInput() || instanceId == null) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val instance = CoolifyInstance(
                id = instanceId!!,
                name = _uiState.value.name.trim(),
                url = _uiState.value.url.trim(),
                token = _uiState.value.token.trim()
            )
            
            // Test connection first
            val healthResult = repository.checkHealth(instance)
            
            if (healthResult.isSuccess && healthResult.getOrNull() == true) {
                // Save instance if health check passes
                val saveResult = repository.saveInstance(instance)
                if (saveResult.isSuccess) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isInstanceSaved = true
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Failed to save instance: ${saveResult.exceptionOrNull()?.message}"
                    )
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Cannot connect to Coolify instance. Please verify the URL and token are correct."
                )
            }
        }
    }
    
    fun deleteInstance() {
        if (instanceId == null) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val result = repository.removeInstance(instanceId!!)
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isInstanceDeleted = true
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to delete instance: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }
    
    private fun validateInput(): Boolean {
        var isValid = true
        val currentState = _uiState.value
        
        val urlError = when {
            currentState.url.isBlank() -> "URL is required"
            !isValidUrl(currentState.url) -> "Please enter a valid URL"
            else -> null
        }
        
        val tokenError = when {
            currentState.token.isBlank() -> "API token is required"
            currentState.token.length < 10 -> "Token appears to be too short"
            else -> null
        }
        
        if (urlError != null || tokenError != null) {
            isValid = false
        }
        
        _uiState.value = currentState.copy(
            urlError = urlError,
            tokenError = tokenError
        )
        
        return isValid
    }
    
    private fun isValidUrl(url: String): Boolean {
        return try {
            val trimmed = url.trim()
            trimmed.startsWith("http://") || trimmed.startsWith("https://")
        } catch (e: Exception) {
            false
        }
    }
}