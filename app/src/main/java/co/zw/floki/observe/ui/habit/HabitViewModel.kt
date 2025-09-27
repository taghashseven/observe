package co.zw.floki.observe.ui.habit

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import co.zw.floki.observe.App
import co.zw.floki.observe.data.habits.Routine
import co.zw.floki.observe.data.habits.RoutineDay
import co.zw.floki.observe.data.habits.RoutineDayRepository
import co.zw.floki.observe.data.habits.RoutineDayRepositoryImpl
import co.zw.floki.observe.data.habits.RoutineRepository
import co.zw.floki.observe.data.habits.RoutineRepositoryImpl
import co.zw.floki.observe.data.habits.mockRoutineDayRepository
import co.zw.floki.observe.data.habits.mockRoutineRepository
import co.zw.floki.observe.data.habits.sampleRoutines
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate


// Screen state for navigaion
enum class RoutineScreen {
    HomeScreen,
    RoutineListScreen,
    RoutineEditScreen,
    MyDayScreen,
    EditMyDayScreen,
    Calendar;

    // Define where back navigation should go for each screen
    fun getPreviousScreen(): RoutineScreen? {
        return when (this) {
            HomeScreen -> null // No back navigation from home
            RoutineListScreen -> HomeScreen
            RoutineEditScreen -> RoutineListScreen
            MyDayScreen -> HomeScreen
            EditMyDayScreen -> MyDayScreen
            Calendar -> HomeScreen
        }
    }
}

sealed class State {
    object Loading : State()
    data class Error(val message: String) : State()
    object Success : State()
}

data class RoutineState (
    val allRoutineState : State = State.Loading ,
    val eachRoutineLoading : Set<Routine> = emptySet() ,
    val eachRoutineError : Map<Routine , String> = emptyMap()  ,
)

data class RoutineDayState (
    val allRoutineDayState : State = State.Loading ,
    val eachRoutineDayLoading : Set<RoutineDay> = emptySet() ,
    val eachRoutineDayError : Map<RoutineDay , String> = emptyMap()  ,
)

data class HabitUiState(
    val routineState: RoutineState = RoutineState(),
    val routineDayState: RoutineDayState = RoutineDayState(),
    val screen: RoutineScreen = RoutineScreen.HomeScreen ,
    val todayDayState : State = State.Loading ,
    val currentSelectedDay  : RoutineDay? = null ,
)


