package com.alif.app.feature.onboarding.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.ext.label
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.system.AlifSystemBarsEffect
import com.alif.app.core.ui.theme.*
import com.alif.app.resources.Res
import com.alif.app.resources.age_subtitle
import com.alif.app.resources.age_title
import com.alif.app.resources.age_years
import com.alif.app.resources.common_continue
import com.alif.app.resources.common_save_error
import com.alif.app.resources.onboarding_step
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AgeRoute(onBack: () -> Unit, onOpenHome: () -> Unit, vm: AgeViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.effects.collect { it.handle(onBack, onOpenHome) } }
    AgeScreen(state, vm::onIntent)
}

/** Step 3 of 3 — your age (Stitch: ALIF - Your Age). Continue finishes onboarding and opens Home. */
@Composable
fun AgeScreen(state: AgeState, onIntent: (AgeIntent) -> Unit) {
    val stepLabel = stringResource(Res.string.onboarding_step, state.step, state.stepCount)
    AlifSystemBarsEffect(lightIcons = false)
    AlifScreen(background = AlifColors.Ivory) {
        Box(Modifier.fillMaxSize().clipToBounds()) {
            AlifKhatamWatermark(
                color = AlifColors.Periwinkle,
                modifier = Modifier.align(Alignment.TopEnd).offset(x = 48.w, y = (-48).h).size(256.r),
            )
            Column(Modifier.fillMaxSize()) {
                AlifStepTopBar(onBack = { onIntent(AgeIntent.TapBack) })
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.w)) {
                    Spacer(Modifier.height(12.h))
                    AlifStepProgress(current = state.step, total = state.stepCount, description = stepLabel)
                    Spacer(Modifier.height(24.h))
                    AlifStepHeader(
                        eyebrow = stepLabel,
                        title = stringResource(Res.string.age_title),
                        subtitle = stringResource(Res.string.age_subtitle),
                    )
                    Spacer(Modifier.height(24.h))
                    AgeGrid(state, onIntent)
                    Spacer(Modifier.height(16.h))
                }
                AlifStepFooter(
                    continueText = stringResource(Res.string.common_continue),
                    onContinue = { onIntent(AgeIntent.TapContinue) },
                    enabled = state.canContinue,
                    errorText = if (state.hasSaveError) stringResource(Res.string.common_save_error) else null,
                )
            }
        }
    }
}

/** Two columns of age tiles; the selected one turns into the midnight gradient. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AgeGrid(state: AgeState, onIntent: (AgeIntent) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.w),
        verticalArrangement = Arrangement.spacedBy(8.h),
        maxItemsInEachRow = GRID_COLUMNS,
    ) {
        state.ages.forEach { age ->
            AgeTile(
                age = age,
                selected = age == state.selected,
                onClick = { onIntent(AgeIntent.SelectAge(age)) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AgeTile(age: AgeGroup, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(16.r)
    val fill: Brush = if (selected) AlifBrushes.PrimaryDiagonal else SolidColor(AlifColors.White)
    Box(
        modifier = modifier
            .dropShadow(shape, if (selected) AlifShadows.Hero else AlifShadows.Soft)
            .clip(shape)
            .background(fill)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 20.h, horizontal = 12.w),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(age.label),
                style = MaterialTheme.typography.displaySmall,
                color = if (selected) AlifColors.Parchment else AlifColors.DeepLapis,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.h))
            Text(
                text = stringResource(Res.string.age_years),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Normal,
                color = if (selected) AlifColors.PaleIndigoDim else AlifColors.Slate,
            )
        }
        if (selected) {
            AlifCheckBadge(
                size = 20.r,
                background = AlifColors.DeepLapisVeil,
                tint = AlifColors.GoldPale,
                modifier = Modifier.align(Alignment.TopEnd).padding(12.r),
            )
        }
    }
}

private const val GRID_COLUMNS = 2


private fun AgeEffect.handle(onBack: () -> Unit, onOpenHome: () -> Unit) = when (this) {
    AgeEffect.GoBack -> onBack()
    AgeEffect.OpenHome -> onOpenHome()
}

@Preview
@Composable
private fun AgeScreenPreview() = AlifTheme { AgeScreen(AgeState(selected = AgeGroup.AGE_25_TO_39), onIntent = {}) }
