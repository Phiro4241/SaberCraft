package com.phiro.sabercraft.voyage.quest.m10;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.Surge;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.m9.Dusk;

/** Phase 34: over the fog to the Trench: the player's boat ahead, the others behind it, and something very large under all of them. */
public final class Crossing {
	private static final Vec3 FROM = new Vec3(369.0, 0.0, 279.0);
	/** From there straight to the mast nothing is in the way. */
	private static final float COURSE = -84.2F;
	/** Where the mast of the lift stands out of the fog. */
	static final Vec3 MAST = new Vec3(633.0, 0.0, 306.0);
	private static final double WIDE = 46.0;
	private static final float FAST = 0.66F;
	/** Up to here nobody gets, however fast, before what is under them has shown itself. */
	private static final double WAITS = 578.0;
	/** Where the others lie when one sets out: on open fog beside and behind the player. */
	private static final double[][] LIE = {{357.5, 270.5}, {355.0, 290.0}, {356.0, 262.0}, {366.0, 294.0}, {363.0, 255.0}, {361.0, 300.0}, {370.0, 248.5}, {372.0, 303.0}};
	/** How far ahead a boat looks for rocks (blocks), and how far it turns within a tick (degrees). */
	private static final int AHEAD = 13;
	private static final double TURN = 3.2;

	/** Somebody in a boat: where they stand or sit in it. */
	private record Seat(Actor who, double left, double up, double ahead) {
	}

	private static final class Boat {
		final Actor hull;
		final List<Seat> crew = new ArrayList<>();
		/** Its place behind the player: so far back, so far to the side. */
		final double back;
		final double side;
		double speed;
		/** How fast its bow is turning (degrees a tick). */
		float turning;
		/** Where it is going (radians, 0 = east, growing southwards), and to which side it last went round something. */
		double course;
		int round = 1;

		Boat(Actor hull, double back, double side) {
			this.hull = hull;
			this.back = back;
			this.side = side;
		}
	}

	private static final class Sail {
		final List<Boat> boats = new ArrayList<>();
		Vec3 last = Vec3.ZERO;
		Vec3 way = new Vec3(0.995, 0.0, 0.101);
		double speed;
		int still;
		/** What has happened so far, and since when. */
		int beat;
		int since;
		int asked;
		/** What the sea does about whoever comes up in it. */
		final Surge surge = new Surge(Surge.Kind.SEA, Surge.Body.SINGER);
	}

	private Crossing() {
	}

	static double fog() {
		return VoyageSession.tideHeight(Quay.TIDE) + 0.3;
	}

	public static void stages(Quest quest) {
		quest.stage("over")
				.at(s -> new Where(Where.PLANET, new Vec3(FROM.x, fog(), FROM.z), COURSE))
				.goal(s -> s.data(Sail.class, Sail::new).beat == 3 ? null : new Vec3(646.0, 70.0, 306.0))
				.held()
				.hour(5.35, true)
				.tide(Quay.TIDE)
				.weather(0.25F)
				.music("music.voyage_basin_night")
				.enter(Crossing::begin)
				.tick(Crossing::tick)
				.leave(Vehicles::off)
				.until(s -> s.data(Sail.class, Sail::new).beat >= 4 && Math.hypot(s.pos().x - MAST.x, s.pos().z - MAST.z) < 15.0);
	}

