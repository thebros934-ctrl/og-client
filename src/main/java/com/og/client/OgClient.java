package com.og.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.og.client.gui.ClickGui;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OgClient implements ClientModInitializer {
	public static final String MOD_ID = "og-client";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	/** Opens the panel. Defaults to R; rebindable in the panel's Settings screen. */
	public static KeyMapping openKey;

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	/** True only in your own single-player world that is not opened to LAN. */
	public static boolean privateWorld() {
		Minecraft mc = Minecraft.getInstance();
		return mc.getSingleplayerServer() != null && !mc.getSingleplayerServer().isPublished();
	}

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(id("main"));
		openKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.og-client.gui", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, category));
		Modules.registerKeys(category);
		Config.load();

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (openKey.consumeClick()) {
				if (mc.gui.screen() == null) mc.gui.setScreen(new ClickGui());
			}
			Modules.tick(mc);
		});
		HudElementRegistry.addLast(id("hud"), Hud::render);
		LevelRenderEvents.BEFORE_GIZMOS.register(context -> WorldDraw.draw());
		ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
			Modules.restoreFov(mc);
			mc.options.save();
			Config.save();
		});
	}
}
