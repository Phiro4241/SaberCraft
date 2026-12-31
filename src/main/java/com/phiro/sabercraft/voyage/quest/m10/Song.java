package com.phiro.sabercraft.voyage.quest.m10;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Fx;
import com.phiro.sabercraft.voyage.fight.RingDuelist;
import com.phiro.sabercraft.voyage.fight.Waves;

/**
 * Phase 34: the third part of the duel: the song, played by pushing the five great stones between
 * his strokes. The first five notes he knows too: the next stone glows, and the floor before it
 * rises, out of his waves' way. Then he does not know how it goes on, and nothing glows; but one of
 * those who were there stands at the right stone and waves. Every note makes him forget himself for
 * a moment; his strength never falls below what is still to be played.
 */
final class Song extends RingDuelist {
	/** Which stone, in turn; the first {@link #KNOWN} of them he can play himself. */
	static final int[] NOTES = {4, 1, 5, 4, 3, 2, 3, 4};
	static final int KNOWN = 5;
	private static final float TOP = 0.36F;
	private static final float LEAST = 0.105F;
	/** How long he stands open after a note. */
	private static final int LOST = 46;
	private static final double PLATE = 2.7;
	/** So long the light shows where a plate will come, and so long one blinks before it sinks. */
	private static final int COMES = 26;
	private static final int SINKS = 40;
	private static final String PLAYED = "m10.notes";

	private static final class Tune {
		@Nullable Song him;
		int at;
		/** Since when that note is due, and how often it was missed. */
		int since;
		int wrong;
		boolean waved;
		boolean over;
		/** Which plates are to be up, since when each has been on its way (or has held), whether somebody has stood on this one. */
		final boolean[] wanted = new boolean[6];
		final int[] moves = new int[6];
		boolean stood;
	}

	private boolean sung;

	Song(VoyageSession s, Actor actor) {
		super(s, actor);
		s.data(Tune.class, Tune::new).him = this;
	}

	private static Tune of(VoyageSession s) {
		return s.data(Tune.class, Tune::new);
	}

	/** The share of his strength he keeps until the next note. */
	private static float keeps(int at) {
		return TOP - (TOP - LEAST) * (at + 1) / (NOTES.length + 1);
	}

	/** Once the last note has sounded nothing begins any more. */
	@Override
	public String music() {
		return this.sung ? "none" : super.music();
	}

	@Override
	public float struck(VoyageSession s, Actor a, Hit hit) {
		float least = a.maxHealth * keeps(of(s).at);
		float room = Math.max(0.01F, a.health - least);
		return super.struck(s, a, hit.damage() > room ? new Hit(hit.kind(), room, hit.from(), hit.heavy()) : hit);
	}

	// --- The stones -----------------------------------------------------------------------------------------

	void starts(VoyageSession s) {
		for (int i = 1; i <= 5; i++) {
			int stone = i;
			Force.lever(s, "m10.stone." + i, new Where(Where.PLANET, Ring.at(Ring.angle(i), 17.1, 3.3), 0.0F), x -> rings(x, stone)).push().again().range(9.0);
		}

		// Whoever fell takes the song up again one note before where it broke off.
		Tune tune = of(s);
		tune.at = Math.clamp(s.count(PLAYED) - 1, 0, NOTES.length - 1);

		if (tune.at > 0) {
			this.actor.health = Math.min(this.actor.health, this.actor.maxHealth * keeps(tune.at - 1));
		}

		next(s);
		s.after(30, () -> s.hint("hint.m10.pillar"));
		s.after(260, () -> {
			if (s.at("m10.tide")) {
				s.hint("hint.m10.plate");
			}
		});
	}

	/** What comes now: the light goes to it, the floor before it rises and sinks elsewhere. */
	private static void next(VoyageSession s) {
		Tune tune = of(s);
		tune.since = 0;
		tune.wrong = 0;
		tune.waved = false;

		// A plate always belongs to the stone behind it, and there is never more than the one that is needed.
		for (int i = 1; i <= 5; i++) {
			boolean due = i == NOTES[tune.at];
			s.showNow("choir.tone." + i, due && tune.at < KNOWN);

			if (due != tune.wanted[i]) {
				tune.wanted[i] = due;
				tune.moves[i] = 0;
			}
		}
	}

