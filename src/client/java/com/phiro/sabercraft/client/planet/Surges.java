package com.phiro.sabercraft.client.planet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.VoyageSounds;
import com.phiro.sabercraft.planet.Surge;

/**
 * Phase 34: what is seen and heard where one of the great singers comes up: the surface swells, tears
 * along its back, throws spray, runs off it and goes on in waves ({@link Surge}). On the fog sea the
 * painter of the air does the surface, in real water a skin of water that lies over the blocks. All of it
 * follows the body, so it happens when the body does it, however long a film or a track takes.
 */
public final class Surges {
	private static final int[] CLOUDS = {EffectsTiles.PUFF_A, EffectsTiles.PUFF_B, EffectsTiles.PUFF_C};
	private static final int PALE = 0xE2F0F0;
	/** Torn water catches whatever light there is, also in a dark cave. */
	private static final float SPRAY = 0.74F;

	/** One body and its water. */
	private static final class One {
		final Surge surge;
		final Surge.Body body;
		/** Height of the calm surface. */
		double surface;
		Skin skin;

		One(Surge surge, Surge.Body body, double surface) {
			this.surge = surge;
			this.body = body;
			this.surface = surface;
		}
	}

	private static final Map<Integer, One> ALL = new HashMap<>();

	private Surges() {
	}

	static void clear() {
		ALL.clear();
	}

	/** How much higher the fog sea stands at a place of the planet's map just now. */
	static double height(double x, double z, float partial) {
		return ALL.isEmpty() ? 0.0 : Surge.height(sea(partial), x, z);
	}

	/** The waves on the fog sea. */
	static List<Surge.Wave> sea(float partial) {
		List<Surge.Wave> list = new ArrayList<>();

		for (One one : ALL.values()) {
			if (one.surge.kind() == Surge.Kind.SEA) {
				list.addAll(one.surge.waves(partial));
			}
		}

		if (list.size() > Surge.MOST) {
			list.sort((a, b) -> Double.compare(Math.abs(b.hump()) + b.crest(), Math.abs(a.hump()) + a.crest()));
			return list.subList(0, Surge.MOST);
		}

		return list;
	}

	static void tick(Minecraft client) {
		ClientLevel level = client.level;
		BlockPos origin = OsmaraClient.origin();

		if (level == null || client.player == null || origin == null || OsmaraClient.space()) {
			ALL.clear();
			return;
		}

		Set<Integer> here = new HashSet<>();

		for (ActorView a : ActorScene.actors()) {
			if (!a.model.equals("singer") || a.def.scale() < 0.7F) {
				continue;
			}

			double[] at = a.told();

			if (Mth.square(at[0] + origin.getX() - client.player.getX()) + Mth.square(at[2] + origin.getZ() - client.player.getZ()) > 210.0 * 210.0) {
				continue;
			}

			here.add(a.id);
			One one = ALL.get(a.id);

			if (one == null || one.surge.calm()) {
				one = find(level, origin, at, one);

				if (one == null) {
					ALL.remove(a.id);
					continue;
				}

				ALL.put(a.id, one);
			}

			if (one.surge.kind() == Surge.Kind.SEA) {
				one.surface = OsmaraClient.tide(1.0F);
			}

			Surge.Beat beat = one.surge.tick(at[0], at[1], at[2], at[3], at[4], one.surface);

			if (one.surge.kind() == Surge.Kind.POOL && (one.skin == null || one.skin.age++ % 40 == 0 && !one.surge.calm())) {
				Skin before = one.skin;
				one.skin = new Skin(level, origin, one.surge.x(), one.surge.z(), one.surface);
				one.skin.age = before == null ? 1 : before.age;
			}

			if (beat != null) {
				beat(level, origin, one, beat);
			}

			flows(level, origin, one, at);
		}

		// (Waves go on for a while when whoever made them has gone.)
		for (Map.Entry<Integer, One> e : ALL.entrySet()) {
			if (!here.contains(e.getKey())) {
				e.getValue().surge.rest();
			}
		}

		ALL.entrySet().removeIf(e -> !here.contains(e.getKey()) && e.getValue().surge.calm());
	}

