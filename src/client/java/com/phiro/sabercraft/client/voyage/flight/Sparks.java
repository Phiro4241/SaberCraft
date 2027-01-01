package com.phiro.sabercraft.client.voyage.flight;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.joml.Vector3f;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;

/** Phase 34: fire, sparks, scrap and rings of light where something is hit in space. */
final class Sparks {
	private static final int MOST = 420;
	/** No flash or cloud is wider than this part of its distance (each way from its middle). */
	private static final float WIDEST = 0.42F;
	static final int[] PUFFS = {EffectsTiles.PUFF_A, EffectsTiles.PUFF_B, EffectsTiles.PUFF_C};

	private enum Sort {
		FLASH, FIRE, SMOKE, SPARK, CHIP, RING
	}

	private static final class One {
		Sort sort;
		double x;
		double y;
		double z;
		double vx;
		double vy;
		double vz;
		float size;
		float grows;
		int colour;
		int age;
		int life;
		float turn;
		float spin;
		int tile;
		int delay;
	}

	private final List<One> all = new ArrayList<>();
	private final Random random;

	Sparks(Random random) {
		this.random = random;
	}

	void clear() {
		this.all.clear();
	}

	private One add(Sort sort, Vec3 at, Vec3 move, float size, float grows, int colour, int life) {
		One o = new One();
		o.sort = sort;
		o.x = at.x;
		o.y = at.y;
		o.z = at.z;
		o.vx = move.x;
		o.vy = move.y;
		o.vz = move.z;
		o.size = size;
		o.grows = grows;
		o.colour = colour;
		o.life = Math.max(1, life);
		o.turn = this.random.nextFloat() * 360.0F;
		o.spin = (this.random.nextFloat() - 0.5F) * 5.0F;
		o.tile = this.random.nextInt(3);

		if (this.all.size() < MOST) {
			this.all.add(o);
		}

		return o;
	}

	private Vec3 any(double r) {
		return new Vec3(this.random.nextGaussian() * r, this.random.nextGaussian() * r, this.random.nextGaussian() * r);
	}

	/** A ship breaks up. */
	void blast(Vec3 at, Vec3 move, double size) {
		Vec3 drift = move.scale(0.55);
		this.add(Sort.FLASH, at, drift, (float) (size * 5.5), 0.1F, 0xFFF2D8, 7);
		this.add(Sort.FLASH, at, drift, (float) (size * 2.6), 0.3F, 0xFFC070, 14);
		this.add(Sort.RING, at, drift, (float) (size * 0.8), (float) (size * 0.42), 0xFFB878, 18);

		for (int i = 0; i < 9; i++) {
			One o = this.add(Sort.FIRE, at.add(this.any(size * 0.35)), drift.add(this.any(size * 0.045)), (float) (size * (0.7 + this.random.nextDouble() * 0.7)), 0.03F, 0xFF9A48, 16 + this.random.nextInt(16));
			o.delay = this.random.nextInt(5);
		}

		for (int i = 0; i < 6; i++) {
			One o = this.add(Sort.SMOKE, at.add(this.any(size * 0.5)), drift.add(this.any(size * 0.03)), (float) (size * (0.9 + this.random.nextDouble())), 0.03F, 0x4A4442, 34 + this.random.nextInt(26));
			o.delay = 5 + this.random.nextInt(6);
		}

		for (int i = 0; i < 16; i++) {
			this.add(Sort.SPARK, at, drift.add(this.any(size * 0.16)), 0.10F + 0.10F * (float) size, 0.0F, i % 3 == 0 ? 0xFFFFFF : 0xFFB45A, 14 + this.random.nextInt(18));
		}

		for (int i = 0; i < 10; i++) {
			One o = this.add(Sort.CHIP, at.add(this.any(size * 0.3)), move.scale(0.7).add(this.any(size * 0.075)), (float) (size * (0.10 + this.random.nextDouble() * 0.24)), 0.0F, 0xFFFFFF, 60 + this.random.nextInt(50));
			o.spin = (this.random.nextFloat() - 0.5F) * 40.0F;
		}
	}

