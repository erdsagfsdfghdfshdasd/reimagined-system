package com.aurora.cosmetics;

/** Every cosmetic the mod can draw. Add a new entry here, then draw it in render/Art.java. */
public enum Cosmetic {
	CRYSTAL_WINGS("Crystal Wings", Slot.BODY, true, 0x8A2BFF, 0xE3B3FF),
	THORN_CROWN("Thorn Crown", Slot.HEAD, true, 0x9B30FF, 0xFFC63A),
	HALO("Halo", Slot.BODY, true, 0xFFE27A, 0xFFFFFF),
	CAT_EARS("Cat Ears", Slot.HEAD, false, 0xF2F2F2, 0xFFA6C6),
	GOLD_COIN("Gold Coin", Slot.BODY, true, 0xFFC125, 0xFF8A00),
	LIGHT_ORBS("Light Orbs", Slot.BODY, true, 0x8A2BFF, 0xFFFFFF),
	LIGHT_SPIRIT("Light Spirit", Slot.BODY, true, 0xFFB347, 0xFFF1B8),
	LIGHT_HAT("Light Hat", Slot.HEAD, true, 0x5B6CFF, 0xFFE27A),
	CAPE("Custom Cape", Slot.BODY, false, 0x7B2FF7, 0x2AD4FF),
	AURA("Aura", Slot.BODY, true, 0x33D6FF, 0xB8F3FF),
	GLOW_STEPS("Glow Steps", Slot.BODY, true, 0xFF4FD8, 0x6B5BFF);

	public enum Slot { HEAD, BODY }

	public final String label;
	public final Slot slot;
	/** true = drawn fully bright (glowing), false = lit by the world like normal geometry. */
	public final boolean glow;
	public final int defPrimary;
	public final int defSecondary;

	Cosmetic(String label, Slot slot, boolean glow, int defPrimary, int defSecondary) {
		this.label = label;
		this.slot = slot;
		this.glow = glow;
		this.defPrimary = defPrimary;
		this.defSecondary = defSecondary;
	}
}
