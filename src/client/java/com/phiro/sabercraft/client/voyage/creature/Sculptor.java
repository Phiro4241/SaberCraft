package com.phiro.sabercraft.client.voyage.creature;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;

/**
 * Phase 34: makes a {@link Hide}: skins drawn over rings that hang on {@link Bones} (tubes that bend
 * where the bones do), shields that lie over a back, fins between rays, rough shells, eyes, lines of
 * light along a body.
 *
 * <p>Tubes run along their bones' z (a body from its tail to its snout, a leg from its joint to its
 * tip); round them an angle of 0 is the top (y), 90 its left (+x). A tile lies on them with its top
 * row on the back and its bottom row under the belly, the same on both sides.
 */
final class Sculptor {
	/** What a surface is made of: u and v from 0 to 1; writes x, y, z and the bone into {@code out}. */
	@FunctionalInterface
	interface Surface {
		void at(float u, float v, float[] out);
	}

	/** Makes the three levels of a body: {@code maker} is asked for each. */
	static Hide make(Consumer<Sculptor> maker) {
		Hide.Level[] levels = new Hide.Level[3];

		for (int detail = 0; detail < 3; detail++) {
			Sculptor s = new Sculptor(detail);
			maker.accept(s);
			levels[detail] = s.level();
		}

		return new Hide(levels);
	}

	/** 2 near by, 1 at some distance, 0 far off. */
	final int detail;

	private int points;
	private byte[] bones = new byte[2048];
	private float[] places = new float[6144];
	private int quads;
	private int[] corners = new int[4096];
	private float[] uvs = new float[8192];
	private int[] colours = new int[4096];
	private byte[] layers = new byte[1024];
	private byte[] channels = new byte[1024];
	private float[] phases = new float[1024];
	private boolean[] boths = new boolean[1024];
	private byte[] groups = new byte[1024];

	// The needle.
	private int tile = InteriorAtlas.WHITE;
	private float u0;
	private float v0;
	private float u1 = 1.0F;
	private float v1 = 1.0F;
	private int back = 0xFFFFFFFF;
	private int belly = 0xFFFFFFFF;
	private MeshBuilder.Layer layer = MeshBuilder.Layer.SOLID;
	private int channel = -1;
	private float waveFrom;
	private float waveStep = 0.35F;
	private boolean both;
	private int group;
	private float jitter;
	private int seed = 1;

	private Sculptor(int detail) {
		this.detail = detail;
	}

	private Hide.Level level() {
		Hide.Level l = new Hide.Level();
		l.points = this.points;
		l.quads = this.quads;
		l.bones = Arrays.copyOf(this.bones, this.points);
		l.places = Arrays.copyOf(this.places, this.points * 3);
		l.corners = Arrays.copyOf(this.corners, this.quads * 4);
		l.uvs = Arrays.copyOf(this.uvs, this.quads * 8);
		l.colours = Arrays.copyOf(this.colours, this.quads * 4);
		l.layers = Arrays.copyOf(this.layers, this.quads);
		l.channels = Arrays.copyOf(this.channels, this.quads);
		l.phases = Arrays.copyOf(this.phases, this.quads);
		l.both = Arrays.copyOf(this.boths, this.quads);
		l.groups = Arrays.copyOf(this.groups, this.quads);
		return l;
	}

	/** For who is near: as many, at some distance and far off: fewer. */
	int fine(int near, int mid, int far) {
		return this.detail == 2 ? near : this.detail == 1 ? mid : far;
	}

	boolean near() {
		return this.detail == 2;
	}

	boolean mid() {
		return this.detail >= 1;
	}

	// --- The needle --------------------------------------------------------------------------------------------

	Sculptor tile(int tile) {
		return this.part(tile, 0.0F, 0.0F, 1.0F, 1.0F);
	}

	Sculptor part(int tile, float u0, float v0, float u1, float v1) {
		this.tile = tile;
		this.u0 = u0;
		this.v0 = v0;
		this.u1 = u1;
		this.v1 = v1;
		return this;
	}

	Sculptor plain() {
		return this.tile(InteriorAtlas.WHITE);
	}

	Sculptor tint(int rgb) {
		return this.tint(rgb, rgb);
	}

