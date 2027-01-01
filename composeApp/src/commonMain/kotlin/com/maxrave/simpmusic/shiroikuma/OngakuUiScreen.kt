package com.maxrave.simpmusic.shiroikuma

import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.maxrave.common.SELECTED_LANGUAGE
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.simpmusic.shiroikuma.m3.Slider
import com.maxrave.simpmusic.shiroikuma.m3.showToast
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.ContentCopy
import com.maxrave.simpmusic.ui.icon.Delete
import com.maxrave.simpmusic.ui.icon.Edit
import com.maxrave.simpmusic.ui.icon.Error
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.History
import com.maxrave.simpmusic.ui.icon.Home
import com.maxrave.simpmusic.ui.icon.Info
import com.maxrave.simpmusic.ui.icon.IosShare
import com.maxrave.simpmusic.ui.icon.Notifications
import com.maxrave.simpmusic.ui.icon.Refresh
import com.maxrave.simpmusic.ui.icon.RestartAlt
import com.maxrave.simpmusic.ui.icon.Search
import com.maxrave.simpmusic.ui.icon.Settings
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.Sort
import com.maxrave.simpmusic.ui.icon.Tune
import com.maxrave.simpmusic.ui.navigation.destination.home.SettingsDestination
import kotlin.math.roundToInt
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.compose.koinInject

// ---- page metrics ------------------------------------------------------------------------------

private val Edge = 16.dp
private val LabelSize = 15.sp
private val NoteSize = 13.sp

/** What the page is picking a colour for: a foundation slot or an item role. */
private sealed interface Picking {
    data class Slot(
        val slot: ColorSlot,
    ) : Picking

    data class Role(
        val role: SkRole,
    ) : Picking
}

/** A confirmation the page is asking for before it resets something. */
private data class Confirm(
    val title: String,
    val message: String,
    val action: String,
    val run: () -> Unit,
)

// ---- the page ----------------------------------------------------------------------------------

/**
 * **白い熊 音楽乙 UI** — the fork's configuration hub.
 *
 * A folding accordion with a draggable chip index on top. Every top-level section has a chip and
 * starts folded; a tap on a chip unfolds its section and scrolls to it, a long-press drags it, and
 * the sections follow the chips on drop. Order and fold state live in the theme itself, so they
 * are remembered and travel in the export.
 *
 * Every colour of the app is set here, in the section of the item it belongs to, and every control
 * previews itself: the page edits the very [OngakuUiState] the whole app renders from.
 *
 * Reached from Settings, and by long-pressing the settings cog on the home screen.
 */
