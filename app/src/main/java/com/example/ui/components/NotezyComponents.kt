package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CategoryEntity
import com.example.data.local.NoteEntity
import com.example.data.model.NoteJsonCodec
import com.example.ui.theme.LocalNotezyColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class BottomTab {
    NOTES, FAVORITES, TODOS, SETTINGS
}

fun categoryIconFor(iconKey: String): ImageVector = when (iconKey) {
    "person" -> Icons.Filled.Person
    "work" -> Icons.Filled.BusinessCenter
    "study" -> Icons.Filled.MenuBook
    "ideas" -> Icons.Filled.Lightbulb
    "health" -> Icons.Filled.Favorite
    "travel" -> Icons.Filled.Flight
    "home" -> Icons.Filled.Home
    "shopping" -> Icons.Filled.ShoppingCart
    "code" -> Icons.Filled.Code
    "star" -> Icons.Filled.Star
    "fitness" -> Icons.Filled.FitnessCenter
    "music" -> Icons.Filled.MusicNote
    "food" -> Icons.Filled.Restaurant
    "finance" -> Icons.Filled.AttachMoney
    "event" -> Icons.Filled.Event
    "camera" -> Icons.Filled.PhotoCamera
    "book" -> Icons.Filled.Book
    "art" -> Icons.Filled.Palette
    "movie" -> Icons.Filled.Movie
    "pets" -> Icons.Filled.Pets
    "games" -> Icons.Filled.SportsEsports
    "school" -> Icons.Filled.School
    "car" -> Icons.Filled.DirectionsCar
    "tools" -> Icons.Filled.Build
    "lock" -> Icons.Filled.Lock
    "chat" -> Icons.AutoMirrored.Filled.Chat
    "coffee" -> Icons.Filled.Coffee
    "gift" -> Icons.Filled.CardGiftcard
    "phone" -> Icons.Filled.Phone
    "notifications" -> Icons.Filled.Notifications
    else -> Icons.Filled.Star
}

data class CategoryPresetStyle(
    val bgColorHex: Long,
    val iconColorHex: Long
)

val categoryStylePresets = listOf(
    CategoryPresetStyle(0xFFEDE4FD, 0xFF6B35B8),
    CategoryPresetStyle(0xFFD9F3E7, 0xFF1C7A50),
    CategoryPresetStyle(0xFFFFECC6, 0xFFA36300),
    CategoryPresetStyle(0xFFDCEEFF, 0xFF2262B5),
    CategoryPresetStyle(0xFFFFDFE4, 0xFFB83046),
    CategoryPresetStyle(0xFFDDF3F7, 0xFF1F7487),
    CategoryPresetStyle(0xFFFFF0D4, 0xFFD97706),
    CategoryPresetStyle(0xFFE2E8F0, 0xFF475569)
)

val categoryIconPresets = listOf(
    "person", "work", "study", "ideas", "health",
    "travel", "home", "shopping", "code", "star",
    "fitness", "music", "food", "finance", "event",
    "camera", "book", "art", "movie", "pets",
    "games", "school", "car", "tools", "lock",
    "chat", "coffee", "gift", "phone", "notifications"
)

fun formatNoteCardDate(timestamp: Long): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = timestamp }
    val sameYear = now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
    val dayDiff = now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR)

    return when {
        sameYear && dayDiff == 0 -> {
            val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
            "Today ${timeFmt.format(Date(timestamp)).lowercase(Locale.getDefault())}"
        }
        sameYear && dayDiff == 1 -> "Yesterday"
        else -> SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date(timestamp))
    }
}

fun formatEditorTimestamp(timestamp: Long): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = timestamp }
    val sameYear = now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
    val dayDiff = now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR)
    val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
    val timeText = timeFmt.format(Date(timestamp)).lowercase(Locale.getDefault())
    return when {
        sameYear && dayDiff == 0 -> "Today $timeText"
        sameYear && dayDiff == 1 -> "Yesterday $timeText"
        else -> SimpleDateFormat("dd MMM, h:mm a", Locale.getDefault()).format(Date(timestamp))
    }
}

