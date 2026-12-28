package com.phiro.sabercraft.voyage.quest.m5;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Help;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the first hall. Five stones, five tones: whoever plays the song's first phrase gets an
 * answer, and the answer breaks off before its end.
 *
 * <p>The state is kept in {@code tmp.stones} (how many tones are right so far) and {@code m5.stones}
 * (1: the first phrase is done), so that a missed second half does not cost the first.
 */
public final class SingStones {
	/** Low to high, 1 to 5: the first phrase, the second. */
	private static final int[] FIRST = {4, 1, 5, 4, 3};
	private static final int[] SECOND = {2, 3, 4};
	private static final int BUSY = 22;

	private SingStones() {
	}

	/** What there is to do: listen, play it, and end it. */
	public static String words(VoyageSession s) {
		if (s.has("m5.stones.open")) {
			return "goal.m5.stones.open";
		}

		return s.has("m5.stones.first") ? "goal.m5.stones.last" : s.has("echo.m5.walk") ? "goal.m5.stones" : "goal.m5.stones.echo";
	}

	/** Where that is; which stone it is, one has to hear. */
	public static @Nullable Vec3 goal(VoyageSession s) {
		if (s.has("w.ruin.door1.open")) {
			return Where.of("ruin.door1").at();
		}

		return s.has("m5.stones.first") || s.has("echo.m5.walk") ? null : Where.of("ruin.echo.1").at();
	}

	public static void enter(VoyageSession s) {
		if (s.has("m5.stones.open")) {
			// (Left between the last tone and the door.)
			open(s);
		} else if (s.has("m5.stones.first")) {
			// (Left while somebody below went on with it: once more.)
			s.timer("m5.stones.busy", 0);
			s.after(50, () -> answer(s));
		}

		for (int i = 1; i <= 5; i++) {
			int stone = i;
			Where at = Where.of("ruin.stone." + i);
			// (In reach from the mark before it, in the stone's own middle.)
			Vec3 to = at.step(0.0, 1.5, 1.2).at();
			s.spot("m5.stone." + i, to).text("m5.stone").radius(1.1F).reach(3.4F).then(x -> touch(x, stone));
		}

		Force.echo(s, "m5.walk", Where.of("ruin.echo.1"), e -> {
			e.figure("ilyra", "ilyra", Where.of("ruin.echo.1").plus(0.6, 0.0, 1.0).facing(150.0F));
			e.figure("small", "child:9", Where.of("ruin.echo.1").plus(-0.5, 0.0, 0.8).facing(170.0F));
			e.figure("boy", "child:2", Where.of("ruin.echo.1").plus(-1.4, 0.0, -1.3).facing(180.0F));
			e.figure("girl", "child:4", Where.of("ruin.echo.1").plus(2.2, 0.0, -0.6).facing(140.0F));
			e.at(1, x -> small(x, "echo.m5.walk.small", 0.72F));
			e.act(0, "ilyra", "listen");
			e.act(0, "small", "handhold");
			e.say(12, "ilyra", "m5.echo1.1").act(12, "ilyra", "beckon");
			e.say(62, "small", "m5.echo1.2").face(62, "small", "ilyra");
			e.say(100, "ilyra", "m5.echo1.3").act(100, "ilyra", "point");
			e.walk(130, "boy", "ruin.stone.4", 2.6);
			int at = 205;

			for (int stone : FIRST) {
				e.at(at, x -> ring(x, stone, 18));
				at += 24;
			}

			e.act(205, "boy", "sing").act(215, "girl", "listen");
			e.say(345, "small", "m5.echo1.4").act(330, "boy", "");
			e.say(385, "ilyra", "m5.echo1.5").act(385, "ilyra", "listen");
			e.face(455, "boy", "ilyra").say(460, "boy", "m5.echo1.6");
			e.say(520, "ilyra", "m5.echo1.7").act(520, "ilyra", "hug");
			e.lasts(600).gives(1);
		}).often();
	}

	/** Children come in one size; the smallest is smaller. */
	static void small(VoyageSession s, String key, float scale) {
		if (s.actor(key) instanceof com.phiro.sabercraft.voyage.Actor child) {
			child.scale = scale;
		}
	}

	/** Its tone, and its light for a while. */
	private static void ring(VoyageSession s, int stone, int ticks) {
		Vec3 at = Where.of("ruin.stone." + stone).step(0.0, 1.8, 1.4).at();
		s.sound("voyage.stone_" + stone, at, 1.6F, 1.0F);
		s.showNow("ruin.stone." + stone + ".lit", true);
		s.effect("ring", at, 0.8);
		s.after(ticks, () -> s.showNow("ruin.stone." + stone + ".lit", false));
	}

