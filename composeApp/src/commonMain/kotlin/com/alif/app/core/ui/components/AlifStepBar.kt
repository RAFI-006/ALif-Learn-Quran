package com.alif.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.alif.app.core.ui.responsive.h
import com.alif.app.core.ui.responsive.w
import com.alif.app.core.ui.theme.AlifColors
import com.alif.app.core.ui.theme.bodyRelaxed
import com.alif.app.core.ui.theme.eyebrow
import com.alif.app.resources.Res
import com.alif.app.resources.cd_back
import com.alif.app.resources.ic_arrow_back
import org.jetbrains.compose.resources.stringResource

/** Top of the onboarding steps: only a round back button, transparent so the watermark shows through. Sits under the status bar. */
@Composable
fun AlifStepTopBar(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            .height(56.h)
            .padding(start = 8.w),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AlifIconButton(
            icon = Res.drawable.ic_arrow_back,
            contentDescription = stringResource(Res.string.cd_back),
            onClick = onBack,
            tint = AlifColors.Periwinkle,
        )
    }
}

/** "Step n of m" as equal segments; filled in gold up to the current step. */
@Composable
fun AlifStepProgress(current: Int, total: Int, description: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = description
                progressBarRangeInfo = ProgressBarRangeInfo(current.toFloat(), 0f..total.toFloat())
            },
        horizontalArrangement = Arrangement.spacedBy(4.w),
    ) {
        repeat(total) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(4.h)
                    .clip(CircleShape)
                    .background(if (index < current) AlifColors.Gold else AlifColors.StoneHighest),
            )
        }
    }
}

/** Eyebrow, heading and subtitle at the top of a step. */
@Composable
fun AlifStepHeader(eyebrow: String, title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Text(eyebrow, style = MaterialTheme.typography.eyebrow, color = AlifColors.Lapis)
        Spacer(Modifier.height(6.h))
        Text(
            text = title,
            style = MaterialTheme.typography.displayMedium,
            color = AlifColors.DeepLapis,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(8.h))
        Text(subtitle, style = MaterialTheme.typography.bodyRelaxed, color = AlifColors.Slate)
    }
}

/**
 * Pinned bottom of a step: an optional save error, the Continue button and an optional footnote.
 * Sits above the navigation bar / home indicator.
 */
@Composable
fun AlifStepFooter(
    continueText: String,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    errorText: String? = null,
    footnote: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AlifColors.Ivory)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
            .padding(start = 20.w, end = 20.w, top = 12.h, bottom = 20.h),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        errorText?.let {
            AlifErrorText(it)
            Spacer(Modifier.height(10.h))
        }
        AlifPrimaryButton(text = continueText, onClick = onContinue, enabled = enabled)
        footnote?.let {
            Spacer(Modifier.height(12.h))
            it()
        }
    }
}

/** A short error line, announced by screen readers when it appears. */
@Composable
fun AlifErrorText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = AlifColors.Error,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
    )
}
