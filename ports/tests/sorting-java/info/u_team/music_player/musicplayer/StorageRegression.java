package info.u_team.music_player.musicplayer;

import java.nio.file.Files;
import java.nio.file.Path;
import com.google.gson.Gson;

public final class StorageRegression {
	public static void run() throws Exception {
		final Path dir = Files.createTempDirectory("musicplayer-storage");
		try {
			for (boolean gzip : new boolean[] { false, true }) {
				Path path = dir.resolve(gzip ? "list.gz" : "settings.json");
				JsonStore<int[]> store = new JsonStore<>(new Gson(), path, int[].class, gzip);
				store.load(() -> new int[] { 0 });
				store.save(new int[] { 1 });
				store.save(new int[] { 2 });
				if (store.load(() -> null)[0] != 2) throw new AssertionError("save");
				Files.writeString(path, "[");
				if (store.load(() -> null)[0] != 1) throw new AssertionError("backup recovery");
				if (store.load(() -> null)[0] != 1) throw new AssertionError("restored primary");
				Files.delete(path.resolveSibling(path.getFileName() + ".bak"));
				Files.writeString(path, "[");
				if (store.load(() -> new int[] { 3 })[0] != 3) throw new AssertionError("defaults");
				if (!Files.readString(path).equals("[")) throw new AssertionError("corrupt original lost");
			}
		} finally {
			try (var files = Files.list(dir)) {
				for (Path file : files.toList()) Files.delete(file);
			}
			Files.delete(dir);
		}
		System.out.println("PASS: JSON and GZIP recovery and defaults");
	}
}
