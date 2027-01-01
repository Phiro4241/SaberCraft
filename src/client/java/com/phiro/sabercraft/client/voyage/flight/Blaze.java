package com.phiro.sabercraft.client.voyage.flight;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;

/**
 * Phase 34: fire for the films: the same flashes, flames, smoke and sparks as in a flight ({@link Sparks}), but worked
 * out from the film's time alone: the same picture at the same moment, however the film was reached. All times in ticks.
 */
public final class Blaze {
	private static final int HOT = 0xFFF4D6;
	private static final int YELLOW = 0xFFC468;
	private static final int ORANGE = 0xFF8A38;
	private static final int EMBER = 0x8E2C12;
	private static final int SOOT = 0x2E2A2A;

	private final MeshBuilder b;
	private final Vector3f right;
	private final Vector3f up;
	private final Vector3f to;
	private final Vector3f eye;
	private final List<Puff> puffs = new ArrayList<>();

	private record Puff(float x, float y, float z, float r, float turn, int tile, int argb, float glow, double far) {
	}

	/** A pen in the scene and the camera there (degrees). */
	public Blaze(MeshBuilder b, Vector3f eye, float yaw, float pitch) {
		double a = Math.toRadians(yaw);
		double p = Math.toRadians(pitch);
		Vector3f ahead = new Vector3f((float) (-Math.sin(a) * Math.cos(p)), (float) -Math.sin(p), (float) (Math.cos(a) * Math.cos(p)));
		this.b = b;
		this.eye = eye;
		this.right = new Vector3f((float) -Math.cos(a), 0.0F, (float) -Math.sin(a));
		this.up = new Vector3f(this.right).cross(ahead).normalize();
		this.to = new Vector3f(this.right).cross(this.up).negate();
	}

	/** A colour made darker. */
	public static int shade(int colour, float k) {
		return Sparks.shade(colour, k);
	}

	/** What a flame looks like that has burnt for a part (0..1) of its time. */
	private static int heat(float t) {
		return t < 0.18F ? Sparks.mix(HOT, YELLOW, t / 0.18F) : t < 0.42F ? Sparks.mix(YELLOW, ORANGE, (t - 0.18F) / 0.24F) : t < 0.75F ? Sparks.mix(ORANGE, EMBER, (t - 0.42F) / 0.33F)
				: Sparks.mix(EMBER, SOOT, (t - 0.75F) / 0.25F);
	}

	private static Vector3f any(Random random) {
		return new Vector3f((float) random.nextGaussian(), (float) random.nextGaussian(), (float) random.nextGaussian());
	}

	/** Light round a place, as large as r. */
	public void shine(Vector3f at, float r, int colour, float k) {
		if (k <= 0.01F) {
			return;
		}

		if (r > this.eye.distance(at) * 0.20F) {
			this.glow(at, r, colour, k);
		} else {
			this.b.layer(Layer.LIGHT).fullBright().fit(EffectsTiles.DOT).colour(Sparks.shade(colour, k));
			Sparks.board(this.b, at.x, at.y, at.z, r, 0.0F, this.right, this.up, this.to);
		}
	}

	/** The same where it fills much of the picture: smooth, not the dots of a small picture drawn large. */
	private void glow(Vector3f at, float r, int colour, float k) {
		float[] radii = {0.0F, 0.07F, 0.16F, 0.28F, 0.44F, 0.66F, 1.0F};
		int parts = 24;

		for (int i = 0; i < parts; i++) {
			for (int j = 0; j + 1 < radii.length; j++) {
				float k0 = k * soft(radii[j]);
				float k1 = k * soft(radii[j + 1]);
				this.sheet(new Vector3f[] {this.round(at, radii[j + 1] * r, i, parts), this.round(at, radii[j + 1] * r, i + 1, parts), this.round(at, radii[j] * r, i + 1, parts), this.round(at, radii[j] * r, i, parts)},
						new float[] {k1, k1, k0, k0}, colour, false);
			}
		}
	}

