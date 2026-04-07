package com.example.todolab.uiscreen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todolab.data.Task
import com.example.todolab.viewmodel.TaskViewModel
import com.example.todolab.viewmodel.TaskViewModelFactory
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen() {
    val context = LocalContext.current
    // pick ViewModel
    val viewModel: TaskViewModel = viewModel(factory = TaskViewModelFactory(context))
    // put states from
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    // states to manage
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Мои задачи") },
                colors = TopAppBarDefaults.topAppBarColors(
                    //containerColor = MaterialTheme.colorScheme.primaryContainer
                    containerColor = Color(0xFF8C6B58),
                    titleContentColor = Color(0xFFF0F1F3)
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true } , containerColor = Color(
                0xFF8C6B58
            )) {
                Icon(Icons.Default.Add, contentDescription = "Добавить")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                tasks.isEmpty() -> Text(
                    text = "Нет задач. Нажмите + для добавления.",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tasks, key = { it.id }) { task ->
                        TaskItem(
                            task = task,
                            onToggle = { viewModel.toggleCompletion(task) },
                            onEdit = { editingTask = task },
                            onDelete = { viewModel.deleteTask(task) }
                        )
                    }
                }
            }
        }
    }

    // add new task
    if (showAddDialog) {
        AddEditTaskDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, description ->
                viewModel.addTask(title, description.takeIf { it.isNotBlank() })
                showAddDialog = false
            }
        )
    }

    // change task
    editingTask?.let { task ->
        AddEditTaskDialog(
            initialTitle = task.title,
            initialDescription = task.description ?: "",
            onDismiss = { editingTask = null },
            onConfirm = { title, description ->
                val updated = task.copy(
                    title = title,
                    description = description.takeIf { it.isNotBlank() }
                )
                viewModel.updateTask(updated)
                editingTask = null
            }
        )
    }
}