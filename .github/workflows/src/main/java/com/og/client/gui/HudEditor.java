package com.og.client.gui;

import com.og.client.Config;
import com.og.client.Module;
import com.og.client.Modules;
import com.og.client.Theme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

public class HudEditor extends Screen {
	private final Screen parent;
	private Module dragging;

	public HudEditor(Screen parent) {
		super(Component.literal("HUD Editor"));
		this.parent = parent;
	}

	private static List<Module> items() {
		return List.of(Modules.FPS, Modules.COORDS, Modules.CPS, Modules.MOTION, Modules.KEYS, Modules.ARMOUR,
				Modules.INVENTORY, Modules.TARGET, Modules.BLOCK, Modules.WAYPOINTS).stream().filter(m -> m.enabled).toList();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		g.centeredText(font, "Drag the boxes, then press Esc", width / 2, height / 2, Theme.TEXT);
		for (Module m : items()) {
			g.fill(m.x, m.y, m.x + 70, m.y + 12, 0xC0241C36);
			g.text(font, m.name, m.x + 2, m.y + 2, Theme.accent());
		}
		super.extractRenderState(g, mouseX, mouseY, delta);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		for (Module m : items()) {
			if (event.x() >= m.x && event.x() < m.x + 70 && event.y() >= m.y && event.y() < m.y + 12) {
				dragging = m;
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (dragging == null) return false;
		dragging.x = Math.clamp((int) event.x(), 0, width - 20);
		dragging.y = Math.clamp((int) event.y(), 0, height - 12);
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = null;
		return super.mouseReleased(event);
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
