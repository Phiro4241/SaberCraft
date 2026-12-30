package com.phiro.sabercraft.planet.area.trench;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Loose;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the forest of kelp that turned to stone, on the Trench's floor under its cracked roof of rock: trunks with
 * branches and crowns whose light never went out, black pools, the ground of the crabs, a diver's camp in a niche, a nest
 * high in the greatest plant with rope bridges to both walls.
 */
final class Kelp {
	private static final BlockState STEM = OsmaraBlocks.KELPSTONE.state();
	private static final BlockState LIT = OsmaraBlocks.KELPSTONE_LIT.state();
	/** The great plant that carries the nest. */
	private static final double GX = 661.5;
	private static final double GZ = 270.5;
	private static final int NEST = 37;

	private Kelp() {
	}

	/** x, z, height, radius, lean east, lean south. */
	private static final double[][] TRUNKS = {
			{GX, GZ, 25, 2.3, 0, 0},
			{651.5, 262.5, 17, 1.4, 1.5, -1},
			{645.5, 251.5, 13, 1.2, -1, 1},
			{656.5, 250.5, 18, 1.5, -1.5, 0.5},
			{664.5, 256.0, 15, 1.1, 1, 1.5},
			{637.0, 243.5, 14, 1.2, 1, 0},
			{648.0, 241.0, 16, 1.4, 0.5, -1},
			{671.5, 266.0, 14, 1.1, 1, -1},
			{669.5, 279.5, 19, 1.5, 1.5, 0.5},
			{655.0, 283.0, 20, 1.5, -1, 0},
			{677.5, 285.5, 17, 1.3, 1, 1},
			{683.5, 295.5, 16, 1.4, 1.5, -0.5},
			{662.0, 291.5, 24, 1.6, 0.5, 1.5},
			{673.5, 302.5, 26, 1.7, -1, -1},
			{676.0, 311.0, 15, 1.1, 0.5, 0},
			{699.0, 299.0, 13, 1.1, 0.5, 1},
			{631.5, 233.5, 12, 1.1, 0, 1},
			{642.0, 230.0, 15, 1.3, 1, -1},
			{666.5, 315.5, 14, 1.2, 0, 0}};

	static void build(Canvas c) {
		pools(c);

		for (int i = 0; i < TRUNKS.length; i++) {
			double[] t = TRUNKS[i];
			trunk(c, t[0], t[1], t[2], t[3], t[4], t[5], i);
		}

		nest(c);
		ground(c);
		roof(c);
		camp(c);
		c.mark("trench.kelp", 658.5, c.ground(658.5, 277.5, 40), 277.5, 0);
		c.mark("trench.crabs", 668.5, c.ground(668.5, 291.5, 40), 291.5, 180);
		chalk(c, 1, 666.7, c.ground(666.7, 290.9, 40), 290.9, 150);
		chalk(c, 2, 659.9, c.ground(659.9, 276.5, 40), 276.5, 105);
	}

