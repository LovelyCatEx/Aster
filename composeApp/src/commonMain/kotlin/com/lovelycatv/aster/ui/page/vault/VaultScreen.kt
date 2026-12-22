package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.i18n.currentI18nLocale
import com.lovelycatv.aster.i18n.resolveSchemaText
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.add_item_footer
import com.lovelycatv.aster.resources.add_item_subtitle
import com.lovelycatv.aster.resources.add_item_title
import com.lovelycatv.aster.resources.vault_home_all_items
import com.lovelycatv.aster.resources.vault_home_encrypted
import com.lovelycatv.aster.resources.vault_home_items_protected
import com.lovelycatv.aster.resources.vault_home_no_items
import com.lovelycatv.aster.resources.vault_home_personal_space
import com.lovelycatv.aster.resources.vault_home_privacy_note
import com.lovelycatv.aster.resources.vault_home_recently_used
import com.lovelycatv.aster.resources.vault_home_search_placeholder
import com.lovelycatv.aster.resources.vault_home_tagline
import com.lovelycatv.aster.resources.vault_tab_favorites
import com.lovelycatv.aster.resources.vault_tab_favorites_description
import com.lovelycatv.aster.resources.vault_tab_security
import com.lovelycatv.aster.resources.vault_tab_security_description
import com.lovelycatv.aster.resources.vault_tab_settings
import com.lovelycatv.aster.resources.vault_tab_settings_description
import com.lovelycatv.aster.resources.vault_tab_vault
import com.lovelycatv.aster.ui.component.AsterSearchField
import com.lovelycatv.aster.ui.component.icon.AddIcon
import com.lovelycatv.aster.ui.component.icon.BatteryIcon
import com.lovelycatv.aster.ui.component.icon.CellularIcon
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.ClockIcon
import com.lovelycatv.aster.ui.component.icon.CopyIcon
import com.lovelycatv.aster.ui.component.icon.HiddenIcon
import com.lovelycatv.aster.ui.component.icon.KeyIcon
import com.lovelycatv.aster.ui.component.icon.LockIcon
import com.lovelycatv.aster.ui.component.icon.NavFavoritesIcon
import com.lovelycatv.aster.ui.component.icon.NavSettingsIcon
import com.lovelycatv.aster.ui.component.icon.NavVaultIcon
import com.lovelycatv.aster.ui.component.icon.ShieldIcon
import com.lovelycatv.aster.ui.component.icon.SortIcon
import com.lovelycatv.aster.ui.component.icon.WifiIcon
import com.lovelycatv.aster.ui.theme.AsterFontWeight
import com.lovelycatv.aster.ui.theme.AsterLetterSpacing
import com.lovelycatv.aster.ui.theme.AsterOpacity
import com.lovelycatv.aster.ui.theme.AsterRadius
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun VaultScreen(
    state: VaultHomeUiState,
    modifier: Modifier = Modifier,
    onAddClick: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val pagerState = rememberPagerState(pageCount = { VaultTabCount })
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var selectedCategoryTypeId by remember { mutableStateOf<String?>(null) }
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(colors.background),
    ) {
        VaultStatusBar()
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { page ->
            when (page) {
                0 -> VaultHomePage(
                    state = state,
                    query = query,
                    onQueryChange = { query = it },
                    selectedCategoryTypeId = selectedCategoryTypeId,
                    onSelectCategory = { selectedCategoryTypeId = it },
                    onAddClick = onAddClick,
                )

                1 -> VaultPlaceholderPage(
                    title = stringResource(Res.string.vault_tab_favorites),
                    description = stringResource(Res.string.vault_tab_favorites_description),
                )

                2 -> VaultPlaceholderPage(
                    title = stringResource(Res.string.vault_tab_security),
                    description = stringResource(Res.string.vault_tab_security_description),
                )

                else -> VaultPlaceholderPage(
                    title = stringResource(Res.string.vault_tab_settings),
                    description = stringResource(Res.string.vault_tab_settings_description),
                )
            }
        }
        VaultBottomBar(
            selectedIndex = pagerState.currentPage,
            onSelect = { index ->
                scope.launch { pagerState.animateScrollToPage(index) }
            },
        )
    }
}

private const val VaultTabCount = 4

@Composable
private fun VaultHomePage(
    state: VaultHomeUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedCategoryTypeId: String?,
    onSelectCategory: (String?) -> Unit,
    onAddClick: () -> Unit,
) {
    val visibleItems = state.items.filter { item ->
        val matchesCategory = selectedCategoryTypeId == null || item.typeId == selectedCategoryTypeId
        val matchesQuery = query.isBlank() ||
            item.title.contains(query, ignoreCase = true) ||
            item.subtitle.contains(query, ignoreCase = true)
        matchesCategory && matchesQuery
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        VaultHeader(vaultName = state.vaultName, onAddClick = onAddClick)
        VaultSecurityCard(totalCount = state.totalCount)
        VaultItemsSection(
            state = state,
            query = query,
            onQueryChange = onQueryChange,
            selectedCategoryTypeId = selectedCategoryTypeId,
            onSelectCategory = onSelectCategory,
            items = visibleItems,
        )
    }
}

