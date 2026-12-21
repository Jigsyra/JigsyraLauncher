package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset

/**
 * A sticky header above a scrolling body: scrolling down slides the header away and gives its room to the body,
 * scrolling up brings it back right away (like an enter-always app bar). The body keeps its own layout and scroll state.
 *
 * shortcut: a body that is not scrollable (loading, empty) sends no scroll events, so a hidden header stays hidden
 * until the body scrolls again; fine while every list screen keeps a scrollable body at the top.
 */
@Composable
fun RevealHeaderColumn(
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit,
    body: @Composable ColumnScope.() -> Unit
) {
    var offset by remember { mutableFloatStateOf(0f) }
    var headerHeight by remember { mutableFloatStateOf(0f) }

    val connection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                //never consume: the list scrolls as usual while the header follows the same delta
                offset = (offset + available.y).coerceIn(-headerHeight, 0f)
                return Offset.Zero
            }
        }
    }

    Layout(
        modifier = modifier.nestedScroll(connection).clipToBounds(),
        content = {
            androidx.compose.foundation.layout.Box(Modifier.layoutId("header")) { header() }
            Column(Modifier.layoutId("body").fillMaxSize()) { body() }
        }
    ) { measurables, constraints ->
        val headerPlaceable = measurables.first { it.layoutId == "header" }
            .measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
        headerHeight = headerPlaceable.height.toFloat()
        val shift = offset.coerceIn(-headerHeight, 0f)

        val bodyHeight = (constraints.maxHeight - headerPlaceable.height - shift.toInt()).coerceAtLeast(0)
        val bodyPlaceable = measurables.first { it.layoutId == "body" }
            .measure(Constraints.fixed(constraints.maxWidth, bodyHeight))

        layout(constraints.maxWidth, constraints.maxHeight) {
            headerPlaceable.place(IntOffset(0, shift.toInt()))
            bodyPlaceable.place(IntOffset(0, headerPlaceable.height + shift.toInt()))
        }
    }
}
