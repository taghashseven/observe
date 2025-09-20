package co.zw.floki.observe.ui.habit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.zw.floki.observe.data.habits.Routine
import co.zw.floki.observe.data.habits.RoutineDay
import co.zw.floki.observe.data.habits.RoutineDayRepository
import co.zw.floki.observe.data.habits.RoutineRepository
import co.zw.floki.observe.data.habits.mockRoutineDayRepository
import co.zw.floki.observe.data.habits.mockRoutineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HabitViewModel (
    private val routineRepository: RoutineRepository,
    private val routineDayRepository: RoutineDayRepository
): ViewModel() {

    private val _uiState = MutableStateFlow(HabitUiState())
    val uiState = _uiState.asStateFlow()

    //  routine
    val routines = routineRepository.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // routine day
    val routineDays = routineDayRepository.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // insert routine
    fun insertRoutine(routine: Routine){
        viewModelScope.launch {
            routineRepository.insert(routine)
                .onSuccess {
                    // handle success
                }
                .onFailure {
                    // handle failure
                }
        }
    }

    // delete routine
    fun deleteRoutine(name: String){
        viewModelScope.launch {
            routineRepository.delete(name)
                .onSuccess {
                    // handle success
                }
                .onFailure {
                    // handle failure
                }
        }
    }


    // insert routine day
   fun insertRoutineDay(routineDay: RoutineDay) {
        viewModelScope.launch {
            routineDayRepository.insert(routineDay)
                .onSuccess {
                    // handle success
                }
                .onFailure {
                    // handle failure
                }
        }


    }

    // delete routine day
   fun deleteRoutineDay(routineDay: RoutineDay) {

        viewModelScope.launch {
            routineDayRepository.delete(routineDay)
                .onSuccess {
                    // handle success
                }
                .onFailure {
                    // handle failure
                }
        }


   }


}

val mockHabitViewMode = HabitViewModel(
    routineRepository = mockRoutineRepository,
    routineDayRepository = mockRoutineDayRepository
)