package com.phiro.sabercraft.voyage.quest;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: has the player sit down on something (a bench, a step, the edge of the quay) until they get up again. */
public final class Sit {
	/** Which way they sit (degrees + 1000), 0: they do not. Told to the client; gone when one is put back. */
	public static final String COUNT = "tmp.sit";
	/** What their body does as one sees it from outside, in a film: 0 nothing, 1 an arm stretched out, 2 hanging by one hand. */
	public static final String GESTURE = "tmp.gesture";

	/** From here on a gesture is one of the fists (a film's): held up, */
	public static final int FISTS = 10;
	/** a blow (it lands {@link #PUNCH_LANDS} ticks later), */
	public static final int PUNCH = 11;
	/** or the player is thrown back. */
	public static final int THROWN = 12;
	public static final int PUNCH_LANDS = 8;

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

	/** They hold out an arm (1), hang by one hand (2), fight with their fists ({@link #FISTS} and what follows), or no more (0). */
	public static void gesture(VoyageSession s, int gesture) {
		s.count(GESTURE, gesture);
	}

	public static boolean sits(VoyageSession s) {
		return s.count(COUNT) != 0;
	}
}
