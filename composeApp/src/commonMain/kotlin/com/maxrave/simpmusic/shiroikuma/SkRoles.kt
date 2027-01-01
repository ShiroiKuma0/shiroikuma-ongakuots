package com.maxrave.simpmusic.shiroikuma

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.intl.Locale
import com.maxrave.simpmusic.ui.icon.CheckCircle
import com.maxrave.simpmusic.ui.icon.CommentOutline
import com.maxrave.simpmusic.ui.icon.Edit
import com.maxrave.simpmusic.ui.icon.FormatListBulleted
import com.maxrave.simpmusic.ui.icon.Info
import com.maxrave.simpmusic.ui.icon.IosShare
import com.maxrave.simpmusic.ui.icon.LeftPanelOpen
import com.maxrave.simpmusic.ui.icon.Lyrics
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.Notifications
import com.maxrave.simpmusic.ui.icon.PlayCircle
import com.maxrave.simpmusic.ui.icon.RestartAlt
import com.maxrave.simpmusic.ui.icon.Sensors
import com.maxrave.simpmusic.ui.icon.Settings
import com.maxrave.simpmusic.ui.icon.Share
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.Sort
import com.maxrave.simpmusic.ui.icon.Star
import com.maxrave.simpmusic.ui.icon.Subtitles
import com.maxrave.simpmusic.ui.icon.Tune

// ---- two languages, written side by side -------------------------------------------------------

/**
 * A string of the fork, in English and in Japanese.
 *
 * The fork's own text lives in Kotlin, not in upstream's 29 `strings.xml` files: a pair cannot be
 * written without its Japanese, so the key-set comparison the family asks for holds by
 * construction, and an upstream sync never conflicts with it.
 */
data class SkText(
    val en: String,
    val ja: String,
) {
    /** In the language the app is shown in. Reads the process locale, so it follows the app language. */
    val s: String get() = if (Locale.current.language == "ja") ja else en
}

fun sk(
    en: String,
    ja: String,
): SkText = SkText(en, ja)

// ---- the live theme, for code that is not a composable -----------------------------------------

/**
 * The theme as plain snapshot state. Composables read [LocalOngakuUi]; this is for what cannot —
 * a `drawBehind` block, a `remember` initialiser, a module-level getter. [OngakuUiState] writes it
 * on every change.
 */
object SkLive {
    var ui: OngakuUi by mutableStateOf(OngakuUi())
}

// ---- the two primaries and the colours that carry meaning — written once -----------------------

private val P_BLACK = SkRgba(0, 0, 0)
private val P_YELLOW = SkRgba(255, 255, 0)
private val P_SWITCH_OFF = SkRgba(0x8C, 0x8C, 0x00)
private val P_DIM_GOLD = SkRgba(0xC8, 0xC8, 0x00)
private val P_DIVIDER = SkRgba(0xB3, 0xB3, 0x00)
private val P_GREEN = SkRgba(0x00, 0xA5, 0x50)
private val P_BLUE = SkRgba(0x00, 0x66, 0xFF)
private val P_SKY = SkRgba(0x00, 0xB0, 0xFF)
private val P_ORANGE = SkRgba(0xFF, 0x80, 0x00)
private val P_ROSE = SkRgba(0xFF, 0x3D, 0x7F)
private val P_RED = SkRgba(0xFF, 0x00, 0x00)
private val P_WHITE = SkRgba(0xFF, 0xFF, 0xFF)
private val P_GREY = SkRgba(0x9E, 0x9E, 0x9E)

/** This colour laid over [ground], [pct] per cent of it. */
private fun SkRgba.over(
    ground: SkRgba,
    pct: Int,
): SkRgba = SkRgba((r * pct + ground.r * (100 - pct)) / 100, (g * pct + ground.g * (100 - pct)) / 100, (b * pct + ground.b * (100 - pct)) / 100)

/** What kind of thing a section of the UI page is — which is what its icon's colour says. */
enum class SkKind { BASE, CONTROLS, WORDS, FRAME, REACH, WARNING, FLASH }

/**
 * The top-level sections of the UI page, in their default order: "App language" first, no two
 * neighbours of one [kind], rose once. Heading and chip both read icon and kind from here.
 */
