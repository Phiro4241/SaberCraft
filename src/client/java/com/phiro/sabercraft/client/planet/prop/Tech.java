package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.TechTiles;

/**
 * Phase 34: the hand of Osmara's makers, for the models of {@link Kit}: casings of enamelled sheet on graphite frames, small lamps that say the same
 * everywhere (teal: ready, open; amber: waits, shut; red: danger, locked; white-blue: a picture of light), screens, and the one script of the planet:
 * what is written with {@link #write} can really be read, letter by letter.
 */
final class Tech {
	/** The colours of the lamps. */
	static final int AMBER = 0;
	static final int RED = 1;
	static final int TEAL = 2;
	static final int WHITE = 3;
	/** What a lamp does: burns, blinks slowly, twice and rests, swells, takes its turn among three, flickers. */
	static final int BURNS = 0;
	static final int SLOW = 1;
	static final int TWICE = 2;
	static final int SWELLS = 3;
	static final int FIRST = 4;
	static final int SECOND = 5;
	static final int THIRD = 6;
	static final int FLICKERS = 7;

	/** The enamel nobody painted, the frames, writing on light and on dark ground. */
	static final int SAND = 0xFFF2EBDC;
	static final int FRAME = 0xFFFFFFFF;
	static final int INK = 0xFF3A3A3E;
	static final int CHALK = 0xFFF0E9D8;
	/** The enamels of the town. */
	static final int[] ENAMELS = {SAND, 0xFF8FB8AE, 0xFFC88064, 0xFFDCBC78, 0xFF8898A8, 0xFFC9C6BC};

	private Tech() {
	}

	// --- Lamps ---------------------------------------------------------------------------------------

	private static double[] cell(int colour, int way) {
		// (Half a texel in from the edge, so that no neighbour shines through from afar.)
		double u = way / 8.0 + 0.01;
		double v = colour / 8.0 + 0.01;
		return new double[] {u, v, u + 0.105, v + 0.105};
	}

	/** A small lamp flat on a face that looks south. */
	static void dot(Kit k, int colour, int way, double x, double y, double z, double r) {
		double[] c = cell(colour, way);
		k.mat(TechTiles.LAMPS).bright().onSouth(x - r, y - r, x + r, y + r, z, c[0], c[1], c[2], c[3]).lit();
	}

	/** A lamp that stands out: a block that shines on the sides that are asked for (0 to 5: those of a box). */
	static void lamp(Kit k, int colour, int way, double x0, double y0, double z0, double x1, double y1, double z1, int faces) {
		double[] c = cell(colour, way);
		k.mat(TechTiles.LAMPS).bright();

		if ((faces & Kit.SOUTH) != 0) {
			k.onSouth(x0, y0, x1, y1, z1, c[0], c[1], c[2], c[3]);
		}

		if ((faces & Kit.NORTH) != 0) {
			k.onNorth(x0, y0, x1, y1, z0, c[0], c[1], c[2], c[3]);
		}

		if ((faces & Kit.EAST) != 0) {
			k.onEast(z0, y0, z1, y1, x1, c[0], c[1], c[2], c[3]);
		}

		if ((faces & Kit.WEST) != 0) {
			k.onWest(z0, y0, z1, y1, x0, c[0], c[1], c[2], c[3]);
		}

		if ((faces & Kit.UP) != 0) {
			k.onTop(x0, z0, x1, z1, y1, c[0], c[1], c[2], c[3]);
		}

		if ((faces & Kit.DOWN) != 0) {
			k.quad(Kit.p(x0, y0, z1), Kit.p(x0, y0, z0), Kit.p(x1, y0, z0), Kit.p(x1, y0, z1), c[0], c[1], c[2], c[3]);
		}

		k.lit();
	}

	/** A warning lamp on a rod or a roof: a foot and the light on it, its middle on x, z. */
	static void beacon(Kit k, int colour, int way, double x, double y, double z, double r) {
		k.mat(TechTiles.GRAPHITE).box(x - r * 1.3, y, z - r * 1.3, x + r * 1.3, y + r * 0.6, z + r * 1.3);
		lamp(k, colour, way, x - r, y + r * 0.6, z - r, x + r, y + r * 2.6, z + r, Kit.STAND);
	}

