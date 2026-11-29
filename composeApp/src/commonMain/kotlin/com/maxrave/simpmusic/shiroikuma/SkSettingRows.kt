package com.maxrave.simpmusic.shiroikuma

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.simpmusic.ui.icon.AccessAlarm
import com.maxrave.simpmusic.ui.icon.CloudOff
import com.maxrave.simpmusic.ui.icon.Cookie
import com.maxrave.simpmusic.ui.icon.Delete
import com.maxrave.simpmusic.ui.icon.Download
import com.maxrave.simpmusic.ui.icon.DownloadForOffline
import com.maxrave.simpmusic.ui.icon.GraphicEq
import com.maxrave.simpmusic.ui.icon.History
import com.maxrave.simpmusic.ui.icon.Home
import com.maxrave.simpmusic.ui.icon.Info
import com.maxrave.simpmusic.ui.icon.IosShare
import com.maxrave.simpmusic.ui.icon.LibraryMusic
import com.maxrave.simpmusic.ui.icon.Lyrics
import com.maxrave.simpmusic.ui.icon.Movie
import com.maxrave.simpmusic.ui.icon.Notifications
import com.maxrave.simpmusic.ui.icon.Person
import com.maxrave.simpmusic.ui.icon.QueueMusic
import com.maxrave.simpmusic.ui.icon.Settings
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.Speed
import com.maxrave.simpmusic.ui.icon.Subtitles
import com.maxrave.simpmusic.ui.icon.Sync
import com.maxrave.simpmusic.ui.icon.TipsAndUpdates
import com.maxrave.simpmusic.ui.icon.Tune
import com.maxrave.simpmusic.ui.icon.Update
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.getString
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.allStringResources

/**
 * Upstream's settings rows carry a title and nothing that says what the row is about, so the key
 * of the title's string is found again from the title itself: every string of the app, resolved
 * once per language, mapped back to its key. The key's own words then give the row its icon and
 * the colour of what it does.
 */
object SkSettingTitles {
    private var language: String? = null
    var keys: Map<String, String> by mutableStateOf(emptyMap())
        private set

    @OptIn(ExperimentalResourceApi::class)
    suspend fun ensure() {
        val now = Locale.current.toLanguageTag()
        // Every row asks as it appears; only the first one of a language does the work.
        if (language == now) return
        language = now
        keys =
            withContext(Dispatchers.Default) {
                val out = HashMap<String, String>()
                Res.allStringResources.forEach { (key, resource) ->
                    runCatching { getString(resource) }.getOrNull()?.let { text -> out.getOrPut(text) { key } }
                }
                out
            }
    }
}

private fun String.has(vararg words: String): Boolean = words.any { contains(it, ignoreCase = true) }

/** The glyph of a settings row, told from the key of its title. */
fun skGlyphForSetting(key: String): ImageVector =
    when {
        key.has("language") -> SkGlyphs.Globe
        key.has("lyric", "romaniz") -> SimpIcons.Lyrics
        key.has("translat", "subtitle") -> SimpIcons.Subtitles
        key.has("clear", "delete", "remove") -> SimpIcons.Delete
        key.has("backup", "restore", "export", "import") -> SimpIcons.IosShare
        key.has("download") -> SimpIcons.Download
        key.has("cache", "storage") -> SimpIcons.DownloadForOffline
        key.has("cookie") -> SimpIcons.Cookie
        key.has("log_in", "login", "log_out", "account", "youtube", "spotify", "discord", "lastfm", "sign") -> SimpIcons.Person
        key.has("proxy", "sponsor", "explicit") -> SimpIcons.CloudOff
        key.has("quality", "equalizer", "audio", "volume", "normalize", "reverb", "delay", "eight_d") -> SimpIcons.GraphicEq
        key.has("speed", "crossfade", "fade") -> SimpIcons.Speed
        key.has("history", "tracking", "analytic") -> SimpIcons.History
        key.has("notification") -> SimpIcons.Notifications
        key.has("update", "version") -> SimpIcons.Update
        key.has("sync") -> SimpIcons.Sync
        key.has("sleep", "timer") -> SimpIcons.AccessAlarm
        key.has("video", "canvas", "artwork") -> SimpIcons.Movie
        key.has("radio", "endless", "queue") -> SimpIcons.QueueMusic
        key.has("ai_", "gemini", "openai", "model") -> SimpIcons.TipsAndUpdates
        key.has("theme", "color", "style", "glass", "interface", "marquee", "scroll", "icon") -> SimpIcons.Tune
        key.has("library") -> SimpIcons.LibraryMusic
        key.has("country", "content", "home") -> SimpIcons.Home
        key.has("about", "author", "credit", "third_party", "licen") -> SimpIcons.Info
        else -> SimpIcons.Settings
    }

/**
 * One row of upstream's Settings, in the family look: an icon coloured by what the row does, sized
 * by the label and standing beside its first line; a row that opens or runs something is an outlined
 * pill that hugs its label, its explanation beneath in dim gold; a switch row keeps a bold label and
 * the outlined switch; a thin dim-gold rule runs down the left of the whole row.
 */
