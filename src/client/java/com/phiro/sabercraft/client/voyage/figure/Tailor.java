package com.phiro.sabercraft.client.voyage.figure;

import java.util.Arrays;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;

/**
 * Phase 34: makes a {@link FigureModel} out of simple shapes, each fastened to a bone: boxes, blocks
 * that narrow, and rings joined into tubes whose corners may hang on different bones (a sleeve that
 * bends at the elbow, a skirt between two legs).
 *
 * <p>The trunk's bones (hips, belly, chest, skirt, cape, scarf) are written in one space: y from the
 * hip joints up, z ahead. The head's from the chin's height, limbs' from their joint downwards, a
 * hand's and a held thing's from the middle of the fist (y towards the thumb, z towards the
 * fingers; a rod held runs along y).
 */
final class Tailor {
	static final int TOP = MeshBuilder.UP;
	static final int BOTTOM = MeshBuilder.DOWN;
	static final int FRONT = MeshBuilder.SOUTH;
	static final int BACK = MeshBuilder.NORTH;
	static final int LEFT = MeshBuilder.EAST;
	static final int RIGHT = MeshBuilder.WEST;
	static final int ALL = MeshBuilder.ALL;
	static final int SIDES = FRONT | BACK | LEFT | RIGHT;

	final Build b;
	private final float[] restX = new float[Rig.COUNT];
	private final float[] restY = new float[Rig.COUNT];
	private final float[] restZ = new float[Rig.COUNT];

	// The quads.
	private int count;
	private byte[] bones = new byte[1024];
	private float[] places = new float[3072];
	private float[] uvs = new float[2048];
	private int[] colours = new int[1024];
	private byte[] layers = new byte[256];
	private boolean[] brights = new boolean[256];
	private byte[] anims = new byte[256];
	private byte[] shown = new byte[256];
	private byte[] masks = new byte[256];

	// The needle.
	private int bone;
	private int tile = InteriorAtlas.WHITE;
	private float u0;
	private float v0;
	private float u1 = 1.0F;
	private float v1 = 1.0F;
	/** Blocks a tile covers (0: once over each face). */
	private float cloth;
	private int offset;
	private int colour = 0xFFFFFFFF;
	private MeshBuilder.Layer layer = MeshBuilder.Layer.SOLID;
	private boolean bright;
	private int anim;
	private int show;
	private int mask = 7;
	private boolean mirror;

	Tailor(Build b) {
		this.b = b;
		float t = b.torso;
		float knee = b.leg * 0.47F;
		this.rest(Rig.PELVIS, 0.0F, 0.0F);
		this.rest(Rig.BELLY, t * 0.12F, 0.0F);
		this.rest(Rig.CHEST, t * 0.42F, 0.0F);
		this.rest(Rig.SKIRT_F, t * 0.1F, 0.0F);
		this.rest(Rig.SKIRT_B, t * 0.1F, 0.0F);
		this.rest(Rig.FLAP_R, t * 0.1F, 0.0F);
		this.rest(Rig.FLAP_L, t * 0.1F, 0.0F);
		this.rest(Rig.HEM_F, -knee, 0.0F);
		this.rest(Rig.HEM_B, -knee, 0.0F);
		this.rest(Rig.TAIL_R, -knee, 0.0F);
		this.rest(Rig.TAIL_L, -knee, 0.0F);
		this.rest(Rig.CAPE1, t * 0.98F, -b.chestD - 0.012F);
		this.rest(Rig.CAPE2, t * 0.48F, -b.chestD - 0.012F);
		this.rest(Rig.CAPE3, t * -0.02F, -b.chestD - 0.012F);
		this.rest(Rig.SCARF1, t * 0.97F, 0.0F);
		this.rest(Rig.SCARF2, t * 0.65F, 0.0F);
		this.rest(Rig.DANGLE, t * 0.08F, 0.0F);
		// (Hair: from the chin's height, as the head.)
		this.rest(Rig.HAIR1, b.headH * 0.5F, -b.headD);
		this.rest(Rig.HAIR2, b.headH * -0.12F, -b.headD);
		// (Brows: from the middle of the brow.)
	}

