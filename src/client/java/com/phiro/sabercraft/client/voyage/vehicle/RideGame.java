package com.phiro.sabercraft.client.voyage.vehicle;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.voyage.vehicle.RideBody;

/** Phase 34: what this client knows of a race or a chase: the server counts, here it is only shown. */
public final class RideGame {
	/** A gate (place's map): where, which way. */
	record Gate(Vec3 at, float yaw) {
	}

	static final List<Gate> GATES = new ArrayList<>();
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
		return racing && finishAge < 0 && time > 0;
	}

	static boolean racing() {
		return racing && finishAge < 0 && time > 40;
	}

	static void clear() {
		GATES.clear();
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
			}
			case "count" -> {
				count = tag.getIntOr("value", 0);
				countAge = 0;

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
			case "missed" -> missedAge = 0;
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
		closeAge++;
		gapShown += (gap - gapShown) * 0.15F;

		if (time >= 0 && finishAge < 0) {
			time++;
		}

		if (finishAge >= 0) {
			finishAge++;
		}
	}

	static void ridden(RideBody b) {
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
