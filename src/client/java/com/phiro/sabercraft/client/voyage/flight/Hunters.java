package com.phiro.sabercraft.client.voyage.flight;

import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: the fighters that come after one into the wreck. They fly by what they see: behind the player on her own
 * track, a moment later than she did; round whatever hangs in the way as long as they notice it in time; past her when
 * they are too fast, and then before her guns; out where the ship is open. Nobody appears or is gone before one's eyes:
 * they come from behind, where nobody looks, and leave through an opening.
 */
final class Hunters {
	/** What they are at (Ship.step). */
	private static final int BEHIND = 0;
	private static final int AHEAD = 1;
	/** Half as wide as what must not touch anything. */
	private static final double SIZE = 2.5;
	/** How hard they can pull across, and how fast they get. */
	private static final double PULL = 0.17;
	private static final double SLIDE = 0.95;

	private final SortieBattle of;
	private final Route way;
	/** Where the player flew (left, up), ring by ring. */
	private final double[][] track;

	Hunters(SortieBattle of, Route way) {
		this.of = of;
		this.way = way;
		this.track = new double[way.rings][];
	}

	/** Remembers where the player has just been. */
	void mark(Vec3 me, double along) {
		Route.Place p = this.way.place(me, along);
		this.track[(int) Mth.clamp(p.along() / Route.STEP, 0, this.track.length - 1)] = new double[] {p.left(), p.up()};
	}

	/** Two more of them, from wherever one cannot see them come. */
	void come() {
		int there = 0;

		for (Ship ship : this.of.ships) {
			there += ship.kind == Ship.Kind.SPRAT && ship.mode == Ship.Mode.LANE ? 1 : 0;
		}

		if (there > 1) {
			return;
		}

		double me = this.of.along;

		double from = this.hidden(me);

		if (from > 0.0) {
			for (int i = 0; i < 2; i++) {
				if (from - i * 16.0 > 1.0) {
					this.ship(from - i * 16.0, i);
				}
			}

			this.of.out.sound("voyage.tie_pass", this.way.at(Math.max(0.0, me - 50.0)), 1.1, 1.25);
		}
	}

	private void ship(double along, int number) {
		Vec3 at = this.way.at(along);
		Vec3 on = this.way.way(along);
		Ship ship = new Ship(Ship.Kind.SPRAT, true, at, (float) Math.toDegrees(Math.atan2(-on.x, on.z)), (float) -Math.toDegrees(Math.atan2(on.y, on.horizontalDistance())));
		ship.mode = Ship.Mode.LANE;
		ship.step = BEHIND;
		ship.along = along;
		ship.number = number;
		ship.speed = 3.4;
		ship.cool = 40 + number * 14;
		ship.skill = 0.26F;
		this.of.ships.add(ship);
	}

	/** The nearest place some way behind where the player does not look; -1: there is none. */
	private double hidden(double me) {
		for (double d = 105.0; d <= 200.0; d += 10.0) {
			if (me - d > 2.0 && !this.of.seen(this.way.at(me - d))) {
				return me - d;
			}
		}

		return -1.0;
	}

