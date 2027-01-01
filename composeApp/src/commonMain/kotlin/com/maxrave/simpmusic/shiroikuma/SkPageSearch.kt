package com.maxrave.simpmusic.shiroikuma

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// The search of the UI page: a field above the chip index finds any item of the page, in both
// languages at once, and a tap on a hit goes to the item itself, which flashes.
//
// The index is written, not gathered: a folded section composes no rows to gather from. Colours come
// from their tables; a row written by hand on the page is listed in [handRows]. A row added to the
// page is added there in the same change — `SkPageSearchTest` compares the two.

/** A row the search finds: its label, and what else leads to it — its explanation, its options. */
class SkSearchRow(
    val label: SkText,
    val words: List<SkText>,
)

private fun row(
    label: SkText,
    vararg words: SkText,
) = SkSearchRow(label, words.toList())

private fun languageNames(): Array<SkText> =
    (SkLanguage.pinned + SkLanguage.boxed(null)).map { sk("${it.name} ${it.country}", it.name) }.toTypedArray() + sk("System default", "システムの既定")

/** The rows of a section that are written by hand on the page, in its order. */
private fun handRows(
    section: SkSection,
    fonts: List<SkText>,
): List<SkSearchRow> =
    when (section) {
        SkSection.LANGUAGE ->
            listOf(
                row(sk("Language", "言語"), sk("The language of this app only. The phone's own language is not changed.", "このアプリだけの言語です。端末の言語は変わりません。"), *languageNames()),
            )
        SkSection.FOUNDATION ->
            listOf(
                row(sk("白い熊 音楽乙 UI", "白い熊 音楽乙 UI"), sk("Off, the app falls back to its stock Material look — every edit on this page is kept.", "オフにすると標準のマテリアル表示に戻ります。このページの設定はすべて残ります。")),
            )
        SkSection.FILTERS ->
            listOf(
                row(sk("Frame of a filter that is on", "有効な絞り込みの枠")),
                row(sk("Frame of a filter that is off", "無効な絞り込みの枠")),
                row(sk("Glow of a chosen filter", "選んだ絞り込みの光彩"), sk("0 % — no glow", "0 % — 光彩なし")),
                row(sk("Share bar height", "割合バーの高さ")),
                row(sk("Segments not chosen", "選ばれていない区分の濃さ")),
                row(sk("Badge size", "バッジの大きさ")),
            )
        SkSection.FILES ->
            listOf(
                row(sk("Access to all files", "すべてのファイルへのアクセス"), sk("Allowed. Files and directories are chosen in the app’s own dialog.", "許可されています。ファイルとディレクトリは、アプリ自身のダイアログで選びます。"), sk("Not allowed. Files and directories are chosen in Android’s picker.", "許可されていません。ファイルとディレクトリは、Android の選択画面で選びます。")),
                row(sk("Tag list file", "タグ一覧のファイル"), sk("None", "なし"), sk("An Org file with one tag per list item, for instance “- 哲学 :: philosophy”. The words after “::” also find the tag. 白い熊’s other apps read the same file.", "1 項目に 1 つのタグを書いた Org ファイルです（例:「- 哲学 :: philosophy」）。「::」の後の語でもそのタグが見つかります。白い熊のほかのアプリも同じファイルを読みます。")),
                row(sk("Use no tag list", "タグ一覧を使わない")),
            )
        SkSection.SHARE ->
            listOf(
                row(sk("Reset the arrangement", "並び順と非表示をリセット"), sk("The apps stand in alphabetical order again, and hidden ones come back. Direct targets stay.", "アプリが名前順に戻り、非表示のアプリも再び表示されます。追加した送信先は残ります。")),
            )
        SkSection.TOASTS ->
            listOf(
                row(sk("Show a sample", "見本を表示"), sk("Raises one brief message in the colours below.", "下の色で短い通知を一つ表示します。")),
            )
        SkSection.TYPOGRAPHY ->
            listOf(
                row(sk("Font", "書体"), *fonts.toTypedArray()),
                row(sk("Text size", "文字の大きさ")),
                row(sk("Weight", "太さ"), *(100..900 step 100).map { weightText(it) }.toTypedArray()),
            )
        SkSection.BEHAVIOUR ->
            listOf(
                row(sk("Flat player backdrop", "プレイヤーの背景を単色に"), sk("Off: the player ramps out of the cover's dominant colour, as upstream does.", "オフ: 本家と同じく、ジャケットの主な色から背景を作ります。")),
                row(sk("Flat page backgrounds", "ページの背景を単色に"), sk("Off: album, artist and playlist pages take their colour from the artwork.", "オフ: アルバム・アーティスト・プレイリストのページがアートワークの色になります。")),
                row(sk("Flat surfaces instead of liquid glass", "リキッドグラスの代わりに平らな面"), sk("Off: sheets, chips and round buttons are upstream's blurred glass, where its own setting asks for it.", "オフ: 本家の設定が有効な場合、シート・チップ・丸ボタンがぼかしガラスになります。")),
                row(sk("Players in the theme's colours", "プレイヤーをテーマの色で"), sk("Off: the M3 Expressive and SoundCloud players colour themselves from each cover.", "オフ: M3 Expressive と SoundCloud のプレイヤーが曲ごとのジャケットの色になります。")),
                row(sk("Traced transport button", "再生ボタンを輪郭で"), sk("Off: upstream's filled play/pause disc instead of a ring around a bare glyph.", "オフ: 輪郭の代わりに、本家の塗りつぶした再生/一時停止ボタンになります。")),
                row(sk("Traced action buttons", "操作ボタンを輪郭で"), sk("Off: the album and artist Play pill and round actions are filled solid.", "オフ: アルバムやアーティストの再生ボタンと丸い操作が塗りつぶしになります。")),
                row(sk("House mini player", "専用のミニプレイヤー"), sk("Off: the pill follows the artwork palette and picks its text by luminance.", "オフ: アートワークの色に従い、文字色は明るさで決まります。")),
                row(sk("Reload Home by itself", "ホームを自動で再読み込み"), sk("When Home could not load, it tries again after 2, 5, 10 and then every 30 seconds while the app is in front, and afresh each time you return to it. Off: it waits for Retry or pull to refresh, as upstream does.", "ホームを読み込めなかった時、アプリが前面にある間は 2 秒・5 秒・10 秒後、その後は 30 秒ごとに読み込み直し、アプリに戻るたびに最初からやり直します。オフ: 本家と同じく、「再試行」か引っ張って更新するまで待ちます。")),
                row(sk("Band side rules", "帯の左右の線"), sk("The left and right lines down the content strip and the player sheet.", "内容の帯とプレイヤーの左右に引く線です。")),
                row(sk("Frames", "枠"), sk("Borders around cards, sheets and dialogs. Border thickness sizes them.", "カード・シート・ダイアログを囲む線です。太さは「線の太さ」で決まります。")),
            )
        SkSection.SHAPE ->
            listOf(
                row(sk("Corner roundness", "角の丸み"), SQUARE_CORNERS),
                row(sk("Border thickness", "線の太さ"), NO_BORDERS),
            )
        SkSection.ICONS ->
            listOf(
                row(sk("Icon size", "アイコンの大きさ")),
                row(sk("Row spacing", "行の間隔")),
            )
        SkSection.EXIM ->
            listOf(
                row(sk("Export / Import…", "書き出し / 読み込み…"), sk("Back up everything settable in this app as one ZIP, or restore it.", "このアプリの設定をまとめて一つのZIPに保存、または復元します。"), sk("No backup directory set yet — tap to choose one.", "保存先がまだ設定されていません。タップして選んでください。")),
                row(sk("Backup directory", "保存先"), sk("Not set", "未設定")),
                row(sk("Last backup", "最後のバックアップ"), sk("No directory set, so nothing can be exported yet.", "保存先が未設定のため、まだ書き出せません。"), sk("None in this directory yet.", "この保存先にはまだありません。")),
                row(sk("Automation export", "自動書き出し"), sk("Let sister apps trigger this app's export, and let 白い熊 応用管理 back its data up and put it back.", "姉妹アプリからの書き出しと、白い熊 応用管理によるデータの保存・復元を許可します。")),
                row(sk("Use authorization token?", "認証トークンを使う"), sk("Off, any sister app may drive the automation. On, a caller must also present the token below. Either way the data door checks the caller's package and signing certificate.", "オフ: どの姉妹アプリも自動化を使えます。オン: 呼び出し側は下のトークンも示す必要があります。どちらの場合も、呼び出し元のパッケージと署名証明書を確認します。")),
                row(sk("Token", "トークン"), sk("tap to copy", "タップでコピー"), sk("Turn automation on to use the token", "トークンを使うには自動書き出しをオンにしてください"), sk("Regenerate", "作り直す")),
            )
        SkSection.MAINTENANCE ->
            listOf(
                row(sk("Reset section order", "節の順序を元に戻す"), sk("Puts the sections of this page back in their original order, “App language” first.", "このページの節を元の順序に戻します。「アプリの言語」が先頭です。")),
                row(sk("Reset filter order", "絞り込みの順序を元に戻す"), sk("Every screen's filters and groups back in their original order, and the pins back to each screen's own. Open panels and their size are kept.", "すべての画面の絞り込みとまとまりを元の順序に戻し、固定も各画面の初期状態に戻します。開いている欄とその大きさは残ります。")),
                row(sk("Reset all colours", "すべての色を元に戻す"), sk("Every colour of every section back to black and yellow. Fonts, sizes and switches are kept.", "すべての節の色を黒と黄色に戻します。書体・大きさ・スイッチは残ります。")),
                row(sk("Reset everything on this page", "このページをすべて元に戻す"), sk("Colours, font, sizes, shapes, switches and the order of the sections.", "色・書体・大きさ・形・スイッチ・節の順序をすべて元に戻します。")),
            )

        else -> emptyList()
    }

