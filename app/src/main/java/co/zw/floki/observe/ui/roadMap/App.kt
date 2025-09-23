package co.zw.floki.observe.ui.roadMap

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import co.zw.floki.observe.data.roadMap.Course
import co.zw.floki.observe.data.roadMap.mockCourseRepository
import co.zw.floki.observe.data.roadMap.mockRoadmapNodeRepository

// Main composable that handles navigation
@Composable
fun RoadmapApp(
    modifier: Modifier = Modifier,
    viewModel: RoadMapViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val currentScreen = uiState.roadmapNodeState.screen

    when (currentScreen) {
        RoadMapScreen.Home -> {
            CourseListScreen(
                viewModel = viewModel,
                onEditCourse = { course ->
                    if (course == null) {
                        viewModel.navigateTo(RoadMapScreen.EditCourseScreen)
                    } else {
                        // Store the course to edit and navigate
                        viewModel.navigateTo(RoadMapScreen.EditCourseScreen)
                    }
                },
                onViewRoadmap = { course ->
                    // Store the course to view and navigate
                    viewModel.navigateTo(RoadMapScreen.RenderRoadmapScreen)
                }
            )
        }
        RoadMapScreen.ListAllCourseScreen -> {
            // Similar to Home but might show all courses without hierarchy
            CourseListScreen(
                viewModel = viewModel,
                onEditCourse = { /* ... */ },
                onViewRoadmap = { /* ... */ }
            )
        }
        RoadMapScreen.EditCourseScreen -> {
            CourseEditScreen(
                course = null, // Would come from stored state
                onSave = { viewModel.insertCourse(it) },
                onCancel = { viewModel.navigateTo(RoadMapScreen.Home) }
            )
        }
        RoadMapScreen.RenderRoadmapScreen -> {
            RoadmapVisualizationScreen(
                course = Course(0, "Sample"), // Would come from stored state
                roadmapNodes = emptyList(), // Would come from viewModel
                onAddNode = {
                    viewModel.navigateTo(RoadMapScreen.EditRoadmapNodeScreen)
                },
                onEditNode = { /* ... */ }
            )
        }
        RoadMapScreen.EditRoadmapNodeScreen -> {
            Text("its note full ")
        }
    }
}

@Preview
@Composable
private fun prviewApp() {
    mockRoadMapViewModel.navigateTo(RoadMapScreen.ListAllCourseScreen)
    RoadmapApp(viewModel =mockRoadMapViewModel)
}