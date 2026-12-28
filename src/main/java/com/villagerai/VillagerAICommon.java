package com.villagerai;

import com.villagerai.config.VillagerAIConfig;
import net.fabricmc.loader.api.FabricLoader;

public final class VillagerAICommon {
	private VillagerAICommon() {
	}

	public static void init() {
		Constants.LOG.info("Initializing {}", Constants.MOD_NAME);
		VillagerAIConfig.init(FabricLoader.getInstance().getConfigDir().resolve("villagerai.json"));
	}
}
