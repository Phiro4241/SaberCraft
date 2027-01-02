package com.phiro.sabercraft.voyage.force;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Brain;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: a thing of some weight that the Force lifts, carries and throws: a crate, a slab, a
 * load that hangs from a crane. It is a solid {@link Actor}: one stands on it, bolts end at it.
 *
 * <ul>
 * <li>Free ({@code Force.movable(s, "m5.crate", "crate", where, 1)}): held with the pull key it
 * floats before the player; let go of it falls. Pushed it flies, and knocks over whom it meets.
 * With {@link #to} it finds its place when it comes near it.</li>
 * <li>On a rail ({@link #rail}): it moves only between where it stands and a second point: a slab
 * that is lifted, a block in its groove, a load on its beam. Let go of it stays, or goes back by
 * itself ({@link #sinks}).</li>
 * </ul>
 */
public final class Movable {
	/** On {@link Actor#state}: the player holds it now; it is in its place. */
	public static final int GRIPPED = 1 << 25;
	public static final int PLACED = 1 << 26;

	private static final double GRAVITY = 0.06;
	/** From how near it goes to its place by itself. */
	private static final double DRAWN = 1.7;

	private record Slot(Where where, @Nullable Consumer<VoyageSession> then) {
	}

	public final String id;
	public final Actor actor;
	/** 1: a crate; 2: goes half as fast and costs twice as much; .5: a trifle. */
	public final double weight;
	final Where start;
	private final String quest;
	private final List<Slot> slots = new ArrayList<>();
	private double vx;
	private double vy;
	private double vz;
	private boolean ground;
	private boolean flying;
	private int rest;
	private int still;
	private @Nullable Slot in;
	private boolean again;
	private boolean held;
	// On a rail.
	private @Nullable Vec3 to;
	private double share;
	private double pace;
	private double sinks;
	private boolean locks = true;
	private @Nullable Consumer<VoyageSession> arrived;

	public Movable(String id, Actor actor, double weight, Where start, String quest) {
		this.id = id;
		this.actor = actor;
		this.weight = Math.max(0.2, weight);
		this.start = start;
		this.quest = quest;
		actor.solid = true;
		actor.safe = true;
		actor.attentive = false;
		actor.body(0.5F, 1.0F);
	}

	// --- How it is made -------------------------------------------------------------------------------------------

	/** Half its width and its height in blocks (by itself a crate of one block). */
	public Movable size(double half, double height) {
		this.actor.body((float) half, (float) height);
		return this;
	}

	/** It belongs there: near that mark it settles into it, and {@code then} happens. More than one: whichever it comes to. */
	public Movable to(String mark, @Nullable Consumer<VoyageSession> then) {
		return this.to(Where.of(mark), then);
	}

	public Movable to(Where where, @Nullable Consumer<VoyageSession> then) {
		this.slots.add(new Slot(where, then));
		return this;
	}

	/** It can be taken out of its place again (else it stays there for good). */
	public Movable again() {
		this.again = true;
		this.locks = false;
		return this;
	}

	/** It moves only between its start and that point; {@code then} when it has arrived there (it stays there, see {@link #again}). */
	public Movable rail(Vec3 to, @Nullable Consumer<VoyageSession> then) {
		this.to = to;
		this.arrived = then;
		return this;
	}

	/** Let go of it goes back along its rail, that many blocks a second. */
	public Movable sinks(double speed) {
		this.sinks = speed / 20.0;
		return this;
	}

	// --- What one asks of it ------------------------------------------------------------------------------------------

	/** Whether the player holds it now. */
	public boolean held() {
		return this.held;
	}

	/** Whether it is in its place (one of {@link #to}, the end of its {@link #rail}). */
	public boolean placed() {
		return this.in != null || this.to != null && this.share >= 0.999;
	}

	/** Which of its places it is in (0 the first), or -1. */
	public int slot() {
		return this.in == null ? -1 : this.slots.indexOf(this.in);
	}

	/** Whether it is still to be brought somewhere. */
	public boolean wanted() {
		return !this.slots.isEmpty() && this.in == null;
	}

	/** How far along its rail it is (0..1). */
	public double share() {
		return this.share;
	}

	public void share(double share) {
		this.share = Mth.clamp(share, 0.0, 1.0);
	}

	/** Back to where it stood. */
	public void reset() {
		this.actor.at(this.start);
		this.vx = 0.0;
		this.vy = 0.0;
		this.vz = 0.0;
		this.share = 0.0;
		this.pace = 0.0;
		this.in = null;
		this.held = false;
		this.flying = false;
		this.rest = 0;
		this.actor.state &= ~(GRIPPED | PLACED);
	}

	/** Whether the Force can take it now. */
	public boolean free() {
		return !this.placed() || this.again || this.to != null && !this.locks;
	}

	public Vec3 middle() {
		return this.actor.pos().add(0.0, this.actor.height * this.actor.scale * 0.5, 0.0);
	}

	// --- What the Force does with it --------------------------------------------------------------------------------------

	public void grip(VoyageSession s) {
		this.held = true;
		this.in = null;
		this.rest = 0;
		this.still = 0;
		this.flying = false;
		this.actor.state |= GRIPPED;
		this.actor.state &= ~PLACED;
	}

	public void release() {
		this.held = false;
		this.rest = 0;
		this.actor.state &= ~GRIPPED;
		this.vx *= 0.5;
		this.vz *= 0.5;
		this.vy = Math.min(this.vy, 0.05);
	}

	/** Pushed that way ({@code strength} 0..1). */
	public void push(VoyageSession s, Vec3 way, double strength) {
		if (this.to != null) {
			Vec3 rail = this.to.subtract(this.start.at());
			this.pace += rail.normalize().dot(way.normalize()) * (0.16 + 0.22 * strength) / this.weight;
			return;
		}

		double speed = (0.55 + 0.6 * strength) / Math.sqrt(this.weight);
		this.in = null;
		this.actor.state &= ~PLACED;
		this.vx = way.x * speed;
		this.vz = way.z * speed;
		this.vy = Math.max(0.12, way.y * speed + 0.12);
		this.ground = false;
		this.flying = true;
		this.rest = 0;
	}

	/** One tick; {@code want}: where the player holds it (its middle), or null. */
	public void tick(VoyageSession s, @Nullable Vec3 want) {
		Vec3 before = this.actor.pos();

		if (this.to != null) {
			this.slide(s, want);
		} else if (this.held && want != null) {
			this.carry(s, want);
		} else if (this.in == null && this.rest < 10) {
			this.fly(s);
		} else if (this.in == null && s.time() % 20 == this.actor.id % 20 && !this.stands(s)) {
			// What it stood on is gone.
			this.rest = 0;
			this.ground = false;
		}

		this.actor.driven = (float) this.actor.pos().distanceTo(before);
	}

	private void slide(VoyageSession s, @Nullable Vec3 want) {
		Vec3 from = this.start.at();
		Vec3 way = this.to.subtract(from);
		double length = Math.max(0.01, way.length());
		boolean was = this.share >= 0.999;

		if (was && this.locks) {
			return;
		}

		if (this.held && want != null) {
			double goal = want.subtract(0.0, this.actor.height * this.actor.scale * 0.5, 0.0).subtract(from).dot(way) / (length * length);
			double most = 0.16 / this.weight;
			this.pace = Mth.clamp((Mth.clamp(goal, 0.0, 1.0) - this.share) * length * 0.3, -most, most);
		} else if (this.sinks > 0.0) {
			this.pace = Math.max(-this.sinks, this.pace - 0.03);
		} else {
			this.pace *= 0.9;
		}

		this.share = Mth.clamp(this.share + this.pace / length, 0.0, 1.0);
		Vec3 at = from.add(way.scale(this.share));
		boolean stopped = this.share <= 0.0 && this.pace < -0.12 || this.share >= 1.0 && this.pace > 0.12;

		if (stopped) {
			s.sound("voyage.door_stone", at, 0.6F, 1.2F);
			s.effect("dust", at, 0.5);
		}

		if (this.share <= 0.0 || this.share >= 1.0) {
			this.pace = 0.0;
		}

		this.actor.x = at.x;
		this.actor.y = at.y;
		this.actor.z = at.z;

		if (!was && this.share >= 0.999) {
			this.share = 1.0;

			if (this.locks) {
				this.held = false;
				this.actor.state &= ~GRIPPED;
				this.actor.state |= PLACED;
			}

			s.sound("voyage.lift_stop", at, 0.8F, 1.0F);

			if (this.arrived != null) {
				s.asQuest(this.quest, () -> this.arrived.accept(s));
			}
		}
	}

	private void carry(VoyageSession s, Vec3 want) {
		Vec3 goal = want.subtract(0.0, this.actor.height * this.actor.scale * 0.5, 0.0);
		Slot near = null;

		for (Slot slot : this.slots) {
			if (slot.where.at().distanceTo(goal) < DRAWN) {
				near = slot;
				goal = slot.where.at();
			}
		}

		Vec3 round = this.round(s, goal);

		if (round != null) {
			goal = round;
			this.still = 0;
		}

		Vec3 off = goal.subtract(this.actor.pos());
		double most = 0.5 / Math.sqrt(this.weight);
		Vec3 speed = off.scale(0.28);
		speed = speed.length() > most ? speed.normalize().scale(most) : speed;
		this.vx += (speed.x - this.vx) * 0.5;
		this.vy += (speed.y - this.vy) * 0.5;
		this.vz += (speed.z - this.vz) * 0.5;
		this.move(s);
		this.actor.yaw = Mth.approachDegrees(this.actor.yaw, near != null ? near.where.yaw() : this.actor.yaw, 6.0F);

		if (near != null && round == null && off.length() < 0.35 && ++this.still > 4) {
			this.settle(s, near);
		} else if (near == null) {
			this.still = 0;
		}
	}

	/** Whoever turns round with it stands in its way: past them then, on the side it is on. Null: the way there is straight. */
	private @Nullable Vec3 round(VoyageSession s, Vec3 goal) {
		if (!s.on(this.actor.place)) {
			return null;
		}

		Vec3 me = s.pos();
		Vec3 at = this.actor.pos();

		if (at.y > me.y + 1.9 || at.y + this.actor.height < me.y) {
			return null;
		}

		Vec3 way = goal.subtract(at).multiply(1.0, 0.0, 1.0);
		double length = way.length();
		Vec3 to = me.subtract(at).multiply(1.0, 0.0, 1.0);
		double along = length < 0.5 ? 0.0 : to.dot(way) / length;

		if (along <= 0.0 || along >= length) {
			return null;
		}

		Vec3 ahead = way.scale(1.0 / length);
		Vec3 beside = ahead.scale(along).subtract(to);
		double room = this.actor.radius * 1.3 + 0.5;

		if (beside.length() >= room) {
			return null;
		}

		Vec3 side = beside.length() < 0.05 ? new Vec3(-ahead.z, 0.0, ahead.x) : beside.normalize();
		return new Vec3(me.x, goal.y, me.z).add(side.scale(room + 0.5)).add(ahead.scale(0.4));
	}

	private void settle(VoyageSession s, Slot slot) {
		this.in = slot;
		this.held = false;
		this.flying = false;
		this.vx = 0.0;
		this.vy = 0.0;
		this.vz = 0.0;
		this.actor.x = slot.where.at().x;
		this.actor.y = slot.where.at().y;
		this.actor.z = slot.where.at().z;
		this.actor.yaw = slot.where.yaw();
		this.actor.state &= ~GRIPPED;
		this.actor.state |= PLACED;
		s.sound("voyage.lift_stop", this.actor.pos(), 0.9F, 1.1F);
		s.effect("dust", this.actor.pos(), 0.6);

		if (slot.then != null) {
			s.asQuest(this.quest, () -> slot.then.accept(s));
		}
	}

	private void fly(VoyageSession s) {
		if (!s.on(this.actor.place)) {
			return;
		}

		double fast = Math.sqrt(this.vx * this.vx + this.vy * this.vy + this.vz * this.vz);
		this.vy = (this.vy - GRAVITY) * 0.98;
		double down = this.vy;
		boolean before = this.ground;
		this.move(s);

		if (this.ground) {
			this.vx *= 0.62;
			this.vz *= 0.62;

			if (!before && down < -0.22) {
				s.sound("story.body_fall", this.actor.pos(), 1.0F, 0.6F);
				s.effect("dust", this.actor.pos(), 0.7);
			}
		} else {
			this.vx *= 0.97;
			this.vz *= 0.97;
		}

		if (this.flying && fast > 0.28) {
			this.knock(s, fast);
		}

		if (this.ground && this.vx * this.vx + this.vz * this.vz < 4.0E-4) {
			this.rest++;
			this.flying = false;

			// Come to rest at its place, or nearly: it slips into it.
			for (Slot slot : this.slots) {
				if (this.rest > 3 && slot.where.at().distanceTo(this.actor.pos()) < 1.0) {
					this.settle(s, slot);
					return;
				}
			}
		} else {
			this.rest = 0;
		}

		// Out of the world, or somewhere it cannot be got back from.
		if (this.actor.y < this.start.at().y - 40.0 || this.actor.y < -8.0) {
			s.effect("mist", this.start.at().add(0.0, 0.6, 0.0), 0.8);
			this.reset();
		}
	}

	/** Whom it meets in flight. */
	private void knock(VoyageSession s, double fast) {
		AABB box = this.actor.box().inflate(0.15);

		for (Actor other : s.around(this.middle(), 3.0)) {
			if (other != this.actor && !other.safe && !other.down() && other.side != Actor.Side.FRIEND && other.box().intersects(box)) {
				Vec3 from = this.actor.pos().subtract(this.vx * 4.0, 0.0, this.vz * 4.0);
				Fights.hit(s, other, new Brain.Hit(Brain.Kind.THROWN, (float) Mth.clamp(16.0 * fast * Math.sqrt(this.weight), 4.0, 20.0), from, true));
				this.vx *= -0.2;
				this.vz *= -0.2;
				this.flying = false;
				s.sound("story.armour_hit", this.actor.pos(), 1.0F, 0.6F);
				return;
			}
		}
	}

	private boolean stands(VoyageSession s) {
		return !this.clear(s, this.actor.box().move(0.0, -0.06, 0.0));
	}

	/** Moves by its speed as far as there is room, axis by axis. */
	private void move(VoyageSession s) {
		double length = Math.max(Math.abs(this.vx), Math.max(Math.abs(this.vy), Math.abs(this.vz)));
		int steps = Math.max(1, (int) Math.ceil(length / 0.25));
		this.ground = false;

		for (int i = 0; i < steps; i++) {
			if (!this.shift(s, 0.0, this.vy / steps, 0.0)) {
				this.ground = this.vy < 0.0;
				this.vy = 0.0;
			}

			if (!this.shift(s, this.vx / steps, 0.0, 0.0)) {
				this.vx *= -0.15;
			}

			if (!this.shift(s, 0.0, 0.0, this.vz / steps)) {
				this.vz *= -0.15;
			}
		}
	}

	private boolean shift(VoyageSession s, double x, double y, double z) {
		if (x == 0.0 && y == 0.0 && z == 0.0) {
			return true;
		}

		AABB box = this.actor.box();
		AABB there = box.move(x, y, z);

		if (this.clear(s, there)) {
			this.actor.x += x;
			this.actor.y += y;
			this.actor.z += z;
			return true;
		}

		if (y < 0.0) {
			// The last bit down to the ground.
			for (double part = 0.5; part > 0.02; part *= 0.5) {
				if (this.clear(s, this.actor.box().move(0.0, y * part, 0.0))) {
					this.actor.y += y * part;
				}
			}
		} else if (y == 0.0 && this.held && this.clear(s, there.move(0.0, 0.3, 0.0))) {
			// Held it goes up over a low edge.
			this.actor.x += x;
			this.actor.y += 0.3;
			this.actor.z += z;
			return true;
		}

		if (this.held && this.walled(s, box)) {
			// It was put into something: out of it, whichever way.
			this.actor.x += x;
			this.actor.y += y;
			this.actor.z += z;
			return true;
		}

		return false;
	}

	private boolean walled(VoyageSession s, AABB box) {
		return !s.level(this.actor.place).noCollision(box.deflate(0.02).move(Vec3.atLowerCornerOf(s.origin(this.actor.place))));
	}

	/** Whether a body has room there: walls, other things, the player. */
	private boolean clear(VoyageSession s, AABB box) {
		if (this.walled(s, box)) {
			return false;
		}

		AABB thin = box.deflate(0.02);

		for (Actor other : s.actors()) {
			if (other.solid && other != this.actor && other.place.equals(this.actor.place) && other.box().intersects(thin)
					&& !other.box().intersects(this.actor.box().deflate(0.04))) {
				return false;
			}
		}

		AABB player = s.player().getBoundingBox().move(Vec3.atLowerCornerOf(s.origin()).scale(-1.0)).inflate(0.12, 0.0, 0.12);
		return !s.on(this.actor.place) || !player.intersects(thin);
	}
}
