package com.maxrave.simpmusic.shiroikuma

import com.maxrave.simpmusic.shiroikuma.files.rememberFileChoice
import com.maxrave.simpmusic.shiroikuma.files.rememberAccessPage
import com.maxrave.simpmusic.shiroikuma.files.SkUi
import com.maxrave.simpmusic.shiroikuma.files.SkTagStore
import com.maxrave.simpmusic.shiroikuma.files.SkFiles
import com.maxrave.simpmusic.shiroikuma.files.SkStartAccess
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.maxrave.simpmusic.shiroikuma.files.SkFileKind
import java.io.OutputStream
import com.maxrave.simpmusic.shiroikuma.m3.showToast
import com.maxrave.simpmusic.shiroikuma.share.SkShareHost
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Typeface
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.documentfile.provider.DocumentFile
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.shiroikuma.automation.AutomationAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.mp.KoinPlatform.getKoin
import java.io.File

private fun ctx(): Context = getKoin().get<Context>().applicationContext

/** Where imported font files live. Kept out of the cache, and carried by the backup's `fonts`. */
internal fun skFontsDir(): File = File(ctx().filesDir, "shiroikuma_fonts").apply { mkdirs() }

/**
 * The font store. The app's own bundled Poppins is always the first choice (id `""`); everything
 * else is a file adopted through the picker, listed by its own file name.
 *
 * Resolution is cached, because [SkFonts.family] is called once per row of the font picker and once
 * per text style in [com.maxrave.simpmusic.ui.theme.typo] — reading and parsing a font file on each
 * of those would be felt.
 */
actual object SkFonts {
    private val cache = HashMap<String, FontFamily?>()

    actual fun choices(): List<SkFontChoice> =
        buildList {
            add(SkFontChoice("", sk("App default (Poppins)", "アプリの既定 (Poppins)").s))
            skFontsDir()
                .listFiles()
                ?.filter { it.isFile }
                ?.sortedBy { it.name.lowercase() }
                ?.forEach { add(SkFontChoice(it.name, it.nameWithoutExtension)) }
        }

    actual fun label(id: String): String =
        if (id.isBlank()) sk("App default (Poppins)", "アプリの既定 (Poppins)").s else File(id).nameWithoutExtension

    actual fun family(id: String): FontFamily? {
        if (id.isBlank()) return null
        synchronized(cache) {
            if (cache.containsKey(id)) return cache[id]
            val file = File(skFontsDir(), id)
            val fam =
                if (!file.isFile) {
                    null
                } else {
                    runCatching {
                        FontFamily(Typeface(android.graphics.Typeface.createFromFile(file)))
                    }.onFailure { Logger.w("SkFonts", "Cannot load $id: ${it.message}") }.getOrNull()
                }
            cache[id] = fam
            return fam
        }
    }

    actual fun delete(id: String): Boolean {
        if (id.isBlank()) return false
        val ok = File(skFontsDir(), id).delete()
        invalidate()
        return ok
    }

    actual fun invalidate() {
        synchronized(cache) { cache.clear() }
    }
}

/**
 * The backup directory: a real path, as the app's own file dialog gives it ("file://…"), or the
 * tree Android's picker gave — before the app had a dialog of its own, or where the access to all
 * files is refused. Device-local by design, so it is never itself part of an export.
 */
actual object SkBackupDir {
    private const val PREFS = "ongakuots_backup"
    private const val KEY_DIR = "backup_dir"

    fun uri(): Uri? =
        ctx()
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_DIR, null)
            ?.let { runCatching { Uri.parse(it) }.getOrNull() }

    fun set(uri: Uri?) {
        // A tree's grant has to be kept, or it is gone after a restart; a path needs none.
        if (uri != null && !SkFiles.isPath(uri)) {
            runCatching {
                ctx().contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            }
        }
        ctx()
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .apply { if (uri == null) remove(KEY_DIR) else putString(KEY_DIR, uri.toString()) }
            .apply()
    }

    actual fun label(): String? = uri()?.let { SkFiles.label(it.toString()) }

    actual fun isSet(): Boolean = uri() != null

    /** The directory as something to list and write in, whichever form its address has; null where it is out of reach. */
    private fun open(at: Uri): DocumentFile? =
        runCatching {
            if (SkFiles.isPath(at)) File(at.path!!).takeIf { it.isDirectory && it.canWrite() }?.let { DocumentFile.fromFile(it) } else DocumentFile.fromTreeUri(ctx(), at)
        }.getOrNull()

    actual suspend fun latest(): SkLatestBackup? =
        withContext(Dispatchers.IO) {
            val dir = uri()?.let { open(it) } ?: return@withContext null
            dir
                .listFiles()
                .filter { it.isFile && SkBackup.isBackupFileName(it.name.orEmpty()) }
                .maxByOrNull { it.lastModified() }
                ?.let { SkLatestBackup(it.name!!, it.length()) }
        }

    class Written(
        val path: String,
        val bytes: Long,
        val count: Int,
    )

    /**
     * Writes the archive [name] into the directory; [fill] writes its content and says how many
     * categories went in. Written as .part and renamed only once closed: a killed export must never
     * leave behind something a later restore would take for a real backup.
     */
    suspend fun write(
        name: String,
        fill: suspend (OutputStream) -> Int,
    ): Written {
        val at = uri() ?: error("no-directory")
        val dir = open(at) ?: error(sk("The backup directory is unavailable.", "保存先を利用できません。").s)
        if (SkFiles.isPath(at)) {
            val part = File(File(at.path!!), "$name.part")
            val whole = File(File(at.path!!), name)
            try {
                val count = part.outputStream().use { fill(it) }
                if (!part.renameTo(whole)) error(sk("Could not finish writing $name.", "$name の書き込みを完了できませんでした。").s)
                return Written(whole.path, whole.length(), count)
            } catch (e: Exception) {
                runCatching { part.delete() }
                throw e
            }
        }
        dir.findFile("$name.part")?.delete()
        val part = dir.createFile("application/zip", "$name.part") ?: error(sk("Could not create the file.", "ファイルを作成できませんでした。").s)
        try {
            val count =
                ctx().contentResolver.openOutputStream(part.uri).use { out ->
                    fill(requireNotNull(out) { sk("Could not write to the backup directory.", "保存先に書き込めませんでした。").s })
                }
            if (!part.renameTo(name)) error(sk("Could not finish writing $name.", "$name の書き込みを完了できませんでした。").s)
            val whole = dir.findFile(name)
            return Written(whole?.uri?.toString() ?: name, whole?.length() ?: 0L, count)
        } catch (e: Exception) {
            runCatching { part.delete() }
            throw e
        }
    }
}

