package com.phiro.sabercraft.client.voyage.climb;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Holds;
import com.phiro.sabercraft.planet.Holds.Hold;
import com.phiro.sabercraft.planet.Holds.Kind;

/**
 * Phase 34: where the hands and feet of somebody are who climbs. Each holds a rung that stays where it is while the
 * body moves past it; when it is left behind it lets go and takes the next one, never both hands or both feet at
 * once, a hand together with the other side's foot. So the pace always is that of the climb, up as well as down, and
 * whoever stops hangs there with all four on a rung.
 */
final class Climber {
	/** Right hand, left hand, right foot, left foot. */
	static final int RIGHT_HAND = 0;
	static final int LEFT_HAND = 1;
	static final int RIGHT_FOOT = 2;
	static final int LEFT_FOOT = 3;
	/** How far over the feet a hand takes hold at most, and how far below that it lets go (blocks, for a player of the usual size). */
	private static final double HAND = 1.86;
	private static final double FOOT = 0.56;
	private static final double REACH = 0.66;

	/** Where a hand or a foot is on its way from and to. */
	static final class Limb {
		double fromY;
		double fromSide;
		double toY;
		double toSide;
		int row;
		int start;
		int ticks;
		/** Whether it lies on the edge over the top instead of on a rung. */
		boolean ledge;

		boolean holds(int age) {
			return age >= this.start + this.ticks;
		}

		float way(float time) {
			return this.ticks <= 0 ? 1.0F : Mth.clamp((time - this.start) / this.ticks, 0.0F, 1.0F);
		}

		double y(float time) {
			double t = smooth(this.way(time));
			return this.fromY + (this.toY - this.fromY) * t;
		}

		double side(float time) {
			double t = smooth(this.way(time));
			return this.fromSide + (this.toSide - this.fromSide) * t;
		}
	}

	final Limb[] limbs = {new Limb(), new Limb(), new Limb(), new Limb()};
	@Nullable Hold hold;
	private @Nullable BlockPos cell;
	int age;
	/** How much of the climb there is to see (0: none), this tick and the one before. */
	float shown;
	float shownBefore;
	/** Blocks a tick, up. */
	double speed;
	/** How far to the right of the hold's middle the body hangs. */
	double middle;
	private double middleTo;

	static double smooth(double t) {
		return t * t * (3.0 - 2.0 * t);
	}

	/** Once a tick. {@code on}: hangs on something. */
	void tick(Player player, boolean on, float size) {
		this.age++;
		this.shownBefore = this.shown;
		double up = Mth.clamp(player.getY() - player.yo, -0.6, 0.6);
		this.speed = Math.abs(up) < 0.004 ? this.speed * 0.35 : this.speed * 0.4 + up * 0.6;

		if (on) {
			BlockPos at = player.blockPosition();

			if (!at.equals(this.cell) || this.hold == null) {
				this.cell = at;
				Hold here = Holds.at(player.level(), at);

				if (here != null) {
					// (Another thing to climb: hands and feet go over to it from where they are.)
					boolean other = this.hold != null && (Math.abs(here.x() - this.hold.x()) > 0.05 || Math.abs(here.z() - this.hold.z()) > 0.05);
					this.hold = here;

					if (other) {
						this.begin(player, size);
					}
				}
			}
		}

		boolean hangs = on && this.hold != null;

		if (hangs && this.shown <= 0.0F) {
			this.begin(player, size);
		}

		this.shown = Mth.clamp(this.shown + (hangs ? 0.25F : -0.2F), 0.0F, 1.0F);

		if (this.shown <= 0.0F) {
			this.hold = null;
			this.cell = null;
			return;
		}

		this.middleTo = this.middle(player);
		this.middle += Mth.clamp(this.middleTo - this.middle, -0.09, 0.09);

		if (hangs) {
			this.pair(RIGHT_HAND, LEFT_HAND, player.getY(), HAND * size, size);
			this.pair(RIGHT_FOOT, LEFT_FOOT, player.getY(), FOOT * size, size);
		}
	}

	/** Where along the front the body hangs: before the middle of a ladder, anywhere on what is broad. */
	private double middle(Player player) {
		Hold hold = this.hold;
		double side = hold.side(player.getX(), player.getZ());
		double free = Math.max(0.0, hold.half() - 0.32);
		return hold.kind() == Kind.LADDER || hold.kind() == Kind.ROPE ? 0.0 : Mth.clamp(side, -free, free);
	}

	private void begin(Player player, float size) {
		this.middle = this.middle(player);
		this.speed = 0.0;
		double y = player.getY();
		double[] first = {HAND, HAND - REACH * 0.8, FOOT - REACH * 0.8, FOOT};

		for (int i = 0; i < 4; i++) {
			Limb limb = this.limbs[i];
			limb.row = this.hold.row(y + first[i] * size);
			limb.ledge = false;
			limb.toY = limb.fromY = this.height(limb.row, i);
			limb.toSide = limb.fromSide = this.side(i, limb.row, size);
			limb.start = this.age;
			limb.ticks = 0;
		}
	}

	private double height(int row, int limb) {
		double y = this.hold.rows()[row];

		if (this.hold.kind() == Kind.ROOTS) {
			y += 0.09 * noise(row * 7 + limb);
		}

		return y;
	}

