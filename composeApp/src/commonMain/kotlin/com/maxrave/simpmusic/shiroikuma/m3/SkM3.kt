package com.maxrave.simpmusic.shiroikuma.m3

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonElevation
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MenuItemColors
import androidx.compose.material3.RadioButtonColors
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.maxrave.simpmusic.shiroikuma.ColorSlot
import com.maxrave.simpmusic.shiroikuma.LocalOngakuUi
import com.maxrave.simpmusic.shiroikuma.LocalSkDestructive
import com.maxrave.simpmusic.shiroikuma.LocalSkMain
import com.maxrave.simpmusic.shiroikuma.SkIconRole
import com.maxrave.simpmusic.shiroikuma.SkLive
import com.maxrave.simpmusic.shiroikuma.SkPillBox
import com.maxrave.simpmusic.shiroikuma.SkRole
import com.maxrave.simpmusic.shiroikuma.SkSwitch
import com.maxrave.simpmusic.shiroikuma.r
import multiplatform.network.cmptoast.ToastDuration
import multiplatform.network.cmptoast.ToastGravity
import androidx.compose.foundation.clickable

// Drop-ins for Material's own widgets. Each carries Material's name and parameters, so an upstream
// screen takes it by ONE changed import line and its call sites stay as upstream wrote them —
// `tools/shiroikuma/apply_imports.py` makes that change again after every sync. With the fork's
// theme switched off, every one of them is Material's widget, untouched.

@Composable
private fun pill(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    main: Boolean,
    contentPadding: PaddingValues,
    interactionSource: MutableInteractionSource?,
    content: @Composable RowScope.() -> Unit,
) = SkPillBox(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    main = main || LocalSkMain.current,
    destructive = LocalSkDestructive.current,
    contentPadding = contentPadding,
    interactionSource = interactionSource,
    content = content,
)

/** A button upstream drew filled: the main action of its block. */
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.shape,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = ButtonDefaults.buttonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    if (LocalOngakuUi.current.enabled) {
        pill(onClick, modifier, enabled, true, contentPadding, interactionSource, content)
    } else {
        androidx.compose.material3.Button(onClick, modifier, enabled, shape, colors, elevation, border, contentPadding, interactionSource, content)
    }
}

@Composable
fun FilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.filledTonalShape,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    elevation: ButtonElevation? = ButtonDefaults.filledTonalButtonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    if (LocalOngakuUi.current.enabled) {
        pill(onClick, modifier, enabled, true, contentPadding, interactionSource, content)
    } else {
        androidx.compose.material3.FilledTonalButton(onClick, modifier, enabled, shape, colors, elevation, border, contentPadding, interactionSource, content)
    }
}

@Composable
fun ElevatedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.elevatedShape,
    colors: ButtonColors = ButtonDefaults.elevatedButtonColors(),
    elevation: ButtonElevation? = ButtonDefaults.elevatedButtonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    if (LocalOngakuUi.current.enabled) {
        pill(onClick, modifier, enabled, true, contentPadding, interactionSource, content)
    } else {
        androidx.compose.material3.ElevatedButton(onClick, modifier, enabled, shape, colors, elevation, border, contentPadding, interactionSource, content)
    }
}

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.outlinedShape,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = ButtonDefaults.outlinedButtonBorder(enabled),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    if (LocalOngakuUi.current.enabled) {
        pill(onClick, modifier, enabled, false, contentPadding, interactionSource, content)
    } else {
        androidx.compose.material3.OutlinedButton(onClick, modifier, enabled, shape, colors, elevation, border, contentPadding, interactionSource, content)
    }
}

/** No bare-text button remains: a text button is a regular pill, and the main one in a dialog's confirming slot. */
@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.textShape,
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    if (LocalOngakuUi.current.enabled) {
        pill(onClick, modifier, enabled, false, PaddingValues(horizontal = 16.dp, vertical = 7.dp), interactionSource, content)
    } else {
        androidx.compose.material3.TextButton(onClick, modifier, enabled, shape, colors, elevation, border, contentPadding, interactionSource, content)
    }
}

