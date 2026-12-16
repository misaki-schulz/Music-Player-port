package info.u_team.music_player.gui;

import static info.u_team.music_player.init.MusicPlayerLocalization.getTranslation;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.network.chat.Component;

public final class ConfirmAction {
	private ConfirmAction() {}

	public static void show(String key, String name, Runnable action) {
		final Minecraft client = Minecraft.getInstance();
		final var previous = client.gui.screen();
		client.gui.setScreen(new ConfirmScreen(confirmed -> {
			if (confirmed) action.run();
			client.gui.setScreen(previous);
		}, Component.literal(getTranslation(key)), Component.nullToEmpty(name),
				Component.literal(getTranslation("gui.confirm.accept")),
				Component.literal(getTranslation("gui.confirm.cancel"))));
	}
}
