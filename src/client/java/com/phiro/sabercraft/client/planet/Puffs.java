package com.phiro.sabercraft.client.planet;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;

/**
 * Phase 34: the small flying things of the second chapter's effects: dust, smoke, sparks, drops,
 * leaves. Each is a picture that faces the eye, moves for a while and fades. Made with a few words:
 * {@code Puffs.add(at, EffectsTiles.PUFF_A).speed(0, 0.1, 0).size(0.4, 1.6).life(30).colour(0xC8B898).alpha(0.5F)}.
 */
public final class Puffs {
	private static final int MOST = 1600;
	private static final List<Puff> ALL = new ArrayList<>();
	private static final Puff NONE = new Puff();
	private static final BlockPos.MutableBlockPos CELL = new BlockPos.MutableBlockPos();

	private static final Vector3f UP = new Vector3f(0.0F, 1.0F, 0.0F);

	/** Where the thing flies to on which it happens now (blocks a tick): what comes of it goes along. */
	private static double carryX;
	private static double carryY;
	private static double carryZ;

	private Puffs() {
	}

	/** Everything that is added from now on goes along with something that flies that fast (0 0 0: with nothing). */
	public static void carry(double x, double y, double z) {
		carryX = x;
		carryY = y;
		carryZ = z;
	}

	/** One of them. Places are world coordinates, times ticks, sizes blocks (half a side). */
	public static final class Puff {
		private double x;
		private double y;
		private double z;
		private double x0;
		private double y0;
		private double z0;
		private double vx;
		private double vy;
		private double vz;
		private double cx;
		private double cy;
		private double cz;
		private float gravity;
		private float drag = 0.96F;
		private float from = 0.2F;
		private float to = 0.2F;
		private float roll;
		private float spin;
		private float stretch;
		private float alpha = 1.0F;
		private int tile;
		private int colour = 0xFFFFFF;
		private int age;
		private int life = 20;
		private int in = 1;
		private boolean light;
		private boolean solid;
		private boolean bounce;
		private boolean flat;

		public Puff speed(double x, double y, double z) {
			this.vx = x;
			this.vy = y;
			this.vz = z;
			return this;
		}

		public Puff speed(Vec3 v) {
			return this.speed(v.x, v.y, v.z);
		}

		/** Size at the beginning and at the end. */
		public Puff size(double from, double to) {
			this.from = (float) from;
			this.to = (float) to;
			return this;
		}

		public Puff life(int ticks) {
			this.life = Math.max(1, ticks);
			return this;
		}

		public Puff colour(int rgb) {
			this.colour = rgb;
			return this;
		}

		/** Colour as it looks in the light of the place where it is (dust, smoke; not what shines). */
		/** The same, but never darker than so much: something pale and great that catches whatever light there is. */
		public Puff lit(ClientLevel level, float least) {
			this.colour = shade(this.colour, Math.max(least, brightness(level, new Vec3(this.x, this.y, this.z))));
			return this;
		}

		public Puff lit(ClientLevel level) {
			this.colour = shade(this.colour, brightness(level, new Vec3(this.x, this.y, this.z)));
			return this;
		}

		public Puff alpha(double alpha) {
			this.alpha = (float) alpha;
			return this;
		}

		public Puff gravity(double perTick) {
			this.gravity = (float) perTick;
			return this;
		}

		/** What is left of its speed after a tick (0.96). */
		public Puff drag(double drag) {
			this.drag = (float) drag;
			return this;
		}

		public Puff turn(double degrees, double perTick) {
			this.roll = (float) degrees;
			this.spin = (float) perTick;
			return this;
		}

		/** Fades in over so many ticks. */
		public Puff in(int ticks) {
			this.in = Math.max(1, ticks);
			return this;
		}

		/** Added light (for the "light" tiles). */
		public Puff light() {
			this.light = true;
			return this;
		}

		/** A solid piece (cut out, lit by the world). */
		public Puff solid() {
			this.solid = true;
			return this;
		}

		/** Drawn long along its way: so many ticks of it. */
		public Puff stretch(double ticks) {
			this.stretch = (float) ticks;
			return this;
		}

		/** Stays on the ground it falls on. */
		public Puff bounce() {
			this.bounce = true;
			return this;
		}

		/** Lies flat over the ground instead of facing the eye. */
		public Puff flat() {
			this.flat = true;
			return this;
		}
	}

	/** A new one at a place in the world. */
	public static Puff add(Vec3 at, int tile) {
		return add(at.x, at.y, at.z, tile);
	}

