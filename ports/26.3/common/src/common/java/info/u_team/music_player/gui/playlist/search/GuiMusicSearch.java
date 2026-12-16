// Modified for Minecraft 26.2 by misaki-schulz; see NOTICE.
package info.u_team.music_player.gui.playlist.search;

import static info.u_team.music_player.init.MusicPlayerLocalization.GUI_SEARCH_ADD_ALL;
import static info.u_team.music_player.init.MusicPlayerLocalization.GUI_SEARCH_HEADER;
import static info.u_team.music_player.init.MusicPlayerLocalization.GUI_SEARCH_LOAD_FILE;
import static info.u_team.music_player.init.MusicPlayerLocalization.GUI_SEARCH_LOAD_FOLDER;
import static info.u_team.music_player.init.MusicPlayerLocalization.GUI_SEARCH_SEARCH_FILE;
import static info.u_team.music_player.init.MusicPlayerLocalization.GUI_SEARCH_SEARCH_SEARCH;
import static info.u_team.music_player.init.MusicPlayerLocalization.GUI_SEARCH_SEARCH_URI;
import static info.u_team.music_player.init.MusicPlayerLocalization.getTranslation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Comparator;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.lwjgl.sdl.SDLDialog;
import org.lwjgl.sdl.SDL_DialogFileCallback;
import org.lwjgl.system.MemoryUtil;

import com.mojang.blaze3d.platform.InputConstants;

