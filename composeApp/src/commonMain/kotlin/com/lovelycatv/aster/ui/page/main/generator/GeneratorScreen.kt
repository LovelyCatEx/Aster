package com.lovelycatv.aster.ui.page.main.generator

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.generator.GeneratedSecret
import com.lovelycatv.aster.generator.PassphraseSpec
import com.lovelycatv.aster.generator.PasswordCharset
import com.lovelycatv.aster.generator.PasswordGenerator
import com.lovelycatv.aster.generator.PasswordSpec
import com.lovelycatv.aster.generator.PasswordStrength
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.generator_charset_digits
import com.lovelycatv.aster.resources.generator_charset_empty
import com.lovelycatv.aster.resources.generator_charset_lower
import com.lovelycatv.aster.resources.generator_charset_symbols
import com.lovelycatv.aster.resources.generator_charset_upper
import com.lovelycatv.aster.resources.generator_exclude_ambiguous
import com.lovelycatv.aster.resources.generator_length
import com.lovelycatv.aster.resources.generator_mode_passphrase
import com.lovelycatv.aster.resources.generator_mode_password
import com.lovelycatv.aster.resources.generator_passphrase_capitalize
import com.lovelycatv.aster.resources.generator_passphrase_digits
import com.lovelycatv.aster.resources.generator_passphrase_symbols
import com.lovelycatv.aster.resources.generator_save
import com.lovelycatv.aster.resources.generator_strength
import com.lovelycatv.aster.resources.generator_word_count
import com.lovelycatv.aster.resources.settings_coming_soon_message
import com.lovelycatv.aster.resources.settings_coming_soon_title
import com.lovelycatv.aster.resources.settings_dialog_confirm
import com.lovelycatv.aster.resources.vault_editor_strength_fair
import com.lovelycatv.aster.resources.vault_editor_strength_medium
import com.lovelycatv.aster.resources.vault_editor_strength_strong
import com.lovelycatv.aster.resources.vault_editor_strength_weak
import com.lovelycatv.aster.ui.component.AsterMessageDialog
import com.lovelycatv.aster.ui.component.icon.CopyIcon
import com.lovelycatv.aster.ui.component.icon.RefreshIcon
import com.lovelycatv.aster.ui.theme.AsterTheme
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

// 字符集行的样例取自 PasswordCharset 的字符表，只作说明，不随语言变化
private const val SAMPLE_UPPER = "A–Z"
private const val SAMPLE_LOWER = "a–z"
private const val SAMPLE_DIGIT = "0–9"
private const val SAMPLE_SYMBOL = "!@#$%^&*"
private const val SAMPLE_AMBIGUOUS = "0 O 1 l I"
private const val SAMPLE_CAPITALIZE = "maple → Maple"
private const val SAMPLE_DIGIT_SUFFIX = "-42"
private const val SAMPLE_SYMBOL_SUFFIX = "! @ # $ %"

@Composable
internal fun GeneratorScreen(
    modifier: Modifier = Modifier,
    onCopied: () -> Unit = {},
) {
    val clipboard = LocalClipboardManager.current
    var mode by remember { mutableStateOf(GeneratorMode.PASSWORD) }
    var length by remember { mutableStateOf(PasswordGenerator.DEFAULT_LENGTH) }
    var wordCount by remember { mutableStateOf(PasswordGenerator.DEFAULT_WORD_COUNT) }
    var charsets by remember { mutableStateOf(PasswordCharset.entries.toSet()) }
    var excludeAmbiguous by remember { mutableStateOf(false) }
    var capitalize by remember { mutableStateOf(true) }
    var appendDigits by remember { mutableStateOf(false) }
    var appendSymbol by remember { mutableStateOf(false) }
    var nonce by remember { mutableStateOf(0) }
    var showSaveNotice by remember { mutableStateOf(false) }

    // 任一参数或随机序号变化都重新生成，避免显示结果与当前参数不符
    val secret = remember(
        mode,
        length,
        wordCount,
        charsets,
        excludeAmbiguous,
        capitalize,
        appendDigits,
        appendSymbol,
        nonce,
    ) {
        when (mode) {
            GeneratorMode.PASSWORD -> PasswordGenerator.generate(PasswordSpec(charsets, length, excludeAmbiguous))
            GeneratorMode.PASSPHRASE -> PasswordGenerator.generatePassphrase(
                PassphraseSpec(wordCount, capitalize, appendDigits, appendSymbol),
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ModeSelector(mode = mode, onModeChange = { mode = it })
        ResultCard(
            secret = secret,
            onRegenerate = { nonce += 1 },
            onCopy = {
                secret?.let { generated ->
                    clipboard.setText(AnnotatedString(generated.value))
                    onCopied()
                }
            },
        )
        when (mode) {
            GeneratorMode.PASSWORD -> {
                CountSlider(
                    label = stringResource(Res.string.generator_length),
                    value = length,
                    valueRange = PasswordGenerator.MIN_LENGTH..PasswordGenerator.MAX_LENGTH,
                    onValueChange = { length = it },
                )
                OptionCard {
                    PasswordCharset.entries.forEach { charset ->
                        OptionRow(
                            title = charsetLabel(charset),
                            supporting = charsetSample(charset),
                            checked = charset in charsets,
                            onCheckedChange = { checked ->
                                charsets = if (checked) charsets + charset else charsets - charset
                            },
                        )
                        HorizontalDivider()
                    }
                    OptionRow(
                        title = stringResource(Res.string.generator_exclude_ambiguous),
                        supporting = SAMPLE_AMBIGUOUS,
                        checked = excludeAmbiguous,
                        onCheckedChange = { excludeAmbiguous = it },
                    )
                }
            }

            GeneratorMode.PASSPHRASE -> {
                CountSlider(
                    label = stringResource(Res.string.generator_word_count),
                    value = wordCount,
                    valueRange = PasswordGenerator.MIN_WORD_COUNT..PasswordGenerator.MAX_WORD_COUNT,
                    onValueChange = { wordCount = it },
                )
                OptionCard {
                    OptionRow(
                        title = stringResource(Res.string.generator_passphrase_capitalize),
                        supporting = SAMPLE_CAPITALIZE,
                        checked = capitalize,
                        onCheckedChange = { capitalize = it },
                    )
                    HorizontalDivider()
                    OptionRow(
                        title = stringResource(Res.string.generator_passphrase_digits),
                        supporting = SAMPLE_DIGIT_SUFFIX,
                        checked = appendDigits,
                        onCheckedChange = { appendDigits = it },
                    )
                    HorizontalDivider()
                    OptionRow(
                        title = stringResource(Res.string.generator_passphrase_symbols),
                        supporting = SAMPLE_SYMBOL_SUFFIX,
                        checked = appendSymbol,
                        onCheckedChange = { appendSymbol = it },
                    )
                }
            }
        }
        Button(
            onClick = { showSaveNotice = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(Res.string.generator_save))
        }
    }
    if (showSaveNotice) {
        AsterMessageDialog(
            title = stringResource(Res.string.settings_coming_soon_title),
            message = stringResource(Res.string.settings_coming_soon_message),
            confirmLabel = stringResource(Res.string.settings_dialog_confirm),
            onConfirm = { showSaveNotice = false },
        )
    }
}

@Composable
private fun ModeSelector(
    mode: GeneratorMode,
    onModeChange: (GeneratorMode) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        GeneratorMode.entries.forEachIndexed { index, entry ->
            SegmentedButton(
                selected = mode == entry,
                onClick = { onModeChange(entry) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = GeneratorMode.entries.size),
                label = { Text(text = modeLabel(entry)) },
            )
        }
    }
}

@Composable
private fun ResultCard(
    secret: GeneratedSecret?,
    onRegenerate: () -> Unit,
    onCopy: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 4.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = secret?.value ?: stringResource(Res.string.generator_charset_empty),
                style = if (secret == null) typography.bodyMedium else typography.titleLarge,
                color = if (secret == null) colors.error else Color.Unspecified,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 12.dp),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (secret != null) {
                    StrengthIndicator(strength = PasswordStrength.of(secret.entropyBits))
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onRegenerate) {
                    RefreshIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                }
                IconButton(onClick = onCopy, enabled = secret != null) {
                    CopyIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                }
            }
        }
    }
}

