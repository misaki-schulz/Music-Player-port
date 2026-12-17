# Music Player — port.12.2

Music Player is a client mod for playing local files, HTTP audio links, YouTube and SoundCloud in Minecraft. This unofficial port is based on Music Player 2.7.4.384. [Upstream project](https://github.com/MC-U-Team/Music-Player) · [Maintainer](https://github.com/misaki-schulz)

## Install

| Loader | Supported Minecraft versions |
|---|---|
| Fabric | 1.21.1, 1.21.11, 26.1–26.1.2, 26.2, 26.3, 26.4 |
| Forge | 1.20.1, 26.3, 26.4 |
| NeoForge | 1.21.1, 26.1–26.1.2, 26.3, 26.4 |

[Download Music Player on CurseForge](https://www.curseforge.com/minecraft/mc-mods/music-player-port) or [GitHub Releases](https://github.com/misaki-schulz/Music-Player-port/releases/latest). Choose the JAR for your Minecraft version and loader and put it in `mods`. Fabric also requires Fabric API.

## Use the player

Press **F8** to open Music Player. You can also press **Esc** in a world and click **Music Player** in the top left. If the menu overlay is enabled, use its open button in the top right.

In **Options → Controls → Key Binds**, find **Music Player** to change the shortcuts. The defaults are F8 for the menu, numpad 8 for pause or resume, numpad 7 for the previous track and numpad 9 for the next track. Stop, volume up and volume down start unassigned. Volume changes by five percentage points per press.

- Paste a track link and click **Add all** to import it directly. Press **Enter** instead to preview the results and choose individual tracks.
- Search for playlists by name or for tracks you’ve already added. Sort a playlist by title, artist, file name or URL. Imports from a folder keep files in natural order, so `Track 2` comes before `Track 10`.
- Sign in to YouTube from the player settings. Sign-in opens in your browser, and the mod saves its sign-in token in the Minecraft configuration folder.
- Use the equalizer and bass boost from the player settings. You can also select one of the eleven bundled languages.

## Build

Run `build-menu.bat` on Windows or `sh build-menu.sh` on Linux or macOS. Release JARs go to `dist/port.12.2/`.

[Build instructions and loader versions](ports/README.md) · [Changelog](CHANGELOG.md)

## License

[Apache-2.0](LICENSE). See [NOTICE](NOTICE) and [third-party licenses](THIRD_PARTY_LICENSES).
