package co.zw.floki.observe.ui.habit

import androidx.activity.compose.BackHandler
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun RoutineNavApp(
    modifier: Modifier = Modifier ,
    routineViewModel: HabitViewModel ,
) {
    val screen = routineViewModel.uiState.collectAsState().value.screen

    BackHandler (screen != RoutineScreen.HomeScreen){
        routineViewModel.onBackButton()
    }

    when (screen) {
        RoutineScreen.HomeScreen -> RoutineHomeScreen(
            viewModel = routineViewModel,
            onNavigateToMyDay = { routineViewModel.navTo(RoutineScreen.MyDayScreen) },
            onNavigateToRoutines = { routineViewModel.navTo(RoutineScreen.RoutineListScreen) },
            onNavigateToCalendar = { routineViewModel.navTo(RoutineScreen.Calendar) }
        )
        RoutineScreen.RoutineListScreen -> RoutineListScreen(
            viewModel = routineViewModel,
            onEditRoutine = { routine ->
                routineViewModel.navTo(RoutineScreen.RoutineEditScreen)
            },
            onNavigateBack = { routineViewModel.navTo(RoutineScreen.HomeScreen) }
        )
        RoutineScreen.RoutineEditScreen -> RoutineEditScreen(
            viewModel = routineViewModel,
            onNavigateBack = { routineViewModel.navTo(RoutineScreen.RoutineListScreen) } ,
            onSaveComplete = {}  ,
            routineName = null
        )
        RoutineScreen.MyDayScreen -> MyDayScreen(
            viewModel = routineViewModel,
            onEditRoutines = {}
        )
        RoutineScreen.EditMyDayScreen -> {
            EditScreen(
                viewModel = routineViewModel,
                onBack = { routineViewModel.navTo(RoutineScreen.MyDayScreen) }
            )
        }
        RoutineScreen.Calendar -> {
            CalendarScreen(
                habitViewModel = routineViewModel)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RoutineNavAppPreview() {
    RoutineNavApp(
        routineViewModel = mockHabitViewMode
    )
}
