package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the legs of someone who lives here: gets up from a seat or a bed, finds the way (through
 * doors, up the stairs, aboard the ship and back), goes it, turns round and sits or lies down.
 */
public final class Walker {
	private enum Phase {
		REST, ASKS, RISES, WALKS, TURNS, SETTLES
	}

	/** Where one goes up into the ship from the pad, and how high its ramp ends. */
	private static final Vec3[] RAMP = {new Vec3(314.4, 80.0, 229.1), new Vec3(321.6, 82.8, 229.1)};
	private static final int SETTLE = 9;

	private final Actor a;
	/** Where it is settled or stands, null: somewhere on the way. */
	private @Nullable Place at;
	private @Nullable Place goal;
	private Phase phase = Phase.REST;
	private @Nullable CompletableFuture<@Nullable List<Vec3>> asked;
	private List<Vec3> way = List.of();
	private Stop.Acted gait = Stop.Acted.NONE;
	private double speed = 1.4;
	private @Nullable Runnable then;
	private boolean arrived;
	private int age;
	private Vec3 from = Vec3.ZERO;
	private float fromYaw;
	/** How often no way was found in a row. */
	private int lost;
	/** How far to the right it keeps. */
	private final double right;
	private final String holds;

	Walker(Actor a) {
		this.a = a;
		this.holds = a.held;
		this.right = 0.15 + Math.floorMod(a.key.hashCode(), 5) * 0.12;
	}

	/** Whether it is on its way (or getting up, or sitting down). */
	public boolean busy() {
		return this.phase != Phase.REST;
	}

	public @Nullable Place at() {
		return this.at;
	}

	public @Nullable Place goal() {
		return this.goal;
	}

	int lost() {
		return this.lost;
	}

	/** Forgets where it was going; whoever leads it now finds it standing (or sitting where it sat). */
	void cancel() {
		this.phase = Phase.REST;
		this.asked = null;
		this.goal = null;
		this.then = null;
		this.arrived = false;
	}

	/** Somebody else moved it: where it is now is nowhere in particular. */
	void elsewhere() {
		this.cancel();
		this.at = null;
	}

	/** There at once (where nobody sees it). */
	void put(Place place) {
		this.cancel();
		this.a.at(place.where());
		this.a.pose = place.pose();
		this.at = place;
		this.lost = 0;
	}

	/** Turns to where one looks at that place again (after a talk, a glance). */
	void turnBack() {
		if (this.phase == Phase.REST && this.at != null && this.at.kind() == Place.Kind.STAND && this.a.pose != Actor.Pose.SIT && this.a.pos().distanceToSqr(this.at.at()) < 0.05) {
			this.goal = this.at;
			this.then = null;
			this.phase = Phase.TURNS;
		}
	}

	void go(VoyageSession s, Place goal, double speed, Stop.Acted gait, @Nullable Runnable then) {
		if (goal.equals(this.at) && this.phase == Phase.REST) {
			if (then != null) {
				then.run();
			}

			return;
		}

		if (this.phase == Phase.SETTLES) {
			// (Half way down: up again from there.)
			this.at = this.goal;
		}

		this.goal = goal;
		this.speed = speed;
		this.gait = gait;
		this.then = then;
		this.arrived = false;
		this.ask(s);
	}

	private boolean settled() {
		return this.at != null && this.at.kind() != Place.Kind.STAND && (this.a.pose == Actor.Pose.SIT || this.a.pose == Actor.Pose.LIE);
	}

