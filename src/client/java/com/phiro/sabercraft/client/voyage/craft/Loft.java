package com.phiro.sabercraft.client.voyage.craft;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.MeshBuilder;

/**
 * Phase 34: hulls and other round things, drawn as a skin over cross sections (frames) that stand one
 * behind the other along z, and a few more shapes ships are made of.
 */
final class Loft {
	private Loft() {
	}

	/** A frame of a symmetric hull: z and the points of its left half (x, y pairs, x >= 0) from the top down to the bottom. */
	static float[] half(float z, float... xy) {
		int n = xy.length / 2;
		boolean first = xy[0] == 0.0F;
		boolean last = xy[xy.length - 2] == 0.0F;
		int all = n * 2 - (first ? 1 : 0) - (last ? 1 : 0);
		float[] out = new float[1 + all * 2];
		out[0] = z;
		System.arraycopy(xy, 0, out, 1, xy.length);
		int at = 1 + xy.length;

		for (int i = n - 1 - (last ? 1 : 0); i >= (first ? 1 : 0); i--) {
			out[at++] = -xy[i * 2];
			out[at++] = xy[i * 2 + 1];
		}

		return out;
	}

	/** A round frame. */
	static float[] circle(float z, float cx, float cy, float rx, float ry, int points) {
		float[] out = new float[1 + points * 2];
		out[0] = z;

		for (int i = 0; i < points; i++) {
			double a = Math.PI * 2.0 * (i + 0.5) / points;
			out[1 + i * 2] = cx + (float) Math.sin(a) * rx;
			out[2 + i * 2] = cy + (float) Math.cos(a) * ry;
		}

		return out;
	}

	/** The skin from frame to frame; tiles: one of them for each piece; scale: blocks a tile covers. */
	static void skin(MeshBuilder b, float scale, int[] tiles, int seed, float[]... frames) {
		skin(b, scale, tiles, seed, 0, 1000, true, frames);
	}

	/** Only the edges from..to (their numbers in the frame), the last back to the first if closed. */
	static void skin(MeshBuilder b, float scale, int[] tiles, int seed, int from, int to, boolean closed, float[]... frames) {
		int points = (frames[0].length - 1) / 2;
		int edges = closed ? points : points - 1;

		for (int f = 0; f + 1 < frames.length; f++) {
			float[] p = frames[f];
			float[] q = frames[f + 1];
			Vector3f middle = middle(p).lerp(middle(q), 0.5F);

			for (int e = from; e < Math.min(edges, to); e++) {
				int g = (e + 1) % points;
				Vector3f a = at(p, e);
				Vector3f d = at(p, g);
				Vector3f bb = at(q, e);
				Vector3f c = at(q, g);
				Vector3f out = new Vector3f(a).add(bb).add(c).add(d).mul(0.25F).sub(middle);
				piece(b, scale, tiles, seed + e * 31 + f * 7, a, bb, c, d, out);
			}
		}
	}

	/** Four corners (a-b along, a-d across), cut into tiles. */
	static void piece(MeshBuilder b, float scale, int[] tiles, int seed, Vector3f a, Vector3f bb, Vector3f c, Vector3f d, Vector3f out) {
		float along = Math.max(a.distance(bb), d.distance(c));
		float across = Math.max(a.distance(d), bb.distance(c));

		if (along < 1.0E-4F && across < 1.0E-4F) {
			return;
		}

		int nu = Math.max(1, Math.round(along / scale));
		int nv = Math.max(1, Math.round(across / scale));

		for (int i = 0; i < nu; i++) {
			for (int k = 0; k < nv; k++) {
				float u0 = i / (float) nu;
				float u1 = (i + 1) / (float) nu;
				float v0 = k / (float) nv;
				float v1 = (k + 1) / (float) nv;
				int h = (seed * 73856093) ^ i * 19349663 ^ k * 83492791;
				h ^= h >>> 13;
				b.fit(tiles[Math.floorMod(h * 0x5bd1e995 >>> 8, tiles.length)]);
				// (Small pieces show a part of the tile, not all of it squeezed.)
				float us = nu == 1 ? Math.min(1.0F, Math.max(0.2F, along / scale)) : 1.0F;
				float vs = nv == 1 ? Math.min(1.0F, Math.max(0.2F, across / scale)) : 1.0F;
				b.quad(mix(a, bb, c, d, u0, v0), mix(a, bb, c, d, u1, v0), mix(a, bb, c, d, u1, v1), mix(a, bb, c, d, u0, v1), 0.0F, 0.0F, us, vs, out);
			}
		}
	}

	private static Vector3f mix(Vector3f a, Vector3f b, Vector3f c, Vector3f d, float u, float v) {
		return new Vector3f(a).lerp(b, u).lerp(new Vector3f(d).lerp(c, u), v);
	}

	/** Closes a frame with a flat end; front: seen from +z. */
	static void cap(MeshBuilder b, int tile, float[] frame, boolean front) {
		int points = (frame.length - 1) / 2;
		java.util.List<Vector3f> list = new java.util.ArrayList<>();

		for (int i = 0; i < points; i++) {
			list.add(at(frame, i));
		}

		b.fit(tile).polyFacing(list, new Vector3f(0.0F, 0.0F, front ? 1.0F : -1.0F));
	}

	private static Vector3f at(float[] frame, int i) {
		return new Vector3f(frame[1 + i * 2], frame[2 + i * 2], frame[0]);
	}

	private static Vector3f middle(float[] frame) {
		Vector3f m = new Vector3f();
		int points = (frame.length - 1) / 2;

		for (int i = 0; i < points; i++) {
			m.add(at(frame, i));
		}

		return m.div(points);
	}

