package com.lovelycatv.aster.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.ui.theme.AsterOpacity
import com.lovelycatv.aster.ui.theme.AsterRadius
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme

@Composable
fun AsterChip(
    label: String,
    count: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val shape = RoundedCornerShape(AsterRadius.xl)
    Row(
        modifier = modifier
            .height(36.dp)
            .clip(shape)
            .background(if (selected) colors.primary else colors.background)
            .then(
                if (selected) {
                    Modifier
                } else {
                    Modifier.border(1.dp, colors.outline, shape)
                }
            )
            .padding(horizontal = AsterSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
    ) {
        Text(
            text = label,
            style = typography.labelMedium,
            color = if (selected) colors.onPrimary else colors.secondary,
        )
        Text(
            text = count,
            style = typography.bodySmall,
            color = if (selected) {
                colors.onPrimary.copy(alpha = AsterOpacity.low)
            } else {
                colors.onSurfaceVariant
            },
        )
    }
}

@Preview
@Composable
private fun AsterChipPreview() {
    AsterTheme {
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(AsterSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
        ) {
            AsterChip(label = "All", count = "24", selected = true)
            AsterChip(label = "Logins", count = "12", selected = false)
        }
    }
}
