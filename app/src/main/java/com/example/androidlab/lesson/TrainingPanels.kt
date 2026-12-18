package com.example.androidlab.lesson

import com.example.androidlab.R

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.ui.semantics.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androidlab.data.local.TrainingAttempt
import com.example.androidlab.data.local.TrainingDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LessonTrainingPanel(lessonId: String, dao: TrainingDao?, onCopied: () -> Unit = {}) {
    val resources = LocalResources.current
    val questions = TrainingCatalog.byLesson[lessonId].orEmpty()
    if (questions.isEmpty()) return
    val flow = remember(lessonId, dao) { dao?.observe(lessonId) ?: flowOf(emptyList()) }
    val attempts by flow.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    val haptic = com.example.androidlab.core.ui.rememberToggleHaptic()
    val motion = com.example.androidlab.core.ui.LocalMotionEnabled.current
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        val solved = attempts.count { it.solved && questions.any { q -> q.id == it.exerciseId } }
        TrainingProgressHeader(solved, questions.size)
        questions.forEachIndexed { index, question -> key(question.id) {
            val previous = attempts.firstOrNull { it.exerciseId == question.id }
            var draft by rememberSaveable(lessonId, question.id) { mutableStateOf<String?>(null) }
            var revealed by rememberSaveable(lessonId, question.id) { mutableStateOf(false) }
            var busy by remember { mutableStateOf(false) }
            var error by remember { mutableStateOf<String?>(null) }
            val answer = draft ?: previous?.answer.orEmpty()
            val submit: () -> Unit = {
                if (dao != null && answer.isNotBlank() && !busy) {
                    busy = true; error = null
                    scope.launch {
                        try {
                            val correct = question.check(answer)
                            dao.record(lessonId, question.id, answer, correct)
                            haptic(correct); draft = null
                        } catch (e: android.database.sqlite.SQLiteException) { error = resources.getString(R.string.training_persist_error, e.message.orEmpty()) }
                        finally { busy = false }
                    }
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("${index + 1}. ${question.prompt}", modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                    CodeBlock(question.code, onCopied = onCopied)
                    if (question.options.isEmpty()) PracticeTextField(answer, { draft = it.take(200) },
                        label = resources.getString(R.string.training_answer_hint), code = true, onSubmit = submit, modifier = Modifier.testTag("training-answer-${question.id}"))
                    else TrainingChoiceGroup(question.options, answer) { draft = it; haptic(true) }
                    Button(onClick = submit, enabled = dao != null && answer.isNotBlank() && !busy,
                        modifier = Modifier.testTag("training-submit-${question.id}")) { Text(if (busy) resources.getString(R.string.training_saving) else resources.getString(R.string.training_submit)) }
                    previous?.let { TrainingFeedback(it, question.explanation) }
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
                    TextButton(onClick = { revealed = !revealed }) { Text(if (revealed) resources.getString(R.string.training_hide_answer) else resources.getString(R.string.training_show_answer)) }
                    AnimatedVisibility(revealed, enter = fadeIn(com.example.androidlab.core.ui.LabMotion.effects(motion)) + expandVertically(com.example.androidlab.core.ui.LabMotion.spatial(motion)),
                        exit = fadeOut(com.example.androidlab.core.ui.LabMotion.effects(motion)) + shrinkVertically(com.example.androidlab.core.ui.LabMotion.spatial(motion))) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (question.options.isEmpty()) question.accepted.joinToString(" / ") else question.options[question.accepted.first().toInt()])
                            if (previous == null) Text(question.explanation)
                        }
                    }
                }
            }
        } }
    }
}

@Composable
internal fun TrainingProgressHeader(solved: Int, total: Int) {
    val resources = LocalResources.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(resources.getString(R.string.training_profile_title), modifier = Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        Surface(shape = androidx.compose.foundation.shape.CircleShape, color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.testTag("training-progress").semantics {
                contentDescription = resources.getString(R.string.training_passed)
                progressBarRangeInfo = ProgressBarRangeInfo(solved.toFloat(), 0f..total.toFloat())
            }) {
            Text(resources.getString(R.string.training_pass_count, solved, total), Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
internal fun TrainingChoiceGroup(options: List<String>, answer: String, onSelect: (String) -> Unit) {
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        options.forEachIndexed { index, text ->
            val selected = answer == index.toString()
            val color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
            Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(
                topStart = if (index == 0) 20.dp else 4.dp, topEnd = if (index == 0) 20.dp else 4.dp,
                bottomStart = if (index == options.lastIndex) 20.dp else 4.dp, bottomEnd = if (index == options.lastIndex) 20.dp else 4.dp),
                color = color, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .62f)),
                modifier = Modifier.fillMaxWidth()) {
                ListItem(content = { Text(text) }, leadingContent = { RadioButton(selected, onClick = null) },
                    modifier = Modifier.selectable(selected, role = Role.RadioButton, onClick = { onSelect(index.toString()) }),
                    colors = ListItemDefaults.colors(containerColor = color))
            }
        }
    }
}

@Composable
internal fun TrainingFeedback(attempt: TrainingAttempt, explanation: String) {
    val resources = LocalResources.current
    Surface(color = if (attempt.lastCorrect) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
        contentColor = if (attempt.lastCorrect) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f)),
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(if (attempt.lastCorrect) Icons.Filled.CheckCircle else Icons.Outlined.ErrorOutline, null)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(resources.getString(R.string.training_status_summary, resources.getString(if (attempt.solved) R.string.training_passed else R.string.training_not_passed), attempt.attempts, resources.getString(if (attempt.lastCorrect) R.string.training_correct else R.string.training_incorrect)), modifier = Modifier.testTag("training-status-${attempt.exerciseId}"))
                Text(explanation)
            }
        }
    }
}

/** Exact files from this APK's build, not a link to mutable remote main. */
object LearningSources {
    val paths = mapOf(
        "project-filter" to "home/HomeViewModel.kt", "project-state" to "lesson/ProjectLabPanels.kt",
        "project-keys" to "home/LessonLibrary.kt", "project-sql" to "lesson/SqlWorkspace.kt",
        "project-navigation" to "navigation/AppNavGraph.kt", "project-search" to "lesson/ProjectLabPanels.kt",
        "project-cache" to "lesson/OfflineCache.kt", "project-room" to "data/local/TrainingDao.kt",
        "room-sqlite" to "data/LearningRepository.kt", "room-migrations" to "data/local/AndroidLabDatabase.kt",
        "mvvm-data-flow" to "home/HomeViewModel.kt", "viewmodel-stateflow" to "home/HomeViewModel.kt",
        "compose-navigation-adaptive" to "navigation/AppNavGraph.kt", "navigation-state" to "navigation/AppNavGraph.kt",
        "compose-state-effects" to "home/HomeScreen.kt", "compose-lazy-performance" to "home/LessonLibrary.kt",
        "activity-lifecycle" to "MainActivity.kt", "datastore-preferences" to "data/StartupAppearanceCache.kt",
    )
}

