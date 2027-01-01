package com.maxrave.simpmusic.shiroikuma

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---- glyphs the icon set has none for, drawn on a 24 grid ---------------------------------------

object SkGlyphs {
    private fun outline(
        name: String,
        block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit,
        dot: (androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit)? = null,
    ): ImageVector =
        ImageVector
            .Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .apply {
                path(
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                    pathBuilder = block,
                )
                if (dot != null) path(fill = SolidColor(Color.Black), pathBuilder = dot)
            }.build()

    val Globe: ImageVector by lazy {
        outline("SkGlobe", {
            moveTo(3f, 12f)
            arcTo(9f, 9f, 0f, true, true, 21f, 12f)
            arcTo(9f, 9f, 0f, true, true, 3f, 12f)
            moveTo(3f, 12f)
            lineTo(21f, 12f)
            moveTo(12f, 3f)
            arcTo(4.5f, 9f, 0f, true, true, 12f, 21f)
            arcTo(4.5f, 9f, 0f, true, true, 12f, 3f)
        })
    }

    val Toggle: ImageVector by lazy {
        outline(
            "SkToggle",
            {
                moveTo(7f, 7f)
                lineTo(17f, 7f)
                arcTo(5f, 5f, 0f, false, true, 17f, 17f)
                lineTo(7f, 17f)
                arcTo(5f, 5f, 0f, false, true, 7f, 7f)
                close()
            },
            {
                moveTo(14f, 12f)
                arcTo(2.5f, 2.5f, 0f, true, true, 19f, 12f)
                arcTo(2.5f, 2.5f, 0f, true, true, 14f, 12f)
                close()
            },
        )
    }

    val Pill: ImageVector by lazy {
        outline("SkPill", {
            moveTo(7f, 8f)
            lineTo(17f, 8f)
            arcTo(4f, 4f, 0f, false, true, 17f, 16f)
            lineTo(7f, 16f)
            arcTo(4f, 4f, 0f, false, true, 7f, 8f)
            close()
            moveTo(9f, 12f)
            lineTo(15f, 12f)
        })
    }

    val Frame: ImageVector by lazy {
        outline("SkFrame", {
            moveTo(7f, 4f)
            lineTo(17f, 4f)
            arcTo(3f, 3f, 0f, false, true, 20f, 7f)
            lineTo(20f, 17f)
            arcTo(3f, 3f, 0f, false, true, 17f, 20f)
            lineTo(7f, 20f)
            arcTo(3f, 3f, 0f, false, true, 4f, 17f)
            lineTo(4f, 7f)
            arcTo(3f, 3f, 0f, false, true, 7f, 4f)
            close()
        })
    }

    val Directory: ImageVector by lazy {
        outline("SkDirectory", {
            moveTo(3f, 7f)
            arcTo(2f, 2f, 0f, false, true, 5f, 5f)
            lineTo(9.5f, 5f)
            lineTo(12f, 7.5f)
            lineTo(19f, 7.5f)
            arcTo(2f, 2f, 0f, false, true, 21f, 9.5f)
            lineTo(21f, 17f)
            arcTo(2f, 2f, 0f, false, true, 19f, 19f)
            lineTo(5f, 19f)
            arcTo(2f, 2f, 0f, false, true, 3f, 17f)
            close()
        })
    }

    /** The › of a row that opens something, and the ⌄ of an open section. */
    val Chevron: ImageVector by lazy {
        outline("SkChevron", {
            moveTo(9f, 6f)
            lineTo(15f, 12f)
            lineTo(9f, 18f)
        })
    }

    val ChevronDown: ImageVector by lazy {
        outline("SkChevronDown", {
            moveTo(6f, 9f)
            lineTo(12f, 15f)
            lineTo(18f, 9f)
        })
    }

    val Reset: ImageVector by lazy {
        outline("SkReset", {
            moveTo(5f, 12f)
            arcTo(7f, 7f, 0f, true, false, 8f, 6.5f)
            moveTo(5f, 4f)
            lineTo(5f, 8f)
            lineTo(9f, 8f)
        })
    }
}

// ---- upstream's literals, as roles ------------------------------------------------------------

// `tools/shiroikuma/apply_imports.py` rewrites Compose's own named colours in upstream's screens to
// these. Plain getters over snapshot state, so they are legal where a composable call is not, and
// with the fork's theme off each one is exactly the literal it stands in for.

