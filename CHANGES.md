# Klopy changelog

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
