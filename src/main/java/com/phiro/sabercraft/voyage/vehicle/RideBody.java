package com.phiro.sabercraft.voyage.vehicle;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Phase 34: how a speeder or a boat moves: it hangs on a soft spring over what is below it, leans into
 * its turns, slides when it turns too fast, bumps off walls and never sticks in them. Knows nothing of
 * who rides it: the player's own one is reckoned by their client (so it answers at once), those of
 * others by the server.
 *
 * <p>The place is the middle of its underside, in the world; speeds are blocks a tick; the angles are
 * the game's (yaw 0 = south, pitch + = nose down, roll + = leaning to the right).
 */
public final class RideBody {
	/** How a kind of vehicle feels. */
	public record Tune(double speed, double boost, double accel, double brake, double reverse, double grip, double slide, double turn, double turnFast, double hover, double spring,
			double damp, double gravity, double half, double reach, double climb, double jump, double lean) {
	}

	/** The speeder as it is built. */
	public static final Tune SPEEDER = new Tune(1.05, 1.62, 0.045, 0.060, 0.28, 0.17, 0.055, 6.2, 3.7, 0.55, 0.115, 0.36, 0.055, 0.50, 0.95, 1.15, 0.52, 4.6);
	/** A boat on the fog: slow to start, slow to stop, wide turns. */
	public static final Tune BOAT = new Tune(0.42, 0.55, 0.0085, 0.010, 0.14, 0.050, 0.030, 2.3, 1.7, 0.0, 0.035, 0.22, 0.040, 0.95, 1.9, 0.0, 0.0, 3.0);
	private static final int STEPS = 3;

	/** What it hangs over besides the ground (the fog): its height at a place, -infinity: nothing. */
	@FunctionalInterface
	public interface Surface {
		double top(double x, double z);

		Surface NONE = (x, z) -> Double.NEGATIVE_INFINITY;
	}

	public final boolean boat;
	private Tune tune;
	public double x;
	public double y;
	public double z;
	public double vx;
	public double vy;
	public double vz;
	public float yaw;
	public float pitch;
	public float roll;
	/** Degrees it turns in a tick. */
	public float turning;
	/** As they were a tick ago. */
	public double x0;
	public double y0;
	public double z0;
	public float yaw0;
	public float pitch0;
	public float roll0;
	/** How hard it hit something in the last tick (blocks a tick; 0: nothing). */
	public double hit;
	/** Whether it flies free (nothing near below). */
	public boolean flying;
	/** How long it has been flying, and the speed downwards it landed with in the last tick (0: did not). */
	public int air;
	public double landed;
	/** Height of what is right below it, -infinity: nothing near. */
	public double ground = Double.NEGATIVE_INFINITY;
	public boolean boosting;
	private int sinceJump = 20;
	/** How long somebody has been driving it without it getting anywhere, and how long it still backs out because of that. */
	private int still;
	private int backing;
	/** What floats about near a boat (told by whoever knows it before each tick), and what it touched hardest in the last one. */
	public List<Floats.Floater> floats = List.of();
	public Floats.@Nullable Bump bump;
	/** Where it may go (soft walls), null: everywhere. */
	public @Nullable AABB bounds;

	public RideBody(boolean boat) {
		this.boat = boat;
		this.tune = boat ? BOAT : SPEEDER;
	}

	public Tune tune() {
		return this.tune;
	}

	/** Other values of its feel (better parts). */
	public void tune(Tune tune) {
		this.tune = tune;
	}

	/** A speeder that is faster by a share (0.1 = a tenth). */
	public static Tune faster(Tune t, double share, double grip) {
		return new Tune(t.speed * (1.0 + share), t.boost * (1.0 + share), t.accel * (1.0 + share), t.brake, t.reverse, t.grip * (1.0 + grip), t.slide, t.turn * (1.0 + grip * 0.3),
				t.turnFast * (1.0 + grip * 0.3), t.hover, t.spring, t.damp, t.gravity, t.half, t.reach, t.climb, t.jump, t.lean);
	}

