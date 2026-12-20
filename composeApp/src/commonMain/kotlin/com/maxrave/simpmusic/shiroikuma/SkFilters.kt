package com.maxrave.simpmusic.shiroikuma

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.maxrave.simpmusic.ui.icon.Close
import com.maxrave.simpmusic.ui.icon.Search
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.navigation.destination.home.OngakuUiDestination
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

/*
 * The family's filter look (black-yellow-theme skill, “Filters”, settled 2026-12-15), as one set of
 * parts every screen of the fork takes what it needs from:
 *
 *   SkFilterSearch    the search field, always visible, with “found / total”, a ✕ that clears every
 *                     filter, and room for the screen's ⋮;
 *   SkShareBar        the thin bar of exclusive states, each as wide as its share;
 *   SkFilterRow       the tokens of what is on (or the pinned chips while nothing is), and the fold
 *                     button with its badge;
 *   SkFilterFoldUnder the panel the fold button opens in place, one line per group.
 *
 * A part without a meaning on a screen is left out. Open state, size, order and pins are kept per
 * screen in [OngakuUi.filterScreens], so they travel in the UI page's export.
 */

// ---- what is kept per screen -----------------------------------------------------------------------

@Serializable
@Immutable
data class SkFilterPrefs(
    /** The fold-under is open. It stays open until it is folded, also across a restart. */
    val open: Boolean = false,
    /** “All”: every group wraps so every chip is in view. Off: one line per group. */
    val wrap: Boolean = false,
    /** The free groups in the order they were dragged into. */
    val groupOrder: List<String> = emptyList(),
    /** Per group, its chips in the order they were dragged into. */
    val chipOrder: Map<String, List<String>> = emptyMap(),
    /** `group/chip` of the chips pinned in the row, in their order; null is the screen's default. */
    val pins: List<String>? = null,
)

fun OngakuUi.filterPrefs(screen: String): SkFilterPrefs = filterScreens[screen] ?: SkFilterPrefs()

fun OngakuUi.withFilterPrefs(
    screen: String,
    block: (SkFilterPrefs) -> SkFilterPrefs,
): OngakuUi = copy(filterScreens = filterScreens + (screen to block(filterPrefs(screen))))

/** “Reset filter order” in Maintenance: order and pins back to each screen's default; open state and size stay. */
fun OngakuUi.resetFilterOrder(): OngakuUi =
    copy(filterScreens = filterScreens.mapValues { (_, p) -> p.copy(groupOrder = emptyList(), chipOrder = emptyMap(), pins = null) })

// ---- what a screen hands in ------------------------------------------------------------------------

/** Where a group may stand: “State” is always first and “Sort by” always last; the rest are dragged. */
enum class SkGroupPlace { STATE, FREE, SORT }

@Immutable
class SkFilterChip(
    val id: String,
    val label: String,
    val icon: ImageVector?,
    val color: Color,
    val on: Boolean,
    val count: Int? = null,
    /** What it does, said when the chip is held and let go. */
    val about: String? = null,
    val onTap: () -> Unit,
)

@Immutable
class SkFilterGroup(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val chips: List<SkFilterChip>,
    val place: SkGroupPlace = SkGroupPlace.FREE,
    /**
     * For a group of which exactly one chip is chosen: the chip that means “no filter” — “All”, the
     * default order. It is never a token, and a token of the group goes back to it. Null: the chips
     * are switches, each on or off by itself.
     */
    val neutral: String? = null,
)

private fun pinKey(
    group: SkFilterGroup,
    chip: SkFilterChip,
) = "${group.id}/${chip.id}"

/** [items] in the [stored] order; items it does not name keep their default place. */
private fun <T : Any> arrange(
    items: List<T>,
    id: (T) -> String,
    stored: List<String>?,
): List<T> {
    if (stored.isNullOrEmpty()) return items
    val byId = items.associateBy(id)
    val known = stored.mapNotNull { byId[it] }.distinct().toMutableList()
    items.forEachIndexed { index, item -> if (item !in known) known.add(index.coerceAtMost(known.size), item) }
    return known
}

