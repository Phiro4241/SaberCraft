package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.TechTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.prop.TechProps;

/** Phase 34: the technology of the planet's harbours, see {@link TechProps}. */
final class TechModels {
	/** The enamels of signs: sea, blue, red, green, sand, dark. */
	private static final int[] PLATES = {0xFF7FC0B6, 0xFF7C94B4, 0xFFD07A60, 0xFF8CBC98, 0xFFE9DFC6, 0xFFB4B8B6};
	private static final int[] SCREENS = {TechTiles.DOOR, TechTiles.TEXT, TechTiles.RADAR, TechTiles.WAVE, TechTiles.TIDE, TechTiles.TICKER};

	private TechModels() {
	}

	static void init() {
		PropModels.add("door_frame", tech(TechModels::doorFrame));
		PropModels.add("wall_panel", tech(TechModels::wallPanel));
		PropModels.add("wall_screen", tech(TechModels::wallScreen));
		PropModels.add("wall_fins", tech(TechModels::wallFins));
		PropModels.add("wall_plate", tech(TechModels::wallPlate));
		PropModels.add("wall_strip", tech(TechModels::wallStrip));
		PropModels.add("wall_box", tech(TechModels::wallBox));
		PropModels.add("wall_sign", tech(TechModels::wallSign));
		PropModels.add("wall_number", tech(TechModels::wallNumber));
		PropModels.add("wall_arms", tech(TechModels::wallArms));
		PropModels.add("holo_sign", tech(TechModels::holoSign));
		PropModels.add("wall_flag", tech(TechModels::wallFlag));
		PropModels.add("fog_mast", tech(TechModels::fogMast));
		PropModels.add("roof_pod", tech(TechModels::roofPod));
		PropModels.add("roof_fins", tech(TechModels::roofFins));
		PropModels.add("roof_pipes", tech(TechModels::roofPipes));
		PropModels.add("sensor_mast", tech(TechModels::sensorMast));
		PropModels.add("transformer", tech(TechModels::transformer));
		PropModels.add("cell_rack", tech(TechModels::cellRack));
		PropModels.add("charger", tech(TechModels::charger));
		PropModels.add("terminal", tech(TechModels::terminal));
		PropModels.add("condenser", tech(TechModels::condenser));
		PropModels.add("vending", tech(TechModels::vending));
		PropModels.add("cooker", tech(TechModels::cooker));
		PropModels.add("crate_lit", tech(TechModels::crateLit));
		PropModels.add("tool_trolley", tech(TechModels::toolTrolley));
		PropModels.add("creeper_board", tech(TechModels::creeperBoard));
		PropModels.add("floor_tools", tech(TechModels::floorTools));
		PropModels.add("loading_arm", tech(TechModels::loadingArm));
		PropModels.add("sled_open", tech(TechModels::sledOpen));
		PropModels.add("scan_gate", tech(TechModels::scanGate));
		PropModels.add("post_light", tech(TechModels::postLight));
		PropModels.add("guide_post", tech(TechModels::guidePost));
		PropModels.add("holo_pad", tech(TechModels::holoPad));
		PropModels.add("holo_stand", tech(TechModels::holoStand));
		PropModels.add("holo_picture", tech(TechModels::holoPicture));
		PropModels.add("ground_number", tech(TechModels::groundNumber));
		PropModels.add("ground_stripes", tech(TechModels::groundStripes));
		PropModels.add("ground_line", tech(TechModels::groundLine));
		PropModels.add("ground_duct", tech(TechModels::groundDuct));
	}

	/** Like {@link Kit#of}, but these things also stand there with their light out, see {@link TechProps#DARK}. */
	static PropModels.Model tech(java.util.function.Consumer<Kit> shape) {
		return (b, variant) -> {
			Kit kit = new Kit(b, variant & ~TechProps.DARK);
			kit.dark = (variant & TechProps.DARK) != 0;
			shape.accept(kit);
		};
	}

	private static int enamel(int i) {
		return Tech.ENAMELS[Math.floorMod(i, Tech.ENAMELS.length)];
	}

	// --- On walls --------------------------------------------------------------------------------------------

	/** Round a door: jambs of sheet with a dark inner edge, a head piece with the lamp, a panel at the hand's height. See {@link TechProps#frame}. */
	private static void doorFrame(Kit k) {
		double half = (k.v & 1) == 0 ? 0.5 : 1.0;
		int lamp = k.v >> 1 & 3;
		int panel = k.v >> 3 & 3;
		int enamel = enamel(k.v >> 5 & 7);
		boolean head = (k.v >> 8 & 1) == 0;
		double h = (k.v >> 9 & 15) * 0.5;
		double z = -0.5;
		double top = head ? h + 0.3 : h;

		for (int s = -1; s <= 1; s += 2) {
			double in = s * half;
			double out = s * (half + 0.2);
			k.mat(TechTiles.ENAMEL, enamel).box(Math.min(in, out), 0.0, z, Math.max(in, out), h, z + 0.12, Kit.ALL & ~Kit.NORTH & ~Kit.DOWN, 1);
			// The dark edge, a foot, the seam where the two sheets meet.
			k.mat(TechTiles.GRAPHITE).box(Math.min(in, in + s * 0.045), 0, z, Math.max(in, in + s * 0.045), h, z + 0.145, Kit.ALL & ~Kit.NORTH & ~Kit.DOWN, 1);
			k.box(Math.min(in + s * 0.045, out + s * 0.015), 0, z, Math.max(in + s * 0.045, out + s * 0.015), 0.16, z + 0.14, Kit.ALL & ~Kit.NORTH);
			k.box(Math.min(in + s * 0.045, out), h * 0.62, z + 0.11, Math.max(in + s * 0.045, out), h * 0.62 + 0.03, z + 0.128, Kit.SOUTH | Kit.UP | Kit.DOWN | Kit.EAST | Kit.WEST);
		}

		if (head) {
			k.mat(TechTiles.ENAMEL, enamel).bev(-half - 0.2, h, z, half + 0.2, top, z + 0.2, 0.03, Kit.ALL & ~Kit.NORTH);
			k.mat(TechTiles.GRAPHITE).box(-half + 0.08, h + 0.06, z + 0.19, half - 0.08, h + 0.22, z + 0.21, Kit.ALL & ~Kit.NORTH);
			Tech.lamp(k, lamp, lamp == Tech.TEAL ? Tech.BURNS : Tech.SLOW, -half * 0.5, h + 0.115, z + 0.205, half * 0.5, h + 0.165, z + 0.222, Kit.SOUTH | Kit.UP | Kit.DOWN);
			k.mat(TechTiles.GRAPHITE).bolts(-half - 0.14, h + 0.15, z + 0.2, half + 0.14, h + 0.15, z + 0.2, 2, 0.03);
		}

		if (panel != 0) {
			double x = (panel == 1 ? -1 : 1) * (half + 0.11);
			k.mat(TechTiles.GRAPHITE).bev(x - 0.085, 1.02, z + 0.11, x + 0.085, 1.42, z + 0.16, 0.012, Kit.ALL & ~Kit.NORTH);
			k.mat(TechTiles.DOOR).bright().onSouth(x - 0.065, 1.24, x + 0.065, 1.39, z + 0.163, 0, 0, 1, 1).lit();
			k.mat(TechTiles.KEYS).onSouth(x - 0.065, 1.05, x + 0.065, 1.21, z + 0.163, 0.06, 0.06, 0.94, 0.94);
			Tech.wire(k, z, 0.012, x + (panel == 1 ? -0.16 : 0.16), 1.2, x + (panel == 1 ? -0.16 : 0.16), Math.min(2.2, h + 0.1));
		}
	}

	/** A small panel at the hand's height beside doors and at machines: a screen (see {@link TechProps#DOOR}), keys, a lamp, its cable. */
	private static void wallPanel(Kit k) {
		int screen = Math.floorMod(k.v, 6);
		int enamel = enamel(k.v / 6);
		k.mat(TechTiles.ENAMEL, enamel).bev(-0.17, 0.8, -0.5, 0.17, 1.38, -0.41, 0.02, Kit.ALL & ~Kit.NORTH);
		k.mat(TechTiles.GRAPHITE).box(-0.14, 1.06, -0.412, 0.14, 1.34, -0.4, Kit.ALL & ~Kit.NORTH);
		k.mat(SCREENS[screen]).bright().onSouth(-0.12, 1.08, 0.12, 1.32, -0.397, 0, 0, 1, screen == TechProps.TICKER ? 0.75 : 1).lit();
		k.mat(TechTiles.KEYS).onSouth(-0.13, 0.84, 0.05, 1.03, -0.407, 0.05, 0.06, 0.95, 0.94);
		Tech.dot(k, screen == TechProps.DOOR ? Tech.TEAL : Tech.AMBER, Tech.SWELLS, 0.11, 0.97, -0.406, 0.022);
		k.mat(CommonTiles.CABLES).tube(0.016, 4, false, 0.0, 1.37, -0.47, 0.0, 1.6, -0.48, 0.0, 1.75, -0.485);
		k.mat(TechTiles.GRAPHITE).box(-0.045, 1.72, -0.5, 0.045, 1.8, -0.455, Kit.ALL & ~Kit.NORTH);
	}