/** The floating button, as an outlined ring. */
@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = FloatingActionButtonDefaults.shape,
    containerColor: Color = FloatingActionButtonDefaults.containerColor,
    contentColor: Color = androidx.compose.material3.contentColorFor(containerColor),
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val ui = LocalOngakuUi.current
    if (ui.enabled) {
        Box(
            modifier
                .size(56.dp)
                .clip(CircleShape)
                .border(3.dp, ui.r(SkRole.FAB_FRAME), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides ui.r(SkRole.FAB_ICON), content = content)
        }
    } else {
        androidx.compose.material3.FloatingActionButton(onClick, modifier, shape, containerColor, contentColor, elevation, interactionSource, content)
    }
}

@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    thumbContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    colors: SwitchColors = SwitchDefaults.colors(),
    interactionSource: MutableInteractionSource? = null,
) {
    if (LocalOngakuUi.current.enabled) {
        SkSwitch(checked, onCheckedChange, modifier, enabled)
    } else {
        androidx.compose.material3.Switch(checked, onCheckedChange, modifier, thumbContent, enabled, colors, interactionSource)
    }
}

/** A check box stays a selection mark, in its own two roles. */
@Composable
fun Checkbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: CheckboxColors = CheckboxDefaults.colors(),
    interactionSource: MutableInteractionSource? = null,
) {
    val ui = LocalOngakuUi.current
    val c =
        if (ui.enabled) {
            CheckboxDefaults.colors(checkedColor = ui.r(SkRole.CHECK_ON), uncheckedColor = ui.r(SkRole.CHECK_OFF), checkmarkColor = ui.c(ColorSlot.BG))
        } else {
            colors
        }
    androidx.compose.material3.Checkbox(checked, onCheckedChange, modifier, enabled, c, interactionSource)
}

@Composable
fun RadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: RadioButtonColors = RadioButtonDefaults.colors(),
    interactionSource: MutableInteractionSource? = null,
) {
    val ui = LocalOngakuUi.current
    val c = if (ui.enabled) RadioButtonDefaults.colors(selectedColor = ui.r(SkRole.RADIO_ON), unselectedColor = ui.r(SkRole.RADIO_OFF)) else colors
    androidx.compose.material3.RadioButton(selected, onClick, modifier, enabled, c, interactionSource)
}

@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    colors: SliderColors = SliderDefaults.colors(),
    interactionSource: MutableInteractionSource = androidx.compose.runtime.remember { MutableInteractionSource() },
) {
    val ui = LocalOngakuUi.current
    val c =
        if (ui.enabled) {
            SliderDefaults.colors(
                thumbColor = ui.c(ColorSlot.SLIDER_THUMB),
                activeTrackColor = ui.r(SkRole.SLIDER_ACTIVE),
                inactiveTrackColor = ui.r(SkRole.SLIDER_TRACK),
                activeTickColor = ui.c(ColorSlot.BG),
                inactiveTickColor = ui.r(SkRole.SLIDER_ACTIVE),
            )
        } else {
            colors
        }
    androidx.compose.material3.Slider(value, onValueChange, modifier, enabled, valueRange, steps, onValueChangeFinished, c, interactionSource)
}

