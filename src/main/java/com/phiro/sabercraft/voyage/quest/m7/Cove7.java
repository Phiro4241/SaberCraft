package com.phiro.sabercraft.voyage.quest.m7;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the ship under the cloth, and the note her two engines have to agree on. */
public final class Cove7 {
	public static final String SHIP = "m7.ship";
	static final Where PAD = Where.of("cove.pad");
	/** What the state of the ship's actor means (see the client's {@code CraftActors}). */
	static final int CLOTH = 16;
	static final int DRAWN = 32;
	static final int DARK = 64;
	static final int OPEN = 256;
	/** How high one lies on the board. */
	private static final double BOARD = 0.112;
	/** The engines, seen from where she stands: in the bend of each wing. */
	private static final Vec3 LEFT = PAD.at().add(3.35, 3.3, 0.6);
	private static final Vec3 RIGHT = PAD.at().add(-3.35, 3.3, 0.6);
	/** How far from the note an engine can be, in semitones. */
	private static final int LOW = -4;
	private static final int NOTES = 8;
	private static final float NOTE = 0.5F;

	private Cove7() {
	}

	/** Where the coil belongs. */
	public static Vec3 left() {
		return LEFT;
	}

	static Actor ship(VoyageSession s, int state) {
		Actor ship = s.cast(SHIP, "petrel:0", PAD);
		ship.attentive = false;
		ship.solid = true;
		ship.state = state;
		ship.progress = 0.0F;
		return ship;
	}

	/** What lies about: a board on wheels to lie on, and tools. */
	private static Actor thing(VoyageSession s, String key, String look, Where where) {
		Actor thing = s.cast(key, look, where);
		thing.attentive = false;
		thing.talks = false;
		thing.solid = false;
		return thing;
	}

	/** Everyone who is there. under: Juna still lies on her board below the keel, her boots to the bow. */
	public static void enter(VoyageSession s, boolean cloth) {
		ship(s, cloth ? CLOTH | DARK | OPEN : DARK);
		Where under = Where.map(86.5, 77.0, 458.2, 0.0F);
		thing(s, "m7.board", "prop:creeper_board", cloth ? under : Where.map(88.9, 77.0, 461.6, 64.0F));
		thing(s, "m7.tools", "prop:floor_tools", cloth ? Where.map(87.15, 77.0, 457.7, 8.0F) : Where.map(82.6, 77.0, 459.7, 100.0F));
		Actor juna = s.cast("juna", cloth ? under.plus(0.0, BOARD, 0.0) : Where.map(82.4, 77.0, 458.0, -90.0F));
		juna.pose(cloth ? Actor.Pose.LIE : Actor.Pose.STAND).act(cloth ? "repair" : "").hold("");
		// (He leans against a crate, very much at ease.)
		thing(s, "m7.crate", "prop:crate_metal:1", Where.map(79.9, 77.0, 450.4, 120.0F));
		s.cast("kesh", Where.map(80.75, 77.0, 450.9, -60.0F)).pose(Actor.Pose.LEAN).act("crossed").hold("");
		s.cast("rorrak", cloth ? Where.map(92.8, 77.0, 460.4, 100.0F) : Where.map(91.6, 77.0, 453.0, 90.0F)).pose(Actor.Pose.STAND).act("").hold("");

		if (cloth) {
			// (A rope at the edge of the cloth, over the wing.)
			s.actor("rorrak").pulls("haul", new Vec3(90.35, 79.9, 460.15));
		}

		looks(s);
	}

	private static void looks(VoyageSession s) {
		look(s, "photo", Where.of("cove.work").at().add(0.0, 1.3, -0.6));
		look(s, "list", Where.of("cove.radio").at().add(-0.4, 1.5, 0.0));
		look(s, "bunk", Where.of("cove.bunk").at().add(0.0, 0.4, 0.0));
	}

	private static void look(VoyageSession s, String what, Vec3 at) {
		String id = "m7.see." + what;

		if (!s.has(id)) {
			s.spot(id, at).text("m7.see").radius(0.8F).then(x -> {
				x.set(id);
				x.unspot(id);
				x.bark("me", id);
			});
		}
	}