	/** Which surface is over (or round) it: real water there, or the fog sea; null: none. */
	private static One find(ClientLevel level, BlockPos origin, double[] at, One before) {
		Surge.Body body = Surge.Body.SINGER;
		double yaw = Math.toRadians(at[3]);
		double pitch = Math.toRadians(at[4]);
		double far = body.half() * 0.9;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		for (double s = far; s >= -far; s -= far * 0.5) {
			int x = Mth.floor(at[0] - Math.sin(yaw) * Math.cos(pitch) * s) + origin.getX();
			int z = Mth.floor(at[2] + Math.cos(yaw) * Math.cos(pitch) * s) + origin.getZ();
			int y = Mth.floor(at[1] - Math.sin(pitch) * s);

			for (int up = 20; up >= -2; up--) {
				pos.set(x, y + up, z);

				if (level.getFluidState(pos).is(FluidTags.WATER) && level.getBlockState(pos.above()).isAir()) {
					double surface = y + up + 0.89;
					return before != null && before.surge.kind() == Surge.Kind.POOL && before.surface == surface ? before : new One(new Surge(Surge.Kind.POOL, body), body, surface);
				}
			}
		}

		double tide = OsmaraClient.tide(1.0F);

		if (tide <= 0.0 || at[1] > tide + 30.0 || at[1] < tide - 60.0 || OsmaraAir.indoors(at[0], tide, at[2])) {
			return null;
		}

		return before != null && before.surge.kind() == Surge.Kind.SEA ? before : new One(new Surge(Surge.Kind.SEA, body), body, tide);
	}

	// --- Spray ---------------------------------------------------------------------------------------------

	private static double spread(RandomSource random) {
		return random.nextDouble() * 2.0 - 1.0;
	}

	/** What happens once: when it begins to rise, when it breaks through, when it goes under. */
	private static void beat(ClientLevel level, BlockPos origin, One one, Surge.Beat beat) {
		Surge s = one.surge;
		boolean sea = s.kind() == Surge.Kind.SEA;
		Vec3 at = new Vec3(s.x() + origin.getX(), one.surface, s.z() + origin.getZ());
		float power = (float) s.power();

		switch (beat) {
			case SWELLS -> VoyageSounds.play("voyage.deep_swell", (sea ? 1.5F : 2.0F) * Math.min(1.0F, power), sea ? 0.92F : 1.0F, at);
			case BREAKS -> {
				VoyageSounds.play("voyage.deep_breaks", (sea ? 1.5F : 2.6F) * power, sea ? 1.12F : 0.86F, at);
				VoyageSounds.play("voyage.deep_runs", (sea ? 1.3F : 2.2F) * Math.min(1.0F, power), sea ? 1.1F : 0.92F, at);
				crown(level, origin, one, power);
			}
			case CLOSES -> {
				VoyageSounds.play("voyage.deep_closes", (sea ? 1.4F : 2.0F) * Math.min(1.0F, 0.4F + power), sea ? 1.05F : 0.9F, at);
				crown(level, origin, one, 0.5F * power);
			}
		}
	}

	/** The edge of the hole in the surface: a place on it, and the way out from the body (t runs once round, 0..1). */
	private static Vec3[] edge(One one, double t, double more) {
		Surge s = one.surge;
		double half = s.half();
		double girth = s.girth() + more;
		double round = Math.PI * girth;
		double whole = 2.0 * round + 4.0 * half;
		double at = t * whole;
		double along;
		double across;
		double nx;
		double nz;

		if (at < 2.0 * half) {
			along = at - half;
			across = girth;
			nx = 0.0;
			nz = 1.0;
		} else if (at < 2.0 * half + round) {
			double a = Math.PI * 0.5 - (at - 2.0 * half) / girth;
			nx = Math.cos(a);
			nz = Math.sin(a);
			along = half + nx * girth;
			across = nz * girth;
		} else if (at < 4.0 * half + round) {
			along = half - (at - 2.0 * half - round);
			across = -girth;
			nx = 0.0;
			nz = -1.0;
		} else {
			double a = -Math.PI * 0.5 - (at - 4.0 * half - round) / girth;
			nx = Math.cos(a);
			nz = Math.sin(a);
			along = -half + nx * girth;
			across = nz * girth;
		}

		double wx = s.wayX();
		double wz = s.wayZ();
		return new Vec3[] {new Vec3(s.x() + wx * along - wz * across, one.surface, s.z() + wz * along + wx * across), new Vec3(wx * nx - wz * nz, 0.0, wz * nx + wx * nz)};
	}

