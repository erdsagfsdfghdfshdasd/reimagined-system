package com.aurora.cosmetics.render;

import java.util.ArrayDeque;

import org.joml.Matrix4f;
import org.joml.Vector4f;

import com.aurora.cosmetics.Colors;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * Tiny immediate-mode mesh painter. Keeps its own matrix stack (starting from the entity pose)
 * and writes quads straight into a VertexConsumer (entity vertex format).
 */
final class Painter {
	private static final float DEG = (float) (Math.PI / 180.0);
	private static final float[] UV = { 0, 0, 1, 0, 1, 1, 0, 1 };

	private final VertexConsumer vc;
	private final Matrix4f m;
	private final ArrayDeque<Matrix4f> stack = new ArrayDeque<>();
	private final Vector4f tmp = new Vector4f();
	private final float[] w = new float[12];
	int light;

	Painter(VertexConsumer vc, Matrix4f base, int light) {
		this.vc = vc;
		this.m = new Matrix4f(base);
		this.light = light;
	}

	/* ---------------- transforms ---------------- */

	void push() {
		stack.push(new Matrix4f(m));
	}

	void pop() {
		m.set(stack.pop());
	}

	void move(float x, float y, float z) {
		m.translate(x, y, z);
	}

	void rx(float deg) {
		m.rotateX(deg * DEG);
	}

	void ry(float deg) {
		m.rotateY(deg * DEG);
	}

	void rz(float deg) {
		m.rotateZ(deg * DEG);
	}

	void scale(float s) {
		m.scale(s, s, s);
	}

	void scale(float x, float y, float z) {
		m.scale(x, y, z);
	}

	/* ---------------- low level ---------------- */

	/** q = 12 floats (4 xyz points), uv = 8 floats, rgb = 0xRRGGBB. */
	void quadUv(float[] q, float[] uv, int rgb) {
		for (int i = 0; i < 4; i++) {
			tmp.set(q[i * 3], q[i * 3 + 1], q[i * 3 + 2], 1f);
			tmp.mul(m);
			w[i * 3] = tmp.x();
			w[i * 3 + 1] = tmp.y();
			w[i * 3 + 2] = tmp.z();
		}
		float e1x = w[6] - w[0], e1y = w[7] - w[1], e1z = w[8] - w[2];
		float e2x = w[9] - w[3], e2y = w[10] - w[4], e2z = w[11] - w[5];
		float nx = e1y * e2z - e1z * e2y;
		float ny = e1z * e2x - e1x * e2z;
		float nz = e1x * e2y - e1y * e2x;
		float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
		if (len < 1.0e-6f) {
			nx = 0;
			ny = 1;
			nz = 0;
		} else {
			nx /= len;
			ny /= len;
			nz /= len;
		}
		int color = 0xFF000000 | (rgb & 0xFFFFFF);
		for (int i = 0; i < 4; i++) {
			vc.addVertex(w[i * 3], w[i * 3 + 1], w[i * 3 + 2], color, uv[i * 2], uv[i * 2 + 1],
					OverlayTexture.NO_OVERLAY, light, nx, ny, nz);
		}
	}

	private final float[] q12 = new float[12];

	void quad(float ax, float ay, float az, float bx, float by, float bz,
			float cx, float cy, float cz, float dx, float dy, float dz, int rgb) {
		q12[0] = ax; q12[1] = ay; q12[2] = az;
		q12[3] = bx; q12[4] = by; q12[5] = bz;
		q12[6] = cx; q12[7] = cy; q12[8] = cz;
		q12[9] = dx; q12[10] = dy; q12[11] = dz;
		quadUv(q12, UV, rgb);
	}

	void tri(float ax, float ay, float az, float bx, float by, float bz,
			float cx, float cy, float cz, int rgb) {
		quad(ax, ay, az, bx, by, bz, cx, cy, cz, cx, cy, cz, rgb);
	}

	/* ---------------- shapes ---------------- */

	/** Stretched octahedron (crystal / gem) centered on the origin. */
	void gem(float sx, float sy, float sz, int rgb) {
		for (int a = -1; a <= 1; a += 2) {
			for (int b = -1; b <= 1; b += 2) {
				for (int c = -1; c <= 1; c += 2) {
					float f = (b > 0 ? 1.0f : 0.7f) * (a > 0 ? 1.0f : 0.88f) * (c > 0 ? 0.95f : 0.8f);
					tri(a * sx, 0, 0, 0, b * sy, 0, 0, 0, c * sz, Colors.shade(rgb, f));
				}
			}
		}
	}

	/** Box centered on the origin, hx/hy/hz are half sizes. */
	void box(float hx, float hy, float hz, int rgb) {
		quad(-hx, hy, -hz, hx, hy, -hz, hx, hy, hz, -hx, hy, hz, Colors.shade(rgb, 1.0f));
		quad(-hx, -hy, -hz, hx, -hy, -hz, hx, -hy, hz, -hx, -hy, hz, Colors.shade(rgb, 0.6f));
		quad(-hx, -hy, hz, hx, -hy, hz, hx, hy, hz, -hx, hy, hz, Colors.shade(rgb, 0.85f));
		quad(-hx, -hy, -hz, hx, -hy, -hz, hx, hy, -hz, -hx, hy, -hz, Colors.shade(rgb, 0.85f));
		quad(hx, -hy, -hz, hx, -hy, hz, hx, hy, hz, hx, hy, -hz, Colors.shade(rgb, 0.75f));
		quad(-hx, -hy, -hz, -hx, -hy, hz, -hx, hy, hz, -hx, hy, -hz, Colors.shade(rgb, 0.75f));
	}