	/** A display on a wall, 0.95 x 0.75: the log, the beam, the fog; numbers beside it. */
	private static void wallScreen(Kit k) {
		int screen = 1 + Math.floorMod(k.v, 4);
		k.mat(TechTiles.ENAMEL, enamel(k.v / 4)).bev(-0.5, 0.7, -0.5, 0.5, 1.5, -0.4, 0.03, Kit.ALL & ~Kit.NORTH);
		k.mat(TechTiles.GRAPHITE).box(-0.44, 0.77, -0.402, 0.22, 1.44, -0.385, Kit.ALL & ~Kit.NORTH);
		k.mat(SCREENS[screen]).bright().onSouth(-0.41, 0.8, 0.19, 1.41, -0.382, 0, 0, 1, 1).lit();
		k.mat(TechTiles.KEYS).onSouth(0.26, 0.78, 0.45, 0.98, -0.397, 0.05, 0.06, 0.95, 0.94);
		k.mat(TechTiles.GRILLE, enamel(k.v / 4)).onSouth(0.25, 1.02, 0.46, 1.22, -0.397, 0, 0, 1, 1);

		for (int i = 0; i < 3; i++) {
			Tech.dot(k, i == 2 ? Tech.AMBER : Tech.TEAL, Tech.FIRST + i, 0.29 + i * 0.065, 1.35, -0.396, 0.02);
		}

		Tech.wire(k, -0.5, 0.018, 0.3, 1.49, 0.3, 1.95);
	}

	/** Cooling fins on a wall, 0.9 wide; some with a fan under them. */
	private static void wallFins(Kit k) {
		int enamel = enamel(k.v / 2);
		k.mat(TechTiles.ENAMEL, enamel).box(-0.45, 0.0, -0.5, 0.45, 0.06, -0.3).box(-0.45, 0.74, -0.5, 0.45, 0.8, -0.3);
		k.mat(TechTiles.GRAPHITE).box(-0.42, 0.06, -0.5, 0.42, 0.74, -0.47, Kit.SOUTH);

		if (k.v % 2 == 0) {
			k.mat(CommonTiles.STEEL, 0xFFD0D0CC);

			for (int i = 0; i < 9; i++) {
				double x = -0.4 + i * 0.1;
				k.box(x - 0.012, 0.06, -0.48, x + 0.012, 0.74, -0.32, Kit.SIDES);
			}
		} else {
			k.mat(TechTiles.ENAMEL, enamel).box(-0.45, 0.06, -0.5, -0.41, 0.74, -0.3).box(0.41, 0.06, -0.5, 0.45, 0.74, -0.3);
			Tech.fins(k, 0.03, 0.08, 0.41, 0.72, -0.33);
			k.mat(TechTiles.GRILLE, enamel).onSouth(-0.41, 0.19, 0.03, 0.62, -0.328, 0, 0, 1, 1);
			k.mat(TechTiles.ENAMEL, enamel).onSouth(-0.41, 0.06, 0.03, 0.19, -0.33, 0, 0, 0.5, 0.2).onSouth(-0.41, 0.62, 0.03, 0.74, -0.33, 0, 0, 0.5, 0.2);
		}

		k.mat(CommonTiles.PIPE, 0xFFB88060).tube(0.03, 5, false, 0.3, 0.0, -0.42, 0.3, -0.16, -0.42, 0.36, -0.22, -0.44, 0.36, -0.3, -0.5);
	}

	/** Sheets screwed over a wall: number % 4 its kind (ribbed, plain, a lid, patched), /4 % 6 the enamel, /24 % 4 the size: 1 x 1, 2 x 1, 1 x 2, 2 x 2 cells; its lower left cell is the origin's. */
	private static void wallPlate(Kit k) {
		int kind = k.v % 4;
		int enamel = enamel(k.v / 4 % 6);
		int size = k.v / 24 % 4;
		double x0 = -0.48;
		double x1 = (size & 1) == 0 ? 0.48 : 1.48;
		double y1 = (size & 2) == 0 ? 0.98 : 1.98;
		double z = -0.5;

		if (kind == 3) {
			// One plate and what has run out from under it.
			k.mat(TechTiles.PATCH).onSouth(x0 + 0.05, 0.0, x1 - 0.05, y1, z + 0.012, 0, 0, 1, 1);
			k.mat(TechTiles.STICKERS).onSouth(x1 - 0.36, y1 - 0.4, x1 - 0.16, y1 - 0.24, z + 0.016, 0.52, 0, 1, 0.48);
			return;
		}

		k.mat(kind == 0 ? TechTiles.RIBBED : kind == 1 ? TechTiles.CASING : TechTiles.ENAMEL, enamel).box(x0, 0.02, z, x1, y1, z + 0.05, Kit.ALL & ~Kit.NORTH, 0);
		k.mat(TechTiles.GRAPHITE).box(x0, 0.02, z + 0.05, x1, 0.07, z + 0.065, Kit.ALL & ~Kit.NORTH).box(x0, y1 - 0.05, z + 0.05, x1, y1, z + 0.065, Kit.ALL & ~Kit.NORTH);

		if (kind == 2) {
			k.mat(TechTiles.HATCH, Kit.shade(enamel, 1.05)).onSouth((x0 + x1) / 2 - 0.36, y1 / 2 - 0.36, (x0 + x1) / 2 + 0.36, y1 / 2 + 0.36, z + 0.054, 0, 0, 1, 1);
		} else if (k.r(2) < 0.5) {
			k.mat(TechTiles.STICKERS).onSouth(x1 - 0.32, 0.16, x1 - 0.12, 0.32, z + 0.054, 0.02, 0.04, 0.48, 0.44);
		}
	}

	/** An upright or level line of light in a groove: number % 4 the colour, /4 % 2 level, /8 % 2 long. */
	private static void wallStrip(Kit k) {
		int colour = k.v & 3;
		double l = (k.v >> 3 & 1) == 0 ? 0.8 : 1.7;
		k.at(0, 0.5, -0.5, 0, 0, (k.v >> 2 & 1) == 0 ? 0 : 90);
		k.mat(TechTiles.GRAPHITE).box(-0.055, -0.4, 0, 0.055, l - 0.4, 0.05, Kit.ALL & ~Kit.NORTH, 1);
		Tech.lamp(k, colour, Tech.BURNS, -0.02, -0.36, 0.045, 0.02, l - 0.44, 0.062, Kit.SIDES & ~Kit.NORTH);
		k.end();
	}

	/** A box of the grid on a wall, 0.84 wide: coils behind a screen, a lid, warning, cables up. */
	private static void wallBox(Kit k) {
		int enamel = enamel(k.v / 2);
		k.mat(TechTiles.CASING, enamel).bev(-0.42, 0, -0.5, 0.42, 0.95, -0.18, 0.035, Kit.ALL);

		if (k.v % 2 == 0) {
			k.mat(TechTiles.HATCH, Kit.shade(enamel, 1.05)).onSouth(-0.38, 0.12, 0.08, 0.82, -0.176, 0.03, 0.03, 0.97, 0.97);
			Tech.fins(k, 0.13, 0.42, 0.37, 0.84, -0.176);
			k.mat(TechTiles.STICKERS).onSouth(0.14, 0.14, 0.36, 0.34, -0.176, 0.02, 0.04, 0.48, 0.44);
		} else {
			k.mat(TechTiles.BREAKERS).onSouth(-0.36, 0.16, 0.12, 0.8, -0.176, 0, 0, 1, 1);
			Tech.write(k, "HV", 0xFFA83C28, 0.25, 0.6, -0.176, 0.15);
			Tech.mark(k, "bolt", 0xFFA83C28, 0.25, 0.3, -0.176, 0.24);
		}

		for (int i = 0; i < 3; i++) {
			Tech.dot(k, i == 2 ? Tech.AMBER : Tech.TEAL, i == 2 ? Tech.TWICE : Tech.BURNS, 0.17 + i * 0.08, 0.9, -0.177, 0.018);
		}

		for (int i = 0; i < 3; i++) {
			double x = -0.26 + i * 0.26;
			k.mat(TechTiles.CERAMIC).scale(0.34).latheAt(x, 0.95, -0.34, 7, 0.05, 0, 0.065, 0.04, 0.04, 0.08, 0.06, 0.12, 0.02, 0.17);
			k.mat(CommonTiles.CABLES).tube(0.02, 4, false, x, 1.1, -0.34, x, 1.24, -0.36, x * 0.7, 1.42, -0.46, x * 0.6, 1.6, -0.485);
		}

		k.mat(TechTiles.GRAPHITE).box(-0.2, 1.54, -0.5, 0.2, 1.62, -0.45);
	}

	/** A plate over a gate or on a wall that says a word, see {@link TechProps#word}; as wide as the word, 0.42 high; a line of light over it. */
	private static void wallSign(Kit k) {
		String word = TechProps.WORDS.get(Math.min(TechProps.WORDS.size() - 1, k.v >> 3));
		int which = Math.min(5, k.v & 7);
		boolean pale = which == 4;
		double size = 0.26;
		double w = Tech.width(word, size) / 2 + 0.12;
		k.mat(TechTiles.GRAPHITE).bev(-w - 0.04, 0.26, -0.5, w + 0.04, 0.74, -0.45, 0.015, Kit.ALL & ~Kit.NORTH);
		k.mat(pale ? TechTiles.ENAMEL : TechTiles.PLATE_DARK, PLATES[which]).onSouth(-w, 0.3, w, 0.7, -0.447, 0, 0, 1, 1);
		Tech.write(k, word, pale ? Tech.INK : 0xFFFFF2D8, 0, 0.37, -0.443, size);
		k.mat(TechTiles.ENAMEL, 0xFFB9C4BE).box(-w - 0.05, 0.74, -0.5, w + 0.05, 0.775, -0.34);
		Tech.lamp(k, word.equals("NO ENTRY") || word.equals("HIGH VOLTAGE") ? Tech.RED : Tech.AMBER, Tech.BURNS, -w + 0.05, 0.725, -0.43, w - 0.05, 0.74, -0.39, Kit.SOUTH | Kit.DOWN);
	}

	/** Numbers sprayed on a wall: number % 1000 (10: an arrow up, 11: a warning), /1000 the paint, /10000 half the height. */
	private static void wallNumber(Kit k) {
		int n = k.v % 1000;
		int[] paints = {0xFFF0E8D4, 0xFF3C4046, 0xFFD88C58, 0xFF7FB8AE};
		double size = 0.9 + 0.5 * (k.v / 10000);
		Tech.sprayWall(k, n == 910 ? "^" : n == 911 ? "!" : Integer.toString(n), paints[k.v / 1000 % 4], 0, 0, -0.494, size);
	}

