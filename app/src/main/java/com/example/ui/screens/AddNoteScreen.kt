package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.CategoryEntity
import com.example.data.local.NoteEntity
import com.example.data.model.ChecklistItem
import com.example.data.model.NoteBodySize
import com.example.data.model.NoteFormatting
import com.example.data.model.NoteJsonCodec
import com.example.data.storage.MediaStorageHelper
import com.example.ui.components.HeaderIconSquareButton
import com.example.ui.components.formatEditorTimestamp
import com.example.ui.theme.LocalNotezyColors
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun AddNoteScreen(
    noteId: Long,
    categories: List<CategoryEntity>,
    defaultCategoryId: Long,
    loadNote: suspend (Long) -> NoteEntity?,
    onBack: () -> Unit,
    onSave: (
        id: Long,
        title: String,
        content: String,
        categoryId: Long,
        isFavorite: Boolean,
        checklist: List<ChecklistItem>,
        imagePaths: List<String>,
        sketchPath: String?,
        formatting: NoteFormatting
    ) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotezyColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableLongStateOf(defaultCategoryId) }
    var isFavorite by remember { mutableStateOf(false) }
    var timestamp by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val checklist = remember { mutableStateListOf<ChecklistItem>() }
    val imagePaths = remember { mutableStateListOf<String>() }
    var sketchPath by remember { mutableStateOf<String?>(null) }
    var formatting by remember { mutableStateOf(NoteFormatting()) }

    var showFormattingBar by remember { mutableStateOf(false) }
    var showHandwritingDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var previewImagePath by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(noteId) {
        if (noteId > 0L) {
            loadNote(noteId)?.let { existing ->
                title = existing.title
                content = existing.content
                selectedCategoryId = existing.categoryId
                isFavorite = existing.isFavorite
                timestamp = existing.updatedAt
                checklist.clear()
                checklist.addAll(NoteJsonCodec.decodeChecklist(existing.checklistJson))
                imagePaths.clear()
                imagePaths.addAll(NoteJsonCodec.decodeStringList(existing.imagePathsJson))
                sketchPath = existing.sketchPath
                formatting = NoteJsonCodec.decodeFormatting(existing.textStyleJson)
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                scope.launch {
                    val savedPath = MediaStorageHelper.copyImageToInternalStorage(context, uri)
                    if (savedPath != null) {
                        imagePaths.add(savedPath)
                    }
                }
            }
        }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding()
    ) {
        // Top Header: Back button + "Add Notes" + Checkmark Save
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HeaderIconSquareButton(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.cd_back),
                    onClick = onBack,
                    modifier = Modifier.testTag("editor_back_button")
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = stringResource(if (noteId > 0L) R.string.header_edit_note else R.string.header_add_notes),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.primaryText
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = { isFavorite = !isFavorite },
                    modifier = Modifier.testTag("editor_favorite_button")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = stringResource(R.string.cd_favorite_toggle),
                        tint = if (isFavorite) colors.accent else colors.bodySoftText
                    )
                }
                if (noteId > 0L) {
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("editor_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_note),
                            tint = colors.bodySoftText
                        )
                    }
                }
                IconButton(
                    onClick = {
                        onSave(
                            noteId,
                            title,
                            content,
                            selectedCategoryId,
                            isFavorite,
                            checklist.toList(),
                            imagePaths.toList(),
                            sketchPath,
                            formatting
                        )
                    },
                    modifier = Modifier.testTag("editor_save_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = stringResource(R.string.cd_save_note),
                        tint = colors.primaryText,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        // Scrollable Note Body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Title Row + Timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryText
                )
                Text(
                    text = formatEditorTimestamp(timestamp),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primaryText
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title Input Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = colors.cardSurface,
                shadowElevation = 2.dp,
                tonalElevation = 0.dp,
                border = BorderStroke(1.dp, colors.softBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    if (title.isEmpty()) {
                        Text(
                            text = stringResource(R.string.placeholder_note_title),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.secondaryText
                        )
                    }
                    BasicTextField(
                        value = title,
                        onValueChange = { title = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium,
                            color = colors.primaryText
                        ),
                        cursorBrush = SolidColor(colors.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_title_input")
                    )
                }
            }

            // Compact Category Selector Pills
            if (categories.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(categories, key = { it.id }) { cat ->
                        val isSelected = selectedCategoryId == cat.id
                        val bg = if (isSelected) Color(cat.iconColorHex) else colors.cardSurface
                        val textColor = if (isSelected) Color.White else colors.primaryText
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color.Transparent else colors.softBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedCategoryId = cat.id }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = textColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Description Heading
            Text(
                text = stringResource(R.string.label_description),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.primaryText
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Large Description / Editor Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 320.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardSurface,
                shadowElevation = 2.dp,
                tonalElevation = 0.dp,
                border = BorderStroke(1.dp, colors.softBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    val bodyTextStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = formatting.bodySize.spValue.sp,
                        lineHeight = (formatting.bodySize.spValue + 8f).sp,
                        fontWeight = if (formatting.isBold) FontWeight.SemiBold else FontWeight.Normal,
                        fontStyle = if (formatting.isItalic) FontStyle.Italic else FontStyle.Normal,
                        color = colors.bodySoftText
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 160.dp)
                    ) {
                        if (content.isEmpty()) {
                            Text(
                                text = stringResource(R.string.placeholder_note_body),
                                style = bodyTextStyle.copy(color = colors.secondaryText)
                            )
                        }
                        BasicTextField(
                            value = content,
                            onValueChange = { content = it },
                            textStyle = bodyTextStyle,
                            cursorBrush = SolidColor(colors.accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 160.dp)
                                .testTag("editor_body_input")
                        )
                    }

                    // Inline Checklist Items
                    if (checklist.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        checklist.forEachIndexed { index, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.isChecked,
                                    onCheckedChange = { checked ->
                                        checklist[index] = item.copy(isChecked = checked)
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = colors.accent,
                                        uncheckedColor = colors.secondaryText
                                    )
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    if (item.text.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.checklist_placeholder),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.secondaryText
                                        )
                                    }
                                    BasicTextField(
                                        value = item.text,
                                        onValueChange = { newText ->
                                            checklist[index] = item.copy(text = newText)
                                        },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (item.isChecked) colors.secondaryText else colors.primaryText,
                                            textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        cursorBrush = SolidColor(colors.accent),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                IconButton(
                                    onClick = { checklist.removeAt(index) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = stringResource(R.string.action_delete),
                                        tint = colors.secondaryText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        TextButton(
                            onClick = { checklist.add(ChecklistItem(text = "")) }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.checklist_add_item),
                                color = colors.accent
                            )
                        }
                    }

                    // Attached Gallery Photos
                    if (imagePaths.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(imagePaths) { path ->
                                Box(
                                    modifier = Modifier
                                        .size(96.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(1.dp, colors.softBorder, RoundedCornerShape(12.dp))
                                        .clickable { previewImagePath = path }
                                ) {
                                    AsyncImage(
                                        model = File(path),
                                        contentDescription = "Attached photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.55f))
                                            .clickable { imagePaths.remove(path) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Remove photo",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Attached Handwriting Sketch
                    if (sketchPath != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(1.dp, colors.softBorder, RoundedCornerShape(12.dp))
                                .clickable { previewImagePath = sketchPath }
                        ) {
                            AsyncImage(
                                model = File(sketchPath!!),
                                contentDescription = "Handwriting sketch",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.55f))
                                    .clickable { sketchPath = null },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove sketch",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Formatting Bar (toggled by Formatting tool)
        AnimatedVisibility(visible = showFormattingBar) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                shape = RoundedCornerShape(14.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.softBorder),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FormattingToggleChip(
                            icon = Icons.Filled.FormatBold,
                            label = "Bold",
                            active = formatting.isBold,
                            onClick = { formatting = formatting.copy(isBold = !formatting.isBold) }
                        )
                        FormattingToggleChip(
                            icon = Icons.Filled.FormatItalic,
                            label = "Italic",
                            active = formatting.isItalic,
                            onClick = { formatting = formatting.copy(isItalic = !formatting.isItalic) }
                        )
                        FormattingToggleChip(
                            icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                            label = "Bullet",
                            active = false,
                            onClick = {
                                val prefix = if (content.isEmpty() || content.endsWith("\n")) "• " else "\n• "
                                content += prefix
                            }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        NoteBodySize.entries.forEach { sizeOption ->
                            val selected = formatting.bodySize == sizeOption
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) colors.accent else Color.Transparent)
                                    .clickable { formatting = formatting.copy(bodySize = sizeOption) }
                                    .padding(horizontal = 9.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = sizeOption.label.first().toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) colors.onAccent else colors.primaryText
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Toolbar: Checklist, Formatting, Gallery, Handwriting
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = colors.screenBackground
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorToolbarAction(
                    icon = Icons.Outlined.CheckBox,
                    label = stringResource(R.string.tool_checklist),
                    active = checklist.isNotEmpty(),
                    onClick = {
                        checklist.add(ChecklistItem(text = ""))
                    },
                    modifier = Modifier.testTag("tool_checklist")
                )
                EditorToolbarTextAction(
                    badgeText = "Aa",
                    label = stringResource(R.string.tool_formatting),
                    active = showFormattingBar,
                    onClick = { showFormattingBar = !showFormattingBar },
                    modifier = Modifier.testTag("tool_formatting")
                )
                EditorToolbarAction(
                    icon = Icons.Outlined.Image,
                    label = stringResource(R.string.tool_gallery),
                    active = imagePaths.isNotEmpty(),
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("tool_gallery")
                )
                EditorToolbarAction(
                    icon = Icons.Outlined.Draw,
                    label = stringResource(R.string.tool_handwriting),
                    active = sketchPath != null,
                    onClick = { showHandwritingDialog = true },
                    modifier = Modifier.testTag("tool_handwriting")
                )
            }
        }
    }

    if (showHandwritingDialog) {
        HandwritingPadDialog(
            onDismiss = { showHandwritingDialog = false },
            onSaveBitmap = { bitmap ->
                scope.launch {
                    val saved = MediaStorageHelper.saveSketchBitmap(context, bitmap)
                    if (saved != null) {
                        sketchPath = saved
                    }
                    showHandwritingDialog = false
                }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = colors.cardSurface,
            title = { Text("Delete this note?", color = colors.primaryText) },
            text = { Text("This note will be permanently removed from your device.", color = colors.secondaryText) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(noteId)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE86375))
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel), color = colors.secondaryText)
                }
            }
        )
    }

    if (previewImagePath != null) {
        Dialog(onDismissRequest = { previewImagePath = null }) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.cardSurface
            ) {
                Box(modifier = Modifier.padding(12.dp)) {
                    AsyncImage(
                        model = File(previewImagePath!!),
                        contentDescription = "Attachment preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    IconButton(
                        onClick = { previewImagePath = null },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            .size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close preview",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormattingToggleChip(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalNotezyColors.current
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) colors.activePillBg else Color.Transparent)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) colors.accent else colors.primaryText,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun EditorToolbarAction(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotezyColors.current
    val tint = if (active) colors.accent else colors.bodySoftText
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) colors.accent else colors.bodySoftText
        )
    }
}

@Composable
private fun EditorToolbarTextAction(
    badgeText: String,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotezyColors.current
    val tint = if (active) colors.accent else colors.bodySoftText
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = badgeText,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp
            ),
            color = tint
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) colors.accent else colors.bodySoftText
        )
    }
}
