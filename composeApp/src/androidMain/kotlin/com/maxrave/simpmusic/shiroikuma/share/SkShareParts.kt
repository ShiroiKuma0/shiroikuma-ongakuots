package com.maxrave.simpmusic.shiroikuma.share

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.simpmusic.shiroikuma.ColorSlot
import com.maxrave.simpmusic.shiroikuma.SkIconRole
import com.maxrave.simpmusic.shiroikuma.SkMenuRow
import com.maxrave.simpmusic.shiroikuma.SkPill
import com.maxrave.simpmusic.shiroikuma.SkPillBox
import com.maxrave.simpmusic.shiroikuma.SkRole
import com.maxrave.simpmusic.shiroikuma.files.SkDialog
import com.maxrave.simpmusic.shiroikuma.files.SkTextField
import com.maxrave.simpmusic.shiroikuma.files.SkUi
import com.maxrave.simpmusic.shiroikuma.files.stringResource
import com.maxrave.simpmusic.shiroikuma.m3.Slider
import com.maxrave.simpmusic.shiroikuma.sk
import java.util.Locale

// The parts the share dialog and its editor stand on, in this app's own widgets.

internal fun skHex(argb: Int): String = String.format(Locale.ROOT, "#%06X", argb and 0xFFFFFF)

/** A row of the dialog's menus: the app's own menu pill. */
@Composable
internal fun SkMenuItem(
    label: String,
    icon: ImageVector,
    tint: SkIconRole = SkIconRole.VIEW,
    opens: Boolean = false,
    destructive: Boolean = false,
    onClick: () -> Unit,
) = SkMenuRow(label, if (destructive) SkIconRole.DELETE else tint, onClick, icon = icon, opens = opens)

/** "App icon…" and "Picture…": a regular pill, and the [chosen] one thick, with the [picture] in the place of its icon. */
@Composable
internal fun SkPicturePill(
    label: String,
    modifier: Modifier,
    chosen: Boolean,
    icon: ImageVector,
    tint: Color,
    picture: ImageBitmap?,
    onClick: () -> Unit,
) = SkPillBox(onClick = onClick, modifier = modifier, main = chosen) {
    if (picture != null) Image(picture, null, Modifier.size(20.dp)) else Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
    Spacer(Modifier.width(8.dp))
    Text(label, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    Text("›", fontSize = 15.sp, modifier = Modifier.padding(start = 6.dp))
}

/** 族: only the sister apps. */
@Composable
internal fun FilterFamily(
    on: Boolean,
    onClick: () -> Unit,
) {
    val says = sk("Only 白い熊’s apps", "白い熊のアプリのみ").s
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .border(if (on) 3.dp else 1.25.dp, SkUi.color(if (on) SkRole.BTN_MAIN_FRAME else SkRole.BTN_FRAME), CircleShape)
            .toggleable(on, role = Role.Switch) { onClick() }
            .semantics { contentDescription = says },
        contentAlignment = Alignment.Center,
    ) { Text("族", color = SkUi.color(SkRole.BTN_TEXT), fontSize = 18.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal) }
}

/** The search field over a list: what was found and how many there are, and ✕ once something is written. */
@Composable
internal fun SkSearchPill(
    text: String,
    hint: String,
    modifier: Modifier = Modifier,
    found: Int,
    total: Int,
    onText: (String) -> Unit,
) = BasicTextField(
    text,
    onText,
    modifier.semantics { contentDescription = hint },
    singleLine = true,
    textStyle = TextStyle(color = SkUi.color(SkRole.DLG_TEXT), fontSize = 16.sp),
    cursorBrush = SolidColor(SkUi.color(ColorSlot.ACCENT)),
    decorationBox = { field ->
        Row(Modifier.fillMaxWidth().heightIn(min = 40.dp).border(1.25.dp, SkUi.color(ColorSlot.BORDER), CircleShape).padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Search, null, tint = SkUi.color(SkRole.FILE_TOOL), modifier = Modifier.size(20.dp))
            Box(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                if (text.isEmpty()) Text(hint, color = SkUi.color(SkRole.LIST_SUBTITLE), fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                field()
            }
            Text(found.toString(), color = SkUi.color(SkRole.FILTER_COUNT), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(" / $total", color = SkUi.color(SkRole.LIST_SUBTITLE), fontSize = 14.sp, modifier = Modifier.padding(end = if (text.isEmpty()) 12.dp else 0.dp))
            if (text.isNotEmpty()) {
                val says = sk("Empty the field", "入力を消去").s
                Box(Modifier.size(40.dp).clip(CircleShape).clickable(role = Role.Button) { onText("") }.semantics { contentDescription = says }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Close, null, tint = SkUi.color(SkRole.FILE_TOOL), modifier = Modifier.size(20.dp))
                }
            }
        }
    },
)

