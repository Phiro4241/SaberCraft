package com.phiro.sabercraft.client.voyage.flight;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;

/**
 * Phase 34: the star destroyers that keep watch over the planet. They lie in one line and all the same way: one on
 * either side of the gate, their bows towards whoever comes up to it, and one that guards the relay. The way between
 * them is clear. Their heavy guns fire in salvos, one ship at a time, always at somebody who is there, and then they
 * are silent for a while; one sees each shot come and where it will burst.
 */
final class Watch {
	/** Where, turned (degrees), how large. */
	static final double[][] SHIPS = {{-1080.0, 190.0, 1810.0, 180.0, 3.0}, {1080.0, 190.0, 1810.0, 180.0, 3.0}, {1240.0, 190.0, 4560.0, 180.0, 3.0}};
	/** So far a shot goes in a tick; so many pairs in a salvo, so many ticks between them. */
	private static final double SPEED = 27.0;
	private static final int PAIRS = 3;
	private static final int BETWEEN = 7;
	private static final double REACH = 1700.0;

	/** A shot of theirs: on its way to a place it does not miss. */
	private static final class Shell {
		final Vec3 from;
		final Vec3 to;
		final int start;
		final int takes;

		Shell(Vec3 from, Vec3 to, int start) {
			this.from = from;
			this.to = to;
			this.start = start;
			this.takes = Math.max(6, (int) Math.round(from.distanceTo(to) / SPEED));
		}

		Vec3 at(double time) {
			return this.from.lerp(this.to, (time - this.start) / this.takes);
		}
	}

	/** Whom they mean: where that one is, how it moves, and how close they come (0: as close as they can). */
	record Aim(Vec3 at, Vec3 moved, double off, boolean angry) {
	}

	private final SortieBattle battle;
	private final List<Shell> shells = new ArrayList<>();
	/** The ship whose turn it is, how many pairs it still has to fire, and when the next one comes. */
	private int turn;
	private int left;
	private int wait = 90;

	Watch(SortieBattle battle) {
		this.battle = battle;
	}

	static Vec3 at(int ship) {
		return new Vec3(SHIPS[ship][0], SHIPS[ship][1], SHIPS[ship][2]);
	}

	/** Below its hangar. */
	static Vec3 hangar(int ship) {
		return at(ship).add(0.0, -62.0, 0.0);
	}

	/** The gun on that side of it: before the city, where one sees it from below as well. */
	private static Vec3 gun(int ship, int side) {
		double[] s = SHIPS[ship];
		// (In the ship's own measure; turned right round.)
		double x = side * 26.0 * s[4];
		double z = 62.0 * s[4];
		double c = Math.cos(Math.toRadians(s[3]));
		double n = Math.sin(Math.toRadians(s[3]));
		return at(ship).add(x * c + z * n, -8.0 * s[4], -x * n + z * c);
	}

	/** aim: whom they mean just now, or null: nobody they could see. */
	void tick(@Nullable Aim aim) {
		SortieBattle b = this.battle;

		for (Shell shell : List.copyOf(this.shells)) {
			if (b.time - shell.start >= shell.takes) {
				this.shells.remove(shell);
				b.burstAt(shell.to, 2.6);
			}
		}

		if (aim == null) {
			this.left = 0;
			this.wait = Math.max(this.wait, 30);
			return;
		}

		if (--this.wait > 0) {
			return;
		}

		if (this.left == 0) {
			int next = this.next(aim.at());

			if (next < 0) {
				this.wait = 20;
				return;
			}

			this.turn = next;
			this.left = PAIRS;
		}

		this.fire(aim);
		this.wait = --this.left > 0 ? BETWEEN : aim.angry() ? 34 : 120 + b.random.nextInt(50);
	}

	/** The next one that has them before its guns: they take turns. */
	private int next(Vec3 at) {
		for (int i = 1; i <= SHIPS.length; i++) {
			int ship = (this.turn + i) % SHIPS.length;

			if (at(ship).distanceTo(at) < REACH) {
				return ship;
			}
		}

		return -1;
	}

	private void fire(Aim aim) {
		SortieBattle b = this.battle;
		Vec3 middle = at(this.turn);
		// Ahead of it by the way it goes until the shot is there; beside it by so much, on the ship's own side and over it.
		Vec3 to = Battle.lead(middle, aim.at(), aim.moved(), SPEED);
		Vec3 beside = new Vec3(Math.signum(middle.x - aim.at().x) * aim.off() * 0.7, aim.off() * 0.75, 0.0);
		double wide = aim.angry() ? 7.0 : aim.off() > 0.0 ? 7.0 : 15.0;

		for (int side = -1; side <= 1; side += 2) {
			Vec3 from = gun(this.turn, side);
			this.shells.add(new Shell(from, to.add(beside).add(b.random.nextGaussian() * wide, b.random.nextGaussian() * wide, b.random.nextGaussian() * wide), b.time));
			b.sparks.flash(from, 26.0, 0x7CFF8C, 5);
		}

		b.out.sound("voyage.flight_turret", middle.lerp(b.me.pos(), 0.6), 0.9, 0.5 + b.random.nextDouble() * 0.06);
	}

	/** Nothing is on its way any more. */
	void clear() {
		this.shells.clear();
		this.left = 0;
		this.wait = 90;
	}

	/** Between two shells: whether one is on its way (for tests). */
	int flying() {
		return this.shells.size();
	}

	void draw(MeshBuilder b, Battle.Eye eye, float partial) {
		b.layer(Layer.LIGHT).fullBright();

		for (Shell shell : this.shells) {
			Vec3 at = shell.at(this.battle.time + partial);
			Vec3 way = shell.to.subtract(shell.from);
			double far = at.distanceTo(eye.at());
			float wide = 0.55F * (float) Math.max(1.0, far / 160.0);
			float longer = (float) Math.min(34.0, at.distanceTo(shell.from));
			Battle.streak(b, at, way, longer, wide * 2.4F, Battle.GREEN_BOLT, eye);
			Battle.streak(b, at, way, longer * 0.92F, wide * 0.8F, 0xF0FFF0, eye);
		}

		b.layer(Layer.SOLID).worldLight().white();
	}
}
