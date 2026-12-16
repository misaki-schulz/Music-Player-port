// Modified for Minecraft 26.2 by misaki-schulz; see NOTICE.
package info.u_team.music_player.init;

import static info.u_team.music_player.init.MusicPlayerLocalization.KEY_OPEN;
import static info.u_team.music_player.init.MusicPlayerLocalization.KEY_PAUSE;
import static info.u_team.music_player.init.MusicPlayerLocalization.KEY_SKIP_BACK;
import static info.u_team.music_player.init.MusicPlayerLocalization.KEY_SKIP_FORWARD;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.resources.Identifier;

public class MusicPlayerKeys {
	
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("musicplayer", "main"));

	public static final KeyMapping OPEN = new KeyMapping(KEY_OPEN, InputConstants.Type.KEYBOARD, InputConstants.KEY_F8, CATEGORY);
	public static final KeyMapping PAUSE = new KeyMapping(KEY_PAUSE, InputConstants.Type.KEYBOARD, InputConstants.KEY_NUMPAD8, CATEGORY);
	public static final KeyMapping SKIP_FORWARD = new KeyMapping(KEY_SKIP_FORWARD, InputConstants.Type.KEYBOARD, InputConstants.KEY_NUMPAD9, CATEGORY);
	public static final KeyMapping SKIP_BACK = new KeyMapping(KEY_SKIP_BACK, InputConstants.Type.KEYBOARD, InputConstants.KEY_NUMPAD7, CATEGORY);
	public static final KeyMapping STOP = new KeyMapping("key.musicplayer.stop", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY);
	public static final KeyMapping VOLUME_UP = new KeyMapping("key.musicplayer.volume.up", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY);
	public static final KeyMapping VOLUME_DOWN = new KeyMapping("key.musicplayer.volume.down", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY);
	
	private static final List<KeyMapping> ACTIONS = List.of(OPEN, PAUSE, SKIP_FORWARD, SKIP_BACK, STOP, VOLUME_UP, VOLUME_DOWN);

	public static void register() {
		for (KeyMapping action : ACTIONS) KeyMappingHelper.registerKeyMapping(action);
	}

	// Another mod may replace the options array after the loader's registration event.
	public static void ensureRegistered(Options options) {
		final KeyMapping[] original = options.keyMappings;
		final List<KeyMapping> mappings = new ArrayList<>(Arrays.asList(original));
		for (KeyMapping action : ACTIONS) {
			if (mappings.stream().noneMatch(key -> key.getName().equals(action.getName()))) {
				mappings.add(action);
			}
		}
		if (mappings.size() == original.length) return;
		// Fabric API makes this field mutable at runtime only. Match by identity so
		// this also works with intermediary field names in a production client.
		try {
			for (var field : Options.class.getFields()) {
				if (field.getType() == KeyMapping[].class && field.get(options) == original) {
					field.set(options, mappings.toArray(KeyMapping[]::new));
					break;
				}
			}
		} catch (IllegalAccessException ex) {
			org.apache.logging.log4j.LogManager.getLogger().warn("Could not restore Music Player key mappings", ex);
			return;
		}
		if (options.keyMappings == original) return;
		KeyMapping.resetMapping();
		org.apache.logging.log4j.LogManager.getLogger().warn("Restored {} missing Music Player key mappings", mappings.size() - original.length);
	}
}