	private void rest(int bone, float y, float z) {
		this.rest(bone, 0.0F, y, z);
	}

	/** Where a bone begins in the space its pieces are written in. */
	Tailor rest(int bone, float x, float y, float z) {
		this.restX[bone] = x;
		this.restY[bone] = y;
		this.restZ[bone] = z;
		return this;
	}

	// --- The needle --------------------------------------------------------------------------------------

	Tailor on(int bone) {
		this.bone = bone;
		return this;
	}

	/** The whole tile over each face. */
	Tailor tile(int tile) {
		return this.part(tile, 0.0F, 0.0F, 1.0F, 1.0F);
	}

	/** A part of the tile over each face. */
	Tailor part(int tile, float u0, float v0, float u1, float v1) {
		this.tile = tile;
		this.u0 = u0;
		this.v0 = v0;
		this.u1 = u1;
		this.v1 = v1;
		this.cloth = 0.0F;
		return this;
	}

	/** A cell of 16 pixels of a sheet of small things. */
	Tailor cell(int tile, int column, int row) {
		return this.part(tile, column * 0.25F + 0.004F, row * 0.25F + 0.004F, column * 0.25F + 0.246F, row * 0.25F + 0.246F);
	}

	/** The tile at its own size (so fine on every piece), a different part of it each time. */
	Tailor cloth(int tile) {
		return this.cloth(tile, 0.5F);
	}

	Tailor cloth(int tile, float blocks) {
		this.part(tile, 0.0F, 0.0F, 1.0F, 1.0F);
		this.cloth = blocks;
		return this;
	}

	Tailor plain() {
		return this.tile(InteriorAtlas.WHITE);
	}

	Tailor tint(int rgb) {
		this.colour = 0xFF000000 | rgb;
		return this;
	}

	Tailor tintAlpha(int argb) {
		this.colour = argb;
		return this;
	}

	Tailor white() {
		return this.tint(0xFFFFFF);
	}

	/** Shining (its alpha is its brightness), its light wavering as {@code anim} says. */
	Tailor glow(int anim) {
		this.layer = MeshBuilder.Layer.GLOW;
		this.bright = true;
		this.anim = anim;
		return this;
	}

	Tailor holo(int anim) {
		this.glow(anim);
		this.layer = MeshBuilder.Layer.HOLO;
		return this;
	}

	Tailor solid() {
		this.layer = MeshBuilder.Layer.SOLID;
		this.bright = false;
		this.anim = 0;
		return this;
	}

	/** For who is near only; at some distance too; far off too; only far off; at some distance and far off. */
	Tailor near() {
		this.mask = 4;
		return this;
	}

	Tailor mid() {
		this.mask = 6;
		return this;
	}

	Tailor all() {
		this.mask = 7;
		return this;
	}

	Tailor far() {
		this.mask = 1;
		return this;
	}

	Tailor notNear() {
		this.mask = 3;
		return this;
	}

	/** Shown only sometimes (see {@link FigureModel}). */
	Tailor when(int group) {
		this.show = group;
		return this;
	}

	/** Pictures of the next pieces the other way round. */
	Tailor mirror(boolean mirror) {
		this.mirror = mirror;
		return this;
	}

	int quads() {
		return this.count;
	}

	// --- Shapes --------------------------------------------------------------------------------------------

