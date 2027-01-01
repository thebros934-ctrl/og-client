package com.og.client;

public final class Theme {
	public static final String[] NAMES = {"Purple", "Violet", "Crimson", "Cyan", "Emerald"};
	private static final int[] ACCENTS = {0xFF8B2CF5, 0xFFB56CFF, 0xFFE5385A, 0xFF22C7E8, 0xFF2ED58A};
	public static final int BG = 0xF00D0A14, PANEL = 0xF0171222, HOVER = 0xFF241C36, TEXT = 0xFFF2EEFA, MUTED = 0xFF8D83A3;

	public static int accent() {
		return ACCENTS[Math.floorMod(Config.data.theme, ACCENTS.length)];
	}
}