/** Every row of [section]: those written by hand, the foundation colours, the item colours. */
fun skSearchRows(
    section: SkSection,
    fonts: List<SkText> = emptyList(),
): List<SkSearchRow> =
    handRows(section, fonts) +
        ColorSlot.entries.filter { it.section == section }.map { row(it.title, it.note) } +
        SkRole.of(section).map { row(it.label, it.about) }

/**
 * A hit: the section, the row in it (null: the section's heading), the text the words were found in
 * where the hit does not show it, and its rank — 0 a heading, 1 a row by its label, 2 the rest.
 */
class SkSearchHit(
    val section: SkSection,
    val label: SkText?,
    val note: String?,
    val rank: Int,
)

/** Every heading and row of the page with its words in both languages. */
class SkPageIndex(
    fonts: List<SkText> = emptyList(),
) {
    private class Words(
        val raw: String,
    ) {
        val folded = skFold(raw)
    }

    private class Entry(
        val section: SkSection,
        val label: SkText?,
        val own: List<Words>,
        val more: List<Words>,
    )

    private fun words(of: SkText) = listOf(of.en, of.ja).distinct().map { Words(it) }

    private val entries: List<Entry> =
        SkSection.entries.flatMap { section ->
            listOf(Entry(section, null, words(section.title), emptyList())) +
                skSearchRows(section, fonts).map { Entry(section, it.label, words(it.label), it.words.flatMap(::words)) }
        }

    /** The hits for [query], every word of which must occur in the entry; [order] is the page's. */
    fun search(
        query: String,
        order: List<SkSection>,
    ): List<SkSearchHit> {
        val sought = skFold(query).split(' ', '\u3000', '\t').filter { it.isNotEmpty() }
        if (sought.isEmpty()) return emptyList()
        return entries
            .mapNotNull { entry ->
                val all = entry.own + entry.more
                if (!sought.all { word -> all.any { word in it.folded } }) return@mapNotNull null
                val byLabel = sought.all { word -> entry.own.any { word in it.folded } }
                val seen = skFold((entry.label ?: entry.section.title).s)
                val note =
                    if (sought.all { it in seen }) {
                        null
                    } else {
                        all.firstOrNull { text -> text.folded != seen && sought.any { it !in seen && it in text.folded } }?.raw
                    }
                SkSearchHit(entry.section, entry.label, note, if (entry.label == null) 0 else if (byLabel) 1 else 2)
            }.sortedWith(compareBy({ it.rank }, { order.indexOf(it.section) }))
    }
}