	public static Puff add(double x, double y, double z, int tile) {
		if (ALL.size() >= MOST) {
			return NONE;
		}

		Puff p = new Puff();
		p.x = p.x0 = x;
		p.y = p.y0 = y;
		p.z = p.z0 = z;
		p.cx = carryX;
		p.cy = carryY;
		p.cz = carryZ;
		p.tile = tile;
		ALL.add(p);
		return p;
	}

	/** How many of what one would like to show the player's settings allow. */
	public static int count(double wanted) {
		double share = switch (Minecraft.getInstance().options.particles().get()) {
			case ALL -> 1.0;
			case DECREASED -> 0.5;
			case MINIMAL -> 0.2;
		};
		RandomSource random = random();
		double n = wanted * share;
		return (int) n + (random.nextDouble() < n - (int) n ? 1 : 0);
	}

	static RandomSource random() {
		ClientLevel level = Minecraft.getInstance().level;
		return level == null ? RandomSource.create() : level.getRandom();
	}

	/** How bright a lit thing is at a place, 0..1. */
	public static float brightness(ClientLevel level, Vec3 at) {
		BlockPos pos = BlockPos.containing(at);
		float day = OsmaraClient.space() ? 0.9F : OsmaraClient.active() ? OsmaraSky.number(OsmaraClient.hour(1.0F), 0) : 1.0F - level.getSkyDarken() / 15.0F;
		float sky = level.getBrightness(LightLayer.SKY, pos) / 15.0F * day;
		float block = level.getBrightness(LightLayer.BLOCK, pos) / 15.0F;
		return Mth.clamp(Math.max(sky * sky * 0.3F + sky * 0.7F, block * block * 0.85F) + 0.06F, 0.0F, 1.0F);
	}

	public static int shade(int rgb, float f) {
		return (int) ((rgb >> 16 & 255) * f) << 16 | (int) ((rgb >> 8 & 255) * f) << 8 | (int) ((rgb & 255) * f);
	}

	public static void clear() {
		ALL.clear();
	}

	/** How many there are now. */
	public static int size() {
		return ALL.size();
	}

	/** Whether there are any. */
	public static boolean any() {
		return !ALL.isEmpty();
	}

	public static void tick(Minecraft client) {
		ClientLevel level = client.level;

		if (level == null) {
			ALL.clear();
			return;
		}

		ALL.removeIf(p -> ++p.age >= p.life);

		for (Puff p : ALL) {
			p.x0 = p.x;
			p.y0 = p.y;
			p.z0 = p.z;
			p.vy -= p.gravity;
			p.vx *= p.drag;
			p.vy *= p.drag;
			p.vz *= p.drag;
			// (The air, or nothing, holds it back a little.)
			p.cx *= 0.975;
			p.cy *= 0.975;
			p.cz *= 0.975;

			if (p.bounce) {
				CELL.set(Mth.floor(p.x + p.vx), Mth.floor(p.y + p.vy), Mth.floor(p.z + p.vz));

				if (!level.getBlockState(CELL).getCollisionShape(level, CELL).isEmpty()) {
					p.vy = Math.abs(p.vy) > 0.12 ? -p.vy * 0.35 : 0.0;
					p.vx *= 0.55;
					p.vz *= 0.55;
					p.spin *= 0.4F;

					if (p.vy == 0.0) {
						p.gravity = 0.0F;
					}

					continue;
				}
			}

			p.x += p.vx + p.cx;
			p.y += p.vy + p.cy;
			p.z += p.vz + p.cz;
			p.roll += p.spin;
		}
	}

	/** How much of something can be seen through fog and dust, by the way from the eye (planet's map heights). */
	static float clear(double eyeY, double y, double far, float tide, float weather) {
		double path = far * weather * weather * 0.05;

		if (tide > 0.0F) {
			double in = tide - y;
			double eye = tide - eyeY;

			if (in > 0.0 && eye > 0.0) {
				path += far * 0.12;
			} else if (in > 0.0 || eye > 0.0) {
				path += far * Math.max(in, eye) / Math.max(0.01, Math.abs(y - eyeY)) * 0.14;
			}
		}

		return (float) Math.exp(-path);
	}

