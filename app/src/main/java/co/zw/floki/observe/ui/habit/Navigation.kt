package co.zw.floki.observe.ui.habit

import androidx.activity.compose.BackHandler
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import co.zw.floki.observe.data.habits.DayTemplate
import co.zw.floki.observe.data.habits.mockRoutineDayRepository
import co.zw.floki.observe.data.habits.mockRoutineRepository
import java.time.LocalDate

enum class RoutineScreen {
    Home ,
    RoutineList ,
    RoutineEdit ,
    DayCalendar ,
    DayView ,
    DayTemplateEdit ,
    TemplateList ,
    EditDay ,
    Settings ,

}

// In your main navigation setup
@Composable
fun RoutineNavigation(
    viewModel: RoutineViewModel ,
    dayViewModel: RoutineDayViewModel ,
    dayTemplateViewModel : DayTemplateViewModel
) {

    val screen = viewModel.uiState.collectAsState().value.screen

    BackHandler (
        enabled = screen != RoutineScreen.Home
    ){
        viewModel.navigateTo(RoutineScreen.Home)
    }

    when (screen) {
        RoutineScreen.Home -> {
            HomeScreen(
                onNavigateToRoutines = {
                    viewModel.navigateTo(RoutineScreen.RoutineList)
                } ,
                onNavigateToCalendar = {
                    viewModel.navigateTo(RoutineScreen.DayCalendar)
                } ,
                onNavigateToAddRoutine = {
                    viewModel.navigateTo(RoutineScreen.RoutineEdit)
                } ,
                onNavigateToToday = {
                    viewModel.navigateTo(RoutineScreen.DayCalendar)
                } ,
                routineViewModel = viewModel ,
                routineDayViewModel = dayViewModel
            )

        }
        RoutineScreen.RoutineList -> {
            RoutineListScreen(
               onEditRoutine = {
                   viewModel.navigateTo(RoutineScreen.RoutineEdit)
               } ,
                viewModel = viewModel
            )
        }
        RoutineScreen.RoutineEdit -> {
            RoutineEditScreen(
                viewModel = viewModel ,

            )
        }
        RoutineScreen.DayCalendar -> {
            CalendarScreen(
                routineViewModel = viewModel,
                routineDayViewModel = dayViewModel ,
            )
        }

        RoutineScreen.DayView -> {
            DayViewScreen(
                onBack = {} ,
                onEditDay = {
                    viewModel.navigateTo(RoutineScreen.RoutineEdit)
                } ,
                routineDayViewModel = dayViewModel ,
                routineViewModel = viewModel ,
            )
        }
        RoutineScreen.DayTemplateEdit -> {
            DayTemplateEditScreen(
                templateName = null ,
                onBack = {
                    viewModel.navigateTo(RoutineScreen.TemplateList)
                } ,
                onSave = {
                    viewModel.navigateTo(RoutineScreen.TemplateList)
                } ,
                viewModel = dayTemplateViewModel ,
                routineViewModel = viewModel
            )
        }
        RoutineScreen.TemplateList -> {
            TemplateList(
                modifier = Modifier,
                templateViewModel = dayTemplateViewModel ,
                navigator = viewModel::navigateTo ,
                onAddNewTemplate = {
                    dayTemplateViewModel.setCurrentTemplate(DayTemplate())
                    viewModel.navigateTo(RoutineScreen.DayTemplateEdit)
                }
            )
        }

        RoutineScreen.EditDay -> {
           DayEdit(
               routineDayViewModel = dayViewModel ,
               routineViewModel = viewModel ,
               dayTemplateViewModel = dayTemplateViewModel
           )
        }

        RoutineScreen.Settings -> {
            SettingsPage()
        }
    }
    }



