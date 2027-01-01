package com.maxrave.simpmusic.shiroikuma.files

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.maxrave.simpmusic.shiroikuma.ColorSlot
import com.maxrave.simpmusic.shiroikuma.OngakuUiState
import com.maxrave.simpmusic.shiroikuma.SK_SHARE_HIDDEN
import com.maxrave.simpmusic.shiroikuma.SK_SHARE_ORDER
import com.maxrave.simpmusic.shiroikuma.SkLive
import com.maxrave.simpmusic.shiroikuma.SkRole
import com.maxrave.simpmusic.shiroikuma.SkText
import com.maxrave.simpmusic.shiroikuma.r
import org.koin.mp.KoinPlatform.getKoin
import java.io.File

/*
 * What the ported files of this package stand on. The file dialog came over from 白い熊 走査 (package
 * shiroikuma.sosa.sk) with its rules and measures as they are; the names it calls there are given
 * here in this app's own terms, so that a later version can be carried over the same way.
 */

internal object SkUi {
    /** Device-local: what the dialog remembers — order, looks, directories used last, a refused access. */
    const val APP_PREFS = "ongakuots_files"
    private const val REFUSED = "access_refused"

    private fun prefs() = getKoin().get<android.content.Context>().applicationContext.getSharedPreferences(APP_PREFS, android.content.Context.MODE_PRIVATE)

    fun color(role: SkRole): Color = SkLive.ui.r(role)

    fun color(slot: ColorSlot): Color = SkLive.ui.c(slot)

    /** The access to all files was refused once: Android's picker comes from then on, until it is given on the UI page. */
    val filesRefused: Boolean get() = prefs().getBoolean(REFUSED, false)

    /** What the share dialog keeps, by key; a part of [com.maxrave.simpmusic.shiroikuma.OngakuUi], so that it travels in the export. */
    const val SHARE_ORDER = SK_SHARE_ORDER
    const val SHARE_HIDDEN = SK_SHARE_HIDDEN
    const val SHARE_LINKS = "links"
    const val SHARE_EDITS = "edits"

    fun text(key: String): String = SkLive.ui.share[key].orEmpty()

    fun storeText(key: String, value: String) = storeTexts(mapOf(key to value))

    /** All of it in one write. */
    fun storeTexts(all: Map<String, String>) = getKoin().get<OngakuUiState>().edit { ui -> ui.copy(share = (ui.share + all).filterValues { it.isNotEmpty() }) }

    fun storeFilesRefused(refused: Boolean) = prefs().edit().putBoolean(REFUSED, refused).apply()
}

internal fun stringResource(
    text: SkText,
    vararg args: Any,
): String = if (args.isEmpty()) text.s else String.format(text.s, *args)

internal fun skPillShape(): Shape = CircleShape

internal fun Modifier.skPillFrame(
    main: Boolean,
    color: Color,
    shape: Shape = CircleShape,
): Modifier = border(if (main) 3.dp else 1.25.dp, color, shape)

/**
 * The tag list: an Org file that all of 白い熊's apps share ([SkTagList] reads it); its path is a
 * setting of the UI page and travels in its export. This app only reads it. Without it the search
 * works, but other words do not find a tag.
 */
internal object SkTagStore {
    val path: String get() = SkLive.ui.tagListPath

    private var kept: List<SkTag> = emptyList()
    private var keptOf = ""

    fun store(to: String) = getKoin().get<OngakuUiState>().edit { it.copy(tagListPath = to) }

    /** The tags of the list, read again when the file has changed; empty without one. Not for the main thread. */
    @Synchronized
    fun tags(): List<SkTag> {
        val at = path.ifEmpty { return emptyList() }
        val file = File(at)
        val state = "$at|${file.length()}|${file.lastModified()}"
        if (state != keptOf) {
            kept = runCatching { SkTagList.parse(file.readText()) }.getOrDefault(emptyList())
            keptOf = state
        }
        return kept
    }
}

/** A small dialog of the file dialog, in the house look. One that [warns] lends its red to frame and title. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SkDialog(
    onDismiss: () -> Unit,
    title: String? = null,
    icon: ImageVector? = null,
    iconTint: Color? = null,
    wide: Boolean = false,
    warns: Boolean = false,
    /** The size of the page, for a long list that is leafed through; the buttons stay at the foot. */
    page: Boolean = false,
    /** False where [content] scrolls by itself, a lazy list on a [page]. */
    scrolls: Boolean = true,
    pinned: (@Composable ColumnScope.() -> Unit)? = null,
    buttons: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = !wide && !page)) {
        val shape = RoundedCornerShape(20.dp)
        val head = if (warns) SkUi.color(ColorSlot.WARN) else SkUi.color(SkRole.DLG_TITLE)
        Column(
            (if (page) Modifier.fillMaxSize().padding(6.dp) else if (wide) Modifier.padding(horizontal = 16.dp).widthIn(max = 560.dp) else Modifier)
                .fillMaxWidth()
                .clip(shape)
                .background(SkUi.color(SkRole.DLG_GROUND))
                .border(1.25.dp, if (warns) head else SkUi.color(SkRole.DLG_FRAME), shape)
                .padding(if (page) 14.dp else 20.dp),
        ) {
            if (title != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (icon != null) {
                        Icon(icon, null, tint = iconTint ?: head, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(title, color = head, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
            }
            CompositionLocalProvider(LocalTextStyle provides LocalTextStyle.current.merge(TextStyle(color = SkUi.color(SkRole.DLG_TEXT), fontSize = 15.sp))) {
                // what is pinned stays in sight above the part that scrolls
                pinned?.invoke(this@Column)
                Column(Modifier.weight(1f, fill = page).then(if (scrolls) Modifier.verticalScroll(rememberScrollState()) else Modifier), content = content)
            }
            Spacer(Modifier.height(16.dp))
            // Pills wrap under each other when a translation makes them too wide for one line.
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), verticalArrangement = Arrangement.spacedBy(8.dp)) { buttons() }
        }
    }
}

@Composable
internal fun SkTextField(
    value: String,
    onChange: (String) -> Unit,
    singleLine: Boolean = false,
    hint: String = "",
) {
    val shape = RoundedCornerShape(10.dp)
    Box(Modifier.fillMaxWidth().border(1.25.dp, SkUi.color(ColorSlot.BORDER), shape).padding(horizontal = 12.dp, vertical = 10.dp)) {
        if (value.isEmpty() && hint.isNotEmpty()) Text(hint, color = SkUi.color(SkRole.LIST_SUBTITLE), fontSize = 16.sp)
        BasicTextField(
            value,
            onChange,
            Modifier.fillMaxWidth(),
            singleLine = singleLine,
            textStyle = TextStyle(color = SkUi.color(SkRole.DLG_TEXT), fontSize = 16.sp),
            cursorBrush = SolidColor(SkUi.color(ColorSlot.ACCENT)),
        )
    }
}
