package co.zw.floki.observe.ui.thing


import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import co.zw.floki.observe.ui.thing.mockThingsViewModel

@Composable
fun ThingsApp(
    viewModel: ThingsViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val things by viewModel.allThings.collectAsState(emptyList())

    BackHandler( uiState.screen != ThingsScreen.Home) {
        viewModel.onBack()
    }

    when (uiState.screen) {
        ThingsScreen.Home -> HomeScreen(
            thingsViewModel = viewModel,
        )

        ThingsScreen.ThingsList -> ThingsListScreen(
            things = things,
            thingsState = uiState.thingsState,
            thingsViewModel = viewModel
        )

        ThingsScreen.ThingEditScreen -> ThingEditScreen(
            thingsViewModel = viewModel,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewThingsApp() {
    ThingsApp(mockThingsViewModel)
}

@Preview
@Composable
private fun PReviewThingsListScreen() {
    mockThingsViewModel.navigateTo(ThingsScreen.ThingsList)
    ThingsApp(mockThingsViewModel)
}