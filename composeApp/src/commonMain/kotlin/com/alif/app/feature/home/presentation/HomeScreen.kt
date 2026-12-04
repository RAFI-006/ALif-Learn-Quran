package com.alif.app.feature.home.presentation

import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.system.AlifSystemBarsEffect
import com.alif.app.core.ui.theme.*
import com.alif.app.resources.Res
import com.alif.app.resources.cd_profile
import com.alif.app.resources.home_chapter_count
import com.alif.app.resources.home_chapter_one_eyebrow
import com.alif.app.resources.home_chapter_one_letters
import com.alif.app.resources.home_chapter_one_summary
import com.alif.app.resources.home_chapter_one_title
import com.alif.app.resources.home_chapter_two_eyebrow
import com.alif.app.resources.home_chapter_two_letter
import com.alif.app.resources.home_chapter_two_locked
import com.alif.app.resources.home_chapter_two_title
import com.alif.app.resources.home_greeting_guest
import com.alif.app.resources.home_salam
import com.alif.app.resources.home_start_with
import com.alif.app.resources.home_step_listen
import com.alif.app.resources.home_step_listen_hint
import com.alif.app.resources.home_step_quiz
import com.alif.app.resources.home_step_quiz_hint
import com.alif.app.resources.home_step_say
import com.alif.app.resources.home_step_say_hint
import com.alif.app.resources.home_step_test
import com.alif.app.resources.home_step_test_hint
import com.alif.app.resources.home_step_write
import com.alif.app.resources.home_step_write_hint
import com.alif.app.resources.home_teacher_quote
import com.alif.app.resources.home_teacher_role
import com.alif.app.resources.home_teacher_role_male
import com.alif.app.resources.home_teacher_specialty
import com.alif.app.resources.home_unlock_rule
import com.alif.app.resources.home_your_path
import com.alif.app.resources.ic_checklist
import com.alif.app.resources.ic_draw
import com.alif.app.resources.ic_hearing
import com.alif.app.resources.ic_lock
import com.alif.app.resources.ic_record_voice_over
import com.alif.app.resources.ic_school
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeRoute(
    onOpenChapter: () -> Unit,
    onOpenProfile: () -> Unit,
    vm: HomeViewModel = koinViewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.effects.collect { it.handle(onOpenChapter, onOpenProfile) } }
    HomeScreen(state, vm::onIntent)
}

/** Home for a new learner (Stitch: ALIF - Home (New User)) — first visit, no progress yet. */
@Composable
fun HomeScreen(state: HomeState, onIntent: (HomeIntent) -> Unit) {
    AlifSystemBarsEffect(lightIcons = false, lightNavIcons = true)
    AlifScreen(background = AlifColors.Parchment) {
        Box(Modifier.fillMaxSize().clipToBounds()) {
            Box(Modifier.fillMaxWidth().height(384.h).background(AlifBrushes.HomeCanopy))
            AlifKhatamWatermark(
                color = AlifColors.Periwinkle,
                modifier = Modifier.align(Alignment.TopEnd).offset(x = 48.w, y = 8.h).size(256.r),
            )
            HomeContent(state, onIntent)
        }
    }
}

@Composable
private fun HomeContent(state: HomeState, onIntent: (HomeIntent) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            .padding(horizontal = 20.w),
    ) {
        Spacer(Modifier.height(20.h))
        Greeting(state, onIntent)
        Spacer(Modifier.height(28.h))
        TeacherCard(state.teacher, state.unlockThreshold)
        Spacer(Modifier.height(24.h))
        PathHeader()
        Spacer(Modifier.height(12.h))
        ChapterOneCard(state, onIntent)
        Spacer(Modifier.height(12.h))
        ChapterTwoCard()
        Spacer(Modifier.height(24.h))
    }
}

/** Greeting on the left; the learner's photo on the right, tappable to open Profile. */
@Composable
private fun Greeting(state: HomeState, onIntent: (HomeIntent) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            val name = state.learnerName
            if (name != null) NamedGreeting(name) else GuestGreeting()
            Spacer(Modifier.height(8.h))
            GoldAccent()
        }
        Spacer(Modifier.width(12.w))
        AlifLearnerAvatar(
            photoUrl = state.learnerPhotoUrl,
            initial = state.learnerInitial,
            ringed = true,
            modifier = Modifier
                .size(52.r)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClickLabel = stringResource(Res.string.cd_profile), onClick = { onIntent(HomeIntent.TapProfile) }),
        )
    }
}

/** "Assalamu alaikum," on its own line, then the learner's name in the display style. */
@Composable
private fun NamedGreeting(name: String) {
    Text(stringResource(Res.string.home_salam), style = MaterialTheme.typography.quote, color = AlifColors.Periwinkle)
    Text(
        text = name,
        style = MaterialTheme.typography.displayMedium,
        color = AlifColors.DeepLapis,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.semantics { heading() },
    )
}

