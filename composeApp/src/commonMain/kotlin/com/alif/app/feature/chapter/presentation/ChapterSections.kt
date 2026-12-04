package com.alif.app.feature.chapter.presentation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import com.alif.app.core.domain.model.Alphabet
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.ext.withStyledPart
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.theme.*
import com.alif.app.feature.chapter.domain.LetterTile
import com.alif.app.feature.chapter.domain.TileState
import com.alif.app.resources.Res
import com.alif.app.resources.cd_letter_current
import com.alif.app.resources.cd_letter_locked
import com.alif.app.resources.cd_letter_mastered
import com.alif.app.resources.cd_letter_review
import com.alif.app.resources.chapter_action_continue
import com.alif.app.resources.chapter_action_review
import com.alif.app.resources.chapter_action_start
import com.alif.app.resources.chapter_mastery
import com.alif.app.resources.chapter_note_changes_shape
import com.alif.app.resources.chapter_note_joins_right
import com.alif.app.resources.chapter_note_title
import com.alif.app.resources.chapter_progress
import com.alif.app.resources.chapter_rtl_hint
import com.alif.app.resources.chapter_stat_attempts
import com.alif.app.resources.chapter_stat_mastered
import com.alif.app.resources.chapter_stat_mastered_value
import com.alif.app.resources.chapter_stat_streak
import com.alif.app.resources.chapter_streak_days
import com.alif.app.resources.chapter_unlock_tick
import com.alif.app.resources.chapter_your_alphabet
import com.alif.app.resources.ic_arrow_back
import com.alif.app.resources.ic_arrow_forward
import com.alif.app.resources.ic_check
import com.alif.app.resources.ic_chevron_right
import com.alif.app.resources.ic_lightbulb
import com.alif.app.resources.ic_local_fire_department
import com.alif.app.resources.ic_menu_book
import com.alif.app.resources.ic_record_voice_over
import com.alif.app.resources.letter_of_total
import com.alif.app.resources.percent_value
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val GRID_COLUMNS = 7
private const val PULSE_MS = 1200
private const val PULSE_MIN_ALPHA = 0.35f

// ---------------------------------------------------------------- hero card

/** The letter to learn next, its mastery and the way back into its lesson. */
@Composable
internal fun ChapterHeroCard(state: ChapterState, onIntent: (ChapterIntent) -> Unit) {
    val shape = RoundedCornerShape(28.r)
    Box(Modifier.fillMaxWidth().dropShadow(shape, AlifShadows.Hero).clip(shape).background(AlifBrushes.HeroCard)) {
        AlifKhatamWatermark(
            color = AlifColors.White,
            alpha = AlifAlpha.WATERMARK,
            modifier = Modifier.align(Alignment.BottomEnd).offset(x = 40.w, y = 40.h).size(224.r),
        )
        Row(Modifier.padding(24.r), horizontalArrangement = Arrangement.spacedBy(16.w), verticalAlignment = Alignment.CenterVertically) {
            HeroText(state, onIntent, Modifier.weight(1f))
            HeroArch(state.heroLetter.glyph)
        }
    }
}

@Composable
private fun HeroText(state: ChapterState, onIntent: (ChapterIntent) -> Unit, modifier: Modifier) {
    Column(modifier) {
        Text(
            text = stringResource(Res.string.letter_of_total, state.heroLetter.order, state.letterCount),
            style = MaterialTheme.typography.eyebrowSmall,
            color = AlifColors.PaleIndigoDim,
        )
        Text(state.heroLetter.name, style = MaterialTheme.typography.displayLarge, color = AlifColors.Parchment, maxLines = 1)
        Text(state.heroLetter.hint, style = MaterialTheme.typography.bodyMedium, color = AlifColors.PaleIndigo)
        Spacer(Modifier.height(16.h))
        HeroMastery(state)
        Spacer(Modifier.height(20.h))
        HeroButton(state.heroAction, onClick = { onIntent(ChapterIntent.TapHeroLesson) })
    }
}

@Composable
private fun HeroMastery(state: ChapterState) {
    Row(Modifier.fillMaxWidth()) {
        Text(stringResource(Res.string.chapter_mastery), style = MaterialTheme.typography.labelSmall, color = AlifColors.PaleIndigo, modifier = Modifier.weight(1f))
        Text(
            text = stringResource(Res.string.percent_value, state.heroMastery),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = AlifColors.PaleIndigo,
        )
    }
    Spacer(Modifier.height(4.h))
    AlifMasteryBar(
        fraction = state.heroMasteryFraction,
        tickFraction = state.unlockFraction,
        track = AlifColors.DeepLapisTrack,
        fill = AlifBrushes.MasteryFill,
        thickness = 10.h,
        tickLabel = stringResource(Res.string.chapter_unlock_tick, state.unlockThreshold),
    )
}

