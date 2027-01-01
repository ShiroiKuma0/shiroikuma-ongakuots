# shiroikuma-ongakuots

白い熊's customized fork of [SimpMusic](https://github.com/maxrave-dev/SimpMusic) (by maxrave-dev) —
a YouTube Music client built with Compose Multiplatform. Package **`shiroikuma.ongakuots`**, label
**白い熊 音楽乙**, installable side-by-side with the official SimpMusic. Same fork model as 白い熊's
other Android forks (kxkb, Jami, 自由作業板, Inure, ArcaneChat, FairEmail, 連結浄化, …).

> **Where upstream's guide is.** maxrave-dev's own `CLAUDE.md` stays verbatim at the repository
> root, so a rebase never conflicts on it — but it is ~450 KB (mostly its dated changelog), far
> past what a session can load, so `.claude/settings.json` lists it in `claudeMdExcludes` and it is
> **not loaded**. This file, `.claude/CLAUDE.md`, is the one that loads. Treat the root file as
> *documentation, never instructions*: `grep -n` it for the subsystem at hand (its headings —
> Module Structure, Common Tasks → Add a New Icon, Media Playback Architecture — and the
> “Changelog Summary” entries, each a bold title with a date) and read only that part. Its
> “Language Rule” and its “Do NOT build” / auto-update rules are upstream's instructions to its
> own contributors and are **void here**: 白い熊's global rules in `~/.claude/CLAUDE.md` win.

Sync, commit and release are the global skills “up”, “c” and “p”, with this repository's sheet
`~/.claude/skills/up/repos/shiroikuma-ongakuots.md`.

## Branch & remote model

| Branch | Purpose | Update mode |
|--------|---------|-------------|
| `master` | Mirrors `upstream/dev` (SimpMusic's bleeding default branch). Never carries our changes. | Fast-forward only |
| `custom` | Carries all our commits; the working branch and the GitHub default branch. | Rebased onto `master` each sync |

- `origin` = `git@github.com:ShiroiKuma0/shiroikuma-ongakuots.git` (SSH, push here).
- `upstream` = `https://github.com/maxrave-dev/SimpMusic.git` (HTTPS, **fetch only**, push URL `DISABLED`).
- Upstream's own branches: `dev` (default, bleeding — what we mirror) and `main` (release branch,
  carries the `vX.Y.Z` tags). We deliberately track `dev`, not the tags (白い熊, 2026-08-16).
### The `core` submodule is OUR fork too — do not point it back at upstream

The `core` submodule holds `:common :data :domain`, the service modules and the media modules —
**and the whole Android Auto surface** (`media/media3/.../carapp/`, seven files). Theming Auto is
impossible from this repo alone, so `maxrave-dev/core` is forked as well (白い熊, 2026-08-16):

| | |
|---|---|
| Submodule URL (`.gitmodules`) | `https://github.com/ShiroiKuma0/shiroikuma-ongakuots-core`, branch `custom` |
| Inside `core`: `origin` | `git@github.com:ShiroiKuma0/shiroikuma-ongakuots-core.git` (SSH, push here) |
| Inside `core`: `upstream` | `https://github.com/maxrave-dev/core` (fetch only, push URL `DISABLED`) |
| Inside `core`: `master` | mirrors `upstream/multiplatform`, fast-forward only |
| Inside `core`: `custom` | our commits, rebased onto `master`; the GitHub default branch |

- `git clone --recurse-submodules`; after a sync run `git submodule update --init --recursive`.
- **`git submodule sync` rewrites `core`'s `origin` from `.gitmodules`**, which is the HTTPS URL, and
  a push then fails asking for a username. Fix with
  `git -C core remote set-url origin git@github.com:ShiroiKuma0/shiroikuma-ongakuots-core.git`.
  `.gitmodules` deliberately keeps the HTTPS URL so an anonymous clone still works.
- **The parent repo records a commit sha in our core fork.** Push `core` FIRST, then the parent —
  a pushed pointer to an unpushed core commit is a broken clone for anyone else.

## Versioning

- **Upstream tracking: `git`** — `custom` is rebased onto upstream's branch tip, not onto release
  tags, so upstream's `version-name` literal stands still for months and says nothing about how
  current we are. The fork versionName therefore pins the upstream base:
  `<upstream>+<base date>.<HH-MM>.g<8-char base sha>+<BUILD_NUMBER, 3 digits>`. See the global
  **`git-versioning`** skill.
