package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_editor_cancel
import com.lovelycatv.aster.resources.vault_editor_footer
import com.lovelycatv.aster.resources.vault_editor_new_item
import com.lovelycatv.aster.resources.vault_editor_save_to
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.HiddenIcon
import com.lovelycatv.aster.ui.component.icon.NavFavoritesIcon
import com.lovelycatv.aster.ui.component.icon.NavVaultIcon
import com.lovelycatv.aster.ui.theme.AsterFontWeight
import com.lovelycatv.aster.ui.theme.AsterLetterSpacing
import com.lovelycatv.aster.ui.theme.AsterOpacity
import com.lovelycatv.aster.ui.theme.AsterRadius
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EditorToolbar(
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = AsterSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TextButton(
            onClick = onCancel,
            contentPadding = PaddingValues(horizontal = AsterSpacing.sm),
            modifier = Modifier.height(40.dp),
        ) {
            Text(
                text = stringResource(Res.string.vault_editor_cancel),
                style = typography.titleMedium,
                color = colors.onBackground,
            )
        }
        Text(
            text = stringResource(Res.string.vault_editor_new_item),
            style = typography.labelSmall.copy(
                fontWeight = AsterFontWeight.semiBold,
                letterSpacing = AsterLetterSpacing.wide,
            ),
            color = colors.onSurfaceVariant,
        )
        IconButton(onClick = {}) {
            NavFavoritesIcon(iconSize = AsterSizes.md, tint = colors.onBackground)
        }
    }
}

@Composable
internal fun EditorHeading(
    title: String,
    description: String = "",
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = AsterSpacing.lg, end = AsterSpacing.lg, top = AsterSpacing.md, bottom = AsterSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AsterSpacing.lg),
    ) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(14.dp),
            color = colors.primary,
            contentColor = colors.onPrimary,
        ) {
            Box(contentAlignment = Alignment.Center) {
                icon()
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AsterSpacing.xs),
        ) {
            Text(
                text = title,
                style = typography.headlineLarge,
                color = colors.onBackground,
            )
            if (description.isNotEmpty()) {
                Text(
                    text = description,
                    style = typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun EditorField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    readOnly: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
    ) {
        Text(
            text = label,
            style = typography.labelMedium,
            color = colors.onSurfaceVariant,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine,
            minLines = minLines,
            readOnly = readOnly,
            keyboardOptions = keyboardOptions,
            placeholder = if (placeholder.isNotEmpty()) {
                {
                    Text(
                        text = placeholder,
                        style = typography.bodyLarge,
                        color = colors.onSurfaceVariant,
                    )
                }
            } else {
                null
            },
            textStyle = typography.bodyLarge.copy(color = colors.onSurface),
            visualTransformation = visualTransformation,
            trailingIcon = trailing,
            shape = RoundedCornerShape(AsterRadius.sm),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.outlineVariant,
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                cursorColor = colors.primary,
                focusedTextColor = colors.onSurface,
                unfocusedTextColor = colors.onSurface,
                focusedPlaceholderColor = colors.onSurfaceVariant,
                unfocusedPlaceholderColor = colors.onSurfaceVariant,
            ),
        )
    }
}

@Composable
internal fun EditorVaultDestination(
    vaultName: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Surface(
        onClick = {},
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        color = Color.Transparent,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
        ) {
            NavVaultIcon(iconSize = AsterSizes.md, tint = colors.onBackground)
            Text(
                text = vaultName,
                style = typography.labelMedium,
                color = colors.onBackground,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(Res.string.vault_editor_save_to),
                style = typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            ChevronRightIcon(iconSize = AsterSizes.sm, tint = colors.onSurfaceVariant)
        }
    }
}

@Composable
internal fun EditorSaveActions(
    buttonText: String,
    enabled: Boolean,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = AsterSpacing.lg, end = AsterSpacing.lg, top = AsterSpacing.md),
        verticalArrangement = Arrangement.spacedBy(AsterSpacing.md),
    ) {
        Button(
            onClick = onSave,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
                disabledContainerColor = colors.primary.copy(alpha = AsterOpacity.disabled),
                disabledContentColor = colors.onPrimary,
            ),
            contentPadding = PaddingValues(0.dp),
        ) {
            Text(
                text = buttonText,
                style = MaterialTheme.typography.titleLarge,
                color = colors.onPrimary,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm, Alignment.CenterHorizontally),
        ) {
            HiddenIcon(iconSize = AsterSizes.xs, tint = colors.onSurfaceVariant)
            Text(
                text = stringResource(Res.string.vault_editor_footer),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 134.dp, height = 5.dp)
                    .background(colors.primary, RoundedCornerShape(AsterRadius.xs)),
            )
        }
    }
}
