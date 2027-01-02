package com.phiro.sabercraft.client.voyage.flight;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.voyage.craft.Destroyer;
import com.phiro.sabercraft.client.voyage.craft.Falcon;

/**
 * Phase 34: at the Falcon's upper guns. The arena's zero is the gunner's eye; the ship lies under it, its
 * bow at +z, and flies on through the scrap of the blockade while fighters make their runs at it. What
 * comes from below cannot be reached, so nothing does.
 */
final class TurretBattle extends Battle {
	/** How far the guns go down and up (degrees; - is up). */
	static final float DOWN = 14.0F;
	static final float UP = -84.0F;
	private static final double BOLT = 15.0;
	private static final double AGAIN = 215.0;
	/** Where the Falcon's own zero is seen from the gunner's eye. */
	static final Vec3 SHIP = new Vec3(0.0, -7.0, 0.0);

	/** One group of a wave, and when it comes. */
	private record Group(int at, boolean ram, int count, String side) {
	}

	private final List<List<Group>> waves = new ArrayList<>();
	int wave;
	private int since;
	/** The pause before a wave (ticks left). */
	int rest = 70;
	private int shots;
	/** How the ship lies: it leans and nods, now and then the pilot throws it about. */
	private float roll;
	private float roll0;
	private float pitch;
	private float pitch0;
	private int lurch;
	private float lurchTo;
	/** The blow of something that has run into her: ticks since then (below 0: none), where it struck, and how it throws her about. */
	private int blow = -1;
	private Vec3 struck = Vec3.ZERO;
	private float blowRoll;
	private float blowPitch;
	private float swung;
	private float nodded;
	private float yaw;
	private float aimYaw;
	private float aimPitch;
	private float aimYaw0;
	private float aimPitch0;
	/** The guns' kick (two pairs). */
	private final float[] kick = new float[2];
	/** How many of this wave have been, and how many there will be (for the HUD). */
	int left;
	private int close;
	private int failed;

	/** waves: one string each, as {@code "tie:3 left"}, {@code "tie:4 wait:8 ram:2 front"}. */
	TurretBattle(Out out, float hard, long seed, List<String> waves, int from) {
		super(out, hard, seed);

		for (String text : waves) {
			this.waves.add(parse(text));
		}

		this.wave = Mth.clamp(from, 0, Math.max(0, this.waves.size() - 1));
	}

	private static List<Group> parse(String text) {
		List<Group> list = new ArrayList<>();
		int at = 0;

		for (String word : text.trim().split("\\s+")) {
			int colon = word.indexOf(':');
			String name = colon < 0 ? word : word.substring(0, colon);
			double number = colon < 0 ? 1.0 : Double.parseDouble(word.substring(colon + 1));

			switch (name) {
				case "wait" -> at += (int) (number * 20.0);
				case "tie", "ram" -> list.add(new Group(at, name.equals("ram"), (int) number, ""));
				default -> {
					if (!list.isEmpty()) {
						Group g = list.removeLast();
						list.add(new Group(g.at, g.ram, g.count, name));
					}
				}
			}
		}

		return list;
	}

	int waves() {
		return this.waves.size();
	}

	@Override
	int at() {
		return this.wave;
	}

	@Override
	void skip() {
		if (this.rest > 0) {
			this.rest = 1;
			return;
		}

		this.left = 0;
		this.since = 99999;

		for (Ship ship : this.ships) {
			ship.dying = Math.max(1, ship.dying);
		}
	}

	@Override
	Vec3 pilot() {
		Ship best = null;

		for (Ship ship : this.ships) {
			if (ship.dying == 0 && (best == null || ship.distance(Vec3.ZERO) < best.distance(Vec3.ZERO))) {
				best = ship;
			}
		}

		if (best == null) {
			return new Vec3(0.0, 20.0, 100.0);
		}

		// (The guns go with the ship, which leans: the look is reckoned in its frame.)
		Vec3 to = meet(Vec3.ZERO, best.pos(), best.moved(), BOLT);
		Quaternionf lie = new Quaternionf().rotateZ((float) Math.toRadians(this.roll)).rotateX((float) Math.toRadians(this.pitch)).invert();
		return new Vec3(lie.transform(to.toVector3f()));
	}

