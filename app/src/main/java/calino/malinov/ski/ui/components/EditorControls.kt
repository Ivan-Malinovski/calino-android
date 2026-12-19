package calino.malinov.ski.ui.components

import calino.malinov.ski.R
import androidx.compose.ui.res.stringResource
import calino.malinov.ski.util.LocalCalinoLocale

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import calino.malinov.ski.design.CalinoColors
import calino.malinov.ski.design.CalinoPalette
import calino.malinov.ski.design.CalinoThemes
import calino.malinov.ski.design.CalinoMotion
import calino.malinov.ski.design.CalinoShapes
import calino.malinov.ski.design.CalinoTypography
import java.time.LocalTime

/**
 * The editor's shared controls. They exist so the long editor form reuses one
 * set of geometries rather than restating the field, chip and card treatments
 * that were previously copy-pasted per surface.
 */

private val FieldColors: @Composable () -> androidx.compose.material3.TextFieldColors = {
    TextFieldDefaults.colors(
        focusedContainerColor = CalinoColors.Canvas,
        unfocusedContainerColor = CalinoColors.Canvas,
        // The rounded border drawn by CalinoTextField replaces Material's underline.
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        // Material's default error container is off-palette lavender. Keep the
        // field on the Calino canvas and let the indicator carry the error.
        errorContainerColor = CalinoColors.Canvas,
        errorIndicatorColor = Color.Transparent,
        errorLabelColor = CalinoColors.Rose,
        errorSupportingTextColor = CalinoColors.Rose,
        errorCursorColor = CalinoColors.Rose,
    )
}

@Composable
fun CalinoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    description: String = label,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 5,
    textStyle: androidx.compose.ui.text.TextStyle = CalinoTypography.bodyLarge,
    errorText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    // Rounded and outlined like CalinoSearchField, rather than Material's
    // underlined slab; the edge warms to the accent while typing.
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val edge by animateColorAsState(
        when {
            errorText != null -> CalinoColors.Rose.copy(.6f)
            focused -> CalinoColors.Accent.copy(.45f)
            else -> CalinoColors.Line
        },
        tween(CalinoMotion.ContentEnterMillis),
        label = "field edge",
    )
    val shape = RoundedCornerShape(CalinoShapes.Field)
    val fieldDescription = errorText?.let { stringResource(R.string.cal_field_description, description, it) } ?: description
    TextField(
        value = value,
        onValueChange = onValueChange,
        interactionSource = interaction,
        shape = shape,
        modifier = modifier.fillMaxWidth().border(1.dp, edge, shape).semantics {
            contentDescription = fieldDescription
        },
        textStyle = textStyle,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, color = CalinoColors.Ink3) } },
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        isError = errorText != null,
        supportingText = errorText?.let { { Text(it, style = CalinoTypography.bodySmall) } },
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        colors = FieldColors(),
    )
}

/**
 * The pill used for parsed values, categories, attendees and related records.
 * [selected] carries the accent treatment the parsed chips introduced.
 */
@Composable
fun CalinoChip(
    text: String,
    selected: Boolean,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    semanticsRole: Role = Role.Button,
    removable: Boolean = false,
) {
    val chipDescription = stringResource(R.string.cal_chip_description, text, description)
    val selectedState = stringResource(if (selected) R.string.cal_selected_state else R.string.cal_not_selected_state)
    // Selection can change without a tap -- keyword rules select a category
    // as the title is typed -- so it fades rather than snapping.
    val fade = tween<Color>(CalinoMotion.ContentEnterMillis)
    val fill by animateColorAsState(
        if (selected) CalinoColors.Accent.copy(.12f) else CalinoColors.Ink.copy(.05f), fade, label = "chip fill",
    )
    val edge by animateColorAsState(
        if (selected) CalinoColors.Accent.copy(.2f) else CalinoColors.Accent.copy(0f), fade, label = "chip edge",
    )
    val ink by animateColorAsState(
        if (selected) CalinoColors.Ink else CalinoColors.Ink2, fade, label = "chip ink",
    )
    Box(
        modifier
            .heightIn(min = 48.dp)
            .calinoPressable(role = semanticsRole, onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = chipDescription
                stateDescription = selectedState
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .clip(RoundedCornerShape(CalinoShapes.Pill))
                .background(fill)
                .border(1.dp, edge, RoundedCornerShape(CalinoShapes.Pill))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (removable) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text, modifier = Modifier.weight(1f, fill = false), fontSize = 13.sp, color = ink,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Icon(CalinoIcons.X, contentDescription = null, modifier = Modifier.size(16.dp), tint = ink)
                }
            } else {
                Text(text, fontSize = 13.sp, color = ink)
            }
        }
    }
}

