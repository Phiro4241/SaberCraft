package com.phiro.sabercraft.voyage.quest.m6;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: how to land. Out through the hole in the roof, over the lane, over two more roofs, down to the quay.
 * Whoever falls stands where they jumped from, twice; after that they may as well walk.
 */
public final class Roofs {
	/** Under the hole; the edge of the roof above it. */
	public static final Where HOLE = Where.map(293.2, 98.0, 364.5, -90.0F);
	private static final Vec3 OUT = new Vec3(296.4, 102.0, 364.5);
	private static final Where TOP = Where.map(296.6, 102.0, 364.5, -90.0F);
	private static final Vec3 LAMPMAKER = new Vec3(316.6, 92.1, 362.5);
	private static final Vec3 OFFICE = new Vec3(328.4, 88.1, 363.4);
	private static final Vec3 QUAY = new Vec3(339.0, 84.1, 361.6);
	private static final Where TEACHER = Where.map(295.4, 98.0, 361.9, 150.0F);

	private Roofs() {
	}

	// --- Under the roof ------------------------------------------------------------------------------------------------------

	public static void attic(VoyageSession s) {
		s.set("skill.leap");
		Force.ledge(s, OUT);
		Actor wenna = s.actor("wenna");

		if (wenna == null || s.restored()) {
			waits(s);
			return;
		}

		// She goes ahead; she has never needed a light for it.
		wenna.pose(Actor.Pose.STAND).hold("").act("");
		wenna.at(Where.map(290.2, 90.0, 361.3, 90.0F));
		s.after(20, () -> s.walk(wenna, Where.map(288.0, 94.0, 356.0, 0.0F), 1.9, () -> s.walk(wenna, Where.map(293.6, 94.0, 354.2, 0.0F), 1.9, () -> s.walk(wenna, TEACHER, 1.9, () -> wenna.act("")))));
		s.after(420, () -> {
			if (wenna.y < 97.5) {
				waits(s);
			}
		});
	}

	private static void waits(VoyageSession s) {
		Actor wenna = s.cast("wenna", TEACHER);
		wenna.stop();
		wenna.at(TEACHER);
		wenna.pose(Actor.Pose.STAND).hold("").act("");
	}

	public static void learns(VoyageSession s) {
		Actor wenna = s.actor("wenna");
		Vec3 at = s.pos();

		if (!s.has("m6.leap.told") && at.y > 97.5 && s.near(TEACHER.at(), 5.0)) {
			s.set("m6.leap.told");

			if (wenna != null) {
				if (wenna.y < 97.5) {
					waits(s);
				}

				wenna.act("point");
			}

			s.bark("wenna", "m6.leap.1");
			s.after(110, () -> {
				s.bark("wenna", "m6.leap.2");

				if (s.actor("wenna") != null) {
					s.actor("wenna").act("");
				}
			});
		}

		if (at.y > 101.2 && s.player().onGround()) {
			s.bark("wenna", "m6.leap.3");
			s.next("m6", "leap");
		}
	}

	// --- Over it ------------------------------------------------------------------------------------------------------------------

	public static void enter(VoyageSession s) {
		s.set("skill.leap");
		Force.ledge(s, OUT);
		Force.ledge(s, LAMPMAKER);
		Force.ledge(s, OFFICE);
		Force.ledge(s, QUAY);
		// The droid stands in the lane and looks up.
		Actor droid = s.actor("m31");

		if (droid != null) {
			droid.brain = null;
			droid.stop();
			droid.at(Where.map(311.0, 84.0, 356.6, 0.0F));
			droid.attentive = true;
		}

		Actor wenna = s.actor("wenna");

		if (wenna != null) {
			s.after(60, () -> s.dismiss("wenna"));
		}
	}

	public static void tick(VoyageSession s) {
		Vec3 at = s.pos();
		boolean stands = s.player().onGround();

		if (stands && at.y > 97.0) {
			s.count("tmp.roof", 1);
		} else if (stands && at.y > 87.7 && at.x > 325.0) {
			s.count("tmp.roof", 3);
		} else if (stands && at.y > 88.4 && at.x > 314.0) {
			s.count("tmp.roof", 2);
		}

		if (s.count("tmp.roof") == 1 && at.x > 301.0 && !s.has("m6.roofs.said")) {
			s.set("m6.roofs.said");
			s.bark("m31", "m6.roofs.1");
			s.after(110, () -> s.bark("m31", "m6.roofs.2"));
		}

		boolean quay = at.x > 334.0;

		if (stands && at.y < 86.5 && !quay && s.count("tmp.roof") > 0 && !s.has("tmp.walks") && !s.has("tmp.falls")) {
			falls(s);
		}
	}

	private static void falls(VoyageSession s) {
		if (s.add("help.m6.roofs", 1) > 2) {
			s.set("tmp.walks");
			s.after(20, () -> s.radio("wenna", "m6.leap.5"));
			return;
		}

		s.set("tmp.falls");
		s.sound("voyage.breath", null, 1.0F, 1.0F);
		s.shake(0.5, 8);
		Where back = switch (s.count("tmp.roof")) {
			case 2 -> Where.map(317.4, 92.0, 361.0, -100.0F);
			case 3 -> Where.map(328.2, 88.0, 363.4, -80.0F);
			default -> Where.map(306.6, 99.6, 366.4, -70.0F);
		};
		s.after(14, () -> s.fade(8, 8, 12, ""));
		s.after(24, () -> {
			s.tp(back);
			s.unset("tmp.falls");
			s.radio("wenna", "m6.leap.4");
		});
	}

	/** The next edge one is to land on. */
	public static Vec3 next(VoyageSession s) {
		return s.has("tmp.walks") ? QUAY : switch (s.count("tmp.roof")) {
			case 2 -> OFFICE;
			case 3 -> QUAY;
			default -> LAMPMAKER;
		};
	}

	public static boolean over(VoyageSession s) {
		return s.pos().x > 336.0 && s.pos().z > 356.0 && s.pos().z < 368.0 && s.player().onGround();
	}

	/** Back to the first of the roofs (a stage begun again). */
	public static Where top() {
		return TOP;
	}
}
