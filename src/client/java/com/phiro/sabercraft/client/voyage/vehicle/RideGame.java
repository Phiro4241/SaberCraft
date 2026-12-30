package com.phiro.sabercraft.client.voyage.vehicle;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageSounds;
import com.phiro.sabercraft.voyage.vehicle.Course;
import com.phiro.sabercraft.voyage.vehicle.RideBody;

/** Phase 34: what this client knows of a race or a chase: the server counts, here it is only shown. */
public final class RideGame {
	/** A gate (place's map): where, which way. */
	record Gate(Vec3 at, float yaw) {
	}

	static final List<Gate> GATES = new ArrayList<>();
	/** From how many degrees over sixteen blocks on a bend is told, and how far ahead (points of the line). */
	static final float BEND = 24.0F;
	private static final double LOOK = 34.0;
	private static int[] ghost = {};
	static boolean racing;
	static boolean chasing;
	static int gate;
	static int place;
	static int of;
	static int best;
	/** Rounds, and which one it is. */
	static int laps = 1;
	/** Ticks since the start, -1: not yet. */
	static int time = -1;
	/** 3 2 1 0 as last counted, and how long ago. */
	static int count = -1;
	static int countAge;
	static int gateAge = 1000;
	static int missedAge = 1000;
	static int closeAge = 1000;
	static int finishAge = -1;
	static boolean finishBest;
	static float gap;
	static float gapShown;
	static float limit = 60.0F;
	static float share;
	/** How many ticks the best time was ahead at the last gate (negative: behind). */
	static int split;
	static boolean splitKnown;
	/** Whose course it is ({@code race.title.<name>}), its line, and how far along it the player is (points). */
	static String name = "";
	static @Nullable Course line;
	static double along;
	/** The player has never driven it: it is shown to them, and they say when they are ready. */
	static boolean intro;
	/** Ticks since the race was set up; until which of them the camera looks at the course (0: it does not). */
	static int introAge;
	static int tour;
	/** Ticks since the player said so, -1: not yet. */
	static int readyAge = -1;
	/** Ticks since somebody stood on the throttle too soon, left the course, went the wrong way, was put back on it. */
	static int earlyAge = 1000;
	static int astrayAge = 1000;
	static int wrongAge = 1000;
	static int backAge = 1000;
	private static int misses;
	/** The next bend that has to be driven as one: where it begins (points of the line) and how far it turns, to the right positive; 0: none near. */
	static double bendAt;
	static float bend;

	private RideGame() {
	}

	static void init() {
		VoyageClient.on("ride.game", RideGame::word);
	}

	/** The round the next gate belongs to. */
	static int lap() {
		int each = Math.max(1, (GATES.size() - 1) / laps);
		return Math.min(laps, (Math.max(1, gate) - 1) / each + 1);
	}

	/** Whether a race is under way: its own display says all there is to know then. */
	public static boolean busy() {
		return racing;
	}

	/** Whether the lamps are counting: nobody goes yet. */
	static boolean counting() {
		return racing && !intro && time < 0;
	}

	/** For the tests: whether nobody can drive yet; an introduction is taken as read. */
	public static boolean waitsForTest() {
		if (intro && introAge > 20) {
			ready();
		}

		return racing && time < 0;
	}

	/** For the tests: how far along the line the player is, -1: no race. */
	public static double alongForTest() {
		return racing && line != null ? along : -1.0;
	}

	/** For the tests: how many gates were missed. */
	public static int missesForTest() {
		return misses;
	}

	/** For the tests: what is shown. */
	public static String tellForTest() {
		if (!racing) {
			return "none";
		}

		return name + (intro ? touring() ? " tour" : " intro" : time < 0 ? " count" : finishAge >= 0 ? " over" : " on") + " gate " + gate + " lap " + lap() + (earlyAge < 40 ? " early" : "") + (missedAge < 60 ? " missed" : "")
				+ (astrayAge < 60 ? " astray" : "") + (wrongAge < 24 ? " wrong" : "") + (backAge < 40 ? " back" : "") + " time " + time + " misses " + misses + " bend " + Math.round(bend);
	}

	/** Whether it has begun: only then one can be put back or begin anew. */
	public static boolean started() {
		return time > 0;
	}

	/** Whether something stands at the top of the picture for it: the board of a race, or how far ahead they are. */
	public static boolean board() {
		return racing && started() || chasing;
	}

	/** Whose course it is. */
	public static String name() {
		return name;
	}

