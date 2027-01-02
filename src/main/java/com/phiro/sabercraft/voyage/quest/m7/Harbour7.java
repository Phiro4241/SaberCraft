package com.phiro.sabercraft.voyage.quest.m7;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Battle;
import com.phiro.sabercraft.voyage.folk.Sight;

/** Phase 34: three old boats at the quay that no water has come to for twenty-two years, and those who go aboard. */
public final class Harbour7 {
	/** Where they hang beside the quay (the middle of each, its feet), and the ends of their gangways. */
	static final double[][] BOATS = {{358.0, 82.4, 275.0}, {360.0, 82.4, 238.0}, {376.0, 82.8, 262.0}};
	/** The one everybody goes aboard of. */
	private static final Vec3 PLANK = new Vec3(352.0, 86.0, 265.5);
	/** She stands where nobody gets past her. */
	public static final Where SEFA = Where.map(348.8, 86.0, 267.3, 70.0F);
	/** The way of the row, from the plank back along the quay, round the bollard that stands there. */
	private static final double[][] ROW = {{349.7, 265.5}, {347.0, 265.6}, {346.7, 262.2}, {345.2, 261.5}, {340.4, 261.5}, {338.5, 262.45}, {336.4, 261.5}, {328.0, 261.6}};
	/** So many stand in the row, so far apart; so far from the plank somebody joins it. */
	private static final int ROWS = 7;
	private static final double GAP = 1.9;
	private static final double LAST = 19.0;
	/** What is noted instead of how far somebody is from the plank: on the way to the row, aboard. */
	private static final double COMES = 99.0;
	private static final double ABOARD = 200.0;
	/** How high her deck is, and where they stand on it (and which way they look), from the far side to the near one: at the quay, most of them. */
	private static final double DECK = 87.0;
	private static final double[][] PLACES = {{360.5, 266.9, 75}, {360.7, 264.8, 100}, {359.5, 263.0, 60}, {357.9, 261.7, 85}, {359.1, 267.3, 110}, {356.5, 262.9, 95}, {357.3, 267.4, 70}};
	/** The place that is kept for the old woman. */
	private static final double[] HERS = {355.6, 263.9, 80};
	private static final Where TILDE = Where.of("town.quay.bench.seat");
	private static final String[] FOLK = {"old:3", "woman:7", "child:4", "man:5", "old:1", "woman:2", "child:9", "man:11", "old:6", "woman:12"};

	private Harbour7() {
	}

	public static Where bench() {
		return TILDE;
	}

	private static Actor thing(VoyageSession s, String key, String look, Where where) {
		Actor thing = s.cast(key, look, where);
		thing.attentive = false;
		return thing;
	}

	/** The boats themselves. (They hang a little over the fog, as boats lie in water.) */
	static void boats(VoyageSession s) {
		for (int i = 0; i < 3; i++) {
			Actor boat = thing(s, "m7.boat." + i, "freighter:" + i, Where.map(BOATS[i][0], BOATS[i][1], BOATS[i][2], i == 1 ? 0.0F : 180.0F));
			boat.state = 6;
			boat.progress = 0.12F;
		}
	}

	public static void enter(VoyageSession s) {
		boats(s);
		thing(s, "m7.plank", "prop:gangway:0", new Where(Where.PLANET, PLANK.add(0.9, 0.0, 0.0), 90.0F));
		s.cast("sefa", SEFA).pose(Actor.Pose.STAND).act("write").hold("book");
		s.cast("dax", Where.map(349.3, 86.0, 261.9, -96.0F)).pose(Actor.Pose.STAND).act("mend").hold("rope");
		s.cast("mira", "town.bastion.seat").pose(Actor.Pose.SIT).act("write").hold("letter");
		thing(s, "m7.crumpled", "crumpled", Where.map(333.34, 86.47, 249.14, 0.0F));

		if (!s.has("m7.tilde.aboard")) {
			tilde(s);
		} else {
			Actor tilde = s.cast("m7.tilde", "old:2", new Where(Where.PLANET, new Vec3(HERS[0], DECK, HERS[1]), (float) HERS[2]));
			tilde.named("who.m7.tilde").pose(Actor.Pose.STAND).act("").hold("suitcase");
			tilde.attentive = false;
			tilde.radius = 0.0F;
			tilde.remember("deck", 1.0);
		}

		if (!s.has("m7.hat")) {
			thing(s, "m7.hat", "hat", hat());
		}

		for (int i = 0; i < ROWS; i++) {
			next(s, i, i * GAP);
		}

		// (Some have gone aboard already; the longer one is in town, the more.)
		for (int i = 0; i < (s.has("m7.coil") ? 6 : 2); i++) {
			Actor one = next(s, ROWS + i, ABOARD);
			one.at(new Where(Where.PLANET, new Vec3(PLACES[i][0], DECK, PLACES[i][1]), (float) PLACES[i][2]));
			stands(one, i);
		}
	}