	/** Puts it somewhere, at rest. */
	public void put(double x, double y, double z, float yaw) {
		this.x = this.x0 = x;
		this.y = this.y0 = y;
		this.z = this.z0 = z;
		this.yaw = this.yaw0 = yaw;
		this.pitch = this.pitch0 = 0.0F;
		this.roll = this.roll0 = 0.0F;
		this.vx = this.vy = this.vz = 0.0;
		this.turning = 0.0F;
		this.air = 0;
	}

	/** A tick in which nothing of it moves. */
	public void keep() {
		this.x0 = this.x;
		this.y0 = this.y;
		this.z0 = this.z;
		this.yaw0 = this.yaw;
		this.pitch0 = this.pitch;
		this.roll0 = this.roll;
	}

	public Vec3 pos() {
		return new Vec3(this.x, this.y, this.z);
	}

	public Vec3 pos(float partial) {
		return new Vec3(Mth.lerp(partial, this.x0, this.x), Mth.lerp(partial, this.y0, this.y), Mth.lerp(partial, this.z0, this.z));
	}

	public float yaw(float partial) {
		return Mth.rotLerp(partial, this.yaw0, this.yaw);
	}

	public float pitch(float partial) {
		return Mth.lerp(partial, this.pitch0, this.pitch);
	}

	public float roll(float partial) {
		return Mth.lerp(partial, this.roll0, this.roll);
	}

	public Vec3 ahead() {
		double a = Math.toRadians(this.yaw);
		return new Vec3(-Math.sin(a), 0.0, Math.cos(a));
	}

	/** Speed over the ground. */
	public double speed() {
		return Math.sqrt(this.vx * this.vx + this.vz * this.vz);
	}

	/** Speed the way it points, negative: backwards. */
	public double forward() {
		Vec3 f = this.ahead();
		return this.vx * f.x + this.vz * f.z;
	}

	/** Speed to its right: how much it slides. */
	public double sliding() {
		Vec3 f = this.ahead();
		return -this.vx * f.z + this.vz * f.x;
	}

	/**
	 * One tick. throttle and steer -1..1 (steer + = right); jump: a small hop where there is ground
	 * below.
	 */
	public void tick(Level level, Surface surface, double throttle, double steer, boolean boost, boolean jump) {
		this.x0 = this.x;
		this.y0 = this.y;
		this.z0 = this.z;
		this.yaw0 = this.yaw;
		this.pitch0 = this.pitch;
		this.roll0 = this.roll;
		this.hit = 0.0;
		this.bump = null;
		this.landed = 0.0;
		this.sinceJump++;
		this.boosting = boost && throttle > 0.0;
		Tune t = this.tune;

		if (jump && !this.flying && this.sinceJump > 14 && t.jump > 0.0) {
			this.vy = Math.max(this.vy, 0.0) + t.jump;
			this.sinceJump = 0;
			this.flying = true;
		}

		double dt = 1.0 / STEPS;

		for (int i = 0; i < STEPS; i++) {
			this.step(level, surface, throttle, steer, dt);
		}

		this.tilt(level, surface);
		this.air = this.flying ? this.air + 1 : 0;
		this.still = (throttle != 0.0 || steer != 0.0) && Math.hypot(this.x - this.x0, this.z - this.z0) < 0.01 ? this.still + 1 : 0;
		this.backing = this.still > 4 ? 16 : Math.max(0, this.backing - 1);
	}

