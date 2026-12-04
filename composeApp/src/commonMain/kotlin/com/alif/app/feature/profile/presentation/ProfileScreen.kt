package com.alif.app.feature.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alif.app.core.domain.model.AddressAs
import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.ext.displayName
import com.alif.app.core.ui.ext.label
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.system.AlifSystemBarsEffect
import com.alif.app.core.ui.system.rememberAlifShareSheet
import com.alif.app.core.ui.theme.*
import com.alif.app.resources.Res
import com.alif.app.resources.common_prefer_not_to_say
import com.alif.app.resources.gender_female
import com.alif.app.resources.gender_female_pronoun
import com.alif.app.resources.gender_male
import com.alif.app.resources.gender_male_pronoun
import com.alif.app.resources.home_teacher_name
import com.alif.app.resources.home_teacher_specialty
import com.alif.app.resources.ic_calendar_today
import com.alif.app.resources.ic_check
import com.alif.app.resources.ic_chevron_right
import com.alif.app.resources.ic_description
import com.alif.app.resources.ic_help
import com.alif.app.resources.ic_info
import com.alif.app.resources.ic_ios_share
import com.alif.app.resources.ic_record_voice_over
import com.alif.app.resources.ic_school
import com.alif.app.resources.ic_security
import com.alif.app.resources.ic_star
import com.alif.app.resources.ic_translate
import com.alif.app.resources.profile_about
import com.alif.app.resources.profile_address_as
import com.alif.app.resources.profile_address_value
import com.alif.app.resources.profile_age_range
import com.alif.app.resources.profile_alif_mark
import com.alif.app.resources.profile_colophon
import com.alif.app.resources.profile_help
import com.alif.app.resources.profile_invite_friends
import com.alif.app.resources.profile_invite_message
import com.alif.app.resources.profile_not_set
import com.alif.app.resources.profile_personalized
import com.alif.app.resources.profile_pick_address
import com.alif.app.resources.profile_pick_age
import com.alif.app.resources.profile_pick_language
import com.alif.app.resources.profile_pick_teacher
import com.alif.app.resources.profile_privacy
import com.alif.app.resources.profile_rate
import com.alif.app.resources.profile_rate_hint
import com.alif.app.resources.profile_sadaqah_arabic
import com.alif.app.resources.profile_sadaqah_badge
import com.alif.app.resources.profile_sadaqah_body
import com.alif.app.resources.profile_sadaqah_title
import com.alif.app.resources.profile_save_failed
import com.alif.app.resources.profile_selected
import com.alif.app.resources.profile_sign_out
import com.alif.app.resources.profile_sign_out_failed
import com.alif.app.resources.profile_signing_out
import com.alif.app.resources.profile_support
import com.alif.app.resources.profile_teacher
import com.alif.app.resources.profile_teaching_language
import com.alif.app.resources.profile_terms
import com.alif.app.resources.profile_title
import com.alif.app.resources.profile_your_learning
import com.alif.app.resources.teacher_khurram
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProfileRoute(
    onOpenSignIn: () -> Unit,
    vm: ProfileViewModel = koinViewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val shareSheet = rememberAlifShareSheet()
    val inviteMessage by rememberUpdatedState(stringResource(Res.string.profile_invite_message, state.inviteLink))
    LaunchedEffect(Unit) { vm.effects.collect { it.handle(onOpenSignIn, { shareSheet(inviteMessage) }) } }
    ProfileScreen(state, vm::onIntent)
}

/** Profile (Stitch: ALIF - Profile): learning preferences, Sadaqah Jariyah invite and sign out. */
@Composable
fun ProfileScreen(state: ProfileState, onIntent: (ProfileIntent) -> Unit) {
    AlifSystemBarsEffect(lightIcons = false, lightNavIcons = true)
    AlifScreen(background = AlifColors.Parchment) {
        Box(Modifier.fillMaxSize().clipToBounds()) {
            ProfileBackdrop()
            ProfileContent(state, onIntent)
        }
    }
    state.picker?.let { PickerSheet(it, onIntent) }
}

/** Home's pale canopy with the khatam pattern in the top-right corner. */
@Composable
private fun BoxScope.ProfileBackdrop() {
    Box(Modifier.fillMaxWidth().height(384.h).background(AlifBrushes.HomeCanopy))
    AlifKhatamWatermark(
        color = AlifColors.Periwinkle,
        modifier = Modifier.align(Alignment.TopEnd).offset(x = 48.w, y = 8.h).size(256.r),
    )
}

