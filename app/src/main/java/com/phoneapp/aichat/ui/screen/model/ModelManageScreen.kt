package com.phoneapp.aichat.ui.screen.model

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelManageScreen(
    onEditModel: (Long) -> Unit,
    onAddModel: () -> Unit,
    viewModel: ModelManageViewModel = hiltViewModel()
) {
    val models by viewModel.models.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf<ModelConnectionEntity?>(null) }
    var showForceDeleteDialog by remember { mutableStateOf<ModelConnectionEntity?>(null) }
    var hasReferences by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("模型管理") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddModel) {
                Icon(Icons.Default.Add, contentDescription = "添加模型")
            }
        }
    ) { padding ->
        if (models.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "暂无模型连接，点击右下角添加",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(models, key = { it.id }) { model ->
                    ListItem(
                        modifier = Modifier.clickable { onEditModel(model.id) },
                        headlineContent = { Text(model.name) },
                        supportingContent = {
                            Column {
                                Text(model.modelName, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    model.baseUrl,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        trailingContent = {
                            IconButton(onClick = {
                                showDeleteDialog = model
                            }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "删除",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    )
                }
            }
        }
    }

    val scope = rememberCoroutineScope()

    showDeleteDialog?.let { model ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("删除模型") },
            text = { Text("确定删除「${model.name}」？") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        val refs = viewModel.hasConversationsForModel(model.id)
                        showDeleteDialog = null
                        if (refs) {
                            hasReferences = true
                            showForceDeleteDialog = model
                        } else {
                            viewModel.deleteModel(model.id)
                        }
                    }
                }) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) { Text("取消") }
            }
        )
    }

    showForceDeleteDialog?.let { model ->
        AlertDialog(
            onDismissRequest = { showForceDeleteDialog = null },
            title = { Text("警告") },
            text = { Text("「${model.name}」正在被会话引用，删除后相关会话将无法正常使用。确定继续删除？") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteModel(model.id)
                    showForceDeleteDialog = null
                }) { Text("强制删除") }
            },
            dismissButton = {
                TextButton(onClick = { showForceDeleteDialog = null }) { Text("取消") }
            }
        )
    }
}
