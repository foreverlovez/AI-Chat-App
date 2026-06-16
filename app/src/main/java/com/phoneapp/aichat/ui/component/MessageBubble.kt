package com.phoneapp.aichat.ui.component

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.phoneapp.aichat.ui.theme.AssistantBubbleColor
import com.phoneapp.aichat.ui.theme.UserBubbleColor
import java.io.File

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(role: String, content: String, imagePaths: List<String> = emptyList(), filePaths: List<String> = emptyList(), modifier: Modifier = Modifier) {
    val isUser = role == "user"
    val bubbleColor = if (isUser) UserBubbleColor else AssistantBubbleColor
    val textColor = if (isUser) Color.White else Color.Black
    val alignment = if (isUser) Arrangement.End else Arrangement.Start
    val context = LocalContext.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = alignment
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(bubbleColor)
                .combinedClickable(
                    onClick = {},
                    onLongClick = {
                        copyToClipboard(context, content)
                        Toast.makeText(context, "已复制", Toast.LENGTH_SHORT).show()
                    }
                )
                .padding(12.dp)
        ) {
            Column {
                for (path in imagePaths) {
                    AsyncImage(
                        model = File(path),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (content.isNotBlank() || filePaths.isNotEmpty()) 8.dp else 0.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.FillWidth
                    )
                }
                for (path in filePaths) {
                    val file = File(path)
                    val fileName = file.nameWithoutExtension.substringAfter("_")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (content.isNotBlank()) 8.dp else 0.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.05f))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.InsertDriveFile,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = textColor.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = fileName,
                            color = textColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                if (content.isNotBlank()) {
                    if (isUser) {
                        Text(
                            text = content,
                            color = textColor,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    } else {
                        MarkdownText(text = content, color = textColor)
                    }
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("message", text))
}
