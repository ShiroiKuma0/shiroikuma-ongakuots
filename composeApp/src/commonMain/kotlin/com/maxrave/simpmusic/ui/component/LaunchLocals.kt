package com.maxrave.simpmusic.ui.component

import androidx.compose.runtime.compositionLocalOf

// shiroikuma fork: upstream declares these three beside its launch banner, in PromoBanner.kt. The
// banner — promotion pictures picked from upstream's remote config — is removed in the fork, but
// App.kt still provides the three and other screens may read them, so they live on here.

/** True while App.kt has a dialog of its own on screen. */
val LocalAppDialogOpen = compositionLocalOf { false }

/** True while App.kt's Now Playing sheet is open. */
val LocalNowPlayingOpen = compositionLocalOf { false }

/** True once the user has touched or scrolled anything in the app this launch, or opened Now Playing. */
val LocalUserStarted = compositionLocalOf { false }