enum class SkSection(
    val id: String,
    val title: SkText,
    val kind: SkKind,
    val icon: () -> ImageVector,
) {
    LANGUAGE("language", sk("App language", "アプリの言語"), SkKind.WORDS, { SkGlyphs.Globe }),
    FOUNDATION("foundation", sk("Foundation", "基本"), SkKind.BASE, { SimpIcons.Tune }),
    BUTTONS("buttons", sk("Buttons", "ボタン"), SkKind.CONTROLS, { SkGlyphs.Pill }),
    TEXT("text", sk("Text", "文字"), SkKind.WORDS, { SimpIcons.Subtitles }),
    DIALOGS("dialogs", sk("Dialogs", "ダイアログ"), SkKind.REACH, { SimpIcons.CommentOutline }),
    SWITCHES("switches", sk("Switches", "スイッチ"), SkKind.CONTROLS, { SkGlyphs.Toggle }),
    MENUS("menus", sk("Menus and sheets", "メニューとシート"), SkKind.REACH, { SimpIcons.MoreVert }),
    LISTS("lists", sk("Lists and settings rows", "一覧と設定の行"), SkKind.FRAME, { SimpIcons.FormatListBulleted }),
    MARKS("marks", sk("Check boxes, radio buttons, sliders", "チェック・ラジオ・スライダー"), SkKind.CONTROLS, { SimpIcons.CheckCircle }),
    BARS("bars", sk("Bars", "バー"), SkKind.FRAME, { SimpIcons.LeftPanelOpen }),
    FILTERS("filters", sk("Filters", "絞り込み"), SkKind.CONTROLS, { SimpIcons.Sort }),
    FILES("files", sk("File dialog", "ファイルダイアログ"), SkKind.REACH, { SkGlyphs.Directory }),
    SHARE("share", sk("Share dialog", "共有ダイアログ"), SkKind.CONTROLS, { SimpIcons.Share }),
    PLAYER("player", sk("Player", "プレイヤー"), SkKind.BASE, { SimpIcons.PlayCircle }),
    LYRICS("lyrics", sk("Lyrics", "歌詞"), SkKind.WORDS, { SimpIcons.Lyrics }),
    TOASTS("toasts", sk("Toasts", "トースト"), SkKind.FLASH, { SimpIcons.Notifications }),
    TYPOGRAPHY("typography", sk("Typography", "書体"), SkKind.WORDS, { SimpIcons.Edit }),
    BEHAVIOUR("behaviour", sk("Fork behaviour", "フォークの動作"), SkKind.BASE, { SimpIcons.Settings }),
    SHAPE("shape", sk("Shape and lines", "形と線"), SkKind.FRAME, { SkGlyphs.Frame }),
    ICONS("icons", sk("Icons and density", "アイコンと間隔"), SkKind.BASE, { SimpIcons.Star }),
    AUTO("auto", sk("Android Auto", "Android Auto"), SkKind.REACH, { SimpIcons.Sensors }),
    PAGE("page", sk("This page", "このページ"), SkKind.BASE, { SimpIcons.Info }),
    EXIM("exim", sk("Export / Import", "書き出し / 読み込み"), SkKind.REACH, { SimpIcons.IosShare }),
    MAINTENANCE("maintenance", sk("Maintenance", "保守"), SkKind.WARNING, { SimpIcons.RestartAlt }),
    ;

    companion object {
        val defaultOrder: List<String> = entries.map { it.id }

        fun byId(id: String): SkSection? = entries.firstOrNull { it.id == id }

        /**
         * The stored order made whole: unknown ids dropped, sections the stored order does not name
         * put where the default order has them — "App language" therefore first, also in an order
         * stored before it existed. An order that names a section keeps it where it was dragged.
         */
        fun ordered(stored: List<String>): List<SkSection> {
            val known = stored.mapNotNull { byId(it) }.distinct().toMutableList()
            entries.forEachIndexed { index, section ->
                if (section !in known) known.add(index.coerceAtMost(known.size), section)
            }
            return known
        }
    }
}

/**
 * Every item of the app that has a colour of its own.
 *
 * A role's default is a foundation slot ([ColorSlot]), another role, or one of the literals above —
 * so a fresh install is the two primaries, and a role follows what it derives from until it is set.
 * Overrides live in [OngakuUi.roles] and travel in the export with the rest of the theme.
 */
