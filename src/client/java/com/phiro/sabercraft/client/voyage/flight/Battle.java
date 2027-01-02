package com.phiro.sabercraft.client.voyage.flight;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.voyage.craft.Ties;

/**
 * Phase 34: a fight in space, reckoned by the player's own client twenty times a second and drawn in
 * between (nobody else sees it, so nothing has to be waited for). Knows nothing of the game round it: what
 * is heard, shaken and told to the server goes through {@link Out}. The arena's zero is where the player
 * is held.
 */
abstract class Battle {
	/** What a battle has to say to the game. */
	interface Out {
		void sound(String id, @Nullable Vec3 at, double volume, double pitch);

		/** Something happened: {@code wave.1}, {@code hull.low}, ... */
		void event(String name);

		void shake(double strength, int ticks);

		void flash(double strength, int colour);
	}

	/** What the player does in a tick; aim: where they look (degrees). */
	record Input(float yaw, float pitch, float throttle, float side, boolean boost, boolean roll, boolean fire, boolean torpedo, boolean inside) {
		static final Input NONE = new Input(0.0F, 0.0F, 0.0F, 0.0F, false, false, false, false, false);
	}

	/** Where the camera is and how it looks. */
	record Eye(Vec3 at, float yaw, float pitch, float roll) {
		Vector3f ahead() {
			return Vec3.directionFromRotation(this.pitch, this.yaw).toVector3f();
		}

		/** Its right and its up. */
		Vector3f[] sides() {
			Vector3f ahead = this.ahead();
			double a = Math.toRadians(this.yaw);
			Vector3f right = new Vector3f((float) -Math.cos(a), 0.0F, (float) -Math.sin(a));
			Vector3f up = new Vector3f(right).cross(ahead);
			float c = (float) Math.cos(Math.toRadians(this.roll));
			float s = (float) Math.sin(Math.toRadians(this.roll));
			// (Roll +: the camera leans to the right.)
			return new Vector3f[] {new Vector3f(right).mul(c).sub(new Vector3f(up).mul(s)), new Vector3f(up).mul(c).add(new Vector3f(right).mul(s))};
		}
	}

	/** Large things that are drawn once and kept; pose: moved and made smaller only. */
	interface Kept {
		void draw(String name, java.util.function.Consumer<MeshBuilder> maker, Matrix4f pose);
	}

	static final class Bolt {
		double x;
		double y;
		double z;
		double x0;
		double y0;
		double z0;
		Vec3 move;
		boolean foe;
		float damage;
		int age;
		int life = 60;
		int colour;
		float size = 0.11F;
		float longer = 3.2F;
		boolean torpedo;
		/** Flies past, for show only. */
		boolean show;
		@Nullable Ship target;
		@Nullable Ship from;
		/** Whom it was aimed at very well. */
		@Nullable Ship fine;
		/** In a tunnel: about how far along. */
		double along;

		Vec3 pos() {
			return new Vec3(this.x, this.y, this.z);
		}
	}

	enum Outcome {
		GOING, WON, LOST
	}

	static final int RED_BOLT = 0xFF5038;
	static final int GREEN_BOLT = 0x5CFF6A;

	final Out out;
	final Random random;
	final Sparks sparks;
	final List<Ship> ships = new ArrayList<>();
	final List<Bolt> bolts = new ArrayList<>();
	/** Large round things nothing flies through: x, y, z, radius. */
	final List<double[]> large = new ArrayList<>();
	/** 0.7 easy .. 1.35 hard. */
	final float hard;
	int time;
	Outcome outcome = Outcome.GOING;
	/** How hurt the player's ship is (100: whole), since when (ticks), and from where. */
	float hull = 100.0F;
	int hurt = 999;
	@Nullable Vec3 hurtFrom;
	/** Guns: 0 cool .. 100 too hot. */
	float heat;
	boolean hot;
	int kills;
	/** A hit of the player's: since when, and whether it was the last one needed (for the HUD). */
	int scored = 999;
	boolean scoredKill;
	/** And it was well aimed. */
	boolean scoredFine;
	private boolean lowTold;
	/** Where the player looks in this frame (the picture must not wait for the next tick); not known: as in the last tick. */
	private float liveYaw = Float.NaN;
	private float livePitch;

	Battle(Out out, float hard, long seed) {
		this.out = out;
		this.hard = hard;
		this.random = new Random(seed);
		this.sparks = new Sparks(this.random);
	}

