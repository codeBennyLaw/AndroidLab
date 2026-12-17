package com.example.androidlab.lesson

import android.content.ClipData
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.automirrored.outlined.WrapText
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.androidlab.R
import com.example.androidlab.core.ui.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal enum class CodeKind { COMMENT, STRING, KEYWORD, NUMBER }
internal data class CodeToken(val start: Int, val end: Int, val kind: CodeKind)

private val codePattern = Regex("""<!--[\s\S]*?-->|//[^\n]*|/\*[\s\S]*?\*/|"(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'|\b(?:val|var|fun|class|data|object|interface|sealed|override|private|public|suspend|return|if|else|when|while|for|try|catch|finally|import|package|true|false|null|SELECT|FROM|WHERE|JOIN|ORDER|BY|CREATE|TABLE|INSERT|UPDATE|DELETE|NOT|NULL|AS|AND|OR|IN|extern|void|int|const|auto)\b|\b\d+(?:\.\d+)?\b""")

private val sqlPattern = Regex("--[^\\n]*|" + codePattern.pattern)
private val sqlStart = Regex("^\\s*(SELECT|WITH|CREATE|INSERT|UPDATE|DELETE|ALTER)\\b")
internal fun tokenizeCode(code: String): List<CodeToken> = (if (sqlStart.containsMatchIn(code)) sqlPattern else codePattern).findAll(code).map { match ->
    val kind = when {
        match.value.startsWith("//") || match.value.startsWith("/*") || match.value.startsWith("--") || match.value.startsWith("<!--") -> CodeKind.COMMENT
        match.value.startsWith('"') || match.value.startsWith('\'') -> CodeKind.STRING
        match.value.first().isDigit() -> CodeKind.NUMBER
        else -> CodeKind.KEYWORD
    }
    CodeToken(match.range.first, match.range.last + 1, kind)
}.toList()

@Composable
internal fun CodeBlock(code: String, onCopied: () -> Unit) {
    val motion = LocalMotionEnabled.current
    val tokens = remember(code) { tokenizeCode(code) }
    val colors = MaterialTheme.colorScheme
    val annotated = remember(code, tokens, colors) { buildAnnotatedString {
        append(code)
        tokens.forEach { token -> addStyle(SpanStyle(color = when (token.kind) {
            CodeKind.COMMENT -> colors.onSurfaceVariant
            CodeKind.STRING -> colors.tertiary
            CodeKind.KEYWORD -> colors.primary
            CodeKind.NUMBER -> colors.secondary
        }), token.start, token.end) }
    } }
    val language = remember(code) { when {
        code.trimStart().startsWith("<") -> "XML"
        code.trimStart().startsWith("SELECT") || code.trimStart().startsWith("CREATE TABLE") -> "SQL"
        code.trimStart().startsWith("extern") || code.contains("sysconf(") -> "C++"
        code.trimStart().startsWith(".\\") || code.startsWith("apksigner") || code.startsWith("#") -> "Shell"
        else -> "Kotlin"
    } }
    var wrap by rememberSaveable(code) { mutableStateOf(false) }
    var copied by remember(code) { mutableStateOf(false) }
    var copyRequest by remember(code) { mutableIntStateOf(0) }
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val haptic = rememberToggleHaptic()
    val scroll = rememberScrollState()
    LaunchedEffect(copyRequest) { if (copyRequest > 0) { delay(1_500); copied = false } }
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerHigh) {
        Column {
            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(language, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                LabTooltip(stringResource(R.string.wrap_code)) {
                    IconToggleButton(wrap, { wrap = it }) { Icon(Icons.AutoMirrored.Outlined.WrapText, stringResource(R.string.wrap_code)) }
                }
                val label = stringResource(if (copied) R.string.copied else R.string.copy_code)
                LabTooltip(label) {
                    IconButton(onClick = { scope.launch {
                        clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(language, code)))
                        copied = true; copyRequest++; haptic(true); onCopied()
                    } }) {
                        AnimatedContent(copied, transitionSpec = { LabMotion.content(motion) }, label = "copy-code") {
                            Icon(if (it) Icons.Outlined.Check else Icons.Outlined.ContentCopy, label)
                        }
                    }
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(Modifier.fillMaxWidth().drawWithCache {
                    val width = 24.dp.toPx()
                    val gradient = Brush.horizontalGradient(listOf(Color.Transparent, colors.surfaceContainerHigh), size.width - width, size.width)
                    onDrawWithContent {
                        drawContent()
                        if (!wrap && scroll.canScrollForward) drawRect(gradient, Offset(size.width - width, 0f), Size(width, size.height))
                    }
                }) {
                    SelectionContainer {
                        Text(annotated, Modifier.then(if (wrap) Modifier.fillMaxWidth() else Modifier.horizontalScroll(scroll)).padding(16.dp).testTag("code-text"),
                            softWrap = wrap, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface)
                    }
                }
            }
        }
    }
}