	/** An aerial and a small dish on an arm of a wall, over everything that walks below. */
	private static void wallArms(Kit k) {
		k.mat(TechTiles.GRAPHITE).bev(-0.12, 0.2, -0.5, 0.12, 0.6, -0.44, 0.015, Kit.ALL & ~Kit.NORTH).box(-0.03, 0.4, -0.45, 0.03, 0.46, 0.0);
		k.mat(CommonTiles.PIPE, 0xFFC4C6BC).bar(0, 0.3, 0, 0, 1.9, 0, 0.03, 0.022, 6);

		if (k.v % 2 == 0) {
			k.mat(CommonTiles.STEEL).bar(-0.35, 1.7, 0, 0.35, 1.7, 0, 0.012, 0.012, 4).bar(-0.25, 1.5, 0, 0.25, 1.5, 0, 0.012, 0.012, 4).bar(-0.18, 1.3, 0, 0.18, 1.3, 0, 0.012, 0.012, 4);
			k.at(0, 0.95, 0.04, 20, 60, 0).mat(TechTiles.ENAMEL, Tech.SAND).both(true).lathe(10, 0.04, 0.05, 0.2, 0.1, 0.3, 0.2).both(false).mat(TechTiles.GRAPHITE).bar(0, 0.05, 0, 0, 0.26, 0, 0.012, 0.012, 4).end();
		} else {
			k.mat(TechTiles.ENAMEL, Tech.SAND).latheAt(0, 0.8, 0, 8, 0.05, 0, 0.11, 0.04, 0.11, 0.3, 0.05, 0.36);
			k.mat(TechTiles.GRAPHITE).box(-0.2, 1.5, -0.012, 0.2, 1.53, 0.012).box(-0.21, 1.4, -0.03, -0.17, 1.63, 0.03).box(0.17, 1.4, -0.03, 0.21, 1.63, 0.03);
		}

		Tech.beacon(k, Tech.RED, Tech.TWICE, 0, 1.88, 0, 0.022);
	}

	/** A projector on an arm that draws a picture into the air before a shop: number % 8 the picture, /8 % 2 larger. */
	private static void holoSign(Kit k) {
		double s = (k.v >> 3 & 1) == 0 ? 0.5 : 0.75;
		k.mat(TechTiles.GRAPHITE).bev(-0.1, 0.0, -0.5, 0.1, 0.4, -0.44, 0.015, Kit.ALL & ~Kit.NORTH);
		k.mat(TechTiles.ENAMEL, 0xFFB9C4BE).box(-0.045, 0.06, -0.45, 0.045, 0.14, 0.12 + s).box(-0.12, 0.05, 0.12, 0.12, 0.17, 0.12 + s * 1.6);
		Tech.wire(k, -0.5, 0.012, 0.0, 0.39, 0.0, 0.8);
		Tech.eye(k, 0, 0.17, 0.12 + s * 0.8, 0.09);
		k.at(0, 0.32, 0.12 + s * 0.8, 90);
		picture(k, k.v & 7, 0, s * 2, s, -0.15, s * 0.6);
		k.end();
		Tech.dot(k, Tech.TEAL, Tech.BURNS, 0.05, 0.3, -0.437, 0.016);
	}

	/** A picture of light, seen from both sides; its lower edge at y, h high, about its middle. What is to be read is thrown on a pane that stands on two rods at {@code foot}, {@code apart} from the middle. */
	private static void picture(Kit k, int which, double y, double h, double w, double foot, double apart) {
		if (which == TechProps.ROUTES || which == TechProps.NEWS || which == TechProps.PRICES || which == TechProps.WARNING) {
			// (What is to be read has something dark behind it: light alone is lost by day.)
			double wide = which == TechProps.ROUTES ? w * 1.35 : w;
			double high = which == TechProps.ROUTES ? h * 0.9 : h;

			if (!k.dark) {
				k.glass(TechTiles.ENAMEL, 0x0E2630, 120).both(true).onSouth(-wide - 0.03, y - 0.03, wide + 0.03, y + high + 0.03, 0, 0, 0, 1, 1).both(false).lit();
			}

			k.mat(TechTiles.GRAPHITE).box(-wide - 0.03, y - 0.05, -0.012, wide + 0.03, y - 0.025, 0.012);
			k.box(-apart - 0.012, foot, -0.012, -apart + 0.012, y - 0.05, 0.012, Kit.SIDES).box(apart - 0.012, foot, -0.012, apart + 0.012, y - 0.05, 0.012, Kit.SIDES);
		}

		if (which == TechProps.ROUTES) {
			Tech.light(k, TechTiles.BOARD_LEFT, 0xFFFFFF, 245, -w * 1.35, y, 0, y + h * 0.9, 0);
			Tech.light(k, TechTiles.BOARD_RIGHT, 0xFFFFFF, 245, 0, y, w * 1.35, y + h * 0.9, 0);
			return;
		}

		int tile = new int[] {TechTiles.GLOBE, TechTiles.SHIP, TechTiles.CHART, TechTiles.NEWS, TechTiles.FISH, TechTiles.PRICES, TechTiles.WARNING}[which];
		Tech.light(k, tile, 0xFFFFFF, 240, -w, y, w, y + h, 0);
	}

	/** A strip of cloth with a word of the script woven in, to be read downwards; 0.5 wide, 2 long. */
	private static void wallFlag(Kit k) {
		String word = TechProps.WORDS.get(Math.min(TechProps.WORDS.size() - 1, k.v >> 3));
		int c = new int[] {0xFF3F7F7A, 0xFF465A78, 0xFFA84A38, 0xFF5A7C62, 0xFFC08A3A, 0xFF5C5A60}[Math.min(5, k.v & 7)];
		k.mat(TechTiles.GRAPHITE).box(-0.32, 0.94, -0.5, 0.32, 0.98, -0.36);
		k.mat(CommonTiles.CANVAS, c).both(true).surface(3, 6, (a, b) -> Kit.p((a - 0.5) * 0.54, 0.95 - b * 2.0, -0.4 + 0.02 * Math.sin(a * 8 + b * 3) * b)).both(false);
		double size = Math.min(0.3, 1.7 / word.length());

		for (int i = 0; i < word.length(); i++) {
			Tech.write(k, word.substring(i, i + 1), 0xFFF4E2B4, 0, 0.8 - (i + 1) * size, -0.365, size * 0.92);
		}
	}

	// --- On roofs -----------------------------------------------------------------------------------------------

	/** Combs water out of the fog: a mast with three rings of fine cloth, a trough under each, a tank at its foot with a lamp and a tap. */
	private static void fogMast(Kit k) {
		int enamel = enamel(k.v);
		k.mat(TechTiles.GRAPHITE).lathe(10, 0.44, 0, 0.44, 0.06, 0.38, 0.1);
		k.mat(TechTiles.CASING, enamel).lathe(12, 0.38, 0.08, 0.41, 0.14, 0.41, 0.72, 0.34, 0.84, 0.12, 0.94);
		k.mat(TechTiles.GRAPHITE).lathe(12, 0.41, 0.4, 0.425, 0.42, 0.425, 0.46, 0.41, 0.48).lathe(8, 0.13, 0.92, 0.13, 1.02, 0.08, 1.06);
		k.mat(CommonTiles.PIPE, 0xFFC4C6BC).staves(8, 0.07, 1.0, 0.045, 4.5);
		Tech.lamp(k, Tech.TEAL, Tech.SWELLS, -0.04, 0.55, 0.4, 0.04, 0.6, 0.425, Kit.SOUTH | Kit.UP | Kit.DOWN | Kit.EAST | Kit.WEST);
		Tech.mark(k, "drop", Tech.INK, 0, 0.18, 0.418, 0.2);

		for (int i = 0; i < 3; i++) {
			double y = 1.5 + i * 1.02;
			double r = 0.62 - i * 0.11;
			double h = 0.78;
			k.mat(TechTiles.GRAPHITE).lathe(10, r, y - 0.02, r + 0.05, y, r + 0.05, y + 0.05, r - 0.01, y + 0.03).lathe(10, r - 0.02, y + h, r + 0.015, y + h, r + 0.015, y + h + 0.03, r - 0.02, y + h + 0.03);

			for (int j = 0; j < 3; j++) {
				double a = Math.PI * 2 * j / 3 + i;
				k.bar(0, y + 0.02, 0, Math.cos(a) * r, y + 0.02, Math.sin(a) * r, 0.014, 0.014, 4).bar(0, y + h, 0, Math.cos(a) * r, y + h, Math.sin(a) * r, 0.012, 0.012, 4);
			}

			k.mat(TechTiles.MESH, 0xFFDCE8E4).scale(0.8).both(true).lathe(10, r, y + 0.03, r - 0.04, y + h / 2, r, y + h).both(false);
			// What it combs out runs down inside.
			k.mat(CommonTiles.CABLES).tube(0.013, 4, false, 0.06, y, 0.05, 0.075, y - 0.3, 0.04, 0.07, y - 0.5, 0.03);
		}

		k.mat(TechTiles.GRAPHITE).lathe(6, 0.05, 4.48, 0.08, 4.52, 0.03, 4.6);
		k.mat(CommonTiles.STEEL).bar(0, 4.58, 0, 0, 5.1, 0, 0.01, 0.006, 4);
		Tech.beacon(k, Tech.TEAL, Tech.SLOW, 0, 5.06, 0, 0.026);
	}