	/** One colour on the back, another under the belly. */
	Sculptor tint(int back, int belly) {
		this.back = 0xFF000000 | back;
		this.belly = 0xFF000000 | belly;
		return this;
	}

	Sculptor solid() {
		this.layer = MeshBuilder.Layer.SOLID;
		this.channel = -1;
		this.both = false;
		return this;
	}

	/** See-through skin, lit by the world, seen from both sides; {@code alpha}: how thick. */
	Sculptor glass(float alpha) {
		this.layer = MeshBuilder.Layer.GLASS;
		this.channel = -1;
		this.both = true;
		int a = Math.round(alpha * 255.0F) << 24;
		this.back = this.back & 0xFFFFFF | a;
		this.belly = this.belly & 0xFFFFFF | a;
		return this;
	}

	/** The same, from thick at its root to thin at its edge. */
	Sculptor glass(float root, float edge) {
		this.glass(root);
		this.belly = this.belly & 0xFFFFFF | Math.round(edge * 255.0F) << 24;
		return this;
	}

	/** Thin but not see-through (ears, torn fins): holes where the tile has them, seen from both sides. */
	Sculptor leaf() {
		this.solid();
		this.both = true;
		return this;
	}

	/** Light of a channel (its alpha is its brightness). */
	Sculptor glow(int channel, int rgb) {
		return this.glow(channel, rgb, 1.0F);
	}

	Sculptor glow(int channel, int rgb, float alpha) {
		this.layer = MeshBuilder.Layer.GLOW;
		this.channel = channel;
		this.both = false;
		this.back = Math.round(alpha * 255.0F) << 24 | rgb;
		this.belly = this.back;
		return this;
	}

	Sculptor both(boolean both) {
		this.both = both;
		return this;
	}

	/** Where the wave of its channel stands at the beginning of the next shape, and how many waves a block. */
	Sculptor wave(float from, float step) {
		this.waveFrom = from;
		this.waveStep = step;
		return this;
	}

	/** Shown only while that group is (1..31; 0: always). */
	Sculptor when(int group) {
		this.group = group;
		return this;
	}

	/** The next shapes' colours vary that much from point to point. */
	Sculptor rough(float jitter, int seed) {
		this.jitter = jitter;
		this.seed = seed;
		return this;
	}

	// --- Points and quads --------------------------------------------------------------------------------------------

	int point(int bone, float x, float y, float z) {
		if (this.points == this.bones.length) {
			this.bones = Arrays.copyOf(this.bones, this.points * 2);
			this.places = Arrays.copyOf(this.places, this.points * 6);
		}

		int i = this.points++;
		this.bones[i] = (byte) bone;
		this.places[i * 3] = x;
		this.places[i * 3 + 1] = y;
		this.places[i * 3 + 2] = z;
		return i;
	}

	/** Four points: top left, bottom left, bottom right, top right as seen from the front, with their places in the tile (0..1) and colours. */
	private void quad(int a, int b, int c, int d, float ua, float va, float ub, float vb, float uc, float vc, float ud, float vd, int ca, int cb, int cc, int cd, float phase) {
		if (a == c || b == d) {
			return;
		}

		if (this.quads == this.layers.length) {
			int n = this.quads * 2;
			this.corners = Arrays.copyOf(this.corners, n * 4);
			this.uvs = Arrays.copyOf(this.uvs, n * 8);
			this.colours = Arrays.copyOf(this.colours, n * 4);
			this.layers = Arrays.copyOf(this.layers, n);
			this.channels = Arrays.copyOf(this.channels, n);
			this.phases = Arrays.copyOf(this.phases, n);
			this.boths = Arrays.copyOf(this.boths, n);
			this.groups = Arrays.copyOf(this.groups, n);
		}

		int q = this.quads++;
		int k = q * 4;
		this.corners[k] = a;
		this.corners[k + 1] = b;
		this.corners[k + 2] = c;
		this.corners[k + 3] = d;
		this.uv(q * 8, ua, va);
		this.uv(q * 8 + 2, ub, vb);
		this.uv(q * 8 + 4, uc, vc);
		this.uv(q * 8 + 6, ud, vd);
		this.colours[k] = ca;
		this.colours[k + 1] = cb;
		this.colours[k + 2] = cc;
		this.colours[k + 3] = cd;
		this.layers[q] = (byte) this.layer.ordinal();
		this.channels[q] = (byte) this.channel;
		this.phases[q] = phase;
		this.boths[q] = this.both;
		this.groups[q] = (byte) this.group;
	}

