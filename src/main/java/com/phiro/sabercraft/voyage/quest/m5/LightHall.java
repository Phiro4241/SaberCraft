package com.phiro.sabercraft.voyage.quest.m5;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Help;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the hall of light. Each mirror that is turned sends the ray on, and under the ray there
 * is a way of light. The ray goes at the height of a head: whoever walks upright in the middle of it
 * stands in their own light.
 */
public final class LightHall {
	/** Along which line each ray goes on from its mirror: x0, z0, x1, z1. */
	private static final double[][] RAYS = {{742.5, 317.2, 742.5, 330.6}, {743.4, 331.5, 759.6, 331.5}, {760.5, 332.4, 760.5, 345.4}};
	private static final Vec3[] MIRRORS = {new Vec3(742.5, 25.4, 316.5), new Vec3(742.5, 25.4, 331.5), new Vec3(760.5, 25.4, 331.5)};

	private LightHall() {
	}

	/** What there is to do: turn them, one after the other, and go. */
	public static @Nullable String words(VoyageSession s) {
		int lit = s.count("m5.mirrors");
		return lit >= 3 ? "door" : lit == 2 && s.has("m5.light.tried") ? "push" : null;
	}

	/** The next mirror, or the door once it is open. */
	public static Vec3 goal(VoyageSession s) {
		return s.count("m5.mirrors") >= 3 ? Where.of("ruin.door3").at() : MIRRORS[s.count("m5.mirrors")];
	}

	public static void enter(VoyageSession s) {
		for (int i = 1; i <= s.count("m5.mirrors"); i++) {
			s.showNow("ruin.bridge." + i, true);
		}

		if (s.count("m5.mirrors") >= 3) {
			s.show("ruin.door3.open", true);
		}

		offer(s);
	}

	/** The next mirror can be turned; the last one only by the Force. */
	private static void offer(VoyageSession s) {
		int next = s.count("m5.mirrors") + 1;

		if (next > 3) {
			return;
		}

		s.spot("m5.mirror." + next, MIRRORS[next - 1]).text("m5.mirror").radius(1.2F).reach(3.6F).hold(next == 3 ? 14 : 28).then(x -> {
			if (next < 3) {
				turned(x, next);
			} else {
				x.sound("voyage.grate", MIRRORS[2], 0.8F, 1.6F);
				x.bark("me", "m5.light.stuck");
				stuck(x);
			}
		});

		if (next == 3) {
			Force.lever(s, "m5.mirror", Where.map(760.5, 25.75, 331.5, 0.0F), x -> turned(x, 3)).push().range(12.0);
		}
	}

	private static void stuck(VoyageSession s) {
		s.set("m5.light.tried");
		s.unspot("m5.mirror.3");
	}

	private static void turned(VoyageSession s, int mirror) {
		if (s.count("m5.mirrors") >= mirror) {
			return;
		}

		s.unspot("m5.mirror." + mirror);
		s.count("m5.mirrors", mirror);
		s.sound("voyage.grate", MIRRORS[mirror - 1], 1.0F, 1.1F);
		s.after(12, () -> {
			s.showNow("ruin.bridge." + mirror, true);
			s.sound("voyage.choir_awake", MIRRORS[mirror - 1], 0.6F, 1.2F + mirror * 0.12F);
			s.effect("glow", MIRRORS[mirror - 1], 1.2);

			if (mirror < 3) {
				offer(s);
				return;
			}

			// The last ray meets the eye beside the door.
			s.after(26, () -> {
				s.show("ruin.door3.open", true);
				s.sound("voyage.door_stone", Where.of("ruin.door3").at(), 1.4F, 1.0F);
				s.shake(0.4, 30);
				s.effect("dust", Where.of("ruin.door3").plus(0.0, 0.0, 2.5).at(), 1.4);
			});
		});
	}

	public static void tick(VoyageSession s) {
		int lit = s.count("m5.mirrors");
		int blocked = blocked(s, lit);
		int dark = s.count("tmp.dark");
		Help.think(s, words(s) + lit, 800, lit >= 3 ? "m5.think.light.door" : lit == 2 ? "m5.think.light.push" : "m5.think.light");

		if (blocked > 0) {
			s.count("tmp.clear", 0);
			int in = s.add("tmp.in", 1);

			if (dark == 0 && in == 3) {
				// It flickers first.
				s.sound("voyage.silence_on", null, 0.5F, 1.6F);
				cut(s, blocked, lit, true);
			} else if (dark == 0 && in == 5) {
				cut(s, blocked, lit, false);
			} else if (dark == 0 && in == 9) {
				cut(s, blocked, lit, true);
				s.count("tmp.dark", blocked);

				if (s.add("help.m5.light", 1) <= 2) {
					s.after(34, () -> s.bark("me", "m5.light.head"));
				}

				if (s.count("help.m5.light") >= 2) {
					s.after(100, () -> s.hint("m5.light.hint"));
				}
			}
		} else {
			s.count("tmp.in", 0);

			if (dark > 0 && s.add("tmp.clear", 1) >= 12) {
				s.count("tmp.dark", 0);
				s.count("tmp.clear", 0);
				cut(s, dark, lit, false);
				s.sound("voyage.silence_off", null, 0.4F, 1.5F);
			}
		}
	}

	/** The light from that mirror on is gone (or there again). */
	private static void cut(VoyageSession s, int from, int lit, boolean gone) {
		for (int i = from; i <= lit; i++) {
			s.showNow("ruin.bridge." + i + ".cut", gone);
		}
	}

	/** In which ray the player's head is (1..), 0: in none. */
	private static int blocked(VoyageSession s, int lit) {
		Vec3 at = s.pos();

		// (Who ducks is under it.)
		if (at.y < 23.6 || at.y > 24.6 || s.player().isCrouching()) {
			return 0;
		}

		for (int i = 0; i < lit; i++) {
			double[] r = RAYS[i];
			boolean along = r[0] == r[2] ? at.z > r[1] && at.z < r[3] && Math.abs(at.x - r[0]) < 0.40 : at.x > r[0] && at.x < r[2] && Math.abs(at.z - r[1]) < 0.40;

			if (along) {
				return i + 1;
			}
		}

		return 0;
	}

	/** For good, once one is through. */
	public static void leave(VoyageSession s) {
		for (int i = 1; i <= 3; i++) {
			s.showNow("ruin.bridge." + i + ".cut", false);
			s.show("ruin.bridge." + i, true);
		}
	}
}