enum class SkRole(
    val id: String,
    val section: SkSection,
    val label: SkText,
    val about: SkText,
    val default: (OngakuUi) -> SkRgba,
) {
    // ---- buttons ---------------------------------------------------------------------------------
    BTN_MAIN_FRAME("btn_main_frame", SkSection.BUTTONS, sk("Main button frame", "主ボタンの枠"), sk("The thick frame of a block's one main action", "主な操作の太い枠"), { it.color(ColorSlot.ACCENT) }),
    BTN_MAIN_TEXT("btn_main_text", SkSection.BUTTONS, sk("Main button label", "主ボタンの文字"), sk("Label and icon inside the main pill", "主ボタンの文字とアイコン"), { it.color(ColorSlot.TEXT) }),
    BTN_FRAME("btn_frame", SkSection.BUTTONS, sk("Button frame", "ボタンの枠"), sk("The thin frame of every other action", "その他の操作の細い枠"), { it.color(ColorSlot.ACCENT) }),
    BTN_TEXT("btn_text", SkSection.BUTTONS, sk("Button label", "ボタンの文字"), sk("Label and icon inside a regular pill", "通常ボタンの文字とアイコン"), { it.color(ColorSlot.TEXT) }),
    BTN_GROUND("btn_ground", SkSection.BUTTONS, sk("Button ground", "ボタンの地"), sk("What shows through inside a pill", "ボタンの内側の色"), { it.color(ColorSlot.BG) }),
    BTN_DELETE("btn_delete", SkSection.BUTTONS, sk("Deleting button", "削除ボタン"), sk("Frame and label of an action that deletes", "削除する操作の枠と文字"), { P_RED }),
    FAB_FRAME("fab_frame", SkSection.BUTTONS, sk("Floating button ring", "浮きボタンの輪"), sk("The ring of the round floating button", "丸い浮きボタンの輪"), { it.color(ColorSlot.ACCENT) }),
    FAB_ICON("fab_icon", SkSection.BUTTONS, sk("Floating button icon", "浮きボタンのアイコン"), sk("The glyph inside the floating button", "浮きボタンの中のアイコン"), { it.color(ColorSlot.TEXT) }),

    // ---- text ------------------------------------------------------------------------------------
    HEADING("heading", SkSection.TEXT, sk("Headings", "見出し"), sk("Section titles of lists and settings", "一覧と設定の見出し"), { it.color(ColorSlot.TEXT) }),
    ON_MEDIA("on_media", SkSection.TEXT, sk("Text on pictures", "画像の上の文字"), sk("Labels and glyphs drawn over artwork and video", "アートワークや動画の上の文字とアイコン"), { it.color(ColorSlot.TEXT) }),
    ON_MEDIA_DIM("on_media_dim", SkSection.TEXT, sk("Dim text on pictures", "画像の上の薄い文字"), sk("Secondary lines over artwork", "アートワークの上の補助的な文字"), { it.color(ColorSlot.TEXT_DIM) }),
    ON_MEDIA_OFF("on_media_off", SkSection.TEXT, sk("Unavailable on pictures", "画像の上の無効な項目"), sk("Controls over artwork that cannot be used", "アートワークの上で使えない操作"), { it.color(ColorSlot.TEXT_DISABLED) }),
    SCRIM("scrim", SkSection.TEXT, sk("Scrim", "暗幕"), sk("The veil over artwork and behind sheets, and letterbox bars", "アートワークの上やシートの後ろの幕、動画の帯"), { P_BLACK }),

    // ---- dialogs ---------------------------------------------------------------------------------
    DLG_GROUND("dlg_ground", SkSection.DIALOGS, sk("Dialog ground", "ダイアログの地"), sk("Behind a dialog's content", "ダイアログの背景"), { it.color(ColorSlot.MENU_BG) }),
    DLG_FRAME("dlg_frame", SkSection.DIALOGS, sk("Dialog frame", "ダイアログの枠"), sk("The line round a dialog", "ダイアログを囲む線"), { it.color(ColorSlot.BORDER) }),
    DLG_TITLE("dlg_title", SkSection.DIALOGS, sk("Dialog title", "ダイアログの題"), sk("The heading of a dialog", "ダイアログの見出し"), { it.color(ColorSlot.TEXT) }),
    DLG_TEXT("dlg_text", SkSection.DIALOGS, sk("Dialog text", "ダイアログの本文"), sk("The message of a dialog", "ダイアログの本文"), { it.color(ColorSlot.TEXT) }),

    // ---- switches --------------------------------------------------------------------------------
    SWITCH_ON("switch_on", SkSection.SWITCHES, sk("Switch, on", "スイッチ(オン)"), sk("Outline and dot of a switch that is on", "オンのスイッチの輪郭と丸"), { it.color(ColorSlot.ACCENT) }),
    SWITCH_OFF("switch_off", SkSection.SWITCHES, sk("Switch, off", "スイッチ(オフ)"), sk("Outline and dot of a switch that is off", "オフのスイッチの輪郭と丸"), { P_SWITCH_OFF }),

    // ---- menus and sheets ------------------------------------------------------------------------
    MENU_FRAME("menu_frame", SkSection.MENUS, sk("Menu and sheet frame", "メニューとシートの枠"), sk("The line round a popup menu or a sheet", "メニューやシートを囲む線"), { it.color(ColorSlot.BORDER) }),
    MENU_ROW_FRAME("menu_row_frame", SkSection.MENUS, sk("Menu row frame", "メニュー行の枠"), sk("The pill round each action row", "各操作の行を囲む枠"), { it.color(ColorSlot.ACCENT) }),
    MENU_LABEL("menu_label", SkSection.MENUS, sk("Menu row label", "メニュー行の文字"), sk("The label inside an action row", "操作の行の文字"), { it.color(ColorSlot.TEXT) }),
    MENU_DIVIDER("menu_divider", SkSection.MENUS, sk("Menu divider", "メニューの区切り線"), sk("The line between groups of rows", "行のまとまりを分ける線"), { P_DIVIDER }),
    ICON_VIEW("icon_view", SkSection.MENUS, sk("Icon: view, open, settings", "アイコン: 表示・設定"), sk("Rows that show a page or open settings", "ページを開く行や設定の行"), { it.color(ColorSlot.ACCENT) }),
    ICON_CONNECT("icon_connect", SkSection.MENUS, sk("Icon: play, connect, sync", "アイコン: 再生・接続・同期"), sk("Rows that start playback, connect or synchronise", "再生・接続・同期を行う行"), { P_GREEN }),
    ICON_MESSAGE("icon_message", SkSection.MENUS, sk("Icon: write, add, edit", "アイコン: 書く・追加・編集"), sk("Rows that write, add to a list or edit", "書く・一覧に追加・編集する行"), { P_BLUE }),
    ICON_CONTACT("icon_contact", SkSection.MENUS, sk("Icon: artist, account", "アイコン: アーティスト・アカウント"), sk("Rows about a person, an artist or an account", "人・アーティスト・アカウントに関する行"), { P_SKY }),
    ICON_SHARE("icon_share", SkSection.MENUS, sk("Icon: share, download, export", "アイコン: 共有・ダウンロード・書き出し"), sk("Rows that copy, share, download or export", "コピー・共有・ダウンロード・書き出しの行"), { P_ORANGE }),
    ICON_BLOCK("icon_block", SkSection.MENUS, sk("Icon: block, mute, leave", "アイコン: ブロック・消音・退出"), sk("Rows that block, mute, hide or log out", "ブロック・消音・非表示・ログアウトの行"), { P_ROSE }),
    ICON_DELETE("icon_delete", SkSection.MENUS, sk("Icon: delete", "アイコン: 削除"), sk("Rows that delete or remove — frame and label too", "削除する行(枠と文字も)"), { P_RED }),

    // ---- lists and settings rows -----------------------------------------------------------------
    LIST_TITLE("list_title", SkSection.LISTS, sk("Row title", "行の題"), sk("The first line of a list or settings row", "一覧や設定の行の1行目"), { it.color(ColorSlot.TEXT) }),
    LIST_SUBTITLE("list_subtitle", SkSection.LISTS, sk("Row explanation", "行の説明"), sk("The explanation under a settings row", "設定の行の下の説明"), { P_DIM_GOLD }),
    LIST_RULE("list_rule", SkSection.LISTS, sk("Left rule", "左の線"), sk("The thin bar down the left of an explained row", "説明付きの行の左の細い線"), { P_DIM_GOLD }),
    LIST_DIVIDER("list_divider", SkSection.LISTS, sk("Row divider", "行の区切り線"), sk("The hairline between rows of a group", "同じまとまりの行を分ける細い線"), { it.color(ColorSlot.DIVIDER) }),
    LIST_PILL_FRAME("list_pill_frame", SkSection.LISTS, sk("Settings pill frame", "設定の枠付きボタン"), sk("The pill of a settings row that opens something", "何かを開く設定の行の枠"), { it.color(ColorSlot.ACCENT) }),
    GROUP_GROUND("group_ground", SkSection.LISTS, sk("Settings card ground", "設定カードの地"), sk("Behind the rows of one settings group", "設定のまとまりの背景"), { it.color(ColorSlot.SURFACE) }),
    GROUP_FRAME("group_frame", SkSection.LISTS, sk("Settings card frame", "設定カードの枠"), sk("The line round one settings group", "設定のまとまりを囲む線"), { it.color(ColorSlot.BORDER) }),

    // ---- marks -----------------------------------------------------------------------------------
    CHECK_ON("check_on", SkSection.MARKS, sk("Check box, ticked", "チェック(入)"), sk("A ticked check box", "入っているチェック"), { it.color(ColorSlot.ACCENT) }),
    CHECK_OFF("check_off", SkSection.MARKS, sk("Check box, empty", "チェック(無)"), sk("An empty check box", "入っていないチェック"), { P_SWITCH_OFF }),
    RADIO_ON("radio_on", SkSection.MARKS, sk("Radio button, chosen", "ラジオ(選択)"), sk("The chosen entry of a list", "選ばれている項目"), { it.color(ColorSlot.ACCENT) }),
    RADIO_OFF("radio_off", SkSection.MARKS, sk("Radio button, other", "ラジオ(非選択)"), sk("The entries not chosen", "選ばれていない項目"), { P_SWITCH_OFF }),
    SLIDER_ACTIVE("slider_active", SkSection.MARKS, sk("Slider, filled part", "スライダー(済)"), sk("The part of a settings slider up to its handle", "つまみまでの部分"), { it.color(ColorSlot.ACCENT) }),
    SLIDER_TRACK("slider_track", SkSection.MARKS, sk("Slider, rest", "スライダー(残り)"), sk("The part of a settings slider past its handle", "つまみより先の部分"), { it.color(ColorSlot.PROGRESS_TRACK) }),

    // ---- bars and tabs ---------------------------------------------------------------------------

    // ---- filters ---------------------------------------------------------------------------------
    FILTER_BASE("filter_base", SkSection.FILTERS, sk("Base filters", "基本の絞り込み"), sk("“All”, the sort order and the search mark", "「すべて」、並び順、検索の印"), { it.color(ColorSlot.ACCENT) }),
    FILTER_TEXT("filter_text", SkSection.FILTERS, sk("Filter label", "絞り込みの文字"), sk("The words on a filter chip or token", "絞り込みのチップや札の文字"), { it.color(ColorSlot.TEXT) }),
    FILTER_FIELD("filter_field", SkSection.FILTERS, sk("Search field frame", "検索欄の枠"), sk("The line round the search field above a list", "一覧の上の検索欄を囲む線"), { it.color(ColorSlot.BORDER) }),
    FILTER_COUNT("filter_count", SkSection.FILTERS, sk("Found", "該当数"), sk("How many items the filters let through, bold", "絞り込みで残った数(太字)"), { it.color(ColorSlot.TEXT) }),
    FILTER_TOTAL("filter_total", SkSection.FILTERS, sk("Total", "全体数"), sk("How many items there are, and the counts on chips", "全体の数と、チップの数"), { it.color(ColorSlot.TEXT_DIM) }),
    FILTER_PANEL("filter_panel", SkSection.FILTERS, sk("Fold-under frame", "絞り込み欄の枠"), sk("The line round the panel the fold button opens", "開閉ボタンで開く欄を囲む線"), { it.color(ColorSlot.BORDER) }),
    FILTER_HELP("filter_help", SkSection.FILTERS, sk("Help line", "説明の行"), sk("The dim line at the foot of the fold-under", "絞り込み欄の下の薄い説明"), { it.color(ColorSlot.TEXT_DIM) }),
    FILTER_BADGE("filter_badge", SkSection.FILTERS, sk("Badge", "バッジ"), sk("The small disc with the number of filters that are on", "有効な絞り込みの数を示す小さな丸"), { it.color(ColorSlot.ACCENT) }),
    FILTER_BADGE_TEXT("filter_badge_text", SkSection.FILTERS, sk("Badge number", "バッジの数字"), sk("The number inside the badge", "バッジの中の数字"), { it.color(ColorSlot.ON_ACCENT) }),
    FILTER_INFO("filter_info", SkSection.FILTERS, sk("Log level: info", "ログの重要度: 情報"), sk("Info lines of the app log", "アプリのログの情報の行"), { P_SKY }),
    FILTER_WARN("filter_warn", SkSection.FILTERS, sk("Log level: warning", "ログの重要度: 警告"), sk("Warnings of the app log", "アプリのログの警告"), { P_ORANGE }),
    FILTER_ERROR("filter_error", SkSection.FILTERS, sk("Log level: error", "ログの重要度: エラー"), sk("Errors of the app log", "アプリのログのエラー"), { P_RED }),

    // ---- file dialog ----------------------------------------------------------------------------
    FILE_SURROUND("file_surround", SkSection.FILES, sk("The app around the dialog", "周りのアプリ"), sk("The veil over the app while the dialog is open", "ダイアログを開いている間、アプリにかかる幕"), { it.color(ColorSlot.BG).copy(a = 179) }),
    FILE_SAVE("file_save", SkSection.FILES, sk("Saving", "保存"), sk("The icon of saving a file", "ファイルを保存する時のアイコン"), { P_ORANGE }),
    FILE_OPEN("file_open", SkSection.FILES, sk("Opening a file", "ファイルを開く"), sk("The icon of opening a file", "ファイルを開く時のアイコン"), { P_SKY }),
    FILE_DIRECTORY("file_directory", SkSection.FILES, sk("Directories", "ディレクトリ"), sk("The icon of a directory, and of choosing one", "ディレクトリと、その選択のアイコン"), { P_BLUE }),
    FILE_NAME("file_name", SkSection.FILES, sk("File name", "ファイル名"), sk("The icons at the name field", "名前の欄のアイコン"), { P_SKY }),
    FILE_BOX_FRAME("file_box_frame", SkSection.FILES, sk("Path and list frame", "場所と一覧の枠"), sk("The lines round the path and round the list", "場所と一覧を囲む線"), { P_DIVIDER }),
    FILE_MARK("file_mark", SkSection.FILES, sk("Marked file", "選んだファイル"), sk("The thick frame of a file that is marked", "選んだファイルの太い枠"), { it.color(ColorSlot.ACCENT) }),
    FILE_BACK("file_back", SkSection.FILES, sk("Files that cannot be taken", "選べないファイル"), sk("Files that stand back", "控えめに表示するファイル"), { P_SWITCH_OFF }),
    FILE_TOOL("file_tool", SkSection.FILES, sk("Tools", "ツール"), sk("Search, order, look and hidden ones, above the path", "場所の上の検索・並び順・表示形式・隠しファイル"), { it.color(ColorSlot.ACCENT) }),
    FILE_ROW_LINE("file_row_line", SkSection.FILES, sk("Rows · line", "行・線"), sk("The thin line between two entries of the list", "一覧の項目の間の細い線"), { it.color(ColorSlot.ACCENT).over(it.color(ColorSlot.BG), 30) }),
    FILE_GRIP("file_grip", SkSection.FILES, sk("Scroll grip", "スクロールのつまみ"), sk("The grip at the right edge of a long list", "長い一覧の右端のつまみ"), { it.color(ColorSlot.ACCENT) }),
    SEARCH_NAME("search_name", SkSection.FILES, sk("Search: name", "検索: 名前"), sk("The sign of the search by name", "名前で検索の印"), { P_ROSE }),
    SEARCH_TAGS("search_tags", SkSection.FILES, sk("Search: tags", "検索: タグ"), sk("The sign of the search by tags, the tags in the field and on chips", "タグで検索の印、検索欄とチップのタグ"), { P_SKY }),
    SEARCH_REGEX("search_regex", SkSection.FILES, sk("Search: regular expression", "検索: 正規表現"), sk("The sign of the search by regular expression", "正規表現で検索の印"), { P_ORANGE }),
    SEARCH_HOW("search_how", SkSection.FILES, sk("Search: how to search", "検索: 使い方"), sk("The open book", "開いた本の印"), { P_BLUE }),
    FOUND_KINDS("found_kinds", SkSection.FILES, sk("Filter: kinds", "絞り込み: 種類"), sk("The heading of the kinds", "種類の見出し"), { P_BLUE }),
    FOUND_CODES("found_codes", SkSection.FILES, sk("Filter: codes", "絞り込み: コード"), sk("The codes in names", "名前の中のコード"), { it.color(ColorSlot.ACCENT) }),
    FOUND_YEARS("found_years", SkSection.FILES, sk("Filter: years", "絞り込み: 年"), sk("The years in names", "名前の中の年"), { P_ORANGE }),
    FOUND_DIRECTORIES("found_directories", SkSection.FILES, sk("Found: directories", "検索結果: ディレクトリ"), sk("Their share of what was found", "該当したうちの割合"), { P_WHITE }),
    FOUND_PICTURES("found_pictures", SkSection.FILES, sk("Found: pictures", "検索結果: 画像"), sk("Their share of what was found", "該当したうちの割合"), { P_SKY }),
    FOUND_VIDEOS("found_videos", SkSection.FILES, sk("Found: videos", "検索結果: 動画"), sk("Their share of what was found", "該当したうちの割合"), { P_ROSE }),
    FOUND_AUDIO("found_audio", SkSection.FILES, sk("Found: audio", "検索結果: 音声"), sk("Their share of what was found", "該当したうちの割合"), { P_ORANGE }),
    FOUND_DOCUMENTS("found_documents", SkSection.FILES, sk("Found: documents", "検索結果: 文書"), sk("Their share of what was found", "該当したうちの割合"), { it.color(ColorSlot.ACCENT) }),
    FOUND_ARCHIVES("found_archives", SkSection.FILES, sk("Found: archives", "検索結果: アーカイブ"), sk("Their share of what was found", "該当したうちの割合"), { P_SWITCH_OFF }),
    FOUND_APPS("found_apps", SkSection.FILES, sk("Found: apps", "検索結果: アプリ"), sk("Their share of what was found", "該当したうちの割合"), { P_RED }),
    FOUND_OTHER("found_other", SkSection.FILES, sk("Found: other", "検索結果: その他"), sk("Their share of what was found", "該当したうちの割合"), { P_GREY }),

    // ---- share dialog ---------------------------------------------------------------------------
    SHARE_GRIP("share_grip", SkSection.SHARE, sk("Scroll grip", "スクロールのつまみ"), sk("The grip at the right edge of the list", "一覧の右端のつまみ"), { it.color(ColorSlot.ACCENT) }),
    SHARE_LINE("share_line", SkSection.SHARE, sk("Line of the scroll grip", "つまみの後ろの線"), sk("The thin line the grip runs on", "つまみが動く細い線"), { P_DIVIDER }),
    SHARE_TILE("share_tile", SkSection.SHARE, sk("Frame of icons and colours to choose", "選択用アイコンと色見本の枠"), sk("In the editor of a pill", "共有先の編集画面"), { P_DIVIDER }),
    SHARE_CAUTION("share_caution", SkSection.SHARE, sk("Note on a protected contact", "保護された連絡先の注意書き"), sk("In the editor of a pill", "共有先の編集画面"), { P_ORANGE }),
    COUNT_TEXT("count_text", SkSection.SHARE, sk("Floating count: digits", "一覧に重なる件数：数字"), sk("How far one is in the list", "一覧の現在位置"), { P_DIM_GOLD }),
    COUNT_GROUND("count_ground", SkSection.SHARE, sk("Floating count: ground", "一覧に重なる件数：背景"), sk("What comes up softly behind the digits", "数字の後ろにぼかして敷く色"), { it.color(ColorSlot.BG) }),

    // ---- toasts ----------------------------------------------------------------------------------
    TOAST_GROUND("toast_ground", SkSection.TOASTS, sk("Toast ground", "トーストの地"), sk("Behind a brief message", "短い通知の背景"), { it.color(ColorSlot.BG) }),
    TOAST_TEXT("toast_text", SkSection.TOASTS, sk("Toast text", "トーストの文字"), sk("The words of a brief message", "短い通知の文字"), { it.color(ColorSlot.TEXT) }),

    // ---- this page -------------------------------------------------------------------------------
    PAGE_CHIP_FRAME("page_chip_frame", SkSection.PAGE, sk("Index chip frame", "目次チップの枠"), sk("The outline of a chip of this page's index", "このページの目次チップの輪郭"), { it.color(ColorSlot.BORDER) }),
    PAGE_CHIP_TEXT("page_chip_text", SkSection.PAGE, sk("Index chip label", "目次チップの文字"), sk("The label of an index chip", "目次チップの文字"), { it.color(ColorSlot.TEXT) }),
    PAGE_HEADING("page_heading", SkSection.PAGE, sk("Section heading", "節の見出し"), sk("The headings of this page and their underline", "このページの見出しと下線"), { it.color(ColorSlot.ACCENT) }),
    PAGE_DIVIDER("page_divider", SkSection.PAGE, sk("Section divider", "節の区切り線"), sk("The line between two sections", "節と節の間の線"), { P_DIVIDER }),
    SECTION_BASE("section_base", SkSection.PAGE, sk("Section icon: the base", "節アイコン: 基本"), sk("What the app is, and its settings", "アプリの土台と設定"), { it.color(ColorSlot.ACCENT) }),
    SECTION_CONTROLS("section_controls", SkSection.PAGE, sk("Section icon: controls", "節アイコン: 操作部品"), sk("What you operate", "操作するもの"), { P_GREEN }),
    SECTION_WORDS("section_words", SkSection.PAGE, sk("Section icon: words", "節アイコン: 言葉"), sk("Words, written and read", "書く言葉と読む言葉"), { P_SKY }),
    SECTION_FRAME("section_frame", SkSection.PAGE, sk("Section icon: the frame", "節アイコン: 枠組み"), sk("The frame and its boxes", "枠組みとその箱"), { P_BLUE }),
    SECTION_REACH("section_reach", SkSection.PAGE, sk("Section icon: reaching out", "節アイコン: 働きかけ"), sk("Where the app asks, offers or hands over", "アプリが尋ねる・示す・渡すところ"), { P_ORANGE }),
    SECTION_WARNING("section_warning", SkSection.PAGE, sk("Section icon: warning", "節アイコン: 注意"), sk("Resets and wipes", "初期化と消去"), { P_RED }),
    SECTION_FLASH("section_flash", SkSection.PAGE, sk("Section icon: a brief flash", "節アイコン: 一瞬の表示"), sk("Used by one section only", "一つの節だけが使う色"), { P_ROSE }),
    ;

    companion object {
        fun byId(id: String): SkRole? = entries.firstOrNull { it.id == id }

        fun of(section: SkSection): List<SkRole> = entries.filter { it.section == section }
    }
}

