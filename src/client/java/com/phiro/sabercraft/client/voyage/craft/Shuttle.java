package com.phiro.sabercraft.client.voyage.craft;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;

/**
 * Phase 34: a shuttle of the Empire, its nose to +z, zero the ground under its feet. One fin stands, two fold up
 * to land and lie out to fly. Its ramp comes down out of the belly behind the head: one walks up it into a lit
 * hold. All plates have one size, whatever they cover.
 */
public final class Shuttle {
	private static final int WHITE = InteriorAtlas.WHITE;
	/** Its middle over the ground. */
	public static final float HIGH = 3.4F;
	private static final float PLATES = 3.0F;
	private static final int HULL = 0xE9EEF1;
	private static final int BAND = 0x59656E;
	private static final int DARK = 0x3A4249;
	private static final int TRIM = 0x8F9BA3;
	/** Where the ramp hangs, how long its leaf is, and how far it slides out. */
	private static final float HINGE = 1.35F;
	private static final float LEAF = 2.85F;
	private static final float FLOOR = -1.0F;
	private static final float HALF = 0.64F;

	private static final float[][] BODY = {
			frame(-4.7F, 0.95F, 1.15F, 1.55F, 0.55F, 1.55F, -0.55F, 1.05F, -1.10F),
			frame(-3.9F, 1.15F, 1.35F, 1.85F, 0.60F, 1.85F, -0.62F, 1.25F, -1.30F),
			frame(0.4F, 1.10F, 1.35F, 1.85F, 0.60F, 1.85F, -0.62F, 1.25F, -1.30F),
			frame(1.3F, 0.96F, 1.16F, 1.60F, 0.52F, 1.60F, -0.58F, 1.05F, -1.18F),
			frame(2.3F, 0.72F, 0.80F, 1.16F, 0.34F, 1.16F, -0.52F, HALF + 0.08F, -1.02F),
			frame(4.3F, 0.66F, 0.70F, 1.06F, 0.28F, 1.06F, -0.50F, HALF + 0.08F, -0.98F),
			frame(4.9F, 0.80F, 0.90F, 1.28F, 0.24F, 1.28F, -0.46F, 0.82F, -1.02F),
			frame(6.1F, 0.74F, 0.82F, 1.18F, 0.16F, 1.18F, -0.50F, 0.76F, -1.02F),
			frame(7.9F, 0.42F, -0.14F, 0.64F, -0.40F, 0.64F, -0.66F, 0.42F, -0.94F)};

	private Shuttle() {
	}

	static void previewLanded(MeshBuilder b) {
		draw(b, 0.0F, 1.0F, 1.0F, 0.0F, 2, 1.0F);
	}

	static void previewShut(MeshBuilder b) {
		draw(b, 0.0F, 1.0F, 0.0F, 0.6F, 2, 1.0F);
	}

	static void previewUp(MeshBuilder b) {
		b.translate(0.0, 3.0, 0.0);
		draw(b, 1.0F, 0.0F, 0.0F, 0.8F, 2, 1.0F);
	}

	/** Half of a frame from the top to the keel. */
	private static float[] frame(float z, float... xy) {
		float[] half = new float[xy.length + 4];
		half[0] = 0.0F;
		half[1] = xy[1];
		System.arraycopy(xy, 0, half, 2, xy.length);
		half[half.length - 2] = 0.0F;
		half[half.length - 1] = xy[xy.length - 1];
		return Loft.half(z, half);
	}

	/** fly 0..1: its wings lie out; legs 0..1: they are down; ramp 0..1: it lies on the ground; power 0..1. */
	public static void draw(MeshBuilder b, float fly, float legs, float ramp, float power, int detail, float seconds) {
		b.push().translate(0.0, HIGH, 0.0);
		b.layer(Layer.SOLID).worldLight();
		hull(b, ramp > 0.01F, detail);
		window(b);
		fins(b, fly, detail, seconds);
		engines(b, legs, power, detail, seconds);

		if (legs > 0.02F) {
			legs(b, legs);
		}

		if (ramp > 0.01F) {
			hold(b);
		}

		ramp(b, ramp, detail);
		b.pop();
	}

	// --- Hull ----------------------------------------------------------------------------------------------------

	private static Vector3f at(float[] frame, int i) {
		return new Vector3f(frame[1 + i * 2], frame[2 + i * 2], frame[0]);
	}