	// --- Writing -------------------------------------------------------------------------------------

	/** How wide a line is; {@code size}: the height of the letters' line, a letter fills seven eighths of it. */
	static double width(String text, double size) {
		return text.length() * size * 0.75;
	}

	/** The number of a sign: a letter, a number, or a mark by its name. */
	private static int sign(String s) {
		int at = s.length() == 1 ? TechTiles.SIGNS.indexOf(s.charAt(0)) : -1;
		return at >= 0 ? at : TechTiles.SIGNS.length() + TechTiles.MARKS.indexOf(s);
	}

	private static void one(Kit k, int sign, int rgb, double x, double y, double z, double size) {
		double u = (sign % 4 * 16 + 2) / 64.0;
		double v = sign % 16 / 4 * 0.25;
		k.mat(TechTiles.SIGNS_A + sign / 16, rgb).onSouth(x, y, x + size * 0.75, y + size, z, u, v, u + 0.1875, v + 0.25);
	}

	/** A line in the planet's script on a face that looks south, its middle at x, its lower edge at y. Capital letters, numbers, spaces. */
	static void write(Kit k, String text, int rgb, double x, double y, double z, double size) {
		double at = x - width(text, size) / 2;

		for (int i = 0; i < text.length(); i++) {
			int sign = TechTiles.SIGNS.indexOf(text.charAt(i));

			if (sign >= 0) {
				one(k, sign, rgb, at + i * size * 0.75, y, z, size);
			}
		}
	}

	/** The same beginning at x. */
	static void writeFrom(Kit k, String text, int rgb, double x, double y, double z, double size) {
		write(k, text, rgb, x + width(text, size) / 2, y, z, size);
	}

	/** One of the marks: left, up, right, down, drop, bolt, lamp, boat, fish, warn, wave, dot; its middle at x, its lower edge at y. */
	static void mark(Kit k, String name, int rgb, double x, double y, double z, double size) {
		one(k, sign(name), rgb, x - size * 0.375, y, z, size);
	}

	/** Numbers sprayed on the ground (read from the south), the middle at x, z. */
	static void spray(Kit k, String digits, int rgb, double x, double y, double z, double size) {
		double at = x - digits.length() * size * 0.8 / 2;

		for (int i = 0; i < digits.length(); i++) {
			int n = digits.charAt(i) == '^' ? 10 : digits.charAt(i) == '!' ? 11 : digits.charAt(i) - '0';
			double u = n % 4 % 2 * 0.5 + 0.05;
			double v = n % 4 / 2 * 0.5;
			k.mat(TechTiles.SPRAY_A + n / 4, rgb).onTop(at, z - size / 2, at + size * 0.8, z + size / 2, y, u, v, u + 0.4, v + 0.5);
			at += size * 0.8;
		}
	}

	/** The same on an upright face that looks south, the middle at x, the lower edge at y. */
	static void sprayWall(Kit k, String digits, int rgb, double x, double y, double z, double size) {
		double at = x - digits.length() * size * 0.8 / 2;

		for (int i = 0; i < digits.length(); i++) {
			int n = digits.charAt(i) == '^' ? 10 : digits.charAt(i) == '!' ? 11 : digits.charAt(i) - '0';
			double u = n % 4 % 2 * 0.5 + 0.05;
			double v = n % 4 / 2 * 0.5;
			k.mat(TechTiles.SPRAY_A + n / 4, rgb).onSouth(at, y, at + size * 0.8, y + size, z, u, v, u + 0.4, v + 0.5);
			at += size * 0.8;
		}
	}

	// --- Screens and pictures of light ---------------------------------------------------------------------

	/** A screen in its frame, on a face that looks south; {@code z}: the wall behind it, it stands out {@code deep}. */
	static void screen(Kit k, int tile, double x0, double y0, double x1, double y1, double z, double deep) {
		double e = 0.025;
		k.mat(TechTiles.GRAPHITE).bev(x0 - e, y0 - e, z, x1 + e, y1 + e, z + deep, 0.012, Kit.ALL & ~Kit.NORTH);
		k.mat(tile).bright().onSouth(x0, y0, x1, y1, z + deep + 0.003, 0, 0, 1, 1).lit();
	}