val SkWhite: Color get() = SkLive.ui.let { if (it.enabled) it.r(SkRole.ON_MEDIA) else Color.White }
val SkBlack: Color get() = SkLive.ui.let { if (it.enabled) it.r(SkRole.SCRIM) else Color.Black }
val SkGray: Color get() = SkLive.ui.let { if (it.enabled) it.r(SkRole.ON_MEDIA_DIM) else Color.Gray }
val SkLightGray: Color get() = SkLive.ui.let { if (it.enabled) it.r(SkRole.ON_MEDIA_DIM) else Color.LightGray }
val SkDarkGray: Color get() = SkLive.ui.let { if (it.enabled) it.r(SkRole.ON_MEDIA_OFF) else Color.DarkGray }
val SkRed: Color get() = SkLive.ui.let { if (it.enabled) it.r(SkRole.ICON_DELETE) else Color.Red }
val SkGreen: Color get() = SkLive.ui.let { if (it.enabled) it.r(SkRole.ICON_CONNECT) else Color.Green }

// ---- what a button is, told to it from outside --------------------------------------------------

/** True inside the confirming slot of a dialog: the button there is the block's main action. */
val LocalSkMain = compositionLocalOf { false }

/** True round an action that deletes: its pill lends the delete red to frame and label. */
val LocalSkDestructive = compositionLocalOf { false }

/** Marks the action inside as one that deletes. */
@Composable
fun SkDestructive(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSkDestructive provides true, content = content)
}

// ---- the pill ----------------------------------------------------------------------------------

private val PillMain = 3.dp
private val PillRegular = 1.25.dp

/**
 * The pill every button of the app is drawn as: fully round, an outline, the ground showing
 * through — never filled. The main action of a block is 3 dp and bold, every other 1.25 dp.
 */
@Composable
fun SkPillBox(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    main: Boolean = false,
    destructive: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val ui = LocalOngakuUi.current
    val base =
        when {
            destructive -> ui.r(SkRole.BTN_DELETE)
            main -> ui.r(SkRole.BTN_MAIN_FRAME)
            else -> ui.r(SkRole.BTN_FRAME)
        }
    val ink =
        when {
            destructive -> ui.r(SkRole.BTN_DELETE)
            main -> ui.r(SkRole.BTN_MAIN_TEXT)
            else -> ui.r(SkRole.BTN_TEXT)
        }
    val fade = if (enabled) 1f else 0.38f
    val frame = base.copy(alpha = base.alpha * fade)
    val text = ink.copy(alpha = ink.alpha * fade)
    val source = interactionSource ?: remember { MutableInteractionSource() }
    Row(
        modifier =
            modifier
                .clip(CircleShape)
                .background(ui.r(SkRole.BTN_GROUND))
                .border(if (main) PillMain else PillRegular, frame, CircleShape)
                .clickable(
                    interactionSource = source,
                    indication = ripple(color = base.copy(alpha = 0.3f)),
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ).defaultMinSize(minHeight = 34.dp)
                .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides text,
            LocalTextStyle provides
                LocalTextStyle.current.merge(
                    TextStyle(color = text, fontWeight = if (main) FontWeight.Bold else FontWeight.Normal),
                ),
        ) { content() }
    }
}

