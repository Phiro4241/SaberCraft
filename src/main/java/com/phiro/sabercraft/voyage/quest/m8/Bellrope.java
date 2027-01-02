package com.phiro.sabercraft.voyage.quest.m8;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: a new rope for the bell. Up the tower with it, tied to the yoke, and then a lesson: the
 * bell swings by itself, one only has to pull when it wants to. It is where the player learns what
 * the strokes of the night will mean.
 */
final class Bellrope {
	private static final String ID = "bell";
	private static final Vec3 COIL = Where.of("town.tower.foot").at().add(1.6, 0.0, -0.9);
	private static final Vec3 BELL = Where.of("town.tower.bell").at();
	private static final Vec3 ROPE = Where.of("town.tower.rope").at();
	/** Where the ringer stands: across from the player, the bell's rope between his hands. */
	static final Where OSWIN = Where.map(260.86, 105.0, 251.54, 60.0F);
	/** From one stroke to the next; how early or late one may pull. */
	static final int SWING = 46;
	private static final int WINDOW = 9;
	private static final int STROKES = 6;

	private Bellrope() {
	}

	static void stages(Quest quest) {
		Afternoon.at(quest, ID, Afternoon.task(ID))
				.goal(Bellrope::way)
				.enter(Bellrope::begin)
				.talk("oswin", s -> !s.has("m8.r.tied") ? "m8.bell.climb" : s.has("m8.r.signs") ? "m8.bell.again" : "m8.bell.signs")
				.use("m8.coil", s -> {
					s.unspot("m8.coil");
					s.set("m8.r.coil");
					s.dismiss("m8.coil");
					s.sound("voyage.rope_creak", COIL, 1.0F, 0.9F);
					s.bark("me", "m8.rope.heavy");
					yoke(s);
				})
				.use("m8.yoke", s -> {
					s.unspot("m8.yoke");
					s.set("m8.r.tied");
					s.sound("voyage.rope_creak", BELL, 1.2F, 0.7F);
					s.after(20, () -> s.bark("oswin", "m8.rope.tied"));
				})
				.use("m8.pull", Bellrope::pull)
				.part("up", "m8.r.tied")
				.part("ring", s -> s.count("m8.strokes") >= STROKES, s -> s.has("m8.r.signs"))
				.tick(Bellrope::tick);
	}

	private static void begin(VoyageSession s) {
		s.count("m8.strokes", 0);

		if (s.has("m8.r.coil") || s.done("s3")) {
			// (Somebody with a stronger back has been up already.)
			s.set("m8.r.coil");
			above(s);

			if (!s.has("m8.r.tied")) {
				yoke(s);
			}

			return;
		}

		Actor coil = Town.thing(s, "m8.coil", "prop:rope_coil", new Where(Where.PLANET, COIL, 0.0F));
		coil.scale = 1.3F;
		s.spot("m8.coil", COIL.add(0.0, 0.5, 0.0)).text("m8.coil").radius(0.8F);
		Actor oswin = s.cast("oswin", "town.tower.foot");
		s.after(30, () -> s.walk(oswin, Where.of("town.tower.home"), 2.4, () -> above(s)));
	}

	private static void above(VoyageSession s) {
		s.cast("oswin", OSWIN).act("lookout");
	}

	private static void yoke(VoyageSession s) {
		s.spot("m8.yoke", ROPE.add(0.0, 1.6, 0.0)).text("m8.yoke").hold(40).radius(0.9F);
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		if (!s.has("m8.r.coil")) {
			return COIL.add(0.0, 1.0, 0.0);
		} else if (s.pos().y < 100.0) {
			return Where.of("town.tower.ladder").at().add(0.0, -14.0, 0.0);
		} else if (s.has("m8.r.tied") && !s.has("m8.r.signs")) {
			Actor oswin = s.actor("oswin");
			return oswin == null ? null : oswin.pos().add(0.0, 2.2, 0.0);
		}

		return ROPE.add(0.0, 1.9, 0.0);
	}

	private static void tick(VoyageSession s) {
		if (s.has("m8.r.coil") && s.pos().y > 102.0 && s.actor("oswin") instanceof Actor oswin && oswin.y < 102.0) {
			above(s);
		}

		if (!s.has("m8.r.signs") || s.talking() || s.has("tmp.m8.end")) {
			return;
		}

		if (s.spot("m8.pull") == null) {
			s.spot("m8.pull", ROPE.add(0.0, 1.3, 0.0)).text("m8.pull").radius(1.1F).reach(4.0F);
			s.count("tmp.m8.swing", SWING / 2);
			s.count("tmp.m8.turn", 0);
			s.hint("hint.m8.pull");
		}

		// (With the rope in one's hands it is about the rope.)
		if (s.actor("oswin") instanceof Actor oswin) {
			oswin.talks = !s.near(ROPE, 3.0);
		}

		// The rope creaks when the bell stands at its highest: that is the moment.
		int swing = s.add("tmp.m8.swing", 1) % SWING;

		if (swing == 0) {
			s.sound("voyage.rope_creak", ROPE.add(0.0, 2.0, 0.0), 1.3F, 1.25F);
		}

		int strokes = s.count("m8.strokes");

		if (swing == SWING - 7 && strokes < 3 && s.count("tmp.m8.swing") > SWING) {
			s.bark("oswin", "m8.pull.now");
		}
	}

	/** One pull for every time it swings: 0 if there has been one already, 1 if it was the moment, else -1 (too late) or -2 (too early). */
	static int pulled(VoyageSession s, int window) {
		int count = s.count("tmp.m8.swing");
		int turn = (count + SWING / 2) / SWING;

		if (s.count("tmp.m8.turn") == turn) {
			return 0;
		}

		s.count("tmp.m8.turn", turn);
		int swing = count % SWING;

		if (Math.min(swing, SWING - swing) <= window) {
			return 1;
		}

		s.sound("voyage.rope_creak", ROPE, 0.8F, 0.6F);
		s.shake(0.15, 6);
		return swing < SWING / 2 ? -1 : -2;
	}

	private static void pull(VoyageSession s) {
		int hit = pulled(s, WINDOW + (s.count("tmp.m8.missed") >= 4 ? 5 : 0));
		int strokes = s.count("m8.strokes");
		Actor oswin = s.actor("oswin");

		if (hit <= 0) {
			if (hit < 0 && s.add("tmp.m8.missed", 1) % 2 == 1) {
				s.bark("oswin", hit == -1 ? "m8.pull.late" : "m8.pull.early");
			}

			return;
		}

		strokes++;
		s.count("m8.strokes", strokes);
		s.sound("voyage.bell", BELL, 3.0F + strokes * 0.5F, 1.0F);
		s.shake(0.2 + strokes * 0.05, 14);
		s.effect("dust", BELL.add(0.0, 1.0, 0.0), 0.6);

		if (oswin != null) {
			oswin.act("nod");
		}

		if (strokes == 3) {
			s.after(18, () -> s.bark("oswin", "m8.pull.alone"));
		}

		if (strokes >= STROKES) {
			s.set("tmp.m8.end");
			s.unspot("m8.pull");
			s.after(56, () -> s.bark("oswin", "m8.pull.end"));
			s.after(150, () -> Afternoon.done(s, ID));
		}
	}
}
