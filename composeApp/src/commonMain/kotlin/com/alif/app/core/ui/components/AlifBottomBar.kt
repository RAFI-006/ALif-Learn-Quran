package com.alif.app.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import com.alif.app.core.ui.responsive.h
import com.alif.app.core.ui.responsive.r
import com.alif.app.core.ui.responsive.w
import com.alif.app.core.ui.theme.AlifColors
import com.alif.app.core.ui.theme.AlifMotion
import com.alif.app.core.ui.theme.AlifShadows
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** One destination of the main tab bar. */
@Immutable
data class AlifTab(val label: StringResource, val icon: DrawableResource)

/**
 * Main tab bar (Home · Learn · Profile) on midnight lapis: the active tab's icon sits in a soft
 * gold pill and turns gold, its label ivory; the others stay mist indigo. A short gold line on the bar's top edge
 * marks the active tab and slides to the new one. Sits above the navigation bar / home indicator.
 */
@Composable
fun AlifBottomBar(
    tabs: List<AlifTab>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .dropShadow(RectangleShape, AlifShadows.BarUp)
            .background(AlifColors.MidnightLapis)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.h)
                .padding(horizontal = 16.w)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { index, tab ->
                AlifTabItem(
                    tab = tab,
                    selected = index == selectedIndex,
                    onClick = { onSelect(index) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        if (tabs.isNotEmpty()) SelectedTabLine(selectedIndex, tabs.size, Modifier.padding(horizontal = 16.w))
    }
}

/** Gold line on the bar's top edge, centred over the active tab; it slides when the tab changes (mirrored in RTL). */
@Composable
private fun SelectedTabLine(selectedIndex: Int, tabCount: Int, modifier: Modifier) {
    val position by animateFloatAsState(selectedIndex.toFloat(), tween(AlifMotion.STANDARD_MS))
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    Box(modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth(1f / tabCount)
                .graphicsLayer { translationX = direction * position * size.width },
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                Modifier
                    .size(width = 32.w, height = 3.h)
                    .clip(RoundedCornerShape(bottomStart = 3.r, bottomEnd = 3.r))
                    .background(AlifColors.Gold),
            )
        }
    }
}

@Composable
private fun AlifTabItem(tab: AlifTab, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        TabIndicator(tab.icon, selected)
        Spacer(Modifier.height(2.h))
        Text(
            text = stringResource(tab.label),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) AlifColors.IvoryText else AlifColors.MistIndigo,
            maxLines = 1,
        )
    }
}

/** The tab icon; when [selected] it sits in a gold-tinted pill and is drawn in gold. */
@Composable
private fun TabIndicator(icon: DrawableResource, selected: Boolean) {
    Box(
        modifier = Modifier
            .size(width = 56.w, height = 30.h)
            .clip(CircleShape)
            .background(if (selected) AlifColors.GoldIndicator else AlifColors.Transparent),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = if (selected) AlifColors.GoldLight else AlifColors.MistIndigo,
            modifier = Modifier.size(22.r),
        )
    }
}