	private void ask(VoyageSession s) {
		Place goal = this.goal;

		if (goal == null) {
			return;
		}

		this.a.stop();
		this.phase = Phase.ASKS;
		boolean leaves = this.settled() || this.a.pose == Actor.Pose.SIT || this.a.pose == Actor.Pose.LIE;
		Where to = goal.where();
		boolean arrives = goal.kind() != Place.Kind.STAND;

		if (!to.place().equals(this.a.place)) {
			// By way of the ship's ramp.
			boolean aboard = Where.FALCON.equals(this.a.place);

			if (!aboard && !Where.FALCON.equals(to.place()) || !Where.known("falcon.outside")) {
				this.asked = CompletableFuture.completedFuture(null);
				return;
			}

			to = Where.of(aboard ? "falcon:ramp" : "falcon.outside");
			arrives = false;
		}

		if (Where.PLANET.equals(this.a.place) && stilts(this.a.pos()) != stilts(to.at())) {
			// (Nobody walks there: by boat, when nobody looks.)
			this.asked = CompletableFuture.completedFuture(null);
		} else if (Where.PLANET.equals(this.a.place)) {
			this.asked = Streets.way(Streets.shown(s), this.a.where(), leaves, to, arrives, this.right);
		} else if (this.a.place.equals(s.place())) {
			this.asked = CompletableFuture.completedFuture(s.ways(this.a.place).beside(this.a.where(), leaves, to, arrives, 9000));
		} else {
			// (Nobody aboard sees it: there.)
			this.asked = CompletableFuture.completedFuture(List.of(to.at()));
		}
	}

	/** Whether that is in the village on stilts, which no path on foot leads to. */
	private static boolean stilts(Vec3 at) {
		com.phiro.sabercraft.planet.OsmaraMap.Zone zone = com.phiro.sabercraft.planet.OsmaraMap.get().zone(at.add(0.0, 0.6, 0.0), "area.");
		return zone != null && zone.name().equals("area.mistwharf");
	}

	private boolean seen(VoyageSession s, Where where) {
		return where.place().equals(s.place()) && Sight.seen(s, where.at());
	}

	/** One tick. */
	void tick(VoyageSession s) {
		Actor a = this.a;

		switch (this.phase) {
			case REST -> {
			}
			case ASKS -> {
				if (this.asked != null && this.asked.isDone()) {
					List<Vec3> found = this.asked.isCompletedExceptionally() ? null : this.asked.join();
					this.asked = null;
					this.found(s, found);
				}
			}
			case RISES -> {
				this.age++;
				float t = Math.min(1.0F, this.age / (float) SETTLE);
				Vec3 to = this.way.getFirst();
				this.slide(this.from, to, t);

				if (this.way.size() > 1) {
					Vec3 next = this.way.get(1);
					a.yaw = Mth.approachDegrees(a.yaw, Where.look(to, next.distanceToSqr(to) < 1.0E-4 ? to.add(0.0, 0.0, 1.0) : next), 14.0F);
					a.headYaw = a.yaw;
				}

				if (t >= 1.0F) {
					this.walk();
				}
			}
			case WALKS -> {
				if (this.arrived) {
					this.arrived = false;
					this.reached(s);
				} else if (!a.walking() && !s.talking()) {
					// Something stopped it: on from here.
					this.ask(s);
				}
			}
			case TURNS -> {
				Place goal = this.goal;

				if (goal == null) {
					this.phase = Phase.REST;
					return;
				}

				a.yaw = Mth.approachDegrees(a.yaw, goal.where().yaw(), 13.0F);
				a.headYaw = Mth.approachDegrees(a.headYaw, a.yaw, 18.0F);

				if (Math.abs(Mth.wrapDegrees(a.yaw - goal.where().yaw())) < 0.5F) {
					this.done();
				}
			}
			case SETTLES -> {
				Place goal = this.goal;

				if (goal == null) {
					this.phase = Phase.REST;
					return;
				}

				int length = goal.kind() == Place.Kind.BED ? SETTLE + 7 : SETTLE;
				this.age++;
				float t = Math.min(1.0F, this.age / (float) length);
				this.slide(this.from, goal.at(), t);
				a.yaw = Mth.rotLerp(t, this.fromYaw, goal.where().yaw());
				a.headYaw = a.yaw;

				if (this.age >= length / 2) {
					a.pose = goal.pose();
				}

				if (t >= 1.0F) {
					this.done();
				}
			}
		}
	}

