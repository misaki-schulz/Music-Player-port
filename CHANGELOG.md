# Changelog

## port.12.2 — 2026-12-17

- Fixed long playlist names and localized labels running into adjacent controls. Local tracks without title tags now show the filename instead of a truncated folder path.
- Shortened Russian, French and Spanish settings labels and kept long group titles clear of track durations.
- Stop automatic skipping when YouTube explicitly requests bot verification. Show a sign-in message and keep the saved playlist intact.
- Added Minecraft 26.4 builds for Fabric, Forge and NeoForge with Java 25 and resource pack format 104.0.
- Updated player screens, scrolling lists, controls, the pause menu and the in-game overlay for the 26.4 rendering API. Updated slider click sounds and widget narration.
- Dropped Fabric 1.20.1, Forge 1.21.1, 1.21.11, 26.1 through 26.1.2 and 26.2, and NeoForge 1.20.1, 1.21.11 and 26.2.
- Updated mod metadata, JAR names and GitHub Actions artifacts to port.12.2. The 17 supported combinations produce 13 release JARs in `dist/port.12.2/`.

## port.12 — 2026-12-17

- Updated the mod version and release JAR names to port.12; packaged builds go to `dist/port.12/`.
- Improved track search and importing, including direct link imports and filtering folder imports to audio files.
- Updated playlist and settings storage, player controls, and confirmation dialogs.
- Added French and Spanish translations and updated the existing translations.

## port.11.1 — 2026-11-26

- Fixed YouTube tracks failing to start or being skipped with `a.addOnDisposeCallback is not a function` after YouTube player changes.
- Updated the pinned local yt-cipher and EJS revisions and youtube-source-services to 1.0.4.
- Start local YouTube services in the background so service installation and startup no longer block track loading.
- Use the external cipher while the local service starts or after a local cipher I/O error, including HTTP 500, with a 30-second retry delay and a separate HTTP session.
- Applied the YouTube fix to all Fabric, Forge and NeoForge audio profiles; release packaging checks the bundled service configuration and compiled manager classes.
- Updated mod versions and JAR names to port.11.1. Packaged builds now go to `dist/port.11.1/`.

## port.11 — 2026-11-19

- Kept Fabric, Forge and NeoForge profiles for Minecraft 1.20.1, 1.21.1, 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2 and 26.3.
- YouTube requests start the local signature and poToken services when needed. An external signature service can be configured with the JVM properties `musicplayer.youtube.cipher.url` and `musicplayer.youtube.cipher.password`.
- Updated Lavaplayer and LavaSrc for SoundCloud AAC playback.
- Packaged builds go to `dist/port.11/`.

## port.10.2 — 2026-10-10

- Added Forge builds for 16 Minecraft versions with official Forge releases. The 1.21.2 build was available for Fabric and NeoForge.
- SoundCloud now passes track authorization, refreshes tracks before playback and tries another format after an HTTP 401, 403 or 404. It accepts MIME parameters and skips unsupported Ogg codecs.
- Fixed audio thread shutdown when Minecraft closes.
- Added a SoundCloud test that uses a local HTTP server to check authorization, refresh and format fallback.

## port.10 — 2026-10-01

- Added search by playlist name and by title of saved tracks.
- Search ignores case and surrounding spaces.
- Clearing a search restores duplicate and unavailable entries.
- Filtering leaves playlist order, track order, and the playback queue unchanged.
- Text fields no longer trigger music hotkeys while typing.
- Added search labels and empty-result messages in all nine bundled languages.

See the [saved client test report](ports/client-gui/last-results.md) for the profiles tested in Minecraft.

Release: [port.10](https://github.com/misaki-schulz/Music-Player-port/releases/tag/port.10)

## port.9 — 2026-10-01

- Added playlist sorting by title, artist, and file name or URI in both directions.
- Sorting is case-insensitive and compares numbers naturally, so `Track 2` comes before `Track 10`.
- Saved order, duplicate entries, unavailable entries, and nested online playlists are preserved.
- Folder imports keep file-name order while metadata loads asynchronously.
- Fixed saved YouTube links after restarting Minecraft.
- Added a local mirror for the lavadsp and native-loader versions used by this release.

Release: [port.9](https://github.com/misaki-schulz/Music-Player-port/releases/tag/port.9)

## port.8

- Registered YouTube before the generic HTTP source so saved links work after a restart.
- Reauthorization updates the existing source.
- Saved playlist and token formats remain compatible.

## 2.7.1.351+mc26.2.port.1

- Ported the Fabric client to Minecraft 26.2 and Java 25.
- Updated the GUI, rendering, input, audio, localization, and resource APIs.
- Added the required adapted U Team Core classes.

## 2.7.1.351+mc26.2.port.2

- Added YouTube sign-in through the browser with a one-time code.
- Saved the refresh token between launches.
- Added a sign-in button to the settings screen.

## 2.7.1.351+mc26.2.port.3

- Updated the YouTube library with the TV OAuth User-Agent fix.

## 2.7.1.351+mc26.2.port.4

- Added a configurable external service for YouTube signature decoding.

## 2.7.1.351+mc26.2.port.5

- Fixed saved YouTube tracks after reopening Minecraft.
- Extended the volume range to 200.

## 2.7.1.351+mc26.2.port.6

- Added a ten-band equalizer and bass boost.
- Added selection for all bundled languages.

## 2.7.1.351+mc26.2.port.7

- Stopped audio and background workers when Minecraft closes.