@Composable
private fun ProfileContent(state: ProfileState, onIntent: (ProfileIntent) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            .padding(start = 20.w, end = 20.w, top = 24.h),
        verticalArrangement = Arrangement.spacedBy(24.h),
    ) {
        ProfileHeader(state)
        SadaqahCard(onIntent)
        LearningSection(state, onIntent)
        if (state.hasSupportLinks) SupportSection(state.supportLinks, onIntent)
        ProfileFooter(state, onIntent)
    }
}

/** The learner's name and email (or "Profile" when signed out) on the left, their photo opposite. */
@Composable
private fun ProfileHeader(state: ProfileState) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.w)) {
        Box(Modifier.weight(1f)) { HeaderText(state) }
        if (state.hasAccountDetails) GoldRingAvatar(state)
    }
}

@Composable
private fun HeaderText(state: ProfileState) {
    Column(verticalArrangement = Arrangement.spacedBy(2.h)) {
        HeaderTitle(state.learnerName ?: stringResource(Res.string.profile_title))
        state.learnerEmail?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = AlifColors.Slate, maxLines = 1, overflow = TextOverflow.Ellipsis) }
    }
}

@Composable
private fun HeaderTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.displayMedium,
        fontWeight = FontWeight.SemiBold,
        color = AlifColors.DeepLapis,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.semantics { heading() },
    )
}

@Composable
private fun GoldRingAvatar(state: ProfileState) {
    Box(
        modifier = Modifier.size(72.r).clip(CircleShape).background(AlifBrushes.AvatarGoldRing).padding(3.r),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.fillMaxSize().clip(CircleShape).background(AlifColors.White).padding(2.r)) {
            AlifLearnerAvatar(photoUrl = state.learnerPhotoUrl, initial = state.learnerInitial, modifier = Modifier.fillMaxSize())
        }
    }
}

/** Teacher, teaching language, how Noor addresses you, age range. */
@Composable
private fun LearningSection(state: ProfileState, onIntent: (ProfileIntent) -> Unit) {
    SettingsSection(
        title = stringResource(Res.string.profile_your_learning),
        trailing = stringResource(Res.string.profile_personalized),
    ) {
        SettingsRow(
            icon = Res.drawable.ic_school,
            tone = TileTone.WARM,
            title = stringResource(Res.string.profile_teacher),
            subtitle = stringResource(Res.string.home_teacher_specialty),
            onClick = { onIntent(ProfileIntent.TapTeacher) },
        ) {
            RowValue(stringResource(state.teacher.displayName), color = AlifColors.Periwinkle, fontWeight = FontWeight.Medium)
        }
        RowDivider()
        SettingsRow(
            icon = Res.drawable.ic_translate,
            tone = TileTone.WARM,
            title = stringResource(Res.string.profile_teaching_language),
            onClick = { onIntent(ProfileIntent.TapTeachingLanguage) },
        ) {
            RowValue(stringResource(state.teachingLanguage.displayName))
        }
        RowDivider()
        SettingsRow(
            icon = Res.drawable.ic_record_voice_over,
            tone = TileTone.COOL,
            title = stringResource(Res.string.profile_address_as),
            onClick = { onIntent(ProfileIntent.TapAddressAs) },
        ) {
            AddressValue(state.addressAs)
        }
        RowDivider()
        SettingsRow(
            icon = Res.drawable.ic_calendar_today,
            tone = TileTone.WARM,
            title = stringResource(Res.string.profile_age_range),
            onClick = { onIntent(ProfileIntent.TapAgeGroup) },
        ) {
            RowValue(stringResource(state.ageGroup?.label ?: Res.string.profile_not_set))
        }
    }
}

/** أَنْتِ (Female) / أَنْتَ (Male), or a plain label when there is no pronoun to show. */
@Composable
private fun AddressValue(addressAs: AddressAs?) {
    val pronoun = addressAs?.pronoun
    if (pronoun == null) {
        RowValue(stringResource(addressAs?.let { Res.string.common_prefer_not_to_say } ?: Res.string.profile_not_set))
        return
    }
    Text(stringResource(pronoun), style = MaterialTheme.typography.arabicInline, fontWeight = FontWeight.Bold, color = AlifColors.DeepLapis)
    Text(
        text = stringResource(Res.string.profile_address_value, stringResource(addressAs.genderLabel)),
        style = MaterialTheme.typography.bodySmall,
        color = AlifColors.Graphite,
    )
}

