// Modified for Minecraft 26.2 by misaki-schulz; see NOTICE.
package info.u_team.music_player.musicplayer;

import java.nio.file.Path;

import com.google.gson.Gson;

import info.u_team.music_player.musicplayer.settings.Settings;

public class SettingsManager implements IGsonLoadable {
	
	private final Gson gson;
	
	private JsonStore<Settings> store;
	
	private Settings settings;
	
	SettingsManager(Gson gson) {
		this.gson = gson;
	}
	
	@Override
	public void setBasePath(Path basePath) {
		store = new JsonStore<>(gson, basePath.resolve("settings.json"), Settings.class, false);
	}
	
	@Override
	public void loadFromFile() {
		settings = store.load(Settings::new);
		if (settings.normalize()) writeToFile();
	}

	@Override
	public void writeToFile() {
		store.save(settings);
	}

	public Settings getSettings() {
		return settings;
	}
	
}
