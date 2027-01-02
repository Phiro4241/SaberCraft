package com.phiro.sabercraft.voyage.quest.m9;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.area.dusk.DuskShaft;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the hatch over the reactor, as it is opened: a lever, eight segments that go back under their ring, a pipe that runs down through the great hall.
 * What stands there before and afterwards is part of the land ({@link DuskShaft}); in between its moving parts are drawn by themselves, in the same shape.
 * {@link #open} is how it is for whoever comes later, whether they saw it or not.
 */
final class Shaft {
	private static final String HATCH = "dusk.hatch";
	private static final String MOVES = "dusk.hatch.moves";
	private static final String PIPE = "dusk.pipe.moves";
	private static final String LOOK = "dusk_move:";
	private static final Vec3 TOP = new Vec3(Dusk.X, 158.0, Dusk.Z);
	private static final Vec3 HALL = new Vec3(Dusk.X, 140.0, Dusk.Z);
	static final Vec3 LEVER = new Vec3(DuskShaft.LEVER_X, 158.0, DuskShaft.LEVER_Z);
	/** How long the segments and the pipe are on their way. */
	static final int OPENS = 30;
	static final int FALLS = 38;

	private Shaft() {
	}

	/** One moving part; what it does is in its progress. */
	private static Actor part(VoyageSession s, String name, String what, Vec3 at) {
		Actor part = s.cast("m9.shaft." + name, LOOK + what, new Where(Where.PLANET, at, 0.0F));
		part.radius = 0.0F;
		part.attentive = false;
		return part;
	}

	/** Its progress goes from 0 to 1 between these ticks from now, slow at both ends. */
	private static void runs(VoyageSession s, Actor part, int from, int to) {
		part.progress = 0.0F;

		for (int i = from; i <= to; i++) {
			float x = (i - from) / (float) Math.max(1, to - from);
			float k = x * x * x * (x * (x * 6.0F - 15.0F) + 10.0F);
			s.after(i, () -> part.progress = k);
		}
	}

	// --- The stand -----------------------------------------------------------------------------------

	/** The claws that hold the core let go of it, between these ticks. */
	static void claws(VoyageSession s, int from, int to) {
		Vec3 at = new Vec3(Dusk.X, 158.0, Dusk.Z - 7.4);
		runs(s, part(s, "claws", "claws", at), from, to);
		s.showNow("dusk.core.loose", true);
		s.after(from, () -> s.sound("story.latch", at.add(0.0, 1.0, 0.0), 0.9F, 0.8F));
		s.after(to, () -> s.sound("story.latch", at.add(0.0, 1.0, 0.0), 0.7F, 1.3F));
	}

	// --- The hatch -----------------------------------------------------------------------------------

	/** The lever goes over, in two notches, as the hand does that pulls it (the gesture pulllever, begun {@code from} ticks before the first). */
	static void lever(VoyageSession s, int from) {
		Actor lever = part(s, "lever", "lever", LEVER);
		lever.progress = 0.0F;

		for (int i = 0; i <= 10; i++) {
			float x = Math.min(1.0F, i / 4.4F);
			float y = Math.clamp((i - 4.4F) / 4.6F, 0.0F, 1.0F);
			float k = 0.5F * ease(x) + 0.5F * ease(y);
			s.after(from + i, () -> lever.progress = k);
		}

		s.after(from + 9, () -> {
			s.sound("story.latch", LEVER.add(0.0, 1.0, 0.0), 1.2F, 0.6F);
			s.sound("voyage.door_heavy", TOP, 0.9F, 1.3F);
		});
	}

	private static float ease(float x) {
		return x * x * x * (x * (x * 6.0F - 15.0F) + 10.0F);
	}

	/** (Before the lever is touched.) Its moving parts are drawn by themselves from now on. */
	static void ready(VoyageSession s) {
		part(s, "top", "segments", TOP).progress = 0.0F;
		part(s, "lever", "lever", LEVER).progress = 0.0F;
		s.showNow(MOVES, true);
	}

	/** The segments go back under their ring. */
	static void opens(VoyageSession s) {
		runs(s, part(s, "top", "segments", TOP), 2, OPENS);
		s.sound("voyage.door_imp", TOP, 1.4F, 0.6F);
		s.sound("voyage.steam", TOP, 1.0F, 0.8F);
		s.effect("steam", TOP.add(0.0, 0.1, 0.0), 1.2);
		s.after(OPENS, () -> s.sound("voyage.door_heavy", TOP, 1.1F, 0.8F));
	}

	// --- The pipe ------------------------------------------------------------------------------------

	/** Seen from the hall: the lower hatch opens over the fire, and the pipe comes down piece by piece until it locks over it. */
	static void falls(VoyageSession s) {
		burns(s);
		Actor hall = part(s, "hall", "segments", HALL);
		runs(s, hall, 1, 20);
		s.showNow(PIPE, true);
		s.sound("voyage.door_imp", HALL, 1.3F, 0.7F);

		for (int n = 0; n < DuskShaft.PIPE.length; n++) {
			double way = DuskShaft.WAITS - DuskShaft.PIPE[n];
			Actor piece = part(s, "pipe." + n, "pipe:" + n, new Vec3(Dusk.X, DuskShaft.WAITS, Dusk.Z));

			if (way <= 0.0) {
				continue;
			}

			// They hang on each other: each stops when the one above it is out.
			for (int i = 1; i <= FALLS; i++) {
				double x = i / (double) FALLS;
				double gone = 16.0 * x * x * (1.9 - 0.9 * x);
				double y = DuskShaft.WAITS - Math.min(way, gone);
				s.after(8 + i, () -> piece.at(new Where(Where.PLANET, new Vec3(Dusk.X, y, Dusk.Z), 0.0F)));
			}
		}

		s.after(8, () -> s.sound("voyage.winch", new Vec3(Dusk.X, 150.0, Dusk.Z), 1.5F, 0.8F));

		for (int n = 1; n < DuskShaft.PIPE.length - 1; n++) {
			double at = Math.sqrt((DuskShaft.WAITS - DuskShaft.PIPE[n]) / 16.0) * 0.83;
			s.after(8 + (int) (at * FALLS), () -> s.sound("story.latch", new Vec3(Dusk.X, 148.0, Dusk.Z), 1.4F, 0.6F));
		}

		s.after(8 + FALLS, () -> {
			s.sound("voyage.door_heavy", HALL, 1.6F, 0.6F);
			s.effect("dust", HALL.add(0.0, 0.2, 0.0), 2.2);
			s.effect("steam", HALL.add(0.0, 0.4, 0.0), 2.0);
			s.shake(0.5, 12);
		});
	}

	/** What is left of the keeper lies beside the middle of the hall, not under what comes down there. */
	static void clears(VoyageSession s) {
		Actor warden = s.actor("warden");

		if (warden == null || warden.brain != null) {
			return;
		}

		double dx = warden.x - Dusk.X;
		double dz = warden.z - Dusk.Z;
		double far = Math.hypot(dx, dz);

		if (far < 4.6) {
			double to = far < 0.2 ? 0.0 : 4.6 / far;
			warden.at(new Where(Where.PLANET, far < 0.2 ? new Vec3(Dusk.X + 4.4, warden.y, Dusk.Z + 1.4) : new Vec3(Dusk.X + dx * to, warden.y, Dusk.Z + dz * to), warden.yaw));
		}
	}

	/** The reactor's column has no node left and nothing that cools it: it burns. */
	static void burns(VoyageSession s) {
		Nodes.burning(s);
	}

	/** The hatch stands open, the pipe is down, the stand is empty; nothing of it moves any more. */
	static void open(VoyageSession s) {
		s.show(HATCH, true);
		s.show("dusk.core.gone", true);
		s.showNow(MOVES, false);
		s.showNow(PIPE, false);
		s.showNow("dusk.core.loose", false);
		still(s);
		clears(s);
		burns(s);
	}

	private static void still(VoyageSession s) {
		for (String name : new String[] {"claws", "lever", "top", "hall", "pipe.0", "pipe.1", "pipe.2", "pipe.3", "pipe.4"}) {
			s.dismiss("m9.shaft." + name);
		}
	}

	/** Whoever steps into it. */
	static boolean fell(VoyageSession s) {
		Vec3 me = s.pos();

		if (me.y < 156.4 && me.y > 120.0 && Math.hypot(me.x - Dusk.X, me.z - Dusk.Z) < 2.3) {
			s.fail("fail.m9.shaft");
			return true;
		}

		return false;
	}
}