	/** Four corners, each on its bone: top left, bottom left, bottom right, top right as seen from the front. */
	void quad(int ba, float ax, float ay, float az, int bb, float bx, float by, float bz, int bc, float cx, float cy, float cz, int bd, float dx, float dy,
			float dz, float ka, float kb) {
		if (this.count == this.layers.length) {
			int n = this.count * 2;
			this.bones = Arrays.copyOf(this.bones, n * 4);
			this.places = Arrays.copyOf(this.places, n * 12);
			this.uvs = Arrays.copyOf(this.uvs, n * 8);
			this.colours = Arrays.copyOf(this.colours, n * 4);
			this.layers = Arrays.copyOf(this.layers, n);
			this.brights = Arrays.copyOf(this.brights, n);
			this.anims = Arrays.copyOf(this.anims, n);
			this.shown = Arrays.copyOf(this.shown, n);
			this.masks = Arrays.copyOf(this.masks, n);
		}

		int q = this.count++;
		this.corner(q * 4, ba, ax, ay, az);
		this.corner(q * 4 + 1, bb, bx, by, bz);
		this.corner(q * 4 + 2, bc, cx, cy, cz);
		this.corner(q * 4 + 3, bd, dx, dy, dz);
		float ua = this.u0;
		float va = this.v0;
		float ub = this.u1;
		float vb = this.v1;

		if (this.cloth > 0.0F) {
			float w = Math.min(1.0F, length(dx - ax, dy - ay, dz - az) / this.cloth);
			float h = Math.min(1.0F, length(bx - ax, by - ay, bz - az) / this.cloth);
			this.offset = this.offset * 31 + 17 & 0xFFFF;
			ua = (this.offset % 97) / 97.0F * (1.0F - w);
			va = (this.offset % 89) / 89.0F * (1.0F - h);
			ub = ua + w;
			vb = va + h;
		}

		if (this.mirror) {
			float s = ua;
			ua = ub;
			ub = s;
		}

		int u = q * 8;
		this.uvs[u] = MeshBuilder.atlasU(this.tile, ua);
		this.uvs[u + 1] = MeshBuilder.atlasV(this.tile, va);
		this.uvs[u + 2] = this.uvs[u];
		this.uvs[u + 3] = MeshBuilder.atlasV(this.tile, vb);
		this.uvs[u + 4] = MeshBuilder.atlasU(this.tile, ub);
		this.uvs[u + 5] = this.uvs[u + 3];
		this.uvs[u + 6] = this.uvs[u + 4];
		this.uvs[u + 7] = this.uvs[u + 1];
		this.colours[q * 4] = shade(this.colour, ka);
		this.colours[q * 4 + 1] = shade(this.colour, kb);
		this.colours[q * 4 + 2] = this.colours[q * 4 + 1];
		this.colours[q * 4 + 3] = this.colours[q * 4];
		this.layers[q] = (byte) this.layer.ordinal();
		this.brights[q] = this.bright;
		this.anims[q] = (byte) this.anim;
		this.shown[q] = (byte) this.show;
		this.masks[q] = (byte) this.mask;
	}

	private void corner(int at, int bone, float x, float y, float z) {
		this.bones[at] = (byte) bone;
		this.places[at * 3] = x - this.restX[bone];
		this.places[at * 3 + 1] = y - this.restY[bone];
		this.places[at * 3 + 2] = z - this.restZ[bone];
	}

	private static float length(float x, float y, float z) {
		return (float) Math.sqrt(x * x + y * y + z * z);
	}

	static int shade(int argb, float k) {
		if (k == 1.0F) {
			return argb;
		}

		int r = Math.min(255, Math.round((argb >> 16 & 255) * k));
		int g = Math.min(255, Math.round((argb >> 8 & 255) * k));
		int b = Math.min(255, Math.round((argb & 255) * k));
		return argb & 0xFF000000 | r << 16 | g << 8 | b;
	}

	/** A box between two corners. */
	Tailor box(double x0, double y0, double z0, double x1, double y1, double z1) {
		return this.box(x0, y0, z0, x1, y1, z1, ALL);
	}

	Tailor box(double x0, double y0, double z0, double x1, double y1, double z1, int faces) {
		return this.block(x0, y0, z0, x1, y1, z1, 0.0, 0.0, 0.0, 0.0, faces);
	}

	/** A box whose top is drawn in by {@code tx}, {@code tz} at each side, its bottom by {@code bx}, {@code bz}. */
	Tailor block(double x0, double y0, double z0, double x1, double y1, double z1, double tx, double tz, double bx, double bz, int faces) {
		float[] top = {(float) (Math.min(x0, x1) + tx), (float) Math.max(y0, y1), (float) (Math.min(z0, z1) + tz), (float) (Math.max(x0, x1) - tx),
				(float) (Math.max(z0, z1) - tz)};
		float[] low = {(float) (Math.min(x0, x1) + bx), (float) Math.min(y0, y1), (float) (Math.min(z0, z1) + bz), (float) (Math.max(x0, x1) - bx),
				(float) (Math.max(z0, z1) - bz)};
		int o = this.bone;
		this.ring(o, o, top, o, o, low, 1.0F, 1.0F, faces);
		return this;
	}