	/** Where the floor before a stone is on its way: first the light shows where, then it comes up; before it sinks it blinks. */
	private static void plate(VoyageSession s, Tune tune, int i) {
		String rise = "choir.rise." + i;
		boolean up = s.has("tmp.w." + rise);
		Vec3 floor = middle(i);
		Vec3 stone = Ring.at(Ring.angle(i), 15.6, 0.0);
		int age = tune.moves[i]++;

		if (tune.wanted[i] != up) {
			if (age == 0) {
				Fx.draw(s, up ? "plate.sinks" : "plate.comes", floor.add(0.0, up ? 2.0 : 0.0, 0.0), stone, PLATE, up ? SINKS : COMES, up ? 0xFFA860 : 0xFFD88A);

				if (up) {
					s.sound("voyage.pillar_sink", floor, 0.5F, 1.4F);
				} else {
					s.sound("voyage.crystal_wakes", floor, 0.5F, 0.8F);
				}
			} else if (up && age == SINKS) {
				s.showNow(rise, false);
				s.sound("voyage.pillar_sink", floor, 1.0F, 1.0F);
				s.effect("dust", floor.add(0.0, 0.4, 0.0), 2.6);
			} else if (!up && age == COMES) {
				s.showNow("choir.half." + i, true);
				s.sound("voyage.pillar_rise", floor, 1.0F, 1.0F);
				s.effect("dust", floor.add(0.0, 0.8, 0.0), 2.6);
				lifts(s, floor, 1.0);
			} else if (!up && age >= COMES + 8) {
				s.showNow(rise, true);
				s.showNow("choir.half." + i, false);
				s.effect("dust", floor.add(0.0, 1.6, 0.0), 2.2);
				lifts(s, floor, 2.0);
				tune.moves[i] = 0;
				tune.stood = false;
			}

			return;
		}

		if (up && age % 40 == 0) {
			// Its edge shines for as long as it holds.
			Fx.draw(s, "plate.holds", floor.add(0.0, 2.0, 0.0), stone, PLATE, 41, 0xFFE8B0);
		}

		if (up && s.pos().y > Ring.Y + 1.9 && Math.hypot(s.pos().x - floor.x, s.pos().z - floor.z) < PLATE + 0.3 && !s.filming()) {
			// Whoever stands on it wakes the stone behind it: the light runs from one to the other.
			if (!tune.stood || s.every("m10.link", 60)) {
				Fx.draw(s, "plate.link", floor.add(0.0, 2.0, 0.0), Ring.at(Ring.angle(i), 16.4, 2.6), PLATE, 34, 0xFFE8B0);

				if (!tune.stood) {
					tune.stood = true;
					s.sound("voyage.stone_" + i, stone.add(0.0, 2.0, 0.0), 0.45F, 1.0F);
					s.effect("glow", Ring.at(Ring.angle(i), 16.0, 3.0), 2.4);
				}
			}
		}
	}

	private static Vec3 middle(int stone) {
		return Ring.at(Ring.angle(stone), com.phiro.sabercraft.planet.area.trench.Choir.RISE, 0.0);
	}

	/** Whoever stands there goes up with it. */
	private static void lifts(VoyageSession s, Vec3 middle, double most) {
		ServerPlayer player = s.player();
		double high = Math.min(most, lift(s.pos(), middle));

		if (high > 0.0 && s.pos().y < Ring.Y + high) {
			Vec3 to = s.world(new Vec3(s.pos().x, Ring.Y + high, s.pos().z));
			player.teleportTo(s.level(), to.x, to.y, to.z, java.util.Set.of(Relative.X_ROT, Relative.Y_ROT), 0.0F, 0.0F, false);
		}

		for (Actor actor : s.actors()) {
			double much = Math.min(most, lift(actor.pos(), middle));

			if (much > 0.0 && !actor.key.startsWith("kid.") && actor.y < Ring.Y + much) {
				actor.y = Ring.Y + much;
			}
		}
	}

	/** How high the floor is there once it has risen (0: it does not reach there, or they are above it). */
	private static double lift(Vec3 at, Vec3 middle) {
		double off = Math.hypot(at.x - middle.x, at.z - middle.z);
		double high = off < PLATE + 0.5 ? 2.0 : off < PLATE + 1.5 ? 1.0 : 0.0;
		return at.y < Ring.Y + high - 0.01 && at.y > Ring.Y - 1.0 ? high : 0.0;
	}