	private void uv(int at, float u, float v) {
		this.uvs[at] = MeshBuilder.atlasU(this.tile, this.u0 + (this.u1 - this.u0) * u);
		this.uvs[at + 1] = MeshBuilder.atlasV(this.tile, this.v0 + (this.v1 - this.v0) * v);
	}

	static int shade(int argb, float k) {
		int r = Mth.clamp(Math.round((argb >> 16 & 255) * k), 0, 255);
		int g = Mth.clamp(Math.round((argb >> 8 & 255) * k), 0, 255);
		int b = Mth.clamp(Math.round((argb & 255) * k), 0, 255);
		return argb & 0xFF000000 | r << 16 | g << 8 | b;
	}

	static int mix(int a, int b, float t) {
		int out = 0;

		for (int s = 0; s < 32; s += 8) {
			int p = a >>> s & 255;
			int q = b >>> s & 255;
			out |= Math.round(p + (q - p) * t) << s;
		}

		return out;
	}

	/** The tile goes on and on: there and back again. */
	private static float swing(float p) {
		float q = Mth.positiveModulo(p, 2.0F);
		return q > 1.0F ? 2.0F - q : q;
	}

	static float hash(int a, int b) {
		int h = a * 73856093 ^ b * 19349663;
		h ^= h >>> 13;
		h *= 0x5bd1e995;
		h ^= h >>> 15;
		return (h & 0xFFFF) / 65535.0F;
	}

	/** Soft noise over a surface, 0..1. */
	static float noise(float x, float y, int seed) {
		int ix = Mth.floor(x);
		int iy = Mth.floor(y);
		float fx = x - ix;
		float fy = y - iy;
		fx = fx * fx * (3.0F - 2.0F * fx);
		fy = fy * fy * (3.0F - 2.0F * fy);
		float a = Mth.lerp(fx, hash(ix + seed * 131, iy), hash(ix + 1 + seed * 131, iy));
		float b = Mth.lerp(fx, hash(ix + seed * 131, iy + 1), hash(ix + 1 + seed * 131, iy + 1));
		return Mth.lerp(fy, a, b);
	}

	// --- Tubes ------------------------------------------------------------------------------------------------------------

	private record Ring(int bone, float x, float y, float z, float rx, float up, float down, float slant, int back, int belly) {
	}

	/** A skin over rings. */
	final class Tube {
		private final int around;
		private final float repeat;
		private final List<Ring> rings = new ArrayList<>();
		private final List<Float> lengths = new ArrayList<>();
		private float half = 180.0F;
		private float square;
		private float turned;
		private float slant;
		private boolean flipped;
		private float over = 1.0F;
		private int[][] mesh;

		private Tube(int around, float repeat) {
			this.around = Math.max(3, around);
			this.repeat = repeat;
		}

		/** Only so far (degrees) to both sides of the top: a shield over a back. */
		Tube arc(float half) {
			this.half = half;
			return this;
		}

		/** Its rings are laid against its bones' z (a tail from its root to its tip). */
		Tube flip() {
			this.flipped = true;
			return this;
		}

		/** The tile lies so many times between its back and its belly (for the very large). */
		Tube over(float times) {
			this.over = times;
			return this;
		}

		/** 0 round, 1 nearly square. */
		Tube square(float square) {
			this.square = square;
			return this;
		}

		/** Its first edge that many degrees off the top. */
		Tube turned(float degrees) {
			this.turned = degrees;
			return this;
		}

		/** The top of the next rings lies that much further along than the bottom. */
		Tube slant(float slant) {
			this.slant = slant;
			return this;
		}

		/** A ring round (x, y) at z of a bone: half its width, how high over and how deep under the middle. */
		Tube ring(int bone, float x, float y, float z, float rx, float up, float down) {
			return this.ring(bone, x, y, z, rx, up, down, 1.0F);
		}