	private static void trunk(Canvas c, double x, double z, double high, double r, double east, double south, int seed) {
		int foot = c.top((int) Math.floor(x), (int) Math.floor(z), 40) + 1;
		double wave = Noise.hash(seed, 1, 2, 701) * 6.0;

		// Its holdfast: roots that grip the silt.
		int roots = 5 + seed % 3;

		for (int i = 0; i < roots; i++) {
			double a = Math.PI * 2 * i / roots + Noise.hash(seed, i, 3, 702) * 0.8;
			double l = r * 1.6 + 1.2 + Noise.hash(seed, i, 4, 702) * 2.4;
			double ex = x + Math.cos(a) * l;
			double ez = z + Math.sin(a) * l;
			double end = c.ground(ex, ez, foot + 6);

			if (foot - end > 6.0) {
				// (At the edge of a lip: none hangs down into the canyon.)
				continue;
			}

			c.line(x, foot + 1.6, z, x + Math.cos(a) * l * 0.55, foot + 0.6, z + Math.sin(a) * l * 0.55, 0.75, (px, py, pz) -> STEM);
			c.line(x + Math.cos(a) * l * 0.55, foot + 0.5, z + Math.sin(a) * l * 0.55, ex, end - 0.6, ez, 0.62, (px, py, pz) -> STEM);
		}

		int last = foot;

		for (int y = foot - 2; y < foot + high; y++) {
			double t = Math.max(0.0, (y - foot) / high);
			double cx = x + east * t * t * 1.4 + Math.sin(t * 5.0 + wave) * 0.55 * Math.min(1.0, t * 4.0);
			double cz = z + south * t * t * 1.4 + Math.cos(t * 4.3 + wave) * 0.55 * Math.min(1.0, t * 4.0);
			// (Swellings, one over the other, as in all kelp.)
			double rr = r * (1.0 - 0.42 * t) + 0.25 * Math.exp(-(y - foot) / 1.6) + 0.22 * Math.max(0.0, Math.sin((y - foot) * 0.55 + wave));
			int from = (int) Math.floor(cx - rr);
			int yy = y;

			if (y > foot + 3 && !c.open((int) Math.floor(cx), y, (int) Math.floor(cz))) {
				break;
			}

			for (int px = from; px <= cx + rr + 1; px++) {
				for (int pz = (int) Math.floor(cz - rr); pz <= cz + rr + 1; pz++) {
					double dx = px + 0.5 - cx;
					double dz = pz + 0.5 - cz;

					if (dx * dx + dz * dz > rr * rr || !c.open(px, yy, pz)) {
						continue;
					}

					// One line of light winds up it.
					double a = Math.atan2(dz, dx) - y * 0.28 - wave;
					boolean lit = dx * dx + dz * dz > (rr - 1.0) * (rr - 1.0) && Math.abs(Math.sin(a * 0.5)) < 0.30 && Noise.hash(px, y, pz, 703) < 0.78F;
					c.set(px, y, pz, lit ? LIT : STEM);
				}
			}

			last = y;
			boolean branch = y > foot + 4 && y < foot + high - 1 && Noise.hash(seed, y, 5, 704) < (y > foot + 8 ? 0.42F : 0.28F);

			if (branch) {
				double a = Noise.hash(seed, y, 6, 704) * Math.PI * 2;
				int size = (int) (Noise.hash(seed, y, 7, 704) * 4);
				double bx = cx + Math.cos(a) * (rr + 0.55);
				double bz = cz + Math.sin(a) * (rr + 0.55);

				// (None grows into the nest.)
				if (y < NEST || y >= NEST + 4 || Math.hypot(bx - GX, bz - GZ) >= 4.2) {
					c.prop("kelp_branch", bx, y + 0.4, bz, (float) Math.toDegrees(Math.atan2(-Math.cos(a), Math.sin(a))), size + 4 * (y % 5));
				}
			}

			if (y % 7 == 3) {
				double a = Noise.hash(seed, y, 8, 704) * Math.PI * 2;
				Rock.glow(c, cx + Math.cos(a) * (rr + 1.6), y, cz + Math.sin(a) * (rr + 1.6), 8);
			}
		}

		int wide = (int) (r * 1.6 + 5.0);
		Building.crumbs(c, (int) x - wide, foot - 1, (int) z - wide, (int) x + wide, foot + 4, (int) z + wide, 12);
		double t = (last + 1 - foot) / high;
		double cx = x + east * t * t * 1.4 + Math.sin(t * 5.0 + wave) * 0.55;
		double cz = z + south * t * t * 1.4 + Math.cos(t * 4.3 + wave) * 0.55;

		if (seed > 0 && c.isAir((int) Math.floor(cx), last + 1, (int) Math.floor(cz)) && c.isAir((int) Math.floor(cx), last + 3, (int) Math.floor(cz))) {
			c.prop("kelp_crown", cx, last + 1.2, cz, seed * 50, seed);
			Rock.glow(c, cx + 2, last - 1, cz, 8);
		}
	}

	// --- The floor ---------------------------------------------------------------------------------------

