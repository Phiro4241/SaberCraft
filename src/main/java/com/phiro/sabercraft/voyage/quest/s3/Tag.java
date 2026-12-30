package com.phiro.sabercraft.voyage.quest.s3;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Battle;
import com.phiro.sabercraft.voyage.quest.Side;

/**
 * Phase 34: the second memory: children, and a droid who is "it". He is far too slow to catch one.
 * But they come close as soon as he stands quite still.
 */
final class Tag {
	private static final Where AT = Where.map(345.0, Memory.F, 362.4, 90.0F);
	private static final int KIDS = 7;
	private static final int[] LOOKS = {0, 1, 3, 4, 5, 6, 8};
	private static final int[] KILOS = {27, 33, 24, 30, 22, 36, 25};
	private static final int CATCHES = 3;
	/** Where they may run. */
	private static final double WEST = 336.0;
	private static final double EAST = 355.6;
	private static final double NORTH = 358.8;
	private static final double SOUTH = 365.6;
	private static final Vec3 CRATE = new Vec3(349.6, Memory.F, 364.8);
	/** How high its lid is, and how high somebody's seat is above where they sit. */
	private static final double LID = 0.72;
	private static final double SEAT = 0.5;
	/** Further away than this they come after him on a way of their own. */
	private static final double FAR = 9.0;
	/** So far from one another at least. */
	private static final double APART = 0.66;

	private static final class Game {
		Vec3 last = AT.at();
		/** How fast he goes, evened out. */
		Vec3 going = Vec3.ZERO;
		/** How long he has stood still. */
		int still;
		/** The least he has to, before they dare: more each time. */
		int caught;
		int held = -1;
		int lifted;
		double carried;
		boolean boy;
		boolean sits;
		boolean up;
		boolean am;
		int called;
		/** How often they have asked whether he sleeps. */
		int calls;
		int near = -1;
	}

	private Tag() {
	}

	static void stage(Quest quest) {
		Memory.stage(quest, "tag", 2, 15.2, AT).weather(0.0F).music("none")
				.enter(s -> {
					s.fresh(Game.class, Game::new);

					for (int i = 0; i < KIDS; i++) {
						double angle = i * 0.9 + 0.3;
						double far = 1.0;

						while (far > 0.3 && !free(s, 344.0 + Math.cos(angle) * 5.5 * far, Math.clamp(362.2 + Math.sin(angle) * 3.2 * far, NORTH, SOUTH))) {
							far -= 0.1;
						}

						Memory.figure(s, "s3.kid." + i, "child:" + LOOKS[i], 344.0 + Math.cos(angle) * 5.5 * far, Math.clamp(362.2 + Math.sin(angle) * 3.2 * far, NORTH, SOUTH), 0.0F, "child", KILOS[i]);
					}

					Memory.crate(s, "s3.box", 1, CRATE.x, CRATE.y, CRATE.z, 8.0F);
					// The smallest of them all does not run. It sits there, on a crate at the wall, and watches.
					Actor small = Memory.figure(s, "s3.small", "child:7", 340.85, 366.84, 200.0F, "child", 19);
					small.scale = 0.72F;
					small.y = Memory.F - 0.04;
					small.pose(Actor.Pose.SIT);
					s.after(30, () -> Droid.line(s, 201));
					s.after(110, () -> touches(s));
				})
				.tick(Tag::tick);
	}

	/** It begins behind him. */
	private static void touches(VoyageSession s) {
		Actor kid = s.actor("s3.kid.0");

		if (kid == null) {
			return;
		}

		Vec3 behind = s.pos().subtract(Droid.ahead(s).scale(1.2));
		kid.at(Where.map(behind.x, Memory.F, Math.clamp(behind.z, NORTH, SOUTH), Where.look(behind, s.pos())));
		s.sound("droid.step", s.pos(), 0.6F, 1.6F);
		s.bark("s3.kid.0", "s3.tag2.1");
		Droid.line(s, 202);
		s.data(Game.class, Game::new).called = 1;
		s.after(80, () -> s.bark("s3.kid.1", "s3.tag2.2"));
		s.after(100, () -> Droid.line(s, 203));
		s.after(190, () -> {
			if (s.data(Game.class, Game::new).caught == 0) {
				Droid.line(s, 204);
			}
		});
	}

	// --- They run, they come ---------------------------------------------------------------------------------------------------------