	/** A low round housing for a flat roof, 1.6 across: panels, a hatch, a lamp, an aerial. */
	private static void roofPod(Kit k) {
		int enamel = enamel(k.v / 2);
		k.mat(TechTiles.GRAPHITE).lathe(12, 0.82, 0, 0.82, 0.08, 0.78, 0.1);
		k.mat(TechTiles.CASING, enamel).lathe(12, 0.78, 0.08, 0.76, 0.36, 0.62, 0.6, 0.36, 0.76, 0.16, 0.8);
		k.mat(TechTiles.GRAPHITE).lathe(8, 0.17, 0.78, 0.17, 0.86, 0, 0.88);

		if (k.v % 2 == 0) {
			k.mat(TechTiles.GRILLE, enamel).at(0, 0.33, 0.7, 0, -26, 0).onSouth(-0.24, -0.2, 0.24, 0.2, 0.065, 0, 0, 1, 1).end();
			k.mat(CommonTiles.STEEL).bar(0.1, 0.84, 0, 0.16, 1.7, 0, 0.012, 0.006, 4);
		} else {
			k.mat(TechTiles.GRAPHITE).at(0, 0.87, 0, 30).box(-0.03, 0, -0.03, 0.03, 0.18, 0.03).mat(TechTiles.ENAMEL, Tech.SAND).at(0, 0.2, 0.02, 0, 50, 0).both(true).lathe(10, 0.05, 0.02, 0.24, 0.07, 0.36, 0.18).both(false).end().end();
		}

		Tech.beacon(k, Tech.AMBER, Tech.SLOW, 0.45, 0.66, -0.2, 0.03);
		k.mat(CommonTiles.CABLES).soft(0.025, 5, -0.5, 0.2, -0.55, -0.8, 0.06, -0.7, -1.0, 0.025, -0.6, -1.2, 0.025, -0.8);
	}

	/** A block of fins that gives the warmth of the house's machines to the wind, 1.2 wide. */
	private static void roofFins(Kit k) {
		int enamel = enamel(k.v);
		k.mat(TechTiles.GRAPHITE).box(-0.6, 0, -0.34, 0.6, 0.08, 0.34, Kit.STAND);
		k.mat(TechTiles.ENAMEL, enamel).box(-0.6, 0.08, -0.38, -0.52, 0.82, 0.38).box(0.52, 0.08, -0.38, 0.6, 0.82, 0.38);
		k.mat(CommonTiles.STEEL, 0xFFCFCFCB);

		for (int i = 0; i < 9; i++) {
			double x = -0.44 + i * 0.11;
			k.box(x - 0.012, 0.08, -0.36, x + 0.012, 0.78, 0.36, Kit.SIDES | Kit.UP);
		}

		k.mat(CommonTiles.PIPE, 0xFFB88060).bar(-0.54, 0.3, 0, 0.54, 0.3, 0, 0.035, 0.035, 5).bar(-0.54, 0.58, 0, 0.54, 0.58, 0, 0.035, 0.035, 5);
		Tech.dot(k, Tech.TEAL, Tech.BURNS, 0.56, 0.7, 0.383, 0.018);
	}

	/** Three pipes of different height with their caps on one foot; the house breathes. */
	private static void roofPipes(Kit k) {
		k.mat(TechTiles.GRAPHITE).box(-0.5, 0, -0.24, 0.5, 0.1, 0.24, Kit.STAND);
		double[][] at = {{-0.3, 0.13, 0.85}, {0.04, 0.16, 1.15}, {0.34, 0.1, 0.62}};

		for (int i = 0; i < 3; i++) {
			double[] p = at[i];
			double y = p[2] - 0.12 * k.r(i);
			k.mat(i == 1 ? TechTiles.RIBBED : TechTiles.ENAMEL, enamel(k.v + i)).scale(0.8).at(p[0], 0.1, 0).lathe(8, p[1], 0, p[1], y - 0.22).end();
			k.mat(TechTiles.GRAPHITE).latheAt(p[0], y - 0.12, 0, 8, p[1] * 0.8, 0, p[1] * 1.35, 0.03, p[1] * 1.35, 0.08, p[1] * 0.6, 0.16, 0, 0.17);
		}
	}

	/** A thin mast with a ball of eyes, vanes and three lamps, 3.4 high. */
	private static void sensorMast(Kit k) {
		k.mat(TechTiles.GRAPHITE).box(-0.24, 0, -0.24, 0.24, 0.05, 0.24, Kit.STAND);
		k.mat(TechTiles.CASING, enamel(k.v)).bev(-0.17, 0.05, -0.17, 0.17, 0.42, 0.17, 0.03);
		k.mat(CommonTiles.PIPE, 0xFFC4C6BC).staves(7, 0.05, 0.4, 0.03, 3.0);
		k.mat(TechTiles.GRAPHITE).box(-0.45, 2.25, -0.015, 0.45, 2.29, 0.015).box(-0.5, 2.12, -0.05, -0.42, 2.42, 0.05).lathe(7, 0.05, 1.2, 0.07, 1.23, 0.07, 1.3, 0.045, 1.33);
		k.mat(TechTiles.ENAMEL, Tech.SAND).latheAt(0.45, 2.29, 0, 8, 0.03, 0, 0.09, 0.05, 0.09, 0.18, 0.03, 0.24).ball(0, 3.05, 0, 0.13, 10, 6);
		k.mat(TechTiles.LENS).at(0, 3.05, 0, 0, 90, 0).disc(0, 0.128, 0, 0.055, 8, true).end();
		k.mat(CommonTiles.STEEL).bar(0, 3.17, 0, 0, 3.6, 0, 0.01, 0.005, 4);

		for (int i = 0; i < 3; i++) {
			Tech.lamp(k, Tech.RED, Tech.FIRST + i, -0.05, 0.9 + i * 0.75, 0.035, 0.05, 0.95 + i * 0.75, 0.065, Kit.ALL);
		}
	}

	// --- Machines -------------------------------------------------------------------------------------------------

	/** A transformer of the harbour's net, 1.4 wide: fins, coils under three insulators, warnings, a hum one can see. */
	private static void transformer(Kit k) {
		int enamel = enamel(k.v);
		Tech.casing(k, -0.7, -0.42, 0.7, 0.42, 0.95, enamel);
		Tech.fins(k, -0.62, 0.16, 0.0, 0.86, 0.423);
		k.at(0, 0, 0, 180);
		Tech.fins(k, -0.6, 0.16, 0.6, 0.86, 0.423);
		k.end();
		k.mat(TechTiles.HATCH, Kit.shade(enamel, 1.05)).onSouth(0.06, 0.16, 0.62, 0.86, 0.423, 0.02, 0.02, 0.98, 0.98);
		k.mat(TechTiles.STICKERS).onSouth(0.24, 0.62, 0.44, 0.78, 0.427, 0.02, 0.04, 0.48, 0.44);
		Tech.dot(k, Tech.AMBER, Tech.TWICE, 0.54, 0.72, 0.428, 0.02);

		for (int i = 0; i < 3; i++) {
			double x = -0.42 + i * 0.42;
			k.mat(TechTiles.COIL).scale(0.4).latheAt(x, 0.95, 0, 8, 0.13, 0, 0.13, 0.13);
			k.mat(TechTiles.CERAMIC).scale(0.34).latheAt(x, 1.08, 0, 8, 0.13, 0, 0.06, 0.02, 0.085, 0.06, 0.05, 0.09, 0.075, 0.13, 0.03, 0.18, 0, 0.2);
		}

		k.mat(CommonTiles.CABLES).soft(0.022, 4, -0.42, 1.25, 0, -0.2, 1.38, 0.0, 0.0, 1.25, 0).soft(0.022, 4, 0.0, 1.25, 0, 0.2, 1.38, 0, 0.42, 1.25, 0);
	}

	/** A rack of power cells one can take out: 1.2 wide, 1.55 high; what flows in them glows, two are empty. */
	private static void cellRack(Kit k) {
		k.mat(TechTiles.GRAPHITE).box(-0.6, 0, -0.26, -0.54, 1.55, 0.26).box(0.54, 0, -0.26, 0.6, 1.55, 0.26).box(-0.54, 0.0, -0.26, 0.54, 0.1, 0.26).box(-0.54, 0.72, -0.26, 0.54, 0.8, 0.26);
		k.mat(TechTiles.ENAMEL, enamel(k.v)).box(-0.62, 1.44, -0.28, 0.62, 1.55, 0.28).box(-0.54, 0.1, -0.26, 0.54, 1.44, -0.2, Kit.SOUTH | Kit.NORTH);
		Tech.write(k, "CELLS", Tech.INK, 0.1, 1.45, 0.283, 0.085);

		for (int i = 0; i < 8; i++) {
			double x = -0.405 + i % 4 * 0.27;
			double y = i < 4 ? 0.8 : 0.1;
			double fill = k.r(i + 3);

			if (fill < 0.14) {
				k.mat(TechTiles.GRAPHITE).box(x - 0.09, y, -0.1, x + 0.09, y + 0.03, 0.1, Kit.STAND);
				Tech.dot(k, Tech.RED, Tech.SLOW, x, y - 0.045, 0.263, 0.014);
				continue;
			}

			k.at(x, y, 0.02);
			k.mat(TechTiles.GRAPHITE).lathe(8, 0.1, 0, 0.1, 0.1).lathe(8, 0.1, 0.48, 0.1, 0.56, 0.05, 0.59, 0, 0.59);
			k.mat(TechTiles.PLASMA, fill < 0.35 ? 0xFFFFC890 : 0xFFFFFFFF).bright().lathe(8, 0.08, 0.1, 0.08, 0.48).lit();
			k.end();
			Tech.dot(k, fill < 0.35 ? Tech.AMBER : Tech.TEAL, fill < 0.35 ? Tech.SWELLS : Tech.BURNS, x, y - 0.045, 0.263, 0.014);
		}
	}

