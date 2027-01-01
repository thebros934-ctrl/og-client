package com.og.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.og.client.Config;
import com.og.client.OgClient;
import com.og.client.Theme;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
	private final Screen parent;
	private boolean waiting;

	public SettingsScreen(Screen parent) {
		super(Component.literal("OG CLIENT Settings"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		String key = waiting ? "press a key..." : OgClient.openKey.getTranslatedKeyMessage().getString();
		button(0, "Open panel key: " + key, () -> waiting = true);
		button(1, "Theme: " + Theme.NAMES[Math.floorMod(Config.data.theme, Theme.NAMES.length)], () -> Config.data.theme++);
		button(2, "Profile: " + Config.PROFILES[Config.profile], () -> {
			Config.save();
			Config.profile = (Config.profile + 1) % Config.PROFILES.length;
			Config.load();
		});
		button(3, "Edit HUD positions", () -> minecraft.gui.setScreen(new HudEditor(this)));
		button(4, "Save waypoint here", () -> {
			if (minecraft.player == null || minecraft.level == null) return;
			var pos = minecraft.player.blockPosition();
			Config.data.waypoints.add(new Config.Waypoint("WP" + (Config.data.waypoints.size() + 1),
					minecraft.level.dimension().toString(), pos.getX(), pos.getY(), pos.getZ()));
		});
		button(5, "Clear waypoints (" + Config.data.waypoints.size() + ")", () -> Config.data.waypoints.clear());
		button(6, "Done", this::onClose);
	}

	private void button(int row, String label, Runnable action) {
		addRenderableWidget(Button.builder(Component.literal(label), b -> {
			action.run();
			if (minecraft.gui.screen() == this) rebuildWidgets();
		}).bounds(width / 2 - 100, 40 + row * 24, 200, 20).build());
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (!waiting) return super.keyPressed(event);
		// Esc cancels, so the panel can never be left without a key
		if (!event.isEscape()) {
			OgClient.openKey.setKey(InputConstants.getKey(event));
			KeyMapping.resetMapping();
			minecraft.options.save();
		}
		waiting = false;
		rebuildWidgets();
		return true;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		g.fill(0, 0, width, height, Theme.BG);
		g.centeredText(font, "OG CLIENT SETTINGS", width / 2, 20, Theme.accent());
		super.extractRenderState(g, mouseX, mouseY, delta);
	}

	@Override
	public void onClose() {
		Config.save();
		minecraft.gui.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
