package com.alif.app.feature.onboarding.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alif.app.core.domain.model.TeachingLanguage
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.ext.displayName
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.system.AlifSystemBarsEffect
import com.alif.app.core.ui.theme.*
import com.alif.app.resources.Res
import com.alif.app.resources.common_continue
import com.alif.app.resources.common_save_error
import com.alif.app.resources.ic_auto_stories
import com.alif.app.resources.language_default_medium
import com.alif.app.resources.language_native_arabic
import com.alif.app.resources.language_native_bengali
import com.alif.app.resources.language_native_english
import com.alif.app.resources.language_native_hindi
import com.alif.app.resources.language_native_indonesian
import com.alif.app.resources.language_native_malayalam
import com.alif.app.resources.language_note
import com.alif.app.resources.language_primary_badge
import com.alif.app.resources.language_subtitle
import com.alif.app.resources.language_title
import com.alif.app.resources.onboarding_step
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LanguageRoute(onBack: () -> Unit, onOpenGender: () -> Unit, vm: LanguageViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.effects.collect { it.handle(onBack, onOpenGender) } }
    LanguageScreen(state, vm::onIntent)
}

/** Step 1 of 3 — which language you learn in (Stitch: ALIF - Choose Language). */
@Composable
fun LanguageScreen(state: LanguageState, onIntent: (LanguageIntent) -> Unit) {
    val stepLabel = stringResource(Res.string.onboarding_step, state.step, state.stepCount)
    AlifSystemBarsEffect(lightIcons = false)
    AlifScreen(background = AlifColors.Ivory) {
        Box(Modifier.fillMaxSize().clipToBounds()) {
            AlifKhatamWatermark(
                color = AlifColors.DeepLapis,
                modifier = Modifier.align(Alignment.TopEnd).offset(x = 48.w, y = (-48).h).size(224.r),
            )
            Column(Modifier.fillMaxSize()) {
                AlifStepTopBar(onBack = { onIntent(LanguageIntent.TapBack) })
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.w)) {
                    Spacer(Modifier.height(16.h))
                    AlifStepProgress(current = state.step, total = state.stepCount, description = stepLabel)
                    Spacer(Modifier.height(24.h))
                    AlifStepHeader(
                        eyebrow = stepLabel,
                        title = stringResource(Res.string.language_title),
                        subtitle = stringResource(Res.string.language_subtitle),
                    )
                    Spacer(Modifier.height(24.h))
                    LanguageOptions(state, onIntent)
                    Spacer(Modifier.height(24.h))
                    AlifNoteCard(text = stringResource(Res.string.language_note), icon = Res.drawable.ic_auto_stories)
                    Spacer(Modifier.height(16.h))
                }
                AlifStepFooter(
                    continueText = stringResource(Res.string.common_continue),
                    onContinue = { onIntent(LanguageIntent.TapContinue) },
                    enabled = state.canContinue,
                    errorText = if (state.hasSaveError) stringResource(Res.string.common_save_error) else null,
                )
            }
        }
    }
}

@Composable
private fun LanguageOptions(state: LanguageState, onIntent: (LanguageIntent) -> Unit) {
    Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.h)) {
        state.languages.forEach { language ->
            LanguageRow(
                language = language,
                selected = language == state.selected,
                isDefault = language == state.defaultLanguage,
                onClick = { onIntent(LanguageIntent.SelectLanguage(language)) },
            )
        }
    }
}

/** Native name large, English name small, radio on the end. The default language carries a "PRIMARY" pill. */
@Composable
private fun LanguageRow(language: TeachingLanguage, selected: Boolean, isDefault: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.r)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.h)
            .dropShadow(shape, if (selected) AlifShadows.Raised else AlifShadows.Soft)
            .clip(shape)
            .background(if (selected) AlifColors.PaleIndigoOnIvory else AlifColors.White)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 24.w, vertical = 12.h),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.w)) {
                Text(stringResource(language.nativeName), style = language.nativeNameStyle(), color = AlifColors.DeepLapis)
                if (isDefault) {
                    AlifPill(
                        text = stringResource(Res.string.language_primary_badge),
                        background = AlifColors.MidnightLapis,
                        contentColor = AlifColors.White,
                    )
                }
            }
            Text(
                text = stringResource(if (isDefault) Res.string.language_default_medium else language.displayName),
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) AlifColors.Lapis else AlifColors.Slate,
            )
        }
        RadioMark(selected)
    }
}

@Composable
private fun RadioMark(selected: Boolean) {
    if (selected) {
        AlifCheckBadge(size = 24.r)
    } else {
        Box(Modifier.size(24.r).clip(CircleShape).background(AlifColors.Ivory))
    }
}

private val TeachingLanguage.nativeName: StringResource
    get() = when (this) {
        TeachingLanguage.ARABIC -> Res.string.language_native_arabic
        TeachingLanguage.ENGLISH -> Res.string.language_native_english
        TeachingLanguage.HINDI -> Res.string.language_native_hindi
        TeachingLanguage.INDONESIAN -> Res.string.language_native_indonesian
        TeachingLanguage.BENGALI -> Res.string.language_native_bengali
        TeachingLanguage.MALAYALAM -> Res.string.language_native_malayalam
    }


/** Arabic script always in Amiri; the other native names in the heading serif. */
@Composable
private fun TeachingLanguage.nativeNameStyle(): TextStyle =
    if (this == TeachingLanguage.ARABIC) MaterialTheme.typography.arabicCallout else MaterialTheme.typography.titleLarge

private fun LanguageEffect.handle(onBack: () -> Unit, onOpenGender: () -> Unit) = when (this) {
    LanguageEffect.GoBack -> onBack()
    LanguageEffect.OpenGender -> onOpenGender()
}

@Preview
@Composable
private fun LanguageScreenPreview() = AlifTheme { LanguageScreen(LanguageState(), onIntent = {}) }
