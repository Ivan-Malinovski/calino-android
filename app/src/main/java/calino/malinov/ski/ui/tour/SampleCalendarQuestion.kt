package calino.malinov.ski.ui.tour

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import calino.malinov.ski.ui.components.CalinoIcon
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import calino.malinov.ski.R
import calino.malinov.ski.design.CalinoColors
import calino.malinov.ski.design.CalinoMotion
import calino.malinov.ski.design.CalinoTypography

/**
 * The one question the first run asks: start with sample events, or empty.
 *
 * It sits over a quiet scrim that swallows touches, so the calendar behind it
 * cannot be driven before the person has answered. It is stateless: the host
 * decides when it is [visible] and what each answer does. There is no dismiss
 * affordance; Android's back leaves it unanswered, so it returns next launch.
 */
@Composable
fun SampleCalendarQuestion(
    visible: Boolean,
    onShowSamples: () -> Unit,
    onStartEmpty: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(R.string.sample_question_title)
    val description = stringResource(R.string.sample_question_description)
    val shape = RoundedCornerShape(28.dp)
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(CalinoMotion.ContentEnterMillis)),
        exit = fadeOut(tween(CalinoMotion.ContentExitMillis)),
    ) {
        Box(
            Modifier.fillMaxSize().background(CalinoColors.scrim(.26f)),
            contentAlignment = Alignment.Center,
        ) {
            // Intercept outside taps behind the card. A parent consuming each
            // pointer change would also cancel slow scrolls inside the card.
            Box(
                Modifier.matchParentSize().pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) awaitPointerEvent().changes.forEach { it.consume() }
                    }
                },
            )
            AnimatedVisibility(
                modifier = Modifier.padding(horizontal = 24.dp),
                visible = visible,
                enter = fadeIn(tween(CalinoMotion.ContentEnterMillis, delayMillis = 60)) +
                    scaleIn(tween(CalinoMotion.ContentEnterMillis, delayMillis = 60), initialScale = .96f),
                exit = fadeOut(tween(CalinoMotion.ContentExitMillis)) +
                    scaleOut(tween(CalinoMotion.ContentExitMillis), targetScale = .98f),
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                        .shadow(14.dp * CalinoColors.elevationAlpha, shape, clip = false)
                        .semantics {
                            paneTitle = title
                            contentDescription = description
                            liveRegion = LiveRegionMode.Polite
                        },
                    shape = shape,
                    color = CalinoColors.Panel,
                    contentColor = CalinoColors.Ink,
                ) {
                    Column(
                        Modifier.verticalScroll(rememberScrollState())
                            .padding(start = 24.dp, top = 28.dp, end = 24.dp, bottom = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier.size(52.dp).clip(CircleShape).background(CalinoColors.AccentSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            CalinoIcon(
                                CalinoIcon.Calendar,
                                tint = CalinoColors.Accent,
                                modifier = Modifier.size(26.dp),
                                contentDescription = null,
                            )
                        }
                        Text(
                            title,
                            Modifier.padding(top = 18.dp),
                            style = CalinoTypography.headlineSmall,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            stringResource(R.string.sample_question_body),
                            Modifier.padding(top = 10.dp),
                            style = CalinoTypography.bodyMedium,
                            color = CalinoColors.Ink2,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = onShowSamples,
                            modifier = Modifier.fillMaxWidth().padding(top = 22.dp).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CalinoColors.Accent,
                                contentColor = CalinoColors.OnAccent,
                            ),
                        ) {
                            Text(stringResource(R.string.sample_question_show), fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(
                            onClick = onStartEmpty,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).heightIn(min = 48.dp),
                        ) { Text(stringResource(R.string.sample_question_skip), color = CalinoColors.Ink2) }
                    }
                }
            }
        }
    }
}