	/** Draws them all; the pen's zero is the corner of the place. */
	public static void draw(MeshBuilder b, float partial, Vec3 eye, Frustum frustum) {
		if (ALL.isEmpty()) {
			return;
		}

		Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
		Vector3f right = new Vector3f(camera.leftVector()).negate();
		Vector3f up = new Vector3f(camera.upVector());
		Vector3f ahead = new Vector3f(camera.forwardVector());
		Vec3 world = camera.position();
		double ox = eye.x - world.x;
		double oz = eye.z - world.z;
		// (Aboard the ships of the first chapter there is no fog either.)
		boolean space = OsmaraClient.space();
		boolean aboard = !OsmaraClient.active();
		float tide = space ? 0.0F : OsmaraClient.tide(partial);
		float weather = space ? 0.0F : OsmaraClient.weather(partial);
		// (Within a room there is no fog between the eye and what flies in it, however deep it lies.)
		BlockPos origin = space || aboard ? null : OsmaraClient.origin();
		boolean room = origin != null && OsmaraAir.indoors(world.x - origin.getX(), world.y, world.z - origin.getZ());
		Vector3f du = new Vector3f();
		Vector3f dv = new Vector3f();
		Vector3f o = new Vector3f();
		b.shadedAs(UP);

		for (Puff p : ALL) {
			double wx = p.x0 + (p.x - p.x0) * partial;
			double wy = p.y0 + (p.y - p.y0) * partial;
			double wz = p.z0 + (p.z - p.z0) * partial;
			float dx = (float) (wx - world.x);
			float dy = (float) (wy - world.y);
			float dz = (float) (wz - world.z);
			float far = Mth.sqrt(dx * dx + dy * dy + dz * dz);
			float t = (p.age + partial) / p.life;
			float size = p.from + (p.to - p.from) * (1.0F - (1.0F - t) * (1.0F - t));

			if (dx * ahead.x + dy * ahead.y + dz * ahead.z < -size || far > 260.0F && !space) {
				continue;
			}

			float a = p.alpha * Math.min(1.0F, (p.age + partial) / p.in) * (1.0F - t * t) * (aboard || room && OsmaraAir.indoors(wx - origin.getX(), wy, wz - origin.getZ()) ? 1.0F : clear(world.y, wy, far, tide, weather));

			// (Big soft ones do not cut through the eye.)
			if (!p.light && size > 0.3F) {
				a *= Mth.clamp((far - 0.3F) / (size * 1.6F), 0.0F, 1.0F);
			} else if (p.light && !p.flat && size > 0.1F) {
				// (Nor do lights blind it: a bolt that hits oneself.)
				a *= Mth.clamp((far - 0.1F) / (size * 1.5F), 0.0F, 1.0F);
			}

			if (a < 0.006F) {
				continue;
			}

			if (p.flat) {
				float turn = (p.roll + p.spin * partial) * Mth.DEG_TO_RAD;
				float c = Mth.cos(turn) * size;
				float s = Mth.sin(turn) * size;
				du.set(c, 0.0F, s);
				dv.set(s, 0.0F, -c);
			} else if (p.stretch > 0.0F) {
				dv.set((float) p.vx, (float) p.vy, (float) p.vz).mul(p.stretch * 0.5F);

				if (dv.length() < size) {
					dv.normalize(size);
				}

				du.set(dx, dy, dz).cross(dv);

				if (du.lengthSquared() < 1.0E-8F) {
					continue;
				}

				du.normalize(size);
			} else {
				float turn = (p.roll + p.spin * partial) * Mth.DEG_TO_RAD;
				float c = Mth.cos(turn) * size;
				float s = Mth.sin(turn) * size;
				du.set(right.x * c + up.x * s, right.y * c + up.y * s, right.z * c + up.z * s);
				dv.set(up.x * c - right.x * s, up.y * c - right.y * s, up.z * c - right.z * s);
			}

			o.set((float) (wx + ox), (float) wy, (float) (wz + oz)).sub(du).add(dv);
			b.fit(p.tile).twoSided(p.flat);

			if (p.light) {
				b.layer(MeshBuilder.Layer.LIGHT).fullBright().colour(shade(p.colour, Math.min(1.0F, a)));
			} else if (p.solid) {
				b.layer(MeshBuilder.Layer.SOLID).worldLight().colour(p.colour);
			} else {
				b.layer(MeshBuilder.Layer.HOLO).fullBright().colourAlpha((int) (Math.min(1.0F, a) * 255.0F) << 24 | p.colour);
			}

			b.rect(o, new Vector3f(du).mul(2.0F), new Vector3f(dv).mul(-2.0F));
		}

		b.twoSided(false).white().shadedAs(null);
	}
}
