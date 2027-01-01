package com.og.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.og.client.Config;
import com.og.client.Module;
import com.og.client.Modules;
import com.og.client.OgClient;
import com.og.client.Theme;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class ClickGui extends Screen {
	private static final int W = 112, ROW = 16;
	private final long opened = System.currentTimeMillis();
	private String search = "";
	private Module.Category dragging;
	private Module binding;
	private int grabX, grabY;

	public ClickGui() {
		super(Component.literal("OG CLIENT"));
	}

	@Override
	protected void init() {
		addRenderableWidget(Button.builder(Component.literal("Settings"),
				b -> minecraft.gui.setScreen(new SettingsScreen(this))).bounds(width - 86, 6, 80, 20).build());
	}

	private int[] panel(Module.Category c) {
		return Config.data.panels.computeIfAbsent(c.name(), k -> new int[]{10 + c.ordinal() * (W + 8), 36});
	}

	private boolean matches(Module m, Module.Category c) {
		return m.category == c && m.name.toLowerCase().contains(search.toLowerCase());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		// mouse position in scaled gui pixels, read from the game window
		double mouseX = minecraft.mouseHandler.xpos() * width / minecraft.getWindow().getScreenWidth();
		double mouseY = minecraft.mouseHandler.ypos() * height / minecraft.getWindow().getScreenHeight();
		// ease-out slide when the panel opens
		float t = Math.min(1f, (System.currentTimeMillis() - opened) / 220f);
		int slide = (int) ((1 - t) * (1 - t) * 40);
		g.fill(0, 0, width, height, 0x90050309);
		g.text(font, "OG CLIENT", 10, 8, Theme.accent());
		g.text(font, search.isEmpty() ? "Type to search" : "Search: " + search + "_", 10, 20, Theme.MUTED);

		String tip = binding != null ? "Press a key for " + binding.name + " (Esc = none)" : "Left click: toggle   Right click: set key";
		for (Module.Category c : Module.Category.values()) {
			int[] p = panel(c);
			int y = p[1] + slide;
			g.fill(p[0], y, p[0] + W, y + ROW, Theme.accent());
			g.text(font, c.name(), p[0] + 6, y + 4, Theme.TEXT);
			for (Module m : Modules.ALL) {
				if (!matches(m, c)) continue;
				y += ROW;
				boolean hover = inside(mouseX, mouseY, p[0], y);
				g.fill(p[0], y, p[0] + W, y + ROW, hover ? Theme.HOVER : Theme.PANEL);
				if (m.enabled) g.fill(p[0], y, p[0] + 2, y + ROW, Theme.accent());
				g.text(font, m.name, p[0] + 6, y + 4, m.enabled ? Theme.TEXT : Theme.MUTED);
				if (hover && binding == null) {
					tip = m.description + (m.testOnly ? " [private world only]" : "")
							+ (m.key.isUnbound() ? "" : "  [" + m.key.getTranslatedKeyMessage().getString() + "]");
				}
			}
		}
		g.text(font, tip, 10, height - 14, Theme.TEXT);
		super.extractRenderState(g);
	}

	private static boolean inside(double mx, double my, int x, int y) {
		return mx >= x && mx < x + W && my >= y && my < y + ROW;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) return true;
		for (Module.Category c : Module.Category.values()) {
			int[] p = panel(c);
			int y = p[1];
			if (inside(event.x(), event.y(), p[0], y)) {
				dragging = c;
				grabX = (int) event.x() - p[0];
				grabY = (int) event.y() - p[1];
				return true;
			}
			for (Module m : Modules.ALL) {
				if (!matches(m, c)) continue;
				y += ROW;
				if (inside(event.x(), event.y(), p[0], y)) {
					if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) Modules.toggle(m);
					else binding = m;
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (dragging == null) return super.mouseDragged(event, dx, dy);
		int[] p = panel(dragging);
		p[0] = Math.clamp((int) event.x() - grabX, 0, Math.max(0, width - W));
		p[1] = Math.clamp((int) event.y() - grabY, 0, Math.max(0, height - ROW));
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = null;
		return super.mouseReleased(event);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (binding != null) {
			binding.key.setKey(event.isEscape() ? InputConstants.UNKNOWN : InputConstants.getKey(event));
			KeyMapping.resetMapping();
			minecraft.options.save();
			binding = null;
			return true;
		}
		if (OgClient.openKey.matches(event) && search.isEmpty()) {
			onClose();
			return true;
		}
		if (event.key() == InputConstants.KEY_BACKSPACE && !search.isEmpty()) {
			search = search.substring(0, search.length() - 1);
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (binding != null) return true;
		String typed = event.codepointAsString();
		// the open key closes the panel, so it cannot be the first search letter
		if (search.isEmpty() && typed.equalsIgnoreCase(OgClient.openKey.getTranslatedKeyMessage().getString())) return true;
		search += typed;
		return true;
	}

	@Override
	public void removed() {
		Config.save();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
