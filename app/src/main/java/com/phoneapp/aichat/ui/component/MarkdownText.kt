package com.phoneapp.aichat.ui.component

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.ClickableText
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.ast.findChildOfType
import org.intellij.markdown.ast.getTextInNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes
import org.intellij.markdown.flavours.gfm.GFMFlavourDescriptor
import org.intellij.markdown.parser.MarkdownParser

private val flavour = GFMFlavourDescriptor()
private val parser = MarkdownParser(flavour)

@Composable
fun MarkdownText(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    val baseColor = if (color != Color.Unspecified) color else MaterialTheme.colorScheme.onSurface

    // Extract footnotes
    val footnoteRegex = Regex("\\[\\^(\\d+)\\]\\s*:\\s*(.+?)(?=\\n\\[\\^|\\n\\n|$)", RegexOption.DOT_MATCHES_ALL)
    val footnotes = footnoteRegex.findAll(text).map { it.groupValues[1] to it.groupValues[2].trim() }.toList()
    val textWithoutFootnotes = text.replace(footnoteRegex, "").trimEnd()

    // Split by block math $$...$$
    val blockMathRegex = Regex("\\$\\$([\\s\\S]*?)\\$\\$")
    val segments = splitWithRegex(textWithoutFootnotes, blockMathRegex)

    Column(modifier = modifier) {
        for (segment in segments) {
            when (segment.type) {
                SegmentType.MATH_BLOCK -> {
                    MathBlock(latex = segment.content, modifier = Modifier.padding(vertical = 4.dp))
                }
                SegmentType.TEXT -> {
                    // Render inline content (may contain inline math)
                    RenderInlineContent(segment.content, baseColor)
                }
            }
        }

        // Render footnotes at bottom
        if (footnotes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(4.dp))
            Text("脚注:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = baseColor.copy(alpha = 0.7f))
            for ((id, content) in footnotes) {
                Text(
                    text = "[$id] $content",
                    fontSize = 13.sp,
                    color = baseColor.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

private enum class SegmentType { TEXT, MATH_BLOCK }

private data class TextSegment(val type: SegmentType, val content: String)

private fun splitWithRegex(text: String, regex: Regex): List<TextSegment> {
    val segments = mutableListOf<TextSegment>()
    var lastIndex = 0
    for (match in regex.findAll(text)) {
        if (match.range.first > lastIndex) {
            segments.add(TextSegment(SegmentType.TEXT, text.substring(lastIndex, match.range.first)))
        }
        segments.add(TextSegment(SegmentType.MATH_BLOCK, match.groupValues[1].trim()))
        lastIndex = match.range.last + 1
    }
    if (lastIndex < text.length) {
        segments.add(TextSegment(SegmentType.TEXT, text.substring(lastIndex)))
    }
    return segments
}

@Composable
private fun RenderInlineContent(text: String, baseColor: Color) {
    // Split by inline math $...$
    val inlineMathRegex = Regex("(?<!\\$)\\$(?!\\$)(.+?)(?<!\\$)\\$(?!\\$)")
    val segments = splitWithRegex(text, inlineMathRegex)

    Column {
        val tree = parser.buildMarkdownTreeFromString(text)
        for (node in tree.children) {
            RenderNode(node, text, baseColor)
        }
    }
}

@Composable
private fun RenderNode(node: ASTNode, fullText: String, baseColor: Color, indent: Int = 0) {
    when (node.type) {
        MarkdownElementTypes.MARKDOWN_FILE -> {
            for (child in node.children) {
                RenderNode(child, fullText, baseColor, indent)
            }
        }

        MarkdownElementTypes.PARAGRAPH -> {
            val annotatedText = buildRichText(node, fullText, baseColor)
            val uriHandler = LocalUriHandler.current
            ClickableText(
                text = annotatedText,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(start = (indent * 16).dp),
                onClick = { offset ->
                    annotatedText.getStringAnnotations(tag = "URL", start = offset, end = offset)
                        .firstOrNull()?.let { annotation ->
                            uriHandler.openUri(annotation.item)
                        }
                }
            )
        }

        // Headings
        MarkdownElementTypes.ATX_1 -> HeadingText(node, fullText, baseColor, 22.sp, indent)
        MarkdownElementTypes.ATX_2 -> HeadingText(node, fullText, baseColor, 20.sp, indent)
        MarkdownElementTypes.ATX_3 -> HeadingText(node, fullText, baseColor, 18.sp, indent)
        MarkdownElementTypes.ATX_4 -> HeadingText(node, fullText, baseColor, 16.sp, indent)
        MarkdownElementTypes.ATX_5 -> HeadingText(node, fullText, baseColor, 14.sp, indent)
        MarkdownElementTypes.ATX_6 -> HeadingText(node, fullText, baseColor, 13.sp, indent)

        // Lists
        MarkdownElementTypes.UNORDERED_LIST -> {
            for (child in node.children) {
                if (child.type == MarkdownElementTypes.LIST_ITEM) {
                    RenderListItem(child, fullText, baseColor, indent, null)
                }
            }
        }
        MarkdownElementTypes.ORDERED_LIST -> {
            var index = 1
            for (child in node.children) {
                if (child.type == MarkdownElementTypes.LIST_ITEM) {
                    RenderListItem(child, fullText, baseColor, indent, index)
                    index++
                }
            }
        }

        // Block quote
        MarkdownElementTypes.BLOCK_QUOTE -> {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = (indent * 16).dp),
                shape = RoundedCornerShape(4.dp),
                color = baseColor.copy(alpha = 0.05f)
            ) {
                Row(modifier = Modifier.padding(start = 2.dp, top = 6.dp, bottom = 6.dp, end = 8.dp)) {
                    Surface(
                        modifier = Modifier.width(3.dp).height(20.dp),
                        color = baseColor.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(2.dp)
                    ) {}
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        for (child in node.children) {
                            RenderNode(child, fullText, baseColor.copy(alpha = 0.7f), indent)
                        }
                    }
                }
            }
        }

        // Code fence
        MarkdownElementTypes.CODE_FENCE -> {
            val rawText = node.getTextInNode(fullText).toString()
            val lines = rawText.split("\n")
            val firstLine = lines.firstOrNull() ?: ""
            val lang = if (firstLine.startsWith("```")) firstLine.removePrefix("```").trim() else null
            val code = lines.drop(1).dropLastWhile { it.trim() == "```" || it.isBlank() }.joinToString("\n")
            RenderCodeBlock(code, lang, baseColor, indent)
        }

        // Code block (indented)
        MarkdownElementTypes.CODE_BLOCK -> {
            val code = node.getTextInNode(fullText).toString().trim()
            if (code.isNotBlank()) {
                RenderCodeBlock(code, null, baseColor, indent)
            }
        }

        // Horizontal rule
        MarkdownTokenTypes.HORIZONTAL_RULE -> {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = (indent * 16).dp)
                    .height(1.dp)
                    .padding(start = 4.dp, end = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // GFM Table
        GFMElementTypes.TABLE -> {
            RenderTable(node, fullText, baseColor, indent)
        }

        // HTML block - render as text
        MarkdownElementTypes.HTML_BLOCK -> {
            val html = node.getTextInNode(fullText).toString().trim()
            if (html.isNotBlank()) {
                Text(text = html, style = MaterialTheme.typography.bodySmall, color = baseColor.copy(alpha = 0.5f))
            }
        }

        MarkdownTokenTypes.EOL -> {}

        else -> {
            val text = node.getTextInNode(fullText).toString()
            if (text.isNotBlank() && text != "\n") {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = baseColor,
                    modifier = Modifier.padding(start = (indent * 16).dp)
                )
            }
        }
    }
}

@Composable
private fun HeadingText(node: ASTNode, fullText: String, baseColor: Color, fontSize: androidx.compose.ui.unit.TextUnit, indent: Int) {
    val raw = node.getTextInNode(fullText).toString()
    val content = raw.replace(Regex("^#{1,6}\\s+"), "").trim()
    Text(
        text = content,
        fontWeight = FontWeight.Bold,
        fontSize = fontSize,
        color = baseColor,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp, start = (indent * 16).dp)
    )
}

@Composable
private fun RenderListItem(itemNode: ASTNode, fullText: String, baseColor: Color, indent: Int, orderedIndex: Int?) {
    val contentNodes = itemNode.children.filter { it.type != MarkdownTokenTypes.EOL }
    val itemText = itemNode.getTextInNode(fullText).toString()
    val isTask = itemText.trimStart().startsWith("[") && (itemText.contains("[x]") || itemText.contains("[ ]"))
    val isChecked = itemText.contains("[x]")

    for (child in contentNodes) {
        when (child.type) {
            MarkdownElementTypes.PARAGRAPH -> {
                val prefix = when {
                    orderedIndex != null -> "  $orderedIndex.  "
                    isTask -> if (isChecked) "  ☑  " else "  ☐  "
                    else -> "  •  "
                }
                val richContent = buildRichText(child, fullText, baseColor)
                val displayText = if (isTask) {
                    buildAnnotatedString { append(richContent.toString().replace(Regex("\\[[ x]\\]\\s*"), "")) }
                } else {
                    richContent
                }
                val finalText = buildAnnotatedString { append(prefix); append(displayText) }
                val uriHandler = LocalUriHandler.current
                ClickableText(
                    text = finalText,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = (indent * 16).dp),
                    onClick = { offset ->
                        finalText.getStringAnnotations(tag = "URL", start = offset, end = offset)
                            .firstOrNull()?.let { annotation ->
                                uriHandler.openUri(annotation.item)
                            }
                    }
                )
            }
            MarkdownElementTypes.UNORDERED_LIST, MarkdownElementTypes.ORDERED_LIST -> {
                RenderNode(child, fullText, baseColor, indent + 1)
            }
        }
    }
}

