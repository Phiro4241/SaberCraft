package com.phiro.sabercraft.voyage.quest.m4;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the fort through the field glass: what there is to see ({@link Scout}), and what somebody
 * who knows it says to it. A thing is known once the view has rested on it for a moment. Whoever finds
 * nothing for a while is helped, a little more each time: first which way to turn from where they look
 * just now, then what to look for, then where exactly it is, with a pointer at the rim of the glass.
 */
public final class Watch {
	/** Where one lies with the glass. */
	public static final Where PLACE = Where.map(372.6, 135.0, 85.5, -42.0F);
	/** On the glass: this one is shown the way to. */
	public static final String POINT = "tmp.m4.point.";
	/** Over the hall where they eat; over the box in which the light is made. */
	private static final Vec3 CHIMNEY = new Vec3(416.5, 126.2, 91.0);
	private static final Vec3 VENT = new Vec3(389.4, 110.0, 75.3);
	/** Ticks without anything new until he says something: which way, what, where. */
	private static final int[] PATIENCE = {260, 240, 280};
	/** So long (ticks) one may go on looking when there is enough. */
	private static final int LINGER = 240;
	/** And so long when there is nothing left to be found. */
	private static final int DONE = 70;
	/** So much of what he has to say waits; whoever finds a lot at once does not hear about it long after. */
	private static final int WAITING = 2;

	private Watch() {
	}

	/** What is remembered while one looks. */
	private static final class State {
		/** How long the view has rested on each of them by now. */
		final Map<String, Integer> rest = new HashMap<>();
		/** What he still has to say to what was found. */
		final Deque<String> says = new ArrayDeque<>();
		/** Ticks since something was found or said, how much he has said already, and what about. */
		int idle;
		int level;
		String about = "";
		int enough;
	}

	private static State state(VoyageSession s) {
		return s.data(State.class, State::new);
	}

	/** Who is to be seen down there just now, and where they can be seen: a roll call in the yard, two on the roof over the gate who look the wrong way. */
	private static void people(VoyageSession s) {
		Garrison.court(s);

		for (int i = 0; i < 2; i++) {
			Where there = Where.map(391.8, 118.0, 112.0 + i * 4.2, -90.0F);
			Actor guard = Fights.group(Fights.foe(s, "g.wall." + (i + 1), "storm", there), "wall");
			Fights.guard(Fights.post(guard, there));
		}

		Actor captain = s.cast("stroud", Where.map(412.4, 106.0, 109.4, 90.0F)).act("salute");
		captain.attentive = false;

		for (int i = 0; i < 3; i++) {
			s.cast("w.roll." + i, "storm", Where.map(408.4, 106.0, 108.2 + i * 1.25, -90.0F)).act("salute").attentive = false;
		}
	}

	/** Nobody looks any more: the roll call is over, everybody goes about his business. */
	public static void over(VoyageSession s) {
		s.unset("tmp.glass");

		for (int i = 0; i < 3; i++) {
			s.dismiss("w.roll." + i);
		}

		s.cast("stroud", "fort.yard.boss").act("lookout").attentive = false;
	}

	/** It begins: nothing looked at yet, the glass lies there. */
	public static void begin(VoyageSession s) {
		s.fresh(State.class, State::new);
		people(s);
		lies(s);
	}

	/** It lies there to be taken. */
	private static void lies(VoyageSession s) {
		s.spot("m4.glass", PLACE.at().add(0.0, 0.9, 0.3)).radius(0.9F);
	}

	/** Takes the glass, there where one sees most. */
	public static void take(VoyageSession s) {
		s.unspot("m4.glass");
		// (The step to the edge is not seen: the glass comes up meanwhile.)
		s.fade(4, 3, 7, "");
		s.after(5, () -> {
			// (The first time one begins over the open yard: not in the empty sky, and on nothing yet; after that where one looked last.)
			boolean anew = !s.has("tmp.m4.begun");
			ServerPlayer player = s.player();
			float yaw = anew ? -44.0F : player.getYRot();
			float pitch = anew ? 28.0F : player.getXRot();
			s.tp(PLACE.facing(yaw));
			player.teleportTo(player.level(), player.getX(), player.getY(), player.getZ(), Set.of(), yaw, pitch, true);
			s.set("tmp.glass");
			s.spot("m4.glass.down", s.eye()).radius(3.0F).secret().then(Watch::lower);
			State state = state(s);
			state.idle = 0;
			state.level = 0;

			if (anew) {
				s.set("tmp.m4.begun");
				s.after(16, () -> s.bark("hale", "m4.look.first"));
				s.timer("m4.says", 130);
			}
		});
	}

	/** Put down by the player: if that was too early, he says what is still missing. */
	private static void lower(VoyageSession s) {
		down(s);

		if (!complete(s)) {
			s.after(8, () -> s.bark("hale", ways(s) ? "m4.down.weak" : "m4.down.ways"));
			s.timer("m4.nudge", 420);
		}
	}

	private static void down(VoyageSession s) {
		s.unset("tmp.glass");
		s.unspot("m4.glass.down");
		s.forget(POINT);
		state(s).rest.clear();
		lies(s);
	}

