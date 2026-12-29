package com.phiro.sabercraft.voyage.vehicle;

import java.util.Collection;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: someone who drives a speeder along a course: looks ahead along the line, slows down before
 * bends, steers round what stands in the way and round others, and finds back when stuck. Moves like
 * the player's own ({@link RideBody}); two actors are led by it, the speeder and who sits on it.
 */
public final class Rider {
	public final RideBody body = new RideBody(false);
	public final Course course;
	public final Actor craft;
	public final @Nullable Actor person;
	/** How far along the course (points of its line). */
	public double along;
	/** How fast it drives: 1 as fast as the speeder goes without a boost. */
	public double pace = 1.0;
	/** Drives a race: boosts wherever it is straight enough and brakes late; pace 1 is about as well as the course can be driven. */
	public boolean racer;
	/** Not faster than that, whatever its pace (0: it stops). */
	public double limit = 10.0;
	/** Drives beside the line, blocks to the right. */
	public double lane;
	public boolean finished;
	private int stuck;
	/** The furthest it has come, and how long it has not got any further. */
	private double furthest;
	private int still;
	private int dodge;
	private double dodgeSide;
	private int jolt;
	/** For the tests: hard knocks, ticks off the road, how close somebody else came at the least, how often it was stuck. */
	private int knocks;
	private int beside;
	private double nearest = 99.0;
	private double aside;
	private double widest;
	/** The same behind the line; and how far round again it has rolled there. */
	private double after = 99.0;
	private double rolled;
	private int fetched;

	/** The actors are cast by whoever makes it ({@code speeder:N} and the person). */
	public Rider(Course course, Actor craft, @Nullable Actor person, double along, double lane) {
		this.course = course;
		this.craft = craft;
		this.person = person;
		this.along = along;
		this.lane = lane;
	}

	/** Sets it down at its place on the line. */
	public void place(VoyageSession s) {
		float yaw = this.course.yaw(this.along);
		Vec3 at = this.beside(this.along);
		Vec3 world = s.world(at);
		this.body.put(world.x, world.y + 0.55, world.z, yaw);
		this.show(s);
	}

	private Vec3 beside(double along) {
		float yaw = this.course.yaw(along);
		double a = Math.toRadians(yaw);
		// (Through a bend everybody keeps a little nearer to the middle, but each on their own side.)
		double lane = this.racer && this.along > 12.0 ? this.lane * Mth.clamp(1.1 - Math.max(this.course.bend(this.along), this.course.bend(this.along - 9.0)) / 110.0, 0.55, 1.0) : this.lane;
		return this.course.at(along).add(-Math.cos(a) * lane, 0.0, -Math.sin(a) * lane);
	}

	/** Something hit it: it staggers for a moment. */
	public void jolt(int ticks) {
		this.jolt = Math.max(this.jolt, ticks);
	}

	public Vec3 pos(VoyageSession s) {
		return s.local(this.body.pos());
	}