	private static void begin(VoyageSession s) {
		Sail sail = s.data(Sail.class, Sail::new);
		sail.last = s.pos();
		Vehicles.boat(s, new Where(Where.PLANET, new Vec3(FROM.x, fog(), FROM.z), COURSE), true);
		s.fade(0, 14, 30, "");
		s.after(24, () -> s.hint("hint.m10.boat"));

		Boat near = add(s, sail, "m10.other", 9.0, 6.5);
		seat(near, s.cast("rorrak", there()), Actor.Pose.SIT, "", 0.0, 0.42, -0.9);
		seat(near, s.cast("m31", there()), Actor.Pose.STAND, "", 0.0, 0.34, -1.6);
		seat(near, s.cast("kestrel", there()), Actor.Pose.STAND, "lookout", 0.1, 0.34, 1.1);

		if (Dusk.here(s, "tamsin")) {
			seat(near, s.cast("tamsin", there()), Actor.Pose.SIT, "", 0.35, 0.42, 0.3);
		}

		if (Quay.haleRides(s)) {
			seat(near, s.cast("hale", there()), Actor.Pose.SIT, "", -0.35, 0.42, 0.2);
		}

		// Everybody else who just happens to be going the same way.
		int more = many(s) ? 8 : 3;

		for (int i = 0; i < more; i++) {
			Boat boat = add(s, sail, "sail." + i, 24.0 + i / 2 * 13.0 + i % 2 * 5.0, (i % 2 == 0 ? -1.0 : 1.0) * (7.0 + i * 2.4) + (i % 3 - 1) * 2.0);
			String[] looks = {"fisher:", "docker:", "woman:", "man:", "old:", "rebel:"};
			seat(boat, s.cast("sail." + i + ".a", looks[i % 6] + (3 + i * 7), there()), Actor.Pose.STAND, i % 3 == 0 ? "lookout" : "", 0.0, 0.34, -1.3);
			seat(boat, s.cast("sail." + i + ".b", looks[(i + 2) % 6] + (11 + i * 5), there()), Actor.Pose.SIT, "", 0.1, 0.42, 0.5);

			if (i % 2 == 0) {
				Actor bow = s.cast("sail." + i + ".c", looks[(i + 4) % 6] + (2 + i * 9), there());
				bow.hold("lantern");
				seat(boat, bow, Actor.Pose.STAND, "", 0.0, 0.34, 1.5);
			}
		}

		for (Boat boat : sail.boats) {
			int at = sail.boats.indexOf(boat) - 1;
			Vec3 to = at < 0 ? place(sail, boat, s.pos()) : new Vec3(LIE[at][0], 0.0, LIE[at][1]);
			boat.hull.x = to.x;
			boat.hull.y = fog();
			boat.hull.z = to.z;
			boat.hull.yaw = -90.0F;
			carry(s, boat);
		}
	}

	/** (They are put into their boats at once.) */
	private static Where there() {
		return new Where(Where.PLANET, new Vec3(FROM.x - 12.0, fog(), FROM.z), -90.0F);
	}

	/** Whether the town has boats left to come with. */
	static boolean many(VoyageSession s) {
		return s.count("c2.town") >= 5 || s.has("c2.boats");
	}

	private static Boat add(VoyageSession s, Sail sail, String key, double back, double side) {
		Boat boat = new Boat(Quay.boat(s, key, new Vec3(FROM.x - back, fog(), FROM.z + side), -90.0F), back, side);
		sail.boats.add(boat);
		return boat;
	}

	private static void seat(Boat boat, Actor who, Actor.Pose pose, String act, double left, double up, double ahead) {
		who.pose(pose).act(act);
		who.attentive = false;
		who.close(boat.hull.key);
		boat.crew.add(new Seat(who, left, up, ahead));
	}

	private static Vec3 place(Sail sail, Boat boat, Vec3 me) {
		Vec3 way = sail.way;
		return new Vec3(me.x - way.x * boat.back - way.z * boat.side, 0.0, me.z - way.z * boat.back + way.x * boat.side);
	}