	private static void pools(Canvas c) {
		pool(c, 652.5, 256.5, 4.6);
		pool(c, 666.5, 283.5, 4.2);
		pool(c, 641.5, 236.5, 4.0);
		pool(c, 686.5, 303.5, 3.6);
		pool(c, 654.0, 290.0, 2.8);
	}

	/** Black still water, level with the lowest place of its rim. */
	static void pool(Canvas c, double cx, double cz, double r) {
		int level = 99;

		for (int x = (int) (cx - r - 2); x <= cx + r + 2; x++) {
			for (int z = (int) (cz - r - 2); z <= cz + r + 2; z++) {
				double d = Math.hypot(x + 0.5 - cx, z + 0.5 - cz) - r - Rock.cloud(x * 3.0, z * 3.0, 9.0) * 1.4;

				if (d >= 0 && d < 1.6) {
					level = Math.min(level, c.top(x, z, 40));
				}
			}
		}

		for (int x = (int) (cx - r - 2); x <= cx + r + 2; x++) {
			for (int z = (int) (cz - r - 2); z <= cz + r + 2; z++) {
				double d = Math.hypot(x + 0.5 - cx, z + 0.5 - cz) - r - Rock.cloud(x * 3.0, z * 3.0, 9.0) * 1.4;

				if (d >= 1.2) {
					continue;
				}

				int top = Math.max(level, c.top(x, z, 40));

				for (int y = level + 1; y <= top + 1; y++) {
					if (!c.isAir(x, y, z) && y - level > (d < 0 ? 0 : 1)) {
						c.air(x, y, z);
					}
				}

				if (d < 0) {
					c.set(x, level - 2, z, OsmaraBlocks.DEEP_SILT);
					c.set(x, level - 1, z, d < -1.5 ? Blocks.AIR.defaultBlockState() : OsmaraBlocks.DEEP_SILT.state());

					if (d < -1.5) {
						c.water(x, level - 1, z);
					}

					c.water(x, level, z);

					if (c.get(x, level + 1, z).is(Blocks.SNOW)) {
						c.air(x, level + 1, z);
					}
				}
			}
		}

		c.prop("mist", cx, level + 1.35, cz, (int) (cx * 7) % 360, 3);
	}

	private static void ground(Canvas c) {
		int n = 0;

		for (int x = 630; x < 700; x += 4) {
			for (int z = 226; z < 320; z += 4) {
				double px = x + 0.5 + Noise.hash(x, 0, z, 711) * 3.4;
				double pz = z + 0.5 + Noise.hash(x, 1, z, 711) * 3.4;
				int ix = (int) Math.floor(px);
				int iz = (int) Math.floor(pz);
				int top = c.top(ix, iz, 34);

				// (Only the open floor; not the steps, the lift, the crabs' ground.)
				if (top > 30 || top < 17 || !c.isAir(ix, top + 1, iz) && !c.get(ix, top + 1, iz).is(Blocks.SNOW) || !c.isAir(ix, top + 2, iz)) {
					continue;
				}

				OsmaraBlocks.Cube on = OsmaraBlocks.cubeOf(c.get(ix, top, iz));

				if (on != OsmaraBlocks.DEEP_SILT && on != OsmaraBlocks.SHELL_GRIT && on != OsmaraBlocks.ABYSS_STONE && on != OsmaraBlocks.ABYSS_BAND) {
					continue;
				}

				if (Math.hypot(px - 668.5, pz - 291.5) < 6.5 || px > 664 && px < 684 && Math.abs(pz - 268.5) < 5 || Math.abs(px - 690.5) < 4 && pz > 296 || px < 667 && pz > 294 && pz < 320 && px > 646) {
					continue;
				}

				double feet = c.ground(px, pz, 34);
				float yaw = Noise.hash(x, 2, z, 711) * 360;
				float what = Noise.hash(x, 3, z, 711);
				int v = (int) (Noise.hash(x, 4, z, 711) * 30);

				if (what < 0.34F) {
					c.prop("kelp_frond", px, feet, pz, yaw, v);

					if (n++ % 2 == 0) {
						Rock.glow(c, px + 0.9, feet + 1.3, pz + 0.6, 7);
					}
				} else if (what < 0.52F) {
					c.prop("polyps", px, feet, pz, yaw, v);
					Rock.glow(c, px, feet + 1.1, pz, 7);
				} else if (what < 0.60F) {
					c.prop("rock_cluster", px, feet, pz, yaw, v);
				} else if (what < 0.66F) {
					c.prop("shells", px, feet, pz, yaw, v);
				} else if (what < 0.70F) {
					c.prop("crab_moult", px, feet, pz, yaw, v);
				} else if (what < 0.74F) {
					c.prop("crystal", px, feet, pz, yaw, v);
					Rock.glow(c, px, feet + 1.3, pz, 8);
				} else if (what < 0.78F) {
					c.prop("bones", px, feet, pz, yaw, v);
				}
			}
		}

		for (int i = 0; i < 16; i++) {
			double px = 640 + Noise.hash(i, 1, 0, 712) * 50;
			double pz = 236 + Noise.hash(i, 2, 0, 712) * 76;
			double feet = c.ground(px, pz, 34);

			if (feet < 30 && c.isAir((int) px, (int) feet + 4, (int) pz)) {
				c.prop("motes", px, feet + 2.5 + Noise.hash(i, 3, 0, 712) * 6, pz, i * 40, i);
			}
		}
	}