	/** Four sided spike: base on y=0 (half width w), tip at y=len. */
	void spike(float len, float hw, int rgb) {
		tri(-hw, 0, -hw, hw, 0, -hw, 0, len, 0, Colors.shade(rgb, 0.9f));
		tri(hw, 0, -hw, hw, 0, hw, 0, len, 0, Colors.shade(rgb, 1.0f));
		tri(hw, 0, hw, -hw, 0, hw, 0, len, 0, Colors.shade(rgb, 0.8f));
		tri(-hw, 0, hw, -hw, 0, -hw, 0, len, 0, Colors.shade(rgb, 0.7f));
	}

	/** Cone: base circle on y=0, tip at y=h. */
	void cone(float r, float h, int segs, int rgb) {
		for (int i = 0; i < segs; i++) {
			double a0 = i * 2 * Math.PI / segs;
			double a1 = (i + 1) * 2 * Math.PI / segs;
			float f = 0.7f + 0.3f * (float) Math.cos(a0 * 1.0 - 0.8);
			tri((float) (r * Math.cos(a0)), 0, (float) (r * Math.sin(a0)),
					(float) (r * Math.cos(a1)), 0, (float) (r * Math.sin(a1)),
					0, h, 0, Colors.shade(rgb, f));
		}
	}

	/** Rectangular-section ring around the Y axis: radius R, half width hw, half height hh. */
	void tube(float rad, float hw, float hh, int segs, int rgb) {
		float ro = rad + hw, ri = Math.max(0.001f, rad - hw);
		for (int i = 0; i < segs; i++) {
			double a0 = i * 2 * Math.PI / segs;
			double a1 = (i + 1) * 2 * Math.PI / segs;
			float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
			float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
			// top
			quad(ri * c0, hh, ri * s0, ro * c0, hh, ro * s0, ro * c1, hh, ro * s1, ri * c1, hh, ri * s1,
					Colors.shade(rgb, 1.0f));
			// bottom
			quad(ri * c0, -hh, ri * s0, ro * c0, -hh, ro * s0, ro * c1, -hh, ro * s1, ri * c1, -hh, ri * s1,
					Colors.shade(rgb, 0.6f));
			// outer wall
			quad(ro * c0, hh, ro * s0, ro * c0, -hh, ro * s0, ro * c1, -hh, ro * s1, ro * c1, hh, ro * s1,
					Colors.shade(rgb, 0.85f));
			// inner wall
			quad(ri * c0, hh, ri * s0, ri * c0, -hh, ri * s0, ri * c1, -hh, ri * s1, ri * c1, hh, ri * s1,
					Colors.shade(rgb, 0.75f));
		}
	}

	/** Triangle prism: base on y=0 from -hw..hw, apex at y=h, depth -hd..hd along Z. */
	void prismTri(float hw, float h, float hd, int rgb) {
		tri(-hw, 0, -hd, hw, 0, -hd, 0, h, -hd, Colors.shade(rgb, 0.95f));
		tri(-hw, 0, hd, hw, 0, hd, 0, h, hd, Colors.shade(rgb, 0.8f));
		quad(-hw, 0, -hd, 0, h, -hd, 0, h, hd, -hw, 0, hd, Colors.shade(rgb, 0.9f));
		quad(hw, 0, -hd, 0, h, -hd, 0, h, hd, hw, 0, hd, Colors.shade(rgb, 0.7f));
		quad(-hw, 0, -hd, hw, 0, -hd, hw, 0, hd, -hw, 0, hd, Colors.shade(rgb, 0.6f));
	}

	/** Disc in the XY plane at depth z, textured with the full 0..1 uv range (for the coin face). */
	void discFace(float r, float z, int segs, int rgb) {
		float[] q = new float[12];
		float[] uv = new float[8];
		for (int i = 0; i < segs; i++) {
			double a0 = i * 2 * Math.PI / segs;
			double a1 = (i + 1) * 2 * Math.PI / segs;
			float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
			float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
			q[0] = 0; q[1] = 0; q[2] = z;
			q[3] = r * c0; q[4] = r * s0; q[5] = z;
			q[6] = r * c1; q[7] = r * s1; q[8] = z;
			q[9] = r * c1; q[10] = r * s1; q[11] = z;
			uv[0] = 0.5f; uv[1] = 0.5f;
			uv[2] = 0.5f + 0.5f * c0; uv[3] = 0.5f - 0.5f * s0;
			uv[4] = 0.5f + 0.5f * c1; uv[5] = 0.5f - 0.5f * s1;
			uv[6] = uv[4]; uv[7] = uv[5];
			quadUv(q, uv, rgb);
		}
	}

	/** Side wall of a coin: circle of radius r in the XY plane, from z=-hz to z=+hz. */
	void discRim(float r, float hz, int segs, int rgb) {
		for (int i = 0; i < segs; i++) {
			double a0 = i * 2 * Math.PI / segs;
			double a1 = (i + 1) * 2 * Math.PI / segs;
			float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
			float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
			float f = 0.6f + 0.4f * Math.abs(s0);
			quad(r * c0, r * s0, -hz, r * c1, r * s1, -hz, r * c1, r * s1, hz, r * c0, r * s0, hz,
					Colors.shade(rgb, f));
		}
	}
}
