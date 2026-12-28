package com.villagerai.inspect;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.dialog.CommonButtonData;
import net.minecraft.server.dialog.CommonDialogData;
import net.minecraft.server.dialog.DialogAction;
import net.minecraft.server.dialog.NoticeDialog;
import net.minecraft.server.dialog.body.PlainMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;

public final class VillagerStatsDialog {
	private VillagerStatsDialog() {
	}

	public static void openFor(ServerPlayer player) {
		Villager target = VillagerInspect.findTargetVillager(player, false);
		if (target != null) {
			open(player, VillagerInspect.fromVillager(target, player.level()));
		} else {
			open(player, VillagerInspect.fromSchedule(player.level()));
		}
	}

	public static void open(ServerPlayer player, VillagerInspect.Snapshot snapshot) {
		String title = snapshot.hasVillager ? "Villager Stats" : "Village Daily Schedule & Calendar";
		CommonDialogData common = new CommonDialogData(
			Component.literal(title),
			Optional.empty(),
			true,
			false,
			DialogAction.CLOSE,
			List.of(new PlainMessage(Component.literal(VillagerInspect.dialogBody(snapshot)), 300)),
			List.of()
		);
		NoticeDialog dialog = new NoticeDialog(
			common,
			new net.minecraft.server.dialog.ActionButton(new CommonButtonData(Component.literal("Close"), CommonButtonData.DEFAULT_WIDTH), Optional.empty())
		);
		player.openDialog(Holder.direct(dialog));
	}
}
