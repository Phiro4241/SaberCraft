package com.phiro.sabercraft.planet.area.wilds;

import java.util.List;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.Terrain;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: the ways of the open land: ruts and poles with rags in the basin, planks over the mud, cobbles and milestones on the shelf, the ramps between them, signs where they meet. */
final class Routes {
	/** All the ways of the basin, the well used ones first. */
	static final double[][][] BASIN = {Lines.SLIP_CROSS, Lines.CROSS_LIGHT, Lines.SLIP_NORTH, Lines.NORTH_LIGHT, Lines.CROSS_WHARF, Lines.CROSS_QUAY, Lines.QUAY_SALT, Lines.QUAY_FERRY, Lines.LIGHT_NORTH, Lines.NORTH_RIDGE, Lines.BIRDS_NORTH,
			Lines.WHARF_LIFT, Lines.WHARF_SALT, Lines.FERRY_GAUGE, Lines.FERRY_COVE, Lines.SALT_WAY, Lines.GAUGE_SOUTH, Lines.SOUTH_DEEP, Lines.SALT_RIBS, Lines.RIM_DEEP, Lines.DEEP_RIM, Lines.RIM_EAST, Lines.WHARF_RAIL, Lines.RAIL_RIBS,
			Lines.COVE_WEST, Lines.WEST_GAUGE, Lines.SALT_SOUTH};
	/** The shelf's paths that are not among the land's own roads. */
	static final double[][] ORGAN_PATH = {{262, 170}, {268, 150}, {282, 128}, {287, 108}, {286, 97}};
	static final double[][] AMPHI_PATH = {{286, 97}, {276, 80}, {264, 66}, {262.5, 64}};
	static final double[][] LISTEN_PATH = {{286, 97}, {306, 84}, {330, 66}, {352, 50}, {366, 44}, {378, 42.5}, {385, 40.2}, {388, 37.9}};
	static final double[][] GRAVES_PATH = {{202, 352.5}, {207, 356}, {214, 362}, {226, 376}, {236, 383}};
	static final double[][] SUMMIT_PATH = {{92, 254}, {76, 262}, {58, 254}, {44, 258}, {33, 253}};
	static final double[][] QUARRY_PATH = {{152, 64}, {148, 54}, {145, 47}};

	private static final Noise ROUGH = new Noise(7721);
	/** The land's own noise for small forms. */
	private static final Noise LAND = new Noise(7102);

	private Routes() {
	}

	static void build(Ground g) {
		for (double[][] way : BASIN) {
			basin(g, way);
		}

		shelf(g);
		ramps(g);
	}

	// --- In the basin ----------------------------------------------------------------------------------------

	private static void basin(Ground g, double[][] points) {
		Track track = Track.over(g, 4, 0.36, points);
		track.lay(g, 2.6, 3.0, 0.8, (x, z, along, side, kind) -> ruts(g, x, z, along, side, kind));
	}

	/** A piece of way at given heights, {@code {x, feet, z}}: where something built later has changed the ground. */
	static void piece(Ground g, double[]... points) {
		Track.at(points).lay(g, 2.6, 3.0, 0.8, (x, z, along, side, kind) -> ruts(g, x, z, along, side, kind));
	}

	/** A piece of path over the land as it is now; it ends at {@code feet}. */
	static void path(Ground g, double feet, double[]... points) {
		double[] end = points[points.length - 1];
		Track.over(g, 3, 0.4, points).level(end[0], end[1], feet, 0.4).lay(g, 1.5, 3.0, 0.8, (x, z, along, side, kind) -> trodden(g, x, z, side));
	}

	/** Two ruts, worn ground between them; planks where the mud would swallow a wheel. */
	private static BlockState ruts(Ground g, int x, int z, double along, double side, Ground.Kind kind) {
		double off = Math.abs(side);
		float chance = g.random(x, z, 621);

		if (kind == Ground.Kind.MUD) {
			// (Boards lie across the way; some have sunk in.)
			return off < 2.3 && Noise.hash((int) along, 3, 1, 622) > 0.07 && chance > 0.04 ? OsmaraBlocks.DRIFTWOOD.full() : null;
		}

		boolean rut = off > 0.7 && off < 2.0;

		return switch (kind) {
			case SALT, SALT_DIRTY -> rut && chance < 0.86 ? OsmaraBlocks.SALT_DIRTY.state() : off <= 2.4 && chance < 0.3 ? OsmaraBlocks.SALT_CRACKED.state() : null;
			case DEEP, SILT, REEF, ROCK, BONE -> off < 2.5 && chance < (rut ? 0.85 : 0.5) ? OsmaraBlocks.SHELL_GRIT.state() : null;
			case TURF, HEATH, MOSS, EARTH -> rut && chance < 0.8 ? OsmaraBlocks.ROAD.state() : null;
			default -> rut && chance < 0.88 ? OsmaraBlocks.ROAD.state() : off <= 2.5 && chance < 0.3 ? OsmaraBlocks.SHELL_GRIT.state() : null;
		};
	}