	/** A picture of light, seen from both sides (it does not read backwards: each side has its own). */
	static void light(Kit k, int tile, int rgb, int alpha, double x0, double y0, double x1, double y1, double z, double u0, double v0, double u1, double v1) {
		if (k.dark) {
			return;
		}

		k.holo(tile, rgb, alpha).onSouth(x0, y0, x1, y1, z + 0.004, u0, v0, u1, v1).onNorth(x0, y0, x1, y1, z - 0.004, u0, v0, u1, v1).lit();
	}

	static void light(Kit k, int tile, int rgb, int alpha, double x0, double y0, double x1, double y1, double z) {
		light(k, tile, rgb, alpha, x0, y0, x1, y1, z, 0, 0, 1, 1);
	}

	/** The same picture on two sheets crossed, for what is seen from all round. */
	static void crossed(Kit k, int tile, int rgb, int alpha, double x, double y0, double y1, double z, double w) {
		k.at(x, 0, z);
		light(k, tile, rgb, alpha, -w / 2, y0, w / 2, y1, 0);
		k.end().at(x, 0, z, 90);
		light(k, tile, rgb, alpha, -w / 2, y0, w / 2, y1, 0);
		k.end();
	}

	/** The faint cone between a projector's eye and its picture. */
	static void cone(Kit k, double x, double y0, double y1, double z, double r0, double r1) {
		k.at(x, 0, z).holo(TechTiles.ENAMEL, 0x7FD8EC, 22).both(true).lathe(10, r0, y0, r1, y1).both(false).lit().end();
	}

	/** A projector's eye in the top of something, looking up. */
	static void eye(Kit k, double x, double y, double z, double r) {
		k.mat(TechTiles.GRAPHITE).latheAt(x, y, z, 10, r * 1.25, 0, r * 1.25, 0.03, r, 0.045);
		k.mat(TechTiles.LENS).bright().disc(x, y + 0.036, z, r, 10, true).lit();
	}

	// --- Casings -------------------------------------------------------------------------------------------

	/** A machine's casing: enamelled sheet with cut edges, a dark foot, a lid of fins on top. */
	static void casing(Kit k, double x0, double z0, double x1, double z1, double h, int enamel) {
		k.mat(TechTiles.GRAPHITE).box(x0 + 0.03, 0, z0 + 0.03, x1 - 0.03, 0.07, z1 - 0.03, Kit.SIDES);
		k.mat(TechTiles.CASING, enamel).bev(x0, 0.06, z0, x1, h, z1, 0.035, Kit.ALL);
	}

	/** Cooling fins on a face that looks south. */
	static void fins(Kit k, double x0, double y0, double x1, double y1, double z) {
		k.mat(TechTiles.FINS).scale(0.5).face(Kit.p(x0, y1, z), Kit.p(x1 - x0, 0, 0), Kit.p(0, y0 - y1, 0), false);
	}

	/** A cable on a wall or a casing with brackets that hold it: points x, y in the plane z. */
	static void wire(Kit k, double z, double r, double... xy) {
		double[] at = new double[xy.length / 2 * 3];

		for (int i = 0; i < xy.length / 2; i++) {
			at[i * 3] = xy[i * 2];
			at[i * 3 + 1] = xy[i * 2 + 1];
			at[i * 3 + 2] = z + r;
		}

		k.mat(com.phiro.sabercraft.client.interior.tiles.CommonTiles.CABLES).tube(r, 4, false, at);
		k.mat(TechTiles.GRAPHITE);

		for (int i = 0; i + 1 < xy.length / 2; i++) {
			double x = (xy[i * 2] + xy[i * 2 + 2]) / 2;
			double y = (xy[i * 2 + 1] + xy[i * 2 + 3]) / 2;
			boolean up = Math.abs(xy[i * 2 + 3] - xy[i * 2 + 1]) > Math.abs(xy[i * 2 + 2] - xy[i * 2]);
			k.box(x - (up ? r * 2 : 0.012), y - (up ? 0.012 : r * 2), z, x + (up ? r * 2 : 0.012), y + (up ? 0.012 : r * 2), z + r * 2.4, Kit.ALL & ~Kit.NORTH);
		}
	}
}