	private static void tick(VoyageSession s) {
		Game game = s.data(Game.class, Game::new);
		Vec3 me = s.pos();
		boolean moves = me.subtract(game.last).horizontalDistance() > 0.025;
		game.still = moves ? 0 : game.still + 1;

		if (game.up) {
			carries(s, game, me);
		} else if (game.called > 0) {
			hints(s, game);
			catches(s, game, me);
		}

		game.last = me;

		if (s.every("s3.laughing", 70 + s.random.nextInt(60)) && game.called > 0) {
			Actor kid = s.actor("s3.kid." + s.random.nextInt(KIDS));

			if (kid != null) {
				s.sound("voyage.voice_high_" + (1 + s.random.nextInt(4)), kid.eye(), 0.5F, 1.1F + s.random.nextFloat() * 0.2F);
			}
		}

		for (int i = 0; i < KIDS; i++) {
			Actor kid = s.actor("s3.kid." + i);

			if (kid != null && i != game.held && !follows(s, game, kid, i, me)) {
				goes(s, game, kid, i, me);
			}
		}
	}

	private static void hints(VoyageSession s, Game game) {
		if (game.caught == 0 && s.age() > 420 && game.called == 1) {
			game.called = 2;
			s.bark("s3.kid.3", "s3.tag2.3");
			s.after(70, () -> Droid.line(s, 205));
		} else if (game.still == 40 && game.called < 3) {
			game.called = 3;
			s.bark("s3.kid.2", "s3.tag2.4");
			s.after(60, () -> s.bark("s3.kid.4", "s3.tag2.5"));
		} else if (game.still == 90 && game.called == 3) {
			game.called = 4;
			Droid.line(s, 206);
		} else if (game.still > 0 && game.still % 130 == 0 && game.caught < CATCHES && s.every("s3.calling", 460)) {
			// (One of the three things children say to somebody who does not move, never the same again and again.)
			s.bark("s3.kid." + s.random.nextInt(KIDS), "s3.tag2." + new int[] {6, 4, 5}[game.calls++ % 3]);
		}
	}

	/** He has gone off somewhere else and stands still there: they come after him, round every corner. */
	private static boolean follows(VoyageSession s, Game game, Actor kid, int i, Vec3 me) {
		double off = kid.pos().subtract(me).horizontalDistance();

		if (kid.walking()) {
			if (off < 3.4 || game.still == 0) {
				kid.stop();
				return false;
			}

			return true;
		}

		if (off < FAR || !game.up && game.still < 34 + i * 9 || (s.time() + i * 5) % 40 != 0) {
			return false;
		}

		Vec3 beside = open(s, me, ahead(s, i), 2.2);

		if (beside == null) {
			return false;
		}

		s.walk(kid, new Where(Where.PLANET, beside, Where.look(beside, me)), 3.4, null);
		return true;
	}

	/** Where he looks, and to both sides of it, each at a place of their own. */
	private static double ahead(VoyageSession s, int i) {
		Vec3 ahead = Droid.ahead(s);
		return Math.atan2(ahead.z, ahead.x) + (i - KIDS / 2) * 0.62;
	}

	/** A place on the floor so far from him, in that direction or the nearest to it where one can stand (he may look out over the edge). */
	private static @Nullable Vec3 open(VoyageSession s, Vec3 me, double angle, double round) {
		for (int turn = 0; turn < 7; turn++) {
			for (int side = -1; side <= 1; side += 2) {
				double x = me.x + Math.cos(angle + side * turn * 0.45) * round;
				double z = me.z + Math.sin(angle + side * turn * 0.45) * round;

				if (free(s, x, z)) {
					return new Vec3(x, Memory.F, z);
				}
			}
		}

		return null;
	}

