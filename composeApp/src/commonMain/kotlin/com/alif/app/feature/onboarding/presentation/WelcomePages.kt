package com.alif.app.feature.onboarding.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.theme.*
import com.alif.app.resources.Res
import com.alif.app.resources.ic_checklist
import com.alif.app.resources.ic_listen_write
import com.alif.app.resources.ic_menu_book
import com.alif.app.resources.welcome_alif_eyebrow
import com.alif.app.resources.welcome_alif_subtitle
import com.alif.app.resources.welcome_alif_title
import com.alif.app.resources.welcome_feature_lessons_body
import com.alif.app.resources.welcome_feature_lessons_title
import com.alif.app.resources.welcome_feature_practice_body
import com.alif.app.resources.welcome_feature_practice_title
import com.alif.app.resources.welcome_feature_quizzes_body
import com.alif.app.resources.welcome_feature_quizzes_title
import com.alif.app.resources.welcome_iqra_ayah_marker
import com.alif.app.resources.welcome_iqra_eyebrow
import com.alif.app.resources.welcome_iqra_meaning
import com.alif.app.resources.welcome_iqra_reference
import com.alif.app.resources.welcome_iqra_title
import com.alif.app.resources.welcome_iqra_transliteration
import com.alif.app.resources.welcome_iqra_verse
import com.alif.app.resources.welcome_knowledge_eyebrow
import com.alif.app.resources.welcome_knowledge_hadith
import com.alif.app.resources.welcome_knowledge_meaning
import com.alif.app.resources.welcome_knowledge_note
import com.alif.app.resources.welcome_knowledge_reference
import com.alif.app.resources.welcome_knowledge_title
import com.alif.app.resources.welcome_knowledge_transliteration
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** One intro page: plaque artwork on top, then the page's heading and cards. */
@Composable
internal fun WelcomePageContent(page: WelcomePage) = when (page) {
    WelcomePage.IQRA -> IqraPage()
    WelcomePage.KNOWLEDGE -> KnowledgePage()
    WelcomePage.MEET_ALIF -> MeetAlifPage()
}

/** 1/3 — "The first word revealed was Read": Al-ʿAlaq 96:1. */
@Composable
private fun IqraPage() = WelcomePageLayout(hero = { IqraPlaqueArt() }) {
    WelcomeHeading(Res.string.welcome_iqra_eyebrow, Res.string.welcome_iqra_title)
    QuoteCard(IqraVerse)
}

/** 2/3 — "Learning is part of your faith": the hadith on seeking knowledge. */
@Composable
private fun KnowledgePage() = WelcomePageLayout(hero = { QandilPlaqueArt() }) {
    WelcomeHeading(Res.string.welcome_knowledge_eyebrow, Res.string.welcome_knowledge_title)
    QuoteCard(KnowledgeHadith)
    Text(
        text = stringResource(Res.string.welcome_knowledge_note),
        style = MaterialTheme.typography.subtext,
        color = AlifColors.Slate,
        textAlign = TextAlign.Center,
        modifier = Modifier.widthIn(max = 320.w),
    )
}

/** 3/3 — "Meet ALIF": what the app offers. */
@Composable
private fun MeetAlifPage() = WelcomePageLayout(hero = { BookPlaqueArt() }) {
    WelcomeHeading(Res.string.welcome_alif_eyebrow, Res.string.welcome_alif_title, Res.string.welcome_alif_subtitle)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.h)) {
        AlifFeatures.forEach { FeatureRow(it) }
    }
}

@Composable
private fun WelcomePageLayout(hero: @Composable () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.w, end = 24.w, top = 32.h, bottom = 8.h),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.h),
    ) {
        WelcomePlaque { hero() }
        content()
    }
}

@Composable
private fun WelcomeHeading(eyebrow: StringResource, title: StringResource, subtitle: StringResource? = null) {
    Column(Modifier.widthIn(max = 320.w), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(eyebrow), style = MaterialTheme.typography.eyebrow, color = AlifColors.Periwinkle, textAlign = TextAlign.Center)
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.welcomeTitle,
            color = AlifColors.Charcoal,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.h).semantics { heading() },
        )
        subtitle?.let {
            Text(
                text = stringResource(it),
                style = MaterialTheme.typography.subtext,
                color = AlifColors.Slate,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.h),
            )
        }
    }
}

