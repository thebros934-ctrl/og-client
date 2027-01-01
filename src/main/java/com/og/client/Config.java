package com.og.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Config {
	public record Waypoint(String name, String dimension, int x, int y, int z) { }

	public static final class ModuleState {
		boolean enabled;
		int x, y;
	}

	public static final class Data {
		public int theme;
		public Map<String, ModuleState> modules = new HashMap<>();
		public Map<String, int[]> panels = new HashMap<>();
		public List<Waypoint> waypoints = new ArrayList<>();
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("og-client");
	public static final String[] PROFILES = {"default", "pvp-test", "building"};
	public static int profile;
	public static Data data = new Data();

	private static Path file() {
		return DIR.resolve(PROFILES[profile] + ".json");
	}

	public static void load() {
		data = new Data();
		try {
			if (Files.exists(file())) {
				Data read = GSON.fromJson(Files.readString(file()), Data.class);
				if (read != null) data = read;
			}
		} catch (Exception e) {
			OgClient.LOGGER.error("Could not read {}, using defaults", file(), e);
		}
		for (Module m : Modules.ALL) {
			ModuleState s = data.modules.get(m.id);
			m.enabled = s != null && s.enabled;
			if (s != null) {
				m.x = s.x;
				m.y = s.y;
			} else {
				Modules.defaultPosition(m);
			}
		}
	}

	public static void save() {
		for (Module m : Modules.ALL) {
			ModuleState s = new ModuleState();
			s.enabled = m.enabled;
			s.x = m.x;
			s.y = m.y;
			data.modules.put(m.id, s);
		}
		try {
			Files.createDirectories(DIR);
			Files.writeString(file(), GSON.toJson(data));
		} catch (Exception e) {
			OgClient.LOGGER.error("Could not save {}", file(), e);
		}
	}
}
