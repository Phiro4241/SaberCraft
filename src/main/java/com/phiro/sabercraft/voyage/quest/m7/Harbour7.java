package com.phiro.sabercraft.voyage.quest.m7;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Battle;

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
	/** So far from the plank somebody joins the row, and what is noted for those who are on their way to it or aboard. */
	private static final double LAST = 19.0;
	private static final double AWAY = 99.0;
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
		}

		if (!s.has("m7.hat")) {
			thing(s, "m7.hat", "hat", hat());
		}

		for (int i = 0; i < 7; i++) {
			next(s, i, true);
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

	/** One more of them in the row; the row starts at the plaza. */
	private static void next(VoyageSession s, int number, boolean there) {
		String key = "m7.folk." + number;
		int look = Math.floorMod(number * 3 + s.add("tmp.folk", 1), FOLK.length);
		double along = there ? number * 1.9 : LAST;
		Vec3 from = row(along);
		Actor one = s.cast(key, FOLK[look], new Where(Where.PLANET, from, ahead(along)));
		one.name = "";
		one.attentive = false;
		one.act("").hold(look % 3 == 0 ? "sack" : look % 3 == 1 ? "basket" : "");
		one.remember("along", along);
	}

	/**
	 * One more joins the row, and nobody sees where they come from: from the corner of the quay, or out of the
	 * harbour office. As long as the player has all of that before them nobody comes, see {@link #moves}.
	 */
	private static void joins(VoyageSession s, int number) {
		double[] corners = {LAST, 25.4};

		for (double along : corners) {
			if (!Battle.pictured(s, row(along))) {
				next(s, number, false);
				Actor one = s.actor("m7.folk." + number);

				if (one != null && along > LAST) {
					one.at(new Where(Where.PLANET, row(along), ahead(along)));
					one.walk(List.of(row(along), row((along + LAST) * 0.5), row(LAST)), 1.3F, ahead(LAST), null);
				}

				return;
			}
		}

		Where office = Where.of("town.harbour.guest");

		if (!Battle.pictured(s, office.at())) {
			next(s, number, false);
			Actor one = s.actor("m7.folk." + number);

			if (one != null) {
				one.at(office);
				one.remember("along", AWAY);
				s.walk(one, new Where(Where.PLANET, row(LAST), ahead(LAST)), 1.4, () -> one.remember("along", LAST));
			}
		}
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
		int first = -1;
		double least = 99.0;

		for (int i = 0; i < 7; i++) {
			Actor one = s.actor("m7.folk." + i);

			if (one != null && !one.walking() && one.memory("along") < least) {
				least = one.memory("along");
				first = i;
			}
		}

		for (int i = 0; i < 7; i++) {
			Actor one = s.actor("m7.folk." + i);

			if (one == null) {
				joins(s, i);
				continue;
			}

			if (one.memory("along") >= AWAY) {
				continue;
			}

			if (i == first && least < 0.6) {
				// (Somebody new takes the place the next time: at once it would be the same one in two places.)
				aboard(s, one);
			} else {
				double was = one.memory("along");
				double along = Math.max(0.0, was - 1.9);
				one.remember("along", along);
				List<Vec3> way = new ArrayList<>();

				for (double back = was; back > along; back -= 0.6) {
					way.add(row(back));
				}

				way.add(row(along));
				one.walk(way, 1.1F, ahead(along), null);
			}
		}
	}

	/** Up the plank and in at the hatch. */
	static void aboard(VoyageSession s, Actor one) {
		one.remember("along", AWAY);
		one.walk(List.of(one.pos(), PLANK.add(-2.0, 0.0, 0.0), PLANK.add(1.4, 1.5, 0.0), PLANK.add(2.8, 1.7, 0.0)), 1.2F, -90.0F, () -> s.remove(one));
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
		s.walk(tilde, new Where(Where.PLANET, PLANK.add(-2.6, 0.0, 0.0), -90.0F), 1.0, () -> aboard(s, tilde));
	}
}
