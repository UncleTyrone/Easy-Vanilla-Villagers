package com.villagerai.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.villagerai.Constants;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class VillagerAIConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Path configPath = Path.of("config", "villagerai.json");
	private static VillagerAIConfig instance = new VillagerAIConfig();

	public boolean disableRoaming = true;
	public boolean disableWorkRoaming = true;
	public boolean disableBellRoaming = true;
	public boolean disableRestRoaming = true;
	public boolean disableBabyRoaming = true;
	public boolean assignNearestVillager = true;

	public static VillagerAIConfig get() {
		return instance;
	}

	public static void init(Path path) {
		configPath = path;
		load();
	}

	public static void load() {
		try {
			if (Files.exists(configPath)) {
				try (Reader reader = Files.newBufferedReader(configPath)) {
					JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
					VillagerAIConfig loaded = new VillagerAIConfig();
					loaded.disableRoaming = readBoolean(json, "disableRoaming", true);
					loaded.disableWorkRoaming = readBoolean(json, "disableWorkRoaming", true);
					loaded.disableBellRoaming = readBoolean(json, "disableBellRoaming", true);
					loaded.disableRestRoaming = readBoolean(json, "disableRestRoaming", true);
					loaded.disableBabyRoaming = readBoolean(json, "disableBabyRoaming", true);
					loaded.assignNearestVillager = readBoolean(json, "assignNearestVillager", true);
					instance = loaded;
					Constants.LOG.info("Loaded {} config from {}", Constants.MOD_NAME, configPath);
					save();
					return;
				}
			}

			save();
		} catch (Exception e) {
			Constants.LOG.error("Failed to load {} config from {}, using defaults", Constants.MOD_NAME, configPath, e);
			instance = new VillagerAIConfig();
		}
	}

	public static void save() {
		try {
			if (configPath.getParent() != null) {
				Files.createDirectories(configPath.getParent());
			}

			try (Writer writer = Files.newBufferedWriter(configPath)) {
				GSON.toJson(instance, writer);
			}

			Constants.LOG.info("Saved {} config to {}", Constants.MOD_NAME, configPath);
		} catch (Exception e) {
			Constants.LOG.error("Failed to save {} config to {}", Constants.MOD_NAME, configPath, e);
		}
	}

	private static boolean readBoolean(JsonObject json, String key, boolean fallback) {
		if (json.has(key) && json.get(key).isJsonPrimitive()) {
			return json.get(key).getAsBoolean();
		}
		return fallback;
	}
}
