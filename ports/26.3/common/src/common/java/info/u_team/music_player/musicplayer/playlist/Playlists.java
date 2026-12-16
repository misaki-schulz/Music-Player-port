package info.u_team.music_player.musicplayer.playlist;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.google.common.collect.Iterators;

import info.u_team.music_player.musicplayer.MusicPlayerManager;

public class Playlists implements Iterable<Playlist> {
	
	private final List<Playlist> playlists;
	
	private transient Playlist pending;
	private transient Playlist playing;
	
	public Playlists() {
		playlists = new ArrayList<>();
	}
	
	public boolean isValid() {
		return playlists != null && playlists.stream().allMatch(playlist ->
				playlist != null && playlist.name != null && playlist.uris != null
				&& playlist.uris.stream().allMatch(uri -> uri != null && uri.get() != null));
	}

	public int size() {
		return playlists.size();
	}
	
	public Playlist get(int index) {
		return playlists.get(index);
	}
	
	public void add(Playlist playlist) {
		playlists.add(playlist);
		save();
	}
	
	public void remove(Playlist playlist) {
		if (!playlists.remove(playlist)) return;
		if (playing == playlist) playing = null;
		if (pending == playlist) pending = null;
		playlist.shutdown();
		save();
	}
	
	public void setPlayingLock(Playlist playlist) {
		pending = playlist;
	}

	public boolean isPending(Playlist playlist) {
		return pending == playlist;
	}
	
	public void removePlayingLock() {
		pending = null;
	}
	
	public boolean isPlayingLock() {
		return pending != null;
	}
	
	public void setPlaying(Playlist playing) {
		this.playing = playing;
	}
	
	public Playlist getPlaying() {
		return playing;
	}
	
	@Override
	public Iterator<Playlist> iterator() {
		return Iterators.unmodifiableIterator(playlists.iterator());
	}

	public void shutdown() {
		playlists.forEach(Playlist::shutdown);
	}
	
	private void save() {
		MusicPlayerManager.getPlaylistManager().writeToFile();
	}
	
}
