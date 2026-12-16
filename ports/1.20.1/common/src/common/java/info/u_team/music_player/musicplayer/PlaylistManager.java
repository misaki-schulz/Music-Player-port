package info.u_team.music_player.musicplayer;

import java.nio.file.Path;

import com.google.gson.Gson;

import info.u_team.music_player.musicplayer.playlist.Playlists;

public class PlaylistManager implements IGsonLoadable {
	
	private final Gson gson;
	
	private JsonStore<Playlists> store;
	
	private Playlists playlists;
	
	PlaylistManager(Gson gson) {
		this.gson = gson;
	}
	
	@Override
	public void setBasePath(Path basePath) {
		store = new JsonStore<>(gson, basePath.resolve("playlist.json.gz"), Playlists.class, true);
	}
	
	@Override
	public void loadFromFile() {
		playlists = store.load(Playlists::new, Playlists::isValid);
	}

	@Override
	public void writeToFile() {
		trySave();
	}

	public boolean trySave() {
		return store.save(playlists);
	}

	public Playlists getPlaylists() {
		return playlists;
	}
}