@Composable
private fun VaultPlaceholderPage(
    title: String,
    description: String,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = AsterSpacing.xl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = typography.headlineLarge,
            color = colors.onBackground,
        )
        Spacer(modifier = Modifier.height(AsterSpacing.sm))
        Text(
            text = description,
            style = typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun VaultStatusBar() {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = AsterSpacing.xl),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "9:41",
            style = MaterialTheme.typography.titleLarge,
            color = colors.onBackground,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
        ) {
            CellularIcon(iconSize = AsterSizes.md, tint = colors.onBackground)
            WifiIcon(iconSize = AsterSizes.md, tint = colors.onBackground)
            BatteryIcon(iconSize = AsterSizes.lg, tint = colors.onBackground)
        }
    }
}

@Composable
private fun VaultHeader(
    vaultName: String,
    onAddClick: () -> Unit = {},
) {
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
                text = stringResource(Res.string.vault_home_personal_space),
                style = typography.labelSmall.copy(
                    fontWeight = AsterFontWeight.semiBold,
                    letterSpacing = AsterLetterSpacing.wide,
                ),
                color = colors.onSurfaceVariant,
            )
            Text(
                text = vaultName,
                style = typography.headlineLarge,
                color = colors.onBackground,
            )
        }
        IconButton(
            onClick = onAddClick,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(colors.primary),
        ) {
            AddIcon(iconSize = AsterSizes.lg, tint = colors.onPrimary)
        }
    }
}