	/** The way the guns point, and up, in the arena. */
	private Vec3[] way(float yaw, float pitch, float roll, float nod) {
		Quaternionf lie = new Quaternionf().rotateZ((float) Math.toRadians(roll)).rotateX((float) Math.toRadians(nod));
		Vector3f ahead = lie.transform(Vec3.directionFromRotation(pitch, yaw).toVector3f());
		Vector3f up = lie.transform(Vec3.directionFromRotation(pitch - 90.0F, yaw).toVector3f());
		return new Vec3[] {new Vec3(ahead), new Vec3(up)};
	}

	Vec3 aim() {
		return this.way(this.aimYaw, this.aimPitch, this.roll, this.pitch)[0];
	}

	@Override
	Eye eye(float partial) {
		Vec3[] w = this.way(this.liveYaw(Mth.rotLerp(partial, this.aimYaw0, this.aimYaw)), Mth.clamp(this.livePitch(Mth.lerp(partial, this.aimPitch0, this.aimPitch)), UP, DOWN), Mth.lerp(partial, this.roll0, this.roll),
				Mth.lerp(partial, this.pitch0, this.pitch));
		return look(Vec3.ZERO, w[0], w[1]);
	}

	/** The camera's angles for a way and what is up. */
	static Eye look(Vec3 at, Vec3 ahead, Vec3 up) {
		float yaw = (float) Math.toDegrees(Math.atan2(-ahead.x, ahead.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(ahead.y, ahead.horizontalDistance()));
		double a = Math.toRadians(yaw);
		Vec3 right = new Vec3(-Math.cos(a), 0.0, -Math.sin(a));
		Vec3 level = right.cross(ahead);
		// Roll +: the camera leans to the right, its up goes to the right.
		float roll = (float) Math.toDegrees(Math.atan2(up.dot(right), up.dot(level)));
		return new Eye(at, yaw, pitch, roll);
	}

	@Override
	void step(Input in) {
		this.aimYaw0 = this.aimYaw;
		this.aimPitch0 = this.aimPitch;
		this.aimYaw = in.yaw();
		this.aimPitch = Mth.clamp(in.pitch(), UP, DOWN);
		this.kick[0] *= 0.62F;
		this.kick[1] *= 0.62F;
		this.fly();
		this.guns(in.fire());

		if (this.failed > 0) {
			if (++this.failed > 50) {
				this.outcome = Outcome.LOST;
			}

			return;
		}

		if (this.rest > 0) {
			if (--this.rest == 0) {
				this.since = 0;
				this.left = 0;

				for (Group g : this.waves.get(this.wave)) {
					this.left += g.count;
				}

				this.out.event("wave." + (this.wave + 1));
			}
		} else {
			this.come();
			this.since++;
		}

		int busy = 0;

		for (Ship ship : List.copyOf(this.ships)) {
			if (ship.mode == Ship.Mode.RUN) {
				busy++;
			}
		}

		for (Ship ship : List.copyOf(this.ships)) {
			if (ship.dying == 0) {
				busy = this.think(ship, busy);
			} else {
				ship.go();
			}
		}

		if (this.rest == 0 && this.left <= 0 && this.count(s -> s.foe) == 0) {
			this.out.event("wave." + (this.wave + 1) + ".done");
			this.hull = Math.min(100.0F, this.hull + 26.0F);

			if (++this.wave >= this.waves.size()) {
				this.wave = this.waves.size() - 1;
				this.outcome = Outcome.WON;
			}

			this.rest = 95;
		}
	}

	/** The pilot: slow leaning, and a sharp one when they come close. */
	private void fly() {
		this.roll0 = this.roll;
		this.pitch0 = this.pitch;

		if (--this.lurch < -90 && this.random.nextInt(140) == 0 && this.count(s -> s.foe) > 0) {
			this.lurch = 38;
			this.lurchTo = (this.random.nextBoolean() ? 1 : -1) * (13.0F + this.random.nextFloat() * 8.0F);
		}

		float want = 4.5F * Mth.sin(this.time * 0.021F) + 2.0F * Mth.sin(this.time * 0.053F) + (this.lurch > 0 ? this.lurchTo : 0.0F);
		this.roll += (want - this.roll) * 0.045F;
		this.pitch += (2.5F * Mth.sin(this.time * 0.017F + 1.0F) + (this.lurch > 0 ? -3.0F : 0.0F) - this.pitch) * 0.05F;

		if (this.blow >= 0) {
			// Thrown over in two ticks; she swings back and beyond, and comes to rest.
			float t = this.blow++;
			float much = t < 2.0F ? (t + 1.0F) / 2.0F : (float) Math.exp((1.0F - t) / 13.0F) * Mth.cos((t - 1.0F) * 0.21F);
			this.roll += this.blowRoll * much - this.swung;
			this.pitch += this.blowPitch * much - this.nodded;
			this.swung = this.blowRoll * much;
			this.nodded = this.blowPitch * much;

			if (t % 2.0F == 0.0F && t < 90.0F) {
				this.sparks.trail(this.struck, DRIFT, 1.5 - t * 0.010);
			}

			if (t < 14.0F && t % 3.0F == 0.0F) {
				this.sparks.shower(this.struck, new Vec3(0.0, 0.16, -0.2), 5);
			}

			if (t > 100.0F) {
				this.blow = -1;
				this.swung = 0.0F;
				this.nodded = 0.0F;
			}
		}
	}

	/** One of them flies into her, at full speed: here it is torn to pieces, and she feels it. */
	private void rammed(Ship ship) {
		// (On the hull below the guns, on the side it has come from.)
		Vec3 from = ship.pos().multiply(1.0, 0.0, 1.0);
		from = from.lengthSqr() < 0.01 ? new Vec3(0.0, 0.0, -1.0) : from.normalize();
		this.struck = SHIP.add(from.x * 7.5, 4.6, from.z * 7.5);
		Vec3 on = ship.ahead();
		ship.dead = true;
		this.sparks.blast(this.struck.add(0.0, 1.0, 0.0), on.scale(0.4), 1.9);
		this.sparks.shower(this.struck, on.scale(0.45).add(0.0, 0.35, 0.0), 34);
		// Its pieces fly on over the hull, past the guns.
		this.sparks.pieces(this.struck.add(0.0, 1.4, 0.0), on.scale(ship.pace * 0.55).add(0.0, 0.22, 0.0), 1.5, 9);
		this.out.sound("voyage.ship_ram", null, 1.0, 1.0);
		this.out.flash(0.18, 0xFFDCA8);
		this.wound(24.0F * this.hard, this.struck);
		this.out.shake(1.5, 20);
		this.blow = 0;
		this.swung = 0.0F;
		this.nodded = 0.0F;
		this.blowRoll = (float) (from.x > 0.0 ? 1.0 : -1.0) * (8.0F + 9.0F * (float) Math.abs(from.x));
		this.blowPitch = (float) from.z * 8.0F;
		this.lurch = -40;
		this.out.event("rammed");
	}

	private void guns(boolean fire) {
		boolean shot = fire && !this.hot && this.time % 3 == 0;
		this.warm(shot, 4.4F, fire && !this.hot ? 0.0F : 1.9F);

		if (!shot) {
			return;
		}

		int pair = this.shots++ & 1;
		this.kick[pair] = 1.0F;
		Vec3[] w = this.way(this.aimYaw, this.aimPitch, this.roll, this.pitch);
		Vec3 right = w[0].cross(w[1]);
		Vec3 far = this.assist(w[0]);

		for (int side = -1; side <= 1; side += 2) {
			// (Upper and lower barrels in turn, left and right crossed.)
			Vec3 at = w[0].scale(3.4).add(right.scale(side * 1.02)).add(w[1].scale((pair == 0 ? 1 : -1) * side * 0.62));
			Bolt bolt = this.shoot(null, at, far.subtract(at), BOLT, 8.0F, false, RED_BOLT);
			bolt.life = 26;
			bolt.fine = this.fine;
			bolt.longer = 6.5F;
		}

		this.out.sound("voyage.flight_turret", null, 0.55, 0.94 + this.random.nextDouble() * 0.12);
		this.out.shake(0.03, 3);
	}

	/** Whom the last shot was aimed at very well. */
	private @Nullable Ship fine;

	/** Where the bolts go: a target very near the line of the guns is met by itself. */
	private Vec3 assist(Vec3 way) {
		Ship best = null;
		double least = 3.4 - (this.hard - 1.0) * 1.6;

		for (Ship ship : this.ships) {
			if (!ship.foe || ship.dying > 0) {
				continue;
			}

			Vec3 lead = meet(Vec3.ZERO, ship.pos(), ship.moved(), BOLT);
			double off = off(Vec3.ZERO, way, ship, lead) - near(Vec3.ZERO, ship);

			if (off < least && lead.length() < 330.0) {
				least = off;
				best = ship;
			}
		}

		if (best == null) {
			this.fine = null;
			return way.scale(240.0);
		}

		Vec3 lead = meet(Vec3.ZERO, best.pos(), best.moved(), BOLT);
		this.fine = fine(Vec3.ZERO, way, best, lead) ? best : null;
		return this.fine != null ? lead : helped(Vec3.ZERO, way, best, lead);
	}

	// --- They come -----------------------------------------------------------------------------------

	private void come() {
		for (Group g : this.waves.get(this.wave)) {
			if (g.at != this.since) {
				continue;
			}

			float base = switch (g.side) {
				case "left" -> -90.0F;
				case "right" -> 90.0F;
				case "front" -> 0.0F;
				case "behind" -> 180.0F;
				default -> this.random.nextFloat() * 360.0F;
			};
			float high = g.side.equals("above") ? 62.0F : 16.0F + this.random.nextFloat() * 14.0F;

			for (int i = 0; i < g.count; i++) {
				float yaw = base + (i - (g.count - 1) * 0.5F) * (g.side.isEmpty() ? 70.0F : 9.0F);
				Vec3 at = Vec3.directionFromRotation(-high - i % 2 * 5.0F, yaw).scale(300.0 + i * 26.0);
				Ship ship = new Ship(g.ram ? Ship.Kind.RAM : Ship.Kind.TIE, true, at, yaw + 180.0F, 0.0F);
				ship.speed = ship.pace = 3.6;
				ship.skill = 0.35F + 0.4F * this.random.nextFloat() + (this.hard - 1.0F) * 0.4F;
				ship.mode = Ship.Mode.RUN;
				ship.goal = this.pass(ship);
				ship.number = i;
				ship.cool = 20;
				this.ships.add(ship);
				this.left--;

				if (g.ram && i == 0) {
					this.out.event("ram");
					this.out.sound("voyage.flight_alarm", null, 0.8, 1.0);
				}
			}

			this.out.sound("voyage.tie_pass", Vec3.directionFromRotation(-high, base).scale(60.0), 1.2, 0.9);
		}
	}

	/** The point it flies at: beside the ship or close over it. */
	private Vec3 pass(Ship ship) {
		double side = (this.random.nextBoolean() ? 1 : -1) * (7.0 + this.random.nextDouble() * 15.0);
		double a = Math.atan2(ship.z, ship.x) + Math.PI / 2.0;
		return new Vec3(Math.cos(a) * side, 3.5 + this.random.nextDouble() * 10.0, Math.sin(a) * side);
	}

	private int think(Ship ship, int busy) {
		double far = ship.pos().length();

		if (ship.kind == Ship.Kind.RAM) {
			// Straight at the ship, swaying; it means to hit.
			double sway = Math.min(26.0, far * 0.16);
			Vec3 aim = new Vec3(Math.sin(ship.age * 0.07 + ship.id) * sway, 1.0 + Math.max(0.0, Math.cos(ship.age * 0.09 + ship.id) * sway * 0.6), Math.cos(ship.age * 0.05 + ship.id) * sway);
			// (The last bit it puts everything into it.)
			ship.pace = far > 200.0 ? 2.6 : far > 64.0 ? 1.8 + 0.25 * this.hard : 2.5 + 0.25 * this.hard;
			ship.steer(aim.subtract(ship.pos()), 4.2F);
			ship.go();

			if (this.time % 16 == 0 && far < 190.0) {
				this.out.sound("voyage.flight_alarm", null, 0.55, 1.0 + 0.4 * (1.0 - far / 190.0));
			}

			if (far < 11.0) {
				this.rammed(ship);
			}

			return busy;
		}

		switch (ship.mode) {
			case RUN -> {
				Vec3 goal = ship.goal == null ? this.pass(ship) : ship.goal;
				Vec3 weave = new Vec3(Math.sin(ship.age * 0.11 + ship.id), Math.cos(ship.age * 0.13 + ship.id) * 0.6, Math.cos(ship.age * 0.11 + ship.id)).scale(Math.min(14.0, far * 0.09));
				ship.pace = far > 170.0 ? 3.4 : 2.35 + 0.35 * this.hard;
				ship.steer(goal.add(weave).subtract(ship.pos()), 3.6F);
				this.fire(ship, far);

				if (ship.distance(goal) < 15.0 || far < 26.0 && ship.off(goal) > 70.0) {
					// Past: away over the ship and round again.
					ship.mode = Ship.Mode.AWAY;
					Vec3 on = ship.ahead();
					float yaw = (float) Math.toDegrees(Math.atan2(-on.x, on.z)) + (this.random.nextFloat() - 0.5F) * 80.0F;
					ship.goal = Vec3.directionFromRotation(-14.0F - this.random.nextFloat() * 34.0F, yaw).scale(AGAIN);
					ship.timer = 0;

					if (this.time - this.close > 26) {
						this.close = this.time;
						this.out.sound("voyage.tie_pass", ship.pos(), 1.4, 0.92 + this.random.nextDouble() * 0.2);
						this.out.shake(0.10, 8);
					}

					busy--;
				}
			}
			case AWAY -> {
				ship.pace = 3.1;
				Vec3 goal = ship.goal == null ? new Vec3(0.0, 80.0, AGAIN) : ship.goal;
				ship.steer(goal.subtract(ship.pos()).add(new Vec3(0.0, Math.sin(ship.age * 0.08) * 20.0, 0.0)), 3.4F);

				if (ship.distance(goal) < 40.0 || ++ship.timer > 130) {
					ship.mode = Ship.Mode.HOLD;
					ship.timer = this.random.nextInt(30);
				}
			}
			default -> {
				// It waits for its turn, circling.
				ship.pace = 2.4;
				Vec3 p = ship.pos();
				Vec3 round = new Vec3(-p.z, 0.0, p.x).normalize().scale(ship.id % 2 == 0 ? 60.0 : -60.0).add(p.scale((AGAIN - far) / Math.max(1.0, far))).add(0.0, 46.0 - p.y, 0.0);
				ship.steer(round, 3.0F);

				if (--ship.timer < 0 && busy < 2 + Math.round(this.hard)) {
					ship.mode = Ship.Mode.RUN;
					ship.goal = this.pass(ship);
					busy++;
				}
			}
		}

		ship.go();

		// Never under the ship.
		if (ship.y < 3.0) {
			ship.y += (3.0 - ship.y) * 0.12;
		}

		return busy;
	}

	private void fire(Ship ship, double far) {
		if (--ship.cool > 0 || far > 185.0 || far < 34.0 || ship.off(Vec3.ZERO) > 24.0) {
			return;
		}

		if (ship.burst <= 0) {
			ship.burst = 4 + this.random.nextInt(4);
		}

		double miss = (1.0 - ship.skill * 0.5) * 11.0;
		Vec3 at = ship.pos().add(ship.ahead().scale(1.6));
		Vec3 aim = SHIP.add(0.0, 4.0, 0.0).add(this.random.nextGaussian() * miss, this.random.nextGaussian() * miss * 0.4, this.random.nextGaussian() * miss);
		Bolt bolt = this.shoot(ship, at, aim.subtract(at), 5.6, 1.35F * this.hard, true, GREEN_BOLT);
		bolt.life = 50;
		bolt.size = 0.15F;
		this.out.sound("voyage.flight_tie_gun", ship.pos(), 1.0, 0.9 + this.random.nextDouble() * 0.2);

		if (--ship.burst > 0) {
			ship.cool = 4;
		} else {
			ship.cool = (int) ((26 + this.random.nextInt(26)) / this.hard);
		}
	}

	@Override
	boolean hitsPlayer(Bolt bolt, Vec3 a, Vec3 b) {
		// The hull as a flat disc under the guns.
		Vec3 p = b.subtract(SHIP).subtract(0.0, 4.1, 0.0);
		Vec3 q = a.subtract(SHIP).subtract(0.0, 4.1, 0.0);

		if (Math.signum(p.y) == Math.signum(q.y) && Math.abs(p.y) > 1.2 || Math.min(p.horizontalDistance(), q.horizontalDistance()) > 13.5) {
			return false;
		}

		double t = Math.abs(q.y - p.y) < 1.0E-4 ? 0.0 : Mth.clamp((q.y - 1.0) / (q.y - p.y), 0.0, 1.0);
		Vec3 at = a.lerp(b, t);
		this.sparks.hit(at, Vec3.ZERO, bolt.colour, true);
		this.wound(bolt.damage, bolt.from == null ? at : bolt.from.pos());
		return true;
	}

	@Override
	void lose() {
		this.wound(200.0F, new Vec3(20.0, 10.0, 20.0));
	}

	private void wound(float much, Vec3 from) {
		if (this.failed > 0 || this.outcome != Outcome.GOING) {
			return;
		}

		this.hull -= much;
		this.hurt = 0;
		this.hurtFrom = from;
		this.out.sound("voyage.flight_hull", null, Math.min(1.0, 0.45 + much * 0.05), 0.9 + this.random.nextDouble() * 0.2);
		this.out.shake(Math.min(0.6, 0.10 + much * 0.035), 7);

		if (this.hull <= 0.0F) {
			this.hull = 0.0F;
			this.failed = 1;
			this.out.event("lost");
			this.sparks.blast(SHIP.add(5.0, 5.0, 8.0), Vec3.ZERO, 7.0);
			this.sparks.blast(SHIP.add(-6.0, 4.0, 3.0), Vec3.ZERO, 6.0);
			this.out.shake(1.2, 40);
			this.out.flash(0.5, 0xFFB070);
			this.out.sound("voyage.flight_blast", null, 1.0, 0.6);
		}
	}

	// --- Drawing -------------------------------------------------------------------------------------

	private static final Vec3 DRIFT = new Vec3(0.0, 0.0, -0.9);

	@Override
	void draw(MeshBuilder b, Eye eye, float partial) {
		this.field(b, eye, 70, 380.0, DRIFT, 24.0, partial);
		this.dust(b, eye, DRIFT.scale(-2.2), partial);
		this.drawShips(b, eye, partial);
		this.drawBolts(b, eye, partial);
		Vector3f[] s = eye.sides();
		this.sparks.draw(b, partial, s[0], s[1], eye.at());
		this.salvos(b, eye, partial);
		this.frame(b, eye, partial);
	}

	@Override
	void kept(Kept kept, Eye eye, float partial) {
		float roll = Mth.lerp(partial, this.roll0, this.roll);
		float nod = Mth.lerp(partial, this.pitch0, this.pitch);
		Matrix4f lie = new Matrix4f().rotateZ((float) Math.toRadians(roll)).rotateX((float) Math.toRadians(nod)).translate((float) SHIP.x, (float) SHIP.y, (float) SHIP.z);
		kept.draw("falcon", b -> Falcon.draw(b, 0.0F, 1.0F, 1.0F, true, 2, 1.0F), lie);
		Vec3[] at = this.fleet(partial);

		for (int i = 0; i < FLEET.length; i++) {
			float[] f = FLEET[i];
			kept.draw("fleet." + i, b -> Destroyer.whole(b.rotateY(f[0]).rotateX(f[1]).rotateZ(f[2]).scale(f[3], f[3], f[3])), pose(at[i]));
		}
	}

	/** The one way they are all turned: a squadron, level and side by side, in the middle of which the Falcon came out. */
	private static final float HEADING = 14.0F;
	/** How the star destroyers lie (turned, nose down, leaning) and how large each one is. */
	static final float[][] FLEET = {{HEADING, 0.0F, 0.0F, 1.7F}, {HEADING, 0.0F, 0.0F, 1.3F}, {HEADING, 0.0F, 0.0F, 1.15F}, {HEADING, 0.0F, 0.0F, 2.5F}};

	/**
	 * Where the star destroyers are: one ahead to the right, one on either side, and the
	 * flagship behind, above the Falcon: it comes closer and closer, one looks up at its belly.
	 */
	private Vec3[] fleet(float partial) {
		Vec3[] at = new Vec3[FLEET.length];

		for (int i = 0; i < at.length; i++) {
			at[i] = fleet(i, this.time + partial);
		}

		return at;
	}

	/** One of them, so many ticks after the battle began. */
	static Vec3 fleet(int which, double time) {
		double on = 1.0 - Math.exp(-time / 2600.0);
		return switch (which) {
			case 0 -> new Vec3(-300.0 + 60.0 * on, 62.0, 590.0 - 45.0 * on);
			case 1 -> new Vec3(-395.0 + 15.0 * on, 54.0, 100.0 * on);
			case 2 -> new Vec3(405.0 - 15.0 * on, 84.0, -260.0 + 110.0 * on);
			default -> new Vec3(-120.0 + 40.0 * on, 285.0 - 15.0 * on, -940.0 + 190.0 * on);
		};
	}

	/** The two at its sides fire at the Falcon now and then, and miss: pairs of bolts that pass over it or under it. */
	private void salvos(MeshBuilder b, Eye eye, float partial) {
		Vec3[] at = this.fleet(partial);
		b.layer(Layer.LIGHT).fullBright();

		for (int ship = 1; ship <= 2; ship++) {
			int clock = this.time + ship * 57;
			int turn = clock / 128;
			Random r = new Random(turn * 31L + ship);
			Vec3 past = new Vec3((r.nextDouble() - 0.5) * 60.0, (r.nextBoolean() ? 1 : -1) * (34.0 + r.nextDouble() * 40.0), (r.nextDouble() - 0.5) * 150.0);

			for (int i = 0; i < 6; i++) {
				double t = (clock % 128 + partial - 8 - i / 2 * 9) * 11.0;

				if (t < 0.0 || t > 900.0) {
					continue;
				}

				Vec3 from = at[ship].add((i % 2 - 0.5) * 5.0, 26.0, 20.0 - i * 8.0);
				Vec3 way = past.add(0.0, i / 2 * 7.0, i / 2 * 12.0).subtract(from).normalize();
				streak(b, from.add(way.scale(t)), way, 20.0F, 0.75F, GREEN_BOLT, eye);
			}
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** What one sits behind: a ring of iron and its bars, the barrels, small lamps. Goes with the eye. */
	private void frame(MeshBuilder b, Eye eye, float partial) {
		Vector3f[] s = eye.sides();
		Vector3f ahead = eye.ahead();
		// (Right-handed, x to the left as the models have it.)
		Matrix4f view = new Matrix4f(-s[0].x, -s[0].y, -s[0].z, 0.0F, s[1].x, s[1].y, s[1].z, 0.0F, ahead.x, ahead.y, ahead.z, 0.0F, (float) eye.at().x, (float) eye.at().y, (float) eye.at().z, 1.0F);
		b.push().multiply(view);
		// (Some light falls on it out of the cabin.)
		b.space(SpaceSky.SUN, 0.46F).layer(Layer.SOLID).worldLight();
		int parts = 32;
		double[][] rings = {{0.56, 0.62, 0.050}, {0.985, 0.70, 0.070}};

		for (double[] ring : rings) {
			for (int i = 0; i < parts; i++) {
				double a = Math.PI * 2.0 * i / parts;
				double c = Math.PI * 2.0 * (i + 1) / parts;
				float r0 = (float) ring[0];
				float r1 = (float) (ring[0] + ring[2]);
				float z = (float) (ring[1] + 0.32);
				Vector3f p0 = polar(a, r0, z);
				Vector3f p1 = polar(c, r0, z);
				Vector3f q0 = polar(a, r1, z);
				Vector3f q1 = polar(c, r1, z);
				b.fit(ShipsTiles.PLATE).colour(0x8E949C);
				b.quad(q0, q1, p1, p0, 0, 0, 0.5F, 0.25F, new Vector3f(0.0F, 0.0F, -1.0F));
				b.colour(0x5A5E66).quad(p0, p1, polar(c, r0, z + 0.09F), polar(a, r0, z + 0.09F), 0, 0, 0.5F, 0.25F, polar((a + c) / 2, -1.0F, 0.0F));
			}
		}

		for (int i = 0; i < 8; i++) {
			double a = Math.PI / 4.0 * i + Math.PI / 8.0;
			Vector3f p = polar(a, 0.60F, 0.99F);
			Vector3f q = polar(a, 1.9F, 0.88F);
			b.fit(ShipsTiles.PLATE).colour(0x7E848C).pipe(0.030F, 6, p.x, p.y, p.z, q.x, q.y, q.z);
		}

		// The barrels: left and right, an upper and a lower one each.
		for (int side = -1; side <= 1; side += 2) {
			for (int up = -1; up <= 1; up += 2) {
				int pair = up * side > 0 ? 0 : 1;
				float back = Mth.lerp(partial, Math.min(1.0F, this.kick[pair] / 0.62F), this.kick[pair]) * 0.42F;
				float x = -side * 1.30F;
				float y = up * 0.74F;
				b.push().translate(x, y, 1.0 - back).rotateY(side * 3.4F).rotateX(up * 2.0F);
				b.fit(ShipsTiles.FIGHTER_DARK).colour(0xA8A29A).box(-0.10, -0.10, 0.0, 0.10, 0.10, 0.7);
				b.fit(ShipsTiles.PLATE).colour(0x9A9EA4).can(new Vector3f(0.0F, 0.0F, 0.6F), new Vector3f(0.0F, 0.0F, 1.5F), 0.065F, 0.05F, 8, 2.0F, false, false);
				b.can(new Vector3f(0.0F, 0.0F, 2.0F), new Vector3f(0.0F, 0.0F, 0.28F), 0.085F, 0.085F, 8, 2.0F, true, true);

				if (this.heat > 30.0F) {
					b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(Sparks.shade(0xFF5A28, (this.heat - 30.0F) / 80.0F)).box(-0.052, -0.052, 1.5, 0.052, 0.052, 2.0);
				}

				if (this.kick[pair] > 0.3F) {
					float hot = Math.min(1.0F, this.kick[pair] * 1.2F);
					Vector3f across = new Vector3f(1.0F, 0.0F, 0.0F);
					Vector3f upward = new Vector3f(0.0F, 1.0F, 0.0F);
					Vector3f muzzle = new Vector3f(0.0F, 0.0F, 1.0F);
					b.layer(Layer.LIGHT).fullBright().twoSided(true);
					// A soft glow round the mouth, a white heart in it, short rays, and a tongue of fire ahead.
					b.fit(EffectsTiles.DOT).colour(Sparks.shade(0xFF7A3C, hot * 0.8F));
					Sparks.board(b, 0.0F, 0.0F, 2.25F, 0.62F * hot, 0.0F, across, upward, muzzle);
					b.colour(Sparks.shade(0xFFF2D0, hot));
					Sparks.board(b, 0.0F, 0.0F, 2.22F, 0.26F * hot, 0.0F, across, upward, muzzle);
					b.fit(EffectsTiles.FLARE).colour(Sparks.shade(0xFFB070, hot * 0.75F));
					Sparks.board(b, 0.0F, 0.0F, 2.3F, 0.34F * hot, this.time * 47.0F, across, upward, muzzle);
					b.fit(EffectsTiles.STREAK).colour(Sparks.shade(0xFFC890, hot));
					float w = 0.13F * hot;
					float far = 2.4F + 1.5F * hot;
					b.quad(new Vector3f(-w, 0.0F, far), new Vector3f(-w, 0.0F, 2.2F), new Vector3f(w, 0.0F, 2.2F), new Vector3f(w, 0.0F, far), 0.0F, 0.0F, 1.0F, 1.0F, upward);
					b.quad(new Vector3f(0.0F, -w, far), new Vector3f(0.0F, -w, 2.2F), new Vector3f(0.0F, w, 2.2F), new Vector3f(0.0F, w, far), 0.0F, 0.0F, 1.0F, 1.0F, across);
					b.twoSided(false);
				}

				b.layer(Layer.SOLID).worldLight().white();
				b.pop();
			}
		}

		// Lamps on the ring: they blink red while the ship is hurt.
		boolean red = this.hurt < 16 && this.time / 3 % 2 == 0 || this.hull < 35.0F && this.time / 9 % 2 == 0;
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP);

		for (int i = 0; i < 4; i++) {
			Vector3f p = polar(Math.PI / 2.0 * i + Math.PI / 4.0, 0.585F, 0.985F);
			b.colour(red ? 0xFF4030 : i % 2 == 0 ? 0xFFC070 : 0x7CD8FF).box(p.x - 0.011, p.y - 0.011, p.z - 0.012, p.x + 0.011, p.y + 0.011, p.z);
		}

		b.space(SpaceSky.SUN, FlightScene.AMBIENT).layer(Layer.SOLID).worldLight().white();
		b.pop();
	}

	private static Vector3f polar(double a, float r, float z) {
		return new Vector3f((float) Math.cos(a) * r, (float) Math.sin(a) * r, z);
	}
}
