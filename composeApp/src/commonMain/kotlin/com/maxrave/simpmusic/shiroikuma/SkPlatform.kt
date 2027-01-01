package com.maxrave.simpmusic.shiroikuma

import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.font.FontFamily

/** One pickable font. [id] is what the theme stores; [label] is drawn in the face it names. */
data class SkFontChoice(
    val id: String,
    val label: String,
)

/** The newest archive already sitting in the backup folder. */
data class SkLatestBackup(
    val name: String,
    val size: Long,
)

/**
 * One selectable part of the backup, in the family's category-ZIP shape: `manifest.json` plus one
 * entry (or entry tree) per category. Import MERGES — a category absent from an archive is left
 * alone rather than cleared, so a settings-only backup never wipes the library.
 */
enum class SkBackupCat(
    val id: String,
    val label: String,
    val about: String,
    val defaultSelected: Boolean = true,
) {
    UI("ui", "白い熊 音楽乙 UI", "Colours, fonts, sizes and shapes — everything on this page"),
    FONTS("fonts", "Imported fonts", "The font files adopted through “Import a font file…”"),
    SETTINGS("settings", "App settings", "Everything under Settings: playback, quality, lyrics, proxy, accounts"),
    LIBRARY("library", "Library & history", "Playlists, liked songs, followed artists, listening history"),
    DOWNLOADS(
        "downloads",
        "Downloaded audio",
        "The downloaded media itself — large, and re-downloadable",
        defaultSelected = false,
    ),
    ;

    companion object {
        fun byId(id: String): SkBackupCat? = entries.firstOrNull { it.id == id }
    }
}

/**
 * The font store: the app's own bundled face, plus whatever has been imported through the picker.
 *
 * Deliberately not composable — a family is resolved from a file, which needs no composition — so
 * the same call works from a preview row, from [typo] and from the backup engine.
 */
expect object SkFonts {
    /** Every pickable font, the bundled default first, then imported files by name. */
    fun choices(): List<SkFontChoice>

    /** The label for a stored id, or "App default" when nothing is chosen. */
    fun label(id: String): String

    /** The family for a stored id; null means "use the app's own bundled face". */
    fun family(id: String): FontFamily?

    /** Forget an imported font. Returns false if it was not ours to delete. */
    fun delete(id: String): Boolean

    /** Drop cached families after an import, a delete or a restore. */
    fun invalidate()
}

/** The backup folder, as the UI page needs to describe it before the panel is even opened. */
expect object SkBackupDir {
    /** The chosen folder as a human path, or null when none is set. */
    fun label(): String?

    fun isSet(): Boolean

    /** The newest backup already in the folder — the page's "last backup" line. */
    suspend fun latest(): SkLatestBackup?
}

/**
 * The Export / Import panel. Every part of it is platform work — the folder picker, the archive, the
 * file store — so the panel itself is an expect composable rather than a common one driven through a
 * dozen callbacks.
 *
 * [onFinished] is the close-the-whole-chain signal: after a SUCCESSFUL export or import, dismissing
 * the result dialog closes the panel *and* the UI page under it. A failure leaves both open, because
 * what failed is what you were about to fix.
 */
@Composable
expect fun SkExportImportPanel(
    onDismiss: () -> Unit,
    onFinished: () -> Unit,
)

/**
 * Returns a lambda that opens the platform file picker and adopts the chosen font file, calling back
 * with its new id. Must be called from composition — it registers an activity-result launcher.
 */
@Composable
expect fun rememberSkFontImporter(onImported: (String) -> Unit): () -> Unit

/** So that only one dialog stands at a time when the app starts. */
object SkLaunch {
    /** The request for the access to all files is on the screen; the app's own start dialogs wait. */
    var asking by mutableStateOf(false)

    /** Home shows a dialog of its own; the request waits. */
    var homeDialogOpen by mutableStateOf(false)
}

/**
 * What the platform draws over the whole app, inside its theme: on Android the share dialog and the
 * request for the access to all files, which waits while [dialogOpen].
 */
@Composable
expect fun SkPlatformHosts(dialogOpen: Boolean)

/** What the UI page shows and does for the file dialog. Null where the platform has no such dialog. */
class SkFileSetup(
    /** The app may see all files, which its own dialog needs; null where the system knows no such access. */
    val allowed: Boolean?,
    val openAccess: () -> Unit,
    val chooseTagList: () -> Unit,
    val clearTagList: () -> Unit,
)

@Composable
expect fun rememberSkFileSetup(): SkFileSetup?

/**
 * The 保存復元 automation gate, as the UI page needs it.
 *
 * The contract puts these controls **inside the Export/Import section**, directly under the export
 * rows — not in a section of their own — so every sister app looks the same and 白い熊 finds the
 * switch where backup lives.
 *
 * **Why this is an `expect` and not simply the Android object.** The rows are drawn by
 * `OngakuUiScreen`, which lives in `commonMain`, so the gate has to be reachable from common code
 * even though every byte of it is Android — the store is `SharedPreferences` and the callers are
 * broadcast and binder. That makes the pair of v2 flags a **three-file change**: this declaration,
 * the Android actual that means it, and the desktop actual that keeps the `jvm` target compiling.
 * Adding a member here and forgetting the third is a build failure in a target this fork never
 * ships, which is exactly the kind that gets found late.
 */
expect object SkAutomation {
    /** Contract v2: default **ON**. The only way to close this app off. */
    fun enabled(): Boolean

    fun setEnabled(on: Boolean)

    /**
     * Contract v2: default **OFF**. When off, any sister app may drive the automation and a token
     * that arrives anyway is ignored rather than refused.
     */
    fun requireToken(): Boolean

    fun setRequireToken(on: Boolean)

    /** Generated lazily on first read, so the row always has something to show. */
    fun token(): String

    fun regenerate(): String

    /** `80922d8c…4c49a87c` — enough to recognise, not enough to use. */
    fun abbreviated(token: String): String
}

/** Copy to the clipboard and say so — the token row's whole interaction. */
@Composable
expect fun rememberSkCopier(): (label: String, text: String) -> Unit

/** A backup category in both languages. [SkBackupCat.label] stays English: automation replies carry it. */
val SkBackupCat.title: SkText
    get() =
        SkText(
            label,
            when (this) {
                SkBackupCat.UI -> "白い熊 音楽乙 UI"
                SkBackupCat.FONTS -> "読み込んだ書体"
                SkBackupCat.SETTINGS -> "アプリの設定"
                SkBackupCat.LIBRARY -> "ライブラリと履歴"
                else -> "ダウンロードした音声"
            },
        )

val SkBackupCat.note: SkText
    get() =
        SkText(
            about,
            when (this) {
                SkBackupCat.UI -> "色・書体・大きさ・形 — このページのすべて"
                SkBackupCat.FONTS -> "「書体ファイルを読み込む…」で取り込んだ書体ファイル"
                SkBackupCat.SETTINGS -> "設定のすべて: 再生、音質、歌詞、プロキシ、アカウント"
                SkBackupCat.LIBRARY -> "プレイリスト、高評価の曲、フォロー中のアーティスト、再生履歴"
                else -> "ダウンロードした音声そのもの — 大きく、再取得できます"
            },
        )

/** For searching: lower case, without Latin diacritics, wide and half-width forms made the same. が stays apart from か. */
expect fun skFold(text: String): String