	private static Vector3f at(float[] p, float[] q, int i, int g, float along, float across, float out) {
		Vector3f a = at(p, i).lerp(at(p, g), across);
		Vector3f c = at(q, i).lerp(at(q, g), across);
		Vector3f n = at(q, i).sub(at(p, i)).cross(at(p, g).sub(at(p, i))).normalize();
		Vector3f mid = at(p, i).add(at(q, g)).mul(0.5F);

		if (n.x * mid.x + n.y * (mid.y + 0.1F) < 0.0F) {
			n.negate();
		}

		return a.lerp(c, along).add(n.mul(out));
	}

	private static void face(MeshBuilder b, Vector3f... points) {
		Vector3f n = new Vector3f(points[1]).sub(points[0]).cross(new Vector3f(points[2]).sub(points[0]));
		Vector3f middle = new Vector3f();

		for (Vector3f p : points) {
			middle.add(p);
		}

		middle.div(points.length);

		if (n.x * middle.x + n.y * (middle.y + 0.1F) < 0.0F) {
			n.negate();
		}

		b.polyFacing(List.of(points), n.normalize());
	}

	private static void hull(MeshBuilder b, boolean open, int detail) {
		int points = (BODY[0].length - 1) / 2;
		// (The keel's two halves: the last point of the right side, the keel, the first of the left.)
		int keel = points / 2;

		for (int f = 0; f + 1 < BODY.length; f++) {
			float[] p = BODY[f];
			float[] q = BODY[f + 1];

			for (int e = 0; e < points; e++) {
				int g = (e + 1) % points;
				boolean belly = e == keel - 1 || e == keel;
				boolean top = e == 0 || e == points - 1;

				if (belly && open && p[0] >= 1.3F && q[0] <= 4.3F) {
					continue;
				}

				if (belly) {
					b.tile(ShipsTiles.WEDGE_PLATE, PLATES).colour(TRIM);
				} else {
					b.tile(ShipsTiles.WEDGE_PLATE, PLATES).colour(top ? HULL : 0xDFE5E9);
				}

				face(b, at(p, e), at(q, e), at(q, g), at(p, g));
			}
		}

		float[] back = BODY[0];
		float[] nose = BODY[BODY.length - 1];
		b.tile(ShipsTiles.WEDGE_PLATE, PLATES).colour(BAND);
		end(b, back, -1.0F);
		b.tile(ShipsTiles.WEDGE_PLATE, PLATES).colour(BAND);
		end(b, nose, 1.0F);

		if (detail < 1) {
			return;
		}

		// A dark band round the hull before the wings and one behind the head: they cover the seams.
		belt(b, BODY[2], 0.16F, 0.035F, BAND, points);
		belt(b, BODY[5], 0.10F, 0.03F, BAND, points);
		belt(b, BODY[1], 0.12F, 0.03F, BAND, points);

		// Along its flanks: a sunken strip with its machines, framed.
		for (int side = -1; side <= 1; side += 2) {
			b.fit(ShipsTiles.FIGHTER_DARK).colour(0xFFFFFF);
			b.box(side > 0 ? 1.85 : -1.88, -0.42, -3.6, side > 0 ? 1.88 : -1.85, 0.06, -1.85).box(side > 0 ? 1.85 : -1.88, -0.42, -1.75, side > 0 ? 1.88 : -1.85, 0.06, 0.0);
			b.fit(WHITE).colour(BAND);
			double x0 = side > 0 ? 1.85 : -1.92;
			double x1 = side > 0 ? 1.92 : -1.85;
			b.box(x0, 0.06, -3.7, x1, 0.14, 0.1).box(x0, -0.50, -3.7, x1, -0.42, 0.1).box(x0, -0.42, -3.7, x1, 0.06, -3.6).box(x0, -0.42, 0.0, x1, 0.06, 0.1).box(x0, -0.42, -1.85, x1, 0.06, -1.75);
		}

		// On its back before the fin: two hatches, and the block the fin grows out of.
		b.fit(WHITE).colour(TRIM).box(-0.34, 1.34, -0.1, 0.34, 1.39, 0.3);
		b.tile(ShipsTiles.WEDGE_PLATE, PLATES).colour(0xCDD5DA);
		b.prism(new float[] {-0.36F, -4.45F, 0.36F, -4.45F, 0.36F, 0.3F, 0.0F, 1.25F, -0.36F, 0.3F}, 1.10F, 1.62F, true, false);
		// The chin: two small guns in their housings.
		for (int side = -1; side <= 1; side += 2) {
			b.fit(WHITE).colour(BAND).box(side * 0.98 - 0.13, -0.78, 4.7, side * 0.98 + 0.13, -0.52, 5.9);
			b.colour(DARK).pipe(0.045F, 6, side * 0.98F, -0.65F, 5.9F, side * 0.98F, -0.65F, 7.1F).pipe(0.065F, 6, side * 0.98F, -0.65F, 6.85F, side * 0.98F, -0.65F, 7.1F);
		}
	}

