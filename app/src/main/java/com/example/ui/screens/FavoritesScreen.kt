package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.NotezyUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HeaderIconSquareButton
import com.example.ui.components.NotePreviewCard
import com.example.ui.theme.LocalNotezyColors

@Composable
fun FavoritesScreen(
    uiState: NotezyUiState,
    onOpenMenu: () -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenNote: (Long) -> Unit,
    onToggleFavorite: (Long, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotezyColors.current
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeaderIconSquareButton(
                icon = Icons.Filled.DragHandle,
                contentDescription = stringResource(R.string.cd_open_menu),
                onClick = onOpenMenu
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = stringResource(R.string.header_favorites),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.primaryText
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        SearchNotesBar(
            query = uiState.searchQuery,
            onQueryChange = onSearchChange
        )

        Spacer(modifier = Modifier.height(18.dp))

        if (uiState.favoriteNotes.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Outlined.StarOutline,
                title = stringResource(R.string.empty_favorites_title),
                subtitle = stringResource(R.string.empty_favorites_subtitle)
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 96.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(uiState.favoriteNotes, key = { it.id }) { note ->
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
}
