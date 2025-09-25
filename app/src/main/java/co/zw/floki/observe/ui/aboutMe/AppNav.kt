package co.zw.floki.observe.ui.aboutMe

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AboutMeApp(
    viewModel: AboutMeViewModel = viewModel(factory = AboutMeViewModelFactory())
) {
    val uiState by viewModel.uiState.collectAsState()
    val allAboutMe by viewModel.allAboutMe.collectAsState(emptyList())

    BackHandler(uiState.screen != AboutMeScreen.Home) {
        viewModel.onBack()
    }

    when (uiState.screen) {
        AboutMeScreen.Home -> AboutMeHomeScreen(
           viewModel,
        )

        AboutMeScreen.AboutMeEdit -> AboutMeEditScreen(
             viewModel,
        )

        AboutMeScreen.AboutMeList -> AboutMeListScreen(
            viewModel,
        )
    }
}