	private static float soft(float d) {
		float e = (1.0F - d) * (1.0F - d);
		return e * e * 0.75F + e * 0.25F;
	}

	private Vector3f round(Vector3f at, float r, int i, int parts) {
		double a = Math.PI * 2.0 * i / parts;
		return new Vector3f(at).add(new Vector3f(this.right).mul((float) Math.cos(a) * r)).add(new Vector3f(this.up).mul((float) Math.sin(a) * r));
	}

	/** The same with rays. */
	public void flare(Vector3f at, float r, int colour, float k, float turn) {
		if (k > 0.01F && r > this.eye.distance(at) * 0.20F) {
			// (Large in the picture: rays of their own, each another length.)
			for (int i = 0; i < 11; i++) {
				double a = Math.toRadians(turn) + Math.PI * 2.0 * i / 11.0 + Math.sin(i * 7.3) * 0.16;
				float far = r * (0.62F + 0.38F * (float) Math.abs(Math.sin(i * 3.7 + 1.0)));
				float wide = r * (0.045F + 0.03F * (float) Math.abs(Math.sin(i * 5.1)));
				Vector3f way = new Vector3f(this.right).mul((float) Math.cos(a)).add(new Vector3f(this.up).mul((float) Math.sin(a)));
				Vector3f side = new Vector3f(way).cross(this.to).normalize(wide);
				Vector3f tip = new Vector3f(way).mul(far).add(at);
				Vector3f mid = new Vector3f(way).mul(far * 0.16F).add(at);
				this.sheet(new Vector3f[] {at, new Vector3f(mid).add(side), tip, mid}, new float[] {k * 0.8F, 0.0F, 0.0F, k * 0.5F}, colour, true);
				this.sheet(new Vector3f[] {at, mid, tip, new Vector3f(mid).sub(side)}, new float[] {k * 0.8F, k * 0.5F, 0.0F, 0.0F}, colour, true);
			}

			this.shine(at, r * 0.5F, colour, k * 0.8F);
		} else if (k > 0.01F) {
			this.b.layer(Layer.LIGHT).fullBright().fit(EffectsTiles.FLARE).colour(Sparks.shade(colour, k));
			Sparks.board(this.b, at.x, at.y, at.z, r, turn, this.right, this.up, this.to);
		}
	}

	/** One cloud of fire; t: how much of its time is over. */
	private void fire(Vector3f at, float r, float t, float turn, int tile) {
		if (t <= 0.0F || t >= 1.0F) {
			return;
		}

		float k = Math.min(1.0F, (1.0F - t) * 2.2F);
		this.puff(at, r, turn, tile, Math.round(k * 240.0F) << 24 | heat(t), t < 0.6F ? (0.6F - t) * 0.55F : 0.0F);
	}

	private void puff(Vector3f at, float r, float turn, int tile, int argb, float glow) {
		if (argb >>> 24 > 3) {
			this.puffs.add(new Puff(at.x, at.y, at.z, r, turn, Sparks.PUFFS[tile], argb, glow, this.eye.distanceSquared(at)));
		}
	}

	/** Something that flies off and leaves a line of light. */
	private void spark(Vector3f at, Vector3f way, float wide, int colour, float k) {
		Vector3f side = new Vector3f(way).cross(this.to);

		if (side.lengthSquared() < 1.0E-6F || k < 0.02F) {
			return;
		}

		side.normalize(wide);
		Vector3f q = new Vector3f(at).sub(way);
		this.b.layer(Layer.LIGHT).fullBright().fit(EffectsTiles.STREAK).colour(Sparks.shade(colour, k));
		this.b.quad(new Vector3f(q).add(side), new Vector3f(at).add(side), new Vector3f(at).sub(side), new Vector3f(q).sub(side), 0.0F, 0.0F, 1.0F, 1.0F, new Vector3f(this.to).negate());
	}