	/** Where sleds and droids fill up: a pillar with a coil in its head, a cable on its hook, a mark on the ground. */
	private static void charger(Kit k) {
		int enamel = enamel(k.v);
		k.mat(TechTiles.GRAPHITE).box(-0.26, 0, -0.22, 0.26, 0.06, 0.22, Kit.STAND);
		k.mat(TechTiles.ENAMEL, enamel).bev(-0.2, 0.06, -0.17, 0.2, 1.08, 0.17, 0.035);
		k.mat(TechTiles.GRAPHITE).bev(-0.22, 1.08, -0.19, 0.22, 1.35, 0.19, 0.03);
		k.mat(TechTiles.WAVE).bright().onSouth(-0.15, 0.72, 0.15, 0.98, 0.174, 0, 0.1, 1, 1).lit();
		Tech.mark(k, "bolt", Tech.INK, -0.08, 0.36, 0.174, 0.26);
		Tech.spray(k, "^", 0xFFE8C070, 0, 0.012, 0.85, 0.6);
		Tech.lamp(k, Tech.TEAL, Tech.SWELLS, -0.17, 1.17, 0.18, 0.17, 1.24, 0.2, Kit.SOUTH);
		k.mat(CommonTiles.CABLES).soft(0.024, 5, 0.2, 1.15, 0.05, 0.32, 0.9, 0.12, 0.34, 0.3, 0.16, 0.24, 0.2, 0.2, 0.22, 0.6, 0.2);
		k.mat(TechTiles.GRAPHITE).box(0.19, 0.58, 0.14, 0.25, 0.78, 0.24);
	}

	/** Stands by itself and is asked: a sloped screen on a foot, 1.2 high. Number % 6: the screen. */
	private static void terminal(Kit k) {
		int screen = SCREENS[Math.floorMod(k.v, 5) + (Math.floorMod(k.v, 5) == 0 ? 1 : 0)];
		int enamel = enamel(k.v / 6);
		k.mat(TechTiles.GRAPHITE).box(-0.3, 0, -0.22, 0.3, 0.06, 0.24, Kit.STAND);
		k.mat(TechTiles.ENAMEL, enamel).bev(-0.2, 0.06, -0.18, 0.2, 0.78, 0.12, 0.03);
		k.mat(TechTiles.GRILLE, enamel).onSouth(-0.14, 0.14, 0.14, 0.42, 0.124, 0, 0, 1, 1);
		k.at(0, 0.98, 0.0, 0, -34, 0);
		k.mat(TechTiles.ENAMEL, enamel).bev(-0.32, -0.26, -0.09, 0.32, 0.26, 0.07, 0.03, Kit.ALL);
		k.mat(TechTiles.GRAPHITE).onSouth(-0.29, -0.09, 0.29, 0.23, 0.073, 0, 0, 0.6, 0.4);
		k.mat(screen).bright().onSouth(-0.27, -0.07, 0.27, 0.21, 0.076, 0, 0, 1, 1).lit();
		k.mat(TechTiles.KEYS).onSouth(-0.27, -0.23, 0.0, -0.11, 0.074, 0, 0, 1, 0.5);
		Tech.dot(k, Tech.TEAL, Tech.BURNS, 0.1, -0.17, 0.075, 0.02);
		Tech.dot(k, Tech.AMBER, Tech.FLICKERS, 0.18, -0.17, 0.075, 0.02);
		k.end();
		k.mat(CommonTiles.CABLES).soft(0.022, 5, 0.12, 0.2, -0.18, 0.18, 0.05, -0.32, 0.4, 0.024, -0.4);
	}

	/** Makes water out of air, 0.95 wide and 1.75 high: a fan, coils behind glass, a tap over a bowl, a line of the script. */
	private static void condenser(Kit k) {
		int enamel = enamel(k.v);
		Tech.casing(k, -0.48, -0.42, 0.48, 0.4, 1.55, enamel);
		k.mat(TechTiles.GRILLE, enamel).onSouth(-0.4, 0.82, 0.26, 1.48, 0.403, 0, 0, 1, 1);
		k.mat(TechTiles.GRAPHITE).box(-0.4, 0.2, 0.3, 0.12, 0.74, 0.404, Kit.SOUTH);
		k.mat(TechTiles.COIL).scale(0.35).at(-0.14, 0, 0.44).bar(-0.22, 0.6, 0, 0.22, 0.6, 0, 0.03, 0.03, 5).end();
		k.mat(CommonTiles.PIPE, 0xFFB88060).tube(0.02, 5, false, -0.14, 0.7, 0.4, -0.14, 0.7, 0.5, -0.14, 0.62, 0.52, -0.14, 0.55, 0.52);
		k.mat(TechTiles.ENAMEL, Tech.SAND).at(-0.14, 0.2, 0.5).lathe(8, 0.05, 0, 0.13, 0.03, 0.16, 0.09, 0.14, 0.09).end();
		k.mat(TechTiles.PLASMA, 0xFFB8D8E8).disc(-0.14, 0.27, 0.5, 0.14, 8, true);
		k.mat(TechTiles.GRAPHITE).box(-0.3, 0.17, 0.4, 0.02, 0.21, 0.6);
		Tech.write(k, "WATER", Tech.INK, 0.3, 0.66, 0.404, 0.075);
		Tech.mark(k, "drop", 0xFF3F7F8A, 0.3, 0.4, 0.404, 0.24);
		Tech.dot(k, Tech.TEAL, Tech.SWELLS, 0.36, 1.42, 0.404, 0.022);
		Tech.dot(k, Tech.AMBER, Tech.FLICKERS, 0.36, 1.33, 0.404, 0.022);
		k.mat(TechTiles.GRAPHITE).lathe(10, 0.3, 1.55, 0.34, 1.58, 0.34, 1.66, 0.12, 1.72, 0, 1.73);
	}

	/** Sells things for small coins, 1.05 wide, 2 high: rows of bottles and packets behind glass, lit; keys, a slot, a flap. */
	private static void vending(Kit k) {
		int enamel = k.v % 2 == 0 ? 0xFFC88064 : 0xFF8FB8AE;
		Tech.casing(k, -0.5, -0.4, 0.5, 0.36, 1.98, enamel);
		k.mat(TechTiles.PLATE_LIT, 0xFFFFE6BC).bright().onSouth(-0.44, 1.68, 0.44, 1.92, 0.363, 0, 0.1, 1, 0.9).lit();
		Tech.write(k, k.v % 2 == 0 ? "DRINKS" : "PROVISIONS", 0xFF7A3A28, 0, 1.71, 0.367, k.v % 2 == 0 ? 0.18 : 0.11);
		// The window: a lit box let into the front.
		k.mat(TechTiles.GRAPHITE).box(-0.45, 0.62, 0.3, 0.22, 1.62, 0.366, Kit.SOUTH);
		k.mat(TechTiles.PLATE_LIT, 0xFFBFE0DC).bright().onSouth(-0.42, 0.65, 0.19, 1.59, 0.369, 0, 0, 1, 1).lit();

		for (int row = 0; row < 3; row++) {
			double y = 0.68 + row * 0.31;
			k.mat(TechTiles.GRAPHITE).box(-0.42, y - 0.03, 0.369, 0.19, y - 0.005, 0.4);

			for (int i = 0; i < 5; i++) {
				if (k.r(row * 5 + i) < 0.15) {
					continue;
				}

				double x = -0.355 + i * 0.12;
				int c = new int[] {0xFF5F9A7A, 0xFFC86A48, 0xFF5C8CB0, 0xFFD8A850, 0xFFA0708C}[(i + row * 2) % 5];

				if (row == 1) {
					k.mat(CommonTiles.PAINT, c).box(x - 0.04, y - 0.005, 0.372, x + 0.04, y + 0.15, 0.395);
				} else {
					k.mat(CommonTiles.PAINT, c).box(x - 0.03, y - 0.005, 0.372, x + 0.03, y + 0.13, 0.395).box(x - 0.012, y + 0.13, 0.376, x + 0.012, y + 0.19, 0.391);
				}
			}
		}

		k.mat(TechTiles.KEYS).onSouth(0.27, 1.06, 0.47, 1.28, 0.364, 0, 0, 1, 1);
		k.mat(TechTiles.TICKER).bright().onSouth(0.26, 1.36, 0.48, 1.44, 0.364, 0, 0, 0.6, 0.25).lit();
		k.mat(TechTiles.GRAPHITE).box(-0.3, 0.2, 0.36, 0.3, 0.46, 0.385).mat(CommonTiles.STEEL).box(-0.25, 0.23, 0.385, 0.25, 0.43, 0.395);
		Tech.dot(k, Tech.TEAL, Tech.TWICE, 0.37, 0.98, 0.365, 0.024);
	}

