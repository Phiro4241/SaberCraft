package com.phiro.sabercraft.voyage.quest.m6;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the lamp at the berth: whether it burns is up to whoever has the oil. */
public final class Lamp {
	/** The lamp; where she stands beside the small suitcase; where one stands who lights it. */
	static final Where LAMP = Where.map(356.5, 84.0, 359.5, -90.0F);
	static final Where EDGE = Where.map(356.3, 84.0, 362.3, -95.0F);
	static final Where HAND = Where.map(355.75, 84.0, 359.65, -100.0F);

	private Lamp() {
	}

	public static Actor wenna(VoyageSession s) {
		Actor wenna = s.cast("wenna", EDGE);
		wenna.attentive = false;
		wenna.pose(Actor.Pose.STAND).act("");
		return wenna;
	}

	public static void enter(VoyageSession s) {
		// (Nothing is decided before it is over.)
		s.unset("c2.lamp.lit");
		s.show("oldquay.lamp.lit", false);
		s.show("town.quay.lamp.lit", false);

		if (s.has("m6.flask")) {
			wenna(s);
			offers(s);
			return;
		}

		Actor wenna = s.cast("wenna", Where.map(346.4, 84.0, 361.8, -90.0F));
		wenna.attentive = false;
		wenna.pose(Actor.Pose.STAND).act("").hold("cane");
		s.walk(wenna, EDGE, 1.3, () -> wenna.act("listen"));
	}

	/** Two things one can do; neither is the right one. */
	public static void offers(VoyageSession s) {
		s.spot("m6.light", LAMP.plus(0.0, 1.5, 0.0).at()).text("m6.light").radius(0.8F).reach(3.0F).hold(30).then(x -> {
			quiet(x);
			x.set("c2.lamp.lit");
			x.film("m6.lit", y -> y.talk("m6.lamp.lit", () -> over(y), "wenna"));
		});
		s.spot("m6.leave", Where.map(356.5, 84.5, 360.9, 0.0F).at()).text("m6.leave").radius(0.6F).reach(3.0F).hold(30).then(x -> {
			quiet(x);
			x.film("m6.dark", y -> y.talk("m6.lamp.dark", () -> over(y), "wenna"));
		});
	}

	private static void quiet(VoyageSession s) {
		s.unspot("m6.light");
		s.unspot("m6.leave");
	}

	/** Far out, over the fog: a red light, and somebody who holds it. */
	static void red(VoyageSession s) {
		Actor he = s.cast("m6.red", "jorin", Where.map(405.0, 81.9, 375.8, 74.0F));
		he.attentive = false;
		he.name = "";
		he.hold("ringsaber");
	}

	public static void gone(VoyageSession s) {
		if (s.actor("m6.red") != null) {
			s.dismiss("m6.red");
			s.sound("voyage.lamp_out", null, 0.25F, 0.6F);
		}
	}

	private static void over(VoyageSession s) {
		gone(s);
		s.after(50, () -> s.next("m6", "lamp"));
	}

	/** Afterwards: she stays, and somebody who was not asked to stays with her. */
	public static void late(VoyageSession s) {
		Actor wenna = wenna(s);
		wenna.act(s.has("c2.lamp.lit") ? "warm" : "").attentive = true;
		com.phiro.sabercraft.voyage.Companions.stay(s, "m31", Where.map(353.6, 84.0, 363.4, -70.0F));
		com.phiro.sabercraft.voyage.Companions.fights(s, "m31", false);

		if (!s.has("m6.m31.home")) {
			s.set("m6.m31.home");
			s.after(60, () -> s.bark("m31", "m6.lamp.m31"));
		}
	}

	/** It burns: here, and up in the town, where one sees it from everywhere. */
	static void burns(VoyageSession s) {
		s.show("oldquay.lamp.lit", true);
		s.sound("voyage.lamp_on", LAMP.at(), 1.2F, 0.9F);
		s.effect("lampflare", LAMP.plus(0.0, 3.2, 0.0).at(), 0.8);
	}

	/** The great one in the town comes on by itself; and somebody far out in the fog still knows how. */
	public static void whistles(VoyageSession s) {
		s.show("town.quay.lamp.lit", true);
		s.sound("voyage.lamp_on", null, 0.6F, 0.5F);
		s.after(56, () -> s.sound("voyage.whistle_song", s.pos().add(16.0, 4.0, 5.0), 1.6F, 0.62F));
	}

	public static void whistlesBack(VoyageSession s) {
		s.sound("voyage.whistle_song", null, 1.0F, 0.86F);
	}
}
