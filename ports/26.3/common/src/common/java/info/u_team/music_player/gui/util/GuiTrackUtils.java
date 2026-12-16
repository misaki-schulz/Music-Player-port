// Modified for Minecraft 26.2 by misaki-schulz; see NOTICE.
package info.u_team.music_player.gui.util;

import static info.u_team.music_player.init.MusicPlayerLocalization.GUI_TRACK_DURATION_UNDEFINED;
import static info.u_team.music_player.init.MusicPlayerLocalization.getTranslation;

import java.io.File;
import java.net.URI;
import java.util.function.Function;

import info.u_team.music_player.lavaplayer.api.audio.IAudioTrack;
import info.u_team.music_player.lavaplayer.api.audio.IAudioTrackInfo;
import info.u_team.music_player.musicplayer.MusicPlayerManager;
import info.u_team.music_player.util.TimeUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class GuiTrackUtils {
	
	private static final Minecraft MINECRAFT = Minecraft.getInstance();
	
	public static String trimToWith(String string, int width) {
		if (string == null) return "";
		if (MINECRAFT.font.width(string) <= width) return string;
		final int available = width - MINECRAFT.font.width("...");
		return available <= 0 ? "" : MINECRAFT.font.plainSubstrByWidth(string, available) + "...";
	}
	
	public static void addTrackInfo(GuiGraphicsExtractor guiGraphics, IAudioTrack track, int x, int y, int entryWidth, int leftMargin, int titleColor) {
		final int textSize = entryWidth - 150 - leftMargin;
		
		final IAudioTrackInfo info = track.getInfo();
		
		String display = info.getFixedTitle();
		// A local track without tags uses its full path as the title.
		if (display != null && display.equals(info.getURI()) && !display.contains("://")) {
			final int slash = Math.max(display.lastIndexOf('/'), display.lastIndexOf((char) 92));
			if (slash >= 0 && slash + 1 < display.length()) display = display.substring(slash + 1);
		}
		final String title = trimToWith(display, textSize);
		final String author = trimToWith(info.getFixedAuthor(), textSize);
		final String duration = getFormattedDuration(track);
		
		guiGraphics.text(MINECRAFT.font, title, x + leftMargin, y + 5, titleColor, false);
		guiGraphics.text(MINECRAFT.font, author, x + leftMargin + 4, y + 25, 0xFFD86D1C, false);
		guiGraphics.text(MINECRAFT.font, duration, x + entryWidth - 140, y + 15, 0xFFFFFF00, false);
	}
	
	public static boolean openURI(String uri) {
		try {
			PlatformOpener.openUri(new URI(uri));
		} catch (final Exception ex) {
			try {
				PlatformOpener.openFile(new File(uri));
			} catch (final RuntimeException failure) {
				return false;
			}
		}
		return true;
	}
	
	public static String getFormattedDuration(IAudioTrack track) {
		final long seconds;
		if (track == null) {
			seconds = 0;
		} else {
			final IAudioTrackInfo info = track.getInfo();
			if (info.isStream()) {
				return getTranslation(GUI_TRACK_DURATION_UNDEFINED);
			}
			seconds = track.getDuration() / 1000;
		}
		return TimeUtil.timeConversion(seconds);
	}
	
	public static String getFormattedPosition(IAudioTrack track) {
		return TimeUtil.timeConversion(track == null ? 0 : track.getPosition() / 1000);
	}
	
	public static <T> T getValueOfPlayingTrack(Function<IAudioTrack, T> function) {
		return getValueOfNullableTrack(MusicPlayerManager.getPlayer().getTrackManager().getCurrentTrack(), function);
	}
	
	public static <T> T getValueOfNullableTrack(IAudioTrack track, Function<IAudioTrack, T> function) {
		if (track != null) {
			return function.apply(track);
		}
		return null;
	}
	
}
