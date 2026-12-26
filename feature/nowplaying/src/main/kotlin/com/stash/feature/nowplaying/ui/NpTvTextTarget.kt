package com.stash.feature.nowplaying.ui

import android.content.pm.PackageManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
internal fun rememberNpTv(): Boolean {
    val context = LocalContext.current
    return remember(context) { context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK) }
}

/** A legible remote focus ring, with no default light focus overlay on light text. */
@Composable
internal fun Modifier.npTextTarget(
    enabled: Boolean = true,
    onClickLabel: String? = null,
    role: Role? = null,
    padContent: Boolean = true,
    onClick: () -> Unit,
): Modifier {
    if (!rememberNpTv()) return clickable(enabled = enabled, onClickLabel = onClickLabel, role = role, onClick = onClick)
    var focused by remember { mutableStateOf(false) }
    val emphasis by animateFloatAsState(
        if (focused && enabled) 1f else 0f,
        animationSpec = if (rememberNpReducedMotion()) snap() else tween(150),
        label = "TV text focus",
    )
    val lightInk = npInk().luminance() > 0.5f
    val stroke = if (lightInk) Color.White else Color.Black
    val fill = if (lightInk) Color.Black else Color.White
    val shape = RoundedCornerShape(10.dp)
    val target = onFocusChanged { focused = it.isFocused }
        .clip(shape)
        .background(fill.copy(alpha = 0.55f * emphasis), shape)
        .border(2.dp, stroke.copy(alpha = emphasis), shape)
        .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            enabled = enabled,
            onClickLabel = onClickLabel,
            role = role,
            onClick = onClick,
        )
    return if (padContent) target.padding(horizontal = 6.dp, vertical = 3.dp) else target
}