	abstract void step(Input in);

	/** A moment in which the player's look is gently drawn to something (the hands stay free); most of the time nothing. */
	@Nullable Vec3 calls() {
		return null;
	}

	final void look(float yaw, float pitch) {
		this.liveYaw = yaw;
		this.livePitch = pitch;
	}

	final float liveYaw(float known) {
		return Float.isNaN(this.liveYaw) ? known : this.liveYaw;
	}

	final float livePitch(float known) {
		return Float.isNaN(this.liveYaw) ? known : this.livePitch;
	}

	abstract Eye eye(float partial);

	/** What the field of view is multiplied with. */
	float fov(float partial) {
		return 1.0F;
	}

	/** Everything in the arena but the large kept things. */
	abstract void draw(MeshBuilder b, Eye eye, float partial);

	abstract void kept(Kept kept, Eye eye, float partial);

	/** Where someone who knows what to do would aim now (for tests and pictures), in the arena. */
	abstract Vec3 pilot();

	/** For tests: does what is to be done next by itself. */
	void skip() {
	}

	/** For tests: what someone who knows how it is done would do with the keys beyond steering and shooting. */
	Input helped(Input in) {
		return in;
	}

	/** The player's ship is lost now. */
	abstract void lose();

	/** Which stage or wave it is at (0..): a new try begins there. */
	abstract int at();

	final void tick(Input in) {
		this.time++;
		this.hurt++;
		this.scored++;

		for (Ship ship : this.ships) {
			ship.keep();
		}

		this.step(in);
		this.bolts();
		this.dying();
		this.sparks.tick();

		if (this.hull < 35.0F && this.hull > 0.0F && !this.lowTold) {
			this.lowTold = true;
			this.out.event("hull.low");
		} else if (this.hull > 60.0F) {
			this.lowTold = false;
		}
	}

	// --- Shooting ------------------------------------------------------------------------------------

	Bolt shoot(@Nullable Ship from, Vec3 at, Vec3 way, double speed, float damage, boolean foe, int colour) {
		Bolt bolt = new Bolt();
		bolt.x = bolt.x0 = at.x;
		bolt.y = bolt.y0 = at.y;
		bolt.z = bolt.z0 = at.z;
		bolt.move = way.normalize().scale(speed);
		bolt.damage = damage;
		bolt.foe = foe;
		bolt.colour = colour;
		bolt.from = from;
		this.bolts.add(bolt);
		return bolt;
	}

	/** Where to aim so that a bolt of that speed meets it. */
	static Vec3 lead(Vec3 from, Vec3 target, Vec3 moved, double bolt) {
		Vec3 at = target;

		for (int i = 0; i < 3; i++) {
			at = target.add(moved.scale(at.distanceTo(from) / bolt));
		}

		return at;
	}

	/** The same for a gun on the player's side: its bolts are a tick on their way when they are first looked at. */
	static Vec3 meet(Vec3 from, Vec3 target, Vec3 moved, double bolt) {
		Vec3 at = target;

		for (int i = 0; i < 4; i++) {
			at = target.add(moved.scale(Math.max(0.0, at.distanceTo(from) / bolt - 1.0)));
		}

		return at;
	}

	/**
	 * How far (degrees) somebody aims past a ship that flies by: past its track, from where it was a moment ago to where
	 * a bolt meets it. Whoever follows it with the sight, or aims a little ahead of it, means it.
	 */
	static double off(Vec3 eye, Vec3 way, Ship ship, Vec3 lead) {
		return Math.toDegrees(Math.acos(Mth.clamp(track(eye, way, ship, lead).normalize().dot(way), -1.0, 1.0)));
	}

	/** The place on its track that lies nearest to the line of the sight, seen from the eye. */
	private static Vec3 track(Vec3 eye, Vec3 way, Ship ship, Vec3 lead) {
		Vec3 from = ship.pos().subtract(ship.moved().scale(LATE)).subtract(eye);
		Vec3 to = lead.subtract(eye);
		Vec3 best = to;
		double most = -2.0;

		for (int i = 0; i <= 12; i++) {
			Vec3 at = from.lerp(to, i / 12.0);
			double on = at.normalize().dot(way);

			if (on > most) {
				most = on;
				best = at;
			}
		}

		return best;
	}