/** A verse or hadith: Arabic, transliteration, gold hairline, meaning and source. */
private data class WelcomeQuote(
    val arabic: StringResource,
    val transliteration: StringResource,
    val meaning: StringResource,
    val reference: StringResource,
    val ayahMarker: StringResource? = null,
)

private val IqraVerse = WelcomeQuote(
    arabic = Res.string.welcome_iqra_verse,
    transliteration = Res.string.welcome_iqra_transliteration,
    meaning = Res.string.welcome_iqra_meaning,
    reference = Res.string.welcome_iqra_reference,
    ayahMarker = Res.string.welcome_iqra_ayah_marker,
)

private val KnowledgeHadith = WelcomeQuote(
    arabic = Res.string.welcome_knowledge_hadith,
    transliteration = Res.string.welcome_knowledge_transliteration,
    meaning = Res.string.welcome_knowledge_meaning,
    reference = Res.string.welcome_knowledge_reference,
)

@Composable
private fun QuoteCard(quote: WelcomeQuote) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .welcomeCard(RoundedCornerShape(24.r), 1.r)
            .padding(horizontal = 24.w, vertical = 20.h),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(quote.arabicText(), style = MaterialTheme.typography.arabicVerse, color = AlifColors.MidnightLapis)
        Text(
            text = stringResource(quote.transliteration),
            style = MaterialTheme.typography.transliteration,
            color = AlifColors.Slate,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.h),
        )
        Box(Modifier.padding(vertical = 12.h).width(64.w).height(1.r).background(AlifColors.GoldHairline))
        Text(stringResource(quote.meaning), style = MaterialTheme.typography.meaning, color = AlifColors.Charcoal, textAlign = TextAlign.Center)
        Text(
            text = stringResource(quote.reference),
            style = MaterialTheme.typography.labelMedium,
            color = AlifColors.Periwinkle,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.h),
        )
    }
}

/** The Arabic line, with the small gold ayah number after a verse. */
@Composable
private fun WelcomeQuote.arabicText(): AnnotatedString {
    val text = stringResource(arabic)
    val marker = ayahMarker?.let { stringResource(it) }
    val markerStyle = SpanStyle(color = AlifColors.GoldDark, fontSize = 16.ssp)
    return buildAnnotatedString {
        append(text)
        if (marker != null) withStyle(markerStyle) { append(" $marker") }
    }
}

private data class WelcomeFeature(val icon: DrawableResource, val title: StringResource, val body: StringResource)

private val AlifFeatures = listOf(
    WelcomeFeature(Res.drawable.ic_menu_book, Res.string.welcome_feature_lessons_title, Res.string.welcome_feature_lessons_body),
    WelcomeFeature(Res.drawable.ic_listen_write, Res.string.welcome_feature_practice_title, Res.string.welcome_feature_practice_body),
    WelcomeFeature(Res.drawable.ic_checklist, Res.string.welcome_feature_quizzes_title, Res.string.welcome_feature_quizzes_body),
)

@Composable
private fun FeatureRow(feature: WelcomeFeature) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.h)
            .welcomeCard(RoundedCornerShape(20.r), 1.r)
            .padding(horizontal = 16.w, vertical = 8.h),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.w),
    ) {
        Box(
            modifier = Modifier.size(40.r).clip(RoundedCornerShape(12.r)).background(AlifColors.GoldWash),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(feature.icon), contentDescription = null, tint = AlifColors.Periwinkle, modifier = Modifier.size(20.r))
        }
        Column {
            Text(stringResource(feature.title), style = MaterialTheme.typography.titleMedium, color = AlifColors.Charcoal)
            Text(stringResource(feature.body), style = MaterialTheme.typography.bodyMedium, color = AlifColors.Slate)
        }
    }
}

/** White card with a soft lift and an ink hairline, as on the verse card and feature rows. */
private fun Modifier.welcomeCard(shape: Shape, outline: Dp) =
    dropShadow(shape, AlifShadows.Small).clip(shape).background(AlifColors.White).border(outline, AlifColors.CardOutline, shape)
