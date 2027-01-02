package com.phiro.sabercraft.planet.area.wilds;

/** Phase 34: the seven old lamps of the coast, each on its cairn in a lonely place, dark until somebody lights it again. */
final class Lamps {
	/** Where: x, z, where one stands before it looks to (degrees). On the shelf, over the summit's stairs, in the orchard, at the arch, in the whale, at the end of the jetty, among the boats. */
	static final double[][] AT = {{86.5, 286.5, 120}, {27.5, 250.5, 90}, {206.5, 528.5, 0}, {520.5, 141.5, -40}, {535.5, 317.5, 100}, {560.5, 757.5, 0}, {716.5, 689.5, 30}};

	private Lamps() {
	}

	static void build(Ground g) {
		for (int i = 0; i < AT.length; i++) {
			double a = Math.toRadians(AT[i][2]);
			double x = AT[i][0] + Math.sin(a) * 1.7;
			double z = AT[i][1] - Math.cos(a) * 1.7;
			g.put("cairn_lamp_off", AT[i][0], AT[i][1], AT[i][2] + 180.0, 31 + i * 7);
			g.take(AT[i][0], AT[i][1], 2.6, 1);
			Spots.mark(g, "lamp." + (i + 1), x, z, AT[i][2]);
		}
	}
}
