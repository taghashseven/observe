package co.zw.floki.observe.ui.habit

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import co.zw.floki.observe.App
import co.zw.floki.observe.data.habits.RoutineDay
import co.zw.floki.observe.data.habits.RoutineDayRepository
import co.zw.floki.observe.data.habits.RoutineDayRepositoryImpl
import co.zw.floki.observe.data.habits.mockRoutineDayRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RoutineDayUiState(
    val eachDayLoading: Set<RoutineDay> = emptySet(),
    val eachDayError: Map<RoutineDay, String> = emptyMap(),
    val allDaysState: State = State.Loading,
)

class RoutineDayViewModel(
    private val dayRepository: RoutineDayRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoutineDayUiState())
    val uiState: StateFlow<RoutineDayUiState> = _uiState.asStateFlow()

    private val _currentDay = MutableStateFlow(RoutineDay())
    val currentDay: StateFlow<RoutineDay> = _currentDay.asStateFlow()

    init {
        viewModelScope.launch {
            val today = dayRepository.getDay(java.time.LocalDate.now())
            if (today != null) {
                _currentDay.value = today
            }
        }
    }

    val routineDays = dayRepository.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    fun setCurrentDay(day: RoutineDay) {
        _currentDay.value = day
    }

    fun insert(day: RoutineDay) {
        Log.d("RoutineDayViewModel", "Inserting day: $day")
        _currentDay.value = day
        _uiState.value = _uiState.value.copy(
            eachDayLoading = _uiState.value.eachDayLoading + day
        )
        viewModelScope.launch {
            dayRepository.insert(day)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        eachDayError = _uiState.value.eachDayError - day,
                        eachDayLoading = _uiState.value.eachDayLoading - day
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        eachDayError = _uiState.value.eachDayError + (day to "Error"),
                        eachDayLoading = _uiState.value.eachDayLoading - day
                    )
                }
        }
    }

    suspend fun delete(day: RoutineDay) {
        _uiState.value = _uiState.value.copy(
            eachDayLoading = _uiState.value.eachDayLoading + day
        )
        dayRepository.delete(day)
            .onSuccess {
                _uiState.value = _uiState.value.copy(
                    eachDayError = _uiState.value.eachDayError - day,
                    eachDayLoading = _uiState.value.eachDayLoading - day
                )
            }
            .onFailure {
                _uiState.value = _uiState.value.copy(
                    eachDayError = _uiState.value.eachDayError + (day to "Error"),
                    eachDayLoading = _uiState.value.eachDayLoading - day
                )
            }
    }

}

class RoutineDayViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RoutineDayViewModel::class.java)) {
            val repository = RoutineDayRepositoryImpl(App.database.routineDayDao())
            return RoutineDayViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

val mockRoutineDayViewModel = RoutineDayViewModel(
    mockRoutineDayRepository
)
