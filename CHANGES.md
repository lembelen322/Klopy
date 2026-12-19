# Klopy changelog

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