@Composable
private fun RenderCodeBlock(code: String, lang: String?, baseColor: Color, indent: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = (indent * 16).dp),
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF1E1E1E)
    ) {
        Column {
            if (!lang.isNullOrBlank()) {
                Text(
                    text = lang,
                    modifier = Modifier.padding(start = 12.dp, top = 8.dp),
                    color = Color(0xFF888888),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            }
            Text(
                text = code,
                modifier = Modifier
                    .padding(12.dp)
                    .horizontalScroll(rememberScrollState()),
                color = Color(0xFFD4D4D4),
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun RenderTable(tableNode: ASTNode, fullText: String, baseColor: Color, indent: Int) {
    val rows = tableNode.children
        .filter { it.type == GFMElementTypes.HEADER || it.type == GFMElementTypes.ROW }
        .map { rowNode ->
            rowNode.getTextInNode(fullText)
                .toString()
                .trim()
                .split("|")
                .filter { it.isNotBlank() }
                .map { it.trim() }
        }

    if (rows.isEmpty()) return

    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = (indent * 16).dp),
        shape = RoundedCornerShape(4.dp),
        color = baseColor.copy(alpha = 0.03f)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            for ((index, row) in rows.withIndex()) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (cell in row) {
                        Text(
                            text = cell,
                            modifier = Modifier.weight(1f).padding(4.dp),
                            fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp,
                            color = baseColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun buildRichText(node: ASTNode, fullText: String, baseColor: Color) = buildAnnotatedString {
    fun appendNode(child: ASTNode) {
        when (child.type) {
            MarkdownElementTypes.STRONG -> {
                val inner = child.children.filter { it.type != MarkdownTokenTypes.EMPH }
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    for (c in inner) appendNode(c)
                }
            }
            MarkdownElementTypes.EMPH -> {
                val inner = child.children.filter { it.type != MarkdownTokenTypes.EMPH }
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    for (c in inner) appendNode(c)
                }
            }
            GFMElementTypes.STRIKETHROUGH -> {
                val inner = child.children.filter { it.type != MarkdownTokenTypes.EMPH }
                withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                    for (c in inner) appendNode(c)
                }
            }
            MarkdownElementTypes.CODE_SPAN -> {
                val code = child.getTextInNode(fullText).toString().trim('`')
                withStyle(SpanStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    background = Color(0xFFE8E8E8)
                )) {
                    append(code)
                }
            }
            MarkdownElementTypes.INLINE_LINK -> {
                val linkText = child.findChildOfType(MarkdownElementTypes.LINK_TEXT)
                val linkDestination = child.findChildOfType(MarkdownElementTypes.LINK_DESTINATION)
                val text = linkText?.getTextInNode(fullText)?.toString()?.trim('[', ']') ?: ""
                val url = linkDestination?.getTextInNode(fullText)?.toString()?.trim('<', '>') ?: ""
                withStyle(SpanStyle(color = Color(0xFF4A90D9), textDecoration = TextDecoration.Underline)) {
                    pushStringAnnotation(tag = "URL", annotation = url)
                    append(text)
                    pop()
                }
            }
            MarkdownElementTypes.AUTOLINK -> {
                val url = child.getTextInNode(fullText).toString().trim('<', '>')
                withStyle(SpanStyle(color = Color(0xFF4A90D9), textDecoration = TextDecoration.Underline)) {
                    append(url)
                }
            }
            MarkdownElementTypes.IMAGE -> {
                val altText = child.findChildOfType(MarkdownElementTypes.LINK_TEXT)
                    ?.getTextInNode(fullText)?.toString()?.trim('[', ']') ?: ""
                append("[图片: $altText]")
            }
            MarkdownElementTypes.FULL_REFERENCE_LINK, MarkdownElementTypes.SHORT_REFERENCE_LINK -> {
                val linkText = child.findChildOfType(MarkdownElementTypes.LINK_TEXT)
                val text = linkText?.getTextInNode(fullText)?.toString()?.trim('[', ']') ?: ""
                withStyle(SpanStyle(color = Color(0xFF4A90D9), textDecoration = TextDecoration.Underline)) {
                    append(text)
                }
            }
            MarkdownTokenTypes.TEXT, MarkdownTokenTypes.WHITE_SPACE -> {
                append(child.getTextInNode(fullText))
            }
            MarkdownTokenTypes.HARD_LINE_BREAK -> {
                append("\n")
            }
            MarkdownElementTypes.STRONG -> {
                // nested strong
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    for (c in child.children) appendNode(c)
                }
            }
            MarkdownElementTypes.EMPH -> {
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    for (c in child.children) appendNode(c)
                }
            }
            else -> {
                val text = child.getTextInNode(fullText).toString()
                if (text.isNotBlank()) append(text)
            }
        }
    }

    for (child in node.children) {
        appendNode(child)
    }
}