	private static void goes(VoyageSession s, Game game, Actor kid, int i, Vec3 me) {
		double off = kid.pos().subtract(me).horizontalDistance();
		boolean afraid = game.still < 12 && !game.up;
		double speed;
		Vec3 to;
		// (They run about on the quay, but they come to wherever he stands.)
		boolean comes = false;

		if (afraid && off < 6.5) {
			// Away, and round him where there is no more room.
			Vec3 away = kid.pos().subtract(me);
			double angle = Math.atan2(away.z, away.x) + (i % 2 == 0 ? 0.35 : -0.35);
			to = new Vec3(me.x + Math.cos(angle) * 8.0, Memory.F, me.z + Math.sin(angle) * 8.0);

			if (to.z < NORTH || to.z > SOUTH) {
				to = new Vec3(to.x + (kid.x > me.x ? 3.0 : -3.0), to.y, Math.clamp(to.z, NORTH, SOUTH));
			}

			speed = 4.4;
		} else if (game.up || game.still > 34 + i * 9 + game.caught * 12) {
			// One foot before the other.
			double angle = i * Math.PI * 2.0 / KIDS + 0.4;
			double round = game.up ? 2.3 : Math.max(1.15, 3.4 - (game.still - 34) * 0.016);
			// (The bold ones come from ahead, where he sees them.)
			angle = i < 5 || game.up ? ahead(s, i) + (game.up ? s.time() * 0.02 : 0.0) : angle;
			Vec3 open = game.up ? null : open(s, me, angle, round);
			to = open != null ? open : new Vec3(me.x + Math.cos(angle) * round, Memory.F, me.z + Math.sin(angle) * round);
			comes = open != null;
			speed = game.up ? 3.0 : off > 4.0 ? 2.2 : 0.9;
		} else {
			// They look, and shift from one leg to the other.
			Memory.turns(kid, Where.look(kid.pos(), me), 9.0F);
			return;
		}

		to = comes ? to : new Vec3(Math.clamp(to.x, WEST, EAST), Memory.F, Math.clamp(to.z, NORTH, SOUTH));
		Vec3 way = to.subtract(kid.pos());
		double far = way.horizontalDistance();

		if (far < 0.12) {
			Memory.turns(kid, Where.look(kid.pos(), me), 12.0F);
			return;
		}

		double step = Math.min(far, speed / 20.0);
		Vec3 next = kid.pos().add(way.x / far * step, 0.0, way.z / far * step);

		// (Not through one another, and round what stands there.)
		for (int k = 0; k < KIDS; k++) {
			Actor other = k == i ? null : s.actor("s3.kid." + k);

			if (other != null && other.pos().subtract(next).horizontalDistance() < APART) {
				Vec3 apart = next.subtract(other.pos());
				double d = apart.horizontalDistance();
				double by = Math.min(0.2, APART - d);
				next = d < 0.05 ? next.add(i < k ? by : -by, 0.0, 0.0) : next.add(apart.x / d * by, 0.0, apart.z / d * by);
			}
		}

		// (Who is outside already comes back by and by, and not all at once.)
		double x = comes ? next.x : Math.clamp(next.x, Math.min(WEST, kid.x), Math.max(EAST, kid.x));
		double z = comes ? next.z : Math.clamp(next.z, Math.min(NORTH, kid.z), Math.max(SOUTH, kid.z));

		// (Whoever is in something already comes out of it as they like.)
		if (!free(s, x, z) && free(s, kid.x, kid.z)) {
			x = free(s, x, kid.z) ? x : kid.x;
			z = x == kid.x && free(s, x, z) ? z : kid.z;
		}

		// (Whoever has no room left waits until there is some.)
		double room = room(s, i, x, z);

		if (room >= APART - 0.1 || room >= room(s, i, kid.x, kid.z)) {
			kid.x = x;
			kid.z = z;
		}

		Memory.turns(kid, afraid ? Where.look(Vec3.ZERO, way) : Where.look(kid.pos(), me), 24.0F);

		if (!kid.act.isEmpty()) {
			kid.act("");
		}
	}

	/** Whether a child can stand there: on the floor, with nothing in the way. */
	private static boolean free(VoyageSession s, double x, double z) {
		if (s.actor("s3.box") != null && Math.hypot(x - CRATE.x, z - CRATE.z) < 0.8) {
			return false;
		}

		return !Double.isNaN(s.ways(s.place()).ground(x, Memory.F, z, 0.3)) && !s.ways(s.place()).touches(x, Memory.F, z);
	}

	/** How far it is from there to the nearest of the others. */
	private static double room(VoyageSession s, int i, double x, double z) {
		double least = 9.0;

		for (int k = 0; k < KIDS; k++) {
			Actor other = k == i ? null : s.actor("s3.kid." + k);

			if (other != null) {
				least = Math.min(least, Math.hypot(other.x - x, other.z - z));
			}
		}

		return least;
	}

	// --- Caught --------------------------------------------------------------------------------------------------------------------------

	private static @Nullable Actor nearest(VoyageSession s, Game game, Vec3 me) {
		Actor best = null;
		double least = 1.85;
		Actor beside = null;
		double nearest = 1.85;
		int second = -1;
		Vec3 ahead = Droid.ahead(s);

		for (int i = 0; i < KIDS; i++) {
			Actor kid = s.actor("s3.kid." + i);

			if (kid == null || i == game.held) {
				continue;
			}

			Vec3 to = kid.pos().subtract(me);
			double off = to.horizontalDistance();

			if (off < least && to.x * ahead.x + to.z * ahead.z > off * 0.5) {
				least = off;
				best = kid;
				game.near = i;
			} else if (off < nearest) {
				nearest = off;
				beside = kid;
				second = i;
			}
		}

		// (Nobody can come before him where he looks out over the edge: then whoever stands beside him.)
		if (best == null && beside != null && game.still > 100) {
			game.near = second;
			return beside;
		}

		return best;
	}