	/** What hangs under the leaning rock: strands, dripping stone, polyps. */
	private static void roof(Canvas c) {
		for (int x = 632; x < 700; x += 5) {
			for (int z = 226; z < 318; z += 5) {
				int px = x + (int) (Noise.hash(x, 0, z, 721) * 5);
				int pz = z + (int) (Noise.hash(x, 1, z, 721) * 5);
				int y = 24;

				while (y < 44 && !c.isAir(px, y, pz)) {
					y++;
				}

				int floor = y;

				while (y < 46 && c.isAir(px, y, pz)) {
					y++;
				}

				if (y >= 46 || y - floor < 8 || !Rock.solid(c, px, y, pz)) {
					continue;
				}

				float what = Noise.hash(x, 2, z, 721);
				int v = (int) (Noise.hash(x, 3, z, 721) * 30);

				if (what < 0.46F) {
					c.prop("kelp_hang", px + 0.5, y - 0.03, pz + 0.5, v * 12, v);

					if (v % 3 == 0) {
						Rock.glow(c, px + 0.5, y - 3, pz + 1.5, 7);
					}
				} else if (what < 0.72F) {
					c.prop("stalactite", px + 0.5, y - 0.03, pz + 0.5, v * 12, v);
				}
			}
		}
	}

	// --- The nest and the camp -------------------------------------------------------------------------------

	private static void nest(Canvas c) {
		int y = NEST;
		c.disc(GX, y - 1, GZ, 3.7, Canvas.mix(721, OsmaraBlocks.DRIFTWOOD));
		c.disc(GX, y - 2, GZ, 2.6, (x, yy, z) -> STEM);
		c.cylinder(GX, y, GZ, 3.7, y + 3, (x, yy, z) -> c.isAir(x, yy, z) || Math.hypot(x + 0.5 - GX, z + 0.5 - GZ) < 1.5 ? null : Blocks.AIR.defaultBlockState());

		for (int i = 0; i < 16; i++) {
			double a = i * 22.5;
			int x = (int) Math.floor(GX + Math.sin(Math.toRadians(a)) * 3.4);
			int z = (int) Math.floor(GZ + Math.cos(Math.toRadians(a)) * 3.4);

			// (Open where the bridges come in.)
			if (Math.hypot(x + 0.5 - 659.0, z + 0.5 - 273.5) > 2.0 && Math.hypot(x + 0.5 - 665.0, z + 0.5 - 269.0) > 2.0) {
				c.set(x, y, z, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState());
			}
		}

		// From the miners' stairs over here; on to the eastern wall the bridge is torn in the middle.
		bridge(c, 649.5, 41, 279.5, 659.5, y, 273.5, 1.0, 0.0, 0.0);
		bridge(c, 664.5, y, 269.0, 678.5, 36, 264.0, 1.4, 0.36, 0.80);
		Building.lamp(c, "lantern_hung", GX + 2.2, y + 2.7, GZ + 1.0, 0);
		c.fill((int) GX + 1, y + 3, (int) GZ + 1, (int) GX + 2, y + 3, (int) GZ + 1, OsmaraBlocks.DRIFTWOOD.slab());
		c.prop("bedroll", GX - 1.0, y, GZ - 2.4, 80);
		c.prop("basket", GX + 2.4, y, GZ - 1.6, 20);
		Building.join(c, 656, y, 265, 667, y + 1, 276);
		c.mark("trench.nest", GX - 2.4, y, GZ + 1.6, -90);
	}

