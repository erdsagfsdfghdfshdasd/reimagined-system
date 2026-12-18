package com.aurora.cosmetics.render;

import com.aurora.cosmetics.Colors;
import com.aurora.cosmetics.Cosmetic;
import com.aurora.cosmetics.CosmeticConfig;

/**
 * All the cosmetic designs.
 *
 * BODY space: origin at the player's feet, +Y up, the player's back is +Z, front is -Z.
 * HEAD space: origin at the neck, +Y up, follows the head rotation (head top is y = 0.5).
 * t = animation time in ticks.
 */
final class Art {
	private static final float PI = (float) Math.PI;

	private Art() {
	}

	static void draw(Cosmetic c, Painter p, CosmeticConfig.Entry e, float t) {
		int c1 = e.primary & 0xFFFFFF;
		int c2 = e.secondary & 0xFFFFFF;
		float s = e.size;
		switch (c) {
			case CRYSTAL_WINGS -> wings(p, c1, c2, s, t);
			case THORN_CROWN -> thornCrown(p, c1, c2, s, t);
			case HALO -> halo(p, c1, c2, s, t);
			case CAT_EARS -> catEars(p, c1, c2, s);
			case GOLD_COIN -> coinRim(p, c2, s, t);
			case LIGHT_ORBS -> orbs(p, c1, c2, s, t);
			case LIGHT_SPIRIT -> spirit(p, c1, c2, s, t);
			case LIGHT_HAT -> hat(p, c1, c2, s);
			case CAPE -> cape(p, c1, c2, s, t);
			case AURA -> aura(p, c1, c2, s, t);
			case GLOW_STEPS -> steps(p, c1, c2, s, t);
		}
	}

	/* ------------------------------------------------------------------ */

	private static void wings(Painter p, int c1, int c2, float size, float t) {
		float flap = (float) Math.sin(t * 0.13f) * 9f;
		for (int side = -1; side <= 1; side += 2) {
			p.push();
			p.move(side * 0.10f, 1.30f, 0.14f);
			p.scale(size);
			p.scale(side, 1, 1); // mirror so +X is always "outward"
			p.ry(-38f);
			p.rz(14f + flap);

			// big top bone
			p.push();
			p.rz(78f);
			p.move(0.17f, 0, 0);
			p.gem(0.2f, 0.06f, 0.035f, Colors.shade(c1, 0.8f));
			p.pop();

			// main fan of crystal feathers
			int n = 9;
			for (int k = 0; k < n; k++) {
				float ang = 66f - k * (122f / (n - 1));
				float len = 0.55f + 0.78f * (float) Math.sin(Math.PI * (k + 1) / (n + 1));
				int col = (k % 2 == 0) ? c1 : Colors.mix(c1, c2, 0.4f);
				p.push();
				p.rz(ang);
				p.move(len * 0.5f, 0, 0);
				p.gem(len * 0.5f, 0.06f, 0.03f, col);
				p.move(-len * 0.12f, 0, 0.012f);
				p.gem(len * 0.3f, 0.025f, 0.012f, c2);
				p.pop();
			}

			// shorter inner layer for depth
			for (int k = 0; k < 7; k++) {
				float ang = 58f - k * (104f / 6f);
				float len = 0.32f + 0.42f * (float) Math.sin(Math.PI * (k + 1) / 8.0);
				p.push();
				p.move(0, 0, -0.035f);
				p.rz(ang);
				p.move(len * 0.5f, 0, 0);
				p.gem(len * 0.5f, 0.045f, 0.022f, Colors.shade(Colors.mix(c1, c2, 0.25f), 0.85f));
				p.pop();
			}
			p.pop();
		}
	}

	/* ------------------------------------------------------------------ */