	private void step(Level level, Surface surface, double throttle, double steer, double dt) {
		Tune t = this.tune;
		double a = Math.toRadians(this.yaw);
		double fx = -Math.sin(a);
		double fz = Math.cos(a);
		double forward = this.vx * fx + this.vz * fz;
		double side = -this.vx * fz + this.vz * fx;

		// Turning: quick when slow, wide when fast.
		double quick = Mth.clamp(Math.abs(forward) / t.speed, 0.0, 1.4);
		double most = Mth.lerp(Math.min(1.0, quick), t.turn * (t.climb > 0.0 ? 0.72 : 0.35), t.turn);
		most = quick > 0.5 ? Mth.lerp(Math.min(1.0, (quick - 0.5) / 0.9), most, t.turnFast) : most;
		double want = steer * most * (forward < -0.04 && throttle < 0.0 ? -1.0 : 1.0);
		this.turning += (float) ((want - this.turning) * Math.min(1.0, (this.boat ? 0.10 : 0.34) * dt));
		this.turn(level, this.turning * dt);

		// Thrust, brake, drag.
		double top = this.boosting ? t.boost : t.speed;

		if (throttle > 0.0) {
			if (forward < top * throttle) {
				forward += t.accel * (this.boosting ? 1.7 : 1.0) * throttle * Math.max(0.12, 1.0 - Math.max(0.0, forward) / top) * 1.25 * dt;
			} else {
				forward -= Math.min(forward - top * throttle, 0.016 * dt);
			}
		} else if (throttle < 0.0) {
			if (forward > 0.02) {
				forward = Math.max(0.0, forward - t.brake * dt);
			} else {
				forward = Math.max(-t.reverse, forward - t.accel * 0.5 * dt);
			}
		} else {
			forward -= forward * (this.boat ? 0.012 : 0.020) * dt;
		}

		// Sideways it slides, more so when it brakes in a turn.
		double grip = throttle < 0.0 && Math.abs(steer) > 0.1 && forward > t.speed * 0.4 ? t.slide : t.grip;
		side *= Math.exp(-grip * (this.flying ? 0.25 : 1.0) * dt);
		this.vx = forward * fx - side * fz;
		this.vz = forward * fz + side * fx;

		if (this.bounds != null) {
			this.vx += Math.max(0.0, this.bounds.minX - this.x) * 0.01 * dt - Math.max(0.0, this.x - this.bounds.maxX) * 0.01 * dt;
			this.vz += Math.max(0.0, this.bounds.minZ - this.z) * 0.01 * dt - Math.max(0.0, this.z - this.bounds.maxZ) * 0.01 * dt;
		}

		this.hang(level, surface, dt);
		this.move(level, dt);

		for (Floats.Floater one : this.boat ? this.floats : List.<Floats.Floater>of()) {
			this.touches(level, one);
		}
	}

	/** A buoy or another boat: it takes way off this one, turns it aside and never lets it through; how it gives way itself is the business of whoever moves it. */
	private void touches(Level level, Floats.Floater other) {
		Vec3 f = this.ahead();
		double a = Math.toRadians(other.yaw());
		double[] near = Floats.nearest(this.x, this.z, f.x, f.z, this.tune.reach, other.x(), other.z(), -Math.sin(a), Math.cos(a), other.half());
		double far = Math.hypot(near[0], near[1]);
		double room = this.tune.half + 0.05 + other.wide();

		if (far >= room) {
			return;
		}

		// (From it to this one; right on top of it: back the way it came.)
		double nx = far > 0.01 ? near[0] / far : -f.x;
		double nz = far > 0.01 ? near[1] / far : -f.z;
		double in = (other.vx() - this.vx) * nx + (other.vz() - this.vz) * nz;

		if (in > 0.0) {
			this.vx += nx * in * other.heavy();
			this.vz += nz * in * other.heavy();
			this.hit = Math.max(this.hit, in * other.heavy());

			if (this.bump == null || in > this.bump.speed()) {
				this.bump = new Floats.Bump(other.id(), in, -nx, -nz);
			}

			// (Struck at the bow it swings away from what it struck; dead ahead to the side it leans to already.)
			double aside = f.x * nz - f.z * nx;
			double lever = near[2] / this.tune.reach;
			this.turning += (float) (Math.signum(Math.abs(aside) > 0.02 ? aside : this.turning >= 0.0F ? 1.0 : -1.0) * lever * Math.min(1.0, 0.35 + Math.abs(aside)) * Math.min(1.6, in * 7.0));
		}

		// Out of it, a little in each moment, and never into a wall.
		double out = Math.min(room - far, 0.12);
		AABB[] boxes = this.boxes(this.x, this.y, this.z, this.yaw);
		List<VoxelShape> shapes = shapes(level, around(boxes).inflate(0.05).expandTowards(nx * out, 0.0, nz * out));
		double[] moved = shapes.isEmpty() || !free(boxes, shapes) ? new double[] {nx * out, nz * out} : this.across(boxes, shapes, nx * out, nz * out, Math.abs(nx) >= Math.abs(nz));
		this.x += moved[0];
		this.z += moved[1];
	}