	private static void catches(VoyageSession s, Game game, Vec3 me) {
		if (game.held >= 0 || game.boy) {
			return;
		}

		Actor kid = nearest(s, game, me);

		if (kid == null) {
			s.unspot("s3.catch");
		} else if (s.time() % 3 == 0) {
			Side.spot(s, "s3.catch", kid.pos().add(0.0, 0.9, 0.0)).text("s3.catch").radius(0.8F).reach(3.0F).then(x -> caught(x, game.near));
		}
	}

	private static void caught(VoyageSession s, int i) {
		Game game = s.data(Game.class, Game::new);
		Actor kid = s.actor("s3.kid." + i);
		s.unspot("s3.catch");

		if (kid == null || game.held >= 0) {
			return;
		}

		game.held = i;
		game.caught++;
		Droid.arms(s, Droid.OUT);
		s.sound("droid.step", kid.pos(), 0.7F, 1.4F);
		s.sound("voyage.voice_high_2", kid.eye(), 0.9F, 1.3F);
		Shift.tone(s, game.caught - 1, 0.6F);
		kid.act("handsup");
		Memory.turns(kid, Where.look(kid.pos(), s.pos()), 180.0F);
		int which = game.caught;
		s.bark("s3.kid." + i, which == 1 ? "s3.tag2.7" : which == 2 ? "s3.tag2.8" : "s3.tag2.9");
		Droid.line(s, which == 1 ? 207 : 209, which);
		s.after(58, () -> {
			Droid.arms(s, Droid.IDLE);
			kid.act("laugh");

			if (which == 1) {
				Droid.line(s, 208);
			}

			s.after(26, () -> {
				game.held = -1;
				game.still = 0;

				if (which >= CATCHES) {
					boy(s, game);
				}
			});
		});
	}

	// --- Up here it does not count ---------------------------------------------------------------------------------------------------------

	/** One more comes running from where nobody looks just now, and climbs onto the crate. */
	private static void boy(VoyageSession s, Game game) {
		game.boy = true;
		Vec3 from = new Vec3(EAST - 0.6, Memory.F, 361.6);

		for (double[] at : new double[][] {{355.0, 361.6}, {344.0, 361.0}, {354.4, 359.6}, {338.0, 361.0}, {346.4, 365.0}, {337.0, 364.6}}) {
			if (free(s, at[0], at[1]) && !Battle.watched(s, new Vec3(at[0], Memory.F, at[1]))) {
				from = new Vec3(at[0], Memory.F, at[1]);
				break;
			}
		}

		Vec3 beside = CRATE.add(from.subtract(CRATE).normalize().scale(1.05));
		Actor boy = Memory.figure(s, "s3.boy", "child:2", from.x, from.z, Where.look(from, CRATE), "boy", 31);
		boy.radius = 0.0F;
		s.walk(boy, new Where(Where.PLANET, beside, Where.look(beside, CRATE)), 4.2, () -> climbs(s, game));
		// (Should anybody keep him from it.)
		s.after(140, () -> climbs(s, game));
	}

	private static void climbs(VoyageSession s, Game game) {
		Actor boy = s.actor("s3.boy");

		if (boy == null || game.sits) {
			return;
		}

		game.sits = true;
		boy.stop();
		Vec3 from = boy.pos();
		perch(boy, CRATE, 8.0F, Where.look(CRATE, s.pos()));
		Vec3 seat = boy.pos();
		s.sound("voyage.door_wood", CRATE, 0.6F, 1.3F);

		for (int i = 0; i <= 9; i++) {
			double t = i / 9.0;
			Runnable hop = () -> {
				Vec3 now = from.lerp(seat, t);
				boy.x = now.x;
				boy.y = now.y + Math.sin(Math.PI * t) * 0.35;
				boy.z = now.z;
			};

			if (i == 0) {
				hop.run();
			} else {
				s.after(i, hop);
			}
		}

		s.after(24, () -> {
			// Something small, against his head.
			s.sound("droid.step", s.pos(), 0.7F, 1.9F);
			s.shake(0.25, 6);
			Droid.line(s, 213);
		});
		s.after(64, () -> {
			boy.act("wave");
			s.bark("s3.boy", "s3.tag2.10");
		});
		s.after(130, () -> Droid.line(s, 210));
		s.after(70, () -> Side.spot(s, "s3.lift", CRATE.add(0.0, 0.7, 0.0)).text("s3.lift").radius(1.0F).reach(3.2F).hold(16).then(Tag::lifts));
	}