@Composable
fun OngakuUiScreen(
    navController: NavController,
    innerPadding: PaddingValues,
) {
    val state: OngakuUiState = koinInject()
    val dataStore: DataStoreManager = koinInject()
    val ui = LocalOngakuUi.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var picking by remember { mutableStateOf<Picking?>(null) }
    var pickingFont by remember { mutableStateOf(false) }
    var pickingLanguage by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf<Confirm?>(null) }
    var showExim by remember { mutableStateOf(false) }
    var dirLabel by remember { mutableStateOf(SkBackupDir.label()) }
    var latest by remember { mutableStateOf<SkLatestBackup?>(null) }
    var automationOn by remember { mutableStateOf(SkAutomation.enabled()) }
    var requireTokenOn by remember { mutableStateOf(SkAutomation.requireToken()) }
    var token by remember { mutableStateOf(SkAutomation.token()) }
    var language by remember { mutableStateOf<String?>(null) }
    var followsSystem by remember { mutableStateOf(false) }
    val copy = rememberSkCopier()

    LaunchedEffect(showExim) {
        dirLabel = SkBackupDir.label()
        latest = runCatching { SkBackupDir.latest() }.getOrNull()
    }
    LaunchedEffect(Unit) {
        language = dataStore.getString(SELECTED_LANGUAGE).first()
        followsSystem = SkLanguage.followsSystem(dataStore)
    }

    val fileSetup = rememberSkFileSetup()
    val importFont =
        rememberSkFontImporter { id ->
            SkFonts.invalidate()
            state.edit { it.copy(fontId = id) }
        }

    val sections = SkSection.ordered(ui.sectionOrder)

    // The search: the text stays after a hit was tapped, the list of hits comes back with the field.
    var query by rememberSaveable { mutableStateOf("") }
    var hitsOpen by remember { mutableStateOf(false) }
    var index by remember { mutableStateOf<SkPageIndex?>(null) }
    LaunchedEffect(Unit) {
        index = withContext(Dispatchers.Default) { SkPageIndex(SkFonts.choices().map { sk(it.label, it.label) }) }
    }
    val searching = hitsOpen && query.isNotBlank() && index != null
    val hits = remember(query, index, sections, searching) { if (searching) index?.search(query, sections).orEmpty() else emptyList() }
    // What stands above the first section: link, field, the hits or the line that there are none, chips.
    val above = 3 + if (searching) hits.size.coerceAtLeast(1) else 0
    val jump = remember { SkJump() }
    val focus = LocalFocusManager.current
    var listTop by remember { mutableStateOf(0f) }

    LaunchedEffect(jump.target) {
        val target = jump.target ?: return@LaunchedEffect
        val at = sections.indexOf(target.section)
        if (at < 0) return@LaunchedEffect jump.done(target)
        listState.scrollToItem(above + at * 2)
        if (target.text != SK_FOUND_HEADING) {
            val drawn = withTimeoutOrNull(1000) { snapshotFlow { jump.top }.filterNotNull().first() }
            // A row that is not shown at the moment: its section is open, and the heading flashes.
            if (drawn == null) return@LaunchedEffect jump.go(target.section, SK_FOUND_HEADING)
            // More than once: what the section draws late can still move the row.
            try {
                for (turn in 1..3) {
                    val way = (jump.top ?: drawn) - listTop - listState.layoutInfo.viewportSize.height * 0.25f
                    // At the end of the page there is no more way to go.
                    if (abs(way) > 2f && abs(listState.animateScrollBy(way, tween(350))) < 1f) break
                    delay(60)
                }
            } finally {
                // A finger on the page ends the scrolling; the item flashes all the same.
                if (jump.target === target) jump.arrived = true
            }
        }
        jump.arrived = true
    }
    val open = ui.sectionsOpen.toSet()

    fun toggle(section: SkSection) =
        state.edit {
            it.copy(sectionsOpen = if (section.id in it.sectionsOpen) it.sectionsOpen - section.id else it.sectionsOpen + section.id)
        }

    Column(Modifier.fillMaxSize().background(ui.c(ColorSlot.BG)).padding(innerPadding)) {
        SkTopBar(title = "白い熊 音楽乙 UI") { navController.navigateUp() }
        CompositionLocalProvider(LocalSkJump provides jump) {
        LazyColumn(Modifier.fillMaxSize().onGloballyPositioned { listTop = it.positionInRoot().y }, state = listState, contentPadding = PaddingValues(bottom = 48.dp)) {
            // The link to the app's own settings: the first, thick pill.
            item(key = "settings_link") {
                PillRow(
                    icon = SimpIcons.Settings,
                    role = SkIconRole.VIEW,
                    label = sk("App settings", "アプリの設定").s,
                    note = sk("Playback, quality, lyrics, accounts and the rest of the app's own settings.", "再生、音質、歌詞、アカウントなど、アプリ本体の設定です。").s,
                    main = true,
                    opens = true,
                    ruled = false,
                ) { navController.navigate(SettingsDestination) }
            }
            item(key = "search") {
                SkFilterSearch(
                    query = query,
                    onQuery = {
                        query = it
                        hitsOpen = true
                    },
                    hint = sk("Search this page", "このページを検索").s,
                    modifier = Modifier.padding(horizontal = Edge, vertical = 4.dp).onFocusChanged { if (it.hasFocus) hitsOpen = true },
                )
            }
            if (searching) {
                if (hits.isEmpty()) {
                    item(key = "no_hit") {
                        Text(
                            sk("Nothing on this page matches.", "このページに該当する項目はありません。").s,
                            Modifier.padding(horizontal = Edge, vertical = 3.dp),
                            fontSize = NoteSize,
                            color = ui.r(SkRole.LIST_SUBTITLE),
                        )
                    }
                }
                items(hits, key = { "hit_${it.section.id}_${it.label?.en}" }) { hit ->
                    SkSearchHitRow(hit, Modifier.padding(horizontal = Edge)) {
                        focus.clearFocus()
                        hitsOpen = false
                        state.edit { if (hit.section.id in it.sectionsOpen) it else it.copy(sectionsOpen = it.sectionsOpen + hit.section.id) }
                        jump.go(hit.section, hit.label?.s ?: SK_FOUND_HEADING)
                    }
                }
            }
            item(key = "index") {
                ChipIndex(
                    sections = sections,
                    onJump = { id ->
                        state.edit { if (id in it.sectionsOpen) it else it.copy(sectionsOpen = it.sectionsOpen + id) }
                        val at = sections.indexOfFirst { it.id == id }
                        if (at >= 0) scope.launch { listState.animateScrollToItem(above + at * 2) }
                    },
                    onReorder = { order -> state.edit { it.copy(sectionOrder = order) } },
                )
            }
            sections.forEach { section ->
                item(key = "h_${section.id}") {
                    CompositionLocalProvider(LocalSkSection provides section) {
                        SectionHeading(section, open = section.id in open) { toggle(section) }
                    }
                }
                item(key = "b_${section.id}") {
                    if (section.id in open) {
                        CompositionLocalProvider(LocalSkSection provides section) {
                        Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                            when (section) {
                                SkSection.LANGUAGE -> {
                                    PillRow(
                                        icon = SkGlyphs.Globe,
                                        role = SkIconRole.MESSAGE,
                                        label = sk("Language: ", "言語: ").s + SkLanguage.currentLabel(language, followsSystem),
                                        found = sk("Language", "言語").s,
                                        note = sk("The language of this app only. The phone's own language is not changed.", "このアプリだけの言語です。端末の言語は変わりません。").s,
                                        main = true,
                                        opens = true,
                                    ) { pickingLanguage = true }
                                }

                                SkSection.FOUNDATION -> {
                                    SwitchRow(
                                        SimpIcons.Tune,
                                        SkIconRole.VIEW,
                                        "白い熊 音楽乙 UI",
                                        sk("Off, the app falls back to its stock Material look — every edit on this page is kept.", "オフにすると標準のマテリアル表示に戻ります。このページの設定はすべて残ります。").s,
                                        ui.enabled,
                                    ) { on -> state.edit { it.copy(enabled = on) } }
                                    ColorPreview()
                                    listOf(ColorGroup.SURFACES, ColorGroup.ACCENT, ColorGroup.LINES, ColorGroup.SEMANTIC).forEach { group ->
                                        val slots = ColorSlot.of(group).filter { it.section == SkSection.FOUNDATION }
                                        if (slots.isNotEmpty()) {
                                            GroupLabel(group.title.s)
                                            slots.forEach { slot -> SlotRow(slot, ui) { picking = Picking.Slot(slot) } }
                                        }
                                    }
                                }

                                SkSection.BUTTONS -> {
                                    PreviewFrame {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            SkPill(sk("Main", "主").s, main = true) {}
                                            SkPill(sk("Regular", "通常").s) {}
                                            SkPill(sk("Delete", "削除").s, destructive = true) {}
                                        }
                                    }
                                    RoleRows(section, ui, state) { picking = Picking.Role(it) }
                                }

                                SkSection.TEXT -> {
                                    ColorSlot.entries.filter { it.section == SkSection.TEXT }.forEach { slot -> SlotRow(slot, ui) { picking = Picking.Slot(slot) } }
                                    RoleRows(section, ui, state) { picking = Picking.Role(it) }
                                }

                                SkSection.SWITCHES -> {
                                    PreviewFrame {
                                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                            SkSwitch(true, null)
                                            SkSwitch(false, null)
                                        }
                                    }
                                    RoleRows(section, ui, state) { picking = Picking.Role(it) }
                                }

                                SkSection.PLAYER, SkSection.LYRICS, SkSection.AUTO, SkSection.BARS -> {
                                    ColorSlot.entries.filter { it.section == section }.forEach { slot -> SlotRow(slot, ui) { picking = Picking.Slot(slot) } }
                                    RoleRows(section, ui, state) { picking = Picking.Role(it) }
                                }

                                SkSection.FILTERS -> {
                                    PreviewFrame { FilterPreview() }
                                    SliderRow(SimpIcons.Tune, sk("Frame of a filter that is on", "有効な絞り込みの枠").s, ui.filterOnQ, quarterLabel(ui.filterOnQ), 4f..24f) { v ->
                                        state.edit { it.copy(filterOnQ = v) }
                                    }
                                    SliderRow(SimpIcons.Tune, sk("Frame of a filter that is off", "無効な絞り込みの枠").s, ui.filterOffQ, quarterLabel(ui.filterOffQ), 2f..16f) { v ->
                                        state.edit { it.copy(filterOffQ = v) }
                                    }
                                    SliderRow(SimpIcons.Tune, sk("Glow of a chosen filter", "選んだ絞り込みの光彩").s, ui.filterGlowPct, if (ui.filterGlowPct == 0) sk("0 % — no glow", "0 % — 光彩なし").s else "${ui.filterGlowPct} %", 0f..100f, step = 5) { v ->
                                        state.edit { it.copy(filterGlowPct = v) }
                                    }
                                    SliderRow(SimpIcons.Tune, sk("Share bar height", "割合バーの高さ").s, ui.filterBarDp, "${ui.filterBarDp} dp", 2f..16f) { v ->
                                        state.edit { it.copy(filterBarDp = v) }
                                    }
                                    SliderRow(SimpIcons.Tune, sk("Segments not chosen", "選ばれていない区分の濃さ").s, ui.filterDimPct, "${ui.filterDimPct} %", 10f..100f, step = 2) { v ->
                                        state.edit { it.copy(filterDimPct = v) }
                                    }
                                    SliderRow(SimpIcons.Tune, sk("Badge size", "バッジの大きさ").s, ui.filterBadgeDp, "${ui.filterBadgeDp} dp", 10f..24f) { v ->
                                        state.edit { it.copy(filterBadgeDp = v) }
                                    }
                                    RoleRows(section, ui, state) { picking = Picking.Role(it) }
                                }

                                SkSection.FILES -> {
                                    fileSetup?.let { files ->
                                        files.allowed?.let { allowed ->
                                            PillRow(
                                                icon = SkGlyphs.Directory,
                                                role = SkIconRole.MESSAGE,
                                                label = sk("Access to all files", "すべてのファイルへのアクセス").s,
                                                note =
                                                    if (allowed) {
                                                        sk("Allowed. Files and directories are chosen in the app’s own dialog.", "許可されています。ファイルとディレクトリは、アプリ自身のダイアログで選びます。").s
                                                    } else {
                                                        sk("Not allowed. Files and directories are chosen in Android’s picker.", "許可されていません。ファイルとディレクトリは、Android の選択画面で選びます。").s
                                                    },
                                                main = !allowed,
                                                opens = true,
                                                warn = !allowed,
                                                onClick = files.openAccess,
                                            )
                                        }
                                        PillRow(
                                            icon = SimpIcons.Sort,
                                            role = SkIconRole.CONTACT,
                                            label = sk("Tag list file", "タグ一覧のファイル").s,
                                            note =
                                                ui.tagListPath.ifEmpty { sk("None", "なし").s } + "\n" +
                                                    sk(
                                                        "An Org file with one tag per list item, for instance “- 哲学 :: philosophy”. The words after “::” also find the tag. 白い熊’s other apps read the same file.",
                                                        "1 項目に 1 つのタグを書いた Org ファイルです（例:「- 哲学 :: philosophy」）。「::」の後の語でもそのタグが見つかります。白い熊のほかのアプリも同じファイルを読みます。",
                                                    ).s,
                                            opens = true,
                                            onClick = files.chooseTagList,
                                        )
                                        if (ui.tagListPath.isNotEmpty()) {
                                            PillRow(icon = SimpIcons.Delete, role = SkIconRole.BLOCK, label = sk("Use no tag list", "タグ一覧を使わない").s, note = null, onClick = files.clearTagList)
                                        }
                                    }
                                    RoleRows(section, ui, state) { picking = Picking.Role(it) }
                                }

                                SkSection.SHARE -> {
                                    PillRow(
                                        icon = SimpIcons.RestartAlt,
                                        role = SkIconRole.CONNECT,
                                        label = sk("Reset the arrangement", "並び順と非表示をリセット").s,
                                        note =
                                            sk(
                                                "The apps stand in alphabetical order again, and hidden ones come back. Direct targets stay.",
                                                "アプリが名前順に戻り、非表示のアプリも再び表示されます。追加した送信先は残ります。",
                                            ).s,
                                    ) { state.edit { it.copy(share = it.share - SK_SHARE_ORDER - SK_SHARE_HIDDEN) } }
                                    RoleRows(section, ui, state) { picking = Picking.Role(it) }
                                }

                                SkSection.TOASTS -> {
                                    PillRow(
                                        icon = SimpIcons.Info,
                                        role = SkIconRole.VIEW,
                                        label = sk("Show a sample", "見本を表示").s,
                                        note = sk("Raises one brief message in the colours below.", "下の色で短い通知を一つ表示します。").s,
                                    ) { showToast(sk("A brief message", "短い通知です").s) }
                                    RoleRows(section, ui, state) { picking = Picking.Role(it) }
                                }

                                SkSection.TYPOGRAPHY -> {
                                    TypePreview()
                                    ValueRow(SimpIcons.Edit, sk("Font", "書体").s, SkFonts.label(ui.fontId), SkFonts.family(ui.fontId)) { pickingFont = true }
                                    SliderRow(SimpIcons.Tune, sk("Text size", "文字の大きさ").s, ui.fontScalePct, "${ui.fontScalePct} %", 60f..200f, step = 5) { v ->
                                        state.edit { it.copy(fontScalePct = v) }
                                    }
                                    SliderRow(SimpIcons.Tune, sk("Weight", "太さ").s, ui.fontWeight, weightLabel(ui.fontWeight), 100f..900f, step = 100) { v ->
                                        state.edit { it.copy(fontWeight = v) }
                                    }
                                }

                                SkSection.BEHAVIOUR -> {
                                    GroupLabel(sk("Backgrounds", "背景").s)
                                    SwitchRow(SimpIcons.Tune, SkIconRole.VIEW, sk("Flat player backdrop", "プレイヤーの背景を単色に").s, sk("Off: the player ramps out of the cover's dominant colour, as upstream does.", "オフ: 本家と同じく、ジャケットの主な色から背景を作ります。").s, ui.flatPlayerBackdrop) { on ->
                                        state.edit { it.copy(flatPlayerBackdrop = on) }
                                    }
                                    SwitchRow(SimpIcons.Tune, SkIconRole.VIEW, sk("Flat page backgrounds", "ページの背景を単色に").s, sk("Off: album, artist and playlist pages take their colour from the artwork.", "オフ: アルバム・アーティスト・プレイリストのページがアートワークの色になります。").s, ui.flatPageBackground) { on ->
                                        state.edit { it.copy(flatPageBackground = on) }
                                    }
                                    SwitchRow(SimpIcons.Tune, SkIconRole.VIEW, sk("Flat surfaces instead of liquid glass", "リキッドグラスの代わりに平らな面").s, sk("Off: sheets, chips and round buttons are upstream's blurred glass, where its own setting asks for it.", "オフ: 本家の設定が有効な場合、シート・チップ・丸ボタンがぼかしガラスになります。").s, ui.flatSurfaces) { on ->
                                        state.edit { it.copy(flatSurfaces = on) }
                                    }
                                    SwitchRow(SimpIcons.Tune, SkIconRole.VIEW, sk("Players in the theme's colours", "プレイヤーをテーマの色で").s, sk("Off: the M3 Expressive and SoundCloud players colour themselves from each cover.", "オフ: M3 Expressive と SoundCloud のプレイヤーが曲ごとのジャケットの色になります。").s, ui.rolePlayers) { on ->
                                        state.edit { it.copy(rolePlayers = on) }
                                    }
                                    GroupLabel(sk("Controls", "操作部品").s)
                                    SwitchRow(SimpIcons.Tune, SkIconRole.VIEW, sk("Traced transport button", "再生ボタンを輪郭で").s, sk("Off: upstream's filled play/pause disc instead of a ring around a bare glyph.", "オフ: 輪郭の代わりに、本家の塗りつぶした再生/一時停止ボタンになります。").s, ui.tracedTransport) { on ->
                                        state.edit { it.copy(tracedTransport = on) }
                                    }
                                    SwitchRow(SimpIcons.Tune, SkIconRole.VIEW, sk("Traced action buttons", "操作ボタンを輪郭で").s, sk("Off: the album and artist Play pill and round actions are filled solid.", "オフ: アルバムやアーティストの再生ボタンと丸い操作が塗りつぶしになります。").s, ui.tracedActions) { on ->
                                        state.edit { it.copy(tracedActions = on) }
                                    }
                                    SwitchRow(SimpIcons.Tune, SkIconRole.VIEW, sk("House mini player", "専用のミニプレイヤー").s, sk("Off: the pill follows the artwork palette and picks its text by luminance.", "オフ: アートワークの色に従い、文字色は明るさで決まります。").s, ui.housePill) { on ->
                                        state.edit { it.copy(housePill = on) }
                                    }
                                    GroupLabel(sk("Loading", "読み込み").s)
                                    SwitchRow(SimpIcons.Tune, SkIconRole.VIEW, sk("Reload Home by itself", "ホームを自動で再読み込み").s, sk("When Home could not load, it tries again after 2, 5, 10 and then every 30 seconds while the app is in front, and afresh each time you return to it. Off: it waits for Retry or pull to refresh, as upstream does.", "ホームを読み込めなかった時、アプリが前面にある間は 2 秒・5 秒・10 秒後、その後は 30 秒ごとに読み込み直し、アプリに戻るたびに最初からやり直します。オフ: 本家と同じく、「再試行」か引っ張って更新するまで待ちます。").s, ui.homeAutoReload) { on ->
                                        state.edit { it.copy(homeAutoReload = on) }
                                    }
                                    GroupLabel(sk("Edges", "縁").s)
                                    SwitchRow(SimpIcons.Tune, SkIconRole.VIEW, sk("Band side rules", "帯の左右の線").s, sk("The left and right lines down the content strip and the player sheet.", "内容の帯とプレイヤーの左右に引く線です。").s, ui.sideRules) { on ->
                                        state.edit { it.copy(sideRules = on) }
                                    }
                                    SwitchRow(SimpIcons.Tune, SkIconRole.VIEW, sk("Frames", "枠").s, sk("Borders around cards, sheets and dialogs. Border thickness sizes them.", "カード・シート・ダイアログを囲む線です。太さは「線の太さ」で決まります。").s, ui.frames) { on ->
                                        state.edit { it.copy(frames = on) }
                                    }
                                }

                                SkSection.SHAPE -> {
                                    ShapePreview()
                                    SliderRow(SimpIcons.Tune, sk("Corner roundness", "角の丸み").s, ui.cornerRadiusDp, cornerLabel(ui.cornerRadiusDp), 0f..32f) { v ->
                                        state.edit { it.copy(cornerRadiusDp = v) }
                                    }
                                    SliderRow(SimpIcons.Tune, sk("Border thickness", "線の太さ").s, ui.borderWidthDp, borderLabel(ui.borderWidthDp), 0f..8f) { v ->
                                        state.edit { it.copy(borderWidthDp = v) }
                                    }
                                }

                                SkSection.ICONS -> {
                                    IconPreview()
                                    SliderRow(SimpIcons.Tune, sk("Icon size", "アイコンの大きさ").s, ui.iconSizeDp, "${ui.iconSizeDp} dp", 12f..44f) { v ->
                                        state.edit { it.copy(iconSizeDp = v) }
                                    }
                                    SliderRow(SimpIcons.Tune, sk("Row spacing", "行の間隔").s, ui.rowPaddingDp, "${ui.rowPaddingDp} dp", 0f..20f) { v ->
                                        state.edit { it.copy(rowPaddingDp = v) }
                                    }
                                }

                                SkSection.EXIM -> {
                                    PillRow(
                                        icon = SimpIcons.IosShare,
                                        role = SkIconRole.SHARE,
                                        label = sk("Export / Import…", "書き出し / 読み込み…").s,
                                        note =
                                            if (dirLabel != null) {
                                                sk("Back up everything settable in this app as one ZIP, or restore it.", "このアプリの設定をまとめて一つのZIPに保存、または復元します。").s
                                            } else {
                                                sk("No backup directory set yet — tap to choose one.", "保存先がまだ設定されていません。タップして選んでください。").s
                                            },
                                        main = true,
                                        opens = true,
                                        warn = dirLabel == null,
                                    ) { showExim = true }
                                    InfoRow(SimpIcons.Home, sk("Backup directory", "保存先").s, dirLabel ?: sk("Not set", "未設定").s, warn = dirLabel == null)
                                    InfoRow(
                                        SimpIcons.History,
                                        sk("Last backup", "最後のバックアップ").s,
                                        latest?.let { "${it.name}  ·  ${skHumanSize(it.size)}" }
                                            ?: if (dirLabel == null) {
                                                sk("No directory set, so nothing can be exported yet.", "保存先が未設定のため、まだ書き出せません。").s
                                            } else {
                                                sk("None in this directory yet.", "この保存先にはまだありません。").s
                                            },
                                        warn = dirLabel == null,
                                    )
                                    // Per the 保存復元 contract the automation controls sit in THIS section,
                                    // directly under the export rows, so every sister app looks the same.
                                    SwitchRow(
                                        SimpIcons.Refresh,
                                        SkIconRole.CONNECT,
                                        sk("Automation export", "自動書き出し").s,
                                        sk("Let sister apps trigger this app's export, and let 白い熊 応用管理 back its data up and put it back.", "姉妹アプリからの書き出しと、白い熊 応用管理によるデータの保存・復元を許可します。").s,
                                        automationOn,
                                    ) { on ->
                                        SkAutomation.setEnabled(on)
                                        automationOn = on
                                    }
                                    SwitchRow(
                                        SimpIcons.Info,
                                        SkIconRole.BLOCK,
                                        sk("Use authorization token?", "認証トークンを使う").s,
                                        sk("Off, any sister app may drive the automation. On, a caller must also present the token below. Either way the data door checks the caller's package and signing certificate.", "オフ: どの姉妹アプリも自動化を使えます。オン: 呼び出し側は下のトークンも示す必要があります。どちらの場合も、呼び出し元のパッケージと署名証明書を確認します。").s,
                                        requireTokenOn,
                                        enabled = automationOn,
                                    ) { on ->
                                        SkAutomation.setRequireToken(on)
                                        requireTokenOn = on
                                    }
                                    // Shown only while the token is being asked for.
                                    if (requireTokenOn) {
                                        TokenRow(
                                            token,
                                            enabled = automationOn,
                                            onCopy = { copy(sk("Automation token", "自動化トークン").s, token) },
                                            onRegenerate = {
                                                token = SkAutomation.regenerate()
                                                copy(sk("New automation token", "新しい自動化トークン").s, token)
                                            },
                                        )
                                    }
                                }

                                SkSection.MAINTENANCE -> {
                                    PillRow(
                                        icon = SimpIcons.Sort,
                                        role = SkIconRole.CONNECT,
                                        label = sk("Reset section order", "節の順序を元に戻す").s,
                                        note = sk("Puts the sections of this page back in their original order, “App language” first.", "このページの節を元の順序に戻します。「アプリの言語」が先頭です。").s,
                                    ) { state.edit { it.copy(sectionOrder = emptyList()) } }
                                    PillRow(
                                        icon = SimpIcons.Sort,
                                        role = SkIconRole.CONNECT,
                                        label = sk("Reset filter order", "絞り込みの順序を元に戻す").s,
                                        note = sk("Every screen's filters and groups back in their original order, and the pins back to each screen's own. Open panels and their size are kept.", "すべての画面の絞り込みとまとまりを元の順序に戻し、固定も各画面の初期状態に戻します。開いている欄とその大きさは残ります。").s,
                                    ) { state.edit { it.resetFilterOrder() } }
                                    PillRow(
                                        icon = SimpIcons.RestartAlt,
                                        role = SkIconRole.DELETE,
                                        label = sk("Reset all colours", "すべての色を元に戻す").s,
                                        note = sk("Every colour of every section back to black and yellow. Fonts, sizes and switches are kept.", "すべての節の色を黒と黄色に戻します。書体・大きさ・スイッチは残ります。").s,
                                        destructive = true,
                                    ) {
                                        confirm =
                                            Confirm(
                                                sk("Reset all colours?", "すべての色を元に戻しますか？").s,
                                                sk("Every colour set on this page is lost.", "このページで設定した色はすべて失われます。").s,
                                                sk("Reset", "元に戻す").s,
                                            ) { state.edit { it.resetAllColours() } }
                                    }
                                    PillRow(
                                        icon = SimpIcons.Delete,
                                        role = SkIconRole.DELETE,
                                        label = sk("Reset everything on this page", "このページをすべて元に戻す").s,
                                        note = sk("Colours, font, sizes, shapes, switches and the order of the sections.", "色・書体・大きさ・形・スイッチ・節の順序をすべて元に戻します。").s,
                                        destructive = true,
                                    ) {
                                        confirm =
                                            Confirm(
                                                sk("Reset everything on this page?", "このページをすべて元に戻しますか？").s,
                                                sk("The app goes back to its fresh black-yellow look.", "アプリは最初の黒と黄色の表示に戻ります。").s,
                                                sk("Reset", "元に戻す").s,
                                            ) { state.resetAll() }
                                    }
                                }

                                else -> RoleRows(section, ui, state) { picking = Picking.Role(it) }
                            }
                        }
                        }
                    }
                }
            }
        }
        }
    }

    if (showExim) {
        SkExportImportPanelHost(
            onDismiss = { showExim = false },
            onFinished = {
                showExim = false
                navController.navigateUp()
            },
        )
    }

    when (val p = picking) {
        is Picking.Slot ->
            SkColorPickerDialog(
                title = p.slot.title.s,
                about = p.slot.note.s,
                default = p.slot.default,
                initial = ui.color(p.slot),
                recent = ui.recent,
                onDismiss = { picking = null },
                onConfirm = { c ->
                    state.edit { if (c == p.slot.default) it.resetColor(p.slot) else it.withColor(p.slot, c) }
                    picking = null
                },
            )

        is Picking.Role -> {
            val default = p.role.default(ui)
            SkColorPickerDialog(
                title = p.role.label.s,
                about = p.role.about.s,
                default = default,
                initial = ui.role(p.role),
                recent = ui.recent,
                onDismiss = { picking = null },
                onConfirm = { c ->
                    state.edit { if (c == default) it.resetRole(p.role) else it.withRole(p.role, c) }
                    picking = null
                },
            )
        }

        null -> Unit
    }
    if (pickingFont) {
        SkFontPickerDialog(
            current = ui.fontId,
            onDismiss = { pickingFont = false },
            onPick = { id ->
                state.edit { it.copy(fontId = id) }
                pickingFont = false
            },
            onImport = {
                pickingFont = false
                importFont()
            },
            onDelete = { id ->
                SkFonts.delete(id)
                SkFonts.invalidate()
                if (ui.fontId == id) state.edit { it.copy(fontId = "") }
                pickingFont = false
            },
        )
    }
    if (pickingLanguage) {
        SkLanguageDialog(
            current = language,
            system = followsSystem,
            onPick = { code ->
                pickingLanguage = false
                followsSystem = code == null
                if (code != null) language = code
                scope.launch { SkLanguage.set(dataStore, code) }
            },
            onDismiss = { pickingLanguage = false },
        )
    }
    confirm?.let { c ->
        SkAlertDialog(
            onDismissRequest = { confirm = null },
            title = { Text(c.title, fontWeight = FontWeight.Bold, color = ui.r(SkRole.DLG_TITLE)) },
            text = { Text(c.message, color = ui.r(SkRole.DLG_TEXT)) },
            confirmButton = {
                SkPill(c.action, main = true, destructive = true) {
                    c.run()
                    confirm = null
                }
            },
            dismissButton = { SkPill(sk("Cancel", "キャンセル").s) { confirm = null } },
        )
    }
}

