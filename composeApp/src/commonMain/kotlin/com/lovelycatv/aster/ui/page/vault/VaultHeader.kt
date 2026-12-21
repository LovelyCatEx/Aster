package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.ui.component.icon.AddIcon
import com.lovelycatv.aster.ui.theme.AsterFontWeight
import com.lovelycatv.aster.ui.theme.AsterLetterSpacing
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme

@Composable
internal fun VaultHeader() {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = AsterSpacing.lg,
                end = AsterSpacing.lg,
                top = AsterSpacing.md,
                bottom = AsterSpacing.xl,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AsterSpacing.xs),
        ) {
            Text(
                text = "PERSONAL SPACE",
                style = typography.labelSmall.copy(
                    fontWeight = AsterFontWeight.semiBold,
                    letterSpacing = AsterLetterSpacing.wide,
                ),
                color = colors.onSurfaceVariant,
            )
            Text(
                text = "My vault",
                style = typography.headlineLarge,
                color = colors.onBackground,
            )
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(colors.primary),
            contentAlignment = Alignment.Center,
        ) {
            AddIcon(iconSize = AsterSizes.lg, tint = colors.onPrimary)
        }
    }
}

@Preview
@Composable
private fun VaultHeaderPreview() {
    AsterTheme {
        Column(Modifier.background(MaterialTheme.colorScheme.background)) {
            VaultHeader()
        }
    }
}