	private static void end(MeshBuilder b, float[] frame, float way) {
		List<Vector3f> list = new ArrayList<>();

		for (int i = 0; i < (frame.length - 1) / 2; i++) {
			list.add(at(frame, i));
		}

		b.polyFacing(list, new Vector3f(0.0F, 0.0F, way));
	}

	/** A band that lies round the hull at a frame, its edges shut. */
	private static void belt(MeshBuilder b, float[] frame, float half, float thick, int colour, int points) {
		float grow = 1.0F + thick / 1.2F;
		float[] in = frame.clone();
		float[] out = Loft.moved(new float[][] {frame}, 1.0F, 0.0F, 0.0F, 0.0F)[0];

		for (int i = 1; i < out.length; i += 2) {
			out[i] *= grow;
			out[i + 1] *= grow;
		}

		b.fit(WHITE).colour(colour);

		for (int e = 0; e < points; e++) {
			int g = (e + 1) % points;
			Vector3f a = at(out, e);
			Vector3f c = at(out, g);
			face(b, new Vector3f(a.x, a.y, a.z - half), new Vector3f(a.x, a.y, a.z + half), new Vector3f(c.x, c.y, c.z + half), new Vector3f(c.x, c.y, c.z - half));

			for (int way = -1; way <= 1; way += 2) {
				Vector3f i0 = at(in, e).mul(0.98F, 0.98F, 1.0F).add(0.0F, 0.0F, way * half);
				Vector3f i1 = at(in, g).mul(0.98F, 0.98F, 1.0F).add(0.0F, 0.0F, way * half);
				b.polyFacing(List.of(new Vector3f(a.x, a.y, a.z + way * half), new Vector3f(c.x, c.y, c.z + way * half), i1, i0), new Vector3f(0.0F, 0.0F, way));
			}
		}
	}

	/** The cockpit's panes: three over the front, one at each shoulder, in one dark frame. */
	private static void window(MeshBuilder b) {
		float[] p = BODY[7];
		float[] q = BODY[8];
		int points = (p.length - 1) / 2;
		// The top is two edges (to the middle and on), the shoulders the ones beside them.
		pane(b, p, q, points - 1, 0, 0.0F, 1.0F, 0.02F, true);
		pane(b, p, q, 0, 1, 0.0F, 1.0F, 0.02F, true);
		pane(b, p, q, 1, 2, 0.0F, 0.86F, 0.02F, true);
		pane(b, p, q, points - 2, points - 1, 0.14F, 1.0F, 0.02F, true);
		pane(b, p, q, points - 1, 0, 0.10F, 0.64F, 0.03F, false);
		pane(b, p, q, points - 1, 0, 0.70F, 1.0F, 0.03F, false);
		pane(b, p, q, 0, 1, 0.0F, 0.30F, 0.03F, false);
		pane(b, p, q, 0, 1, 0.36F, 0.90F, 0.03F, false);
		pane(b, p, q, 1, 2, 0.12F, 0.74F, 0.03F, false);
		pane(b, p, q, points - 2, points - 1, 0.26F, 0.88F, 0.03F, false);
	}

