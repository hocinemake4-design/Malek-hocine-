package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MemoryCategory
import com.example.data.MemoryEntity
import com.example.ui.CoupleUiState
import com.example.ui.CoupleViewModel
import com.example.ui.components.CoupleDatePickerDialog
import com.example.ui.components.MemoryPhoto
import com.example.util.DateFormatters
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemoryEditorScreen(
    existing: MemoryEntity?,
    uiState: CoupleUiState,
    viewModel: CoupleViewModel,
    onDismiss: () -> Unit,
    onSaved: (Long) -> Unit
) {
    BackHandler(onBack = onDismiss)

    val scope = rememberCoroutineScope()
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var story by remember(existing) { mutableStateOf(existing?.story.orEmpty()) }
    var location by remember(existing) { mutableStateOf(existing?.location.orEmpty()) }
    var dateMillis by remember(existing) { mutableLongStateOf(existing?.dateMillis ?: System.currentTimeMillis()) }
    var photoRef by remember(existing) { mutableStateOf(existing?.photoRef) }
    var category by remember(existing) {
        mutableStateOf(
            existing?.let { MemoryCategory.fromName(it.category) } ?: MemoryCategory.DAILY
        )
    }
    var authorSlot by remember(existing) { mutableIntStateOf(existing?.authorSlot ?: uiState.activePartnerSlot) }
    var titleError by remember { mutableStateOf(false) }
    var isCopyingPhoto by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isCopyingPhoto = true
            scope.launch {
                val result = viewModel.persistPickedPhoto(uri)
                result.onSuccess { path ->
                    photoRef = path
                }
                isCopyingPhoto = false
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("memory_editor_screen"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("editor_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_close)
                        )
                    }
                    Text(
                        text = if (existing == null) stringResource(R.string.editor_new_memory)
                        else stringResource(R.string.editor_edit_memory),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                TextButton(
                    onClick = {
                        val cleanTitle = title.trim()
                        if (cleanTitle.isEmpty()) {
                            titleError = true
                            return@TextButton
                        }
                        val entity = MemoryEntity(
                            id = existing?.id ?: 0L,
                            title = cleanTitle,
                            story = story.trim(),
                            location = location.trim(),
                            dateMillis = dateMillis,
                            photoRef = photoRef,
                            category = category.name,
                            authorSlot = authorSlot,
                            favorite = existing?.favorite ?: false,
                            createdAt = existing?.createdAt ?: System.currentTimeMillis()
                        )
                        viewModel.saveMemory(entity, onSaved = onSaved)
                    },
                    enabled = !isCopyingPhoto,
                    modifier = Modifier.testTag("editor_save_button")
                ) {
                    Text(
                        text = stringResource(R.string.editor_save),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Photo Picker Area
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(MaterialTheme.shapes.large)
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .clickable(enabled = !isCopyingPhoto) {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("editor_photo_picker"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoRef != null) {
                            MemoryPhoto(
                                photoRef = photoRef,
                                contentDescription = title,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.editor_change_photo),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.editor_pick_photo),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        if (isCopyingPhoto) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            if (titleError && it.isNotBlank()) titleError = false
                        },
                        label = { Text(stringResource(R.string.editor_title_label)) },
                        placeholder = { Text(stringResource(R.string.editor_title_placeholder)) },
                        isError = titleError,
                        supportingText = if (titleError) {
                            { Text(stringResource(R.string.editor_error_title_required)) }
                        } else null,
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_title_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it },
                            label = { Text(stringResource(R.string.editor_location_label)) },
                            placeholder = { Text(stringResource(R.string.editor_location_placeholder)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Surface(
                        onClick = { showDatePicker = true },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_date_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.editor_date_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = DateFormatters.formatLongDate(dateMillis),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.editor_category_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MemoryCategory.entries.forEach { item ->
                                FilterChip(
                                    selected = category == item,
                                    onClick = { category = item },
                                    label = { Text(stringResource(item.labelRes)) },
                                    shape = RoundedCornerShape(50)
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.editor_author_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 2).forEach { slot ->
                                FilterChip(
                                    selected = authorSlot == slot,
                                    onClick = { authorSlot = slot },
                                    label = { Text(uiState.partnerName(slot)) },
                                    shape = RoundedCornerShape(50)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = story,
                        onValueChange = { story = it },
                        label = { Text(stringResource(R.string.editor_story_label)) },
                        placeholder = { Text(stringResource(R.string.editor_story_placeholder)) },
                        minLines = 4,
                        maxLines = 8,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_story_input")
                    )

                    Button(
                        onClick = {
                            val cleanTitle = title.trim()
                            if (cleanTitle.isEmpty()) {
                                titleError = true
                                return@Button
                            }
                            val entity = MemoryEntity(
                                id = existing?.id ?: 0L,
                                title = cleanTitle,
                                story = story.trim(),
                                location = location.trim(),
                                dateMillis = dateMillis,
                                photoRef = photoRef,
                                category = category.name,
                                authorSlot = authorSlot,
                                favorite = existing?.favorite ?: false,
                                createdAt = existing?.createdAt ?: System.currentTimeMillis()
                            )
                            viewModel.saveMemory(entity, onSaved = onSaved)
                        },
                        enabled = !isCopyingPhoto,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("editor_submit_button")
                    ) {
                        Text(
                            text = stringResource(R.string.editor_save),
                            style = MaterialTheme.typography.titleSmall
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showDatePicker) {
        CoupleDatePickerDialog(
            initialMillis = dateMillis,
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                dateMillis = it
                showDatePicker = false
            }
        )
    }
}
