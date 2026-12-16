package info.u_team.music_player.musicplayer;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

final class JsonStore<T> {
	private static final System.Logger LOGGER = System.getLogger(JsonStore.class.getName());
	private final Gson gson;
	private final Path path;
	private final Path backup;
	private final Class<T> type;
	private final boolean compressed;
	private boolean validPrimary;

	JsonStore(Gson gson, Path path, Class<T> type, boolean compressed) {
		this.gson = gson;
		this.path = path;
		this.backup = path.resolveSibling(path.getFileName() + ".bak");
		this.type = type;
		this.compressed = compressed;
	}

	private T read(Path file, Predicate<T> valid) throws IOException {
		try (InputStream input = Files.newInputStream(file);
				Reader reader = new BufferedReader(new InputStreamReader(
						compressed ? new GZIPInputStream(input) : input, StandardCharsets.UTF_8))) {
			T value = gson.fromJson(reader, type);
			if (value == null || !valid.test(value)) throw new JsonParseException("Missing or invalid data");
			return value;
		}
	}

	T load(Supplier<T> defaults) {
		return load(defaults, value -> true);
	}

	synchronized T load(Supplier<T> defaults, Predicate<T> valid) {
		validPrimary = false;
		if (Files.exists(path)) {
			try {
				T value = read(path, valid);
				validPrimary = true;
				return value;
			} catch (IOException | JsonParseException ex) {
				LOGGER.log(System.Logger.Level.WARNING, "Cannot read " + path + ", trying backup", ex);
			}
		}
		if (Files.exists(backup)) {
			try {
				T restored = read(backup, valid);
				save(restored);
				return restored;
			} catch (IOException | JsonParseException ex) {
				LOGGER.log(System.Logger.Level.WARNING, "Cannot read " + backup, ex);
			}
		}
		T value = defaults.get();
		if (Files.notExists(path)) save(value);
		return value;
	}

	private static void replace(Path source, Path target) throws IOException {
		try {
			Files.move(source, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
		} catch (AtomicMoveNotSupportedException ex) {
			Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	synchronized boolean save(T value) {
		try {
			Path temp = Files.createTempFile(path.getParent(), "musicplayer-", ".tmp");
			try {
				try (OutputStream output = Files.newOutputStream(temp);
						Writer writer = new BufferedWriter(new OutputStreamWriter(
								compressed ? new GZIPOutputStream(output) : output, StandardCharsets.UTF_8))) {
					gson.toJson(value, writer);
				}
				if (Files.exists(path)) {
					// Never rotate a damaged primary over the last readable backup.
					Path copy = Files.createTempFile(path.getParent(), path.getFileName() + "-", validPrimary ? ".tmp" : ".corrupt");
					try {
						Files.copy(path, copy, StandardCopyOption.REPLACE_EXISTING);
						if (validPrimary) replace(copy, backup);
					} finally {
						if (validPrimary) Files.deleteIfExists(copy);
					}
				}
				replace(temp, path);
				validPrimary = true;
				return true;
			} finally {
				Files.deleteIfExists(temp);
			}
		} catch (IOException | JsonParseException | SecurityException ex) {
			LOGGER.log(System.Logger.Level.ERROR, "Cannot save " + path, ex);
			return false;
		}
	}
}
