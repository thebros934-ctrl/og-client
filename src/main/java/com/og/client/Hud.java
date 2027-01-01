package com.og.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class Hud {
	private static String note;
	private static long noteUntil;

	public static void notify(String text) {
		note = text;
		noteUntil = System.currentTimeMillis() + 2000;
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.4f, 1.0f));
	}

	static void render(GuiGraphicsExtractor g) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;
		if (p == null || mc.level == null) return;

		if (Modules.FPS.active()) box(g, Modules.FPS, mc.getFps() + " FPS");
		if (Modules.COORDS.active()) {
			box(g, Modules.COORDS, "XYZ " + p.blockPosition().toShortString() + "  yaw " + Math.floorMod((int) p.getYRot(), 360));
		}
		if (Modules.CPS.active()) box(g, Modules.CPS, Modules.CLICKS.size() + " CPS");
		if (Modules.MOTION.active()) box(g, Modules.MOTION, String.format("%.1f b/s", Modules.speed));
		if (Modules.KEYS.active()) {
			Module m = Modules.KEYS;
			key(g, "W", m.x + 22, m.y, 20, mc.options.keyUp.isDown());
			key(g, "A", m.x, m.y + 18, 20, mc.options.keyLeft.isDown());
			key(g, "S", m.x + 22, m.y + 18, 20, mc.options.keyDown.isDown());
			key(g, "D", m.x + 44, m.y + 18, 20, mc.options.keyRight.isDown());
			key(g, "LMB", m.x, m.y + 36, 31, mc.options.keyAttack.isDown());
			key(g, "RMB", m.x + 33, m.y + 36, 31, mc.options.keyUse.isDown());
			key(g, "SPACE", m.x, m.y + 54, 64, mc.options.keyJump.isDown());
		}
		if (Modules.ARMOUR.active()) {
			EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
			for (int i = 0; i < 4; i++) {
				g.item(p.getItemBySlot(slots[i]), Modules.ARMOUR.x + i * 18, Modules.ARMOUR.y);
			}
		}
		if (Modules.INVENTORY.active()) {
			Module m = Modules.INVENTORY;
			g.fill(m.x - 2, m.y - 2, m.x + 164, m.y + 56, 0xA0000000);
			for (int i = 9; i < 36; i++) {
				ItemStack stack = p.getInventory().getItem(i);
				g.item(stack, m.x + (i % 9) * 18, m.y + (i / 9 - 1) * 18);
			}
		}
		if (Modules.TARGET.active() && mc.crosshairPickEntity instanceof LivingEntity e) {
			box(g, Modules.TARGET, e.getName().getString() + "  " + String.format("%.1f/%.0f HP", e.getHealth(), e.getMaxHealth()));
		}
		if (Modules.BLOCK.active() && mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
			box(g, Modules.BLOCK, mc.level.getBlockState(hit.getBlockPos()).getBlock().getName().getString());
		}
		if (Modules.WAYPOINTS.active()) {
			int row = 0;
			String dimension = mc.level.dimension().toString();
			for (Config.Waypoint w : Config.data.waypoints) {
				if (!w.dimension().equals(dimension)) continue;
				int dist = (int) Math.sqrt(p.distanceToSqr(w.x(), w.y(), w.z()));
				text(g, w.name() + " " + w.x() + " " + w.y() + " " + w.z() + " (" + dist + "m)",
						Modules.WAYPOINTS.x, Modules.WAYPOINTS.y + row++ * 13);
			}
		}
		if (note != null && System.currentTimeMillis() < noteUntil) {
			text(g, note, g.guiWidth() - mc.font.width(note) - 8, g.guiHeight() - 40);
		}
	}

	private static void box(GuiGraphicsExtractor g, Module m, String s) {
		text(g, s, m.x, m.y);
	}

	private static void text(GuiGraphicsExtractor g, String s, int x, int y) {
		var font = Minecraft.getInstance().font;
		g.fill(x - 3, y - 2, x + font.width(s) + 3, y + 10, 0xA0000000);
		g.fill(x - 3, y - 2, x - 1, y + 10, Theme.accent());
		g.text(font, s, x + 1, y, Theme.TEXT);
	}

	private static void key(GuiGraphicsExtractor g, String s, int x, int y, int w, boolean down) {
		var font = Minecraft.getInstance().font;
		g.fill(x, y, x + w, y + 16, down ? Theme.accent() : 0xA0000000);
		g.text(font, s, x + (w - font.width(s)) / 2, y + 4, Theme.TEXT);
	}
}
