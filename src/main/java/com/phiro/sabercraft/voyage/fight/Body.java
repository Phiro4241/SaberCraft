package com.phiro.sabercraft.voyage.fight;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Pits;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Ways;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: how an actor that a {@link com.phiro.sabercraft.voyage.Brain} leads gets about: a step
 * where it wants to go, on the real ground (up and down steps, a hop up a block, never over an edge
 * by itself), and what throws it about (a blow, the Force), with walls, edges and falls. The ground
 * comes from {@link Ways}, which keeps it, so a step costs next to nothing.
 */
public final class Body {
	private static final double STEP = 0.62;
	private static final double HOP = 1.12;
	private static final double DOWN = 1.3;
	private static final double GRAVITY = 0.08;
	/** How fast (blocks a tick) whoever is outside its circle is brought back: a little more than the fastest of them runs. */
	private static final double INWARD = 0.8;
	/** From this height on a fall hurts, and what each block more takes. */
	private static final double SAFE_FALL = 3.2;
	private static final float FALL_DAMAGE = 3.0F;
	/** How long somebody splashes about in water before they climb out, and how far off they find a place for it. */
	private static final int WET = 14;
	private static final int HUNG = 16;
	private static final int SHORE = 7;

	/** What throws it about (blocks a tick). */
	public double vx;
	public double vy;
	public double vz;
	public boolean ground = true;
	/** Held by something (the Force): no gravity, no steps. */
	public boolean held;
	/** It never goes further than this from {@link #middle} (0: anywhere). */
	public double bound;
	public Vec3 middle = Vec3.ZERO;
	/** Whether it may hop up a block. */
	public boolean hops = true;
	/** Where it does not go though there is a floor, neither on its own feet nor thrown there (null: anywhere). */
	public Ways.@Nullable Shut shut;
	private double highest = Double.NaN;
	private int falling;
	private int wet;
	/** For how long (ticks) it has been in or on something nobody can stand on. */
	private int hung;
	/** Where it is climbing out of the water. */
	private @Nullable Vec3 shore;
	/** Up or down a ladder: hand over hand from one of these points to the next, until it stands again. */
	private final Deque<Vec3> rungs = new ArrayDeque<>();
	/** On its way up a block, its feet not yet over the edge. */
	private boolean hopping;
	/** Ran into something in this tick (a wall): how fast it was. */
	public double hitWall;
	/** Could not go where it wanted in this tick. */
	public boolean blocked;
	/** How far it fell when it landed in this tick (0: it did not). */
	public double landed;

	/** Something throws it: away from a point, that fast, and up. */
	public void push(Actor actor, Vec3 from, double speed, double up) {
		Vec3 away = new Vec3(actor.x - from.x, 0.0, actor.z - from.z);
		away = away.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, 1.0) : away.normalize();
		this.vx += away.x * speed;
		this.vz += away.z * speed;

