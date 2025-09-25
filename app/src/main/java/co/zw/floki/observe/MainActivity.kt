package co.zw.floki.observe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import co.zw.floki.observe.ui.aboutMe.AboutMeViewModel
import co.zw.floki.observe.ui.aboutMe.AboutMeViewModelFactory
import co.zw.floki.observe.ui.habit.HabitViewModel
import co.zw.floki.observe.ui.habit.HabitViewModelFactory
import co.zw.floki.observe.ui.roadMap.RoadMapViewModel
import co.zw.floki.observe.ui.roadMap.RoadMapViewModelFactory
import co.zw.floki.observe.ui.theme.ObserveTheme
import co.zw.floki.observe.ui.thing.ThingsViewModel
import co.zw.floki.observe.ui.thing.ThingsViewModelFactory

class MainActivity : ComponentActivity() {

    // habit view model
    private val habitViewModel: HabitViewModel by viewModels {
        HabitViewModelFactory()
    }
    private val thingsViewModel : ThingsViewModel by viewModels {
        ThingsViewModelFactory()
    }


    val roadMapViewModel : RoadMapViewModel by viewModels {
        RoadMapViewModelFactory()
    }

    private val aboutMeViewModel : AboutMeViewModel by viewModels {
        AboutMeViewModelFactory()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ObserveTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(
                        modifier = Modifier.padding(innerPadding),
                        routineViewModel = habitViewModel,
                        thingsViewModel = thingsViewModel ,
                        aboutMeViewModel = aboutMeViewModel
                    )
                }
            }
        }
    }
}