	private static void lifts(VoyageSession s) {
		Game game = s.data(Game.class, Game::new);
		s.unspot("s3.lift");
		s.dismiss("s3.box");
		Droid.lifts(s, "crate_wood:1", CRATE, 8.0F);
		s.sound("voyage.winch", null, 0.5F, 0.8F);
		s.sound("voyage.house_creak", s.pos(), 0.6F, 1.2F);
		game.up = true;
		game.lifted = 0;
		game.going = Vec3.ZERO;
		s.bark("s3.boy", "s3.tag2.11");
		s.after(56, () -> Droid.line(s, 211));
		s.after(90, () -> s.bark("s3.kid.4", "s3.tag2.12"));
	}

	/** He sits on the lid of the crate that stands (or is held) there and is turned like that, his feet over the edge he looks to. */
	private static void perch(Actor boy, Vec3 crate, float turned, float yaw) {
		double off = Math.toRadians(yaw - turned);
		double edge = Math.min(0.49 / Math.max(0.01, Math.abs(Math.sin(off))), 0.37 / Math.max(0.01, Math.abs(Math.cos(off))));
		double out = Math.max(0.0, edge - 0.26);
		double rad = Math.toRadians(yaw);
		boy.x = crate.x - Math.sin(rad) * out;
		boy.y = crate.y + LID - SEAT;
		boy.z = crate.z + Math.cos(rad) * out;
		// (He stays up there: nobody sets him down on the floor, and he pushes nobody back who holds him.)
		boy.radius = 0.0F;
		boy.pose(Actor.Pose.SIT);
		boy.yaw = yaw;
		boy.headYaw = yaw;
	}

	/** The boy sits on the crate, the crate is in his arms, and he may go wherever he likes with both. */
	private static void carries(VoyageSession s, Game game, Vec3 me) {
		Actor boy = s.actor("s3.boy");
		game.lifted++;
		game.carried += me.subtract(game.last).horizontalDistance();

		if (boy == null) {
			return;
		}

		Vec3 ahead = Droid.ahead(s);
		// (Where he will be when the client shows it: on the way, that is a little further on.)
		game.going = game.going.lerp(me.subtract(game.last), 0.25);
		double in = Droid.eased(game.lifted);
		// (The crate is in his arms as the eye of the player sees it: a little higher where he looks up.)
		double high = Droid.HOLDS + Math.sin(Math.toRadians(-s.player().getXRot())) * 0.35;
		Vec3 arms = new Vec3(me.x + ahead.x * 0.98 + game.going.x * 3.5, me.y + high, me.z + ahead.z * 0.98 + game.going.z * 3.5);
		float yaw = s.player().getYRot();
		perch(boy, CRATE.lerp(arms, in).add(0.0, Math.sin(Math.PI * in) * 0.2, 0.0), yaw, yaw + (game.lifted > 200 ? 180.0F : 150.0F));

		if (game.lifted % 60 == 30) {
			s.sound("voyage.voice_high_" + (1 + s.random.nextInt(4)), boy.eye(), 0.8F, 1.0F);
			boy.act(game.lifted % 120 == 30 ? "laugh" : "handsup");
		}

		if (!game.am && (game.carried > 9.0 && game.lifted > 160 || game.lifted > 420)) {
			game.am = true;
			boy.act("touch");
			s.sound("droid.step", me, 0.6F, 1.8F);
			s.bark("s3.boy", "s3.tag2.13");
			s.after(46, () -> Side.spot(s, "s3.am", boy.eye()).text("s3.am").radius(3.0F).reach(5.0F).then(Tag::am));
		} else if (game.am && s.spot("s3.am") != null && s.time() % 3 == 0) {
			Side.spot(s, "s3.am", boy.eye()).text("s3.am").radius(3.0F).reach(5.0F).then(Tag::am);
		}
	}

	private static void am(VoyageSession s) {
		s.unspot("s3.am");
		Droid.says(s, 215);
		Shift.tone(s, 3, 0.7F);
		s.after(14, () -> {
			for (int i = 0; i < 4; i++) {
				s.sound("voyage.voice_high_" + (1 + i), s.pos().add(i - 1.5, 1.0, 2.0), 0.9F, 1.15F);
			}
		});
		s.after(Film.reading("s3.line.215") + 10, () -> Memory.ends(s, "s3.see.anchor"));
	}
}