@Composable
fun HeaderIconSquareButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotezyColors.current
    Surface(
        onClick = onClick,
        modifier = modifier.size(44.dp),
        shape = RoundedCornerShape(12.dp),
        color = colors.cardSurface,
        shadowElevation = 2.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, colors.softBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = colors.primaryText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CategorySquareItem(
    category: CategoryEntity,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotezyColors.current
    val bgColor = if (colors.isDark) Color(category.iconColorHex).copy(alpha = 0.20f) else Color(category.bgColorHex)
    val iconTint = if (colors.isDark) Color(category.iconColorHex).copy(alpha = 0.90f) else Color(category.iconColorHex)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .width(62.dp)
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 2.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(bgColor)
                .then(
                    if (isSelected) {
                        Modifier.border(2.dp, colors.accent, RoundedCornerShape(15.dp))
                    } else {
                        Modifier
                    }
                )
        ) {
            Icon(
                imageVector = categoryIconFor(category.iconKey),
                contentDescription = category.name,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = category.name,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 12.sp
            ),
            color = if (isSelected) colors.accent else colors.primaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AddCategorySquareButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotezyColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.width(62.dp)
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier
                .size(54.dp)
                .testTag("add_category_button"),
            shape = RoundedCornerShape(15.dp),
            color = colors.cardSurface,
            shadowElevation = 2.dp,
            tonalElevation = 0.dp,
            border = BorderStroke(1.dp, colors.softBorder)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.cd_add_category),
                    tint = colors.bodySoftText,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.height(16.dp)
        )
    }
}

@Composable
fun NotePreviewCard(
    note: NoteEntity,
    categoryName: String?,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotezyColors.current
    val checklist = remember(note.checklistJson) { NoteJsonCodec.decodeChecklist(note.checklistJson) }
    val images = remember(note.imagePathsJson) { NoteJsonCodec.decodeStringList(note.imagePathsJson) }

    val previewText = remember(note.content, checklist) {
        when {
            note.content.isNotBlank() -> note.content.replace("\n", " ")
            checklist.isNotEmpty() -> checklist.joinToString(" • ") {
                (if (it.isChecked) "✓ " else "○ ") + it.text
            }
            images.isNotEmpty() || note.sketchPath != null -> "Includes attached media"
            else -> "No additional text"
        }
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("note_card_${note.id}"),
        shape = RoundedCornerShape(16.dp),
        color = colors.cardSurface,
        shadowElevation = 2.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, colors.softBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = colors.primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatNoteCardDate(note.updatedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.secondaryText
                    )
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("favorite_toggle_${note.id}")
                    ) {
                        Icon(
                            imageVector = if (note.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = stringResource(R.string.cd_favorite_toggle),
                            tint = if (note.isFavorite) colors.accent else colors.secondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = previewText,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.bodySoftText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (categoryName != null && (checklist.isNotEmpty() || images.isNotEmpty() || note.sketchPath != null)) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val doneCount = checklist.count { it.isChecked }
                    if (checklist.isNotEmpty()) {
                        MetadataPill(text = "$doneCount/${checklist.size} tasks")
                    }
                    if (images.isNotEmpty()) {
                        MetadataPill(text = "${images.size} photo${if (images.size > 1) "s" else ""}")
                    }
                    if (note.sketchPath != null) {
                        MetadataPill(text = "Sketch")
                    }
                }
            }
        }
    }
}

@Composable
private fun MetadataPill(text: String) {
    val colors = LocalNotezyColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(colors.activePillBg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = colors.accent
        )
    }
}

@Composable
fun NotezyBottomBar(
    currentTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotezyColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.cardSurface,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.softBorder)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
            BottomNavTabItem(
                label = stringResource(R.string.nav_notes),
                selectedIcon = Icons.Filled.Description,
                unselectedIcon = Icons.Outlined.Description,
                selected = currentTab == BottomTab.NOTES,
                onClick = { onSelectTab(BottomTab.NOTES) },
                modifier = Modifier.testTag("nav_notes")
            )
            BottomNavTabItem(
                label = stringResource(R.string.nav_favorites),
                selectedIcon = Icons.Filled.Star,
                unselectedIcon = Icons.Outlined.StarOutline,
                selected = currentTab == BottomTab.FAVORITES,
                onClick = { onSelectTab(BottomTab.FAVORITES) },
                modifier = Modifier.testTag("nav_favorites")
            )
            BottomNavTabItem(
                label = stringResource(R.string.nav_todos),
                selectedIcon = Icons.Filled.CheckCircle,
                unselectedIcon = Icons.Outlined.CheckCircle,
                selected = currentTab == BottomTab.TODOS,
                onClick = { onSelectTab(BottomTab.TODOS) },
                modifier = Modifier.testTag("nav_todos")
            )
            BottomNavTabItem(
                label = stringResource(R.string.nav_settings),
                selectedIcon = Icons.Filled.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                selected = currentTab == BottomTab.SETTINGS,
                onClick = { onSelectTab(BottomTab.SETTINGS) },
                modifier = Modifier.testTag("nav_settings")
            )
            }
        }
    }
}

