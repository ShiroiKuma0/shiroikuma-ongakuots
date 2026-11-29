package com.maxrave.simpmusic.shiroikuma

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.common.SELECTED_LANGUAGE
import com.maxrave.common.SUPPORTED_LANGUAGE
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.simpmusic.viewModel.changeLanguageNative
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.sk_flag_de
import simpmusic.composeapp.generated.resources.sk_flag_fr
import simpmusic.composeapp.generated.resources.sk_flag_globe
import simpmusic.composeapp.generated.resources.sk_flag_il
import simpmusic.composeapp.generated.resources.sk_flag_jp
import simpmusic.composeapp.generated.resources.sk_flag_ru
import simpmusic.composeapp.generated.resources.sk_flag_se
import simpmusic.composeapp.generated.resources.sk_flag_tw
import simpmusic.composeapp.generated.resources.sk_flag_ua
import simpmusic.composeapp.generated.resources.sk_flag_us
import simpmusic.composeapp.generated.resources.sk_flag_vn

/**
 * One language of the picker. [code] is the value upstream stores and applies; [shown] is the tag
 * written at the right of the row.
 */
data class SkLanguageEntry(
    val code: String,
    val name: String,
    val country: String,
    val shown: String,
    val flag: DrawableResource,
)

/**
 * The app's language — the short list, written once.
 *
 * 日本語 and English, then only the languages in which the app is mostly translated: each at four
 * fifths or more of upstream's strings, one row per language. The picker on the UI page, upstream's
 * own picker in Settings and `locale_config.xml` all follow this list. There is one stored value,
 * upstream's own; "System default" is a flag beside it.
 */
object SkLanguage {
    val pinned: List<SkLanguageEntry> =
        listOf(
            SkLanguageEntry("ja-JP", "日本語", "日本", "ja-JP", Res.drawable.sk_flag_jp),
            SkLanguageEntry("en-US", "English", "United States", "en-US", Res.drawable.sk_flag_us),
        )

    private val others: List<SkLanguageEntry> =
        listOf(
            SkLanguageEntry("de-DE", "Deutsch", "Deutschland", "de-DE", Res.drawable.sk_flag_de),
            SkLanguageEntry("fr-FR", "français", "France", "fr-FR", Res.drawable.sk_flag_fr),
            SkLanguageEntry("sv-SE", "svenska", "Sverige", "sv-SE", Res.drawable.sk_flag_se),
            SkLanguageEntry("vi-VN", "Tiếng Việt", "Việt Nam", "vi-VN", Res.drawable.sk_flag_vn),
            SkLanguageEntry("ru-RU", "русский", "Россия", "ru-RU", Res.drawable.sk_flag_ru),
            SkLanguageEntry("uk-UA", "українська", "Україна", "uk-UA", Res.drawable.sk_flag_ua),
            SkLanguageEntry("iw-IL", "עברית", "ישראל", "he-IL", Res.drawable.sk_flag_il),
            SkLanguageEntry("zh-Hant-TW", "中文 (繁體)", "台灣", "zh-TW", Res.drawable.sk_flag_tw),
        )

    private val listed: List<SkLanguageEntry> = pinned + others

    /** Set while the app follows the phone's language. */
    const val KEY_SYSTEM = "shiroikuma_language_system"

    fun entry(code: String?): SkLanguageEntry? = listed.firstOrNull { it.code == code }

    /**
     * The rows of the scrolling box. A language chosen earlier that is no longer listed stays in
     * force and gets a row of its own, with the globe.
     */
    fun boxed(current: String?): List<SkLanguageEntry> =
        if (current.isNullOrBlank() || entry(current) != null) {
            others
        } else {
            others + SkLanguageEntry(current, SUPPORTED_LANGUAGE.getLanguageFromCode(current), "", current, Res.drawable.sk_flag_globe)
        }

    /** Whether upstream's own picker may offer the language of this name. */
    fun offers(
        name: String,
        current: String?,
    ): Boolean {
        val code = SUPPORTED_LANGUAGE.getCodeFromLanguage(name)
        return entry(code) != null || code == current
    }

    suspend fun followsSystem(dataStore: DataStoreManager): Boolean = dataStore.getString(KEY_SYSTEM).first() == DataStoreManager.TRUE

