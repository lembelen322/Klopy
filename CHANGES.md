# Klopy changelog

## 1.5.0
- **Fixed navbar height bug:** Added `Modifier.align(Alignment.BottomCenter)` to the dock `Column` inside `MainActivity.kt` so `MiniPlayer` and `BottomNavBar` stay anchored neatly above the gesture bar instead of jumping to the top of `BottomFadeScrim`.
- **New non-cat Apple Music-style launcher icons (new default!):** Generated 4 crisp supersampled icons with zero cats — **Apple Ruby** (new default: classic white double eighth-note on crimson-coral gradient), **Midnight** (studio waveform inside glowing halo ring), **Aurora Glass** (frosted disc on sapphire-teal gradient), and **Studio** (warm gold vinyl on matte graphite). Adaptive layers + legacy mipmaps for all densities.
- **Jokes master switch (`KlopyJokes`, OFF by default):** All joke features (fake ads, falling garland, cat bottom row with cheese/tree/bread/delete joke, logo meow quips, epilepsy flicker mode, System joke entries) are now disabled by default and cleanly gated behind **Settings → Appearance → Приколы Klopy**.
- **Major Chats & Comments redesign (`FriendsAndChatScreen.kt`, `NewsCommentsScreen.kt`):** iOS iMessage-style grouped bubbles with directional tail corners, crisp accent outgoing bubbles, soft elevated incoming bubbles with `0.5dp` hairline borders, refined reply quote contrast, polished friend rows, and clean unread badges.
- **More Apple Music polish & useful features:**
  - Dual **Слушать / Перемешать** capsule action bar + track count and total duration in `LibraryScreen.kt`.
  - Wired persistent **`KlopySearchHistory.onlineQueries`** into `YouTubeMusicScreen.kt` (recent online searches with one-tap repeat, single delete, and clear all) + iOS `12dp` search bar and `iosPressScale` rows.
  - Added **Share Lyrics** button inside `LyricsScreen.kt` (`Artist — Title` + full lyrics).
- Version 1.5.0, versionCode 11.

## 1.4.0
- Base: LorMusic 1.10.3.1 (clean 3-way merge of `Lorraine.kt`, `MainActivity.kt`, `LorShareSheet.kt`, `LyricLines.kt`, `FriendsAndChatScreen.kt`, `LyricsScreen.kt`, `NewsCommentsScreen.kt`, `NowPlayingScreen.kt`) + upgraded to `llib-1.10.3.1.aar`.
- Fixed LorMusic/Klopy bugs:
  - Routed all `LorSocialManager` methods (friends, requests, DMs, rich messages, notifications) through `LlibClient.social` when `LLIB_FORK_KEY` is configured.
  - Fixed `ProfileScreen` sleep timer dialog always passing `currentRemainingSec = null` (hiding active countdown & reset button).
  - Routed `NewsUpdateNotifier` through `LlibClient.news.listNews()` when using LLIB.
  - Replaced naive `delay(1000)` sleep timer and fixed `1000L` listening time tick with accurate `SystemClock.elapsedRealtime()` deltas.
  - Fixed redundant null checks and unsafe `!!` calls in `SongArtwork.kt` and `LorAuthScreens.kt`, updated stale `LLIB 1.10.2` label in `LorServers.kt`.
- Ported features & design patterns from BitChord 1.12:
  - Global iOS rubber-band overscroll (`ui/ios/IosOverscroll.kt`, wired via `LocalOverscrollFactory` in `MainActivity.kt`).
  - Smooth 16-stop cubic-eased `BottomFadeScrim` behind the floating tab bar and mini player.
  - On-device persistent search history (`data/KlopySearchHistory.kt`) integrated into `SearchScreen` and `LocalSearchScreen`.
  - On-device Listening Statistics & Apple Replay screen (`data/KlopyStats.kt`, `ui/screens/StatsScreen.kt`) with monthly JSON buckets, wall-clock sampling, period switcher (Month / Year / All Time), KPI card, active streak, peak hour, 7-day chart, Top Artists, Top Tracks, share/export summary, and reset.
  - Smart Sleep Timer upgrade: `elapsedRealtime()` deadline, smooth 30-second audio fade-out, quick preset chips (15 / 30 / 45 / 60 min), and "End of current track" mode.