	private static void thornCrown(Painter p, int c1, int c2, float size, float t) {
		p.push();
		p.move(0, 0.5f, 0);
		p.scale(size);
		p.tube(0.285f, 0.012f, 0.03f, 22, c2);
		int n = 10;
		for (int i = 0; i < n; i++) {
			float len = (i % 2 == 0) ? 0.27f : 0.17f;
			p.push();
			p.ry(i * (360f / n));
			p.move(0.275f, 0.02f, 0);
			p.rz(-24f - (i % 2 == 0 ? 4f : 0f));
			p.spike(len, 0.036f, c1);
			// gold wire rings
			p.push();
			p.move(0, len * 0.3f, 0);
			p.tube(0.027f, 0.006f, 0.009f, 8, c2);
			p.pop();
			p.push();
			p.move(0, len * 0.55f, 0);
			p.tube(0.019f, 0.005f, 0.008f, 8, c2);
			p.pop();
			// side thorns
			if (i % 2 == 0) {
				for (int sd = -1; sd <= 1; sd += 2) {
					p.push();
					p.move(0, len * 0.45f, 0);
					p.rx(sd * 55f);
					p.spike(0.085f, 0.016f, Colors.mix(c1, c2, 0.3f));
					p.pop();
				}
			}
			p.pop();
		}
		// little gem on the front
		p.push();
		p.move(0, 0.03f, -0.29f);
		p.gem(0.035f, 0.05f, 0.035f, Colors.mix(c1, 0xFFFFFF, 0.55f));
		p.pop();
		p.pop();
	}

	/* ------------------------------------------------------------------ */

	private static void halo(Painter p, int c1, int c2, float size, float t) {
		p.push();
		p.move(0, 2.33f + 0.04f * (float) Math.sin(t * 0.1f), 0);
		p.scale(size);
		p.rx((float) Math.sin(t * 0.07f) * 4f);
		p.tube(0.3f, 0.022f, 0.013f, 30, c1);
		p.tube(0.255f, 0.01f, 0.01f, 30, c2);
		p.pop();
	}

	/* ------------------------------------------------------------------ */

	private static void catEars(Painter p, int c1, int c2, float size) {
		for (int side = -1; side <= 1; side += 2) {
			p.push();
			p.move(side * 0.165f, 0.49f, -0.02f);
			p.scale(size);
			p.rz(-side * 14f);
			p.prismTri(0.085f, 0.19f, 0.028f, c1);
			// pink inside, on the front face
			p.tri(-0.05f, 0.012f, -0.0305f, 0.05f, 0.012f, -0.0305f, 0f, 0.125f, -0.0305f, c2);
			p.pop();
		}
	}

	/* ------------------------------------------------------------------ */

	/** Places the coin: shared by the rim (white texture) and the faces (coin texture). */
	static void coinPlace(Painter p, float size, float t) {
		float a = t * 0.06f;
		float r = 0.72f * size;
		p.move((float) Math.cos(a) * r, 2.02f * size + 0.05f * (float) Math.sin(t * 0.12f), (float) Math.sin(a) * r);
		p.ry(t * 6f);
		p.rz(10f);
		p.scale(size);
	}

	static void coinRim(Painter p, int c2, float size, float t) {
		p.push();
		coinPlace(p, size, t);
		p.discRim(0.17f, 0.014f, 18, c2);
		p.pop();
	}

	static void coinFaces(Painter p, int c1, float size, float t) {
		p.push();
		coinPlace(p, size, t);
		p.discFace(0.17f, -0.0145f, 18, c1);
		p.discFace(0.17f, 0.0145f, 18, c1);
		p.pop();
	}

	/* ------------------------------------------------------------------ */

	private static void orbs(Painter p, int c1, int c2, float size, float t) {
		p.push();
		p.move(0, 1.0f, 0);
		p.scale(size);
		for (int i = 0; i < 4; i++) {
			float a = t * 0.05f * (1f + 0.2f * i) + i * (PI / 2f);
			float r = 0.58f + 0.05f * i;
			float y = -0.15f + 0.3f * i + 0.07f * (float) Math.sin(t * 0.1f + i);
			p.push();
			p.move((float) Math.cos(a) * r, y, (float) Math.sin(a) * r);
			p.ry(t * 4f + i * 40f);
			p.gem(0.06f, 0.075f, 0.06f, c1);
			p.ry(45f);
			p.gem(0.06f, 0.075f, 0.06f, c1);
			p.gem(0.032f, 0.04f, 0.032f, c2);
			p.pop();
		}
		p.pop();
	}

	/* ------------------------------------------------------------------ */

