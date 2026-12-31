# Changelog

## Unreleased

- Added separate Minecraft 26.4.1 builds for Fabric, Forge and NeoForge.

## port.12.2 — 2026-12-17

- Added Minecraft 26.4 support for Fabric, Forge and NeoForge.
- Fixed overlapping playlist names, track durations and settings labels.
- Local tracks without titles now display their file names.
- When YouTube requires verification, the player prompts you to sign in instead of skipping tracks.

## port.12 — 2026-12-17

- Added French and Spanish and filled in missing translations across all 11 languages.
- Playlists and settings now save through temporary files. If a file is corrupt, the player tries to restore it from a `.bak` backup.
- Added confirmation before deleting a track or playlist or resetting the equalizer.
- Fixed playback errors caused by invalid track positions. Deleting a playlist now stops its background tasks.
- Shuffle no longer repeats the current track when another is available.
- **Add all** now accepts pasted links without pressing Enter. New searches clear old results, and imports report how many tracks were added or what went wrong.
- Saved tracks show a checkmark in place of **+**. Bulk imports skip links already in the current playlist.
- Folder imports skip non-audio files. Bulk imports save once and roll back new entries if saving fails.
- Added a pause menu button and seven customizable shortcuts. F8 and numpad defaults are unchanged. Stop and volume controls start unassigned.
- Removed the forced exit when the audio player fails to initialize.

## port.11.1 — 2026-11-26

- Fixed skipped or unplayable YouTube tracks.
- YouTube services now start in the background and use a fallback during startup or connection failures.

## port.11 — 2026-11-19

- Added on-demand YouTube services and support for an external signature decoder.
- Improved SoundCloud AAC playback.

## port.10.2 — 2026-10-10

- Added Forge builds for 16 Minecraft versions.
- Improved SoundCloud playback when links expire or a format fails.
- Fixed audio shutdown when Minecraft closes.

## port.10 — 2026-10-01

- Added case-insensitive playlist and track search that preserves the playback queue.
- Music shortcuts no longer activate while typing.

## port.9 — 2026-10-01

- Added sorting by title, artist, file name or URL.
- Folder imports now keep files in natural order.
- Fixed saved YouTube links after restarting Minecraft.

## port.8

- Improved YouTube link handling and account reauthorization.

## 2.7.1.351+mc26.2.port.7

- Fixed audio and background tasks continuing after Minecraft closes.

## 2.7.1.351+mc26.2.port.6

- Added a ten-band equalizer and bass boost.
- Added a language selector.

## 2.7.1.351+mc26.2.port.5

- Fixed saved YouTube tracks after restarting Minecraft.
- Raised the volume limit to 200.

## 2.7.1.351+mc26.2.port.4

- Added configurable external YouTube signature decoding.

## 2.7.1.351+mc26.2.port.3

- Fixed YouTube sign-in for the TV client.

## 2.7.1.351+mc26.2.port.2

- Added browser-based YouTube sign-in that persists between sessions.

## 2.7.1.351+mc26.2.port.1

- Ported the Fabric client to Minecraft 26.2 and Java 25.