/** The groups as shown: “State” first, “Sort by” last, chips in their dragged order, “All” first. */
fun skArrangeGroups(
    groups: List<SkFilterGroup>,
    prefs: SkFilterPrefs,
): List<SkFilterGroup> {
    val free = arrange(groups.filter { it.place == SkGroupPlace.FREE }, { it.id }, prefs.groupOrder)
    return (groups.filter { it.place == SkGroupPlace.STATE } + free + groups.filter { it.place == SkGroupPlace.SORT }).map { g ->
        var chips = arrange(g.chips, { it.id }, prefs.chipOrder[g.id])
        if (g.place == SkGroupPlace.STATE && g.neutral != null) {
            chips = chips.filter { it.id == g.neutral } + chips.filter { it.id != g.neutral }
        }
        SkFilterGroup(g.id, g.title, g.icon, g.color, chips, g.place, g.neutral)
    }
}

/** One thing that is on, as the row shows it. */
@Immutable
class SkFilterToken(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val onRemove: () -> Unit,
)

/** Only what is on: the chosen state first, then the switches, then a sort order that is not the default. */
fun skTokens(groups: List<SkFilterGroup>): List<SkFilterToken> =
    skArrangeGroups(groups, SkFilterPrefs()).flatMap { g ->
        val neutral = g.chips.firstOrNull { it.id == g.neutral }
        g.chips.filter { it.on && it.id != g.neutral }.map { c ->
            SkFilterToken(pinKey(g, c), c.label, c.icon ?: g.icon, c.color, onRemove = neutral?.onTap ?: c.onTap)
        }
    }

// ---- the family's strings --------------------------------------------------------------------------

object SkFilterText {
    val all = sk("All", "すべて")
    val showAll = sk("All", "すべて表示")
    val less = sk("Less", "表示を減らす")
    val clear = sk("Clear", "解除")
    val help = sk("Tap to choose · hold for what it does · carry to move, up into the row to pin", "タップで選択・長押しで説明・運ぶと並べ替え、上の行へ運ぶと固定")
    val helpCarry = sk("Let go above this panel to pin it in the row", "この欄より上で離すと、行に固定します")
    val pinned = sk("Pinned in the row.", "行に固定されています。")
    val howTo =
        sk(
            "Hold and carry it to move it within its group. Carried up into the row above, it is pinned there and shown while no filter is on; carried back down, it is unpinned.",
            "長押しして運ぶと、同じまとまりの中で並べ替えられます。上の行へ運ぶと固定され、絞り込みが何も有効でない間そこに表示されます。下へ戻すと固定が外れます。",
        )
    val howToPinned =
        sk(
            "A tap switches it on. Hold and carry it to move it among the pinned filters; carried down out of the row, it is unpinned.",
            "タップで有効になります。長押しして運ぶと、固定した絞り込みの中で並べ替えられます。行の下へ運ぶと固定が外れます。",
        )
    val fixed = sk("It stays first in its group.", "このまとまりの先頭に固定されています。")
    val settings = sk("Filter settings", "絞り込みの設定")
    val close = sk("Close", "閉じる")
    val clearAll = sk("Clear every filter", "すべての絞り込みを解除")
    val clearText = sk("Clear the text", "文字を消す")
}

// ---- small parts -----------------------------------------------------------------------------------

private val Int.q get() = (this / 4f).dp

/** The soft glow of a chosen filter, drawn round it. The glow is allowed on filters and only there. */
@Composable
fun Modifier.skGlow(
    color: Color,
    on: Boolean,
): Modifier {
    val pct = LocalOngakuUi.current.filterGlowPct
    if (!on || pct <= 0) return this
    val strength = pct / 100f
    return drawBehind {
        val steps = 5
        for (i in steps downTo 1) {
            val s = (i * 1.6f).dp.toPx()
            drawRoundRect(
                color = color.copy(alpha = strength * 0.16f),
                topLeft = Offset(-s, -s),
                size = Size(size.width + 2 * s, size.height + 2 * s),
                cornerRadius = CornerRadius(size.height / 2 + s),
            )
        }
    }
}