	/** Joins two level rings (x0, y, z0, x1, z1), the corners ahead and those behind on their bones. */
	private void ring(int tf, int tb, float[] t, int lf, int lb, float[] l, float kt, float kl, int faces) {
		if ((faces & FRONT) != 0) {
			this.quad(tf, t[0], t[1], t[4], lf, l[0], l[1], l[4], lf, l[3], l[1], l[4], tf, t[3], t[1], t[4], kt, kl);
		}

		if ((faces & BACK) != 0) {
			this.quad(tb, t[3], t[1], t[2], lb, l[3], l[1], l[2], lb, l[0], l[1], l[2], tb, t[0], t[1], t[2], kt, kl);
		}

		if ((faces & LEFT) != 0) {
			this.quad(tf, t[3], t[1], t[4], lf, l[3], l[1], l[4], lb, l[3], l[1], l[2], tb, t[3], t[1], t[2], kt, kl);
		}

		if ((faces & RIGHT) != 0) {
			this.quad(tb, t[0], t[1], t[2], lb, l[0], l[1], l[2], lf, l[0], l[1], l[4], tf, t[0], t[1], t[4], kt, kl);
		}

		if ((faces & TOP) != 0) {
			this.quad(tb, t[0], t[1], t[2], tf, t[0], t[1], t[4], tf, t[3], t[1], t[4], tb, t[3], t[1], t[2], kt, kt);
		}

		if ((faces & BOTTOM) != 0) {
			this.quad(lf, l[0], l[1], l[4], lb, l[0], l[1], l[2], lb, l[3], l[1], l[2], lf, l[3], l[1], l[4], kl * 0.8F, kl * 0.8F);
		}
	}

	/** A level ring of a tube: the bones its front and its back hang on, its height, its extent, how light it is. */
	record Ring(int front, int back, float x0, float y, float z0, float x1, float z1, float shade) {
		float[] at() {
			return new float[] {this.x0, this.y, this.z0, this.x1, this.z1};
		}
	}

	static Ring ring(int bone, double y, double half, double back, double front) {
		return new Ring(bone, bone, (float) -half, (float) y, (float) back, (float) half, (float) front, 1.0F);
	}

	static Ring ring(int front, int back, double x0, double y, double z0, double x1, double z1, double shade) {
		return new Ring(front, back, (float) x0, (float) y, (float) z0, (float) x1, (float) z1, (float) shade);
	}

	/**
	 * A tube down through the rings: only {@code faces} of them (its top at the first, its bottom at the last).
	 * The tile's height runs over the whole tube.
	 */
	Tailor tube(int faces, Ring... rings) {
		float all = 0.0F;
		float[] length = new float[rings.length];

		for (int i = 1; i < rings.length; i++) {
			// (Rings on different bones of a limb each start at their own joint.)
			float dy = Math.abs(this.height(rings[i - 1]) - this.height(rings[i]));
			length[i] = Math.max(1.0E-3F, dy);
			all += length[i];
		}

		float v = this.v0;
		float whole = this.v1 - this.v0;
		float from = this.v0;
		float to = this.v1;

		for (int i = 1; i < rings.length; i++) {
			Ring a = rings[i - 1];
			Ring c = rings[i];
			int of = faces & SIDES | (i == 1 ? faces & TOP : 0) | (i == rings.length - 1 ? faces & BOTTOM : 0);

			if (this.cloth == 0.0F) {
				this.v0 = v;
				v += whole * length[i] / all;
				this.v1 = v;
			}

			this.ring(a.front, a.back, a.at(), c.front, c.back, c.at(), a.shade, c.shade, of);
		}

		this.v0 = from;
		this.v1 = to;
		return this;
	}