/** A pill that hugs its label, with its icon inside at the left and a › when it opens something. */
@Composable
fun SkPill(
    label: String,
    enabled: Boolean = true,
    main: Boolean = false,
    destructive: Boolean = false,
    icon: ImageVector? = null,
    iconTint: Color? = null,
    opens: Boolean = false,
    fontSize: TextUnit = 14.sp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    SkPillBox(onClick = onClick, modifier = modifier, enabled = enabled, main = main, destructive = destructive) {
        val ink = LocalContentColor.current
        if (icon != null) {
            val side = skIconSide(fontSize)
            Icon(icon, null, Modifier.size(side), tint = if (destructive) ink else (iconTint ?: ink).let { if (enabled) it else it.copy(alpha = 0.38f) })
            Spacer(Modifier.width(side / 2))
        }
        Text(label, fontSize = fontSize, fontWeight = if (main) FontWeight.Bold else FontWeight.Normal, color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (opens) {
            Spacer(Modifier.width(6.dp))
            Icon(SkGlyphs.Chevron, null, Modifier.size(skIconSide(fontSize) * 0.8f), tint = ink)
        }
    }
}

/** An icon beside a label is as tall as the label's line and never under 18 dp. */
@Composable
fun skIconSide(
    fontSize: TextUnit,
    floor: Dp = 18.dp,
): Dp {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val byLabel = with(density) { (fontSize * 1.25f).toDp() }
    return if (byLabel < floor) floor else byLabel
}

// ---- the switch --------------------------------------------------------------------------------

/**
 * The outlined switch: a 2 dp round outline with the ground showing through and a solid dot, right
 * and accent when on, left and the opaque dim yellow when off. Never filled.
 */
@Composable
fun SkSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false,
) {
    val ui = LocalOngakuUi.current
    val w = if (compact) 44.dp else 52.dp
    val h = if (compact) 24.dp else 28.dp
    val dot = h * 0.46f
    val gap = (h - dot) / 2
    val x by animateDpAsState(if (checked) w - dot - gap else gap, tween(180), label = "skSwitch")
    val tone = (if (checked) ui.r(SkRole.SWITCH_ON) else ui.r(SkRole.SWITCH_OFF)).let { if (enabled) it else it.copy(alpha = it.alpha * 0.38f) }
    Box(
        modifier
            .size(w, h)
            .clip(CircleShape)
            .border(2.dp, tone, CircleShape)
            .then(
                if (onCheckedChange != null && enabled) {
                    Modifier.clickable(role = Role.Switch) { onCheckedChange(!checked) }
                } else {
                    Modifier
                },
            ),
    ) {
        Box(
            Modifier
                .offset(x = x, y = gap)
                .size(dot)
                .background(tone, CircleShape),
        )
    }
}

// ---- menu and sheet rows -----------------------------------------------------------------------

/**
 * An action row of a menu or a sheet: an outlined pill across the whole width, its icon inside at
 * the left in the colour of what the row does, a › when it opens something. A row that deletes
 * lends its red to frame and label.
 */
@Composable
fun SkMenuRow(
    label: String,
    role: SkIconRole,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconSlot: (@Composable () -> Unit)? = null,
    opens: Boolean = false,
    enabled: Boolean = true,
    style: TextStyle? = null,
) {
    val ui = LocalOngakuUi.current
    val destructive = role == SkIconRole.DELETE
    val fade = if (enabled) 1f else 0.38f
    val frame = (if (destructive) ui.r(SkRole.ICON_DELETE) else ui.r(SkRole.MENU_ROW_FRAME)).let { it.copy(alpha = it.alpha * fade) }
    val ink = (if (destructive) ui.r(SkRole.ICON_DELETE) else ui.r(SkRole.MENU_LABEL)).let { it.copy(alpha = it.alpha * fade) }
    val tint = ui.r(role.role).let { it.copy(alpha = it.alpha * fade) }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 3.dp)
                .clip(CircleShape)
                .border(PillRegular, frame, CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = frame.copy(alpha = 0.3f)),
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ).defaultMinSize(minHeight = 40.dp)
                .padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides tint) {
            when {
                iconSlot != null -> Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) { iconSlot() }
                icon != null -> Icon(icon, null, Modifier.size(22.dp), tint = tint)
                else -> Spacer(Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            label,
            modifier = Modifier.weight(1f),
            style = (style ?: LocalTextStyle.current).merge(TextStyle(color = ink, fontWeight = FontWeight.Normal)),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (opens) {
            Spacer(Modifier.width(8.dp))
            Icon(SkGlyphs.Chevron, null, Modifier.size(16.dp), tint = ink)
        }
    }
}

/** A toggle row of a menu or a sheet: plain, 36 dp, lined up with the pills, the outlined switch at the right. */
@Composable
fun SkMenuToggleRow(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    role: SkIconRole = SkIconRole.VIEW,
    icon: ImageVector? = null,
    iconSlot: (@Composable () -> Unit)? = null,
    style: TextStyle? = null,
) {
    val ui = LocalOngakuUi.current
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(role = Role.Switch) { onChange(!checked) }
                .height(36.dp)
                .padding(start = 22.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides ui.r(role.role)) {
            when {
                iconSlot != null -> Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) { iconSlot() }
                icon != null -> Icon(icon, null, Modifier.size(22.dp), tint = ui.r(role.role))
                else -> Spacer(Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            label,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            style = (style ?: LocalTextStyle.current).merge(TextStyle(color = ui.r(SkRole.MENU_LABEL))),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        SkSwitch(checked, null, compact = true)
    }
}

/** The clear 1 dp line between groups of a menu, its ends meeting the pill edges. */
@Composable
fun SkMenuDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .height(1.dp)
            .background(LocalOngakuUi.current.r(SkRole.MENU_DIVIDER)),
    )
}