		Tube ring(int bone, float x, float y, float z, float rx, float up, float down, float shade) {
			this.rings.add(new Ring(bone, x, y, z, rx, up, down, this.slant, shade(Sculptor.this.back, shade), shade(Sculptor.this.belly, shade)));
			int n = this.rings.size();
			float before = n == 1 ? 0.0F : this.lengths.get(n - 2);
			float step = 0.0F;

			if (n > 1) {
				Ring last = this.rings.get(n - 2);
				// (Across a joint: as long as the ring is wide, a guess that serves.)
				step = last.bone == bone ? Mth.sqrt(Mth.square(z - last.z) + Mth.square(y - last.y) + Mth.square(x - last.x)) + Math.abs(rx - last.rx) * 0.5F : Math.max(rx, last.rx) * 0.8F;
			}

			this.lengths.add(before + step);
			return this;
		}

		Tube ring(int bone, float z, float r) {
			return this.ring(bone, 0.0F, 0.0F, z, r, r, r, 1.0F);
		}

		Tube ring(int bone, float z, float r, float shade) {
			return this.ring(bone, 0.0F, 0.0F, z, r, r, r, shade);
		}

		/** The end, drawn together in a point. */
		Tube tip(int bone, float x, float y, float z) {
			return this.ring(bone, x, y, z, 0.0F, 0.0F, 0.0F);
		}

		private float angle(int i) {
			return this.half >= 180.0F ? 360.0F * i / this.around + this.turned : -this.half + 2.0F * this.half * i / this.around;
		}

		private void place(Ring r, float degrees, float more, float[] out) {
			float a = degrees * Mth.DEG_TO_RAD;
			float sin = Mth.sin(a);
			float cos = Mth.cos(a);

			if (this.square > 0.0F) {
				float k = 1.0F / Math.max(Math.abs(sin), Math.abs(cos));
				k = 1.0F + (k - 1.0F) * this.square;
				sin *= k;
				cos *= k;
			}

			out[0] = r.x + (r.rx + more) * sin;
			out[1] = r.y + ((cos > 0.0F ? r.up : r.down) + more) * cos;
			out[2] = r.z + r.slant * cos;
		}

		/** On the skin as it is drawn (flat between its edges), a little off it. */
		private void skin(Ring r, float degrees, float lift, float[] out) {
			float step = this.half >= 180.0F ? 360.0F / this.around : 2.0F * this.half / this.around;
			float from = this.half >= 180.0F ? this.turned : -this.half;
			float p = (degrees - from) / step;
			int i = Mth.floor(p);
			float f = p - i;
			float[] a = new float[3];
			this.place(r, from + i * step, lift, a);
			this.place(r, from + (i + 1) * step, lift, out);

			for (int k = 0; k < 3; k++) {
				out[k] = a[k] + (out[k] - a[k]) * f;
			}
		}