class HabitViewModel(
    private val routineRepository: RoutineRepository,
    private val routineDayRepository: RoutineDayRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HabitUiState())
    val uiState = _uiState.asStateFlow()

    // routines
    val routines = routineRepository.getAll()
        .onEach {
            _uiState.update {
                it.copy(
                    routineState = it.routineState.copy(
                        allRoutineState = State.Success
                    )
                )
            }
        }
        .catch { e ->
            _uiState.update {
                it.copy(
                    routineState = it.routineState.copy(
                        allRoutineState = State.Error(e.message ?: "Unknown error")
                    )
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // selected day — always has a value (default = today)
    private val _currentSelectedDay = MutableStateFlow(RoutineDay(LocalDate.now()))
    val currentSelectedDay = _currentSelectedDay.asStateFlow()

    // all routine days
    val routineDays = routineDayRepository.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // fetch today from repo and update state
        viewModelScope.launch {
            routineDayRepository.getToday()
                .catch { e ->
                    _uiState.update {
                        it.copy(todayDayState = State.Error(e.message ?: "Failed to fetch today"))
                    }
                }
                .collect { today ->
                    _currentSelectedDay.value = today
                    _uiState.update {
                        it.copy(todayDayState = State.Success)
                    }
                    Log.d("my day testing " , today.toString())
                }
        }
    }

    // update selected day and persist it
    fun updateSelectedDay(routineDay: RoutineDay) {
        _currentSelectedDay.value = routineDay
        insertRoutineDay(routineDay)
    }

    // set only in-memory, without persistence
    fun setSelectedDay(routineDay: RoutineDay) {
        _currentSelectedDay.value = routineDay
    }

    // insert routine
    fun insertRoutine(routine: Routine) {
        _uiState.update {
            it.copy(
                routineState = it.routineState.copy(
                    eachRoutineLoading = it.routineState.eachRoutineLoading + routine
                )
            )
        }

        viewModelScope.launch {
            routineRepository.insert(routine)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            routineState = it.routineState.copy(
                                eachRoutineLoading = it.routineState.eachRoutineLoading - routine,
                                eachRoutineError = it.routineState.eachRoutineError - routine
                            )
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            routineState = it.routineState.copy(
                                eachRoutineLoading = it.routineState.eachRoutineLoading - routine,
                                eachRoutineError = it.routineState.eachRoutineError + (routine to "Unknown error")
                            )
                        )
                    }
                }
        }
    }

    // delete routine
    fun deleteRoutine(routine: Routine) {
        _uiState.update {
            it.copy(
                routineState = it.routineState.copy(
                    eachRoutineLoading = it.routineState.eachRoutineLoading + routine
                )
            )
        }

        viewModelScope.launch {
            routineRepository.delete(routine)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            routineState = it.routineState.copy(
                                eachRoutineLoading = it.routineState.eachRoutineLoading - routine,
                                eachRoutineError = it.routineState.eachRoutineError - routine
                            )
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            routineState = it.routineState.copy(
                                eachRoutineLoading = it.routineState.eachRoutineLoading - routine,
                                eachRoutineError = it.routineState.eachRoutineError + (routine to "Unknown error")
                            )
                        )
                    }
                }
        }
    }

    // insert routine day
    fun insertRoutineDay(routineDay: RoutineDay) {
        _uiState.update {
            it.copy(
                routineDayState = it.routineDayState.copy(
                    eachRoutineDayLoading = it.routineDayState.eachRoutineDayLoading + routineDay
                )
            )
        }

        viewModelScope.launch {
            routineDayRepository.insert(routineDay)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            routineDayState = it.routineDayState.copy(
                                eachRoutineDayLoading = it.routineDayState.eachRoutineDayLoading - routineDay,
                                eachRoutineDayError = it.routineDayState.eachRoutineDayError - routineDay
                            )
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            routineDayState = it.routineDayState.copy(
                                eachRoutineDayLoading = it.routineDayState.eachRoutineDayLoading - routineDay,
                                eachRoutineDayError = it.routineDayState.eachRoutineDayError + (routineDay to "Unknown error")
                            )
                        )
                    }
                }
        }
    }

    // delete routine day
    fun deleteRoutineDay(routineDay: RoutineDay) {
        _uiState.update {
            it.copy(
                routineDayState = it.routineDayState.copy(
                    eachRoutineDayLoading = it.routineDayState.eachRoutineDayLoading + routineDay
                )
            )
        }

        viewModelScope.launch {
            routineDayRepository.delete(routineDay)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            routineDayState = it.routineDayState.copy(
                                eachRoutineDayLoading = it.routineDayState.eachRoutineDayLoading - routineDay,
                                eachRoutineDayError = it.routineDayState.eachRoutineDayError - routineDay
                            )
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            routineDayState = it.routineDayState.copy(
                                eachRoutineDayLoading = it.routineDayState.eachRoutineDayLoading - routineDay,
                                eachRoutineDayError = it.routineDayState.eachRoutineDayError + (routineDay to "Unknown error")
                            )
                        )
                    }
                }
        }
    }

    // navigation stack
    private val navigationStack = mutableListOf(RoutineScreen.HomeScreen)

    fun navTo(screen: RoutineScreen) {
        navigationStack.add(screen)
        _uiState.update { it.copy(screen = screen) }
    }

    fun onBackButton() {
        if (navigationStack.size > 1) {
            navigationStack.drop(navigationStack.size - 1)
            _uiState.update { it.copy(screen = navigationStack.last()) }
        } else {
            val previousScreen = _uiState.value.screen.getPreviousScreen()
            previousScreen?.let {
                navigationStack.clear()
                navigationStack.add(it)
                _uiState.update { state -> state.copy(screen = it) }
            }
        }
        _uiState.update { it.copy(screen = RoutineScreen.HomeScreen ) }
    }
}


class HabitViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HabitViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")

            val routineRepository = RoutineRepositoryImpl(App.database.routineDao())
            val routineDayRepository = RoutineDayRepositoryImpl(App.database.routineDayDao())

            return HabitViewModel(
                routineRepository = routineRepository,
                routineDayRepository = routineDayRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

val mockHabitViewMode = HabitViewModel(
    routineRepository = mockRoutineRepository,
    routineDayRepository = mockRoutineDayRepository
)