/**
 * The panel is drawn over a scrim so the page beneath does not take taps, and centred rather than
 * anchored — it is a dialog in everything but the platform window.
 */
@Composable
private fun SkExportImportPanelHost(
    onDismiss: () -> Unit,
    onFinished: () -> Unit,
) {
    val ui = LocalOngakuUi.current
    Box(
        Modifier
            .fillMaxSize()
            .background(ui.c(ColorSlot.BG).copy(alpha = 0.86f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        // Swallow taps that land on the panel itself rather than the scrim behind it.
        Box(Modifier.clickable(enabled = false) {}) {
            SkExportImportPanel(onDismiss = onDismiss, onFinished = onFinished)
        }
    }
}

// ---- structure ---------------------------------------------------------------------------------

@Composable
private fun SkTopBar(
    title: String,
    onBack: () -> Unit,
) {
    val ui = LocalOngakuUi.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            SimpIcons.ArrowBackIosNew,
            null,
            Modifier.size(ui.iconSizeDp.dp).clickable(onClick = onBack),
            tint = ui.c(ColorSlot.ACCENT),
        )
        Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = ui.c(ColorSlot.TEXT), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** How far the text of a row starts after its icon: the icon, and half of it again. */
@Composable
private fun gutter(fontSize: TextUnit = LabelSize): Dp = skIconSide(fontSize) * 1.5f

/**
 * A label with its icon: the icon as tall as the label's line and never under 18 dp, centred on the
 * label's FIRST line, so a label that wraps keeps its icon beside its first words.
 */
@Composable
private fun IconLabel(
    icon: ImageVector,
    tint: Color,
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = LabelSize,
    bold: Boolean = false,
) {
    val side = skIconSide(fontSize)
    val line = with(LocalDensity.current) { (fontSize * 1.45f).toDp() }
    Row(modifier, verticalAlignment = Alignment.Top) {
        Box(Modifier.size(side, if (line > side) line else side), contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(side), tint = tint)
        }
        Spacer(Modifier.width(side / 2))
        Text(text, fontSize = fontSize, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, color = color)
    }
}

/**
 * A top-level heading: its icon in the section's colour at the left, the title bold and underlined
 * only as wide as its own words, › when folded and ⌄ when open. The thin line above it stays whether
 * the section is folded or open.
 */
@Composable
private fun SectionHeading(
    section: SkSection,
    open: Boolean,
    onToggle: () -> Unit,
) {
    val ui = LocalOngakuUi.current
    val ink = ui.r(SkRole.PAGE_HEADING)
    val size = 17.sp
    Column(Modifier.fillMaxWidth().skFound(SK_FOUND_HEADING)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(ui.r(SkRole.PAGE_DIVIDER)))
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(horizontal = Edge, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val side = skIconSide(size)
            Icon(section.icon(), null, Modifier.size(side), tint = ui.sectionColor(section.kind))
            Spacer(Modifier.width(side / 2))
            // Max, not Min: with Min a Japanese title, which may break after every character, is
            // measured at its narrowest wrap and shrinks to one character.
            Column(Modifier.width(IntrinsicSize.Max)) {
                Text(section.title.s, fontSize = size, fontWeight = FontWeight.Bold, color = ink, maxLines = 1)
                Box(Modifier.fillMaxWidth().height(2.dp).background(ink))
            }
            Spacer(Modifier.weight(1f))
            Icon(if (open) SkGlyphs.ChevronDown else SkGlyphs.Chevron, null, Modifier.size(18.dp), tint = ink)
        }
    }
}

