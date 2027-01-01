package com.phiro.sabercraft.client.voyage.creature;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.voyage.ActorScene;

/**
 * Phase 34: a fishing net that a beast cannot get rid of: a rope round its neck, meshes over its
 * shoulders and its back down to its hips, longer on the left side, where it has caught a foreleg,
 * and an end with floats that drags along behind. Its knots are points with weight: they lie on the
 * body where they touch it, hang where they do not, and lag behind whatever the beast does. Once it
 * tears, it opens along the back and falls to where the beast stands.
 *
 * <p>All of it in the beast's own space (not yet multiplied by its size).
 */
final class Snare {
	private static final int ROWS = 10;
	private static final int COLS = 16;
	/** The column along the spine: eight to the left of it, seven to the right. */
	private static final int TOP = 8;
	private static final int NET = ROWS * COLS;
	/** The end that drags behind: so many knots, tied to the left corner of the hem. */
	private static final int TRAIL = 8;
	private static final int SNARE = NET + TRAIL;
	private static final int COUNT = SNARE + 2;
	private static final float CELL = 0.108F;
	/** From one row to the next. */
	private static final float[] GAP = {0.15F, 0.125F, 0.12F, 0.12F, 0.14F, 0.13F, 0.13F, 0.14F, 0.12F};
	/** Up to there (along the girth) the net lies on the back and cannot slip. */
	private static final float HELD = 0.3F;
	private static final float STEP = 1.0F / 110.0F;
	/** How long the fallen net is drawn (seconds); then the story has laid a heap there. */
	static final float FALLS = 2.35F;

	private static final int ROPE = 0xFFE2CC98;
	private static final int TWINE = 0xFFE08A3C;
	private static final int OLD = 0xFFC9A266;
	private static final int FLOAT = 0xFFD8432E;
	private static final int BRASS = 0xFFE8B84A;

	/** Where a row lies: its bone, how far along it, half the width, how high over and deep under it (legs stand out below). */
	private record Row(int bone, float z, float wide, float up, float down, float low) {
	}

	private final Row[] rows;
	private final float[] p = new float[COUNT * 3];
	private final float[] q = new float[COUNT * 3];
	private final int[] a;
	private final int[] b;
	private final float[] rest;
	/** Of these: how many are meshes (the first ones), what else holds together follows. */
	private final int meshes;
	private final int ankle;
	private final float[] at = new float[3];
	private final float[] base = new float[COUNT * 3];
	private double lastX;
	private double lastY;
	private double lastZ;
	private float lastYaw;
	private boolean begun;
	/** Seconds since it tore; below 0: it still hangs on the beast. */
	private float torn = -1.0F;
	private boolean over;