	/** Whether the camera is away along the course. */
	static boolean touring() {
		return racing && line != null && introAge < tour;
	}

	/** How black the picture is where the camera leaves and comes back (0..1). */
	static float dip(float partial) {
		if (!racing || tour <= 0) {
			return 0.0F;
		}

		float t = introAge + partial;
		return Math.max(1.0F - t / 10.0F, Mth.clamp(1.25F - Math.abs(t - tour) / 8.0F, 0.0F, 1.0F));
	}

	/** Whether the menu of the race can be opened: it can be left at any time until it is over. */
	static boolean menu() {
		return racing && finishAge < 0 && (intro ? readyAge < 0 && introAge > 14 : time < 0 || time > 10);
	}

	/** Whether everything belongs to the race now: no hints meanwhile. */
	public static boolean on() {
		return racing || chasing;
	}

	/** The player says that they have seen enough of the course. */
	static void ready() {
		if (intro && readyAge < 0) {
			readyAge = 0;
			tour = Math.min(tour, introAge + 9);
			RideHud.read();
			VoyageClient.send("ride.ready", "");
			VoyageSounds.play("voyage.ui_open", 0.5F, 1.2F, null);
		}
	}

	/** The throttle before it is green. */
	static void early() {
		if (counting() && count >= 0) {
			if (earlyAge > 14) {
				VoyageSounds.play("voyage.race_count", 0.8F, 0.55F, null);
			}

			earlyAge = 0;
			VoyageClient.send("ride.early", "");
		}
	}

	static void clear() {
		GATES.clear();
		name = "";
		line = null;
		along = 0.0;
		intro = false;
		introAge = 0;
		tour = 0;
		readyAge = -1;
		earlyAge = 1000;
		astrayAge = 1000;
		wrongAge = 1000;
		backAge = 1000;
		bend = 0.0F;
		misses = 0;
		ghost = new int[0];
		racing = false;
		chasing = false;
		count = -1;
		time = -1;
		finishAge = -1;
		splitKnown = false;
	}

	private static void word(CompoundTag tag) {
		switch (tag.getStringOr("what", "")) {
			case "race" -> {
				clear();
				racing = true;
				ListTag list = tag.getListOrEmpty("gates");

				for (int i = 0; i < list.size(); i++) {
					CompoundTag one = list.getCompoundOrEmpty(i);
					Vec3 at = VoyageClient.at(one);
					GATES.add(new Gate(at == null ? Vec3.ZERO : at, one.getFloatOr("yaw", 0.0F)));
				}

				of = tag.getIntOr("of", 1);
				place = of;
				best = tag.getIntOr("best", 0);
				laps = Math.max(1, tag.getIntOr("laps", 1));
				ghost = tag.getIntArray("ghost").orElse(new int[0]);
				gate = 1;
				gateAge = 1000;
				missedAge = 1000;
				name = tag.getStringOr("name", "");
				intro = tag.getBooleanOr("intro", false);
				tour = intro ? RideCamera.TOUR : 0;
				line = GATES.size() < 2 ? null : Course.through(name, GATES.stream().map(one -> new Course.Gate(one.at, one.yaw)).toList());
			}
			case "count" -> {
				count = tag.getIntOr("value", 0);
				countAge = 0;
				intro = false;

				if (count == 0) {
					time = 0;
				}
			}
			case "state", "gate" -> {
				int before = gate;
				gate = tag.getIntOr("gate", gate);
				place = tag.getIntOr("place", place);
				int ticks = tag.getIntOr("ticks", time);

				if (Math.abs(ticks - time) > 6) {
					time = ticks;
				}

				if (gate > before) {
					gateAge = 0;
					missedAge = 1000;
					splits(before);
				}
			}
			case "missed" -> {
				missedAge = 0;
				misses++;
			}
			case "astray" -> astrayAge = 0;
			case "wrong" -> wrongAge = 0;
			case "back" -> {
				backAge = 0;
				missedAge = 1000;
				astrayAge = 1000;
				wrongAge = 1000;
			}
			case "finish" -> {
				place = tag.getIntOr("place", place);
				time = tag.getIntOr("ticks", time);
				finishBest = tag.getBooleanOr("best", false);
				finishAge = 0;
			}
			case "chase" -> {
				clear();
				chasing = true;
				gap = gapShown = 20.0F;
				share = 0.0F;
			}
			case "gap" -> {
				gap = tag.getFloatOr("gap", gap);
				limit = tag.getFloatOr("limit", limit);
				share = tag.getFloatOr("share", share);
			}
			case "close" -> {
				closeAge = 0;
				RideBody b = RideClient.body;

				if (b != null) {
					b.vx *= 1.07;
					b.vz *= 1.07;
					RideCamera.kick();
				}
			}
			case "clear" -> clear();
			default -> {
			}
		}
	}

