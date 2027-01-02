package com.phiro.sabercraft.voyage;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.interior.FalconInterior;
import com.phiro.sabercraft.voyage.vehicle.Craft;

/**
 * Phase 34: the ramp of the ship that stands in the dock, from both sides: something to use at the open hatch and at the
 * ramp outside, going up it means being aboard, and the marker of what is to be done elsewhere stands there.
 */
public final class Gangway implements Feature {
	private static final String OUT = "ramp.leave";
	private static final String IN = "ramp.board";
	private static final String SHIP = "falcon";
	/** In the open hatch at the foot of the ramp (the ship's rooms). */
	private static final Vec3 HATCH = new Vec3(35.5, 4.7, 41.4);
	/** On the ramp as it stands outside (the ship's own space, nose to +z): halfway up, and where one is as good as inside. */
	private static final double HALF = Craft.RAMP[2] - 2.6;
	private static final double INSIDE = Craft.RAMP[2] - 1.95;

	private static boolean docked(VoyageSession s) {
		return s.has("falcon.landed") && Where.known("town.dock.pad") && Where.known("falcon.outside") && Where.known("falcon:ramp");
	}

	/** From the ship as it stands on its pad to the planet's map. */
	private static Vec3 outside(double x, double y, double z) {
		Where pad = Where.of("town.dock.pad");
		double a = Math.toRadians(pad.yaw());
		return pad.at().add(x * Math.cos(a) - z * Math.sin(a), y, x * Math.sin(a) + z * Math.cos(a));
	}

	private static Vec3 inside(Vec3 at) {
		Where pad = Where.of("town.dock.pad");
		double a = Math.toRadians(pad.yaw());
		Vec3 d = at.subtract(pad.at());
		return new Vec3(d.x * Math.cos(a) + d.z * Math.sin(a), d.y, -d.x * Math.sin(a) + d.z * Math.cos(a));
	}

	/** The way to another place, if it leads over the ramp: where the marker stands meanwhile. */
	static @Nullable Vec3 door(VoyageSession s, String to) {
		if (!docked(s)) {
			return null;
		}

		if (s.on(Where.FALCON) && Where.PLANET.equals(to)) {
			return towards(s, HATCH);
		}

		return s.on(Where.PLANET) && Where.FALCON.equals(to) ? outside(Craft.RAMP[0], 2.6, HALF) : null;
	}

	/** Aboard, a marker does not hang behind three walls: it leads from doorway to doorway. */
	static Vec3 towards(VoyageSession s, Vec3 at) {
		Vec3 feet = s.pos();
		boolean well = Math.hypot(feet.x - FalconInterior.CX, feet.z - FalconInterior.CZ) < 4.6;

		// Up in a turret or down in one: back to the ladder first.
		if (well && (feet.y > 12.0 && at.y < 12.0 || feet.y < 5.0 && at.y > 6.0)) {
			return new Vec3(20.5, feet.y + 0.9, 30.3);
		}

		if (well && feet.y > 5.0 && feet.y < 12.0 && at.y > 12.0) {
			return at;
		}

		Vec3 next = Route.to(s, at.subtract(0.0, 1.0, 0.0));
		return next.distanceToSqr(at) < 2.6 ? at : next;
	}

	/** Why one may not go over the ramp now (a text key), or null. */
	private static @Nullable String shut(VoyageSession s, boolean out) {
		String refused = Travel.refused(s);

		if (refused == null || !refused.equals("map.travel.quest")) {
			// (Whoever is chased may flee out of the ship, there is nobody after them aboard.)
			return out ? null : refused;
		}

		return aboard(s) == out ? refused : null;
	}

	/** Whether what holds one here goes on aboard. */
	private static boolean aboard(VoyageSession s) {
		Quest.Stage stage = s.ruling(x -> !x.travels());

		if (stage == null) {
			return false;
		}

		VoyageSession.Goal goal = s.goal(stage);
		return goal != null ? Where.FALCON.equals(goal.place()) : stage.back != null && Where.FALCON.equals(stage.back.apply(s).place());
	}

	@Override
	public void tick(VoyageSession s) {
		if (s.filming() || !docked(s) || s.on(Where.SPACE)) {
			return;
		}

		if (s.time() % 10 == 4) {
			lay(s);
		}

		if (!s.on(Where.PLANET) || s.time() % 2 != 0) {
			return;
		}

		Actor ship = s.actor(SHIP);
		Vec3 feet = inside(s.pos());

		if (ship != null && ship.state == 1 && Math.abs(feet.x - Craft.RAMP[0]) < Craft.RAMP[4] && feet.z > INSIDE && feet.z < Craft.RAMP[2] + 1.0 && feet.y > 1.2 && feet.y < 4.0) {
			board(s);
		}
	}

	private static void lay(VoyageSession s) {
		boolean out = s.on(Where.FALCON) && shut(s, true) == null;
		Actor ship = s.on(Where.PLANET) ? s.actor(SHIP) : null;
		Vec3 half = outside(Craft.RAMP[0], 2.5, HALF);
		boolean in = ship != null && ship.state == 1 && s.pos().distanceToSqr(half) < 400.0 && shut(s, false) == null;

		if (!out) {
			s.unspot(OUT);
		} else if (s.spot(OUT) == null) {
			Spot spot = new Spot(OUT, Where.FALCON, HATCH).radius(1.3F).reach(6.5F).then(Gangway::leave);
			s.spot(spot);
		}

		if (!in) {
			s.unspot(IN);
		} else if (s.spot(IN) == null) {
			s.spot(new Spot(IN, Where.PLANET, half).radius(1.1F).reach(4.2F).then(Gangway::board));
		}
	}

	/** Down the ramp and out. Returns whether one is on the way. */
	static boolean leave(VoyageSession s) {
		if (!docked(s) || s.filming() || s.talking()) {
			return false;
		}

		String shut = shut(s, true);

		if (shut != null) {
			refuse(s, shut);
			return false;
		}

		if (s.every("tmp.ramp", 60)) {
			s.sound("voyage.door_imp", null, 0.35F, 1.0F);
			s.travel(Where.of("falcon.outside"), null);
		}

		return true;
	}

	/** Up the ramp. */
	private static void board(VoyageSession s) {
		if (s.talking()) {
			return;
		}

		String shut = shut(s, false);

		if (shut != null) {
			refuse(s, shut);
			return;
		}

		if (s.every("tmp.ramp", 60)) {
			s.sound("voyage.door_imp", null, 0.35F, 1.0F);
			s.fade(12, 10, 14, "");
			s.after(13, () -> {
				Vehicles.off(s);
				s.put(Where.of("falcon:ramp").facing(90.0F));
			});
		}
	}

	private static void refuse(VoyageSession s, String why) {
		if (s.every("tmp.ramp.told", 160)) {
			s.hint(why);
		}
	}
}