	private static void touch(VoyageSession s, int stone) {
		if (Force.listening(s) || s.left("m5.stones.busy") > 0 || s.has("m5.stones.open")) {
			return;
		}

		int[] tune = s.has("m5.stones.first") ? SECOND : FIRST;
		// Of the second phrase only the last tone is missing.
		int at = s.has("m5.stones.first") ? 2 : s.count("tmp.stones");
		s.timer("m5.stones.busy", 6);

		if (tune[at] != stone) {
			s.sound("voyage.stone_" + stone, null, 1.0F, 1.0F);
			s.timer("m5.stones.busy", 30);
			s.after(8, () -> {
				s.sound("voyage.stone_wrong", null, 0.9F, 1.0F);
				dark(s);
			});
			s.count("tmp.stones", 0);
			int wrong = s.add("help.m5.stones", 1);

			if (s.has("m5.stones.first")) {
				s.after(50, () -> answer(s));
			} else {
				s.after(24, () -> s.hint(wrong >= 3 ? "m5.stones.near" : "m5.stones.again"));
			}

			return;
		}

		if (s.has("m5.stones.first")) {
			ring(s, stone, 90);
			s.set("m5.stones.open");
			open(s);
			return;
		}

		s.sound("voyage.stone_" + stone, null, 1.2F, 1.0F);
		s.showNow("ruin.stone." + stone + ".lit", true);
		s.effect("ring", Where.of("ruin.stone." + stone).step(0.0, 1.8, 1.4).at(), 0.8);
		s.count("tmp.stones", at + 1);

		if (at + 1 == tune.length) {
			s.set("m5.stones.first");
			s.timer("m5.stones.busy", 400);
			s.timer("m5.stones.again", 700);
			s.after(34, () -> dark(s));
			// Quiet. And then an answer from below.
			s.after(90, () -> answer(s));
		} else if (at > 0 && tune[at - 1] == stone) {
			// (The same again: let it be seen that it counted.)
			s.after(1, () -> s.showNow("ruin.stone." + stone + ".lit", true));
		}
	}

	private static void dark(VoyageSession s) {
		for (int i = 1; i <= 5; i++) {
			s.showNow("ruin.stone." + i + ".lit", false);
		}
	}

	/** Somebody far below goes on with it, and leaves out the end. */
	private static void answer(VoyageSession s) {
		if (s.has("m5.stones.open")) {
			return;
		}

		// (Whoever knows how it goes on may do so as soon as the voice has stopped.)
		s.timer("m5.stones.busy", 78);
		s.timer("m5.stones.again", 610);
		s.overMusic("none");
		s.sound("voyage.lullaby_hum", Where.of("ruin.door1").plus(4.0, -6.0, 0.0).at(), 1.0F, 0.8F);
		s.after(26, () -> ring(s, SECOND[0], 34));
		s.after(62, () -> ring(s, SECOND[1], 60));
		s.after(110, () -> {
			if (s.has("m5.stones.open")) {
				return;
			}

			s.bark("me", s.count("help.m5.last") == 0 ? "m5.stones.voice" : "m5.stones.last");
			s.add("help.m5.last", 1);
			s.timer("m5.stones.busy", 1);
			s.timer("m5.stones.again", 500);
		});
	}

	private static void open(VoyageSession s) {
		s.overMusic("");
		s.sound("voyage.choir_awake", Where.of("ruin.stone.5").at(), 0.7F, 1.2F);

		for (int i = 1; i <= 5; i++) {
			int stone = i;
			s.after(24 + i * 5, () -> s.showNow("ruin.stone." + stone + ".lit", true));
		}

		s.after(60, () -> {
			s.show("ruin.door1.open", true);
			s.sound("voyage.door_stone", Where.of("ruin.door1").at(), 1.4F, 1.0F);
			s.shake(0.4, 30);
			s.effect("dust", Where.of("ruin.door1").at(), 1.4);
		});
		s.after(110, () -> s.next("m5", "stones"));
	}

	public static void tick(VoyageSession s) {
		if (s.has("m5.stones.open") || Force.listening(s)) {
			return;
		}

		if (!s.has("m5.stones.looked") && !s.has("m5.stones.first") && s.near("ruin.stone.3", 11.0)) {
			s.set("m5.stones.looked");
			s.bark("me", "m5.stones.look");
		}

		if (s.has("m5.stones.first")) {
			Help.think(s, "last", 700, "m5.think.last");

			if (!s.timer("m5.stones.again") && !s.timer("m5.stones.busy") && s.near("ruin.stone.5", 14.0)) {
				answer(s);
			}

			return;
		}

		if (s.has("echo.m5.walk")) {
			Help.think(s, "stones" + s.count("help.m5.stones"), 700, "m5.think.stones.1", "m5.think.stones.2");
		} else {
			Help.think(s, "echo", 500, "m5.think.echo");
		}

		// Whoever has tried often enough sees which one it is.
		if (s.count("help.m5.stones") >= 3 && s.every("m5.stones.shiver", 50)) {
			Vec3 at = Where.of("ruin.stone." + FIRST[Math.min(s.count("tmp.stones"), FIRST.length - 1)]).step(0.0, 2.2, 1.4).at();
			s.effect("glow", at, 0.8);
			s.sound("voyage.stone_" + FIRST[Math.min(s.count("tmp.stones"), FIRST.length - 1)], at, 0.25F, 1.0F);
		}
	}
}