	/** Every tick: the boat after the player, whoever sits in it with it. */
	private static void sail(VoyageSession s, Sail sail, Boat boat) {
		Actor hull = boat.hull;
		Vec3 to = place(sail, boat, s.pos());
		double dx = to.x - hull.x;
		double dz = to.z - hull.z;
		double off = Math.hypot(dx, dz);
		double wanted = sail.beat == 2 || sail.beat == 3 ? Math.min(0.03, off * 0.02) : Math.min(FAST, off * 0.055);

		if (dx * sail.way.x + dz * sail.way.z < 0.0) {
			// (Its place is still behind it: it lies there until the others are far enough ahead.)
			wanted = 0.0;
		}

		double course = off > 0.4 ? course(boat, Math.atan2(dz, dx), off) : Double.NaN;

		if (Double.isNaN(course)) {
			wanted = 0.0;
		} else {
			double turn = Math.toRadians(TURN);
			boat.course += Mth.clamp(Math.toRadians(Mth.wrapDegrees(Math.toDegrees(course - boat.course))), -turn, turn);
		}

		boat.speed += Mth.clamp(wanted - boat.speed, wanted == 0.0 ? -0.03 : -0.012, 0.012);

		if (off > 0.4) {
			hull.x += Math.cos(boat.course) * boat.speed;
			hull.z += Math.sin(boat.course) * boat.speed;
			float yaw = (float) Math.toDegrees(boat.course) - 90.0F;

			// (A bow is slow to begin a turn and slow to end it: the way round a rock is looked for anew every tick.)
			float turn = boat.speed > 0.05 ? Mth.clamp(Mth.wrapDegrees(yaw - hull.yaw) * 0.08F, -1.6F, 1.6F) : 0.0F;
			boat.turning += Mth.clamp(turn - boat.turning, -0.14F, 0.14F);
			hull.yaw += boat.turning;
		} else {
			boat.turning = 0.0F;
		}

		// (The player's boat may have run into it.)
		double[] pushed = com.phiro.sabercraft.voyage.vehicle.Floats.adrift(s, hull.key);
		hull.x += pushed[0];
		hull.z += pushed[1];
		hull.y = fog() + Math.sin((s.time() + hull.id * 17) * 0.055) * 0.07;
		hull.roll = (float) (Math.sin((s.time() + hull.id * 29) * 0.041) * 2.4 + pushed[3]);
		hull.pitch = (float) pushed[2];
		heave(sail, hull);
		hull.driven = (float) boat.speed;
		hull.headYaw = hull.yaw;
		carry(s, boat);
	}

	/** The waves of what has come up go through under the boats, too: up their fronts, over, and down. */
	private static void heave(Sail sail, Actor hull) {
		if (sail.surge.calm()) {
			return;
		}

		List<Surge.Wave> waves = sail.surge.waves(1.0);
		double rad = Math.toRadians(hull.yaw);
		double fx = -Math.sin(rad);
		double fz = Math.cos(rad);
		double bow = Surge.height(waves, hull.x + fx * 1.8, hull.z + fz * 1.8);
		double stern = Surge.height(waves, hull.x - fx * 1.8, hull.z - fz * 1.8);
		double left = Surge.height(waves, hull.x + fz * 0.9, hull.z - fx * 0.9);
		double right = Surge.height(waves, hull.x - fz * 0.9, hull.z + fx * 0.9);
		hull.y += Mth.clamp((bow + stern + left + right) / 4.0, -1.2, 1.8);
		hull.pitch -= (float) Mth.clamp(Math.toDegrees(Math.atan2(bow - stern, 3.6)), -16.0, 16.0);
		hull.roll += (float) Mth.clamp(Math.toDegrees(Math.atan2(left - right, 1.8)), -14.0, 14.0);
	}

	/** The way there, round whatever stands out of the fog (NaN: there is none just now). */
	private static double course(Boat boat, double there, double off) {
		double needed = Math.min(AHEAD, off);

		if (open(boat, there) >= needed) {
			return there;
		}

		for (int i = 1; i <= 10; i++) {
			for (int side = 1; side >= -1; side -= 2) {
				double other = there + Math.toRadians(i * 11.0) * boat.round * side;

				if (open(boat, other) >= Math.min(needed, 8.0)) {
					boat.round *= side;
					return other;
				}
			}
		}

		return Double.NaN;
	}

	/** How far a boat gets in that direction before it touches something. */
	private static double open(Boat boat, double course) {
		double x = Math.cos(course);
		double z = Math.sin(course);

		for (int far = 2; far <= AHEAD; far++) {
			for (double wide = -1.6; wide <= 1.7; wide += 1.6) {
				BlockState state = OsmaraMap.get().at(Mth.floor(boat.hull.x + x * far - z * wide), Mth.floor(fog() + 0.1), Mth.floor(boat.hull.z + z * far + x * wide));

				if (state != null && !state.isAir() && state.blocksMotion()) {
					return far - 1.0;
				}
			}
		}

		return AHEAD;
	}

	private static void carry(VoyageSession s, Boat boat) {
		double rad = Math.toRadians(boat.hull.yaw);
		double fx = -Math.sin(rad);
		double fz = Math.cos(rad);

		for (Seat seat : boat.crew) {
			seat.who.x = boat.hull.x + fx * seat.ahead + fz * seat.left;
			seat.who.y = boat.hull.y + seat.up;
			seat.who.z = boat.hull.z + fz * seat.ahead - fx * seat.left;
			seat.who.yaw = boat.hull.yaw;
			seat.who.lookAhead(6.0F);
		}
	}

