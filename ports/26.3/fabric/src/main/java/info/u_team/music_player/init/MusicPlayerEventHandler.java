// Modified for Minecraft 26.2 by misaki-schulz; see NOTICE.
package info.u_team.music_player.init;

import java.util.List;

import com.mojang.blaze3d.platform.Window;
import org.joml.Matrix3x2fStack;

import info.u_team.music_player.gui.GuiMusicPlayer;
import info.u_team.music_player.gui.widget.UButton;
import info.u_team.music_player.gui.controls.GuiControls;
import info.u_team.music_player.lavaplayer.api.queue.ITrackManager;
import info.u_team.music_player.musicplayer.MusicPlayerManager;
import info.u_team.music_player.musicplayer.MusicPlayerUtils;
import info.u_team.music_player.musicplayer.SettingsManager;
import info.u_team.music_player.musicplayer.YoutubeLoginCoordinator;
import info.u_team.music_player.musicplayer.settings.IngameOverlayPosition;
import info.u_team.music_player.render.RenderOverlayMusicDisplay;
import info.u_team.music_player.gui.widget.ScrollingText;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;

public class MusicPlayerEventHandler {
	
	private static final SettingsManager settingsManager = MusicPlayerManager.getSettingsManager();
	
	// Used to listen to keyboard events
	
	private static boolean openWasDown;

	public static void onKeyInput() {
		final KeyMapping open = MusicPlayerKeys.OPEN;
		final boolean down = open.isDown();
		// Preserve short taps, and also handle a held key whose click was already consumed.
		boolean requested = down && !openWasDown;
		openWasDown = down;
		while (open.consumeClick()) requested = true;
		if (requested && !open.isUnbound()) {
			openMusicPlayer();
			return;
		}
		handlePlaybackKeyboard(false, null);
	}

	public static boolean onKeyboardPressed(Screen screen, KeyEvent event) {
		if (screen instanceof KeyBindsScreen || (screen.getFocused() instanceof EditBox editBox && editBox.isFocused())) {
			return false;
		}
		// The player menu must always remain reachable, including from the title,
		// pause and mod menus. The GUI hotkey setting only controls playback keys.
		if (isKeyDown(MusicPlayerKeys.OPEN, true, event)) {
			openMusicPlayer();
			return true;
		}
		if (settingsManager.getSettings().isKeyWorkInGui()) {
			return handlePlaybackKeyboard(true, event);
		}
		return false;
	}
	
	private static boolean handlePlaybackKeyboard(boolean gui, KeyEvent event) {
		final ITrackManager manager = MusicPlayerManager.getPlayer().getTrackManager();
		if (isKeyDown(MusicPlayerKeys.PAUSE, gui, event)) {
			if (manager.getCurrentTrack() != null) {
				manager.setPaused(!manager.isPaused());
			}
			return true;
		} else if (isKeyDown(MusicPlayerKeys.SKIP_FORWARD, gui, event)) {
			if (manager.getCurrentTrack() != null) {
				MusicPlayerUtils.skipForward();
			}
			return true;
		} else if (isKeyDown(MusicPlayerKeys.SKIP_BACK, gui, event)) {
			if (manager.getCurrentTrack() != null) {
				MusicPlayerUtils.skipBack();
			}
			return true;
		} else if (isKeyDown(MusicPlayerKeys.STOP, gui, event)) {
			MusicPlayerUtils.stopPlayback();
			return true;
		} else if (isKeyDown(MusicPlayerKeys.VOLUME_UP, gui, event)) {
			MusicPlayerUtils.changeVolume(5);
			return true;
		} else if (isKeyDown(MusicPlayerKeys.VOLUME_DOWN, gui, event)) {
			MusicPlayerUtils.changeVolume(-5);
			return true;
		}
		return false;
	}

	private static void openMusicPlayer() {
		final Minecraft mc = Minecraft.getInstance();
		if (!(mc.gui.screen() instanceof GuiMusicPlayer)) {
			mc.gui.setScreen(new GuiMusicPlayer());
		}
	}

	private static boolean isKeyDown(KeyMapping binding, boolean gui, KeyEvent event) {
		return !binding.isUnbound() && (gui ? binding.matches(event) : binding.consumeClick());
	}

	private static RenderOverlayMusicDisplay overlayRender;
	
	// Render overlay
	
