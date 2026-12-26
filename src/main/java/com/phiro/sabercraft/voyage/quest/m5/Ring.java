package com.phiro.sabercraft.voyage.quest.m5;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Sit;

/**
 * Phase 34: the talk in the ring of stones. It is told in parts with silence between them; in that
 * silence, and at some of the answers, one can strike. That costs the blade, not the talk.
 *
 * <p>{@code m5.ring}: how many parts are over (a stage begun again goes on there).
 */
public final class Ring {
	public static final Where SEAT = Where.map(690.5, 16.0, 377.8, 0.0F);
	public static final Where BESIDE = Where.map(689.2, 16.5, 377.4, 0.0F);
	public static final Where BEFORE = Where.map(688.8, 16.0, 373.4, -30.0F);
	/** Whoever would rather stand has gone round him by the time he takes the helmet off. */
	static final Where FACING = Where.map(688.9, 16.0, 380.0, -144.0F);
	/** Where the blade lies then. */
	static final Vec3 LIES = new Vec3(689.75, 16.5, 376.5);
	private static final String[] PARTS = {"m5.ring", "m5.ring.lamps", "m5.ring.sit", "m5.ring.song", "m5.ring.face", "m5.ring.list", "m5.ring.tea"};
	/** How long nobody says anything after a part. */
	private static final int[] QUIET = {46, 60, 54, 40, 60, 66, 40};

	private Ring() {
	}

	/** He sits there with his back to whoever comes. */
	public static Actor jorin(VoyageSession s, boolean bare) {
		Actor jorin = s.cast("jorin", bare ? "jorin:bare" : "jorin", SEAT);
		jorin.pose(Actor.Pose.SIT).hold(bare ? "helm" : "").act("");
		jorin.attentive = false;
		jorin.safe = true;
		return jorin;
	}

	public static void enter(VoyageSession s) {
		s.show("choir.awake", false);
		s.show("choir.lamp", true);
		boolean bare = s.count("m5.ring") >= 4;
		jorin(s, bare);

		if (bare) {
			s.music("music.voyage_choir");
		}

		if (s.has("c2.jorin.fought")) {
			s.set("tmp.unarmed");
			Kit.fit(s);
			blade(s);
		}

		if (s.has("c2.jorin.sat") && s.count("m5.ring") > 2) {
			s.after(4, () -> Sit.down(s, BESIDE));
		}

		if (s.count("m5.ring") >= PARTS.length) {
			// (Everything is said: left just before it shook.)
			s.after(50, () -> s.next("m5", "ring"));
		}

		if (!s.has("m5.ring.seen")) {
			s.set("m5.ring.seen");
			s.film("m5.ring", null);
		}
	}

	public static void tick(VoyageSession s) {
		Actor jorin = s.actor("jorin");

		if (jorin == null || s.count("m5.ring") >= PARTS.length) {
			return;
		}

		int part = s.count("m5.ring");
		double far = s.pos().distanceTo(jorin.pos());
		hums(s, jorin, part, far);

		if (!s.has("c2.jorin.fought") && part < 6 && far < 4.8 && s.player().swinging && Kit.drawn(s)) {
			disarm(s, part);
			return;
		}

		// (The silence after a part begins when it is over, films and all. Nothing is ever asked for later,
		// or a quick listener would hear a part twice.)
		if (s.talking() || s.filming() || s.has("tmp.hands")) {
			s.timer("m5.quiet", part == 0 ? 1 : QUIET[part - 1]);
			glances(s, jorin, part);
			return;
		}

		if (far <= (part == 0 ? 7.2 : 9.0) && !s.timer("m5.quiet")) {
			asks(s);
		}
	}

	/** While they sit side by side he looks out into the ring; now and then, and more often without the helmet, at the player. */
	private static void glances(VoyageSession s, Actor jorin, int part) {
		if (part < 2 || !s.talking()) {
			return;
		}

		long beat = s.time() / 56;

		if (part >= 4 ? beat % 3 != 0 : beat % 4 == 0) {
			jorin.lookAt(s.eye(), 5.0F, false);
		} else {
			jorin.lookAhead(4.0F);
		}
	}

	/** One hears him long before one sees him; between the parts he goes on with it, softly. */
	private static void hums(VoyageSession s, Actor jorin, int part, double far) {
		if (part == 0) {
			if (!s.timer("m5.hum")) {
				s.timer("m5.hum", 230);
				s.sound("voyage.lullaby_hum", jorin.eye(), far > 20.0 ? 2.0F : 1.2F, 0.72F);
				jorin.act("hum");
			}
		}
	}