	/** A bridge of boards on ropes, three wide, sagging; between {@code from} and {@code to} (shares of its length) it is gone. */
	static void bridge(Canvas c, double ax, double ay, double az, double bx, double by, double bz, double sag, double from, double to) {
		double l = Math.hypot(bx - ax, bz - az);
		double nx = -(bz - az) / l;
		double nz = (bx - ax) / l;

		for (int x = (int) Math.floor(Math.min(ax, bx)) - 2; x <= Math.max(ax, bx) + 2; x++) {
			for (int z = (int) Math.floor(Math.min(az, bz)) - 2; z <= Math.max(az, bz) + 2; z++) {
				double t = ((x + 0.5 - ax) * (bx - ax) + (z + 0.5 - az) * (bz - az)) / (l * l);
				double off = Math.abs((x + 0.5 - ax) * nx + (z + 0.5 - az) * nz);

				if (t < 0 || t > 1 || off > 1.15 || t > from && t < to || (off > 0.6 && Noise.hash(x, 7, z, 731) < 0.12F)) {
					continue;
				}

				double feet = Math.round((ay + (by - ay) * t - sag * 4 * t * (1 - t)) * 2.0) / 2.0;
				int f = (int) Math.floor(feet);

				if (feet - f > 0.25) {
					c.set(x, f, z, OsmaraBlocks.DRIFTWOOD.slab());
				} else {
					c.set(x, f - 1, z, OsmaraBlocks.DRIFTWOOD.topSlab());
				}

				for (int y = feet - f > 0.25 ? f + 1 : f; y < f + 4; y++) {
					if (!c.isAir(x, y, z)) {
						c.air(x, y, z);
					}
				}
			}
		}

		double[] cuts = from < to ? new double[] {0, from, to, 1} : new double[] {0, 1};

		for (int i = 0; i + 1 < cuts.length; i += 2) {
			for (int side = -1; side <= 1; side += 2) {
				int n = Math.max(1, (int) Math.round((cuts[i + 1] - cuts[i]) * l / 5.0));

				for (int k = 0; k < n; k++) {
					double t0 = cuts[i] + (cuts[i + 1] - cuts[i]) * k / n;
					double t1 = cuts[i] + (cuts[i + 1] - cuts[i]) * (k + 1) / n;
					Building.span(c, "span_rope", ax + (bx - ax) * t0 + nx * side * 1.45, ay + (by - ay) * t0 - sag * 4 * t0 * (1 - t0) + 1.0, az + (bz - az) * t0 + nz * side * 1.45,
							ax + (bx - ax) * t1 + nx * side * 1.45, ay + (by - ay) * t1 - sag * 4 * t1 * (1 - t1) + 1.0, az + (bz - az) * t1 + nz * side * 1.45, 0);
				}
			}
		}
	}

