package com.phiro.sabercraft.voyage.quest.m3;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.area.flats.Ship;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Sight;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: what there is to find in and round the great wreck. Nothing is marked: whoever looks at a thing long enough from close by has found it, and
 * says in a sentence what they see. The flags ({@code wreck.<id>}) are the cards of the board "wreck".
 */
public final class Traces {
	/** In the order in which somebody who helps would ask for them. */
	private static final List<String> ALL = List.of("belts", "scorch", "cups", "log", "boat", "ramp", "crust");
	private static final List<String> SMALL = List.of("belts", "cups", "boat");
	private static final Sight SIGHT = new Sight("wreck.")
			.add("belts", s -> Ship.BOW.at(22.9, 2.3, Ship.MAIN + 0.55), 6.0, 1.1, 14, s -> found(s, "belts"))
			.add("cups", s -> Ship.STERN.at(62.2, 1.4, Ship.MAIN + 1.2), 5.5, 1.1, 14, s -> found(s, "cups"))
			.add("scorch", s -> Ship.STERN.at(74.0, 7.4, 0.4), 13.0, 2.4, 18, s -> found(s, "scorch"))
			.add("boat", s -> Ship.BOW.at(22.7, 5.2, Ship.MAIN + 0.35), 4.6, 0.7, 12, s -> found(s, "boat"))
			.add("ramp", s -> Ship.BOW.at(10.4, -9.4, Ship.MAIN - 1.0), 10.0, 1.8, 24, s -> found(s, "ramp"))
			.add("crust", s -> crust(), 8.5, 2.6, 16, s -> found(s, "crust"));
	/** What nobody needs. */
	private static final Sight CORNERS = new Sight("m3.")
			.add("ridge", "wreck.ridge", 0.0, 0.1, 0.0, 6.0, 1.6, 14, s -> Finds.say(s, "m3.see.ridge"))
			.add("cockpit", s -> Ship.BOW.at(3.0, 0.0, Ship.MAIN + 1.0), 4.0, 1.0, 14, s -> Finds.say(s, "m3.see.cockpit"))
			.add("coat", s -> Ship.BOW.at(8.4, 2.33, Ship.MAIN + 1.3), 3.6, 0.8, 14, s -> Finds.say(s, "m3.see.coat"));

	private Traces() {
	}

	/** Under the nose, where the ground is. */
	static Vec3 crust() {
		Vec3 nose = Ship.BOW.at(3.4, 0.0, -3.0);
		return new Vec3(nose.x, OsmaraMap.get().surface((int) Math.floor(nose.x), (int) Math.floor(nose.z)) + 1.0, nose.z);
	}

	public static void init() {
		Hooks.on("m3.jump", s -> {
			Actor tamsin = s.actor("tamsin");

			if (tamsin == null) {
				return;
			}

			Vec3 from = tamsin.pos();
			Vec3 way = from.subtract(s.pos()).multiply(1.0, 0.0, 1.0).normalize();
			Vec3 to = s.pos().add(way.scale(2.6));

			if (s.has("m3.tamsin.level")) {
				s.walk(tamsin, new Where(Where.PLANET, to, Where.look(to, s.pos())), 1.7, null);
				return;
			}

			tamsin.act("land");
			tamsin.ride(Track.from(from.x, from.y, from.z).to(6, from.x - way.x * 0.8, from.y + 0.6, from.z - way.z * 0.8).to(10, to.x, s.pos().y, to.z), () -> {
				s.sound("voyage.salt_crunch", to, 1.0F, 0.9F);
				s.effect("dust", to, 0.6);
				tamsin.yaw = Where.look(to, s.pos());
			});
		});
	}

	// --- What is found -------------------------------------------------------------------------------------------------

	private static void found(VoyageSession s, String id) {
		Finds.say(s, "m3.see." + id);
		s.sound("voyage.ui_tick");
		s.timer("m3.nudge", 2600);
		int n = count(s);

		if (enough(s)) {
			s.after(110, () -> s.radio(helper(s), "m3.found.5"));
		} else if (n == 3) {
			s.after(110, () -> s.radio(helper(s), helper(s).equals("tamsin") ? "m3.found.3" : "m3.found.3.k"));
		} else if (n == 1 && helper(s).equals("tamsin")) {
			s.after(110, () -> s.radio("tamsin", "m3.found.1"));
		}
	}

	/** Who talks to the player here: Tamsin, if she does. */
	private static String helper(VoyageSession s) {
		return s.has("m3.tamsin.along") || s.has("m3.tamsin.met") ? "tamsin" : "kestrel";
	}

	public static int count(VoyageSession s) {
		return (int) ALL.stream().filter(id -> s.has("wreck." + id)).count();
	}

	/** Enough to lay out: the board can be solved with these. */
	public static boolean enough(VoyageSession s) {
		return count(s) >= 5 && s.has("wreck.log") && s.has("wreck.scorch") && SMALL.stream().filter(id -> s.has("wreck." + id)).count() >= 2;
	}

