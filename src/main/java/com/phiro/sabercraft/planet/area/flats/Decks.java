package com.phiro.sabercraft.planet.area.flats;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.area.flats.Ship.Part;

import static com.phiro.sabercraft.planet.area.flats.Ship.BAY0;
import static com.phiro.sabercraft.planet.area.flats.Ship.BAY1;
import static com.phiro.sabercraft.planet.area.flats.Ship.BOW;
import static com.phiro.sabercraft.planet.area.flats.Ship.HOLD;
import static com.phiro.sabercraft.planet.area.flats.Ship.MAIN;
import static com.phiro.sabercraft.planet.area.flats.Ship.STERN;
import static com.phiro.sabercraft.planet.area.flats.Ship.UPPER;

/**
 * Phase 34: the rooms of the great wreck as smooth panels in the ship's own crooked axes: floors, ceilings, bulkheads, the lining of the hull. Pure numbers:
 * the builder ({@link Wreck}) makes them solid, the client ({@code LiningModels}) draws them, one prop {@code wreck_panel} each (variant = its number here).
 */
public final class Decks {
	/** So thick is a floor. */
	public static final double THICK = 0.34;
	/** Half the thickness of a bulkhead. */
	public static final double WALL = 0.12;
	/** The ceiling of the main deck: the underside of the upper one. */
	public static final double CEILING = UPPER - THICK;

	public enum Kind {
		SIDE, FLOOR, WALL, SALT
	}

	public enum Style {
		/** Cream enamel over sea green. */
		CABIN,
		/** The bridge, the core: grey-green steel. */
		BRIDGE,
		/** Bare ribs and plates. */
		BARE,
		/** Floor: chequered tiles; plates; a grating. */
		TILES, PLATES, GRATE
	}

	/** An opening in a wall: from, to, how high over the wall's foot; sill: where it begins over it. */
	public record Gap(double from, double to, double sill, double top) {
	}

	/**
	 * A panel. SIDE: rows {@code v0..v1} of the lining between {@code u0} and {@code u1} on a {@code side}. FLOOR: at the height {@code v0}, between {@code s0} and
	 * {@code s1} or the hull. WALL: across the ship at {@code u0} (then {@code u1 == u0}), or along it at {@code s0} from {@code u0} to {@code u1}.
	 */
	public record Panel(Kind kind, Part part, double u0, double u1, double s0, double s1, double v0, double v1, int side, Style style, List<Gap> gaps) {
		public boolean across() {
			return this.kind == Kind.WALL && this.u0 == this.u1;
		}

		/** The threshold in the hull's door: it lies in the hull itself. */
		public boolean sill() {
			return this.kind == Kind.FLOOR && this.s1 <= SILL;
		}
	}

	/** Up to here the threshold of the hull's door reaches in: there the vestibule's floor goes on. */
	private static final double SILL = -4.9;
	/** The bulkhead behind the great cabin; at its back a ladder leads up to the walk under the roof. */
	public static final double AFT = 24.4;
	/** Where the ladder stands, to the side. */
	public static final double LADDER = 0.5;

	public static final List<Panel> PANELS = new ArrayList<>();

