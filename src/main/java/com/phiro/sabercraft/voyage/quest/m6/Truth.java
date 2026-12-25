package com.phiro.sabercraft.voyage.quest.m6;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Sit;

/**
 * Phase 34: what is said on the stairs. In parts, and between them nobody says anything for a while.
 *
 * <p>{@code m6.truth.at}: how many parts are over (a stage begun again goes on there).
 */
public final class Truth {
	/** The second step of the upper flight: she looks at the wall opposite. */
	private static final Where STEP = Where.map(288.45, 91.04, 359.8, 0.0F);
	private static final Where BESIDE = Where.map(287.5, 91.5, 359.8, 0.0F);
	/** Where one stands who listens. */
	public static final Where BEFORE = Where.map(290.4, 90.0, 361.2, 115.0F);
	private static final Where FRAME = Where.map(296.7, 90.0, 358.0, -115.0F);
	private static final String[] PARTS = {"m6.wenna", "m6.wenna.who", "m6.wenna.night", "m6.wenna.back", "m6.wenna.us", "m6.wenna.choice", "m6.wenna.him"};
	/** How long it is quiet after a part. */
	private static final int[] QUIET = {30, 50, 70, 90, 70, 110, 1};

	private Truth() {
	}

	public static Actor wenna(VoyageSession s) {
		Actor wenna = s.cast("wenna", STEP).pose(Actor.Pose.SIT).hold("mug");
		wenna.attentive = false;
		wenna.act("");
		return wenna;
	}

	public static void enter(VoyageSession s) {
		s.set("m6.wennas.cup");
		s.dismiss("m6.cup");
		wenna(s);

		if (s.has("c2.ilyra.silent") && s.count("m6.truth.at") > 5) {
			s.after(3, () -> Sit.down(s, BESIDE));
		}
	}

	public static void tick(VoyageSession s) {
		Actor wenna = s.actor("wenna");
		int part = s.count("m6.truth.at");

		if (wenna == null || part >= PARTS.length || s.has("tmp.says") || wenna.walking()) {
			return;
		}

		double far = s.pos().distanceTo(wenna.pos());

		if (part == 0) {
			// The first sentence one hears from behind.
			if (far < 11.0) {
				says(s, part, 22);
			}
		} else if (far < 5.4) {
			says(s, part, QUIET[part - 1]);
		}
	}

	private static void says(VoyageSession s, int part, int quiet) {
		s.set("tmp.says");

		if (part > 1) {
			s.music("music.voyage_truth");
		}

		s.after(quiet, () -> {
			Actor wenna = s.actor("wenna");

			if (part > 0 && wenna != null && s.pos().distanceTo(wenna.pos()) > 7.0) {
				// (Gone off in the silence: she waits.)
				s.unset("tmp.says");
				return;
			}

			s.talk(PARTS[part], () -> over(s, part), "wenna");
		});
	}

	private static void over(VoyageSession s, int part) {
		s.count("m6.truth.at", part + 1);
		s.unset("tmp.says");
		Actor wenna = s.actor("wenna");

		if (wenna == null) {
			return;
		}

		wenna.act("");

		if (part == 0) {
			// Back to her step.
			s.walk(wenna, Where.map(288.3, 90.0, 361.4, 90.0F), 1.5, () -> wenna(s));
		} else if (part == 5 && s.has("c2.ilyra.forgive")) {
			wenna.act("serve");
		} else if (part == PARTS.length - 1) {
			Sit.up(s);
			s.next("m6", "stairs");
		}
	}

	/** She gets up, goes across the landing as if she could see it, and finds the lowest notch. */
	public static void reaches(VoyageSession s) {
		Actor wenna = s.actor("wenna");

		if (wenna != null) {
			wenna.at(Where.map(288.4, 90.0, 361.3, -90.0F));
			wenna.pose(Actor.Pose.STAND).hold("");
			s.walk(wenna, FRAME, 1.9, () -> wenna.act("touch"));
		}
	}

	/** One sits down beside her. */
	public static void beside(VoyageSession s) {
		if (!Sit.sits(s)) {
			Sit.down(s, BESIDE);
			s.sound("voyage.house_creak", null, 0.5F, 1.2F);
		}
	}

	/** She gets up from the step. */
	public static void rises(VoyageSession s) {
		Actor wenna = s.actor("wenna");

		if (wenna != null) {
			wenna.at(Where.map(288.4, 90.0, 361.4, -60.0F));
			wenna.pose(Actor.Pose.STAND).hold("").act("");
		}

		if (Sit.sits(s)) {
			Sit.up(s, BEFORE);
		}
	}
}
