package co.zw.floki.observe.ui.habit

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import co.zw.floki.observe.App
import co.zw.floki.observe.data.habits.Routine
import co.zw.floki.observe.data.habits.RoutineRepository
import co.zw.floki.observe.data.habits.RoutineRepositoryImpl
import co.zw.floki.observe.data.habits.mockRoutineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RoutineUiState(
    val eachRoutineLoading : Set<Routine> = emptySet() ,
    val eachRoutineError : Map<Routine , String> = emptyMap() ,
    val allRoutinesState : State = State.Loading ,
    val screen: RoutineScreen = RoutineScreen.Home
)

sealed class State {
    object Loading : State()
    data class Error(val message: String) : State()
    object Success : State()
}

class RoutineViewModel(
    private val routineRepository: RoutineRepository
) : ViewModel(){

    private val _uiState = MutableStateFlow(RoutineUiState())
    val uiState : StateFlow<RoutineUiState> = _uiState.asStateFlow()

    private val _currentRoutine = MutableStateFlow<Routine>(Routine())
    val currentRoutine : StateFlow<Routine> = _currentRoutine.asStateFlow()

    val routines = routineRepository.getAll()
        .onEach {
            _uiState.value = _uiState.value.copy(allRoutinesState = State.Success)
        }
        .stateIn(
            scope = viewModelScope ,
            started = SharingStarted.Eagerly ,
            initialValue = emptyList()
        )

    fun setCurrentRoutine(routine : Routine){
        _currentRoutine.value = routine
    }


    fun insert(routine : Routine) {

        _currentRoutine.value = routine
        Log.d("RoutineViewModel", "Inserting routine: $routine")


        _uiState.value = _uiState.value.copy(
            eachRoutineLoading = _uiState.value.eachRoutineLoading + routine
        )
        viewModelScope.launch {
            routineRepository.insert(routine)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        eachRoutineError = _uiState.value.eachRoutineError - routine ,
                        eachRoutineLoading = _uiState.value.eachRoutineLoading - routine
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        eachRoutineError = _uiState.value.eachRoutineError + (routine to "Error"),
                        eachRoutineLoading = _uiState.value.eachRoutineLoading - routine
                    )
                }
        }
    }

    suspend fun delete(routine : Routine) {
        _uiState.value = _uiState.value.copy(
            eachRoutineLoading = _uiState.value.eachRoutineLoading + routine
        )
        routineRepository.delete(routine)
            .onSuccess {
                _uiState.value = _uiState.value.copy(
                    eachRoutineError = _uiState.value.eachRoutineError - routine ,
                    eachRoutineLoading = _uiState.value.eachRoutineLoading - routine
                )
            }
            .onFailure {
                _uiState.value = _uiState.value.copy(
                    eachRoutineError = _uiState.value.eachRoutineError + (routine to "Error"),
                    eachRoutineLoading = _uiState.value.eachRoutineLoading - routine
                )
            }
    }

    fun navigateTo(screen: RoutineScreen) {
        _uiState.value = _uiState.value.copy(screen = screen)
    }

}

class RoutineViewModelFactory() : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RoutineViewModel::class.java)) {
            val routineRepository = RoutineRepositoryImpl(App.database.routineDao())
            return RoutineViewModel(routineRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}


val mockRoutineViewModel = RoutineViewModel(
    mockRoutineRepository
)


