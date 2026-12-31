package com.phiro.sabercraft.voyage.quest.m9;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Script;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: what all stages of mission nine need: who came along, the station's doors and its mood. */
public final class Dusk {
	public static final String ID = "m9";
	public static final List<String> MATES = List.of("kestrel", "rorrak", "tamsin", "hale");
	/** The middle of the station; its rings and domes lie round it. */
	public static final double X = 668.0;
	public static final double Z = 66.0;

	private Dusk() {
	}

	/** Who came along (someone always does; whoever plays a stage by itself gets the first). */
	public static String mate(VoyageSession s) {
		for (String key : MATES) {
			if (s.has("c2.mate." + key)) {
				return key;
			}
		}

		return "kestrel";
	}

	/** Whether that person could come along at all. */
	public static boolean here(VoyageSession s, String key) {
		return switch (key) {
			case "tamsin" -> s.has("ch1.opt.prisoner") || s.has("c2.tamsin");
			case "hale" -> s.has("c2.hale.saved");
			default -> true;
		};
	}

	/** Whoever came along says what they have to say about that; for one of them a second voice translates. */
	public static void say(VoyageSession s, String what) {
		String mate = mate(s);
		String line = "m9." + mate + "." + what;

		if (Script.has(line)) {
			Companions.say(s, mate, line);
		}

		if (mate.equals("rorrak") && Script.has("m9.m31." + what)) {
			s.after(34, () -> s.radio("m31", "m9.m31." + what));
		}
	}

	/** The voice in the ceiling. (Whoever has been defeated and starts a part again has heard it already.) */
	public static void voice(VoyageSession s, String what) {
		if (!s.has("m9.told." + what)) {
			s.set("m9.told." + what);
			s.radio("thorne", "m9.voice." + what);
		}
	}

	/** Whoever came along walks with the player from here, quietly or ready to fight. */
	public static Actor follow(VoyageSession s, boolean fights) {
		String mate = mate(s);
		Companions.follow(s, mate);
		Companions.fights(s, mate, fights);
		return s.actor(mate);
	}

	/** Opens a door for good, and is heard doing it. */
	public static void open(VoyageSession s, int door) {
		if (!s.has("w.dusk.door." + door)) {
			s.show("dusk.door." + door, true);
			s.sound("voyage.door_imp", at(door), 1.0F, door == 5 || door == 1 ? 0.7F : 1.0F);
		}
	}

	/** Shuts it again (nobody stands in it: the caller sees to that). */
	public static void shut(VoyageSession s, int door) {
		if (s.has("w.dusk.door." + door)) {
			s.show("dusk.door." + door, false);
			s.sound("voyage.door_heavy", at(door), 1.0F, 0.9F);
		}
	}

	/** Those that are open from here on, whatever was before: for whoever begins in the middle. */
	public static void opened(VoyageSession s, int... doors) {
		for (int door : doors) {
			s.show("dusk.door." + door, true);
		}
	}

	private static Vec3 at(int door) {
		return switch (door) {
			case 1 -> new Vec3(668.0, 141.5, 106.5);
			case 2 -> new Vec3(709.5, 141.5, 39.5);
			case 3 -> new Vec3(668.0, 141.5, 82.0);
			case 4 -> new Vec3(668.0, 141.5, 50.0);
			case 5 -> new Vec3(652.4, 131.5, 55.0);
			case 6 -> new Vec3(643.5, 131.5, 66.0);
			case 7 -> new Vec3(636.5, 141.5, 66.0);
			case 8 -> new Vec3(630.0, 141.5, 87.5);
			case 9 -> new Vec3(654.5, 141.5, 26.5);
			case 10 -> new Vec3(677.0, 159.5, 75.6);
			case 12 -> new Vec3(636.5, 131.5, 67.0);
			case 14 -> new Vec3(696.5, 141.5, 66.0);
			case 15 -> new Vec3(714.5, 131.5, 94.5);
			default -> new Vec3(X, 141.0, Z);
		};
	}

	/** Red lamps from here on, or none of them. */
	public static void alarm(VoyageSession s) {
		s.showNow("dusk.alarm", true);
	}

	/** One of the people who work here, at something. */
	public static Actor staff(VoyageSession s, String key, String look, String mark, String act) {
		Actor actor = s.cast(key, look, Where.of(mark));
		actor.act(act);
		return actor;
	}

	/** One who lies in a bed. */
	public static Actor sleeper(VoyageSession s, String key, int number, int bed) {
		Actor actor = s.cast(key, "patient:" + number, Where.of("dusk.ward.bed" + bed + ".bed"));
		actor.pose(Actor.Pose.LIE).act("sleep");
		actor.attentive = false;
		return actor;
	}
}
