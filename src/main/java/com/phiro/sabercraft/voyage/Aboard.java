package com.phiro.sabercraft.voyage;

import com.phiro.sabercraft.interior.FalconInterior;

/**
 * Phase 34: the spots aboard the Falcon the second chapter speaks of ({@code falcon:hold}), in the
 * space of the ship's plot (see {@link com.phiro.sabercraft.interior.FalconInterior}).
 */
final class Aboard {
	private static final double FLOOR = 7.0;

	private Aboard() {
	}

	static void init() {
		// The quarters: beside one's bunk (the door to the ring corridor is to the east).
		spot("bunk", 7.3, 25.4, -90.0F);
		spot("quarters", 7.5, 24.0, -90.0F);
		// On the mattress of the lower bunks beside one's own (lying: Actor.Pose.LIE, the head to the wall).
		Where.aboard("bunk.north", 5.35, 7.62, 22.5, -90.0F);
		Where.aboard("bunk.south", 5.35, 7.62, 28.5, -90.0F);
		spot("quarters.table", 7.4, 26.7, -60.0F);
		// The main hold: before the couch, at the game table, at the engineering station.
		spot("hold", 21.5, 28.5, 150.0F);
		spot("hold.table", 19.2, 24.8, -35.0F);
		spot("hold.station", 22.8, 32.7, -47.0F);
		spot("hold.ladder", 20.5, 33.2, 180.0F);
		spot("hold.north", 21.0, 25.2, 0.0F);
		spot("hold.east", 24.6, 28.0, 90.0F);
		spot("hold.south", 21.5, 34.6, 180.0F);
		spot("hold.west", 15.4, 33.4, -120.0F);
		// The seats (their occupants sit, see Actor.Pose.SIT): so far forward on the couch that their legs come down before it.
		spot("couch.0", 16.93, 29.93, 170.0F);
		spot("couch.1", 15.86, 29.89, -165.0F);
		spot("couch.2", 14.91, 29.39, -140.0F);
		spot("station.seat", FalconInterior.STATION_X, FalconInterior.STATION_Z, FalconInterior.STATION_YAW);
		spot("pilot", 42.5, 21.7, 180.0F);
		spot("copilot", 45.5, 21.7, 180.0F);
		spot("cockpit.left", 42.5, 24.5, 180.0F);
		spot("cockpit.right", 45.5, 24.5, 180.0F);
		spot("cockpit", 44.0, 24.6, 180.0F);
		spot("cockpit.door", 44.0, 27.2, 180.0F);
		spot("tube", 34.5, 24.0, -90.0F);
		// The galley, the sick bay, the engine room, the holds, the ramp.
		spot("galley", 7.2, 35.2, 90.0F);
		spot("medbay", 7.4, 37.2, 0.0F);
		spot("engine", 20.5, 43.76, 0.0F);
		spot("engine.drive", 17.53, 46.0, -90.0F);
		spot("cargo", 12.5, 9.0, 180.0F);
		spot("cargo.south", 12.5, 15.0, 180.0F);
		spot("storage", 29.5, 9.0, 180.0F);
		spot("storage.south", 29.5, 15.0, 180.0F);
		spot("ramp", 35.0, 32.0, 0.0F);
		Where.aboard("ramp.foot", 35.5, 3.0, 39.5, 180.0F);
		// The gun well: before the rungs (they are on the north side of the post), the upper dome beside its seat.
		spot("ladder.foot", 20.5, 28.7, 0.0F);
		Where.aboard("gunner.top", 21.6, 13.0, 28.6, 150.0F);
		Where.aboard("gunner.seat", 20.5, 13.0, 28.5, 180.0F);
	}

	private static void spot(String name, double x, double z, float yaw) {
		Where.aboard(name, x, FLOOR, z, yaw);
	}
}
