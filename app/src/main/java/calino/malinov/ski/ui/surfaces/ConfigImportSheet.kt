package calino.malinov.ski.ui.surfaces

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import calino.malinov.ski.R
import calino.malinov.ski.data.config.*
import calino.malinov.ski.data.model.CalDavForm
import calino.malinov.ski.design.CalinoColors
import calino.malinov.ski.design.CalinoMotion
import calino.malinov.ski.design.CalinoTypography
import calino.malinov.ski.ui.components.BottomDetailCard
import calino.malinov.ski.ui.components.CalinoTextField
import calino.malinov.ski.ui.components.EditorReveal
import calino.malinov.ski.ui.components.EditorSection
import kotlinx.coroutines.*

private enum class Stage { Source, Reading, Password, Unlocking, Review, Saving }

private fun ConfigFailure.messageId() = when (this) {
    ConfigFailure.InvalidUrl -> R.string.config_bad_url
    ConfigFailure.Download -> R.string.config_download_failed
    ConfigFailure.TooLarge -> R.string.config_large
    ConfigFailure.Invalid -> R.string.config_invalid
    ConfigFailure.Version -> R.string.config_version
    ConfigFailure.Headers -> R.string.config_headers
    ConfigFailure.Unlock -> R.string.config_wrong
    ConfigFailure.Account -> R.string.config_bad_account
    ConfigFailure.Duplicate -> R.string.config_duplicate
}

@Composable
internal fun ConfigImportSheet(
    onImport: suspend (List<CalDavForm>) -> Unit,
    onDismiss: () -> Unit,
) {
    // Rotation restarts at source selection. Neither decrypted forms nor input
    // fields may enter saved state, including while the picker is in front.
    var address by remember { mutableStateOf("") }
    var master by remember { mutableStateOf("") }
    var config by remember { mutableStateOf<EncryptedConfig?>(null) }
    var forms by remember { mutableStateOf(emptyList<CalDavForm>()) }
    var stage by remember { mutableStateOf(Stage.Source) }
    var error by remember { mutableIntStateOf(0) }
    var shown by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    var operation by remember { mutableStateOf<Job?>(null) }
    val resolver = LocalContext.current.applicationContext.contentResolver
    val dismiss: () -> Unit = {
        if (stage != Stage.Saving) {
            operation?.cancel()
            shown = false
        }
    }
    LaunchedEffect(shown) {
        if (!shown) {
            delay(CalinoMotion.SurfaceFadeMillis.toLong())
            onDismiss()
        }
    }

    fun runStep(from: Stage, busy: Stage, fallback: Int, block: suspend () -> Unit) {
        if (!shown || stage != from) return
        stage = busy
        error = 0
        operation = scope.launch {
            try {
                block()
            } catch (_: TimeoutCancellationException) {
                error = fallback
                stage = from
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = (e as? ConfigFailure)?.messageId() ?: fallback
                stage = from
            }
        }
    }

    fun read(fallback: Int, load: suspend () -> ByteArray) {
        runStep(Stage.Source, Stage.Reading, fallback) {
            config = withContext(Dispatchers.IO) { EncryptedConfig.parse(load()) }
            address = ""
            stage = Stage.Password
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) read(R.string.config_read_failed) {
            require(uri.scheme == "content")
            checkNotNull(resolver.openInputStream(uri)).use { it.readConfig() }
        }
    }
    BottomDetailCard(visible = shown, onDismiss = dismiss, canStartDismiss = { stage != Stage.Saving }) { modifier ->
        Column(modifier.fillMaxSize()) {
            SheetHeader(stringResource(R.string.config_import), dismiss, stringResource(R.string.config_close))
            Crossfade(stage, animationSpec = tween(CalinoMotion.ContentEnterMillis), label = "config import") { step ->
                Column(
                    Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    EditorReveal(error != 0) {
                        if (error != 0) Text(stringResource(error), color = CalinoColors.Rose)
                    }
                    when (step) {
                        Stage.Source -> {
                            Text(stringResource(R.string.config_intro))
                            OutlinedButton(
                                onClick = {
                                    try {
                                        picker.launch(arrayOf("application/json", "text/*", "application/octet-stream"))
                                    } catch (_: android.content.ActivityNotFoundException) {
                                        error = R.string.config_read_failed
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            ) { Text(stringResource(R.string.config_pick)) }
                            CalinoTextField(
                                address, { address = it; error = 0 }, stringResource(R.string.config_url),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                                placeholder = "https://example.org/calino/",
                            )
                            ImportAction(R.string.config_fetch, address.isNotBlank()) {
                                val input = address
                                read(R.string.config_download_failed) { fetchConfig(input) }
                            }
                        }
                        Stage.Password -> {
                            Text(stringResource(R.string.config_local, config?.count ?: 0))
                            CalinoTextField(
                                master, { master = it; error = 0 }, stringResource(R.string.config_password),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                visualTransformation = PasswordVisualTransformation(),
                            )
                            ImportAction(R.string.config_unlock, master.isNotEmpty()) {
                                runStep(Stage.Password, Stage.Unlocking, R.string.config_wrong) {
                                    val password = master
                                    master = ""
                                    val document = checkNotNull(config)
                                    forms = withContext(Dispatchers.Default) { document.unlock(password) }
                                    stage = Stage.Review
                                }
                            }
                        }
                        Stage.Review -> {
                            Text(stringResource(R.string.config_review))
                            forms.forEach { account ->
                                EditorSection(account.displayName) {
                                    Text(account.serverUrl, style = CalinoTypography.bodyMedium)
                                    Text(account.username, color = CalinoColors.Ink2)
                                }
                            }
                            ImportAction(R.string.config_confirm, forms.isNotEmpty()) {
                                runStep(Stage.Review, Stage.Saving, R.string.config_failed) {
                                    onImport(forms)
                                    forms = emptyList()
                                    shown = false
                                }
                            }
                        }
                        else -> {
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                            Text(stringResource(when (step) {
                                Stage.Reading -> R.string.config_loading
                                Stage.Unlocking -> R.string.config_unlocking
                                else -> R.string.config_saving
                            }))
                        }
                    }
                    if (step == Stage.Password || step == Stage.Review) {
                        TextButton(
                            enabled = step == stage,
                            onClick = {
                                master = ""
                                forms = emptyList()
                                config = null
                                error = 0
                                stage = Stage.Source
                            },
                            modifier = Modifier.heightIn(min = 44.dp),
                        ) { Text(stringResource(R.string.config_restart)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportAction(label: Int, enabled: Boolean, click: () -> Unit) {
    Button(
        onClick = click,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        colors = ButtonDefaults.buttonColors(CalinoColors.Ink),
    ) { Text(stringResource(label)) }
}