/** A filter chip or token: never filled. On = the thick frame in its colour, bold, and the glow. */
@Composable
fun SkFilterPill(
    label: String,
    icon: ImageVector?,
    color: Color,
    on: Boolean,
    modifier: Modifier = Modifier,
    count: Int? = null,
    onClose: (() -> Unit)? = null,
    iconTurn: Float = 0f,
) {
    val ui = LocalOngakuUi.current
    Row(
        modifier
            .skGlow(color, on)
            .clip(CircleShape)
            .background(ui.c(ColorSlot.BG))
            .border(if (on) ui.filterOnQ.q else ui.filterOffQ.q, color, CircleShape)
            .padding(start = 10.dp, end = if (onClose != null) 4.dp else 12.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(16.dp).rotate(iconTurn), tint = color)
            Spacer(Modifier.width(5.dp))
        }
        Text(label, fontSize = 13.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, color = ui.r(SkRole.FILTER_TEXT), maxLines = 1)
        if (count != null) {
            Spacer(Modifier.width(5.dp))
            Text(count.toString(), fontSize = 12.sp, color = ui.r(SkRole.FILTER_TOTAL), maxLines = 1)
        }
        if (onClose != null) {
            Spacer(Modifier.width(3.dp))
            Icon(
                SimpIcons.Close,
                SkFilterText.clear.s,
                Modifier.size(22.dp).clip(CircleShape).clickable(onClick = onClose).padding(3.dp),
                tint = color,
            )
        }
    }
}

/** The fold button: round, a chevron down while folded and up while open, and the badge. */
@Composable
fun SkFoldButton(
    open: Boolean,
    badge: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ui = LocalOngakuUi.current
    val base = ui.r(SkRole.FILTER_BASE)
    Box(modifier.size(40.dp)) {
        Box(
            Modifier
                .size(38.dp)
                .align(Alignment.Center)
                .skGlow(base, open)
                .clip(CircleShape)
                .background(ui.c(ColorSlot.BG))
                .border(if (open) ui.filterOnQ.q else ui.filterOffQ.q, base, CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(SkGlyphs.ChevronDown, null, Modifier.size(20.dp).rotate(if (open) 180f else 0f), tint = base)
        }
        if (badge > 0) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .size(ui.filterBadgeDp.dp)
                    .clip(CircleShape)
                    .background(ui.r(SkRole.FILTER_BADGE)),
                contentAlignment = Alignment.Center,
            ) {
                Text(badge.toString(), fontSize = (ui.filterBadgeDp * 0.62f).sp, fontWeight = FontWeight.Bold, color = ui.r(SkRole.FILTER_BADGE_TEXT), maxLines = 1)
            }
        }
    }
}

// ---- 1. the search field ---------------------------------------------------------------------------

/**
 * The search field: always visible, never behind a magnifier. At the right the count — found bold,
 * total dim — a small ✕ that clears every filter while something is on, and the screen's ⋮. The
 * field's own ✕ empties the text only.
 */
