package com.phiro.sabercraft.planet.area.town;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.prop.CommonProps;
import com.phiro.sabercraft.planet.prop.DockProps;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Phase 34: what the dock and the quay are made of and put together with (see {@link DockSide}). */
final class DockKit {
	static final Noise NOISE = new Noise(3407);
	/** The old high water stood here: below it everything carries what the sea left. */
	static final int WATER = 83;
	static final BlockState AIR = Blocks.AIR.defaultBlockState();
	static final BlockState BARS = Blocks.IRON_BARS.defaultBlockState();

	private DockKit() {
	}

	/** One of several materials for a number 0..1: pairs of (share up to which, material). */
	private static BlockState pick(float r, Object... of) {
		for (int i = 0; i < of.length; i += 2) {
			if (r < ((Number) of[i]).floatValue()) {
				return Canvas.state(of[i + 1]);
			}
		}

		return Canvas.state(of[of.length - 1]);
	}

	/** Slow patches 0..1 over a wall or a floor: neighbours look alike, nothing is spotted. */
	private static double patch(double a, double b, double size, int seed) {
		return NOISE.fbm(a + seed * 17.3, b - seed * 9.1, size, 2) + (Noise.hash((int) Math.floor(a), (int) Math.floor(b), seed, 60) - 0.5) * 0.16;
	}

	/** A harbour wall: hewn blocks above, a green line where the water stood ({@code water}), barnacles below, old dark bricks at its foot. */
	static Paint wall(int water) {
		return (x, y, z) -> {
			double along = x + z;
			double h = y - water + NOISE.fbm(along * 0.8, y * 0.4, 9.0, 2) * 1.6;
			double patch = patch(along, y * 1.6, 6.0, 3);
			double streak = NOISE.fbm(along * 2.6, y * 0.25, 5.0, 2);
			float r = Noise.hash(x, y, z, 61);

			if (h > 0.9) {
				// What runs down from a leaking joint.
				if (streak > 0.52 && h < 3.5) {
					return OsmaraBlocks.ALGAE_CRUST.state();
				}

				return pick(r, patch > 0.4 ? 0.0 : 0.965, OsmaraBlocks.QUAY_BLOCK, 0.985, OsmaraBlocks.QUAY, 1.1, Blocks.CRACKED_NETHER_BRICKS);
			}

			if (h > -0.6) {
				return pick(r, 0.8, OsmaraBlocks.ALGAE_CRUST, 1.1, OsmaraBlocks.QUAY_BLOCK);
			}

			if (h > -8.0 - patch * 4.0) {
				return patch > 0.34 ? OsmaraBlocks.QUAY.full() : patch < -0.3 || h < -3.0 && r < 0.12F ? OsmaraBlocks.QUAY_BLOCK.state() : OsmaraBlocks.BARNACLE_STONE.state();
			}

			return patch > 0.12 ? OsmaraBlocks.BARNACLE_STONE.state() : patch > -0.24 ? pick(r, 0.9, OsmaraBlocks.QUAY_BLOCK, 1.1, OsmaraBlocks.QUAY) : pick(r, 0.8, OsmaraBlocks.QUAY, 1.1, Blocks.CRACKED_NETHER_BRICKS);
		};
	}

	static final Paint WALL = wall(WATER);
	/** The quay's own wall: the water stood a little lower there, one sees more clean stone. */
	static final Paint QUAY_WALL = wall(80);
	static final Paint ROCK = Canvas.mix(5, OsmaraBlocks.SHELFSTONE, OsmaraBlocks.SHELFSTONE, OsmaraBlocks.SHELFSTONE_BAND, OsmaraBlocks.SHELFSTONE_DARK);
	static final Paint STONE = (x, y, z) -> {
		double patch = patch(x + z, y * 1.6, 5.0, 5);
		return pick(Noise.hash(x, y, z, 62), patch > 0.42 ? 0.1 : 0.97, OsmaraBlocks.QUAY_BLOCK, 0.985, OsmaraBlocks.QUAY, 1.1, Blocks.CRACKED_NETHER_BRICKS);
	};
	static final Paint DECK = Canvas.worn(11, 0.16F, OsmaraBlocks.DECK_PLATE, OsmaraBlocks.GRATING, OsmaraBlocks.HULL_GREY);

	/** The dock's floor: great worn slabs, wet cobbles where the drains are, salt and silt that ran together where nobody drives. */
	static BlockState floor(int x, int z) {
		double stain = patch(x + 40, z - 12, 9.0, 1);

		if (stain > 0.5) {
			return OsmaraBlocks.SHELL_GRIT.state();
		}

		if (stain < -0.42) {
			return OsmaraBlocks.COBBLES_WET.state();
		}

		return pick(Noise.hash(x, 1, z, 63), 0.97, OsmaraBlocks.QUAY_BLOCK, 0.985, OsmaraBlocks.QUAY, 1.1, OsmaraBlocks.DECK_PLATE);
	}