		Tube done() {
			Sculptor s = Sculptor.this;
			boolean closed = this.half >= 180.0F;
			int n = this.around;
			int columns = closed ? n : n + 1;
			this.mesh = new int[this.rings.size()][columns];
			int[][] colours = new int[this.rings.size()][columns];
			float[] out = new float[3];

			for (int j = 0; j < this.rings.size(); j++) {
				Ring r = this.rings.get(j);

				for (int i = 0; i < columns; i++) {
					this.place(r, this.angle(i), 0.0F, out);
					this.mesh[j][i] = s.point(r.bone, out[0], out[1], out[2]);
					float side = this.side(this.angle(i));
					float t = side * side * (3.0F - 2.0F * side);
					float k = s.jitter == 0.0F ? 1.0F : 1.0F + (hash(j * 57 + s.seed, i * 91) - 0.5F) * 2.0F * s.jitter;
					colours[j][i] = shade(mix(r.back, r.belly, t), k * (1.0F - 0.1F * side));
				}
			}

			for (int j = 0; j + 1 < this.rings.size(); j++) {
				float a = this.lengths.get(j) / this.repeat;
				float b = this.lengths.get(j + 1) / this.repeat;
				float ua = swing(a);
				float ub = swing(b);

				if (Math.abs(ua - ub) < Math.abs(b - a) * 0.5F) {
					// (Over the turn of the tile: a short piece of it.)
					ub = ua > 0.5F ? ua - Math.min(1.0F, b - a) : ua + Math.min(1.0F, b - a);
				}

				for (int i = 0; i < n; i++) {
					int i2 = (i + 1) % columns;
					float va = this.side(this.angle(i)) * this.over;
					float vb = this.side(this.angle(i + 1)) * this.over;

					if (this.over > 1.0F) {
						float low = Mth.floor(Math.min(va, vb) + 1.0E-3F);
						boolean back = ((int) low & 1) != 0;
						va = Mth.clamp(va - low, 0.0F, 1.0F);
						vb = Mth.clamp(vb - low, 0.0F, 1.0F);
						va = back ? 1.0F - va : va;
						vb = back ? 1.0F - vb : vb;
					}

					float wave = s.waveFrom + (this.lengths.get(j) + this.lengths.get(j + 1)) * 0.5F * s.waveStep;

					if (this.flipped) {
						s.quad(this.mesh[j][i], this.mesh[j][i2], this.mesh[j + 1][i2], this.mesh[j + 1][i], ua, va, ua, vb, ub, vb, ub, va, colours[j][i], colours[j][i2], colours[j + 1][i2],
								colours[j + 1][i], wave);
					} else {
						s.quad(this.mesh[j + 1][i], this.mesh[j + 1][i2], this.mesh[j][i2], this.mesh[j][i], ub, va, ub, vb, ua, vb, ua, va, colours[j + 1][i], colours[j + 1][i2], colours[j][i2],
								colours[j][i], wave);
					}
				}
			}

			return this;
		}

		/** 0 on the top, 1 at the bottom (of an arc: at its rims). */
		private float side(float degrees) {
			float a = Mth.positiveModulo(degrees, 360.0F);
			a = a > 180.0F ? 360.0F - a : a;
			return Math.min(1.0F, a / Math.min(180.0F, this.half));
		}

		/** Closes its beginning and its end flat. */
		Tube caps(boolean begin, boolean end) {
			Sculptor s = Sculptor.this;

			for (int e = 0; e < 2; e++) {
				if (!(e == 0 ? begin : end)) {
					continue;
				}

				Ring r = this.rings.get(e == 0 ? 0 : this.rings.size() - 1);
				int[] ring = this.mesh[e == 0 ? 0 : this.rings.size() - 1];
				int middle = s.point(r.bone, r.x, r.y, r.z);
				int c = mix(r.back, r.belly, 0.5F);

				for (int i = 0; i < ring.length - (this.half >= 180.0F ? 0 : 1); i++) {
					int p = ring[i];
					int q = ring[(i + 1) % ring.length];

					if (e == 0 != this.flipped) {
						s.quad(p, q, middle, middle, 0.0F, 0.0F, 1.0F, 0.0F, 0.5F, 0.6F, 0.5F, 0.6F, c, c, c, c, s.waveFrom);
					} else {
						s.quad(q, p, middle, middle, 0.0F, 0.0F, 1.0F, 0.0F, 0.5F, 0.6F, 0.5F, 0.6F, c, c, c, c, s.waveFrom);
					}
				}
			}

			return this;
		}

		/** A stripe of the needle's stuff along the skin, from one angle to the other, over the rings {@code from..to} (the tile's v across it). */
		Tube stripe(float a, float b, float lift, float repeat, int from, int to) {
			Sculptor s = Sculptor.this;
			float[] out = new float[3];
			int[][] mesh = new int[this.rings.size()][2];

			for (int j = from; j <= Math.min(to, this.rings.size() - 1); j++) {
				Ring r = this.rings.get(j);
				this.skin(r, a, lift, out);
				mesh[j][0] = s.point(r.bone, out[0], out[1], out[2]);
				this.skin(r, b, lift, out);
				mesh[j][1] = s.point(r.bone, out[0], out[1], out[2]);
			}

			for (int j = from; j < Math.min(to, this.rings.size() - 1); j++) {
				float p = this.lengths.get(j) / repeat;
				float q = this.lengths.get(j + 1) / repeat;
				float ua = swing(p);
				float ub = swing(q);

				if (Math.abs(ua - ub) < Math.abs(q - p) * 0.5F) {
					ub = ua > 0.5F ? ua - Math.min(1.0F, q - p) : ua + Math.min(1.0F, q - p);
				}

				int c = s.back;
				float wave = s.waveFrom + (this.lengths.get(j) + this.lengths.get(j + 1)) * 0.5F * s.waveStep;

				if (this.flipped) {
					s.quad(mesh[j][0], mesh[j][1], mesh[j + 1][1], mesh[j + 1][0], ua, 0.0F, ua, 1.0F, ub, 1.0F, ub, 0.0F, c, c, c, c, wave);
				} else {
					s.quad(mesh[j + 1][0], mesh[j + 1][1], mesh[j][1], mesh[j][0], ub, 0.0F, ub, 1.0F, ua, 1.0F, ua, 0.0F, c, c, c, c, wave);
				}
			}

			return this;
		}