	private static void pane(MeshBuilder b, float[] p, float[] q, int i, int g, float from, float to, float out, boolean frame) {
		float a0 = frame ? 0.06F : 0.12F;
		float a1 = frame ? 0.80F : 0.74F;
		Vector3f a = at(p, q, i, g, a0, from, out);
		Vector3f c = at(p, q, i, g, a1, to, out);
		Vector3f d = at(p, q, i, g, a0, to, out);
		Vector3f e = at(p, q, i, g, a1, from, out);
		b.fit(WHITE).colour(frame ? DARK : 0x101A22);
		face(b, a, e, c, d);

		if (!frame) {
			// (The sky in the glass: a paler slant across its upper half.)
			b.colour(0x2C4250);
			float h = out + 0.004F;
			face(b, at(p, q, i, g, a0 + 0.06F, from, h), at(p, q, i, g, a0 + 0.20F, from, h), at(p, q, i, g, a0 + 0.34F, to, h), at(p, q, i, g, a0 + 0.20F, to, h));
		}
	}

	// --- Fins ----------------------------------------------------------------------------------------------------

	private static void fins(MeshBuilder b, float fly, int detail, float seconds) {
		b.push().translate(0.0, 1.5, 0.0);
		fin(b, 7.6F, 0.17F, detail);
		b.pop();

		for (int side = -1; side <= 1; side += 2) {
			// What it turns on: a drum along the hull's shoulder in its two bearings.
			b.fit(WHITE).colour(BAND);
			b.can(new Vector3f(side * 1.80F, 0.62F, -4.25F), new Vector3f(0.0F, 0.0F, 5.1F), 0.25F, 0.25F, 10, 4.0F, true, true);

			if (detail > 0) {
				b.colour(TRIM);

				for (float z : new float[] {-4.35F, -1.95F, 0.60F}) {
					b.can(new Vector3f(side * 1.80F, 0.62F, z), new Vector3f(0.0F, 0.0F, 0.32F), 0.31F, 0.31F, 10, 4.0F, true, true);
				}
			}

			b.push().translate(side * 1.80, 0.62, 0.0).rotateZ(-side * (16.0F + 112.0F * fly));
			fin(b, 7.0F, 0.14F, detail);
			// (A light at its tip: red to port, white to starboard.)
			b.layer(Layer.GLOW).fullBright().fit(WHITE).colour(Mth.sin(seconds * 3.0F) > -0.3F ? side > 0 ? 0xF2F7FF : 0xFF5038 : 0x403838);
			b.box(-0.05, 6.98, -3.9, 0.05, 7.06, -3.5);
			b.layer(Layer.SOLID).worldLight();
			b.pop();
		}
	}

