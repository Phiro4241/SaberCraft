package com.phiro.sabercraft.voyage.quest.s5;

import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the engine of the station as one has to treat it: oil, air, two of the three knife switches, then the flywheel. It runs as long as exactly two of
 * them are closed. What burns or wakes of it: the lamps (overlay {@code gauge.light}), the machine (overlay {@code gauge.power}), the horns outside.
 */
public final class Power {
	public static final String LIGHT = "s5.b.light";
	public static final String HORNS = "s5.b.horns";
	public static final String NINE = "s5.b.nine";
	public static final String RUNS = "s5.runs";
	private static final String[] SWITCHES = {LIGHT, HORNS, NINE};
	private static final Vec3 WHEEL = new Vec3(160.6, 39.2, 635.0);
	private static final Vec3 ENGINE = new Vec3(161.7, 39.4, 634.3);
	private static final Vec3 TANK = new Vec3(161.95, 39.35, 632.3);
	private static final Vec3 CANS = new Vec3(165.7, 38.3, 631.8);
	private static final Vec3 FLAP = new Vec3(158.85, 41.45, 634.5);
	private static final Vec3 BOARD = new Vec3(164.24, 39.05, 638.6);
	/** The stages in which one has met her already and needs her awake. */
	private static final String[] MET = {"s5.nine", "s5.tape", "s5.horns"};

	private Power() {
	}

	private static Vec3 at(int i) {
		return new Vec3(164.74 - i * 0.5, 39.05, 638.74);
	}

	/** Everything one can put a hand on there. */
	public static void things(VoyageSession s) {
		boolean runs = s.has(RUNS);

		if (!s.has("s5.oil")) {
			if (!s.has("s5.can")) {
				Actor can = s.cast("s5.can.thing", "prop:canisters:1", Where.map(165.7, 38.0, 632.5, 20.0F));
				can.attentive = false;
				can.name = "";
				s.spot("s5.can", CANS.add(0.0, 0.0, 0.7)).text("s5.can").reach(3.4F);
			}

			s.spot("s5.tank", TANK).text(s.has("s5.can") ? "s5.tank" : "s5.look").hold(s.has("s5.can") ? 34 : 0).radius(0.7F).reach(3.8F);
		} else {
			s.unspot("s5.tank");
			s.unspot("s5.can");
		}

		if (!s.has("s5.air")) {
			s.spot("s5.air", FLAP).text("s5.air").hold(12).radius(0.6F).reach(4.0F);
		} else {
			s.unspot("s5.air");
		}

		if (!runs) {
			s.spot("s5.wheel", WHEEL).text("s5.wheel").hold(34).radius(0.8F).reach(3.8F);
		} else {
			s.unspot("s5.wheel");
		}

		for (int i = 0; i < SWITCHES.length; i++) {
			boolean on = s.has(SWITCHES[i]);
			String name = SWITCHES[i].substring(5);
			s.spot("s5.switch." + name, at(i)).text("s5." + name + (on ? ".on" : "")).radius(0.2F).reach(3.4F);
			String key = "s5.spark." + name;

			if (on && s.actor(key) == null) {
				Actor spark = s.cast(key, "prop:gauge_spark:1", new Where(Where.PLANET, at(i).add(0.0, 0.32, 0.0), 180.0F));
				spark.scale = 0.45F;
				spark.attentive = false;
				spark.name = "";
			} else if (!on) {
				s.dismiss(key);
			}
		}

		s.spot("s5.note", new Vec3(162.6, 39.6, 638.7)).text("s5.read").radius(0.45F).reach(3.6F);
		Actor note = s.cast("s5.note.thing", "prop:notices:1", Where.map(162.6, 39.2, 638.5, 180.0F));
		note.attentive = false;
		note.name = "";
	}

	/** What burns and wakes of it now. */
	public static void shows(VoyageSession s) {
		boolean runs = s.has(RUNS);
		s.show("gauge.light", runs && s.has(LIGHT));
		s.show("gauge.power", runs && s.has(NINE));
	}

	public static void tank(VoyageSession s) {
		if (!s.has("s5.can")) {
			Finds.say(s, "s5.engine.oil");
			s.sound("voyage.force_fail", TANK, 0.3F, 0.6F);
			return;
		}

		s.set("s5.oil");
		s.unset("s5.can");
		s.sound("voyage.tea_pour", TANK, 0.9F, 0.6F);
		Finds.say(s, "s5.tank.full");
		things(s);
	}

	public static void can(VoyageSession s) {
		s.set("s5.can");
		s.dismiss("s5.can.thing");
		s.unspot("s5.can");
		s.sound("voyage.grate", CANS, 0.4F, 1.5F);
		Finds.say(s, "s5.can.got");
		things(s);
	}

	public static void air(VoyageSession s) {
		s.set("s5.air");
		s.sound("voyage.grate", FLAP, 0.7F, 1.0F);
		s.sound("voyage.wind_inside", FLAP, 0.6F, 1.0F);
		s.effect("dust", FLAP, 0.7);
		Finds.say(s, "s5.air.open");
		things(s);
	}

	private static int closed(VoyageSession s) {
		int n = 0;

		for (String one : SWITCHES) {
			n += s.has(one) ? 1 : 0;
		}

		return n;
	}

	/** Whether the board is as the engine and the voice need it: two of three, and hers among them. */
	public static boolean set(VoyageSession s) {
		return closed(s) == 2 && s.has(NINE);
	}

