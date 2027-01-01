/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file). In short:
 * - Do not use this code in closed-source or non-GPL software. Any software
 *   that includes it and is distributed must be released, with its full
 *   source code, under the GPL v3.
 * - Keep this notice intact and show "Based on SimpMusic by maxrave-dev"
 *   in the app's About or Credits screen.
 * - Give modified versions a different name, application ID and icon, and do
 *   not use the SimpMusic name or logo.
 * - Do not use this code to train, fine-tune or evaluate AI models.
 *
 * Violations will be reported, including DMCA takedown notices to the
 * hosting service or app store.
 */

package com.maxrave.simpmusic.expect.ui

import androidx.compose.runtime.Composable
import com.maxrave.simpmusic.shiroikuma.files.rememberFileChoice
import com.maxrave.simpmusic.shiroikuma.files.rememberSaveChoice

// shiroikuma fork: the family's one file dialog; Android's picker only where the access to all files is refused.

@Composable
actual fun filePickerResult(
    what: String,
    onResultUri: (String?) -> Unit,
): FilePickerLauncher {
    // Any type: a converted playlist .json arrives with whatever MIME its source assigned it.
    val ask = rememberFileChoice(kind = null, what = what) { onResultUri(it.toString()) }
    return object : FilePickerLauncher {
        override fun launch() = ask()
    }
}

@Composable
actual fun fileSaverResult(
    fileName: String,
    mimeType: String,
    what: String,
    onResultUri: (String?) -> Unit,
): FilePickerLauncher {
    val ask = rememberSaveChoice(what, fileName, mimeType) { onResultUri(it.toString()) }
    return object : FilePickerLauncher {
        override fun launch() = ask()
    }
}
