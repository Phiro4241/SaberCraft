package com.phiro.sabercraft.client.voyage.flight;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: whoever leaves the way in the sortie, on purpose or not, finds back or is taken back, and the
 * flight goes on to its end without anybody having to be shot down for it. Flown without the game, by a
 * pilot who breaks off again and again, to every side, at every part of the way.
 */
public final class StrayCheck {
	private static final Vec3[] WAYS = {new Vec3(1, 0.05, 0), new Vec3(-1, 0.1, 0.1), new Vec3(0, 1.2, 0.2), new Vec3(0.1, -1.0, 0), new Vec3(0, 0.1, -1), new Vec3(0.12, 0.35, 1)};

	private final FlightPreview play;
	private final SortieBattle b;
	private final String name;
	final List<String> faults = new ArrayList<>();
	private int back;
	private double most;

	private StrayCheck(String name, String fight, long seed) {
		this.name = name;
		this.play = new FlightPreview(fight + "@1.0@" + seed);
		this.b = (SortieBattle) this.play.battle;
	}

	/** One tick straight on in that direction, without a shot. */
	private void off(Vec3 way) {
		float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance()));
		this.play.yaw = Mth.wrapDegrees(this.play.yaw + Mth.clamp(Mth.wrapDegrees(yaw - this.play.yaw), -8.0F, 8.0F));
		this.play.pitch += Mth.clamp(pitch - this.play.pitch, -7.0F, 7.0F);
		this.tick(new Battle.Input(this.play.yaw, this.play.pitch, 1.0F, 0.0F, false, this.b.clung() > 0 && this.b.time % 30 == 0, false, false, false));
	}

	private void tick(Battle.Input in) {
		Vec3 was = this.b.me.pos();
		this.b.tick(in);
		this.look(was);
	}

	private void look(Vec3 was) {
		float[] turned = this.b.turned();

		if (turned != null) {
			this.play.yaw = turned[0];
			this.play.pitch = turned[1];
			this.back++;
			Vec3 home = this.b.home();

			if (this.b.leash.dark(1.0F) < 1.0F) {
				this.faults.add("taken back while one could see it");
			}

			if (home != null && this.b.me.distance(home) > 300.0) {
				this.faults.add("taken back to a place " + Math.round(this.b.me.distance(home)) + " from where she belongs");
			}
		} else if (this.b.me.pos().distanceTo(was) > 20.0) {
			this.faults.add(String.format(Locale.ROOT, "jumps by %.0f at stage %d.%d from %s to %s", this.b.me.pos().distanceTo(was), this.b.stage + 1, this.b.phase, was, this.b.me.pos()));
		}

		Vec3 home = this.b.home();

		if (home != null) {
			this.most = Math.max(this.most, this.b.me.distance(home));

			if (this.b.leash.strayed() && this.b.mark() == null) {
				this.faults.add("no way back shown at " + this.b.task());
			}
		}
	}

	/** Flies to the end; when: what makes the pilot break off (time since the stage began, stage, phase). */
	private void fly(int stage, int phase, int after, int length, Vec3 way, int times, boolean never) {
		int since = 0;
		int off = 0;
		int done = 0;
		int stuck = 0;
		String at = "";
		int last = this.b.stage;

		while (this.b.outcome == Battle.Outcome.GOING && this.b.failed == 0 && this.b.time < 26000) {
			boolean here = this.b.stage == stage && this.b.phase == phase;
			since = here ? since + 1 : 0;

			if (off == 0 && here && done < times && since == after) {
				off = length;
				done++;
			}

			// (Shot down is something else: here it is about the way only.)
			this.b.hull = Math.max(this.b.hull, 60.0F);

			if (off > 0) {
				off--;
				this.off(way);

				if (off == 0 && done < times) {
					since = 0;
				}

				if (never && this.back >= done) {
					off = 0;
					since = 0;
				}
			} else {
				Vec3 was = this.b.me.pos();
				this.play.on(1, false, false);
				this.look(was);
			}

			if (this.b.stage < last) {
				this.faults.add("back to stage " + (this.b.stage + 1));
			}

			last = this.b.stage;
			String now = this.b.stage + "." + this.b.phase;

			if (!now.equals(at)) {
				at = now;
				stuck = 0;
			} else if (off == 0 && ++stuck > 4200) {
				this.faults.add("goes on for " + stuck / 20 + " s without an end at stage " + (this.b.stage + 1) + "." + this.b.phase + " " + this.b.task() + " at " + this.b.me.pos() + " " + this.b.within() + " along " + Math.round(this.b.along));
				break;
			}
		}

		if (this.b.outcome != Battle.Outcome.WON && this.faults.isEmpty()) {
			this.faults.add("ends " + this.b.outcome + " at stage " + (this.b.stage + 1) + "." + this.b.phase + " " + this.b.task() + " boats " + this.b.boats);
		}

		if (done == 0) {
			this.faults.add("never came to stage " + (stage + 1) + "." + phase);
		}

		if (never && this.back == 0 && this.most > Leash.HARD + 200.0) {
			this.faults.add("never taken back (" + Math.round(this.most) + ")");
		}
	}

	private String told() {
		return String.format(Locale.ROOT, "%s %-46s %4ds, at most %5.0f away, taken back %d, boats %d %s", this.faults.isEmpty() ? "ok   " : "FAULT", this.name, this.b.time / 20, this.most, this.back, this.b.boats, this.faults.isEmpty() ? "" : this.faults);
	}

	/** All cases; how many went wrong. */
	public static int all(java.util.function.Consumer<String> say) {
		record Case(String fight, int stage, int phase, int after, int length, int way, int times, boolean never) {
		}

		List<Case> cases = new ArrayList<>();

		for (String fight : new String[] {"convoy", "codes0"}) {
			for (int way = 0; way < WAYS.length; way++) {
				// Before the first of them come, while they are there, and when the boats lie before the gate.
				for (int after : new int[] {40, 330, 1150}) {
					cases.add(new Case(fight, 0, 0, after, 260, way, 1, false));
				}

				cases.add(new Case(fight, 0, 0, 120, 1500, way, 1, false));
				cases.add(new Case(fight, 0, 0, 90, 340, way, 3, false));
				cases.add(new Case(fight, 0, 0, 200, 2400, way, 2, true));
				cases.add(new Case(fight, 1, 0, 25, 420, way, 1, false));
				cases.add(new Case(fight, 1, 0, 25, 2400, way, 1, true));
				cases.add(new Case(fight, 1, 1, 60, 500, way, 1, false));
			}
		}

		for (int way = 0; way < WAYS.length; way++) {
			cases.add(new Case("wreck", 2, 0, 20, 500, way, 1, false));
			cases.add(new Case("wreck", 2, 0, 20, 2400, way, 1, true));
			cases.add(new Case("wreck", 2, 2, 30, 420, way, 2, false));
			cases.add(new Case("wreck", 2, 2, 30, 2400, way, 1, true));
			cases.add(new Case("wreck", 2, 3, 10, 2400, way, 1, true));
			cases.add(new Case("relay", 3, 0, 20, 500, way, 2, false));
			cases.add(new Case("relay", 3, 0, 20, 2400, way, 1, true));
			cases.add(new Case("relay", 3, 1, 30, 300, way, 1, false));
		}

		int[] wrong = {0};
		List<String> lines = IntStream.range(0, cases.size()).parallel().mapToObj(i -> {
			Case c = cases.get(i);
			StrayCheck check = new StrayCheck(String.format("%s: %d.%d after %d for %d, way %d x%d%s", c.fight, c.stage + 1, c.phase, c.after, c.length, c.way, c.times, c.never ? " (never back)" : ""), c.fight, 11 + i);
			check.fly(c.stage, c.phase, c.after, c.length, WAYS[c.way], c.times, c.never);

			synchronized (wrong) {
				wrong[0] += check.faults.isEmpty() ? 0 : 1;
			}

			return check.told();
		}).toList();
		lines.forEach(say);
		say.accept(cases.size() + " flights off the way, " + wrong[0] + " faults");
		return wrong[0];
	}

	public static void main(String[] args) {
		System.exit(all(line -> {
			if (args.length > 0 || !line.startsWith("ok")) {
				System.out.println(line);
			}
		}) == 0 ? 0 : 1);
	}
}