@Composable
fun SkFilterSearch(
    query: String,
    onQuery: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    found: Int? = null,
    total: Int? = null,
    anyOn: Boolean = false,
    onClearAll: () -> Unit = {},
    menu: (@Composable RowScope.() -> Unit)? = null,
) {
    val ui = LocalOngakuUi.current
    val base = ui.r(SkRole.FILTER_BASE)
    val text = ui.r(SkRole.FILTER_TEXT)
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(shape)
            .background(ui.c(ColorSlot.BG))
            .border(ui.filterOffQ.q, ui.r(SkRole.FILTER_FIELD), shape)
            .padding(start = 12.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(SimpIcons.Search, null, Modifier.size(18.dp), tint = base)
        Spacer(Modifier.width(8.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) Text(hint, fontSize = 14.sp, color = ui.c(ColorSlot.TEXT_DIM), maxLines = 1)
            BasicTextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = TextStyle(fontSize = 14.sp, color = text),
                cursorBrush = SolidColor(base),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                SimpIcons.Close,
                SkFilterText.clearText.s,
                Modifier.size(30.dp).clip(CircleShape).clickable { onQuery("") }.padding(6.dp),
                tint = text,
            )
        }
        if (found != null || total != null) {
            Spacer(Modifier.width(4.dp))
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = ui.r(SkRole.FILTER_COUNT))) { append((found ?: total).toString()) }
                    if (total != null && found != null) {
                        withStyle(SpanStyle(color = ui.r(SkRole.FILTER_TOTAL))) { append(" / $total") }
                    }
                },
                fontSize = 13.sp,
                maxLines = 1,
            )
        }
        if (anyOn) {
            Spacer(Modifier.width(4.dp))
            Icon(
                SimpIcons.Close,
                SkFilterText.clearAll.s,
                Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onClearAll)
                    .padding(4.dp)
                    .border(ui.filterOffQ.q, base, CircleShape)
                    .padding(2.dp),
                tint = base,
            )
        }
        if (menu != null) menu() else Spacer(Modifier.width(6.dp))
    }
}

// ---- 2. the share bar ------------------------------------------------------------------------------

@Immutable
class SkShare(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val count: Int,
)

/**
 * One rounded segment per exclusive state, as wide as its share and never too narrow to hit. A tap
 * chooses that state, a tap on the chosen one goes back to “All”; held, a segment shows a bubble
 * with its icon, name and count.
 */
@Composable
fun SkShareBar(
    shares: List<SkShare>,
    chosen: String?,
    onChoose: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ui = LocalOngakuUi.current
    val total = shares.sumOf { it.count }.coerceAtLeast(1)
    var held by remember { mutableStateOf<String?>(null) }
    Row(modifier.fillMaxWidth().height(26.dp), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
        shares.forEach { share ->
            val isChosen = share.id == chosen
            val bright = chosen == null || isChosen
            val tap by rememberUpdatedState { onChoose(if (isChosen) null else share.id) }
            Box(
                Modifier
                    .weight(share.count.toFloat().coerceAtLeast(total * 0.07f))
                    .height(26.dp)
                    .pointerInput(share.id) {
                        detectTapGestures(
                            onTap = { tap() },
                            onLongPress = { held = share.id },
                            onPress = {
                                tryAwaitRelease()
                                held = null
                            },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                val h = if (isChosen) ui.filterBarDp.dp + 3.dp else ui.filterBarDp.dp
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(h)
                        .skGlow(share.color, isChosen)
                        .clip(RoundedCornerShape(h / 2))
                        .background(share.color.copy(alpha = if (bright) 1f else ui.filterDimPct / 100f)),
                )
                if (held == share.id) {
                    val lift = with(LocalDensity.current) { 44.dp.roundToPx() }
                    Popup(alignment = Alignment.TopCenter, offset = IntOffset(0, -lift)) {
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ui.c(ColorSlot.MENU_BG))
                                .border(ui.filterOffQ.q, share.color, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(share.icon, null, Modifier.size(16.dp), tint = share.color)
                            Spacer(Modifier.width(6.dp))
                            Text(share.label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ui.r(SkRole.FILTER_TEXT))
                            Spacer(Modifier.width(6.dp))
                            Text(share.count.toString(), fontSize = 13.sp, color = ui.r(SkRole.FILTER_TOTAL))
                        }
                    }
                }
            }
        }
    }
}

// ---- dragging, shared by the row and the fold-under ------------------------------------------------

private class SkDrag {
    var lifted by mutableStateOf<String?>(null)
    var pointer by mutableStateOf(Offset.Zero)
    var grab by mutableStateOf(Offset.Zero)
    var slot by mutableStateOf(Offset.Zero)
    val bounds = HashMap<String, Rect>()
}