@Composable
private fun BottomNavTabItem(
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotezyColors.current
    val tint by animateColorAsState(
        targetValue = if (selected) colors.primaryText else colors.secondaryText,
        label = "navTint"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) colors.activePillBg else Color.Transparent)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = if (selected) colors.accent else colors.bodySoftText,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = tint
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotezyColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.softBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.activePillBg)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.primaryText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondaryText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CategoryDialog(
    categoryToEdit: CategoryEntity? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, iconKey: String, bgColorHex: Long, iconColorHex: Long) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val colors = LocalNotezyColors.current
    val isEditMode = categoryToEdit != null

    var name by remember(categoryToEdit) { mutableStateOf(categoryToEdit?.name ?: "") }

    var selectedColorIndex by remember(categoryToEdit) {
        val foundIndex = categoryStylePresets.indexOfFirst {
            it.bgColorHex == categoryToEdit?.bgColorHex && it.iconColorHex == categoryToEdit?.iconColorHex
        }
        mutableIntStateOf(if (foundIndex >= 0) foundIndex else 0)
    }

    var selectedIconKey by remember(categoryToEdit) {
        mutableStateOf(categoryToEdit?.iconKey ?: categoryIconPresets.first())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        title = {
            Text(
                text = stringResource(if (isEditMode) R.string.dialog_edit_category_title else R.string.dialog_new_category_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.primaryText
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 18) name = it },
                    label = { Text(stringResource(R.string.label_category_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("category_name_input")
                )

                // Color Presets Selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    categoryStylePresets.forEachIndexed { index, preset ->
                        val isChosen = index == selectedColorIndex
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(preset.bgColorHex))
                                .border(
                                    width = if (isChosen) 2.5.dp else 1.dp,
                                    color = if (isChosen) colors.accent else colors.softBorder,
                                    shape = CircleShape
                                )
                                .clickable { selectedColorIndex = index },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Color(preset.iconColorHex))
                            )
                        }
                    }
                }

                // Icon Presets Selection Label
                Text(
                    text = stringResource(R.string.label_select_icon),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.secondaryText
                )

                // Icon Presets Grid (5 per row)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    categoryIconPresets.chunked(5).forEach { rowKeys ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            rowKeys.forEach { key ->
                                val isChosen = key == selectedIconKey
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isChosen) colors.activePillBg else Color.Transparent)
                                        .border(
                                            width = if (isChosen) 2.dp else 1.dp,
                                            color = if (isChosen) colors.accent else colors.softBorder,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedIconKey = key },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = categoryIconFor(key),
                                        contentDescription = key,
                                        tint = Color(categoryStylePresets[selectedColorIndex].iconColorHex),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            repeat(5 - rowKeys.size) {
                                Spacer(modifier = Modifier.size(42.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isEditMode && categoryToEdit?.id != 1L && onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFE86375))
                    ) {
                        Text(stringResource(R.string.action_delete))
                    }
                }
                Button(
                    onClick = {
                        val style = categoryStylePresets[selectedColorIndex]
                        onSave(
                            name.trim(),
                            selectedIconKey,
                            style.bgColorHex,
                            style.iconColorHex
                        )
                    },
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent
                    )
                ) {
                    Text(stringResource(if (isEditMode) R.string.action_save else R.string.action_create))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = colors.secondaryText)
            }
        }
    )
}

@Composable
fun NewCategoryDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, iconKey: String, bgColorHex: Long, iconColorHex: Long) -> Unit
) {
    CategoryDialog(
        categoryToEdit = null,
        onDismiss = onDismiss,
        onSave = onCreate
    )
}
