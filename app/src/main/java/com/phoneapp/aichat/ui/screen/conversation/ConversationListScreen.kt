package com.phoneapp.aichat.ui.screen.conversation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phoneapp.aichat.data.local.entity.ConversationEntity
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import com.phoneapp.aichat.data.local.entity.PersonaEntity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationListScreen(
    onConversationClick: (ConversationEntity) -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: ConversationListViewModel = hiltViewModel()
) {
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val models by viewModel.models.collectAsStateWithLifecycle()
    val personas by viewModel.personas.collectAsStateWithLifecycle()
    var showNewDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf<ConversationEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("会话") },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "设置")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showNewDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "新建会话")
            }
        }
    ) { padding ->
        if (conversations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "暂无会话，点击右下角新建",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(conversations, key = { it.id }) { conversation ->
                    ConversationItem(
                        conversation = conversation,
                        models = models,
                        onClick = { onConversationClick(conversation) },
                        onDelete = { viewModel.deleteConversation(conversation.id) },
                        onRename = { showRenameDialog = conversation }
                    )
                }
            }
        }
    }

    if (showNewDialog) {
        NewConversationDialog(
            models = models,
            personas = personas,
            onDismiss = { showNewDialog = false },
            onCreate = { title, modelId, personaId ->
                viewModel.createConversation(title, modelId, personaId) { convId ->
                    onConversationClick(ConversationEntity(id = convId, title = title, modelConnectionId = modelId, personaId = personaId))
                }
                showNewDialog = false
            }
        )
    }

    showRenameDialog?.let { conv ->
        RenameDialog(
            currentTitle = conv.title,
            onDismiss = { showRenameDialog = null },
            onConfirm = { newTitle ->
                viewModel.renameConversation(conv.id, newTitle)
                showRenameDialog = null
            }
        )
    }
}

@Composable
private fun ConversationItem(
    conversation: ConversationEntity,
    models: List<ModelConnectionEntity>,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onRename: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val modelName = models.find { it.id == conversation.modelConnectionId }?.name ?: "未知模型"
    val dateFormat = remember { SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()) }

    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        headlineContent = {
            Text(conversation.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        supportingContent = {
            Text(
                modelName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    dateFormat.format(Date(conversation.updatedAt)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "更多")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("重命名") },
                            onClick = { showMenu = false; onRename() }
                        )
                        DropdownMenuItem(
                            text = { Text("删除") },
                            onClick = { showMenu = false; onDelete() }
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun NewConversationDialog(
    models: List<ModelConnectionEntity>,
    personas: List<PersonaEntity>,
    onDismiss: () -> Unit,
    onCreate: (String, Long, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedModel by remember { mutableStateOf(models.firstOrNull()) }
    var selectedPersona by remember { mutableStateOf(personas.firstOrNull()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("新建会话") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("会话标题") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (models.isNotEmpty()) {
                    Text("选择模型:", style = MaterialTheme.typography.labelMedium)
                    models.forEach { model ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedModel = model }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedModel?.id == model.id,
                                onClick = { selectedModel = model }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(model.name)
                        }
                    }
                } else {
                    Text(
                        "请先在「模型」页面添加模型连接",
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (personas.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("AI 角色:", style = MaterialTheme.typography.labelMedium)
                    personas.forEach { persona ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedPersona = persona }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedPersona?.id == persona.id,
                                onClick = { selectedPersona = persona }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${persona.emoji} ${persona.name}")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank() && selectedModel != null) {
                        onCreate(title, selectedModel!!.id, selectedPersona?.id ?: 0)
                    }
                },
                enabled = title.isNotBlank() && selectedModel != null
            ) { Text("创建") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
private fun RenameDialog(
    currentTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var title by remember { mutableStateOf(currentTitle) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("重命名") },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("新标题") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = { if (title.isNotBlank()) onConfirm(title) }) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