	/** One tick of one of them. */
	void fly(Ship ship) {
		Route r = this.way;
		SortieBattle b = this.of;

		if (b.route != r || !b.within) {
			if (r.sky(ship.along) || ship.along > r.length() - 24.0) {
				this.leave(ship);
			} else if (b.fire > 0.0 || b.phase >= 2) {
				// (She is out, and it comes down on whoever is still in there.)
				b.burst(ship);
			} else {
				ship.dead = true;
				b.ships.remove(ship);
			}

			return;
		}

		double gap = ship.along - b.along;
		double me = b.me.speed;

		// How fast.
		if (ship.step == BEHIND) {
			// (With everything coming down behind it, it has other things to do than to shoot, and is not quick enough.)
			ship.pace = Mth.clamp(me + ((b.falling() ? -96.0 : -34.0) - ship.number * 13.0 - gap) * 0.05, 0.8, 4.4);

			if (gap > -62.0) {
				b.told("hunter");
			}

			if (gap > -62.0 && ++ship.timer > 90 + ship.number * 60 && !b.falling() && r.wide(ship.along + 40.0) > 14.0F) {
				// It is too fast for the way she takes: past her.
				ship.step = AHEAD;
				ship.timer = 0;
				b.out.sound("voyage.tie_pass", ship.pos(), 1.4, 1.15);
			}
		} else {
			ship.timer++;
			double lead = ship.timer < 170 ? 64.0 + ship.number * 17.0 : 64.0 + (ship.timer - 170) * 2.2;
			ship.pace = Mth.clamp(me + (lead - gap) * 0.045, me * 0.8, 4.8);
		}

		ship.speed += (ship.pace - ship.speed) * 0.09;
		double before = ship.along;
		double left0 = ship.left;
		double up0 = ship.up;
		ship.along += ship.speed;

		if (b.fire > 0.0 && ship.along < b.fire) {
			// The ship comes down on it.
			b.burst(ship);
			b.told("hunter.crash");
			return;
		}

		if (ship.along > r.length() - 8.0) {
			this.leave(ship);
			return;
		}

		if (ship.along < 1.0 || gap < -210.0) {
			// (Far behind, round more than one bend.)
			ship.dead = true;
			b.ships.remove(ship);
			return;
		}

		// Out where the ship is open above: those that have passed her, and a while in it so that one sees them go.
		if (ship.step == AHEAD && gap > 40.0 && ship.timer > 90 && r.sky(ship.along) && r.sky(ship.along + 60.0)) {
			this.leave(ship);
			return;
		}

		double[] to = this.aim(ship, gap);
		ship.slideLeft = Mth.clamp(ship.slideLeft + Mth.clamp((to[0] - ship.left) * 0.055 - ship.slideLeft * 0.38, -PULL, PULL), -SLIDE, SLIDE);
		ship.slideUp = Mth.clamp(ship.slideUp + Mth.clamp((to[1] - ship.up) * 0.055 - ship.slideUp * 0.38, -PULL, PULL), -SLIDE, SLIDE);
		double pull = Mth.clamp((to[0] - ship.left) * 0.055 - ship.slideLeft * 0.38, -PULL, PULL) / PULL;
		ship.left += ship.slideLeft;
		ship.up += ship.slideUp;
		Vec3 at = r.at(ship.along, ship.left, ship.up);
		Vec3 on = at.subtract(ship.pos());
		ship.x = at.x;
		ship.y = at.y;
		ship.z = at.z;

		if (on.lengthSqr() > 0.01) {
			float yaw = (float) Math.toDegrees(Math.atan2(-on.x, on.z));
			float turn = Mth.wrapDegrees(yaw - ship.yaw);
			ship.yaw = Mth.wrapDegrees(ship.yaw + Mth.clamp(turn * 0.35F, -9.0F, 9.0F));
			ship.pitch += Mth.clamp(((float) -Math.toDegrees(Math.atan2(on.y, on.horizontalDistance())) - ship.pitch) * 0.35F, -7.0F, 7.0F);
			// (Leaning into what it does: across, and round the bend.)
			float lean = (float) (pull * -58.0) + turn * 6.0F;
			ship.roll += (Mth.clamp(lean, -78.0F, 78.0F) - ship.roll) * 0.13F;
		}

		if (ship.step != AHEAD && !b.falling()) {
			b.fire(ship, b.me.pos(), b.speed, Math.abs(gap), true);
		}

		if (gap * (before - b.along) <= 0.0) {
			// Side by side, for a moment.
			b.out.sound("voyage.tie_pass", ship.pos(), 1.5, 1.2);
			b.out.shake(0.12, 7);
		}

		double[] hit = r.touch(new Route.Place(before, left0, up0), new Route.Place(ship.along, ship.left, ship.up), SIZE * 0.7, b.time);

		if (hit != null && hit[2] > 0.5) {
			this.crash(ship, on);
		}
	}