	/** It tears: water is thrown up and out all along the edge, and a low cloud of spray rolls away from it. */
	private static void crown(ClientLevel level, BlockPos origin, One one, float power) {
		RandomSource random = level.getRandom();
		boolean sea = one.surge.kind() == Surge.Kind.SEA;
		double up = (sea ? 0.26 : 0.42) * Math.sqrt(power);
		double out = sea ? 0.12 : 0.15;
		int n = Puffs.count((sea ? 150 : 210) * power);

		for (int i = 0; i < n; i++) {
			Vec3[] e = edge(one, (i + random.nextDouble()) / n, spread(random) * 0.5);
			double v = 0.35 + 0.65 * random.nextDouble();
			Vec3 at = e[0].add(origin.getX(), 0.2, origin.getZ());
			// Heavy drops, and a few strings of water that hang together for a moment.
			boolean string = i % 4 == 0;
			Puffs.add(at, string ? EffectsTiles.PUFF_C : EffectsTiles.DROP).speed(e[1].x * out * v + spread(random) * 0.03, up * (0.45 + 0.75 * random.nextDouble()), e[1].z * out * v + spread(random) * 0.03).gravity(0.0165).drag(0.985)
					.size(string ? 0.45 : 0.28 + 0.25 * random.nextDouble(), string ? 1.4 : 0.6 + 0.45 * random.nextDouble()).stretch(string ? 5.0 : 0.0).life((sea ? 24 : 34) + random.nextInt(14)).in(2).turn(random.nextInt(360), spread(random) * 4.0)
					.colour(PALE).lit(level, SPRAY).alpha(string ? 0.62 : 0.9);
		}

		n = Puffs.count((sea ? 44 : 40) * power);

		for (int i = 0; i < n; i++) {
			Vec3[] e = edge(one, (i + random.nextDouble()) / n, 0.6);
			double v = 0.07 + 0.06 * random.nextDouble();
			Puffs.add(e[0].add(origin.getX(), 0.35, origin.getZ()), CLOUDS[random.nextInt(3)]).speed(e[1].x * v, 0.012 + 0.03 * random.nextDouble(), e[1].z * v).drag(0.95)
					.size(0.8, 2.2 + 1.3 * random.nextDouble()).life(34 + random.nextInt(26)).in(3).turn(random.nextInt(360), spread(random) * 1.4).colour(PALE).lit(level, 0.62F).alpha(sea ? 0.36 : 0.40);
		}
	}