/**
 * The index: a wrapping grid of small outlined chips, one for every section, each as wide as its
 * icon and label. A tap unfolds the section and scrolls to it. A long-press lifts the chip; the
 * others reorder live under the finger, and the sections follow on drop.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun ChipIndex(
    sections: List<SkSection>,
    onJump: (String) -> Unit,
    onReorder: (List<String>) -> Unit,
) {
    val ui = LocalOngakuUi.current
    val incoming = sections.map { it.id }
    var order by remember { mutableStateOf(incoming) }
    var dragging by remember { mutableStateOf<String?>(null) }
    // All three in root coordinates: the finger, where in the chip it took hold, and the place the
    // lifted chip holds in the grid — the chip is drawn at the finger, away from that place.
    var pointer by remember { mutableStateOf(Offset.Zero) }
    var grab by remember { mutableStateOf(Offset.Zero) }
    var slot by remember { mutableStateOf(Offset.Zero) }
    val bounds = remember { HashMap<String, Rect>() }
    LaunchedEffect(incoming) { if (dragging == null) order = incoming }
    val chipSize = 12.sp
    val side = with(LocalDensity.current) { (chipSize * 1.25f).toDp() }

    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Edge, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        order.forEach { id ->
            val section = SkSection.byId(id) ?: return@forEach
            key(id) {
                val lifted = dragging == id
                // The outer box is the chip's place in the grid and takes the touches; the chip
                // inside it is what floats.
                Box(
                    Modifier
                        .zIndex(if (lifted) 1f else 0f)
                        .onGloballyPositioned {
                            val rect = it.boundsInRoot()
                            bounds[id] = rect
                            if (dragging == id) slot = rect.topLeft
                        }.pointerInput(id) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val held = awaitLongPressOrCancellation(down.id)
                                if (held == null) {
                                    // Let go before the long-press: a tap, unless the finger
                                    // wandered off (the page scrolled instead).
                                    val up = currentEvent.changes.firstOrNull { it.id == down.id }
                                    if (up != null && !up.pressed && (up.position - down.position).getDistance() < viewConfiguration.touchSlop) {
                                        onJump(id)
                                    }
                                } else {
                                    val place = bounds[id]?.topLeft ?: Offset.Zero
                                    slot = place
                                    grab = held.position
                                    pointer = place + held.position
                                    dragging = id
                                    drag(held.id) { change ->
                                        pointer += change.positionChange()
                                        change.consume()
                                        order = reordered(order, id, pointer, bounds)
                                    }
                                    dragging = null
                                    onReorder(order)
                                }
                            }
                        },
                ) {
                    Row(
                        Modifier
                            .graphicsLayer {
                                if (lifted) {
                                    translationX = pointer.x - grab.x - slot.x
                                    translationY = pointer.y - grab.y - slot.y
                                    scaleX = 1.12f
                                    scaleY = 1.12f
                                }
                            }.clip(CircleShape)
                            .background(ui.c(ColorSlot.BG))
                            .border(if (lifted) 3.dp else 1.25.dp, ui.r(SkRole.PAGE_CHIP_FRAME), CircleShape)
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(section.icon(), null, Modifier.size(side), tint = ui.sectionColor(section.kind))
                        Spacer(Modifier.width(side / 3))
                        Text(
                            section.title.s,
                            fontSize = chipSize,
                            fontWeight = if (lifted) FontWeight.Bold else FontWeight.Normal,
                            color = ui.r(SkRole.PAGE_CHIP_TEXT),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/** The order with [id] moved to the chip the finger has passed, or unchanged while it has passed none. */