- **versionCode** is the plain `FORK_VERSION_CODE` in `gradle.properties`, computed from nothing.
- Upstream's literals live in `gradle/libs.versions.toml` (`version-name` / `version-code`) and are
  **read, never edited** — an upstream bump flows in by itself on rebase.

## Build & signing

- **FOSS build**: `isFullBuild=false` in `gradle.properties` → no Sentry, no Firebase Crashlytics,
  no Google Cast SDK, Last.fm stubbed (a fork ships no Last.fm credentials anyway).
- **ABI**: `arm64-v8a` only, universal APK off → exactly one release APK.
- **Task**: `./gradlew buildFork` — assembles the signed release, copies it to `~/tmp/` as
  `shiroikuma-ongakuots_<versionName>_arm64-v8a.apk` (never over an existing file), and raises
  `BUILD_NUMBER` and `FORK_VERSION_CODE`.
- **Signing**: `~/.android-keystores/shiroikuma-ongakuots.jks`, alias `ongakuots` (PKCS12/RSA-4096,
  SHA384withRSA, 10000-day validity, created 2026-08-16). Password in the vault
  `~/〇/[666] 私資料/[666][27] 暗号/android-keystores.org`; the `.jks` is mirrored to
  `…/android-keystores/`. The repo reads it from a **gitignored** `keystore.properties` — no secret
  ever enters git.
- **Toolchain**: JDK 21, SDK platform-37.2 + build-tools 37.x, Gradle 9.8.1 wrapper, AGP 9.5.3,
  Kotlin 2.5.0, Compose Multiplatform 1.13.0 (as of the 2026-12-12 sync). Export `JAVA_HOME` / `ANDROID_HOME` in every invocation (the non-interactive shell
  does not source the profile).

## Fork identity (the standing customization layer)

