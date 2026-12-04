package com.alif.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.alif.app.core.ui.responsive.h
import com.alif.app.core.ui.responsive.r
import com.alif.app.core.ui.responsive.w
import com.alif.app.core.ui.theme.AlifColors

/** Pager dots: the current page is a gold pill, the others small dots. */
@Composable
fun AlifPageDots(count: Int, current: Int, description: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(6.w),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            if (index == current) {
                Box(Modifier.width(24.w).height(6.h).clip(CircleShape).background(AlifColors.Gold))
            } else {
                Box(Modifier.size(6.r).clip(CircleShape).background(AlifColors.StoneDim))
            }
        }
    }
}