	/** She pushes herself off, rolls out under the bow, feet first, and gets up. */
	public static void out(VoyageSession s) {
		Actor juna = s.actor("juna");
		Actor board = s.actor("m7.board");

		if (juna == null || board == null || juna.pose != Actor.Pose.LIE || juna.track() != null) {
			return;
		}

		// (Whoever stands before the bow does not get the board against the shins.)
		Vec3 me = s.pos();
		double end = Math.abs(me.x - juna.x) < 0.9 && me.z > juna.z ? Math.min(461.6, Math.max(460.4, me.z - 1.5)) : 461.6;
		int ticks = 26;
		juna.act("");
		s.sound("voyage.board_roll", juna.pos(), 0.7F, 1.0F);
		board.ride(Track.from(board.x, board.y, board.z).to(ticks, board.x, board.y, end).stops(), null);
		juna.ride(Track.from(juna.x, juna.y, juna.z).to(ticks, juna.x, juna.y, end).stops(), () -> {
			juna.pose(Actor.Pose.GROUND);
			s.after(9, () -> {
				if (juna.pose == Actor.Pose.GROUND) {
					juna.pose(Actor.Pose.STAND).act("");
					juna.at(Where.map(juna.x - 0.1, 77.0, juna.z + 0.35, 0.0F));
					s.after(16, () -> s.walk(juna, Where.map(85.2, 77.0, juna.z + 0.7, 0.0F), 1.6, null));
				}
			});
		});
	}

	// --- The coil -------------------------------------------------------------------------------------------------------

	public static void coil(VoyageSession s) {
		enter(s, false);
		s.spot("m7.fit", LEFT).text("m7.fit").radius(1.0F).reach(5.0F).hold(26).then(x -> {
			x.unspot("m7.fit");
			x.sound("voyage.ui_item", LEFT, 0.8F, 0.8F);
			x.effect("sparks", LEFT, 0.6);
			x.set("m7.fitted");
			x.next();
		});
	}

	// --- Two engines, one note -------------------------------------------------------------------------------------------

	private static int leftOff(VoyageSession s) {
		return s.count("tmp.left") + LOW;
	}

	private static int rightOff(VoyageSession s) {
		return s.count("tmp.right") + LOW;
	}

	/** Whether both have found it. */
	static boolean one(VoyageSession s) {
		return leftOff(s) == 0 && rightOff(s) == 0;
	}

	public static void tune(VoyageSession s) {
		enter(s, false);
		// (One far too low, one too high.)
		s.count("tmp.left", 1);
		s.count("tmp.right", 7);
		s.spot("m7.start", PAD.at().add(-1.3, 1.9, 1.4)).text("m7.start").radius(1.1F).reach(4.6F).hold(12).then(x -> {
			x.unspot("m7.start");
			x.set("tmp.runs");
			x.sound("voyage.ship_start", PAD.at(), 1.2F, 0.8F);
			Actor ship = x.actor(SHIP);

			if (ship != null) {
				ship.progress = 0.35F;
			}

			x.after(34, () -> x.bark("juna", "m7.tune.0"));
			x.after(120, () -> x.bark("juna", "m7.tune.1"));
			x.after(150, () -> valves(x));
		});
	}

	private static void valves(VoyageSession s) {
		for (int side = 0; side < 2; side++) {
			String count = side == 0 ? "tmp.left" : "tmp.right";
			Vec3 at = side == 0 ? LEFT : RIGHT;
			boolean isLeft = side == 0;
			s.spot(isLeft ? "m7.valve.l" : "m7.valve.r", at).text("m7.valve").radius(1.0F).reach(5.0F).then(x -> turned(x, count, at, isLeft));
		}
	}

	private static void turned(VoyageSession s, String count, Vec3 at, boolean left) {
		if (s.has("tmp.one")) {
			return;
		}

		s.count(count, (s.count(count) + 1) % NOTES);
		int off = s.count(count) + LOW;
		s.sound("voyage.ui_tick", at, 0.8F, 0.9F);
		// (The further off, the more steam: it can be seen as well as heard.)
		s.effect("steam", at, 0.15 + Math.abs(off) * 0.3);
		sing(s, at, off, 1.0F);
		int turns = s.add("m7.turns", 1);

		if (one(s)) {
			return;
		}

		if (off == 0) {
			s.bark("juna", left ? "m7.tune.one" : "m7.tune.other");
		} else if (turns == 9) {
			s.bark("juna", "m7.tune.steam");
		} else if (turns % 2 == 0) {
			s.bark("juna", Math.abs(off) == 1 ? "m7.tune.near" : off > 0 ? "m7.tune.high" : "m7.tune.low");
		}
	}

	private static void sing(VoyageSession s, Vec3 at, int off, float loud) {
		s.sound("voyage.stone_1", at, loud, NOTE * (float) Math.pow(2.0, off / 12.0));
	}

