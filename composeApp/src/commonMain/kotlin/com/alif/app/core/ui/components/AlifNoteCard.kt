package com.alif.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import com.alif.app.core.ui.responsive.r
import com.alif.app.core.ui.responsive.w
import com.alif.app.core.ui.theme.AlifColors
import com.alif.app.core.ui.theme.noteText
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** How the icon of a note card is drawn: in a small white badge, or bare in gold. */
enum class AlifNoteIconStyle { Badge, Plain }

/** Quiet tinted card with an icon and a short explanation (step notes, teacher tips). */
@Composable
fun AlifNoteCard(
    text: AnnotatedString,
    icon: DrawableResource,
    modifier: Modifier = Modifier,
    iconStyle: AlifNoteIconStyle = AlifNoteIconStyle.Badge,
    background: Color = AlifColors.StoneHighSoft,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.r))
            .background(background)
            .padding(14.r),
        horizontalArrangement = Arrangement.spacedBy(12.w),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NoteIcon(icon, iconStyle)
        Text(text, style = MaterialTheme.typography.noteText, color = AlifColors.Slate, modifier = Modifier.weight(1f))
    }
}

@Composable
fun AlifNoteCard(
    text: String,
    icon: DrawableResource,
    modifier: Modifier = Modifier,
    iconStyle: AlifNoteIconStyle = AlifNoteIconStyle.Badge,
    background: Color = AlifColors.StoneHighSoft,
) = AlifNoteCard(AnnotatedString(text), icon, modifier, iconStyle, background)

/** Small reassurance line under a button: tiny icon + label. */
@Composable
fun AlifFootnote(text: String, icon: DrawableResource, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.w, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = AlifColors.Graphite, modifier = Modifier.size(13.r))
        Text(text, style = MaterialTheme.typography.labelSmall, color = AlifColors.Graphite)
    }
}

@Composable
private fun NoteIcon(icon: DrawableResource, style: AlifNoteIconStyle) = when (style) {
    AlifNoteIconStyle.Badge -> Box(
        modifier = Modifier.size(32.r).clip(RoundedCornerShape(8.r)).background(AlifColors.White),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = AlifColors.Periwinkle, modifier = Modifier.size(18.r))
    }
    AlifNoteIconStyle.Plain ->
        Icon(painterResource(icon), contentDescription = null, tint = AlifColors.GoldLight, modifier = Modifier.size(18.r))
}