	/** Where to send a bolt that is to meet it: not quite there if one aimed past its track. */
	static Vec3 helped(Vec3 eye, Vec3 way, Ship ship, Vec3 lead) {
		Vec3 on = track(eye, way, ship, lead);
		return lead.add(way.scale(on.dot(way)).subtract(on).scale(LEFT));
	}

	/** So much is left of what one aims past the track of a ship. */
	private static final double LEFT = 0.35;
	/** What is near is large, and quick across the sight: so much further (degrees) one may aim past it. */
	static double near(Vec3 eye, Ship ship) {
		return Math.min(4.0, Math.toDegrees(ship.kind.radius / Math.max(12.0, ship.distance(eye))));
	}

	/** So many ticks somebody's hand is behind their eye. */
	private static final double LATE = 5.0;
	/** Whoever aims as well as that (degrees) at the point where the bolt meets it does more harm. */
	static final double FINE = 1.5;
	private static final float FINER = 1.5F;

	static boolean fine(Vec3 eye, Vec3 way, Ship ship, Vec3 lead) {
		if (ship.kind == Ship.Kind.LOCK || ship.kind == Ship.Kind.WINCH || ship.kind == Ship.Kind.REED || ship.kind == Ship.Kind.MINE) {
			// (That is no art.)
			return false;
		}

		Vec3 to = lead.subtract(eye);
		double off = Math.toDegrees(Math.acos(Mth.clamp(to.normalize().dot(way), -1.0, 1.0)));
		return off < Math.max(FINE, Math.toDegrees(ship.kind.radius * 0.7 / Math.max(1.0, to.length())));
	}

	private void bolts() {
		for (Bolt bolt : List.copyOf(this.bolts)) {
			if (bolt.torpedo) {
				this.home(bolt);
			}

			bolt.x0 = bolt.x;
			bolt.y0 = bolt.y;
			bolt.z0 = bolt.z;
			bolt.x += bolt.move.x;
			bolt.y += bolt.move.y;
			bolt.z += bolt.move.z;

			if (++bolt.age > bolt.life) {
				this.bolts.remove(bolt);
				continue;
			}

			if (bolt.show) {
				continue;
			}

			Vec3 a = new Vec3(bolt.x0, bolt.y0, bolt.z0);
			Vec3 b = bolt.pos();

			// (First whom it meets, then the wall: things stand close before walls.)
			if (bolt.foe && this.hitsPlayer(bolt, a, b)) {
				this.bolts.remove(bolt);
				continue;
			}

			Ship met = null;

			for (Ship ship : this.ships) {
				if (ship.foe == bolt.foe || ship.dead || ship == bolt.from) {
					continue;
				}

				double r = ship.kind.radius * 0.8 + (bolt.foe ? 0.0 : 1.1) + (bolt.torpedo ? 2.0 : 0.0);

				// (Both move in this tick: seen from the ship, or a bolt well aimed goes past whatever is quick.)
				if (near(a.add(ship.moved()), b, ship.pos()) < r && (met == null || ship.pos().distanceToSqr(a) < met.pos().distanceToSqr(a))) {
					met = ship;
				}
			}

			if (met != null) {
				this.bolts.remove(bolt);
				Vec3 way = b.subtract(a).normalize();
				Vec3 at = a.add(way.scale(Math.max(0.0, met.pos().subtract(a).dot(way) - met.kind.radius * 0.7)));
				boolean fine = bolt.fine == met && bolt.fine != null;
				this.scoredFine = bolt.from == null && fine;
				this.strike(met, fine ? bolt.damage * FINER : bolt.damage, at, bolt.from == null, bolt.torpedo);
			} else if (this.blocked(bolt, a, b)) {
				this.bolts.remove(bolt);
			}
		}
	}

	private void home(Bolt bolt) {
		if (bolt.target != null && !bolt.target.dead && bolt.age > 3) {
			Vec3 want = bolt.target.pos().subtract(bolt.pos()).normalize();
			double speed = Math.min(5.2, bolt.move.length() + 0.22);
			bolt.move = bolt.move.normalize().lerp(want, 0.22).normalize().scale(speed);
		}

		this.sparks.trail(bolt.pos(), bolt.move.scale(0.1), 0.7);
	}

	/** Something of the scenery stops it. */
	boolean blocked(Bolt bolt, Vec3 a, Vec3 b) {
		for (double[] l : this.large) {
			if (near(a, b, new Vec3(l[0], l[1], l[2])) < l[3]) {
				this.sparks.hit(b, Vec3.ZERO, bolt.colour, false);
				return true;
			}
		}

		return false;
	}

