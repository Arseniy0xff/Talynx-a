package com.example.talynxa.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.talynxa.data.model.NoteItem
import com.example.talynxa.ui.icons.CustomDeleteIcon
import com.example.talynxa.ui.icons.CustomExploreIcon
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun NoteEditDialog(
    item: NoteItem?, // null if creating a new item
    onDismiss: () -> Unit,
    onSaveItem: (text: String, tags: List<String>, links: List<String>) -> Unit,
    onDeleteItem: (() -> Unit)? = null,
    allContent: List<NoteItem> = emptyList(),
    onNavigateToItem: ((NoteItem) -> Unit)? = null
) {
    var textInput by remember(item) { mutableStateOf(item?.text ?: "") }
    var tagsList by remember(item) { mutableStateOf(item?.tags ?: emptyList()) }
    var linksList by remember(item) { mutableStateOf(item?.links ?: emptyList()) }
    var newTagInput by remember { mutableStateOf("") }
    var newLinkInput by remember { mutableStateOf("") }
    var showLinkExplorer by remember { mutableStateOf(false) }

    // Mode state: 0 = Text / Content Mode, 1 = Metadata Mode (Links & Tags)
    var activeMode by remember { mutableIntStateOf(0) }

    val initialText = remember(item) { item?.text ?: "" }
    val initialTags = remember(item) { item?.tags ?: emptyList() }
    val initialLinks = remember(item) { item?.links ?: emptyList() }

    val isModified = textInput != initialText || tagsList != initialTags || linksList != initialLinks
    var showDiscardConfirmation by remember { mutableStateOf(false) }

    val visibleState = remember(item) {
        MutableTransitionState(false).apply {
            targetState = true
        }
    }

    var isDismissing by remember(item) { mutableStateOf(false) }

    LaunchedEffect(isDismissing) {
        if (isDismissing) {
            visibleState.targetState = false
            delay(220)
            onDismiss()
        }
    }

    fun saveAndExit() {
        if (textInput.isBlank() && tagsList.isEmpty()) {
            if (item != null && onDeleteItem != null) {
                onDeleteItem()
            }
        } else {
            onSaveItem(textInput, tagsList, linksList)
        }
        isDismissing = true
    }

    Dialog(
        onDismissRequest = {
            saveAndExit()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        AnimatedVisibility(
            visibleState = visibleState,
            enter = slideInHorizontally(initialOffsetX = { fullWidth -> fullWidth }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { fullWidth -> fullWidth }) + fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        topBar = {
                            CenterAlignedTopAppBar(
                                title = {
                                    Text(
                                        text = if (item == null) "New Element" else "ID: ${item.id}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                },
                                navigationIcon = {
                                    // Top-left Back Arrow: Saves changes by default on exit
                                    IconButton(onClick = { saveAndExit() }) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Save and exit"
                                        )
                                    }
                                },
                                actions = {
                                    // Top-right Delete button
                                    if (onDeleteItem != null) {
                                        IconButton(onClick = {
                                            onDeleteItem()
                                            isDismissing = true
                                        }) {
                                            Icon(
                                                imageVector = CustomDeleteIcon,
                                                contentDescription = "Delete element",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    // Top-right Discard button (X)
                                    IconButton(onClick = {
                                        if (isModified) {
                                            showDiscardConfirmation = true
                                        } else {
                                            isDismissing = true
                                        }
                                    }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Discard changes"
                                        )
                                    }
                                }
                            )
                        }
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(horizontal = 20.dp, vertical = 8.dp)
                        ) {
                            // Quick Mode Selector Segmented Toggle
                            SingleChoiceSegmentedButtonRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            ) {
                                SegmentedButton(
                                    selected = activeMode == 0,
                                    onClick = { activeMode = 0 },
                                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                    icon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Article,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                ) {
                                    Text("Text")
                                }
                                SegmentedButton(
                                    selected = activeMode == 1,
                                    onClick = { activeMode = 1 },
                                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.Sell,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                ) {
                                    val countStr = "${linksList.size + tagsList.size}"
                                    Text("Links & Tags ($countStr)")
                                }
                            }

                            // Animated Mode Content Switching
                            AnimatedContent(
                                targetState = activeMode,
                                transitionSpec = {
                                    if (targetState > initialState) {
                                        slideInHorizontally { width -> width } + fadeIn() togetherWith
                                                slideOutHorizontally { width -> -width } + fadeOut()
                                    } else {
                                        slideInHorizontally { width -> -width } + fadeIn() togetherWith
                                                slideOutHorizontally { width -> width } + fadeOut()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                label = "ModeContentSwitch"
                            ) { mode ->
                                if (mode == 0) {
                                    // Mode 0: Text Writing & Reading Focus
                                    Column(
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        // Large, highly legible, modern note text area
                                        TextField(
                                            value = textInput,
                                            onValueChange = { textInput = it },
                                            placeholder = {
                                                Text(
                                                    text = "Enter detailed note content here...",
                                                    style = TextStyle(
                                                        fontSize = 18.sp,
                                                        lineHeight = 26.sp,
                                                        color = MaterialTheme.colorScheme.outline
                                                    )
                                                )
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f),
                                            textStyle = TextStyle(
                                                fontSize = 20.sp,
                                                lineHeight = 30.sp,
                                                fontWeight = FontWeight.Normal,
                                                color = MaterialTheme.colorScheme.onSurface
                                            ),
                                            shape = RoundedCornerShape(32.dp),
                                            colors = TextFieldDefaults.colors(
                                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                                focusedIndicatorColor = Color.Transparent,
                                                unfocusedIndicatorColor = Color.Transparent,
                                                disabledIndicatorColor = Color.Transparent,
                                                errorIndicatorColor = Color.Transparent
                                            )
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Muted secondary elements summary bar at bottom
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { activeMode = 1 }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.Sell,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp),
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "${linksList.size} Outgoing Links  •  ${tagsList.size} Tags",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp).navigationBarsPadding())
                                    }
                                } else {
                                    // Mode 1: Links & Tags Management Focus
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState())
                                    ) {
                                        // Compact preview card of note text
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { activeMode = 0 },
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "Note Content Preview",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = textInput.ifBlank { "(No text entered)" },
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        color = if (textInput.isBlank()) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Icon(
                                                    imageVector = Icons.Default.Edit,
                                                    contentDescription = "Edit text",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        // Links / Explore Links button if item exists and we have a navigator
                                        if (item != null && onNavigateToItem != null) {
                                            OutlinedButton(
                                                onClick = { showLinkExplorer = true },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(CustomExploreIcon, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Explore Links (${linksList.size} Outgoing)")
                                            }
                                            Spacer(modifier = Modifier.height(16.dp))
                                        }

                                        Text(
                                            text = "Links (Target Item IDs)",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        if (linksList.isNotEmpty()) {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                linksList.forEach { linkId ->
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                                        modifier = Modifier.padding(2.dp)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Link,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(14.dp),
                                                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(
                                                                text = "ID: $linkId",
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            IconButton(
                                                                onClick = {
                                                                    linksList = linksList.filter { it != linkId }
                                                                },
                                                                modifier = Modifier.size(20.dp)
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Close,
                                                                    contentDescription = "Remove link",
                                                                    modifier = Modifier.size(14.dp),
                                                                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(16.dp))
                                        }

                                        // Add link row
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            TextField(
                                                value = newLinkInput,
                                                onValueChange = { newLinkInput = it },
                                                label = { Text("Add Link (Item ID int)") },
                                                placeholder = { Text("e.g. 0, 1, 2") },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                shape = RoundedCornerShape(14.dp),
                                                colors = TextFieldDefaults.colors(
                                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                                    focusedIndicatorColor = Color.Transparent,
                                                    unfocusedIndicatorColor = Color.Transparent,
                                                    disabledIndicatorColor = Color.Transparent,
                                                    errorIndicatorColor = Color.Transparent
                                                )
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Button(
                                                onClick = {
                                                    val linkStr = newLinkInput.trim()
                                                    if (linkStr.isNotEmpty() && !linksList.contains(linkStr)) {
                                                        linksList = linksList + linkStr
                                                        newLinkInput = ""
                                                    }
                                                },
                                                enabled = newLinkInput.isNotBlank()
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = null)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Link")
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(24.dp))

                                        Text(
                                            text = "Tags",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        if (tagsList.isNotEmpty()) {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                tagsList.forEach { tag ->
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                                        modifier = Modifier.padding(2.dp)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Label,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(14.dp),
                                                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(
                                                                text = tag,
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            IconButton(
                                                                onClick = {
                                                                    tagsList = tagsList.filter { it != tag }
                                                                },
                                                                modifier = Modifier.size(20.dp)
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Close,
                                                                    contentDescription = "Remove tag",
                                                                    modifier = Modifier.size(14.dp),
                                                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(16.dp))
                                        }

                                        // Add tag row
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            TextField(
                                                value = newTagInput,
                                                onValueChange = { newTagInput = it },
                                                label = { Text("Add Tag") },
                                                placeholder = { Text("e.g. work, ideas, urgent") },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true,
                                                shape = RoundedCornerShape(14.dp),
                                                colors = TextFieldDefaults.colors(
                                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                                    focusedIndicatorColor = Color.Transparent,
                                                    unfocusedIndicatorColor = Color.Transparent,
                                                    disabledIndicatorColor = Color.Transparent,
                                                    errorIndicatorColor = Color.Transparent
                                                )
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Button(
                                                onClick = {
                                                    val trimmed = newTagInput.trim()
                                                    if (trimmed.isNotEmpty() && !tagsList.contains(trimmed)) {
                                                        tagsList = tagsList + trimmed
                                                        newTagInput = ""
                                                    }
                                                },
                                                enabled = newTagInput.isNotBlank()
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = null)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Add")
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(32.dp).navigationBarsPadding())
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation dialog before discarding changes
    if (showDiscardConfirmation) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirmation = false },
            title = { Text("Discard changes?") },
            text = { Text("You have unsaved edits in this element. Are you sure you want to discard them?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardConfirmation = false
                        isDismissing = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Discard")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showLinkExplorer && item != null && onNavigateToItem != null) {
        LinkNavigationDialog(
            currentItemId = item.id,
            allContent = allContent,
            currentLinks = linksList,
            onDismiss = { showLinkExplorer = false },
            onSelectLinkedItem = { targetItem ->
                // First save current item changes if any, then navigate to target item
                saveAndExit()
                onNavigateToItem(targetItem)
            }
        )
    }
}