/**
 * Tap, hold and let go, or hold and carry. Holding a chip that may move vibrates once, when it
 * becomes ready to move; letting it go without carrying it asks what it does ([onExplain]).
 */
@Composable
private fun Modifier.skCarry(
    id: String,
    d: SkDrag,
    movable: Boolean,
    onTap: () -> Unit,
    onExplain: () -> Unit,
    onMove: (Offset) -> Unit = {},
    onDrop: (Offset) -> Unit = {},
): Modifier {
    val haptic = LocalHapticFeedback.current
    val tap by rememberUpdatedState(onTap)
    val explain by rememberUpdatedState(onExplain)
    val move by rememberUpdatedState(onMove)
    val drop by rememberUpdatedState(onDrop)
    val lifted = d.lifted == id
    return this
        .zIndex(if (lifted) 1f else 0f)
        .onGloballyPositioned {
            val rect = it.boundsInRoot()
            d.bounds[id] = rect
            if (d.lifted == id) d.slot = rect.topLeft
        }.pointerInput(id, movable) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val held = awaitLongPressOrCancellation(down.id)
                if (held == null) {
                    val up = currentEvent.changes.firstOrNull { it.id == down.id }
                    if (up != null && !up.pressed && (up.position - down.position).getDistance() < viewConfiguration.touchSlop) tap()
                } else {
                    val place = d.bounds[id]?.topLeft ?: Offset.Zero
                    d.slot = place
                    d.grab = held.position
                    d.pointer = place + held.position
                    val start = d.pointer
                    if (movable) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        d.lifted = id
                    }
                    var carried = false
                    drag(held.id) { change ->
                        d.pointer += change.positionChange()
                        change.consume()
                        if ((d.pointer - start).getDistance() > viewConfiguration.touchSlop) carried = true
                        if (movable && carried) move(d.pointer)
                    }
                    d.lifted = null
                    if (movable && carried) drop(d.pointer) else explain()
                }
            }
        }.graphicsLayer {
            if (lifted) {
                translationX = d.pointer.x - d.grab.x - d.slot.x
                translationY = d.pointer.y - d.grab.y - d.slot.y
                scaleX = 1.1f
                scaleY = 1.1f
            }
        }
}

/** [order] with [id] moved to the chip the finger has passed, or unchanged while it has passed none. */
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
    val passed = if (to > from) at.y > own.bottom || at.x >= there.center.x else at.y < own.top || at.x <= there.center.x
    if (!passed) return order
    return order.toMutableList().apply {
        removeAt(from)
        add(to, id)
    }
}

/** What a held chip says: its own words, how it moves, and the way to the filter settings. */
@Composable
private fun SkFilterExplain(
    chip: SkFilterChip,
    how: String,
    navController: NavController?,
    onDismiss: () -> Unit,
) {
    val ui = LocalOngakuUi.current
    val state: OngakuUiState = koinInject()
    SkAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(chip.label, fontWeight = FontWeight.Bold, color = ui.r(SkRole.DLG_TITLE)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                chip.about?.let { Text(it, color = ui.r(SkRole.DLG_TEXT)) }
                Text(how, color = ui.r(SkRole.DLG_TEXT))
            }
        },
        confirmButton = {
            if (navController != null) {
                SkPill(SkFilterText.settings.s, main = true, opens = true) {
                    onDismiss()
                    state.edit { if (SkSection.FILTERS.id in it.sectionsOpen) it else it.copy(sectionsOpen = it.sectionsOpen + SkSection.FILTERS.id) }
                    navController.navigate(OngakuUiDestination)
                }
            }
        },
        dismissButton = { SkPill(SkFilterText.close.s, onClick = onDismiss) },
    )
}

// ---- 3. the filter row -----------------------------------------------------------------------------

/**
 * One line: [leading] (族, where a screen lists apps), then only what is on as tokens — or, while
 * nothing is, the pinned chips — scrolling sideways, then [trailing] and the fold button.
 */
