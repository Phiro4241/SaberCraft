package com.phiro.sabercraft.client.interior.tiles;

/**
 * Phase 34: the tiles of {@code tools/gen_osmara_tech.py}, written by it: do not edit by hand. Those from {@link #TECH} on lie in
 * {@code interior/tech.png}, those from {@link #LIVE} on in {@code interior/live.png}, whose pictures the game changes by itself. Only for
 * what is baked into the planet's land (props).
 */
public final class TechTiles {
	/** The first tile that stands still, and how many are in a row. */
	public static final int TECH = 4096;
	public static final int TECH_ROW = 8;
	/** The first tile that moves, how many are in a row, how many rows. */
	public static final int LIVE = 8192;
	public static final int LIVE_ROW = 5;
	public static final int LIVE_ROWS = 4;
	/** The signs of the script in the order of their tiles (letters, numbers), and the names of the marks after them. */
	public static final String SIGNS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
	public static final java.util.List<String> MARKS = java.util.List.of("left", "up", "right", "down", "drop", "bolt", "lamp", "boat", "fish", "warn", "wave", "dot");

	/** the script (alpha, tint), 4 x 4 signs of 16 pixels: A to P */
	public static final int SIGNS_A = 4096;
	/** Q to Z, 0 to 5 */
	public static final int SIGNS_B = 4097;
	/** 6 to 9; left, up, right, down; drop, bolt, lamp, boat; fish, warning, wave, dot */
	public static final int SIGNS_C = 4098;
	/** numbers sprayed on ground and walls (alpha, tint), 2 x 2: 0 1 2 3 */
	public static final int SPRAY_A = 4099;
	/** 4 5 6 7 */
	public static final int SPRAY_B = 4100;
	/** 8, 9, an arrow up, a warning */
	public static final int SPRAY_C = 4101;
	/** enamelled sheet, nearly white (tint it): even, chipped */
	public static final int ENAMEL = 4102;
	/** the same as a machine's side: fields with grooves, a lid, screws (tint it) */
	public static final int CASING = 4103;
	/** ribbed cladding, the ribs running along u (tint it) */
	public static final int RIBBED = 4104;
	/** satin dark metal of frames and feet */
	public static final int GRAPHITE = 4105;
	/** cooling fins: deep dark gaps between thin bright edges, running along u (tint it) */
	public static final int FINS = 4106;
	/** a round fan behind bars in a square frame (tint it) */
	public static final int GRILLE = 4107;
	/** a lid to open for repairs: rounded, two locks, a line of script (tint it) */
	public static final int HATCH = 4108;
	/** a control panel's keys: numbers, a slot for cards, a red key */
	public static final int KEYS = 4109;
	/** a box of switches behind glass: three rows, two lie the other way, labels */
	public static final int BREAKERS = 4110;
	/** copper wound round a core, running along u */
	public static final int COIL = 4111;
	/** glazed insulators: rings, white with brown edges, running along u */
	public static final int CERAMIC = 4112;
	/** the fine cloth that combs water out of the fog (alpha, tint): threads with drops */
	public static final int MESH = 4113;
	/** a projector's eye from above: rings of glass round a bright middle (unlit) */
	public static final int LENS = 4114;
	/** dark glass with a breath of light across it */
	public static final int GLASSY = 4115;
	/** a sign's dark enamel (tint it), a light rim */
	public static final int PLATE_DARK = 4116;
	/** a sign's milk glass, lit from behind (draw it full bright, tint it) */
	public static final int PLATE_LIT = 4117;
	/** a plate screwed over a hole (alpha), a run of rust under it */
	public static final int PATCH = 4118;
	/** warning stripes sprayed on the ground (alpha), trodden off */
	public static final int STRIPES = 4119;
	/** a line of paint (alpha, tint), trodden off, running along u */
	public static final int STROKE = 4120;
	/** small labels on machines (alpha), 2 x 2: danger, a list, water, an arrow */
	public static final int STICKERS = 4121;
	/** the face of a tide clock: dark enamel, twelve signs, the band of the tide */
	public static final int DIAL = 4122;
	/** a hard moulded seat: small holes in rows (tint it) */
	public static final int WEAVE = 4123;
	/** the side of a cargo box: pressed fields, a stripe, its number, a mark (tint it) */
	public static final int CARGO = 4124;
	/** a covered cable duct in the ground, running along u */
	public static final int FLOOR_DUCT = 4125;

	/** a screen: lines of a harbour's log going up */
	public static final int TEXT = 8192;
	/** a screen: the beam goes round, three echoes */
	public static final int RADAR = 8193;
	/** a screen: two curves, bars that rise and fall */
	public static final int WAVE = 8194;
	/** a screen: the fog's height over the day, a line that marks now, numbers */
	public static final int TIDE = 8195;
	/** departures (alpha, unlit), the left half: bay, where to */
	public static final int BOARD_LEFT = 8196;
	/** the right half: when, a lamp */
	public static final int BOARD_RIGHT = 8197;
	/** the planet as a picture of light (alpha): it turns, a ring round it */
	public static final int GLOBE = 8198;
	/** a speaker's head and shoulders as a picture of light (alpha), it nods, words run under it */
	public static final int NEWS = 8199;
	/** an advertisement of light (alpha): a fish jumps over a bowl that steams */
	public static final int FISH = 8200;
	/** the coast as a picture of light (alpha): lines of depth, seven lamps, the beam of one goes round */
	public static final int CHART = 8201;
	/** a warning of light (alpha): a triangle that comes and goes, words: stop, papers */
	public static final int WARNING = 8202;
	/** a list of prices of light (alpha): pictures, numbers, some change */
	public static final int PRICES = 8203;
	/** small lamps of 8 pixels, 8 x 8: rows amber, red, teal, white (twice), columns burns, blinks slowly, twice and rests, swells, runs 1 to 3, flickers */
	public static final int LAMPS = 8204;
	/** what flows in a power cell (unlit): blue-green, upwards */
	public static final int PLASMA = 8205;
	/** words of light that run by (unlit), four bands: market, dock, tide, warning; each goes on where it began */
	public static final int TICKER = 8206;
	/** a door panel's little screen: a ring that fills, a bar, then a sign that it is ready */
	public static final int DOOR = 8207;
	/** a freighter as a drawing of light (alpha) that turns */
	public static final int SHIP = 8208;
	/** a ring on the ground before a projector (alpha): light that goes round */
	public static final int SWEEP = 8209;

	private TechTiles() {
	}
}