	Snare(int neck, int chest, int waist, int hip, int ankle) {
		this.ankle = ankle;
		this.rows = new Row[] {
				new Row(neck, 0.12F, 0.172F, 0.19F, 0.2F, 0.0F), new Row(chest, 0.27F, 0.235F, 0.262F, 0.3F, 0.33F), new Row(chest, 0.145F, 0.268F, 0.296F, 0.34F, 0.37F),
				new Row(chest, 0.02F, 0.266F, 0.288F, 0.33F, 0.37F), new Row(chest, -0.1F, 0.25F, 0.27F, 0.31F, 0.33F), new Row(waist, 0.08F, 0.214F, 0.234F, 0.225F, 0.23F),
				new Row(waist, -0.05F, 0.195F, 0.215F, 0.195F, 0.24F), new Row(hip, 0.12F, 0.204F, 0.212F, 0.212F, 0.31F), new Row(hip, -0.02F, 0.18F, 0.196F, 0.195F, 0.31F),
				new Row(hip, -0.14F, 0.14F, 0.16F, 0.16F, 0.24F)};
		int most = (ROWS - 1) * COLS * 2 + COLS * 2 + TRAIL + ROWS * 2 + 8;
		int[] a = new int[most];
		int[] b = new int[most];
		float[] rest = new float[most];
		int n = 0;

		for (int r = 0; r + 1 < ROWS; r++) {
			for (int c = 0; c < COLS; c++) {
				// Meshes stand on their points: every second row lies half a mesh aside.
				int other = r % 2 == 0 ? c - 1 : c + 1;
				float l = Mth.sqrt(CELL * CELL * 0.25F + GAP[r] * GAP[r]) * (r == 0 ? 1.15F : 1.03F);
				a[n] = r * COLS + c;
				b[n] = (r + 1) * COLS + c;
				rest[n++] = l;

				if (other >= 0 && other < COLS) {
					a[n] = r * COLS + c;
					b[n] = (r + 1) * COLS + other;
					rest[n++] = l;
				}
			}
		}

		this.meshes = n;

		// The hem behind, and how far apart the knots of a row can get.
		for (int r = 1; r < ROWS; r++) {
			for (int c = 0; c + 1 < COLS; c += r == ROWS - 1 ? 1 : 3) {
				if (n < most - TRAIL - 2) {
					a[n] = r * COLS + c;
					b[n] = r * COLS + c + 1;
					rest[n++] = CELL * (r == ROWS - 1 ? 1.0F : 1.15F);
				}
			}
		}

		for (int i = 0; i < TRAIL; i++) {
			a[n] = i == 0 ? (ROWS - 1) * COLS + 1 : NET + i - 1;
			b[n] = NET + i;
			rest[n++] = 0.105F;
		}

		// Round the foreleg: from the hem to the ankle, tight.
		a[n] = 2 * COLS;
		b[n] = SNARE;
		rest[n++] = 0.1F;
		a[n] = SNARE;
		b[n] = SNARE + 1;
		rest[n++] = 0.1F;
		this.a = java.util.Arrays.copyOf(a, n);
		this.b = java.util.Arrays.copyOf(b, n);
		this.rest = java.util.Arrays.copyOf(rest, n);
	}

	/** How far round the body a knot belongs: + to the left. */
	private static float arc(int r, int c) {
		return (TOP - c) * CELL - (r % 2 == 0 ? 0.0F : CELL * 0.5F);
	}

	private static float round(Row row, float arc) {
		return arc / ((row.wide + row.up) * 0.5F + 0.02F);
	}

	/** The place of a knot on the body: as a picture of the net laid round it. */
	private void home(Bones bones, int r, int c, float off, float[] out) {
		Row row = this.rows[r];
		float turned = r == 0 ? (TOP - c) * Mth.TWO_PI / COLS : Mth.clamp(round(row, arc(r, c)), -1.9F, 1.9F);
		float up = Mth.cos(turned);
		bones.point(row.bone, Mth.sin(turned) * (row.wide + off), up * ((up > 0.0F ? row.up : row.down) + off), row.z, out);
	}

	boolean over() {
		return this.over;
	}

	/** One frame: {@code bones} as they are now, {@code ground}: how high the floor is under it. */
	void move(Beast beast, Bones bones, boolean holds, float ground, boolean swims) {
		if (this.over || !this.begun && !holds) {
			this.over = true;
			return;
		}

		float[] p = this.p;
		float[] q = this.q;
		double dx = beast.x - this.lastX;
		double dy = beast.y - this.lastY;
		double dz = beast.z - this.lastZ;
		float turned = (beast.yaw - this.lastYaw) * Mth.DEG_TO_RAD;
		this.lastX = beast.x;
		this.lastY = beast.y;
		this.lastZ = beast.z;
		this.lastYaw = beast.yaw;

		if (!this.begun || dx * dx + dy * dy + dz * dz > 9.0 * beast.scale) {
			if (this.torn >= 0.0F) {
				this.over = true;
				return;
			}

			this.lay(bones);
			this.begun = true;

			for (int i = 0; i < 70; i++) {
				this.step(bones, 1.0F / 60.0F, 4.0F, ground);
			}
		} else {
			// What is not held stays where it is in the world while the beast goes on.
			float r = beast.yaw * Mth.DEG_TO_RAD;
			float mx = (float) (dx * Mth.cos(r) + dz * Mth.sin(r)) / beast.scale;
			float my = (float) dy / beast.scale;
			float mz = (float) (-dx * Mth.sin(r) + dz * Mth.cos(r)) / beast.scale;
			float s = Mth.sin(turned);
			float c = Mth.cos(turned);

			for (int i = 0; i < p.length; i += 3) {
				turn(p, i, s, c, mx, my, mz);
				turn(q, i, s, c, mx, my, mz);
			}
		}

		if (!holds && this.torn < 0.0F) {
			this.torn = 0.0F;

			for (int i = 0; i < NET; i++) {
				// It bursts open along the back: each half to its side.
				float way = i % COLS < TOP ? 1.0F : -1.0F;
				q[i * 3] -= way * STEP * (0.5F + 0.5F * Sculptor.hash(i, 3));
				q[i * 3 + 1] -= STEP * 0.7F * Sculptor.hash(i, 5);
				q[i * 3 + 2] += STEP * (Sculptor.hash(i, 7) - 0.5F) * 0.8F;
			}
		}

		float left = Math.min(beast.dt, 0.1F);

		if (this.torn >= 0.0F) {
			this.torn += left;

			if (this.torn > FALLS) {
				this.over = true;
				return;
			}
		}

		float falls = swims ? 0.5F : 9.4F / beast.scale;

		while (left > 1.0E-4F) {
			float h = Math.min(left, STEP * 1.6F);
			this.step(bones, h, falls, ground);
			left -= h;
		}
	}

