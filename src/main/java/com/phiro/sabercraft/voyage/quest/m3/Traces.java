package com.phiro.sabercraft.voyage.quest.m3;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.area.flats.Ship;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Help;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Route;
import com.phiro.sabercraft.voyage.Sight;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: what there is to find in and round the great wreck: five places, each with one trace that is needed, and some things more. The list on the
 * screen names the places; what is worth a look there carries a small light and says so under the crosshair. Whoever does not get on for a while is told
 * where to look, and the marker leads there. The flags ({@code wreck.<id>}) are the cards of the board "wreck".
 */
public final class Traces {
	/** A place to be searched: its line in the list, the trace that is needed there, where the marker leads. */
	private record Place(String id, String trace, String mark) {
	}

	/** In the order in which somebody who helps would go through the ship. */
	private static final List<Place> PLACES = List.of(new Place("ramp", "ramp", "wreck.ramp"), new Place("seats", "belts", "wreck.seats"), new Place("luggage", "log", "wreck.luggage"),
			new Place("galley", "cups", "wreck.cups"), new Place("holes", "scorch", "wreck.scorch"));
	/** How long (ticks) nothing is found until somebody says something, and again until they say it exactly. */
	private static final int PATIENCE = 900;
	/** What is far off and nobody needs: found by looking there. */
	private static final Sight FAR = new Sight("m3.").add("ridge", "wreck.ridge", 0.0, 0.1, 0.0, 6.0, 1.6, 14, s -> Finds.say(s, "m3.see.ridge"));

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

	/** Something is found: what one sees, a card at the side, and what somebody else makes of it. */
	private static void found(VoyageSession s, String id) {
		s.set("wreck." + id);
		s.unspot("m3." + id);
		s.sound("voyage.ui_item");
		s.toast("trace", "board.wreck.card." + id);
		Finds.say(s, "m3.see." + id);

		if (!needed(id)) {
			return;
		}

		int n = count(s);

		if (enough(s)) {
			s.after(110, () -> s.radio(helper(s), "m3.found.5"));
		} else if (n == 3) {
			s.after(110, () -> s.radio(helper(s), helper(s).equals("tamsin") ? "m3.found.3" : "m3.found.3.k"));
		} else if (n == 1) {
			s.after(110, () -> s.radio(helper(s), "m3.found.1"));
		}
	}

	private static boolean needed(String trace) {
		return PLACES.stream().anyMatch(place -> place.trace.equals(trace));
	}

	/** Who talks to the player here: Tamsin, if she does. */
	private static String helper(VoyageSession s) {
		return s.has("m3.tamsin.along") || s.has("m3.tamsin.met") ? "tamsin" : "kestrel";
	}

	/** How many of the traces that are needed are found. */
	public static int count(VoyageSession s) {
		return (int) PLACES.stream().filter(place -> done(s, place.id)).count();
	}

	/** Whether the trace of a place is found. */
	public static boolean done(VoyageSession s, String place) {
		return PLACES.stream().anyMatch(p -> p.id.equals(place) && s.has("wreck." + p.trace));
	}

	/** Enough to lay out: the board can be solved with these. */
	public static boolean enough(VoyageSession s) {
		return count(s) == PLACES.size();
	}

	/** The lines of the list on the screen. */
	public static List<String> places() {
		return PLACES.stream().map(Place::id).toList();
	}