	/** A tick on its way; others: whom it does not run into. */
	public void tick(VoyageSession s, Collection<Rider> others, @Nullable Vec3 player) {
		ServerLevel level = s.level();
		Vec3 here = this.pos(s);
		this.along = this.course.follow(here, this.along);

		if (this.along >= this.course.length() - 1.5) {
			this.finished = true;
		}

		Vec3 on = this.body.pos();

		// (Land that is still being made counts as loaded already, but it bears nobody yet.)
		if (level.getChunkSource().getChunkNow(Mth.floor(on.x) >> 4, Mth.floor(on.z) >> 4) == null) {
			double far = Math.min(this.pace, this.limit) * 0.5;

			// (Who has stopped stays where they are, and not on the road.)
			if (far <= 0.0) {
				this.show(s);
				return;
			}

			// Far from everybody: it goes along its side of the line, nobody sees how.
			this.along += far;
			Vec3 to = this.beside(this.along);
			OsmaraMap map = OsmaraMap.get();
			double y = Math.max(to.y, map.surface((int) to.x, (int) to.z) + 1.0);
			Vec3 world = s.world(new Vec3(to.x, y + 0.55, to.z));
			this.body.put(world.x, world.y, world.z, this.course.yaw(this.along));
			this.show(s);
			return;
		}

		double speed = this.body.speed();
		Vec3 aim = this.beside(Math.min(this.course.length(), this.along + (this.racer ? 2.5 + speed * 5.0 : 3.0 + speed * 6.5)));
		float want = Where.look(here, aim);
		double off = Mth.wrapDegrees(want - this.body.yaw);

		// Over the line it rolls out round the first bend, each on its own side (to turn round for a point behind it would take it into the others).
		if (this.racer && this.finished) {
			boolean round = this.course.at(0.0).distanceTo(this.course.at(this.course.length())) < 6.0;
			this.rolled = round ? this.course.follow(here, this.rolled) : 0.0;
			off = Mth.wrapDegrees((round ? Where.look(here, this.beside(this.rolled + 3.0 + speed * 4.0)) : this.course.yaw(this.course.length())) - this.body.yaw);

			if (speed < 0.25) {
				off = 0.0;
			}
		}

		// Who drives close beside it: a little room.
		for (Rider other : others) {
			if (other != this) {
				off += this.apart(here, other.pos(s));
			}
		}

		if (player != null) {
			off += this.apart(here, player) * 0.7;
		}

		// Something in the way: round it, on the side with more room.
		if (this.dodge > 0) {
			this.dodge--;
			off += this.dodgeSide * 30.0;
		} else if (speed > 0.25 && (s.age() + this.craft.id & 1) == 0) {
			double far = 5.0 + speed * 11.0;
			double middle = this.look(level, 0.0, far);

			if (middle < far) {
				double left = this.look(level, -17.0, far);
				double right = this.look(level, 17.0, far);
				this.dodgeSide = Math.abs(left - right) < 0.5 ? Math.signum(off == 0.0 ? 1.0 : off) : right > left ? 1.0 : -1.0;
				this.dodge = 5;
			}
		}

		double steer = Mth.clamp(off / 24.0, -1.0, 1.0);
		double bend = this.course.bend(this.along);
		double pace = Math.min(this.pace, this.limit);
		double top = pace * Mth.clamp(1.28 - bend / 95.0, 0.42, 1.0) * (Math.abs(off) > 50.0 ? 0.5 : 1.0);
		double throttle = this.finished || top <= 0.0 ? speed > 0.15 ? -0.6 : 0.0 : speed > top * this.body.tune().speed() * 1.25 ? -1.0 : Math.min(1.0, top);
		boolean boost = !this.finished && pace > 1.0 && bend < 28.0 && Math.abs(off) < 14.0;

		if (this.racer && !this.finished && pace > 0.0) {
			double most = pace * Mth.clamp(1.80 - bend / 62.0, 0.60, 1.62) * (Math.abs(off) > 50.0 ? 0.5 : 1.0);
			throttle = speed > most + 0.22 ? -1.0 : speed > most ? 0.0 : 1.0;
			boost = speed < most && most > 0.95 && Math.abs(off) < 16.0;
		}

		if (this.jolt > 0) {
			this.jolt--;
			throttle = 0.0;
			steer = Math.sin(this.jolt * 0.9) * 0.8;
			boost = false;
		}

		this.body.tick(level, RideBody.Surface.NONE, throttle, steer, boost, false);

		if (!this.finished) {
			Vec3 line = this.course.at(this.along);
			this.aside = Math.hypot(here.x - line.x, here.z - line.z);
			this.knocks += this.body.hit > 0.22 ? 1 : 0;
			this.beside += this.aside > 5.4 ? 1 : 0;
			this.widest = Math.max(this.widest, this.aside);
		}

		for (Rider other : others) {
			if (other != this && this.finished) {
				this.after = Math.min(this.after, other.pos(s).distanceTo(here));
			} else if (other != this && !other.finished) {
				this.nearest = Math.min(this.nearest, other.pos(s).distanceTo(here));
			}
		}

		// Pace over 1 is a better speeder, as far as its boost does not do it.
		if (!this.racer && !this.finished && pace > 1.0 && !boost) {
			this.body.vx *= 1.0 + (pace - 1.0) * 0.02;
			this.body.vz *= 1.0 + (pace - 1.0) * 0.02;
		}

		// Stuck: back onto the line a little further on.
		this.stuck = speed < 0.12 && !this.finished && top > 0.2 && this.jolt == 0 ? this.stuck + 1 : 0;

		if (this.along > this.furthest + 0.4 || this.along < this.furthest - 12.0) {
			this.furthest = this.along;
			this.still = 0;
		} else if (!this.finished && top > 0.2 && this.jolt == 0) {
			// (Trembling against a rock is standing still, too.)
			this.still++;
		}

		if (this.stuck > 45 || this.still > 60 || this.body.y < s.origin().getY() + this.course.at(this.along).y - 14.0) {
			this.stuck = 0;
			this.still = 0;
			this.fetched++;
			this.along = Math.min(this.course.length(), this.along + 4.0);
			this.place(s);
			Vec3 f = this.body.ahead();
			this.body.vx = f.x * 0.6;
			this.body.vz = f.z * 0.6;
		}

		this.show(s);
	}