	private static void turn(float[] p, int i, float s, float c, float mx, float my, float mz) {
		// (By the way the beast has turned, back; then by the way it has gone, back.)
		float x = p[i] * c + p[i + 2] * s;
		float z = -p[i] * s + p[i + 2] * c;
		p[i] = x - mx;
		p[i + 1] -= my;
		p[i + 2] = z - mz;
	}

	private void lay(Bones bones) {
		for (int r = 0; r < ROWS; r++) {
			for (int c = 0; c < COLS; c++) {
				this.home(bones, r, c, 0.03F, this.at);
				float arc = arc(r, c);
				float over = r == 0 ? 0.0F : Math.max(0.0F, Math.abs(arc) - 0.5F);
				this.put(r * COLS + c, this.at[0], this.at[1] - over, this.at[2]);
			}
		}

		int corner = ((ROWS - 1) * COLS + 1) * 3;

		for (int i = 0; i < TRAIL; i++) {
			this.put(NET + i, this.p[corner] + 0.02F * i, Math.max(0.03F, this.p[corner + 1] - 0.1F * i), this.p[corner + 2] - 0.06F * i);
		}

		bones.point(this.ankle, 0.0F, 0.0F, 0.2F, this.at);
		this.put(SNARE, this.at[0], this.at[1] + 0.1F, this.at[2]);
		this.put(SNARE + 1, this.at[0], this.at[1], this.at[2]);
	}

	private void put(int i, float x, float y, float z) {
		this.p[i * 3] = x;
		this.p[i * 3 + 1] = y;
		this.p[i * 3 + 2] = z;
		System.arraycopy(this.p, i * 3, this.q, i * 3, 3);
	}

	private boolean held(int i) {
		return i < NET && (i < COLS || Math.abs(arc(i / COLS, i % COLS)) < HELD) || i == SNARE + 1;
	}