	/** The quay and the streets round the dock: cobbles, worn wet and dark where people go, slabs in patches, grit in the corners. */
	static final Paint PROMENADE = (x, y, z) -> {
		double worn = patch(x, z, 12.0, 7);
		double grit = patch(x - 70, z, 7.0, 9);

		if (grit > 0.55) {
			return OsmaraBlocks.SHELL_GRIT.state();
		}

		return worn > 0.24 ? OsmaraBlocks.COBBLES_WET.state() : worn < -0.34 ? OsmaraBlocks.QUAY_BLOCK.state() : OsmaraBlocks.COBBLES.state();
	};
	/** The carved stones along every edge, some worn smooth, some mended. */
	static final Paint COPING = (x, y, z) -> pick(Noise.hash(x, y, z, 64), 0.72, OsmaraBlocks.QUAY_BLOCK, 0.94, Blocks.CHISELED_NETHER_BRICKS, 1.1, OsmaraBlocks.QUAY);

	/** Makes a flat place: whatever stands higher goes, hollows are filled down to the ground. {@code y}: the paved block. */
	static void level(Canvas c, int x0, int z0, int x1, int z1, int y, int high, Paint top, Paint below) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				c.clear(x, y + 1, z, x, high, z);
				BlockState state = top.at(x, y, z);

				if (state != null) {
					c.set(x, y, z, state);
				}