@Composable
private fun StrengthIndicator(strength: PasswordStrength) {
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(PasswordStrength.entries.size) { index ->
                val filled = index <= strength.ordinal
                Box(
                    modifier = Modifier
                        .size(width = 20.dp, height = 4.dp)
                        .background(
                            color = when {
                                !filled -> colors.outlineVariant
                                strength == PasswordStrength.WEAK -> colors.error
                                else -> colors.primary
                            },
                            shape = MaterialTheme.shapes.extraSmall,
                        ),
                )
            }
        }
        Text(
            text = stringResource(Res.string.generator_strength, strengthLabel(strength)),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun CountSlider(
    label: String,
    value: Int,
    valueRange: IntRange,
    onValueChange: (Int) -> Unit,
) {
    val typography = MaterialTheme.typography
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = label, style = typography.titleMedium)
                Text(
                    text = value.toString(),
                    style = typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Slider(
                value = value.toFloat(),
                onValueChange = { input -> onValueChange(input.roundToInt()) },
                valueRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
            )
        }
    }
}

@Composable
private fun OptionCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(content = { content() })
    }
}

@Composable
private fun OptionRow(
    title: String,
    supporting: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    ListItem(
        modifier = Modifier.clickable { onCheckedChange(!checked) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        headlineContent = { Text(text = title) },
        supportingContent = { Text(text = supporting) },
        trailingContent = {
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        },
    )
}

@Composable
private fun modeLabel(mode: GeneratorMode): String = when (mode) {
    GeneratorMode.PASSWORD -> stringResource(Res.string.generator_mode_password)
    GeneratorMode.PASSPHRASE -> stringResource(Res.string.generator_mode_passphrase)
}

@Composable
private fun charsetLabel(charset: PasswordCharset): String = when (charset) {
    PasswordCharset.UPPER -> stringResource(Res.string.generator_charset_upper)
    PasswordCharset.LOWER -> stringResource(Res.string.generator_charset_lower)
    PasswordCharset.DIGIT -> stringResource(Res.string.generator_charset_digits)
    PasswordCharset.SYMBOL -> stringResource(Res.string.generator_charset_symbols)
}

private fun charsetSample(charset: PasswordCharset): String = when (charset) {
    PasswordCharset.UPPER -> SAMPLE_UPPER
    PasswordCharset.LOWER -> SAMPLE_LOWER
    PasswordCharset.DIGIT -> SAMPLE_DIGIT
    PasswordCharset.SYMBOL -> SAMPLE_SYMBOL
}

@Composable
private fun strengthLabel(strength: PasswordStrength): String = when (strength) {
    PasswordStrength.WEAK -> stringResource(Res.string.vault_editor_strength_weak)
    PasswordStrength.FAIR -> stringResource(Res.string.vault_editor_strength_fair)
    PasswordStrength.MEDIUM -> stringResource(Res.string.vault_editor_strength_medium)
    PasswordStrength.STRONG -> stringResource(Res.string.vault_editor_strength_strong)
}

@Preview
@Composable
private fun GeneratorScreenPreview() {
    AsterTheme {
        GeneratorScreen(modifier = Modifier.fillMaxSize())
    }
}