	private void step(Bones bones, float h, float falls, float ground) {
		float[] p = this.p;
		float[] q = this.q;
		boolean loose = this.torn >= 0.0F;
		float keeps = (float) Math.pow(0.22, h);
		float floor = ground + 0.022F;

		for (int i = 0; i < COUNT; i++) {
			int k = i * 3;

			if (!loose && this.held(i)) {
				if (i < NET) {
					this.home(bones, i / COLS, i % COLS, 0.018F, this.at);
				} else {
					bones.point(this.ankle, 0.0F, 0.0F, 0.2F, this.at);
				}

				System.arraycopy(this.at, 0, p, k, 3);
				System.arraycopy(this.at, 0, q, k, 3);
				continue;
			}

			boolean lies = p[k + 1] <= floor + 0.006F;
			float keep = lies ? keeps * 0.72F : keeps;

			for (int j = 0; j < 3; j++) {
				float now = p[k + j];
				float way = Mth.clamp((now - q[k + j]) * keep, -0.12F, 0.12F);
				q[k + j] = now;
				p[k + j] = now + way;
			}

			p[k + 1] -= falls * h * h;
		}

		for (int round = 0; round < 5; round++) {
			for (int e = 0; e < this.a.length; e++) {
				if (loose && this.cut(e)) {
					continue;
				}

				int i = this.a[e] * 3;
				int j = this.b[e] * 3;
				float dx = p[j] - p[i];
				float dy = p[j + 1] - p[i + 1];
				float dz = p[j + 2] - p[i + 2];
				float d = Mth.sqrt(dx * dx + dy * dy + dz * dz);
				float rest = this.rest[e];

				if (d <= rest && (d > rest * 0.72F || d < 1.0E-5F)) {
					continue;
				}

				boolean first = !loose && this.held(this.a[e]);
				boolean second = !loose && this.held(this.b[e]);

				if (first && second) {
					continue;
				}

				float k = (d > rest ? (d - rest) / d : (d - rest * 0.72F) / d * 0.25F) * (first || second ? 1.0F : 0.5F);

				if (!first) {
					p[i] += dx * k;
					p[i + 1] += dy * k;
					p[i + 2] += dz * k;
				}

				if (!second) {
					p[j] -= dx * k;
					p[j + 1] -= dy * k;
					p[j + 2] -= dz * k;
				}
			}

			if (round % 2 == 0) {
				this.touch(bones, loose, floor);
			}
		}
	}

	/** Which of its ropes have burst: all across the back, and the one round the leg. */
	private boolean cut(int e) {
		int i = this.a[e];
		int j = this.b[e];

		if (j >= SNARE) {
			return true;
		}

		if (j >= NET) {
			return false;
		}

		int seam = TOP - 1 + (int) (Sculptor.hash(i / COLS, 11) * 3.0F);
		return i % COLS < seam != j % COLS < seam;
	}

	/** Nothing goes into the body or through the floor. */
	private void touch(Bones bones, boolean loose, float floor) {
		float[] p = this.p;
		float[] m = bones.m;

		for (int i = COLS; i < SNARE; i++) {
			int k = i * 3;

			if (i < NET && (!loose || this.torn < 0.16F)) {
				Row row = this.rows[i / COLS];
				int o = row.bone * Bones.N;
				float dx = p[k] - m[o + 9];
				float dy = p[k + 1] - m[o + 10];
				float dz = p[k + 2] - m[o + 11];
				float x = dx * m[o] + dy * m[o + 1] + dz * m[o + 2];
				float y = dx * m[o + 3] + dy * m[o + 4] + dz * m[o + 5];
				// (Below its middle the legs stand out to the side.)
				float wide = (y > -0.04F ? row.wide : Mth.lerp(Math.min(1.0F, (-0.04F - y) / 0.1F), row.wide, row.low)) + 0.02F;
				float high = y > 0.0F ? row.up + 0.02F : 0.6F;
				float in = x * x / (wide * wide) + y * y / (high * high);

				if (in < 1.0F && (y > 0.0F || y > -0.5F)) {
					float to;

					if (y > 0.0F) {
						float s = 1.0F / Math.max(0.08F, Mth.sqrt(in));
						to = x * s - x;
						float rises = y * s - y;
						p[k] += m[o + 3] * rises;
						p[k + 1] += m[o + 4] * rises;
						p[k + 2] += m[o + 5] * rises;
					} else {
						to = (i % COLS < TOP ? wide : -wide) * Mth.sqrt(1.0F - y * y / (high * high)) - x;
					}

					p[k] += m[o] * to;
					p[k + 1] += m[o + 1] * to;
					p[k + 2] += m[o + 2] * to;
				}
			}

			if (p[k + 1] < floor) {
				p[k + 1] = floor;
			}
		}
	}

	// --- How it looks ---------------------------------------------------------------------------------------------------

	private static final Matrix4f MATRIX = new Matrix4f();
	private static final float[] CORNERS = new float[20];
	private static final int[] TINTS = new int[4];
	private float ex;
	private float ey;
	private float ez;
	private int light;
	private float thick;

