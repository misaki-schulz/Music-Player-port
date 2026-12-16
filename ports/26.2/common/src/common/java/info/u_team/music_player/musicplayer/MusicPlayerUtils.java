package info.u_team.music_player.musicplayer;

import info.u_team.music_player.lavaplayer.api.audio.IAudioTrack;
import info.u_team.music_player.lavaplayer.api.queue.ITrackManager;
import info.u_team.music_player.musicplayer.playlist.Playlist;
import info.u_team.music_player.musicplayer.playlist.Skip;

public final class MusicPlayerUtils {
	
	public static void stopPlayback() {
		final var playlists = MusicPlayerManager.getPlaylistManager().getPlaylists();
		playlists.removePlayingLock();
		if (playlists.getPlaying() != null) playlists.getPlaying().setStopable();
		playlists.setPlaying(null);
		MusicPlayerManager.getPlayer().getTrackManager().stop();
	}

	public static void changeVolume(int delta) {
		final var settings = MusicPlayerManager.getSettingsManager().getSettings();
		final int volume = Math.max(0, Math.min(200, settings.getVolume() + delta));
		if (volume == settings.getVolume()) return;
		settings.setVolume(volume);
		MusicPlayerManager.getPlayer().setVolume(volume);
	}

	public static void skipForward() {
		final ITrackManager manager = MusicPlayerManager.getPlayer().getTrackManager();
		final Playlist playlist = MusicPlayerManager.getPlaylistManager().getPlaylists().getPlaying();
		if (playlist != null) {
			if (playlist.skip(Skip.FORWARD)) {
				manager.skip();
			}
		}
	}
	
	public static void skipBack() {
		final ITrackManager manager = MusicPlayerManager.getPlayer().getTrackManager();
		final Playlist playlist = MusicPlayerManager.getPlaylistManager().getPlaylists().getPlaying();
		if (playlist != null) {
			final IAudioTrack currentlyPlaying = manager.getCurrentTrack();
			
			if (currentlyPlaying == null) {
				return;
			}
			
			long maxDuration = currentlyPlaying.getDuration() / 10;
			if (maxDuration > 10000) {
				maxDuration = 10000;
			}
			
			if (currentlyPlaying.getPosition() > maxDuration && !currentlyPlaying.getInfo().isStream()) {
				currentlyPlaying.setPosition(0);
			} else {
				if (playlist.skip(Skip.PREVIOUS)) {
					manager.skip();
				}
			}
		}
	}
}