@Composable
private fun GuestGreeting() = Text(
    text = stringResource(Res.string.home_greeting_guest),
    style = MaterialTheme.typography.displayMedium,
    color = AlifColors.DeepLapis,
    modifier = Modifier.semantics { heading() },
)

/** Short gold rule with a dot under the greeting, echoing the gold of the selected tab. */
@Composable
private fun GoldAccent() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.w)) {
        Box(Modifier.size(width = 28.w, height = 3.h).clip(CircleShape).background(AlifColors.Gold))
        Box(Modifier.size(4.r).clip(CircleShape).background(AlifColors.Bronze))
    }
}

/** The chosen teacher, how every lesson works (practise, then quiz and test), and the pass mark. */
@Composable
private fun TeacherCard(teacher: Teacher, unlockThreshold: Int) {
    val shape = RoundedCornerShape(16.r)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .dropShadow(shape, AlifShadows.Small)
            .clip(shape)
            .background(AlifBrushes.TeacherCard)
            .padding(20.r),
        verticalArrangement = Arrangement.spacedBy(16.h),
    ) {
        TeacherRow(teacher)
        Text(
            text = stringResource(Res.string.home_teacher_quote),
            style = MaterialTheme.typography.quote,
            color = AlifColors.DeepLapis,
            modifier = Modifier.padding(start = 4.w),
        )
        MethodSteps()
        UnlockRule(unlockThreshold)
    }
}

@Composable
private fun TeacherRow(teacher: Teacher) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.w)) {
            Text(stringResource(teacher.displayName), style = MaterialTheme.typography.labelMedium, color = AlifColors.DeepLapis, maxLines = 1)
            Box(Modifier.size(4.r).clip(CircleShape).background(AlifColors.Bronze))
            Text(
                text = stringResource(teacher.homeRole),
                style = MaterialTheme.typography.labelSmall,
                color = AlifColors.Slate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(stringResource(Res.string.home_teacher_specialty), style = MaterialTheme.typography.labelSmall, color = AlifColors.Periwinkle)
    }
}

/** Practise (Listen · Say it · Write it), then check (Quiz · Test). */
@Composable
private fun MethodSteps() {
    Column(verticalArrangement = Arrangement.spacedBy(8.h)) {
        StepRow {
            MethodStep(Res.drawable.ic_hearing, Res.string.home_step_listen, Res.string.home_step_listen_hint, Modifier.weight(1f).fillMaxHeight())
            MethodStep(Res.drawable.ic_record_voice_over, Res.string.home_step_say, Res.string.home_step_say_hint, Modifier.weight(1f).fillMaxHeight())
            MethodStep(Res.drawable.ic_draw, Res.string.home_step_write, Res.string.home_step_write_hint, Modifier.weight(1f).fillMaxHeight())
        }
        StepRow {
            MethodStep(Res.drawable.ic_checklist, Res.string.home_step_quiz, Res.string.home_step_quiz_hint, Modifier.weight(1f).fillMaxHeight())
            MethodStep(Res.drawable.ic_school, Res.string.home_step_test, Res.string.home_step_test_hint, Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
private fun StepRow(content: @Composable RowScope.() -> Unit) = Row(
    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
    horizontalArrangement = Arrangement.spacedBy(8.w),
    content = content,
)

@Composable
private fun MethodStep(icon: DrawableResource, title: StringResource, hint: StringResource, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.r))
            .background(AlifColors.IvoryTile)
            .padding(10.r)
            .semantics(mergeDescendants = true) { },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(32.r).dropShadow(CircleShape, AlifShadows.Small).clip(CircleShape).background(AlifColors.White),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = AlifColors.Periwinkle, modifier = Modifier.size(18.r))
        }
        Spacer(Modifier.height(6.h))
        Text(stringResource(title), style = MaterialTheme.typography.labelMedium, color = AlifColors.DeepLapis, textAlign = TextAlign.Center)
        Text(stringResource(hint), style = MaterialTheme.typography.labelSmall, color = AlifColors.Slate, textAlign = TextAlign.Center)
    }
}

@Composable
private fun UnlockRule(unlockThreshold: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.r))
            .background(AlifColors.Stone)
            .padding(horizontal = 12.w, vertical = 8.h),
        horizontalArrangement = Arrangement.spacedBy(8.w),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.r).clip(CircleShape).background(AlifColors.Bronze))
        Text(
            text = stringResource(Res.string.home_unlock_rule, unlockThreshold),
            style = MaterialTheme.typography.labelSmall,
            color = AlifColors.Slate,
        )
    }
}

@Composable
private fun PathHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(Res.string.home_your_path),
            style = MaterialTheme.typography.headlineSmall,
            color = AlifColors.DeepLapis,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        AlifPill(text = stringResource(Res.string.home_chapter_count))
    }
}

