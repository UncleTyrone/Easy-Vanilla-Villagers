package com.villagerai.ai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class VillagerAssignmentHelper {
	public static final double SCAN_RADIUS = 48.0;

	private VillagerAssignmentHelper() {
	}

	public static boolean canTakeJob(Villager villager, Holder<PoiType> poiType) {
		if (!villager.isAlive() || villager.isBaby()) {
			return false;
		}
		if (villager.getVillagerData().profession().is(VillagerProfession.NITWIT)) {
			return false;
		}
		if (villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).isPresent()) {
			return false;
		}
		if (villager.getVillagerXp() > 0 || villager.getVillagerData().level() > 1) {
			return villager.getVillagerData().profession().value().heldJobSite().test(poiType);
		}
		return villager.getVillagerData().profession().is(VillagerProfession.NONE)
			|| villager.getVillagerData().profession().value().heldJobSite().test(poiType);
	}

	public static Villager findNearestEligibleVillager(ServerLevel level, BlockPos pos, Holder<PoiType> poiType, double maxRadius) {
		Vec3 center = Vec3.atCenterOf(pos);
		double maxDistSq = maxRadius * maxRadius;
		List<Villager> villagers = new ArrayList<>(
			level.getEntities(EntityTypes.VILLAGER, v -> v.isAlive() && !v.isBaby() && v.distanceToSqr(center) <= maxDistSq && canTakeJob(v, poiType))
		);
		if (villagers.isEmpty()) {
			return null;
		}

		villagers.sort(Comparator.comparingDouble(v -> v.distanceToSqr(center)));
		return villagers.get(0);
	}

	public static void onWorkstationPlaced(ServerLevel level, BlockPos pos, BlockState state) {
		Optional<Holder<PoiType>> optionalPoi = PoiTypes.forState(state);
		if (optionalPoi.isEmpty()) {
			return;
		}

		Holder<PoiType> poiHolder = optionalPoi.get();
		if (VillagerProfession.ALL_ACQUIRABLE_JOBS.test(poiHolder)) {
			Villager nearest = findNearestEligibleVillager(level, pos, poiHolder, SCAN_RADIUS);
			if (nearest != null) {
				assignWorkstation(level, nearest, pos, poiHolder);
			}
		}
	}

	public static void assignWorkstation(ServerLevel level, Villager villager, BlockPos pos, Holder<PoiType> poiHolder) {
		PoiManager poiManager = level.getPoiManager();

		for (Villager other : level.getEntities(EntityTypes.VILLAGER, v -> v != villager && v.isAlive())) {
			Optional<GlobalPos> potential = other.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
			if (potential.isPresent() && potential.get().pos().equals(pos)) {
				other.getBrain().eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
				other.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
				poiManager.release(pos);
			}

			Optional<GlobalPos> job = other.getBrain().getMemory(MemoryModuleType.JOB_SITE);
			if (job.isPresent() && job.get().pos().equals(pos) && other.getVillagerXp() == 0 && other.getVillagerData().level() <= 1) {
				other.getBrain().eraseMemory(MemoryModuleType.JOB_SITE);
				other.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
				other.setVillagerData(other.getVillagerData().withProfession(BuiltInRegistries.VILLAGER_PROFESSION.getOrThrow(VillagerProfession.NONE)));
				other.refreshBrain(level);
				poiManager.release(pos);
			}
		}

		poiManager.take(holder -> holder.equals(poiHolder), (holder, poiPos) -> poiPos.equals(pos), pos, 1);
		Optional<Holder.Reference<VillagerProfession>> matchingProf = BuiltInRegistries.VILLAGER_PROFESSION
			.listElements()
			.filter(holder -> holder.value().heldJobSite().test(poiHolder))
			.findFirst();

		if (pos.closerToCenterThan(villager.position(), 2.5)) {
			villager.getBrain().eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
			villager.getBrain().setMemory(MemoryModuleType.JOB_SITE, GlobalPos.of(level.dimension(), pos));
			matchingProf.ifPresent(profession -> {
				villager.setVillagerData(villager.getVillagerData().withProfession(profession));
				villager.refreshBrain(level);
				if (profession.value().workSound() != null) {
					level.playSound(
						null,
						villager.getX(),
						villager.getY(),
						villager.getZ(),
						profession.value().workSound(),
						SoundSource.NEUTRAL,
						1.0F,
						1.0F
					);
				}
			});
			level.broadcastEntityEvent(villager, (byte) 14);
		} else {
			villager.getBrain().setMemory(MemoryModuleType.POTENTIAL_JOB_SITE, GlobalPos.of(level.dimension(), pos));
			BehaviorUtils.setWalkAndLookTargetMemories(villager, pos, 0.5F, 1);
		}
	}
}