	/** Into a beam: a wing goes, or all of it. */
	private void crash(Ship ship, Vec3 on) {
		SortieBattle b = this.of;
		b.sparks.hit(ship.pos(), Vec3.ZERO, 0xFFC880, false);
		b.sparks.shower(ship.pos(), on.scale(0.6), 26);
		b.out.sound("voyage.flight_crash", ship.pos(), 1.4, 1.0);

		if (b.random.nextInt(3) == 0) {
			b.burst(ship);
		} else {
			ship.health = 0.0F;
			ship.dying = 9 + b.random.nextInt(9);
			ship.spin = (b.random.nextBoolean() ? 1 : -1) * (16.0F + b.random.nextFloat() * 12.0F);
			ship.yaw = Mth.wrapDegrees(ship.yaw + (b.random.nextFloat() - 0.5F) * 34.0F);
			ship.speed *= 0.8;
		}

		b.told("hunter.crash");
	}

	/** Where it would like to be just now: left and up of the middle. */
	private double[] aim(Ship ship, double gap) {
		Route r = this.way;
		SortieBattle b = this.of;
		double t = ship.age;
		double left;
		double up;
		Route.Place me = r.place(b.me.pos(), b.along);

		if (ship.step == BEHIND) {
			// After her, on her own track.
			double[] was = this.track[(int) Mth.clamp((ship.along + 6.0) / Route.STEP, 0, this.track.length - 1)];
			double[] lane = was == null ? r.lane(ship.along + 6.0) : was;
			left = lane[0] * 0.75 + Math.sin(t * 0.061 + ship.id) * 2.6;
			up = lane[1] * 0.75 + Math.cos(t * 0.047 + ship.id * 2.0) * 2.2 + (ship.number == 0 ? 1.6 : -1.4);
		} else {
			double[] lane = r.lane(ship.along + 14.0);
			double side = ship.number == 0 ? 1.0 : -1.0;
			left = lane[0] + side * 3.0 + Math.sin(t * 0.055 + ship.id) * 2.2;
			up = lane[1] + Math.cos(t * 0.043 + ship.id * 2.0) * 2.0;

			if (Math.abs(gap) < 30.0) {
				// Where she is not: the side with more room, the two of them on different ones.
				double turn = me.out() < 2.0 ? (side > 0.0 ? 0.5 : Math.PI - 0.5) : Math.atan2(-me.up(), -me.left()) + (ship.number == 0 ? -0.55 : 0.55);
				double room = Math.min(r.wide(ship.along) - 4.0, me.out() < 5.0 ? 11.0 : 8.5);
				left = Math.cos(turn) * room;
				up = Math.sin(turn) * room;
			}
		}

		double[] to = {left, up};

		// Never into one another, nor into her or the one who flies ahead.
		for (Ship other : b.ships) {
			if (other != ship && !other.dead && other.mode == Ship.Mode.LANE && Math.abs(other.along - ship.along) < 13.0) {
				this.apart(ship, to, other.left, other.up, 7.0);
			}
		}

		if (Math.abs(gap) < 16.0) {
			this.apart(ship, to, me.left(), me.up(), 8.0);
		}

		// Round what is in the way, as far as it sees it. (Now and then one looks too late.)
		r.round(ship.along, to, 14.0 + ship.speed * 13.0, ship.speed, SIZE, b.time, bar -> Math.floorMod((int) (bar.along() * 7.0) + ship.id * 31, 9) != 0);
		double room = r.wide(ship.along + 8.0) - 3.8;
		double out = Math.hypot(to[0], to[1]);

		if (out > room) {
			to[0] *= room / out;
			to[1] *= room / out;
		}

		return to;
	}

	private void apart(Ship ship, double[] to, double left, double up, double room) {
		double dl = ship.left - left;
		double du = ship.up - up;
		double far = Math.hypot(dl, du);

		if (far < room) {
			if (far < 0.2) {
				dl = ship.number == 0 ? 1.0 : -1.0;
				du = 0.3;
				far = 1.0;
			}

			to[0] = left + dl / far * room;
			to[1] = up + du / far * room;
		}
	}