	/** The spring over the ground: looks at what is below and a little ahead. */
	private void hang(Level level, Surface surface, double dt) {
		Tune t = this.tune;
		double speed = this.speed();
		double middle = this.below(level, surface, this.x, this.z);
		double best = middle;

		if (!this.boat) {
			double nx = speed > 0.05 ? this.vx / speed : this.ahead().x;
			double nz = speed > 0.05 ? this.vz / speed : this.ahead().z;
			double sum = middle == Double.NEGATIVE_INFINITY ? 0.0 : middle * 1.5;
			double weight = middle == Double.NEGATIVE_INFINITY ? 0.0 : 1.5;

			for (int i = 0; i < 6; i++) {
				double along = i == 0 ? 0.9 : i == 1 ? 0.8 + speed * 1.4 : i == 2 ? 1.0 + speed * 2.8 : i == 3 ? -0.9 : 0.2;
				double beside = i == 4 ? 0.6 : i == 5 ? -0.6 : 0.0;
				double g = this.below(level, surface, this.x + nx * along - nz * beside, this.z + nz * along + nx * beside);

				if (g == Double.NEGATIVE_INFINITY) {
					continue;
				}

				// What is higher counts more: it has to come over it.
				double w = g > middle + 0.05 && i < 3 ? 1.6 : 1.0;
				sum += g * w;
				weight += w;
				best = Math.max(best, g - 0.45);
			}

			best = weight > 0.0 ? Math.max(best == Double.NEGATIVE_INFINITY ? -1.0E9 : best, sum / weight) : Double.NEGATIVE_INFINITY;
		}

		this.ground = middle == Double.NEGATIVE_INFINITY ? best : middle;
		double gap = best == Double.NEGATIVE_INFINITY ? 99.0 : this.y - best;
		boolean was = this.flying;

		if (gap < t.hover + (this.boat ? 0.35 : 0.75) && !(this.vy > 0.12 && this.sinceJump < 8)) {
			// (Far below the fog's surface a boat comes up calmly, however deep it was.)
			double push = Math.min(t.hover - gap, 2.5) * t.spring * (gap < t.hover ? 1.6 : 0.75);
			this.vy += (push - this.vy * t.damp) * dt;
			this.flying = false;

			if (was && this.vy < -0.18) {
				this.landed = Math.max(this.landed, -this.vy);
			}
		} else {
			this.vy = Math.max(-2.2, this.vy - t.gravity * dt);
			this.flying = gap > t.hover + 1.1;
		}
	}

	/** Leans and tilts with the ground, the turn and the way it flies. */
	private void tilt(Level level, Surface surface) {
		Vec3 f = this.ahead();
		double r = this.boat ? 1.9 : 1.25;
		double front = this.below(level, surface, this.x + f.x * r, this.z + f.z * r);
		double back = this.below(level, surface, this.x - f.x * r, this.z - f.z * r);
		double right = this.below(level, surface, this.x - f.z * 0.8, this.z + f.x * 0.8);
		double left = this.below(level, surface, this.x + f.z * 0.8, this.z - f.x * 0.8);
		double nose;
		double lean = 0.0;

		if (this.flying || front == Double.NEGATIVE_INFINITY || back == Double.NEGATIVE_INFINITY) {
			nose = -Math.toDegrees(Math.atan2(this.vy, Math.max(0.5, this.speed()))) * 0.65;
		} else {
			nose = -Math.toDegrees(Math.atan2(front - back, r * 2.0));
		}

		if (!this.flying && right != Double.NEGATIVE_INFINITY && left != Double.NEGATIVE_INFINITY) {
			lean = Math.toDegrees(Math.atan2(left - right, 1.6)) * 0.7;
		}

		lean += this.turning * Mth.clamp(this.forward() / this.tune.speed, -0.4, 1.4) * this.tune.lean;
		this.pitch += (float) ((Mth.clamp(nose, -38.0, 38.0) - this.pitch) * (this.boat ? 0.10 : 0.26));
		this.roll += (float) ((Mth.clamp(lean, -34.0, 34.0) - this.roll) * (this.boat ? 0.08 : 0.24));
	}