		/** The same on both flanks. */
		Tube stripes(float a, float b, float lift, float repeat, int from, int to) {
			this.stripe(a, b, lift, repeat, from, to);
			return this.stripe(-b, -a, lift, repeat, from, to);
		}

		int rings() {
			return this.rings.size();
		}
	}

	/** {@code around}: how many edges, {@code repeat}: how many blocks a tile covers along it. */
	Tube tube(int around, float repeat) {
		return new Tube(around, repeat);
	}

	/** A horn, a claw, a tooth, a finger: straight from one point to another of a bone, thinner and thinner. */
	Sculptor spike(int bone, float x, float y, float z, float tx, float ty, float tz, float r, int around) {
		float dx = tx - x;
		float dy = ty - y;
		float dz = tz - z;
		float l = Math.max(1.0E-5F, Mth.sqrt(dx * dx + dy * dy + dz * dz));
		dx /= l;
		dy /= l;
		dz /= l;
		// Two directions square to it.
		float ax = Math.abs(dy) < 0.9F ? dz : 1.0F;
		float ay = 0.0F;
		float az = Math.abs(dy) < 0.9F ? -dx : 0.0F;
		float al = Math.max(1.0E-5F, Mth.sqrt(ax * ax + az * az));

		if (Math.abs(dy) >= 0.9F) {
			float dot = dx;
			ax = 1.0F - dx * dot;
			ay = -dy * dot;
			az = -dz * dot;
			al = Mth.sqrt(ax * ax + ay * ay + az * az);
		}

		ax /= al;
		ay /= al;
		az /= al;
		float bx = dy * az - dz * ay;
		float by = dz * ax - dx * az;
		float bz = dx * ay - dy * ax;
		int tip = this.point(bone, tx, ty, tz);
		int[] ring = new int[around];

		for (int i = 0; i < around; i++) {
			float a = Mth.TWO_PI * i / around;
			float c = Mth.cos(a) * r;
			float s = Mth.sin(a) * r;
			ring[i] = this.point(bone, x + ax * c + bx * s, y + ay * c + by * s, z + az * c + bz * s);
		}

		for (int i = 0; i < around; i++) {
			int p = ring[i];
			int q = ring[(i + 1) % around];
			// (Seen from outside with its tip up: p lies to the right of q or to the left, by the turn of a, b, d.)
			this.quad(tip, p, q, tip, 0.5F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.5F, 0.0F, this.back, shade(this.belly, 0.8F), shade(this.belly, 0.8F), this.back, this.waveFrom);
		}

		return this;
	}

	// --- Fins and shells ------------------------------------------------------------------------------------------------------

	/** Skin between rays: each ray from its root to its tip, on any bones; the tile's top at the roots. */
	final class Fin {
		private final List<int[]> rays = new ArrayList<>();
		private final List<Integer> colours = new ArrayList<>();
		private final int rows;

		private Fin(int rows) {
			this.rows = rows;
		}

