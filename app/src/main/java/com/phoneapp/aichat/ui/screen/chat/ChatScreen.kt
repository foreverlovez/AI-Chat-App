package com.phoneapp.aichat.ui.screen.chat

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.phoneapp.aichat.ui.component.MessageBubble
import com.phoneapp.aichat.ui.theme.AssistantBubbleColor
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onBack: () -> Unit,
    onNewConversation: (Long, Long) -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val modelConnection by viewModel.modelConnection.collectAsStateWithLifecycle()
    val conversation by viewModel.conversation.collectAsStateWithLifecycle()
    val persona by viewModel.persona.collectAsStateWithLifecycle()
    val isStreaming by viewModel.isStreaming.collectAsStateWithLifecycle()
    val streamingContent by viewModel.streamingContent.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val pendingImages by viewModel.pendingImages.collectAsStateWithLifecycle()
    val models by viewModel.models.collectAsStateWithLifecycle()
    val inputText by viewModel.inputText.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showAttachPicker by remember { mutableStateOf(false) }
    var showNewChatDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.addImage(it) }
    }

    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && cameraUri != null) {
            viewModel.addImage(cameraUri!!)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val dir = File(context.filesDir, "camera_photos")
            dir.mkdirs()
            val file = File(dir, "camera_${System.currentTimeMillis()}.jpg")
            cameraUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            cameraLauncher.launch(cameraUri!!)
        } else {
            Toast.makeText(context, "需要相机权限才能拍照", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchCamera() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            val dir = File(context.filesDir, "camera_photos")
            dir.mkdirs()
            val file = File(dir, "camera_${System.currentTimeMillis()}.jpg")
            cameraUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            cameraLauncher.launch(cameraUri!!)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(messages.size, streamingContent) {
        if (messages.isNotEmpty() || streamingContent.isNotEmpty()) {
            kotlinx.coroutines.delay(150)
            listState.animateScrollToItem(listState.layoutInfo.totalItemsCount - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(conversation?.title ?: "聊天")
                        Row {
                            persona?.let {
                                Text("${it.emoji}${it.name}", style = MaterialTheme.typography.bodySmall)
                                Text(" | ", style = MaterialTheme.typography.bodySmall)
                            }
                            modelConnection?.modelName?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { showNewChatDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "新建会话")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    val imgPaths = message.imagePaths.split(",").filter { it.isNotBlank() }
                    MessageBubble(role = message.role, content = message.content, imagePaths = imgPaths)
                }

                if (isStreaming && streamingContent.isEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AssistantBubbleColor)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "正在思考...",
                                    color = Color.Gray,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }

                if (isStreaming && streamingContent.isNotEmpty()) {
                    item {
                        MessageBubble(role = "assistant", content = streamingContent)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(1.dp))
                }
            }

            error?.let { errorMsg ->
                Text(
                    text = errorMsg,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (pendingImages.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(pendingImages.size) { index ->
                        Box {
                            AsyncImage(
                                model = pendingImages[index],
                                contentDescription = null,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = { viewModel.removeImage(index) },
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.TopEnd)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "移除",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                IconButton(
                    onClick = { showAttachPicker = true },
                    enabled = !isStreaming
                ) {
                    Icon(Icons.Default.Image, contentDescription = "添加图片")
                }
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { viewModel.updateInputText(it) },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("输入消息...") },
                    maxLines = 4,
                    enabled = !isStreaming
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank() || pendingImages.isNotEmpty()) {
                            viewModel.sendMessage()
                        }
                    },
                    enabled = (inputText.isNotBlank() || pendingImages.isNotEmpty()) && !isStreaming
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "发送")
                }
            }
        }
    }

    if (showAttachPicker) {
        ModalBottomSheet(
            onDismissRequest = { showAttachPicker = false }
        ) {
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                ListItem(
                    headlineContent = { Text("从相册选图") },
                    leadingContent = { Icon(Icons.Default.Image, contentDescription = null) },
                    modifier = Modifier.clickable {
                        showAttachPicker = false
                        galleryLauncher.launch("image/*")
                    }
                )
                ListItem(
                    headlineContent = { Text("拍照") },
                    leadingContent = { Icon(Icons.Default.CameraAlt, contentDescription = null) },
                    modifier = Modifier.clickable {
                        showAttachPicker = false
                        launchCamera()
                    }
                )
            }
        }
    }

    if (showNewChatDialog) {
        val personas by viewModel.personas.collectAsStateWithLifecycle()
        var title by remember { mutableStateOf("") }
        var selectedModel by remember { mutableStateOf(models.firstOrNull()) }
        var selectedPersona by remember { mutableStateOf(personas.firstOrNull()) }

        AlertDialog(
            onDismissRequest = { showNewChatDialog = false },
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
                            viewModel.createConversation(title, selectedModel!!.id, selectedPersona?.id ?: 0) { convId, modelId ->
                                onNewConversation(convId, modelId)
                            }
                            showNewChatDialog = false
                        }
                    },
                    enabled = title.isNotBlank() && selectedModel != null
                ) { Text("创建") }
            },
            dismissButton = {
                TextButton(onClick = { showNewChatDialog = false }) { Text("取消") }
            }
        )
    }
}