/** The grouped card every editor section sits in. */
@Composable
fun EditorSection(
    title: String?,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Card(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CalinoShapes.Card),
        colors = CardDefaults.cardColors(CalinoColors.Panel),
        border = BorderStroke(1.dp, CalinoColors.Line),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 15.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            title?.let { EditorLabel(it) }
            content()
        }
    }
}

/** The uppercase mono eyebrow used inside sections. */
@Composable
fun EditorLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(LocalCalinoLocale),
        modifier,
        style = CalinoTypography.labelSmall,
        color = CalinoColors.Ink3,
        fontWeight = FontWeight.Bold,
    )
}

/** A tappable read-out of a value the platform pickers own. */
@Composable
fun EditorValueField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val pressable = if (enabled) Modifier.calinoPressable(onClick = onClick) else Modifier
    val valueDescription = stringResource(if (enabled) R.string.cal_editor_value_change else R.string.cal_editor_value_unavailable, label, value)
    Column(
        modifier
            .clip(RoundedCornerShape(CalinoShapes.Row))
            .background(CalinoColors.Canvas)
            .border(1.dp, CalinoColors.Line, RoundedCornerShape(CalinoShapes.Row))
            .then(pressable)
            .semantics { contentDescription = valueDescription }
            .heightIn(min = 52.dp)
            .padding(horizontal = 13.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        EditorLabel(label)
        Text(
            value,
            style = CalinoTypography.bodyLarge,
            color = if (enabled) CalinoColors.Ink else CalinoColors.Ink3,
        )
    }
}

@Composable
fun CalinoToggleRow(
    label: String,
    checked: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    val stateLabel = stringResource(if (checked) R.string.cal_on else R.string.cal_off)
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = label
                stateDescription = stateLabel
                role = Role.Switch
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f), style = CalinoTypography.bodyLarge, color = if (enabled) CalinoColors.Ink else CalinoColors.Ink3)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedTrackColor = CalinoColors.Accent,
                checkedThumbColor = CalinoColors.Panel,
                uncheckedTrackColor = CalinoColors.Ink3.copy(.26f),
                uncheckedBorderColor = Color.Transparent,
                uncheckedThumbColor = CalinoColors.Panel,
            ),
        )
    }
}

/**
 * The colors this row writes into a draft.
 *
 * Deliberately the light palette's hues rather than the current theme's: an
 * event color is *data*, stored and sent to a server, so picking Rose at night
 * must not persist a value that reads as washed-out by day. The swatch is
 * *painted* through [CalinoPalette.forEvent], so it still looks right in dark.
 */
private val SwatchColors = with(CalinoThemes.PaperLight) {
    listOf(R.string.cal_color_rose to Rose, R.string.cal_color_blue to Blue, R.string.cal_color_green to Green, R.string.cal_color_amber to Amber, R.string.cal_color_plum to Plum)
}