	private static void tick(VoyageSession s) {
		Sail sail = s.data(Sail.class, Sail::new);
		Vec3 me = s.pos();
		Vec3 step = me.subtract(sail.last);
		sail.last = me;
		double speed = Math.hypot(step.x, step.z);

		if (speed < 4.0) {
			sail.speed += (speed - sail.speed) * 0.2;

			if (speed > 0.06) {
				// (Slowly, or the whole convoy swings about.)
				Vec3 way = sail.way.scale(0.985).add(step.x / speed * 0.015, 0.0, step.z / speed * 0.015);
				sail.way = way.normalize();
			}
		}

		sail.since++;

		for (Boat boat : sail.boats) {
			sail(s, sail, boat);
		}

		bounds(s, me);
		thick(s, sail, me);
		beats(s, sail, me);
	}

	/** The fog carries whoever strays back towards the way; out of it altogether one begins again. */
	private static void bounds(VoyageSession s, Vec3 me) {
		double line = Mth.lerp(Mth.clamp((me.x - FROM.x) / (MAST.x - FROM.x), 0.0, 1.0), FROM.z, MAST.z);
		double off = me.z - line;

		if (Math.abs(off) > WIDE + 60.0 || me.x < FROM.x - 60.0 || me.x > MAST.x + 60.0) {
			s.fail("fail.m10.boat");
		} else if ((Math.abs(off) > WIDE || me.x < FROM.x - 14.0) && s.every("m10.back", 30)) {
			Vehicles.push(s, new Vec3(me.x < FROM.x - 14.0 ? 0.3 : 0.04, 0.0, Math.abs(off) > WIDE ? -Math.signum(off) * 0.24 : 0.0), 0.25);
			s.sound("voyage.fog_wind", me, 0.8F, 0.8F);
		}
	}

	/**
	 * Whoever simply drives on is held up by the fog, softly: a boat that is told to drift drifts in
	 * the end, and the mast is not reached before the scene is over.
	 */
	private static void thick(VoyageSession s, Sail sail, Vec3 me) {
		if (sail.beat > 3 || s.time() % 2 != 0) {
			return;
		}

		double near = Mth.clamp((me.x - (WAITS - 60.0)) / 60.0, 0.0, 1.0);
		double told = sail.beat == 3 ? 1.0 : sail.beat == 2 ? Mth.clamp((sail.since - 230) / 80.0, 0.0, 1.0) : 0.0;
		double slow = Math.max(near * 0.16, told * 0.07);

		if (slow > 0.005) {
			Vehicles.push(s, me.x > WAITS ? new Vec3(-0.02, 0.0, 0.0) : Vec3.ZERO, slow);
		}
	}

	private static void beat(Sail sail) {
		sail.beat++;
		sail.since = 0;
	}