	/** Poles with rags along a way, a lamp on every third; none on another way. */
	static void poles(Ground g, double[][] points, int seed) {
		Track track = Track.over(g, 4, 0.36, points);
		int n = 0;

		for (double along = 9.0 + seed % 5; along < track.length - 5; along += 14.0, n++) {
			double side = n % 2 == 0 ? 3.7 : -3.7;
			double[] at = track.beside(along, side);

			if (Places.near(at[0], at[1], 3.0) || g.taken(at[0], at[1]) > 1 || g.kind(at[0], at[1]).shelf() && g.feet(at[0], at[1]) > 90.0) {
				continue;
			}

			boolean lamp = n % 3 == 1;
			int variant = seed * 4 + (Noise.hash(n, seed, 3, 631) < 0.3F ? 1 : 0) + 4 * n;

			if (lamp) {
				double yaw = track.yaw(along) + (side > 0 ? -90.0 : 90.0);
				lampPole(g, at[0], at[1], yaw, variant);
			} else {
				g.put("w_pole", at[0], at[1], 0, variant);
			}

			g.take(at[0], at[1], 1.2, 2);
		}
	}

	/** A pole with a burning lamp, its crook towards {@code yaw}. */
	static void lampPole(Ground g, double x, double z, double yaw, int variant) {
		double y = g.feet(x, z);
		double a = Math.toRadians(yaw);
		g.put("w_pole_lamp", x, z, yaw, variant);
		Building.light(g.c, x - Math.sin(a) * 0.55, y + 3.0, z + Math.cos(a) * 0.55, 13);
	}

	// --- On the shelf -------------------------------------------------------------------------------------------

	private static final List<double[][]> PATHS = List.of(ORGAN_PATH, AMPHI_PATH, LISTEN_PATH, GRAVES_PATH, SUMMIT_PATH, QUARRY_PATH);

	/** The land's own roads as points, bent like the land draws them. */
	static List<double[][]> roads() {
		List<double[][]> all = new java.util.ArrayList<>();

		for (double[] road : Terrain.roads()) {
			List<double[]> points = new java.util.ArrayList<>();

			for (int i = 0; i + 5 < road.length; i += 3) {
				int n = (int) Math.ceil(Math.hypot(road[i + 3] - road[i], road[i + 4] - road[i + 1]) / 7.0);

				for (int k = i == 0 ? 0 : 1; k <= n; k++) {
					double t = k / (double) n;
					points.add(bent(road[i] + (road[i + 3] - road[i]) * t, road[i + 1] + (road[i + 4] - road[i + 1]) * t));
				}
			}

			all.add(points.toArray(new double[0][]));
		}

		return all;
	}

	/** (The land asks at a point moved by these fields whether the road is there: here the way back.) */
	private static double[] bent(double x, double z) {
		double px = x;
		double pz = z;

		for (int i = 0; i < 5; i++) {
			double dx = LAND.fbm(px, pz, 24.0, 2) * 4.0;
			double dz = LAND.fbm(px + 90.0, pz, 24.0, 2) * 4.0;
			px = x - dx;
			pz = z - dz;
		}

		return new double[] {px, pz};
	}

	static List<double[][]> shelfWays() {
		List<double[][]> all = roads();
		all.addAll(PATHS);
		return all;
	}

	private static void shelf(Ground g) {
		// (The roads last: where a path leaves one, the road keeps its height.)
		for (double[][] path : PATHS) {
			Track track = Track.over(g, 3, 0.4, path);

			if (path == GRAVES_PATH) {
				// Up out of the cutting the road runs in.
				track = track.level(path[0][0], path[0][1], 97.0, 0.45);
			}

			track.lay(g, 1.5, 3.0, 0.8, (x, z, along, side, kind) -> trodden(g, x, z, side));
		}

		for (double[][] road : roads()) {
			cobbled(g, road);
		}
	}

	/** The coast road as it was built: whole stretches of cobbles, worn away between them. */
	private static void cobbled(Ground g, double[][] points) {
		Track track = Track.over(g, 4, 0.34, points);
		track.lay(g, 2.4, 3.0, 0.8, (x, z, along, side, kind) -> {
			double off = Math.abs(side);
			double worn = 0.5 + 0.5 * Math.sin(along * 0.071 + 1.3) + 0.45 * (g.random(x, z, 641) - 0.5) - off * 0.09;

			if (off > 2.4 && g.random(x, z, 642) < 0.5) {
				return null;
			}

			return worn > 0.42 ? OsmaraBlocks.COBBLES.state() : g.random(x, z, 643) < 0.85 ? OsmaraBlocks.ROAD.state() : null;
		});
	}

