package com.example.talynxa.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.FilterAltOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.Badge
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.talynxa.data.model.MatchMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ColumnScope.TagFilterSection(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    tagCounts: Map<String, Int>,
    selectedTags: Set<String>,
    onTagToggle: (String) -> Unit,
    onClearTags: () -> Unit,
    matchMode: MatchMode,
    onMatchModeChange: (MatchMode) -> Unit,
    totalItemsCount: Int,
    filteredItemsCount: Int,
    isExpanded: Boolean = false,
    onExpandedChange: (Boolean) -> Unit = {},
    areTagsExpanded: Boolean = false,
    onAreTagsExpandedChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isFullScreenTags = isExpanded && areTagsExpanded

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .then(if (isFullScreenTags) Modifier.weight(1f) else Modifier)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessHigh)),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 2.dp
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isFullScreenTags) Modifier.fillMaxHeight() else Modifier)
                .padding(16.dp)
        ) {
            // Header: Clicking the entire top section toggles expand/collapse
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onExpandedChange(!isExpanded) }
                    .padding(vertical = 4.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isExpanded) "Filters & Tags" else "Filters & Tags (${tagCounts.size} tags)",
                        style = MaterialTheme.typography.titleSmall
                    )
                    if (!isExpanded && selectedTags.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Text("${selectedTags.size}")
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (selectedTags.isNotEmpty() && isExpanded) {
                        TextButton(onClick = onClearTags) {
                            Icon(
                                imageVector = Icons.Default.FilterAltOff,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Clear (${selectedTags.size})")
                        }
                    }
                    IconButton(onClick = { onExpandedChange(!isExpanded) }) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse filter section" else "Expand filter section"
                        )
                    }
                }
            }

            // Expanded content with snappy vertical expand/shrink animation
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessHigh)) + fadeIn(animationSpec = tween(120)),
                exit = shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessHigh)) + fadeOut(animationSpec = tween(120)),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isFullScreenTags) Modifier.weight(1f) else Modifier)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isFullScreenTags) Modifier.fillMaxSize() else Modifier)
                        .padding(top = 8.dp)
                ) {
                    // Modern Search Input
                    TextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search text or tags...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                            errorIndicatorColor = Color.Transparent
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Match Mode Toggle
                    if (tagCounts.isNotEmpty()) {
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SegmentedButton(
                                selected = matchMode == MatchMode.ALL,
                                onClick = { onMatchModeChange(MatchMode.ALL) },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                            ) {
                                Text("Match ALL (AND)")
                            }
                            SegmentedButton(
                                selected = matchMode == MatchMode.ANY,
                                onClick = { onMatchModeChange(MatchMode.ANY) },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                            ) {
                                Text("Match ANY (OR)")
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Tags Header & Toggle
                    if (tagCounts.isEmpty()) {
                        Text(
                            text = "No tags found in current note",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tags (${tagCounts.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )

                            TextButton(
                                onClick = { onAreTagsExpandedChange(!areTagsExpanded) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = if (areTagsExpanded) Icons.Default.UnfoldLess else Icons.Default.UnfoldMore,
                                    contentDescription = if (areTagsExpanded) "Collapse tag layout" else "Expand all tags",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (areTagsExpanded) "Single line" else "Show all (${tagCounts.size})",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }

                        // Fast animated transition between multi-line grid and single-line scroll
                        AnimatedContent(
                            targetState = areTagsExpanded,
                            transitionSpec = {
                                (fadeIn(animationSpec = tween(120)) + expandVertically(animationSpec = tween(140))) togetherWith
                                        (fadeOut(animationSpec = tween(100)) + shrinkVertically(animationSpec = tween(120)))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (isFullScreenTags) Modifier.weight(1f) else Modifier),
                            label = "TagLayoutTransition"
                        ) { tagsExpanded ->
                            if (tagsExpanded) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        tagCounts.forEach { (tag, count) ->
                                            val isSelected = selectedTags.contains(tag)
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = { onTagToggle(tag) },
                                                label = {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(tag)
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Badge(
                                                            containerColor = if (isSelected)
                                                                MaterialTheme.colorScheme.primary
                                                            else
                                                                MaterialTheme.colorScheme.surfaceVariant,
                                                            contentColor = if (isSelected)
                                                                MaterialTheme.colorScheme.onPrimary
                                                            else
                                                                MaterialTheme.colorScheme.onSurfaceVariant
                                                        ) {
                                                            Text("$count")
                                                        }
                                                    }
                                                },
                                                colors = FilterChipDefaults.filterChipColors()
                                            )
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    tagCounts.forEach { (tag, count) ->
                                        val isSelected = selectedTags.contains(tag)
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { onTagToggle(tag) },
                                            label = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(tag)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Badge(
                                                        containerColor = if (isSelected)
                                                            MaterialTheme.colorScheme.primary
                                                        else
                                                            MaterialTheme.colorScheme.surfaceVariant,
                                                        contentColor = if (isSelected)
                                                            MaterialTheme.colorScheme.onPrimary
                                                        else
                                                            MaterialTheme.colorScheme.onSurfaceVariant
                                                    ) {
                                                        Text("$count")
                                                    }
                                                }
                                            },
                                            colors = FilterChipDefaults.filterChipColors()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Results summary bar
                    if (searchQuery.isNotEmpty() || selectedTags.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Showing $filteredItemsCount of $totalItemsCount items",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun TagFilterSectionPreview() {
    com.example.talynxa.ui.theme.TalynxaTheme {
        Column {
            TagFilterSection(
                searchQuery = "",
                onSearchQueryChange = {},
                tagCounts = mapOf("work" to 5, "urgent" to 2, "personal" to 8, "notes" to 1, "ideas" to 3),
                selectedTags = setOf("work"),
                onTagToggle = {},
                onClearTags = {},
                matchMode = MatchMode.ALL,
                onMatchModeChange = {},
                totalItemsCount = 15,
                filteredItemsCount = 5
            )
        }
    }
}
