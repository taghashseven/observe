package co.zw.floki.observe.ui.roadMap

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.zw.floki.observe.data.roadMap.Course
import co.zw.floki.observe.data.roadMap.RoadmapNode
import co.zw.floki.observe.data.roadMap.courseListMock
import co.zw.floki.observe.data.roadMap.introProgrammingNodes


// Roadmap Visualization Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoadmapVisualizationScreen(
    course: Course,
    roadmapNodes: List<RoadmapNode>,
    onAddNode: (RoadmapNode?) -> Unit,
    onEditNode: (RoadmapNode) -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${course.title} Roadmap") },
                actions = {
                    IconButton(onClick = { onAddNode(null) }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Node")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { /* Export or share functionality */ },
                icon = { Icon(Icons.Default.Share, contentDescription = "Share") },
                text = { Text("Share Progress") }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            // This would be a more complex visualization in a real implementation
            Canvas(modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .horizontalScroll(rememberScrollState())) {
                // Draw the roadmap visualization
                drawRoadmapVisualization(roadmapNodes, size)
            }

            // Overlay nodes as interactive elements
            roadmapNodes.forEach { node ->
                NodeVisualization(
                    node = node,
                    onEdit = { onEditNode(node) },
                    modifier = Modifier.offset(x = node.position.x.dp, y = node.position.y.dp)
                )
            }
        }
    }
}


@Preview
@Composable
private fun PreviewRoadmapVisualisationScreen() {
        RoadmapVisualizationScreen(
            course = courseListMock[0],
            roadmapNodes = introProgrammingNodes ,
            onAddNode = { },
            onEditNode = { }
        )
}

// This would be a complex drawing function in a real implementation
private fun DrawScope.drawRoadmapVisualization(
    nodes: List<RoadmapNode>,
    size: androidx.compose.ui.geometry.Size
) {
    // Draw background
    drawRect(color = Color(0xFF87CEEB)) // Sky
    drawRect(
        color = Color(0xFF90EE90), // Ground
        topLeft = Offset(0f, size.height * 2 / 3),
        size = Size(size.width, size.height / 3)
    )

    // Draw a path/road
    val path = Path().apply {
        moveTo(size.width * 0.1f, (size.height * 2 / 3).toFloat())
        quadraticBezierTo(
            size.width * 0.3f, size.height * 0.5f,
            size.width * 0.5f, (size.height * 2 / 3).toFloat()
        )
        quadraticBezierTo(
            size.width * 0.7f, size.height * 0.8f,
            size.width * 0.9f, (size.height * 2 / 3).toFloat()
        )
    }
    drawPath(path = path, color = Color.Gray, style = Stroke(width = 20f))

    // Draw milestones
    nodes.forEachIndexed { index, node ->
        val x = size.width * (0.1f + index.toFloat() / (nodes.size - 1) * 0.8f)
        val y = size.height * 2 / 3

        when {
            node.dateCompleted != null -> {
                // Completed milestone
                drawCircle(
                    color = Color(0xFF8B4513),
                    center = Offset(x, y),
                    radius = 20f
                )
                drawCircle(
                    color = Color(0xFF00FF00),
                    center = Offset(x, y),
                    radius = 15f
                )
            }
            node.dateStated != null -> {
                // In-progress milestone
                drawCircle(color = Color.Yellow, center = Offset(x, y), radius = 20f)
                drawRect(
                    color = Color(0xFF654321),
                    topLeft = Offset(x - 15f, y - 5f),
                    size = Size(30f, 10f)
                )
            }
            else -> {
                // Not started milestone
                drawCircle(color = Color.LightGray, center = Offset(x, y), radius = 20f)
            }
        }
    }
}


@Composable
fun NodeVisualization(
    node: RoadmapNode,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.clickable { onEdit() }) {
        Card(
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .width(120.dp)
                    .padding(8.dp)
            ) {
                Text(
                    text = node.title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (node.dateCompleted != null) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        tint = Color.Green,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}


@Preview
@Composable
private fun PreviewNodeVisualisation() {
    NodeVisualization(
        node = introProgrammingNodes[0] ,
        onEdit = { }
    )
}

// Extension for positioning (would need to be calculated based on hierarchy)
data class Position(val x: Int, val y: Int)

val RoadmapNode.position: Position
    get() = Position(
        x = (this.id % 10 * 100).toInt(),
        y = (this.id / 10 * 100).toInt()
    )