	public static void onRenderGameOverlay(GuiGraphicsExtractor guiGraphics, DeltaTracker partialTick) {
		final Minecraft mc = Minecraft.getInstance();
		if (mc.gui.screen() == null) {
			if (settingsManager.getSettings().isShowIngameOverlay()) {
				final IngameOverlayPosition position = settingsManager.getSettings().getIngameOverlayPosition();
				
				if (overlayRender == null) {
					overlayRender = new RenderOverlayMusicDisplay();
				}
				
				final Window window = mc.getWindow();
				final int screenWidth = window.getGuiScaledWidth();
				final int screenHeight = window.getGuiScaledHeight();
				
				final int baseHeight = overlayRender.getHeight();
				final int baseWidth = overlayRender.getWidth();
				final float requestedScale = settingsManager.getSettings().getOverlayScale();
				final float fitScale = Math.min((screenWidth - 6F) / baseWidth, (screenHeight - 6F) / baseHeight);
				final float scale = Math.max(0.1F, Math.min(requestedScale, fitScale));
				final int height = Math.round(baseHeight * scale);
				final int width = Math.round(baseWidth * scale);
				
				final int x;
				if (position.isLeft()) {
					x = 3;
				} else {
					x = screenWidth - 3 - width;
				}
				
				final int y;
				if (position.isUp()) {
					y = 3;
				} else {
					y = screenHeight - 3 - height;
				}
				
				final Matrix3x2fStack poseStack = guiGraphics.pose();
				
				poseStack.pushMatrix();
				poseStack.translate(x, y);
				poseStack.scale(scale, scale);
				overlayRender.extractRenderState(guiGraphics, 0, 0, partialTick.getGameTimeDeltaPartialTick(false));
				poseStack.popMatrix();
			}
		}
	}
	
	// Used to add buttons and gui controls to main ingame gui
	
	private static final class PlayerMenuButton extends UButton {
		PlayerMenuButton(int width) {
			super(4, 4, Math.min(130, width / 2 - 8), 20,
					Component.literal("Music Player [").append(MusicPlayerKeys.OPEN.getTranslatedKeyMessage()).append("]"),
					button -> openMusicPlayer());
		}
	}

	private static ScrollingText titleRender, authorRender;
	
	private static void onPreInitScreen(Minecraft client, Screen screen, int scaledWidth, int scaledHeight) {
		if (screen instanceof TitleScreen || screen instanceof KeyBindsScreen) {
			MusicPlayerKeys.ensureRegistered(client.options);
		}
		if (screen instanceof PauseScreen) {
			if (settingsManager.getSettings().isShowIngameMenueOverlay()) {
				screen.children().stream() //
						.filter(element -> element instanceof GuiControls) //
						.map(element -> ((GuiControls) element)).findAny() //
						.ifPresent(controls -> {
							titleRender = controls.getTitleRender();
							authorRender = controls.getAuthorRender();
						});
			}
		}
	}
	
	private static void onPostInitScreen(Minecraft client, Screen screen, int scaledWidth, int scaledHeight) {
		if (screen instanceof PauseScreen) {
			@SuppressWarnings("unchecked")
			final List<GuiEventListener> list = (List<GuiEventListener>) screen.children();
			if (!settingsManager.getSettings().isShowIngameMenueOverlay()) {
				list.add(new PlayerMenuButton(screen.width));
				return;
			}
			final GuiControls controls = new GuiControls(screen, 3, screen.width);
			if (titleRender != null) {
				controls.copyTitleRendererState(titleRender);
				titleRender = null;
			}
			if (authorRender != null) {
				controls.copyAuthorRendererState(authorRender);
				authorRender = null;
			}
			list.add(controls);
		}
	}
	
	private static void onDrawScreenPost(Screen screen, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
		if (!settingsManager.getSettings().isShowIngameMenueOverlay()) {
			for (final var child : screen.children()) {
				if (child instanceof PlayerMenuButton button) button.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
			}
			return;
		}
		screen.children().stream() //
				.filter(element -> element instanceof GuiControls) //
				.map(element -> ((GuiControls) element)).findAny() //
				.ifPresent(controls -> controls.extractRenderState(guiGraphics, mouseX, mouseY, partialTick));
	}
	
	private static void onMouseReleasePre(Screen screen, MouseButtonEvent event) {
		if (settingsManager.getSettings().isShowIngameMenueOverlay()) {
			screen.children().stream() //
					.filter(element -> element instanceof GuiControls) //
					.map(element -> ((GuiControls) element)).findAny() //
					.ifPresent(controls -> controls.mouseReleased(event));
		}
	}
	
	private static void onClientTick(Screen screen) {
		if (settingsManager.getSettings().isShowIngameMenueOverlay()) {
			screen.children().stream() //
					.filter(element -> element instanceof GuiControls) //
					.map(element -> ((GuiControls) element)).findAny() //
					.ifPresent(GuiControls::tick);
		}
	}
	
	public static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			YoutubeLoginCoordinator.showStartupPrompt(client);
			MusicPlayerUtils.tickMenuMusic(client);
			if (client.gui.screen() == null) {
				onKeyInput();
			}
		});
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("musicplayer", "player_overlay"), MusicPlayerEventHandler::onRenderGameOverlay);

		ScreenEvents.BEFORE_INIT.register(MusicPlayerEventHandler::onPreInitScreen);
		ScreenEvents.AFTER_INIT.register(MusicPlayerEventHandler::onPostInitScreen);

		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			ScreenKeyboardEvents.afterKeyPress(screen).register((currentScreen, event) -> onKeyboardPressed(currentScreen, event));
			if (screen instanceof PauseScreen) {
				ScreenEvents.afterExtract(screen).register(MusicPlayerEventHandler::onDrawScreenPost);
				ScreenMouseEvents.beforeMouseRelease(screen).register(MusicPlayerEventHandler::onMouseReleasePre);
				ScreenEvents.afterTick(screen).register(MusicPlayerEventHandler::onClientTick);
			}
		});
	}
	
}