	/** Cooks for a full house, 0.82 wide: an oven behind a glowing window, two pressure pots with glass lids on top, dials, a pipe for the steam. */
	private static void cooker(Kit k) {
		int enamel = enamel(k.v);
		Tech.casing(k, -0.41, -0.4, 0.41, 0.32, 0.9, enamel);
		k.mat(TechTiles.GRAPHITE).box(-0.41, 0.9, -0.4, 0.41, 0.93, 0.32, Kit.ALL);
		// The oven: something on a grid in an orange light.
		k.mat(TechTiles.GRAPHITE).bev(-0.38, 0.14, 0.31, 0.14, 0.6, 0.35, 0.015, Kit.ALL & ~Kit.NORTH);
		k.mat(TechTiles.PLATE_LIT, 0xFFFF9C48).bright().onSouth(-0.33, 0.19, 0.09, 0.53, 0.353, 0, 0, 1, 1).lit();
		k.mat(CommonTiles.STEEL, 0xFF60584E).box(-0.33, 0.33, 0.353, 0.09, 0.345, 0.358, Kit.SOUTH).mat(CommonTiles.PAINT, 0xFF6A3A24).box(-0.26, 0.345, 0.353, -0.14, 0.4, 0.359, Kit.SOUTH).box(-0.08, 0.345, 0.353, 0.03, 0.41, 0.359, Kit.SOUTH);
		k.mat(CommonTiles.STEEL).bar(-0.34, 0.57, 0.375, 0.1, 0.57, 0.375, 0.012, 0.012, 6);
		// Beside it the dials, over it what it says.
		k.mat(TechTiles.DIAL).onSouth(0.18, 0.42, 0.36, 0.6, 0.324, 0, 0, 1, 1).mat(TechTiles.KEYS).onSouth(0.18, 0.16, 0.36, 0.34, 0.324, 0, 0, 0.6, 0.6);
		k.mat(TechTiles.TICKER).bright().onSouth(-0.36, 0.68, 0.12, 0.8, 0.324, 0, 0, 1, 0.3).lit();
		Tech.dot(k, Tech.AMBER, Tech.BURNS, 0.21, 0.74, 0.324, 0.024);
		Tech.dot(k, Tech.TEAL, Tech.SWELLS, 0.32, 0.74, 0.324, 0.024);

		for (int i = 0; i < 2; i++) {
			double x = -0.205 + i * 0.41;
			k.mat(TechTiles.GRAPHITE).latheAt(x, 0.93, -0.02, 12, 0.195, 0, 0.195, 0.03);
			k.mat(CommonTiles.STEEL).latheAt(x, 0.96, -0.02, 12, 0.17, 0, 0.18, 0.02, 0.18, 0.24, 0.19, 0.25, 0.19, 0.27);
			k.mat(CommonTiles.PAINT, i == 0 ? 0xFFB8743C : 0xFF7F9A5C).disc(x, 1.19, -0.02, 0.17, 12, true);
			k.glass(TechTiles.GLASSY, 0xD8F0EC, 90).latheAt(x, 1.23, -0.02, 12, 0.185, 0, 0.16, 0.08, 0.09, 0.13, 0, 0.145);
			k.mat(TechTiles.GRAPHITE).latheAt(x, 1.37, -0.02, 8, 0.03, 0, 0.035, 0.03, 0, 0.045);
			k.mat(CommonTiles.PIPE, 0xFFB88060).tube(0.02, 6, false, x, 1.32, -0.12, x, 1.5, -0.2, x * 0.4, 1.62, -0.34);
		}

		k.mat(TechTiles.FINS).bar(0, 1.5, -0.38, 0, 2.02, -0.38, 0.07, 0.07, 10);
		k.mat(TechTiles.GRAPHITE).bar(0, 1.54, -0.38, 0, 1.58, -0.38, 0.09, 0.09, 10).bar(0, 1.98, -0.38, 0, 2.02, -0.38, 0.09, 0.09, 10).bar(0, 2.0, -0.38, 0, 2.0, -0.5, 0.07, 0.07, 10);
	}

	/** Cargo that wants power: a pressed box with a lamp field and its number, 1.24 wide; some are two. */
	private static void crateLit(Kit k) {
		int enamel = k.pick(1, Tech.SAND, 0xFF8FB8AE, 0xFFC88064, 0xFF8898A8, 0xFFDCBC78);
		boolean open = k.v % 4 == 3;
		k.mat(TechTiles.GRAPHITE).box(-0.6, 0, -0.4, -0.4, 0.09, 0.4, Kit.SIDES).box(0.4, 0, -0.4, 0.6, 0.09, 0.4, Kit.SIDES);
		k.mat(TechTiles.ENAMEL, enamel).bev(-0.6, 0.08, -0.4, 0.6, 0.62, 0.4, 0.03, Kit.ALL);
		k.mat(TechTiles.CARGO, enamel).onSouth(-0.56, 0.11, 0.3, 0.59, 0.403, 0.02, 0.02, 0.98, 0.98).onNorth(-0.56, 0.11, 0.56, 0.59, -0.403, 0.02, 0.02, 0.98, 0.98);
		k.mat(TechTiles.GRAPHITE).box(-0.58, 0.62, -0.38, 0.58, 0.65, 0.38, Kit.SIDES).box(0.33, 0.14, 0.4, 0.55, 0.56, 0.418);

		for (int i = 0; i < 3; i++) {
			Tech.dot(k, i == 0 ? Tech.AMBER : Tech.TEAL, i == 0 ? Tech.SLOW : i == 1 ? Tech.BURNS : Tech.FLICKERS, 0.44, 0.5 - i * 0.09, 0.42, 0.025);
		}

		k.mat(TechTiles.KEYS).onSouth(0.36, 0.17, 0.52, 0.27, 0.42, 0, 0, 0.75, 0.5);

		if (open) {
			// The lid stands at its back; cells glow inside.
			k.at(0, 0.65, -0.38, 0, -72, 0).mat(TechTiles.ENAMEL, enamel).bev(-0.6, 0, 0, 0.6, 0.18, 0.78, 0.03, Kit.ALL).end();
			k.mat(TechTiles.GRAPHITE).box(-0.55, 0.6, -0.35, 0.55, 0.66, 0.36, Kit.UP);

			for (int i = 0; i < 4; i++) {
				k.mat(TechTiles.PLASMA).bright().at(-0.4 + i * 0.265, 0.66, 0).lathe(8, 0.09, 0, 0.09, 0.05, 0, 0.055).lit().end();
			}
		} else {
			k.mat(TechTiles.ENAMEL, Kit.shade(enamel, 1.04)).bev(-0.62, 0.65, -0.42, 0.62, 0.86, 0.42, 0.045, Kit.ALL);
			k.mat(TechTiles.GRAPHITE).box(-0.42, 0.855, -0.05, 0.42, 0.872, 0.05);
		}
	}

	/** A mechanic's trolley: drawers, tools that lie on it, a cell, a lamp on a bent arm. */
	/** A board on six small wheels, padded, with a rest for the head: the feet lie to +z. */
	private static void creeperBoard(Kit k) {
		for (int i = 0; i < 6; i++) {
			double x = i % 2 == 0 ? -0.23 : 0.23;
			double z = -0.74 + i / 2 * 0.62;
			k.mat(CommonTiles.IRON).at(x, 0.035, z, 0, 0, 90).lathe(7, 0.0, -0.018, 0.035, -0.018, 0.035, 0.018, 0, 0.018).end();
			k.mat(CommonTiles.STEEL).box(x - 0.025, 0.05, z - 0.03, x + 0.025, 0.075, z + 0.03);
		}

		k.mat(CommonTiles.PAINT, 0xFFB4532C).bev(-0.29, 0.07, -0.86, 0.29, 0.095, 0.62, 0.012, Kit.ALL);
		k.mat(CommonTiles.PAINT, 0xFF2C3034).bev(-0.25, 0.095, -0.56, 0.25, 0.112, 0.58, 0.012, Kit.ALL).bev(-0.17, 0.095, -0.84, 0.17, 0.135, -0.62, 0.02, Kit.ALL);
	}

	/** A cloth with wrenches in a row, a tin of bolts, an oil can. */
	private static void floorTools(Kit k) {
		k.mat(CommonTiles.PAINT, 0xFF5A4636).box(-0.32, 0, -0.42, 0.24, 0.012, 0.42);
		k.mat(CommonTiles.STEEL);

		for (int i = 0; i < 5; i++) {
			double z = -0.32 + i * 0.13;
			double l = 0.13 + i * 0.022;
			k.box(-l, 0.012, z - 0.012, l, 0.03, z + 0.012).box(-l - 0.05, 0.012, z - 0.028, -l, 0.034, z + 0.028).box(l, 0.012, z - 0.024, l + 0.04, 0.034, z + 0.024);
		}

		k.mat(CommonTiles.PAINT, 0xFF8A2E22).box(-0.12, 0.012, 0.31, 0.04, 0.05, 0.36).mat(CommonTiles.STEEL).box(0.04, 0.02, 0.325, 0.2, 0.035, 0.345);
		k.mat(CommonTiles.IRON).latheAt(0.4, 0, -0.2, 9, 0.085, 0, 0.09, 0.09);
		k.mat(CommonTiles.STEEL, 0xFFE0B060);

		for (int i = 0; i < 5; i++) {
			double a = i * 1.26;
			k.box(0.4 + Math.cos(a) * 0.045 - 0.016, 0.085, -0.2 + Math.sin(a) * 0.045 - 0.016, 0.4 + Math.cos(a) * 0.045 + 0.016, 0.105, -0.2 + Math.sin(a) * 0.045 + 0.016);
		}

		k.mat(CommonTiles.PAINT, 0xFF3E6A5C).latheAt(0.42, 0, 0.16, 9, 0.075, 0, 0.075, 0.13, 0.02, 0.19).mat(CommonTiles.STEEL).bar(0.42, 0.18, 0.16, 0.55, 0.27, 0.2, 0.01, 0.006, 5);
	}

	private static void toolTrolley(Kit k) {
		int enamel = enamel(k.v + 2);

		for (int i = 0; i < 4; i++) {
			k.mat(CommonTiles.IRON).at(i % 2 == 0 ? -0.4 : 0.4, 0.07, i < 2 ? -0.2 : 0.2, 0, 0, 90).lathe(8, 0.0, -0.025, 0.07, -0.025, 0.07, 0.025, 0, 0.025).end();
		}

		k.mat(TechTiles.ENAMEL, enamel).bev(-0.48, 0.13, -0.26, 0.48, 0.8, 0.26, 0.025, Kit.ALL);
		k.mat(TechTiles.GRAPHITE);

		for (int i = 0; i < 3; i++) {
			k.box(-0.42, 0.19 + i * 0.2, 0.26, 0.42, 0.205 + i * 0.2, 0.272).box(-0.12, 0.3 + i * 0.2, 0.26, 0.12, 0.33 + i * 0.2, 0.285);
		}

		k.box(-0.5, 0.8, -0.28, 0.5, 0.84, 0.28);
		k.box(-0.5, 0.84, -0.28, 0.5, 0.88, -0.25).box(-0.5, 0.84, 0.25, 0.5, 0.88, 0.28);
		CommonModels.wrench(k.at(-0.25, 0.86, 0.05, 60, -88, 0), 0.4);
		k.end();
		CommonModels.hammer(k.at(0.05, 0.87, -0.08, -50, 88, 0), 0.36);
		k.end();
		k.mat(TechTiles.GRAPHITE).latheAt(0.34, 0.84, 0.08, 8, 0.07, 0, 0.07, 0.05).mat(TechTiles.PLASMA).bright().latheAt(0.34, 0.89, 0.08, 8, 0.055, 0, 0.055, 0.14).lit().mat(TechTiles.GRAPHITE).latheAt(0.34, 1.03, 0.08, 8, 0.07, 0, 0.07, 0.04, 0, 0.05);
		k.tube(0.012, 4, false, -0.42, 0.84, -0.2, -0.46, 1.15, -0.22, -0.3, 1.36, -0.1, -0.2, 1.34, 0.0);
		k.box(-0.24, 1.28, -0.05, -0.14, 1.34, 0.06);
		Tech.lamp(k, Tech.WHITE, Tech.BURNS, -0.225, 1.27, -0.035, -0.155, 1.28, 0.045, Kit.DOWN);
	}

