package com.villagerai.client;

import com.villagerai.command.VillagerStatsCommand;
import com.villagerai.config.VillagerAIConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class VillagerAIConfigScreen extends Screen {
	private static final int BUTTON_WIDTH = 310;
	private static final int BUTTON_HEIGHT = 20;
	private static final int ROW = 24;

	private final Screen parent;
	private boolean disableRoaming;
	private boolean disableWorkRoaming;
	private boolean disableBellRoaming;
	private boolean disableRestRoaming;
	private boolean disableBabyRoaming;
	private boolean assignNearestVillager;
	private CycleButton<Boolean> workRoamingButton;
	private CycleButton<Boolean> bellRoamingButton;
	private CycleButton<Boolean> restRoamingButton;
	private CycleButton<Boolean> babyRoamingButton;

	public VillagerAIConfigScreen(Screen parent) {
		super(Component.translatable("villagerai.config.title"));
		this.parent = parent;
		VillagerAIConfig config = VillagerAIConfig.get();
		this.disableRoaming = config.disableRoaming;
		this.disableWorkRoaming = config.disableWorkRoaming;
		this.disableBellRoaming = config.disableBellRoaming;
		this.disableRestRoaming = config.disableRestRoaming;
		this.disableBabyRoaming = config.disableBabyRoaming;
		this.assignNearestVillager = config.assignNearestVillager;
	}

	@Override
	protected void init() {
		int left = this.width / 2 - BUTTON_WIDTH / 2;
		int y = 36;

		this.addRenderableWidget(
			new MultiLineTextWidget(left, y, Component.translatable(scopeKey()), this.font)
				.setMaxWidth(BUTTON_WIDTH)
				.setCentered(true)
		);
		y += 36;

		this.addRenderableWidget(
			CycleButton.onOffBuilder(this.disableRoaming)
				.create(left, y, BUTTON_WIDTH, BUTTON_HEIGHT, Component.translatable("villagerai.config.disableRoaming"), (button, value) -> {
					this.disableRoaming = value;
					this.updateRoamingButtons();
				})
		);
		y += ROW;

		this.workRoamingButton = this.addRenderableWidget(
			CycleButton.onOffBuilder(this.disableWorkRoaming)
				.create(left, y, BUTTON_WIDTH, BUTTON_HEIGHT, Component.translatable("villagerai.config.disableWorkRoaming"), (button, value) -> this.disableWorkRoaming = value)
		);
		y += ROW;

		this.bellRoamingButton = this.addRenderableWidget(
			CycleButton.onOffBuilder(this.disableBellRoaming)
				.create(left, y, BUTTON_WIDTH, BUTTON_HEIGHT, Component.translatable("villagerai.config.disableBellRoaming"), (button, value) -> this.disableBellRoaming = value)
		);
		y += ROW;

		this.restRoamingButton = this.addRenderableWidget(
			CycleButton.onOffBuilder(this.disableRestRoaming)
				.create(left, y, BUTTON_WIDTH, BUTTON_HEIGHT, Component.translatable("villagerai.config.disableRestRoaming"), (button, value) -> this.disableRestRoaming = value)
		);
		y += ROW;

		this.babyRoamingButton = this.addRenderableWidget(
			CycleButton.onOffBuilder(this.disableBabyRoaming)
				.create(left, y, BUTTON_WIDTH, BUTTON_HEIGHT, Component.translatable("villagerai.config.disableBabyRoaming"), (button, value) -> this.disableBabyRoaming = value)
		);
		y += ROW;

		this.addRenderableWidget(
			CycleButton.onOffBuilder(this.assignNearestVillager)
				.create(left, y, BUTTON_WIDTH, BUTTON_HEIGHT, Component.translatable("villagerai.config.assignNearestVillager"), (button, value) -> this.assignNearestVillager = value)
		);

		this.addRenderableWidget(
			Button.builder(CommonComponents.GUI_DONE, button -> this.saveAndClose())
				.bounds(this.width / 2 - 100, this.height - 28, 200, 20)
				.build()
		);

		this.updateRoamingButtons();
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}

	private void saveAndClose() {
		VillagerAIConfig config = VillagerAIConfig.get();
		config.disableRoaming = this.disableRoaming;
		config.disableWorkRoaming = this.disableWorkRoaming;
		config.disableBellRoaming = this.disableBellRoaming;
		config.disableRestRoaming = this.disableRestRoaming;
		config.disableBabyRoaming = this.disableBabyRoaming;
		config.assignNearestVillager = this.assignNearestVillager;
		VillagerAIConfig.save();
		this.applyToLocalWorld();
		this.onClose();
	}

	private void applyToLocalWorld() {
		if (this.minecraft == null || !this.minecraft.hasSingleplayerServer()) {
			return;
		}

		IntegratedServer server = this.minecraft.getSingleplayerServer();
		if (server != null) {
			server.execute(() -> VillagerStatsCommand.refreshAllLoadedVillagers(server));
		}
	}

	private void updateRoamingButtons() {
		boolean enabled = this.disableRoaming;
		if (this.workRoamingButton != null) {
			this.workRoamingButton.active = enabled;
		}
		if (this.bellRoamingButton != null) {
			this.bellRoamingButton.active = enabled;
		}
		if (this.restRoamingButton != null) {
			this.restRoamingButton.active = enabled;
		}
		if (this.babyRoamingButton != null) {
			this.babyRoamingButton.active = enabled;
		}
	}

	private String scopeKey() {
		if (this.minecraft != null && this.minecraft.getCurrentServer() != null && !this.minecraft.isLocalServer()) {
			return "villagerai.config.scope.remote";
		}
		return "villagerai.config.scope.local";
	}
}