- Deep iOS redesign & polish:
  - Floating Apple Music pill `MiniPlayer` (16dp corners, 0.5dp hairline border, 8dp bordered artwork, `iosPressScale`, thin bottom progress bar).
  - iOS-style search bars (12dp rounded fields) and hairline-divided rows in `SearchScreen` and `LocalSearchScreen`, plus total duration readout.
  - `PlaylistsScreen` cards (`16dp` corners, `0.5dp` border, `iosPressScale`).
  - `JoinedBlurNavigationBar` hairline polish & tab press feedback; `NowPlayingScreen` sleep button spring feedback.
  - One-tap "Copy title" (`Artist — Title`) added to `SongActionsSheet`.
- Version 1.4.0, versionCode 10.

## 1.3.0
- Base: LorMusic 1.10.3 (Friends & Chat, `LorSocialManager`, `IosMediaViewer`, `LorShareSheet`, `LocalSearchScreen`, new snow simulation, `llib-1.10.3.aar`).
- New iOS-style launcher icon (`iOS Glass` — coral-rose-violet liquid-glass gradient with white double note and cat ears, adaptive PNG layers + legacy mipmaps).
- "LorMusic" section and News section redesigned in crisp iOS / Apple News style (16–18dp cards, 0.5dp hairline borders, iOS search bar, news counter badge).
- Default track covers (`DefaultSongCover.kt`) redesigned in Apple Music / iOS style (8 vibrant multi-stop gradients with glass sheen and white double music note).
- New iOS motion & helper kit (`ui/ios/IosMotion.kt`): `iosPressScale` spring tap bounce, `iosAppear` staggered entrance animations, `iosPulseWhen`, and `formatTotalDuration`. Applied across track rows, News, LorMusic catalog, Library button, and icon carousel.
- Expanded `IosSymbols.kt` with 50+ SF-Symbols-inspired icons (added Sparkles, Newspaper, Star, Palette, Repeat, Settings, Attach, Send, Logout, Folder, Trophy, Share).
- Version 1.3.0, versionCode 9.

## 1.2.0
- Base: LorMusic 1.10.2 (3-way merge of 1.10.0 -> 1.10.2: updated comments with voice/files, 3-color gradient nicks, video avatars, tablet side nav rail, checkers improvements, YouTube Music updates, LiquidMenu fixes).
- Full LLIB 1.10.2 integration: LorMusic accounts (email/password login, registration, QR login, profile editing, favorite track, devices, public profiles, user search), public playlists, news comments (including voice & files), emoji store, pinned achievements, checkers wins — all routed through `LlibClient` when `LLIB_FORK_KEY` is configured.
- Track lists redesigned in iOS / Apple Music style: 8dp rounded artwork with subtle border, 0.5dp inset hairline dividers, crisp typography, horizontal ellipsis menu.
- Settings redesigned in iOS inset-grouped style: 14dp grouped cards, 30dp colorful iOS icon badges, 0.5dp inset dividers, muted descriptions and disclosure chevrons.
- New SF-Symbols-inspired icon set (`ui/icons/IosSymbols.kt`) mapped globally in `KlopyIcons.kt` (35+ top glyphs replaced; cat paw kept for Favorites).
- Version 1.2.0, versionCode 8.

## 1.1.0
- Base: LorMusic 1.10.0 (unified catalog, accounts, cloud sync, public playlists, new lyrics screen, checkers, upstream catalog animation with predictive back).
- iOS style: switches, spinners, Klopy alerts, iOS progress/volume bars on by default, rounder shapes, iOS Blue accent, test iOS launcher icon.
- Official llib 1.0.0 in app/libs. Set LLIB_FORK_KEY (keystore.properties, env or GitHub secret). Only the news list uses it so far; upstream accounts still need LORRAINE_ENDPOINT.
- Version 1.1.0, versionCode 7.

## 1.1.0 BETA-1
- Base: LorMusic 1.10.0 BETA-7 (includes upstream accounts and cloud sync; they need LORRAINE_ENDPOINT, empty by default). News notifications still query lormusic.duckdns.org.
- Catalog opening for YouTube Music / SoundCloud reworked; predictive back plays it in reverse and is on by default.
- Player: iOS progress bar with remaining time, iOS volume bar, stronger cover shrink on pause (with "iOS buttons" enabled).

## 1.0.0 (release)
- Base: LorMusic 1.9.3. Lorraine is restored as upstream ships it; removing it again would have meant cutting into many new files.
- Updater, News and release notes follow lembelen322/klopy.
- New: cheese, exploding New Year tree, epilepsy (shimmer) mode, smooth titles, window-like opening of YouTube Music and SoundCloud.
- Shimmer mode: 2 pulses per second, no red, warning before enabling, not saved.

## 1.0.0 BETA-4 (Android only)