	/** Whether a bolt of the enemy's hits the player's own ship (and what then). */
	abstract boolean hitsPlayer(Bolt bolt, Vec3 a, Vec3 b);

	/** Distance of a point from a line between two others. */
	static double near(Vec3 a, Vec3 b, Vec3 p) {
		Vec3 ab = b.subtract(a);
		double l = ab.lengthSqr();
		double t = l < 1.0E-9 ? 0.0 : Mth.clamp(p.subtract(a).dot(ab) / l, 0.0, 1.0);
		return a.add(ab.scale(t)).distanceTo(p);
	}

	/** Something is hit. */
	void strike(Ship ship, float damage, Vec3 at, boolean mine, boolean torpedo) {
		if (ship.dead || ship.dying > 0) {
			return;
		}

		ship.health -= damage;
		ship.hit = 0;
		this.sparks.hit(at, ship.moved(), torpedo ? 0xFFD8A0 : ship.foe ? RED_BOLT : GREEN_BOLT, false);

		if (torpedo) {
			this.sparks.flash(at, 7.0, 0xFFE0B0, 8);
			this.sparks.ring(at, 1.5, 0.7, 0xFFC890, 14);
		}

		if (mine) {
			this.scored = 0;
			this.scoredKill = ship.health <= 0.0F;
			this.out.sound(this.scoredKill ? "voyage.flight_kill" : "voyage.flight_hit", null, this.scoredFine ? 0.7 : 0.55, this.scoredFine ? 1.3 : 1.0);
			this.sparks.flash(at, Math.min(3.4, ship.kind.radius * 0.9), this.scoredFine ? 0xFFE9A8 : 0xFFFFFF, 3);
		}

		if (ship.health <= 0.0F) {
			boolean small = ship.kind == Ship.Kind.TIE || ship.kind == Ship.Kind.SPRAT || ship.kind == Ship.Kind.NETTER;
			ship.dying = small && this.random.nextInt(3) == 0 && !torpedo ? 16 + this.random.nextInt(22) : 1;
			ship.spin = (this.random.nextBoolean() ? 1 : -1) * (12.0F + this.random.nextFloat() * 14.0F);

			if (ship.foe && ship.kind != Ship.Kind.MINE && ship.kind != Ship.Kind.LOCK) {
				if (++this.kills == 1) {
					this.out.event("kill.first");
				}
			}
		}
	}

	private void dying() {
		for (Ship ship : List.copyOf(this.ships)) {
			if (ship.dying > 0) {
				ship.roll += ship.spin;
				ship.pitch = Math.min(70.0F, ship.pitch + 0.7F);
				this.sparks.trail(ship.pos(), ship.moved(), ship.kind.radius * 0.7);

				if (--ship.dying == 0) {
					this.burst(ship);
				}
			}
		}

		this.ships.removeIf(ship -> ship.dead);
	}

	/** How large the fire is it ends in. */
	double size(Ship ship) {
		return switch (ship.kind) {
			case RAM -> 5.0;
			case ANGLER -> 9.0;
			case MINE, WINCH, REED -> 6.5;
			case LOCK -> 5.0;
			case SPRAT -> 2.8;
			case CLEANER -> 1.6;
			default -> 3.6;
		};
	}

	void burst(Ship ship) {
		ship.dead = true;
		double size = this.size(ship);
		this.sparks.blast(ship.pos(), ship.moved(), size);
		this.out.sound("voyage.flight_blast", ship.pos(), size > 8.0 ? 1.6 : 1.0, size > 8.0 ? 0.7 : 0.9 + this.random.nextDouble() * 0.25);

		if (size > 8.0) {
			this.out.shake(0.5, 24);
			this.sparks.blast(ship.pos().add(4.0, 1.0, 5.0), Vec3.ZERO, size * 0.6);
			this.sparks.blast(ship.pos().add(-3.0, -1.0, -6.0), Vec3.ZERO, size * 0.7);
		}
	}

	/** The guns' heat in a tick; shot: one was fired. */
	void warm(boolean shot, float more, float less) {
		if (shot) {
			this.heat += more;

			if (this.heat >= 100.0F) {
				this.heat = 100.0F;
				this.hot = true;
				this.out.sound("voyage.flight_hot", null, 0.8, 1.0);
			}
		} else {
			this.heat = Math.max(0.0F, this.heat - less);

			if (this.hot && this.heat < 40.0F) {
				this.hot = false;
			}
		}
	}