	/** A blast breaks out of a hull: {@code out} the way it bursts, {@code age} since then (negative: not yet). */
	public void burst(Vector3f at, Vector3f out, float size, float age, long seed) {
		if (age < 0.0F || age > 78.0F) {
			return;
		}

		Random random = new Random(seed * 7919L + 17L);
		Vector3f middle = new Vector3f(out).mul(size * 0.35F).add(at);

		if (age < 12.0F) {
			float k = 1.0F - age / 12.0F;
			this.flare(middle, size * (1.6F + age * 0.10F), HOT, k * k, random.nextFloat() * 360.0F);
			this.shine(middle, size * 3.4F, 0xFFB468, k * k * 0.8F);
		}

		for (int i = 0; i < 11; i++) {
			float late = i < 4 ? 0.0F : random.nextFloat() * 6.0F;
			float life = 20.0F + random.nextFloat() * 20.0F;
			Vector3f way = any(random).mul(0.42F).add(new Vector3f(out).mul(0.55F + random.nextFloat() * 0.75F)).mul(size);
			float r = size * (0.30F + random.nextFloat() * 0.34F);
			float turn = random.nextFloat() * 360.0F + age * (random.nextFloat() - 0.5F) * 3.0F;
			int tile = random.nextInt(3);
			float t = (age - late) / life;

			if (t > 0.0F && t < 1.0F) {
				float go = 1.0F - (float) Math.exp(-3.2F * t);
				this.fire(way.mul(go).add(at), r * (0.45F + 0.95F * (float) Math.sqrt(t)), t, turn, tile);
			}
		}

		for (int i = 0; i < 7; i++) {
			float late = 7.0F + random.nextFloat() * 9.0F;
			float life = 36.0F + random.nextFloat() * 24.0F;
			Vector3f way = any(random).mul(0.5F).add(new Vector3f(out).mul(0.7F + random.nextFloat() * 1.1F)).mul(size);
			float r = size * (0.42F + random.nextFloat() * 0.42F);
			float turn = random.nextFloat() * 360.0F + age * (random.nextFloat() - 0.5F) * 2.0F;
			int tile = random.nextInt(3);
			int tone = Sparks.mix(0x2A2626, 0x4C4644, random.nextFloat());
			float t = (age - late) / life;

			if (t > 0.0F && t < 1.0F) {
				this.puff(way.mul((float) Math.sqrt(t)).add(at), r * (0.6F + 0.9F * t), turn, tile, Math.round((float) Math.sin(Math.PI * Math.sqrt(t)) * 130.0F) << 24 | tone, 0.0F);
			}
		}

		for (int i = 0; i < 15; i++) {
			float life = 18.0F + random.nextFloat() * 30.0F;
			Vector3f way = any(random).mul(0.055F).add(new Vector3f(out).mul(0.05F + random.nextFloat() * 0.16F)).mul(size);
			float t = age / life;

			if (t < 1.0F) {
				this.spark(new Vector3f(way).mul(age * (1.0F - 0.35F * t)).add(at), new Vector3f(way).mul(2.2F), size * 0.030F, i % 3 == 0 ? 0xFFFFFF : 0xFFB45A, 1.0F - t * t);
			}
		}

		for (int i = 0; i < 7; i++) {
			Vector3f way = any(random).mul(0.03F).add(new Vector3f(out).mul(0.03F + random.nextFloat() * 0.07F)).mul(size);
			float s = size * (0.03F + random.nextFloat() * 0.06F);
			float spin = (random.nextFloat() - 0.5F) * 34.0F;

			if (age < 70.0F) {
				float k = age > 56.0F ? (70.0F - age) / 14.0F : 1.0F;
				this.chip(way.mul(age).add(at), s * k, age * spin, Math.max(0.0F, 1.0F - age / 30.0F));
			}
		}
	}

