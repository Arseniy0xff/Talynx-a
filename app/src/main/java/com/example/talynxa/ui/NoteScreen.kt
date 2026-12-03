package com.example.talynxa.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.talynxa.data.model.NoteItem
import com.example.talynxa.ui.components.NoteDetailsDialog
import com.example.talynxa.ui.components.NoteEditDialog
import com.example.talynxa.ui.components.NoteItemCard
import com.example.talynxa.ui.components.NoteTopAppBar
import com.example.talynxa.ui.components.TagFilterSection
import com.example.talynxa.ui.components.rememberReorderableLazyListState
import com.example.talynxa.ui.icons.CustomDeleteIcon
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun NoteScreen(
    viewModel: NoteViewModel,
    onOpenDocumentLauncher: () -> Unit,
    onCreateDocumentLauncher: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val tagCounts by viewModel.tagCounts.collectAsState()
    val filteredContent by viewModel.filteredContent.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    var editingItem by remember { mutableStateOf<NoteItem?>(null) }
    var showNewItemDialog by remember { mutableStateOf(false) }
    var showEditDetailsDialog by remember { mutableStateOf(false) }
    var isFilterExpanded by rememberSaveable { mutableStateOf(false) }
    var areTagsExpanded by rememberSaveable { mutableStateOf(false) }

    val isFullScreenFilter = isFilterExpanded && areTagsExpanded

    // Handle Snackbar messages with Undo action
    LaunchedEffect(uiState.errorMessage, uiState.infoMessage) {
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(message = msg)
            viewModel.clearMessages()
        }
        uiState.infoMessage?.let { msg ->
            if (msg == "Element deleted") {
                val result = snackbarHostState.showSnackbar(
                    message = "Element deleted",
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.restoreLastDeletedItem()
                }
            } else {
                snackbarHostState.showSnackbar(message = msg)
            }
            viewModel.clearMessages()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            NoteTopAppBar(
                noteTitle = uiState.currentNote.name,
                hasUriAttached = uiState.currentUri != null,
                isModified = uiState.isModified,
                isOledTheme = uiState.isOledTheme,
                isDarkThemeOverride = uiState.isDarkThemeOverride,
                onOpenClick = onOpenDocumentLauncher,
                onSaveClick = {
                    if (uiState.currentUri != null) {
                        viewModel.saveToUri(
                            context = context,
                            uri = uiState.currentUri!!,
                            onPermissionFailure = onCreateDocumentLauncher
                        )
                    } else {
                        onCreateDocumentLauncher()
                    }
                },
                onSaveAsClick = onCreateDocumentLauncher,
                onLoadExampleClick = { viewModel.loadExampleNote() },
                onEditDetailsClick = { showEditDetailsDialog = true },
                onExportJsonClick = {
                    val json = viewModel.exportToJsonString()
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("Talynxa Note JSON", json)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(context, "Exported JSON copied to clipboard!", Toast.LENGTH_SHORT).show()
                },
                onToggleOled = { viewModel.toggleOledTheme() },
                onSetDarkThemeOverride = { override -> viewModel.setDarkThemeOverride(override) }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    showNewItemDialog = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Element") }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Surface(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
            ) {
                if (uiState.isLoading) {
                    NoteLoadingOverlay()
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Tag filter and search header
                        TagFilterSection(
                            searchQuery = uiState.searchQuery,
                            onSearchQueryChange = { viewModel.setSearchQuery(it) },
                            tagCounts = tagCounts,
                            selectedTags = uiState.selectedTags,
                            onTagToggle = { viewModel.toggleTagSelection(it) },
                            onClearTags = { viewModel.clearTagSelection() },
                            matchMode = uiState.matchMode,
                            onMatchModeChange = { viewModel.setMatchMode(it) },
                            totalItemsCount = uiState.currentNote.content.size,
                            filteredItemsCount = filteredContent.size,
                            isExpanded = isFilterExpanded,
                            onExpandedChange = { isFilterExpanded = it },
                            areTagsExpanded = areTagsExpanded,
                            onAreTagsExpandedChange = { areTagsExpanded = it }
                        )

                        if (!isFullScreenFilter) {
                            // Note Items List with high performance item keys and O(1) index lookup cache
                            if (filteredContent.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Notes,
                                            contentDescription = null,
                                            modifier = Modifier.size(64.dp),
                                            tint = MaterialTheme.colorScheme.outline
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = if (uiState.currentNote.content.isEmpty())
                                                "No items in this note yet.\nTap '+ Add Element' to create one!"
                                            else
                                                "No items match the active search or filters.",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                val listItems = filteredContent
                                val fullNoteItems = uiState.currentNote.content
                                val indexMap = remember(fullNoteItems) {
                                    fullNoteItems.withIndex().associate { it.value.id to it.index }
                                }
                                val totalSize = fullNoteItems.size

                                val lazyListState = rememberLazyListState()
                                val reorderState = rememberReorderableLazyListState(
                                    lazyListState = lazyListState,
                                    onMove = { fromIndex, toIndex ->
                                        if (fromIndex in listItems.indices && toIndex in listItems.indices) {
                                            val fromItem = listItems[fromIndex]
                                            val toItem = listItems[toIndex]
                                            val fromFullIndex = fullNoteItems.indexOfFirst { it.id == fromItem.id }
                                            val toFullIndex = fullNoteItems.indexOfFirst { it.id == toItem.id }
                                            if (fromFullIndex != -1 && toFullIndex != -1) {
                                                viewModel.moveItem(fromFullIndex, toFullIndex)
                                            }
                                        }
                                    }
                                )

                                val haptic = LocalHapticFeedback.current
                                val density = LocalDensity.current

                                LazyColumn(
                                    state = lazyListState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(bottom = 80.dp + innerPadding.calculateBottomPadding())
                                ) {
                                    items(
                                        items = listItems,
                                        key = { item -> item.id }
                                    ) { item ->
                                        val fullIndex = indexMap[item.id] ?: 0
                                        val isFirst = fullIndex == 0
                                        val isLast = fullIndex == totalSize - 1
                                        val isDragging = reorderState.draggingItemKey == item.id

                                        lateinit var dismissState: androidx.compose.material3.SwipeToDismissBoxState
                                        dismissState = rememberSwipeToDismissBoxState(
                                            positionalThreshold = { totalDistance -> totalDistance * 0.30f },
                                            confirmValueChange = { dismissValue ->
                                                val offset = try { dismissState.requireOffset() } catch (_: Exception) { 0f }
                                                val isPastZone = dismissState.targetValue != SwipeToDismissBoxValue.Settled && abs(offset) > 120f
                                                if (isPastZone && (dismissValue == SwipeToDismissBoxValue.StartToEnd || dismissValue == SwipeToDismissBoxValue.EndToStart)) {
                                                    viewModel.deleteItem(item.id)
                                                    true
                                                } else {
                                                    false
                                                }
                                            }
                                        )

                                        val offsetPx = try { dismissState.requireOffset() } catch (_: Exception) { 0f }
                                        val isPastThreshold = dismissState.targetValue != SwipeToDismissBoxValue.Settled && abs(offsetPx) > 120f

                                        var previousThresholdState by remember { mutableStateOf(false) }
                                        LaunchedEffect(isPastThreshold) {
                                            if (isPastThreshold && !previousThresholdState) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            }
                                            previousThresholdState = isPastThreshold
                                        }

                                        SwipeToDismissBox(
                                            state = dismissState,
                                            gesturesEnabled = !isDragging,
                                            backgroundContent = {
                                                val direction = dismissState.dismissDirection
                                                val absOffsetDp = with(density) { abs(offsetPx).toDp() }

                                                val backgroundColor = if (isPastThreshold) {
                                                    Color(0xFFDC3D3D)
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                                }
                                                val iconColor = if (isPastThreshold) {
                                                    Color(0xFF410002)
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                                val alignment = if (direction == SwipeToDismissBoxValue.StartToEnd) Alignment.CenterStart else Alignment.CenterEnd

                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 16.dp, vertical = 2.dp),
                                                    contentAlignment = alignment
                                                ) {
                                                    Surface(
                                                        modifier = Modifier
                                                            .width(absOffsetDp.coerceAtLeast(0.dp))
                                                            .fillMaxHeight(),
                                                        color = backgroundColor,
                                                        shape = RoundedCornerShape(50.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier.fillMaxSize(),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = CustomDeleteIcon,
                                                                contentDescription = "Delete",
                                                                tint = iconColor,
                                                                modifier = Modifier
                                                                    .size(24.dp)
                                                                    .graphicsLayer {
                                                                        val scale = if (isPastThreshold) 1.25f else 1.0f
                                                                        scaleX = scale
                                                                        scaleY = scale
                                                                    }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        ) {
                                            val itemModifier = Modifier
                                                .animateItem(
                                                    fadeInSpec = tween(150),
                                                    fadeOutSpec = tween(150),
                                                    placementSpec = spring(
                                                        stiffness = Spring.StiffnessMediumLow,
                                                        dampingRatio = Spring.DampingRatioNoBouncy
                                                    )
                                                )
                                                .then(
                                                    if (isDragging) {
                                                        Modifier
                                                            .zIndex(1f)
                                                            .graphicsLayer {
                                                                translationY = reorderState.draggedDistance
                                                                shadowElevation = 8.dp.toPx()
                                                                scaleX = 1.03f
                                                                scaleY = 1.03f
                                                                alpha = 0.95f
                                                            }
                                                    } else {
                                                        Modifier
                                                    }
                                                )

                                            NoteItemCard(
                                                item = item,
                                                onClick = { editingItem = item },
                                                modifier = itemModifier,
                                                isFirst = isFirst,
                                                isLast = isLast,
                                                isDragging = isDragging,
                                                onDragStart = { reorderState.onDragStart(item.id) },
                                                onDragEnd = { reorderState.onDragEnd() },
                                                onDragCancel = { reorderState.onDragCancel() },
                                                onDrag = { dragAmount -> reorderState.onDrag(dragAmount) }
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
    }

    // Edit Item Dialog
    editingItem?.let { item ->
        NoteEditDialog(
            item = item,
            onDismiss = { editingItem = null },
            onSaveItem = { text, tags, links ->
                if (text.isBlank() && tags.isEmpty()) {
                    viewModel.deleteItem(item.id)
                } else {
                    viewModel.editItem(item.id, text, tags, links)
                }
            },
            onDeleteItem = {
                viewModel.deleteItem(item.id)
            },
            allContent = uiState.currentNote.content,
            onNavigateToItem = { targetItem ->
                editingItem = targetItem
            }
        )
    }

    // New Item Dialog
    if (showNewItemDialog) {
        NoteEditDialog(
            item = null,
            onDismiss = { showNewItemDialog = false },
            onSaveItem = { text, tags, links ->
                if (text.isNotBlank() || tags.isNotEmpty()) {
                    viewModel.addItem(text, tags, links)
                }
            }
        )
    }

    if (showEditDetailsDialog) {
        NoteDetailsDialog(
            initialTitle = uiState.currentNote.name,
            onDismiss = { showEditDetailsDialog = false },
            onSaveDetails = { name ->
                viewModel.updateNoteDetails(name)
            }
        )
    }
}

@Composable
private fun NoteLoadingOverlay(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        ElevatedCard(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 4.dp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Loading Note...",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    modifier = Modifier
                        .width(140.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer
                )
            }
        }
    }
}
