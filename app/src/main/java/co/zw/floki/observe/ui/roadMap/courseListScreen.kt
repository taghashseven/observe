package co.zw.floki.observe.ui.roadMap

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.zw.floki.observe.data.roadMap.Course

// Course List Screen
@Composable
fun CourseListScreen(
    viewModel: RoadMapViewModel,
    onEditCourse: (Course?) -> Unit,
    onViewRoadmap: (Course) -> Unit
) {
    val courses by viewModel.allCourses.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    when (uiState.courseState.allCourses) {
        is State.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is State.Error -> {
            val error = (uiState.courseState.allCourses as State.Error).message
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Error loading courses: $error", color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { /* Retry logic */ }) {
                        Text("Retry")
                    }
                }
            }
        }
        is State.Success -> {
            Scaffold(
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = { onEditCourse(null) },
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Course")
                    }
                }
            ) { padding ->
                LazyColumn(modifier = Modifier.padding(padding)) {
                    items(courses) { course ->
                        val isLoading = uiState.courseState.eachCourseLoading.contains(course)
                        val error = uiState.courseState.eachCourseError[course]

                        CourseListItem(
                            course = course,
                            isLoading = isLoading,
                            error = error,
                            onEdit = { onEditCourse(course) },
                            onDelete = { viewModel.deleteCourse(course) },
                            onViewRoadmap = { onViewRoadmap(course) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CourseListItem(
    course: Course,
    isLoading: Boolean,
    error: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onViewRoadmap: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = course.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                if (course.description.isNotBlank()) {
                    Text(
                        text = course.description,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else if (error != null) {
                Icon(
                    Icons.Default.Error,
                    contentDescription = "Error",
                    tint = MaterialTheme.colorScheme.error
                )
            } else {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Course")
                }
                IconButton(onClick = onViewRoadmap) {
                    Icon(Icons.Default.Map, contentDescription = "View Roadmap")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Course")
                }
            }
        }
    }
}




@Preview
@Composable
private fun previewCourseListScreen() {
    CourseListScreen(
        viewModel = mockRoadMapViewModel,
        onEditCourse = {},
        onViewRoadmap = {}
    )
}


@Preview
@Composable
private fun previewListItem() {
    CourseListItem(
        course = Course(1, "Course 1", "Description 1", "Notes 1"),
        isLoading = false,
        error = null,
        onEdit = {},
        onDelete = {},
        onViewRoadmap = {}
    )
}