/**
 * Asks for a colour, beginning with [start]: the [preview] at the top, which follows every movement
 * and stays in sight; the [swatches]; three sliders; the colour as a number. All follow each other,
 * and Cancel changes nothing.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SkSharePalette(
    title: String,
    start: Int,
    swatches: List<Int>,
    preview: @Composable (Int) -> Unit,
    onCancel: () -> Unit,
    onPicked: (Int) -> Unit,
) {
    var argb by remember { mutableIntStateOf(start or 0xFF000000.toInt()) }
    SkDialog(
        onDismiss = onCancel,
        title = title,
        icon = Icons.Rounded.Palette,
        wide = true,
        pinned = {
            preview(argb)
            Spacer(Modifier.height(12.dp))
        },
        buttons = {
            SkPill(stringResource(T.sk_cancel), onClick = onCancel)
            SkPill(stringResource(T.sk_ok), main = true) { onPicked(argb) }
        },
    ) {
        // by width, never in a fixed number of columns
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            swatches.forEach { c ->
                val shape = RoundedCornerShape(6.dp)
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(shape)
                        .then(if (c == argb) Modifier.border(3.dp, SkUi.color(ColorSlot.ACCENT), shape).padding(5.dp) else Modifier)
                        .background(Color(c))
                        .border(1.25.dp, SkUi.color(SkRole.SHARE_TILE), shape)
                        .clickable(role = Role.Button) { argb = c }
                        .semantics { contentDescription = skHex(c) },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Channel(stringResource(T.sk_ui_color_red), (argb shr 16) and 0xFF) { argb = (argb and 0xFF00FFFF.toInt()) or (it shl 16) }
        Channel(stringResource(T.sk_ui_color_green), (argb shr 8) and 0xFF) { argb = (argb and 0xFFFF00FF.toInt()) or (it shl 8) }
        Channel(stringResource(T.sk_ui_color_blue), argb and 0xFF) { argb = (argb and 0xFFFFFF00.toInt()) or it }
        Spacer(Modifier.height(8.dp))
        HexField(argb) { argb = it }
    }
}

/** A colour written as #RRGGBB; null while it is not one. */
private fun readHex(text: String): Int? =
    text.trim().removePrefix("#").takeIf { it.length == 6 && it.all { c -> c in '0'..'9' || c.lowercaseChar() in 'a'..'f' } }?.let { it.toInt(16) or 0xFF000000.toInt() }

/** What is being typed stays as it is, and counts as soon as it is a colour; any other change is written into it. */
@Composable
private fun HexField(
    argb: Int,
    onChange: (Int) -> Unit,
) {
    var text by remember { mutableStateOf(skHex(argb)) }
    LaunchedEffect(argb) { if (readHex(text) != argb) text = skHex(argb) }
    SkTextField(text, { typed ->
        text = typed.trim().take(7)
        readHex(text)?.takeIf { it != argb }?.let(onChange)
    }, singleLine = true, hint = "#RRGGBB")
}

@Composable
private fun Channel(
    name: String,
    value: Int,
    onChange: (Int) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(name, color = SkUi.color(SkRole.DLG_TEXT), fontSize = 13.sp, modifier = Modifier.width(64.dp), maxLines = 1)
        Slider(value = value.toFloat(), onValueChange = { onChange(Math.round(it).coerceIn(0, 255)) }, valueRange = 0f..255f, modifier = Modifier.weight(1f).height(34.dp))
        Text("$value", color = SkUi.color(SkRole.DLG_TEXT), fontSize = 13.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.width(36.dp).padding(start = 6.dp))
    }
}