	/** A bolt lands. */
	void hit(Vec3 at, Vec3 move, int colour, boolean shield) {
		this.add(Sort.FLASH, at, move, shield ? 1.8F : 1.3F, 0.15F, colour, 5);

		if (shield) {
			this.add(Sort.RING, at, move, 0.5F, 0.35F, colour, 9);
		}

		for (int i = 0; i < 5; i++) {
			this.add(Sort.SPARK, at, move.add(this.any(0.28)), 0.07F, 0.0F, 0xFFD08A, 7 + this.random.nextInt(8));
		}
	}

	/** Smoke and fire that something damaged leaves behind it. */
	void trail(Vec3 at, Vec3 move, double size) {
		this.add(Sort.FIRE, at.add(this.any(size * 0.1)), move.scale(0.5), (float) size * 0.6F, 0.02F, 0xFF8A3C, 8);
		this.add(Sort.SMOKE, at.add(this.any(size * 0.15)), move.scale(0.4), (float) size * 0.6F, 0.05F, 0x3E3A3A, 28);
	}

	/** Only sparks, in a direction. */
	void shower(Vec3 at, Vec3 way, int count) {
		for (int i = 0; i < count; i++) {
			this.add(Sort.SPARK, at, way.add(this.any(0.16)), 0.06F, 0.0F, 0xFFC878, 8 + this.random.nextInt(12));
		}
	}

	/** Torn-off plates that turn over and over. */
	void pieces(Vec3 at, Vec3 way, double size, int count) {
		for (int i = 0; i < count; i++) {
			One o = this.add(Sort.CHIP, at.add(this.any(0.4)), way.scale(0.7 + 0.6 * this.random.nextDouble()).add(this.any(0.12)), (float) (size * (0.25 + 0.75 * this.random.nextDouble())), 0.0F, 0xFFFFFF, 50 + this.random.nextInt(40));
			o.spin = (this.random.nextFloat() - 0.5F) * 46.0F;
		}
	}

	/** Light that swells and is gone: a core that bursts. */
	void flash(Vec3 at, double size, int colour, int life) {
		this.add(Sort.FLASH, at, Vec3.ZERO, (float) size, 0.06F, colour, life);
	}

	void ring(Vec3 at, double size, double grows, int colour, int life) {
		One o = this.add(Sort.RING, at, Vec3.ZERO, (float) size, (float) grows, colour, life);
		o.spin = 0.0F;
	}

	void tick() {
		this.all.removeIf(o -> {
			if (o.delay > 0) {
				o.delay--;
				return false;
			}

			o.x += o.vx;
			o.y += o.vy;
			o.z += o.vz;
			o.turn += o.spin;

			if (o.sort == Sort.SPARK || o.sort == Sort.FIRE) {
				o.vx *= 0.94;
				o.vy *= 0.94;
				o.vz *= 0.94;
			}

			return ++o.age >= o.life;
		});
	}