	/** The height of a ring for the share of the tile it gets: limbs are counted from the shoulder or the hip down. */
	private float height(Ring r) {
		return switch (r.front) {
			case Rig.ELBOW_R, Rig.ELBOW_L, Rig.FORE_R, Rig.FORE_L -> r.y - this.b.upper;
			case Rig.KNEE_R, Rig.KNEE_L, Rig.SHIN_R, Rig.SHIN_L -> r.y - this.b.leg * 0.45F;
			case Rig.FOOT_R, Rig.FOOT_L -> r.y - this.b.leg * 0.9F;
			default -> r.y;
		};
	}

	/** A flat piece facing ahead or back (both sides if {@code both}), from (x0, y1) down to (x1, y0) at z. */
	Tailor sheet(double x0, double y0, double x1, double y1, double z, boolean front, boolean both) {
		float a = (float) x0;
		float c = (float) x1;
		float y = (float) y1;
		float l = (float) y0;
		float d = (float) z;
		int o = this.bone;

		if (front || both) {
			this.quad(o, a, y, d, o, a, l, d, o, c, l, d, o, c, y, d, 1.0F, 1.0F);
		}

		if (!front || both) {
			float e = both ? d - 0.002F : d;
			this.quad(o, c, y, e, o, c, l, e, o, a, l, e, o, a, y, e, both ? 0.8F : 1.0F, both ? 0.8F : 1.0F);
		}

		return this;
	}

	/** A cloth sheet hanging over several bones, seen from both sides: widths and depths at each height. */
	Tailor drape(int front, float[][] rows, int... bones) {
		float v = this.v0;
		float all = this.v1 - this.v0;
		float from = this.v0;
		float to = this.v1;

		for (int i = 1; i < rows.length; i++) {
			float[] a = rows[i - 1];
			float[] c = rows[i];
			int p = bones[i - 1];
			int q = bones[i];

			if (this.cloth == 0.0F) {
				this.v0 = v;
				v = from + all * i / (rows.length - 1);
				this.v1 = v;
			}

			// (y, half width, z)
			if (front >= 0) {
				this.quad(p, -a[1], a[0], a[2], q, -c[1], c[0], c[2], q, c[1], c[0], c[2], p, a[1], a[0], a[2], front == 0 ? 0.72F : 1.0F, front == 0 ? 0.72F : 1.0F);
			}

			if (front <= 0) {
				this.quad(p, a[1], a[0], a[2] - 0.004F, q, c[1], c[0], c[2] - 0.004F, q, -c[1], c[0], c[2] - 0.004F, p, -a[1], a[0], a[2] - 0.004F, 1.0F, 1.0F);
			}
		}

		this.v0 = from;
		this.v1 = to;
		return this;
	}

	/** An upright round thing: {@code n} sides, from y0 (radius r0) to y1 (radius r1) round (x, z), with its top and bottom if asked. */
	Tailor round(double x, double y0, double z, double r0, double y1, double r1, int n, boolean top, boolean bottom) {
		int o = this.bone;
		float ua = this.u0;
		float ub = this.u1;

		for (int i = 0; i < n; i++) {
			double a = Math.PI * 2.0 * (i + 0.5) / n;
			double c = Math.PI * 2.0 * (i + 1.5) / n;
			float ax = (float) Math.sin(a);
			float az = (float) Math.cos(a);
			float cx = (float) Math.sin(c);
			float cz = (float) Math.cos(c);
			float px = (float) x;
			float pz = (float) z;
			float lo = (float) y0;
			float hi = (float) y1;
			float r = (float) r0;
			float s = (float) r1;

			if (this.cloth == 0.0F) {
				this.u0 = ua + (ub - ua) * i / n;
				this.u1 = ua + (ub - ua) * (i + 1) / n;
			}

			this.quad(o, px + ax * s, hi, pz + az * s, o, px + ax * r, lo, pz + az * r, o, px + cx * r, lo, pz + cz * r, o, px + cx * s, hi, pz + cz * s, 1.0F, 1.0F);
			this.u0 = ua;
			this.u1 = ub;

			if (top && i % 2 == 0) {
				float ex = (float) Math.sin(Math.PI * 2.0 * (i + 2.5) / n);
				float ez = (float) Math.cos(Math.PI * 2.0 * (i + 2.5) / n);
				this.quad(o, px, hi, pz, o, px + ax * s, hi, pz + az * s, o, px + cx * s, hi, pz + cz * s, o, px + ex * s, hi, pz + ez * s, 1.0F, 1.0F);
			}

			if (bottom && i % 2 == 0) {
				float ex = (float) Math.sin(Math.PI * 2.0 * (i + 2.5) / n);
				float ez = (float) Math.cos(Math.PI * 2.0 * (i + 2.5) / n);
				this.quad(o, px, lo, pz, o, px + ex * r, lo, pz + ez * r, o, px + cx * r, lo, pz + cz * r, o, px + ax * r, lo, pz + az * r, 0.8F, 0.8F);
			}
		}

		return this;
	}