    /** [code] null: follow the phone. The activity is recreated by the platform. */
    suspend fun set(
        dataStore: DataStoreManager,
        code: String?,
    ) {
        if (code == null) {
            dataStore.putString(KEY_SYSTEM, DataStoreManager.TRUE)
            changeLanguageNative("")
        } else {
            dataStore.putString(KEY_SYSTEM, DataStoreManager.FALSE)
            dataStore.putString(SELECTED_LANGUAGE, code)
            changeLanguageNative(code)
        }
    }

    /**
     * Applied again at every start: EMUI does not keep an app's own language across a sideloaded
     * update. Setting the language it already has changes nothing.
     */
    suspend fun reassert(dataStore: DataStoreManager) {
        if (followsSystem(dataStore)) return
        val code = dataStore.getString(SELECTED_LANGUAGE).first()
        if (!code.isNullOrBlank()) changeLanguageNative(code)
    }

    fun currentLabel(
        code: String?,
        system: Boolean,
    ): String =
        if (system) {
            sk("System default", "システムの既定").s
        } else {
            entry(code)?.name ?: SUPPORTED_LANGUAGE.getLanguageFromCode(code ?: "en-US")
        }
}

/**
 * The language picker: 日本語 and English as two pills that never scroll, and under them one framed
 * box that scrolls by itself, with "System default" first and the rest by their own name.
 */
@Composable
fun SkLanguageDialog(
    current: String?,
    system: Boolean,
    onPick: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val ui = LocalOngakuUi.current
    val chosen = if (system) null else current
    SkAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(SkGlyphs.Globe, null, Modifier.size(22.dp), tint = ui.r(SkRole.SECTION_WORDS))
                Spacer(Modifier.width(10.dp))
                Text(sk("App language", "アプリの言語").s, fontWeight = FontWeight.Bold, color = ui.r(SkRole.DLG_TITLE))
            }
        },
        text = {
            // Flag, name and tag keep their sides whatever the language of the phone.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkLanguage.pinned.forEach { e ->
                        LanguageRow(e, selected = !system && chosen == e.code, pill = true) { onPick(e.code) }
                    }
                    val box = RoundedCornerShape(14.dp)
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                            .clip(box)
                            .border(1.dp, ui.r(SkRole.DLG_FRAME), box)
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                    ) {
                        val rows = listOf<SkLanguageEntry?>(null) + SkLanguage.boxed(chosen)
                        rows.forEachIndexed { index, e ->
                            val selected = if (e == null) system else !system && chosen == e.code
                            val nextSelected = rows.getOrNull(index + 1).let { n -> if (n == null && index + 1 < rows.size) system else n != null && !system && chosen == n.code }
                            LanguageRow(e, selected = selected, pill = false) { onPick(e?.code) }
                            if (index < rows.lastIndex && !selected && !nextSelected) {
                                Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(1.dp).background(ui.r(SkRole.MENU_DIVIDER)))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { SkPill(sk("Cancel", "キャンセル").s, onClick = onDismiss) },
    )
}

@Composable
private fun LanguageRow(
    entry: SkLanguageEntry?,
    selected: Boolean,
    pill: Boolean,
    onClick: () -> Unit,
) {
    val ui = LocalOngakuUi.current
    val framed = pill || selected
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (!pill) Modifier.padding(horizontal = 4.dp, vertical = if (selected) 2.dp else 0.dp) else Modifier)
            .clip(CircleShape)
            .then(
                if (framed) Modifier.border(if (selected) 3.dp else 1.25.dp, ui.r(SkRole.BTN_FRAME), CircleShape) else Modifier,
            ).clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The selection mark: a ring, with a dot on the current one.
        val mark = if (selected) ui.r(SkRole.RADIO_ON) else ui.r(SkRole.RADIO_OFF)
        Box(Modifier.size(18.dp).border(2.dp, mark, CircleShape), contentAlignment = Alignment.Center) {
            if (selected) Box(Modifier.size(8.dp).background(mark, CircleShape))
        }
        Spacer(Modifier.width(10.dp))
        Image(painterResource(entry?.flag ?: Res.drawable.sk_flag_globe), null, Modifier.size(26.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                entry?.name ?: sk("System default", "システムの既定").s,
                fontSize = 15.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = ui.r(SkRole.DLG_TEXT),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (entry != null && entry.country.isNotBlank()) {
                Text(entry.country, fontSize = 11.sp, color = ui.r(SkRole.LIST_SUBTITLE), maxLines = 1)
            }
        }
        if (entry != null) {
            Spacer(Modifier.width(8.dp))
            Text(entry.shown, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = ui.r(SkRole.LIST_SUBTITLE), maxLines = 1)
        }
    }
}