private fun reordered(
    order: List<String>,
    id: String,
    at: Offset,
    bounds: Map<String, Rect>,
): List<String> {
    val own = bounds[id] ?: return order
    val target = order.firstOrNull { it != id && bounds[it]?.contains(at) == true } ?: return order
    val from = order.indexOf(id)
    val to = order.indexOf(target)
    val there = bounds.getValue(target)
    val passed =
        if (to > from) {
            at.y > own.bottom || at.x >= there.center.x
        } else {
            at.y < own.top || at.x <= there.center.x
        }
    if (!passed) return order
    return order.toMutableList().apply {
        removeAt(from)
        add(to, id)
    }
}

/** A sub-heading inside a section: bold, underlined as wide as its text. */
@Composable
private fun GroupLabel(title: String) {
    val ui = LocalOngakuUi.current
    Column(Modifier.padding(start = Edge + 6.dp, top = 8.dp, bottom = 2.dp).width(IntrinsicSize.Max)) {
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ui.c(ColorSlot.TEXT), maxLines = 1)
        Box(Modifier.fillMaxWidth().height(1.dp).background(ui.c(ColorSlot.TEXT)))
    }
}

/** The block of a row that carries an explanation: a thin dim-gold bar down its whole left edge. */
@Composable
private fun Ruled(
    found: String,
    ruled: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val ui = LocalOngakuUi.current
    Row(
        Modifier
            .fillMaxWidth()
            .skFound(found)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(start = Edge + 6.dp, end = Edge, top = ui.rowPaddingDp.dp, bottom = ui.rowPaddingDp.dp),
    ) {
        val rule = ui.r(SkRole.LIST_RULE)
        Box(
            Modifier
                .weight(1f)
                .then(
                    if (ruled) {
                        Modifier.drawBehind { drawRect(rule, Offset.Zero, Size(2.dp.toPx(), size.height)) }.padding(start = 12.dp)
                    } else {
                        Modifier
                    },
                ),
        ) { content() }
    }
}