@Composable
private fun HeroButton(action: HeroAction, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.r)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.h)
            .dropShadow(shape, AlifShadows.Small)
            .clip(shape)
            .background(AlifColors.White)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.w),
        horizontalArrangement = Arrangement.spacedBy(8.w, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(action.label), style = MaterialTheme.typography.labelMedium, color = AlifColors.DeepLapis, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Icon(painterResource(Res.drawable.ic_arrow_forward), contentDescription = null, tint = AlifColors.DeepLapis, modifier = Modifier.size(18.r))
    }
}

/** Mihrab-shaped window with a thin gold outline holding the letter. */
@Composable
private fun HeroArch(glyph: String) {
    val shape = RoundedCornerShape(topStart = 64.r, topEnd = 64.r, bottomStart = 16.r, bottomEnd = 16.r)
    Box(
        modifier = Modifier
            .width(120.w)
            .height(168.h)
            .clip(shape)
            .background(AlifColors.WhiteVeil)
            .background(AlifBrushes.HeroCardArch)
            .border(1.r, AlifColors.GoldRimInner, shape)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(112.r).background(AlifBrushes.GoldHalo))
        Text(glyph, style = MaterialTheme.typography.arabicHero.copy(fontSize = 74.ssp, lineHeight = 96.ssp), color = AlifColors.Parchment)
    }
}

private val HeroAction.label: StringResource
    get() = when (this) {
        HeroAction.START -> Res.string.chapter_action_start
        HeroAction.CONTINUE -> Res.string.chapter_action_continue
        HeroAction.REVIEW -> Res.string.chapter_action_review
    }

// ---------------------------------------------------------------- stats

/** Mastered · Streak · Attempts. */
@Composable
internal fun ChapterStatsStrip(state: ChapterState) {
    val shape = RoundedCornerShape(16.r)
    Row(
        modifier = Modifier.fillMaxWidth().dropShadow(shape, AlifShadows.Soft).clip(shape).background(AlifColors.White).padding(vertical = 16.h),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Stat(
            icon = Res.drawable.ic_menu_book,
            value = stringResource(Res.string.chapter_stat_mastered_value, state.masteredCount, state.letterCount),
            label = stringResource(Res.string.chapter_stat_mastered),
            modifier = Modifier.weight(1f),
        )
        StatDivider()
        Stat(
            icon = Res.drawable.ic_local_fire_department,
            value = pluralStringResource(Res.plurals.chapter_streak_days, state.streakDays, state.streakDays),
            label = stringResource(Res.string.chapter_stat_streak),
            modifier = Modifier.weight(1f),
            warm = true,
        )
        StatDivider()
        Stat(
            icon = Res.drawable.ic_record_voice_over,
            value = state.attemptCount.toString(),
            label = stringResource(Res.string.chapter_stat_attempts),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun Stat(icon: DrawableResource, value: String, label: String, modifier: Modifier, warm: Boolean = false) {
    Column(modifier.semantics(mergeDescendants = true) { }, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(28.r).clip(CircleShape).background(if (warm) AlifColors.GoldGlow else AlifColors.Ivory),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = if (warm) AlifColors.Bronze else AlifColors.Periwinkle, modifier = Modifier.size(16.r))
        }
        Spacer(Modifier.height(4.h))
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = AlifColors.DeepLapis, maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelSmall, color = AlifColors.Slate, textAlign = TextAlign.Center)
    }
}

@Composable
private fun StatDivider() = Box(Modifier.width(1.w).height(32.h).background(AlifColors.Stone))

// ---------------------------------------------------------------- alphabet grid

@Composable
internal fun AlphabetSection(state: ChapterState, onIntent: (ChapterIntent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.h)) {
        AlphabetHeader(onIntent)
        // Arabic reads right to left: ا sits top-right, whatever the app language.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(verticalArrangement = Arrangement.spacedBy(8.h)) {
                state.tiles.chunked(GRID_COLUMNS).forEach { row -> TileRow(row, onIntent) }
            }
        }
    }
}

@Composable
private fun AlphabetHeader(onIntent: (ChapterIntent) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.chapter_your_alphabet),
                style = MaterialTheme.typography.headlineSmall,
                color = AlifColors.DeepLapis,
                modifier = Modifier.semantics { heading() },
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.w)) {
                Icon(painterResource(Res.drawable.ic_arrow_back), contentDescription = null, tint = AlifColors.Bronze, modifier = Modifier.size(14.r))
                Text(stringResource(Res.string.chapter_rtl_hint), style = MaterialTheme.typography.labelSmall, color = AlifColors.Slate)
            }
        }
        Row(
            modifier = Modifier.clip(CircleShape).clickable(role = Role.Button) { onIntent(ChapterIntent.TapProgress) }.padding(horizontal = 8.w, vertical = 6.h),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(Res.string.chapter_progress), style = MaterialTheme.typography.labelMedium, color = AlifColors.Periwinkle)
            Icon(painterResource(Res.drawable.ic_chevron_right), contentDescription = null, tint = AlifColors.Periwinkle, modifier = Modifier.size(16.r))
        }
    }
}