@Composable
fun CalinoColorSwatchRow(selected: Color, modifier: Modifier = Modifier, onSelect: (Color) -> Unit) {
    var picking by remember { mutableStateOf(false) }
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        EditorLabel(stringResource(R.string.cal_color))
        Spacer(Modifier.weight(1f))
        SwatchColors.forEach { (nameResource, color) ->
            val name = stringResource(nameResource)
            val selectColorDescription = stringResource(R.string.cal_select_color, name)
            val selectedState = stringResource(if (selected == color) R.string.cal_selected_state else R.string.cal_not_selected_state)
            Box(
                Modifier
                    .size(48.dp)
                    .calinoPressable(role = Role.RadioButton) { onSelect(color) }
                    .semantics {
                        contentDescription = selectColorDescription
                        stateDescription = selectedState
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(36.dp)
                        // The ring sits outside the fill: a border drawn on the
                        // swatch itself shrinks the colour it is meant to show,
                        // and the custom pick's whole point is seeing it exactly.
                        // A 0.dp border is *not* nothing -- it still paints a
                        // hairline -- so an unselected swatch gets no modifier.
                        .then(
                            if (selected == color) {
                                Modifier.border(2.dp, CalinoColors.Ink.copy(alpha = .55f), RoundedCornerShape(13.dp))
                            } else {
                                Modifier
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(CalinoColors.forEvent(color)),
                    )
                }
            }
        }
        // Anything that is not one of the five: the web app has always allowed a
        // full colour input, and a colour is data either way -- a custom one is
        // written and synced exactly like a preset one.
        val isPreset = SwatchColors.any { (_, color) -> color == selected }
        val customLabel = stringResource(R.string.cal_color_custom)
        val customState = stringResource(if (isPreset) R.string.cal_not_selected_state else R.string.cal_selected_state)
        Box(
            Modifier
                .size(48.dp)
                .calinoPressable(role = Role.Button) { picking = true }
                .semantics {
                    contentDescription = customLabel
                    if (!isPreset) stateDescription = customState
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .size(36.dp)
                    .then(
                        if (isPreset) {
                            Modifier
                        } else {
                            Modifier.border(2.dp, CalinoColors.Ink.copy(alpha = .55f), RoundedCornerShape(13.dp))
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .then(
                            if (isPreset) {
                                // A wheel drawn as arcs rather than a sweep gradient:
                                // a gradient's closing edge leaves a visible seam on
                                // a swatch this small.
                                Modifier.drawBehind {
                                    val steps = HueStops.size
                                    val sweep = 360f / steps
                                    HueStops.forEachIndexed { index, hue ->
                                        drawArc(
                                            color = hue,
                                            startAngle = index * sweep,
                                            sweepAngle = sweep + 1f,
                                            useCenter = true,
                                        )
                                    }
                                }
                            } else {
                                Modifier.background(CalinoColors.forEvent(selected))
                            },
                        ),
                )
            }
        }
    }
    if (picking) {
        CalinoColorPickerSheet(
            initial = selected,
            onDismiss = { picking = false },
            onPick = { picked ->
                picking = false
                onSelect(picked)
            },
        )
    }
}

/** The standard reveal for an editor's optional detail. */
@Composable
fun EditorReveal(visible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(tween(CalinoMotion.ContentEnterMillis)) + fadeIn(tween(CalinoMotion.FadeThroughMillis)),
        exit = shrinkVertically(tween(CalinoMotion.ContentExitMillis)) + fadeOut(tween(CalinoMotion.FadeThroughMillis)),
    ) { content() }
}


/**
 * Task progress in steps of ten, with a tick under the finger each time the
 * value crosses one, so a drag can be counted without looking.
 */
@Composable
fun CalinoProgressSlider(
    percent: Int,
    onPercentChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    CalinoPercentSlider(
        percent = percent,
        description = stringResource(R.string.cal_task_progress, percent),
        onPercentChange = onPercentChange,
        modifier = modifier,
    )
}

// Material's fractional tick calculation can produce 29.999998 or 59.999996.
internal fun snapSliderPercent(value: Float): Int =
    (kotlin.math.round(value / 10f).toInt() * 10).coerceIn(0, 100)

@Composable
internal fun CalinoPercentSlider(
    percent: Int,
    description: String,
    onPercentChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onPercentChangeFinished: (() -> Unit)? = null,
) {
    val haptics = LocalHapticFeedback.current
    Slider(
        value = percent.toFloat(),
        onValueChange = {
            val next = snapSliderPercent(it)
            if (next != percent) {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                onPercentChange(next)
            }
        },
        onValueChangeFinished = onPercentChangeFinished,
        valueRange = 0f..100f,
        steps = 9,
        modifier = modifier
            .heightIn(min = 44.dp)
            .semantics { contentDescription = description },
    )
}