	static Where hat() {
		return TILDE.step(0.62, 0.47, 0.05);
	}

	static Actor tilde(VoyageSession s) {
		Actor tilde = s.cast("m7.tilde", "old:2", TILDE);
		tilde.named("who.m7.tilde").pose(Actor.Pose.SIT).act("");

		if (!s.has("m7.tilde.stayed")) {
			thing(s, "m7.case", "prop:oq_suitcase:1", TILDE.step(-0.62, 0.0, 0.42));
		}

		return tilde;
	}

	/** One more of them, so far from the plank. */
	private static Actor next(VoyageSession s, int number, double along) {
		int look = Math.floorMod(number * 3 + s.add("tmp.folk", 1), FOLK.length);
		double at = Math.min(along, LAST);
		Actor one = s.cast("m7.folk." + number, FOLK[look], new Where(Where.PLANET, row(at), ahead(at)));
		one.name = "";
		one.attentive = false;
		one.act("").hold(look % 3 == 0 ? "sack" : look % 3 == 1 ? "basket" : "");
		one.remember("along", along);
		return one;
	}

	/**
	 * One more joins the row, and nobody sees where they come from: from the corner of the quay, or out of the
	 * harbour office. As long as the player has all of that before them nobody comes, see {@link #moves}.
	 */
	private static void joins(VoyageSession s) {
		Where office = Where.of("town.harbour.guest");

		for (double along : new double[] {LAST, 25.4}) {
			if (hidden(s, row(along))) {
				Actor one = next(s, ROWS * 2 + s.add("tmp.joined", 1), LAST);

				if (along > LAST) {
					one.at(new Where(Where.PLANET, row(along), ahead(along)));
					one.walk(List.of(row(along), row((along + LAST) * 0.5), row(LAST)), 1.3F, ahead(LAST), null);
				}

				return;
			}
		}

		if (hidden(s, office.at())) {
			Actor one = next(s, ROWS * 2 + s.add("tmp.joined", 1), COMES);
			one.at(office);
			s.walk(one, new Where(Where.PLANET, row(LAST), ahead(LAST)), 1.4, () -> one.remember("along", LAST));
		}
	}

	private static boolean hidden(VoyageSession s, Vec3 at) {
		return !Sight.seen(s, at) && !Battle.pictured(s, at);
	}

	/** So far along the row, from the plank back. */
	private static Vec3 row(double along) {
		double left = along;

		for (int i = 0; i + 1 < ROW.length; i++) {
			double dx = ROW[i + 1][0] - ROW[i][0];
			double dz = ROW[i + 1][1] - ROW[i][1];
			double length = Math.hypot(dx, dz);

			if (left <= length || i + 2 == ROW.length) {
				double share = Math.min(1.0, left / length);
				return new Vec3(ROW[i][0] + dx * share, 86.0, ROW[i][1] + dz * share);
			}

			left -= length;
		}

		return new Vec3(ROW[0][0], 86.0, ROW[0][1]);
	}

	/** Which way one looks who stands there in the row. */
	private static float ahead(double along) {
		Vec3 to = row(Math.max(0.0, along - 0.5)).subtract(row(along));
		return along < 0.6 ? -90.0F : (float) Math.toDegrees(Math.atan2(-to.x, to.z));
	}