	/** right and up: those of the camera. */
	/** (What goes up right before one's eyes stays small enough to see past it: who comes next, and the way.) */
	void draw(MeshBuilder b, float partial, Vector3f right, Vector3f up, Vec3 eye) {
		Vector3f to = new Vector3f(right).cross(up).negate();

		for (One o : this.all) {
			if (o.delay > 0) {
				continue;
			}

			float age = o.age + partial;
			float t = Math.min(1.0F, age / o.life);
			float x = (float) (o.x + o.vx * (partial - 1.0F));
			float y = (float) (o.y + o.vy * (partial - 1.0F));
			float z = (float) (o.z + o.vz * (partial - 1.0F));
			float most = (float) eye.distanceTo(new Vec3(x, y, z)) * WIDEST;

			switch (o.sort) {
				case FLASH -> {
					float k = (1.0F - t) * (1.0F - t);
					b.layer(Layer.LIGHT).fullBright().fit(EffectsTiles.DOT).colour(shade(o.colour, k));
					board(b, x, y, z, Math.min(most, o.size * (1.0F + o.grows * age)), o.turn, right, up, to);
				}
				case FIRE -> {
					float k = (1.0F - t);
					int hot = mix(0xFFF0C0, mix(o.colour, 0x8A2A10, Math.min(1.0F, t * 1.2F)), Math.min(1.0F, t * 3.0F));
					float r = Math.min(most * 0.8F, o.size * (0.5F + 0.9F * (float) Math.sqrt(t) + o.grows * age));
					b.layer(Layer.HOLO).fullBright().fit(PUFFS[o.tile]).colourAlpha(Math.round(Math.min(1.0F, k * 1.5F) * 235.0F) << 24 | hot);
					board(b, x, y, z, r, o.turn, right, up, to);
					b.layer(Layer.LIGHT).fit(EffectsTiles.DOT).colour(shade(hot, k * 0.35F));
					board(b, x, y, z, r * 1.5F, o.turn, right, up, to);
				}
				case SMOKE -> {
					float k = (float) Math.sin(Math.PI * Math.sqrt(t)) * 0.5F;
					b.layer(Layer.HOLO).fullBright().fit(PUFFS[o.tile]).colourAlpha(Math.round(k * 255.0F) << 24 | o.colour);
					board(b, x, y, z, Math.min(most * 0.8F, o.size * (0.6F + 0.9F * t + o.grows * age * 0.3F)), o.turn, right, up, to);
				}
				case RING -> {
					float k = (1.0F - t) * (1.0F - t);
					b.layer(Layer.LIGHT).fullBright().fit(EffectsTiles.RING).colour(shade(o.colour, k));
					board(b, x, y, z, o.size + o.grows * age, o.turn, right, up, to);
				}
				case SPARK -> {
					Vector3f p = new Vector3f(x, y, z);
					Vector3f way = new Vector3f((float) o.vx, (float) o.vy, (float) o.vz);

					if (way.lengthSquared() < 1.0E-6F) {
						continue;
					}

					Vector3f q = new Vector3f(p).sub(new Vector3f(way).mul(1.8F));
					Vector3f side = new Vector3f(way).cross(to).normalize().mul(o.size);
					b.layer(Layer.LIGHT).fullBright().fit(EffectsTiles.STREAK).colour(shade(o.colour, 1.0F - t * t));
					b.quad(new Vector3f(q).add(side), new Vector3f(p).add(side), new Vector3f(p).sub(side), new Vector3f(q).sub(side), 0.0F, 0.0F, 1.0F, 1.0F, new Vector3f(to).negate());
				}
				case CHIP -> {
					float s = o.size * (t > 0.8F ? (1.0F - t) * 5.0F : 1.0F);
					b.push().translate(x, y, z).rotateY(o.turn).rotateX(o.turn * 0.7F);
					b.layer(Layer.SOLID).worldLight().fit(o.tile == 0 ? ShipsTiles.FIGHTER_DARK : ShipsTiles.FIGHTER).colour(0xA8A4A0).box(-s, -s * 0.18, -s * 0.7, s, s * 0.18, s * 0.7);
					b.pop();
				}
			}
		}

		b.layer(Layer.SOLID).worldLight().white().fit(InteriorAtlas.WHITE);
	}

	public static void board(MeshBuilder b, float x, float y, float z, float r, float turn, Vector3f right, Vector3f up, Vector3f to) {
		float c = (float) Math.cos(Math.toRadians(turn)) * r;
		float s = (float) Math.sin(Math.toRadians(turn)) * r;
		Vector3f u = new Vector3f(right).mul(c).add(new Vector3f(up).mul(s));
		Vector3f v = new Vector3f(right).mul(-s).add(new Vector3f(up).mul(c));
		Vector3f p = new Vector3f(x, y, z);
		b.quad(new Vector3f(p).sub(u).add(v), new Vector3f(p).add(u).add(v), new Vector3f(p).add(u).sub(v), new Vector3f(p).sub(u).sub(v), 0.0F, 0.0F, 1.0F, 1.0F, new Vector3f(to).negate());
	}

	public static int shade(int colour, float k) {
		k = Math.max(0.0F, Math.min(1.0F, k));
		return Math.round((colour >> 16 & 255) * k) << 16 | Math.round((colour >> 8 & 255) * k) << 8 | Math.round((colour & 255) * k);
	}

	public static int mix(int a, int b, float t) {
		return Math.round((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t) << 16 | Math.round((a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t) << 8 | Math.round((a & 255) * (1 - t) + (b & 255) * t);
	}
}
