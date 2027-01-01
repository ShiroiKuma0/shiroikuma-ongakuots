package com.maxrave.simpmusic.shiroikuma.files

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import androidx.activity.compose.LocalActivity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.maxrave.simpmusic.shiroikuma.SkLaunch
import com.maxrave.simpmusic.shiroikuma.SkPill
import com.maxrave.simpmusic.shiroikuma.SkRole
import com.maxrave.simpmusic.shiroikuma.sk
import kotlinx.coroutines.delay

/** How long the first screen has to stand undisturbed: a permission request of the start comes up within it. */
private const val SETTLE_MS = 800L

/**
 * Asks for the access to all files at every start by hand, until it is given (白い熊, 2026-12-31; the
 * theme's "All files access is requested at the start"). Once a start, over the first screen, and
 * only one dialog at a time: it waits while the app shows another one ([blocked]) or a system
 * request is in front, over the lock screen, and during a call. A start by a link does not ask.
 */
@Composable
internal fun SkStartAccess(blocked: Boolean) {
    val activity = LocalActivity.current ?: return
    // kept when the screen turns or the language changes: that is no new start
    var due by rememberSaveable { mutableStateOf(SkFiles.askable && byHand(activity)) }
    if (!due) return
    val state by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val front = state == Lifecycle.State.RESUMED
    val asking = SkLaunch.asking
    LaunchedEffect(front, blocked) {
        if (!front || SkLaunch.asking) return@LaunchedEffect
        if (SkFiles.allowed) {
            due = false
            return@LaunchedEffect
        }
        if (blocked) return@LaunchedEffect
        do delay(SETTLE_MS) while (occupied(activity))
        SkLaunch.asking = true
    }
    DisposableEffect(Unit) { onDispose { SkLaunch.asking = false } }
    if (!asking) return

    // until the next start, Android's picker stands in without a further question
    fun done() {
        SkUi.storeFilesRefused(true)
        SkLaunch.asking = false
        due = false
    }
    SkDialog(
        onDismiss = ::done,
        wide = true,
        title = stringResource(T.sk_files_access),
        icon = Icons.Rounded.Folder,
        iconTint = SkUi.color(SkRole.FILE_DIRECTORY),
        buttons = {
            SkPill(sk("Not now", "後で").s, onClick = ::done)
            SkPill(sk("Grant", "許可する").s, main = true, opens = true) {
                done()
                SkFiles.openSettings(activity)
            }
        },
    ) {
        Text(
            sk(
                "The app needs it to save and open backups, playlists, covers and fonts in its own file dialog.",
                "バックアップ・プレイリスト・カバー画像・フォントを、アプリ自身のファイルダイアログで保存したり開いたりするために必要です。",
            ).s,
        )
    }
}

/** Started from the launcher, not by a link or a text of another app. */
private fun byHand(activity: Activity): Boolean =
    activity.intent.let { it == null || it.action == Intent.ACTION_MAIN && it.data == null && !it.hasExtra(Intent.EXTRA_TEXT) }

/** The phone is locked, or a call rings or runs. */
private fun occupied(context: Context): Boolean =
    context.getSystemService(KeyguardManager::class.java)?.isKeyguardLocked == true ||
        context.getSystemService(AudioManager::class.java)?.mode.let { it != null && it != AudioManager.MODE_NORMAL }