	private static BlockState trodden(Ground g, int x, int z, double side) {
		double off = Math.abs(side);
		return off < 1.0 && g.random(x, z, 645) < 0.92 || off < 2.0 && g.random(x, z, 646) < 0.45 ? OsmaraBlocks.ROAD.state() : null;
	}

	// --- Between the two -----------------------------------------------------------------------------------------

	/** The wall that carries a ramp. */
	static final Canvas.Paint WALL = (x, y, z) -> {
		double n = ROUGH.fbm(x + y * 0.8, z + y * 1.1, 7.0, 2);
		return y < 80 && n > 0.05 - (80 - y) * 0.02 ? OsmaraBlocks.BARNACLE_STONE.state() : n < -0.34 ? OsmaraBlocks.SHELFSTONE_DARK.state() : OsmaraBlocks.QUAY.full();
	};

	private static BlockState ramp(Ground g, int x, int z, double side) {
		return Math.abs(side) > 2.4 || g.random(x, z, 647) < 0.2 ? OsmaraBlocks.COBBLES_WET.state() : OsmaraBlocks.COBBLES.state();
	}

	/** South: down to the ferry's old landing place. */
	static final double[][] FERRY_RAMP = {{186, 97, 385}, {200, 93, 396}, {222, 84, 403}, {244, 75, 404}, {262, 66, 409}, {271, 61, 417}};
	/** North: from the fort road down the cliff in three legs. */
	static final double[][] NORTH_RAMP = {{316, 102.6, 153}, {322, 102.6, 157.5}, {333, 97, 167}, {345, 89, 183}, {353, 86, 190}, {361, 81, 178}, {371, 76, 172}, {374.8, 70, 187}, {373.6, 64.6, 200}};

	private static void ramps(Ground g) {
		for (double[][] line : List.of(FERRY_RAMP, NORTH_RAMP)) {
			Track.at(line).cut(g, 3.0, WALL, (x, z, along, side, kind) -> ramp(g, x, z, side));
		}
	}

	// --- Signs ------------------------------------------------------------------------------------------------------

	static final int LIGHTHOUSE = 0;
	static final int TOWN = 1;
	static final int WHARF = 2;
	static final int SALT = 3;
	static final int RIBS = 4;
	static final int LIFT = 5;
	static final int GAUGE = 6;
	static final int JETTY = 7;

	/** A way sign: pairs of a place and the point {@code x, z} one goes to from here. */
	static void sign(Ground g, double px, double pz, double... arms) {
		double[] at = g.aside(px, pz);

		if (at == null) {
			return;
		}

		double x = Math.floor(at[0]) + 0.5;
		double z = Math.floor(at[1]) + 0.5;
		g.put("w_post", x, z, 0, (int) (x * 3 + z));

		for (int i = 0; i * 3 < arms.length; i++) {
			double yaw = Math.toDegrees(Math.atan2(-(arms[i * 3 + 1] - x), arms[i * 3 + 2] - z));
			g.c.prop("w_sign", x, g.feet(x, z) + 2.52 - i * 0.42, z, (float) yaw, (int) arms[i * 3] + 8 * (i + 1));
		}

		g.take(x, z, 1.5, 2);
	}

	static void signs(Ground g) {
		sign(g, 408.5, 317.5, LIGHTHOUSE, 405, 288, TOWN, 392, 314, WHARF, 430, 319, SALT, 390, 335);
		sign(g, 374.5, 368.5, TOWN, 389, 335, SALT, 383, 394, GAUGE, 379, 400);
		sign(g, 434.5, 230.5, TOWN, 404, 289, LIFT, 398, 199);
		sign(g, 487.5, 402.5, TOWN, 465, 353, SALT, 479, 419, WHARF, 500, 398);
		sign(g, 232.5, 434.5, TOWN, 262, 411, GAUGE, 242, 451, SALT, 235, 473);
		sign(g, 475.5, 556.5, WHARF, 471, 534, RIBS, 476, 586, SALT, 462, 560);
		sign(g, 314.5, 710.5, GAUGE, 288, 696, JETTY, 332, 693, SALT, 351, 677);
		sign(g, 516.5, 646.5, JETTY, 510, 682, SALT, 491, 630, RIBS, 526, 640);
		sign(g, 601.5, 402.5, LIFT, 600, 376, RIBS, 598, 423, WHARF, 592, 398);
		sign(g, 512.5, 115.5, LIGHTHOUSE, 498, 143, TOWN, 484, 162);
		sign(g, 166.5, 690.5, GAUGE, 170, 680, SALT, 195, 689);
		sign(g, 564.5, 738.5, JETTY, 560, 752, RIBS, 580, 740, SALT, 547, 740);
		sign(g, 264.5, 174.5, TOWN, 236, 185, LIGHTHOUSE, 290, 160);
		sign(g, 200.5, 352.5, TOWN, 206, 322, JETTY, 193, 376);
	}
}
