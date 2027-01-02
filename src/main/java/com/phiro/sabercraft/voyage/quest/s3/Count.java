package com.phiro.sabercraft.voyage.quest.s3;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the fourth memory: children in pairs in the fog, to be counted. Whoever one passes has
 * been counted. Three times; and it only comes right because one of them sees to it.
 */
final class Count {
	private static final Where AT = Where.map(347.4, Memory.F, 363.4, 90.0F);
	private static final int PAIRS = 14;
	private static final double WEST = 334.0;
	private static final double APART = 0.94;
	private static final double NEAR_ROW = 361.9;
	private static final double FAR_ROW = 361.15;
	/** The pair of the smallest one and the boy who holds on to it. */
	private static final int LITTLE = 9;
	private static final int BOY = 28;
	private static final Vec3 WOMAN = new Vec3(348.6, Memory.F, 361.6);
	private static final Vec3 STACK = new Vec3(339.7, Memory.F, 365.7);
	private static final Vec3 BEHIND = new Vec3(339.45, Memory.F, 367.5);
	private static final double FOG = 84.9;

	private static final class Row {
		final Set<Integer> counted = new HashSet<>();
		int round;
		boolean counting;
		boolean hidden;
		boolean found;
		boolean asked;
		/** Where one was the tick before (NaN: nowhere yet). */
		double before = Double.NaN;
	}

	private Count() {
	}

	private static double x(int i) {
		return WEST + i / 2 * APART;
	}

	static void stage(Quest quest) {
		Memory.stage(quest, "count", 4, 22.4, AT).weather(0.0F).music("none")
				.talk("s3.woman", s -> s.data(Row.class, Row::new).asked ? "s3.report" : null)
				.enter(s -> {
					s.fogAt(FOG);
					s.tideNow();
					Row row = s.fresh(Row.class, Row::new);

					for (int i = 0; i < 28; i++) {
						Actor kid = Memory.figure(s, "s3.kid." + i, "child:" + (i == LITTLE * 2 ? 7 : look(i)), x(i) + (i * 37 % 10 - 5) * 0.012, i % 2 == 0 ? NEAR_ROW : FAR_ROW, 0.0F, "child", kilos(i));
						kid.scale = i == LITTLE * 2 ? 0.72F : 0.86F + i * 53 % 17 * 0.012F;
					}

					Actor boy = Memory.figure(s, "s3.kid." + BOY, "child:2", x(LITTLE * 2) + 0.42, NEAR_ROW + 0.52, 160.0F, "boy", 31);
					boy.act("handhold").close("s3.kid." + LITTLE * 2);
					Actor woman = Memory.figure(s, "s3.woman", "ilyra", WOMAN.x, WOMAN.z, 70.0F, "woman", 0);
					woman.act("count");
					Memory.crate(s, "s3.stack.0", 0, STACK.x, STACK.y, STACK.z, 6.0F);
					Memory.crate(s, "s3.stack.1", 1, STACK.x + 1.0, STACK.y, STACK.z + 0.1, -9.0F);
					Memory.crate(s, "s3.stack.2", 2, STACK.x + 0.1, STACK.y + 0.86, STACK.z, 14.0F);
					s.after(40, () -> Droid.line(s, 401));
					s.after(100, () -> Droid.line(s, 402));
					s.after(150, () -> {
						woman.act("");
						Memory.turns(woman, Where.look(woman.pos(), s.pos()), 180.0F);
						s.overhear("s3.woman", "s3.count.1");
						row.counting = true;
						s.after(70, () -> s.hint("hint.s3.count"));
					});
				})
				.leave(s -> s.fogAt(Double.NaN))
				.tick(Count::tick);
	}

	/** (Not the one of the smallest, nor the boy's.) */
	private static int look(int i) {
		int look = 10 + i;
		return look;
	}

	private static int kilos(int i) {
		return i == LITTLE * 2 ? 19 : 21 + i * 29 % 17;
	}