	int count(java.util.function.Predicate<Ship> what) {
		int n = 0;

		for (Ship ship : this.ships) {
			if (!ship.dead && what.test(ship)) {
				n++;
			}
		}

		return n;
	}

	// --- Drawing -------------------------------------------------------------------------------------

	/** The ships and the bolts between them. */
	void drawShips(MeshBuilder b, Eye eye, float partial) {
		float seconds = (this.time + partial) / 20.0F;

		for (Ship ship : this.ships) {
			Vec3 at = ship.pos(partial);
			double far = at.distanceTo(eye.at());
			int detail = far < 45.0 ? 2 : far < 130.0 ? 1 : 0;
			b.push().translate(at.x, at.y, at.z).rotateY(-Mth.rotLerp(partial, ship.yaw0, ship.yaw)).rotateX(Mth.lerp(partial, ship.pitch0, ship.pitch))
					.rotateZ(ship.roll0 + (ship.roll - ship.roll0) * partial);
			this.drawShip(b, ship, detail, seconds);
			b.pop();
		}
	}

	void drawShip(MeshBuilder b, Ship ship, int detail, float seconds) {
		switch (ship.kind) {
			case TIE -> Ties.fighter(b, 0, 1.0F, detail, seconds);
			case RAM -> Ties.fighter(b, 1, 1.0F, detail, seconds);
			default -> {
			}
		}
	}