	/** What goes on all the while: boiling over whoever comes, froth round the body, water that runs off it, waves that reach the walls. */
	private static void flows(ClientLevel level, BlockPos origin, One one, double[] at) {
		Surge s = one.surge;
		RandomSource random = level.getRandom();
		boolean sea = s.kind() == Surge.Kind.SEA;

		if (!s.out()) {
			double swell = s.swelling();

			if (swell > 0.12 && s.high() > -s.girth() * 2.0) {
				int n = Puffs.count((sea ? 1.6 : 3.0) * swell);

				for (int i = 0; i < n; i++) {
					Vec3[] e = edge(one, random.nextDouble(), -s.girth() * random.nextDouble());
					double high = Surge.height(s.waves(1.0), e[0].x, e[0].z);
					Puffs.add(e[0].add(origin.getX(), high + 0.12, origin.getZ()), random.nextInt(3) == 0 ? EffectsTiles.PUFF_B : EffectsTiles.PUFF_C).flat().speed(e[1].x * 0.035, 0.006, e[1].z * 0.035).drag(0.98)
							.size(0.3, 1.3 + random.nextDouble()).life(22 + random.nextInt(16)).in(5).turn(random.nextInt(360), spread(random) * 1.5).colour(PALE).lit(level, 0.6F).alpha(0.42 * swell);
				}
			}

			return;
		}

		double fresh = Math.exp(-s.since() / (sea ? 70.0 : 60.0));
		double much = (0.16 + 0.84 * fresh) * Math.min(1.0, 0.35 + s.power());

		// Froth and small drops where the body cuts the surface.
		int n = Puffs.count((sea ? 4.6 : 6.0) * much);

		for (int i = 0; i < n; i++) {
			Vec3[] e = edge(one, random.nextDouble(), 0.4 + 0.7 * random.nextDouble());
			double high = Surge.height(s.waves(1.0), e[0].x, e[0].z);
			Vec3 from = e[0].add(origin.getX(), high + 0.1, origin.getZ());
			Puffs.add(from, CLOUDS[random.nextInt(3)]).speed(e[1].x * 0.045, 0.008 + 0.012 * random.nextDouble(), e[1].z * 0.045).drag(0.96).size(0.35, 1.0 + 0.7 * random.nextDouble()).life(20 + random.nextInt(18)).in(3)
					.turn(random.nextInt(360), spread(random) * 2.0).colour(PALE).lit(level, 0.66F).alpha(0.34 + 0.22 * much);

			if (i % 2 == 0) {
				Puffs.add(from, EffectsTiles.DROP).speed(e[1].x * 0.05 + spread(random) * 0.02, 0.07 + 0.10 * random.nextDouble() * much, e[1].z * 0.05 + spread(random) * 0.02).gravity(0.014).drag(0.98).size(0.2, 0.42).life(15 + random.nextInt(9))
						.turn(random.nextInt(360), spread(random) * 5.0).colour(PALE).lit(level, SPRAY).alpha(0.8);
			}
		}

		// Water that runs off: down its flanks, in strings.
		runs(level, origin, one, at, much);

		if (!sea) {
			slaps(level, origin, one);
		}
	}

	private static void runs(ClientLevel level, BlockPos origin, One one, double[] at, double much) {
		RandomSource random = level.getRandom();
		Surge.Body body = one.body;
		double yaw = Math.toRadians(at[3]);
		double pitch = Math.toRadians(at[4]);
		double fx = -Math.sin(yaw) * Math.cos(pitch);
		double fy = -Math.sin(pitch);
		double fz = Math.cos(yaw) * Math.cos(pitch);
		// Its left and its back.
		double lx = Math.cos(yaw);
		double lz = Math.sin(yaw);
		double ux = fy * lz;
		double uy = fz * lx - fx * lz;
		double uz = -fy * lx;
		boolean steep = Math.abs(fy) > 0.5;
		int n = Puffs.count((one.surge.kind() == Surge.Kind.SEA ? 12.0 : 22.0) * much);

		for (int i = 0; i < n * 3 && n > 0; i++) {
			double s = spread(random) * body.half() * 0.92;
			double thick = body.thick(s);
			// (Round the body; lying, only over its back and its flanks.)
			double a = steep ? random.nextDouble() * Math.PI * 2.0 : Math.PI * (0.5 + spread(random) * 0.44);
			double side = Math.cos(a) * body.breadth() * thick * 1.03;
			double over = Math.sin(a);
			over *= over > 0.0 ? body.back() * thick * 1.03 : body.belly() * thick * 1.03;
			double x = at[0] + fx * s + lx * side + ux * over;
			double y = at[1] + fy * s + uy * over;
			double z = at[2] + fz * s + lz * side + uz * over;
			double high = y - one.surface;

			if (high < 0.3 || random.nextInt(3) != 0) {
				continue;
			}

			double nx = lx * Math.cos(a) + ux * Math.sin(a);
			double nz = lz * Math.cos(a) + uz * Math.sin(a);
			boolean string = random.nextInt(3) != 0;
			// (It falls as far as the surface, no further.)
			int life = Math.max(6, (int) Math.min(46.0, Math.sqrt(2.0 * high / (string ? 0.018 : 0.012))));
			Puffs.add(x + origin.getX(), y, z + origin.getZ(), string ? EffectsTiles.PUFF_C : EffectsTiles.DROP).speed(nx * 0.045, steep ? 0.02 : -0.01, nz * 0.045).gravity(string ? 0.018 : 0.012).drag(0.99)
					.size(string ? 0.14 : 0.18, string ? 0.34 : 0.42).stretch(string ? 5.5 : 0.0).life(life).in(3).turn(random.nextInt(360), spread(random) * 2.0).colour(PALE).lit(level, 0.68F).alpha(string ? 0.7 : 0.65);
		}
	}

