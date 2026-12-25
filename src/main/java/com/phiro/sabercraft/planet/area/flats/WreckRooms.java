package com.phiro.sabercraft.planet.area.flats;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.flats.Ship.Part;

import static com.phiro.sabercraft.planet.area.flats.Ship.BOW;
import static com.phiro.sabercraft.planet.area.flats.Ship.MAIN;
import static com.phiro.sabercraft.planet.area.flats.Ship.NAVE;
import static com.phiro.sabercraft.planet.area.flats.Ship.STERN;
import static com.phiro.sabercraft.planet.area.flats.Ship.UPPER;

/** Phase 34: what stands and lies in the great wreck, and the places in it. */
final class WreckRooms {
	private WreckRooms() {
	}

	static void build(Canvas c) {
		marks(c);
	}

	/**
	 * A place aboard: along, to the side, on a floor; {@code look}: 0 to the nose, 180 to the stern, 90 to starboard (south), -90 to port.
	 */
	static void mark(Canvas c, String name, Part p, double u, double s, double floor, double look) {
		Vec3 at = p.at(u, s, floor);
		double x = Math.floor(at.x) + 0.5;
		double z = Math.floor(at.z) + 0.5;
		double y = c.ground(x, z, (int) Math.floor(at.y + 1.2));
		c.mark(name, x, y, z, net.minecraft.util.Mth.wrapDegrees((float) (p.yaw(true) - look)));
	}

	private static void marks(Canvas c) {
		mark(c, "wreck.ramp", BOW, 10.4, -14.2, 0.0, 90);
		mark(c, "wreck.door", BOW, 10.4, -4.6, MAIN, 90);
		mark(c, "wreck.cockpit", BOW, 5.6, 0.0, MAIN, 0);
		mark(c, "wreck.cabin", BOW, 9.9, 3.4, MAIN, 90);
		mark(c, "wreck.seats", BOW, 13.6, -0.2, MAIN, 180);
		mark(c, "wreck.boat", BOW, 22.6, 4.6, MAIN, 90);
		mark(c, "wreck.belt", BOW, 21.6, -0.2, MAIN, -90);
		mark(c, "wreck.torn", BOW, 25.3, 0.4, MAIN, 180);
		mark(c, "wreck.upper", BOW, 20.6, 0.8, UPPER, 0);
		mark(c, "wreck.luggage", BOW, 11.6, 2.4, UPPER, 0);
		mark(c, "wreck.nave", NAVE, 42.0, 0.0, -4.0, 180);
		mark(c, "wreck.hold", STERN, 66.4, 0.0, -4.0, 180);
		mark(c, "wreck.walk", STERN, 66.4, -4.8, MAIN, 90);
		mark(c, "wreck.galley", STERN, 61.0, -4.0, MAIN, 60);
		mark(c, "wreck.cups", STERN, 59.6, 1.6, MAIN, 180);
		mark(c, "wreck.core", STERN, 72.0, -1.0, MAIN, 90);
		mark(c, "wreck.engine", STERN, 74.4, -4.4, MAIN, 180);
		mark(c, "wreck.scorch", STERN, 74.6, 11.4, -4.0, -90);
		c.mark("wreck.ridge", 344.5, c.ground(344.5, 601.5, 68), 601.5, -118);
		c.mark("wreck.ridge.back", 332.5, c.ground(332.5, 594.5, 68), 594.5, 30);
		c.mark("travel.wreck", 384.5, c.ground(384.5, 541.5), 541.5, -20);
		c.zone("area.wreck", 352, 48, 544, 458, 74, 594, false);
		c.zone("in.wreck", 363, 53, 560, 386, 66, 575, true);
		c.zone("in.wreck", 425, 53, 565, 448, 66, 582, true);
	}
}