### Base
- Rebased on LorMusic 1.9.1 (three-way merge of 1.9.0.1 -> 1.9.1 into Klopy). Taken from upstream: blurred dialogs, predictive back, Kazakh, compact mini player, new lyrics screen, YouTube Music fixes.
- Left out on purpose: Lorraine (private server), the iOS Style icon, the READ_MEDIA_IMAGES permission that only Lorraine photo upload needed, the old LorMusic logo vector.

### Cats instead of snow
- The snowfall switch is now "Серость и серность": small round cats (photos 1 and 3) fall and spin instead of snowflakes.

### Icons
- Nine launcher icons. New: "Серность" and "Кот обыкновенный". All photo icons are plain photos, no blur, no ring; the margin outside the visible window is a flat colour. Clawd is on white again.

### Ads (on by default, Settings -> Appearance -> Реклама)
- Five joke ads, all marked РЕКЛАМА with a fake erid. Shown 8 s after start, every 4th track, when Settings opens, or from the РЕКЛАМА entry in About. 45 s cooldown.
- Ad 1 giant cat, cross unlocks after 5 s. Ad 2 Clawd, giant cross in the centre. Ad 3 phone number, cross bottom left. Ad 4 Arch install, tiny cross. Ad 5 shocked cat, the cross runs away four times.
- Back gesture works on ads only after 10 s.

### Bottom of Settings
- A cat, a "Удалить" button and a loaf of bread. Delete asks "Ты что сука": one answer makes all the cats swarm the screen, then fire, then the app dies; the other changes nothing.
- Bread opens a lined notebook (blue pen, separate drawing from the squared one).

### Build
- `app/klopy.keystore` is optional: without it the build uses the debug key.
- GitHub Actions workflow builds the APK and publishes a pre-release.

## 1.0.0 BETA-3 (Android only)

### Interface icons
- Every `Icon(...)` now goes through `ui/icons/KlopyIcons.kt`, so all ~130 Material glyphs are redrawn in one place: rounded joins, slightly heavier line, 6% smaller to fit.
- Favorite heart replaced by a drawn paw (filled / outlined).
- Done programmatically, not by hand-drawing each icon. Icons that are drawable resources (ic_*) are untouched.

### Launcher icons
- Two more: calico cat and shocked tabby. Seven in total, plus Clawd.

### Auto-update
- Back, bound to github.com/lembelen322/klopy (releases API, newest release that has an .apk asset, pre-releases included).
- Version compare understands "1.0.0 BETA-3", "v1.0.0-beta.4", "1.0.0" (final is newer than any beta).
- Release notes are shown as is; the old Google Translate call was dropped.
- REQUEST_INSTALL_PACKAGES permission is back. The release must be signed with the same key as the installed app.

### New stuff
- Squared notebook (Profile -> About): blue ballpoint pen, red margin, undo, clear with confirmation, drawing is saved between launches.
- "Всякая хрень": real meow (synthesized WAV), pet the cat with haptics, ask Claude.
- Tapping the logo plays the meow every third tap.

### Claude hints
- About: three credit lines, "Claude edition" in the version line, developer menu, crash screen, welcome texts, empty states, lyrics loading text, notebook header ("Ученик: Claude").

## 1.0.0 BETA-2 (Android only; Desktop untouched)

### Design
- Warm palette instead of the cold blue one (dark and light), softer corner shapes, tighter headline tracking.
- New accents: Ginger Cat (default), Clawd Coral, Grey Cat, Green Eyes. Old accents are still there.
- Window and splash background matched to the new dark theme.
- Default cover for tracks without artwork is now a cat face drawn in code, six coats, picked per track.

### Icons
- Five launcher icons: ginger, tabby, grey, surprised cat and pixel Clawd. All redrawn: round photo with a ring over a blurred copy of itself; Clawd cleaned from the white background and placed on a warm dark gradient.
- Launcher layers rebuilt as real PNG layers plus legacy PNG fallbacks in every density (attempt to fix the default Android icon showing up).

### About screen
- Added "Все сделал ИИ Claude". Tapping the logo meows every third tap (12 taps still open the developer menu).

### Removed
- Lorraine assistant (needed a private server): screen, voice, history, markdown, icon, Gradle endpoint setting.
- server/ (private backend of the original author).

### Version
- 1.0.0 BETA-2, versionCode 2, release notes in app/src/main/assets/release-1.0.0 BETA-2.md.

## 1.0.0 BETA
- Renamed to Klopy, applicationId com.klopy.app, three cat icons, in-app auto-updater removed, unused icons and resources removed.