	/** Waves that come to a wall go up it. */
	private static void slaps(ClientLevel level, BlockPos origin, One one) {
		RandomSource random = level.getRandom();
		Skin skin = one.skin;

		if (skin == null) {
			return;
		}

		for (Surge.Wave w : one.surge.waves(1.0)) {
			if (w.hump() != 0.0 || w.crest() < 0.22) {
				continue;
			}

			for (int i = 0; i < 40; i++) {
				double a = Math.PI * 2.0 * i / 40.0;
				double x = w.x() + Math.cos(a) * w.ring();
				double z = w.z() + Math.sin(a) * w.ring();

				if (skin.water(x, z) && !skin.water(x + Math.cos(a) * 0.32, z + Math.sin(a) * 0.32) && random.nextInt(3) != 0) {
					Vec3 from = new Vec3(x + origin.getX(), one.surface + 0.3, z + origin.getZ());
					double hard = Math.min(1.0, w.crest());

					for (int k = Puffs.count(3.0 * hard + 0.6); k > 0; k--) {
						Puffs.add(from, k % 2 == 0 ? EffectsTiles.PUFF_C : EffectsTiles.DROP).speed(-Math.cos(a) * 0.03 + spread(random) * 0.03, (0.07 + 0.12 * random.nextDouble()) * (0.5 + hard), -Math.sin(a) * 0.03 + spread(random) * 0.03).gravity(0.013)
								.drag(0.975).size(0.2, 0.8).life(16 + random.nextInt(10)).in(2).turn(random.nextInt(360), spread(random) * 4.0).colour(PALE).lit(level, 0.66F).alpha(0.65);
					}
				}
			}
		}
	}

	// --- The skin of real water ----------------------------------------------------------------------------

	/** Where there is water at that height round a place, and how light it is there. */
	static final class Skin {
		static final int CELLS = 64;
		static final double CELL = 0.8;
		final double x0;
		final double z0;
		final double surface;
		private final boolean[] water = new boolean[(CELLS + 1) * (CELLS + 1)];
		private final float[] light = new float[(CELLS + 1) * (CELLS + 1)];
		int age;

		/** For what has no world: water everywhere the test says. */
		Skin(double x, double z, double surface, java.util.function.BiPredicate<Double, Double> wet, float light) {
			this.x0 = x - CELLS * CELL / 2.0;
			this.z0 = z - CELLS * CELL / 2.0;
			this.surface = surface;

			for (int i = 0; i < this.water.length; i++) {
				this.water[i] = wet.test(this.x0 + i % (CELLS + 1) * CELL, this.z0 + i / (CELLS + 1) * CELL);
				this.light[i] = light;
			}
		}

		Skin(ClientLevel level, BlockPos origin, double x, double z, double surface) {
			this(x, z, surface, (px, pz) -> {
				BlockPos pos = BlockPos.containing(px + origin.getX(), surface - 0.5, pz + origin.getZ());
				return level.getFluidState(pos).is(FluidTags.WATER);
			}, 1.0F);

			for (int i = 0; i < this.water.length; i++) {
				if (this.water[i]) {
					this.light[i] = Math.max(0.30F, Puffs.brightness(level, new Vec3(this.x0 + i % (CELLS + 1) * CELL + origin.getX(), surface + 0.6, this.z0 + i / (CELLS + 1) * CELL + origin.getZ())));
				}
			}
		}