	/** What lies there to be taken in the hand. */
	public static void lies(VoyageSession s) {
		s.show("wreck.boat.gone", s.has("m3.boat"));

		if (!s.has("m3.boat")) {
			s.spot("m3.boat", Ship.BOW.at(22.7, 5.2, Ship.MAIN + 0.35)).radius(0.7F).reach(2.6F).then(x -> {
				x.set("m3.boat");
				x.unspot("m3.boat");
				x.show("wreck.boat.gone", true);
				x.item("m3.boat");

				if (!x.has("wreck.boat")) {
					x.set("wreck.boat");
					found(x, "boat");
				}
			});
		}

		if (!s.has("wreck.log")) {
			s.spot("m3.log", Ship.BOW.at(8.0, 0.0, Ship.UPPER + 0.6)).radius(0.9F).hold(20).then(x -> {
				x.set("wreck.log");
				x.unspot("m3.log");
				x.sound("voyage.ui_item");
				found(x, "log");
			});
		}

		if (!s.has("m3.seat")) {
			s.spot("m3.seat", Ship.BOW.at(18.4, -2.3, Ship.MAIN + 0.5)).radius(0.8F).reach(2.4F).then(x -> {
				x.set("m3.seat");
				x.unspot("m3.seat");
				Finds.say(x, "m3.see.seat");
			});
		}

		if (!s.has("m3.well")) {
			s.spot("m3.well", Where.of("flats.well").at().add(0.0, 1.0, 0.0)).radius(1.2F).then(x -> {
				x.set("m3.well");
				x.unspot("m3.well");
				x.sound("voyage.water_drip", x.pos(), 1.0F, 0.6F);
				x.player().heal(20.0F);
				Finds.say(x, "m3.see.well");
			});
		}

		if (!s.has("m3.farmer")) {
			s.cast("farmer", "farmer:3", Where.map(334.5, 52.0, 508.5, 150.0F)).named("who.farmer").act("sweep").talk("m3.farmer");
		}
	}

	/** One tick of looking round. */
	public static void look(VoyageSession s) {
		SIGHT.tick(s);
		CORNERS.tick(s);

		if (!s.timer("m3.nudge") && !s.talking() && !enough(s)) {
			s.timer("m3.nudge", 2600);

			if (s.has("m3.nudged")) {
				ALL.stream().filter(id -> !s.has("wreck." + id)).findFirst().ifPresent(id -> s.radio(helper(s), "m3.nudge." + id));
			}

			// (Not right at the beginning: first they have the place to themselves.)
			s.set("m3.nudged");
		}
	}

	// --- Tamsin --------------------------------------------------------------------------------------------------------

	public static boolean aboard(VoyageSession s) {
		return s.has("ch1.opt.prisoner");
	}

	/** On the roof, with her rifle. */
	public static void roof(VoyageSession s) {
		Actor tamsin = s.cast("tamsin", new Where(Where.PLANET, Ship.BOW.at(17.0, 0.0, Ship.HIGH), 150.0F));
		tamsin.act("lookout").hold("rifle");
		tamsin.talk("m3.tamsin.roof");
	}

	/** She walks off and is on the roof when nobody has looked for a moment. */
	public static void climbs(VoyageSession s) {
		Actor tamsin = s.actor("tamsin");

		if (tamsin == null || tamsin.y > 64.0 || s.talking() || s.filming()) {
			return;
		}

		Vec3 off = tamsin.pos().subtract(s.pos());
		boolean seen = off.length() < 34.0 && off.normalize().dot(s.player().getViewVector(1.0F)) > 0.35;

		if (!seen && s.add("tmp.unseen", 1) > 50) {
			roof(s);
		}
	}

	/** Places over somebody's head from which one can speak to them: torn decks, doors. */
	private static final double[][] PERCHES = {{2, 58.8, -0.6, Ship.MAIN}, {0, 26.4, 0.6, Ship.MAIN}, {2, 66.4, -4.6, Ship.MAIN}, {0, 10.4, -5.6, Ship.MAIN}};

	/** She has been behind the player for a while: somewhere above them, if they stand well for it. */
	public static boolean above(VoyageSession s) {
		if (s.pos().y > 57.0 || s.zone("in.").startsWith("in.wreck")) {
			return false;
		}

		for (double[] p : PERCHES) {
			Vec3 at = Ship.part((int) p[0]).at(p[1], p[2], p[3]);
			double far = at.subtract(s.pos()).horizontalDistance();

			if (far > 3.5 && far < 12.0 && at.y > s.pos().y + 1.4 && free(s, at.add(0.0, 1.5, 0.0))) {
				perch(s, at);
				return true;
			}
		}

		return false;
	}

	/** Whoever has found it all without ever standing below her: at the torn end of the room with the seats, at one's back. */
	public static boolean behind(VoyageSession s) {
		Vec3 at = Ship.BOW.at(26.0, 0.6, Ship.MAIN);

		if (s.pos().distanceTo(Seats.floor()) > 6.0) {
			return false;
		}

		boolean seen = !free(s, at.add(0.0, 1.5, 0.0)) || s.player().getViewVector(1.0F).dot(at.subtract(s.pos()).normalize()) > 0.4;

		// (She waits for their back. Whoever never turns it sees her step out of the light in the end.)
		if (seen && s.add("tmp.behind", 1) < 16) {
			return false;
		}

		s.set("m3.tamsin.level");
		perch(s, at);
		return true;
	}

	static void perch(VoyageSession s, Vec3 at) {
		s.cast("tamsin", new Where(Where.PLANET, at, Where.look(at, s.pos()))).act("aim").hold("rifle");
	}

	/** Where she stands if the scene begins anew. */
	public static void waits(VoyageSession s) {
		perch(s, Ship.STERN.at(58.8, -0.6, Ship.MAIN));
	}

	private static boolean free(VoyageSession s, Vec3 at) {
		return s.level().clip(new net.minecraft.world.level.ClipContext(s.world(s.eye()), s.world(at), net.minecraft.world.level.ClipContext.Block.COLLIDER,
				net.minecraft.world.level.ClipContext.Fluid.NONE, s.player())).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
	}
}
