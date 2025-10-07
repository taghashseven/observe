package co.zw.floki.observe.ui.thing

import android.content.Context
import android.net.Uri
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import co.zw.floki.observe.data.product.Thing
import co.zw.floki.observe.R
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

enum class ThingScreenMode {
    CREATE, EDIT, VIEW
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThingEditScreen(
    modifier: Modifier = Modifier,
    onEditThing: () -> Unit = {},
    thingsViewModel: ThingsViewModel
) {
    var mode by remember {
        mutableStateOf(ThingScreenMode.EDIT)
    }

    var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var isEditing by remember { mutableStateOf(mode != ThingScreenMode.VIEW) }

    val currentThing by thingsViewModel.currentThing.collectAsState()

    val scope = rememberCoroutineScope()

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents(),
    ) { uris: List<Uri>? ->
        uris?.let {
            selectedImageUris = selectedImageUris + it
        }
    }

    val context = LocalContext.current
    val photoFile: File = remember { createImageFile(context) }
    val photoUri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        photoFile
    )

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            selectedImageUris = selectedImageUris + photoUri
        }
    }

    val screenTitle = when {
        mode == ThingScreenMode.CREATE -> "Add New Thing"
        isEditing -> "Edit Thing"
        else -> "Thing Details"
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = screenTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        thingsViewModel.onBack()
                    }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    when {
                        isEditing -> {
                            IconButton(
                                onClick = {
                                    scope.launch(Dispatchers.IO) {
                                        val newImagePaths = mutableListOf<String>()
                                        selectedImageUris.forEach { uri ->
                                            val fileName = "${currentThing!!.name.replace(" ", "_")}_${System.currentTimeMillis()}"
                                            val dir = File(context.filesDir, "images")
                                            if (!dir.exists()) dir.mkdirs()
                                            val extension = context.contentResolver.getType(uri)?.let {
                                                MimeTypeMap.getSingleton().getExtensionFromMimeType(it)
                                            } ?: "jpg"
                                            val file = File(dir, "$fileName.$extension")
                                            Log.d("images files" , "$file")
                                            saveToFile(context, uri, file)
                                            newImagePaths.add(file.absolutePath)
                                        }

                                        val updatedThing = currentThing!!.copy(
                                            images = currentThing!!.images + newImagePaths
                                        )
                                        thingsViewModel.updateCurrentThing(updatedThing)
                                        thingsViewModel.insert(updatedThing)
                                    }
                                    mode = ThingScreenMode.VIEW
                                    isEditing = false
                                    selectedImageUris = emptyList()
                                },
                            ) {
                                Icon(
                                    Icons.Default.Save,
                                    contentDescription = "Save",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        mode == ThingScreenMode.VIEW -> {
                            IconButton(
                                onClick = {
                                    isEditing = true
                                    onEditThing()
                                }
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Form Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(16.dp),
                        clip = true
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    if (isEditing) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Name",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                            OutlinedTextField(
                                value = currentThing!!.name,
                                onValueChange = { thingsViewModel.updateCurrentThing(currentThing!!.copy(name = it)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = isEditing,
                                shape = RoundedCornerShape(12.dp),

                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Value",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                            OutlinedTextField(
                                value = currentThing!!.value.toString(),
                                onValueChange = {
                                    if (it.isEmpty() || it.matches(Regex("^\\d*(\\.\\d*)?$"))) {
                                        thingsViewModel.updateCurrentThing(currentThing!!.copy(value = it.toFloatOrNull() ?: 0f))
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal
                                ),
                                enabled = isEditing,
                                shape = RoundedCornerShape(12.dp),

                                leadingIcon = {
                                    Text(
                                        text = "$",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Description",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                            OutlinedTextField(
                                value = currentThing!!.description,
                                onValueChange = { thingsViewModel.updateCurrentThing(currentThing!!.copy(description = it)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                maxLines = 4,
                                enabled = isEditing,
                                shape = RoundedCornerShape(12.dp),

                            )
                        }
                    } else {
                        // View mode - display data as text
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            InfoRow(label = "Name", value = currentThing!!.name.ifEmpty { "Not specified" })
                            InfoRow(label = "Value", value = "$${currentThing!!.value}".ifEmpty { "Not specified" })
                            InfoRow(label = "Description", value = currentThing!!.description.ifEmpty { "No description" })
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Gallery Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(16.dp),
                        clip = true
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Images",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if ((currentThing!!.images.isNotEmpty() || selectedImageUris.isNotEmpty()) && isEditing) {
                            TextButton(
                                onClick = {
                                    // Clear selected images
                                    selectedImageUris = emptyList()
                                },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text("Clear All")
                            }
                        }
                    }

                    // Combined images from both saved and selected
                    val allImages = currentThing!!.images.map { it to true } +
                            selectedImageUris.map { it.toString() to false }

                    if (allImages.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            items(allImages) { (imagePath, isSaved) ->
                                ImageCard(
                                    imagePath = imagePath,
                                    isSaved = isSaved,
                                    isEditing = isEditing,
                                    onRemove = {
                                        if (isSaved) {
                                            // Remove saved image
                                            val updatedImages = currentThing!!.images.toMutableList()
                                            updatedImages.remove(imagePath)
                                            thingsViewModel.updateCurrentThing(
                                                currentThing!!.copy(images = updatedImages)
                                            )
                                        } else {
                                            // Remove selected image
                                            selectedImageUris = selectedImageUris.filter { it.toString() != imagePath }
                                        }
                                    }
                                )
                            }
                        }
                    } else {
                        GalleryPlaceholder()
                    }

                    // Add image buttons - only show in edit mode
                    if (isEditing) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Gallery button
                            FilledTonalButton(
                                onClick = { pickImageLauncher.launch("image/*") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.PhotoLibrary,
                                        contentDescription = "Add from gallery",
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Gallery")
                                }
                            }

                            // Camera button
                            FilledTonalButton(
                                onClick = { takePictureLauncher.launch(photoUri) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.PhotoCamera,
                                        contentDescription = "Take photo",
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Camera")
                                }
                            }
                        }

                        // Hint text
                        Text(
                            text = "Select multiple images from gallery",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ImageCard(
    imagePath: String,
    isSaved: Boolean,
    isEditing: Boolean,
    onRemove: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(140.dp)
    ) {
        Card(
            modifier = Modifier
                .size(140.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(12.dp)
                ),
            shape = RoundedCornerShape(12.dp)
        ) {
            val painter = if (isSaved) {
                rememberAsyncImagePainter(File(imagePath))
            } else {
                rememberAsyncImagePainter(Uri.parse(imagePath))
            }

            Image(
                painter = painter,
                contentDescription = "Thing image",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
        }

        // Remove button for edit mode
        if (isEditing) {
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(28.dp)
                    .offset(x = 8.dp, y = (-8).dp)
                    .background(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = CircleShape
                    )
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Remove image",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        // Badge for new images
        if (!isSaved && isEditing) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 8.dp, y = 8.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "New",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 4.dp)
        )
        Divider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
            thickness = 1.dp
        )
    }
}

@Composable
fun GalleryPlaceholder(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.AddPhotoAlternate,
                    contentDescription = "No images selected",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No images added yet",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Tap buttons below to add images",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

fun createImageFile(context: Context): File {
    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    val fileName = "IMG_$timestamp.jpg"
    return File(context.filesDir, fileName)
}

@Preview(showBackground = true)
@Composable
private fun PreviewThingEditScreenCreate() {
    ThingEditScreen(
        thingsViewModel = mockThingsViewModel
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewThingEditScreenEdit() {
    ThingEditScreen(
        thingsViewModel = mockThingsViewModel
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewThingEditScreenView() {
    ThingEditScreen(
        thingsViewModel = mockThingsViewModel,
    )
}

fun saveToFile(context: Context, uri: Uri, outPutFileName: File) {
    try {
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            outPutFileName.outputStream().use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
    } catch (e: Exception) {
        Log.e("ThingsViewModel", "Error saving image to file", e)
    }
}