		boolean water(double x, double z) {
			int i = (int) Math.round((x - this.x0) / CELL);
			int k = (int) Math.round((z - this.z0) / CELL);
			return i >= 0 && k >= 0 && i <= CELLS && k <= CELLS && this.water[k * (CELLS + 1) + i];
		}
	}

	static void draw(MeshBuilder b, float partial, Vec3 eye, Frustum frustum) {
		if (ALL.isEmpty()) {
			return;
		}

		Vec3 world = Minecraft.getInstance().gameRenderer.mainCamera().position();

		for (One one : ALL.values()) {
			if (one.skin == null || one.surge.calm()) {
				continue;
			}

			double x = one.skin.x0 + world.x - eye.x;
			double z = one.skin.z0 + world.z - eye.z;
			double wide = Skin.CELLS * Skin.CELL;

			if (frustum.isVisible(new AABB(x, one.surface - 1.0, z, x + wide, one.surface + 5.0, z + wide))) {
				ClientLevel level = Minecraft.getInstance().level;
				paint(b, one.skin, one.surge.waves(partial), level == null ? 0.0 : (level.getGameTime() % 24000L + partial) / 20.0);
			}
		}
	}

	private static final int DEEP = 0x12363B;
	private static final int BACK = 0x3F8C88;
	private static final int SHINE = 0xB6E6DC;
	private static final int FOAM = 0xE6F4F2;

