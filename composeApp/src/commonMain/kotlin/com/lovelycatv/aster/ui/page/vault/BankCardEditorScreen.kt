package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.ui.component.icon.CardIcon
import com.lovelycatv.aster.ui.component.icon.HiddenIcon
import com.lovelycatv.aster.ui.component.icon.LockIcon
import com.lovelycatv.aster.ui.theme.AsterFontWeight
import com.lovelycatv.aster.ui.theme.AsterLetterSpacing
import com.lovelycatv.aster.ui.theme.AsterOpacity
import com.lovelycatv.aster.ui.theme.AsterRadius
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme

@Composable
internal fun BankCardEditorScreen(
    vaultName: String,
    onCancel: () -> Unit,
    onSave: (title: String, fields: Map<String, String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    var title by remember { mutableStateOf("") }
    var cardholder by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var cardNumberVisible by remember { mutableStateOf(false) }
    var cvvVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .background(colors.background),
    ) {
        VaultStatusBar()
        EditorToolbar(onCancel = onCancel)
        EditorHeading(
            title = "Bank card",
            description = "Your payment details, safely within reach.",
            icon = { CardIcon(iconSize = AsterSizes.lg, tint = colors.onPrimary) },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = AsterSpacing.lg, end = AsterSpacing.lg, bottom = AsterSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AsterSpacing.lg),
        ) {
            CardPreview(
                cardholder = cardholder,
                cardNumber = cardNumber,
                expiry = expiry,
            )
            EditorField(
                label = "Item name",
                value = title,
                onValueChange = { title = it },
                placeholder = "Everyday card",
            )
            EditorField(
                label = "Cardholder name",
                value = cardholder,
                onValueChange = { cardholder = it },
                placeholder = "Alex Morgan",
            )
            EditorField(
                label = "Card number",
                value = cardNumber,
                onValueChange = { cardNumber = it.filter(Char::isDigit).take(19) },
                placeholder = "••••  ••••  ••••  4829",
                visualTransformation = CardNumberTransformation(revealed = cardNumberVisible),
                trailing = {
                    IconButton(onClick = { cardNumberVisible = !cardNumberVisible }) {
                        HiddenIcon(
                            iconSize = AsterSizes.sm,
                            tint = colors.onSurfaceVariant,
                        )
                    }
                },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AsterSpacing.md),
            ) {
                EditorField(
                    label = "Expiry date",
                    value = expiry,
                    onValueChange = { expiry = it.filter(Char::isDigit).take(4) },
                    placeholder = "08 / 29",
                    visualTransformation = ExpiryTransformation(),
                    modifier = Modifier.weight(1f),
                )
                EditorField(
                    label = "CVV",
                    value = cvv,
                    onValueChange = { cvv = it.filter(Char::isDigit).take(4) },
                    placeholder = "•••",
                    visualTransformation = CvvTransformation(revealed = cvvVisible),
                    modifier = Modifier.weight(1f),
                    trailing = {
                        IconButton(onClick = { cvvVisible = !cvvVisible }) {
                            HiddenIcon(
                                iconSize = AsterSizes.sm,
                                tint = colors.onSurfaceVariant,
                            )
                        }
                    },
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
            ) {
                LockIcon(iconSize = AsterSizes.sm, tint = colors.onSurfaceVariant)
                Text(
                    text = "Saving to $vaultName",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        EditorSaveActions(
            buttonText = "Save card",
            enabled = title.isNotBlank(),
            onSave = {
                val fields = buildMap {
                    if (cardholder.isNotBlank()) put("cardholder", cardholder.trim())
                    if (cardNumber.isNotBlank()) put("card_number", cardNumber)
                    val storedExpiry = expiryStorage(expiry)
                    if (storedExpiry.isNotBlank()) put("expiry", storedExpiry)
                    if (cvv.isNotBlank()) put("cvv", cvv)
                    deriveNetwork(cardNumber)?.let { put("network", it) }
                }
                onSave(title.trim(), fields)
            },
        )
    }
}

@Composable
private fun CardPreview(
    cardholder: String,
    cardNumber: String,
    expiry: String,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp),
        shape = RoundedCornerShape(AsterRadius.lg),
        color = colors.primary,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = AsterSpacing.lg, vertical = AsterSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
        ) {
        Text(
            text = "CARD PREVIEW",
            style = typography.labelSmall.copy(letterSpacing = AsterLetterSpacing.wide),
            color = colors.onPrimary.copy(alpha = AsterOpacity.faint),
        )
        Text(
            text = maskedCardNumberPreview(cardNumber),
            style = typography.headlineSmall.copy(
                fontWeight = AsterFontWeight.medium,
                letterSpacing = AsterLetterSpacing.spaced,
            ),
            color = colors.onPrimary,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = cardholder.trim().uppercase().ifBlank { "CARDHOLDER NAME" },
                style = typography.labelMedium,
                color = colors.onPrimary.copy(alpha = AsterOpacity.low),
            )
            Text(
                text = expiryPreview(expiry),
                style = typography.labelMedium,
                color = colors.onPrimary.copy(alpha = AsterOpacity.low),
            )
        }
    }
    }
}

private class CardNumberTransformation(private val revealed: Boolean) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter(Char::isDigit)
        val groups = digits.chunked(4)
        val shown = groups.mapIndexed { index, group ->
            if (revealed || index == groups.lastIndex) group else "•".repeat(group.length)
        }.joinToString("  ")
        return TransformedText(AnnotatedString(shown), OffsetMapping.Identity)
    }
}

private class ExpiryTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter(Char::isDigit)
        val shown = when {
            digits.isEmpty() -> ""
            digits.length <= 2 -> digits
            else -> "${digits.take(2)} / ${digits.drop(2)}"
        }
        return TransformedText(AnnotatedString(shown), OffsetMapping.Identity)
    }
}

private class CvvTransformation(private val revealed: Boolean) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val shown = if (revealed) text.text else "•".repeat(text.text.length)
        return TransformedText(AnnotatedString(shown), OffsetMapping.Identity)
    }
}

private fun maskedCardNumberPreview(cardNumber: String): String {
    val last4 = cardNumber.takeLast(4)
    val tail = if (last4.length == 4) last4 else "••••"
    return "••••  ••••  ••••  $tail"
}

private fun expiryPreview(expiry: String): String =
    if (expiry.length == 4) "${expiry.take(2)}/${expiry.drop(2)}" else "MM/YY"

private fun expiryStorage(expiry: String): String =
    if (expiry.length == 4) "${expiry.take(2)}/${expiry.drop(2)}" else expiry

private fun deriveNetwork(cardNumber: String): String? = when {
    cardNumber.startsWith("4") -> "visa"
    cardNumber.startsWith("5") -> "mastercard"
    cardNumber.startsWith("62") -> "unionpay"
    else -> null
}

@Preview
@Composable
private fun BankCardEditorScreenPreview() {
    AsterTheme {
        BankCardEditorScreen(
            vaultName = previewVaultHomeState.vaultName,
            onCancel = {},
            onSave = { _, _ -> },
        )
    }
}