	/** A torn plate, its edges glowing at first. */
	public void chip(Vector3f at, float s, float turn, float glow) {
		this.b.push().translate(at.x, at.y, at.z).rotateY(turn).rotateX(turn * 0.7F + 20.0F);
		this.b.layer(Layer.SOLID).worldLight().fit(ShipsTiles.FIGHTER_DARK).colour(0xA8A4A0).box(-s, -s * 0.16, -s * 0.7, s, s * 0.16, s * 0.7);

		if (glow > 0.02F) {
			this.b.layer(Layer.LIGHT).fullBright().fit(InteriorAtlas.WHITE).colour(Sparks.shade(ORANGE, glow * 0.9F)).box(-s * 1.02, -s * 0.18, -s * 0.72, s * 1.02, s * 0.18, s * 0.72);
		}

		this.b.pop();
	}

	/** A fire that burns on in a breach; {@code k} 0..1: how strong. */
	public void burn(Vector3f at, Vector3f out, float size, float time, float k, long seed) {
		if (k < 0.03F) {
			return;
		}

		Random random = new Random(seed * 104729L + 3L);
		float flicker = 0.78F + 0.14F * (float) Math.sin(time * 0.9F + seed) + 0.08F * (float) Math.sin(time * 2.3F + seed * 1.7F);
		this.shine(new Vector3f(out).mul(size * 0.3F).add(at), size * 2.6F, ORANGE, 0.55F * k * flicker);
		int count = 9;

		for (int i = 0; i < count; i++) {
			float life = 20.0F + random.nextFloat() * 10.0F;
			float clock = time / life + i / (float) count;
			float t = clock - (float) Math.floor(clock);
			Random turn = new Random(seed * 31L + i * 131L + (long) Math.floor(clock) * 7L);
			Vector3f way = any(turn).mul(0.20F).add(new Vector3f(out).mul(1.3F + turn.nextFloat() * 0.7F)).mul(size * t);
			Vector3f foot = any(turn).mul(size * 0.22F);
			float r = size * (0.26F + 0.5F * t) * (0.7F + turn.nextFloat() * 0.5F);

			if (t < 0.55F) {
				this.fire(way.add(foot).add(at), r * k, 0.08F + t * 1.3F, turn.nextFloat() * 360.0F + time, turn.nextInt(3));
			} else {
				this.puff(way.add(foot).add(at), r * 1.2F * k, turn.nextFloat() * 360.0F, turn.nextInt(3), Math.round((1.0F - t) / 0.45F * 95.0F * k) << 24 | 0x332E2E, 0.0F);
			}
		}
	}

	/** The great one: a ship's core goes; it grows to {@code size} while its fire burns down over {@code life}. */
	public void core(Vector3f at, float size, float age, float life, long seed) {
		if (age < 0.0F || age > life) {
			return;
		}

		float whole = age / life;
		float grown = size * (0.16F + 0.84F * (1.0F - (float) Math.exp(-age / life * 4.2F)));
		float first = Math.max(0.0F, 1.0F - age / 30.0F);
		this.shine(at, size * 3.2F, 0xFFE2B8, first);
		this.shine(at, grown * 2.1F, ORANGE, 0.85F * (1.0F - whole) * (1.0F - whole));
		this.flare(at, size * (0.5F + age * 0.04F), 0xFFFFFF, Math.max(0.0F, 1.0F - age / 13.0F), seed * 40.0F);
		Random random = new Random(seed * 15485863L);

		for (int i = 0; i < 130; i++) {
			Vector3f way = any(random).normalize();
			float deep = (float) Math.cbrt(random.nextFloat());
			float own = 0.72F + random.nextFloat() * 0.28F;
			float turn = random.nextFloat() * 360.0F + age * (random.nextFloat() - 0.5F) * 1.2F;
			float r = grown * (0.17F + 0.19F * random.nextFloat()) * (1.35F - 0.5F * deep);
			int tile = random.nextInt(3);
			// (What is far out has cooled first; what is deep inside burns longest.)
			float t = Math.min(0.999F, whole / own * (0.62F + 0.38F * deep) + 0.10F * deep * Math.min(1.0F, age / 10.0F));
			way.mul(grown * deep * (0.86F + 0.28F * own)).mul(1.0F, 0.72F, 1.0F).add(at);

			if (t < 0.72F) {
				this.fire(way, r, 0.02F + t, turn, tile);
			} else {
				this.puff(way, r * 1.15F, turn, tile, Math.round(Math.min(1.0F, (1.0F - t) * 3.4F) * 150.0F) << 24 | Sparks.mix(0x4A2A20, 0x2A2626, (t - 0.72F) / 0.28F), 0.0F);
			}
		}

		for (int i = 0; i < 70; i++) {
			Vector3f way = any(random).normalize().mul(size * (0.014F + 0.020F * random.nextFloat()));
			float own = life * (0.35F + 0.6F * random.nextFloat());

			if (age < own) {
				float t = age / own;
				this.spark(new Vector3f(way).mul(age).add(at), new Vector3f(way).mul(4.5F), size * 0.008F, i % 3 == 0 ? 0xFFFFFF : 0xFFB45A, 1.0F - t * t);
			}
		}
	}

