package app.aemu.ui

/*
 * SwiftDroid VM — HyperOS / miuix component port.
 *
 * These composables reproduce the look & feel of Xiaomi HyperOS as defined by the
 * compose-miuix-ui/miuix library (Apache-2.0), implemented here with Jetpack Compose
 * so no Kotlin/Compose toolchain upgrade is required (the real miuix library needs
 * Kotlin 2.5 + Compose 1.13, while this app is Kotlin 2.2.21 / BOM 2025.11).
 *
 * Faithful details from miuix source:
 *  - Switch (basic/Switch.kt): capsule track (primary when on, secondary grey when off),
 *    white round thumb, spring animation on position (damping 0.6) and track color.
 *  - SwitchPreference (preference/SwitchPreference.kt): row = start icon + title + summary
 *    + trailing switch; whole row is clickable; rounded surfaceContainer card with subtle
 *    divider lines between rows.
 *  - Card (basic/Card.kt): containerColor = surfaceContainer, big rounded corners.
 *  - Colors (theme/Colors.kt): alpha-layered text (0xCC / 0x99 / 0x66) on light.
 */

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** miuix Switch.kt: ThumbPositionSpring damping 0.6; TrackColorSpring 0.99/438.6. */
private val ThumbSpring = spring<Float>(dampingRatio = 0.6f, stiffness = 420f)
private val TrackSpring = spring<Color>(dampingRatio = 0.99f, stiffness = 438.6f)

/**
 * HyperOS capsule switch — a rounded primary/grey track with a spring-animated white thumb.
 * miuix: checked track = primary (#3482FF), unchecked = secondary (#E6E6E6).
 */
@Composable
fun HyperSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = MaterialTheme.colorScheme
    val track by animateColorAsState(
        targetValue = if (checked) c.primary else c.secondary,
        animationSpec = TrackSpring,
        label = "hyper-track",
    )
    val thumb by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = ThumbSpring,
        label = "hyper-thumb",
    )
    val scale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.92f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 987f),
        label = "hyper-thumb-scale",
    )
    Box(
        modifier = modifier
            .size(width = 52.dp, height = 32.dp)
            .clip(CircleShape)
            .background(track)
            .clickable(enabled = enabled, role = Role.Switch) { onCheckedChange(!checked) }
            .semantics { role = Role.Switch },
        contentAlignment = Alignment.CenterStart,
    ) {
        // 52 track - 26 thumb = 26dp travel, with 3dp inset each side → 20dp slide.
        Box(
            Modifier
                .padding(start = 3.dp)
                .offset(x = (20.dp * thumb))
                .size(26.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(if (checked) c.onPrimary else Color.White),
        )
    }
}

/** A colored, softly-tinted rounded square icon badge — HyperOS settings rows use colored icon tiles. */
@Composable
private fun HyperIconTile(icon: app.aemu.ui.hypericon.VariableSymbol, tint: Color) {
    Box(
        Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(tint.copy(alpha = if (MaterialTheme.colorScheme.onSurface.isLightLike()) 0.22f else 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        app.aemu.ui.hypericon.Symbol(
            symbol = icon,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = tint,
        )
    }
}

/** Rough light/dark probe — uses onSurface luminance so the tile tint adapts. */
private fun Color.isLightLike(): Boolean =
    (red * 0.299f + green * 0.587f + blue * 0.114f) > 0.5f

/**
 * HyperOS grouped card: white/surfaceContainer with large rounded corners and subtle rows.
 * miuix Card.kt containerColor = surfaceContainer.
 */
@Composable
fun HyperCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer),
        content = content,
    )
}

/** Thin divider between rows, inset from the start like HyperOS/miuix settings. */
@Composable
fun HyperDivider(startInset: androidx.compose.ui.unit.Dp = 68.dp) {
    Spacer(Modifier.height(1.dp))
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = startInset)
            .height(0.5.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
    )
    Spacer(Modifier.height(1.dp))
}

/**
 * HyperOS / miuix SwitchPreference: start icon tile + title + optional summary + trailing switch.
 * The whole row is clickable, matching miuix SwitchPreference's onRowClick.
 */
@Composable
fun HyperSwitchRow(
    icon: app.aemu.ui.hypericon.VariableSymbol,
    iconTint: Color,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, role = Role.Switch) { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HyperIconTile(icon, iconTint)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (summary != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        HyperSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

/** HyperOS info/arrow row: icon tile + title + summary, no switch. */
@Composable
fun HyperInfoRow(
    icon: app.aemu.ui.hypericon.VariableSymbol,
    iconTint: Color,
    title: String,
    summary: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HyperIconTile(icon, iconTint)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(2.dp))
            Text(
                summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** HyperOS segment label (the small blue/grey caption above a group). */
@Composable
fun HyperGroupLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
    )
}

/** HyperOS pill segmented control (HPercent-style), used for the style/theme pickers. */
@Composable
fun <T> HyperSegmented(
    items: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(c.surfaceContainerHighest)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items.forEach { (value, label) ->
            val active = value == selected
            val bg by animateColorAsState(
                targetValue = if (active) c.primary else Color.Transparent,
                animationSpec = spring(dampingRatio = 0.8f, stiffness = 400f),
                label = "seg",
            )
            Box(
                Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(bg)
                    .clickable(role = Role.Tab) { onSelect(value) }
                    .semantics { role = Role.Tab },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (active) c.onPrimary else c.onSurfaceVariant,
                )
            }
        }
    }
}