/**
 * A row that opens something or runs something: an outlined pill as wide as its label, its icon
 * inside, the explanation beneath in dim gold, lined up with the label.
 */
@Composable
private fun PillRow(
    icon: ImageVector,
    role: SkIconRole,
    label: String,
    note: String?,
    main: Boolean = false,
    opens: Boolean = false,
    destructive: Boolean = false,
    warn: Boolean = false,
    ruled: Boolean = true,
    found: String = label,
    onClick: () -> Unit,
) {
    val ui = LocalOngakuUi.current
    Ruled(found, ruled) {
        Column(Modifier.padding(vertical = 3.dp)) {
            SkPill(label, main = main, destructive = destructive, icon = icon, iconTint = ui.r(role.role), opens = opens, fontSize = LabelSize, onClick = onClick)
            if (note != null) {
                Text(
                    note,
                    Modifier.padding(start = 18.dp + gutter(), top = 3.dp),
                    fontSize = NoteSize,
                    color = if (warn) ui.c(ColorSlot.WARN) else ui.r(SkRole.LIST_SUBTITLE),
                )
            }
        }
    }
}

/** A switch with its explanation: bold label, dim-gold description, the left rule, the outlined switch. */
@Composable
private fun SwitchRow(
    icon: ImageVector,
    role: SkIconRole,
    label: String,
    note: String,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit,
) {
    val ui = LocalOngakuUi.current
    val fade = if (enabled) 1f else 0.38f
    Ruled(label, onClick = if (enabled) ({ onChange(!checked) }) else null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                IconLabel(icon, ui.r(role.role).copy(alpha = fade), label, ui.r(SkRole.LIST_TITLE).copy(alpha = fade), bold = true)
                Text(note, Modifier.padding(start = gutter()), fontSize = NoteSize, color = ui.r(SkRole.LIST_SUBTITLE).copy(alpha = fade))
            }
            Spacer(Modifier.width(10.dp))
            SkSwitch(checked, null, enabled = enabled)
        }
    }
}

