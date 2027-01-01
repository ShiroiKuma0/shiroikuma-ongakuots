# Changelog — 白い熊 音楽乙

白い熊 音楽乙's own history, newest first. Every release has a section `## <version> — <date>`
with our changes under `### 白い熊 音楽乙` and the upstream SimpMusic notes it newly contains under
`### Upstream SimpMusic <range>`. Upstream keeps no `CHANGELOG.md` of its own; its notes come from
`changelogs/<version>/`, `fastlane/metadata/android/en-US/changelogs/`, its GitHub release bodies,
and between releases from the commit bodies on `upstream/dev` and in the `core` fork. Upstream's
full release history: <https://github.com/maxrave-dev/SimpMusic/releases>.

Fork versions read `<upstream>+<base date>.<HH-MM UTC>.g<sha8>+<NNN>`: the middle group pins the
upstream commit the build sits on, and `NNN` restarts at `+000` on every new pin. The installed
`versionCode` is a plain number, one higher with every build; builds up to `+020` used
`<upstream code> * 10000 + <build>` instead.

## 2.9.0+2026-12-28.08-35.g98e410ac+004 — 2027-01-01

### 白い熊 音楽乙

- **UI page: a search field** above the chip index. It finds every heading, row, explanation and
  option of the page, in English and Japanese at once, whichever is set. A tap on a hit unfolds the
  section, scrolls to the item and lets it flash for about three seconds.
- **Editor of a share pill**: violet is no longer among the colours offered; eight stay. A pill that
  has it keeps it.
- **Share dialog**: a mail with a fixed receiver shows the direct targets too, when it carries a file
  or a text. The target gets the files, each with its own type, or without files the text, never the
  address.
- **Desktop reference test**: it runs again; it had no theme to draw with.

## 2.9.0+2026-12-28.08-35.g98e410ac+003 — 2026-12-31

### 白い熊 音楽乙

- **The access to all files is asked for at the start**: as long as it is not granted, every start by
  hand asks for it once, over the first screen, with “Grant” and “Not now”. It waits for other
  dialogs, the lock screen and calls, and does not come when a link opens the app.
- **UI page, section “File dialog”**: the row of the access always shows the present state.

## 2.9.0+2026-12-28.08-35.g98e410ac+002 — 2026-12-31

### 白い熊 音楽乙

- **Our own share dialog** in place of the system's sheet, for every share of the app: links to
  songs, albums, playlists, artists and podcasts, the listening room, share cards, lyrics, the
  yearly review, the app log. Every app that takes what is shared is a pill; held and moved it finds
  its place, held and let go it shows its menu. The order is kept.
- **Direct targets**: a chat or a paired device inside another of our apps as a pill of its own, by
  “Add…”.
- **The editor of a pill**: name, icon (25 glyphs, any app's icon, any picture), colour with sliders
  and a live preview, and the colour for frame and text too.
- **UI page, section “Share dialog”**: resetting the arrangement, and the colours. Order, hidden
  apps, direct targets and edits travel in the export, and “Reset all” leaves them alone, as it does
  the tag list.

## 2.9.0+2026-12-28.08-35.g98e410ac+001 — 2026-12-31

### 白い熊 音楽乙

- **Our own file dialog** in place of Android's picker, for everything the app saves, opens or
  chooses: the backup and restore in Settings, the import of converted playlists, the picture of a
  playlist's cover, the directory and the archive of Export / Import, a font file, the tag list. It
  has the five looks of the list, the places menu, the scroll grip, and the search by name, tags and
  regular expression in the open directory and all below it, with the filters above the results.
- **Access to all files** is declared for it and granted on the phone; the dialog asks for it the
  first time. Where it is refused, Android's picker is used as before.
- **UI page, section “File dialog”**: the access, the tag list file that all apps share, and the
  colours of the dialog, each settable.
- The backup directory may be a real path. One chosen before, through Android's picker, keeps working.

## 2.9.0+2026-12-28.08-35.g98e410ac+000 — 2026-12-30

### 白い熊 音楽乙

- **Upstream sync** onto `98e410ac` (2026-12-28 08:35 UTC), the pin `2.9.0+2026-12-28.08-35.g98e410ac`.
  The build counter restarts at `+000`; upstream's version stays 2.9.0 / 66.
- **Japanese for the new strings** — AI apps (the “Let AI apps control” rows, the MCP setup steps,
  the activity lines), Siri and Shortcuts, the YouTube sign-in expiry, the queue editing and the
  session playlists. Names that stay in English are kept as they are.
- **De-branding** of the four new strings that named SimpMusic, in every locale.
- **Colour tokens** of the fork’s theme (the app colours and the semantic colours) are restored after
  the replay, so the theme compiles and paints as before.
- **白い熊 車** stays an accepted car host beside upstream's official AARE release.
- The duplicate R8 keep rules for `java.lang.management` are gone; upstream carries them now.

### Upstream SimpMusic 72c5a098 → 98e410ac (dev)

- **Queue like Spotify's**: the queue continues and reorders the way Spotify's does, listening
  sessions can be opened, AI tools can use SimpMusic, and the car lights are dropped.
- **Loading and Home**: three hopping dots while loading, grid shelves on Home, and titles that
  come to rest.
- **Sound**: songs with a named audio track have sound again (protobuf fields kept through R8);
  videos with no 256 kbps sound load; a picture-only stream is never played as a song's sound;
  a video steps down to the best sound left instead of HLS.
- **Links** to albums, podcasts and radios open the right page.
- **Backup** no longer closes the app every few days or interrupts playback.
- **Artwork** for YouTube mixes is asked for at the size shown; the session artwork is capped at
  the ROM's own limit.
- **Lyrics** draw Hindi and other Indic words.
- **Cast** plays the next track when the receiver finishes one; Analytics counts only songs that
  really played.
- **iPhone**: Siri and Shortcuts, a launch-crash fix, sign-in expiry notices.
- **Desktop** is rewritten in Rust on a headless Kotlin server (Desktop only).
- **Licence**: section 7 terms and a licence header in every source file.

## 2.9.0+2026-12-20.14-06.g72c5a098+002 — 2026-12-23

### 白い熊 音楽乙

- **The car screens speak Japanese throughout.** The last English literals in the Android Auto
  screens — the “Queue” title, “Queue is empty”, the “Search songs” hint, “No results” and
  “Nothing to show” — are string resources now, with their Japanese (キュー, キューは空です,
  曲を検索, 何も見つかりませんでした, 表示する項目はありません).

## 2.9.0+2026-12-20.14-06.g72c5a098+001 — 2026-12-23

### 白い熊 音楽乙

- **白い熊 車 is a car host.** The car app service of a release build accepted only the hosts on
  the Car App Library's sample list, so 白い熊 車 (`shiroikuma.kuruma`) was refused with
  “Unrecognized host”. It is now allowed by its release signing certificate; Google's Android
  Auto keeps working as before.

## 2.9.0+2026-12-20.14-06.g72c5a098+000 — 2026-12-20

### 白い熊 音楽乙

- **Upstream sync** (build `2.9.0+2026-12-20.14-06.g72c5a098+000`). The pin moves from `a48c6881`
  (2026-12-19 06:27) to `72c5a098` (2026-12-20 14:06): 1 upstream commit in the app and 1 in
  `core` (`1670c8c` → `18c06ca`). Upstream's version stays 2.9.0 / 66. The build counter restarts
  at `+000`.
- **Feature tips in the house look.** Upstream's coach marks draw a white bubble; with our theme
  on, the bubble is the menu ground framed in the border colour with the text colour inside, and
  its caret is a filled triangle of the frame colour. Always framed, so it never vanishes into the
  scrim.
- **No launch banner to wait for.** Upstream holds Home's tips until its promotion banner has been
  decided; that banner is gone here, so Home's tips wait only behind Home's own dialogs.
- **Help & feedback stays out.** Upstream moved its two tip switches into that group; they now sit
  in a group of their own, “Tips”, at the top of Settings. The Home avatar tip no longer mentions
  Help & feedback.
- **The new screens** (Android Auto, Scrobbling) and the tips popup take the house widgets and
  colours (`apply_imports.py`).
- **Release build fixed for LAN cast.** Ktor's server code, which upstream's LAN cast proxy now
  pulls in, refers to `java.lang.management`, which Android lacks; R8 stopped the release build on
  it. Two `-dontwarn` lines in `androidApp/proguard-rules.pro` let it through (Ktor catches the
  missing class at run time).
- **Japanese** for all 144 new strings, and a Japanese file for the Android Auto strings in `core`,
  which had none. Eight new strings name 白い熊 音楽乙, not SimpMusic, in English and Vietnamese,
  and so does the car's “Quick add” hint.

### Upstream SimpMusic `a48c6881` → `72c5a098` (2.9.0)

- **LAN cast**: play to TVs and speakers on your network — DLNA/UPnP, Sonos and FCast — from the
  Output sheet. Receivers get the music through a local proxy, never a YouTube address. No volume
  control on receivers.
- **Android Auto page** (Settings › Android Auto): playlists pinned on the car's Home and a
  Quick-add action that puts the playing song into a chosen playlist.
- **Car lights**: the app's theme colours sent to Magic CarLight lights over Bluetooth LE, with
  auto-connect and per-zone colours. New Bluetooth permissions (location only up to Android 11).
- **Scrobbling page** (Settings › Scrobbling): Last.fm, ListenBrainz with a custom server
  (Maloja, Koito …), and new **Libre.fm** and **teal.fm**. Last.fm stays unavailable in this
  FOSS build.
- **Feature tips**: 31 one-time coach marks beside controls you have not tried; “Show tips” and
  “Show tips again” in Settings.
- **Fixes**: Android Auto no longer empties a queue it has just loaded (and no longer crashes the
  cast wrapper with it); Android Auto's Home cards show the artist instead of the word “Song”.
- **Toasts** that say why a LAN cast ended, including one that ended in the background.
- The database moves to version 35 (`car_pinned_playlist`), migrated automatically.

## 2.9.0+2026-12-19.06-27.ga48c6881+000 — 2026-12-20

### 白い熊 音楽乙

- **The family's filter look** (first built in
  `2.8.0+2026-12-13.17-26.g0659635a+002`). One set of parts in `shiroikuma/SkFilters.kt`: a
  search field that is always visible, with the count “found / total” and a ✕ that clears every
  filter; a share bar of exclusive states; a row with only what is on as tokens (the pinned
  filters while nothing is) and a fold button with a badge; and the fold-under, a framed panel
  that opens in place, one line per group, with “All / Less” and “Clear”. A chosen filter has a
  thick frame, bold text and a soft glow, never a fill. Held, a chip vibrates once and can be
  carried within its group, or up into the row to pin it; held and let go, it says what it does,
  with a way to the filter settings.
  - **Your own playlists:** the search sits under the header and is held at the top, its results
    in place of the list (no more overlay); “Sort by” moved from its sheet into the fold-under,
    and an order other than “Older first” is a token. “Change order” / “Done” is a pill and
    translated.
  - **The app log:** the levels are a share bar (info, warnings, errors, each as wide as its
    share) and a “Level” group with counts; a level shows that level only. The count shows the
    lines found out of all.
  - **YouTube playlists and the Library lists** (Favourite, Downloaded, Cached, Most played,
    Replay Mix, the recaps and top lists, followed artists): the search field is always there,
    with its count, in place of the magnifier.
  - **UI page:** a new section “Filters” — the frames, the glow, the share bar's height and
    dimming, the badge, and the colours of every part, with a preview; “Reset filter order” in
    Maintenance. Open state, size, order and pins are kept per screen and travel in the export.
