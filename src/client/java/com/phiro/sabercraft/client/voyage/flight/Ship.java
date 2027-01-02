package com.phiro.sabercraft.client.voyage.flight;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Phase 34: a ship (or something else that can be hit) in a fight in space; places are those of the arena, speeds blocks a tick. */
final class Ship {
	enum Kind {
		/** Before the Falcon's guns. */
		TIE(24.0F, 3.4F), RAM(58.0F, 3.6F),
		/** The player's side in the sortie: the boats, the one who flies along. */
		BOAT(300.0F, 9.0F), MATE(60.0F, 4.0F),
		/** What the blockade has: small ones in schools, layers of mines, pairs with a net, mines, ... */
		SPRAT(9.0F, 2.6F), ANGLER(84.0F, 5.0F), NETTER(30.0F, 3.4F), MINE(5.0F, 2.4F),
		/** ... the locks of its gate and the winch of its harpoon; in the relay the cleaners and the reeds. */
		LOCK(110.0F, 5.0F), WINCH(120.0F, 5.0F), CLEANER(8.0F, 2.2F), REED(84.0F, 9.0F),
		/** One that nobody can hit. */
		BLADE(9999.0F, 5.0F);

		final float health;
		final float radius;

		Kind(float health, float radius) {
			this.health = health;
			this.radius = radius;
		}
	}

	/** What a fighter is about. */
	enum Mode {
		HOLD, RUN, AWAY, CHASE, EVADE, LANE, STILL, SCRIPT
	}

	private static int next = 1;
	final int id = next++;
	final Kind kind;
	final boolean foe;
	double x;
	double y;
	double z;
	double x0;
	double y0;
	double z0;
	float yaw;
	float pitch;
	float roll;
	float yaw0;
	float pitch0;
	float roll0;
	double speed;
	/** The speed it would like to go. */
	double pace;
	float health;
	float most;
	int age;
	/** Ticks since it was last hit. */
	int hit = 999;
	boolean dead;
	/** It is lost and tumbles on for so long before it breaks up (0: not). */
	int dying;
	Mode mode = Mode.HOLD;
	int timer;
	/** For how many ticks it has been inside a hull. */
	int stuck;
	@Nullable Ship target;
	@Nullable Vec3 goal;
	int burst;
	int cool;
	/** 0..1: how well it flies and shoots. */
	float skill = 0.5F;
	/** Which paint, which side, whatever its kind needs. */
	int number;
	float spin;
	/** In a tunnel: how far along, and how it keeps off the middle (left, up). */
	double along;
	double left;
	double up;
	/** ... and how fast it moves across just now. */
	double slideLeft;
	double slideUp;
	/** What it is at within its mode. */
	int step;
	/** 0..1: shutters, claws, whatever it opens. */
	float open;
	float open0;

	Ship(Kind kind, boolean foe, Vec3 at, float yaw, float pitch) {
		this.kind = kind;
		this.foe = foe;
		this.x = this.x0 = at.x;
		this.y = this.y0 = at.y;
		this.z = this.z0 = at.z;
		this.yaw = this.yaw0 = yaw;
		this.pitch = this.pitch0 = pitch;
		this.health = this.most = kind.health;
	}

	Vec3 pos() {
		return new Vec3(this.x, this.y, this.z);
	}

	Vec3 pos(float partial) {
		return new Vec3(Mth.lerp(partial, this.x0, this.x), Mth.lerp(partial, this.y0, this.y), Mth.lerp(partial, this.z0, this.z));
	}

	/** The way it points. */
	Vec3 ahead() {
		return Vec3.directionFromRotation(this.pitch, this.yaw);
	}

	/** What it moved in this tick. */
	Vec3 moved() {
		return new Vec3(this.x - this.x0, this.y - this.y0, this.z - this.z0);
	}

	void keep() {
		this.x0 = this.x;
		this.y0 = this.y;
		this.z0 = this.z;
		this.yaw0 = this.yaw;
		this.pitch0 = this.pitch;
		this.roll0 = this.roll;
		this.open0 = this.open;
		this.age++;
		this.hit++;
	}

	/** Somewhere else at once, without a way between. */
	void shift(Vec3 by) {
		this.x += by.x;
		this.y += by.y;
		this.z += by.z;
		this.x0 = this.x;
		this.y0 = this.y;
		this.z0 = this.z;
	}

	double distance(Ship other) {
		return Math.sqrt(sq(other.x - this.x) + sq(other.y - this.y) + sq(other.z - this.z));
	}

	double distance(Vec3 at) {
		return Math.sqrt(sq(at.x - this.x) + sq(at.y - this.y) + sq(at.z - this.z));
	}

	private static double sq(double v) {
		return v * v;
	}

	/** Turns towards a way by at most so many degrees, leaning into the turn. */
	void steer(Vec3 way, float most) {
		float toYaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
		float toPitch = (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance()));
		float dy = Mth.wrapDegrees(toYaw - this.yaw);
		float dp = toPitch - this.pitch;
		float turn = Mth.clamp(dy * 0.16F, -most, most);
		this.yaw = Mth.wrapDegrees(this.yaw + turn);
		this.pitch += Mth.clamp(dp * 0.16F, -most * 0.85F, most * 0.85F);
		this.pitch = Mth.clamp(this.pitch, -80.0F, 80.0F);
		this.roll += (Mth.clamp(turn * 26.0F, -82.0F, 82.0F) - this.roll) * 0.13F;
	}

	/** On by its speed the way it points. */
	void go() {
		this.speed += (this.pace - this.speed) * 0.05;
		Vec3 way = this.ahead();
		this.x += way.x * this.speed;
		this.y += way.y * this.speed;
		this.z += way.z * this.speed;
	}

	/** The angle between where it points and a place (degrees). */
	double off(Vec3 at) {
		Vec3 to = at.subtract(this.pos());
		double l = to.length();
		return l < 1.0E-3 ? 0.0 : Math.toDegrees(Math.acos(Mth.clamp(to.dot(this.ahead()) / l, -1.0, 1.0)));
	}
}
