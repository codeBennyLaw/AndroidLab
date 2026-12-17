package com.example.androidlab.core.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusEventModifierNode
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.dp

fun Modifier.labFocusRing(color: Color): Modifier = then(FocusRingElement(color))

private data class FocusRingElement(val color: Color) : ModifierNodeElement<FocusRingNode>() {
    override fun create() = FocusRingNode(color)
    override fun update(node: FocusRingNode) { node.color = color }
    override fun InspectorInfo.inspectableProperties() { name = "labFocusRing" }
}

private class FocusRingNode(var color: Color) : Modifier.Node(), FocusEventModifierNode, DrawModifierNode {
    private var focused = false
    override fun onFocusEvent(focusState: FocusState) {
        if (focused != focusState.isFocused) { focused = focusState.isFocused; invalidateDraw() }
    }
    override fun ContentDrawScope.draw() {
        drawContent()
        if (focused) {
            val inset = 2.dp.toPx()
            drawRoundRect(color, Offset(inset, inset), Size((size.width - inset * 2).coerceAtLeast(0f), (size.height - inset * 2).coerceAtLeast(0f)),
                CornerRadius(12.dp.toPx()), style = Stroke(2.dp.toPx()))
        }
    }
}