	/** An arm that loads ships, 1 across at its foot, 3.3 high, reaching 2.6 to the front; number: how it is bent and turned. */
	private static void loadingArm(Kit k) {
		int enamel = enamel(k.v / 4 + 3);
		double turn = k.v % 4 * 35 - 50;
		k.mat(TechTiles.GRAPHITE).lathe(12, 0.52, 0, 0.52, 0.1, 0.46, 0.14);
		k.mat(TechTiles.CASING, enamel).lathe(12, 0.44, 0.12, 0.42, 0.7, 0.36, 0.84);
		k.mat(TechTiles.STRIPES).lathe(12, 0.445, 0.5, 0.435, 0.66);
		k.mat(TechTiles.GRAPHITE).lathe(12, 0.38, 0.82, 0.38, 0.96, 0.2, 1.0);
		k.at(0, 1.0, 0, turn);
		k.mat(TechTiles.ENAMEL, enamel).bev(-0.2, 0, -0.2, 0.2, 0.42, 0.2, 0.04, Kit.ALL);
		k.mat(TechTiles.GRAPHITE).bar(-0.26, 0.24, 0, 0.26, 0.24, 0, 0.15, 0.15, 10);
		// The upper arm, its piston, the elbow.
		k.mat(TechTiles.ENAMEL, enamel).beam(0, 0.24, 0, 0, 1.75, 0.5, 0.2, 0.16);
		k.mat(CommonTiles.STEEL).bar(-0.14, 0.4, 0.16, -0.14, 1.3, 0.48, 0.035, 0.035, 6).mat(TechTiles.GRAPHITE).bar(-0.14, 0.4, 0.16, -0.14, 0.85, 0.32, 0.055, 0.055, 6).bar(-0.17, 1.75, 0.5, 0.17, 1.75, 0.5, 0.13, 0.13, 10);
		k.mat(TechTiles.ENAMEL, enamel).beam(0, 1.75, 0.5, 0, 1.6, 1.9, 0.15, 0.13);
		k.mat(CommonTiles.CABLES).soft(0.03, 5, 0.12, 0.3, 0.1, 0.18, 1.1, 0.1, 0.17, 1.85, 0.4, 0.12, 1.9, 0.9, 0.1, 1.72, 1.5);
		// The wrist and three fingers.
		k.mat(TechTiles.GRAPHITE).bar(-0.12, 1.6, 1.9, 0.12, 1.6, 1.9, 0.1, 0.1, 8).latheAt(0, 1.28, 1.9, 8, 0.07, 0.2, 0.1, 0.1, 0.13, 0.0).post(0, 1.9, 1.4, 1.58, 0.05, 0.05, 6);

		for (int i = 0; i < 3; i++) {
			k.at(0, 1.28, 1.9, i * 120).mat(CommonTiles.STEEL).beam(0, 0, 0.1, 0, -0.2, 0.2, 0.05, 0.03).beam(0, -0.2, 0.2, 0, -0.36, 0.1, 0.045, 0.025).end();
		}

		Tech.beacon(k, Tech.AMBER, Tech.TWICE, 0, 1.88, 0.5, 0.035);
		k.end();
	}

	/** A cargo sled on its stand with the hood off: 3 long (along x), its engine open, a part of it on a cloth, a cable to the tester. */
	private static void sledOpen(Kit k) {
		int enamel = new int[] {0xFFB86A4C, 0xFF7FA89E, 0xFFD0B070}[Math.floorMod(k.v, 3)];

		for (int s = -1; s <= 1; s += 2) {
			k.mat(TechTiles.GRAPHITE).box(s * 0.9 - 0.06, 0, -0.45, s * 0.9 + 0.06, 0.05, 0.45, Kit.STAND).beam(s * 0.9, 0.05, -0.38, s * 0.9, 0.42, -0.1, 0.06, 0.06).beam(s * 0.9, 0.05, 0.38, s * 0.9, 0.42, 0.1, 0.06, 0.06);
		}

		// The hull: a flat body with a blunt nose, two outriggers.
		k.mat(TechTiles.ENAMEL, enamel).bev(-1.3, 0.42, -0.42, 0.9, 0.62, 0.42, 0.05, Kit.ALL);
		k.quad(Kit.p(0.9, 0.57, 0.37), Kit.p(0.9, 0.47, 0.37), Kit.p(1.5, 0.5, 0.12), Kit.p(1.5, 0.54, 0.12), 0, 0, 0.6, 0.1).quad(Kit.p(1.5, 0.54, -0.12), Kit.p(1.5, 0.5, -0.12), Kit.p(0.9, 0.47, -0.37), Kit.p(0.9, 0.57, -0.37), 0, 0, 0.6, 0.1);
		k.quad(Kit.p(0.9, 0.57, -0.37), Kit.p(0.9, 0.57, 0.37), Kit.p(1.5, 0.54, 0.12), Kit.p(1.5, 0.54, -0.12), 0, 0, 0.7, 0.6).quad(Kit.p(0.9, 0.47, 0.37), Kit.p(0.9, 0.47, -0.37), Kit.p(1.5, 0.5, -0.12), Kit.p(1.5, 0.5, 0.12), 0, 0, 0.7, 0.6);
		k.quad(Kit.p(1.5, 0.54, 0.12), Kit.p(1.5, 0.5, 0.12), Kit.p(1.5, 0.5, -0.12), Kit.p(1.5, 0.54, -0.12), 0, 0, 0.3, 0.05);
		k.mat(TechTiles.PLATE_DARK, 0xFFE8E0D0).onTop(-0.2, -0.2, 0.8, 0.2, 0.624, 0, 0, 1, 1);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(TechTiles.GRAPHITE).beam(-0.7, 0.5, s * 0.42, -0.7, 0.46, s * 0.52, 0.12, 0.08);
			k.mat(TechTiles.ENAMEL, Tech.SAND).at(-1.25, 0.47, s * 0.5, 0, 0, -90).lathe(8, 0.04, 0, 0.085, 0.06, 0.085, 1.0, 0.03, 1.2).end();
			Tech.lamp(k, Tech.AMBER, Tech.BURNS, -1.275, 0.445, s * 0.5 - 0.03, -1.255, 0.495, s * 0.5 + 0.03, Kit.WEST);
		}