/** A role's colour: what was set on the page, else what it derives from. */
fun OngakuUi.role(role: SkRole): SkRgba = roles[role.id] ?: role.default(this)

fun OngakuUi.r(role: SkRole): Color = role(role).toColor()

fun OngakuUi.sectionColor(kind: SkKind): Color =
    r(
        when (kind) {
            SkKind.BASE -> SkRole.SECTION_BASE
            SkKind.CONTROLS -> SkRole.SECTION_CONTROLS
            SkKind.WORDS -> SkRole.SECTION_WORDS
            SkKind.FRAME -> SkRole.SECTION_FRAME
            SkKind.REACH -> SkRole.SECTION_REACH
            SkKind.WARNING -> SkRole.SECTION_WARNING
            SkKind.FLASH -> SkRole.SECTION_FLASH
        },
    )

/** The section each foundation slot is shown in on the UI page. */
val ColorSlot.section: SkSection
    get() =
        when (group) {
            ColorGroup.SURFACES -> if (this == ColorSlot.NAV_BG) SkSection.BARS else SkSection.FOUNDATION
            ColorGroup.ACCENT, ColorGroup.LINES -> SkSection.FOUNDATION
            ColorGroup.TEXT -> SkSection.TEXT
            ColorGroup.PLAYER -> SkSection.PLAYER
            ColorGroup.CAR -> SkSection.AUTO
            ColorGroup.SEMANTIC ->
                when (this) {
                    ColorSlot.LYRIC_ACTIVE -> SkSection.LYRICS
                    ColorSlot.FAVOURITE -> SkSection.PLAYER
                    else -> SkSection.FOUNDATION
                }
        }