		Fin ray(int bone, float x, float y, float z, int tipBone, float tx, float ty, float tz) {
			int[] ray = new int[this.rows + 1];

			for (int i = 0; i <= this.rows; i++) {
				float t = (float) i / this.rows;
				// (On two bones there is no between: the root's side of it, then the tip's.)
				ray[i] = bone == tipBone ? Sculptor.this.point(bone, Mth.lerp(t, x, tx), Mth.lerp(t, y, ty), Mth.lerp(t, z, tz)) : i == 0 ? Sculptor.this.point(bone, x, y, z)
						: Sculptor.this.point(tipBone, tx, ty, tz);
			}

			this.rays.add(ray);
			this.colours.add(Sculptor.this.back);
			this.colours.add(Sculptor.this.belly);
			return this;
		}

		Fin ray(int bone, float x, float y, float z, float tx, float ty, float tz) {
			return this.ray(bone, x, y, z, bone, tx, ty, tz);
		}

		/** The whole tile over all of it. */
		void done() {
			this.done(1.0F);
		}

		void done(float tiles) {
			Sculptor s = Sculptor.this;
			int n = this.rays.size() - 1;

			for (int i = 0; i < n; i++) {
				float ua = swing(tiles * i / n);
				float ub = swing(tiles * (i + 1) / n);

				if (Math.abs(ua - ub) < 1.0E-3F) {
					ub = ua > 0.5F ? ua - tiles / n : ua + tiles / n;
				}

				for (int j = 0; j < this.rows; j++) {
					float va = (float) j / this.rows;
					float vb = (float) (j + 1) / this.rows;
					int a = mix(this.colours.get(i * 2), this.colours.get(i * 2 + 1), va);
					int b = mix(this.colours.get(i * 2), this.colours.get(i * 2 + 1), vb);
					int c = mix(this.colours.get(i * 2 + 2), this.colours.get(i * 2 + 3), vb);
					int d = mix(this.colours.get(i * 2 + 2), this.colours.get(i * 2 + 3), va);
					s.quad(this.rays.get(i)[j], this.rays.get(i)[j + 1], this.rays.get(i + 1)[j + 1], this.rays.get(i + 1)[j], ua, va, ua, vb, ub, vb, ub, va, a, b, c, d,
							s.waveFrom + (i + 0.5F) * s.waveStep);
				}
			}
		}
	}

	Fin fin() {
		return new Fin(1);
	}

	Fin fin(int rows) {
		return new Fin(rows);
	}

	/**
	 * Any surface: {@code nu} pieces to the right and {@code nv} downwards as seen from its front, the tile
	 * {@code tu} by {@code tv} times over it, back tint at its top, belly tint at its bottom.
	 */
	Sculptor surface(int nu, int nv, float tu, float tv, Surface f) {
		int[][] mesh = new int[nv + 1][nu + 1];
		int[][] colour = new int[nv + 1][nu + 1];
		float[] out = new float[4];

		for (int j = 0; j <= nv; j++) {
			for (int i = 0; i <= nu; i++) {
				f.at((float) i / nu, (float) j / nv, out);
				mesh[j][i] = this.point((int) out[3], out[0], out[1], out[2]);
				float k = this.jitter == 0.0F ? 1.0F : 1.0F + (hash(j * 57 + this.seed, (i % nu) * 91) - 0.5F) * 2.0F * this.jitter;
				colour[j][i] = shade(mix(this.back, this.belly, (float) j / nv), k);
			}
		}

		for (int j = 0; j < nv; j++) {
			for (int i = 0; i < nu; i++) {
				float ua = i * tu / nu;
				float ub = (i + 1) * tu / nu;
				float va = j * tv / nv;
				float vb = (j + 1) * tv / nv;
				float fu = Mth.floor(ua + 1.0E-4F);
				float fv = Mth.floor(va + 1.0E-4F);
				float u0 = ua - fu;
				float u1 = Math.min(1.0F, ub - fu);
				float v0 = va - fv;
				float v1 = Math.min(1.0F, vb - fv);

				if (((int) fu & 1) != 0) {
					u0 = 1.0F - u0;
					u1 = 1.0F - u1;
				}

				if (((int) fv & 1) != 0) {
					v0 = 1.0F - v0;
					v1 = 1.0F - v1;
				}

				this.quad(mesh[j][i], mesh[j + 1][i], mesh[j + 1][i + 1], mesh[j][i + 1], u0, v0, u0, v1, u1, v1, u1, v0, colour[j][i], colour[j + 1][i], colour[j + 1][i + 1],
						colour[j][i + 1], this.waveFrom + (j + 0.5F) * this.waveStep);
			}
		}

		return this;
	}

