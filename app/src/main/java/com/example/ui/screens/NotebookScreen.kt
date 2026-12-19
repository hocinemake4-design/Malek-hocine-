package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LoveNoteEntity
import com.example.data.MilestoneEntity
import com.example.data.WishCategory
import com.example.data.WishEntity
import com.example.ui.CoupleUiState
import com.example.ui.NotebookTab
import com.example.ui.components.AuthorBadge
import com.example.ui.components.CoupleDatePickerDialog
import com.example.ui.components.EmptyStateCard
import com.example.util.DateFormatters

@Composable
fun NotebookScreen(
    uiState: CoupleUiState,
    onSelectTab: (NotebookTab) -> Unit,
    onEditNote: (LoveNoteEntity) -> Unit,
    onTogglePinNote: (LoveNoteEntity) -> Unit,
    onLikeNote: (LoveNoteEntity) -> Unit,
    onDeleteNote: (LoveNoteEntity) -> Unit,
    onEditMilestone: (MilestoneEntity) -> Unit,
    onDeleteMilestone: (MilestoneEntity) -> Unit,
    onToggleWish: (WishEntity) -> Unit,
    onDeleteWish: (WishEntity) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(top = contentPadding.calculateTopPadding())
        ) {
            Text(
                text = stringResource(R.string.notebook_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp)
            )

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                val tabs = NotebookTab.entries
                tabs.forEachIndexed { index, tab ->
                    val label = when (tab) {
                        NotebookTab.NOTES -> stringResource(R.string.notebook_tab_notes)
                        NotebookTab.MILESTONES -> stringResource(R.string.notebook_tab_milestones)
                        NotebookTab.WISHES -> stringResource(R.string.notebook_tab_wishes)
                    }
                    SegmentedButton(
                        selected = uiState.selectedNotebookTab == tab,
                        onClick = { onSelectTab(tab) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("notebook_tab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedContent(
                targetState = uiState.selectedNotebookTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "notebook_tab_content",
                modifier = Modifier.weight(1f)
            ) { tab ->
                when (tab) {
                    NotebookTab.NOTES -> LoveNotesList(
                        notes = uiState.loveNotes,
                        uiState = uiState,
                        contentPadding = contentPadding,
                        onEdit = onEditNote,
                        onTogglePin = onTogglePinNote,
                        onLike = onLikeNote,
                        onDelete = onDeleteNote
                    )
                    NotebookTab.MILESTONES -> MilestonesList(
                        milestones = uiState.milestones,
                        contentPadding = contentPadding,
                        onEdit = onEditMilestone,
                        onDelete = onDeleteMilestone
                    )
                    NotebookTab.WISHES -> WishesList(
                        wishes = uiState.wishes,
                        uiState = uiState,
                        contentPadding = contentPadding,
                        onToggle = onToggleWish,
                        onDelete = onDeleteWish
                    )
                }
            }
        }
    }
}

@Composable
private fun LoveNotesList(
    notes: List<LoveNoteEntity>,
    uiState: CoupleUiState,
    contentPadding: PaddingValues,
    onEdit: (LoveNoteEntity) -> Unit,
    onTogglePin: (LoveNoteEntity) -> Unit,
    onLike: (LoveNoteEntity) -> Unit,
    onDelete: (LoveNoteEntity) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (notes.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.MailOutline,
                    title = stringResource(R.string.note_empty_title),
                    subtitle = stringResource(R.string.note_empty_subtitle)
                )
            }
        } else {
            items(items = notes, key = { it.id }) { note ->
                val cardBg = if (note.pinned) {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
                Surface(
                    color = cardBg,
                    shape = MaterialTheme.shapes.large,
                    tonalElevation = 1.dp,
                    shadowElevation = if (note.pinned) 2.dp else 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("love_note_card_${note.id}")
                ) {
                    Column(modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AuthorBadge(
                                    name = uiState.partnerName(note.authorSlot),
                                    slot = note.authorSlot
                                )
                                if (note.pinned) {
                                    Text(
                                        text = stringResource(R.string.note_pinned),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onTogglePin(note) }) {
                                    Icon(
                                        imageVector = if (note.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                        contentDescription = stringResource(R.string.note_pin_cd),
                                        tint = if (note.pinned) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                IconButton(onClick = { onEdit(note) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = stringResource(R.string.cd_edit),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = note.content,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = DateFormatters.formatShortDate(note.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { onLike(note) }) {
                                    Icon(
                                        imageVector = if (note.likesCount > 0) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "${note.likesCount}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { onDelete(note) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_delete),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MilestonesList(
    milestones: List<MilestoneEntity>,
    contentPadding: PaddingValues,
    onEdit: (MilestoneEntity) -> Unit,
    onDelete: (MilestoneEntity) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (milestones.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.CalendarToday,
                    title = stringResource(R.string.milestone_empty_title),
                    subtitle = stringResource(R.string.milestone_empty_subtitle)
                )
            }
        } else {
            items(items = milestones, key = { it.id }) { milestone ->
                val delta = DateFormatters.milestoneDayDelta(milestone.dateMillis, milestone.recurringYearly)
                val countdownText = when {
                    delta == 0 -> stringResource(R.string.milestone_today)
                    delta == 1 -> stringResource(R.string.milestone_day_left)
                    delta > 1 -> stringResource(R.string.milestone_days_left, delta)
                    delta == -1 -> stringResource(R.string.milestone_yesterday)
                    else -> stringResource(R.string.milestone_days_ago, DateFormatters.formatAbsoluteDelta(delta))
                }
                val isUpcoming = delta >= 0
                val icon = when (milestone.iconKey) {
                    "plane" -> Icons.Outlined.Flight
                    "home" -> Icons.Outlined.Home
                    "cake" -> Icons.Outlined.Celebration
                    "star" -> Icons.Outlined.StarOutline
                    else -> Icons.Filled.Favorite
                }

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEdit(milestone) }
                        .testTag("milestone_card_${milestone.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isUpcoming) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isUpcoming) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = milestone.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (milestone.recurringYearly) {
                                    "${DateFormatters.formatDayMonth(milestone.dateMillis)} • ${stringResource(R.string.milestone_recurring)}"
                                } else {
                                    DateFormatters.formatLongDate(milestone.dateMillis)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = if (isUpcoming) MaterialTheme.colorScheme.tertiaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = countdownText,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isUpcoming) MaterialTheme.colorScheme.onTertiaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        IconButton(onClick = { onDelete(milestone) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WishesList(
    wishes: List<WishEntity>,
    uiState: CoupleUiState,
    contentPadding: PaddingValues,
    onToggle: (WishEntity) -> Unit,
    onDelete: (WishEntity) -> Unit
) {
    val total = wishes.size
    val done = uiState.completedWishesCount
    val progress = if (total == 0) 0f else done.toFloat() / total.toFloat()

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (total > 0) {
            item(key = "progress") {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.notebook_tab_wishes),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = stringResource(R.string.wish_progress, done, total),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }
        }

        if (wishes.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.Checklist,
                    title = stringResource(R.string.wish_empty_title),
                    subtitle = stringResource(R.string.wish_empty_subtitle)
                )
            }
        } else {
            items(items = wishes, key = { it.id }) { wish ->
                val cat = WishCategory.fromName(wish.category)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(wish) }
                        .testTag("wish_item_${wish.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onToggle(wish) }) {
                            Icon(
                                imageVector = if (wish.completed) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (wish.completed) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = wish.title,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    textDecoration = if (wish.completed) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (wish.completed) MaterialTheme.colorScheme.onSurfaceVariant
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${stringResource(cat.labelRes)} • ${uiState.partnerName(wish.addedBySlot)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDelete(wish) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LoveNoteEditorDialog(
    existing: LoveNoteEntity?,
    uiState: CoupleUiState,
    onDismiss: () -> Unit,
    onSave: (LoveNoteEntity) -> Unit
) {
    var content by remember(existing) { mutableStateOf(existing?.content.orEmpty()) }
    var authorSlot by remember(existing) { mutableIntStateOf(existing?.authorSlot ?: uiState.activePartnerSlot) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) stringResource(R.string.note_add)
                else stringResource(R.string.note_edit),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text(stringResource(R.string.note_placeholder)) },
                    minLines = 3,
                    maxLines = 6,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("love_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = content.trim()
                    if (clean.isNotEmpty()) {
                        onSave(
                            LoveNoteEntity(
                                id = existing?.id ?: 0L,
                                authorSlot = authorSlot,
                                content = clean,
                                pinned = existing?.pinned ?: false,
                                likesCount = existing?.likesCount ?: 0,
                                createdAt = existing?.createdAt ?: System.currentTimeMillis()
                            )
                        )
                    }
                },
                enabled = content.isNotBlank()
            ) {
                Text(stringResource(R.string.editor_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.editor_cancel))
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MilestoneEditorDialog(
    existing: MilestoneEntity?,
    onDismiss: () -> Unit,
    onSave: (MilestoneEntity) -> Unit
) {
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var dateMillis by remember(existing) { mutableLongStateOf(existing?.dateMillis ?: System.currentTimeMillis()) }
    var recurring by remember(existing) { mutableStateOf(existing?.recurringYearly ?: false) }
    var iconKey by remember(existing) { mutableStateOf(existing?.iconKey ?: "heart") }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.milestone_add),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.milestone_title_label)) },
                    placeholder = { Text(stringResource(R.string.milestone_title_placeholder)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    onClick = { showDatePicker = true },
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(DateFormatters.formatLongDate(dateMillis))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.milestone_recurring),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(checked = recurring, onCheckedChange = { recurring = it })
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "heart" to Icons.Filled.Favorite,
                        "plane" to Icons.Outlined.Flight,
                        "home" to Icons.Outlined.Home,
                        "cake" to Icons.Outlined.Celebration,
                        "star" to Icons.Outlined.StarOutline
                    ).forEach { (key, icon) ->
                        FilterChip(
                            selected = iconKey == key,
                            onClick = { iconKey = key },
                            label = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = key,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = title.trim()
                    if (clean.isNotEmpty()) {
                        onSave(
                            MilestoneEntity(
                                id = existing?.id ?: 0L,
                                title = clean,
                                dateMillis = dateMillis,
                                recurringYearly = recurring,
                                iconKey = iconKey,
                                createdAt = existing?.createdAt ?: System.currentTimeMillis()
                            )
                        )
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text(stringResource(R.string.editor_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.editor_cancel))
            }
        }
    )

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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WishEditorDialog(
    uiState: CoupleUiState,
    onDismiss: () -> Unit,
    onSave: (String, WishCategory, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(WishCategory.TRAVEL) }
    var authorSlot by remember { mutableIntStateOf(uiState.activePartnerSlot) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.wish_add),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.wish_title_label)) },
                    placeholder = { Text(stringResource(R.string.wish_title_placeholder)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WishCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(stringResource(cat.labelRes)) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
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
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = title.trim()
                    if (clean.isNotEmpty()) {
                        onSave(clean, category, authorSlot)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text(stringResource(R.string.editor_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.editor_cancel))
            }
        }
    )
}