	/** Three from their ship, for whoever flies through the open trench: over the edge, down at her, over her head and off. */
	void dive(Vec3 hangar) {
		Vec3 on = this.above().subtract(hangar);

		for (int i = 0; i < 3; i++) {
			Vec3 at = hangar.add((i - 1) * 14.0, i * 5.0, i * -46.0);
			Ship ship = new Ship(Ship.Kind.SPRAT, true, at, (float) Math.toDegrees(Math.atan2(-on.x, on.z)), (float) -Math.toDegrees(Math.atan2(on.y, on.horizontalDistance())));
			ship.mode = Ship.Mode.EVADE;
			ship.number = i;
			ship.speed = 12.0;
			ship.cool = 5;
			ship.skill = 0.28F;
			this.of.ships.add(ship);
		}
	}

	/** High over the way she is going to fly. */
	private Vec3 above() {
		double on = Math.min(this.way.length() - 10.0, this.of.along + 150.0);

		// (Where it is open: what comes down from there does not come through a roof.)
		while (on > this.of.along + 50.0 && !(this.way.sky(on) && this.way.sky(on + 24.0) && Wreckage.within(this.way.at(on + 24.0).z))) {
			on -= 10.0;
		}

		return this.way.at(on).add(0.0, 135.0, 0.0);
	}

	void swoop(Ship ship) {
		SortieBattle b = this.of;
		Vec3 me = b.me.pos();
		double far = ship.distance(me);

		if (!b.within || !this.way.sky(b.along) || !this.way.sky(b.along + 40.0)) {
			ship.mode = Ship.Mode.AWAY;
			ship.timer = 0;
			ship.goal = ship.pos().add(ship.ahead().scale(120.0)).add(0.0, 150.0, 0.0);
			return;
		}

		double side = ship.number - 1.0;
		Vec3 to;

		if (ship.step == 0) {
			to = this.above().add(side * 26.0, ship.number * 9.0, 0.0);
			double left = ship.distance(to);
			ship.pace = 2.8 + SortieBattle.hurry(left + 120.0);

			if (left < 70.0) {
				ship.step = 1;
				b.told("hunter.above");
			}
		} else {
			// (Down at her, but over her: her own guns are on her back.)
			to = me.add(b.speed.scale(Math.min(16.0, far / 4.6))).add(side * 5.0, 13.0, 0.0);
			ship.pace = 2.7;
			b.fire(ship, me, b.speed, far, true);

			if (far < 36.0 || ship.distance(to) < 18.0) {
				b.out.sound("voyage.tie_pass", ship.pos(), 1.5, 1.1);
				ship.mode = Ship.Mode.AWAY;
				ship.timer = 0;
				ship.goal = ship.pos().add(ship.ahead().multiply(1.0, 0.0, 1.0).normalize().scale(170.0)).add(side * 50.0, 120.0, 0.0);
				return;
			}
		}

		ship.steer(to.subtract(ship.pos()), (float) (5.5 / Math.max(1.0, ship.speed / 4.0)));
		b.keepOff(ship);
		ship.go();
	}

	/** Out into the open, by its own flight. */
	private void leave(Ship ship) {
		Vec3 on = this.way.way(ship.along);
		double side = ship.number == 0 ? 1.0 : -1.0;
		ship.mode = Ship.Mode.AWAY;
		ship.timer = 0;
		// (Steeply: the edges of the open trench are high.)
		ship.goal = this.way.at(ship.along).add(on.scale(120.0)).add(side * 16.0, 190.0, 0.0);
		ship.go();
	}

	/** One that is hit goes to pieces on the wall at the latest. */
	void wall(Ship ship) {
		if (ship.mode != Ship.Mode.LANE) {
			return;
		}

		Route.Place p = this.way.place(ship.pos(), ship.along);
		ship.along = p.along();

		if (p.out() > this.way.wide(p.along()) - 2.0 && !this.way.gap(p.along())) {
			ship.dying = 1;
		}
	}

	/** For a check: how many of them are in the tunnel. */
	static long in(List<Ship> ships) {
		return ships.stream().filter(s -> s.kind == Ship.Kind.SPRAT && s.mode == Ship.Mode.LANE).count();
	}
}
