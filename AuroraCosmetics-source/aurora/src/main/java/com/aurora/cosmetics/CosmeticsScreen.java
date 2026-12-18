package com.aurora.cosmetics;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Cosmetics menu: left = list (click name to edit, ON/OFF to equip),
 * right = size, color editing (primary / secondary, hue / saturation / brightness) and presets.
 */
public final class CosmeticsScreen extends Screen {
	private record Preset(String name, int primary, int secondary) { }

	private static final Preset[] PRESETS = {
		new Preset("Galaxy", 0x7B3FE4, 0xE0A8FF),
		new Preset("Void", 0x2B2F8F, 0x7A7CFF),
		new Preset("Lava", 0xE8430F, 0xFFC247),
		new Preset("Glacier", 0x3FA9F5, 0xD8F4FF),
		new Preset("Sakura", 0xFF7FB0, 0xFFE0EC),
		new Preset("Toxic", 0x8DE000, 0xE9FF6B),
		new Preset("Emerald", 0x1FBF6B, 0xB5FFD6),
		new Preset("Amethyst", 0x9B5CE5, 0xF0D9FF),
		new Preset("Royal Gold", 0xF2B21A, 0xFFF0A8),
		new Preset("Blood", 0xC4101F, 0xFF6B6B),
		new Preset("Abyss", 0x0BA5C9, 0x9CF3FF),
		new Preset("Chrome", 0xC9D1DB, 0xFFFFFF),
	};

	private static Cosmetic selected = Cosmetic.CRYSTAL_WINGS;
	private static boolean editSecondary = false;

	private static final int LEFT_X = 12;
	private static final int LEFT_W = 158;
	private static final int RIGHT_X = 176;
	private static final int RIGHT_W = 262;
	private static final int TOP = 26;

	private Slider hue;
	private Slider sat;
	private Slider bri;
	private Slider size;
	private boolean syncing = false;

	public CosmeticsScreen() {
		super(Component.literal("Aurora Cosmetics"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	/** No dark/blurred background: you keep seeing yourself while editing. */
	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
	}

	@Override
	public void removed() {
		CosmeticConfig.save();
	}

	@Override
	protected void init() {
		Cosmetic[] all = Cosmetic.values();
		for (int i = 0; i < all.length; i++) {
			final Cosmetic c = all[i];
			int y = TOP + 26 + i * 22;
			String name = (c == selected ? "> " : "") + c.label;
			this.addRenderableWidget(Button.builder(Component.literal(name), b -> {
				selected = c;
				this.rebuildWidgets();
			}).pos(LEFT_X + 6, y).size(104, 20).build());
			boolean on = CosmeticConfig.get(c).enabled;
			this.addRenderableWidget(Button.builder(Component.literal(on ? "ON" : "OFF"), b -> {
				CosmeticConfig.get(c).enabled = !CosmeticConfig.get(c).enabled;
				CosmeticConfig.save();
				this.rebuildWidgets();
			}).pos(LEFT_X + 114, y).size(38, 20).build());
		}

		int rx = RIGHT_X + 6;
		int rw = RIGHT_W - 12;

		size = this.addRenderableWidget(new Slider(rx, TOP + 38, rw, "Size", (CosmeticConfig.get(selected).size - 0.5f) / 1.0f) {
			@Override
			String text(double v) {
				return "Size: " + Math.round((0.5 + v * 1.0) * 100) + "%";
			}

			@Override
			void changed(double v) {
				CosmeticConfig.get(selected).size = (float) (0.5 + v * 1.0);
			}
		});

		this.addRenderableWidget(Button.builder(Component.literal(editSecondary ? "Primary" : "> Primary"), b -> {
			editSecondary = false;
			this.rebuildWidgets();
		}).pos(rx, TOP + 64).size(rw / 2 - 2, 20).build());
		this.addRenderableWidget(Button.builder(Component.literal(editSecondary ? "> Secondary" : "Secondary"), b -> {
			editSecondary = true;
			this.rebuildWidgets();
		}).pos(rx + rw / 2 + 2, TOP + 64).size(rw / 2 - 2, 20).build());

		float[] hsv = Colors.rgbToHsv(currentColor());
		hue = this.addRenderableWidget(new Slider(rx, TOP + 90, rw, "Hue", hsv[0]) {
			@Override
			String text(double v) {
				return "Hue: " + Math.round(v * 360) + "\u00B0";
			}

			@Override
			void changed(double v) {
				applyHsv();
			}
		});
		sat = this.addRenderableWidget(new Slider(rx, TOP + 112, rw, "Saturation", hsv[1]) {
			@Override
			String text(double v) {
				return "Saturation: " + Math.round(v * 100) + "%";
			}

			@Override
			void changed(double v) {
				applyHsv();
			}
		});
		bri = this.addRenderableWidget(new Slider(rx, TOP + 134, rw, "Brightness", hsv[2]) {
			@Override
			String text(double v) {
				return "Brightness: " + Math.round(v * 100) + "%";
			}

			@Override
			void changed(double v) {
				applyHsv();
			}
		});

		for (int i = 0; i < PRESETS.length; i++) {
			final Preset pr = PRESETS[i];
			int col = i % 3;
			int row = i / 3;
			int bw = (rw - 4) / 3;
			this.addRenderableWidget(Button.builder(Component.literal(pr.name()), b -> {
				CosmeticConfig.Entry e = CosmeticConfig.get(selected);
				e.primary = pr.primary();
				e.secondary = pr.secondary();
				syncSliders();
			}).pos(rx + col * (bw + 2), TOP + 164 + row * 20).size(bw, 18).build());
		}

		this.addRenderableWidget(Button.builder(Component.literal("Reset this one"), b -> {
			CosmeticConfig.Entry e = CosmeticConfig.get(selected);
			e.primary = selected.defPrimary;
			e.secondary = selected.defSecondary;
			e.size = 1.0f;
			this.rebuildWidgets();
		}).pos(rx, TOP + 250).size(rw / 2 - 2, 20).build());
		this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose())
				.pos(rx + rw / 2 + 2, TOP + 250).size(rw / 2 - 2, 20).build());
	}

