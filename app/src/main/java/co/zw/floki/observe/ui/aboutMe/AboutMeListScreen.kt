package co.zw.floki.observe.ui.aboutMe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import co.zw.floki.observe.data.me.AboutMe

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AboutMeListScreen(
    viewModel: AboutMeViewModel = viewModel(factory = AboutMeViewModelFactory())
) {
    val allAboutMe by viewModel.allAboutMe.collectAsState()
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    // Adaptive layout based on screen size
    val isLargeScreen = screenWidth >= 600.dp
    val horizontalPadding = if (isLargeScreen) 24.dp else 16.dp
    val gridSpacing = if (isLargeScreen) 20.dp else 16.dp

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "All About Me Entries",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.onBack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            if (allAboutMe.isNotEmpty()) {
                FloatingActionButton(
                    onClick = {
                        viewModel.updateCurrentAboutMe(AboutMe())
                        viewModel.navigateTo(AboutMeScreen.AboutMeEdit)
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add New Entry")
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (allAboutMe.isEmpty()) {
                EmptyAboutMeState(
                    onAddNew = {
                        viewModel.updateCurrentAboutMe(AboutMe())
                        viewModel.navigateTo(AboutMeScreen.AboutMeEdit)
                    },
                    isLargeScreen = isLargeScreen
                )
            } else {
                // Adaptive layout: Grid for large screens, List for small screens
                if (isLargeScreen) {
                    AboutMeGridLayout(
                        aboutMeList = allAboutMe,
                        onEditClick = { aboutMe ->
                            viewModel.updateCurrentAboutMe(aboutMe)
                            viewModel.navigateTo(AboutMeScreen.AboutMeEdit)
                        },
                        horizontalPadding = horizontalPadding,
                        gridSpacing = gridSpacing
                    )
                } else {
                    AboutMeListLayout(
                        aboutMeList = allAboutMe,
                        onEditClick = { aboutMe ->
                            viewModel.updateCurrentAboutMe(aboutMe)
                            viewModel.navigateTo(AboutMeScreen.AboutMeEdit)
                        },
                        horizontalPadding = horizontalPadding,
                        itemSpacing = gridSpacing
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutMeListLayout(
    aboutMeList: List<AboutMe>,
    onEditClick: (AboutMe) -> Unit,
    horizontalPadding: Dp,
    itemSpacing: Dp
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = horizontalPadding,
            vertical = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(itemSpacing)
    ) {
        items(aboutMeList, key = { it.id }) { aboutMe ->
            AboutMeDetailCard(
                aboutMe = aboutMe,
                onEditClick = { onEditClick(aboutMe) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutMeGridLayout(
    aboutMeList: List<AboutMe>,
    onEditClick: (AboutMe) -> Unit,
    horizontalPadding: Dp,
    gridSpacing: Dp
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 300.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = horizontalPadding,
            vertical = 16.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(gridSpacing),
        verticalArrangement = Arrangement.spacedBy(gridSpacing)
    ) {
        items(aboutMeList, key = { it.id }) { aboutMe ->
            AboutMeDetailCard(
                aboutMe = aboutMe,
                onEditClick = { onEditClick(aboutMe) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutMeDetailCard(
    aboutMe: AboutMe,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header with ID and Edit button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Entry #${aboutMe.id}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                FilledIconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(40.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit Entry",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // About Me Content
            Text(
                text = aboutMe.about,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.2
            )

            // Tags Section
            if (aboutMe.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Tags",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    aboutMe.tags.forEach { tag ->
                        SuggestionChip(
                            onClick = { },
                            label = {
                                Text(
                                    tag,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),

                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyAboutMeState(
    onAddNew: () -> Unit,
    isLargeScreen: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isLargeScreen) 48.dp else 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.SentimentSatisfied,
            contentDescription = "No Entries",
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "No About Me Entries",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Start documenting your thoughts, experiences, and personal insights. Create your first entry to begin your self-reflection journey.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.3
        )

        Spacer(modifier = Modifier.height(32.dp))

        FilledTonalButton(
            onClick = onAddNew,
            modifier = Modifier.height(54.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Create First Entry",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
private fun PreviewAboutMeListScreen_Phone() {
    MaterialTheme {
        AboutMeListScreen()
    }
}

@Preview(showBackground = true, device = "spec:width=673dp,height=841dp")
@Composable
private fun PreviewAboutMeListScreen_Foldable() {
    MaterialTheme {
        AboutMeListScreen()
    }
}

@Preview(showBackground = true, device = "spec:width=1280dp,height=800dp")
@Composable
private fun PreviewAboutMeListScreen_Tablet() {
    MaterialTheme {
        AboutMeListScreen()
    }
}