	private static void camp(Canvas c) {
		// A niche in the western wall, dry, with a view into the forest.
		double cx = 640.5;
		double cz = 268.5;
		int y = 27;
		Rock.carve(c, 630, y - 2, 258, 652, y + 9, 279, (x, yy, z) -> {
			double side = (Math.hypot((x - cx) / 6.6, (z - cz) / 6.0) - 1.0) * 6.0 + Rock.rough(x, yy, z) * 0.8;
			double out = Math.max(Math.abs(z - cz) - 3.4, Math.max(cx - x, x - 650.0));
			double up = yy - y;
			return Math.max(Math.min(side, out), Math.max(-up, up - 5.4 - Rock.rough(x, 3, z) * 1.2 + 0.05 * (x - cx) * (x - cx)));
		});

		for (int x = 633; x <= 651; x++) {
			for (int z = 260; z <= 277; z++) {
				boolean in = Math.hypot((x + 0.5 - cx) / 6.6, (z + 0.5 - cz) / 6.0) < 1.05 || x >= cx && x < 649 && Math.abs(z + 0.5 - cz) < 3.4;

				if (in && c.isAir(x, y, z)) {
					c.set(x, y - 1, z, Rock.ground(x, z));

					for (int d = y - 2; d > y - 6 && c.open(x, d, z); d--) {
						c.set(x, d, z, Rock.stone(x, d, z));
					}
				}
			}
		}

		// Down to the floor.
		Rock.ledge(c, 2.0, 4, 3.0, (x, yy, z) -> null, OsmaraBlocks.QUAY.slab(), 647.5, y, 268.5, 653.0, c.ground(653.5, 270.0, 30), 270.0);
		Rock.ledge(c, 1.6, 4, 3.0, (x, yy, z) -> null, OsmaraBlocks.QUAY.slab(), 646.0, y, 271.0, 649.0, 27, 279.0);
		c.prop("tent", 636.6, y, 265.6, -50, 1);
		c.prop("dive_bell", 644.6, y, 264.6, 20, 0);
		c.prop("dive_suit", 639.4, y, 272.6, 170, 0);
		c.prop("air_pump", 642.4, y, 273.0, 200, 0);
		// (The tripod over it is a thing of its own: the kettle can be taken off.)
		c.prop("campfire", 640.6, y, 268.6, 0, 0);
		c.prop("found_kettle", 640.6, y, 268.6, 0, 0);
		c.mark("trench.rusk.kettle", 640.6, y + 0.74, 268.6, 0);
		c.overlay("trench.kettle.off", () -> {
			Loose.take(c, "found_kettle", 640.6, y, 268.6);
			c.prop("found_kettle", 640.6, y, 268.6, 0, 1);
		});
		// (On the lid of the crate, the helmet beside it.)
		c.prop("bench_note", 635.86, y + 0.905, 270.62, 75, 0);
		c.mark("trench.rusk.note", 635.86, y + 0.93, 270.62, 75);
		Rock.glow(c, 640.6, y + 1, 268.6, 13);
		c.prop("crate_metal", 635.6, y, 270.4, 100, 1);
		c.prop("dive_helmet", 635.6, y + 0.9, 270.4, -60, 0);
		c.prop("canisters", 637.2, y, 273.4, 150, 1);
		c.prop("bedroll", 637.6, y, 268.6, 90);
		c.prop("net_heap", 645.8, y, 272.4, 30, 1);
		c.prop("stool", 641.6, y, 270.6, 200);
		c.prop("table_plank", 634.6, y, 268.0, 90, 1);
		c.prop("map_wall", 633.4, y + 1.2, 268.2, -90);
		Building.lamp(c, "lantern", 634.6, y + 0.8, 267.4, 90);
		Building.lamp(c, "lamp_crook", 646.6, y, 266.2, -60);
		Building.span(c, "span_laundry", 640.6, y + 5.0, 264.2, 645.4, y + 3.0, 272.6, 0);
		c.solid(new AABB(633.6, y, 267.4, 635.4, y + 0.8, 268.6));
		c.mark("trench.rusk", 639.2, y, 270.0, 90);
		c.mark("trench.rusk.fire", 642.5, y, 268.6, 90);
		c.mark("trench.rusk.talk", 641.0, y, 266.4, 0);
	}

	/** Words in chalk on a flat stone by the way, for whoever comes after (what they say stands in the texts of the mission). */
	static void chalk(Canvas c, int number, double x, double y, double z, float yaw) {
		c.prop("found_slate", x, y, z, yaw, number);
		c.mark("trench.chalk." + number, x, y, z, yaw);
	}
}