	/** A fin that stands up from y 0: thickest along its spar, thin at both edges; its front edge and a band across it dark. */
	private static void fin(MeshBuilder b, float high, float thick, int detail) {
		// Heights as parts of the whole: front, spar, back along z at each.
		float[][] ribs = {{0.0F, 1.25F, -1.5F, -4.3F}, {0.17F, 0.85F, -1.7F, -4.65F}, {0.62F, -1.15F, -2.75F, -4.72F}, {0.68F, -1.45F, -2.9F, -4.72F}, {1.0F, -2.9F, -3.6F, -4.55F}};

		for (int r = 0; r + 1 < ribs.length; r++) {
			float[] p = ribs[r];
			float[] q = ribs[r + 1];
			float y0 = p[0] * high;
			float y1 = q[0] * high;
			float w0 = thick * (1.0F - 0.55F * p[0]);
			float w1 = thick * (1.0F - 0.55F * q[0]);

			for (int side = -1; side <= 1; side += 2) {
				Vector3f out = new Vector3f(side, 0.0F, 0.0F);
				Vector3f f0 = new Vector3f(side * w0 * 0.35F, y0, p[1]);
				Vector3f f1 = new Vector3f(side * w1 * 0.35F, y1, q[1]);
				Vector3f e0 = new Vector3f(side * w0 * 0.52F, y0, p[1] - 0.30F);
				Vector3f e1 = new Vector3f(side * w1 * 0.52F, y1, q[1] - 0.24F);
				Vector3f s0 = new Vector3f(side * w0, y0, p[2]);
				Vector3f s1 = new Vector3f(side * w1, y1, q[2]);
				Vector3f b0 = new Vector3f(side * w0 * 0.4F, y0, p[3]);
				Vector3f b1 = new Vector3f(side * w1 * 0.4F, y1, q[3]);
				b.fit(WHITE).colour(TRIM).polyFacing(List.of(f0, f1, e1, e0), out);
				boolean band = r == 2;

				if (band) {
					b.fit(WHITE).colour(BAND);
				} else {
					b.tile(ShipsTiles.WEDGE_PLATE, PLATES).colour(HULL);
				}

				b.polyFacing(List.of(e0, e1, s1, s0), out);

				if (!band) {
					b.colour(0xDCE3E7);
				}

				b.polyFacing(List.of(s0, s1, b1, b0), out);
			}

			b.fit(WHITE).colour(TRIM).polyFacing(List.of(new Vector3f(-w0 * 0.35F, y0, p[1]), new Vector3f(-w1 * 0.35F, y1, q[1]), new Vector3f(w1 * 0.35F, y1, q[1]), new Vector3f(w0 * 0.35F, y0, p[1])),
					new Vector3f(0.0F, 0.3F, 1.0F));
			b.polyFacing(List.of(new Vector3f(-w0 * 0.4F, y0, p[3]), new Vector3f(-w1 * 0.4F, y1, q[3]), new Vector3f(w1 * 0.4F, y1, q[3]), new Vector3f(w0 * 0.4F, y0, p[3])), new Vector3f(0.0F, 0.0F, -1.0F));
		}

		float[] top = ribs[ribs.length - 1];
		float w = thick * 0.45F;
		b.fit(WHITE).colour(TRIM).polyFacing(List.of(new Vector3f(-w * 0.35F, high, top[1]), new Vector3f(w * 0.35F, high, top[1]), new Vector3f(w, high, top[2]), new Vector3f(w * 0.4F, high, top[3]), new Vector3f(-w * 0.4F, high, top[3]),
				new Vector3f(-w, high, top[2])), new Vector3f(0.0F, 1.0F, 0.0F));

		if (detail > 1) {
			// Flaps at its back edge.
			for (int side = -1; side <= 1; side += 2) {
				b.fit(WHITE).colour(0xB4BEC5);
				b.box(side > 0 ? 0.03 : -0.10, high * 0.22, -4.62, side > 0 ? 0.10 : -0.03, high * 0.40, -3.95).box(side > 0 ? 0.03 : -0.10, high * 0.42, -4.62, side > 0 ? 0.10 : -0.03, high * 0.60, -3.95);
			}
		}
	}

	// --- Engines, legs --------------------------------------------------------------------------------------------