	/** Whether she can be heard down there. */
	public static boolean awake(VoyageSession s) {
		return s.has(RUNS) && s.has(NINE);
	}

	/**
	 * What is still to be done before she can be heard ({@code horns}: outside as well): {@code oil}, {@code air}, {@code board} or {@code wheel}; null if nothing is.
	 * The marker, the words of the goal and what happens all ask this one, so they cannot say different things.
	 */
	public static @Nullable String missing(VoyageSession s, boolean horns) {
		if (awake(s) && (!horns || s.has(HORNS))) {
			return null;
		} else if (!s.has("s5.oil")) {
			return "oil";
		} else if (!s.has("s5.air")) {
			return "air";
		}

		return !s.has(RUNS) && set(s) && (!horns || s.has(HORNS)) ? "wheel" : "board";
	}

	/** Where that is done. */
	public static Vec3 place(VoyageSession s, String missing) {
		return switch (missing) {
			case "oil" -> s.has("s5.can") ? TANK : CANS;
			case "air" -> FLAP;
			case "wheel" -> WHEEL;
			default -> BOARD;
		};
	}

	private static boolean met(VoyageSession s) {
		for (String stage : MET) {
			if (s.at(stage)) {
				return true;
			}
		}

		return false;
	}

	/** She speaks out of the horn on the machine: it shows there, and one is turned to it. */
	public static void voice(VoyageSession s, boolean there) {
		if (!there) {
			s.dismiss("nine");
		} else if (s.actor("nine") == null) {
			Actor nine = s.cast("nine", "nine", Where.map(172.5, 38.0, 624.1, 0.0F));
			nine.name = "who.nine.machine";
			nine.attentive = false;
			nine.radius = 0.0F;
		}
	}

	/** One of the three knives. With the third the fuse goes; with one alone the engine has nothing to do and stops. */
	public static void flip(VoyageSession s, String which) {
		boolean before = awake(s);
		s.set(which, !s.has(which));
		s.sound("voyage.ui_tick", at(0), 0.9F, s.has(which) ? 0.7F : 0.55F);
		s.sound("voyage.grate", at(0), 0.25F, 1.9F);

		if (s.has(RUNS)) {
			if (closed(s) == 3) {
				bang(s);
			} else if (closed(s) == 0) {
				stop(s);
				Finds.say(s, "s5.engine.none");
			} else {
				s.effect("electric", at(1), 0.3);
			}
		}

		things(s);
		shows(s);
		changed(s, before, !s.has(RUNS));
	}

	/** Her power has gone or come back while one was busy with her: that is said ({@code told}: why has been said already). */
	private static void changed(VoyageSession s, boolean before, boolean told) {
		if (!met(s) || awake(s) == before) {
			return;
		}

		voice(s, !before);

		if (before && !told) {
			Finds.say(s, "s5.core.silent");
		} else if (!before && !s.has(HORNS)) {
			s.after(24, () -> {
				if (met(s) && awake(s) && !s.talking()) {
					s.radio("nine", "s5.wakes.again");
				}
			});
		}
	}

	private static void bang(VoyageSession s) {
		for (String one : SWITCHES) {
			s.unset(one);
		}

		s.effect("electric", at(1), 1.2);
		s.effect("sparks", at(1), 1.0);
		s.sound("voyage.arc_charge", at(1), 0.8F, 1.4F);
		stop(s);
		Finds.say(s, "s5.engine.all");
	}

	private static void stop(VoyageSession s) {
		s.unset(RUNS);
		s.sound("voyage.lift_stop", ENGINE, 0.8F, 0.6F);
	}

	/** The flywheel. */
	public static void wheel(VoyageSession s) {
		s.sound("voyage.winch", WHEEL, 0.8F, 0.8F);
		s.after(16, () -> {
			if (!s.has("s5.oil")) {
				fails(s, "s5.engine.oil");
			} else if (!s.has("s5.air")) {
				fails(s, "s5.engine.air");
			} else if (closed(s) < 2) {
				fails(s, "s5.engine.none");
			} else if (closed(s) == 3) {
				bang(s);
				things(s);
				shows(s);
			} else {
				runs(s);
			}
		});
	}

	private static void fails(VoyageSession s, String line) {
		s.sound("voyage.lift_stop", ENGINE, 0.8F, 0.7F);
		s.effect("fogpuff", ENGINE.add(0.0, 1.2, 0.0), 0.4);
		Finds.say(s, line);
	}

	private static void runs(VoyageSession s) {
		boolean before = awake(s);
		s.set(RUNS);
		s.sound("voyage.ship_start", ENGINE, 0.35F, 0.6F);
		s.sound("voyage.lamp_on", ENGINE, 1.0F, 0.7F);
		s.effect("fogpuff", ENGINE.add(0.6, 1.6, 0.0), 0.6);
		s.shake(0.12, 16);
		things(s);
		shows(s);
		changed(s, before, false);

		if (!s.has(NINE)) {
			s.after(40, () -> Finds.say(s, "s5.engine.nine"));
		}
	}

	/** Its sound while it runs. */
	public static void tick(VoyageSession s) {
		if (s.has(RUNS) && s.near(ENGINE, 22.0) && s.every("s5.engine", 118)) {
			s.sound("voyage.boat_loop", ENGINE, 0.4F, 0.62F);
		}
	}
}
