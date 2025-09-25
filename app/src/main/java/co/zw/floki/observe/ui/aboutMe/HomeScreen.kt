package co.zw.floki.observe.ui.aboutMe

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import co.zw.floki.observe.data.me.AboutMe

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutMeHomeScreen(
    viewModel: AboutMeViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val allAboutMe by viewModel.allAboutMe.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("About Me") }
            )
        },
        floatingActionButton = {
            if (allAboutMe.isEmpty()) {
                FloatingActionButton(
                    onClick = { viewModel.navigateTo(AboutMeScreen.AboutMeEdit) }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add About Me")
                }
            }
        }
    ) { paddingValues ->
        when (val state = uiState.state.allAboutMeState) {
            is AboutMeState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is AboutMeState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Error loading data",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { /* Retry logic */ }) {
                            Text("Retry")
                        }
                    }
                }
            }
            is AboutMeState.Success -> {
                if (allAboutMe.isEmpty()) {
                    EmptyAboutMeScreen(
                        modifier = Modifier.padding(paddingValues),
                        onAddClick = { viewModel.navigateTo(AboutMeScreen.AboutMeEdit) }
                    )
                } else {
                    AboutMeListScreen(
                        modifier = Modifier.padding(paddingValues),
                        aboutMeList = allAboutMe,
                        onAboutMeClick = { aboutMe ->
                            viewModel.updateCurrentAboutMe(aboutMe)
                            viewModel.navigateTo(AboutMeScreen.AboutMeEdit)
                        },
                        onAddClick = { viewModel.navigateTo(AboutMeScreen.AboutMeEdit) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyAboutMeScreen(
    modifier: Modifier = Modifier,
    onAddClick: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "No About Me entries yet",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onAddClick) {
            Text("Add Your First Entry")
        }
    }
}

@Composable
private fun AboutMeListScreen(
    modifier: Modifier = Modifier,
    aboutMeList: List<AboutMe>,
    onAboutMeClick: (AboutMe) -> Unit,
    onAddClick: () -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(aboutMeList, key = { it.id }) { aboutMe ->
                AboutMeListItem(
                    aboutMe = aboutMe,
                    onClick = { onAboutMeClick(aboutMe) }
                )
            }
        }

        // Add button at bottom for existing entries
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add New") }
            )
        }
    }
}

@Composable
private fun AboutMeListItem(
    aboutMe: AboutMe,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = aboutMe.about.take(100) + if (aboutMe.about.length > 100) "..." else "",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3
            )

            if (aboutMe.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    aboutMe.tags.forEach { tag ->
                        AssistChip(
                            onClick = { },
                            label = { Text(tag, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun PreviewAboutMeHomeScreen() {
    AboutMeHomeScreen(
        viewModel = mockAboutMeViewModel
    )
}