@Composable
private fun TileRow(tiles: List<LetterTile>, onIntent: (ChapterIntent) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.w)) {
        tiles.forEach { tile ->
            LetterTileView(tile, onClick = { onIntent(ChapterIntent.TapLetter(tile.letter.glyph)) }, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun LetterTileView(tile: LetterTile, onClick: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(12.r)
    val style = tile.state.style
    val description = stringResource(tile.state.description, tile.letter.name)
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .alpha(if (tile.state == TileState.LOCKED) AlifAlpha.LOCKED else 1f)
            .then(if (tile.state == TileState.CURRENT) Modifier.border(2.r, AlifColors.GoldLight, shape) else Modifier)
            .clip(shape)
            .background(style.background)
            .clickable(enabled = tile.isOpenable, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(tile.letter.glyph, style = MaterialTheme.typography.arabicCallout, color = style.glyph)
        TileMark(tile.state)
    }
}

/** Gold check (mastered), bronze dot (review) or a pulsing gold dot (current). */
@Composable
private fun BoxScope.TileMark(state: TileState) = when (state) {
    TileState.MASTERED -> AlifCheckBadge(
        size = 16.r,
        background = AlifColors.Bronze,
        modifier = Modifier.align(AbsoluteAlignment.TopRight).padding(2.r),
    )
    TileState.REVIEW -> Box(Modifier.align(AbsoluteAlignment.TopRight).padding(4.r).size(6.r).clip(CircleShape).background(AlifColors.Bronze))
    TileState.CURRENT -> PulsingDot(Modifier.align(Alignment.BottomCenter).padding(bottom = 4.h))
    TileState.LOCKED -> Unit
}

@Composable
private fun PulsingDot(modifier: Modifier) {
    val pulse by rememberInfiniteTransition().animateFloat(
        initialValue = 1f,
        targetValue = PULSE_MIN_ALPHA,
        animationSpec = infiniteRepeatable(tween(PULSE_MS, easing = LinearEasing), RepeatMode.Reverse),
    )
    Box(modifier.size(6.r).graphicsLayer { alpha = pulse }.clip(CircleShape).background(AlifColors.GoldPale))
}

private class TileStyle(val background: Color, val glyph: Color)

private val TileState.style: TileStyle
    get() = when (this) {
        TileState.MASTERED -> TileStyle(AlifColors.PaleIndigo, AlifColors.DeepLapis)
        TileState.REVIEW -> TileStyle(AlifColors.PaleIndigoSoft, AlifColors.Lapis)
        TileState.CURRENT -> TileStyle(AlifColors.DeepLapis, AlifColors.Parchment)
        TileState.LOCKED -> TileStyle(AlifColors.Stone, AlifColors.Graphite)
    }

private val TileState.description: StringResource
    get() = when (this) {
        TileState.MASTERED -> Res.string.cd_letter_mastered
        TileState.REVIEW -> Res.string.cd_letter_review
        TileState.CURRENT -> Res.string.cd_letter_current
        TileState.LOCKED -> Res.string.cd_letter_locked
    }

// ---------------------------------------------------------------- note

/** A teaching note about the hero letter's shapes. */
@Composable
internal fun ChapterNoteCard(state: ChapterState) {
    val glyph = state.heroLetter.glyph
    val body = stringResource(state.note.text, glyph)
        .withStyledPart(glyph, SpanStyle(fontFamily = AlifFonts.Arabic, fontWeight = FontWeight.Bold, color = AlifColors.DeepLapis))
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.r)).background(AlifColors.Ivory).padding(16.r),
        horizontalArrangement = Arrangement.spacedBy(12.w),
    ) {
        Box(Modifier.size(32.r).clip(CircleShape).background(AlifColors.PaleIndigo), contentAlignment = Alignment.Center) {
            Icon(painterResource(Res.drawable.ic_lightbulb), contentDescription = null, tint = AlifColors.DeepLapis, modifier = Modifier.size(18.r))
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(Res.string.chapter_note_title), style = MaterialTheme.typography.titleLarge, color = AlifColors.DeepLapis)
            Spacer(Modifier.height(2.h))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = AlifColors.Slate)
        }
    }
}

private val ChapterNote.text: StringResource
    get() = when (this) {
        ChapterNote.CHANGES_SHAPE -> Res.string.chapter_note_changes_shape
        ChapterNote.JOINS_RIGHT_ONLY -> Res.string.chapter_note_joins_right
    }

/** Sample data for previews: Alif mastered, Baa in progress. */
internal object ChapterPreviewData {
    val state: ChapterState
        get() {
            val letters = Alphabet.letters
            val tiles = letters.mapIndexed { i, letter ->
                LetterTile(letter, listOf(TileState.MASTERED, TileState.CURRENT).getOrElse(i) { TileState.LOCKED })
            }
            return ChapterState(
                tiles = tiles,
                heroLetter = letters[1],
                heroAction = HeroAction.CONTINUE,
                heroMastery = 62,
                masteredCount = 1,
                streakDays = 4,
                attemptCount = 23,
                note = ChapterNote.CHANGES_SHAPE,
            )
        }
}
