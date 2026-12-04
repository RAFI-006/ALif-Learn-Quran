package com.alif.app.feature.chapter.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.system.AlifSystemBarsEffect
import com.alif.app.core.ui.theme.*
import com.alif.app.resources.Res
import com.alif.app.resources.cd_alphabet_info
import com.alif.app.resources.cd_back
import com.alif.app.resources.home_chapter_one_eyebrow
import com.alif.app.resources.home_chapter_one_title
import com.alif.app.resources.ic_arrow_back
import com.alif.app.resources.ic_info
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ChapterRoute(
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenVoiceSetup: (String) -> Unit,
    vm: ChapterViewModel = koinViewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.effects.collect { it.handle(onBack, onOpenLesson, onOpenVoiceSetup) } }
    ChapterScreen(state, vm::onIntent)
}

/** Chapter 1 detail (Stitch: ALIF - Chapter 1 Detail): next letter, stats and the right-to-left grid. */
@Composable
fun ChapterScreen(state: ChapterState, onIntent: (ChapterIntent) -> Unit) {
    AlifSystemBarsEffect(lightIcons = false, lightNavIcons = true)
    AlifScreen(background = AlifColors.Parchment) {
        Column(Modifier.fillMaxSize()) {
            ChapterTopBar(onIntent)
            ChapterContent(state, onIntent, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ChapterContent(state: ChapterState, onIntent: (ChapterIntent) -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.w, vertical = 12.h),
        verticalArrangement = Arrangement.spacedBy(16.h),
    ) {
        ChapterHeroCard(state, onIntent)
        ChapterStatsStrip(state)
        AlphabetSection(state, onIntent)
        ChapterNoteCard(state)
    }
}

/** Back · "CHAPTER 1 / Master the Alphabet" · info. */
@Composable
private fun ChapterTopBar(onIntent: (ChapterIntent) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .dropShadow(RectangleShape, AlifShadows.Bar)
            .background(AlifColors.Parchment)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            .height(64.h)
            .padding(horizontal = 20.w),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundAction(Res.drawable.ic_arrow_back, stringResource(Res.string.cd_back), AlifColors.DeepLapis) { onIntent(ChapterIntent.TapBack) }
        Spacer(Modifier.width(8.w))
        Column(Modifier.weight(1f)) {
            Text(stringResource(Res.string.home_chapter_one_eyebrow), style = MaterialTheme.typography.eyebrowSmall, color = AlifColors.Periwinkle)
            Text(
                text = stringResource(Res.string.home_chapter_one_title),
                style = MaterialTheme.typography.headlineSmall,
                color = AlifColors.DeepLapis,
                maxLines = 1,
                modifier = Modifier.semantics { heading() },
            )
        }
        RoundAction(Res.drawable.ic_info, stringResource(Res.string.cd_alphabet_info), AlifColors.Periwinkle) { onIntent(ChapterIntent.TapInfo) }
    }
}

/** 40 dp round button on a stone circle (back, info). */
@Composable
private fun RoundAction(icon: DrawableResource, description: String, tint: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.r)
            .dropShadow(CircleShape, AlifShadows.Small)
            .clip(CircleShape)
            .background(AlifColors.Stone)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(20.r))
    }
}

private fun ChapterEffect.handle(
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenVoiceSetup: (String) -> Unit,
) = when (this) {
    ChapterEffect.GoBack -> onBack()
    is ChapterEffect.OpenLesson -> onOpenLesson(glyph)
    is ChapterEffect.OpenVoiceSetup -> onOpenVoiceSetup(glyph)
}

@Preview
@Composable
private fun ChapterScreenPreview() = AlifTheme { ChapterScreen(ChapterPreviewData.state, onIntent = {}) }