	/** Height of what lies below a place (not of a wall there), -infinity: nothing near. */
	private double below(Level level, Surface surface, double x, double z) {
		double from = this.y + (this.boat ? 0.3 : 0.95);
		double most = surface.top(x, z);

		if (this.boat) {
			return most;
		}

		if (most > from) {
			most = Double.NEGATIVE_INFINITY;
		}

		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int bx = Mth.floor(x);
		int bz = Mth.floor(z);
		int high = Mth.floor(from);

		for (int by = high; by > high - 7; by--) {
			pos.set(bx, by, bz);
			VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);

			if (shape.isEmpty()) {
				continue;
			}

			double top = shape.max(Direction.Axis.Y, z - bz, x - bx);

			if (top == Double.NEGATIVE_INFINITY) {
				continue;
			}

			if (by == high && by + top > from) {
				// A wall: nothing to hang over.
				return Double.NEGATIVE_INFINITY;
			}

			return Math.max(most, by + top);
		}

		return most;
	}

	// --- Walls -------------------------------------------------------------------------------------

	private AABB[] boxes(double x, double y, double z, double yaw) {
		double a = Math.toRadians(yaw);
		double fx = -Math.sin(a) * this.tune.reach;
		double fz = Math.cos(a) * this.tune.reach;
		double h = this.tune.half;
		double low = this.boat ? 0.55 : 0.30;
		double high = this.boat ? 1.6 : 1.75;
		AABB[] list = new AABB[3];

		for (int i = 0; i < 3; i++) {
			double k = i - 1;
			double w = i == 1 ? h : h * 0.86;
			list[i] = new AABB(x + fx * k - w, y + low, z + fz * k - w, x + fx * k + w, y + high, z + fz * k + w);
		}

		return list;
	}

	private static List<VoxelShape> shapes(Level level, AABB around) {
		List<VoxelShape> list = new java.util.ArrayList<>();
		level.getBlockCollisions(null, around).forEach(list::add);
		Craft.forRide(level, around, list);
		return list;
	}

	private static AABB around(AABB[] boxes) {
		return boxes[0].minmax(boxes[1]).minmax(boxes[2]);
	}

	private static boolean free(AABB[] boxes, List<VoxelShape> shapes) {
		for (AABB box : boxes) {
			AABB small = box.deflate(1.0E-4);

			for (VoxelShape shape : shapes) {
				if (shape.bounds().intersects(small) && Shapes.joinIsNotEmpty(shape, Shapes.create(small), net.minecraft.world.phys.shapes.BooleanOp.AND)) {
					return false;
				}
			}
		}

		return true;
	}

	/** Turns it, if there is room; moves it aside a little if that helps. */
	private void turn(Level level, double degrees) {
		if (Math.abs(degrees) < 1.0E-4) {
			return;
		}

		float to = Mth.wrapDegrees((float) (this.yaw + degrees));
		AABB[] boxes = this.boxes(this.x, this.y, this.z, to);
		List<VoxelShape> shapes = shapes(level, around(boxes).inflate(0.5));

		if (shapes.isEmpty() || free(boxes, shapes) || !free(this.boxes(this.x, this.y, this.z, this.yaw), shapes)) {
			this.yaw = to;
			return;
		}

		for (int i = 1; i <= 3; i++) {
			for (int k = 0; k < 8; k++) {
				double a = k * Math.PI / 4.0;
				double dx = Math.cos(a) * i * 0.13;
				double dz = Math.sin(a) * i * 0.13;

				if (free(this.boxes(this.x + dx, this.y, this.z + dz, to), shapes)) {
					this.x += dx;
					this.z += dz;
					this.yaw = to;
					return;
				}
			}
		}

		// (Also one that pushes against a step it cannot get up: it has speed, but gets nowhere.)
		if (this.speed() < 0.08 || this.backing > 0) {
			this.backsOut(level, this.boxes(this.x, this.y, this.z, this.yaw), to);
		}

		this.turning *= 0.3F;
	}

	/** Wedged in with its nose or its tail where it is to turn: a little nearer in each moment to the next place with room for it, back first. */
	private void backsOut(Level level, AABB[] boxes, float to) {
		List<VoxelShape> shapes = shapes(level, around(boxes).inflate(3.6));

		for (double far = 0.5; far <= 3.1; far += 0.2) {
			for (int k = 0; k < 16; k++) {
				double a = Math.toRadians(this.yaw + 180.0F + (k % 2 == 0 ? 1 : -1) * (k + 1) / 2 * 22.5F);
				double dx = -Math.sin(a) * far;
				double dz = Math.cos(a) * far;
				double part = 0.07 / far;

				if (free(this.boxes(this.x + dx, this.y, this.z + dz, to), shapes) && free(this.boxes(this.x + dx * part, this.y, this.z + dz * part, this.yaw), shapes)) {
					this.x += dx * part;
					this.z += dz * part;
					this.vx = 0.0;
					this.vz = 0.0;
					return;
				}
			}
		}
	}

	/** Moves it one part of a tick, along walls rather than into them. */
	private void move(Level level, double dt) {
		double dx = this.vx * dt;
		double dy = this.vy * dt;
		double dz = this.vz * dt;
		AABB[] boxes = this.boxes(this.x, this.y, this.z, this.yaw);
		List<VoxelShape> shapes = shapes(level, around(boxes).inflate(0.05).expandTowards(dx, dy, dz).expandTowards(0.0, 1.2, 0.0));

		if (shapes.isEmpty()) {
			this.x += dx;
			this.y += dy;
			this.z += dz;
			return;
		}

		// In something already (set down there, or a door closed on it): out of it, upwards or aside.
		if (!free(boxes, shapes)) {
			this.squeeze(level, boxes);
			return;
		}

		double my = collide(Direction.Axis.Y, boxes, shapes, dy);
		shift(boxes, 0.0, my, 0.0);

		if (Math.abs(my - dy) > 1.0E-6) {
			if (dy < -0.2 * dt) {
				this.landed = Math.max(this.landed, -this.vy);
			}

			this.vy = dy < 0.0 ? Math.max(0.0, -this.vy * 0.2) : 0.0;
		}

		boolean xFirst = Math.abs(dx) >= Math.abs(dz);
		double[] moved = this.across(boxes, shapes, dx, dz, xFirst);
		double lost = Math.abs(dx - moved[0]) + Math.abs(dz - moved[1]);

		if (lost > 1.0E-5 && this.tune.climb > 0.0) {
			// A step it can climb: up a little now, further in the next moments.
			double up = 0.0;

			for (double lift = 0.15; lift <= this.tune.climb; lift += 0.15) {
				AABB[] over = boxes.clone();

				for (int i = 0; i < 3; i++) {
					over[i] = over[i].move(moved[0], lift, moved[1]);
				}

				if (!free(over, shapes)) {
					break;
				}

				double[] more = this.across(over.clone(), shapes, dx - moved[0], dz - moved[1], xFirst);

				if (Math.abs(more[0]) + Math.abs(more[1]) > lost * 0.6) {
					up = lift;
					break;
				}
			}

			if (up > 0.0) {
				this.y += Math.min(up, 0.24);
				this.vy = Math.max(this.vy, 0.10);
				this.x += moved[0];
				this.z += moved[1];
				this.y += my;
				// (It loses a little of its way, no more.)
				this.vx *= 0.985;
				this.vz *= 0.985;
				return;
			}
		}

		this.x += moved[0];
		this.y += my;
		this.z += moved[1];

		if (Math.abs(dx - moved[0]) > 1.0E-6) {
			this.hit = Math.max(this.hit, Math.abs(this.vx));
			this.vx = -this.vx * 0.22;
			this.vz *= 0.94;
		}

		if (Math.abs(dz - moved[1]) > 1.0E-6) {
			this.hit = Math.max(this.hit, Math.abs(this.vz));
			this.vz = -this.vz * 0.22;
			this.vx *= 0.94;
		}
	}

	private double[] across(AABB[] boxes, List<VoxelShape> shapes, double dx, double dz, boolean xFirst) {
		double mx;
		double mz;

		if (xFirst) {
			mx = collide(Direction.Axis.X, boxes, shapes, dx);
			shift(boxes, mx, 0.0, 0.0);
			mz = collide(Direction.Axis.Z, boxes, shapes, dz);
			shift(boxes, 0.0, 0.0, mz);
		} else {
			mz = collide(Direction.Axis.Z, boxes, shapes, dz);
			shift(boxes, 0.0, 0.0, mz);
			mx = collide(Direction.Axis.X, boxes, shapes, dx);
			shift(boxes, mx, 0.0, 0.0);
		}

		shift(boxes, -mx, 0.0, -mz);
		return new double[] {mx, mz};
	}

	private static double collide(Direction.Axis axis, AABB[] boxes, List<VoxelShape> shapes, double way) {
		for (AABB box : boxes) {
			if (Math.abs(way) < 1.0E-7) {
				return 0.0;
			}

			way = Shapes.collide(axis, box, shapes, way);
		}

		return way;
	}

	private static void shift(AABB[] boxes, double dx, double dy, double dz) {
		for (int i = 0; i < boxes.length; i++) {
			boxes[i] = boxes[i].move(dx, dy, dz);
		}
	}

	private void squeeze(Level level, AABB[] boxes) {
		List<VoxelShape> shapes = shapes(level, around(boxes).inflate(1.6));

		for (double far = 0.1; far < 1.6; far += 0.15) {
			for (int k = 0; k < 9; k++) {
				double a = k * Math.PI / 4.0;
				double dx = k == 0 ? 0.0 : Math.cos(a) * far;
				double dz = k == 0 ? 0.0 : Math.sin(a) * far;
				double dy = k == 0 ? far : 0.0;
				AABB[] there = boxes.clone();
				shift(there, dx, dy, dz);

				if (free(there, shapes)) {
					// (Not at once: it is pushed out.)
					double part = Math.min(1.0, 0.22 / far);
					this.x += dx * part;
					this.y += dy * part;
					this.z += dz * part;
					this.vx *= 0.7;
					this.vz *= 0.7;
					this.vy = Math.max(0.0, this.vy);
					return;
				}
			}
		}

		this.y += 0.2;
		this.vy = 0.0;
	}

	/** Whether it has room at a place. */
	public boolean fits(Level level, double x, double y, double z, float yaw) {
		AABB[] boxes = this.boxes(x, y, z, yaw);
		return free(boxes, shapes(level, around(boxes)));
	}

	/** The nearest place round a point (on ground the like of it) where it has room, or null. */
	public static @Nullable Vec3 room(Level level, Vec3 near, float yaw, double least, double most) {
		RideBody probe = new RideBody(false);

		for (double r = least; r <= most; r += 0.75) {
			for (int k = 0; k < 16; k++) {
				double a = Math.toRadians(yaw + (k % 2 == 0 ? 1 : -1) * (k + 1) / 2 * 22.5);
				double x = near.x - Math.sin(a) * r;
				double z = near.z + Math.cos(a) * r;

				for (double up = 1.5; up >= -2.5; up -= 1.0) {
					probe.put(x, near.y + up, z, yaw);
					double g = probe.below(level, Surface.NONE, x, z);

					if (g != Double.NEGATIVE_INFINITY && Math.abs(g - near.y) < 2.6 && probe.fits(level, x, g + SPEEDER.hover, z, yaw)) {
						return new Vec3(x, g + SPEEDER.hover, z);
					}
				}
			}
		}

		return null;
	}
}
