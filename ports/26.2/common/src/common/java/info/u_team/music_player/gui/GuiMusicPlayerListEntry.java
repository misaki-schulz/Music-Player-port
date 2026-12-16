// Modified for Minecraft 26.2 by misaki-schulz; see NOTICE.
package info.u_team.music_player.gui;

import static info.u_team.music_player.init.MusicPlayerLocalization.GUI_PLAYLISTS_ENTRIES;
import static info.u_team.music_player.init.MusicPlayerLocalization.GUI_PLAYLISTS_ENTRY;
import static info.u_team.music_player.init.MusicPlayerLocalization.GUI_PLAYLISTS_NO_NAME;
import static info.u_team.music_player.init.MusicPlayerLocalization.getTranslation;

import org.apache.commons.lang3.tuple.Pair;

import info.u_team.music_player.gui.playlist.GuiMusicPlaylist;
import info.u_team.music_player.gui.util.GuiTrackUtils;
import info.u_team.music_player.init.MusicPlayerResources;
import info.u_team.music_player.lavaplayer.api.audio.IAudioTrack;
import info.u_team.music_player.lavaplayer.api.queue.ITrackManager;
import info.u_team.music_player.musicplayer.MusicPlayerManager;
import info.u_team.music_player.musicplayer.playlist.LoadedTracks;
import info.u_team.music_player.musicplayer.playlist.Playlist;
import info.u_team.music_player.musicplayer.playlist.Playlists;
import info.u_team.music_player.musicplayer.playlist.Skip;
import info.u_team.music_player.gui.widget.ImageButton;
import info.u_team.music_player.gui.widget.ImageToggleButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

class GuiMusicPlayerListEntry extends BetterScrollableListEntry<GuiMusicPlayerListEntry> {
	
	private final Playlists playlists;
	private final Playlist playlist;
	
	private final ImageToggleButton playPlaylistButton;
	private final ImageButton openPlaylistButton;
	private final ImageButton deletePlaylistButton;
	
	public GuiMusicPlayerListEntry(GuiMusicPlayerList gui, Playlists playlists, Playlist playlist) {
		this.playlists = playlists;
		this.playlist = playlist;
		
		playPlaylistButton = addChildren(new ImageToggleButton(0, 0, 20, 20, MusicPlayerResources.TEXTURE_PLAY, MusicPlayerResources.TEXTURE_STOP, playlist.equals(playlists.getPlaying())));
		playPlaylistButton.active = !playlists.isPlayingLock();
		
		playPlaylistButton.setPressable(() -> {
			final boolean play = playPlaylistButton.isToggled();
			if (playlists.isPlayingLock()) {
				return;
			}
			gui.children().stream().filter(entry -> entry != this).forEach(entry -> entry.playPlaylistButton.setToggled(false)); // Reset all playlist buttons except this one
			
			final Runnable runnable = () -> {
				final ITrackManager manager = MusicPlayerManager.getPlayer().getTrackManager();
				
				// Start playlist
				if (play) {
					if (!playlist.isEmpty()) {
						playlists.setPlaying(playlist);
						final Pair<LoadedTracks, IAudioTrack> pair = playlist.getFirstTrack();
						playlist.setPlayable(pair.getLeft(), pair.getRight());
						if (pair.getLeft().hasError() || pair.getRight() == null) {
							playlist.skip(Skip.FORWARD);
						}
						manager.setTrackQueue(playlist);
						manager.start();
					} else {
						playlists.setPlaying(null);
						playlist.setStopable();
						manager.stop();
						playPlaylistButton.setToggled(false);
					}
				} else {
					playlists.setPlaying(null);
					playlist.setStopable();
					manager.stop();
				}
				
				playlists.removePlayingLock();
				
				if (minecraft.gui.screen() instanceof final GuiMusicPlayer musicplayergui) {
					final GuiMusicPlayerList newGui = musicplayergui.getPlaylistsList();
					newGui.children().forEach(entry -> entry.playPlaylistButton.active = true);
				} else if (minecraft.gui.screen() instanceof final GuiMusicPlaylist musicplaylistgui) {
					musicplaylistgui.getTrackList().updateAllEntries();
				}
			};
			
			gui.children().forEach(entry -> entry.playPlaylistButton.active = false);
			playlists.setPlayingLock(playlist);
			
			if (!playlist.isLoaded() || playlist.needsReloadForYoutube()) {
				playlist.load(() -> minecraft.execute(() -> {
					if (playlists.isPending(playlist)) runnable.run();
				}));
			} else {
				runnable.run();
			}
		});
		
		openPlaylistButton = addChildren(new ImageButton(0, 0, 20, 20, MusicPlayerResources.TEXTURE_OPEN));
		openPlaylistButton.setPressable(() -> minecraft.gui.setScreen(new GuiMusicPlaylist(playlist)));
		
		deletePlaylistButton = addChildren(new ImageButton(0, 0, 20, 20, MusicPlayerResources.TEXTURE_CLEAR));
		deletePlaylistButton.setPressable(() -> ConfirmAction.show("gui.confirm.playlist",
				playlist.getName().isEmpty() ? getTranslation(GUI_PLAYLISTS_NO_NAME) : playlist.getName(), () -> {
					if (playlists.getPlaying() == playlist) MusicPlayerManager.getPlayer().getTrackManager().stop();
					gui.removePlaylist(this);
				}));
	}
	
	@Override
	public void render(GuiGraphicsExtractor guiGraphics, int slotIndex, int entryY, int entryX, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float partialTicks) {
		String name = playlist.getName();
		if (name.isEmpty()) {
			name = "\u00A7o" + getTranslation(GUI_PLAYLISTS_NO_NAME);
		}
		guiGraphics.text(minecraft.font, GuiTrackUtils.trimToWith(name, entryWidth - entryX - 75), entryX + 5, entryY + 5, playlist.equals(playlists.getPlaying()) ? 0xFF0083FF : 0xFFFFF00F, false);
		guiGraphics.text(minecraft.font, playlist.getEntrySize() + " " + getTranslation(playlist.getEntrySize() > 1 ? GUI_PLAYLISTS_ENTRIES : GUI_PLAYLISTS_ENTRY), entryX + 5, entryY + 30, 0xFFFFFFFF, false);
		
		playPlaylistButton.active = !playlists.isPlayingLock();
		if (playPlaylistButton.active) playPlaylistButton.setToggled(playlist == playlists.getPlaying());
		playPlaylistButton.setX(entryWidth - 65);
		playPlaylistButton.setY(entryY + 12);
		playPlaylistButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
		
		openPlaylistButton.setX(entryWidth - 40);
		openPlaylistButton.setY(entryY + 12);
		openPlaylistButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
		
		deletePlaylistButton.setX(entryWidth - 15);
		deletePlaylistButton.setY(entryY + 12);
		deletePlaylistButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
	}
	
	public Playlist getPlaylist() {
		return playlist;
	}
	
	@Override
	public Component getNarration() {
		return CommonComponents.EMPTY;
	}
}
