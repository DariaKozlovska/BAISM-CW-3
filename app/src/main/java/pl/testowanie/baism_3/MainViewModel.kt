package pl.testowanie.baism_3

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import pl.testowanie.baism_3.data.RmApi
import pl.testowanie.baism_3.data.RmCharacter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.util.Log

data class UiState(
    val loading: Boolean = false,
    val message: String = "Wybierz zapytanie, aby pobrać dane",
    val isError: Boolean = false,
    val characters: List<RmCharacter> = emptyList(),
    val selected: RmCharacter? = null,
    val requestedId: Int? = null
)

class MainViewModel : ViewModel() {
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    /** Przycisk 1: GET /api/character */
    fun loadAll() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, isError = false, message = "GET /api/character ...") }
            try {
                val list = withContext(Dispatchers.IO) { RmApi.getAll() }
                _state.update {
                    it.copy(
                        loading = false,
                        characters = list,
                        message = "Pobrano ${list.size} postaci"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RmApi", "Błąd pobierania listy", e)
                _state.update {
                    it.copy(
                        loading = false,
                        isError = true,
                        characters = emptyList(),
                        message = "Błąd: ${e.javaClass.simpleName}: ${e.message}"
                    )
                }
            }
        }
    }

    /** Przycisk 2: GET /api/character/{id} */
    fun loadById(id: Int) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    loading = true,
                    isError = false,
                    requestedId = id,
                    message = "GET /api/character/$id ..."
                )
            }
            try {
                val character = withContext(Dispatchers.IO) { RmApi.getById(id) }
                _state.update {
                    it.copy(loading = false, selected = character, message = "OK")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RmApi", "Błąd pobierania postaci", e)
                _state.update {
                    it.copy(
                        loading = false,
                        isError = true,
                        selected = null,
                        message = "Błąd: ${e.javaClass.simpleName}: ${e.message}"
                    )
                }
            }
        }
    }
}