/** A dialog in its own four roles, with its confirming button told that it is the main action. */
@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    shape: Shape = AlertDialogDefaults.shape,
    containerColor: Color = AlertDialogDefaults.containerColor,
    iconContentColor: Color = AlertDialogDefaults.iconContentColor,
    titleContentColor: Color = AlertDialogDefaults.titleContentColor,
    textContentColor: Color = AlertDialogDefaults.textContentColor,
    tonalElevation: Dp = AlertDialogDefaults.TonalElevation,
    properties: DialogProperties = DialogProperties(),
) {
    val ui = LocalOngakuUi.current
    if (!ui.enabled) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest, confirmButton, modifier, dismissButton, icon, title, text, shape, containerColor,
            iconContentColor, titleContentColor, textContentColor, tonalElevation, properties,
        )
        return
    }
    val frame = RoundedCornerShape(ui.cornerRadiusDp.dp)
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = { CompositionLocalProvider(LocalSkMain provides true, content = confirmButton) },
        // The frame is laid over whatever frame the call site already asked for; both trace the same line.
        modifier = if (ui.frames) modifier.border(ui.borderWidthDp.dp.coerceAtLeast(1.dp), ui.r(SkRole.DLG_FRAME), frame) else modifier,
        dismissButton = dismissButton,
        icon = icon,
        title = title,
        text = text,
        shape = frame,
        containerColor = ui.r(SkRole.DLG_GROUND),
        iconContentColor = ui.r(SkRole.DLG_TITLE),
        titleContentColor = ui.r(SkRole.DLG_TITLE),
        textContentColor = ui.r(SkRole.DLG_TEXT),
        tonalElevation = 0.dp,
        properties = properties,
    )
}

/** A popup menu's action row: a full-width pill with its icon inside. */
@Composable
fun DropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    enabled: Boolean = true,
    colors: MenuItemColors = MenuDefaults.itemColors(),
    contentPadding: PaddingValues = MenuDefaults.DropdownMenuItemContentPadding,
    interactionSource: MutableInteractionSource? = null,
) {
    val ui = LocalOngakuUi.current
    if (!ui.enabled) {
        androidx.compose.material3.DropdownMenuItem(text, onClick, modifier, leadingIcon, trailingIcon, enabled, colors, contentPadding, interactionSource)
        return
    }
    val role = if (LocalSkDestructive.current) SkIconRole.DELETE else SkIconRole.VIEW
    // The label is a slot, so the row is the pill and the slot is laid inside it.
    Box(modifier) {
        SkMenuSlotRow(role, enabled, onClick, leadingIcon, text, trailingIcon)
    }
}

@Composable
private fun SkMenuSlotRow(
    role: SkIconRole,
    enabled: Boolean,
    onClick: () -> Unit,
    leadingIcon: @Composable (() -> Unit)?,
    text: @Composable () -> Unit,
    trailingIcon: @Composable (() -> Unit)?,
) {
    val ui = LocalOngakuUi.current
    val destructive = role == SkIconRole.DELETE
    val ink = if (destructive) ui.r(SkRole.ICON_DELETE) else ui.r(SkRole.MENU_LABEL)
    SkPillBox(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp),
        enabled = enabled,
        destructive = destructive,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    ) {
        if (leadingIcon != null) {
            CompositionLocalProvider(LocalContentColor provides ui.r(role.role)) {
                Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) { leadingIcon() }
            }
            Spacer(Modifier.width(12.dp))
        }
        Box(Modifier.weight(1f)) {
            CompositionLocalProvider(LocalContentColor provides ink, LocalTextStyle provides LocalTextStyle.current.copy(color = ink)) { text() }
        }
        if (trailingIcon != null) trailingIcon()
    }
}

/**
 * A brief message in the toast roles. The library draws the panel: it has a ground and a text
 * colour and no frame, so a toast has two roles, not three.
 */
fun showToast(
    message: String,
    gravity: ToastGravity = ToastGravity.Bottom,
    duration: ToastDuration = ToastDuration.Short,
) {
    val ui = SkLive.ui
    if (ui.enabled) {
        multiplatform.network.cmptoast.showToast(
            message = message,
            gravity = gravity,
            backgroundColor = ui.r(SkRole.TOAST_GROUND),
            textColor = ui.r(SkRole.TOAST_TEXT),
            duration = duration,
        )
    } else {
        multiplatform.network.cmptoast.showToast(message = message, gravity = gravity, duration = duration)
    }
}
