package com.og.client;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

final class WorldDraw {
	static void draw() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null || !OgClient.privateWorld()) return;
		GizmoStyle accent = GizmoStyle.stroke(Theme.accent());
		for (Entity e : mc.level.entitiesForRendering()) {
			if (e == mc.player) continue;
			if (Modules.HITBOXES.active() && e instanceof LivingEntity) {
				Gizmos.cuboid(e.getBoundingBox(), GizmoStyle.stroke(0xFFFFFFFF));
			}
			if (Modules.ESP.active() && e instanceof Player) {
				Gizmos.cuboid(e.getBoundingBox(), accent).setAlwaysOnTop();
			}
			if (Modules.ITEM_ESP.active() && e instanceof ItemEntity) {
				Gizmos.cuboid(e.getBoundingBox(), accent).setAlwaysOnTop();
			}
			if (Modules.TRACERS.active() && e instanceof Player) {
				Vec3 from = mc.player.getEyePosition().add(mc.player.getViewVector(1.0f));
				Gizmos.line(from, e.position(), Theme.accent()).setAlwaysOnTop();
			}
		}
	}
}
