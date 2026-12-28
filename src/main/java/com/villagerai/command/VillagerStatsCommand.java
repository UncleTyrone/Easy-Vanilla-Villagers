package com.villagerai.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.villagerai.Constants;
import com.villagerai.config.VillagerAIConfig;
import com.villagerai.inspect.VillagerInspect;
import com.villagerai.inspect.VillagerStatsDialog;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;

public final class VillagerStatsCommand {
	private VillagerStatsCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		registerNodes(dispatcher, "villagerstats");
		registerNodes(dispatcher, "villagerStats");
		registerNodes(dispatcher, "evv");
	}

	private static void registerNodes(CommandDispatcher<CommandSourceStack> dispatcher, String literal) {
		LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(literal)
			.executes(VillagerStatsCommand::executeSmart)
			.then(Commands.literal("status").executes(VillagerStatsCommand::executeStatus))
			.then(Commands.literal("calendar").executes(VillagerStatsCommand::executeCalendar))
			.then(Commands.literal("gui").executes(VillagerStatsCommand::executeGui))
			.then(
				Commands.literal("toggle-roam")
					.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
					.executes(VillagerStatsCommand::executeToggleRoam)
			);
		dispatcher.register(root);
	}

	private static int executeSmart(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		if (source.getEntity() instanceof ServerPlayer player) {
			Villager target = VillagerInspect.findTargetVillager(player, true);
			if (target != null) {
				return showVillagerStatus(source, target);
			}
		}
		return showCalendar(source);
	}

	private static int executeStatus(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		if (source.getEntity() instanceof ServerPlayer player) {
			Villager target = VillagerInspect.findTargetVillager(player, true);
			if (target != null) {
				return showVillagerStatus(source, target);
			}

			source.sendFailure(Component.literal("\u00a7cNo villager found in crosshairs or within 16 blocks."));
			return showCalendar(source);
		}

		source.sendFailure(Component.literal("\u00a7cOnly in-game players can target a villager."));
		return showCalendar(source);
	}

	private static int executeCalendar(CommandContext<CommandSourceStack> context) {
		return showCalendar(context.getSource());
	}

	private static int executeGui(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		if (source.getEntity() instanceof ServerPlayer player) {
			VillagerStatsDialog.openFor(player);
			return 1;
		}

		source.sendFailure(Component.literal("\u00a7cOnly in-game players can open the villager stats overlay."));
		return 0;
	}

	private static int executeToggleRoam(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		VillagerAIConfig config = VillagerAIConfig.get();
		config.disableRoaming = !config.disableRoaming;
		VillagerAIConfig.save();
		int count = refreshAllLoadedVillagers(source.getServer());
		if (config.disableRoaming) {
			source.sendSuccess(
				() -> Component.literal(
					String.format(
						"\u00a7a[%s] \u00a7fCustom AI: Villager roaming is now \u00a7cDISABLED \u00a7f(villagers stay put). Refreshed %d villager(s).",
						Constants.MOD_NAME,
						count
					)
				),
				true
			);
		} else {
			source.sendSuccess(
				() -> Component.literal(
					String.format(
						"\u00a7e[%s] \u00a7fVanilla AI: Villager roaming is now \u00a7aENABLED \u00a7f(vanilla wandering active). Refreshed %d villager(s).",
						Constants.MOD_NAME,
						count
					)
				),
				true
			);
		}
		return 1;
	}

	public static int refreshAllLoadedVillagers(MinecraftServer server) {
		int count = 0;
		for (ServerLevel level : server.getAllLevels()) {
			for (Villager villager : level.getEntities(EntityTypes.VILLAGER, LivingEntity::isAlive)) {
				villager.getNavigation().stop();
				villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
				villager.getBrain().eraseMemory(MemoryModuleType.INTERACTION_TARGET);
				villager.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
				villager.refreshBrain(level);
				count++;
			}
		}
		return count;
	}

	private static int showVillagerStatus(CommandSourceStack source, Villager villager) {
		ServerLevel level = villager.level() instanceof ServerLevel serverLevel ? serverLevel : source.getLevel();
		VillagerInspect.Snapshot snapshot = VillagerInspect.fromVillager(villager, level);
		for (String line : VillagerInspect.chatStatusLines(snapshot)) {
			source.sendSuccess(() -> Component.literal(line), false);
		}
		return 1;
	}

	private static int showCalendar(CommandSourceStack source) {
		VillagerInspect.Snapshot snapshot = VillagerInspect.fromSchedule(source.getLevel());
		for (String line : VillagerInspect.chatCalendarLines(snapshot)) {
			source.sendSuccess(() -> Component.literal(line), false);
		}
		return 1;
	}
}