- **Repository:** our guide moved to `.claude/CLAUDE.md`; upstream's root `CLAUDE.md` stays as
  upstream writes it and is no longer loaded by our sessions.
- **Upstream sync** (build `2.9.0+2026-12-19.06-27.ga48c6881+000`). The pin moves from `0659635a`
  (2026-12-13 17:26) to `a48c6881` (2026-12-19 06:27): 7 upstream commits in the app and 3 in
  `core` (`a2fcc46` → `1670c8c`). Upstream's version moves to 2.9.0 / 66. The build counter
  restarts at `+000`.
- **Help & feedback removed.** Upstream's new links to SimpMusic's Discord, GitHub issues and
  Reddit — in the Home avatar menu and at the top of Settings — are taken out, like the rest of
  upstream's promotion.
- **The new screens** (Media quality, Secure DNS, the download card, the date-range dialog, “You
  and the artist”) take the house widgets and colours (`apply_imports.py`).
- **Japanese** for all 73 new strings; “Downloaded music only” names 白い熊 音楽乙, not SimpMusic.

### Upstream SimpMusic `0659635a` → `a48c6881` (2.9.0)

- **Downloaded music only**: a switch that keeps the app off the internet, so only downloaded
  songs play.
- **Secure DNS**: names are looked up over HTTPS through Cloudflare, Google, AdGuard, Quad9 or a
  server of your own, with no fallback to plain DNS.
- **Proxy**: covers every connection — playback, downloads and images — and applies without a
  restart.
- **Media quality**: audio and video quality set separately for Wi-Fi, mobile data and downloads;
  smaller artwork on mobile data.
- **Downloaded playlists pick up new songs**, checked at most every 6 hours (on Wi-Fi on phones).
- **Pause all, Resume and Retry**: a card at the top of Library → Downloaded.
- **Analytics**: top genres, listening sessions and a custom date range; a song's info sheet lists
  its genres.
- **You and <artist>**: the artist page shows your plays, listening time, first play and most
  played song.
- **Share as image**: songs, albums, playlists, local playlists and artists as a picture card.
- **YouTube transcript for videos** and **auto-generated captions**: two switches.
- **Pause when muted** on Android and Desktop.
- **Audio analysis**: with “Help build lyrics database” on (off by default), a listened song
  also sends its loudness, length, BPM, key and genres to SimpMusic Lyrics.
- Fixed: Endless queue stopped at the end of Favorites, Downloaded and other built-in lists;
  NetEase and KuGou lines now end when the singing stops; Desktop fixes.

## 2.8.0+2026-12-13.17-26.g0659635a+000 — 2026-12-14

### 白い熊 音楽乙

- **Upstream sync** (build `2.8.0+2026-12-13.17-26.g0659635a+000`). The pin moves from `0f3dc8cc`
  (2026-12-13 06:15) to `0659635a` (2026-12-13 17:26): 3 upstream commits in the app and 1 in
  `core` (`7db5622` → `a2fcc46`). Upstream's version stays at 2.8.0 / 65; the database moves to
  v32 (two new tables, migrated by itself). The build counter restarts at `+000`.
- **The seek bar keeps the house colours.** Upstream removed the player's shared seek-bar colour
  with its crossfade rainbow; the Classic player's bar takes the PROGRESS colour again, and the
  fullscreen lyrics page's bar the player's text colour, as before.
- **The new equalizer, effects, crossfade label and slider handover** take the house widgets and
  colours (`apply_imports.py`).
- **Japanese** for all 32 new strings (saved presets, a curve per device, chorus and flanger,
  distortion, crossfeed, night mode, mono and balance).

### Upstream SimpMusic 0f3dc8cc..0659635a

- **Saved equalizer presets and a curve per output** (`0659635a`, `core` `a2fcc46`). Your own
  curves can be saved, named and deleted; with “Separate curve for each device” on, each output
  (headphones, speaker, Bluetooth) keeps its own curve, and the panel says which one is being
  edited.
- **Five more audio effects**, all off by default: chorus and flanger, distortion, crossfeed
  (bs2b, for headphones), night mode (lifts the quiet parts) and mono with balance.
- **Now Playing no longer redraws itself every frame** (`826c5d9d`). A never-ending rainbow hue
  recomposed the whole player in every style, paused or playing; phones ran hot with the player
  open.
- **A new crossfade look**: the two covers change places beside a lit “Crossfading” label, and
  the outgoing song's bar runs back to the incoming song's place.
- **Still backdrops are blurred once**, on a background thread (Apple Music frosted cover and
  mesh, SoundCloud's lower cover, the band over animated artwork).
- Desktop: no crash when the window turns narrow with liquid glass on; the Linux mpv slice gains
  `flanger`. iOS: the 60 fps cap is gone, and backups are compressed (`2bf98ba4`).

## 2.8.0+2026-12-13.06-15.g0f3dc8cc+000 — 2026-12-13

### 白い熊 音楽乙

- **Upstream sync** (build `2.8.0+2026-12-13.06-15.g0f3dc8cc+000`). The pin moves from `d119b35b`
  (2026-12-12) to `0f3dc8cc` (2026-12-13): 2 upstream commits in the app and 2 in `core`
  (`7f5fa88` → `7db5622`). Upstream's version stays at 2.8.0 / 65. The build counter restarts
  at `+000`.
- **Text size works with the 白い熊 音楽乙 UI typography.** Upstream's new Small / Default / Large
  setting scales every style that `typo()` returns, our font, size and weight from the UI page
  included, so the two multiply instead of one overriding the other.
- **The fork's lyric colours stay on Apple Music-style lyrics.** Upstream now draws the words
  still to come in see-through white. With our theme on, they stay the house yellow and the
  sung part goes white; with it off, upstream's new colours apply.
- **The new block, lyrics-sources and Find other lyrics sheets** take the house widgets and
  colours.
- **Japanese** for all 38 new strings (the block list, lyrics sources, Find other lyrics,
  sleep timer by songs, Pause when muted, Resume long tracks, Skip disliked songs, recognition
  history, text size). The three new source names and the eight new language names stay
  untranslated, as the existing ones do.

### Upstream SimpMusic d119b35b..0f3dc8cc

- **Lyrics sources in your own order** (`9b3944c8`, `core` `8f392f0`). The single “Main lyrics
  provider” becomes a list of all eight sources, which you can reorder and switch off one by
  one. The app asks them from the top. “Prefer word by word” keeps looking further down when a
  source has only line-synced lyrics.
- **Find other lyrics** in the song menu searches every source that is on, and the copy you
  pick stays with that song until you go back to automatic lyrics (database v30).
- **Three new lyrics sources: lrc.red, KuGou and NetEase.** All three are unofficial; KuGou
  and NetEase credits at the start of a song are dropped.
- **Word-timed TTML syllables are joined into words**, so BetterLyrics no longer splits
  “beau ti ful” into three words.
- **Romanization for eight more languages**: Bengali, Gujarati, Tamil, Telugu, Kannada,
  Malayalam, Greek and Georgian.
- **Text size** in Settings › Interface: Small (90%), Default or Large (110%), for the whole
  app.
- **Block a song or an artist** from the song menu (`0f3dc8cc`, `core` `7db5622`). Blocked songs
  and artists stay out of radio, Endless queue, Home and the More pages; playlists, albums,
  search and artist pages are unaffected. The list is in Settings (database v31).
- **Skip disliked songs** (off by default): the app now keeps YouTube's own rating of each
  song, skips the ones you disliked, and still plays one you tap yourself. The dislike row in
  the song menu can now also remove a dislike.
- **Pause when muted** (off by default): playback pauses when the volume reaches zero and
  resumes when it comes back.
- **Resume podcasts and long tracks** (on by default): podcasts and tracks of 10 minutes or
  more start where you left off; the 200 newest positions are kept.
- **Sleep timer by songs, End of queue and End of album**: the stop follows pauses, seeks and
  speed changes, and the last track does not crossfade into the next.
- **Recognition history**: the 200 newest recognized songs, behind a button in the
  recognition sheet.
- **Upcoming lyric lines are easier to read** in the Apple Music-style lyrics.

## 2.8.0+2026-12-12.07-15.gd119b35b+000 — 2026-12-12

### 白い熊 音楽乙

- **Upstream sync onto SimpMusic 2.8.0.** The pin moves from `9b722042` (2026-12-11) to
  `d119b35b` (2026-12-12): 10 upstream commits in the app and 3 in `core` (`30ff785` →
  `7f5fa88`). Upstream's version moves from 2.7.0 / 64 to 2.8.0 / 65. The build counter restarts
  at `+000`. The rebase met only the README (ours kept) and the `core` pointer; no new
  user-visible strings.

### Upstream SimpMusic 9b722042..d119b35b (2.8.0)

- **Kotlin 2.5.0 and Compose Multiplatform 1.13.0 stable** (`693fff1a`, `2c8fe970`): KSP 2.3.15,
  material3 1.5.0, `compose-bom` 2026.11.01 — the whole app is built with a new compiler and the
  stable UI toolkit.
- **Newer stream extractors** (`693fff1a`): PipePipe `78e6f0d162`, BravePipe `405cae1209`.
- **Dependency updates** (`ddd09a7a`): coil 3.7.0, haze 2.2.0, liquid glass (backdrop) 2.0.2,
  QuickJS 1.1.3, Kermit 2.2.1, Kotaml 0.114.0, Sentry 8.68.0 (not in the FOSS build).
- **The Lyricsfile reader is rebuilt for Kotaml 0.114** (`core` `49a0ecf`), so LRCLIB's
  word-synced lyrics keep parsing.
- **Discord Rich Presence loads its logo from `api.simpmusic.org`** (`core` `3baf76b`).
- **iOS** syncs over CIO so App Transport Security no longer blocks pairing, retries through the
  Local Network alert (`core` `7f5fa88`), and runs Smart downloads when the app opens
  (`95055d86`). Not built here.
- Version 2.8.0 / 65 with its store changelogs, a README rewrite and a new dependency graph, and
  the iOS IPA built in the release workflow (`ddd09a7a`, `06857e4d`…`d119b35b`). The 2.8.0
  features listed in upstream's release notes (ListenBrainz, Kilo translation, the listening
  calendar, playlist import, AI-artist skip, Listen Together QR codes, the liquid glass slider,
  16/32 GB cache) already reached us through earlier syncs.

