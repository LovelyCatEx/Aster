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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.ui.component.icon.AddIcon
import com.lovelycatv.aster.ui.component.icon.HiddenIcon
import com.lovelycatv.aster.ui.component.icon.KeyIcon
import com.lovelycatv.aster.ui.component.icon.RefreshIcon
import com.lovelycatv.aster.ui.theme.AsterRadius
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme
import kotlin.random.Random

@Composable
internal fun LoginEditorScreen(
    vaultName: String,
    onCancel: () -> Unit,
    onSave: (title: String, fields: Map<String, String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    var title by remember { mutableStateOf("") }
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var showNote by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .background(colors.background),
    ) {
        VaultStatusBar()
        EditorToolbar(onCancel = onCancel)
        EditorHeading(
            title = "Login",
            description = "Keep your account details in one secure place.",
            icon = { KeyIcon(iconSize = AsterSizes.lg, tint = colors.onPrimary) },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = AsterSpacing.lg, end = AsterSpacing.lg, bottom = AsterSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AsterSpacing.lg),
        ) {
            EditorVaultDestination(vaultName = vaultName)
            EditorField(
                label = "Item name",
                value = title,
                onValueChange = { title = it },
                placeholder = "Personal email",
            )
            EditorField(
                label = "Username or email",
                value = identifier,
                onValueChange = { identifier = it },
                placeholder = "alex@example.com",
            )
            Column(verticalArrangement = Arrangement.spacedBy(AsterSpacing.sm)) {
                EditorField(
                    label = "Password",
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "••••••••••••••••",
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailing = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            HiddenIcon(
                                iconSize = AsterSizes.sm,
                                tint = colors.onSurfaceVariant,
                            )
                        }
                    },
                )
                PasswordStrengthRow(
                    password = password,
                    onGenerate = { password = generatePassword() },
                )
            }
            EditorField(
                label = "Website",
                value = website,
                onValueChange = { website = it },
                placeholder = "https://example.com",
            )
            if (showNote) {
                EditorField(
                    label = "Note",
                    value = note,
                    onValueChange = { note = it },
                    placeholder = "Add a note",
                )
            } else {
                TextButton(
                    onClick = { showNote = true },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.height(34.dp),
                ) {
                    AddIcon(iconSize = AsterSizes.sm, tint = colors.onBackground)
                    Spacer(modifier = Modifier.width(AsterSpacing.xs))
                    Text(
                        text = "Add a note",
                        style = typography.labelMedium,
                        color = colors.onBackground,
                    )
                }
            }
        }
        EditorSaveActions(
            buttonText = "Save login",
            enabled = title.isNotBlank(),
            onSave = {
                val fields = buildMap {
                    val trimmedIdentifier = identifier.trim()
                    if (trimmedIdentifier.isNotEmpty()) {
                        if (trimmedIdentifier.contains("@")) {
                            put("email", trimmedIdentifier)
                        } else {
                            put("username", trimmedIdentifier)
                        }
                    }
                    if (password.isNotBlank()) put("password", password)
                    if (website.isNotBlank()) put("host", website.trim())
                    if (showNote && note.isNotBlank()) put("notes", note.trim())
                }
                onSave(title.trim(), fields)
            },
        )
    }
}

@Composable
private fun PasswordStrengthRow(
    password: String,
    onGenerate: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val strength = when {
        password.length >= 16 -> 4
        password.length >= 10 -> 3
        password.length >= 6 -> 2
        password.isNotEmpty() -> 1
        else -> 0
    }
    val strengthLabel = when (strength) {
        4 -> "Strong"
        3 -> "Medium"
        2 -> "Fair"
        else -> "Weak"
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(AsterSpacing.xs)) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .size(width = 10.dp, height = 3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (index < strength) colors.onSurfaceVariant else colors.outlineVariant,
                        ),
                )
            }
        }
        Text(
            text = strengthLabel,
            style = typography.labelMedium,
            color = colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.weight(1f))
        TextButton(
            onClick = onGenerate,
            contentPadding = PaddingValues(0.dp),
        ) {
            RefreshIcon(iconSize = AsterSizes.sm, tint = colors.onBackground)
            Spacer(modifier = Modifier.width(AsterSpacing.xs))
            Text(
                text = "Generate password",
                style = typography.labelMedium,
                color = colors.onBackground,
            )
        }
    }
}

private const val PASSWORD_ALPHABET =
    "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%^&*"

private fun generatePassword(length: Int = 20): String =
    buildString(length) {
        repeat(length) {
            append(PASSWORD_ALPHABET[Random.nextInt(PASSWORD_ALPHABET.length)])
        }
    }

@Preview
@Composable
private fun LoginEditorScreenPreview() {
    AsterTheme {
        LoginEditorScreen(
            vaultName = previewVaultHomeState.vaultName,
            onCancel = {},
            onSave = { _, _ -> },
        )
    }
}
