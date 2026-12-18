package com.aurora.cosmetics;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import net.fabricmc.loader.api.FabricLoader;

/** Saved to config/auroracosmetics.json. Nothing is enabled by default. */
public final class CosmeticConfig {
	public static final class Entry {
		public boolean enabled = false;
		public int primary;
		public int secondary;
		public float size = 1.0f;
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Map<String, Entry> MAP = new LinkedHashMap<>();

	private CosmeticConfig() {
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("auroracosmetics.json");
	}

	public static Entry get(Cosmetic c) {
		return MAP.computeIfAbsent(c.name(), k -> {
			Entry e = new Entry();
			e.primary = c.defPrimary;
			e.secondary = c.defSecondary;
			return e;
		});
	}

	public static int enabledCount() {
		int n = 0;
		for (Cosmetic c : Cosmetic.values()) {
			if (get(c).enabled) n++;
		}
		return n;
	}

	public static void load() {
		Path f = file();
		if (!Files.exists(f)) return;
		try (Reader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
			Type t = new TypeToken<LinkedHashMap<String, Entry>>() { }.getType();
			Map<String, Entry> loaded = GSON.fromJson(r, t);
			if (loaded != null) {
				for (Map.Entry<String, Entry> en : loaded.entrySet()) {
					if (en.getValue() != null) {
						Entry v = en.getValue();
						if (v.size < 0.3f || v.size > 2.0f) v.size = 1.0f;
						MAP.put(en.getKey(), v);
					}
				}
			}
		} catch (Exception e) {
			System.err.println("[AuroraCosmetics] Could not read config, using defaults: " + e);
		}
	}

	public static void save() {
		try (Writer w = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
			GSON.toJson(MAP, w);
		} catch (Exception e) {
			System.err.println("[AuroraCosmetics] Could not save config: " + e);
		}
	}
}