	/** A picture (an eye, a spot of light) that looks along d (a direction in the bone), its top towards y; {@code w}, {@code h}: half its size. */
	Sculptor picture(int bone, float x, float y, float z, float dx, float dy, float dz, float w, float h) {
		return this.picture(bone, x, y, z, dx, dy, dz, 0.0F, 1.0F, 0.0F, w, h);
	}

	Sculptor picture(int bone, float x, float y, float z, float dx, float dy, float dz, float ux, float uy, float uz, float w, float h) {
		float l = Mth.sqrt(dx * dx + dy * dy + dz * dz);
		dx /= l;
		dy /= l;
		dz /= l;
		// To the right as one looks at it: up cross d.
		float rx = uy * dz - uz * dy;
		float ry = uz * dx - ux * dz;
		float rz = ux * dy - uy * dx;
		float k = Math.max(1.0E-5F, Mth.sqrt(rx * rx + ry * ry + rz * rz));
		rx /= k;
		ry /= k;
		rz /= k;
		float tx = dy * rz - dz * ry;
		float ty = dz * rx - dx * rz;
		float tz = dx * ry - dy * rx;
		int a = this.point(bone, x - rx * w + tx * h, y - ry * w + ty * h, z - rz * w + tz * h);
		int b = this.point(bone, x - rx * w - tx * h, y - ry * w - ty * h, z - rz * w - tz * h);
		int c = this.point(bone, x + rx * w - tx * h, y + ry * w - ty * h, z + rz * w - tz * h);
		int d = this.point(bone, x + rx * w + tx * h, y + ry * w + ty * h, z + rz * w + tz * h);
		this.quad(a, b, c, d, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, this.back, this.belly, this.belly, this.back, this.waveFrom);
		return this;
	}

	/** A ball (an eye's, a knob): longer or flatter as one likes. */
	Sculptor ball(int bone, float x, float y, float z, float rx, float ry, float rz, int around, int rings) {
		Tube t = this.tube(around, Math.max(0.05F, rz * 2.0F));
		t.tip(bone, x, y, z - rz);

		for (int i = 1; i < rings; i++) {
			float a = Mth.PI * i / rings;
			float k = Mth.sin(a);
			t.ring(bone, x, y, z - Mth.cos(a) * rz, rx * k, ry * k, ry * k);
		}

		t.tip(bone, x, y, z + rz).done();
		return this;
	}

	/** A box (for what somebody built). */
	Sculptor box(int bone, float x0, float y0, float z0, float x1, float y1, float z1) {
		return this.box(bone, x0, y0, z0, x1, y1, z1, MeshBuilder.ALL);
	}

	Sculptor box(int bone, float x0, float y0, float z0, float x1, float y1, float z1, int faces) {
		int[] p = new int[8];

		for (int i = 0; i < 8; i++) {
			p[i] = this.point(bone, (i & 1) == 0 ? x0 : x1, (i & 2) == 0 ? y0 : y1, (i & 4) == 0 ? z0 : z1);
		}

		if ((faces & MeshBuilder.SOUTH) != 0) {
			this.face(p[6], p[4], p[5], p[7], 1.0F);
		}

		if ((faces & MeshBuilder.NORTH) != 0) {
			this.face(p[3], p[1], p[0], p[2], 0.94F);
		}

		if ((faces & MeshBuilder.EAST) != 0) {
			this.face(p[7], p[5], p[1], p[3], 0.97F);
		}

		if ((faces & MeshBuilder.WEST) != 0) {
			this.face(p[2], p[0], p[4], p[6], 0.97F);
		}

		if ((faces & MeshBuilder.UP) != 0) {
			this.face(p[2], p[6], p[7], p[3], 1.0F);
		}

		if ((faces & MeshBuilder.DOWN) != 0) {
			this.face(p[4], p[0], p[1], p[5], 0.85F);
		}

		return this;
	}

	private void face(int a, int b, int c, int d, float k) {
		int t = shade(this.back, k);
		int l = shade(this.belly, k);
		this.quad(a, b, c, d, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, t, l, l, t, this.waveFrom);
	}
}