	private static void beats(VoyageSession s, Sail sail, Vec3 me) {
		switch (sail.beat) {
			case 0 -> {
				// Away from the quay, and then once more a look at it.
				if (sail.since == 60) {
					s.radio("kestrel", "m10.sea.1");
				} else if (sail.since == 240) {
					s.radio("dax", "m10.sea.2");
				} else if (sail.since == 330) {
					s.radio("dax", "m10.sea.3");
				}

				boolean back = sail.since > 330 && s.player().getLookAngle().x < -0.3;

				if (back || sail.since > 430 || me.x > 480.0 && sail.since > 100) {
					s.after(back ? 16 : 0, () -> s.radio("bo", many(s) ? "m10.sea.many" : "m10.sea.few"));
					beat(sail);
				}
			}
			case 1 -> {
				if (sail.since > 130 && me.x > 440.0 || me.x > 500.0 && sail.since > 70) {
					beat(sail);
					s.music("none");
					s.sound("voyage.singer_deep", me.add(-6.0, -14.0, 0.0), 1.6F, 0.62F);
					s.after(46, () -> s.radio("kestrel", "m10.sea.4"));
					s.after(110, () -> s.radio("kestrel", "m10.sea.5"));
					s.after(170, () -> {
						s.radio("bo", "m10.sea.6");
						s.after(20, () -> s.hint("hint.m10.stop"));
					});
				}
			}
			case 2 -> {
				// Bubbles and heaving fog under the keel; it comes when nobody drives any more, or when it is tired of waiting.
				if (sail.since > 24 && sail.since % 7 == 0) {
					double a = s.random.nextDouble() * Math.PI * 2.0;
					double r = 2.0 + s.random.nextDouble() * 9.0;
					s.effect("fogpuff", new Vec3(me.x + Math.cos(a) * r, fog() - 0.2, me.z + Math.sin(a) * r), 1.8);
				}

				if (sail.since > 170) {
					sail.still = sail.speed < 0.13 ? sail.still + 1 : 0;

					if (sail.still > 24 || ++sail.asked > 260) {
						beat(sail);
						surfaces(s, sail, me);
					}
				}
			}
			case 3 -> passes(s, sail, me);
			case 4 -> {
				if (sail.since == 60) {
					s.radio("bo", "m10.sea.9");
				} else if (sail.since == 150) {
					s.radio("kestrel", "m10.sea.10");
				}

				if (me.x > MAST.x - 74.0 && sail.since > 170) {
					s.radio("bo", "m10.sea.land");
					beat(sail);
				}
			}
			default -> {
			}
		}
	}

	/** From behind, under everybody, up beside the player, on ahead of them and down again. */
	private static void surfaces(VoyageSession s, Sail sail, Vec3 me) {
		double y = fog();
		// On the side the player looks to; ahead of them if they look ahead.
		double side = s.player().getLookAngle().z < 0.0 ? -1.0 : 1.0;
		Actor singer = s.cast("m10.singer", "singer", new Where(Where.PLANET, new Vec3(me.x - 96.0, y - 22.0, me.z + side * 4.0), -90.0F));
		singer.attentive = false;
		singer.safe = true;
		singer.ride(past(me, side), () -> s.dismiss("m10.singer"));
		s.sound("voyage.fog_rise", me, 1.0F, 0.7F);
	}

	/** Its way: from behind, up beside whoever lies there, on ahead of them and down. */
	public static Track past(Vec3 me, double side) {
		double y = fog();
		double z = me.z + side * 15.0;
		return Track.from(me.x - 96.0, y - 22.0, me.z + side * 3.0)
				.to(80, me.x - 48.0, y - 11.0, me.z + side * 9.0)
				.to(70, me.x - 12.0, y - 4.4, z)
				.to(110, me.x + 26.0, y - 2.6, z + side * 1.0)
				.to(110, me.x + 66.0, y - 3.6, z - side * 4.0)
				.to(90, me.x + 110.0, y - 6.5, z - side * 10.0)
				.to(140, me.x + 190.0, y - 26.0, z - side * 12.0);
	}

	private static void passes(VoyageSession s, Sail sail, Vec3 me) {
		Actor singer = s.actor("m10.singer");

		if (singer == null) {
			beat(sail);
			return;
		}

		int t = sail.since;
		Vec3 at = singer.pos();

		if (t == 20) {
			s.sound("voyage.heartbeat", null, 1.0F, 0.8F);
		}

		// (What the sea does about it, and how that sounds, everybody's game shows by itself: Surges. Here only the boats feel it.)
		if (sail.surge.tick(at.x, at.y, at.z, singer.yaw, singer.pitch, fog() - 0.3) == Surge.Beat.BREAKS) {
			// (Once, short. All the rest of its weight is in how slowly it goes by.)
			s.shake(0.45, 12);
			Vehicles.push(s, new Vec3(0.0, 0.03, -Math.signum(at.z - me.z) * 0.07), 0.0);
		}

		if (t == 210) {
			singer.act("look");
			s.radio("kestrel", "m10.sea.7");
		} else if (t == 280) {
			s.radio("bo", "m10.sea.8");
		} else if (t == 330) {
			singer.act("sing");
			s.sound("voyage.singer_call", at.add(20.0, 4.0, 0.0), 2.4F, 0.8F);
		} else if (t == 420) {
			s.music("music.voyage_choir");
			beat(sail);
		}
	}
}