	/** What can be looked at or taken in the hand. */
	public static void lies(VoyageSession s) {
		s.show("wreck.boat.gone", s.has("m3.boat"));
		trace(s, "ramp", Ship.BOW.at(10.4, -9.4, Ship.MAIN - 1.0), 2.0F, 6.5F);
		trace(s, "belts", Ship.BOW.at(22.9, 2.3, Ship.MAIN + 0.55), 1.2F, 3.6F);
		trace(s, "cups", Ship.STERN.at(62.0, 1.4, Ship.MAIN + 1.2), 1.2F, 3.8F);
		trace(s, "scorch", shots(), 3.4F, 13.0F);
		trace(s, "crust", crust(), 2.4F, 6.0F);
		trace(s, "log", Ship.BOW.at(8.0, 0.0, Ship.UPPER + 0.6), 1.2F, 3.4F);

		if (!s.has("m3.boat")) {
			s.spot("m3.boat", Ship.BOW.at(22.7, 5.2, Ship.MAIN + 0.35)).radius(0.9F).reach(3.2F).then(x -> {
				x.set("m3.boat");
				x.show("wreck.boat.gone", true);
				x.item("m3.boat");
				found(x, "boat");
			});
		}

		thought(s, "cockpit", Ship.BOW.at(3.0, 0.0, Ship.MAIN + 1.0), 1.1F, 3.4F);
		thought(s, "coat", Ship.BOW.at(8.4, 2.33, Ship.MAIN + 1.3), 0.8F, 3.0F);
		thought(s, "seat", Ship.BOW.at(18.4, -2.3, Ship.MAIN + 0.5), 0.8F, 2.4F);

		if (!s.has("m3.well")) {
			s.spot("m3.well", Where.of("flats.well").at().add(-1.9, 0.9, 0.1)).radius(1.0F).then(x -> {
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

	private static void trace(VoyageSession s, String id, Vec3 at, float radius, float reach) {
		if (!s.has("wreck." + id)) {
			s.spot("m3." + id, at).radius(radius).reach(reach).then(x -> found(x, id));
		}
	}

	/** Something that says a little about those who were here, and is no trace. */
	private static void thought(VoyageSession s, String id, Vec3 at, float radius, float reach) {
		if (!s.has("m3." + id)) {
			s.spot("m3." + id, at).radius(radius).reach(reach).then(x -> {
				x.set("m3." + id);
				x.unspot("m3." + id);
				Finds.say(x, "m3.see." + id);
			});
		}
	}

	/** Before the middle one of the three holes, a hand's breadth outside. */
	private static Vec3 shots() {
		double[] shot = Ship.SHOTS[1];
		double[] q = Ship.skin(shot[0], shot[1], 1, 0.4);
		return Ship.STERN.at(shot[0], q[0], q[1]);
	}

	// --- Whoever does not get on -----------------------------------------------------------------------------------------

	private static String step(VoyageSession s) {
		return "m3.search." + count(s);
	}

	/** The place somebody would send them to next: where they are just now, else the nearest outside, else in the order of the ship. */
	private static @Nullable Place next(VoyageSession s) {
		List<Place> open = PLACES.stream().filter(place -> !s.has("wreck." + place.trace)).toList();
		boolean inside = s.zone("in.").startsWith("in.wreck");
		boolean fore = s.pos().x < 400.0;

		for (Place place : open) {
			if (inside ? fore ? List.of("seats", "luggage").contains(place.id) : place.id.equals("galley") : place.id.equals("holes") && !fore) {
				return place;
			}
		}

		return open.isEmpty() ? null : open.getFirst();
	}

	/** Where the marker stands: first at the ramp, then nowhere, until somebody had to help. */
	public static @Nullable Vec3 marker(VoyageSession s) {
		if (enough(s)) {
			return Route.to(s, Seats.floor());
		}

		Place next = next(s);

		if (next == null || Help.level(s, step(s)) == 0 && (count(s) > 0 || s.zone("in.").startsWith("in.wreck"))) {
			return null;
		}

		return Route.to(s, Where.of(next.mark).at());
	}

	/** One tick of looking round. */
	public static void look(VoyageSession s) {
		FAR.tick(s);
		Place next = next(s);

		if (next == null) {
			Help.on(s, step(s), PATIENCE, helper(s), "m3.nudge.back");
		} else {
			Help.on(s, step(s), PATIENCE, helper(s), "m3.nudge." + next.id + ".1", "m3.nudge." + next.id + ".2");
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