## 2.7.0+2026-12-11.09-29.g9b722042+000 — 2026-12-11

### 白い熊 音楽乙

- **Upstream sync.** The pin moves from `d71f3064` (2026-12-10) to `9b722042` (2026-12-11): 2
  upstream commits in the app and 3 in `core` (`2cf99ec` → `30ff785`). Upstream is still 2.7.0 /
  64. The build counter restarts at `+000`. The rebase was clean; no new user-visible strings.

### Upstream SimpMusic d71f3064..9b722042

- **Player cache limits of 16 GB and 32 GB** (`core` `d3c5a18`, PR #52 by Phoenix1808). Settings ›
  Storage › player cache size gains two steps between 8 GB and ∞.
- **iOS sheets get one corner radius fitted to the screen** (`9b722042`, `iosSheetCorner()` in
  `ModalBottomSheet.kt`). Android keeps its concentric corners; nothing changes here.
- **iOS** shows its Documents as a “SimpMusic” directory in the Files app, holding the automatic
  backups and downloads, and moves the app's own data to Application Support (`9b722042`, `core`
  `30ff785`); automatic backups no longer pop up the export sheet; login WebViews keep YouTube's
  universal links inside them; the IPA is signed ad hoc so sideloaders install over an Xcode build,
  and the Swift side moves to Swift 6 (`f4a4b745`). Not built here.

## 2.7.0+2026-12-10.17-41.gd71f3064+000 — 2026-12-10

### 白い熊 音楽乙

- **Upstream sync.** The pin moves from `db8a0340` to `d71f3064` (both 2026-12-10): 1 upstream
  commit in the app and 1 in `core` (`66ff6a4` → `2cf99ec`). Upstream is still 2.7.0 / 64. The
  build counter restarts at `+000`.
- **Upstream's Crowdin pull is de-branded in every locale.** About 11 000 new translated lines
  arrived (Arabic, Azerbaijani, Bulgarian, Catalan, Persian, Finnish, Hindi, Dutch, Portuguese,
  Thai and more now translated in full); every string whose English reads “白い熊 音楽乙” says so in
  every language too. The names of upstream's own services (SimpMusic Lyrics, SimpMusic Charts)
  stay.
- **The automatic backup's description names the real directory** —
  `Downloads/shiroikuma-ongakuots` — in every language; several translations said
  `Downloads/SimpMusic` or `Downloads/白い熊 音楽乙`.
- **Japanese**: our own translations stay where upstream now ships its own for the same keys (the
  ListenBrainz, Listen Together QR, analytics calendar and milestones, AI-artist, liquid-glass and
  system-font strings); upstream's reworded import description and its two new import strings are
  taken.

### Upstream SimpMusic db8a0340..d71f3064

- **Import playlists from a Spotify or Apple Music link file** (`d71f3064`, `core` `2cf99ec`).
  Settings › Import playlists also accepts the file simpmusic.org's link converter writes for a
  Spotify or Apple Music playlist or album: every track is looked up on YouTube Music by title,
  artist and length (never just the top hit), with a “Finding songs on YouTube Music” progress bar
  that can be cancelled, since nothing is written until the search ends. Tracks not found are left
  out and counted in the result.
- **Translations synced from Crowdin** for 30 locales.
- **The mini player asks for 30 frames a second** while it is the only thing moving — meant for iOS,
  where every frame redraws the whole window; on Android it is only a preference.
- **iOS** drops download marks whose file is gone. Not built here.

## 2.7.0+2026-12-10.12-31.gdb8a0340+000 — 2026-12-10

### 白い熊 音楽乙

- **Upstream sync.** The pin moves from `be0b1980` to `db8a0340` (both 2026-12-10): 1 upstream
  commit in the app and none in `core`. Upstream is still 2.7.0 / 64. The build counter restarts at
  `+000`. Nothing changes in the Android app.

### Upstream SimpMusic be0b1980..db8a0340

- **iOS builds take their version from the version catalog** (`db8a0340`). An Xcode build phase
  writes `version-name` and `version-code` from `gradle/libs.versions.toml` into the built
  `Info.plist`, so an IPA no longer reports 1.0. iOS only; the Android app is untouched.

## 2.7.0+2026-12-10.10-25.gbe0b1980+000 — 2026-12-10

### 白い熊 音楽乙

- **Upstream sync.** The pin moves from `5f4321aa` (2026-12-09) to `be0b1980` (2026-12-10): 2
  upstream commits in the app and 1 in `core`. Upstream is still 2.7.0 / 64. The build counter
  restarts at `+000`.
- **The new “Liquid glass look” slider is themed and translated.** It takes the family's slider
  (`apply_imports.py`), its glass veil reads the role-backed black and white, and its four strings
  have their Japanese. It shows only while liquid glass is on, that is with “Flat surfaces instead
  of liquid glass” turned off under Fork behaviour.
- **The usage statistics stay inert** on this FOSS build, as before.

### Upstream SimpMusic 5f4321aa..be0b1980

- **Liquid glass look slider** (`be0b1980`). Settings › User interface gets a Clear ↔ Tinted slider
  under the liquid glass switch, after iOS 27's Appearance › Liquid Glass, shown only while glass
  is on. The middle is the look glass always had; towards Clear the blur and the veil thin out,
  towards Tinted the glass frosts over. The glass on screen follows the thumb while it is dragged,
  and the value is stored on release.
- **Usage statistics send no country of the app's own any more** (`245447a1`, Full builds only).
  The daily lookup of the country YouTube places the connection in is removed, and the settings
  report gains the slider's value. In `core` (`66ff6a4`) `detectedCountry()` and
  `getYouTubeCountry()` are deleted with it.
- **iOS** sends an `app.open` transaction per launch and turns on `sendDefaultPii`, like Android
  and Desktop (`245447a1`). Not built here.

## 2.7.0+2026-12-09.16-54.g5f4321aa+000 — 2026-12-09

### 白い熊 音楽乙

- **Upstream sync.** The pin moves from `71bf2339` (2026-12-08) to `5f4321aa` (2026-12-09): 25
  upstream commits in the app and 16 in `core`, nearly all of them the iOS port. Upstream is still
  2.7.0 / 64. The build counter restarts at `+000`.
- **Upstream's new Japanese translation is not taken where we already had our own.** Upstream
  pulled a Japanese translation for about 150 strings that the fork had translated itself; ours
  stays for every one of them. For the two strings upstream had translated before and now
  reworded (`keep_backups_format`, `login_sync_unreachable`) its new wording is taken.
- **The new translations are de-branded** in 17 locales: every newly translated string whose
  English text names the app carries “白い熊 音楽乙”, by the same rule as the English file.
- **Upstream's promotion rows and updater subtitle stay out of Settings**, although upstream
  edited inside those blocks in this range.
- **The usage-statistics ledger stays unused**: the settings report returns before it reaches the
  new `UsageStatisticsRepository`, because this FOSS build installs no reporter. No
  `usage_statistics.preferences_pb` is written.
- “Other devices” in the output sheet reads 「ほかの端末」.

### Upstream SimpMusic 71bf2339..5f4321aa (`core` 1332ef9..56112e8)