@Composable
fun SkFilterRow(
    screen: String,
    groups: List<SkFilterGroup>,
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    defaultPins: List<String> = emptyList(),
    leading: (@Composable RowScope.() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val ui = LocalOngakuUi.current
    val state: OngakuUiState = koinInject()
    val prefs = ui.filterPrefs(screen)
    val tokens = skTokens(groups)
    val arranged = skArrangeGroups(groups, prefs)
    val chipsByKey = arranged.flatMap { g -> g.chips.map { pinKey(g, it) to (g to it) } }.toMap()
    val storedPins = (prefs.pins ?: defaultPins).filter { it in chipsByKey }
    var pins by remember(storedPins) { mutableStateOf(storedPins) }
    val d = remember { SkDrag() }
    var rowBottom by remember { mutableStateOf(0f) }
    var explain by remember { mutableStateOf<SkFilterChip?>(null) }

    Row(
        modifier.fillMaxWidth().onGloballyPositioned { rowBottom = it.boundsInRoot().bottom },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke(this)
        Row(
            Modifier.weight(1f).horizontalScroll(rememberScrollState()).padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (tokens.isNotEmpty()) {
                tokens.forEach { t -> SkFilterPill(t.label, t.icon, t.color, on = true, onClose = t.onRemove) }
            } else {
                pins.forEach { key ->
                    val (g, c) = chipsByKey[key] ?: return@forEach
                    SkFilterPill(
                        c.label,
                        c.icon ?: g.icon,
                        c.color,
                        on = false,
                        modifier =
                            Modifier.skCarry(
                                id = key,
                                d = d,
                                movable = true,
                                onTap = c.onTap,
                                onExplain = { explain = c },
                                onMove = { at -> pins = reordered(pins, key, at, d.bounds) },
                                onDrop = { at ->
                                    val next = if (at.y > rowBottom) pins - key else pins
                                    pins = next
                                    state.edit { it.withFilterPrefs(screen) { p -> p.copy(pins = next) } }
                                },
                            ),
                    )
                }
            }
        }
        trailing?.invoke(this)
        if (groups.isNotEmpty()) {
            SkFoldButton(
                open = prefs.open,
                badge = tokens.size,
                onClick = { state.edit { it.withFilterPrefs(screen) { p -> p.copy(open = !p.open) } } },
            )
        }
    }
    explain?.let { c -> SkFilterExplain(c, SkFilterText.howToPinned.s, navController) { explain = null } }
}

// ---- 4. the fold-under -----------------------------------------------------------------------------

/**
 * What the fold button opens, in place under the row: a framed panel with one line per group — its
 * icon and name in its colour, then its chips — and a foot with the size pill, one dim line of help
 * and “✕ Clear”. Filtering is live; there is no Apply. Shown while the screen's fold-under is open.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkFilterFoldUnder(
    screen: String,
    groups: List<SkFilterGroup>,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    defaultPins: List<String> = emptyList(),
) {
    val ui = LocalOngakuUi.current
    val state: OngakuUiState = koinInject()
    val prefs = ui.filterPrefs(screen)
    val arranged = skArrangeGroups(groups, prefs)
    val d = remember { SkDrag() }
    var panelTop by remember { mutableStateOf(0f) }
    var explain by remember { mutableStateOf<Pair<SkFilterChip, String>?>(null) }
    val carrying = d.lifted != null && d.pointer.y < panelTop
    val shape = RoundedCornerShape(14.dp)

    AnimatedVisibility(prefs.open, modifier, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .onGloballyPositioned { panelTop = it.boundsInRoot().top }
                .clip(shape)
                .background(ui.c(ColorSlot.BG))
                .border(ui.filterOffQ.q, ui.r(SkRole.FILTER_PANEL), shape)
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            arranged.forEach { g ->
                val ids = g.chips.map { it.id }
                var order by remember(g.id, ids) { mutableStateOf(ids) }
                val chips = order.mapNotNull { id -> g.chips.firstOrNull { it.id == id } }
                val heading =
                    @Composable {
                        Row(Modifier.padding(end = 4.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(g.icon, null, Modifier.size(18.dp), tint = g.color)
                            Spacer(Modifier.width(5.dp))
                            Text(g.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = g.color, maxLines = 1)
                        }
                    }
                val offsets = remember(g.id) { HashMap<String, Float>() }
                val chip =
                    @Composable { c: SkFilterChip ->
                        val key = pinKey(g, c)
                        val fixed = g.place == SkGroupPlace.STATE && c.id == g.neutral
                        SkFilterPill(
                            c.label,
                            c.icon,
                            c.color,
                            on = c.on,
                            count = c.count,
                            modifier =
                                Modifier
                                    .onGloballyPositioned { offsets[c.id] = it.positionInParent().x }
                                    .skCarry(
                                        id = key,
                                        d = d,
                                        movable = !fixed,
                                        onTap = c.onTap,
                                        onExplain = {
                                            val pins = prefs.pins ?: defaultPins
                                            explain = c to
                                                buildString {
                                                    if (key in pins) append(SkFilterText.pinned.s).append(' ')
                                                    append(if (fixed) SkFilterText.fixed.s else SkFilterText.howTo.s)
                                                }
                                        },
                                        onMove = { at ->
                                            val keys = order.map { "${g.id}/$it" }
                                            order = reordered(keys, key, at, d.bounds).map { it.substringAfter('/') }
                                            if (g.place == SkGroupPlace.STATE && g.neutral != null) {
                                                order = listOf(g.neutral) + order.filter { it != g.neutral }
                                            }
                                        },
                                        onDrop = { at ->
                                            val pinNow = at.y < panelTop
                                            state.edit {
                                                it.withFilterPrefs(screen) { p ->
                                                    val pins = p.pins ?: defaultPins
                                                    p.copy(
                                                        chipOrder = p.chipOrder + (g.id to order),
                                                        pins = if (pinNow && key !in pins) pins + key else p.pins,
                                                    )
                                                }
                                            }
                                        },
                                    ),
                        )
                    }
                if (prefs.wrap) {
                    FlowRow(
                        Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        heading()
                        chips.forEach { chip(it) }
                    }
                } else {
                    val scroll = rememberScrollState()
                    // On opening, each line scrolls to its chosen chip.
                    LaunchedEffect(g.id) {
                        val chosen = g.chips.firstOrNull { it.on && it.id != g.neutral } ?: return@LaunchedEffect
                        val x = offsets[chosen.id] ?: return@LaunchedEffect
                        scroll.animateScrollTo((x - 48f).toInt().coerceAtLeast(0))
                    }
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(scroll).padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        heading()
                        chips.forEach { chip(it) }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                val base = ui.r(SkRole.FILTER_BASE)
                SkFilterPill(
                    if (prefs.wrap) SkFilterText.less.s else SkFilterText.showAll.s,
                    SkGlyphs.ChevronDown,
                    base,
                    on = false,
                    modifier = Modifier.clip(CircleShape).clickable { state.edit { it.withFilterPrefs(screen) { p -> p.copy(wrap = !p.wrap) } } },
                    iconTurn = if (prefs.wrap) 180f else 0f,
                )
                Text(
                    if (carrying) SkFilterText.helpCarry.s else SkFilterText.help.s,
                    Modifier.weight(1f).padding(horizontal = 8.dp),
                    fontSize = 11.sp,
                    color = ui.r(SkRole.FILTER_HELP),
                    maxLines = 2,
                )
                SkFilterPill(SkFilterText.clear.s, SimpIcons.Close, base, on = false, modifier = Modifier.clip(CircleShape).clickable(onClick = onClear))
            }
        }
    }
    explain?.let { (c, how) -> SkFilterExplain(c, how, navController) { explain = null } }
}
