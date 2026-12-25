package com.phiro.sabercraft.voyage.fight;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.VoyageSession;

/** Phase 34: shock waves along the ground: they run outwards evenly, and one jumps over them (or away through them). */
public final class Waves {
	/** So near the middle it is still rising: whoever got out of the blow itself is safe there. */
	private static final double RISES = 1.6;
	/** Whoever stands so much higher is out of its way. */
	private static final double HIGH = 1.4;
	/** Ticks between the blow on the ground and the wave: time to see it. */
	private static final int WAITS = 3;

	private static final class Wave {
		final Vec3 at;
		final double speed;
		final double most;
		final float damage;
		double radius;
		int wait = WAITS;
		boolean met;

		Wave(Vec3 at, double from, double speed, double most, float damage) {
			this.at = at;
			this.radius = from;
			this.speed = speed;
			this.most = most;
			this.damage = damage;
		}
	}

	private final List<Wave> all = new ArrayList<>();

	private Waves() {
	}

	/** One starts there: how fast it runs (blocks a tick), how far, what it takes. Drawn just as it hits. */
	public static void start(VoyageSession s, Vec3 at, double speed, double most, float damage, int colour) {
		s.data(Waves.class, Waves::new).all.add(new Wave(at, 0.0, speed, most, damage));
		s.after(WAITS, () -> Fx.draw(s, "wave", at, at, most, (int) Math.ceil(most / speed), colour));
	}

	static void tick(VoyageSession s) {
		Waves waves = s.data(Waves.class, Waves::new);

		if (waves.all.isEmpty()) {
			return;
		}

		Vec3 me = s.pos();
		boolean slow = FightData.of(s).focusTicks > 0 && s.time() % 2 == 0;

		for (Iterator<Wave> it = waves.all.iterator(); it.hasNext();) {
			Wave wave = it.next();

			if (!slow && wave.wait-- > 0 || slow && wave.wait > 0) {
				continue;
			}

			double before = wave.radius;
			wave.radius += slow ? 0.0 : wave.speed;
			double off = Math.hypot(me.x - wave.at.x, me.z - wave.at.z);

			if (!wave.met && off >= RISES && off <= wave.radius + 0.25 && off >= before - 0.45 && me.y - wave.at.y < HIGH && wave.at.y - me.y < 2.5) {
				wave.met = true;
				double floor = s.ways(s.place()).floor(me.x, me.y - 0.5, me.z, 1.4);
				boolean over = !s.player().onGround() && (Double.isNaN(floor) || me.y - floor > 0.22);

				if (over || Blow.evading(s)) {
					FightData.of(s).count("wave.over");
				} else if (s.time() - FightData.of(s).hurtAt > 20) {
					// (Whom the blow itself has just hit it spares.)
					FightData.of(s).count("wave.hurt");
					Blow.hurt(s, wave.at, wave.damage * s.difficulty().bossDamage, 0.55);
				}
			}

			if (wave.radius >= wave.most) {
				it.remove();
			}
		}
	}
}