	public static void tunes(VoyageSession s) {
		Actor ship = s.actor(SHIP);

		if (ship == null || !s.has("tmp.runs") || s.has("tmp.one")) {
			return;
		}

		int l = leftOff(s);
		int r = rightOff(s);
		// She shakes as much as the two disagree with the note.
		float wild = Math.abs(l) + Math.abs(r);
		ship.roll = Mth.sin(s.time() * 1.9F) * wild * 0.34F;
		ship.y = PAD.at().y + Math.abs(Mth.sin(s.time() * 1.3F)) * wild * 0.008;

		if (s.every("tmp.hum", 44)) {
			sing(s, LEFT, l, 0.85F);
			sing(s, RIGHT, r, 0.85F);
			s.sound("voyage.ship_loop", PAD.at(), 0.5F, 0.96F + 0.03F * (l + r) * 0.5F);

			if (wild > 4.0F) {
				s.shake(0.10 + wild * 0.012, 22);
			}
		}

		if (one(s)) {
			s.set("tmp.one");
			agree(s, ship);
			return;
		}

		int since = s.add("tmp.since", 1);

		if (since == 330) {
			s.bark("juna", "m7.tune.2");
		}

		if (since >= 440 && (since - 440) % 260 == 0) {
			whistles(s, since == 440);
		}
	}

	/** She does it whenever she thinks hard, and does not know. */
	private static void whistles(VoyageSession s, boolean first) {
		Actor juna = s.actor("juna");

		if (juna == null) {
			return;
		}

		juna.act("whistle");
		s.sound("voyage.whistle_song", juna.eye(), 1.3F, 1.0F);
		s.after(36, () -> sing(s, juna.eye(), 0, 0.9F));
		s.after(60, () -> juna.act("think"));

		if (first) {
			s.bark("me", "m7.tune.whistle");
			s.after(110, () -> {
				Actor rorrak = s.actor("rorrak");

				if (rorrak != null) {
					rorrak.act("point");
				}

				s.bark("me", "m7.tune.stop");
				s.hint("m7.tune.hint");
			});
			s.after(150, () -> {
				juna.act("whistle");
				s.sound("voyage.whistle_song", juna.eye(), 1.3F, 1.0F);
				s.after(36, () -> sing(s, juna.eye(), 0, 0.9F));
			});
		}
	}

	private static void agree(VoyageSession s, Actor ship) {
		s.unspot("m7.valve.l");
		s.unspot("m7.valve.r");
		ship.roll = 0.0F;
		ship.state = 0;
		ship.progress = 0.55F;
		s.sound("voyage.lamp_on", PAD.at().add(0.0, 5.0, -4.0), 1.0F, 1.0F);
		s.sound("voyage.stone_1", PAD.at(), 1.6F, NOTE);
		s.sound("voyage.stone_1", PAD.at(), 1.2F, NOTE * 2.0F);
		s.sound("voyage.stone_3", PAD.at(), 0.8F, NOTE);

		for (String who : new String[] {"juna", "rorrak", "kesh"}) {
			Actor one = s.actor(who);

			if (one != null) {
				one.act(who.equals("juna") ? "" : "listen");
			}
		}

		// She lifts herself a hand's breadth off the ground.
		ship.ride(Track.from(ship.x, PAD.at().y, ship.z).to(60, ship.x, PAD.at().y + 0.22, ship.z), null);
		s.after(100, () -> s.talk("m7.whistle", s::next, "juna", "kesh", "rorrak"));
	}

	// --- Off --------------------------------------------------------------------------------------------------------------

	public static void ready(VoyageSession s, @Nullable Runnable then) {
		enter(s, false);
		Actor ship = ship(s, 0);
		ship.y = PAD.at().y + 0.22;
		ship.progress = 0.45F;
		s.cast("juna", Where.map(81.4, 77.0, 452.8, -70.0F)).act("");
		s.cast("kesh", Where.map(80.6, 77.0, 448.0, -50.0F)).act("");
		s.spot("m7.board", PAD.at().add(0.0, 2.4, 1.6)).text("m7.board").radius(1.6F).reach(5.0F).hold(14).then(x -> {
			x.unspot("m7.board");

			if (then != null) {
				then.run();
			}
		});
	}

	public static void hums(VoyageSession s) {
		if (s.every("tmp.hum", 70)) {
			s.sound("voyage.ship_loop", PAD.at(), 0.6F, 1.0F);
			sing(s, PAD.at(), 0, 0.5F);
		}
	}
}
