package com.og.client;

import net.minecraft.client.KeyMapping;

/** One feature. testOnly modules run only in an unpublished single-player world. */
public class Module {
	public enum Category { COMBAT, MOVEMENT, VISUAL, WORLD }

	public final String id, name, description;
	public final Category category;
	public final boolean testOnly;
	public boolean enabled;
	/** HUD position; only meaningful for HUD modules. */
	public int x, y;
	public KeyMapping key;

	Module(Category category, String id, String name, String description, boolean testOnly) {
		this.category = category;
		this.id = id;
		this.name = name;
		this.description = description;
		this.testOnly = testOnly;
	}

	public boolean active() {
		return enabled && (!testOnly || OgClient.privateWorld());
	}
}
