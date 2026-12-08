package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CategoryEntity
import com.example.ui.NotezyUiState
import com.example.ui.components.AddCategorySquareButton
import com.example.ui.components.CategoryDialog
import com.example.ui.components.CategorySquareItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HeaderIconSquareButton
import com.example.ui.components.NewCategoryDialog
import com.example.ui.components.NotePreviewCard
import com.example.ui.theme.LocalNotezyColors

@Composable
fun HomeScreen(
    uiState: NotezyUiState,
    onOpenMenu: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (Long?) -> Unit,
    onCreateCategory: (name: String, iconKey: String, bgColorHex: Long, iconColorHex: Long) -> Unit,
    onUpdateCategory: (CategoryEntity) -> Unit = {},
    onDeleteCategory: (CategoryEntity) -> Unit = {},
    onOpenNote: (Long) -> Unit,
    onToggleFavorite: (Long, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotezyColors.current
    var showNewCategoryDialog by remember { mutableStateOf(false) }
    var categoryToEdit by remember { mutableStateOf<CategoryEntity?>(null) }

    val activeCategory = remember(uiState.categories, uiState.selectedCategoryId) {
        uiState.categories.firstOrNull { it.id == uiState.selectedCategoryId }
    }
    val categoryMap = remember(uiState.categories) {
        uiState.categories.associate { it.id to it.name }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Top Header: Menu square button + "All Notes"
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderIconSquareButton(
                    icon = Icons.Filled.DragHandle,
                    contentDescription = stringResource(R.string.cd_open_menu),
                    onClick = onOpenMenu,
                    modifier = Modifier.testTag("home_menu_button")
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = activeCategory?.name ?: stringResource(R.string.header_all_notes),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.primaryText
                )
            }
            if (activeCategory != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.activePillBg)
                        .clickable { onSelectCategory(null) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Show all",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Search Notes Input
        SearchNotesBar(
            query = uiState.searchQuery,
            onQueryChange = onSearchChange
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Categories Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.section_categories),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.primaryText
            )
            Text(
                text = "(Hold to edit)",
                style = MaterialTheme.typography.labelSmall,
                color = colors.secondaryText
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(uiState.categories, key = { it.id }) { category ->
                CategorySquareItem(
                    category = category,
                    isSelected = uiState.selectedCategoryId == category.id,
                    onClick = { onSelectCategory(category.id) },
                    onLongClick = { categoryToEdit = category },
                    modifier = Modifier.testTag("category_${category.name.lowercase()}")
                )
            }
            item {
                AddCategorySquareButton(
                    onClick = { showNewCategoryDialog = true }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Notes List
        if (uiState.filteredNotes.isEmpty() && !uiState.isLoading) {
            val isFiltered = uiState.searchQuery.isNotBlank() || uiState.selectedCategoryId != null
            EmptyStateCard(
                icon = Icons.Outlined.Description,
                title = stringResource(if (isFiltered) R.string.empty_search_title else R.string.empty_notes_title),
                subtitle = stringResource(if (isFiltered) R.string.empty_search_subtitle else R.string.empty_notes_subtitle)
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 96.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(uiState.filteredNotes, key = { it.id }) { note ->
                    NotePreviewCard(
                        note = note,
                        categoryName = categoryMap[note.categoryId],
                        onClick = { onOpenNote(note.id) },
                        onToggleFavorite = { onToggleFavorite(note.id, note.isFavorite) }
                    )
                }
            }
        }
    }

    if (showNewCategoryDialog) {
        NewCategoryDialog(
            onDismiss = { showNewCategoryDialog = false },
            onCreate = { name, iconKey, bg, iconColor ->
                onCreateCategory(name, iconKey, bg, iconColor)
                showNewCategoryDialog = false
            }
        )
    }

    if (categoryToEdit != null) {
        CategoryDialog(
            categoryToEdit = categoryToEdit,
            onDismiss = { categoryToEdit = null },
            onSave = { name, iconKey, bg, iconColor ->
                categoryToEdit?.let { cat ->
                    onUpdateCategory(
                        cat.copy(
                            name = name,
                            iconKey = iconKey,
                            bgColorHex = bg,
                            iconColorHex = iconColor
                        )
                    )
                }
                categoryToEdit = null
            },
            onDelete = {
                categoryToEdit?.let { cat ->
                    onDeleteCategory(cat)
                }
                categoryToEdit = null
            }
        )
    }
}

@Composable
fun SearchNotesBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotezyColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.cardSurface,
        shadowElevation = 2.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, colors.softBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = colors.bodySoftText,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_notes_placeholder),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.secondaryText
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.primaryText),
                    cursorBrush = SolidColor(colors.accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_notes_input")
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = colors.bodySoftText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
