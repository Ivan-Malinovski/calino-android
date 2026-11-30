package calino.malinov.ski.ui.surfaces

import android.net.Uri
import android.security.KeyChain
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import calino.malinov.ski.R
import calino.malinov.ski.design.CalinoColors
import calino.malinov.ski.design.CalinoMotion
import calino.malinov.ski.design.CalinoTypography
import calino.malinov.ski.state.normalizeServerUrl

/**
 * The client certificate an account presents to a server behind mutual TLS.
 *
 * The certificate is picked in Android's own chooser, which is also what grants
 * the app access to it. Calino only ever holds its name.
 */
@Composable
internal fun ClientCertificateField(
    alias: String?,
    serverUrl: String,
    onAlias: (String?) -> Unit,
) {
    val activity = LocalActivity.current
    // The chooser answers long after the click, from a binder thread.
    val currentOnAlias by rememberUpdatedState(onAlias)
    Column(Modifier.fillMaxWidth().animateContentSize(CalinoMotion.standardSpatial())) {
        AnimatedContent(
            targetState = alias,
            transitionSpec = {
                fadeIn(tween(CalinoMotion.ContentEnterMillis)) togetherWith
                    fadeOut(tween(CalinoMotion.FadeThroughMillis))
            },
            label = "client certificate",
        ) { chosen ->
            Text(
                if (chosen == null) stringResource(R.string.set_client_certificate_none)
                else stringResource(R.string.set_client_certificate_chosen, chosen),
                style = CalinoTypography.bodySmall,
                color = CalinoColors.Ink3,
            )
        }
        TextButton(
            onClick = {
                val host = activity ?: return@TextButton
                KeyChain.choosePrivateKeyAlias(
                    host,
                    // Null means the chooser was dismissed: keep what was there.
                    { picked -> if (picked != null) host.runOnUiThread { currentOnAlias(picked) } },
                    null,
                    null,
                    normalizeServerUrl(serverUrl)?.let(Uri::parse),
                    alias,
                )
            },
            modifier = Modifier.heightIn(min = 44.dp),
        ) {
            Text(
                stringResource(
                    if (alias == null) R.string.set_choose_certificate else R.string.set_change_certificate,
                ),
            )
        }
        AnimatedVisibility(visible = alias != null) {
            TextButton(onClick = { onAlias(null) }, modifier = Modifier.heightIn(min = 44.dp)) {
                Text(stringResource(R.string.set_remove_certificate), color = CalinoColors.Rose)
            }
        }
    }
}
