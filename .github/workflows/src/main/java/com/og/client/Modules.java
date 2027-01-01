package com.og.client;

import com.og.client.Module.Category;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public final class Modules {
	public static final List<Module> ALL = new ArrayList<>();

	public static final Module FPS = add(Category.VISUAL, "fps", "FPS Counter", "Shows frames per second", false);
	public static final Module COORDS = add(Category.WORLD, "coords", "Coordinates", "Block position and yaw", false);
	public static final Module KEYS = add(Category.VISUAL, "keystrokes", "Keystrokes", "WASD, jump and mouse buttons", false);
	public static final Module CPS = add(Category.COMBAT, "cps", "CPS Counter", "Clicks per second (counted per tick)", false);
	public static final Module ARMOUR = add(Category.VISUAL, "armour", "Armour HUD", "Shows worn armour", false);
	public static final Module INVENTORY = add(Category.WORLD, "inventory", "Inventory Display", "Main inventory on screen", false);
	public static final Module MOTION = add(Category.MOVEMENT, "motion", "Motion Display", "Horizontal speed in blocks/s", false);
	public static final Module TARGET = add(Category.COMBAT, "target", "Target HUD", "Name and health of what you aim at", false);
	public static final Module BLOCK = add(Category.WORLD, "block", "Block Information", "Name of the block you look at", false);
	public static final Module WAYPOINTS = add(Category.WORLD, "waypoints", "Waypoints", "Distance to saved waypoints", false);
	public static final Module SPRINT = add(Category.MOVEMENT, "sprint", "Sprint", "Holds sprint while walking forward", false);
	public static final Module ZOOM = add(Category.MOVEMENT, "zoom", "Zoom", "FOV 30 while enabled; give it a key", false);
	public static final Module FULLBRIGHT = add(Category.VISUAL, "fullbright", "Fullbright", "Client-side night vision", true);
	public static final Module CLICKER = add(Category.COMBAT, "clicker", "Auto Clicker", "Clicks 8/s while attack is held", true);
	public static final Module HITBOXES = add(Category.COMBAT, "hitboxes", "Hitbox Display", "Outlines living entities", true);
	public static final Module ESP = add(Category.VISUAL, "esp", "Player ESP", "Player boxes through walls", true);
	public static final Module ITEM_ESP = add(Category.VISUAL, "itemesp", "Item ESP", "Dropped item boxes through walls", true);
	public static final Module TRACERS = add(Category.VISUAL, "tracers", "Tracers", "Lines to other players", true);

	public static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
	public static double speed;
	private static boolean wasAttacking, sprinting, gaveNightVision;
	private static Integer oldFov;
	private static int clickerTicks;

	private static Module add(Category c, String id, String name, String description, boolean testOnly) {
		Module m = new Module(c, id, name, description, testOnly);
		ALL.add(m);
		return m;
	}

	static void defaultPosition(Module m) {
		int i = ALL.indexOf(m);
		m.x = i == 4 || i == 5 ? 120 : 6;
		m.y = i == 4 ? 6 : i == 5 ? 30 : i == 2 ? 40 : 6 + Math.min(i, 9) * 12 + (i > 2 ? 60 : 0);
	}

	static void registerKeys(KeyMapping.Category category) {
		for (Module m : ALL) {
			m.key = KeyMappingHelper.registerKeyMapping(new KeyMapping("OG: " + m.name,
					com.mojang.blaze3d.platform.InputConstants.UNKNOWN.getValue(), category));
		}
	}

	static void tick(Minecraft mc) {
		for (Module m : ALL) {
			while (m.key.consumeClick()) toggle(m);
		}
		LocalPlayer p = mc.player;
		if (p == null) return;

		long now = System.currentTimeMillis();
		boolean attacking = mc.options.keyAttack.isDown();
		if (attacking && !wasAttacking) CLICKS.add(now);
		wasAttacking = attacking;

		if (CLICKER.active() && attacking && mc.gui.screen() == null && ++clickerTicks >= 5) {
			// 2 clicks every 5 ticks = 8 per second
			KeyMapping.click(KeyMappingHelper.getBoundKeyOf(mc.options.keyAttack));
			KeyMapping.click(KeyMappingHelper.getBoundKeyOf(mc.options.keyAttack));
			CLICKS.add(now);
			CLICKS.add(now);
			clickerTicks = 0;
		}
		while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) CLICKS.poll();

		double dx = p.getX() - p.xOld, dz = p.getZ() - p.zOld;
		speed = Math.sqrt(dx * dx + dz * dz) * 20;

		if (SPRINT.active() && mc.options.keyUp.isDown()) {
			mc.options.keySprint.setDown(true);
			sprinting = true;
		} else if (sprinting) {
			mc.options.keySprint.setDown(false);
			sprinting = false;
		}

		if (ZOOM.active() && oldFov == null) {
			oldFov = mc.options.fov().get();
			mc.options.fov().set(30);
		} else if (!ZOOM.active() && oldFov != null) {
			restoreFov(mc);
		}

		if (FULLBRIGHT.active()) {
			if (gaveNightVision || !p.hasEffect(MobEffects.NIGHT_VISION)) {
				p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
				gaveNightVision = true;
			}
		} else if (gaveNightVision) {
			p.removeEffect(MobEffects.NIGHT_VISION);
			gaveNightVision = false;
		}
	}

	static void restoreFov(Minecraft mc) {
		if (oldFov != null) {
			mc.options.fov().set(oldFov);
			oldFov = null;
		}
	}

	public static void toggle(Module m) {
		m.enabled = !m.enabled;
		String note = m.enabled && m.testOnly && !OgClient.privateWorld() ? " (waits for a private world)" : "";
		Hud.notify(m.name + (m.enabled ? " enabled" : " disabled") + note);
		Config.save();
	}
}