		if (up > 0.0) {
			this.vy = Math.max(this.vy, up);
			this.ground = false;
		}
	}

	public void rest() {
		this.vx = 0.0;
		this.vy = 0.0;
		this.vz = 0.0;
		this.highest = Double.NaN;
		this.falling = 0;
		this.wet = 0;
		this.hung = 0;
		this.shore = null;
		this.rungs.clear();
	}

	/** Whether it is on a ladder. */
	public boolean climbing() {
		return !this.rungs.isEmpty();
	}

	/** On to a ladder; the last of the points is where it stands again. */
	public void climb(List<Vec3> points) {
		this.rungs.clear();
		this.rungs.addAll(points);
	}

	/** Climbs up there from where it is (up out of the fog, over an edge). */
	public void up(Vec3 top) {
		this.rest();
		this.ground = false;
		this.shore = top;
	}

	/** Whether it is on its way up over an edge. */
	public boolean coming() {
		return this.shore != null;
	}

	public boolean thrown() {
		return this.vx * this.vx + this.vz * this.vz > 0.0025 || !this.ground;
	}

	/**
	 * One tick: goes by {@code wx, wz} (blocks) if there is ground for it, is carried on by what
	 * threw it, falls. Returns whether it fell out of the world.
	 */
	public boolean tick(VoyageSession s, Actor a, double wx, double wz) {
		this.hitWall = 0.0;
		this.blocked = false;
		this.landed = 0.0;
		double fromX = a.x;
		double fromZ = a.z;

		if (this.held) {
			a.driven = 0.0F;
			this.highest = Double.NaN;
			return false;
		}

		Ways ways = s.ways(a.place);

		if (!ways.loaded(a.x, a.z)) {
			return false;
		}

		if (this.shore != null) {
			this.climb(a, this.shore);
			a.driven = (float) Math.hypot(a.x - fromX, a.z - fromZ);
			return false;
		}

		if (this.climbing()) {
			if (!a.down() && this.vx * this.vx + this.vz * this.vz <= 0.0025 && this.vy <= 0.0) {
				this.rung(a);
				a.driven = 0.09F;
				return false;
			}

			// Struck off it.
			this.rungs.clear();
			this.ground = false;
		}

		if (this.ground && wx * wx + wz * wz > 1.0E-8) {
			this.walk(s, ways, a, wx, wz);
		}

		if (this.vx * this.vx + this.vz * this.vz > 1.0E-6) {
			this.fly(s, ways, a);
			double drag = this.ground ? 0.7 : 0.94;
			this.vx *= drag;
			this.vz *= drag;

			if (this.vx * this.vx + this.vz * this.vz < 1.0E-4) {
				this.vx = 0.0;
				this.vz = 0.0;
			}
		}

		if (this.bound > 0.0) {
			double dx = a.x - this.middle.x;
			double dz = a.z - this.middle.z;
			double off = Math.hypot(dx, dz);

			if (off > this.bound) {
				// (Where the circle has just become narrower it is pressed back in, not suddenly inside.)
				double in = Math.max(this.bound, off - INWARD);
				a.x = this.middle.x + dx / off * in;
				a.z = this.middle.z + dz / off * in;
				this.blocked = true;
			}
		}

		boolean gone = this.stand(s, ways, a);
		a.driven = (float) Math.hypot(a.x - fromX, a.z - fromZ);
		return gone;
	}

	private void walk(VoyageSession s, Ways ways, Actor a, double wx, double wz) {
		double r = Math.max(0.28, a.radius * a.scale * 0.85);

		if (this.step(s, ways, a, wx, wz, r)) {
			this.offWall(s, ways, a);
			return;
		}

		// Along the wall, whichever way it goes on.
		if (Math.abs(wx) > Math.abs(wz)) {
			if (Math.abs(wx) > 1.0E-3 && this.step(s, ways, a, wx, 0.0, r) || Math.abs(wz) > 1.0E-3 && this.step(s, ways, a, 0.0, wz, r)) {
				return;
			}
		} else if (Math.abs(wz) > 1.0E-3 && this.step(s, ways, a, 0.0, wz, r) || Math.abs(wx) > 1.0E-3 && this.step(s, ways, a, wx, 0.0, r)) {
			return;
		}

		this.blocked = true;
	}

	/** Whoever goes close along a wall keeps their shoulder out of it. */
	private void offWall(VoyageSession s, Ways ways, Actor a) {
		if (!this.ground || a.radius * a.scale > 0.6 || this.room(s, a, a.x, a.y + STEP, a.z)) {
			return;
		}

		for (double far : new double[] {0.04, 0.09, 0.15}) {
			for (int i = 0; i < 4; i++) {
				double x = a.x + (i == 0 ? far : i == 1 ? -far : 0.0);
				double z = a.z + (i == 2 ? far : i == 3 ? -far : 0.0);
				double floor = ways.floor(x, a.y, z, STEP);

				if (!Double.isNaN(floor) && !this.shuts(a, x, floor, z) && this.room(s, a, x, a.y + STEP, z)) {
					a.x = x;
					a.z = z;
					return;
				}
			}
		}
	}

	private boolean step(VoyageSession s, Ways ways, Actor a, double dx, double dz, double r) {
		double length = Math.hypot(dx, dz);
		double x = a.x + dx;
		double z = a.z + dz;
		double floor = this.floor(ways, x, a.y, z);

		if (Double.isNaN(floor) || this.shuts(a, x, floor, z)) {
			return false;
		}

		// Its front too, not only its middle (one who is stuck inside something may get out).
		double front = this.floor(ways, a.x + dx / length * (r + length), floor, a.z + dz / length * (r + length));

		if (Double.isNaN(front) && !Double.isNaN(ways.floor(a.x, a.y, a.z, STEP))) {
			return false;
		}

		if (floor - a.y > STEP) {
			if (!this.hops) {
				return false;
			}

			// A hop up onto it.
			this.vy = 0.42;
			this.ground = false;
			this.hopping = true;
			this.vx = dx / length * 0.16;
			this.vz = dz / length * 0.16;
			return true;
		}

		a.x = x;
		a.z = z;
		return true;
	}

	/** Whether it comes to where it does not go (and is not there already). */
	private boolean shuts(Actor a, double x, double floor, double z) {
		return this.shut != null && this.shut.at(x, floor, z) && !this.shut.at(a.x, a.y, a.z);
	}

	private double floor(Ways ways, double x, double y, double z) {
		double near = ways.floor(x, y, z, STEP);

		if (!Double.isNaN(near)) {
			return near;
		}

		double up = ways.floor(x, y + HOP / 2.0 + 0.3, z, HOP / 2.0);

		if (!Double.isNaN(up) && up - y <= HOP) {
			return up;
		}

		double down = ways.floor(x, y - DOWN / 2.0, z, DOWN / 2.0);
		return Double.isNaN(down) ? Double.NaN : down;
	}

	/** Carried on: into a wall it stops, over an edge it goes. */
	private void fly(VoyageSession s, Ways ways, Actor a) {
		double speed = Math.hypot(this.vx, this.vz);
		int steps = Math.max(1, (int) Math.ceil(speed / 0.3));

		for (int i = 0; i < steps; i++) {
			double x = a.x + this.vx / steps;
			double z = a.z + this.vz / steps;

			if (!this.free(s, ways, a, x, z)) {
				if (this.hopping && this.vy > 0.0) {
					// (Against the block it hops up on: on as soon as it is high enough.)
					return;
				}

				if (this.free(s, ways, a, x, a.z)) {
					z = a.z;
					this.vz = 0.0;
				} else if (this.free(s, ways, a, a.x, z)) {
					x = a.x;
					this.vx = 0.0;
				} else {
					this.hitWall = speed;
					this.vx = 0.0;
					this.vz = 0.0;
					return;
				}

				this.hitWall = speed;
			}

			a.x = x;
			a.z = z;
		}
	}

	/** Whether its body has room there at its height (up a step too). */
	private boolean free(VoyageSession s, Ways ways, Actor a, double x, double z) {
		double floor = ways.floor(x, a.y, z, STEP);

		if (this.shuts(a, x, Double.isNaN(floor) ? a.y : floor, z)) {
			return false;
		}

		if (!Double.isNaN(floor)) {
			// (Its flanks do not go into the wall beside the floor either, unless they are in it.)
			double y = Math.max(a.y, floor) + STEP;
			return this.room(s, a, x, y, z) || !this.room(s, a, a.x, y, a.z);
		}

		double r = Math.max(0.2, Math.min(0.45, a.radius * a.scale * 0.8));
		double low = this.ground ? STEP : 0.05;
		AABB box = new AABB(x - r, a.y + low, z - r, x + r, a.y + Math.max(low + 0.3, a.height * a.scale * 0.9), z + r);
		return s.level(a.place).noCollision(box.move(Vec3.atLowerCornerOf(s.origin(a.place))));
	}

	private boolean room(VoyageSession s, Actor a, double x, double y, double z) {
		double r = Math.max(0.2, Math.min(0.3, a.radius * a.scale * 0.8));
		AABB box = new AABB(x - r, y, z - r, x + r, Math.max(y + 0.15, a.y + a.height * a.scale * 0.85), z + r);
		return s.level(a.place).noCollision(box.move(Vec3.atLowerCornerOf(s.origin(a.place))));
	}

	/** On the ground, or down to it. */
	private boolean stand(VoyageSession s, Ways ways, Actor a) {
		if (this.ground) {
			this.hopping = false;
			double floor = ways.floor(a.x, a.y, a.z, STEP);

			if (Double.isNaN(floor)) {
				double lower = ways.floor(a.x, a.y - 0.75, a.z, 0.75);

				if (!Double.isNaN(lower)) {
					floor = lower;
				}
			}

			if (!Double.isNaN(floor)) {
				a.y = floor > a.y ? Math.min(floor, a.y + 0.28) : Math.max(floor, a.y - 0.4);
				this.vy = 0.0;
				this.highest = Double.NaN;
				this.falling = 0;
				this.hung = 0;
				return false;
			}

			this.ground = false;
			this.vy = Math.min(this.vy, 0.0);
		}

		if (!a.down() && wet(s, a, 0.5)) {
			// (There is no floor under water, so nobody would ever get out of it by themselves.)
			if (this.wet++ == 0) {
				s.effect("splash", a.pos().add(0.0, 0.8, 0.0), 1.2);
				Vec3 there = a.pos().add(Vec3.atLowerCornerOf(s.origin(a.place)));
				s.level(a.place).playSound(null, there.x, there.y, there.z, SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 0.6F, 1.0F);
			}

			this.falling = 0;
			this.highest = Double.NaN;
			this.vx *= 0.7;
			this.vz *= 0.7;
			this.vy = 0.0;

			if (this.wet >= WET) {
				this.wet = 0;
				this.shore = this.shore(s, ways, a);
				return this.shore == null;
			}

			return false;
		}

		this.wet = 0;

		if (Double.isNaN(this.highest)) {
			this.highest = a.y;
		}

		this.falling++;
		double before = a.y;
		double y = a.y + this.vy;
		this.vy = Math.max(-1.6, (this.vy - GRAVITY) * 0.98);
		this.highest = Math.max(this.highest, y);

		if (y <= before) {
			// The first floor on the way down.
			double floor = Double.NaN;

			for (double at = before + 0.05; at >= y - 0.05; at -= 0.4) {
				double found = ways.floor(a.x, at, a.z, 0.41);

				if (!Double.isNaN(found) && found <= before + 0.3 && found >= y - 0.02) {
					floor = Double.isNaN(floor) ? found : Math.max(floor, found);
				}
			}

			if (!Double.isNaN(floor)) {
				a.y = floor;
				this.ground = true;
				this.landed = Math.max(0.0, this.highest - floor);
				this.vy = 0.0;
				this.vx *= 0.4;
				this.vz *= 0.4;
				this.highest = Double.NaN;
				this.falling = 0;
				// (Down there is no way up again.)
				return this.landed > 3.0 && a.place.equals(Where.PLANET) && Pits.holds(a.pos(), false);
			}
		}

		// On something nobody could stand on (under a hull, in a gap): it stays there, not through it.
		if (y < before && !s.level(a.place).noCollision(new AABB(a.x - 0.1, y, a.z - 0.1, a.x + 0.1, before, a.z + 0.1).move(Vec3.atLowerCornerOf(s.origin(a.place))))) {
			this.vy = 0.0;
			this.falling = 0;
			this.highest = Double.NaN;

			if (!a.down() && ++this.hung >= HUNG) {
				// (Inside a crate, on a railing: it would stand there for ever and do nothing.)
				this.hung = 0;
				this.shore = beside(ways, a);
			}

			return false;
		}

		if (y != before) {
			// (In every other tick of hanging it only takes breath to fall.)
			this.hung = 0;
		}

		a.y = y;
		return this.falling > 120 || a.y < -8.0;
	}

	/** Whether it is in water at that height over its feet. */
	private static boolean wet(VoyageSession s, Actor a, double up) {
		return !s.level(a.place).getFluidState(BlockPos.containing(a.pos().add(0.0, up, 0.0).add(Vec3.atLowerCornerOf(s.origin(a.place))))).isEmpty();
	}

	/** The nearest place beside the water where one can stand, or null (too far out: it is gone). */
	private @Nullable Vec3 shore(VoyageSession s, Ways ways, Actor a) {
		double top = Math.floor(a.y);

		while (wet(s, a, top + 1.5 - a.y) && top < a.y + 24.0) {
			top++;
		}

		Vec3 best = null;

		for (int r = 1; r <= SHORE && best == null; r++) {
			for (int i = 0; i < 16; i++) {
				double x = a.x + Math.sin(i * Math.PI / 8.0) * r;
				double z = a.z + Math.cos(i * Math.PI / 8.0) * r;
				double floor = ways.floor(x, top + 1.6, z, 2.0);

				if (!Double.isNaN(floor) && (best == null || floor < best.y)) {
					best = new Vec3(x, floor, z);
				}
			}
		}

		return best;
	}

	/** The nearest place round about where one can stand, or null. */
	private static @Nullable Vec3 beside(Ways ways, Actor a) {
		Vec3 best = null;

		for (double r = 0.5; r <= 5.0 && best == null; r += 0.5) {
			for (int i = 0; i < 16; i++) {
				double x = a.x + Math.sin(i * Math.PI / 8.0) * r;
				double z = a.z + Math.cos(i * Math.PI / 8.0) * r;
				double floor = ways.floor(x, a.y, z, 0.6 + r * 0.5);

				if (!Double.isNaN(floor) && (best == null || Math.abs(floor - a.y) < Math.abs(best.y - a.y))) {
					best = new Vec3(x, floor, z);
				}
			}
		}

		return best;
	}

	/** Up first, then over the edge. */
	private void climb(Actor a, Vec3 to) {
		double dx = to.x - a.x;
		double dz = to.z - a.z;
		double off = Math.hypot(dx, dz);
		boolean up = a.y < to.y - 0.01;
		double pace = Math.min(off, up ? 0.05 : 0.17);

		if (up) {
			a.y = Math.min(to.y, a.y + 0.16);
		}

		if (off > 1.0E-4) {
			a.x += dx / off * pace;
			a.z += dz / off * pace;
		}

		if (!up && off < 0.2) {
			a.y = to.y;
			this.rest();
			this.ground = true;
		}
	}

	/** One tick on a ladder. */
	private void rung(Actor a) {
		Vec3 to = this.rungs.getFirst();
		double dx = to.x - a.x;
		double dz = to.z - a.z;
		double off = Math.hypot(dx, dz);

		if (off > 0.05) {
			// (On to it, or off it at its end.)
			double pace = Math.min(off, 0.11);
			a.x += dx / off * pace;
			a.z += dz / off * pace;
			a.yaw = Mth.approachDegrees(a.yaw, yaw(dx, dz), 14.0F);
		} else {
			a.y += Mth.clamp(to.y - a.y, -0.13, 0.12);

			if (Math.abs(to.y - a.y) < 0.02) {
				this.rungs.removeFirst();
			}
		}

		a.headYaw = Mth.approachDegrees(a.headYaw, a.yaw, 14.0F);
		this.highest = Double.NaN;
		this.falling = 0;
		this.vx = 0.0;
		this.vy = 0.0;
		this.vz = 0.0;
		this.ground = true;
	}

	/** What a fall that far takes. */
	public static float hurt(double fallen) {
		return fallen <= SAFE_FALL ? 0.0F : (float) (fallen - SAFE_FALL) * FALL_DAMAGE;
	}

	/** Which way a point is (degrees), as an actor faces. */
	public static float yaw(double dx, double dz) {
		return (float) Math.toDegrees(Math.atan2(-dx, dz));
	}

	public static Vec3 look(float yaw) {
		return new Vec3(-Mth.sin(yaw * Mth.DEG_TO_RAD), 0.0, Mth.cos(yaw * Mth.DEG_TO_RAD));
	}
}
