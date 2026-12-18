package com.example.androidlab.lesson

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import com.example.androidlab.R
import com.example.androidlab.core.ui.LabIconButton

@Composable
internal fun PracticeTextField(value: String, onValueChange: (String) -> Unit, label: String,
    modifier: Modifier = Modifier, code: Boolean = false, singleLine: Boolean = true,
    imeAction: ImeAction = ImeAction.Done, trailingActions: (@Composable RowScope.() -> Unit)? = null,
    onSubmit: () -> Unit = {}) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focus = LocalFocusManager.current
    OutlinedTextField(value, onValueChange, modifier.fillMaxWidth(), label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = singleLine, minLines = if (singleLine) 1 else 3,
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = if (code) FontFamily.Monospace else FontFamily.Default),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = !code, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onSubmit(); keyboard?.hide(); focus.clearFocus() }, onSearch = { onSubmit(); keyboard?.hide() }, onGo = { onSubmit(); keyboard?.hide(); focus.clearFocus() }),
        trailingIcon = {
            Row {
                if (value.isNotEmpty()) LabIconButton(Icons.Outlined.Close, stringResource(R.string.practice_clear_input)) { onValueChange("") }
                trailingActions?.invoke(this)
            }
        })
}
