package recursos.util.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import recursos.data.model.Resource
import recursos.data.repository.RecursosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RecursosViewModel : ViewModel() {
    private val repo = RecursosRepository()

    private val _resources = MutableStateFlow<List<Resource>>(emptyList())
    val resources: StateFlow<List<Resource>> = _resources

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadResources() {
        viewModelScope.launch {
            try {
                val resp = repo.getAll()
                if (resp.isSuccessful) {
                    _resources.value = resp.body() ?: emptyList()
                } else {
                    _error.value = "Error: ${resp.code()}"
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun addResource(resource: Resource, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val resp = repo.create(resource)
                onComplete(resp.isSuccessful)
                if (resp.isSuccessful) loadResources()
            } catch (e: Exception) {
                onComplete(false)
                _error.value = e.message
            }
        }
    }

    fun deleteResource(id: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val resp = repo.delete(id)
                onComplete(resp.isSuccessful)
                if (resp.isSuccessful) loadResources()
            } catch (e: Exception) {
                onComplete(false)
                _error.value = e.message
            }
        }
    }

    fun updateResource(id: String, resource: Resource, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val resp = repo.update(id, resource)
                onComplete(resp.isSuccessful)
                if (resp.isSuccessful) loadResources()
            } catch (e: Exception) {
                onComplete(false)
                _error.value = e.message
            }
        }
    }
}