	/** A bar from one point to another, {@code half} thick, as four long sides and its ends. */
	Tailor bar(double ax, double ay, double az, double bx, double by, double bz, double half) {
		return this.bar(ax, ay, az, bx, by, bz, half, half);
	}

	Tailor bar(double ax, double ay, double az, double bx, double by, double bz, double ha, double hb) {
		double dx = bx - ax;
		double dy = by - ay;
		double dz = bz - az;
		double l = Math.max(1.0E-6, Math.sqrt(dx * dx + dy * dy + dz * dz));
		dx /= l;
		dy /= l;
		dz /= l;
		// Two directions across it.
		double sx = Math.abs(dy) < 0.9 ? -dz : 1.0;
		double sy = 0.0;
		double sz = Math.abs(dy) < 0.9 ? dx : 0.0;
		double dot = sx * dx + sy * dy + sz * dz;
		sx -= dot * dx;
		sy -= dot * dy;
		sz -= dot * dz;
		double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
		sx /= sl;
		sy /= sl;
		sz /= sl;
		double tx = dy * sz - dz * sy;
		double ty = dz * sx - dx * sz;
		double tz = dx * sy - dy * sx;
		float[][] a = new float[4][];
		float[][] b = new float[4][];

		for (int i = 0; i < 4; i++) {
			double p = i == 0 || i == 3 ? -1.0 : 1.0;
			double q = i < 2 ? -1.0 : 1.0;
			a[i] = new float[] {(float) (ax + (sx * p + tx * q) * ha), (float) (ay + (sy * p + ty * q) * ha), (float) (az + (sz * p + tz * q) * ha)};
			b[i] = new float[] {(float) (bx + (sx * p + tx * q) * hb), (float) (by + (sy * p + ty * q) * hb), (float) (bz + (sz * p + tz * q) * hb)};
		}

		for (int i = 0; i < 4; i++) {
			float[] p = a[i];
			float[] q = a[(i + 1) % 4];
			float[] r = b[(i + 1) % 4];
			float[] s = b[i];
			this.free(s, p, q, r);
		}

		this.free(b[0], b[1], b[2], b[3]);
		this.free(a[3], a[2], a[1], a[0]);
		return this;
	}

	/** Four corners on the bone at hand (top left, bottom left, bottom right, top right from the front). */
	Tailor free(float[] a, float[] b, float[] c, float[] d) {
		int o = this.bone;
		this.quad(o, a[0], a[1], a[2], o, b[0], b[1], b[2], o, c[0], c[1], c[2], o, d[0], d[1], d[2], 1.0F, 1.0F);
		return this;
	}

	/** Turns everything made since {@code from} quads about a line through (x, y, z) along x, y or z (0, 1, 2), in its bones' own space. */
	Tailor turn(int from, int axis, float degrees, double x, double y, double z) {
		double c = Math.cos(Math.toRadians(degrees));
		double s = Math.sin(Math.toRadians(degrees));

		for (int i = from * 4; i < this.count * 4; i++) {
			int bone = this.bones[i];
			double[] p = {this.places[i * 3] + this.restX[bone] - x, this.places[i * 3 + 1] + this.restY[bone] - y, this.places[i * 3 + 2] + this.restZ[bone] - z};
			int a = (axis + 1) % 3;
			int b = (axis + 2) % 3;
			double pa = p[a] * c - p[b] * s;
			double pb = p[a] * s + p[b] * c;
			p[a] = pa;
			p[b] = pb;
			this.places[i * 3] = (float) (p[0] + x) - this.restX[bone];
			this.places[i * 3 + 1] = (float) (p[1] + y) - this.restY[bone];
			this.places[i * 3 + 2] = (float) (p[2] + z) - this.restZ[bone];
		}

		return this;
	}

