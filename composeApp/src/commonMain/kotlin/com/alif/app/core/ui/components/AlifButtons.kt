package com.alif.app.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.alif.app.core.ui.responsive.h
import com.alif.app.core.ui.responsive.r
import com.alif.app.core.ui.responsive.w
import com.alif.app.core.ui.theme.AlifAlpha
import com.alif.app.core.ui.theme.AlifBrushes
import com.alif.app.core.ui.theme.AlifColors
import com.alif.app.core.ui.theme.AlifShadows
import com.alif.app.core.ui.theme.arabicInline
import com.alif.app.resources.Res
import com.alif.app.resources.ic_arrow_forward
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** The two primary-button sizes in the designs: full CTA (56) and in-card CTA (48). */
enum class AlifButtonSize { Large, Medium }

/**
 * Primary call to action from the style guide: midnight → periwinkle gradient, white label and an
 * arrow (mirrored in right-to-left languages). [arabicGlyph] adds a letter after the label.
 * [leadingIcon] puts a gold icon before the label instead of the arrow (e.g. "Allow microphone").
 * [hasArrow] = false drops the arrow (e.g. "Next" on the welcome pages).
 */
@Composable
fun AlifPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: AlifButtonSize = AlifButtonSize.Large,
    arabicGlyph: String? = null,
    leadingIcon: DrawableResource? = null,
    hasArrow: Boolean = true,
) {
    val shape = RoundedCornerShape(size.cornerRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(size.height)
            .alpha(if (enabled) 1f else AlifAlpha.DISABLED)
            .dropShadow(shape, AlifShadows.Button)
            .clip(shape)
            .background(AlifBrushes.Primary)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.w),
        horizontalArrangement = Arrangement.spacedBy(8.w, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leadingIcon?.let { ButtonIcon(it, AlifColors.GoldLight, size) }
        Text(
            text = text,
            style = size.textStyle,
            color = AlifColors.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        arabicGlyph?.let { Text(it, style = MaterialTheme.typography.arabicInline, color = AlifColors.White) }
        if (leadingIcon == null && hasArrow) ButtonIcon(Res.drawable.ic_arrow_forward, AlifColors.White, size)
    }
}

@Composable
private fun ButtonIcon(icon: DrawableResource, tint: Color, size: AlifButtonSize) {
    Icon(painter = painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(size.iconSize))
}

/** Translucent ivory button for sign-in providers on the night background. */
@Composable
fun AlifSocialButton(
    text: String,
    icon: Painter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(16.r)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.h)
            .alpha(if (enabled) 1f else AlifAlpha.DISABLED)
            .clip(shape)
            .background(AlifColors.NightButton)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.w),
        horizontalArrangement = Arrangement.spacedBy(12.w, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painter = icon, contentDescription = null, modifier = Modifier.size(20.r))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = AlifColors.Ivory,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

/** Round 44 dp touch target holding a 22 dp icon (back buttons, header actions). */
@Composable
fun AlifIconButton(
    icon: DrawableResource,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = AlifColors.Slate,
) {
    Box(
        modifier = modifier
            .size(44.r)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = contentDescription, tint = tint, modifier = Modifier.size(22.r))
    }
}

private val AlifButtonSize.height: Dp
    @Composable get() = when (this) {
        AlifButtonSize.Large -> 56.h
        AlifButtonSize.Medium -> 48.h
    }

private val AlifButtonSize.cornerRadius: Dp
    @Composable get() = when (this) {
        AlifButtonSize.Large -> 16.r
        AlifButtonSize.Medium -> 12.r
    }

private val AlifButtonSize.iconSize: Dp
    @Composable get() = when (this) {
        AlifButtonSize.Large -> 20.r
        AlifButtonSize.Medium -> 18.r
    }

private val AlifButtonSize.textStyle: TextStyle
    @Composable get() = when (this) {
        AlifButtonSize.Large -> MaterialTheme.typography.labelLarge
        AlifButtonSize.Medium -> MaterialTheme.typography.labelMedium
    }
