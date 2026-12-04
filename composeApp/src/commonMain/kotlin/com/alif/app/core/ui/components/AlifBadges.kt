package com.alif.app.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import com.alif.app.core.ui.responsive.h
import com.alif.app.core.ui.responsive.r
import com.alif.app.core.ui.responsive.w
import com.alif.app.core.ui.theme.AlifColors
import com.alif.app.core.ui.theme.AlifShadows
import com.alif.app.resources.Res
import com.alif.app.resources.cd_selected
import com.alif.app.resources.cd_ustadha_noor
import com.alif.app.resources.ic_check
import com.alif.app.resources.ic_person
import com.alif.app.resources.img_noor_avatar
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val CHECK_ICON_FRACTION = 0.62f
private const val AVATAR_ICON_FRACTION = 0.5f

/** Round "selected" badge with a check (option tiles and rows). */
@Composable
fun AlifCheckBadge(
    size: Dp,
    modifier: Modifier = Modifier,
    background: Color = AlifColors.DeepLapis,
    tint: Color = AlifColors.White,
) {
    Box(modifier.size(size).clip(CircleShape).background(background), contentAlignment = Alignment.Center) {
        Icon(
            painter = painterResource(Res.drawable.ic_check),
            contentDescription = stringResource(Res.string.cd_selected),
            tint = tint,
            modifier = Modifier.size(size * CHECK_ICON_FRACTION),
        )
    }
}

/** Dark round badge with a person glyph (top bars). Decorative. */
@Composable
fun AlifPersonBadge(modifier: Modifier = Modifier) {
    Box(modifier.size(32.r).clip(CircleShape).background(AlifColors.DeepLapis), contentAlignment = Alignment.Center) {
        Icon(painterResource(Res.drawable.ic_person), contentDescription = null, tint = AlifColors.White, modifier = Modifier.size(18.r))
    }
}

/** Small rounded label ("2 chapters", "PRIMARY"). */
@Composable
fun AlifPill(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = AlifColors.Stone,
    contentColor: Color = AlifColors.Slate,
    style: TextStyle = MaterialTheme.typography.labelSmall,
) {
    Text(
        text = text,
        style = style,
        color = contentColor,
        maxLines = 1,
        modifier = modifier.clip(CircleShape).background(background).padding(horizontal = 10.w, vertical = 2.h),
    )
}

/** Ustadha Noor's round portrait; [ringed] adds the thin gold ring used on light cards. */
@Composable
fun AlifTeacherAvatar(modifier: Modifier = Modifier, ringed: Boolean = false) {
    val ring = if (ringed) Modifier.background(TeacherRing, CircleShape).padding(2.r) else Modifier
    Box(modifier.clip(CircleShape).then(ring)) {
        Image(
            painter = painterResource(Res.drawable.img_noor_avatar),
            contentDescription = stringResource(Res.string.cd_ustadha_noor),
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize().clip(CircleShape),
        )
    }
}

/**
 * The learner's round photo from their Google account. Until it loads (or offline before the first
 * load, or with no photo) it shows their [initial], or a person glyph when the name is unknown.
 * [ringed] adds the thin gold ring used on light backgrounds.
 */
@Composable
fun AlifLearnerAvatar(photoUrl: String?, initial: String?, modifier: Modifier = Modifier, ringed: Boolean = false) {
    val ring = if (ringed) Modifier.background(TeacherRing, CircleShape).padding(2.r) else Modifier
    Box(
        modifier = modifier
            .size(48.r)
            .dropShadow(CircleShape, AlifShadows.Small)
            .clip(CircleShape)
            .then(ring)
            .clip(CircleShape)
            .background(AlifColors.PaleIndigo),
        contentAlignment = Alignment.Center,
    ) {
        AvatarPlaceholder(initial)
        photoUrl?.let { AsyncImage(it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize()) }
    }
}

@Composable
private fun AvatarPlaceholder(initial: String?) {
    if (initial != null) {
        Text(initial, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = AlifColors.DeepLapis)
    } else {
        Icon(painterResource(Res.drawable.ic_person), contentDescription = null, tint = AlifColors.DeepLapis, modifier = Modifier.fillMaxSize(AVATAR_ICON_FRACTION))
    }
}

private val TeacherRing = Brush.linearGradient(listOf(AlifColors.GoldLight, AlifColors.Parchment, AlifColors.GoldPale))
