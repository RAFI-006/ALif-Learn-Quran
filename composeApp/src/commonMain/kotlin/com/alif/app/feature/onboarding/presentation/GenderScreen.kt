package com.alif.app.feature.onboarding.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alif.app.core.domain.model.AddressAs
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.ext.withStyledPart
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.system.AlifSystemBarsEffect
import com.alif.app.core.ui.theme.*
import com.alif.app.resources.Res
import com.alif.app.resources.common_continue
import com.alif.app.resources.common_save_error
import com.alif.app.resources.gender_female
import com.alif.app.resources.gender_female_praise
import com.alif.app.resources.gender_female_pronoun
import com.alif.app.resources.gender_harakat
import com.alif.app.resources.gender_male
import com.alif.app.resources.gender_male_praise
import com.alif.app.resources.gender_male_pronoun
import com.alif.app.resources.gender_example_says
import com.alif.app.resources.gender_note
import com.alif.app.resources.gender_subtitle
import com.alif.app.resources.gender_title
import com.alif.app.resources.gender_well_done
import com.alif.app.resources.ic_menu_book
import com.alif.app.resources.onboarding_step
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun GenderRoute(onBack: () -> Unit, onOpenAge: () -> Unit, vm: GenderViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.effects.collect { it.handle(onBack, onOpenAge) } }
    GenderScreen(state, vm::onIntent)
}

/** Step 2 of 3 — how you are addressed; the Arabic pronouns are the visual (Stitch: ALIF - How Noor Addresses You). */
@Composable
fun GenderScreen(state: GenderState, onIntent: (GenderIntent) -> Unit) {
    val stepLabel = stringResource(Res.string.onboarding_step, state.step, state.stepCount)
    AlifSystemBarsEffect(lightIcons = false)
    AlifScreen(background = AlifColors.Ivory) {
        Box(Modifier.fillMaxSize().clipToBounds()) {
            AlifKhatamWatermark(
                color = AlifColors.DeepLapis,
                modifier = Modifier.align(Alignment.TopEnd).offset(x = 40.w, y = (-40).h).size(192.r),
            )
            Column(Modifier.fillMaxSize()) {
                AlifStepTopBar(onBack = { onIntent(GenderIntent.TapBack) })
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.w)) {
                    Spacer(Modifier.height(12.h))
                    AlifStepProgress(current = state.step, total = state.stepCount, description = stepLabel)
                    Spacer(Modifier.height(24.h))
                    AlifStepHeader(
                        eyebrow = stepLabel,
                        title = stringResource(Res.string.gender_title),
                        subtitle = stringResource(Res.string.gender_subtitle),
                    )
                    Spacer(Modifier.height(28.h))
                    GenderOptions(state, onIntent)
                    Spacer(Modifier.height(20.h))
                    HarakatNote()
                    Spacer(Modifier.height(16.h))
                }
                AlifStepFooter(
                    continueText = stringResource(Res.string.common_continue),
                    onContinue = { onIntent(GenderIntent.TapContinue) },
                    enabled = state.canContinue,
                    errorText = if (state.hasSaveError) stringResource(Res.string.common_save_error) else null,
                )
            }
        }
    }
}

@Composable
private fun GenderOptions(state: GenderState, onIntent: (GenderIntent) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(14.w),
    ) {
        AddressTile(
            spec = FemaleTile,
            selected = state.selected == AddressAs.FEMALE,
            onClick = { onIntent(GenderIntent.SelectAddress(AddressAs.FEMALE)) },
            modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        AddressTile(
            spec = MaleTile,
            selected = state.selected == AddressAs.MALE,
            onClick = { onIntent(GenderIntent.SelectAddress(AddressAs.MALE)) },
            modifier = Modifier.weight(1f).fillMaxHeight(),
        )
    }
}

private data class AddressTileSpec(val pronoun: StringResource, val label: StringResource, val praise: StringResource)

private val FemaleTile = AddressTileSpec(Res.string.gender_female_pronoun, Res.string.gender_female, Res.string.gender_female_praise)
private val MaleTile = AddressTileSpec(Res.string.gender_male_pronoun, Res.string.gender_male, Res.string.gender_male_praise)

/** أَنْتِ / أَنْتَ, its label, and how praise sounds in that form. */
@Composable
private fun AddressTile(spec: AddressTileSpec, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(22.r)
    val accent = if (selected) AlifColors.DeepLapis else AlifColors.Periwinkle
    Box(
        modifier = modifier
            .heightIn(min = 196.h)
            .dropShadow(shape, if (selected) AlifShadows.Small else AlifShadows.Soft)
            .clip(shape)
            .background(if (selected) AlifColors.PaleIndigo else AlifColors.White)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
    ) {
        Column(Modifier.fillMaxSize().padding(20.r), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(spec.pronoun), style = MaterialTheme.typography.arabicDisplay, color = accent)
            Text(stringResource(spec.label), style = MaterialTheme.typography.titleLarge, color = AlifColors.DeepLapis)
            Spacer(Modifier.height(12.h))
            Spacer(Modifier.weight(1f))
            PraiseLine(spec.praise, accent)
        }
        if (selected) {
            AlifCheckBadge(size = 24.r, tint = AlifColors.GoldLight, modifier = Modifier.align(Alignment.TopEnd).padding(14.r))
        }
    }
}

@Composable
private fun PraiseLine(praise: StringResource, accent: Color) {
    val word = stringResource(praise)
    val sentence = stringResource(Res.string.gender_example_says, word)
    val arabicStyle = SpanStyle(fontFamily = AlifFonts.Arabic, fontWeight = FontWeight.Bold, fontSize = 16.ssp, color = accent)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = sentence.withStyledPart(word, arabicStyle),
            style = MaterialTheme.typography.bodySmall,
            color = AlifColors.Slate,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(Res.string.gender_well_done),
            style = MaterialTheme.typography.caption,
            color = AlifColors.SlateFaint,
            textAlign = TextAlign.Center,
        )
    }
}

/** Explains the harakat; the Arabic word is set in Amiri inside whatever language the sentence is in. */
@Composable
private fun HarakatNote() {
    val harakat = stringResource(Res.string.gender_harakat)
    val note = stringResource(Res.string.gender_note, harakat)
    val arabicStyle = SpanStyle(fontFamily = AlifFonts.Arabic, fontSize = 14.ssp, color = AlifColors.DeepLapis)
    AlifNoteCard(
        text = note.withStyledPart(harakat, arabicStyle),
        icon = Res.drawable.ic_menu_book,
        background = AlifColors.Stone,
    )
}

private fun GenderEffect.handle(onBack: () -> Unit, onOpenAge: () -> Unit) = when (this) {
    GenderEffect.GoBack -> onBack()
    GenderEffect.OpenAge -> onOpenAge()
}

@Preview
@Composable
private fun GenderScreenPreview() = AlifTheme { GenderScreen(GenderState(selected = AddressAs.FEMALE), onIntent = {}) }
