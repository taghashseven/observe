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


class HabitViewModel (
    private val routineRepository: RoutineRepository,
    private val routineDayRepository: RoutineDayRepository
): ViewModel() {

    private val _uiState = MutableStateFlow(HabitUiState())
    val uiState = _uiState.asStateFlow()

    //  routine
    val routines = routineRepository.getAll()
        .onEach {
            // remove error
            _uiState.value = _uiState.value.copy(
                routineState = _uiState.value.routineState.copy(
                    allRoutineState = State.Success ,
                )
            )
        }
        .catch {
            _uiState.value = _uiState.value.copy(
                routineState = _uiState.value.routineState.copy(
                    allRoutineState = State.Error(it.message ?: "Unknown error")
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // this needs error handling // please fix me
    private val _currentSelectedDay = MutableStateFlow<RoutineDay>(RoutineDay(LocalDate.now()))
    val currentSelectedDay = _currentSelectedDay.asStateFlow()

    // routine day
    val routineDays = routineDayRepository.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )


    val today: Flow<RoutineDay> = routineDayRepository.getToday()


    // insert routine
    fun insertRoutine(routine: Routine){

        // set this routine into loading state
        _uiState.value = _uiState.value.copy(
            routineState = _uiState.value.routineState.copy(
                eachRoutineLoading = _uiState.value.routineState.eachRoutineLoading + routine
            )
        )

        viewModelScope.launch {
            routineRepository.insert(routine)
                .onSuccess {
                    // handle success
                    _uiState.value = _uiState.value.copy(
                        routineState = _uiState.value.routineState.copy(
                            eachRoutineError = _uiState.value.routineState.eachRoutineError - routine ,
                            eachRoutineLoading = _uiState.value.routineState.eachRoutineLoading - routine
                        )
                    )
                }
                .onFailure {
                    // handle failure
                    _uiState.value = _uiState.value.copy(
                        routineState = _uiState.value.routineState.copy(
                            eachRoutineError = _uiState.value.routineState.eachRoutineError + (routine to "unknown error" ) ,
                            eachRoutineLoading = _uiState.value.routineState.eachRoutineLoading - routine
                        )
                    )
                }


        }
    }

    // delete routine
    fun deleteRoutine(routine: Routine){
        // set this routine into loading state
        _uiState.value = _uiState.value.copy(
            routineState = _uiState.value.routineState.copy(
                eachRoutineLoading = _uiState.value.routineState.eachRoutineLoading + routine
            )
        )

        viewModelScope.launch {
            routineRepository.delete(routine)
                .onSuccess {
                    // handle success
                    _uiState.value = _uiState.value.copy(
                        routineState = _uiState.value.routineState.copy(
                            eachRoutineError = _uiState.value.routineState.eachRoutineError - routine ,
                            eachRoutineLoading = _uiState.value.routineState.eachRoutineLoading - routine
                        )
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        routineState = _uiState.value.routineState.copy(
                            eachRoutineError = _uiState.value.routineState.eachRoutineError + (routine to "unknown error" ) ,
                            eachRoutineLoading = _uiState.value.routineState.eachRoutineLoading - routine
                        )
                    )
                }
        }
    }


    // insert routine day
   fun insertRoutineDay(routineDay: RoutineDay) {

       // set it to loading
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
                    // handle success
                    _uiState.update {
                        it.copy(
                            routineDayState = it.routineDayState.copy(
                                eachRoutineDayLoading = it.routineDayState.eachRoutineDayLoading - routineDay ,
                                eachRoutineDayError = it.routineDayState.eachRoutineDayError - routineDay
                            )
                        )
                    }
                }
                .onFailure {
                    // handle failure
                    _uiState.update {
                        it.copy(
                            routineDayState = it.routineDayState.copy(
                                eachRoutineDayLoading = it.routineDayState.eachRoutineDayLoading - routineDay ,
                                eachRoutineDayError = it.routineDayState.eachRoutineDayError + (routineDay to "unknown error")
                            )
                        )
                    }

                }
        }


    }

    // delete routine day
   fun deleteRoutineDay(routineDay: RoutineDay) {
       // loading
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
                                eachRoutineDayLoading = it.routineDayState.eachRoutineDayLoading - routineDay ,
                                eachRoutineDayError = it.routineDayState.eachRoutineDayError - routineDay
                            )
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            routineDayState = it.routineDayState.copy(
                                eachRoutineDayLoading = it.routineDayState.eachRoutineDayLoading - routineDay ,
                                eachRoutineDayError = it.routineDayState.eachRoutineDayError + (routineDay to "unknown error")
                            )
                        )
                    }
                }
        }
   }


    // on navback
    // Stack to maintain navigation history
    private val navigationStack = mutableListOf<RoutineScreen>().apply {
        add(RoutineScreen.HomeScreen) // Start with home screen
    }

    fun navTo(screen: RoutineScreen) {
        navigationStack.add(screen)
        _uiState.update {
            it.copy(screen = screen)
        }
    }

    fun onBackButton() {
        if (navigationStack.size > 1) {
            // Remove current screen
            navigationStack.removeAt(navigationStack.size - 1)
            // Go to previous screen
            val previousScreen = navigationStack.last()
            _uiState.update {
                it.copy(screen = previousScreen)
            }
        }
        else {
            // If only home screen remains, use the logical back navigation
            val currentScreen = _uiState.value.screen
            val previousScreen = currentScreen.getPreviousScreen()
            previousScreen?.let { screen ->
                navigationStack.clear()
                navigationStack.add(screen)
                _uiState.update {
                    it.copy(screen = screen)
                }
            }
        }
    }

    //
    fun setCurrentSelectedDay(routineDay: RoutineDay) {
        _currentSelectedDay.value = routineDay
    }

    // setup initial selected value
    init {
        viewModelScope.launch {
            // if routine table is empty enter some data
            _currentSelectedDay.value = routineDayRepository.getToday()
                .first()
        }
    }

    // there is need of error handing
    // update selected day
    fun updateSelectedDay(routineDay: RoutineDay) {
        _currentSelectedDay.value = routineDay
        // insert the day
        insertRoutineDay(routineDay)
    }

    fun setSelectedDay(routineDay: RoutineDay) {
        _currentSelectedDay.value = routineDay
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