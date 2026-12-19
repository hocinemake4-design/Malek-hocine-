package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.LoveNoteEntity
import com.example.data.MemoryEntity
import com.example.data.MilestoneEntity
import com.example.ui.screens.CoupleScreen
import com.example.ui.screens.FullscreenPhotoViewer
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.LoveNoteEditorDialog
import com.example.ui.screens.MemoryDetailScreen
import com.example.ui.screens.MemoryEditorScreen
import com.example.ui.screens.MilestoneEditorDialog
import com.example.ui.screens.MomentsScreen
import com.example.ui.screens.NotebookScreen
import com.example.ui.screens.WishEditorDialog

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun NousDeuxApp(viewModel: CoupleViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableStateOf(AppTab.MOMENTS) }
    var activeDetailMemoryId by remember { mutableStateOf<Long?>(null) }
    var editingMemory by remember { mutableStateOf<MemoryEntity?>(null) }
    var showMemoryEditor by remember { mutableStateOf(false) }
    var viewerStartIndex by remember { mutableStateOf<Int?>(null) }

    var showLoveNoteDialog by remember { mutableStateOf(false) }
    var editingLoveNote by remember { mutableStateOf<LoveNoteEntity?>(null) }
    var showMilestoneDialog by remember { mutableStateOf(false) }
    var editingMilestone by remember { mutableStateOf<MilestoneEntity?>(null) }
    var showWishDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val destinations = remember {
        listOf(
            NavDestination(AppTab.MOMENTS, R.string.nav_moments, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
            NavDestination(AppTab.GALLERY, R.string.nav_gallery, Icons.Filled.PhotoLibrary, Icons.Outlined.PhotoLibrary),
            NavDestination(AppTab.NOTEBOOK, R.string.nav_notebook, Icons.Filled.Book, Icons.Outlined.Book),
            NavDestination(AppTab.COUPLE, R.string.nav_couple, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        val fabLabelRes = when (currentTab) {
            AppTab.MOMENTS, AppTab.GALLERY -> R.string.action_add_memory
            AppTab.NOTEBOOK -> when (uiState.selectedNotebookTab) {
                NotebookTab.NOTES -> R.string.note_add
                NotebookTab.MILESTONES -> R.string.milestone_add
                NotebookTab.WISHES -> R.string.wish_add
            }
            AppTab.COUPLE -> null
        }

        val onFabClick: () -> Unit = {
            when (currentTab) {
                AppTab.MOMENTS, AppTab.GALLERY -> {
                    editingMemory = null
                    showMemoryEditor = true
                }
                AppTab.NOTEBOOK -> when (uiState.selectedNotebookTab) {
                    NotebookTab.NOTES -> {
                        editingLoveNote = null
                        showLoveNoteDialog = true
                    }
                    NotebookTab.MILESTONES -> {
                        editingMilestone = null
                        showMilestoneDialog = true
                    }
                    NotebookTab.WISHES -> showWishDialog = true
                }
                AppTab.COUPLE -> Unit
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = dest.tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (fabLabelRes != null) {
                        ExtendedFloatingActionButton(
                            onClick = onFabClick,
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = stringResource(fabLabelRes)
                                )
                            },
                            text = { Text(stringResource(fabLabelRes)) },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("primary_fab")
                        )
                    }
                }
            ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            destinations.forEach { dest ->
                                val selected = currentTab == dest.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = dest.tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("rail_${dest.tab.name.lowercase()}")
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    val contentPadding = if (useRail) {
                        PaddingValues(
                            top = innerPadding.calculateTopPadding(),
                            bottom = innerPadding.calculateBottomPadding()
                        )
                    } else {
                        innerPadding
                    }

                    when (currentTab) {
                        AppTab.MOMENTS -> MomentsScreen(
                            uiState = uiState,
                            onSelectFilter = viewModel::selectMemoryFilter,
                            onMemoryClick = { id -> activeDetailMemoryId = id },
                            onToggleFavorite = { viewModel.toggleMemoryFavorite(it.id, it.favorite) },
                            onSyncPillClick = { currentTab = AppTab.COUPLE },
                            contentPadding = contentPadding
                        )
                        AppTab.GALLERY -> GalleryScreen(
                            uiState = uiState,
                            onSetFavoritesOnly = viewModel::setGalleryFavoritesOnly,
                            onPhotoClick = { index -> viewerStartIndex = index },
                            contentPadding = contentPadding
                        )
                        AppTab.NOTEBOOK -> NotebookScreen(
                            uiState = uiState,
                            onSelectTab = viewModel::selectNotebookTab,
                            onEditNote = {
                                editingLoveNote = it
                                showLoveNoteDialog = true
                            },
                            onTogglePinNote = { viewModel.toggleLoveNotePinned(it.id, it.pinned) },
                            onLikeNote = { viewModel.likeLoveNote(it.id) },
                            onDeleteNote = { viewModel.deleteLoveNote(it.id) },
                            onEditMilestone = {
                                editingMilestone = it
                                showMilestoneDialog = true
                            },
                            onDeleteMilestone = { viewModel.deleteMilestone(it.id) },
                            onToggleWish = { viewModel.toggleWishCompleted(it.id, it.completed) },
                            onDeleteWish = { viewModel.deleteWish(it.id) },
                            contentPadding = contentPadding
                        )
                        AppTab.COUPLE -> CoupleScreen(
                            uiState = uiState,
                            onSetActivePartner = viewModel::setActivePartnerSlot,
                            onSaveProfile = viewModel::saveCoupleProfile,
                            contentPadding = contentPadding
                        )
                    }
                }
            }

            // Fullscreen Photo Viewer overlay
            AnimatedVisibility(
                visible = viewerStartIndex != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                FullscreenPhotoViewer(
                    photos = uiState.filteredGalleryMemories,
                    initialIndex = viewerStartIndex ?: 0,
                    onDismiss = { viewerStartIndex = null },
                    onToggleFavorite = { viewModel.toggleMemoryFavorite(it.id, it.favorite) },
                    onOpenDetail = { id ->
                        viewerStartIndex = null
                        activeDetailMemoryId = id
                    }
                )
            }

            // Memory Detail overlay
            AnimatedVisibility(
                visible = activeDetailMemoryId != null,
                enter = slideInVertically { it / 6 } + fadeIn(),
                exit = slideOutVertically { it / 6 } + fadeOut()
            ) {
                activeDetailMemoryId?.let { id ->
                    MemoryDetailScreen(
                        memoryId = id,
                        uiState = uiState,
                        viewModel = viewModel,
                        onBack = { activeDetailMemoryId = null },
                        onEdit = { memory ->
                            editingMemory = memory
                            showMemoryEditor = true
                        },
                        onDeleted = { activeDetailMemoryId = null }
                    )
                }
            }

            // Memory Editor overlay
            AnimatedVisibility(
                visible = showMemoryEditor,
                enter = slideInVertically { it / 3 } + fadeIn(),
                exit = slideOutVertically { it / 3 } + fadeOut()
            ) {
                MemoryEditorScreen(
                    existing = editingMemory,
                    uiState = uiState,
                    viewModel = viewModel,
                    onDismiss = {
                        showMemoryEditor = false
                        editingMemory = null
                    },
                    onSaved = { savedId ->
                        showMemoryEditor = false
                        editingMemory = null
                        if (activeDetailMemoryId == null && currentTab == AppTab.GALLERY) {
                            activeDetailMemoryId = savedId
                        }
                    }
                )
            }
        }
    }

    if (showLoveNoteDialog) {
        LoveNoteEditorDialog(
            existing = editingLoveNote,
            uiState = uiState,
            onDismiss = {
                showLoveNoteDialog = false
                editingLoveNote = null
            },
            onSave = { note ->
                viewModel.saveLoveNote(note)
                showLoveNoteDialog = false
                editingLoveNote = null
            }
        )
    }

    if (showMilestoneDialog) {
        MilestoneEditorDialog(
            existing = editingMilestone,
            onDismiss = {
                showMilestoneDialog = false
                editingMilestone = null
            },
            onSave = { milestone ->
                viewModel.saveMilestone(milestone)
                showMilestoneDialog = false
                editingMilestone = null
            }
        )
    }

    if (showWishDialog) {
        WishEditorDialog(
            uiState = uiState,
            onDismiss = { showWishDialog = false },
            onSave = { title, cat, slot ->
                viewModel.addWish(title, cat, slot)
                showWishDialog = false
            }
        )
    }
}
