package com.example.androidlab.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.testTag
import com.example.androidlab.data.ThemeMode
import com.example.androidlab.model.Difficulty
import com.example.androidlab.model.Lesson
import com.example.androidlab.model.LessonCategory

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    buildVariantLabel: String,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (String?) -> Unit,
    onDifficultyChange: (Difficulty?) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onToggleLearned: (String, Boolean) -> Unit,
    onOpenLesson: (String) -> Unit,
) {
    var themeMenuExpanded by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("AndroidLab", fontWeight = FontWeight.Bold)
                        Text(
                            text = buildVariantLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { themeMenuExpanded = true }) {
                            Icon(
                                imageVector = when (state.themeMode) {
                                    ThemeMode.SYSTEM -> Icons.Outlined.SettingsBrightness
                                    ThemeMode.LIGHT -> Icons.Outlined.LightMode
                                    ThemeMode.DARK -> Icons.Outlined.DarkMode
                                },
                                contentDescription = "切换主题",
                            )
                        }
                        ThemeMenu(
                            expanded = themeMenuExpanded,
                            selected = state.themeMode,
                            onDismiss = { themeMenuExpanded = false },
                            onSelect = {
                                onThemeModeChange(it)
                                themeMenuExpanded = false
                            },
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                HomeIntro(state = state)
            }
            item {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lesson-search"),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    label = { Text("搜索 Demo 或技术") },
                    shape = RoundedCornerShape(16.dp),
                )
            }
            item {
                FilterSection(
                    state = state,
                    onCategoryChange = onCategoryChange,
                    onDifficultyChange = onDifficultyChange,
                )
            }
            if (state.lessons.isEmpty()) {
                item { EmptyLessons() }
            } else {
                items(state.lessons, key = { it.id }) { lesson ->
                    LessonRow(
                        lesson = lesson,
                        learned = lesson.id in state.learnedLessonIds,
                        onClick = { onOpenLesson(lesson.id) },
                        onToggleLearned = { onToggleLearned(lesson.id, lesson.id in state.learnedLessonIds) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeIntro(state: HomeUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "把每一次点击，变成一次实验。",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "从 Kotlin 起步，沿 XML 与 Compose 两条 UI 路线，逐步学到数据、系统能力与应用发布。",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column {
                        Text("学习进度", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "${state.learnedCount} / ${state.totalCount} 节课程",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text("${(state.progress * 100).toInt()}%", style = MaterialTheme.typography.titleMedium)
                }
                LinearProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = Color(0xFF80F2A2),
                    trackColor = Color.White.copy(alpha = 0.22f),
                )
            }
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun FilterSection(
    state: HomeUiState,
    onCategoryChange: (String?) -> Unit,
    onDifficultyChange: (Difficulty?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("按主题筛选", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.selectedCategory == null,
                onClick = { onCategoryChange(null) },
                label = { Text("全部") },
            )
            LessonCategory.entries.forEach { category ->
                FilterChip(
                    selected = state.selectedCategory == category.label,
                    onClick = { onCategoryChange(category.label) },
                    label = { Text(category.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(category.colorHex).copy(alpha = 0.18f),
                    ),
                )
            }
            Difficulty.entries.forEach { difficulty ->
                FilterChip(
                    selected = state.selectedDifficulty == difficulty,
                    onClick = {
                        onDifficultyChange(if (state.selectedDifficulty == difficulty) null else difficulty)
                    },
                    label = { Text(difficulty.label) },
                )
            }
        }
    }
}

@Composable
private fun LessonRow(
    lesson: Lesson,
    learned: Boolean,
    onClick: () -> Unit,
    onToggleLearned: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(7.dp)
                    .defaultMinSize(minHeight = 142.dp)
                    .background(Color(lesson.category.colorHex)),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = lesson.title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    IconButton(onClick = onToggleLearned, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = if (learned) "取消已学习" else "标记为已学习",
                            tint = if (learned) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                        )
                    }
                }
                Text(
                    text = lesson.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(lesson.category.colorHex).copy(alpha = 0.12f),
                    ) {
                        Text(
                            lesson.category.label,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    Text(
                        text = "${lesson.estimatedMinutes} 分钟 · ${if (lesson.isInteractive) "交互实验" else "代码导读"}",
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeMenu(
    expanded: Boolean,
    selected: ThemeMode,
    onDismiss: () -> Unit,
    onSelect: (ThemeMode) -> Unit,
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        ThemeMode.entries.forEach { mode ->
            DropdownMenuItem(
                text = { Text(if (mode == selected) "✓ ${mode.label}" else mode.label) },
                onClick = { onSelect(mode) },
            )
        }
    }
}

@Composable
private fun EmptyLessons() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("没有找到匹配的实验", style = MaterialTheme.typography.titleMedium)
        Text("换个关键词或清除筛选条件试试。", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