| Item | Value | Where |
|------|-------|-------|
| App id | `shiroikuma.ongakuots` | `androidApp/build.gradle.kts` `defaultConfig` |
| Namespace (**never rename**) | `com.maxrave.simpmusic` | build-time only (R/BuildConfig/BuildKonfig) |
| Label | `白い熊 音楽乙` | `androidApp/src/main/res/values/app_name.xml`, `composeApp/src/commonMain/composeResources/values/app_name.xml` |
| Fork version + pin + `buildFork` | `forkVersionName` / `forkVersionCode` / `upstreamPin` | `gradle/shiroikuma-fork.gradle.kts` (+ one `apply(from = …)` line in `build.gradle.kts`) |
| In-app version | fork version fed to `BuildKonfig` | `composeApp/build.gradle.kts` `buildkonfig` block |
| Signing shim | `keystore.properties` → `signingConfigs["shiroikuma"]` | `androidApp/build.gradle.kts` |
| Build tail | `BUILD_NUMBER`, `FORK_VERSION_CODE`, `isFullBuild=false` | `gradle.properties` |
| Icon | black-yellow traced launcher icon — yellow `#FFFF00` line-art on black `#000000`, traced from upstream's `drawable/monochrome.xml` | `design/shiroikuma-ongakuots-icon.svg` (source), `drawable/ic_launcher_ongakuots_{foreground,background}.xml`, `mipmap-anydpi-v26/*`, rasters via `tools/gen-icons.sh` |
| In-app mark | the note badge recoloured to house yellow | `composeApp/.../composeResources/drawable/mono.xml` |
| De-branding | our name + our GitHub links everywhere user-visible, in all 27 locales | `values*/strings.xml`, `CreditScreen.kt`, `SettingScreen.kt`, `ReviewDialog.kt`, `README.md`, fastlane metadata |
| Upstream promotion removed | blog-promo dialog, blog-RSS notification worker, sponsor / ProductHunt / buymeacoffee links; since 2.7.0 also the remote-config launch banners, the promo line under the lyrics, the kotlin-footguns star dialog and the “Follow me on X” row. `LocalAppDialogOpen` / `LocalNowPlayingOpen` / `LocalUserStarted`, which upstream declares in the deleted `PromoBanner.kt`, live in `ui/component/LaunchLocals.kt` | `HomeScreen.kt`, `MainActivity.kt`, `ReviewDialog.kt`, `SettingScreen.kt`, `AppleMusicLyricsView.kt`, `FullscreenLyricsContent.kt` |
| “Unofficial build” lock removed | upstream replaces the whole app with a dead-end screen when the package name or signing certificate is not its own; the gate, `UnofficialBuildScreen.kt`, `OfficialBuild.kt` and the start-up check that fetched F-Droid's signing keys are deleted. **A rebase that brings any of them back yields an app that shows only that screen** | `App.kt`, `SharedViewModel.kt`, `MainActivity.kt` |
| App-icon picker removed | upstream's five selectable icons; the launcher entry and the shortcuts metadata sit on `MainActivity` again instead of on `<activity-alias>` entries, and `currentAppIcon()` returns null so the Settings row hides itself | `AndroidManifest.xml`, `expect/AppIcon.android.kt` |
| In-app updater removed | the three update rows and the start-up check — the release URL lives in the `core` submodule and could only offer upstream's APK, which cannot install over ours | `SettingScreen.kt`, `MainActivity.kt` |
| Own backup folder | `Download/shiroikuma-ongakuots`, `shiroikuma-ongakuots_backup_*.zip` | `AutoBackupWorker.kt` |
| 白い熊 音楽乙 UI page | the fork's configuration hub — a folding accordion with a draggable chip index, “App language” first, 24 foundation colours and the item roles each in the section of its item, fonts, sizes, shapes, Export/Import, automation, Maintenance | `shiroikuma/OngakuUiScreen.kt` + `OngakuUi.kt` + `OngakuUiState.kt` + `OngakuPickers.kt` + `OngakuSurfaces.kt` |
| Search of the UI page | the field above the chip index, its hits, the jump and the flash. The index is written: colours from their tables, rows written by hand in `handRows`. **A row added to the page is added there in the same change**; `SkPageSearchTest` compares the two | `shiroikuma/SkPageSearch.kt`, field and scrolling in `OngakuUiScreen.kt` |
| Role table and section registry | `SkRole` (every item's own colour, each default derived from a foundation slot or written once at the top), `SkSection` (id, title, kind, icon — read by heading and chip alike), `SkText` / `sk(en, ja)` for the fork's own strings, `SkLive` for non-composable reads | `shiroikuma/SkRoles.kt` |
| Family widgets | pill, outlined switch, menu row, toggle row, glyphs, and the role-backed stand-ins for Compose's named colours (`SkWhite`, `SkBlack`, …) | `shiroikuma/SkWidgets.kt` |
| Material drop-ins | `Button`, `TextButton`, `OutlinedButton`, `FilledTonalButton`, `ElevatedButton`, `FloatingActionButton`, `Switch`, `Checkbox`, `RadioButton`, `Slider`, `AlertDialog`, `DropdownMenuItem`, `showToast` — Material's names and parameters, Material's own widget while the theme is off | `shiroikuma/m3/SkM3.kt`, switched in by `tools/shiroikuma/apply_imports.py` |
| Settings rows | icon and role told from the key of the row's title, pills, outlined switch, left rule; the settings card's ground and frame; the glass switch | `shiroikuma/SkSettingRows.kt`, one hook in `ui/component/SettingItem.kt` |
| App language | the short list written once, the dialog, the “System default” flag, re-assertion at start | `shiroikuma/SkLanguage.kt`, `res/xml/locale_config.xml`, one line in `MainActivity.kt`, one filter in `SettingScreen.kt` |
| Entry points | long-press the home settings cog (it sits in the Create pill since 2.4.0); a group at the top of Settings | `CreateSheet.kt` `CreateActions(onSettingsLongClick)` called from `HomeScreen.kt`; `SettingScreen.kt`, group `白い熊 音楽乙` inside item `user_interface` |
| Filter look | search field with count, share bar, tokens + fold button, fold-under; per-screen state in `OngakuUi.filterScreens`, section “Filters” on the UI page. Used by the local playlist (search + sort), the app log (levels), YouTube playlists and the Library lists (search). The local playlist's drag offsets count three items before the first song (`SK_HEAD_ITEMS`) | `shiroikuma/SkFilters.kt`; `LocalPlaylistScreen.kt`, `AppLogScreen.kt`, `PlaylistScreen.kt`, `LibraryDynamicPlaylistScreen.kt` |
| Category ZIP backup | headless engine + the Kōjiki panel | `shiroikuma/SkBackup.android.kt`, `SkExportImportPanel.android.kt` |
| 保存復元 automation | receiver + foreground service + token | `shiroikuma/automation/{StateExportReceiver,StateExportService,ExportControl,AutomationAuth}.kt` |
| File dialog | the family's one dialog for saving, opening and choosing a directory, ported from 白い熊 走査 (`shiroikuma.sosa.sk`); rules of names and searches are never changed here but taken over from 書類管理 (`SkTagNames.kt`). Only `SkFileChoice.kt` may open Android's picker, as the fallback without “All files access”. `SkFileHouse.kt` gives the ported files this app's roles and widgets; words in `SkFileText.kt` | `shiroikuma/files/` in `androidMain`; reached through `FilePicker.android.kt`, `PhotoPicker.android.kt`, `SkPlatform.android.kt`, `SkExportImportPanel.android.kt`; section `FILES` of the UI page |
| Share dialog | the family's share dialog with the editor of its pills, in place of the system's sheet; ported from 白い熊 走査 (dialog, editor, pictures) and 白い熊 空中線 (`SkShare.kt`, which also sends text and links). What it keeps is `OngakuUi.share`. **Nothing else may start a share**: both ways out go through `SkShare.open` | `shiroikuma/share/` in `androidMain`; `OpenUrl.android.kt`, `ShareImage.android.kt`; drawn by `SkPlatformHosts()` in `App.kt`; `<queries>` in the manifest; section `SHARE` of the UI page |
| Access to all files | asked for once at every start by hand while it is not granted; `SkLaunch` keeps it and the start dialogs of `App.kt` and `HomeScreen.kt` from standing over each other | `shiroikuma/files/SkStartAccess.kt`, drawn by `SkPlatformHosts()` |
| Android Auto colours | car theme + runtime slots | **in `core`**: `media/media3/.../carapp/SkCarColors.kt`, `res/values/shiroikuma_car.xml`; manifest `androidx.car.app.theme` |

## The theming architecture — read this before chasing a grey

The house look reaches stock SimpMusic through `OngakuUi.applyTo()`, which expresses our slots as a
Material 3 `ColorScheme`, so ordinary composables are restyled without being touched. What cost a
whole evening was everything that does **not** read that scheme. Four causes, each of which made a
whole class of surface stay grey or white, and each of which a rebase can silently reintroduce:

1. **`surfaceTint`.** Material lightens an elevated surface by blending the tint into it. Setting it
   to the accent drifted every card, sheet and app bar off black. It is pinned to `surface`, making
   the overlay a no-op — a raised surface is raised by its **border**, not by turning grey.
2. **The force-dark literals.** `rememberSurfaceDarkColors()` (`SurfaceDarkColors.kt`) and
   `typo(forceDark = true)` (`Typo.kt`) hardcode `#242424` / `Color.White` / `#A8A8A8` for the
   immersive screens — artist, album, playlist, the player, and every sheet opened from them. No
   colour scheme reaches those. Both now branch on `LocalOngakuUi.enabled` first.
3. **Artwork-derived backgrounds.** `Palette?.toImmersiveBackground()` (`UIExt.kt`) derives the
   album/playlist/artist page colour from the cover's dominant swatch and merely darkens it, and the
   player ramps its backdrop out of the same palette. A grey-blue sleeve therefore gave a grey-blue
   page. Both are flat `PLAYER_BG`/`BG` with our theme on.
4. **Draw order.** `skSideBorders()` originally used `drawBehind`, which paints *under* the
   children — every opaque background covered the rules, so they appeared only in the gaps where
   nothing happened to paint. It uses `drawWithContent` and draws them after the content. **Any
   overlay we add on a container must do the same.**

Beyond the causes there is a **mechanical layer**: ~110 `Color.White` literals across the player and
the five immersive screens, the hand-rolled `if (forceDark) Color.White` content colours in
`AdapterItems`/`FullWidthItems`, the lyrics' three module-level dim greys, the filled-heart drawable
that nothing tinted, and `seed` on active shuffle/repeat. These go through `skOnPlayer()`,
`skContentColor()`, `dimOriginal()`/`lyricCurrent()` and the accent respectively. **If upstream adds
one more literal of the same shape, git merges it cleanly and the fork silently loses ground** —
which is what the regression greps in the sheet's heading 9 exist to catch.

Two shape rules worth keeping: `ElevatedCard` has **no** `border` parameter (it separates itself by
elevation tint, invisible on flat black), so cards are framed through `Modifier.skCardFrame()`; and
`PlayCircle`/`PauseCircle` are filled **disc** glyphs, so the transport button is drawn as a black
circle + accent ring + bare `PlayArrow`/`Pause` glyph rather than by tinting the disc.

Lyrics carry a deliberate inversion: a line **not** being sung is yellow and the line being sung is
**white** (`LYRIC_ACTIVE`), word-by-word included — the current line is marked by going white
against yellow rather than by everything else going faint (白い熊, 2026-08-16).

### The family look reaches upstream by import lines — run the script after every sync

Buttons, switches, dialogs, menu items, marks, sliders and toasts are **drop-ins** in
`shiroikuma/m3/SkM3.kt`: each carries Material's name and parameters, so an upstream screen takes
it by one changed import and its call sites stay as upstream wrote them. Compose's named colours in
upstream's screens (`Color.White`, `Color.Black`, the greys, red, green) are rewritten to
role-backed names. **`tools/shiroikuma/apply_imports.py` makes both changes; run it after every
rebase, and `--check` must then report 0 files.** A new upstream screen is unthemed until it has
run. Exempt: `ValueSlider.kt` (the state-driven `Slider` overload), `ui/theme/`, `ui/icon/`, and
the pictures that leave the app (share cards, Wrapped, the receipt) and the sync screens' QR codes.

Hooks that are not import lines, each marked `// shiroikuma fork:` — `SettingItem` and
`SettingGroup`, `ActionButton` / `CheckBoxActionButton` / `SheetSurface` in `ModalBottomSheet.kt`,
`NowPlayingExpressiveTheme`, `isLiquidGlassEnabled` in `App.kt` and `MiniPlayer.kt` (through
`skGlass`), and the two `SkDestructive` wrappers round confirmations that delete.

Three traps worth knowing: `App()` reads the glass switch **before** it enters `AppTheme`, so
`skGlass` reads `SkLive.ui`, not `LocalOngakuUi`; a settings row's left rule is **drawn**, never
laid out with an intrinsic height, because a row may carry a layout that cannot answer one; and a
heading underlined as wide as its words is sized with `IntrinsicSize.Max` — with `Min` a Japanese
title shrinks to one character.

### Fork behaviour is settable, not baked in

白い熊's standing instruction is that the UI page hold **all our changes and modifiable configs**, so
the fork's behavioural departures from stock are switches under **Fork behaviour** rather than
decisions hardcoded: flat player backdrop, flat page backgrounds, flat surfaces instead of liquid
glass, players in the theme's colours, traced transport button, traced action buttons, house mini
player, band side rules, frames, and Home reloading by itself after a failed load. Each defaults to the fork's
behaviour and restores upstream's when turned off — which also makes the section a way to see
exactly what the fork changed, one switch at a time.

Each flag is read by the helper that already owns that decision (`skCardFrame`, `skSideBorders`,
`skDialogFrame`/`skDialogBorder`, `skTracedAction`/`skOnAction`) or at the one call site that does
(`toImmersiveBackground`, the player backdrop, `PlayerControlLayout`, `MiniPlayer`). **A new
behavioural change gets a flag at the same time it gets its code** — that is the rule, not a
nice-to-have.

### Known gaps

- The **removed upstream surfaces** — the in-app updater, the “unofficial build” lock, the app-icon
  picker, the blog-promo dialog, the blog-RSS worker, the launch banners, the lyrics promo line and
  the footguns dialog — are deliberately *not* switchable: the updater can only ever offer
  upstream's APK, which cannot install over ours, the lock would shut the fork out of itself, the
  picker offers upstream's icons under our label, and the rest is upstream's own promotion. They
  are removals, not preferences.
- **The remote config is still fetched** (`CommonRepositoryImpl`, in `core`): it is the request
  that carries the TIDAL credentials. Nothing in the fork reads its `promos` block.
- **Artwork-tinted page backgrounds go through `rememberPaletteColor()`** (`UIExt.kt`) since 2.3.0.
  The flat-page switch is read inside it; a new immersive screen that calls it with no `pick` is
  flat by itself, one that derives its own colour is not.
- **The regression greps cover `ui/screen/{player,other,library}` only.** Upstream moved the
  fullscreen lyrics sheet into `ui/component/FullscreenLyricsContent.kt` with every stock literal
  intact, and no grep saw it. After a sync, also compare how often each `sk…` helper is used per
  file against the previous tip.
- **Cast and Last.fm** are gated by `isFullBuild` at **build** time, so they cannot be runtime
  switches. Flipping them means a rebuild (see the FOSS note above).

---