		// The seat, the handle; behind it the engine lies open.
		k.mat(CommonTiles.LEATHER, 0xFF8A6A50).bev(-0.3, 0.62, -0.17, 0.25, 0.74, 0.17, 0.03).mat(TechTiles.GRAPHITE).beam(0.55, 0.6, 0, 0.42, 0.88, 0, 0.05, 0.05).bar(0.42, 0.88, -0.2, 0.42, 0.88, 0.2, 0.018, 0.018, 5);
		k.mat(TechTiles.GRAPHITE).box(-1.22, 0.56, -0.34, -0.42, 0.626, 0.34, Kit.UP);
		k.mat(HarbourTiles.ENGINE_FAN).at(-1.05, 0.72, 0, 0, 0, -90).lathe(10, 0.05, 0, 0.13, 0.02, 0.13, 0.34, 0.07, 0.42).end();
		k.mat(TechTiles.COIL).scale(0.35).at(-0.62, 0.7, -0.16, 0, 90, 0).lathe(8, 0.0, 0, 0.09, 0, 0.09, 0.3, 0, 0.3).end();
		k.mat(CommonTiles.CABLES).soft(0.018, 4, -0.6, 0.72, 0.1, -0.75, 0.88, 0.2, -0.95, 0.8, 0.18).soft(0.014, 4, -0.55, 0.7, 0.1, -0.5, 0.8, 0.3, -0.4, 0.5, 0.58, -0.3, 0.02, 0.8, 0.1, 0.02, 0.95);
		// The hood leans against it; what came out lies on a cloth.
		k.at(0.72, 0.0, 0.62, 0, -24, 0).mat(TechTiles.ENAMEL, enamel).box(-0.36, 0.02, -0.02, 0.36, 0.72, 0.02).mat(TechTiles.STICKERS).onSouth(0.05, 0.4, 0.3, 0.62, 0.023, 0.02, 0.52, 0.48, 0.96).end();
		k.mat(CommonTiles.CANVAS, 0xFFB8A888).onTop(-0.95, 0.62, -0.25, 1.1, 0.012, 0, 0, 0.8, 0.6);
		CommonModels.gear(k.at(-0.78, 0.04, 0.85, 20, 0, 0), 0.1, 0.04, CommonTiles.STEEL);
		k.end();
		k.mat(CommonTiles.STEEL).bar(-0.6, 0.045, 0.75, -0.4, 0.045, 0.98, 0.03, 0.03, 6);
		k.mat(TechTiles.ENAMEL, 0xFF8FB8AE).bev(0.0, 0.0, 0.88, 0.3, 0.2, 1.06, 0.02).mat(TechTiles.WAVE).bright().onSouth(0.03, 0.04, 0.2, 0.17, 1.063, 0, 0, 1, 0.6).lit();
	}

	/** Two pillars that look at who walks between them, 2.6 apart, a beam over them with a line of light. Number: 0 teal (go), 1 amber, 2 red. */
	private static void scanGate(Kit k) {
		int colour = new int[] {Tech.TEAL, Tech.AMBER, Tech.RED}[Math.floorMod(k.v, 3)];

		for (int s = -1; s <= 1; s += 2) {
			double x = s * 1.475;
			k.mat(TechTiles.GRAPHITE).box(x - 0.2, 0, -0.22, x + 0.2, 0.06, 0.22, Kit.STAND);
			k.mat(TechTiles.ENAMEL, 0xFFC4C6BC).bev(x - 0.17, 0.06, -0.18, x + 0.17, 2.5, 0.18, 0.04);
			k.mat(TechTiles.GRAPHITE).box(s * 1.3 - 0.012, 0.3, -0.09, s * 1.3 + 0.012, 2.3, 0.09, s < 0 ? Kit.EAST | Kit.SOUTH | Kit.NORTH : Kit.WEST | Kit.SOUTH | Kit.NORTH);

			for (int i = 0; i < 6; i++) {
				Tech.lamp(k, colour, Tech.FIRST + i % 3, s * 1.29 - 0.008, 0.42 + i * 0.32, -0.03, s * 1.29 + 0.008, 0.6 + i * 0.32, 0.03, s < 0 ? Kit.EAST : Kit.WEST);
			}

			k.mat(TechTiles.HATCH, 0xFFC4C6BC).onSouth(x - 0.13, 0.25, x + 0.13, 0.75, 0.184, 0.08, 0.05, 0.92, 0.95);
			Tech.dot(k, colour, Tech.SWELLS, x, 1.6, 0.185, 0.04);
		}

		k.mat(TechTiles.ENAMEL, 0xFFC4C6BC).bev(-1.7, 2.5, -0.16, 1.7, 2.72, 0.16, 0.04, Kit.ALL);
		Tech.lamp(k, colour, Tech.BURNS, -1.1, 2.585, 0.155, 1.1, 2.635, 0.172, Kit.SOUTH | Kit.UP | Kit.DOWN);
		k.at(0, 0, 0, 180);
		Tech.lamp(k, colour, Tech.BURNS, -1.1, 2.585, 0.155, 1.1, 2.635, 0.172, Kit.SOUTH | Kit.UP | Kit.DOWN);
		k.end();
	}

	/** A low post with a ring of light along ways and quays, 0.9 high. */
	private static void postLight(Kit k) {
		int colour = k.v & 3;
		k.mat(TechTiles.GRAPHITE).lathe(8, 0.13, 0, 0.13, 0.04, 0.085, 0.07);
		k.mat(TechTiles.ENAMEL, enamel(k.v >> 2)).lathe(8, 0.08, 0.05, 0.08, 0.7);
		k.mat(TechTiles.GRAPHITE).lathe(8, 0.095, 0.78, 0.095, 0.84, 0.05, 0.9, 0, 0.9);
		Tech.lamp(k, colour, Tech.BURNS, -0.06, 0.7, -0.06, 0.06, 0.78, 0.06, Kit.SIDES);
	}

	/** A post that says where things are; its number is the place in {@link TechProps#GUIDES}. */
	private static void guidePost(Kit k) {
		int[][] plates = TechProps.GUIDES.get(Math.floorMod(k.v, TechProps.GUIDES.size()));
		k.mat(TechTiles.GRAPHITE).box(-0.18, 0, -0.18, 0.18, 0.05, 0.18, Kit.STAND);
		k.mat(TechTiles.ENAMEL, 0xFFC9CCC2).staves(8, 0.075, 0.05, 0.06, 2.6);
		k.mat(TechTiles.GRAPHITE).lathe(8, 0.08, 0.9, 0.09, 0.93, 0.09, 1.0, 0.08, 1.03);

		for (int i = 0; i < plates.length; i++) {
			k.at(0, 2.42 - i * 0.27, 0, plates[i][1]);
			CommonLamps.plate(k, TechProps.WORDS.get(plates[i][0]), i);
			k.end();
		}

		Tech.beacon(k, Tech.WHITE, Tech.BURNS, 0, 2.6, 0, 0.035);
	}

	// --- Pictures of light --------------------------------------------------------------------------------------------

	/** A projector on the ground, 1 across; without its picture (that is {@code holo_picture}, so that it can be called up). */
	private static void holoPad(Kit k) {
		int enamel = enamel(k.v);
		k.mat(TechTiles.GRAPHITE).lathe(14, 0.52, 0, 0.52, 0.06, 0.48, 0.09);
		k.mat(TechTiles.CASING, enamel).lathe(14, 0.48, 0.07, 0.48, 0.22, 0.42, 0.3, 0.3, 0.31);
		Tech.eye(k, 0, 0.3, 0, 0.24);

		for (int i = 0; i < 4; i++) {
			k.at(0, 0, 0, i * 90 + 45);
			Tech.lamp(k, Tech.WHITE, Tech.SWELLS, -0.06, 0.13, 0.46, 0.06, 0.16, 0.485, Kit.SOUTH | Kit.UP | Kit.DOWN | Kit.EAST | Kit.WEST);
			k.end();
		}

		k.mat(CommonTiles.CABLES).soft(0.03, 5, -0.45, 0.1, -0.1, -0.65, 0.035, -0.2, -0.85, 0.03, -0.05);
	}

	/** A projector on a foot, 0.95 high, with a small picture that always burns: number % 8. */
	private static void holoStand(Kit k) {
		int enamel = enamel(k.v / 8);
		k.mat(TechTiles.GRAPHITE).box(-0.24, 0, -0.24, 0.24, 0.05, 0.24, Kit.STAND);
		k.mat(TechTiles.ENAMEL, enamel).bev(-0.13, 0.05, -0.13, 0.13, 0.8, 0.13, 0.03);
		k.bev(-0.24, 0.78, -0.24, 0.24, 0.92, 0.24, 0.03, Kit.ALL);
		k.mat(TechTiles.KEYS).onSouth(-0.12, 0.8, 0.12, 0.9, 0.244, 0, 0, 1, 0.45);
		Tech.eye(k, 0, 0.92, 0, 0.15);
		Tech.cone(k, 0, 0.97, 1.14, 0, 0.13, 0.3);
		picture(k, k.v & 7, 1.12, 0.84, 0.42, 0.91, 0.215);
	}

	/** A picture over a {@code holo_pad}: number % 8, 1.9 wide, from 0.55 to 2.4 over the ground, a ring of light on the pad. */
	private static void holoPicture(Kit k) {
		int which = k.v & 7;
		Tech.cone(k, 0, 0.36, 0.62, 0, 0.22, 0.6);
		k.holo(TechTiles.SWEEP, 0xFFFFFF, 220).both(true).onTop(-0.75, -0.75, 0.75, 0.75, 0.5, 0, 0, 1, 1).both(false).lit();

		if (which == TechProps.GLOBE || which == TechProps.SHIP) {
			Tech.crossed(k, new int[] {TechTiles.GLOBE, TechTiles.SHIP}[which], 0xFFFFFF, 215, 0, 0.6, 2.4, 0, 1.8);
		} else {
			picture(k, which, 0.62, 1.8, 0.9, 0.3, 0.35);
		}
	}

	// --- On the ground ---------------------------------------------------------------------------------------------------

	/** A number sprayed on the ground: % 100 the number, /100 % 4 the paint, /400 % 4 the size (1, 1.6, 2.4, 3.2), over /1600 three signs more: an arrow. */
	private static void groundNumber(Kit k) {
		int[] paints = {0xFFF0E8D4, 0xFFE0B058, 0xFFD88C58, 0xFF7FB8AE};
		double size = new double[] {1.0, 1.6, 2.4, 3.2}[k.v / 400 % 4];
		Tech.spray(k, k.v / 1600 % 2 == 1 ? "^" : Integer.toString(k.v % 100), paints[k.v / 100 % 4], 0, 0.014, 0, size);
	}

	/** Warning stripes on the ground along x: number % 8 + 1 blocks long, 0.5 wide. */
	private static void groundStripes(Kit k) {
		int n = k.v % 8 + 1;

		for (int i = 0; i < n; i++) {
			k.mat(TechTiles.STRIPES).onTop(-n / 2.0 + i, -0.25, -n / 2.0 + i + 1, 0.25, 0.013, 0, 0.25, 1, 0.75);
		}
	}

	/** A line of paint on the ground along x: number % 8 + 1 blocks long, /8 the paint. */
	private static void groundLine(Kit k) {
		int n = k.v % 8 + 1;
		int[] paints = {0xFFF0E8D4, 0xFFE0B058, 0xFFD88C58, 0xFF7FB8AE};

		for (int i = 0; i < n; i++) {
			k.mat(TechTiles.STROKE, paints[k.v / 8 % 4]).onTop(-n / 2.0 + i, -0.5, -n / 2.0 + i + 1, 0.5, 0.012, i % 2 == 0 ? 0 : 1, 0, i % 2 == 0 ? 1 : 0, 1);
		}
	}

	/** A covered cable duct let into the ground along x, number % 8 + 1 blocks long, 0.6 wide. */
	private static void groundDuct(Kit k) {
		int n = k.v % 8 + 1;

		for (int i = 0; i < n; i++) {
			k.mat(TechTiles.FLOOR_DUCT).onTop(-n / 2.0 + i, -0.3, -n / 2.0 + i + 1, 0.3, 0.022, 0, 0, 1, 1);
		}

		k.mat(TechTiles.GRAPHITE).box(-n / 2.0, 0, -0.31, n / 2.0, 0.022, -0.3, Kit.NORTH, 0).box(-n / 2.0, 0, 0.3, n / 2.0, 0.022, 0.31, Kit.SOUTH, 0);
	}
}
