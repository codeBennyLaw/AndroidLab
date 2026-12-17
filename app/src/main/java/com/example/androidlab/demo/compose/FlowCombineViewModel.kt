package com.example.androidlab.demo.compose

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class FlowCombineViewModel : ViewModel() {
    private val queryInput = MutableStateFlow("")
    private val shortInput = MutableStateFlow(false)
    val query = queryInput.asStateFlow()
    val shortOnly = shortInput.asStateFlow()
    private val colors = listOf("Red", "Blue", "Green", "Amber", "Purple")
    val matches = combine(queryInput, shortInput) { text, short ->
        colors.filter { it.contains(text, ignoreCase = true) && (!short || it.length <= 4) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), colors)

    fun setQuery(value: String) { queryInput.value = value }
    fun setShortOnly(value: Boolean) { shortInput.value = value }
}