	/** When the ghost went through that gate, against now. */
	private static void splits(int passed) {
		splitKnown = false;

		if (passed < 0 || passed >= GATES.size() || ghost.length < 8) {
			return;
		}

		Vec3 at = GATES.get(passed).at;
		double nearest = Double.MAX_VALUE;
		int when = 0;

		for (int i = 0; i < ghost.length / 4; i++) {
			// (A course may cross itself: only what is near the time now counts.)
			if (Math.abs(i * 4 - time) > 200) {
				continue;
			}

			double d = Mth.square(ghost[i * 4] / 10.0 - at.x) + Mth.square(ghost[i * 4 + 2] / 10.0 - at.z);

			if (d < nearest) {
				nearest = d;
				when = i * 4;
			}
		}

		if (nearest < 900.0) {
			split = when - time;
			splitKnown = true;
		}
	}

	static void tick(Minecraft client) {
		if (client.isPaused()) {
			return;
		}

		countAge++;
		gateAge++;
		missedAge++;
		earlyAge++;
		astrayAge++;
		wrongAge++;
		backAge++;

		readyAge += readyAge < 0 ? 0 : 1;

		if (++introAge == tour) {
			RideCamera.snap();
		}

		closeAge++;
		gapShown += (gap - gapShown) * 0.15F;

		if (time >= 0 && finishAge < 0) {
			time++;
		}

		if (finishAge >= 0) {
			finishAge++;
		}
	}

	/** Follows the player along the line, and looks ahead for the next bend. */
	static void ridden(RideBody b) {
		if (line == null || !racing) {
			return;
		}

		Vec3 at = b.pos().subtract(Vec3.atLowerCornerOf(ActorScene.origin()));
		along = line.follow(at, along);
		int next = line.gateAt[Math.min(gate, line.gateAt.length - 1)];
		int before = line.gateAt[Math.max(0, Math.min(gate, line.gateAt.length) - 1)];

		if (line.at(along).subtract(at).horizontalDistance() > 24.0 || along < before - 8 || along > next + 12) {
			// (Put somewhere else, or it lost the way: the nearest point between the two gates.)
			double best = Double.MAX_VALUE;

			for (int i = before; i <= next; i++) {
				double d = line.at(i).subtract(at).horizontalDistanceSqr();

				if (d < best) {
					best = d;
					along = i;
				}
			}
		}

		bend = 0.0F;

		// (Over sixteen blocks each: the first one that turns enough, and then its strongest part.)
		for (double p = along - 2.0; p < along + LOOK && p + 8.0 < line.length(); p += 1.0) {
			float turn = (float) line.turn(p, p + 8.0);

			if (Math.abs(turn) >= BEND) {
				bendAt = p;

				for (double q = p; q < p + 14.0 && q + 8.0 < line.length(); q += 1.0) {
					float more = (float) line.turn(q, q + 8.0);

					if (more * turn <= 0.0F) {
						break;
					}

					bend = Math.abs(more) > Math.abs(bend) ? more : bend;
				}

				break;
			}
		}
	}

	/** How far it is to the next gate, along the course. */
	static double toGate(Vec3 world) {
		Vec3 gateAt = GATES.get(gate).at;
		double straight = world.subtract(Vec3.atLowerCornerOf(ActorScene.origin())).subtract(gateAt).horizontalDistance();
		return line == null ? straight : Math.max(straight, line.metres(line.gateAt[gate] - along));
	}

	/** Where the ghost of the best time is now (place's map; yaw as the fourth), or null. */
	static double @Nullable [] ghost(float partial) {
		int points = ghost.length / 4;

		if (!racing || time < 0 || points < 2 || finishAge > 0) {
			return null;
		}

		double at = (time + partial) / 4.0 - 1.0;
		int i = (int) Math.floor(at);

		if (i < 0 || i + 1 >= points) {
			return null;
		}

		double f = at - i;
		double[] out = new double[4];

		for (int k = 0; k < 3; k++) {
			out[k] = Mth.lerp(f, ghost[i * 4 + k] / 10.0, ghost[i * 4 + 4 + k] / 10.0);
		}

		out[3] = Mth.rotLerp((float) f, ghost[i * 4 + 3], ghost[i * 4 + 7]);
		return out;
	}
}