	/**
	 * A ring of light that races out over a plane (its way up: {@code normal}), soft at its edges, uneven round it;
	 * {@code k} 0..1: how bright.
	 */
	public void ring(Vector3f at, Vector3f normal, float radius, float wide, float k, int colour, long seed) {
		if (k < 0.01F) {
			return;
		}

		Vector3f n = new Vector3f(normal).normalize();
		Vector3f u = new Vector3f(n).cross(Math.abs(n.y) < 0.9F ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(1.0F, 0.0F, 0.0F)).normalize();
		Vector3f v = new Vector3f(n).cross(u).normalize();
		int parts = 128;
		float[] radii = {radius - wide * 2.6F, radius - wide * 0.9F, radius - wide * 0.15F, radius + wide * 0.35F};
		float[] bright = {0.0F, 0.34F, 1.0F, 0.0F};

		for (int i = 0; i < parts; i++) {
			float e0 = uneven(i, parts, seed);
			float e1 = uneven(i + 1, parts, seed);

			for (int j = 0; j < 3; j++) {
				if (radii[j + 1] > 0.0F) {
					this.sheet(new Vector3f[] {on(at, u, v, n, i, parts, Math.max(0.0F, radii[j]), 0.0F), on(at, u, v, n, i + 1, parts, Math.max(0.0F, radii[j]), 0.0F), on(at, u, v, n, i + 1, parts, radii[j + 1], 0.0F),
							on(at, u, v, n, i, parts, radii[j + 1], 0.0F)}, new float[] {bright[j] * e0 * k, bright[j] * e1 * k, bright[j + 1] * e1 * k, bright[j + 1] * e0 * k}, colour, true);
				}
			}

			// (It has a height as well, so that it is not lost from the side.)
			for (int j = -1; j <= 1; j += 2) {
				this.sheet(new Vector3f[] {on(at, u, v, n, i, parts, radius, 0.0F), on(at, u, v, n, i + 1, parts, radius, 0.0F), on(at, u, v, n, i + 1, parts, radius - wide * 0.3F, j * wide * 0.55F),
						on(at, u, v, n, i, parts, radius - wide * 0.3F, j * wide * 0.55F)}, new float[] {0.7F * e0 * k, 0.7F * e1 * k, 0.0F, 0.0F}, colour, true);
			}
		}
	}

	private static float uneven(int i, int parts, long seed) {
		double a = Math.PI * 2.0 * i / parts;
		return (float) (0.72 + 0.13 * Math.sin(a * 5.0 + seed) + 0.09 * Math.sin(a * 13.0 + seed * 2.1) + 0.06 * Math.sin(a * 29.0 + seed * 0.7));
	}

