package co.zw.floki.observe

import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import co.zw.floki.observe.ui.aboutMe.AboutMeApp
import co.zw.floki.observe.ui.aboutMe.AboutMeHomeScreen
import co.zw.floki.observe.ui.aboutMe.AboutMeViewModel
import co.zw.floki.observe.ui.habit.DayTemplateViewModel
import co.zw.floki.observe.ui.habit.RoutineDayViewModel
import co.zw.floki.observe.ui.habit.RoutineNavigation
import co.zw.floki.observe.ui.habit.RoutineViewModel
import co.zw.floki.observe.ui.launcher.RoutineLauncherScreen
import co.zw.floki.observe.ui.permissions.PermissionManager
import co.zw.floki.observe.ui.test.TestAlarm
import co.zw.floki.observe.ui.thing.ThingsApp
import co.zw.floki.observe.ui.thing.ThingsViewModel

// Centralized routes
sealed class Screen(val route: String, val title: String) {
    object Home : Screen("home", "Floki Observe")
    object Routine : Screen("routine", "My Routine")
    object Things : Screen("things", "Things to Observe")
    object AboutMe : Screen("aboutMe", "About Me")
    object Test : Screen("test", "Test")

}

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    thingsViewModel: ThingsViewModel ,
    aboutMeViewModel: AboutMeViewModel ,
    routineViewModel: RoutineViewModel ,
    routineDayViewModel: RoutineDayViewModel ,
    dayTemplateViewModel: DayTemplateViewModel ,
    startDestination: String = Screen.Home.route
) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    PermissionManager("android.permission.POST_NOTIFICATIONS")

    if (currentRoute == Screen.Home.route) {
        // Only wrap home screen in Scaffold with navigation
        Scaffold(
            topBar = {
                HomeTopBar()
            },

        ) { innerPadding ->
            Home (
                modifier = modifier.padding(innerPadding),
                navigateTo = { route -> navController.navigate(route) }
            )
        }

    } else {
        // Other screens are displayed without Scaffold wrapper
        NavigationHost(
            navController = navController,
            thingsViewModel = thingsViewModel,
            aboutMeViewModel = aboutMeViewModel,
            routineViewModel = routineViewModel,
            dayViewModel = routineDayViewModel,
            modifier = modifier,
            dayTemplateViewModel = dayTemplateViewModel ,
            startDestination = startDestination
        )


    }


}

@Composable
fun NavigationHost(
    navController: NavHostController,
    thingsViewModel: ThingsViewModel,
    aboutMeViewModel: AboutMeViewModel,
    routineViewModel: RoutineViewModel,
    dayViewModel: RoutineDayViewModel,
    dayTemplateViewModel: DayTemplateViewModel,
    modifier: Modifier = Modifier ,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            Home { route -> navController.navigate(route) }
        }

        composable(Screen.Things.route) {
            ThingsApp(viewModel = thingsViewModel)
        }
        composable ( Screen.AboutMe.route ) {
            AboutMeApp(viewModel = aboutMeViewModel)
        }
        composable(Screen.Test.route) {
            RoutineLauncherScreen()
        }
        composable(Screen.Routine.route) {
            RoutineNavigation(
                viewModel = routineViewModel ,
                dayViewModel = dayViewModel ,
                dayTemplateViewModel = dayTemplateViewModel
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar() {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = "Floki Observe",
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}


@Composable
fun Home(
    modifier: Modifier = Modifier,
    navigateTo: (String) -> Unit
) {
    val items = listOf(
        "Routine" to Screen.Routine.route to Icons.Default.Checklist,
        "Things" to Screen.Things.route to Icons.Default.ViewList ,
        "About Me" to Screen.AboutMe.route to Icons.Default.Home ,
        "Test" to Screen.Test.route to Icons.Default.Home
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome to Floki Observe",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        items.forEach { (data, icon) ->
            val (label, route) = data
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable { navigateTo(route) },
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Navigate to $label",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Track your habits and observe important things in one place",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}
