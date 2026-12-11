package com.example.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.TodoEntity
import com.example.ui.NotezyUiState
import com.example.ui.TodoFilter
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HeaderIconSquareButton
import com.example.ui.theme.LocalNotezyColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatTodoDueDate(timestamp: Long): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = timestamp }
    val sameYear = now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
    val dayDiff = target.get(Calendar.DAY_OF_YEAR) - now.get(Calendar.DAY_OF_YEAR)

    val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
    val timeStr = timeFmt.format(Date(timestamp)).lowercase(Locale.getDefault())

    return when {
        sameYear && dayDiff == 0 -> "Today $timeStr"
        sameYear && dayDiff == 1 -> "Tomorrow $timeStr"
        sameYear && dayDiff == -1 -> "Yesterday $timeStr"
        sameYear -> SimpleDateFormat("dd MMM, h:mm a", Locale.getDefault()).format(Date(timestamp))
        else -> SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault()).format(Date(timestamp))
    }
}

private fun showDateTimePicker(
    context: Context,
    initialMillis: Long? = null,
    onDateTimeSelected: (Long) -> Unit
) {
    val calendar = Calendar.getInstance()
    if (initialMillis != null && initialMillis > 0) {
        calendar.timeInMillis = initialMillis
    }

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            val timePickerDialog = TimePickerDialog(
                context,
                { _, hourOfDay, minuteOfHour ->
                    val resultCal = Calendar.getInstance().apply {
                        set(Calendar.YEAR, year)
                        set(Calendar.MONTH, month)
                        set(Calendar.DAY_OF_MONTH, dayOfMonth)
                        set(Calendar.HOUR_OF_DAY, hourOfDay)
                        set(Calendar.MINUTE, minuteOfHour)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    onDateTimeSelected(resultCal.timeInMillis)
                },
                hour,
                minute,
                false
            )
            timePickerDialog.show()
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )
    datePickerDialog.show()
}

@Composable
fun TodosScreen(
    uiState: NotezyUiState,
    onOpenMenu: () -> Unit,
    onAddTodo: (title: String, categoryId: Long?, dueDate: Long?) -> Unit,
    onUpdateTodo: (TodoEntity) -> Unit = {},
    onToggleTodo: (TodoEntity) -> Unit,
    onDeleteTodo: (Long) -> Unit,
    onClearCompleted: () -> Unit,
    onSelectFilter: (TodoFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = LocalNotezyColors.current
    var newTodoText by remember { mutableStateOf("") }
    var selectedDueDate by remember { mutableStateOf<Long?>(null) }
    val completedCount = remember(uiState.todos) { uiState.todos.count { it.isCompleted } }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* Handled */ }
    )

    fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    fun submitTodo() {
        if (newTodoText.isNotBlank()) {
            onAddTodo(newTodoText.trim(), null, selectedDueDate)
            newTodoText = ""
            selectedDueDate = null
        }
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HeaderIconSquareButton(
                    icon = Icons.Filled.DragHandle,
                    contentDescription = stringResource(R.string.cd_open_menu),
                    onClick = onOpenMenu
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = stringResource(R.string.header_todos),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.primaryText
                )
            }
            if (completedCount > 0) {
                TextButton(onClick = onClearCompleted) {
                    Text(
                        text = stringResource(R.string.todo_clear_completed),
                        color = colors.accent,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Add Quick To-do Input Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = colors.cardSurface,
            shadowElevation = 2.dp,
            tonalElevation = 0.dp,
            border = BorderStroke(1.dp, colors.softBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (newTodoText.isEmpty()) {
                            Text(
                                text = stringResource(R.string.todo_input_placeholder),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.secondaryText
                            )
                        }
                        BasicTextField(
                            value = newTodoText,
                            onValueChange = { newTodoText = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.primaryText),
                            cursorBrush = SolidColor(colors.accent),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { submitTodo() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("todo_input")
                        )
                    }

                    IconButton(
                        onClick = {
                            requestNotificationPermissionIfNeeded()
                            showDateTimePicker(context, selectedDueDate) { timestamp ->
                                selectedDueDate = timestamp
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (selectedDueDate != null) Icons.Filled.NotificationsActive else Icons.Outlined.Event,
                            contentDescription = "Set Date & Time",
                            tint = if (selectedDueDate != null) colors.accent else colors.secondaryText,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Button(
                        onClick = { submitTodo() },
                        enabled = newTodoText.isNotBlank(),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent
                        ),
                        modifier = Modifier.testTag("todo_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.todo_add))
                    }
                }

                if (selectedDueDate != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.activePillBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatTodoDueDate(selectedDueDate!!),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.accent
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear date",
                            tint = colors.accent,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { selectedDueDate = null }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Filter Chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TodoFilterChip(
                label = stringResource(R.string.todo_filter_all),
                selected = uiState.todoFilter == TodoFilter.ALL,
                onClick = { onSelectFilter(TodoFilter.ALL) }
            )
            TodoFilterChip(
                label = stringResource(R.string.todo_filter_active),
                selected = uiState.todoFilter == TodoFilter.ACTIVE,
                onClick = { onSelectFilter(TodoFilter.ACTIVE) }
            )
            TodoFilterChip(
                label = stringResource(R.string.todo_filter_done),
                selected = uiState.todoFilter == TodoFilter.DONE,
                onClick = { onSelectFilter(TodoFilter.DONE) }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (uiState.filteredTodos.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Outlined.CheckCircle,
                title = stringResource(R.string.empty_todos_title),
                subtitle = stringResource(R.string.empty_todos_subtitle)
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 96.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(uiState.filteredTodos, key = { it.id }) { todo ->
                    val isOverdue = todo.dueDate != null && !todo.isCompleted && todo.dueDate < System.currentTimeMillis()

                    Surface(
                        onClick = { onToggleTodo(todo) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("todo_item_${todo.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.cardSurface,
                        border = BorderStroke(1.dp, colors.softBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (todo.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (todo.isCompleted) colors.accent else colors.secondaryText,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = todo.title,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    ),
                                    color = if (todo.isCompleted) colors.secondaryText else colors.primaryText
                                )
                                if (todo.dueDate != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        val dateColor = when {
                                            todo.isCompleted -> colors.secondaryText
                                            isOverdue -> Color(0xFFE86375)
                                            else -> colors.accent
                                        }
                                        Icon(
                                            imageVector = if (!todo.isCompleted && isOverdue) Icons.Filled.Event else Icons.Outlined.Notifications,
                                            contentDescription = null,
                                            tint = dateColor,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = (if (isOverdue && !todo.isCompleted) "Overdue • " else "") + formatTodoDueDate(todo.dueDate),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            color = dateColor
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = {
                                    requestNotificationPermissionIfNeeded()
                                    showDateTimePicker(context, todo.dueDate) { newTime ->
                                        onUpdateTodo(todo.copy(dueDate = newTime))
                                    }
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (todo.dueDate != null) Icons.Filled.Event else Icons.Outlined.Event,
                                    contentDescription = "Edit date",
                                    tint = if (todo.dueDate != null) colors.accent else colors.secondaryText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            IconButton(
                                onClick = { onDeleteTodo(todo.id) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = stringResource(R.string.action_delete),
                                    tint = colors.secondaryText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodoFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalNotezyColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.accent else colors.cardSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) colors.onAccent else colors.bodySoftText
        )
    }
}