	/** {@code size}: how large the beast is drawn in the pen's space; its bones have that size already. */
	void draw(MeshBuilder b, Bones bones, float size, int light, int detail) {
		if (this.over || !this.begun) {
			return;
		}

		Matrix4f t = b.transform(MATRIX);
		float[] w = this.base;

		for (int k = 0; k < w.length; k += 3) {
			float x = this.p[k] * size;
			float y = this.p[k + 1] * size;
			float z = this.p[k + 2] * size;
			w[k] = t.m00() * x + t.m10() * y + t.m20() * z + t.m30();
			w[k + 1] = t.m01() * x + t.m11() * y + t.m21() * z + t.m31();
			w[k + 2] = t.m02() * x + t.m12() * y + t.m22() * z + t.m32();
		}

		Vec3 eye = ActorScene.eye();
		this.ex = (float) eye.x;
		this.ey = (float) eye.y;
		this.ez = (float) eye.z;
		this.light = light;
		this.thick = size * Mth.sqrt(t.m00() * t.m00() + t.m01() * t.m01() + t.m02() * t.m02());
		boolean loose = this.torn >= 0.0F;
		// (Far off a thin rope would be less than a dot: it is drawn stronger there.)
		float twine = detail == 2 ? 0.0095F : detail == 1 ? 0.012F : 0.017F;
		int sides = detail == 2 ? 4 : 3;

		for (int e = 0; e < this.meshes; e++) {
			if (loose && this.cut(e)) {
				continue;
			}

			int i = this.a[e];
			int j = this.b[e];
			boolean hem = i % COLS == j % COLS && (i % COLS == 0 || i % COLS == COLS - 1);
			int tone = hem ? ROPE : Sculptor.mix(TWINE, OLD, Sculptor.hash(i * 7 + j, 2) * 0.55F) | 0xFF000000;
			this.rope(b, i, j, hem ? 0.017F : twine, tone, sides, CommonTiles.ROPE);
		}

		for (int c = 0; c + 1 < COLS; c++) {
			this.rope(b, (ROWS - 1) * COLS + c, (ROWS - 1) * COLS + c + 1, 0.017F, ROPE, sides, CommonTiles.ROPE);
		}

		// The rope round its neck: what hurts it.
		for (int c = 0; c < COLS; c++) {
			if (!loose || c != TOP - 1) {
				this.rope(b, c, (c + 1) % COLS, 0.024F, ROPE, 5, CommonTiles.ROPE);
			}
		}

		for (int i = 0; i < TRAIL; i++) {
			this.rope(b, i == 0 ? (ROWS - 1) * COLS + 1 : NET + i - 1, NET + i, 0.016F, ROPE, sides, CommonTiles.ROPE);
		}

		if (!loose) {
			this.rope(b, 2 * COLS, SNARE, 0.016F, ROPE, sides, CommonTiles.ROPE);
			this.rope(b, SNARE, SNARE + 1, 0.016F, ROPE, sides, CommonTiles.ROPE);
			this.wound(b, t, bones, detail);
		}

		if (detail > 0) {
			for (int i = COLS; i < NET; i++) {
				if (Sculptor.hash(i, 9) < 0.9F) {
					this.knob(b, i, twine * 1.9F, twine * 1.9F, OLD, 4, CommonTiles.ROPE);
				}
			}
		}

		// Floats along the hem and at the end that drags, leads on the other side.
		for (int r = 1; r < ROWS; r += 2) {
			this.knob(b, r * COLS, 0.047F, 0.04F, r % 4 == 1 ? FLOAT : 0xFFEDE6D2, detail == 2 ? 8 : 6, CommonTiles.PAINT);
			this.knob(b, r * COLS + COLS - 1, 0.03F, 0.03F, 0xFF59605F, 6, CommonTiles.PAINT);
		}

		this.knob(b, NET + 3, 0.05F, 0.042F, 0xFFEDE6D2, detail == 2 ? 8 : 6, CommonTiles.PAINT);
		this.knob(b, NET + TRAIL - 1, 0.062F, 0.052F, FLOAT, detail == 2 ? 8 : 6, CommonTiles.PAINT);
		// The club's tag, under its throat.
		this.knob(b, 0, 0.035F, 0.042F, BRASS, 4, CommonTiles.PAINT);
	}