/** The gold-rimmed night card inviting friends (Sadaqah Jariyah). */
@Composable
private fun SadaqahCard(onIntent: (ProfileIntent) -> Unit) {
    val shape = RoundedCornerShape(24.r)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .dropShadow(shape, AlifShadows.Hero)
            .clip(shape)
            .background(AlifBrushes.SadaqahCard)
            .border(1.r, AlifColors.GoldBorder, shape),
    ) {
        AlifKhatamWatermark(
            color = AlifColors.IvoryText,
            modifier = Modifier.align(Alignment.BottomStart).offset(x = (-48).w, y = 32.h).size(224.r),
        )
        Column(Modifier.padding(20.r), verticalArrangement = Arrangement.spacedBy(14.h)) {
            SadaqahBadgeRow()
            Column(verticalArrangement = Arrangement.spacedBy(4.h)) {
                Text(stringResource(Res.string.profile_sadaqah_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Normal, color = AlifColors.IvoryText)
                Text(stringResource(Res.string.profile_sadaqah_body), style = MaterialTheme.typography.bodySmall, color = AlifColors.MistIndigo)
            }
            InviteButton(onClick = { onIntent(ProfileIntent.TapInviteFriends) })
        }
    }
}

@Composable
private fun SadaqahBadgeRow() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(AlifColors.GoldBadgeFill)
                .border(1.r, AlifColors.GoldBadgeRim, CircleShape)
                .padding(horizontal = 10.w, vertical = 4.h),
            horizontalArrangement = Arrangement.spacedBy(6.w),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(6.r).clip(CircleShape).background(AlifColors.GoldBadge))
            Text(stringResource(Res.string.profile_sadaqah_badge), style = MaterialTheme.typography.eyebrowSmall, color = AlifColors.GoldBadge)
        }
        Spacer(Modifier.weight(1f))
        Text(stringResource(Res.string.profile_sadaqah_arabic), style = MaterialTheme.typography.arabicInline, color = AlifColors.GoldArabicMuted)
    }
}

@Composable
private fun InviteButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.r)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.h)
            .clip(shape)
            .background(AlifBrushes.GoldButton)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(8.w, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(Res.string.profile_invite_friends), style = MaterialTheme.typography.titleMedium, color = AlifColors.DeepLapis)
        Icon(painterResource(Res.drawable.ic_ios_share), contentDescription = null, tint = AlifColors.DeepLapis, modifier = Modifier.size(18.r))
    }
}

/** Rate, help, about, privacy, terms. */
@Composable
private fun SupportSection(links: List<SupportLink>, onIntent: (ProfileIntent) -> Unit) {
    SettingsSection(title = stringResource(Res.string.profile_support)) {
        links.forEachIndexed { index, link ->
            if (index > 0) RowDivider()
            SettingsRow(
                icon = link.icon,
                tone = link.tone,
                title = stringResource(link.title),
                onClick = { onIntent(ProfileIntent.TapSupportLink(link)) },
            ) {
                link.hint?.let { RowValue(stringResource(it), color = AlifColors.Ochre, fontWeight = FontWeight.Medium) }
            }
        }
    }
}

/** Sign out and the app colophon. */
@Composable
private fun ProfileFooter(state: ProfileState, onIntent: (ProfileIntent) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 4.h, bottom = 24.h),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.h),
    ) {
        Text(
            text = stringResource(if (state.isSigningOut) Res.string.profile_signing_out else Res.string.profile_sign_out),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = AlifColors.Error,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(enabled = !state.isSigningOut, role = Role.Button, onClick = { onIntent(ProfileIntent.TapSignOut) })
                .padding(horizontal = 16.w, vertical = 6.h),
        )
        if (state.hasSignOutError) {
            Text(stringResource(Res.string.profile_sign_out_failed), style = MaterialTheme.typography.caption, color = AlifColors.Error)
        }
        Colophon(state.appVersion)
    }
}

@Composable
private fun Colophon(appVersion: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.w), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(16.r).clip(CircleShape).background(AlifColors.DeepLapis), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Res.string.profile_alif_mark),
                style = MaterialTheme.typography.arabicInline.copy(fontSize = 10.ssp, lineHeight = 12.ssp),
                color = AlifColors.Parchment,
            )
        }
        Text(stringResource(Res.string.profile_colophon, appVersion), style = MaterialTheme.typography.caption, color = AlifColors.Graphite)
    }
}