/** A line that only tells something: bold label, its value beneath. */
@Composable
private fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    warn: Boolean = false,
) {
    val ui = LocalOngakuUi.current
    Ruled(label) {
        Column {
            IconLabel(icon, ui.r(SkRole.ICON_VIEW), label, ui.r(SkRole.LIST_TITLE), bold = true)
            Text(value, Modifier.padding(start = gutter()), fontSize = NoteSize, color = if (warn) ui.c(ColorSlot.WARN) else ui.r(SkRole.LIST_SUBTITLE))
        }
    }
}

/** A plain control row whose value opens a picker. */
@Composable
private fun ValueRow(
    icon: ImageVector,
    label: String,
    value: String,
    family: FontFamily?,
    onClick: () -> Unit,
) {
    val ui = LocalOngakuUi.current
    Row(
        Modifier.fillMaxWidth().skFound(label).clickable(onClick = onClick).padding(start = Edge + 6.dp, end = Edge, top = ui.rowPaddingDp.dp, bottom = ui.rowPaddingDp.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconLabel(icon, ui.r(SkRole.ICON_MESSAGE), label, ui.r(SkRole.LIST_TITLE), Modifier.weight(1f))
        Text(value, fontFamily = family ?: FontFamily.Default, fontSize = 14.sp, color = ui.c(ColorSlot.ACCENT), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.width(6.dp))
        Icon(SkGlyphs.Chevron, null, Modifier.size(14.dp), tint = ui.c(ColorSlot.ACCENT))
    }
}

/** One colour: its label and what it paints, the swatch, and ↺ once it has been set. */
@Composable
private fun SwatchRow(
    icon: ImageVector,
    label: String,
    about: String,
    value: SkRgba,
    isSet: Boolean,
    onReset: () -> Unit,
    onClick: () -> Unit,
) {
    val ui = LocalOngakuUi.current
    Row(
        Modifier.fillMaxWidth().skFound(label).clickable(onClick = onClick).padding(start = Edge + 6.dp, end = Edge, top = ui.rowPaddingDp.dp, bottom = ui.rowPaddingDp.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            IconLabel(icon, value.toColor().copy(alpha = 1f), label, ui.r(SkRole.LIST_TITLE))
            Text("$about  ·  ${value.hex()}", Modifier.padding(start = gutter()), fontSize = 11.sp, color = ui.r(SkRole.LIST_SUBTITLE))
        }
        if (isSet) {
            Icon(SkGlyphs.Reset, sk("Default", "既定").s, Modifier.size(30.dp).clip(CircleShape).clickable(onClick = onReset).padding(5.dp), tint = ui.r(SkRole.ICON_CONNECT))
            Spacer(Modifier.width(6.dp))
        }
        val shape = RoundedCornerShape(6.dp)
        Box(Modifier.size(28.dp).clip(shape).background(value.toColor()).border(1.dp, ui.c(ColorSlot.BORDER), shape))
    }
}

@Composable
private fun SlotRow(
    slot: ColorSlot,
    ui: OngakuUi,
    onClick: () -> Unit,
) {
    val state: OngakuUiState = koinInject()
    SwatchRow(SkGlyphs.Frame, slot.title.s, slot.note.s, ui.color(slot), slot.id in ui.colors, onReset = { state.edit { it.resetColor(slot) } }, onClick = onClick)
}

/** Every item role of a section, each as a swatch row. */
@Composable
private fun RoleRows(
    section: SkSection,
    ui: OngakuUi,
    state: OngakuUiState,
    onPick: (SkRole) -> Unit,
) {
    SkRole.of(section).forEach { role ->
        SwatchRow(SkGlyphs.Frame, role.label.s, role.about.s, ui.role(role), role.id in ui.roles, onReset = { state.edit { it.resetRole(role) } }) { onPick(role) }
    }
}

@Composable
private fun SliderRow(
    icon: ImageVector,
    label: String,
    value: Int,
    valueLabel: String,
    range: ClosedFloatingPointRange<Float>,
    step: Int = 1,
    onChange: (Int) -> Unit,
) {
    val ui = LocalOngakuUi.current
    Column(Modifier.fillMaxWidth().skFound(label).padding(start = Edge + 6.dp, end = Edge, top = ui.rowPaddingDp.dp, bottom = ui.rowPaddingDp.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconLabel(icon, ui.r(SkRole.ICON_VIEW), label, ui.r(SkRole.LIST_TITLE), Modifier.weight(1f))
            Text(valueLabel, fontSize = 13.sp, color = ui.c(ColorSlot.ACCENT))
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { v -> onChange(((v / step).roundToInt() * step).coerceIn(range.start.toInt(), range.endInclusive.toInt())) },
            valueRange = range,
            modifier = Modifier.height(30.dp),
        )
    }
}

/** The token row: the value abbreviated, a tap copies it, and Regenerate replaces it. */
@Composable
private fun TokenRow(
    token: String,
    enabled: Boolean,
    onCopy: () -> Unit,
    onRegenerate: () -> Unit,
) {
    val ui = LocalOngakuUi.current
    val fade = if (enabled) 1f else 0.38f
    Ruled(sk("Token", "トークン").s, onClick = if (enabled) onCopy else null) {
        Column {
            IconLabel(SimpIcons.ContentCopy, ui.r(SkRole.ICON_SHARE).copy(alpha = fade), sk("Token", "トークン").s, ui.r(SkRole.LIST_TITLE).copy(alpha = fade), bold = true)
            Text(
                if (enabled) {
                    "${SkAutomation.abbreviated(token)}  ·  " + sk("tap to copy", "タップでコピー").s
                } else {
                    sk("Turn automation on to use the token", "トークンを使うには自動書き出しをオンにしてください").s
                },
                Modifier.padding(start = gutter()),
                fontSize = NoteSize,
                fontFamily = FontFamily.Monospace,
                color = ui.r(SkRole.LIST_SUBTITLE).copy(alpha = fade),
            )
            Spacer(Modifier.height(4.dp))
            SkPill(sk("Regenerate", "作り直す").s, enabled = enabled, destructive = true, icon = SimpIcons.Refresh, onClick = onRegenerate)
        }
    }
}

// ---- live previews -----------------------------------------------------------------------------

@Composable
private fun PreviewFrame(content: @Composable () -> Unit) {
    val ui = LocalOngakuUi.current
    val shape = RoundedCornerShape(ui.cornerRadiusDp.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = Edge + 6.dp, end = Edge, top = 4.dp, bottom = 6.dp)
            .clip(shape)
            .background(ui.c(ColorSlot.SURFACE))
            .border(ui.borderWidthDp.dp, ui.c(ColorSlot.BORDER), shape)
            .padding(10.dp),
    ) { content() }
}