	/** How far to the right a hand or foot holds on: next to the rails, on a net where an upright rope is. */
	private double side(int limb, int row, float size) {
		boolean hand = limb < 2;
		double sign = (limb & 1) == 0 ? 1.0 : -1.0;
		double off = switch (this.hold.kind()) {
			case LADDER -> hand ? 0.19 : 0.12;
			case ROPE -> hand ? 0.17 : 0.1;
			case BROAD -> hand ? 0.26 : 0.15;
			case NET -> hand ? 0.3 : 0.24;
			case ROOTS -> (hand ? 0.24 : 0.17) + 0.07 * noise(row * 5 + limb);
		};
		double at = this.middleTo + sign * off * size;
		double[] columns = this.hold.columns();

		if (columns != null && hand) {
			// The knot nearest to where the hand would be, and not the other hand's.
			double best = columns[0];

			for (double column : columns) {
				if (Math.abs(column - at) < Math.abs(best - at)) {
					best = column;
				}
			}

			return Math.abs(best - at) < 0.24 ? best : at;
		}

		return at;
	}

	private static double noise(int n) {
		int h = n * 0x9E3779B1;
		h ^= h >>> 15;
		h *= 0x85EBCA6B;
		return ((h >>> 12) & 1023) / 511.5 - 1.0;
	}

	/** A pair of hands or feet: {@code top} is how far over the player's feet they take hold at most. */
	private void pair(int first, int second, double y, double top, float size) {
		Limb a = this.limbs[first];
		Limb b = this.limbs[second];
		double reach = REACH * size;
		double low = top - reach;
		int way = this.speed > 0.02 ? 1 : this.speed < -0.02 ? -1 : 0;

		for (int i = first; i <= second; i++) {
			Limb limb = this.limbs[i];
			int left = limb.start + limb.ticks - this.age;

			if (left > 1) {
				// On its way: it comes to where the body will be by then, also when that has stopped or turned round.
				this.aim(i, y, way, top, low, left, size, false);
			}
		}

		if (!a.holds(this.age) || !b.holds(this.age)) {
			return;
		}

		int lower = a.toY <= b.toY ? first : second;
		int upper = lower == first ? second : first;

		if (way > 0) {
			if (this.limbs[lower].toY - y <= low + 0.12 * reach) {
				this.aim(lower, y, way, top, low, this.ticks(reach), size, true);
			}
		} else if (way < 0) {
			if (this.limbs[upper].toY - y >= top - 0.12 * reach) {
				this.aim(upper, y, way, top, low, this.ticks(reach), size, true);
			}
		} else {
			for (int i = first; i <= second; i++) {
				double over = this.limbs[i].toY - y;

				if (over > top + 0.08 || over < low - 0.08) {
					this.aim(i, y, 0, top, low, 6, size, true);
					return;
				}
			}
		}
	}

	/** So many ticks a hand is on its way: as long as the other one can hold. */
	private int ticks(double reach) {
		return Mth.clamp((int) Math.round(0.85 * reach / Math.max(0.02, Math.abs(this.speed))), 3, 8);
	}

	private void aim(int i, double y, int way, double top, double low, int ticks, float size, boolean leaves) {
		Limb limb = this.limbs[i];
		Hold hold = this.hold;
		double[] rows = hold.rows();
		double now = limb.y(this.age) - y;
		double over = way > 0 ? top : way < 0 ? low : Mth.clamp(limb.toY - y, low + 0.1, top - 0.1);
		double to = y + (way == 0 ? 0.0 : this.speed * ticks) + over;
		int row = hold.row(to);

		// Rather a little nearer than out of reach.
		if (way >= 0 && rows[row] > to + 0.03 && row > 0) {
			row--;
		} else if (way < 0 && rows[row] < to - 0.07 && row < rows.length - 1) {
			row++;
		}

		boolean ledge = i < 2 && !Double.isNaN(hold.ledge()) && row == rows.length - 1 && to > (rows[row] + hold.ledge()) * 0.5;
		double height = ledge ? hold.ledge() : this.height(row, i);

		if (leaves && (way > 0 && height <= limb.toY + 0.02 || way < 0 && height >= limb.toY - 0.02) || !leaves && row == limb.row && ledge == limb.ledge) {
			return;
		}

		double side = limb.side(this.age);
		limb.fromY = y + now;
		limb.fromSide = side;
		limb.toY = height;
		limb.toSide = this.side(i, row, size);
		limb.row = row;
		limb.ledge = ledge;
		limb.start = this.age;
		limb.ticks = Math.max(2, ticks);
	}

	/** Where the body is drawn, relative to where the player is: before the middle of the hold, at arm's length. */
	Vec3 offset(Vec3 at, float size) {
		Hold hold = this.hold;
		double off = switch (hold.kind()) {
			case LADDER, BROAD -> 0.34;
			case ROPE -> 0.36;
			case NET -> 0.36;
			case ROOTS -> 0.35;
		};
		double x = hold.x() + hold.rightX() * this.middle - hold.aheadX() * off * size;
		double z = hold.z() + hold.rightZ() * this.middle - hold.aheadZ() * off * size;
		return new Vec3(Mth.clamp(x - at.x, -0.7, 0.7), 0.0, Mth.clamp(z - at.z, -0.7, 0.7));
	}
}