				c.down(x, y - 1, z, below);
			}
		}
	}

	/** Dresses a rock face in a wall: the outermost cells of a filled box become {@code paint}. */
	static void face(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, Paint paint) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int y = y0; y <= y1; y++) {
					BlockState state = c.open(x, y, z) ? null : paint.at(x, y, z);

					if (state != null) {
						c.set(x, y, z, state);
					}
				}
			}
		}
	}

	/** A girder between two points, in pieces of at most 8. {@code width} 0..3, {@code paint} as in {@link DockProps#lattice}. */
	static void girder(Canvas c, double ax, double ay, double az, double bx, double by, double bz, int width, int paint, boolean thinStart, boolean thinEnd) {
		double flat = Math.hypot(bx - ax, bz - az);
		double length = Math.hypot(flat, by - ay);

		if (by < ay) {
			girder(c, bx, by, bz, ax, ay, az, width, paint, thinEnd, thinStart);
			return;
		}

		int n = Math.max(1, (int) Math.ceil(length / 8.0 - 0.02));
		int piece = Math.max(1, (int) Math.round(length / n));
		float yaw = flat < 0.05 ? 0.0F : (float) Math.toDegrees(Math.atan2(-(bx - ax), bz - az));
		int pitch = (int) Math.round(Math.toDegrees(Math.atan2(by - ay, flat)));

		for (int i = 0; i < n; i++) {
			double t = (i + 0.5) / n;
			c.prop("lattice", ax + (bx - ax) * t, ay + (by - ay) * t, az + (bz - az) * t, yaw,
					DockProps.lattice(piece, pitch, width, i == 0 && thinStart ? 2 : i == n - 1 && thinEnd ? 1 : 0, paint));
		}
	}

	/** A straight steel cable ("span_wire") or a thick, slack rope ("span_hawser") between any two points. */
	static void line(Canvas c, String id, double ax, double ay, double az, double bx, double by, double bz) {
		double flat = Math.hypot(bx - ax, bz - az);
		int n = Math.max(1, (int) Math.ceil(Math.max(flat / 15.0, Math.abs(by - ay) / 7.5)));
		double sag = id.equals("span_wire") ? 0.0 : flat * 0.10;
		float yaw = flat < 0.05 ? 0.0F : (float) Math.toDegrees(Math.atan2(bz - az, bx - ax));

		for (int i = 0; i < n; i++) {
			double s = i / (double) n;
			double t = (i + 1) / (double) n;
			double ya = ay + (by - ay) * s - 4.0 * s * (1.0 - s) * sag;
			double yb = ay + (by - ay) * t - 4.0 * t * (1.0 - t) * sag;
			c.prop(id, ax + (bx - ax) * (s + t) / 2.0, (ya + yb) / 2.0, az + (bz - az) * (s + t) / 2.0, yaw, CommonProps.span(flat / n, yb - ya, 0));
		}
	}

	/** A rail of props from one point to another along x or z (y: the feet), some pieces bent, mended, gone. */
	static void rail(Canvas c, String id, double x0, double z0, double x1, double z1, double y, int paint, int seed) {
		boolean x = Math.abs(x1 - x0) > Math.abs(z1 - z0);
		double length = x ? x1 - x0 : z1 - z0;
		int left = (int) Math.round(Math.abs(length));
		double sign = Math.signum(length);
		double at = 0.0;

		while (left > 0) {
			int piece = left >= 4 ? 4 : left >= 2 ? 2 : 1;

			if (piece == 1 && id.equals("railing_rope")) {
				return;
			}

			double m = (at + piece / 2.0) * sign;
			double px = x ? x0 + m : x0;
			double pz = x ? z0 : z0 + m;
			float r = Noise.hash((int) Math.floor(px * 2), (int) y, (int) Math.floor(pz * 2), seed);
			c.prop(id + "_" + piece, px, y, pz, x ? 0.0F : 90.0F, (r < 0.62F ? 0 : r < 0.76F ? 1 : r < 0.86F ? 2 : 3) | paint << 2);
			at += piece;
			left -= piece;
		}
	}

	/** A flight of whole steps: from {@code x, y, z} (its lowest step's cell and the feet before it), {@code n} up towards {@code up}, {@code width} towards {@code up.getClockWise()}. */
	static void flight(Canvas c, int x, int y, int z, Direction up, int n, int width, OsmaraBlocks.Family stone, Paint fill) {
		Direction side = up.getClockWise();

		for (int k = 0; k < n; k++) {
			for (int i = 0; i < width; i++) {
				int px = x + up.getStepX() * k + side.getStepX() * i;
				int pz = z + up.getStepZ() * k + side.getStepZ() * i;
				c.clear(px, y + k, pz, px, y + k + 3, pz);
				c.set(px, y + k, pz, stone.stairs(up));

				if (fill != null) {
					c.down(px, y + k - 1, pz, fill);
				}
			}
		}
	}

	/** Lines of what is wanted round a place, moved and turned a little so that nothing stands in rows. */
	static void loose(Canvas c, String id, double x, double y, double z, float yaw, int variant) {
		float a = Noise.hash((int) Math.floor(x * 3), variant, (int) Math.floor(z * 3), 71);
		float b = Noise.hash((int) Math.floor(x * 3), variant, (int) Math.floor(z * 3), 72);
		c.prop(id, x + (a - 0.5) * 0.24, y, z + (b - 0.5) * 0.24, yaw + (a - 0.5F) * 22.0F, variant);
	}

	/** Takes away what stands loose in a box: props, their collision, lights (for overlays). */
	static void sweep(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int y = y0; y <= y1; y++) {
					BlockState state = c.get(x, y, z);

					if (OsmaraBlocks.anchor(state) || state.is(Blocks.BARRIER) || state.is(Blocks.LIGHT)) {
						c.set(x, y, z, AIR);
					}
				}
			}
		}
	}

	/** An empty cell no prop hangs on: where a thing of the base is taken away in an overlay and another one is put instead. */
	static final BlockState NOTHING = Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 0);

	/** Something that hangs on a wall: the free cell before the wall, the way it looks. */
	static void wall(Canvas c, String id, int x, double y, int z, Direction out, int variant) {
		put(c, id, x + 0.5, y, z + 0.5, Building.yaw(out), variant);
	}

	/** Something that stands with its back to a wall: the free cell before the wall, moved {@code along} it (towards {@code out.getClockWise()}). */
	static void against(Canvas c, String id, int x, double y, int z, Direction out, double along, int variant) {
		double in = 0.48 - switch (id) {
			case "wardrobe" -> 0.28;
			case "chest_drawers", "cupboard" -> 0.25;
			case "bookcase", "clock_stand" -> 0.2;
			case "settle", "harmonium" -> 0.34;
			case "stove_iron", "stove_iron_off", "smoke_rack", "chest", "desk_papers", "net_table" -> 0.4;
			case "droid_bench", "bench_iron", "crate_metal" -> 0.44;
			case "workbench", "chair_arm", "machine_tall", "console" -> 0.46;
			case "gas_bottles", "bench_wood", "planter", "table_side", "practice_rack" -> 0.26;
			case "altar", "stove_small", "stove_small_off" -> 0.36;
			case "bed_box" -> 0.7;
			default -> 0.48;
		};
		Direction side = out.getClockWise();
		put(c, id, x + 0.5 - out.getStepX() * in + side.getStepX() * along, y, z + 0.5 - out.getStepZ() * in + side.getStepZ() * along, Building.yaw(out), variant);
	}

	/** A prop, with its light when it is a lamp. */
	static void put(Canvas c, String id, double x, double y, double z, float yaw, int variant) {
		switch (id) {
			case "lamp_street", "lamp_double", "lamp_crook", "lamp_wall", "lamp_cage", "lantern", "lantern_hung", "lamp_table", "candles", "lamp_floor", "lamp_oil_hung", "altar", "holo_table", "stove_iron",
					"stove_small", "stove_tiled", "campfire", "floodlight", "landing_light", "landing_post", "porthole_lit", "droid_bench" -> Building.lamp(c, id, x, y, z, yaw, variant);
			default -> c.prop(id, x, y, z, yaw, variant);
		}
	}
}