	static {
		// The lining.
		for (int side = -1; side <= 1; side += 2) {
			double[] bow = {2.0, 4.8, Ship.BRIDGE, 10, 14, 18, 22, 25, 28.5};

			for (int i = 0; i + 1 < bow.length; i++) {
				for (double[] rows : new double[][] {{3, 11}, {11, 15}, {15, 20}, {20, 26}}) {
					// (Under the floor only where one can look in from the torn end.)
					if (rows[0] > 3 || bow[i] >= 14) {
						add(new Panel(Kind.SIDE, BOW, bow[i], bow[i + 1], 0, 0, rows[0], rows[1], side, rows[0] == 3 ? Style.BARE : i < 2 ? Style.BRIDGE : Style.CABIN, List.of()));
					}
				}
			}

			double[] cuts = {55, 58.4, BAY0, 66.6, BAY1, 74, 78};

			for (int i = 0; i + 1 < cuts.length; i++) {
				for (double[] rows : new double[][] {{3, 10}, {10, 18}, {18, 26}}) {
					Style style = cuts[i] < 62 ? rows[0] > 3 ? Style.CABIN : Style.BARE : i == 4 ? Style.BRIDGE : Style.BARE;
					add(new Panel(Kind.SIDE, STERN, cuts[i], cuts[i + 1], 0, 0, rows[0], rows[1], side, style, List.of()));
				}
			}
		}

		// The floors, their undersides are ceilings.
		floor(BOW, 2.0, 4.8, MAIN, Style.PLATES);
		floor(BOW, 4.8, 7.6, MAIN, Style.PLATES);

		for (double u = 7.6; u < 27.0; u += 3.0) {
			floor(BOW, u, u + 3.0, MAIN, Style.TILES);
		}

		for (double u = 7.6; u < 25.0; u += 3.0) {
			floor(BOW, u, u + 3.0, UPPER, Style.PLATES);
		}

		add(new Panel(Kind.FLOOR, BOW, Ship.DOOR0, Ship.DOOR1, -9.0, SILL, MAIN, 0, 0, Style.PLATES, List.of()));

		floor(STERN, 55.4, 58.4, MAIN, Style.TILES);
		floor(STERN, 58.4, BAY0, MAIN, Style.TILES);
		floor(STERN, 55.4, 58.4, UPPER, Style.PLATES);
		floor(STERN, 58.4, BAY0, UPPER, Style.PLATES);
		floor(STERN, BAY1, 73.9, MAIN, Style.PLATES);
		floor(STERN, BAY1, 73.9, UPPER, Style.PLATES);
		floor(STERN, 73.9, 77.9, MAIN, Style.PLATES);
		add(new Panel(Kind.FLOOR, STERN, BAY0, 66.6, -9.0, -3.9, MAIN, 0, 0, Style.GRATE, List.of()));
		add(new Panel(Kind.FLOOR, STERN, 66.6, BAY1, -9.0, -3.9, MAIN, 0, 0, Style.GRATE, List.of()));

		// The bulkheads.
		across(BOW, 2.05, -3.5, 5.0, Style.BRIDGE);
		// (The bridge is as high as the ship: its wall reaches up to the one on the upper floor.)
		across(BOW, 7.6, MAIN, UPPER, Style.BRIDGE, new Gap(-1.0, 1.0, 0.0, 2.35));
		across(BOW, 12.4, MAIN, CEILING, Style.CABIN, new Gap(-1.15, 1.15, 0.0, 2.45));
		across(BOW, AFT, MAIN, CEILING, Style.CABIN, new Gap(-2.9, -0.6, 0.0, 2.6));
		add(new Panel(Kind.WALL, BOW, 7.6, 12.4, 1.7, 1.7, MAIN, CEILING, 0, Style.CABIN, List.of(new Gap(9.2, 10.7, 0.0, 2.35))));
		across(BOW, 13.4, UPPER, 9.9, Style.CABIN, new Gap(-0.4, 1.0, 0.0, 2.15));
		across(BOW, 7.6, UPPER, 9.9, Style.CABIN);
		across(STERN, BAY0, -7.0, MAIN - 0.34, Style.BARE, new Gap(-0.1, 2.1, 0.0, 4.9));
		across(STERN, BAY0, MAIN - 0.34, CEILING, Style.BARE, new Gap(-9.0, -4.0, 0.34, 2.8));
		across(STERN, BAY0, CEILING, 9.9, Style.BARE);
		across(STERN, BAY1, -7.0, MAIN - 0.34, Style.BARE);
		across(STERN, BAY1, MAIN - 0.34, CEILING, Style.BARE, new Gap(-9.0, -4.0, 0.34, 2.8));
		across(STERN, BAY1, CEILING, 9.9, Style.BARE);
		across(STERN, 73.9, MAIN, CEILING, Style.BARE, new Gap(-5.2, -3.8, 0.0, 2.4));
		across(STERN, 73.6, CEILING, 9.9, Style.BARE);
		across(STERN, 77.9, -7.0, MAIN, Style.BARE);
		across(STERN, 77.9, MAIN, CEILING, Style.BARE);
		across(STERN, 77.9, CEILING, 9.9, Style.BARE);
	}