// ---- what a row does, told by colour -----------------------------------------------------------

/** What a row does. Its icon takes the colour of this; a deleting row lends its red to frame and label. */
enum class SkIconRole(
    val role: SkRole,
) {
    VIEW(SkRole.ICON_VIEW),
    CONNECT(SkRole.ICON_CONNECT),
    MESSAGE(SkRole.ICON_MESSAGE),
    CONTACT(SkRole.ICON_CONTACT),
    SHARE(SkRole.ICON_SHARE),
    BLOCK(SkRole.ICON_BLOCK),
    DELETE(SkRole.ICON_DELETE),
}

private fun String.hasAny(vararg words: String): Boolean = words.any { contains(it, ignoreCase = true) }

/**
 * What a row does, told from a name: the name of its icon (upstream's icons carry one), or the key
 * of its label. A menu item has no flag for what it does, so this table supplies it.
 */
fun skIconRoleFor(name: String): SkIconRole =
    when {
        name.hasAny("delete", "remove", "clear", "wipe", "trash") -> SkIconRole.DELETE
        name.hasAny("block", "mute", "micoff", "mic_off", "logout", "log_out", "thumbdown", "dislike", "syncdisabled", "cloudoff", "volumeoff", "movieoff", "subtitlesoff", "musicoff", "explicit", "sponsor", "proxy", "hide") -> SkIconRole.BLOCK
        name.hasAny("share", "copy", "download", "export", "import", "backup", "restore", "save", "cache", "storage", "openinnew", "arrowoutward", "receipt") -> SkIconRole.SHARE
        name.hasAny("person", "people", "group", "artist", "account", "log_in", "login", "youtube", "spotify", "discord", "lastfm", "cookie", "follow") -> SkIconRole.CONTACT
        name.hasAny("add", "edit", "lyric", "comment", "subtitle", "playlist", "queue", "language", "translat", "romaniz", "send", "note") -> SkIconRole.MESSAGE
        name.hasAny("play", "shuffle", "repeat", "replay", "sync", "refresh", "sensors", "radio", "cast", "skip", "restart", "update", "crossfade", "speed") -> SkIconRole.CONNECT
        else -> SkIconRole.VIEW
    }

