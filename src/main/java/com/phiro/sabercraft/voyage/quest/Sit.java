package com.phiro.sabercraft.voyage.quest;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: has the player sit down on something (a bench, a step, the edge of the quay) until they get up again. */
public final class Sit {
	/** Which way they sit (degrees + 1000), 0: they do not. Told to the client; gone when one is put back. */
	public static final String COUNT = "tmp.sit";

	private Sit() {
	}

	/** They sit there: {@code where} is on top of what they sit on, its yaw the way they look. */
	public static void down(VoyageSession s, Where where) {
		s.tp(where);
		s.count(COUNT, 1000 + Math.round(Mth.wrapDegrees(where.yaw())));
	}

	public static void up(VoyageSession s) {
		s.count(COUNT, 0);
	}

	/** They get up and stand there. */
	public static void up(VoyageSession s, Where where) {
		up(s);
		s.tp(where);
	}

	public static boolean sits(VoyageSession s) {
		return s.count(COUNT) != 0;
	}
}