	void drawBolts(MeshBuilder b, Eye eye, float partial) {
		b.layer(Layer.LIGHT).fullBright();

		for (Bolt bolt : this.bolts) {
			Vec3 at = new Vec3(Mth.lerp(partial, bolt.x0, bolt.x), Mth.lerp(partial, bolt.y0, bolt.y), Mth.lerp(partial, bolt.z0, bolt.z));
			double far = at.distanceTo(eye.at());

			if (bolt.torpedo) {
				Vector3f[] s = eye.sides();
				b.fit(EffectsTiles.FLARE).colour(0xFFB870);
				Sparks.board(b, (float) at.x, (float) at.y, (float) at.z, 2.0F, this.time * 9.0F, s[0], s[1], eye.ahead().negate());
				b.fit(EffectsTiles.DOT).colour(0xFFF4E0);
				Sparks.board(b, (float) at.x, (float) at.y, (float) at.z, 0.8F, 0.0F, s[0], s[1], eye.ahead().negate());
				continue;
			}

			// (Thicker far off, or they would vanish.)
			float wide = bolt.size * (float) Math.max(1.0, far / 42.0);
			streak(b, at, bolt.move, Math.min(bolt.longer, (float) bolt.move.length() * (bolt.age + partial)), wide * 2.6F, bolt.colour, eye);
			streak(b, at, bolt.move, Math.min(bolt.longer * 0.92F, (float) bolt.move.length() * (bolt.age + partial)), wide * 0.9F, 0xFFFFFF, eye);
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** A line of light that turns its broad side to the eye; at: its head. */
	static void streak(MeshBuilder b, Vec3 at, Vec3 way, float longer, float wide, int colour, Eye eye) {
		Vector3f w = way.normalize().toVector3f();
		Vector3f head = at.toVector3f();
		Vector3f tail = new Vector3f(head).sub(new Vector3f(w).mul(longer));
		Vector3f see = new Vector3f(head).sub(eye.at().toVector3f()).normalize();
		Vector3f side = new Vector3f(w).cross(see);

		if (side.lengthSquared() < 1.0E-5F) {
			side = eye.sides()[0];
		}

		side.normalize().mul(wide);
		// Seen from its end it is still a point of light.
		Vector3f cap = new Vector3f(w).mul(wide * 0.9F);
		b.fit(EffectsTiles.STREAK).colour(colour);
		b.quad(new Vector3f(tail).add(side), new Vector3f(head).add(side).add(cap), new Vector3f(head).sub(side).add(cap), new Vector3f(tail).sub(side), 0.0F, 0.0F, 1.0F, 1.0F, new Vector3f(see).negate());

		if (Math.abs(w.dot(see)) > 0.9F) {
			Vector3f[] s = eye.sides();
			b.fit(EffectsTiles.DOT);
			Sparks.board(b, head.x, head.y, head.z, wide * 1.6F, 0.0F, s[0], s[1], new Vector3f(see).negate());
		}
	}

	/** Where something large is put. (In space the picture reaches far enough for all of it, see the camera's mixin.) */
	static Matrix4f pose(Vec3 at) {
		return new Matrix4f().translate((float) at.x, (float) at.y, (float) at.z);
	}

	/** Stones and scrap that drift by: the same field wherever one is; box: the size of the piece that repeats. */
	void field(MeshBuilder b, Eye eye, int count, double box, Vec3 drift, double least, float partial) {
		Random fixed = new Random(4711L);

		for (int i = 0; i < count; i++) {
			double fx = fixed.nextDouble();
			double fy = fixed.nextDouble();
			double fz = fixed.nextDouble();
			float size = 0.3F + (float) Math.pow(fixed.nextDouble(), 3.0) * 3.4F;
			int kind = fixed.nextInt(5);
			float spin = (fixed.nextFloat() - 0.5F) * 1.6F;
			double t = this.time + partial;
			double x = wrap(fx * box + drift.x * t - eye.at().x, box);
			double y = wrap(fy * box + drift.y * t - eye.at().y, box);
			double z = wrap(fz * box + drift.z * t - eye.at().z, box);
			double far = Math.sqrt(x * x + y * y + z * z);

			if (far > box * 0.5 || far < least) {
				continue;
			}

			// It grows out of nothing at the edge of the field.
			float in = (float) Mth.clamp((box * 0.5 - far) / 24.0, 0.0, 1.0) * (float) Mth.clamp((far - least) / 5.0, 0.0, 1.0);
			b.push().translate(eye.at().x + x, eye.at().y + y, eye.at().z + z).rotateY((float) (spin * t + i * 40)).rotateX((float) (spin * 0.7 * t + i * 73)).scale(size * in, size * in, size * in);
			com.phiro.sabercraft.client.voyage.craft.Capital.lump(b, kind);
			b.pop();
		}
	}

	private static double wrap(double v, double box) {
		return v - Math.floor(v / box + 0.5) * box;
	}

	/** Shots between two large ships, far off. */
	void exchange(MeshBuilder b, Eye eye, Vec3 a, Vec3 c, int seed, float wide, float partial) {
		b.layer(Layer.LIGHT).fullBright();
		Vec3 way = c.subtract(a);
		double length = Math.max(1.0, way.length());

		for (int i = 0; i < 7; i++) {
			double t = (this.time + partial + i * 23) % 90.0 / Math.max(34.0, length / 18.0);

			if (t > 1.0) {
				continue;
			}

			Random r = new Random(seed + i * 31L + (this.time + i * 23) / 90);
			Vec3 from = a.add((r.nextDouble() - 0.5) * 60.0, r.nextDouble() * 14.0, (r.nextDouble() - 0.5) * 60.0);
			Vec3 to = c.add((r.nextDouble() - 0.5) * 60.0, (r.nextDouble() - 0.5) * 60.0, (r.nextDouble() - 0.5) * 60.0);
			boolean back = r.nextBoolean();
			streak(b, back ? to.lerp(from, t) : from.lerp(to, t), back ? way.scale(-1.0) : way, 26.0F, wide, back ? RED_BOLT : GREEN_BOLT, eye);
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** Dust that shows how fast one goes. */
	void dust(MeshBuilder b, Eye eye, Vec3 speed, float partial) {
		double fast = speed.length();

		if (fast < 0.3) {
			return;
		}

		Random fixed = new Random(99L);
		b.layer(Layer.LIGHT).fullBright();

		for (int i = 0; i < 46; i++) {
			double box = 70.0;
			double x = wrap(fixed.nextDouble() * box - eye.at().x, box);
			double y = wrap(fixed.nextDouble() * box - eye.at().y, box);
			double z = wrap(fixed.nextDouble() * box - eye.at().z, box);
			double far = Math.sqrt(x * x + y * y + z * z);

			if (far < 6.0 || far > 35.0) {
				continue;
			}

			float k = (float) (Math.min(1.0, (35.0 - far) / 12.0) * Math.min(1.0, (far - 6.0) / 6.0) * Math.min(1.0, fast * 0.5));
			streak(b, eye.at().add(x, y, z), speed, (float) (0.4 + fast * 1.1), 0.022F, Sparks.shade(0xA8C4D8, 0.55F * k), eye);
		}

		b.layer(Layer.SOLID).worldLight().white();
	}
}