	/** A stone was struck. */
	private static void rings(VoyageSession s, int stone) {
		Tune tune = of(s);
		Song him = tune.him;

		if (him == null || tune.over || him.state() == State.BEATEN || s.filming()) {
			return;
		}

		Vec3 at = Ring.at(Ring.angle(stone), 16.6, 2.6);
		s.sound("voyage.stone_" + stone, at, 1.6F, 1.0F);

		if (stone != NOTES[tune.at]) {
			tune.wrong++;
			s.after(8, () -> s.sound("voyage.stone_wrong", at, 1.2F, 1.0F));
			Fx.draw(s, "ring", Ring.at(Ring.angle(stone), 14.8, 0.1), at, 5.0, 14, 0xC05A4A);
			Waves.start(s, Ring.at(Ring.angle(stone), 14.6, 0.05), 0.42, 9.0, 2.0F, 0xC05A4A);

			if (s.every("m10.wrong", 100)) {
				s.after(16, () -> s.bark("jorin", "m10.t.wrong"));
			}

			return;
		}

		int number = tune.at++;
		s.count(PLAYED, Math.max(s.count(PLAYED), tune.at));
		Actor jorin = him.actor;
		jorin.health = Math.max(jorin.maxHealth * LEAST, Math.min(jorin.health, jorin.maxHealth * keeps(number)));
		s.showNow("choir.tone." + stone, true);
		s.sound("voyage.force_echo", at, 0.8F, 1.0F);
		Fx.draw(s, "ring", Ring.at(Ring.angle(stone), 14.8, 0.1), at, 9.0, 18, 0xFFD88A);
		Fx.draw(s, "pulse", at, at, 2.6, 24, 0xFFD88A);
		s.shake(0.4, 10);
		him.chain.clear();
		him.opens(s, number == KNOWN - 1 ? 84 : LOST);

		if (number < 4) {
			s.after(8, () -> s.bark("jorin", "m10.t." + (number + 1)));
		} else if (number == KNOWN - 1) {
			s.after(14, () -> s.bark("jorin", "m10.t.5"));
		}

		if (number >= KNOWN) {
			// Something far below has heard it, and is nearer each time.
			int near = number - KNOWN;
			s.after(30, () -> {
				s.sound("voyage.singer_deep", new Vec3(690.0, -30.0 + near * 14.0, 402.0), 2.2F, 0.7F + near * 0.08F);
				s.shake(0.3 + near * 0.1, 12);
				s.effect("dust", new Vec3(684.0 + near * 6.0, Ring.Y + 1.0, 386.0), 3.0);
			});
		}

		if (tune.at >= NOTES.length) {
			tune.over = true;
			him.sung = true;
			him.halt();
			jorin.act("stagger");
			s.overMusic("none");

			for (int i = 1; i <= 5; i++) {
				s.showNow("choir.tone." + i, true);
				Force.unlever(s, "m10.stone." + i);
			}

			s.after(26, () -> s.film("m10.rise", VoyageSession::next));
			return;
		}

		s.after(number == KNOWN - 1 ? 40 : 26, () -> next(s));
	}

	// --- Every tick ------------------------------------------------------------------------------------------

	static void tick(VoyageSession s) {
		Tune tune = of(s);

		if (tune.over || tune.him == null || s.filming()) {
			return;
		}

		tune.since++;

		for (int i = 1; i <= 5; i++) {
			plate(s, tune, i);
		}

		if (tune.at < KNOWN) {
			return;
		}

		// The part he never heard: one of them has run to the right stone.
		int stone = NOTES[tune.at];
		// (On the plate before it, if that has risen: seen from everywhere.)
		Vec3 where = Ring.at(Ring.angle(stone) + 7.0, 12.8, s.has("tmp.w.choir.rise." + stone) ? 2.0 : 0.0);
		int again = s.count("help.m10.tide") > 1 ? 40 : 90;

		if (tune.since == 34) {
			Actor kid = Ring.echo(s, "m10.kid", "echo:child:5", new Where(Where.PLANET, where, Where.look(where, new Vec3(Ring.X, Ring.Y, Ring.Z))), 1.0F);
			kid.act("beckon");
			// (A small light in a dark hall is seen from everywhere.)
			kid.hold("lantern");
			s.sound("voyage.children_far", where, 1.0F, 1.1F);
			Fx.draw(s, "pulse", where.add(0.0, 0.8, 0.0), where.add(0.0, 0.8, 0.0), 1.2, 24, 0x9CD8FF);
		} else if (tune.since == 34 + again / 2) {
			s.bark("m10.kid", tune.at == KNOWN ? "m10.t.here" : "m10.t." + (tune.at + 1));
			s.hint("hint.m10.child");
		} else if (tune.since == 34 + again * 3 / 2 && tune.at == KNOWN) {
			s.bark("m10.kid", "m10.t.6");
		} else if (tune.since == 34 + again * 3) {
			boolean elin = Quay.elinTaken(s);
			s.bark(elin ? "elin" : "wenna", elin ? "m10.t.elin" : "m10.t.wenna");
		} else if (tune.since == 34 + again * 5) {
			// (It is no riddle to be stuck at.)
			s.showNow("choir.tone." + stone, true);
		}

		if (tune.since > 34 && tune.since % 40 == 0) {
			Fx.draw(s, "pulse", where.add(0.0, 0.9, 0.0), where.add(0.0, 0.9, 0.0), 1.0, 20, 0x9CD8FF);
			s.effect("glow", where.add(0.0, 0.9, 0.0), 1.5);
		}
	}

	/** Where the marker shows: at the glowing stone; later only once one has looked about for a while. */
	static @Nullable Vec3 goal(VoyageSession s) {
		Tune tune = of(s);
		return tune.over || tune.at >= NOTES.length || tune.at >= KNOWN && tune.since < 300 ? null : Ring.at(Ring.angle(NOTES[tune.at]), 16.8, 5.2);
	}
}
