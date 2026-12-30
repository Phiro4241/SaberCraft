package com.phiro.sabercraft.voyage.quest.s3;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Side;

/**
 * Phase 34: the first memory: a line of sixteen that hands on crates, and the seventeenth at its end
 * who puts them down. All of it goes by the beat; who is late breaks something, who is early grasps
 * at air. And when the shift is over, the line goes on, with nothing in its hands.
 */
final class Shift {
	private static final Where AT = Where.map(338.6, Memory.F, 361.2, -90.0F);
	private static final int UNITS = 16;
	private static final int CRATES = 10;
	/** How often nothing is handed on before it is over. */
	private static final int NOTHINGS = 7;
	private static final Vec3 GIVES = new Vec3(339.62, Memory.F + 1.02, 361.16);
	private static final Vec3 PALLET = new Vec3(339.2, Memory.F + 0.75, 363.7);
	/** How long after the beat it still counts as on the beat. */
	private static final int ON_IT = 9;
	/** What the taking and the putting down sound like, one after the other. */
	private static final int[] TUNE = {1, 3, 2, 5, 3, 1, 2, 4, 5, 3, 4, 2, 3, 1};

	private enum Part {
		BEFORE, WORK, OVER, NOTHING, DONE
	}

	private static final class Line {
		Part part = Part.BEFORE;
		int beat;
		int left = 40;
		int since;
		/** The sixteenth holds one out; the player has it. */
		boolean offered;
		boolean mine;
		int put;
		int broken;
		int early;
		int note;
		/** How long they all look at the player. */
		int stare;
		int waited;
	}

	private Shift() {
	}

	static void stage(Quest quest) {
		Memory.stage(quest, "work", 1, 17.4, AT).weather(0.0F).music("none")
				.enter(s -> {
					s.fresh(Line.class, Line::new).left = 170;

					for (int i = 0; i < UNITS; i++) {
						// (The nearest is the sixteenth.)
						Actor unit = Memory.figure(s, "s3.unit." + (UNITS - i), "dockdroid:" + (UNITS - i), x(i), z(i), 0.0F, "droid", UNITS - i);
						unit.solid = true;
					}

					s.after(34, () -> Droid.line(s, 101));
					s.after(90, () -> Droid.line(s, 102));
					s.after(150, () -> Droid.line(s, 103));
					take(s);
				})
				.tick(Shift::tick);
	}

	/** The line bends to the right, so that one sees more of it than one back. */
	private static double x(int i) {
		return 340.55 + i;
	}

	private static double z(int i) {
		return 361.2 + 4.7 * Math.pow(i / 15.0, 1.4) + (i % 2 == 0 ? -0.08 : 0.08);
	}

	/** Which way is across the line there. */
	private static float across(int i) {
		return (float) Math.toDegrees(Math.atan(0.44 * Math.pow(i / 15.0, 0.4)));
	}

	// --- The beat --------------------------------------------------------------------------------------------------------------

	private static int period(Line line) {
		return line.part == Part.NOTHING ? 30 : line.put < 3 ? 40 : line.put < 6 ? 34 : 28;
	}

	private static void tick(VoyageSession s) {
		Line line = s.data(Line.class, Line::new);
		line.since++;

		if (line.stare > 0) {
			line.stare--;
		}

		if (line.part != Part.OVER && line.part != Part.DONE && --line.left <= 0) {
			if (line.part == Part.BEFORE) {
				line.part = Part.WORK;
			}

			beat(s, line);
			line.left = period(line);
			line.since = 0;
		}

		rows(s, line);
		s.set("tmp.s3.offered", line.offered);
	}

	/** Every second beat the sixteenth has one for the player. */
	private static void beat(VoyageSession s, Line line) {
		boolean gives = (line.beat + 1) % 2 == 0;

		if (gives && (line.mine || line.offered && line.part == Part.NOTHING)) {
			// The whole line waits for one.
			line.stare = 34;

			if (line.waited++ == 1) {
				Droid.line(s, line.mine ? 114 : 110);
			}

			return;
		}

		if (gives && line.offered) {
			line.offered = false;
			line.broken++;
			line.stare = 60;
			s.sound("voyage.wood_break", GIVES, 1.0F, 0.9F);
			s.effect("dust", new Vec3(GIVES.x + 0.2, Memory.F + 0.2, GIVES.z), 0.8);
			Droid.line(s, 105, line.broken);
			return;
		}

		line.beat++;
		line.waited = 0;
		boolean first = line.beat % 4 == 1;

		// Sixteen pairs of feet.
		for (int i = 0; i < 3; i++) {
			s.sound("droid.step", new Vec3(342.0 + i * 5.0, Memory.F, 362.0 + i), first ? 1.1F : 0.75F, first ? 0.55F : 0.66F);
		}

		if (gives) {
			line.offered = true;

			if (line.part == Part.WORK && line.put == CRATES - 1) {
				Droid.line(s, 108);
			}
		}
	}

	private static void rows(VoyageSession s, Line line) {
		boolean over = line.part == Part.OVER || line.part == Part.DONE;

		for (int i = 0; i < UNITS; i++) {
			Actor unit = s.actor("s3.unit." + (UNITS - i));

			if (unit == null) {
				continue;
			}

			boolean has = i == 0 ? line.offered : (i + line.beat) % 2 == 0;
			float want = has ? 62.0F : -62.0F;

			if (over || line.part == Part.BEFORE) {
				want = 0.0F;
				has = line.part == Part.BEFORE && i % 2 == 0;
			}

			if (line.stare > 6 && line.part != Part.NOTHING) {
				unit.headYaw += Math.clamp(net.minecraft.util.Mth.wrapDegrees(Where.look(unit.pos(), s.pos()) - unit.headYaw), -14.0F, 14.0F);
			} else {
				Memory.turns(unit, across(i) + want, over ? 3.0F : 16.0F);
			}

			String held = has && line.part != Part.NOTHING && !over ? "crate" : "";

			if (!unit.held.equals(held)) {
				unit.hold(held);
			}

			// (The last rounds they sway.)
			String act = line.part == Part.NOTHING && line.put >= 4 ? "dance" : has ? "carry" : "";

			if (!unit.act.equals(act)) {
				unit.act(act);
			}
		}
	}