	public static void tick(VoyageSession s) {
		Fights.truce(s, 60);

		if (s.age() % 14 == 3) {
			s.effect("steam", CHIMNEY, 1.6);
		}

		// (It coughs: three puffs, and then for a while nothing.)
		if (s.age() % 70 < 18 && s.age() % 6 == 1) {
			s.effect("steam", VENT, 1.1);
		}

		State state = state(s);

		if (!s.has("tmp.glass")) {
			if (!complete(s) && s.age() > 200 && s.every("m4.nudge", 420)) {
				s.bark("hale", "m4.look.take");
			}

			return;
		}

		looks(s, state);

		if (!s.timer("m4.says")) {
			if (!state.says.isEmpty()) {
				says(s, "m4.saw." + state.says.poll());
			} else if (complete(s)) {
				rests(s, state);
			} else {
				helps(s, state);
			}
		}
	}

	private static void says(VoyageSession s, String key) {
		s.bark("hale", key);
		s.timer("m4.says", com.phiro.sabercraft.voyage.Film.reading(key) + 6);
	}

	/** The view goes over the fort: whatever it rests on long enough is known. */
	private static void looks(VoyageSession s, State state) {
		Scout.Look look = Scout.next(s.local(s.player().getEyePosition()), s.player().getViewVector(1.0F), thing -> s.has(thing.flag()));
		String on = look.on() ? look.thing().id() : "";
		state.rest.replaceAll((id, ticks) -> id.equals(on) ? ticks : ticks - 2);
		state.rest.values().removeIf(ticks -> ticks <= 0);

		if (on.isEmpty() || state.rest.merge(on, 1, Integer::sum) < Scout.REST) {
			return;
		}

		state.rest.remove(on);
		s.set(look.thing().flag());
		s.forget(POINT);
		s.sound("voyage.ui_note");
		state.says.add(on);

		if (state.says.size() > WAITING) {
			state.says.poll();
		}

		state.idle = 0;
		state.level = 0;
		state.enough = 0;
	}

	/** Enough is known: he says so; whoever goes on looking may do so for a while. */
	private static void rests(VoyageSession s, State state) {
		if (!s.has("tmp.m4.enough")) {
			s.set("tmp.m4.enough");
			says(s, "m4.look.enough");
		} else if (++state.enough > (Scout.THINGS.stream().allMatch(thing -> s.has(thing.flag())) ? DONE : LINGER)) {
			down(s);
		}
	}

	/** Nothing new for a while: which way to turn, then what to look for, then where it is. */
	private static void helps(VoyageSession s, State state) {
		if (++state.idle < PATIENCE[Math.min(state.level, PATIENCE.length - 1)]) {
			return;
		}

		Vec3 eye = s.local(s.player().getEyePosition());
		Scout.Thing about = Scout.thing(state.about);

		if (about == null || !wanted(s, about)) {
			// What is still missing and nearest to where they look: he stays with that until it is found.
			about = Scout.look(eye, s.player().getViewVector(1.0F), thing -> wanted(s, thing)).thing();
			state.level = 0;
		}

		if (about == null) {
			return;
		}

		state.about = about.id();
		state.idle = 0;
		int level = state.level++;

		if (level == 0 || level > 2 && level % 2 == 1) {
			says(s, turn(s, eye, about));
		} else if (level == 1) {
			says(s, "m4.look." + about.id());
		} else {
			says(s, "m4.show." + about.id());
			s.set(POINT + about.id());
		}
	}

	/** Whether that one is still needed. */
	private static boolean wanted(VoyageSession s, Scout.Thing thing) {
		return !s.has(thing.flag()) && (thing.way() || !weak(s));
	}

	/** Which way to turn from here to see it. */
	private static String turn(VoyageSession s, Vec3 eye, Scout.Thing thing) {
		if (thing.off(eye, s.player().getViewVector(1.0F)) < 9.0) {
			return s.random.nextBoolean() ? "m4.turn.near.1" : "m4.turn.near.2";
		}

		Vec3 to = thing.mark().subtract(eye);
		double side = Mth.wrapDegrees(Where.look(Vec3.ZERO, to) - s.player().getYRot());
		double down = Math.toDegrees(-Math.atan2(to.y, to.horizontalDistance())) - s.player().getXRot();
		String across = side > 0.0 ? "right" : "left";
		String along = down > 0.0 ? "down" : "up";

		if (Math.abs(side) > 60.0) {
			return "m4.turn.far." + across;
		} else if (Math.abs(side) < 10.0) {
			return "m4.turn." + along;
		}

		return Math.abs(down) < 12.0 ? "m4.turn." + across : "m4.turn." + across + "." + along;
	}

	public static boolean ways(VoyageSession s) {
		return Scout.THINGS.stream().allMatch(thing -> !thing.way() || s.has(thing.flag()));
	}

	/** How many weak spots are known. */
	private static int spots(VoyageSession s) {
		// (The landing pad counted once; whoever has seen it then keeps that.)
		return (int) Scout.THINGS.stream().filter(thing -> !thing.way() && s.has(thing.flag())).count() + (s.has(Scout.SAW + "pad") ? 1 : 0);
	}

	public static boolean weak(VoyageSession s) {
		return spots(s) >= Scout.WEAK;
	}

	private static boolean complete(VoyageSession s) {
		return ways(s) && weak(s);
	}

	/** Enough was seen, and the glass is down again. */
	public static boolean enough(VoyageSession s) {
		return complete(s) && !s.has("tmp.glass") && !s.timer("m4.says");
	}

	/** What there is to do now: take it, look, put it down. */
	public static String words(VoyageSession s) {
		return complete(s) ? "enough" : s.has("tmp.glass") ? "look" : "take";
	}

	/** For the other stages of the mission: what was found out marks the place where it helps. */
	public static boolean knows(VoyageSession s, String id) {
		return s.has(Scout.SAW + id);
	}
}