@Composable
actual fun SkPlatformHosts(dialogOpen: Boolean) {
    SkShareHost()
    SkStartAccess(blocked = dialogOpen || SkLaunch.homeDialogOpen)
}

/** The file dialog's own rows on the UI page: the access it needs, and the tag list its search reads. */
@Composable
actual fun rememberSkFileSetup(): SkFileSetup? {
    val context = LocalContext.current
    var allowed by remember { mutableStateOf(SkFiles.allowed) }
    val page =
        rememberAccessPage {
            allowed = it
            if (it) SkUi.storeFilesRefused(false)
        }
    // the present state, also when it was changed outside the app
    LifecycleResumeEffect(Unit) {
        allowed = SkFiles.allowed
        onPauseOrDispose { }
    }
    val choose =
        rememberFileChoice(SkFileKind.ORG, sk("The tag list that all apps read", "すべてのアプリが読むタグ一覧").s) { picked ->
            val file = SkFiles.directory(picked)
            if (file != null) SkTagStore.store(file.path) else showToast(sk("Choose a file on this device.", "この端末のファイルを選んでください。").s)
        }
    return SkFileSetup(allowed.takeIf { SkFiles.askable }, { page(context) }, choose) { SkTagStore.store("") }
}

/**
 * "Import a font file…". The chosen file is copied into the app's own font store rather than being
 * referenced in place — a file elsewhere can be moved or removed, and a font the
 * app cannot open after a restart is worse than no font at all.
 */
@Composable
actual fun rememberSkFontImporter(onImported: (String) -> Unit): () -> Unit {
    val callback by rememberUpdatedState(onImported)
    return rememberFileChoice(SkFileKind.FONT) { uri ->
        val context = ctx()
        val name = SkFiles.name(context, uri) ?: "font.ttf"
        val target = File(skFontsDir(), name)
        val ok =
            runCatching {
                context.contentResolver.openInputStream(uri).use { input ->
                    requireNotNull(input)
                    target.outputStream().use { input.copyTo(it) }
                }
                true
            }.getOrElse {
                Logger.w("SkFonts", "Font import failed: ${it.message}")
                false
            }
        if (ok) {
            SkFonts.invalidate()
            callback(name)
        }
    }
}

/** Restart into a clean process — the only honest way to adopt a restored DataStore and database. */
internal fun skRestartApp() {
    val context = ctx()
    val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
    context.startActivity(Intent.makeRestartActivityTask(intent?.component))
    Runtime.getRuntime().exit(0)
}

actual object SkAutomation {
    actual fun enabled(): Boolean = AutomationAuth.enabled(ctx())

    actual fun setEnabled(on: Boolean) = AutomationAuth.setEnabled(ctx(), on)

    actual fun requireToken(): Boolean = AutomationAuth.requireToken(ctx())

    actual fun setRequireToken(on: Boolean) = AutomationAuth.setRequireToken(ctx(), on)

    actual fun token(): String = AutomationAuth.token(ctx())

    actual fun regenerate(): String = AutomationAuth.regenerate(ctx())

    actual fun abbreviated(token: String): String = AutomationAuth.abbreviated(token)
}

@Composable
actual fun rememberSkCopier(): (String, String) -> Unit {
    val context = LocalContext.current
    return { label, text ->
        val cm = context.getSystemService(ClipboardManager::class.java)
        cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        com.maxrave.simpmusic.shiroikuma.m3.showToast(sk("$label copied", "$label をコピーしました").s)
    }
}

private val LATIN_MARKS = Regex("[\\u0300-\\u036f]")

// Taken apart to strip the Latin marks, then put together again, so that か does not find が.
actual fun skFold(text: String): String =
    java.text.Normalizer
        .normalize(java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFKD).replace(LATIN_MARKS, ""), java.text.Normalizer.Form.NFC)
        .lowercase(java.util.Locale.ROOT)