	private static void tick(VoyageSession s) {
		Row row = s.data(Row.class, Row::new);
		Vec3 me = s.pos();

		if (s.every("s3.kidnoise", 150 + s.random.nextInt(90)) && !s.talking()) {
			int i = s.random.nextInt(28);
			s.bark("s3.kid." + i, "s3.kids." + (1 + s.random.nextInt(5)));
		}

		if (s.every("s3.bellbuoy", 260)) {
			s.sound("voyage.bell_low", new Vec3(400.0, 80.0, 380.0), 0.5F, 0.8F);
		}

		Actor boy = s.actor("s3.kid." + BOY);

		// (All one went past since the last tick: a slow server takes several steps at once.)
		double came = Double.isNaN(row.before) || Math.abs(row.before - me.x) > 6.0 ? me.x : row.before;
		row.before = me.x;

		if (row.counting && !s.talking()) {
			for (int i = 0; i <= BOY; i++) {
				Actor kid = s.actor("s3.kid." + i);

				if (kid == null || row.counted.contains(i) || i == BOY && row.hidden || kid.x < Math.min(me.x, came) - 0.62 || kid.x > Math.max(me.x, came) + 0.62 || Math.abs(kid.z - me.z) > 3.4) {
					continue;
				}

				row.counted.add(i);
				kid.name = "s3.tag.counted";
				kid.state = row.counted.size();
				s.sound("voyage.ui_tick", kid.eye(), 0.5F, 0.9F + row.counted.size() * 0.012F);
				Memory.turns(kid, 0.0F, 180.0F);
				kid.headYaw = Where.look(kid.pos(), me);
				break;
			}

			int all = row.hidden ? 28 : 29;

			if (row.counted.size() >= all) {
				row.counting = false;
				counted(s, row);
			}
		}

		// He looks up at the one who counts.
		if (boy != null && !row.hidden && boy.pos().distanceTo(me) < 5.0) {
			boy.headYaw += Math.clamp(net.minecraft.util.Mth.wrapDegrees(Where.look(boy.pos(), me) - boy.headYaw), -8.0F, 8.0F);
			boy.headPitch = -18.0F;
		}

		if (row.asked && !s.talking() && me.distanceTo(WOMAN) < 2.9) {
			s.talk("s3.report", "s3.woman");
		}

		if (row.hidden && !row.found && boy != null && me.distanceTo(BEHIND) < 3.9) {
			row.found = true;
			boy.name = "s3.tag.boy";
			boy.act("");
			boy.yaw = Where.look(boy.pos(), me);
			boy.headYaw = boy.yaw;
			boy.act("think");
			s.sound("voyage.breath", boy.eye(), 0.6F, 1.6F);
			Droid.line(s, 406);
		}
	}

	private static void counted(VoyageSession s, Row row) {
		row.round++;
		Actor woman = s.actor("s3.woman");

		if (row.round < 3) {
			Droid.line(s, row.round == 1 ? 403 : 404);
			s.after(row.round == 1 ? Film.reading("s3.line.403") : 50, () -> s.overhear("s3.woman", row.round == 1 ? "s3.count.2" : "s3.count.3"));
			// (She has hardly said it, and one may set off.)
			s.after(row.round == 1 ? Film.reading("s3.line.403") + 6 : 56, () -> {
				if (row.round == 2) {
					hides(s, row);
				}

				again(s, row);
			});
		} else {
			Droid.line(s, 405);
			s.sound("voyage.tone_near", null, 0.4F, 0.7F);

			if (woman != null) {
				woman.act("");
			}

			s.after(56, () -> {
				row.asked = true;
				Droid.line(s, 411);
			});
		}
	}

	private static void again(VoyageSession s, Row row) {
		row.counted.clear();
		row.counting = true;

		for (int i = 0; i < 28; i++) {
			Actor kid = s.actor("s3.kid." + i);

			if (kid != null) {
				kid.name = "s3.tag.child";
				kid.state = kilos(i);
			}
		}

		Actor boy = s.actor("s3.kid." + BOY);

		if (boy != null) {
			boy.name = "s3.tag.boy";
			boy.state = 31;
		}
	}

	/** While nobody looks, or everybody: he lets go of the small hand, and is gone. */
	private static void hides(VoyageSession s, Row row) {
		Actor boy = s.actor("s3.kid." + BOY);

		if (boy == null) {
			return;
		}

		row.hidden = true;
		boy.act("");
		s.sound("voyage.cloth_flap", boy.pos(), 0.5F, 1.6F);
		s.walk(boy, Where.map(STACK.x - 0.95, Memory.F, STACK.z - 0.2, 0.0F), 3.2, () -> s.walk(boy, Where.map(BEHIND.x, Memory.F, BEHIND.z, 180.0F), 2.6, () -> {
			boy.pose(Actor.Pose.KNEEL);
			boy.act("");
		}));
	}

	/** After the talk with her: what was reported. */
	static void reported(VoyageSession s) {
		Row row = s.data(Row.class, Row::new);

		if (!row.asked) {
			return;
		}

		row.asked = false;
		boolean corrected = s.has("tmp.s3.true");
		int at = 6;

		if (corrected) {
			s.after(6, () -> s.sound("voyage.stone_wrong", null, 0.5F, 0.7F));
			s.after(10, () -> Droid.line(s, 408));
			at += Film.reading("s3.line.408");
		} else {
			s.after(8, () -> Droid.line(s, 407));
			at += Film.reading("s3.line.407");
		}

		Actor woman = s.actor("s3.woman");
		s.after(at, () -> {
			if (woman != null) {
				// (She looks past him, at the crates.)
				woman.yaw = Where.look(woman.pos(), STACK);
				woman.headYaw = woman.yaw;
			}
		});
		at += 40;
		s.after(at, () -> s.overhear("s3.woman", "s3.count.4"));
		at += Film.reading("s3.count.4");
		s.after(at, () -> Droid.line(s, 409));
		at += Film.reading("s3.line.409");
		s.after(at, () -> Droid.line(s, 410));
		at += Film.reading("s3.line.410") + 10;
		s.after(at, () -> {
			s.unset("tmp.s3.true");
			Memory.ends(s, "s3.see.none");
		});
	}
}