- **iOS port** (#3042, `core` #80): an iPhone app with its own `iosApp`, `iosFramework` and
  `iosMain` sources, AVAudioEngine playback, crash reporting and IPA workflows. It is built only
  with the Gradle property `enableIos`; the Android build does not contain it.
- **Shared code no longer calls the JDK directly**: time stamps, number and speed formatting, file
  writes and text normalisation go through per-platform functions. Nothing changes on Android.
- **Bottom sheets on displays with a small corner radius** (#2990): a sheet gets square corners
  instead of crashing with a negative radius, as on the Galaxy S24 Ultra.
- **Output sheet**: a row “Other devices” / “AirPlay and Bluetooth” that opens the system's route
  picker on iOS; on Android it does nothing.
- **Settings**: the Android-only rows also show on iOS, which gets an Audio group of its own.
- **Usage statistics** (Full builds only): settings are counted once per device per day with a
  +1/−1 ledger kept in `usage_statistics.preferences_pb`; an `app_version` attribute is added.
- **Login Sync and Library sync**: the network-interface and socket code moved into per-platform
  files; the wire format is unchanged.
- **Translations**: new strings pulled from Crowdin in 20 locales; Hebrew and Indonesian copied to
  the legacy `iw` and `in` directories.
- **Build**: `sentry-kmp` 0.30.0 and `coil-network-core` in the version catalogue, two
  Kotlin/Native cache flags in `gradle.properties`.

## 2.7.0+2026-12-08.12-57.g71bf2339+001 — 2026-12-09

Builds `+020` and `+021` (pin `15b28272`) and `+000` (pins `40e2a3b4` and `71bf2339`) were not
released; their changes are all here.

### 白い熊 音楽乙

- **Home reloads by itself when it could not load.** Home asked YouTube once, when first shown, and
  a failed first request (for example while a firewall such as Kōjiki's block-background-apps rule
  still holds the app back) left it on “Can't connect” until Retry. While Home is empty and in
  front it now tries again after 2, 5 and 10 seconds and then every 30 seconds, starting over each
  time the app returns to the front. Switch: UI page › Fork behaviour › Loading › “Reload Home by
  itself”, on by default.
- **The Retry button on “Can't connect” has its label again**: it was drawn in the page colour,
  black on our outlined pill.
- **Upstream syncs.** The pin moves from `95461b15` (2026-12-07) through `15b28272` and `40e2a3b4` to
  `71bf2339` (2026-12-08): 5 upstream commits in the app and 5 in `core`. Upstream is still 2.7.0 /
  64. Nothing of ours was dropped.
- **Upstream's usage statistics reach nothing in this FOSS build**: `crashlytics-empty` installs no
  reporter, so every `Telemetry` call does nothing and the YouTube country lookup never runs. Its
  “Share usage statistics” row is not added to About us, and its telemetry calls in the launch
  banner and the lyrics promo line go with those removed surfaces.
- **The "unofficial build" lock and the start-up update check stay out** of the reworked
  `MainActivity.onCreate`.
- **The new Analytics blocks take the theme**: their fixed whites go through the role-backed
  `SkWhite` (`apply_imports.py`).
- **Every new upstream string is translated into Japanese** (29).
- **The versionCode is a plain number**, `FORK_VERSION_CODE` in `gradle.properties`, one higher
  with every build (`640024` for this build), and the build counter restarts at `+000` on every
  new upstream pin. The phone sees no downgrade.
- **A build never overwrites an older APK**: `buildFork` fails if the file already exists.
- **Sync, commit and release are the global skills** “up”, “c” and “p”; the repository's local
  skills (ours and upstream's 23) are gone.
- **This changelog is `CHANGELOG-shiroikuma.md`**, one section per release with our changes and
  the upstream notes it newly contains.

### Upstream SimpMusic `95461b15..71bf2339`

- **ListenBrainz scrobbling, in every build.** Settings gains a ListenBrainz group: paste your own
  user token, it is checked, and plays are then sent to your profile. It needs no app secret, so —
  unlike Last.fm — it works in our FOSS build. Nothing is sent until a token is saved.
- **Offline scrobble queue.** A scrobble that fails for want of a network waits (up to 500 per
  service) and is sent first the next time.
- **Lyrics translation with no API key, through Kilo** — a new AI provider, "Kilo (free, no API
  key)". Used only when picked; the default stays Gemini, and the taste card refuses to run on it.
- **"Skip AI-generated artists in radio"** — a switch under Settings › Content, off by default.
  While on, the AiSList blocklist is fetched at most once a day and matching channels are dropped
  from radio queues. Playlists and albums are not affected.
- **Listening calendar and milestones on Analytics** — a year grid of plays (tap a day for its
  count), and the steps passed in minutes, songs and artists. The grid fills the width, and its
  month labels show.
- **One `SharedViewModel` per process.** A rotation, theme or language change no longer leaves a
  second instance running, which had asked for lyrics, canvas and the translation twice per track.
- **Lyrics, canvas and the AI translation are asked once per track**, and a crossfade reports the
  incoming track's length (in `core`).
- **Usage statistics for Full builds**: Full builds count screens, feature use, promo actions and
  the settings through Sentry, behind a “Share usage statistics” switch. FOSS builds, this one
  included, install no reporter and show no switch.
- **Player error reports carry more detail** (Full builds): the stack trace, the HTTP status YouTube
  answered with, and which extractor tier served the stream.

## 2.7.0+2026-12-07.03-11.g95461b15+019 — 2026-12-08

### 白い熊 音楽乙

**Upstream sync.** The pin moves from `1f6cae32` (2026-11-27) to `95461b15` (2026-12-07): 17
upstream commits in the app and 5 in `core`. Upstream made no release in between — it is still
2.7.0 / 64 — so versionCode simply continues, `640019`. Nothing of ours was dropped; three stops in
the rebase, all resolved in place.

- **Our font still wins.** A font chosen on the 白い熊 音楽乙 UI page overrides both Poppins and
  upstream's new switch; with no font chosen there, the switch decides.
- **The new + glyph takes the player's colour** (`skOnPlayer()`) in the Classic and Apple Music
  styles instead of upstream's fixed white.
- **Our UI page goes through upstream's new `screen<T>` wrapper** like every other destination, so
  it too stays opaque during predictive back.
- **De-branding**: the three new Listen Together texts that named SimpMusic name 白い熊 音楽乙.
- **Japanese**: all 16 new strings are translated; the key sets match again.
- The room QR code stays black on white on purpose — it has to scan.

### Upstream SimpMusic `1f6cae32..95461b15`

- **Listen Together: QR codes and a room link.** The host can show the room as a QR code, Android
  scans one with the camera, and a `simpmusic://listen-together` link fills in the form (it never
  joins by itself). Create and Join no longer go grey over a missing name or code: they say what is
  missing. Metrolist's share links are accepted.
- **"Use system font"** — a Settings switch that shows text in the device's font instead of Poppins.
- **The add-to-YouTube-Liked button shows that it is working**, and its state now comes from
  YouTube's own answer, so it no longer stays a + after a successful add.
- **Android Auto plays songs and playlists asked for by voice** (in `core`).
- **Playlist track counts** written with thousands separators or in compact form are read
  correctly (in `core`).
- **Fixes**: a link that launches the app no longer crashes before the navigation graph is set;
  screens stay opaque during the predictive-back gesture; a liquid-glass sheet no longer computes a
  negative corner radius on displays with small corners.
- Desktop only, and not part of our build: Windows F11 full screen, a blank language tag after a
  backup restore, the MSIX minimum, a ProGuard rule for the Japanese dictionary.

## 2.7.0+2026-11-27.03-19.g1f6cae32+018 — 2026-11-29

### 白い熊 音楽乙

**The black-yellow family look, applied in full.** The upstream pin is unchanged (`1f6cae32`,
upstream 2.7.0 / 64); this release is entirely our own. versionCode `640018`. Until now the fork
recoloured the app; from this build it also carries the family's structure: the folding UI page with
its chip index, pills for every button, the outlined switch, pill rows in sheets and menus, an icon
on every settings row, and a colour role for every item. Compared in the code only — not yet checked
on the device.

#### The UI page — rebuilt

- **A folding accordion with a draggable chip index.** Twenty-one sections, every one with a chip
  and folded by default. A tap on a chip unfolds its section and scrolls to it; a long-press lifts
  the chip, the others reorder live under the finger, and the sections follow on drop. Order and
  fold state are part of the theme, so they are remembered and travel in the export.
- **"App language" is the first section and the first chip.** One row opens the picker: 日本語 and
  English as two pills that never scroll, and under them one framed box with "System default" and
  the rest, each with its flag, its country and its tag. Listed are the ten languages in which the
  app is mostly translated — 日本語, English, Deutsch, français, svenska, Tiếng Việt, русский,
  українська, עברית, 中文 (繁體) — each at four fifths or more of upstream's 1 133 strings.
  Upstream's own picker in Settings and the system's per-app language list show the same ten;
  there is one stored value, upstream's own, re-asserted at every start. A language chosen earlier
  that is no longer listed stays in force.
- **Section icons in seven colours by meaning**, the same icon and colour on heading and chip, no
  two neighbouring sections alike in the default order, rose on Toasts only.
- **The link to the app's Settings** is the first, thick pill of the page. Rows that open or run
  something are pills that hug their label with the icon inside; explained rows have a bold label,
  a dim-gold explanation and the thin left rule; every row has an icon sized by its label and
  standing beside its first line.
- **Maintenance**: Reset section order, Reset all colours, Reset everything on this page — the two
  that wipe behind a confirmation with a red pill.

#### Every item its own colour

- **56 item roles** beside the 24 foundation colours: a button's frame, label and ground, a
  dialog's ground, frame, title and text, both states of a switch, check boxes, radio buttons and
  sliders, a menu's frame, row frame, label, divider and its seven icon colours, a settings row's
  title, explanation, rule and divider, the settings card, toasts, and this page's own chips,
  headings and section icons. A role follows the foundation colour it derives from until it is
  set; ↺ on its row puts it back.
- Each role is a swatch row **in the section of its item**, with what it paints written under it.
- **Upstream's named colours are roles too.** `tools/shiroikuma/apply_imports.py` rewrites
  Compose's own `Color.White`, `Color.Black`, the greys, red and green in upstream's screens to
  role-backed names that are exactly the literal while the fork's theme is off.

#### Buttons, dialogs, switches, menus, lists

- **Every button is an outlined pill.** A button upstream drew filled is the main one — 3 dp and
  bold; a text button is a regular pill, and the main one in a dialog's confirming slot; an action
  that deletes lends its red to frame and label. The floating button is a ring.
- **The switch is the outlined one**: a 2 dp outline with a solid dot, right and accent when on,
  left and the opaque dim yellow when off.
- **Sheets and menus**: every action row is a full-width pill with its icon inside, the icon
  coloured by what the row does — play and connect green, write and add blue, artist and account
  light blue, share and download orange, block rose, delete red — with a › where it opens
  something. The Like row is a plain toggle row with the compact switch. A flat sheet is framed.
- **Upstream's Settings**: every row has an icon in the colour of what it does, told from the key
  of its title; a row that opens something is a pill; a switch row has the outlined switch; a
  confirmation that deletes confirms in red.
- **Toasts** take their ground and text from two roles.

All of this reaches upstream's screens without their call sites changing: the widgets are
drop-ins that carry Material's names and parameters, taken by one import line per file, which the
script writes again after every sync.

#### Two more switches under Fork behaviour

- **Flat surfaces instead of liquid glass** — on by default. Upstream's blurred glass on sheets,
  chips and round buttons is a fill; the family look frames a surface instead.
- **Players in the theme's colours** — on by default. The M3 Expressive and SoundCloud players
  read the roles instead of a scheme seeded from each cover.

#### Japanese

- The fork's own text — the whole UI page, the Export / Import panel, both pickers, every role and
  section — was English literals. All of it is now written as English–Japanese pairs in the code,
  so a string cannot exist without its Japanese.

#### Not done, and named

- Upstream's own colour constants written as hex (`Color(0x…)`, about a hundred in thirty files —
  chart series, brand colours, theme tables) are not roles.
- The bottom navigation bar and the filter chips read the foundation colours; they have no item
  roles of their own.
- A toast has no frame: the toast library draws a ground and a text colour only.
- Glyph-only buttons stay glyphs; check boxes and radio buttons stay selection marks.
- Platform-drawn and therefore left in XML: the launcher icon, the window before code runs, the
  home-screen widgets, vector icon mask fills. Android Auto is drawn by the car host.

### Upstream SimpMusic

Same upstream base as the build before; nothing new from upstream.

## 2.7.0+2026-11-27.03-19.g1f6cae32+017 — 2026-11-29

### 白い熊 音楽乙

**Upstream sync, and the largest one so far.** The pin moves from `e600d8d3` (2026-08-31) to
`1f6cae32` (2026-11-27) — 200 commits on `upstream/dev` and 108 in the `core` fork, seven upstream
releases at once: 2.1.0 through **2.7.0**. Upstream's `version-code` moves 57 → 64, so ours becomes
`640017`; `BUILD_NUMBER` kept counting. Toolchain as upstream now pins it: Gradle 9.8.1, AGP 9.5,
Kotlin 2.4.21, Compose Multiplatform 1.13.0-rc01, `compileSdk` 37 minor level 2.

Everything upstream shipped in those releases is in — see the upstream section below. What follows
is only what the fork did about it.

#### Removed — three things upstream added that a fork cannot carry

- **The "unofficial build" lock.** Since 2.2.0 upstream compares the package name against
  `com.maxrave.simpmusic` and the signing certificate against keys it fetches from F-Droid's
  metadata, and replaces the whole app with a dead-end screen when they differ — which is the
  definition of a fork. Gone: the gate in `App.kt`, `UnofficialBuildScreen`, the certificate reader
  `OfficialBuild.kt`, the start-up call in `MainActivity` and with it the fetch. A removal, not a
  switch, like the in-app updater.
- **Upstream's promotion.** The launch banners picked from its remote config, the promo line under
  the lyrics, the kotlin-footguns star dialog, the "Follow me on X" row and link, and the blog
  dialog and blog row as before. The config fetch itself stays: it is the same request that carries
  the TIDAL credentials the metadata search needs, and nothing reads its `promos` block any more.
- **The app-icon picker.** It offered five SimpMusic icons under our label. The launcher entry is
  back on `MainActivity` (upstream had moved it onto five `<activity-alias>` entries, which would
  also have changed the launcher component of an installed copy), the aliases are gone, and the
  Settings row hides itself exactly as it does on Desktop.

#### Re-taken — the customization layer on upstream's new structure

- **The long-press entry point moved with the cog.** Upstream replaced the Home app bar with an
  avatar row and put Settings inside the Create pill; `CreateActions` gained `onSettingsLongClick`,
  so a long-press on the cog still opens the 白い熊 音楽乙 UI page.
- **The Settings row leads the list again**, now as its own group inside item 0 beside upstream's
  new search field, where the glow needs it.
- **Flat page backgrounds are decided in `rememberPaletteColor()`.** Upstream now fades
  artwork-tinted pages through that helper, whose default pick runs inside a `LaunchedEffect`;
  the flat-page switch is read there, in composable scope, and covers Album, Playlist, Artist,
  LocalPlaylist and Analytics in one place. A caller passing its own pick wants an accent, not a
  page, and is left alone.
- **The fullscreen lyrics sheet was re-themed in its new file.** Upstream moved it out of
  `LyricsView.kt` into `FullscreenLyricsContent.kt` with every stock literal intact — a move git
  merges without a word. Whites, the grey-on-grey progress bar, the slider and the black gradient
  tail go through `skOnPlayer()` / `skProgress()` / `skProgressTrack()` and the flat-backdrop flag
  again. The regression greps do not cover `ui/component`, which is how this one hid.
- **Mini player, artist accent, Apple Music colours, the lyric strip, the widget tint, the theme
  provider's two new locals and the side rules** ported onto upstream's rewrites.
- **Literal census: 8** in the player and immersive screens after the sweep, none of them content
  colour — four gradient-mask stops, one `remember`ed pill tint, two light-theme-only header tints
  and one veil over animated artwork in a non-composable function.

#### Translations

- **Japanese is complete again: 149 strings and 2 plurals added** for everything upstream
  introduced since 2.0.0 that its own Japanese file lacks.
- The name sweep ran over the three locales upstream added (Swedish, Croatian, Hebrew) and over
  every new string that names the app, in all locales.

### Upstream SimpMusic 2.1.0 – 2.7.0 (`e600d8d3..1f6cae32`)

#### SimpMusic v2.7.0 — versionCode 64 (upstream, 2026-11-27)

New:
- Radio builder and Replay Mix
- Delete lyrics, an animated lyrics background
- Search in Settings, more AI providers with a model picker
- AMOLED theme, a switch to stop scrolling text
- Android: choose the app icon. Desktop: full screen

Improved:
- AutoMix keeps the first half of the last drop
- Liquid glass sheets, Android Auto: Play all in playlists

Fixed:
- Android Auto: a crash, the wrong song from search, no sound
- Desktop Discord login, Mix for you stuck loading, shuffle

#### SimpMusic v2.6.0 — versionCode 63 (upstream, 2026-11-14)

New:
- Library sync between your phone and your computer
- SoundCloud Now Playing style, 8D audio
- Word-by-word lyrics from LRCLIB, music app colours
- Desktop: import sign-ins from a browser

Improved:
- AutoMix follows each song's structure, Remove download in the song menu
- Discord login on Discord's own page (Full), Desktop scrollbars

Fixed:
- Playback stopping after a network drop, FOSS player stopping after 10 minutes
- macOS window across displays, keyboard after a search suggestion

#### SimpMusic v2.5.0 — versionCode 62 (upstream, 2026-11-01)

New:
- Song recognition (Android)
- Add lyrics to songs that have none

Improved:
- Desktop uses far less CPU and GPU, Liquid glass switch on Desktop
- Repeat One, mouse dragging on Desktop, Linux and macOS icons

Fixed:
- Previous on the first song, log-in page crash, offline lyrics with LRCLIB

#### SimpMusic v2.4.0 — versionCode 61 (upstream, 2026-10-25)

New:
- Your library sidebar on Desktop, Smart downloads
- YouTube comments and Dislike
- New Home header with a Create button, Cached songs
- Search in Add to playlist, new app icon

Improved:
- Home glass chips and backdrop, dark theme without pure black
- Radio names, LIVE badges, Apple Music player artwork, even icon sizes

Fixed:
- FOSS launch crash, sign-in crashes and freezes, failed downloads shown as done
- Add to queue on an empty queue, Android Auto shuffle icon, Hebrew/RTL, banners

#### SimpMusic v2.3.0 — versionCode 60 (upstream, 2026-10-10)

New:
- Redesigned Apple Music player and Apple Music-style lyrics
- Redesigned Home and Library cards
- Listening receipt, AI taste card, audio output picker
- Live broadcasts, animated artist artwork, App log

Improved:
- Classic and M3E animated artwork, Settings cards, queue song menu
- Lyrics offset in lyrics view, Windows title bar, offline artwork

Fixed:
- Windows settings crash, desktop file picker crash, Android 11 crash
- Fedora sound, seek bar while paused, search history, RTL lyrics

#### SimpMusic v2.2.0 — versionCode 59 (upstream, 2026-09-26)

New:
- QR sign-in transfer from Android to desktop
- Landscape fullscreen lyrics, timing offset, interlude dots, word lighting
- Home Browse/More, liked songs by artist, preferred audio language
- Android system EQ, artist Canvas/share controls
- Swedish and Croatian

Improved:
- Mini player, artist pages, library grids, desktop scrolling, radio queue, search re-tap

Fixed:
- Brand accounts, proxy switching, playlist reorder/download state, system theme, analytics, Linux
  windows, Intel Mac SQLite

#### SimpMusic v2.1.0 — versionCode 58 (upstream, 2026-09-07)

New:
- Animated album art from Apple Music
- Delay and Reverb audio effects
- Change the cover of a synced YouTube playlist

Improved:
- More reliable streaming
- Listen Together connects more reliably
- Desktop notifications

Fixed:
- Unsynced lyrics blurring the whole sheet
- SponsorBlock forgetting unticked categories
- SponsorBlock looping on very short segments
- Long setting descriptions cut off
- Artwork jumping as the queue grows
- Pitch control on Linux desktop

## 2.0.0+2026-08-31.19-55.ge600d8d3+016 — 2026-09-04

### 白い熊 音楽乙

**Backup automation, contract v2.** The upstream pin is unchanged (`e600d8d3`, upstream 2.0.0 / 57);
this release is entirely our own. Two things changed and one is new: the automation answers by
default, the token became optional, and a **data door** was added so 白い熊 応用管理 can back this app
up *with its data* and put it back on a wiped phone. versionCode `570016`.

#### The gate — a switch that is on, and a token that is off

- **`automation_enabled` now defaults to true and `automation_require_token` is new, defaulting to
  false.** v1 shipped closed: a caller also had to present a 48-character secret pasted from this
  app's settings into the caller's. That cannot survive a wipe, and the case this whole contract now
  exists to serve is a clean phone where nothing has been configured and nobody has pasted anything.
- **A token sent to an app that does not require one is ignored, never refused.** Tokens outlive the
  setting they were pasted for, so refusing one would turn "a switch was turned off" into "half the
  batch mysteriously fails".
- **Both questions are answered in one place** — `AutomationAuth.refuse()` returns either null or the
  exact `ERROR:` line — because two checks written out at each entry point is how "automation
  disabled" and "bad token" drift apart across forty-two apps. All three broadcast actions and all
  four provider methods go through it.
- The 白い熊 音楽乙 UI page gains 「Use authorization token?」 under 「Automation export」, and **the
  token row is shown only while it is on**: a 48-character secret sitting under an off switch invites
  it to be pasted somewhere it will do nothing.

#### The data door — a provider, a verified caller, and a file descriptor

- **A `ContentProvider` at `shiroikuma.ongakuots.automation`**, exported with no permission, offering
  `describe` / `export` / `import` / `cancel`. A provider rather than another broadcast action for two
  reasons: a broadcast cannot tell you who sent it, and a caller drawing a row per installed app needs
  a synchronous answer.
- **The caller is checked three ways** — an exact package name (never a prefix, since any sideloaded
  app may call itself `shiroikuma.evil`), a uid cross-check against what the kernel reports, and a
  pinned signing certificate, which is what closes the gap on a clean phone where the real caller may
  not be installed yet.
- **The payload travels through a `ParcelFileDescriptor` the caller opened** — not a path, not a URI.
  A backup is not a stable directory while it is being written, encryption and checksums are computed
  per known file, and a descriptor is a capability that expires when it is closed. A consequence worth
  having: the automation path no longer needs All-Files-Access.
- **`import` exists only here**, never as a broadcast action: an import overwrites the app's data, and
  the broadcast receiver is exported with no permission.
- Capability discovery is three manifest `<meta-data>` entries rather than a query intent, because a
  frozen app cannot be asked anything and this one is frozen often.

#### What this app had to do differently

- **A truncated archive is refused instead of half-restored.** The import spools to `cacheDir` and
  requires the ZIP end-of-central-directory signature `50 4b 05 06` before unpacking a single entry.
  Our import writes each entry as it streams, so a cut-off archive would otherwise replace the Room
  database and leave the download index describing chunks that were never written. For the same reason
  a cancel is honoured while spooling and refused once entries are being written — there is no safe
  boundary to unwind on after that point.
- **The archive is spooled, never buffered.** The `downloads` category is the whole ExoPlayer store,
  so reading a backup into memory the way a settings-sized app can would fail outright.
- **The data door shares the app's one export guard**, because an import closes the Room database and
  replaces the file underneath anything reading it.
- **A restore is made durable before it is reported successful.** The caller force-stops the app the
  instant an import succeeds — it must, or a running process writes its cached state back out and
  silently undoes the import. Most of what the import does is synchronous file copying, but the `ui`
  category goes through a state holder that sets the in-memory value and lets the DataStore write
  follow on its own scope. That is deliberate, and it is what makes a slider on the UI page repaint on
  the next frame instead of after a round-trip — but it meant the theme could come back unrestored
  with every other category correct and nothing reporting a failure. `OngakuUiState` gained an
  awaitable `persistNow()`, which the import path waits on before answering.
- **Progress has a heartbeat as well as a throttle.** They are opposite problems: the export engine
  reports once per category, so `downloads` ticks once and then says nothing for as long as several
  gigabytes take to compress — well past the two minutes after which a caller presumes the app dead.
  The last true line is re-sent on a timer rather than a moving number being invented.
- The service goes foreground unconditionally as its first statement, before any check that can
  return, so a request rejected for a stale job id cannot raise
  `ForegroundServiceDidNotStartInTimeException` against the app being backed up. A refused background
  start closes the caller's descriptor instead of holding their file open for the life of the process.

#### Fixed on the way through

- **The manifest's `<queries>` named only the upstream package.** Package visibility filters
  `getPackageInfo`, so neither automation caller could be identified at all — both would have been
  refused as `ERROR:caller signature unreadable`, and any reply to them would have failed silently on
  Android 11+. Both callers are now named.

### Upstream SimpMusic

Same upstream base as the build before; nothing new from upstream.

## 2.0.0+2026-08-31.19-55.ge600d8d3+014 — 2026-09-01

### 白い熊 音楽乙

**Upstream sync.** The pin moves from `e290d734` to `e600d8d3` — one commit on `upstream/dev` and
one in the `core` fork, both halves of the same feature. Upstream's `version-name` and
`version-code` are unchanged (2.0.0 / 57). versionCode `570014`.

The rebase touched nothing of ours: the only conflict was the `core` submodule pointer, and
`ModalBottomSheet.kt` merged clean despite carrying fourteen of our theming edits. The
unthemed-literal census held at **5** and all four load-bearing invariants still hold.

#### What we picked up

- **Playlist covers are cropped before use, and now survive the sync to YouTube.** A cover slot is
  square, so an uncropped 16:9 photo was being squashed to fit; a new cropper dialog sits in front
  of the picker. The cropped file is written into the app's own storage rather than reused from the
  picker's URI — that one still points at the uncropped original, and on Android the read permission
  granted for it does not outlive the process. It is named by **content hash**: a fixed name would be
  overwritten in place and Coil, which caches by URL, would keep showing the old cover, while a
  timestamp would leave a new file behind every time the same picture was re-picked. The `core` half
  uploads the cover to the synced YouTube playlist.

#### Fork work in this build

- **The new cropper dialog is in the house colours.** It shipped with a black stage, a
  `Color.Black @ 60%` scrim and a white crop frame — none of which any colour scheme reaches, and it
  sits in `ui/component/`, outside the directories the sync's census grep covers. The stage now
  follows `BG` and the crop frame follows `ACCENT`. Both are read in composable scope and handed
  down, because they are consumed inside a `DrawScope`, which is not one.
- **The scrim is deliberately left dark.** Dimming the area being discarded is the whole reason the
  cropper shows a stage taller than the square it cuts; a house colour over it would stop reading as
  "this part is being thrown away".

### Upstream SimpMusic `dev` `e290d734..e600d8d3`

#### SimpMusic `dev` after v2.0.0 — versionCode still 57 (upstream, 2026-09-01)

- `feat(playlist)` — crop a picked cover before it is used, and upload it to the synced YouTube
  playlist (client half plus a `core` half: `ImageUploadResponse`, `EditPlaylistBody`, and the
  `Ytmusic`/`YouTube` calls that carry it)

## 2.0.0+2026-08-31.19-05.ge290d734+013 — 2026-08-31

### 白い熊 音楽乙

**Upstream sync.** The pin moves from `62472bfa` (2026-08-28) to `e290d734` (2026-08-31) — 7 commits
on `upstream/dev` and 4 in the `core` fork. Upstream's own `version-name` and `version-code` did
**not** move (still 2.0.0 / 57): this is post-release bug-fixing on the bleeding branch, which is
exactly the case the fork's version pin exists to make visible. versionCode `570013`.

The rebase cost the fork nothing. One conflict — upstream inserted two new strings directly after
`canvas_info`, which our de-branding had rewritten — plus the usual submodule pointer. The
unthemed-literal census held at **5**, unchanged, so upstream added no new grey this time and all
four load-bearing theming invariants still hold.

#### What we picked up

- **Animated album artwork as a second canvas source** — opt-in, off by default, and notably
  **account-free**: it plays Apple Music's animated album cover in the slot a Spotify Canvas fills,
  reusing the AM token plumbing that already existed for artist name-logos. Falls back to Spotify
  Canvas, then to the still cover. Adds `music.apple.com` as a fetch host.
- **The middle extraction tier was being skipped entirely.** A stale on-device player table yields a
  signature that is well-formed and merely 403'd by the CDN — nothing throws, so the app dropped
  straight past `api.pipepipe.dev` to BravePipe, precisely in the case that tier exists for. Now
  three separate extractions. This is the fix most likely to matter for playback here.
- **A settings row was erasing a stored flag on every visit.** `SettingItem`'s `onDisable` fired from
  a `LaunchedEffect(isEnable)`, and the gate is a `StateFlow` filled asynchronously — so the first
  composition always read "not loaded yet" as "signed out". Clearing a login-gated flag now belongs
  to the logout itself.
- **Unsynced lyrics no longer blur the whole sheet.** Every unsynced line still carries a
  `startTimeMs` of literal `"0"`, which parses fine, so "the last line at or before now" answered
  with the last line of the song from the first second onward and everything else blurred to
  maximum. One distinct timestamp now means unsynced.
- Long setting descriptions are no longer clipped mid-glyph; unticked SponsorBlock categories save;
  and the artwork pager no longer parks between two pages when the radio appends to the queue (its
  effect was keyed on the queue size, and a changing key cancels the scroll in flight).

#### Fork work in this build

The colour pass that followed the 2.0.0 restructure is committed here rather than left in the
working tree — see its own commit for the detail. In short: the word-by-word lyric renderer, the
Apple Music lyric palette, the three players' backdrops, Analytics, the three new widgets and the
like burst all reach the fork's slots now, and the census went 107 → 5.

### Upstream SimpMusic `dev` `62472bfa..e290d734`

#### SimpMusic `dev` after v2.0.0 — versionCode still 57 (upstream, 2026-08-31)

No release and no version bump; upstream keeps no changelog file for bleeding-branch work, so this
is taken from the commits themselves:

- `feat(canvas)` — animated album artwork alongside Spotify Canvas, with Apple Music as the source
  and no account required; falls back to Canvas, then to the still cover
- `fix(extractor)` — try the `api.pipepipe.dev` tier before falling back to BravePipe, as three
  separate extractions rather than one
- `fix(settings)` — reset login-gated flags at logout instead of on display; save unticked
  SponsorBlock categories; stop cutting off long setting descriptions
- `fix(lyrics)` — stop blurring the whole sheet when lyrics are not time-synced
- `fix(player)` — stop the queue growing from cancelling the artwork pager animation

## 2.0.0+2026-08-28.15-40.g62472bfa+012 — 2026-08-29

### 白い熊 音楽乙

Same upstream base as `+011`; this is the colour work that build left undone. versionCode `570012`.

#### Lyrics

- **The word-by-word renderer was entirely unthemed.** Upstream replaced our two-layer wipe with
  AMLL's per-character emphasis, and neither end of it reached a slot: the resting text took the raw
  `DimRichPendingColor` and the swept characters were literal white. Resting now goes through
  `dimRichPending()` and the sweep through `lyricCurrent()`, so the fork's inversion — white
  travelling across yellow — is back on the rich-synced path.
- **The romanization guide** (new this release) added two more module-level literals; they have
  `romanizedCurrent()` / `romanizedDim()` now, following the sung line and the page text.
- **The translated line** was `Color.Yellow` in four places, which on the house theme is the colour
  of every line that is *not* being sung — so the translation of the current line was
  indistinguishable from the rest. One shared `skTranslatedLyric()` now serves the lyrics sheet, the
  Classic player's inline strip, and the M3 Expressive player; it keeps upstream's yellow as the
  stock fallback rather than `lyricCurrent()`'s white.
- **The Apple Music lyric renderer** kept its palette in six module-level `val`s — pending word,
  inactive line, translation, romanization, the press ripple and the active-line glow. All are
  composable property getters now, so every call site is untouched.
- **The lyrics sheet chrome**: the gradient tail no longer ramps to hard black (it holds the sheet
  colour while the flat-player-backdrop behaviour is on), the container and scrim follow the sheet
  colour, and the Gray-on-DarkGray buffering bar and white seek slider go through `skProgress()` /
  `skProgressTrack()` — grey on grey all but vanished once the sheet was flat black.

#### Player

- The three players' **backdrops and scrim termini** were hard black, so a `PLAYER_BG` set to
  anything else would have shown black bands at the edges. They read `skPlayerBackdrop()` now. The
  16:9 letterbox behind video is deliberately still black — that is a video convention, not a
  surface.
- The artist card's `#212121`, the buffering spinner's `LightGray` and the seek track's grey now
  route through `skSurface()` / `skProgress()` / `skProgressTrack()`.

#### Everything else new upstream

- **Wrapped, the equalizer, Listen Together and the selection sheet turned out to need nothing** —
  they are written against `MaterialTheme.colorScheme`, so `applyTo()` already reaches them. Only
  the selection top bar's `contentColor` default was a literal.
- **Analytics** — content colours and both backdrops now follow the theme. The three categorical
  chart series colours are left alone on purpose: they carry meaning by being *distinguishable*, and
  collapsing them onto one house hue would destroy the chart.
- **The three new widgets** render outside `AppTheme`, so `LocalOngakuUi` does not exist there — the
  same problem `SkCarColors` has in `:media3`. Rather than mirror a DataStore key per slot, a new
  `SkWidgetTheme` reads the single JSON blob the UI page already persists. Widget backgrounds now
  follow the flat-page-background behaviour instead of the artwork palette, and their content
  colours follow `TEXT`.
- **The like burst** drew gold/pink/white confetti — the one moment the app went pink. With the
  theme on it is struck from `FAVOURITE`, `ACCENT`, `TEXT` and `LYRIC_ACTIVE` instead.

#### Census

`Color.White` across the player and immersive screens: **5**, unchanged from `+011` and all
deliberate — three crossfade-shimmer gleams and two `lerp` computations. All four load-bearing
theming invariants verified.

### Upstream SimpMusic

Same upstream base as the build before; nothing new from upstream.

## 2.0.0+2026-08-28.15-40.g62472bfa+011 — 2026-08-29

### 白い熊 音楽乙

**Upstream sync.** The pin moves from `9155f673` (2026-08-15) to `62472bfa` (2026-08-28) — 86
commits on `upstream/dev` and 27 in the `core` fork's upstream, carrying SimpMusic all the way from
**1.7.0** to **2.0.0** (versionCode 56 → 57). Our versionCode is therefore `570011`. This is the
largest upstream move since the fork began, and most of the work below is re-taking ground the
restructure would otherwise have cost us silently.

#### The player was rebuilt underneath us

Upstream split Now Playing into **three selectable styles**. `NowPlayingScreen.kt` went from 2629
lines to 747: the classic body moved wholesale into `content/NowPlayingContentSpotify.kt`, joined by
new **Apple Music** and **Material 3 Expressive** styles with their own lyrics view, queue view,
wavy seek bar and transport row.

Git merges that split cleanly and the fork loses the player — our theming was attached to the file
that was gutted, not to the code that moved. So the shell keeps what still belongs there (the flat
`PLAYER_BG` backdrop and the `PROGRESS` seek colour, both of which survived the merge), and the
colour work was re-derived onto the new structure.

#### The re-theming pass

The unthemed-literal census across the player and the immersive screens went **0 → 107** on the
rebase (upstream's own base carries 178). It is back to **5**, all deliberate:

- 63 content colours (`tint =` / `color =`, including the alpha variants) now route through
  `skOnPlayer()`, which returns the stock white when the fork theme is off — so a stock build renders
  exactly as upstream intended.
- 12 solid and translucent action pills across the album, playlist, local-playlist and Apple Music
  surfaces became `skTracedAction()`, and the three **Play pills** got `skOnAction()` content — they
  were black-on-black once traced.
- The four module-level `AppleMusic*` colour constants were raw white `val`s, the same shape as the
  lyrics' module-level greys and just as unreachable by any colour scheme. They are **composable
  property getters** now, so every call site is unchanged while the colour follows our `TEXT` slot.
- Left alone on purpose: three crossfade-shimmer gradient heads (a pure-white gleam by design —
  routing them through the text slot would erase the gleam against a yellow label) and two
  `lerp(…, white, …)` colour computations.

#### Two regressions the rebase would not have flagged

- **The blog-promo dialog came back** as an unresolved import in `HomeScreen.kt` — our removal of the
  call site merged cleanly while upstream's import merged back in. Exactly the silent-loss shape the
  sync greps exist to catch.
- **`toImmersiveBackground()` is `@Composable` in this fork** (it reads `LocalOngakuUi` to flatten the
  page), and upstream's rewritten Analytics screen calls it inside a `LaunchedEffect`. Split into a
  plain `immersiveBackgroundOf()` for non-composable callers plus the composable wrapper; the
  Analytics screen now resolves the fork's flat background in composable scope and uses it inside the
  effect.

#### Reconciled by hand, not by git

- **Settings item 0.** Upstream's new ambient glow tracks item 0's offset and folded a 64 dp spacer
  into `user_interface` to make it tall enough. Our 白い熊 音楽乙 UI row *is* item 0, so it carries
  the spacer now and `user_interface` keeps only its 16 dp gap — otherwise the glow switches branches
  while still half-visible, and the gap doubles.
- **The mini player** kept upstream's single shared `miniPlayerShape` (the Card and the clip below it
  must not diverge) with our `housePill` flag folded into its definition.
- **`PlayerControlLayout`** gained upstream's `plainPlayPause` / `horizontalPadding` / `activeColor`
  parameters; our accent tint for active shuffle-repeat now falls back to `activeColor` rather than
  the raw seed, so the new desktop capsule call site still gets its theme-aware colour.
- **`AppTheme`** kept upstream's new `liquidGlassEnabled` parameter and soft app-wide ripple
  alongside our slot-driven scheme and `LocalOngakuUi`.
- **The four immersive screens.** Upstream replaced the platform-gated header with an
  orientation-gated one and deleted the `isMobilePortrait` split entirely; our edits inside the
  deleted branch went with it, and the theming was re-applied to what replaced it.
- **`LyricsView`** kept our yellow-on-white inversion and the themed background, but upstream's
  rewritten word-by-word renderer (AMLL emphasis, glow, per-character flare) replaces our two-layer
  wipe. Our lyric colours are not yet inside that renderer.

#### Not yet themed

Everything upstream added new: **Wrapped**, the **equalizer**, the three **widgets**, the rewritten
**Analytics** charts, **Listen Together**, the selection bars, and the two new player styles beyond
their content colours. None has a **Fork behaviour** flag yet either.

### Upstream SimpMusic 1.7.0 – 2.0.0 (`9155f673..62472bfa`)

#### SimpMusic v2.0.0 — versionCode 57 (upstream, 2026-08-28)

From `fastlane/metadata/android/en-US/changelogs/57.txt`:

- Three Now Playing styles, including Apple Music
- Ten-band equalizer with AutoEq headphone profiles
- Wrapped: your year in music and monthly recaps
- Lyrics romanization, word glow and share as image
- Redesigned Analytics with charts and history
- New turntable, playlist and insight widgets
- Multi-select songs and search in your playlists
- More reliable streaming with a local decoder
- Listen Together: play music in sync with friends
- Desktop: floating capsule player and glass UI

Beyond the release note, this sync also carried: the Linux libmpv slice no longer bundling glib
(PR #2359, closing the `java.awt.Desktop` breakage), high audio quality split into Opus and AAC,
artist follows mirrored to the signed-in YouTube account, an audio-only option for radio queues,
liquid glass reworked behind a `LocalLiquidGlassEnabled` gate with the classic bottom bar rebuilt in
the glass capsule form, a softer app-wide ripple, the light page background moved to `#FAFAFA`, and
two new `core` service modules — `:autoEqService` (AutoEq profiles from GitHub raw) and
`:listenTogether` (Metrolist-compatible rooms, server supplied by the user). The Japanese
romanization dictionary is fetched on demand rather than shipped, keeping ~13 MB out of the APK.

## 1.7.0+2026-08-15.17-42.g9155f673+010 — 2026-08-17

### 白い熊 音楽乙

Still on upstream **1.7.0** at `upstream/dev` `9155f673` — upstream has not moved, so the pin is
unchanged and only the build counter did. versionCode `560010`. Everything here is the delta
since `+008`; build `+009` was not published.

#### The last white surface

- **The fullscreen video player** was the one immersive screen the theming sweep never reached: 17
  `Color.White` sites — the transport tints, both sliders' thumb and track, the title and the
  overlay icons — plus `Color.DarkGray` on the unavailable previous/next, which is the same class of
  literal. It rendered white-on-artwork while the rest of the app was already black-yellow.

#### Traced action buttons

- The album and playlist **Play pill** and the round **shuffle / download** actions were filled
  solid, so tinting the fill with the accent gave a solid yellow lozenge rather than the house look.
  They are traced now — black inside, border around, accent content — matching the player's
  transport button.
- The **artist page** needed more than a swap: upstream sources those three circles' accent from the
  artist's name-logo *image*, so they came out in whatever colour that artwork happened to be. With
  the theme on it resolves to the border colour, and the filled "following" state stops filling.

#### Fork behaviour, settable

A new **Fork behaviour** section on the UI page, above Colours, in three groups:

- **Backgrounds** — flat player backdrop · flat page backgrounds
- **Controls** — traced transport button · traced action buttons · house mini player
- **Edges** — band side rules · frames (separate from border *thickness*, which sizes them)

Each defaults to the fork's behaviour and restores upstream's when turned off, so the section is also
a way to see exactly what the fork changed, one switch at a time. Each flag is read by the helper
that already owned that decision, or at the single call site that does.

Deliberately **not** switchable, and recorded as such: the removed in-app updater and the removed
blog-promo dialog and blog-RSS worker are removals rather than preferences — the updater can only
ever offer upstream's APK, which cannot install over ours — and Cast and Last.fm are gated by
`isFullBuild` at **build** time, so they cannot be runtime switches.

#### Documentation

- The **`core` submodule being our fork** is now recorded in `CLAUDE.md` and both skills, with the
  sync step, the push order (core before the parent, since the parent records a sha in it) and the
  trap that `git submodule sync` rewrites core's `origin` to the HTTPS URL. Previously the docs still
  described it as upstream's, so a sync would have left it stale — or a later change would have
  repointed it and silently dropped the Android Auto work.
- The **theming architecture** is written down as the four mechanisms that no colour scheme reaches
  — Material's `surfaceTint`, the hardcoded force-dark set, the artwork-derived page backgrounds, and
  `drawBehind` painting side rules under the content — since those are what a rebase can silently
  undo, alongside the mechanical literal layer and which helper each goes through.
- The **regression greps are verified rather than asserted**: two must print nothing, three must
  print a hit. Stock fallbacks now carry an explicit `// sk-stock-fallback` marker that the grep
  excludes, so a future one opts out by saying what it is instead of the grep growing a list of
  special cases.

### Upstream SimpMusic

Same upstream base as the build before; nothing new from upstream.

## 1.7.0+2026-08-15.17-42.g9155f673+008 — 2026-08-17

### 白い熊 音楽乙

The first published build, on upstream **1.7.0** at `upstream/dev` `9155f673` (2026-08-15 17:42 UTC).
versionCode `560008`, `arm64-v8a`. Everything the fork adds, in full — later entries are deltas.

#### Identity & packaging

- **`shiroikuma.ongakuots`**, label **白い熊 音楽乙**, installable beside the official SimpMusic. The
  Kotlin namespace stays `com.maxrave.simpmusic` — build-time only, and renaming it would break
  BuildKonfig, Room and Koin for nothing.
- **Black-yellow traced launcher icon**: yellow `#FFFF00` line-art on black, the shape black-filled
  and yellow-stroked so it reads as a trace over the black adaptive background. Traced from
  upstream's own `drawable/monochrome.xml`, scaled 1.45× about the viewport centre so the whole mark
  stays inside the safe zone under both the circular and the squircle mask. Our own adaptive
  foreground and background vectors, so upstream's stays untouched and never conflicts.
  `tools/gen-icons.sh` regenerates the five density launcher sets, both in-app icons and the store
  icon from one source, `design/shiroikuma-ongakuots-icon.svg`.
- **FOSS build** (`isFullBuild=false`): no Sentry, no Firebase Crashlytics, no Google Cast SDK,
  Last.fm stubbed. Nothing phones home.
- **arm64-v8a only**, ABI splitting off — one deterministic APK and a far shorter build.
- **Fork versioning** in `gradle/shiroikuma-fork.gradle.kts`: versionName carries the upstream-base
  pin (date, HH-MM UTC and 8-char sha of the merge-base), versionCode is `<upstream> * 10000 +
  BUILD_NUMBER`. Upstream's literals in `gradle/libs.versions.toml` are read, never edited, so an
  upstream bump flows in on rebase by itself. `:androidApp` and `:composeApp` read the same computed
  values, so the version shown in-app matches the APK exactly.
- **`./gradlew buildFork`** — assembles the signed release, copies it to `~/tmp/` under the house
  filename, bumps the counter, and refuses to build at or below the highest code already shipped.
- **Own signing key** (PKCS12/RSA-4096) read from a gitignored `keystore.properties`. Upstream ships
  no Gradle signing config at all, so this is a shim beside its build logic rather than an edit to it.
- The **`core` submodule is forked too** (`ShiroiKuma0/shiroikuma-ongakuots-core`), because the
  Android Auto code lives there.

#### 白い熊 音楽乙 UI — the fork's configuration hub

- A settings page in the kxkb grammar: bold headings underlined to their own text width, a thin
  full-width hairline opening each section, a 24 dp-per-level indent ladder, and row padding that is
  itself a setting (default 2 dp), so the page is tight and its density control previews itself.
- Reached by **long-pressing the settings cog** on the home screen, and from a row at the top of
  Settings above upstream's own appearance rows.
- **23 colour slots** in seven groups (surfaces, text, accent, lines, player, semantic, Android
  Auto), each carrying a black-yellow default and a line saying what it actually paints. Colours are
  stored in a map keyed by slot id, so an untouched slot falls back and adding one later needs no
  migration.
- **The picker**: four RGBA sliders under a live preview, with the one-click swatch row above them
  prefilled with the slot's own default followed by every colour picked before.
- **Typography**: font, a size percentage applied to every text style at once, and weight 100–900.
- **Shape & density**: corner roundness and border thickness (both reaching 0), icon size, row spacing.
- **Live previews** for colours, type, shape and icons — and the whole app repaints as a slider
  moves, because the page edits the very state the app renders from. Writes land in memory first and
  persist after, so nothing waits on a DataStore round-trip.
- **Reset** returns every colour, font, size and shape to stock black-yellow in one row.

#### External fonts

- Import any font file through the picker; it is copied into the app's own store rather than
  referenced in place, because a SAF grant on someone else's file does not survive a reboot.
- Every option in the picker is **drawn in its own glyphs**.
- Imported fonts are carried by the backup, and can be removed from the picker.

#### The black-yellow theme, app-wide

The house look is the **default**, not an option layered over one; the master switch falls back to
stock Material with every edit kept.

- `OngakuUi.applyTo()` expresses our chrome as a Material 3 `ColorScheme`, so every stock composable
  is restyled without being touched, and the semantic colours outside that scheme (like heart, sung
  lyric, shimmer) are mapped too.
- **`surfaceTint` pinned to the surface.** Material lightens an elevated surface by blending the tint
  into it; with the accent there, every card, sheet and app bar drifted off black. A raised surface is
  now raised by its border.
- **The immersive screens' hardcoded set replaced.** `rememberSurfaceDarkColors()` and
  `typo(forceDark)` carry literal `#242424` / `Color.White` / `#A8A8A8` values that no colour scheme
  can reach — the reason the artist, album, playlist and player screens stayed grey-on-white.
- **`toImmersiveBackground()`** derived the album/playlist/artist page background from the cover's
  dominant colour and merely darkened it, so a grey-blue sleeve gave a grey-blue page. Flat black now.
- **The player's palette gradient** did the same for the now-playing sheet, header included. Flat now.
- **~110 `Color.White` literals** routed through the theme across the player and the five immersive
  screens, plus the seven hand-rolled `if (forceDark) Color.White` content colours in the row
  composables, and `seed` (upstream's light blue) on active shuffle/repeat.
- **Lyrics**: a line *not* being sung is yellow and the line being sung is white, word-by-word
  included — the current line is marked by going white against yellow rather than by everything else
  going faint. Three module-level dim greys replaced.
- **The like heart** was a drawable carrying its own pink that nothing tinted; it takes the Favourite
  slot now.
- **The transport button is traced, not filled**: `PlayCircle`/`PauseCircle` are filled *disc*
  glyphs, so tinting one could only give a solid puck. It is a black circle with an accent ring and a
  bare glyph.
- **Borders**: the player's cards, the collapsed toolbar and all 18 `AlertDialog` sites carry the
  house frame — Material gives a dialog no border and no global hook, so it goes on each call site,
  and on the `Surface` inside for the three `BasicAlertDialog`s where a border on the window would
  trace the wrong rectangle.
- **Side rules** on the content strip beside the navigation rail and on the player sheet, drawn
  *after* the content — `drawBehind` puts them under the children, where every opaque background
  covers them.
- The mini-player pill is black with a yellow border instead of following the artwork palette; the
  seek bar takes the Played and Remaining slots; the in-app note badge is yellow.

#### Export / Import

- A **category ZIP** — `manifest.json` plus one entry or entry tree per category: the UI theme,
  imported fonts, all app settings, the library and listening history, and downloaded audio (off by
  default, being large and re-downloadable). Import **merges**: a category absent from an archive is
  skipped rather than cleared.
- The entry names for settings, library and downloads are deliberately **upstream's own**, so an
  archive written here restores through stock SimpMusic's Restore and stock archives restore here.
- The panel follows the Kōjiki flow: a SAF folder box that is **red until set** and yellow after, the
  newest archive in it queried as the panel opens, a flat checklist between accent hairlines, and the
  ArcaneChat pill bar — Cancel alone left, Import and Export grouped right.
- Written `.part` and renamed only once closed, so a killed export leaves nothing a later restore
  would mistake for a real backup.
- Success raises a yellow-bordered dialog whose acknowledgement closes the panel **and** the UI page;
  failures leave both open. A restore that needs a fresh process offers **Restart now** or **Later**.
- The engine is headless — it takes an `OutputStream` and a progress callback — so the panel and the
  automation drive one implementation.

#### 保存復元 backup automation

The sister-app export contract, so 白い熊 自由作業盤 can back this app up as part of a batch.

- Three actions on one exported receiver with no `android:permission` — the caller cannot hold one,
  so the token is the gate: `EXPORT_STATE`, `LIST_CATEGORIES`, `CANCEL_EXPORT`.
- The receiver does **no work**: `goAsync()` does not extend the broadcast window, and a receiver
  that outstays it is ANR'd and killed mid-export, losing the archive *and* the reply. It gates and
  hands off to a **foreground service** (`dataSync`, partial wakelock, `startForeground` within 5 s).
- **Exactly one terminal reply** per request, `AtomicBoolean`-guarded, as a fresh broadcast with
  `FLAG_INCLUDE_STOPPED_PACKAGES` — never a binder and never the ordered-broadcast result, both of
  which EMUI drops between third-party apps. `automation disabled` and `bad token` are distinct.
- **Progress** carries the category id in `item`, `current`/`total` as the position being written,
  unit `区分`, and real bytes from a counting stream; throttled to 500 ms, each one a heartbeat.
- **Cancel** is fire-and-forget and safe at any time — a silent no-op when nothing is running,
  otherwise a volatile flag the write loop checks between entries, so the export unwinds at a
  boundary and deletes its partial. The panel's own button routes through the same path and reads
  **Stop** while an export runs.
- **Directory precedence**: the `path` extra → the configured SAF folder → `ERROR:no-directory`.
  All-Files-Access is checked rather than discovered by failing, so an absolute path with no grant
  and no configured folder answers exactly `ERROR:no-storage-access`.
- **Token**: 24 `SecureRandom` bytes, hex, generated lazily, compared constant-time, in its own prefs
  file that is never exported. The switch defaults **off**, and both rows sit inside the
  Export/Import section per the contract.

#### Android Auto

- A car theme resource makes `CarColor.PRIMARY`/`SECONDARY` the house yellow.
- A runtime colour follows the two Auto slots on the UI page, mirrored into two plain hex DataStore
  keys so `:media3` never has to parse a Compose theme.
- Applied to the search FAB's background and, through a `ForegroundCarColorSpan`, to the now-playing
  row marker — the two places the templates let an app choose a colour. Everything else on an Auto
  screen is the host's, by driver-distraction rule.

#### De-branding

- The app names itself **白い熊 音楽乙** across all 27 locales, and every user-visible GitHub link
  points at this fork: the Credit screen's source and issue buttons, the Settings author row, the
  review dialog's star link.
- **Removed** as upstream's own promotion: the blog-promo dialog on the fifth launch, the daily
  blog-RSS notification worker (and any left-over instance is cancelled on start) and its setting,
  the sponsor row, and the ProductHunt and buymeacoffee links.
- **The in-app updater is gone** — three Settings rows and the start-up check. It asks GitHub for the
  newest *upstream* release, and that URL lives in the `core` submodule; it could only ever offer an
  APK that cannot install over ours.
- Auto-backups write to `Download/shiroikuma-ongakuots` as `shiroikuma-ongakuots_backup_*.zip`, so
  they never land among — or get reaped with — the official app's.
- README, store listing and title rebranded; upstream's `FUNDING.yml` removed.
- **Deliberately kept**: the names of maxrave-dev's own external services this app talks to —
  *SimpMusic Lyrics*, *SimpMusic Charts* and the `simpmusic.org` playlist converter. Renaming those
  would misattribute someone else's servers. Upstream's copyright line stays with our fork line
  beneath it, and the Credit screen links to the upstream project.

### Upstream SimpMusic 1.7.0 (`dev` at `9155f673`)

At fork time the base was `upstream/dev` at `9155f673` (2026-08-15 17:42 UTC), one release past
**v1.7.0** (versionCode 56, released 2026-08-07).
