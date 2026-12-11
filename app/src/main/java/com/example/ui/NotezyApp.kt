package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.components.BottomTab
import com.example.ui.components.NotezyBottomBar
import com.example.ui.components.categoryIconFor
import com.example.ui.screens.AddNoteScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodosScreen
import com.example.ui.theme.LocalNotezyColors
import com.example.ui.theme.NotezyTheme
import kotlinx.coroutines.launch

const val ROUTE_MAIN = "main"
const val ROUTE_EDITOR = "editor/{noteId}"

@Composable
fun NotezyApp(
    viewModel: NotezyViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NotezyTheme(
        darkTheme = uiState.preferences.darkMode,
        textScale = uiState.preferences.textScale,
        palette = uiState.preferences.palette
    ) {
        val colors = LocalNotezyColors.current
        val navController = rememberNavController()
        var currentTab by rememberSaveable { mutableStateOf(BottomTab.NOTES) }
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        val savedMsg = stringResource(R.string.note_saved_message)
        val deletedMsg = stringResource(R.string.note_deleted_message)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.backdrop),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWideScreen = maxWidth >= 680.dp
            val containerModifier = if (isWideScreen) {
                Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxHeight()
                    .padding(vertical = 16.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(colors.screenBackground)
            } else {
                Modifier
                    .fillMaxSize()
                    .background(colors.screenBackground)
            }

            Box(modifier = containerModifier) {
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_MAIN
                ) {
                    composable(ROUTE_MAIN) {
                        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

                        ModalNavigationDrawer(
                            drawerState = drawerState,
                            drawerContent = {
                                ModalDrawerSheet(
                                    drawerContainerColor = colors.cardSurface,
                                    modifier = Modifier.width(288.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .verticalScroll(rememberScrollState())
                                            .padding(horizontal = 16.dp, vertical = 20.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(colors.accent)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.EditNote,
                                                    contentDescription = null,
                                                    tint = colors.onAccent,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = stringResource(R.string.app_name),
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = colors.primaryText
                                                )
                                                Text(
                                                    text = "${uiState.notes.size} notes • ${uiState.todos.count { !it.isCompleted }} tasks",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.secondaryText
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(18.dp))
                                        HorizontalDivider(color = colors.softBorder)
                                        Spacer(modifier = Modifier.height(12.dp))

                                        val itemColors = NavigationDrawerItemDefaults.colors(
                                            selectedContainerColor = colors.activePillBg,
                                            selectedIconColor = colors.accent,
                                            selectedTextColor = colors.primaryText,
                                            unselectedIconColor = colors.secondaryText,
                                            unselectedTextColor = colors.primaryText
                                        )

                                        NavigationDrawerItem(
                                            label = { Text(stringResource(R.string.header_all_notes)) },
                                            selected = currentTab == BottomTab.NOTES && uiState.selectedCategoryId == null,
                                            onClick = {
                                                currentTab = BottomTab.NOTES
                                                if (uiState.selectedCategoryId != null) {
                                                    viewModel.selectCategory(null)
                                                }
                                                scope.launch { drawerState.close() }
                                            },
                                            icon = { Icon(Icons.Filled.Description, contentDescription = null) },
                                            colors = itemColors
                                        )
                                        NavigationDrawerItem(
                                            label = { Text(stringResource(R.string.header_favorites)) },
                                            selected = currentTab == BottomTab.FAVORITES,
                                            onClick = {
                                                currentTab = BottomTab.FAVORITES
                                                scope.launch { drawerState.close() }
                                            },
                                            icon = { Icon(Icons.Filled.Star, contentDescription = null) },
                                            colors = itemColors
                                        )
                                        NavigationDrawerItem(
                                            label = { Text(stringResource(R.string.header_todos)) },
                                            selected = currentTab == BottomTab.TODOS,
                                            onClick = {
                                                currentTab = BottomTab.TODOS
                                                scope.launch { drawerState.close() }
                                            },
                                            icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null) },
                                            colors = itemColors
                                        )
                                        NavigationDrawerItem(
                                            label = { Text(stringResource(R.string.header_settings)) },
                                            selected = currentTab == BottomTab.SETTINGS,
                                            onClick = {
                                                currentTab = BottomTab.SETTINGS
                                                scope.launch { drawerState.close() }
                                            },
                                            icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                                            colors = itemColors
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = stringResource(R.string.section_categories),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = colors.secondaryText,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                        uiState.categories.forEach { cat ->
                                            NavigationDrawerItem(
                                                label = { Text(cat.name) },
                                                selected = currentTab == BottomTab.NOTES && uiState.selectedCategoryId == cat.id,
                                                onClick = {
                                                    currentTab = BottomTab.NOTES
                                                    if (uiState.selectedCategoryId != cat.id) {
                                                        viewModel.selectCategory(cat.id)
                                                    }
                                                    scope.launch { drawerState.close() }
                                                },
                                                icon = {
                                                    Icon(
                                                        imageVector = categoryIconFor(cat.iconKey),
                                                        contentDescription = null,
                                                        tint = Color(cat.iconColorHex)
                                                    )
                                                },
                                                colors = itemColors
                                            )
                                        }
                                    }
                                }
                            }
                        ) {
                            Scaffold(
                                containerColor = colors.screenBackground,
                                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                bottomBar = {
                                    NotezyBottomBar(
                                        currentTab = currentTab,
                                        onSelectTab = { currentTab = it }
                                    )
                                },
                                floatingActionButton = {
                                    if (currentTab == BottomTab.NOTES || currentTab == BottomTab.FAVORITES) {
                                        FloatingActionButton(
                                            onClick = { navController.navigate("editor/0") },
                                            shape = CircleShape,
                                            containerColor = colors.cardSurface,
                                            contentColor = colors.primaryText,
                                            elevation = FloatingActionButtonDefaults.elevation(
                                                defaultElevation = 3.dp,
                                                pressedElevation = 6.dp
                                            ),
                                            modifier = Modifier
                                                .size(58.dp)
                                                .testTag("fab_add_note")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Add,
                                                contentDescription = stringResource(R.string.cd_add_note),
                                                tint = colors.accent,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                val contentModifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                    .windowInsetsPadding(WindowInsets.statusBars)

                                when (currentTab) {
                                    BottomTab.NOTES -> HomeScreen(
                                        uiState = uiState,
                                        onOpenMenu = { scope.launch { drawerState.open() } },
                                        onSearchChange = viewModel::updateSearchQuery,
                                        onSelectCategory = viewModel::selectCategory,
                                        onCreateCategory = viewModel::createCategory,
                                        onUpdateCategory = viewModel::updateCategory,
                                        onDeleteCategory = viewModel::deleteCategory,
                                        onOpenNote = { noteId -> navController.navigate("editor/$noteId") },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        modifier = contentModifier
                                    )
                                    BottomTab.FAVORITES -> FavoritesScreen(
                                        uiState = uiState,
                                        onOpenMenu = { scope.launch { drawerState.open() } },
                                        onSearchChange = viewModel::updateSearchQuery,
                                        onOpenNote = { noteId -> navController.navigate("editor/$noteId") },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        modifier = contentModifier
                                    )
                                    BottomTab.TODOS -> TodosScreen(
                                        uiState = uiState,
                                        onOpenMenu = { scope.launch { drawerState.open() } },
                                        onAddTodo = viewModel::addTodo,
                                        onUpdateTodo = viewModel::updateTodo,
                                        onToggleTodo = viewModel::toggleTodo,
                                        onDeleteTodo = viewModel::deleteTodo,
                                        onClearCompleted = viewModel::clearCompletedTodos,
                                        onSelectFilter = viewModel::setTodoFilter,
                                        modifier = contentModifier
                                    )
                                    BottomTab.SETTINGS -> SettingsScreen(
                                        uiState = uiState,
                                        onOpenMenu = { scope.launch { drawerState.open() } },
                                        onSetDarkMode = viewModel::setDarkMode,
                                        onSetTextScale = viewModel::setTextScale,
                                        onSetDefaultCategory = viewModel::setDefaultCategoryId,
                                        onSetPalette = viewModel::setPalette,
                                        onBuildExportText = viewModel::buildPlainTextExport,
                                        modifier = contentModifier
                                    )
                                }
                            }
                        }
                    }

                    composable(
                        route = ROUTE_EDITOR,
                        arguments = listOf(navArgument("noteId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val noteId = backStackEntry.arguments?.getLong("noteId") ?: 0L
                        AddNoteScreen(
                            noteId = noteId,
                            categories = uiState.categories,
                            defaultCategoryId = uiState.selectedCategoryId ?: uiState.preferences.defaultCategoryId,
                            loadNote = viewModel::getNoteById,
                            onBack = { navController.popBackStack() },
                            onSave = { id, title, body, catId, fav, checklist, images, sketch, formatting ->
                                viewModel.saveNote(
                                    id = id,
                                    title = title,
                                    content = body,
                                    categoryId = catId,
                                    isFavorite = fav,
                                    checklist = checklist,
                                    imagePaths = images,
                                    sketchPath = sketch,
                                    formatting = formatting
                                ) {
                                    navController.popBackStack()
                                    scope.launch { snackbarHostState.showSnackbar(savedMsg) }
                                }
                            },
                            onDelete = { id ->
                                viewModel.deleteNote(id) {
                                    navController.popBackStack()
                                    scope.launch { snackbarHostState.showSnackbar(deletedMsg) }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
