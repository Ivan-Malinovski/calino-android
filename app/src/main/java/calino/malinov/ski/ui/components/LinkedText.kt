package calino.malinov.ski.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import calino.malinov.ski.design.CalinoColors
import calino.malinov.ski.design.CalinoTypography

/**
 * Plain text whose phone numbers and email addresses are tappable.
 *
 * This is for free text that is not Markdown (contact notes, an attendee line).
 * Markdown surfaces get the same recognition through [parseCalinoMarkdown]; both
 * use [findTextEntities], so a number is recognised the same way everywhere.
 *
 * Links are [LinkAnnotation]s rather than pointer-input hit tests, so TalkBack
 * lists them as links and a tap on the surrounding text still reaches the
 * parent's own click handling.
 */
@Composable
fun LinkedText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = CalinoTypography.bodyLarge,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    val context = LocalContext.current
    val accent = CalinoColors.Accent
    val annotated = remember(text, accent, context) {
        linkedAnnotatedString(text, SpanStyle(color = accent, textDecoration = TextDecoration.Underline)) {
            openLink(context, it)
        }
    }
    Text(annotated, modifier = modifier, style = style, color = color, maxLines = maxLines, overflow = overflow)
}

/** [text] with each recognised entity wrapped in a clickable link that calls [open] with its URI. */
internal fun linkedAnnotatedString(
    text: String,
    linkStyle: SpanStyle,
    open: (String) -> Unit,
): AnnotatedString {
    val entities = findTextEntities(text)
    if (entities.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        var cursor = 0
        entities.forEach { entity ->
            if (entity.start > cursor) append(text.substring(cursor, entity.start))
            val link = LinkAnnotation.Clickable(
                tag = entity.uri,
                styles = TextLinkStyles(linkStyle),
                linkInteractionListener = { open(entity.uri) },
            )
            withLink(link) { append(text.substring(entity.start, entity.end)) }
            cursor = entity.end
        }
        if (cursor < text.length) append(text.substring(cursor))
    }
}