	// --- What the player does -------------------------------------------------------------------------------------------------------

	private static void take(VoyageSession s) {
		s.unspot("s3.put");
		Side.spot(s, "s3.take", GIVES).text(s.data(Line.class, Line::new).part == Part.NOTHING ? "s3.nothing" : "s3.take").radius(0.9F).reach(3.4F).then(Shift::takes);
	}

	private static void takes(VoyageSession s) {
		Line line = s.data(Line.class, Line::new);

		if (!line.offered) {
			line.early++;
			Droid.arms(s, Droid.OUT);
			s.after(9, () -> Droid.arms(s, Droid.IDLE));
			s.sound("voyage.cloth_flap", null, 0.4F, 0.7F);

			if (line.part == Part.WORK && line.early % 3 == 1) {
				Droid.line(s, 106);
			}

			return;
		}

		line.offered = false;
		line.mine = true;
		sounds(s, line);

		if (line.part == Part.NOTHING) {
			Droid.lifts(s);

			if (line.put == 0) {
				Droid.line(s, 110);
				// The night goes by over it.
				s.hourTo(6.3, 1250);
			}
		} else {
			Droid.lifts(s, "crate_wood:" + line.put % 4, GIVES.add(0.0, -0.4, -0.35), across(0));
		}

		s.unspot("s3.take");
		Side.spot(s, "s3.put", PALLET).text("s3.put").radius(1.0F).reach(3.6F).then(Shift::puts);
	}

	private static void puts(VoyageSession s) {
		Line line = s.data(Line.class, Line::new);
		line.mine = false;
		sounds(s, line);

		if (line.part != Part.WORK) {
			Droid.empty(s);
		}

		if (line.part == Part.WORK) {
			int at = line.put;
			Vec3 to = new Vec3(339.7 - at % 3 * 1.05, Memory.F + at / 3 * 0.9, 364.25 + (at / 3 % 2) * 0.12);
			float yaw = at * 37 % 14 - 7;
			Droid.puts(s, "crate_wood:" + at % 4, to, yaw, () -> {
				Memory.crate(s, "s3.put." + at, at % 4, to.x, to.y, to.z, yaw);
				s.sound("voyage.door_wood", PALLET, 0.7F, 0.62F);
				s.effect("dust", new Vec3(PALLET.x, Memory.F + 0.1, PALLET.z), 0.35);
			});
			line.put++;

			switch (line.put) {
				case 1, 4, 7 -> Droid.line(s, 104, line.put);
				case 3 -> Droid.line(s, 107);
				case CRATES -> over(s, line);
				default -> {
				}
			}

			if (line.part == Part.WORK) {
				take(s);
			}
		} else {
			line.put++;

			switch (line.put) {
				case 1 -> Droid.line(s, 111);
				case 3 -> Droid.line(s, 112);
				case NOTHINGS - 1 -> Droid.line(s, 113);
				default -> {
				}
			}

			if (line.put >= NOTHINGS) {
				line.part = Part.DONE;
				s.after(50, () -> Memory.ends(s, "s3.see.swing"));
			} else {
				take(s);
			}
		}
	}

	/** On the beat it is a tone, else only a thud. */
	private static void sounds(VoyageSession s, Line line) {
		boolean on = line.since <= ON_IT || line.part == Part.NOTHING;
		s.sound("droid.step", s.pos(), 0.8F, 0.9F);

		if (on) {
			tone(s, line.note, line.part == Part.NOTHING ? 0.8F : 0.5F);
			line.note++;
		}
	}

	/** The n-th tone of the tune the line has; Seventeen still has it. */
	static void tone(VoyageSession s, int n, float volume) {
		s.sound("voyage.stone_" + TUNE[Math.floorMod(n, TUNE.length)], null, volume, 1.0F);
	}

	// --- After hours ---------------------------------------------------------------------------------------------------------------

	private static void over(VoyageSession s, Line line) {
		line.part = Part.OVER;
		line.offered = false;
		s.unspot("s3.take");
		s.after(26, () -> {
			Actor man = Memory.figure(s, "s3.foreman", "docker:4", 352.6, 359.4, 90.0F, "", 0);
			man.name = "who.s3.foreman";
			man.name = "who.s3.foreman";
			s.sound("voyage.bell_low", new Vec3(345.0, 90.0, 340.0), 0.8F, 1.0F);
			s.walk(man, Where.map(333.0, Memory.F, 359.6, 90.0F), 2.3, () -> s.gone("s3.foreman"));
			s.after(34, () -> s.bark("s3.foreman", "s3.shift"));
		});
		s.after(150, () -> Droid.line(s, 109));
		s.after(250, () -> {
			// Far down the line somebody taps four times.
			for (int i = 0; i < 4; i++) {
				s.after(1 + i * 15, () -> s.sound("droid.step", new Vec3(355.0, Memory.F, 365.5), 1.3F, 0.55F));
			}
		});
		s.after(312, () -> {
			line.part = Part.NOTHING;
			line.put = 0;
			line.beat = 0;
			line.left = 2;
			line.note = 0;
			take(s);
		});
	}
}