@Composable
fun SkSettingRow(
    title: String,
    subtitle: String,
    isEnable: Boolean,
    onClick: (() -> Unit)?,
    switch: Pair<Boolean, ((Boolean) -> Unit)>?,
    otherView: @Composable (() -> Unit)?,
) {
    val ui = LocalOngakuUi.current
    LaunchedEffect(Unit) { SkSettingTitles.ensure() }
    val key = SkSettingTitles.keys[title].orEmpty()
    val role = if (key.isEmpty()) SkIconRole.VIEW else skIconRoleFor(key)
    val glyph = if (key.isEmpty()) SimpIcons.Settings else skGlyphForSetting(key)
    val fade = if (isEnable) 1f else 0.38f
    val tint = ui.r(role.role).let { it.copy(alpha = it.alpha * fade) }
    val titleInk = ui.r(SkRole.LIST_TITLE).let { it.copy(alpha = it.alpha * fade) }
    val noteInk = ui.r(SkRole.LIST_SUBTITLE).let { it.copy(alpha = it.alpha * fade) }
    val rule = ui.r(SkRole.LIST_RULE)
    val divider = ui.r(SkRole.LIST_DIVIDER)
    val labelSize = 15.sp
    val side = skIconSide(labelSize)
    val gutter = side * 1.5f
    val pill = onClick != null && switch == null
    Row(
        Modifier
            .fillMaxWidth()
            // The hairline along the top is upstream's own: the group clips the first row's away.
            .drawBehind {
                drawLine(divider, Offset(16.dp.toPx(), 0.25.dp.toPx()), Offset(size.width, 0.25.dp.toPx()), 0.5.dp.toPx())
            }.then(
                if (!pill && onClick != null && isEnable) Modifier.clickable { onClick() } else Modifier,
            ).then(
                if (switch != null && isEnable) Modifier.clickable { switch.second(!switch.first) } else Modifier,
            ).padding(start = 12.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier
                .weight(1f)
                // Drawn, not laid out: an intrinsic height would have to be asked of whatever the
                // row carries below its text, and not every layout answers that.
                .drawBehind { drawRect(rule, Offset.Zero, Size(2.dp.toPx(), size.height)) }
                .padding(start = 10.dp, top = 2.dp, bottom = 2.dp),
        ) {
            if (pill) {
                SkPill(
                    title,
                    enabled = isEnable,
                    destructive = role == SkIconRole.DELETE,
                    icon = glyph,
                    iconTint = ui.r(role.role),
                    opens = role != SkIconRole.DELETE,
                    fontSize = labelSize,
                    onClick = { onClick?.invoke() },
                )
                if (subtitle.isNotBlank()) {
                    Text(subtitle, Modifier.padding(start = 18.dp + gutter, top = 3.dp), fontSize = 13.sp, color = noteInk)
                }
            } else {
                Row(verticalAlignment = Alignment.Top) {
                    val line = with(LocalDensity.current) { (labelSize * 1.45f).toDp() }
                    Box(Modifier.size(side, if (line > side) line else side), contentAlignment = Alignment.Center) {
                        Icon(glyph, null, Modifier.size(side), tint = tint)
                    }
                    Spacer(Modifier.width(side / 2))
                    Text(title, fontSize = labelSize, fontWeight = FontWeight.Bold, color = titleInk)
                }
                if (subtitle.isNotBlank()) {
                    Text(subtitle, Modifier.padding(start = gutter, top = 1.dp), fontSize = 13.sp, color = noteInk)
                }
            }
            if (otherView != null) {
                Spacer(Modifier.height(10.dp))
                otherView()
            }
        }
        if (switch != null) {
            Spacer(Modifier.width(10.dp))
            SkSwitch(switch.first, null, enabled = isEnable)
        }
    }
}

/** The card of one settings group: its own ground, and a frame where frames are on. */
@Composable
fun skGroupGround(fallback: Color): Color {
    val ui = LocalOngakuUi.current
    return if (ui.enabled) ui.r(SkRole.GROUP_GROUND) else fallback
}

@Composable
fun Modifier.skGroupFrame(shape: Shape): Modifier {
    val ui = LocalOngakuUi.current
    return if (ui.enabled && ui.frames && ui.borderWidthDp > 0) border(ui.borderWidthDp.dp, ui.r(SkRole.GROUP_FRAME), shape) else this
}

/** Sheets and menus: the frame of the panel itself. */
@Composable
fun Modifier.skMenuFrame(shape: Shape): Modifier {
    val ui = LocalOngakuUi.current
    return if (ui.enabled && ui.frames && ui.borderWidthDp > 0) border(ui.borderWidthDp.dp, ui.r(SkRole.MENU_FRAME), shape) else this
}

/**
 * Upstream's liquid glass, as the fork sees it: off while the fork's theme is on and flat surfaces
 * are asked for — glass is a fill, and the family look frames a surface instead of filling it.
 */
@Composable
fun skGlass(stored: String): String {
    // Read from the live theme, not from the composition local: App() asks before it has entered
    // AppTheme, where the local still holds its default.
    val ui = SkLive.ui
    return if (ui.enabled && ui.flatSurfaces) com.maxrave.domain.manager.DataStoreManager.FALSE else stored
}

/**
 * Marks the action inside as one that deletes when any of [texts] — a dialog's title, its message,
 * its confirming label — is a string of the app whose key says so. Upstream's generic confirmation
 * dialog carries resolved text only, so this is how a deleting one is told apart.
 */
@Composable
fun SkDestructiveIf(
    vararg texts: String?,
    content: @Composable () -> Unit,
) {
    LaunchedEffect(Unit) { SkSettingTitles.ensure() }
    val keys = SkSettingTitles.keys
    val deletes = texts.any { t -> t != null && keys[t]?.let { skIconRoleFor(it) == SkIconRole.DELETE } == true }
    if (deletes) SkDestructive(content) else content()
}

/** The heading of a settings group. Unspecified with the fork's theme off, so upstream's style decides. */
@Composable
fun skHeading(): Color {
    val ui = LocalOngakuUi.current
    return if (ui.enabled) ui.r(SkRole.HEADING) else Color.Unspecified
}