/** Where the page is going: the item a hit was tapped for, and where that item says it stands. */
class SkJump {
    class Target(
        val section: SkSection,
        val text: String,
    )

    var target by mutableStateOf<Target?>(null)
        private set

    /** The item's top in the window, once it is drawn. */
    var top by mutableStateOf<Float?>(null)

    /** The scrolling is over: the item may flash. */
    var arrived by mutableStateOf(false)

    fun go(
        section: SkSection,
        text: String,
    ) {
        top = null
        arrived = false
        target = Target(section, text)
    }

    fun done(of: Target) {
        if (target === of) target = null
    }
}

/** What a section's heading answers to in [SkJump.Target.text]. */
const val SK_FOUND_HEADING = "\u0000"

val LocalSkJump = staticCompositionLocalOf<SkJump?> { null }
val LocalSkSection = compositionLocalOf<SkSection?> { null }

/**
 * Marks an item the search can go to, by the [text] it shows. While it is the one gone to, it says
 * where it stands, and then flashes long: its ground pulses in the accent colour for three seconds.
 */
@Composable
fun Modifier.skFound(text: String): Modifier {
    val jump = LocalSkJump.current ?: return this
    val target = jump.target ?: return this
    if (target.text != text || target.section != LocalSkSection.current) return this
    val pulse = remember(target) { Animatable(0f) }
    LaunchedEffect(target, jump.arrived) {
        if (!jump.arrived) return@LaunchedEffect
        repeat(5) {
            pulse.animateTo(1f, tween(280))
            pulse.animateTo(0f, tween(360))
        }
        jump.done(target)
    }
    val ink = LocalOngakuUi.current.c(ColorSlot.ACCENT)
    return onGloballyPositioned { jump.top = it.positionInRoot().y }.drawBehind { drawRect(ink, alpha = 0.45f * pulse.value) }
}

/** One hit: a pill as wide as the page reading “Section › Item”, and the words found elsewhere under it. */
@Composable
fun SkSearchHitRow(
    hit: SkSearchHit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val ui = LocalOngakuUi.current
    val size = 15.sp
    val side = skIconSide(size)
    Column(modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        SkPillBox(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
            Icon(hit.section.icon(), null, Modifier.size(side), tint = ui.sectionColor(hit.section.kind))
            Spacer(Modifier.width(side / 2))
            Text(
                listOfNotNull(hit.section.title, hit.label).joinToString(" › ") { it.s },
                Modifier.weight(1f),
                fontSize = size,
                color = ui.r(SkRole.BTN_TEXT),
            )
            Spacer(Modifier.width(6.dp))
            Icon(SkGlyphs.Chevron, null, Modifier.size(side * 0.8f), tint = ui.r(SkRole.BTN_TEXT))
        }
        if (hit.note != null) {
            Text(hit.note, Modifier.padding(start = 18.dp + side * 1.5f, top = 3.dp), fontSize = 13.sp, color = ui.r(SkRole.LIST_SUBTITLE))
        }
    }
}