import info.u_team.music_player.gui.BetterScreen;
import info.u_team.music_player.util.NaturalOrder;
import info.u_team.music_player.util.OrderedTrackLoader;
import info.u_team.music_player.lavaplayer.api.search.ISearchResult;
import info.u_team.music_player.gui.playlist.GuiMusicPlaylist;
import info.u_team.music_player.init.MusicPlayerResources;
import info.u_team.music_player.lavaplayer.api.audio.IAudioTrack;
import info.u_team.music_player.lavaplayer.api.audio.IAudioTrackList;
import info.u_team.music_player.musicplayer.MusicPlayerManager;
import info.u_team.music_player.musicplayer.playlist.Playlist;
import info.u_team.music_player.gui.widget.ImageButton;
import info.u_team.music_player.gui.widget.ScrollingText;
import info.u_team.music_player.gui.widget.UButton;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class GuiMusicSearch extends BetterScreen {
	private static final Set<SDL_DialogFileCallback> ACTIVE_DIALOGS = ConcurrentHashMap.newKeySet();
	
	private final Playlist playlist;
	
	private EditBox urlField;
	private EditBox searchField;
	
	private final GuiMusicSearchList searchList;
	private final OrderedTrackLoader trackLoader;
	private UButton addAllButton;
	
	private SearchProvider searchProvider;
	
	private String information;
	private ScrollingText statusText;
	private int failedLoads;
	private int informationTicks;
	private int maxTicksInformation;
	
	public GuiMusicSearch(Playlist playlist) {
		super(Component.literal("musicsearch"));
		this.playlist = playlist;
		searchList = new GuiMusicSearchList();
		trackLoader = new OrderedTrackLoader(MusicPlayerManager.getPlayer().getTrackSearch(), task -> Minecraft.getInstance().execute(task));
		searchProvider = SearchProvider.YOUTUBE;
	}
	
	@Override
	protected void init() {
		final ImageButton backButton = addRenderableWidget(new ImageButton(1, 1, 15, 15, MusicPlayerResources.TEXTURE_BACK));
		backButton.setPressable(() -> minecraft.gui.setScreen(new GuiMusicPlaylist(playlist)));
		
		urlField = new EditBox(font, 10, 35, width / 2 - 10, 20, Component.nullToEmpty("")) {
			
			@Override
			public boolean keyPressed(KeyEvent event) {
				keyFromTextField(this, getValue(), event.key());
				return super.keyPressed(event);
			}
		};
		urlField.setMaxLength(10000);
		addWidget(urlField);
		
		final String lang = MusicPlayerManager.getSettingsManager().getSettings().getLanguage().getCode();
		
		final UButton openFileButton = addRenderableWidget(new UButton(width / 2 + 10, 34, width / 4 - 15, 22, Component.nullToEmpty(getTranslation(GUI_SEARCH_LOAD_FILE))));
		openFileButton.setPressable(() -> openDialog(false, null, response -> {
				resetInputs();
				addTrack(response);
		}));
		
		final UButton openFolderButton = addRenderableWidget(new UButton((int) (width * 0.75) + 5, 34, width / 4 - 15, 22, Component.nullToEmpty(getTranslation(GUI_SEARCH_LOAD_FOLDER))));
		openFolderButton.setPressable(() -> openDialog(true, System.getProperty("user.home"), response -> {
				resetInputs();
				try (Stream<Path> stream = Files.list(Paths.get(response))) {
					final List<String> files = stream.filter(GuiMusicSearch::isAudioFile).filter(Files::isRegularFile)
							.sorted(Comparator.<Path, String>comparing(path -> path.getFileName().toString(), NaturalOrder::compare).thenComparing(Path::toString))
							.map(Path::toString).collect(Collectors.toList());
					loadTracks(files);
				} catch (final IOException ex) {
					setInformation(ChatFormatting.RED + ex.getMessage(), 150);
				}
		}));
		
		final ImageButton searchButton = addRenderableWidget(new ImageButton(10, 76, 24, 24, searchProvider.getLogo()));
		searchButton.setPressable(() -> {
			searchProvider = SearchProvider.toggle(searchProvider);
			searchButton.setImage(searchProvider.getLogo());
		});
		
		searchField = new EditBox(font, 40, 78, width - 51, 20, Component.nullToEmpty("")) {
			
			@Override
			public boolean keyPressed(KeyEvent event) {
				keyFromTextField(this, getValue(), event.key());
				return super.keyPressed(event);
			}
			
		};
		searchField.setMaxLength(1000);
		setFocused(searchField);
		addWidget(searchField);
		
		addAllButton = addRenderableWidget(new UButton(width - 110, 105, 100, 20, Component.nullToEmpty(getTranslation(GUI_SEARCH_ADD_ALL))));
		statusText = new ScrollingText(font, () -> information, 15, 108);
		statusText.setWidth(Math.max(1, width - 130));
		statusText.setWaitTime(800);
		urlField.setResponder(text -> inputChanged(text, searchField));
		searchField.setResponder(text -> inputChanged(text, urlField));
		updateAddButton();
		addAllButton.setPressable(() -> {
			if (trackLoader.isLoading()) return;
			final String link = pendingLink();
			if (!link.isEmpty()) {
				resetInputs();
				loadTracks(List.of(link), true);
			} else {
				addResults();
			}
		});

		searchList.updateSettings(12, 130, width - 24, height - 140);
		addWidget(searchList);
	}
	
	@Override
	public void resize(int width, int height) {
		final String urlFieldText = urlField.getValue();
		final boolean urlFieldFocus = urlField.isFocused() && getFocused() == urlField;
		
		final String searchFieldText = searchField.getValue();
		final boolean searchFieldFocus = searchField.isFocused() && getFocused() == searchField;
		
		init(width, height);
		
		urlField.setValue(urlFieldText);
		urlField.setFocused(urlFieldFocus);
		if (urlFieldFocus) {
			setFocused(urlField);
		}
		
		searchField.setValue(searchFieldText);
		searchField.setFocused(searchFieldFocus);
		if (searchFieldFocus) {
			setFocused(searchField);
		}
		
	}
	
	@Override
	public void tick() {
		informationTicks++;
	}
	
	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
		searchList.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
		
		guiGraphics.centeredText(minecraft.font, getTranslation(GUI_SEARCH_HEADER), width / 2, 5, 0xFFFFFFFF);
		guiGraphics.text(minecraft.font, getTranslation(GUI_SEARCH_SEARCH_URI), 10, 20, 0xFFFFFFFF);
		guiGraphics.text(minecraft.font, getTranslation(GUI_SEARCH_SEARCH_FILE), 10 + width / 2, 20, 0xFFFFFFFF);
		guiGraphics.text(minecraft.font, getTranslation(GUI_SEARCH_SEARCH_SEARCH), 10, 63, 0xFFFFFFFF);
		
		if (information != null && informationTicks <= maxTicksInformation) {
			statusText.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
		}
		
		urlField.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
		searchField.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
	}
	
	@Override
	public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.extractBackground(guiGraphics, mouseX, mouseY, partialTicks);
	}
	
	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (urlField.mouseClicked(event, doubleClick)) {
			setFocused(urlField);
			urlField.setFocused(true);
			searchField.setFocused(false);
			return true;
		} else if (searchField.mouseClicked(event, doubleClick)) {
			setFocused(searchField);
			searchField.setFocused(true);
			urlField.setFocused(false);
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}
	
	public void setInformation(String information, int maxTicksInformation) {
		this.information = information;
		this.maxTicksInformation = maxTicksInformation;
		informationTicks = 0;
	}
	
	private void keyFromTextField(EditBox field, String text, int key) {
		if (field.isVisible() && field.isFocused() && (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER)) {
			final String input = text.strip();
			if (input.isEmpty() || trackLoader.isLoading()) return;
			final String query = field == searchField && !isLink(input) ? searchProvider.getPrefix() + input : input;
			resetInputs();
			addTrack(query);
		}
	}

	private void openDialog(boolean folder, String initialLocation, Consumer<String> selected) {
		final SDL_DialogFileCallback[] holder = new SDL_DialogFileCallback[1];
		holder[0] = SDL_DialogFileCallback.create((userdata, filelist, filter) -> {
			try {
				if (filelist != 0) {
					final long first = MemoryUtil.memGetAddress(filelist);
					if (first != 0) {
						final String path = MemoryUtil.memUTF8(first);
						minecraft.execute(() -> selected.accept(path));
					}
				}
			} finally {
				ACTIVE_DIALOGS.remove(holder[0]);
				holder[0].free();
			}
		});
		ACTIVE_DIALOGS.add(holder[0]);
		try {
			if (folder) {
				SDLDialog.SDL_ShowOpenFolderDialog(holder[0], 0, 0, initialLocation, false);
			} else {
				SDLDialog.SDL_ShowOpenFileDialog(holder[0], 0, 0, null, initialLocation, false);
			}
		} catch (RuntimeException ex) {
			ACTIVE_DIALOGS.remove(holder[0]);
			holder[0].free();
			throw ex;
		}
	}
	
	private static boolean isLink(String input) {
		return input.regionMatches(true, 0, "https://", 0, 8) || input.regionMatches(true, 0, "http://", 0, 7);
	}

	private String pendingLink() {
		final String url = urlField.getValue().strip();
		final String query = searchField.getValue().strip();
		return url.isEmpty() && isLink(query) ? query : url;
	}

	private void updateAddButton() {
		addAllButton.active = !trackLoader.isLoading() && (!pendingLink().isEmpty() || hasNewResults());
	}

	private void inputChanged(String text, EditBox other) {
		if (!text.isEmpty()) {
			clearSearch();
			if (!other.getValue().isEmpty()) other.setValue("");
		}
		updateAddButton();
	}

	private void resetInputs() {
		clearSearch();
		urlField.setValue("");
		searchField.setValue("");
		updateAddButton();
	}

	private void clearSearch() {
		trackLoader.cancel();
		searchList.clear();
		failedLoads = 0;
		information = null;
	}

	private boolean hasNewResults() {
		return searchList.children().stream().anyMatch(GuiMusicSearchListEntry::availableForBatch);
	}

	private void refreshAddedRows() {
		final Set<String> saved = new HashSet<>();
		for (var item : playlist.getLoadedTracks()) {
			if (item.hasError()) continue;
			saved.add(item.getUri().get());
			if (item.isTrack()) {
				saved.add(item.getTrack().getInfo().getURI());
			} else if (item.isTrackList()) {
				for (var track : item.getTrackList().getTracks()) saved.add(track.getInfo().getURI());
			}
		}
		for (var row : searchList.children()) row.setAdded(saved.contains(row.uri()));
		updateAddButton();
	}

	private void addResults() {
		addEntries(() -> {
			final Set<String> selected = new HashSet<>();
			for (var entry : searchList.children()) {
				if (!entry.availableForBatch() || !selected.add(entry.uri())) continue;
				if (entry instanceof GuiMusicSearchListEntryPlaylist group) {
					playlist.add(group.getTrackList());
				} else if (entry instanceof GuiMusicSearchListEntryMusicTrack song) {
					playlist.add(song.getTrack());
				}
			}
		});
	}

	void addEntries(Runnable append) {
		if (trackLoader.isLoading()) return;
		final int count = playlist.addBatch(append);
		if (count > 0) refreshAddedRows();
		if (count < 0) {
			setInformation(ChatFormatting.RED + getTranslation("gui.search.save_failed"), 200);
		} else if (count == 0) {
			setInformation(ChatFormatting.RED + getTranslation("gui.search.none_added"), 150);
		} else if (failedLoads > 0) {
			setInformation(ChatFormatting.YELLOW + getTranslation("gui.search.partial", count, failedLoads), 200);
		} else {
			setInformation(ChatFormatting.GREEN + getTranslation("gui.search.added_count", count), 150);
		}
	}

	private static boolean isAudioFile(Path path) {
		final String name = path.getFileName().toString();
		final int dot = name.lastIndexOf('.');
		if (dot < 0) return false;
		return switch (name.substring(dot + 1).toLowerCase(java.util.Locale.ROOT)) {
		case "mp3", "wav", "wave", "ogg", "oga", "opus", "flac", "aac", "m4a", "m4b",
				"mp4", "webm", "mkv", "mka", "m3u", "m3u8", "pls" -> true;
		default -> false;
		};
	}

	private void addTrack(String uri) {
		loadTracks(List.of(uri));
	}

	private void loadTracks(List<String> uris) {
		loadTracks(uris, false);
	}

	private void loadTracks(List<String> uris, boolean autoAdd) {
		addAllButton.active = false;
		setInformation(getTranslation("gui.search.loading_files", uris.size()), Integer.MAX_VALUE);
		// Publish complete results together so individual rows cannot be added mid-load.
		final List<ISearchResult> results = new java.util.ArrayList<>();
		trackLoader.load(uris, results::add, () -> {
			information = null;
			results.forEach(this::addResult);
			refreshAddedRows();
			if (!searchList.children().isEmpty() && !hasNewResults() && failedLoads == 0) {
				setInformation(ChatFormatting.GREEN + getTranslation("gui.search.already_added"), 150);
			} else if (autoAdd && hasNewResults()) {
				addResults();
			} else if (failedLoads > 0) {
				final String detail = results.stream().filter(ISearchResult::hasError)
						.map(ISearchResult::getErrorMessage).filter(msg -> msg != null && !msg.isBlank())
						.findFirst().orElse("");
				if (autoAdd) urlField.setValue(uris.get(0));
				setInformation(ChatFormatting.RED + getTranslation("gui.search.load_failed")
						+ (detail.isEmpty() ? "" : " — " + detail), 240);
			} else if (searchList.children().isEmpty()) {
				setInformation(ChatFormatting.RED + getTranslation("gui.search.none_added"), 150);
			}
			updateAddButton();
		});
	}

	private static boolean canAdd(IAudioTrack track) {
		return track != null && track.getInfo().getURI() != null && !track.getInfo().getURI().isBlank();
	}

	private void addResult(ISearchResult result) {
		if (result.hasError() || (result.isList() ? result.getTrackList().getTracks().isEmpty() : !canAdd(result.getTrack()))) {
			failedLoads++;
		} else if (result.isList()) {
			final IAudioTrackList list = result.getTrackList();
			final boolean grouped = !list.isSearch() && list.hasUri();
			if (grouped) searchList.add(new GuiMusicSearchListEntryPlaylist(this, playlist, list));
			for (IAudioTrack track : list.getTracks()) {
				if (canAdd(track)) searchList.add(new GuiMusicSearchListEntryMusicTrack(this, playlist, track, grouped));
				else if (!grouped) failedLoads++;
			}
		} else {
			searchList.add(new GuiMusicSearchListEntryMusicTrack(this, playlist, result.getTrack(), false));
		}
	}

	@Override
	public void removed() {
		trackLoader.cancel();
		super.removed();
	}

	/**
	 * This method exists instead of a normal translation due to a vulnerability in the TinyFileDialogs library allowing for
	 * command injection.
	 */
	private static String getSearchLoadFileTitle(String lang) {
		return switch (lang) {
		case "jp_jp" -> "ファイルを読み込む";
		case "ko_kr" -> "파일 불러오기";
		case "pt_br" -> "Subir arquivo";
		case "ru_ru" -> "Загрузить файл";
		case "zn_cn" -> "加载文件";
		case "zn_tw" -> "載入檔案";
		case "de_de" -> "Lade eine Datei";
		case "es_es" -> "Cargar archivo";
		case "fr_fr" -> "Charger un fichier";
		default -> "Load file";
		};
	}
	
	/**
	 * This method exists instead of a normal translation due to a vulnerability in the TinyFileDialogs library allowing for
	 * command injection.
	 */
	private static String getSearchLoadFiles(String lang) {
		return switch (lang) {
		case "jp_jp" -> "ミュージックファイル";
		case "ko_kr" -> "음악 파일";
		case "pt_br" -> "arquivos de música";
		case "ru_ru" -> "Файлы с музыкой";
		case "zn_cn" -> "音乐文件";
		case "zn_tw" -> "音樂檔案";
		case "de_de" -> "Musikdatein";
		case "es_es" -> "Archivos de música";
		case "fr_fr" -> "Fichiers musicaux";
		default -> "Music files";
		};
	}
	
	/**
	 * This method exists instead of a normal translation due to a vulnerability in the TinyFileDialogs library allowing for
	 * command injection.
	 */
	private static String getSearchLoadFolderTitle(String lang) {
		return switch (lang) {
		case "jp_jp" -> "フォルダを読み込む";
		case "ko_kr" -> "폴더 불러오기";
		case "pt_br" -> "Pasta de download";
		case "ru_ru" -> "Загрузить папку";
		case "zn_cn" -> "加载文件夹";
		case "zn_tw" -> "載入資料夾";
		case "de_de" -> "Lade einen Ordner";
		case "es_es" -> "Cargar carpeta";
		case "fr_fr" -> "Charger un dossier";
		default -> "Load folder";
		};
	}
}
