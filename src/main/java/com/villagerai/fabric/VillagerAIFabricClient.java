package com.villagerai.fabric;

import com.villagerai.Constants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VillagerAIFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Constants.LOG.info("{} client initialized. Solo worlds and LAN worlds use this local install. Mod Menu can edit local-world config.", Constants.MOD_NAME);
	}
}