	/** The water itself, as it stands now: dark in its troughs, lit on its backs, white where it is torn. */
	static void paint(MeshBuilder b, Skin skin, List<Surge.Wave> waves, double seconds) {
		int n = Skin.CELLS + 1;
		float[] high = new float[n * n];
		float[] torn = new float[n * n];

		for (int i = 0; i < high.length; i++) {
			double x = skin.x0 + i % n * Skin.CELL;
			double z = skin.z0 + i / n * Skin.CELL;
			double h = Surge.height(waves, x, z);
			// (Small, quick ripples on all that is in motion.)
			double stir = Math.min(1.0, Math.abs(h) * 1.6);
			h += stir * 0.10 * (Math.sin(x * 2.3 + seconds * 5.1) * Math.sin(z * 2.9 - seconds * 4.3) + 0.6 * Math.sin((x + z) * 4.1 + seconds * 7.0));
			high[i] = (float) h;
			torn[i] = (float) Surge.froth(waves, x, z);
		}

		float[] corners = new float[20];
		int[] colours = new int[4];
		int white = InteriorAtlas.WHITE;

		for (int k = 0; k < Skin.CELLS; k++) {
			for (int i = 0; i < Skin.CELLS; i++) {
				int[] at = {k * n + i, (k + 1) * n + i, (k + 1) * n + i + 1, k * n + i + 1};
				float most = 0.0F;
				float foam = 0.0F;
				boolean wet = false;

				for (int c : at) {
					most = Math.max(most, high[c]);
					foam = Math.max(foam, torn[c]);
					wet |= skin.water[c];
				}

				if (!wet || most < 0.012F && foam < 0.02F) {
					continue;
				}

				for (int c = 0; c < 4; c++) {
					int p = at[c];
					int px = p % n;
					int pz = p / n;
					float h = Math.max(0.015F, high[p]);
					corners[c * 5] = (float) (skin.x0 + px * Skin.CELL);
					corners[c * 5 + 1] = (float) skin.surface + h;
					corners[c * 5 + 2] = (float) (skin.z0 + pz * Skin.CELL);
					corners[c * 5 + 3] = MeshBuilder.atlasU(white, 0.5F);
					corners[c * 5 + 4] = MeshBuilder.atlasV(white, 0.5F);
					float dx = (high[pz * n + Math.min(n - 1, px + 1)] - high[pz * n + Math.max(0, px - 1)]) / (float) (2.0 * Skin.CELL);
					float dz = (high[Math.min(n - 1, pz + 1) * n + px] - high[Math.max(0, pz - 1) * n + px]) / (float) (2.0 * Skin.CELL);
					float light = skin.light[p];
					// Light from above and from the hall (north of it); what turns to it shines.
					float slope = Mth.clamp(0.42F + h * 0.16F + dz * 0.55F + dx * 0.18F, 0.0F, 1.0F);
					int tone = mix(DEEP, BACK, slope);
					float glint = Mth.clamp((dz * 1.1F + dx * 0.3F - 0.30F) * 2.0F, 0.0F, 1.0F);
					tone = Puffs.shade(mix(tone, SHINE, glint * 0.55F), light);
					// (White where it is torn, in rags.)
					float rag = Mth.clamp((torn[p] * 1.1F + 0.55F * rags(skin.x0 + px * Skin.CELL, skin.z0 + pz * Skin.CELL, seconds) - 0.66F) * 1.9F, 0.0F, 1.0F);
					tone = mix(tone, Puffs.shade(FOAM, Math.max(0.62F, light)), rag * 0.72F);
					float a = Mth.clamp(Math.abs(high[p]) * 5.0F + foam * 0.5F + rag, 0.0F, 1.0F) * 0.92F;
					colours[c] = (int) (a * 255.0F) << 24 | tone;
				}

				b.raw(MeshBuilder.Layer.HOLO, corners, 0.0F, 1.0F, 0.0F, colours, -1, 0);

				if (foam < 0.03F) {
					continue;
				}

				// Foam: torn rags over four cells each, two sheets of them that drift over each other.
				for (int sheet = 0; sheet < 2; sheet++) {
					int span = sheet == 0 ? 4 : 6;
					int tile = sheet == 0 ? EffectsTiles.PUFF_B : EffectsTiles.PUFF_A;
					int turn = (Math.floorDiv(i, span) * 7 + Math.floorDiv(k, span) * 13 + sheet) & 3;

					for (int c = 0; c < 4; c++) {
						int p = at[c];
						float u = (float) (Math.floorMod(i, span) + (p % n - i)) / span;
						float v = (float) (Math.floorMod(k, span) + (p / n - k)) / span;
						float q = (turn & 1) == 0 ? u : 1.0F - u;
						float r = (turn & 2) == 0 ? v : 1.0F - v;
						corners[c * 5 + 1] = (float) skin.surface + Math.max(0.015F, high[p]) + 0.03F + 0.02F * sheet;
						corners[c * 5 + 3] = MeshBuilder.atlasU(tile, 0.12F + 0.76F * q);
						corners[c * 5 + 4] = MeshBuilder.atlasV(tile, 0.12F + 0.76F * r);
						float a = Mth.clamp(torn[p] * 1.25F, 0.0F, 1.0F) * (sheet == 0 ? 0.95F : 0.7F);
						colours[c] = (int) (a * 255.0F) << 24 | Puffs.shade(FOAM, Math.max(0.5F, skin.light[p]));
					}

					b.raw(MeshBuilder.Layer.HOLO, corners, 0.0F, 1.0F, 0.0F, colours, -1, 0);
				}
			}
		}
	}

	/** Uneven, and drifting slowly: 0..1. */
	private static float rags(double x, double z, double seconds) {
		double a = Math.sin(x * 1.9 + seconds * 0.9 + 1.7 * Math.sin(z * 1.1)) * Math.sin(z * 2.3 - seconds * 0.7 + 1.3 * Math.sin(x * 0.8));
		double b = Math.sin((x - z) * 2.6 + seconds * 1.6) * Math.sin((x + z) * 2.1 - seconds);
		return (float) (0.5 + 0.34 * a + 0.16 * b);
	}

	private static int mix(int a, int b, float t) {
		return OsmaraSky.lerp(t, a, b);
	}
}