	public static void tick(VoyageSession s) {
		for (int i = 0; i < 3; i++) {
			Actor boat = s.actor("m7.boat." + i);

			if (boat != null) {
				boat.y = BOATS[i][1] + Math.sin(s.time() * 0.035 + i * 2.1) * 0.12;
				boat.roll = (float) Math.sin(s.time() * 0.027 + i) * 0.8F;
			}
		}

		// (Whoever stands on her deck goes up and down with her.)
		double deck = DECK + Math.sin(s.time() * 0.035) * 0.12;

		for (Actor one : s.actors()) {
			if (one.memory("deck") > 0.0 && !one.walking() && one.key.startsWith("m7.")) {
				one.y += Math.clamp(deck - one.y, -0.02, 0.02);
			}
		}

		if (s.every("m7.row", 90)) {
			moves(s);
		}

		if (s.every("m7.crowd", 260) && s.near(PLANK, 16.0) && !s.talking()) {
			int n = s.add("m7.heard", 1);

			if (n <= 5) {
				s.overhear("", "m7.crowd." + n);
			}
		}
	}

	/** The first goes aboard, the others move up, one more joins them. */
	private static void moves(VoyageSession s) {
		List<Actor> row = new ArrayList<>();
		boolean[] taken = new boolean[PLACES.length];
		Actor hides = null;
		int all = 0;

		for (Actor one : s.actors()) {
			if (!one.key.startsWith("m7.folk.")) {
				continue;
			}

			double along = one.memory("along");

			if (along >= ABOARD) {
				taken[(int) (along - ABOARD)] = true;
				hides = !one.walking() && hidden(s, one.pos()) ? one : hides;
				continue;
			}

			all++;

			if (along < COMES) {
				row.add(one);
			}
		}

		row.sort(Comparator.comparingDouble(one -> one.memory("along")));
		int free = 0;

		while (free < taken.length && taken[free]) {
			free++;
		}

		if (free == taken.length) {
			// (Her deck is full. When nobody looks somebody goes below, and there is room again.)
			if (hides != null) {
				s.remove(hides);
			}
		} else if (!row.isEmpty() && !row.getFirst().walking() && row.getFirst().memory("along") < 0.6) {
			Actor first = row.removeFirst();
			int place = free;
			first.remember("along", ABOARD + place);
			climbs(first, PLACES[place], () -> stands(first, place));
			all--;
		}

		for (int i = 0; i < row.size(); i++) {
			Actor one = row.get(i);
			double was = one.memory("along");
			double along = Math.min(was, i * GAP);

			if (was - along < 0.05) {
				continue;
			}

			one.remember("along", along);
			List<Vec3> way = new ArrayList<>();

			for (double back = was; back > along; back -= 0.6) {
				way.add(row(back));
			}

			way.add(row(along));
			one.walk(way, 1.1F, ahead(along), null);
		}

		if (all < ROWS) {
			joins(s);
		}
	}

	/** Up the plank, over the rail and to a place on her deck. */
	private static void climbs(Actor one, double[] place, Runnable then) {
		double z = PLANK.z - 0.3;
		// (Nobody makes room for somebody up there or is pushed aside: whoever stands there stands on the boat.)
		one.radius = 0.0F;
		List<Vec3> way = new ArrayList<>(List.of(one.pos(), new Vec3(350.6, 86.0, z), new Vec3(353.6, 87.0, z), new Vec3(354.2, 87.88, z), new Vec3(355.0, DECK, z)));

		if (place[0] > 357.0) {
			// (Past the mast.)
			way.add(new Vec3(357.6, DECK, place[1] > 266.0 ? 266.7 : 264.8));
		}

		way.add(new Vec3(place[0], DECK, place[1]));
		one.walk(way, 1.2F, (float) place[2], then);
	}

	private static void stands(Actor one, int place) {
		one.radius = 0.0F;
		one.remember("along", ABOARD + place);
		one.remember("deck", 1.0);

		if (one.held.isEmpty()) {
			one.act(place % 2 == 0 ? "lookout" : "crossed");
		}
	}

	/** She has made up her mind. */
	public static void goes(VoyageSession s) {
		Actor tilde = s.actor("m7.tilde");

		if (tilde == null) {
			return;
		}

		s.dismiss("m7.case");

		if (s.has("m7.hat")) {
			s.dismiss("m7.hat");
		}

		tilde.at(TILDE.step(0.0, 0.0, 0.7));
		tilde.pose(Actor.Pose.STAND).act("").hold("suitcase");
		s.walk(tilde, new Where(Where.PLANET, PLANK.add(-2.6, 0.0, 0.0), -90.0F), 1.0, () -> climbs(tilde, HERS, () -> tilde.remember("deck", 1.0)));
	}
}