	private static Vector3f on(Vector3f at, Vector3f u, Vector3f v, Vector3f n, int i, int parts, float r, float high) {
		double a = Math.PI * 2.0 * i / parts;
		return new Vector3f(at).add(new Vector3f(u).mul((float) Math.cos(a) * r)).add(new Vector3f(v).mul((float) Math.sin(a) * r)).add(new Vector3f(n).mul(high));
	}

	/** Light between four corners, each as bright as it is told; {@code both}: seen from behind as well. */
	private void sheet(Vector3f[] p, float[] k, int colour, boolean both) {
		float u = MeshBuilder.atlasU(InteriorAtlas.WHITE, 0.5F);
		float v = MeshBuilder.atlasV(InteriorAtlas.WHITE, 0.5F);
		float[] front = new float[20];
		float[] back = new float[20];
		int[] shade = new int[4];
		int[] other = new int[4];

		for (int i = 0; i < 4; i++) {
			Vector3f at = this.b.point(p[i].x, p[i].y, p[i].z);
			int c = 0xFF000000 | Sparks.shade(colour, k[i]);
			put(front, i, at, u, v);
			put(back, 3 - i, at, u, v);
			shade[i] = c;
			other[3 - i] = c;
		}

		this.b.raw(Layer.LIGHT, front, 0.0F, 1.0F, 0.0F, shade, -1, 0);

		if (both) {
			this.b.raw(Layer.LIGHT, back, 0.0F, 1.0F, 0.0F, other, -1, 0);
		}
	}

	private static void put(float[] out, int i, Vector3f at, float u, float v) {
		out[i * 5] = at.x;
		out[i * 5 + 1] = at.y;
		out[i * 5 + 2] = at.z;
		out[i * 5 + 3] = u;
		out[i * 5 + 4] = v;
	}

	/** Steam let off somewhere: a few white clouds that swell and are gone. */
	public void steam(Vector3f at, Vector3f out, float size, float age, float life, long seed) {
		if (age < 0.0F || age > life) {
			return;
		}

		Random random = new Random(seed * 6151L);

		for (int i = 0; i < 12; i++) {
			Vector3f way = any(random).mul(0.5F).add(new Vector3f(out).mul(0.6F + random.nextFloat())).mul(size);
			float own = life * (0.5F + 0.5F * random.nextFloat());
			float r = size * (0.25F + 0.3F * random.nextFloat());
			float turn = random.nextFloat() * 360.0F + age * (random.nextFloat() - 0.5F) * 3.0F;
			int tile = random.nextInt(3);
			float t = age / own;

			if (t < 1.0F) {
				this.puff(way.mul((float) Math.sqrt(t)).add(at), r * (0.5F + 1.4F * t), turn, tile, Math.round((1.0F - t) * (1.0F - t) * 150.0F) << 24 | 0xDCE4EC, 0.0F);
			}
		}
	}

	/** Draws the clouds, the farthest first. */
	public void end() {
		this.puffs.sort(Comparator.comparingDouble((Puff p) -> -p.far));

		for (Puff p : this.puffs) {
			this.b.layer(Layer.HOLO).fullBright().fit(p.tile).colourAlpha(p.argb);
			Sparks.board(this.b, p.x, p.y, p.z, p.r, p.turn, this.right, this.up, this.to);

			if (p.glow > 0.02F) {
				this.b.layer(Layer.LIGHT).fit(EffectsTiles.DOT).colour(Sparks.shade(p.argb & 0xFFFFFF, p.glow * 0.5F));
				Sparks.board(this.b, p.x, p.y, p.z, p.r * 1.5F, 0.0F, this.right, this.up, this.to);
			}
		}

		this.puffs.clear();
		this.b.layer(Layer.SOLID).worldLight().white().fit(InteriorAtlas.WHITE);
	}
}
