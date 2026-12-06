package calino.malinov.ski.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A calendar's colour as a small rounded square, the same shape the sidebar's
 * visibility checkboxes use, so a calendar reads the same colour wherever it is
 * named. Decorative: the calendar's name always sits beside it, so the chip
 * carries no description of its own.
 */
@Composable
fun CalendarColorChip(color: Long, modifier: Modifier = Modifier, size: Dp = 12.dp) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(Color(color)),
    )
}