	static {
		// The salt that came in.
		for (double u = 8.0; u < 27.0; u += 3.0) {
			add(new Panel(Kind.SALT, BOW, u, u + 3.0, -9, 9, MAIN, 0, 0, Style.PLATES, List.of()));
		}

		for (double u = 13.4; u < 26.0; u += 4.0) {
			add(new Panel(Kind.SALT, BOW, u, u + 4.0, -9, 9, UPPER, 0, 0, Style.PLATES, List.of()));
		}

		add(new Panel(Kind.SALT, STERN, 56.4, 59.4, -9, 9, MAIN, 0, 0, Style.PLATES, List.of()));
		add(new Panel(Kind.SALT, STERN, 59.4, BAY0, -9, 9, MAIN, 0, 0, Style.PLATES, List.of()));
	}

	private Decks() {
	}

	/** How high salt lies on a floor: it lies level, so it gathers at the lower side; heaps under the holes it came through. */
	public static double salt(Part part, double floor, double u, double s) {
		double wave = 0.05 * Math.sin(u * 1.9 + s * 1.3) + 0.04 * Math.sin(u * 3.7 - s * 2.1);

		if (part == BOW && floor == MAIN) {
			double level = u < 12.4 ? -1.0 : 0.10 + (u - 12.4) * 0.062 - (s + 5.9) * 0.15;
			double door = 0.55 * (1.0 - Math.hypot((u - 10.4) / 2.4, (s + 5.8) / 2.6));
			double well = 0.36 * (1.0 - Math.hypot((u - 17.6) / 2.0, (s + 1.0) / 1.9));
			double hole = 0.5 * (1.0 - Math.hypot((u - 21.8) / 2.2, (s - 5.4) / 1.5));
			return Math.max(0.0, Math.max(Math.max(level, door), Math.max(well, hole)) + (Math.max(level, door) > -0.2 || well > -0.2 || hole > -0.2 ? wave : 0.0));
		}

		if (part == BOW) {
			return Math.max(0.0, (u < 13.4 ? -1.0 : 0.10 + (u - 13.4) * 0.05 - (s + 3.6) * 0.16) + wave);
		}

		return Math.max(0.0, 1.1 - (u - 57.4) * 0.24 - (5.9 - s) * 0.17 + wave);
	}

	private static void add(Panel panel) {
		PANELS.add(panel);
	}

	private static void floor(Part part, double u0, double u1, double v, Style style) {
		add(new Panel(Kind.FLOOR, part, u0, u1, -9.0, 9.0, v, 0, 0, style, List.of()));
	}

	private static void across(Part part, double u, double v0, double v1, Style style, Gap... gaps) {
		add(new Panel(Kind.WALL, part, u, u, -9.0, 9.0, v0, v1, 0, style, List.of(gaps)));
	}

	/** Whether a floor is laid at a place: it is torn in pieces half a block wide, and ends behind the lining. */
	public static boolean laid(Panel p, double u, double s) {
		return u >= p.u0 && u <= p.u1 && s >= p.s0 && s <= p.s1 && Math.abs(s) <= edge(p, u) && piece(p, u, s);
	}

	/** Whether a place lies on the threshold in the hull's door. */
	public static boolean sill(Part part, double floor, double u, double s) {
		return part == BOW && floor == MAIN && u > Ship.DOOR0 && u < Ship.DOOR1 && s < SILL;
	}

	/** So far to the sides a floor reaches. */
	public static double edge(Panel p, double u) {
		return p.sill() ? Ship.wide(u, p.v0) + 0.1 : Ship.half(u, p.v0, Ship.in((p.u0 + p.u1) / 2.0) - 0.3);
	}