/** Whether a row opens something — a page, a picker, a sheet — rather than acting in place. */
fun skOpensFor(name: String): Boolean =
    name.hasAny("person", "people", "album", "playlistadd", "share", "info", "speed", "alarm", "timer", "lyrics", "subtitles", "graphiceq", "tune", "settings", "openinnew", "formatlist", "arrowoutward", "comment", "edit")

// ---- the foundation slots, in both languages ---------------------------------------------------

private val SLOT_JA: Map<ColorSlot, Pair<String, String>> =
    mapOf(
        ColorSlot.BG to ("背景" to "すべての後ろにある面"),
        ColorSlot.SURFACE to ("面" to "カード、シート、浮いたパネル"),
        ColorSlot.SURFACE_HI to ("浮いた面" to "押された行、検索欄、チップ"),
        ColorSlot.MENU_BG to ("メニューとダイアログ" to "ポップアップ、ダイアログ、下からのシート"),
        ColorSlot.NAV_BG to ("ナビゲーションバー" to "下のタブとミニプレイヤーの後ろ"),
        ColorSlot.PLAYER_BG to ("プレイヤーの背景" to "再生中画面の背景"),
        ColorSlot.TEXT to ("文字" to "主な見出しと題"),
        ColorSlot.TEXT_DIM to ("薄い文字" to "アーティスト名、補足、ヒント"),
        ColorSlot.TEXT_DISABLED to ("無効な文字" to "使えない行と操作"),
        ColorSlot.ACCENT to ("強調色" to "有効な操作、強調、選択"),
        ColorSlot.ON_ACCENT to ("強調色の上" to "強調色の上に描く文字とアイコン"),
        ColorSlot.SELECTION to ("選択中の項目" to "選ばれた行やタブの後ろの色"),
        ColorSlot.BORDER to ("枠線" to "操作部品の輪郭とダイアログの枠"),
        ColorSlot.DIVIDER to ("区切り線" to "行や節の間の細い線"),
        ColorSlot.PROGRESS to ("再生済み" to "シークバーの経過部分"),
        ColorSlot.PROGRESS_TRACK to ("残り" to "まだ再生していない部分"),
        ColorSlot.SLIDER_THUMB to ("スライダーのつまみ" to "シークと音量のつまみ"),
        ColorSlot.FAVOURITE to ("お気に入り" to "塗られた状態のハート"),
        ColorSlot.LYRIC_ACTIVE to ("歌っている歌詞" to "いま歌われている行"),
        ColorSlot.WARN to ("警告" to "失敗、および未設定の保存先"),
        ColorSlot.SHIMMER_BG to ("読み込み中の面" to "内容を読み込む間に表示する面"),
        ColorSlot.SHIMMER_LINE to ("読み込み中の光" to "読み込み中の面を横切る光"),
        ColorSlot.CAR_PRIMARY to ("Auto の強調色" to "車載側に求める主な色"),
        ColorSlot.CAR_SECONDARY to ("Auto の補助色" to "車載側に求める補助の色"),
    )

val ColorSlot.title: SkText get() = SkText(label, SLOT_JA[this]?.first ?: label)

val ColorSlot.note: SkText get() = SkText(about, SLOT_JA[this]?.second ?: about)

val ColorGroup.title: SkText
    get() =
        SkText(
            label,
            when (this) {
                ColorGroup.SURFACES -> "面"
                ColorGroup.TEXT -> "文字"
                ColorGroup.ACCENT -> "強調"
                ColorGroup.LINES -> "線と区切り"
                ColorGroup.PLAYER -> "プレイヤー"
                ColorGroup.SEMANTIC -> "意味のある色"
                ColorGroup.CAR -> "Android Auto"
            },
        )