	private static void spirit(Painter p, int c1, int c2, float size, float t) {
		p.push();
		p.move(0.58f * size, 1.6f * size + 0.07f * (float) Math.sin(t * 0.1f), 0.12f);
		p.scale(size);
		p.ry((float) Math.sin(t * 0.05f) * 25f);
		p.gem(0.075f, 0.105f, 0.075f, c1);
		p.gem(0.04f, 0.055f, 0.04f, c2);
		float flap = (float) Math.sin(t * 0.45f) * 28f;
		for (int side = -1; side <= 1; side += 2) {
			p.push();
			p.move(side * 0.07f, 0.02f, 0.03f);
			p.rz(side * (22f + flap));
			p.move(side * 0.06f, 0, 0);
			p.gem(0.065f, 0.014f, 0.035f, c2);
			p.pop();
		}
		for (int i = 1; i <= 3; i++) {
			p.push();
			p.move(0, -0.13f * i, 0);
			float sc = 1f - i * 0.22f;
			p.gem(0.03f * sc, 0.04f * sc, 0.03f * sc, Colors.shade(c1, 1f - i * 0.12f));
			p.pop();
		}
		p.pop();
	}

	/* ------------------------------------------------------------------ */

	private static void hat(Painter p, int c1, int c2, float size) {
		p.push();
		p.move(0, 0.5f, 0);
		p.scale(size);
		p.tube(0.32f, 0.07f, 0.012f, 26, c1);
		p.push();
		p.move(0, 0.01f, 0);
		p.rx(-5f);
		p.cone(0.25f, 0.5f, 18, c1);
		p.move(0, 0.045f, 0);
		p.tube(0.245f, 0.012f, 0.03f, 18, c2);
		p.move(0, 0.455f, 0);
		p.gem(0.05f, 0.07f, 0.05f, c2);
		p.pop();
		p.pop();
	}

	/* ------------------------------------------------------------------ */

	private static void cape(Painter p, int c1, int c2, float size, float t) {
		p.push();
		p.move(0, 1.42f, 0.14f);
		p.scale(size);
		p.rx(-(5f + 3f * (float) Math.sin(t * 0.12f)));
		int segs = 7;
		float segH = 0.16f;
		float hw = 0.25f;
		for (int i = 0; i < segs; i++) {
			int col = Colors.mix(c1, c2, i / (float) (segs - 1));
			float wobble = hw + 0.01f * (float) Math.sin(t * 0.15f + i);
			p.quad(-wobble, 0, 0, wobble, 0, 0, wobble, -segH, 0, -wobble, -segH, 0, col);
			p.move(0, -segH, 0);
			p.rx(-(2.2f + 1.8f * (float) Math.sin(t * 0.12f - i * 0.6f)));
		}
		p.pop();
	}

	/* ------------------------------------------------------------------ */

	private static void aura(Painter p, int c1, int c2, float size, float t) {
		p.push();
		p.scale(size);
		int n = 12;
		for (int k = 0; k < n; k++) {
			float phase = (t * 0.012f + k / (float) n) % 1f;
			float y = phase * 2.1f;
			float ang = k * 2.4f + t * 0.08f;
			float r = 0.5f + 0.1f * (float) Math.sin(phase * 12.5f);
			float sc = 1f - phase * 0.8f;
			p.push();
			p.move((float) Math.cos(ang) * r, y, (float) Math.sin(ang) * r);
			p.ry(t * 5f + k * 30f);
			p.gem(0.035f * sc, 0.06f * sc, 0.035f * sc, (k % 2 == 0) ? c1 : c2);
			p.pop();
		}
		p.pop();
	}

	/* ------------------------------------------------------------------ */

	private static void steps(Painter p, int c1, int c2, float size, float t) {
		p.push();
		p.move(0, 0.03f, 0);
		p.scale(size);
		for (int j = 0; j < 2; j++) {
			float ph = (t * 0.02f + j * 0.5f) % 1f;
			float r = 0.22f + 0.5f * ph;
			p.tube(r, 0.035f * (1f - ph) + 0.006f, 0.004f, 30, Colors.mix(c1, c2, ph));
		}
		p.tube(0.2f, 0.012f, 0.004f, 24, c2);
		p.pop();
	}
}