	/** Round the ankle, and the bundle of meshes it drags at. */
	private void wound(MeshBuilder b, Matrix4f t, Bones bones, int detail) {
		float[] m = bones.m;
		int n = detail == 2 ? 7 : 5;
		float[] w = this.base;
		int spare = (SNARE + 1) * 3;
		float x = w[spare];
		float y = w[spare + 1];
		float z = w[spare + 2];
		float keepX = w[spare - 3];
		float keepY = w[spare - 2];
		float keepZ = w[spare - 1];

		// (Two points of the array are lent for it.)
		for (int i = 0; i < n * 2; i++) {
			for (int end = 0; end < 2; end++) {
				float at = (i + end) * Mth.TWO_PI / n;
				bones.point(this.ankle, Mth.cos(at) * 0.056F, Mth.sin(at) * 0.06F, 0.17F + 0.065F * (i + end) / (n * 2.0F), this.at);
				int k = spare - 3 + end * 3;
				w[k] = t.m00() * this.at[0] + t.m10() * this.at[1] + t.m20() * this.at[2] + t.m30();
				w[k + 1] = t.m01() * this.at[0] + t.m11() * this.at[1] + t.m21() * this.at[2] + t.m31();
				w[k + 2] = t.m02() * this.at[0] + t.m12() * this.at[1] + t.m22() * this.at[2] + t.m32();
			}

			this.rope(b, SNARE, SNARE + 1, 0.017F, ROPE, 4, CommonTiles.ROPE);
		}

		w[spare] = x;
		w[spare + 1] = y;
		w[spare + 2] = z;
		w[spare - 3] = keepX;
		w[spare - 2] = keepY;
		w[spare - 1] = keepZ;
	}

	/** A piece of rope between two knots. */
	private void rope(MeshBuilder b, int i, int j, float radius, int tone, int sides, int tile) {
		float[] w = this.base;
		float ax = w[i * 3];
		float ay = w[i * 3 + 1];
		float az = w[i * 3 + 2];
		float dx = w[j * 3] - ax;
		float dy = w[j * 3 + 1] - ay;
		float dz = w[j * 3 + 2] - az;
		float l = Mth.sqrt(dx * dx + dy * dy + dz * dz);

		if (l < 1.0E-4F) {
			return;
		}

		dx /= l;
		dy /= l;
		dz /= l;
		// Two directions across it.
		boolean steep = Math.abs(dy) > 0.9F;
		float ux = steep ? 0.0F : dz;
		float uy = steep ? -dz : 0.0F;
		float uz = steep ? dy : -dx;
		float u = Mth.sqrt(ux * ux + uy * uy + uz * uz);
		ux /= u;
		uy /= u;
		uz /= u;
		float vx = dy * uz - dz * uy;
		float vy = dz * ux - dx * uz;
		float vz = dx * uy - dy * ux;
		float r = radius * this.thick;
		float u0 = MeshBuilder.atlasU(tile, 0.0F);
		float u1 = MeshBuilder.atlasU(tile, 1.0F);
		float v0 = MeshBuilder.atlasV(tile, 0.0F);
		float v1 = MeshBuilder.atlasV(tile, Mth.clamp(l / (this.thick * 0.16F), 0.3F, 1.0F));
		float[] c = CORNERS;

		for (int s = 0; s < sides; s++) {
			float a0 = s * Mth.TWO_PI / sides;
			float a1 = (s + 1) * Mth.TWO_PI / sides;
			float am = (a0 + a1) * 0.5F;
			float nx = ux * Mth.cos(am) + vx * Mth.sin(am);
			float ny = uy * Mth.cos(am) + vy * Mth.sin(am);
			float nz = uz * Mth.cos(am) + vz * Mth.sin(am);

			if (nx * (this.ex - ax) + ny * (this.ey - ay) + nz * (this.ez - az) < r * 0.5F) {
				continue;
			}

			float x0 = (ux * Mth.cos(a0) + vx * Mth.sin(a0)) * r;
			float y0 = (uy * Mth.cos(a0) + vy * Mth.sin(a0)) * r;
			float z0 = (uz * Mth.cos(a0) + vz * Mth.sin(a0)) * r;
			float x1 = (ux * Mth.cos(a1) + vx * Mth.sin(a1)) * r;
			float y1 = (uy * Mth.cos(a1) + vy * Mth.sin(a1)) * r;
			float z1 = (uz * Mth.cos(a1) + vz * Mth.sin(a1)) * r;
			corner(c, 0, ax + x0, ay + y0, az + z0, u0, v0);
			corner(c, 1, ax + x1, ay + y1, az + z1, u1, v0);
			corner(c, 2, ax + dx * l + x1, ay + dy * l + y1, az + dz * l + z1, u1, v1);
			corner(c, 3, ax + dx * l + x0, ay + dy * l + y0, az + dz * l + z0, u0, v1);
			this.quad(b, nx, ny, nz, tone);
		}
	}