	/** Whether the piece (half a block each way) a point lies on is left of a floor. */
	public static boolean piece(Panel p, double u, double s) {
		return p.style == Style.GRATE || p.sill() || floor(p.part, p.v0, Math.floor(u * 2.0) / 2.0 + 0.25, Math.floor(s * 2.0) / 2.0 + 0.25);
	}

	/** Whether a deck has a floor at a place (the hull not asked). */
	public static boolean floor(Part part, double v, double u, double s) {
		if (part == BOW) {
			if (v == UPPER) {
				// (Before the ladder it ends straight.)
				double ragged = Math.min(1.0, Math.max(0.0, Math.abs(s - LADDER) - 0.8) / 0.8);
				return u < 24.5 + ragged * (0.5 + 0.6 * Math.sin(s * 1.9)) && Math.hypot(u - 17.4, s + 2.3) > 1.6 + 0.3 * Math.sin(Math.atan2(s + 2.3, u - 17.4) * 5.0);
			}

			return u < 26.6 + 0.6 * Math.sin(s * 1.3 + v) + 0.4 * Math.sin(s * 2.9);
		}

		if (u < 57.6 + 0.7 * Math.sin(s * 1.1 + v) && v == MAIN || u < 57.2 + 0.6 * Math.sin(s * 1.4)) {
			return false;
		}

		return u < 74.8 || Math.abs(s) > 3.2;
	}

	/** Whether a wall is open there. */
	public static boolean passage(Panel p, double along, double v) {
		for (Gap gap : p.gaps) {
			if (along > gap.from && along < gap.to && v > p.v0 + gap.sill && v < p.v0 + gap.top) {
				return true;
			}
		}

		return false;
	}

	/** Where a panel's prop stands. */
	public static Vec3 foot(Panel p) {
		double low = Double.MAX_VALUE;
		Vec3 mid;

		switch (p.kind) {
			case SIDE -> {
				for (double row = p.v0; row <= p.v1; row++) {
					for (double u : new double[] {p.u0, p.u1}) {
						double[] q = Ship.lining(u, row, p.side, Ship.in((p.u0 + p.u1) / 2.0));
						low = Math.min(low, p.part.at(u, q[0], q[1]).y);
					}
				}

				double u = (p.u0 + p.u1) / 2.0;
				double[] q = Ship.lining(u, (p.v0 + p.v1) / 2.0, p.side, Ship.in(u));
				mid = p.part.at(u, q[0] - p.side * Math.min(0.9, Math.abs(q[0])), q[1]);
			}
			case FLOOR, SALT -> {
				double half = 5.0;
				double s = p.s1 < 0.0 ? -4.8 : 0.0;
				mid = p.part.at((p.u0 + p.u1) / 2.0, s, p.v0);

				for (double u : new double[] {p.u0, p.u1}) {
					for (int side = -1; side <= 1; side += 2) {
						low = Math.min(low, p.part.at(u, side * half, p.v0 - 0.4).y);
					}
				}
			}
			default -> {
				if (p.across()) {
					mid = p.part.at(p.u0 + (p.u0 < 3.0 ? 0.8 : -0.8), 0.0, p.v0);

					for (int side = -1; side <= 1; side += 2) {
						low = Math.min(low, p.part.at(p.u0, side * Ship.half(p.u0, Math.max(p.v0, -5.5), Ship.in(p.u0)), p.v0).y);
					}
				} else {
					mid = p.part.at((p.u0 + p.u1) / 2.0, p.s0 - 0.8, p.v0);
					low = Math.min(p.part.at(p.u0, p.s0, p.v0).y, p.part.at(p.u1, p.s0, p.v0).y);
				}
			}
		}

		return new Vec3(mid.x, Math.max(Wreck.GROUND + 0.02, low - 0.55), mid.z);
	}

	/** Chance of a place, for wear. */
	public static float chance(int a, int b, int c) {
		return Noise.hash(a, b, c, 347);
	}

	/** (What the hold's floor is for the marks.) */
	public static final double BELOW = HOLD;
}