@Composable
private fun VaultSecurityCard(totalCount: Int) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = AsterSpacing.lg, end = AsterSpacing.lg, bottom = AsterSpacing.xl),
        shape = RoundedCornerShape(AsterRadius.xxl),
        color = colors.primary,
    ) {
        Column(
            modifier = Modifier.padding(AsterSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AsterSpacing.lg),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
            ) {
                ShieldIcon(
                    iconSize = AsterSizes.md,
                    tint = colors.onPrimary.copy(alpha = AsterOpacity.high),
                    checked = true,
                )
                Text(
                    text = stringResource(Res.string.vault_home_tagline),
                    style = typography.titleMedium,
                    color = colors.onPrimary.copy(alpha = AsterOpacity.high),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
            ) {
                Text(
                    text = totalCount.toString(),
                    style = typography.displayLarge,
                    color = colors.onPrimary,
                )
                Text(
                    text = stringResource(Res.string.vault_home_items_protected),
                    style = typography.bodyMedium,
                    color = colors.onPrimary.copy(alpha = AsterOpacity.faint),
                    modifier = Modifier.weight(1f),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
                ) {
                    LockIcon(
                        iconSize = AsterSizes.xs,
                        tint = colors.onPrimary.copy(alpha = AsterOpacity.medium),
                    )
                    Text(
                        text = stringResource(Res.string.vault_home_encrypted),
                        style = typography.labelSmall,
                        color = colors.onPrimary.copy(alpha = AsterOpacity.medium),
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultItemsSection(
    state: VaultHomeUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedCategoryTypeId: String?,
    onSelectCategory: (String?) -> Unit,
    items: List<VaultItemUi>,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AsterSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(AsterSpacing.lg),
    ) {
        AsterSearchField(
            placeholder = stringResource(Res.string.vault_home_search_placeholder),
            value = query,
            onValueChange = onQueryChange,
        )
        VaultCategoryChips(
            categories = state.categories,
            selectedTypeId = selectedCategoryTypeId,
            onSelect = onSelectCategory,
        )
        VaultItemList(items = items)
        VaultPrivacyNote()
        Spacer(modifier = Modifier.height(AsterSpacing.sm))
    }
}

@Composable
private fun VaultCategoryChips(
    categories: List<VaultCategoryUi>,
    selectedTypeId: String?,
    onSelect: (String?) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val locale = currentI18nLocale()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
    ) {
        categories.forEach { category ->
            val selected = category.typeId == selectedTypeId
            FilterChip(
                selected = selected,
                onClick = { onSelect(category.typeId) },
                modifier = Modifier.height(36.dp),
                shape = RoundedCornerShape(AsterRadius.xl),
                label = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
                    ) {
                        Text(
                            text = resolveSchemaText(category.label, locale),
                            style = typography.labelMedium,
                            color = if (selected) colors.onPrimary else colors.secondary,
                        )
                        Text(
                            text = category.count.toString(),
                            style = typography.bodySmall,
                            color = if (selected) {
                                colors.onPrimary.copy(alpha = AsterOpacity.low)
                            } else {
                                colors.onSurfaceVariant
                            },
                        )
                    }
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = colors.background,
                    labelColor = colors.secondary,
                    selectedContainerColor = colors.primary,
                    selectedLabelColor = colors.onPrimary,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = colors.outline,
                    selectedBorderColor = colors.primary,
                ),
            )
        }
    }
}

@Composable
private fun VaultItemList(items: List<VaultItemUi>) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(verticalArrangement = Arrangement.spacedBy(AsterSpacing.md)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.vault_home_all_items),
                style = typography.headlineMedium,
                color = colors.onBackground,
            )
            Spacer(modifier = Modifier.width(AsterSpacing.sm))
            Text(
                text = stringResource(Res.string.vault_home_recently_used),
                style = typography.labelMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            SortIcon(iconSize = AsterSizes.sm, tint = colors.onBackground)
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(AsterRadius.lg),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.outlineVariant),
        ) {
            if (items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AsterSpacing.lg),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.vault_home_no_items),
                        style = typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            } else {
                Column {
                    items.forEachIndexed { index, item ->
                        VaultItemRow(item)
                        if (index != items.lastIndex) {
                            HorizontalDivider(
                                color = colors.outlineVariant,
                                thickness = 1.dp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultItemRow(
    item: VaultItemUi,
    onClick: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (item.otpCode == null) Modifier.height(76.dp) else Modifier),
        color = colors.surface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = AsterSpacing.md, end = AsterSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(AsterRadius.sm))
                    .background(colors.surfaceContainerLow),
                contentAlignment = Alignment.Center,
            ) {
                KeyIcon(iconSize = AsterSizes.lg, tint = colors.onSurface)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AsterSpacing.xs),
            ) {
                Text(
                    text = item.title,
                    style = typography.titleLarge,
                    color = colors.onSurface,
                )
                Text(
                    text = item.subtitle,
                    style = typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                if (item.otpCode != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
                    ) {
                        Text(
                            text = item.otpCode,
                            style = typography.displayMedium,
                            color = colors.onSurface,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.xs),
                        ) {
                            ClockIcon(iconSize = AsterSizes.sm, tint = colors.onSurfaceVariant)
                            Text(
                                text = item.otpSeconds.orEmpty(),
                                style = typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            if (item.otpCode != null) {
                CopyIcon(iconSize = AsterSizes.md, tint = colors.onSurface)
            } else {
                ChevronRightIcon(iconSize = AsterSizes.sm, tint = colors.onSurface)
            }
        }
    }
}

@Composable
private fun VaultPrivacyNote() {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        HiddenIcon(iconSize = AsterSizes.xs, tint = colors.onSurfaceVariant)
        Spacer(modifier = Modifier.width(AsterSpacing.sm))
        Text(
            text = stringResource(Res.string.vault_home_privacy_note),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun VaultBottomBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val vaultLabel = stringResource(Res.string.vault_tab_vault)
    val favoritesLabel = stringResource(Res.string.vault_tab_favorites)
    val securityLabel = stringResource(Res.string.vault_tab_security)
    val settingsLabel = stringResource(Res.string.vault_tab_settings)
    val items = listOf(
        vaultLabel to @Composable { tint: Color -> NavVaultIcon(iconSize = AsterSizes.lg, tint = tint) },
        favoritesLabel to @Composable { tint: Color -> NavFavoritesIcon(iconSize = AsterSizes.lg, tint = tint) },
        securityLabel to @Composable { tint: Color -> ShieldIcon(iconSize = AsterSizes.lg, tint = tint) },
        settingsLabel to @Composable { tint: Color -> NavSettingsIcon(iconSize = AsterSizes.lg, tint = tint) },
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = colors.outlineVariant, thickness = 1.dp)
        NavigationBar(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp),
            containerColor = colors.background,
            tonalElevation = 0.dp,
        ) {
            items.forEachIndexed { index, (label, icon) ->
                val selected = index == selectedIndex
                val tint = if (selected) colors.onBackground else colors.onSurfaceVariant
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(index) },
                    icon = { icon(tint) },
                    label = {
                        Text(
                            text = label,
                            style = if (selected) {
                                typography.labelSmall.copy(fontWeight = AsterFontWeight.semiBold)
                            } else {
                                typography.labelSmall
                            },
                            color = tint,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.onBackground,
                        selectedTextColor = colors.onBackground,
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = colors.onSurfaceVariant,
                        unselectedTextColor = colors.onSurfaceVariant,
                    ),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 132.dp, height = 4.dp)
                    .clip(RoundedCornerShape(AsterRadius.xs))
                    .background(colors.primary),
            )
        }
    }
}

@Preview
@Composable
private fun VaultScreenPreview() {
    AsterTheme {
        VaultScreen(
            state = previewVaultHomeState,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
