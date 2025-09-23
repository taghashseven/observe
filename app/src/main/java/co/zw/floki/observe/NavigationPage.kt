package co.zw.floki.observe

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import co.zw.floki.observe.ui.habit.HabitViewModel
import co.zw.floki.observe.ui.habit.RoutineHomeScreen
import co.zw.floki.observe.ui.habit.RoutineNavApp
import co.zw.floki.observe.ui.habit.mockHabitViewMode
import co.zw.floki.observe.ui.theme.ObserveTheme


@Composable
fun AppNavigation(
    modifier: Modifier = Modifier ,
    routineViewModel: HabitViewModel
) {

    val navController = rememberNavController()


    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ){
        composable("home") {
            RoutineNavApp(
                routineViewModel = routineViewModel
            )
        }
    }
}

@Preview
@Composable
private fun PreviewAppNavigation() {
    ObserveTheme {
        AppNavigation(
            routineViewModel = mockHabitViewMode
        )
    }
}