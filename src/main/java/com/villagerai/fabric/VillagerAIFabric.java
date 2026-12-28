package com.villagerai.fabric;

import com.villagerai.Constants;
import com.villagerai.VillagerAICommon;
import com.villagerai.command.VillagerStatsCommand;
import com.villagerai.inspect.VillagerInspect;
import com.villagerai.inspect.VillagerStatsDialog;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.behavior.VillagerGoalPackages;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

public class VillagerAIFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		VillagerAICommon.init();
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> VillagerStatsCommand.register(dispatcher));
		UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (level.isClientSide() || hand != InteractionHand.MAIN_HAND || player.isSpectator()) {
				return InteractionResult.PASS;
			}
			if (!(entity instanceof Villager) || !player.isShiftKeyDown() || !(player instanceof ServerPlayer serverPlayer)) {
				return InteractionResult.PASS;
			}

			VillagerStatsDialog.open(serverPlayer, VillagerInspect.fromVillager((Villager) entity, level));
			return InteractionResult.SUCCESS_SERVER;
		});
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			var none = BuiltInRegistries.VILLAGER_PROFESSION.getOrThrow(VillagerProfession.NONE);
			VillagerGoalPackages.getCorePackage(none, 0.5F);
			VillagerGoalPackages.getIdlePackage(0.5F);
			VillagerGoalPackages.getWorkPackage(none, 0.5F);
			VillagerGoalPackages.getMeetPackage(0.5F);
			VillagerGoalPackages.getRestPackage(0.5F);
			VillagerGoalPackages.getPlayPackage(0.5F);
			Constants.LOG.info("{} villager brain packages loaded.", Constants.MOD_NAME);
		});
		Constants.LOG.info("{} Fabric initialized successfully! Gameplay stays on the server; vanilla clients can join.", Constants.MOD_NAME);
	}
}
