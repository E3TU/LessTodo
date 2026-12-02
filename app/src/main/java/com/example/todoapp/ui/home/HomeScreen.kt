package com.example.todoapp.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoapp.ui.icons.AppIcons
import com.example.todoapp.ui.navigation.Destination
import com.example.todoapp.ui.todo.Todo
import com.example.todoapp.ui.todo.TodoBottomSheet
import com.example.todoapp.ui.todo.TodoViewModel
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    selectedTab: Destination,
    contentPadding: PaddingValues,
    snackbarHostState: SnackbarHostState,
    viewModel: TodoViewModel = viewModel()
) {
    val todos by viewModel.todos.collectAsStateWithLifecycle()
    // Hoisted so filtering only reruns when the todo list itself changes, not on every recomposition.
    val activeTodos by remember { derivedStateOf { todos.filterNot { it.completed } } }
    val completedTodos by remember { derivedStateOf { todos.filter { it.completed } } }
    val scope = rememberCoroutineScope()
    var showBottomSheet by remember { mutableStateOf(false) }
    var editingTodo by remember { mutableStateOf<Todo?>(null) }
    val todoListState = rememberLazyListState()
    val completedListState = rememberLazyListState()

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                val forward = targetState == Destination.COMPLETED
                (slideInHorizontally { width -> if (forward) width else -width } + fadeIn())
                    .togetherWith(
                        slideOutHorizontally { width -> if (forward) -width else width } + fadeOut()
                    )
            },
            label = "todoTabs"
        ) { tab ->
            val listState =
                if (tab == Destination.TODO) todoListState else completedListState
            val tabTodos =
                if (tab == Destination.TODO) activeTodos else completedTodos

            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(
                    start = contentPadding.calculateStartPadding(LocalLayoutDirection.current) + 16.dp,
                    top = contentPadding.calculateTopPadding() + 16.dp,
                    end = contentPadding.calculateEndPadding(LocalLayoutDirection.current) + 16.dp,
                    bottom = contentPadding.calculateBottomPadding() + 88.dp
                ),
                modifier = Modifier.fillMaxSize()
            ) {
                if (tabTodos.isEmpty()) {
                    item(key = "empty-state") {
                        EmptyState(tab = tab)
                    }
                }
                items(
                    tabTodos,
                    key = { it.id }
                ) { todo ->
                    TodoRow(
                        todo = todo,
                        modifier = Modifier.animateItem(),
                        onClick = {
                            editingTodo = todo
                            showBottomSheet = true
                        },
                        onToggle = { viewModel.toggle(todo) },
                        onDelete = {
                            viewModel.delete(todo)
                            scope.launch {
                                val result = snackbarHostState.showSnackbar(
                                    message = "Todo deleted",
                                    actionLabel = "Undo",
                                    withDismissAction = true
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    viewModel.restore(todo)
                                }
                            }
                        }
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = contentPadding.calculateEndPadding(LocalLayoutDirection.current) + 16.dp,
                    bottom = contentPadding.calculateBottomPadding() + 16.dp
                ),
            onClick = {
                editingTodo = null
                showBottomSheet = true
            },
            icon = {
                Icon(
                    imageVector = AppIcons.Add,
                    contentDescription = "Add Todo"
                )
            },
            text = {
                Text("Add Todo")
            }
        )
    }
    if (showBottomSheet) {
        TodoBottomSheet(
            todo = editingTodo,
            onDismiss = {
                showBottomSheet = false
            },
            onConfirm = { id, title, description ->
                if (id == null) {
                    viewModel.addTodo(title, description)
                } else {
                    viewModel.updateTodo(id, title, description)
                }
                showBottomSheet = false
            }
        )
    }
}

@Composable
private fun EmptyState(tab: Destination) {
    val (title, hint) = when (tab) {
        Destination.TODO -> "No todos yet" to "Tap Add Todo to create your first one."
        Destination.COMPLETED -> "Nothing completed yet" to "Check off a todo and it shows up here."
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = hint,
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun TodoRow(
    todo: Todo,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(vertical = 24.dp, horizontal = 12.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = todo.completed, onCheckedChange = { onToggle() })
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = todo.title,
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 19.sp,
                textDecoration = if (todo.completed) TextDecoration.LineThrough else null,
                color = if (todo.completed) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface
            )
            if (todo.description.isNotBlank()) {
                Text(
                    text = todo.description,
                    style = MaterialTheme.typography.bodyMedium,
                    textDecoration = if (todo.completed) TextDecoration.LineThrough else null,
                    color = if (todo.completed) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface
                )
            }
        }
        IconButton(onClick = onClick) {
            Icon(
                AppIcons.Edit,
                contentDescription = "Edit",
                tint = MaterialTheme.colorScheme.primary
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                AppIcons.Delete,
                contentDescription = "Delete",
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}