	private int currentColor() {
		CosmeticConfig.Entry e = CosmeticConfig.get(selected);
		return (editSecondary ? e.secondary : e.primary) & 0xFFFFFF;
	}

	private void applyHsv() {
		if (syncing || hue == null || sat == null || bri == null) return;
		int rgb = Colors.hsvToRgb((float) hue.val(), (float) sat.val(), (float) bri.val());
		CosmeticConfig.Entry e = CosmeticConfig.get(selected);
		if (editSecondary) e.secondary = rgb;
		else e.primary = rgb;
	}

	private void syncSliders() {
		syncing = true;
		float[] hsv = Colors.rgbToHsv(currentColor());
		hue.set(hsv[0]);
		sat.set(hsv[1]);
		bri.set(hsv[2]);
		syncing = false;
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		// panels
		panel(g, LEFT_X, TOP, LEFT_X + LEFT_W, TOP + 26 + Cosmetic.values().length * 22 + 6, 0xFF35E0D0);
		panel(g, RIGHT_X, TOP, RIGHT_X + RIGHT_W, TOP + 276, 0xFFB45CFF);
		g.drawString(this.font, "Cosmetics  " + CosmeticConfig.enabledCount() + "/" + Cosmetic.values().length,
				LEFT_X + 8, TOP + 9, 0xFFFFFFFF);
		g.drawString(this.font, selected.label, RIGHT_X + 8, TOP + 9, 0xFFFFFFFF);
		g.drawString(this.font, "Tip: press F5 to see yourself", RIGHT_X + 8, TOP + 24, 0xFFA0A0B0);

		// highlight equipped rows like a "module is on" bar
		Cosmetic[] all = Cosmetic.values();
		for (int i = 0; i < all.length; i++) {
			if (CosmeticConfig.get(all[i]).enabled) {
				int y = TOP + 26 + i * 22;
				g.fill(LEFT_X + 2, y + 2, LEFT_X + 5, y + 18, 0xFF35E0D0);
			}
		}

		super.render(g, mouseX, mouseY, delta);

		// color previews next to the title
		CosmeticConfig.Entry e = CosmeticConfig.get(selected);
		swatch(g, RIGHT_X + RIGHT_W - 46, TOP + 6, 18, e.primary);
		swatch(g, RIGHT_X + RIGHT_W - 24, TOP + 6, 18, e.secondary);

		// preset color chips drawn on the left of each preset button
		int rx = RIGHT_X + 6;
		int rw = RIGHT_W - 12;
		int bw = (rw - 4) / 3;
		for (int i = 0; i < PRESETS.length; i++) {
			int col = i % 3;
			int row = i / 3;
			int x = rx + col * (bw + 2);
			int y = TOP + 164 + row * 20;
			g.fill(x + 3, y + 4, x + 8, y + 14, 0xFF000000 | PRESETS[i].primary());
			g.fill(x + 8, y + 4, x + 13, y + 14, 0xFF000000 | PRESETS[i].secondary());
		}
	}

	private static void panel(GuiGraphics g, int x1, int y1, int x2, int y2, int border) {
		g.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, border);
		g.fill(x1, y1, x2, y2, 0xE0101420);
	}

	private static void swatch(GuiGraphics g, int x, int y, int s, int rgb) {
		g.fill(x - 1, y - 1, x + s + 1, y + s + 1, 0xFFFFFFFF);
		g.fill(x, y, x + s, y + s, 0xFF000000 | (rgb & 0xFFFFFF));
	}

	/** Slider with a text and a change callback. */
	private abstract static class Slider extends AbstractSliderButton {
		private final String label;

		Slider(int x, int y, int w, String label, double value) {
			super(x, y, w, 20, Component.empty(), Math.max(0.0, Math.min(1.0, value)));
			this.label = label;
			this.updateMessage();
		}

		abstract String text(double v);

		abstract void changed(double v);

		double val() {
			return this.value;
		}

		void set(double v) {
			this.value = Math.max(0.0, Math.min(1.0, v));
			this.updateMessage();
		}

		@Override
		protected void updateMessage() {
			this.setMessage(Component.literal(this.label == null ? "" : text(this.value)));
		}

		@Override
		protected void applyValue() {
			changed(this.value);
		}
	}
}
