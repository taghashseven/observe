package co.zw.floki.observe.ui.habit

import co.zw.floki.observe.data.habits.Routine


// HabitUiState.kt
data class HabitUiState(
    val routines: List<Routine> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentRoutine: Routine? = null
)

// Screen state for navigation
sealed class HabitScreen {
    object ListRoutines : HabitScreen()
    data class EditRoutine(val routine: Routine? = null) : HabitScreen()
}


