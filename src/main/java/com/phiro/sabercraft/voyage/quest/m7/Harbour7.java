package com.phiro.sabercraft.voyage.quest.m7;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: three old boats at the quay that no water has come to for twenty-two years, and those who go aboard. */
public final class Harbour7 {
	/** Where they hang beside the quay (the middle of each, its feet), and the ends of their gangways. */
	static final double[][] BOATS = {{358.0, 82.4, 283.0}, {358.0, 82.4, 247.0}, {376.0, 82.8, 264.0}};
	/** The one everybody goes aboard of. */
	private static final Vec3 PLANK = new Vec3(351.4, 86.0, 275.0);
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
		s.cast("sefa", Where.map(346.6, 86.0, 270.8, 60.0F)).pose(Actor.Pose.STAND).act("write").hold("book");
		s.cast("dax", Where.map(349.0, 86.0, 279.6, -90.0F)).pose(Actor.Pose.STAND).act("repair").hold("wrench");
		s.cast("mira", "town.bastion.seat").pose(Actor.Pose.SIT).act("write").hold("letter");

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
		double along = there ? number * 1.9 : 14.5;
		Vec3 from = row(along);
		Actor one = s.cast(key, FOLK[look], new Where(Where.PLANET, from, -90.0F));
		one.name = "";
		one.attentive = false;
		one.act("").hold(look % 3 == 0 ? "sack" : look % 3 == 1 ? "basket" : "");
		one.remember("along", along);
	}

	/** The row: from the plank back along the quay. */
	private static Vec3 row(double along) {
		return along < 3.2 ? new Vec3(350.0 - along, 86.0, 275.0) : new Vec3(346.8 - (along - 3.2) * 0.35, 86.0, 275.0 + (along - 3.2) * 0.9);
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
				continue;
			}

			int number = i;

			if (i == first && least < 0.6) {
				aboard(s, one, () -> next(s, number, false));
			} else {
				double along = Math.max(0.0, one.memory("along") - 1.9);
				one.remember("along", along);
				one.walk(List.of(one.pos(), row(along)), 1.1F, along < 3.2 ? -90.0F : 160.0F, null);
			}
		}
	}

	/** Up the plank and in at the hatch. */
	static void aboard(VoyageSession s, Actor one, @Nullable Runnable then) {
		one.remember("along", 99.0);
		one.walk(List.of(one.pos(), PLANK, PLANK.add(3.0, 1.5, 0.0), PLANK.add(4.4, 1.7, 0.0)), 1.2F, -90.0F, () -> {
			s.remove(one);

			if (then != null) {
				then.run();
			}
		});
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
		tilde.pose(Actor.Pose.STAND).act("").hold("sack");
		s.walk(tilde, new Where(Where.PLANET, PLANK.add(-1.4, 0.0, 0.0), -90.0F), 1.0, () -> aboard(s, tilde, null));
	}
}