/** Bottom sheet listing a setting's options; tapping one saves it and closes the sheet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PickerSheet(picker: ProfilePicker, onIntent: (ProfileIntent) -> Unit) {
    ModalBottomSheet(
        onDismissRequest = { onIntent(ProfileIntent.DismissPicker) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = AlifColors.Parchment,
        dragHandle = { BottomSheetDefaults.DragHandle(color = AlifColors.Gold) },
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 20.w, end = 20.w, bottom = 24.h)) {
            Text(
                text = stringResource(picker.setting.pickerTitle),
                style = MaterialTheme.typography.headlineSmall,
                color = AlifColors.DeepLapis,
                modifier = Modifier.padding(bottom = 12.h).semantics { heading() },
            )
            PickerOptions(picker, onIntent)
            if (picker.hasSaveError) {
                Text(stringResource(Res.string.profile_save_failed), style = MaterialTheme.typography.caption, color = AlifColors.Error, modifier = Modifier.padding(top = 12.h))
            }
        }
    }
}

@Composable
private fun PickerOptions(picker: ProfilePicker, onIntent: (ProfileIntent) -> Unit) {
    val shape = RoundedCornerShape(22.r)
    Column(
        modifier = Modifier.fillMaxWidth().clip(shape).background(AlifColors.White).border(1.r, AlifColors.CardHairline, shape),
    ) {
        picker.choices.forEachIndexed { index, choice ->
            if (index > 0) RowDivider()
            ChoiceRow(choice, isSelected = choice == picker.selected, isEnabled = !picker.isSaving, onClick = { onIntent(ProfileIntent.SelectChoice(choice)) })
        }
    }
}

@Composable
private fun ChoiceRow(choice: ProfileChoice, isSelected: Boolean, isEnabled: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = isSelected, enabled = isEnabled, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.w, vertical = 14.h),
        horizontalArrangement = Arrangement.spacedBy(10.w),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(choice.label),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) AlifColors.DeepLapis else AlifColors.Charcoal,
            modifier = Modifier.weight(1f),
        )
        choice.arabic?.let { Text(stringResource(it), style = MaterialTheme.typography.arabicInline, color = AlifColors.DeepLapis) }
        if (isSelected) {
            Icon(painterResource(Res.drawable.ic_check), contentDescription = stringResource(Res.string.profile_selected), tint = AlifColors.GoldDark, modifier = Modifier.size(20.r))
        }
    }
}

/** Uppercase section label over a white grouped card. */
@Composable
private fun SettingsSection(title: String, trailing: String? = null, rows: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(22.r)
    Column(verticalArrangement = Arrangement.spacedBy(8.h)) {
        Row(Modifier.padding(horizontal = 4.w), verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.eyebrowSmall, color = AlifColors.Graphite, modifier = Modifier.weight(1f).semantics { heading() })
            trailing?.let { Text(it, style = MaterialTheme.typography.caption, color = AlifColors.GoldDark) }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .dropShadow(shape, AlifShadows.Soft)
                .clip(shape)
                .background(AlifColors.White)
                .border(1.r, AlifColors.CardHairline, shape),
            content = rows,
        )
    }
}

/** One tappable settings row: icon tile, title (and subtitle), value, chevron. */
@Composable
private fun SettingsRow(
    icon: DrawableResource,
    tone: TileTone,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    value: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.w, vertical = 14.h),
        horizontalArrangement = Arrangement.spacedBy(6.w),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(icon, tone)
        Spacer(Modifier.size(8.w))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium, color = AlifColors.Charcoal, maxLines = 2, overflow = TextOverflow.Ellipsis)
            subtitle?.let { Text(it, style = MaterialTheme.typography.caption, color = AlifColors.Graphite, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
        value()
        Icon(painterResource(Res.drawable.ic_chevron_right), contentDescription = null, tint = AlifColors.Mist, modifier = Modifier.size(18.r))
    }
}

@Composable
private fun IconTile(icon: DrawableResource, tone: TileTone) {
    val shape = RoundedCornerShape(12.r)
    Box(
        modifier = Modifier.size(36.r).clip(shape).background(tone.fill).border(1.r, tone.rim, shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = tone.tint, modifier = Modifier.size(19.r))
    }
}

@Composable
private fun RowValue(text: String, color: Color = AlifColors.Slate, fontWeight: FontWeight = FontWeight.Normal) {
    Text(text, style = MaterialTheme.typography.bodyMedium, fontWeight = fontWeight, color = color, maxLines = 1)
}

@Composable
private fun RowDivider() {
    HorizontalDivider(thickness = 1.h, color = AlifColors.Stone)
}

