package com.villagerai.inspect;

import com.villagerai.config.VillagerAIConfig;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class VillagerInspect {
	private VillagerInspect() {
	}

	public static Villager findTargetVillager(ServerPlayer player, boolean fallbackNearby) {
		if (ProjectileUtil.getHitResultOnViewVector(player, entity -> entity instanceof Villager, 12.0) instanceof EntityHitResult hit
			&& hit.getEntity() instanceof Villager villager) {
			return villager;
		}

		if (!fallbackNearby) {
			return null;
		}

		List<Villager> nearby = player.level().getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(16.0));
		if (nearby.isEmpty()) {
			return null;
		}

		nearby.sort(Comparator.comparingDouble(player::distanceToSqr));
		return nearby.get(0);
	}

	public static Snapshot fromVillager(Villager villager, Level level) {
		Snapshot snapshot = new Snapshot();
		snapshot.hasVillager = true;
		fillClock(snapshot, level);

		VillagerData data = villager.getVillagerData();
		Holder<VillagerProfession> profession = data.profession();
		snapshot.professionName = prettyProfession(profession);
		snapshot.level = data.level();
		snapshot.xp = villager.getVillagerXp();
		snapshot.isBaby = villager.isBaby();
		snapshot.noRoam = VillagerAIConfig.get().disableRoaming;
		snapshot.assignNearest = VillagerAIConfig.get().assignNearestVillager;
		snapshot.scheduledPhase = scheduledPhase(snapshot.dayTime, snapshot.isBaby);

		Brain<Villager> brain = villager.getBrain();
		Optional<Activity> activity = brain.getActiveNonCoreActivity();
		snapshot.currentActivity = activity.map(Activity::getName).orElse("none").toUpperCase(Locale.ROOT);
		snapshot.workstationPos = formatPos(brain.getMemory(MemoryModuleType.JOB_SITE));
		snapshot.bedPos = formatPos(brain.getMemory(MemoryModuleType.HOME));
		snapshot.bellPos = formatPos(brain.getMemory(MemoryModuleType.MEETING_POINT));

		Optional<WalkTarget> walkTarget = brain.getMemory(MemoryModuleType.WALK_TARGET);
		if (walkTarget.isPresent()) {
			Vec3 target = walkTarget.get().getTarget().currentPosition();
			double dist = villager.position().distanceTo(target);
			snapshot.walkTargetInfo = String.format(
				Locale.ROOT,
				"[%.1f, %.1f, %.1f] (%.1fm away, speed %.2f)",
				target.x,
				target.y,
				target.z,
				dist,
				walkTarget.get().getSpeedModifier()
			);
		} else {
			snapshot.walkTargetInfo = snapshot.noRoam ? "None (Stationary - No Roam)" : "None";
		}

		return snapshot;
	}

	public static Snapshot fromSchedule(Level level) {
		Snapshot snapshot = new Snapshot();
		snapshot.hasVillager = false;
		fillClock(snapshot, level);
		snapshot.noRoam = VillagerAIConfig.get().disableRoaming;
		snapshot.assignNearest = VillagerAIConfig.get().assignNearestVillager;
		snapshot.scheduledPhase = scheduledPhase(snapshot.dayTime, false);
		return snapshot;
	}

	public static List<String> chatStatusLines(Snapshot snapshot) {
		List<String> lines = new ArrayList<>();
		lines.add("\u00a76\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550 \u00a7e\u00a7lVillager Status \u00a76\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550");
		lines.add(String.format(
			Locale.ROOT,
			"\u00a77\u2022 Profession: \u00a7f%s \u00a77(Level %d, %d XP) \u00a78[%s\u00a78]",
			snapshot.professionName,
			snapshot.level,
			snapshot.xp,
			snapshot.isBaby ? "\u00a7dBaby" : "\u00a7aAdult"
		));
		lines.add(String.format(
			Locale.ROOT,
			"\u00a77\u2022 AI Mode: %s",
			snapshot.noRoam ? "\u00a7aNo-Roam Active (Custom AI)" : "\u00a7eVanilla Roaming Active"
		));
		lines.add(String.format(Locale.ROOT, "\u00a77\u2022 Time: \u00a7e%s \u00a77(Tick %d/24000, Day %d)", snapshot.clockTime, snapshot.dayTime, snapshot.dayCount));
		lines.add(String.format(Locale.ROOT, "\u00a77\u2022 Scheduled Phase: \u00a7a%s", snapshot.scheduledPhase));
		lines.add(String.format(Locale.ROOT, "\u00a77\u2022 Brain Activity: \u00a7b%s", snapshot.currentActivity));
		lines.add(String.format(Locale.ROOT, "\u00a77\u2022 Workstation: %s", colorPos(snapshot.workstationPos)));
		lines.add(String.format(Locale.ROOT, "\u00a77\u2022 Bed: %s", colorPos(snapshot.bedPos)));
		lines.add(String.format(Locale.ROOT, "\u00a77\u2022 Meeting Bell: %s", colorPos(snapshot.bellPos)));
		if (snapshot.walkTargetInfo.startsWith("None")) {
			lines.add(snapshot.noRoam && snapshot.walkTargetInfo.contains("Stationary")
				? "\u00a77\u2022 Walk Target: \u00a7aNone (Stationary - No Roam)"
				: "\u00a77\u2022 Walk Target: \u00a77None");
		} else {
			lines.add("\u00a77\u2022 Walk Target: \u00a7f" + snapshot.walkTargetInfo);
		}
		lines.add("\u00a76\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550");
		return lines;
	}

	public static List<String> chatCalendarLines(Snapshot snapshot) {
		List<String> lines = new ArrayList<>();
		lines.add("\u00a76\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550 \u00a7e\u00a7lVillager Daily Schedule \u00a76\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550");
		lines.add(String.format(
			Locale.ROOT,
			"\u00a77Current Time: \u00a7e%s \u00a77(Tick %d/24000, Day %d) \u00a78[Active: \u00a7a%s\u00a78]",
			snapshot.clockTime,
			snapshot.dayTime,
			snapshot.dayCount,
			snapshot.scheduledPhase
		));
		lines.add(String.format(
			Locale.ROOT,
			"\u00a77\u2022 AI Mode: %s \u00a77(/villagerstats toggle-roam to change)",
			snapshot.noRoam ? "\u00a7aNo-Roam Active (Config ON)" : "\u00a7eVanilla Roaming Active (Config OFF)"
		));
		lines.add(String.format(
			Locale.ROOT,
			"\u00a77\u2022 Nearest Job Assignment: %s",
			snapshot.assignNearest ? "\u00a7aEnabled (Nearest villager claims on place & gen)" : "\u00a7eDisabled (Vanilla)"
		));
		lines.add("\u00a77\u2022 \u00a7e06:00 - 08:00 \u00a77(10 - 2000t):   \u00a7fIDLE \u00a78(Wake up & morning leisure)");
		lines.add("\u00a77\u2022 \u00a7a08:00 - 15:00 \u00a77(2000 - 9000t):  \u00a7fWORK \u00a78(Working at workstation)");
		lines.add("\u00a77\u2022 \u00a7d15:00 - 17:00 \u00a77(9000 - 11000t): \u00a7fMEET \u00a78(Gathering at village bell)");
		lines.add("\u00a77\u2022 \u00a7e17:00 - 18:00 \u00a77(11000 - 12000t): \u00a7fIDLE \u00a78(Evening leisure)");
		lines.add("\u00a77\u2022 \u00a7918:00 - 06:00 \u00a77(12000 - 24000t): \u00a7fREST \u00a78(Sleeping in bed)");
		lines.add("\u00a76\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550");
		return lines;
	}

	public static String dialogBody(Snapshot snapshot) {
		if (snapshot.hasVillager) {
			return String.join(
				"\n",
				String.format(Locale.ROOT, "%s (Level %d • %d XP) [%s]", snapshot.professionName, snapshot.level, snapshot.xp, snapshot.isBaby ? "Baby" : "Adult"),
				"",
				"AI Mode: " + (snapshot.noRoam ? "No-Roam Active (Custom AI)" : "Vanilla Roaming Active"),
				String.format(Locale.ROOT, "Current Time: %s (Tick %d, Day %d)", snapshot.clockTime, snapshot.dayTime, snapshot.dayCount),
				"Scheduled Phase: " + snapshot.scheduledPhase,
				"Brain Activity: " + snapshot.currentActivity,
				"Workstation: " + snapshot.workstationPos,
				"Bed (Home): " + snapshot.bedPos,
				"Meeting Bell: " + snapshot.bellPos,
				"Walk Target: " + snapshot.walkTargetInfo
			);
		}

		boolean idleMorning = snapshot.dayTime < 2000L;
		boolean work = snapshot.dayTime >= 2000L && snapshot.dayTime < 9000L;
		boolean meet = snapshot.dayTime >= 9000L && snapshot.dayTime < 11000L;
		boolean idleEvening = snapshot.dayTime >= 11000L && snapshot.dayTime < 12000L;
		boolean rest = snapshot.dayTime >= 12000L;
		return String.join(
			"\n",
			String.format(Locale.ROOT, "Time: %s (Tick %d, Day %d) [Active: %s]", snapshot.clockTime, snapshot.dayTime, snapshot.dayCount, snapshot.scheduledPhase),
			"",
			scheduleLine(idleMorning, "06:00 - 08:00 (10 - 2000t):   IDLE (Wake up & leisure)"),
			scheduleLine(work, "08:00 - 15:00 (2000 - 9000t):  WORK (Working at workstation)"),
			scheduleLine(meet, "15:00 - 17:00 (9000 - 11000t): MEET (Gathering at bell)"),
			scheduleLine(idleEvening, "17:00 - 18:00 (11000 - 12000t): IDLE (Evening leisure)"),
			scheduleLine(rest, "18:00 - 06:00 (12000 - 24000t): REST (Sleeping in bed)"),
			"",
			"Roaming: " + (snapshot.noRoam ? "Disabled" : "Enabled") + " | Nearest Job: " + (snapshot.assignNearest ? "Enabled" : "Disabled"),
			"Aim at a villager to inspect their individual stats."
		);
	}

	public static ServerLevel serverLevel(ServerPlayer player) {
		return player.level() instanceof ServerLevel serverLevel ? serverLevel : player.level().getServer().overworld();
	}

	private static void fillClock(Snapshot snapshot, Level level) {
		long clockTicks = level.getOverworldClockTime();
		snapshot.dayTime = clockTicks % 24000L;
		snapshot.dayCount = clockTicks / 24000L;
		snapshot.clockTime = formatClockTime(snapshot.dayTime);
	}

	private static String scheduleLine(boolean active, String text) {
		return (active ? "> " : "• ") + text + (active ? " [NOW]" : "");
	}

	private static String formatClockTime(long dayTime) {
		long totalMinutes = (dayTime + 6000L) % 24000L * 60L / 1000L;
		return String.format(Locale.ROOT, "%02d:%02d", totalMinutes / 60L, totalMinutes % 60L);
	}

	private static String scheduledPhase(long dayTime, boolean isBaby) {
		if (isBaby) {
			if (dayTime < 3000L) {
				return "IDLE (06:00 - 09:00)";
			}
			if (dayTime < 6000L) {
				return "PLAY (09:00 - 12:00)";
			}
			if (dayTime < 10000L) {
				return "IDLE (12:00 - 16:00)";
			}
			return dayTime < 12000L ? "PLAY (16:00 - 18:00)" : "REST (18:00 - 06:00)";
		}
		if (dayTime < 2000L) {
			return "IDLE (06:00 - 08:00)";
		}
		if (dayTime < 9000L) {
			return "WORK (08:00 - 15:00)";
		}
		if (dayTime < 11000L) {
			return "MEET (15:00 - 17:00)";
		}
		return dayTime < 12000L ? "IDLE (17:00 - 18:00)" : "REST (18:00 - 06:00)";
	}

	private static String formatPos(Optional<GlobalPos> globalPos) {
		if (globalPos == null || globalPos.isEmpty()) {
			return "None";
		}
		BlockPos pos = globalPos.get().pos();
		return String.format(Locale.ROOT, "[%d, %d, %d]", pos.getX(), pos.getY(), pos.getZ());
	}

	private static String colorPos(String pos) {
		return "None".equals(pos) ? "\u00a7cNone" : "\u00a7f" + pos;
	}

	private static String prettyProfession(Holder<VillagerProfession> profession) {
		String registered = profession.getRegisteredName();
		if (registered == null || registered.isEmpty()) {
			return "None";
		}
		int colon = registered.indexOf(':');
		String path = colon >= 0 ? registered.substring(colon + 1) : registered;
		String[] parts = path.split("_");
		StringBuilder builder = new StringBuilder();
		for (String part : parts) {
			if (part.isEmpty()) {
				continue;
			}
			if (!builder.isEmpty()) {
				builder.append(' ');
			}
			builder.append(Character.toUpperCase(part.charAt(0)));
			if (part.length() > 1) {
				builder.append(part.substring(1));
			}
		}
		return builder.isEmpty() ? "None" : builder.toString();
	}

	public static final class Snapshot {
		public boolean hasVillager;
		public String professionName = "None";
		public int level;
		public int xp;
		public boolean isBaby;
		public boolean noRoam;
		public boolean assignNearest;
		public String clockTime = "00:00";
		public long dayTime;
		public long dayCount;
		public String scheduledPhase = "";
		public String currentActivity = "NONE";
		public String workstationPos = "None";
		public String bedPos = "None";
		public String bellPos = "None";
		public String walkTargetInfo = "None";
	}
}
