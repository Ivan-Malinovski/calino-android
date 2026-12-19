package calino.malinov.ski.ui.range

import calino.malinov.ski.R
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import calino.malinov.ski.data.model.CalTask
import calino.malinov.ski.design.*
import calino.malinov.ski.ui.surfaces.TaskActionMenu
import calino.malinov.ski.ui.surfaces.TaskMenuAction
import calino.malinov.ski.ui.components.eventColor
import calino.malinov.ski.ui.components.CalinoIcon
import calino.malinov.ski.state.LocalTimeFormat
import calino.malinov.ski.util.LocalCalinoLocale

/** A deadline marker anchored at its due time; its hit lane has no duration semantics. */
@Composable
internal fun RangeTaskDeadline(
    task: CalTask, onOpen: (CalTask) -> Unit, onDone: (CalTask, Boolean) -> Unit,
    onAction: (TaskMenuAction, CalTask) -> Unit, modifier: Modifier,
) {
    var menu by remember { mutableStateOf(false) }
    val color = eventColor(task.color)
    val shape = RoundedCornerShape(8.dp)
    val dueLabel = LocalTimeFormat.format(task.dueTime!!, LocalCalinoLocale)
    val dueDescription = stringResource(R.string.cal_task_due_label, task.title, dueLabel)
    val openDescription = stringResource(R.string.cal_mark_named_task_open, task.title)
    val completeDescription = stringResource(R.string.cal_complete_named_task, task.title)
    val badgeHeight = 24.dp
    val doneIconSize = 16.dp
    BoxWithConstraints(modifier.fillMaxWidth().height(44.dp)
        .combinedClickable(onClick = { onOpen(task) }, onLongClick = { menu = true })
        .semantics { contentDescription = dueDescription }) {
        val wide = maxWidth >= 120.dp
        // Paint a small badge on the deadline, leaving the rest of its touch
        // lane transparent so it cannot read as a forty-minute task block.
        // Its wash is lighter than a compact range card's 10%, so a task
        // reads as its calendar's without passing for an event.
        Row(Modifier.fillMaxWidth().height(badgeHeight)
            .background(eventTint(Color(task.color), .065f, CalinoColors.Panel), shape).border(1.dp, color.copy(alpha = .5f), shape)
            .padding(start = 3.dp, end = if (wide) 44.dp else 3.dp),
            verticalAlignment = Alignment.CenterVertically) {
            CalinoIcon(if (task.cancelled) CalinoIcon.Cancelled else if (task.done) CalinoIcon.Check else CalinoIcon.Clock, tint = color, modifier = Modifier.size(12.dp))
            Text(task.title, modifier = Modifier.padding(start = 3.dp),
                style = if (wide) CalinoTypography.bodySmall else CalinoTypography.bodySmall.copy(fontSize = 10.sp),
                color = if (task.closed) CalinoColors.Ink3 else CalinoColors.Ink,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                textDecoration = if (task.closed) TextDecoration.LineThrough else null)
        }
        // The 44dp touch target hangs below the 24dp badge, so the icon is
        // centred on the badge rather than on the target.
        if (wide) Box(Modifier.align(Alignment.TopEnd).size(44.dp).clickable { onDone(task, !task.closed) }
            .semantics { contentDescription = if (task.closed) openDescription else completeDescription }, contentAlignment = Alignment.TopCenter) {
            CalinoIcon(if (task.cancelled) CalinoIcon.Cancelled else if (task.done) CalinoIcon.Check else CalinoIcon.Clock, tint = color,
                modifier = Modifier.padding(top = (badgeHeight - doneIconSize) / 2).size(doneIconSize))
        }
        TaskActionMenu(task, expanded = menu, onDismiss = { menu = false }, onAction = { onAction(it, task) })
    }
}