	/** How far it is from the middle of the road. */
	public double aside() {
		return this.aside;
	}

	/** For the tests: how cleanly it drove. */
	public String tell() {
		return String.format(java.util.Locale.ROOT, "(%d knocks, %d off the road, at most %.1f from the middle, %d stuck, nearest %.1f, behind the line %.1f)", this.knocks, this.beside, this.widest, this.fetched, this.nearest, this.after);
	}

	private double apart(Vec3 here, Vec3 other) {
		Vec3 d = other.subtract(here);
		double far = d.horizontalDistance();

		if (far > 4.5 || Math.abs(d.y) > 3.0) {
			return 0.0;
		}

		Vec3 f = this.body.ahead();
		double side = -d.x * f.z + d.z * f.x;
		return (side >= 0.0 ? -1.0 : 1.0) * (4.5 - far) * 7.0;
	}

	/** How far it is free ahead, that many degrees aside. */
	private double look(ServerLevel level, double degrees, double far) {
		double a = Math.toRadians(this.body.yaw + degrees);
		Vec3 from = this.body.pos().add(0.0, 1.25, 0.0);
		Vec3 to = from.add(-Math.sin(a) * far, Math.tan(Math.toRadians(-this.body.pitch * 0.7)) * far, Math.cos(a) * far);
		HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));

		if (hit.getType() == HitResult.Type.MISS || this.racer && this.climbs(level, hit.getLocation(), a)) {
			return far;
		}

		return hit.getLocation().distanceTo(from);
	}

	/** Whether what a look ahead met is only the ground that rises there: nothing one has to go round. */
	private boolean climbs(ServerLevel level, Vec3 at, double a) {
		double before = this.top(level, at.x + Math.sin(a) * 0.7, at.y, at.z - Math.cos(a) * 0.7);
		double there = this.top(level, at.x - Math.sin(a) * 0.3, at.y, at.z + Math.cos(a) * 0.3);
		return there - before < 1.3;
	}

	/** The top of what is solid at a place, looked for from a height upwards or down. */
	private double top(ServerLevel level, double x, double y, double z) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
		int from = pos.getY();

		while (pos.getY() < from + 4 && !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
			pos.move(0, 1, 0);
		}

		for (int i = 0; i < 8; i++) {
			var shape = level.getBlockState(pos).getCollisionShape(level, pos);

			if (!shape.isEmpty()) {
				return pos.getY() + shape.max(net.minecraft.core.Direction.Axis.Y);
			}

			pos.move(0, -1, 0);
		}

		return pos.getY();
	}

	private void show(VoyageSession s) {
		Vec3 at = this.pos(s);
		seat(this.craft, this.person, at, this.body.yaw, this.body.pitch, this.body.roll);
		this.craft.progress = (float) Math.min(1.0, this.body.speed() / 1.6);
		this.craft.moved = (float) this.body.speed();
	}

	/** Puts a speeder and who sits on it at a place (planet's map; the middle of its underside). */
	public static void seat(Actor craft, @Nullable Actor person, Vec3 at, float yaw, float pitch, float roll) {
		craft.x = at.x;
		craft.y = at.y;
		craft.z = at.z;
		craft.yaw = yaw;
		craft.headYaw = yaw;
		craft.pitch = pitch;
		craft.roll = roll;

		if (person != null) {
			person.x = at.x;
			person.y = at.y;
			person.z = at.z;
			person.yaw = yaw;
			person.pitch = pitch;
			person.roll = roll;
			person.headYaw = yaw;
			person.pose = Actor.Pose.RIDE;
		}
	}
}