	/** How wide a hull made of halves is (from its middle) at a height and a place along it. */
	static float width(float[][] hull, float z, float y) {
		for (int f = 0; f + 1 < hull.length; f++) {
			if (z >= hull[f][0] && z <= hull[f + 1][0]) {
				float t = (z - hull[f][0]) / Math.max(1.0E-4F, hull[f + 1][0] - hull[f][0]);
				return width(hull[f], y) + (width(hull[f + 1], y) - width(hull[f], y)) * t;
			}
		}

		return 0.0F;
	}

	private static float width(float[] frame, float y) {
		for (int i = 1; i + 3 < frame.length / 2 + 2; i += 2) {
			float y0 = frame[i + 1];
			float y1 = frame[i + 3];

			if (y <= y0 && y >= y1) {
				return frame[i] + (frame[i + 2] - frame[i]) * (y0 - y) / Math.max(1.0E-4F, y0 - y1);
			}
		}

		return y > frame[2] ? frame[1] : 0.0F;
	}

	/** A deck in a hull at a height, from z0 to z1, as wide as the hull is there (a little less: gap). */
	static void deck(MeshBuilder b, int tile, float scale, float[][] hull, float y, float z0, float z1, float gap) {
		int parts = Math.max(1, Math.round((z1 - z0) / 1.6F));

		for (int i = 0; i < parts; i++) {
			float a = z0 + (z1 - z0) * i / parts;
			float c = z0 + (z1 - z0) * (i + 1) / parts;
			float wa = Math.max(0.02F, width(hull, a, y) - gap);
			float wc = Math.max(0.02F, width(hull, c, y) - gap);
			b.tile(tile, scale).polyFacing(java.util.List.of(new Vector3f(-wa, y, a), new Vector3f(wa, y, a), new Vector3f(wc, y, c), new Vector3f(-wc, y, c)), new Vector3f(0.0F, 1.0F, 0.0F));
		}
	}

	/** The rail of a hull as it is seen from its deck: the inner side of its topmost edges, from the deck's height up. */
	static void rail(MeshBuilder b, int tile, float scale, float[][] hull, float y) {
		for (int f = 0; f + 1 < hull.length; f++) {
			for (int side = -1; side <= 1; side += 2) {
				float[] p = hull[f];
				float[] q = hull[f + 1];
				Vector3f a = new Vector3f(side * p[1], p[2], p[0]);
				Vector3f c = new Vector3f(side * q[1], q[2], q[0]);
				Vector3f d = new Vector3f(side * width(p, Math.min(y, p[2])), Math.min(y, p[2]), p[0]);
				Vector3f e = new Vector3f(side * width(q, Math.min(y, q[2])), Math.min(y, q[2]), q[0]);
				piece(b, scale, new int[] {tile}, f, a, c, e, d, new Vector3f(-side, 0.4F, 0.0F));
			}
		}
	}

	/** Every frame made smaller or larger and moved. */
	static float[][] moved(float[][] frames, float scale, float dx, float dy, float dz) {
		float[][] out = new float[frames.length][];

		for (int f = 0; f < frames.length; f++) {
			out[f] = frames[f].clone();
			out[f][0] = frames[f][0] * scale + dz;

			for (int i = 1; i < out[f].length; i += 2) {
				out[f][i] = frames[f][i] * scale + dx;
				out[f][i + 1] = frames[f][i + 1] * scale + dy;
			}
		}

		return out;
	}

	/** A flat plate with thickness: its outline in x-z (counter-clockwise from above), from y0 to y1. */
	static void plate(MeshBuilder b, float y0, float y1, float... xz) {
		b.prism(xz, y0, y1, true, true);
	}

	/** A round thing that shines: a glow tile facing along z at a place. */
	static void disc(MeshBuilder b, float x, float y, float z, float r, boolean front) {
		b.quad(new Vector3f(x - r, y + r, z), new Vector3f(x + r, y + r, z), new Vector3f(x + r, y - r, z), new Vector3f(x - r, y - r, z), 0.0F, 0.0F, 1.0F, 1.0F,
				new Vector3f(0.0F, 0.0F, front ? 1.0F : -1.0F));
	}

	/** A drum lying along z. */
	static void drum(MeshBuilder b, float x, float y, float z0, float z1, float r0, float r1, int sides, boolean cap0, boolean cap1) {
		b.can(new Vector3f(x, y, z0), new Vector3f(0.0F, 0.0F, z1 - z0), r0, r1, sides, Math.max(1.0F, Math.round(r0 * 5.0F)), cap0, cap1);
	}

	/** A shine without a shape of its own (added light) at a place, seen from every side: three crossed discs. */
	static void halo(MeshBuilder b, float x, float y, float z, float r, int colour) {
		b.push().layer(MeshBuilder.Layer.LIGHT).fullBright().twoSided(true).fit(com.phiro.sabercraft.client.interior.tiles.EffectsTiles.DOT).colour(colour);
		b.quad(new Vector3f(x - r, y + r, z), new Vector3f(x + r, y + r, z), new Vector3f(x + r, y - r, z), new Vector3f(x - r, y - r, z), 0.0F, 0.0F, 1.0F, 1.0F, new Vector3f(0.0F, 0.0F, 1.0F));
		b.quad(new Vector3f(x, y + r, z - r), new Vector3f(x, y + r, z + r), new Vector3f(x, y - r, z + r), new Vector3f(x, y - r, z - r), 0.0F, 0.0F, 1.0F, 1.0F, new Vector3f(1.0F, 0.0F, 0.0F));
		b.twoSided(false).pop();
		b.layer(MeshBuilder.Layer.SOLID).worldLight().white();
	}
}