	/** Takes the first {@code n} quads made since {@code from} away again. */
	Tailor drop(int from, int n) {
		int left = this.count - from - n;
		System.arraycopy(this.bones, (from + n) * 4, this.bones, from * 4, left * 4);
		System.arraycopy(this.places, (from + n) * 12, this.places, from * 12, left * 12);
		System.arraycopy(this.uvs, (from + n) * 8, this.uvs, from * 8, left * 8);
		System.arraycopy(this.colours, (from + n) * 4, this.colours, from * 4, left * 4);
		System.arraycopy(this.layers, from + n, this.layers, from, left);
		System.arraycopy(this.brights, from + n, this.brights, from, left);
		System.arraycopy(this.anims, from + n, this.anims, from, left);
		System.arraycopy(this.shown, from + n, this.shown, from, left);
		System.arraycopy(this.masks, from + n, this.masks, from, left);
		this.count -= n;
		return this;
	}

	/** Turns the quads made since {@code from} inside out: one sees them from the other side. */
	Tailor flip(int from) {
		for (int q = from; q < this.count; q++) {
			swap(this.bones, q * 4, q * 4 + 3);
			swap(this.bones, q * 4 + 1, q * 4 + 2);
			swap(this.places, q * 12, q * 12 + 9, 3);
			swap(this.places, q * 12 + 3, q * 12 + 6, 3);
			swap(this.uvs, q * 8, q * 8 + 6, 2);
			swap(this.uvs, q * 8 + 2, q * 8 + 4, 2);
		}

		return this;
	}

	private static void swap(byte[] in, int a, int b) {
		byte one = in[a];
		in[a] = in[b];
		in[b] = one;
	}

	private static void swap(float[] in, int a, int b, int n) {
		for (int i = 0; i < n; i++) {
			float one = in[a + i];
			in[a + i] = in[b + i];
			in[b + i] = one;
		}
	}

	/** Moves everything made since {@code from} quads. */
	Tailor move(int from, double x, double y, double z) {
		for (int i = from * 4; i < this.count * 4; i++) {
			this.places[i * 3] += (float) x;
			this.places[i * 3 + 1] += (float) y;
			this.places[i * 3 + 2] += (float) z;
		}

		return this;
	}

	FigureModel done() {
		Layers.part(this.count, this.bones, this.places, this.shown, new float[][] {this.restX, this.restY, this.restZ});
		int[][] details = new int[3][];

		for (int d = 0; d < 3; d++) {
			int n = 0;

			for (int q = 0; q < this.count; q++) {
				n += this.masks[q] >> d & 1;
			}

			details[d] = new int[n];
			n = 0;

			for (int q = 0; q < this.count; q++) {
				if ((this.masks[q] >> d & 1) != 0) {
					details[d][n++] = q;
				}
			}
		}

		return new FigureModel(this.b, this.count, Arrays.copyOf(this.bones, this.count * 4), Arrays.copyOf(this.places, this.count * 12),
				Arrays.copyOf(this.uvs, this.count * 8), Arrays.copyOf(this.colours, this.count * 4), Arrays.copyOf(this.layers, this.count),
				Arrays.copyOf(this.brights, this.count), Arrays.copyOf(this.anims, this.count), Arrays.copyOf(this.shown, this.count), details);
	}

	/** The part of the tile over the whole next tube's front, the rest of it from the tile's edge (its sides). */
	Tailor edge(int tile) {
		return this.part(tile, 0.0F, 0.0F, 0.14F, 1.0F);
	}

	static int sleeve() {
		return PeopleTiles.SLEEVE;
	}
}