	/** Moves it between two points near each other ({@code t} 0..1), smoothly. */
	private void slide(Vec3 from, Vec3 to, float t) {
		float k = t * t * (3.0F - 2.0F * t);
		Vec3 at = from.lerp(to, k);
		this.a.driven = (float) Math.hypot(at.x - this.a.x, at.z - this.a.z);
		this.a.x = at.x;
		this.a.y = at.y;
		this.a.z = at.z;
	}

	private void found(VoyageSession s, @Nullable List<Vec3> found) {
		Actor a = this.a;
		Place goal = this.goal;

		if (goal == null) {
			this.phase = Phase.REST;
			return;
		}

		if (found == null || found.isEmpty()) {
			// No way (or none one could go in reasonable time): there when nobody looks.
			if (!this.seen(s, a.where()) && !this.seen(s, goal.where())) {
				Runnable next = this.then;
				this.put(goal);

				if (next != null) {
					next.run();
				}
			} else {
				this.lost++;
				this.phase = Phase.REST;
				this.goal = null;
			}

			return;
		}

		this.lost = 0;
		this.way = found;
		boolean lies = a.pose == Actor.Pose.SIT || a.pose == Actor.Pose.LIE;

		if (lies || a.pos().distanceTo(found.getFirst()) > 0.8 && a.pos().distanceTo(found.getFirst()) < 3.0) {
			this.phase = Phase.RISES;
			this.age = 0;
			this.from = a.pos();
			a.pose = Actor.Pose.STAND;
			a.act("");
		} else {
			this.walk();
		}
	}

	private void walk() {
		this.a.pose = Actor.Pose.STAND;
		this.a.act(this.gait.act());
		this.a.hold(this.gait.held().isEmpty() ? this.holds : this.gait.held().equals("_") ? "" : this.gait.held());
		this.at = null;
		this.phase = Phase.WALKS;
		this.arrived = false;
		this.a.walk(this.way, (float) this.speed, Float.NaN, () -> this.arrived = true);
	}

	/** At the end of the way. */
	private void reached(VoyageSession s) {
		Actor a = this.a;
		Place goal = this.goal;

		if (goal == null) {
			this.phase = Phase.REST;
			return;
		}

		if (!goal.where().place().equals(a.place)) {
			this.change(s, goal);
			return;
		}

		if (goal.kind() == Place.Kind.STAND) {
			this.phase = Phase.TURNS;
			return;
		}

		this.phase = Phase.SETTLES;
		this.age = 0;
		this.from = a.pos();
		this.fromYaw = a.yaw;
		a.act("");
	}

	/** Up the ramp into the ship, or down it. */
	private void change(VoyageSession s, Place goal) {
		Actor a = this.a;
		boolean aboard = Where.FALCON.equals(a.place);
		boolean ship = s.actor("falcon") != null;
		Runnable on = () -> {
			a.at(Where.of("falcon:ramp"));
			this.ask(s);
		};

		if (aboard) {
			a.at(ship ? new Where(Where.PLANET, RAMP[1], 90.0F) : Where.of("falcon.outside"));

			if (!ship) {
				this.ask(s);
				return;
			}

			// Down it, then on as if it had come to its foot by itself.
			this.phase = Phase.WALKS;
			a.walk(List.of(RAMP[0], Where.of("falcon.outside").at()), 1.3F, Float.NaN, () -> this.ask(s));
			return;
		}

		if (ship) {
			this.phase = Phase.WALKS;
			a.walk(new ArrayList<>(List.of(RAMP)), 1.3F, Float.NaN, on);
		} else {
			on.run();
		}
	}

	private void done() {
		Runnable next = this.then;
		this.at = this.goal;
		this.goal = null;
		this.then = null;
		this.phase = Phase.REST;
		this.a.driven = 0.0F;

		if (next != null) {
			next.run();
		}
	}
}