@Composable
private fun ColorPreview() {
    val ui = LocalOngakuUi.current
    PreviewFrame {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(sk("Song title", "曲名").s, fontSize = 15.sp, color = ui.c(ColorSlot.TEXT))
            Text(sk("Artist · Album · 3:41", "アーティスト · アルバム · 3:41").s, fontSize = 12.sp, color = ui.c(ColorSlot.TEXT_DIM))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(SimpIcons.Favorite, null, Modifier.size(14.dp), tint = ui.c(ColorSlot.FAVOURITE))
                Text(sk("Accent", "強調").s, fontSize = 12.sp, color = ui.c(ColorSlot.ACCENT))
                Text(sk("Disabled", "無効").s, fontSize = 12.sp, color = ui.c(ColorSlot.TEXT_DISABLED))
                Text(sk("Warning", "警告").s, fontSize = 12.sp, color = ui.c(ColorSlot.WARN))
            }
            // The seek bar, so the player colours are visible where they actually land.
            Box(Modifier.fillMaxWidth().height(4.dp).background(ui.c(ColorSlot.PROGRESS_TRACK))) {
                Box(Modifier.fillMaxWidth(0.45f).height(4.dp).background(ui.c(ColorSlot.PROGRESS)))
            }
            Text(sk("Lyric line being sung", "歌っている行の歌詞").s, fontSize = 12.sp, color = ui.c(ColorSlot.LYRIC_ACTIVE))
        }
    }
}

@Composable
private fun TypePreview() {
    val ui = LocalOngakuUi.current
    val family = SkFonts.family(ui.fontId) ?: FontFamily.Default
    val s = ui.fontScalePct / 100f
    PreviewFrame {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("白い熊 音楽乙", fontFamily = family, fontSize = (19 * s).sp, fontWeight = FontWeight(ui.titleWeight), color = ui.c(ColorSlot.TEXT))
            Text(sk("Now playing — a song, an artist, an album.", "再生中 — 曲、アーティスト、アルバム。").s, fontFamily = family, fontSize = (14 * s).sp, fontWeight = FontWeight(ui.fontWeight), color = ui.c(ColorSlot.TEXT))
            Text("0123456789  ·  the quick brown fox", fontFamily = family, fontSize = (11 * s).sp, fontWeight = FontWeight(ui.fontWeight), color = ui.c(ColorSlot.TEXT_DIM))
        }
    }
}

@Composable
private fun ShapePreview() {
    val ui = LocalOngakuUi.current
    val shape = RoundedCornerShape(ui.cornerRadiusDp.dp)
    PreviewFrame {
        Box(
            Modifier.height(34.dp).fillMaxWidth().clip(shape).background(ui.c(ColorSlot.BG)).border(ui.borderWidthDp.dp, ui.c(ColorSlot.BORDER), shape),
            contentAlignment = Alignment.Center,
        ) { Text(sk("A framed panel", "枠付きの面").s, fontSize = 12.sp, color = ui.c(ColorSlot.TEXT)) }
    }
}

@Composable
private fun IconPreview() {
    val ui = LocalOngakuUi.current
    PreviewFrame {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf(SimpIcons.Home, SimpIcons.Search, SimpIcons.Favorite, SimpIcons.Settings).forEach { icon ->
                Icon(icon, null, Modifier.size(ui.iconSizeDp.dp), tint = ui.c(ColorSlot.ACCENT))
            }
        }
    }
}

// ---- labels ------------------------------------------------------------------------------------

private fun weightLabel(w: Int) = weightText(w).s

internal fun weightText(w: Int): SkText =
    when (w) {
        100 -> sk("100 Thin", "100 極細")
        200 -> sk("200 Extra light", "200 特細")
        300 -> sk("300 Light", "300 細")
        400 -> sk("400 Regular", "400 標準")
        500 -> sk("500 Medium", "500 中")
        600 -> sk("600 Semi bold", "600 中太")
        700 -> sk("700 Bold", "700 太")
        800 -> sk("800 Extra bold", "800 特太")
        else -> sk("900 Black", "900 極太")
    }

private fun quarterLabel(q: Int): String = "${q / 4}" + listOf("", ".25", ".5", ".75")[q % 4] + " dp"

/** The filter parts in the colours and measures below: the field, a chip, a token, the fold button, a share bar. */
@Composable
private fun FilterPreview() {
    val ui = LocalOngakuUi.current
    var query by remember { mutableStateOf("") }
    var chosen by remember { mutableStateOf<String?>("w") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SkFilterSearch(query, { query = it }, sk("Search", "検索").s, found = 12, total = 340, anyOn = true)
        SkShareBar(
            listOf(
                SkShare("i", sk("Info", "情報").s, SimpIcons.Info, ui.r(SkRole.FILTER_INFO), 280),
                SkShare("w", sk("Warning", "警告").s, SimpIcons.Notifications, ui.r(SkRole.FILTER_WARN), 48),
                SkShare("e", sk("Error", "エラー").s, SimpIcons.Error, ui.r(SkRole.FILTER_ERROR), 12),
            ),
            chosen,
            { chosen = it },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            SkFilterPill(sk("Warning", "警告").s, SimpIcons.Notifications, ui.r(SkRole.FILTER_WARN), on = true, onClose = {})
            SkFilterPill(sk("Title", "題名").s, SimpIcons.Sort, ui.r(SkRole.FILTER_BASE), on = false, count = 7)
            Spacer(Modifier.weight(1f))
            SkFoldButton(open = false, badge = 1, onClick = {})
        }
    }
}

internal val NO_BORDERS = sk("0 dp — no borders", "0 dp — 線なし")
internal val SQUARE_CORNERS = sk("0 dp — square", "0 dp — 直角")

private fun borderLabel(dp: Int) = if (dp == 0) NO_BORDERS.s else "$dp dp"

private fun cornerLabel(dp: Int) = if (dp == 0) SQUARE_CORNERS.s else "$dp dp"

fun skHumanSize(bytes: Long): String =
    when {
        bytes >= 1_000_000_000 -> "${(bytes / 1e8).roundToInt() / 10.0} GB"
        bytes >= 1_000_000 -> "${(bytes / 1e5).roundToInt() / 10.0} MB"
        bytes >= 1_000 -> "${(bytes / 1e3).roundToInt()} kB"
        else -> "$bytes B"
    }