	private static void asks(VoyageSession s) {
		int part = s.count("m5.ring");

		if (part >= PARTS.length || s.failing()) {
			return;
		}

		Actor jorin = s.actor("jorin");

		if (jorin != null && !jorin.act.isEmpty()) {
			jorin.act("");
		}

		s.talk(PARTS[part], () -> over(s, part), "jorin");
	}

	/** That part is over. */
	private static void over(VoyageSession s, int part) {
		s.count("m5.ring", part + 1);
		s.unset("tmp.hands");
		s.timer("m5.quiet", QUIET[part]);
		Actor jorin = s.actor("jorin");

		if (part == 3) {
			// He takes off what hides him.
			s.after(30, () -> s.film("m5.face", x -> x.music("music.voyage_choir")));
		} else if (part == 1 && jorin != null) {
			// A pebble over the edge; one hears nothing.
			s.after(16, () -> jorin.act("throw"));
			s.after(40, () -> jorin.act(""));
		} else if (part == 4 && jorin != null) {
			s.after(14, () -> jorin.act("hum"));
			s.after(20, () -> s.sound("voyage.lullaby_hum", jorin.eye(), 0.7F, 0.78F));
			s.after(58, () -> jorin.act(""));
		} else if (part == PARTS.length - 1) {
			if (!s.has("c2.jorin.fought")) {
				s.set("c2.jorin.spoke");
			}

			s.after(50, () -> s.next("m5", "ring"));
		}
	}

	/** They sit down beside him (said in the talk). */
	public static void sits(VoyageSession s) {
		if (!Sit.sits(s)) {
			Sit.down(s, BESIDE);
			s.sound("voyage.cloth_flap", null, 0.4F, 1.2F);
		}
	}

	/** Struck at from within the talk: the part it was asked in is over with it. */
	public static void struck(VoyageSession s) {
		disarm(s, s.count("m5.ring") + 1);
	}

	/** Once more, though there is nothing left to strike with. */
	public static void again(VoyageSession s) {
		int part = s.count("m5.ring");
		s.set("tmp.hands");
		s.after(2, () -> {
			s.player().swing(InteractionHand.MAIN_HAND, true);
			s.sound("voyage.cloth_flap", null, 1.0F, 1.4F);
			s.shake(0.5, 8);
			s.after(12, () -> s.talk("m5.ring.again", () -> over(s, part), "jorin"));
		});
	}

	private static void disarm(VoyageSession s, int next) {
		s.set("c2.jorin.fought");
		s.set("tmp.hands");
		boolean sat = Sit.sits(s);
		Sit.up(s);
		s.film("m5.disarm", x -> {
			x.set("tmp.unarmed");
			Kit.fit(x);
			blade(x);
			jorin(x, x.count("m5.ring") >= 4);
			x.after(14, () -> x.talk("m5.ring.disarmed", () -> {
				if (sat) {
					Sit.down(x, BESIDE);
				}

				x.count("m5.ring", next);
				x.unset("tmp.hands");
			}, "jorin"));
		});
	}

	/** The blade on the stone between them. */
	static void blade(VoyageSession s) {
		Actor hilt = s.cast("m5.blade", "hilt", Where.map(LIES.x, LIES.y, LIES.z, 104.0F));
		hilt.attentive = false;
		hilt.scale = 1.25F;
	}

	/** Out of the hand, over both their heads, to where it lies then. */
	static void flies(VoyageSession s) {
		Vec3 from = s.pos().add(0.0, 1.3, 0.0);
		Actor hilt = s.cast("m5.blade", "hilt:lit", Where.map(from.x, from.y, from.z, 0.0F));
		hilt.attentive = false;
		hilt.ride(Track.from(from.x, from.y, from.z).to(7, (from.x + LIES.x) * 0.5 - 0.6, from.y + 1.7, (from.z + LIES.z) * 0.5).to(7, LIES.x, LIES.y + 0.05, LIES.z), null);

		for (int i = 0; i < 14; i++) {
			int now = i;
			s.after(i, () -> hilt.yaw = now * 61.0F);
		}
	}

	/** It is given back. */
	static void back(VoyageSession s) {
		s.dismiss("m5.blade");
		s.unset("tmp.unarmed");
		Kit.fit(s);
		Kit.hands(s, false);
	}
}
