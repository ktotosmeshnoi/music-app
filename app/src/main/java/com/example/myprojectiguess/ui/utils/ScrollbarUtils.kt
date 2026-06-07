package com.example.myprojectiguess.ui.utils

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.simpleVerticalScrollbar(
    state: LazyListState,
    width: Dp = 4.dp
): Modifier = this.drawWithContent {
    drawContent()
    val firstVisibleElementIndex = state.layoutInfo.visibleItemsInfo.firstOrNull()?.index
    if (firstVisibleElementIndex != null) {
        val elementCount = state.layoutInfo.totalItemsCount
        val viewPortHeight = size.height
        val scrollbarHeight = if (elementCount > 0) viewPortHeight / elementCount else 0f
        val scrollbarTop = if (elementCount > 0) (firstVisibleElementIndex.toFloat() / elementCount) * viewPortHeight else 0f

        drawRect(
            color = Color.Gray.copy(alpha = 0.5f),
            topLeft = Offset(size.width - width.toPx(), scrollbarTop),
            size = Size(width.toPx(), scrollbarHeight)
        )
    }
}
