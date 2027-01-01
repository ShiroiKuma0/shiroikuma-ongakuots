package com.maxrave.simpmusic.shiroikuma

import androidx.compose.runtime.staticCompositionLocalOf
import com.maxrave.domain.manager.DataStoreManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The live 白い熊 音楽乙 theme.
 *
 * One Koin singleton owns it, so the page that edits it and the whole app that renders from it read
 * the same [StateFlow]. Writes land in the in-memory value **first** and are persisted after — which
 * is what makes every control on the page preview itself: moving a slider repaints the app on the
 * next frame rather than after a DataStore round-trip.
 *
 * Persistence is one JSON string under [OngakuUi.KEY] in the app's existing DataStore. That keeps
 * the whole theme in a single key: nothing to migrate when a slot is added, and the backup's `ui`
 * category is simply that string.
 */
class OngakuUiState(
    private val dataStore: DataStoreManager,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _ui = MutableStateFlow(OngakuUi())
    val ui: StateFlow<OngakuUi> = _ui.asStateFlow()

    init {
        scope.launch {
            dataStore.getString(OngakuUi.KEY).collect { raw ->
                val loaded = OngakuUi.fromJson(raw).sane()
                // Ignore the echo of our own write; anything else (a restore, another process) wins.
                if (loaded != _ui.value) {
                    _ui.value = loaded
                    SkLive.ui = loaded
                }
            }
        }
    }

    fun update(next: OngakuUi) {
        _ui.value = next.sane()
        SkLive.ui = _ui.value
        scope.launch { persistNow() }
    }

    /**
     * Write the current theme through and **wait for it**.
     *
     * [update] deliberately does not: it sets the in-memory value and lets the write follow on its
     * own scope, which is what makes a slider repaint on the next frame instead of after a DataStore
     * round-trip. That is right for a human dragging a control and **wrong for a restore**, because
     * an automation import is followed immediately by 白い熊 応用管理 force-stopping this app — a
     * SIGKILL, which a write still in flight does not survive. The theme would come back silently
     * unrestored, with every other category correct and nothing reporting a failure.
     *
     * So the automation import path calls this and awaits it before answering `OK`. Reading
     * `_ui.value` rather than taking a parameter means a racing edit persists the newer value, which
     * is the one a later reader would have wanted anyway.
     */
    suspend fun persistNow() {
        val sane = _ui.value
        dataStore.putString(OngakuUi.KEY, OngakuUi.toJson(sane))
        // The two Android Auto slots are mirrored into plain `#AARRGGBB` keys as well. The car app
        // lives in :media3, which has no business parsing a Compose theme — one string each way is
        // the whole contract. See media3's carapp/SkCarColors.kt.
        dataStore.putString(KEY_CAR_PRIMARY, sane.color(ColorSlot.CAR_PRIMARY).hex())
        dataStore.putString(KEY_CAR_SECONDARY, sane.color(ColorSlot.CAR_SECONDARY).hex())
    }

    fun edit(block: (OngakuUi) -> OngakuUi) = update(block(_ui.value))

    /** The whole theme as it is stored — what the backup's `ui` category holds. */
    fun exportJson(): String = OngakuUi.toJson(_ui.value)

    /** Restore from a backup. Keeps the recent-colour list, which is device-local scratch. */
    fun importJson(raw: String) {
        val incoming = OngakuUi.fromJson(raw).sane()
        update(incoming.copy(recent = (_ui.value.recent + incoming.recent).distinct().take(24)))
    }

    /** Back to stock black-yellow, every slot and every metric. What is no look survives: recent colours, the tag list, the share dialog's pills. */
    fun resetAll() = update(OngakuUi(recent = _ui.value.recent, tagListPath = _ui.value.tagListPath, share = _ui.value.share))

    companion object {
        /** Must match `SkCarColors.KEY_PRIMARY` / `KEY_SECONDARY` in `:media3`. */
        const val KEY_CAR_PRIMARY = "shiroikuma_car_primary"
        const val KEY_CAR_SECONDARY = "shiroikuma_car_secondary"
    }
}

/**
 * Clamp everything a hand-edited or older archive could carry out of range. Colours need no
 * clamping — [SkRgba.toColor] coerces each channel as it converts.
 */
fun OngakuUi.sane(): OngakuUi =
    copy(
        fontScalePct = fontScalePct.coerceIn(60, 200),
        fontWeight = (fontWeight / 100).coerceIn(1, 9) * 100,
        cornerRadiusDp = cornerRadiusDp.coerceIn(0, 32),
        borderWidthDp = borderWidthDp.coerceIn(0, 8),
        iconSizeDp = iconSizeDp.coerceIn(12, 44),
        rowPaddingDp = rowPaddingDp.coerceIn(0, 20),
        colors = colors.filterKeys { ColorSlot.byId(it) != null },
        roles = roles.filterKeys { SkRole.byId(it) != null },
        sectionOrder = sectionOrder.filter { SkSection.byId(it) != null }.distinct(),
        sectionsOpen = sectionsOpen.filter { SkSection.byId(it) != null }.distinct(),
        recent = recent.take(24),
        filterOnQ = filterOnQ.coerceIn(4, 24),
        filterOffQ = filterOffQ.coerceIn(2, 16),
        filterGlowPct = filterGlowPct.coerceIn(0, 100),
        filterBarDp = filterBarDp.coerceIn(2, 16),
        filterDimPct = filterDimPct.coerceIn(10, 100),
        filterBadgeDp = filterBadgeDp.coerceIn(10, 24),
    )

/**
 * The theme, for everything that draws with it. Defaulted rather than nullable so a preview or a
 * composable reached outside `AppTheme` still renders in the house look instead of crashing.
 */
val LocalOngakuUi = staticCompositionLocalOf { OngakuUi() }
