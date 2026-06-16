package com.phoneapp.aichat.ui.screen.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import com.phoneapp.aichat.data.local.entity.PersonaEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onEditModel: (Long) -> Unit,
    onAddModel: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val models by viewModel.models.collectAsStateWithLifecycle()
    val personas by viewModel.personas.collectAsStateWithLifecycle()
    var showClearDialog by remember { mutableStateOf(false) }
    var cleared by remember { mutableStateOf(false) }
    var showAddPersonaDialog by remember { mutableStateOf(false) }
    var editingPersona by remember { mutableStateOf<PersonaEntity?>(null) }
    var showDeletePersonaDialog by remember { mutableStateOf<PersonaEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
            item {
                ListItem(
                    headlineContent = { Text("模型管理", style = MaterialTheme.typography.titleMedium) },
                    trailingContent = {
                        IconButton(onClick = onAddModel) {
                            Icon(Icons.Default.Add, contentDescription = "添加模型")
                        }
                    }
                )
            }
            items(models) { model ->
                ListItem(
                    headlineContent = { Text(model.name) },
                    supportingContent = { Text("${model.modelName} | ${model.baseUrl}") },
                    modifier = Modifier.clickable { onEditModel(model.id) },
                    trailingContent = {
                        IconButton(onClick = { viewModel.deleteModel(model.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "删除", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                )
            }

            item { HorizontalDivider() }

            item {
                ListItem(
                    headlineContent = { Text("AI 角色", style = MaterialTheme.typography.titleMedium) },
                    trailingContent = {
                        IconButton(onClick = { showAddPersonaDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "添加角色")
                        }
                    }
                )
            }
            items(personas) { persona ->
                ListItem(
                    headlineContent = { Text("${persona.emoji} ${persona.name}") },
                    supportingContent = {
                        Text(
                            persona.systemPrompt.take(50) + if (persona.systemPrompt.length > 50) "..." else "",
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.clickable { editingPersona = persona },
                    trailingContent = {
                        IconButton(onClick = { showDeletePersonaDialog = persona }) {
                            Icon(Icons.Default.Delete, contentDescription = "删除", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                )
            }

            item { HorizontalDivider() }

            item {
                ListItem(
                    headlineContent = { Text("清除所有聊天记录") },
                    supportingContent = { Text("删除所有会话中的消息") },
                    trailingContent = {
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(Icons.Default.DeleteForever, contentDescription = "清除", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                )
            }
            item {
                ListItem(
                    headlineContent = { Text("关于") },
                    supportingContent = { Text("TokenPlan消耗小助手 v1.0") }
                )
            }
            if (cleared) {
                item {
                    Text("已清除", color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("清除所有聊天记录") },
            text = { Text("此操作不可撤销，确定继续？") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearAllMessages { cleared = true }
                    showClearDialog = false
                }) { Text("清除") }
            },
            dismissButton = { TextButton(onClick = { showClearDialog = false }) { Text("取消") } }
        )
    }

    if (showAddPersonaDialog) {
        PersonaDialog(
            persona = null,
            onDismiss = { showAddPersonaDialog = false },
            onSave = { name, emoji, prompt ->
                viewModel.addPersona(name, emoji, prompt)
                showAddPersonaDialog = false
            }
        )
    }

    editingPersona?.let { persona ->
        PersonaDialog(
            persona = persona,
            onDismiss = { editingPersona = null },
            onSave = { name, emoji, prompt ->
                viewModel.updatePersona(persona.id, name, emoji, prompt)
                editingPersona = null
            }
        )
    }

    showDeletePersonaDialog?.let { persona ->
        AlertDialog(
            onDismissRequest = { showDeletePersonaDialog = null },
            title = { Text("删除角色") },
            text = { Text("确定删除「${persona.name}」？") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletePersona(persona.id)
                    showDeletePersonaDialog = null
                }) { Text("删除") }
            },
            dismissButton = { TextButton(onClick = { showDeletePersonaDialog = null }) { Text("取消") } }
        )
    }
}

@Composable
private fun PersonaDialog(
    persona: PersonaEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(persona?.name ?: "") }
    var emoji by remember { mutableStateOf(persona?.emoji ?: "") }
    var prompt by remember { mutableStateOf(persona?.systemPrompt ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (persona != null) "编辑角色" else "新建角色") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = emoji,
                    onValueChange = { emoji = it },
                    label = { Text("Emoji 图标") },
                    placeholder = { Text("如：🤖") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("角色名称") },
                    placeholder = { Text("如：翻译专家") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("系统提示词") },
                    placeholder = { Text("描述AI的角色、语气、行为...") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank() && prompt.isNotBlank()) onSave(name, emoji, prompt) },
                enabled = name.isNotBlank() && prompt.isNotBlank()
            ) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