/** Chapter 1 card with its call to action ("Start with Alif ا"). Beats like a heart and is tappable as a whole. */
@Composable
private fun ChapterOneCard(state: HomeState, onIntent: (HomeIntent) -> Unit) {
    val shape = RoundedCornerShape(16.r)
    val beat by rememberHeartbeat()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = beat; scaleY = beat }
            .dropShadow(shape, AlifShadows.Small)
            .clip(shape)
            .background(AlifColors.White)
            .clickable(onClick = { onIntent(HomeIntent.TapStartLesson) })
            .padding(20.r),
        verticalArrangement = Arrangement.spacedBy(16.h),
    ) {
        ChapterOneHeader(state)
        AlifPrimaryButton(
            text = stringResource(Res.string.home_start_with, state.firstLetter.name),
            onClick = { onIntent(HomeIntent.TapStartLesson) },
            size = AlifButtonSize.Medium,
            arabicGlyph = state.firstLetter.glyph,
        )
    }
}

@Composable
private fun ChapterOneHeader(state: HomeState) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.w)) {
        ChapterBadge(letters = stringResource(Res.string.home_chapter_one_letters), active = true)
        Column(Modifier.weight(1f)) {
            Text(stringResource(Res.string.home_chapter_one_eyebrow), style = MaterialTheme.typography.eyebrowSmall, color = AlifColors.Periwinkle)
            Text(
                text = stringResource(Res.string.home_chapter_one_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = AlifColors.DeepLapis,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.h))
            Text(
                text = stringResource(Res.string.home_chapter_one_summary, state.letterCount),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Normal,
                color = AlifColors.Slate,
            )
        }
    }
}

/** Two quick beats ("lub-dub"), then a rest, on a loop: invites the learner to tap the card. */
@Composable
private fun rememberHeartbeat() = rememberInfiniteTransition().animateFloat(
    initialValue = 1f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
        keyframes {
            durationMillis = HEARTBEAT_CYCLE_MS
            HEARTBEAT_FIRST_SCALE at HEARTBEAT_STEP_MS
            1f at HEARTBEAT_STEP_MS * 2
            HEARTBEAT_SECOND_SCALE at HEARTBEAT_STEP_MS * 3
            1f at HEARTBEAT_STEP_MS * 4
        },
    ),
)

/** Chapter 2, locked until Chapter 1 is mastered. */
@Composable
private fun ChapterTwoCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(AlifAlpha.LOCKED)
            .clip(RoundedCornerShape(16.r))
            .background(AlifColors.StoneHighSoft)
            .padding(20.r)
            .semantics(mergeDescendants = true) { },
        horizontalArrangement = Arrangement.spacedBy(16.w),
    ) {
        ChapterBadge(letters = stringResource(Res.string.home_chapter_two_letter), active = false)
        Column(Modifier.weight(1f)) {
            Text(stringResource(Res.string.home_chapter_two_eyebrow), style = MaterialTheme.typography.eyebrowSmall, color = AlifColors.Graphite)
            Text(stringResource(Res.string.home_chapter_two_title), style = MaterialTheme.typography.titleLarge, color = AlifColors.Slate)
            Spacer(Modifier.height(4.h))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.w)) {
                Icon(painterResource(Res.drawable.ic_lock), contentDescription = null, tint = AlifColors.Graphite, modifier = Modifier.size(15.r))
                Text(stringResource(Res.string.home_chapter_two_locked), style = MaterialTheme.typography.labelSmall, color = AlifColors.Graphite)
            }
        }
    }
}

@Composable
private fun ChapterBadge(letters: String, active: Boolean) {
    val shape = RoundedCornerShape(12.r)
    val fill: Brush = if (active) AlifBrushes.GoldBadge else SolidColor(AlifColors.StoneHighest)
    Box(
        modifier = Modifier
            .size(52.r)
            .dropShadow(shape, if (active) AlifShadows.Small else AlifShadows.Soft)
            .clip(shape)
            .background(fill),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = letters,
            style = MaterialTheme.typography.arabicCallout.copy(fontSize = 17.ssp),
            color = if (active) AlifColors.DeepLapis else AlifColors.Graphite,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** Heartbeat on the Chapter 1 card: a stronger first beat, a softer second, then a rest. */
private const val HEARTBEAT_CYCLE_MS = 1600
private const val HEARTBEAT_STEP_MS = 140
private const val HEARTBEAT_FIRST_SCALE = 1.03f
private const val HEARTBEAT_SECOND_SCALE = 1.015f

/** "Your teacher", in the teacher's grammatical gender (Arabic, Hindi, Bengali and Malayalam differ). */
private val Teacher.homeRole: StringResource
    get() = when (this) {
        Teacher.NOOR -> Res.string.home_teacher_role
        Teacher.KHURRAM -> Res.string.home_teacher_role_male
    }

private fun HomeEffect.handle(onOpenChapter: () -> Unit, onOpenProfile: () -> Unit) = when (this) {
    HomeEffect.OpenChapter -> onOpenChapter()
    HomeEffect.OpenProfile -> onOpenProfile()
}

@Preview
@Composable
private fun HomeScreenPreview() = AlifTheme { HomeScreen(HomeState(learnerName = "Sara", teacher = Teacher.KHURRAM), onIntent = {}) }