	/** Something round on a knot: a float, a lead, the knot itself. */
	private void knob(MeshBuilder b, int i, float radius, float high, int tone, int around, int tile) {
		float[] w = this.base;
		float x = w[i * 3];
		float y = w[i * 3 + 1];
		float z = w[i * 3 + 2];
		float r = radius * this.thick;
		float h = high * this.thick;
		int rings = around > 5 ? 4 : 2;
		float[] c = CORNERS;

		for (int k = 0; k < rings; k++) {
			float la = (k / (float) rings - 0.5F) * Mth.PI;
			float lb = ((k + 1) / (float) rings - 0.5F) * Mth.PI;

			for (int s = 0; s < around; s++) {
				float a0 = s * Mth.TWO_PI / around;
				float a1 = (s + 1) * Mth.TWO_PI / around;
				float am = (a0 + a1) * 0.5F;
				float lm = (la + lb) * 0.5F;
				float nx = Mth.cos(lm) * Mth.cos(am);
				float ny = Mth.sin(lm);
				float nz = Mth.cos(lm) * Mth.sin(am);

				if (nx * (this.ex - x) + ny * (this.ey - y) + nz * (this.ez - z) < r * 0.4F) {
					continue;
				}

				float u0 = MeshBuilder.atlasU(tile, s / (float) around);
				float u1 = MeshBuilder.atlasU(tile, (s + 1) / (float) around);
				float v0 = MeshBuilder.atlasV(tile, 1.0F - k / (float) rings);
				float v1 = MeshBuilder.atlasV(tile, 1.0F - (k + 1) / (float) rings);
				corner(c, 0, x + Mth.cos(lb) * Mth.cos(a0) * r, y + Mth.sin(lb) * h, z + Mth.cos(lb) * Mth.sin(a0) * r, u0, v1);
				corner(c, 1, x + Mth.cos(lb) * Mth.cos(a1) * r, y + Mth.sin(lb) * h, z + Mth.cos(lb) * Mth.sin(a1) * r, u1, v1);
				corner(c, 2, x + Mth.cos(la) * Mth.cos(a1) * r, y + Mth.sin(la) * h, z + Mth.cos(la) * Mth.sin(a1) * r, u1, v0);
				corner(c, 3, x + Mth.cos(la) * Mth.cos(a0) * r, y + Mth.sin(la) * h, z + Mth.cos(la) * Mth.sin(a0) * r, u0, v0);
				this.quad(b, nx, ny, nz, tone);
			}
		}
	}

	private static void corner(float[] c, int i, float x, float y, float z, float u, float v) {
		int o = i * 5;
		c[o] = x;
		c[o + 1] = y;
		c[o + 2] = z;
		c[o + 3] = u;
		c[o + 4] = v;
	}

	/** (Counter-clockwise from the front, whichever way its corners were named.) */
	private void quad(MeshBuilder b, float nx, float ny, float nz, int tone) {
		float[] c = CORNERS;
		float ax = c[10] - c[0];
		float ay = c[11] - c[1];
		float az = c[12] - c[2];
		float bx = c[15] - c[5];
		float by = c[16] - c[6];
		float bz = c[17] - c[7];

		if ((ay * bz - az * by) * nx + (az * bx - ax * bz) * ny + (ax * by - ay * bx) * nz < 0.0F) {
			for (int i = 0; i < 5; i++) {
				float keep = c[5 + i];
				c[5 + i] = c[15 + i];
				c[15 + i] = keep;
			}
		}

		java.util.Arrays.fill(TINTS, tone);
		b.raw(MeshBuilder.Layer.SOLID, c, nx, ny, nz, TINTS, this.light, 0);
	}
}
