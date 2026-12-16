// Modified for Minecraft 26.2 by misaki-schulz; see NOTICE.
package info.u_team.music_player.gui.playlist.search;

import static info.u_team.music_player.init.MusicPlayerLocalization.getTranslation;

import info.u_team.music_player.gui.BetterScrollableListEntry;
import info.u_team.music_player.gui.util.GuiTrackUtils;
import info.u_team.music_player.init.MusicPlayerResources;
import info.u_team.music_player.lavaplayer.api.audio.IAudioTrack;
import info.u_team.music_player.gui.widget.ImageButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

abstract class GuiMusicSearchListEntry extends BetterScrollableListEntry<GuiMusicSearchListEntry> {
	
	protected final ImageButton addTrackButton;
	
	private final String uri;

	GuiMusicSearchListEntry(GuiMusicSearch gui, String uri, Runnable append) {
		this.uri = uri;
		addTrackButton = addChildren(new ImageButton(0, 0, 20, 20, MusicPlayerResources.TEXTURE_ADD));
		addTrackButton.setPressable(() -> {
			if (addTrackButton.active) gui.addEntries(append);
		});
	}

	final String uri() {
		return uri;
	}

	final void setAdded(boolean added) {
		addTrackButton.active = !added;
	}

	final boolean availableForBatch() {
		return addTrackButton.active && !(this instanceof GuiMusicSearchListEntryMusicTrack song && song.isPlaylistEntry());
	}
	
	@Override
	public void render(GuiGraphicsExtractor guiGraphics, int slotIndex, int entryY, int entryX, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float partialTicks) {
		final int x = entryWidth - 20;
		final int y = entryY + 8;
		addTrackButton.setX(x);
		addTrackButton.setY(y);
		if (!addTrackButton.active) {
			// Pixel checkmark stays visible even with fonts that lack the check glyph.
			guiGraphics.fill(x, y, x + 20, y + 20, 0xFF176435);
			guiGraphics.fill(x + 1, y + 1, x + 19, y + 19, 0xFF103C24);
			for (int i = 0; i < 5; i++) {
				guiGraphics.fill(x + 3 + i, y + 9 + i, x + 6 + i, y + 12 + i, 0xFF75FF9B);
			}
			for (int i = 0; i < 9; i++) {
				guiGraphics.fill(x + 7 + i, y + 13 - i, x + 10 + i, y + 16 - i, 0xFF75FF9B);
			}
			return;
		}
		addTrackButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
	}
	
	protected void addTrackInfo(GuiGraphicsExtractor guiGraphics, IAudioTrack track, int entryX, int entryY, int entryWidth, int leftMargin, int titleColor) {
		GuiTrackUtils.addTrackInfo(guiGraphics, track, entryX, entryY, entryWidth, leftMargin, titleColor);
	}
	
	@Override
	public Component getNarration() {
		return addTrackButton.active ? Component.literal("+") : Component.literal(getTranslation("gui.search.already_added"));
	}
	
}