/** Colour family of a row's icon tile. */
private enum class TileTone(val fill: Color, val rim: Color, val tint: Color) {
    WARM(AlifColors.Sand, AlifColors.SandBorder, AlifColors.Umber),
    COOL(AlifColors.PaleIndigoOnParchment, AlifColors.PaleIndigo, AlifColors.Lapis),
    HONEY(AlifColors.Honey, AlifColors.HoneyBorder, AlifColors.Ochre),
}

private val Teacher.displayName: StringResource
    get() = when (this) {
        Teacher.NOOR -> Res.string.home_teacher_name
        Teacher.KHURRAM -> Res.string.teacher_khurram
    }

/** أَنْتِ / أَنْتَ; `null` when the learner prefers not to say. */
private val AddressAs.pronoun: StringResource?
    get() = when (this) {
        AddressAs.FEMALE -> Res.string.gender_female_pronoun
        AddressAs.MALE -> Res.string.gender_male_pronoun
        AddressAs.PREFER_NOT_TO_SAY -> null
    }

private val AddressAs.genderLabel: StringResource
    get() = when (this) {
        AddressAs.FEMALE -> Res.string.gender_female
        AddressAs.MALE -> Res.string.gender_male
        AddressAs.PREFER_NOT_TO_SAY -> Res.string.common_prefer_not_to_say
    }

private val ProfileSetting.pickerTitle: StringResource
    get() = when (this) {
        ProfileSetting.TEACHER -> Res.string.profile_pick_teacher
        ProfileSetting.LANGUAGE -> Res.string.profile_pick_language
        ProfileSetting.ADDRESS -> Res.string.profile_pick_address
        ProfileSetting.AGE -> Res.string.profile_pick_age
    }

private val ProfileChoice.label: StringResource
    get() = when (this) {
        is ProfileChoice.OfTeacher -> teacher.displayName
        is ProfileChoice.OfLanguage -> language.displayName
        is ProfileChoice.OfAddress -> addressAs.genderLabel
        is ProfileChoice.OfAge -> ageGroup.label
    }

/** The Arabic pronoun shown beside an address option (أَنْتِ / أَنْتَ). */
private val ProfileChoice.arabic: StringResource?
    get() = when (this) {
        is ProfileChoice.OfAddress -> addressAs.pronoun
        is ProfileChoice.OfTeacher, is ProfileChoice.OfLanguage, is ProfileChoice.OfAge -> null
    }

private val SupportLink.icon: DrawableResource
    get() = when (this) {
        SupportLink.RATE -> Res.drawable.ic_star
        SupportLink.HELP -> Res.drawable.ic_help
        SupportLink.ABOUT -> Res.drawable.ic_info
        SupportLink.PRIVACY -> Res.drawable.ic_security
        SupportLink.TERMS -> Res.drawable.ic_description
    }

private val SupportLink.tone: TileTone
    get() = when (this) {
        SupportLink.RATE -> TileTone.HONEY
        SupportLink.PRIVACY -> TileTone.COOL
        SupportLink.HELP, SupportLink.ABOUT, SupportLink.TERMS -> TileTone.WARM
    }

private val SupportLink.title: StringResource
    get() = when (this) {
        SupportLink.RATE -> Res.string.profile_rate
        SupportLink.HELP -> Res.string.profile_help
        SupportLink.ABOUT -> Res.string.profile_about
        SupportLink.PRIVACY -> Res.string.profile_privacy
        SupportLink.TERMS -> Res.string.profile_terms
    }

/** Short call to action shown before the chevron ("Review"). */
private val SupportLink.hint: StringResource?
    get() = when (this) {
        SupportLink.RATE -> Res.string.profile_rate_hint
        SupportLink.HELP, SupportLink.ABOUT, SupportLink.PRIVACY, SupportLink.TERMS -> null
    }

private fun ProfileEffect.handle(
    onOpenSignIn: () -> Unit,
    onShareInvite: () -> Unit,
) = when (this) {
    ProfileEffect.OpenSignIn -> onOpenSignIn()
    ProfileEffect.ShareInvite -> onShareInvite()
}

@Preview
@Composable
private fun ProfileScreenPreview() = AlifTheme {
    ProfileScreen(
        ProfileState(
            learnerName = "Sara Ahmed",
            learnerEmail = "sara@example.com",
            addressAs = AddressAs.FEMALE,
            ageGroup = AgeGroup.AGE_25_TO_39,
            appVersion = "1.0.0",
        ),
        onIntent = {},
    )
}
