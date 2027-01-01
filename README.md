<div align="center">

<img src="fastlane/metadata/android/en-US/images/icon.png" width="120" alt="白い熊 音楽乙 app icon" />

# 白い熊 音楽乙

**A YouTube Music client for Android — ad-free, background playback, synced lyrics, in black and yellow.**

A fork of [SimpMusic](https://github.com/maxrave-dev/SimpMusic) with **major additions**: a full
black-and-yellow UI in which every item has a colour of its own, settable in-app with fonts, sizes
and shapes; pill buttons, outlined switches and colour-coded menu rows throughout; an app-language
picker; its own file dialog and share dialog; external font import; a category-ZIP Export / Import; headless backup automation that can restore this app's data onto a
wiped phone; Android Auto in the house colours; and no telemetry at all.

Installs **side-by-side** with the official SimpMusic (app id `shiroikuma.ongakuots`).

**📥 Latest release: [`2.9.0+2026-12-28.08-35.g98e410ac+004`](https://github.com/ShiroiKuma0/shiroikuma-ongakuots/releases/latest)** — [all releases & APK downloads »](https://github.com/ShiroiKuma0/shiroikuma-ongakuots/releases)

</div>

---

## 🎨 白い熊 音楽乙 UI — the whole look, settable

One page holds everything the app's appearance is built from. It is a **folding accordion with a
chip index on top**: twenty-four sections, each folded until you want it, each with a chip. Tap a
chip and its section unfolds and scrolls into view; long-press one and drag it, and the sections
reorder to match. The order and what is open are remembered, and travel in the export.

**A search field finds any item of the page**, in English and Japanese at once, whichever is set. A
tap on a hit unfolds its section, scrolls to the item and lets it flash.

**Every item has a colour of its own.** 24 foundation colours and 100 item roles — a button's frame,
label and ground, a dialog's ground, frame, title and text, both states of a switch, a menu's
divider and each of its icon colours, a settings row's title and explanation — each in the section
of the thing it paints, with a plain-language line saying what that is. A role follows the
foundation colour it derives from until you set it, and ↺ puts it back. The picker is four RGBA
sliders under a live preview, with one-click boxes for the default and every colour picked before.

Type, shape and density are sliders: text size as a percentage applied to every style at once,
weight 100–900, corner roundness and border thickness both reaching **0**, icon size, and row
spacing.

**Every control previews itself.** The page edits the same state the whole app renders from, so a
slider lands on the live app on the next frame — no apply button, no restart.

Reached by **long-pressing the settings cog** on the home screen, or from the top of Settings.

---

## 🔘 Pills, outlined switches, and menus you read by colour

**No button is filled.** Every action is an outlined pill: the one main action of a block has a
thick frame and a bold label, every other a thin one, and an action that deletes lends its red to
frame and label. A switch is an outline with a solid dot — right and yellow when on, left and a
dimmer yellow when off.

**A menu is read by colour before it is read by word.** Every action row of a sheet is a full-width
pill with its icon inside, and the icon says what the row does: green plays and connects, blue
writes and adds, light blue is an artist or an account, orange shares and downloads, rose blocks,
red deletes. A › marks a row that opens something. Settings rows carry the same icons.

All of it reaches SimpMusic's own screens without rewriting them: the widgets are drop-ins that
upstream's files take by a single import line, re-applied by one script after every upstream sync.

---

## 🔎 Filters in one look

Every list you narrow looks and works the same: the search field is always there and says how many
items it lets through (“**12** / 340”); a thin share bar shows the app log's info, warnings and
errors, each as wide as its share; only what is on shows as tokens, one tap to take it off; and a
fold button opens every filter in place under the row — never a sheet, and live, with no Apply.
Chips are held and carried to reorder them or to pin them in the row; held and let go, they say
what they do. Your own playlists, YouTube playlists, the Library lists and the app log use it.

---

## 📂 Its own file dialog

Saving, opening and choosing a directory happen in the app's own dialog instead of Android's picker:
five looks of the list, a places menu, a scroll grip for long lists, and a search by name, tags or
regular expression through the open directory and everything below it. It needs the access to all
files, which the app asks for at the start; without it, Android's picker does the work.

---

## 📤 A share dialog you arrange

Every share opens the app's own dialog, with one pill for each app that takes what you send. Hold a
pill and move it, and the order stays; hide what you never use; give a pill another name, icon or
colour. **Direct targets** go further: a chat or a paired device inside one of the sister apps gets a
pill of its own.

---

## 🌐 App language

The first section of the UI page. 日本語 and English sit on top as two pills that never scroll; under
them a framed list offers "System default" and the languages the app is actually translated into —
ten in all, each with its flag — instead of every language upstream happens to declare. The fork
carries a **complete Japanese translation**, upstream's strings and its own.

---

## ⬛ Black and yellow, by default

Not a theme you switch on — the default. Black surfaces, yellow text, yellow borders, everywhere:
the player and its traced transport button, the lyrics, the immersive artist/album/playlist pages,
every dialog, the mini player, the navigation rail, the seek bar. The master switch falls back to
stock Material with every edit kept, so the two can be compared without losing work.

**It follows upstream, not the other way round.** SimpMusic 2.0.0 rebuilt the player into
selectable styles and rewrote the lyric renderer, and 2.1 – 2.7 rebuilt Home, Settings and the
sheets; the house look was re-derived onto all of it rather than left behind — the Classic,
Material 3 Expressive, Apple Music and SoundCloud players, the
word-by-word lyric wipe, Wrapped, the equalizer, the rewritten Analytics, the three home-screen
widgets and the like burst. A widget renders outside the app's own composition, so it reads the
theme from the same store the settings page writes; nothing about it is a second palette.

The lyrics carry a deliberate inversion: the line **not** being sung is yellow and the line being
sung goes **white**, word by word — the current line is marked by going white against yellow rather
than by everything else going faint.

---

## 🎛 Every fork change is a switch

The page holds not just how the fork *looks* but what it **does** differently. Flat player backdrop,
flat page backgrounds, flat surfaces instead of liquid glass, players in the theme's colours, traced
transport button, traced action buttons, house mini player, band side rules, frames — each defaults to the fork's behaviour and restores upstream's when turned off. So the
section doubles as a way to see exactly what this fork changed, one switch at a time.

---

## 🔤 Your own fonts

Import any `.ttf`/`.otf` through the picker; the file is copied into the app's own store, so it
survives a reboot in a way a borrowed SAF grant does not. Every option in the picker is **drawn in
its own glyphs** — the only honest way to choose a typeface.

---

## 💾 Export / Import — one ZIP, five categories

A category archive holding everything the app lets you set: the UI theme, imported fonts, all app
settings, the library and listening history, and (opt-in) the downloaded audio. Pick a directory once;
the panel shows the newest archive in it as it opens. Written `.part` and renamed only when closed,
so a killed export never leaves something a later restore mistakes for a backup.

The entry names are deliberately the ones **upstream's own backup uses**, so an archive written here
restores through stock SimpMusic, and a stock archive restores here.

---

## 🤖 Backup automation (保存復元), and a restore that survives a wiped phone

Implements the sister-app contract. The export half is three broadcast actions: the export runs in a
foreground service under a wakelock, reports live progress in real counts, sends exactly one terminal
reply, and takes a cancel that is safe at any moment and always removes the partial file. That is
what lets 白い熊 自由作業盤 back this app up headlessly as part of a batch across every sister app.

**Answering is the default.** The switch ships on and the authorization token is opt-in, because the
case this exists to serve is a phone that has just been wiped — where nothing has been configured and
nobody has pasted a secret anywhere. A token sent to an app that is not asking for one is ignored
rather than refused, so a caller configured last year still works.

The second half is a **data door**: a `ContentProvider` that identifies its caller three ways — exact
package name, a uid cross-check, and a pinned signing certificate — and moves the archive through a
file descriptor the caller opened rather than a path it named. That lets 白い熊 応用管理 back this app
up *with its library* and put both back afterwards, so a clean phone can be returned to where it was
without root.

---

## 🚗 Android Auto in the house colours

A car theme makes `CarColor.PRIMARY`/`SECONDARY` the house yellow, and a runtime colour follows the
two Auto slots on the UI page. Auto's host draws its own backgrounds and enforces its own contrast
for driver-distraction reasons, so the yellow lands on what the app is allowed to tint — the
floating action button, the now-playing row marker, the action strip.

Besides Google's Android Auto, the car screens also open in 白い熊 車, which is accepted as a car
host by its signing certificate.

---

## 🔇 Nothing phones home

Built FOSS: no Sentry, no Firebase Crashlytics, no Google Cast SDK, Last.fm stubbed. The in-app
updater is removed rather than repointed — it asks GitHub for *upstream's* newest release, which
could only ever offer an APK that cannot install over this one. Upstream's blog-promo dialog, its
daily blog-RSS notification worker, its remote-config launch banners and promo line, its
sponsor and review links, and its “Help & feedback” links to SimpMusic's Discord, issues and Reddit
are gone too. So is the check that locks any build not signed by upstream
out of the app, which fetched its keys from the network at every start.

---

## Differences at a glance

| | 白い熊 音楽乙 | SimpMusic |
| --- | --- | --- |
| Package | `shiroikuma.ongakuots` — installs alongside | `com.maxrave.simpmusic` |
| Look | black / yellow `#FFFF00`, every item's colour settable in-app | Material You from a seed colour |
| Buttons and menus | outlined pills, outlined switches, menu rows colour-coded by what they do | filled Material buttons, liquid glass |
| Language picker | ten well-translated languages, 日本語 and English pinned; full Japanese | 28 languages of varying completeness |
| Fonts | any imported file, previewed in its own glyphs | bundled Poppins |
| Files and sharing | own file dialog and share dialog, with direct targets | Android's picker and share sheet |
| Backup | category ZIP + headless automation + data door for a clean-phone restore | single backup/restore file |
| Fork changes | each one a switch, revertible to upstream's behaviour | n/a |
| Telemetry | **none** | opt-out crash reporting in the full build |
| In-app updater | removed | checks upstream's GitHub releases |
| ABI | `arm64-v8a` only | armeabi-v7a + arm64-v8a + x86_64 |

---

## Built on SimpMusic

A fork of [SimpMusic](https://github.com/maxrave-dev/SimpMusic) by
[maxrave-dev](https://github.com/maxrave-dev) — a genuinely excellent, genuinely free YouTube Music
client, and all of the hard parts here are theirs: the player, the scraper, the lyrics pipeline, the
library. **If you are looking for SimpMusic itself, go there** — that is where the work happens and
where issues and support belong. This repo is one person's private build with their own changes on
top. The lyrics and chart services the app talks to remain maxrave-dev's own.

Released under the **GPL-3.0**, the same as upstream.

## Branches

| Branch | Purpose |
| --- | --- |
| `custom` | 白い熊's work. The default branch — this is what you are looking at. |
| `master` | A pure mirror of `upstream/dev`, fast-forward only. |

Versions read `<upstream>+<upstream-base date>.<HH-MM UTC>.g<sha8>+<build>` — the middle group pins
the exact upstream commit a build sits on, and moves only on a sync.

## Building

```bash
git clone --recurse-submodules https://github.com/ShiroiKuma0/shiroikuma-ongakuots
cd shiroikuma-ongakuots
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ANDROID_HOME=$HOME/android-sdk
./gradlew buildFork          # signed release APK; needs a keystore.properties
```

Without a `keystore.properties` the release APK is unsigned; `./gradlew :androidApp:assembleDebug`
needs no key. The `core` submodule is not optional — the `:common`, `:data`, `:domain`, service and
media modules resolve out of it. See `.claude/CLAUDE.md` for the full pipeline.