	private static void engines(MeshBuilder b, float legs, float power, int detail, float seconds) {
		float flicker = 0.94F + 0.06F * Mth.sin(seconds * 33.0F);

		for (int i = -1; i <= 1; i++) {
			float x = i * 0.86F;
			float w = i == 0 ? 0.38F : 0.34F;
			b.layer(Layer.SOLID).worldLight().fit(WHITE).colour(TRIM);
			// A nozzle: four walls round its fire.
			b.box(x - w, 0.52, -4.95, x + w, 0.62, -4.68).box(x - w, -0.56, -4.95, x + w, -0.46, -4.68).box(x - w, -0.46, -4.95, x - w + 0.08, 0.52, -4.68).box(x + w - 0.08, -0.46, -4.95, x + w, 0.52, -4.68);
			b.layer(Layer.GLOW).fullBright().colour(Speeder.shade(0xBFDCFF, 0.10F + 0.90F * power * flicker));
			b.box(x - w + 0.08, -0.46, -4.78, x + w - 0.08, 0.52, -4.76, MeshBuilder.NORTH);

			if (detail > 0) {
				b.layer(Layer.SOLID).worldLight().colour(DARK);

				for (int k = 0; k < 3; k++) {
					double y = -0.24 + k * 0.25;
					b.box(x - w + 0.08, y, -4.90, x + w - 0.08, y + 0.05, -4.80);
				}
			}

			if (power > 0.35F) {
				float l = 1.0F + 2.4F * power;
				b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(EffectsTiles.STREAK).colour(Speeder.shade(0x6FA8FF, 0.75F * (power - 0.35F) * flicker));
				b.quad(new Vector3f(x - w, 0.03F, -4.9F), new Vector3f(x + w, 0.03F, -4.9F), new Vector3f(x + w, 0.03F, -4.9F - l), new Vector3f(x - w, 0.03F, -4.9F - l), 0, 0, 1, 1, new Vector3f(0.0F, 1.0F, 0.0F));
				b.quad(new Vector3f(x, 0.5F, -4.9F), new Vector3f(x, -0.44F, -4.9F), new Vector3f(x, -0.44F, -4.9F - l), new Vector3f(x, 0.5F, -4.9F - l), 0, 0, 1, 1, new Vector3f(1.0F, 0.0F, 0.0F));
				b.twoSided(false);
			}
		}

		if (power > 0.05F) {
			Loft.halo(b, 0.0F, 0.05F, -5.1F, 2.2F, Speeder.shade(0x5A90E0, 0.55F * power * flicker));
		}

		// What lifts it: four round jets in the belly, lit as long as its legs are out.
		for (float[] j : new float[][] {{-0.72F, -0.1F}, {0.72F, -0.1F}, {-0.72F, -3.1F}, {0.72F, -3.1F}}) {
			b.layer(Layer.SOLID).worldLight().fit(WHITE).colour(BAND).can(new Vector3f(j[0], -1.42F, j[1]), new Vector3f(0.0F, 0.16F, 0.0F), 0.30F, 0.34F, 10, 2.0F, false, false);
			b.layer(Layer.GLOW).fullBright().colour(Speeder.shade(0xBFDCFF, 0.08F + 0.92F * power * legs * flicker));
			b.can(new Vector3f(j[0], -1.39F, j[1]), new Vector3f(0.0F, 0.02F, 0.0F), 0.27F, 0.27F, 10, 1.0F, true, false);

			if (power * legs > 0.15F) {
				Loft.halo(b, j[0], -1.6F, j[1], 0.9F, Speeder.shade(0x5A90E0, 0.5F * power * legs * flicker));
			}
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	private static void legs(MeshBuilder b, float legs) {
		// (The belly lies over the ground by so much; drawn in, they end in it.)
		float foot = -HIGH + (1.0F - legs) * 1.9F;

		for (float[] l : new float[][] {{-1.0F, 0.75F}, {1.0F, 0.75F}, {-1.15F, -3.75F}, {1.15F, -3.75F}}) {
			float side = Math.signum(l[0]);
			float x = l[0] + side * 0.18F * legs;
			b.fit(WHITE).colour(BAND).box(l[0] - 0.26, -1.5, l[1] - 0.34, l[0] + 0.26, -1.0, l[1] + 0.34);
			b.colour(TRIM).pipe(0.15F, 8, l[0], -1.3F, l[1], x, Math.max(foot + 0.3F, -2.5F), l[1]);
			b.colour(0xC9D2D8).pipe(0.09F, 8, l[0], -1.5F, l[1], x, foot + 0.16F, l[1]);
			b.colour(DARK).pipe(0.05F, 5, l[0] * 0.8F, -1.25F, l[1] - 0.5F, x, foot + 0.55F, l[1]);
			b.colour(BAND).box(x - 0.34, foot, l[1] - 0.52, x + 0.34, foot + 0.10, l[1] + 0.52);
			b.colour(TRIM).box(x - 0.20, foot + 0.10, l[1] - 0.26, x + 0.20, foot + 0.20, l[1] + 0.26);
		}
	}

	// --- The way in ------------------------------------------------------------------------------------------------

	/** What one sees through the open belly: a small lit hold, its floor ends where the ramp hangs. */
	private static void hold(MeshBuilder b) {
		float z0 = HINGE - 1.9F;
		float z1 = 4.25F;
		float x = HALF + 0.06F;
		b.tile(ShipsTiles.STATION, 2.0F).colour(0xC8D0D4).fixedLight(13, 0);
		b.polyFacing(List.of(new Vector3f(-x, FLOOR, z0), new Vector3f(-x, 0.68F, z0), new Vector3f(-x, 0.68F, z1), new Vector3f(-x, FLOOR, z1)), new Vector3f(1.0F, 0.0F, 0.0F));
		b.polyFacing(List.of(new Vector3f(x, FLOOR, z0), new Vector3f(x, 0.68F, z0), new Vector3f(x, 0.68F, z1), new Vector3f(x, FLOOR, z1)), new Vector3f(-1.0F, 0.0F, 0.0F));
		b.fit(WHITE).colour(0x6E7A82);
		b.polyFacing(List.of(new Vector3f(-x, 0.68F, z0), new Vector3f(x, 0.68F, z0), new Vector3f(x, 0.68F, z1), new Vector3f(-x, 0.68F, z1)), new Vector3f(0.0F, -1.0F, 0.0F));
		b.polyFacing(List.of(new Vector3f(-x, FLOOR, z1), new Vector3f(x, FLOOR, z1), new Vector3f(x, 0.68F, z1), new Vector3f(-x, 0.68F, z1)), new Vector3f(0.0F, 0.0F, -1.0F));
		b.colour(0x8D989F).polyFacing(List.of(new Vector3f(-x, FLOOR, z0), new Vector3f(x, FLOOR, z0), new Vector3f(x, 0.68F, z0), new Vector3f(-x, 0.68F, z0)), new Vector3f(0.0F, 0.0F, 1.0F));
		b.colour(0x59656E).polyFacing(List.of(new Vector3f(-x, FLOOR, z0), new Vector3f(x, FLOOR, z0), new Vector3f(x, FLOOR, HINGE), new Vector3f(-x, FLOOR, HINGE)), new Vector3f(0.0F, 1.0F, 0.0F));
		// The door to the front of the ship, and lamps along both edges of the ceiling.
		b.colour(DARK).box(-0.42, FLOOR, z0 + 0.01, 0.42, 0.5, z0 + 0.06);
		b.layer(Layer.GLOW).fullBright().colour(0xFFE2B4);

		for (int side = -1; side <= 1; side += 2) {
			b.box(side * 0.56 - 0.05, 0.60, z0 + 0.2, side * 0.56 + 0.05, 0.66, z1 - 0.2);
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** Turns down out of the belly, and its second leaf slides on to the ground. */
	private static void ramp(MeshBuilder b, float ramp, int detail) {
		float down = Mth.clamp(ramp / 0.7F, 0.0F, 1.0F);
		down = down * down * (3.0F - 2.0F * down);
		float out = Mth.clamp((ramp - 0.35F) / 0.65F, 0.0F, 1.0F);
		out = out * out * (3.0F - 2.0F * out);
		b.push().translate(0.0, FLOOR, HINGE).rotateX(31.0F * down);
		b.tile(ShipsTiles.WEDGE_PLATE, PLATES).colour(TRIM).box(-HALF, -0.10, 0.0, HALF, -0.02, LEAF);

		if (ramp > 0.01F) {
			b.push().translate(0.0, -0.09, 1.78 * out);
			b.fit(WHITE).colour(0x9BA6AE).box(-HALF + 0.07, -0.08, 0.05, HALF - 0.07, -0.01, LEAF);
			cleats(b, HALF - 0.14F, -0.01F, 0.25F, LEAF, detail);
			b.pop();
			b.fit(WHITE).colour(0x4B565E).box(-HALF + 0.07, -0.02, 0.05, HALF - 0.07, 0.0, LEAF - 0.05);
			cleats(b, HALF - 0.14F, 0.0F, 0.2F, LEAF - 0.1F, detail);

			for (int side = -1; side <= 1; side += 2) {
				double x = side * (HALF - 0.035);
				b.fit(WHITE).colour(TRIM).box(x - 0.035, -0.02, 0.0, x + 0.035, 0.07, LEAF);
				b.layer(Layer.GLOW).fullBright().colour(Speeder.shade(0xFFD9A0, 0.35F + 0.65F * down));
				b.box(x - side * 0.045 - 0.012, 0.015, 0.1, x - side * 0.045 + 0.012, 0.05, LEAF - 0.1);
				b.layer(Layer.SOLID).worldLight();
			}
		}

		b.pop();

		if (ramp > 0.01F) {
			// Two pistons hold it.
			double angle = Math.toRadians(31.0F * down);
			float reach = 1.5F;
			float y = FLOOR - (float) Math.sin(angle) * reach;
			float z = HINGE + (float) Math.cos(angle) * reach;

			for (int side = -1; side <= 1; side += 2) {
				b.fit(WHITE).colour(0xC9D2D8).pipe(0.035F, 6, side * (HALF + 0.02F), -0.55F, HINGE + 1.95F, side * (HALF + 0.02F), y, z);
			}
		}

		b.white();
	}

	private static void cleats(MeshBuilder b, float half, float y, float from, float to, int detail) {
		if (detail < 1) {
			return;
		}

		b.fit(WHITE).colour(0x77838B);

		for (float z = from; z < to; z += 0.3F) {
			b.box(-half, y, z, half, y + 0.025, z + 0.06);
		}
	}
}
