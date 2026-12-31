package com.phiro.sabercraft.voyage.quest.m10;

import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Fx;
import com.phiro.sabercraft.voyage.fight.RingDuelist;
import com.phiro.sabercraft.voyage.quest.Sit;

/**
 * Phase 34: the ring of stones: what is said there, and a duel of three parts. In the first he
 * fights with everything he has; in the second nothing is left, no light and no song, and 27 who
 * stand about and count; in the third the song itself is played on the stones between his strokes
 * ({@link Song}); after that a last short one, and an edge.
 */
public final class Ring {
	static final double X = 690.5;
	static final double Z = 360.5;
	static final int Y = 16;
	/** Where his strength ends in each part (shares). */
	private static final float[] ENDS = {0.68F, 0.36F, 0.1F};
	static final int KIDS = 27;
	/** How far they reach from the middle. */
	static final double WIDE = 14.6;

	/** His ring where it fell when the Force went out. */
	static final String RING = "m10.ring";
	static final Vec3 DROPPED = new Vec3(692.3, Y, 362.2);

	private Ring() {
	}

	static Vec3 at(double angle, double r, double up) {
		return new Vec3(X + Math.sin(Math.toRadians(angle)) * r, Y + up, Z + Math.cos(Math.toRadians(angle)) * r);
	}

	/** The angle of the five great stones. */
	static double angle(int stone) {
		return 162.0 - (stone - 1) * 72.0;
	}

	public static void stages(Quest quest) {
		// (The moment the helmet is down over his face it is on his head, and no longer in his hands.)
		com.phiro.sabercraft.voyage.Hooks.on("m10.puton", s -> s.after(19, () -> {
			Actor jorin = s.actor("jorin");

			if (jorin != null) {
				jorin.look = "jorin";
				jorin.hold("");
			}
		}));
		quest.stage("ring")
				.at("choir.way")
				.goal("@jorin")
				.held()
				.hour(5.7, true)
				.tide(Quay.TIDE)
				.music("music.voyage_choir")
				.enter(s -> {
					Vehicles.off(s);
					place(s, s.has("tmp.awake"), 0);
					Actor jorin = s.cast("jorin", "jorin:bare", Where.map(X, Y, Z, 180.0F));
					jorin.hold("helm").act("listen");
					taken(s);

					if (s.has("m10.awake")) {
						s.showNow("choir.awake", true);
						sits(s);
					} else {
						s.film(Quay.elinTaken(s) ? "m10.awake.elin" : "m10.awake.wenna", x -> x.set("m10.awake"));
					}
				})
				.tick(s -> {
					remembers(s);
					Actor jorin = s.actor("jorin");

					if (jorin != null && s.has("m10.awake") && !s.filming() && !s.talking() && !s.has("tmp.m10.said") && jorin.distance(s.pos()) < 4.4) {
						s.set("tmp.m10.said");
						s.talk("m10.jorin", () -> {
							s.actor("jorin").look = "jorin";
							s.next();
						}, "jorin");
					}
				});

		quest.stage("hunter")
				.at(s -> Where.map(X, Y, 355.6, 0.0F))
				.held()
				.armed()
				.hour(5.7, true)
				.tide(Quay.TIDE)
				.enter(s -> {
					place(s, true, 0);
					taken(s);
					sits(s);
					RingDuelist him = duel(s, new RingDuelist(s, jorin(s, "jorin", 365.4)), 1);
					helps(s, him, "help.m10.hunter");
					him.film(2, "m10.hush").turn(2, VoyageSession::next);
					him.begin(s, "who.jorin");
					// (They have just stood face to face: he takes the first step back himself.)
					him.leap(s, new Vec3(X, Y, 365.4));
				})
				.tick(Ring::hunts);

		quest.stage("hush")
				.at(s -> Where.map(X, Y, 357.4, 0.0F))
				.held()
				.hour(5.7, true)
				.tide(Quay.TIDE)
				.music("none")
				.enter(s -> {
					s.set("tmp.silence");
					s.set("tmp.fists");
					place(s, false, 0);
					taken(s);
					sits(s);

					for (int i = 1; i <= KIDS; i++) {
						kid(s, i, 0.42F);
					}

					// (Both are without a blade: the player's has gone out and is put away, his ring lies where it fell.)
					Kit.fit(s);
					Kit.hands(s, false);
					Sit.gesture(s, 0);
					dropped(s, "ringstaff");
					Actor jorin = jorin(s, "jorin", 363.6);
					jorin.hold("");
					RingDuelist him = duel(s, new Bare(s, jorin), 2);
					helps(s, him, "help.m10.hush");
					him.film(3, "m10.shell").turn(3, VoyageSession::next);
					him.begin(s, "who.jorin");
					s.after(20, () -> s.hint("hint.m10.fists"));
					s.after(110, () -> s.bark("jorin", "m10.s.1"));
				})
				.tick(Ring::counts)
				.leave(s -> {
					// (The silence breaks: what comes next needs the Force and the blade.)
					s.unset("tmp.silence");
					s.unset("tmp.fists");
				});

		quest.stage("tide")
				.at(s -> Where.map(X, Y, 355.6, 0.0F))
				.goal(Song::goal)
				.held()
				.armed()
				.hour(5.7, true)
				.tide(Quay.TIDE)
				.enter(s -> {
					place(s, false, 0);
					taken(s);
					sits(s);
					Actor jorin = jorin(s, "jorin:broken", 364.0);
					Song him = new Song(s, jorin);
					duel(s, him, 3);
					helps(s, him, "help.m10.tide");
					him.begin(s, "who.jorin");
					him.starts(s);
				})
				.tick(Song::tick);

		quest.stage("last")
				.at(s -> Where.map(X, Y, 356.0, 0.0F))
				.held()
				.armed()
				.hour(5.7, true)
				.tide(Quay.TIDE)
				.enter(s -> {
					place(s, true, 0);
					taken(s);
					RingFilms.risen(s);
					sleeps(s);
					Actor jorin = jorin(s, "jorin:bare", 364.4);
					Last him = new Last(s, jorin);
					duel(s, him, 4);
					him.beaten(x -> x.film("m10.fall", VoyageSession::next));
					him.begin(s, "who.jorin");
					s.after(30, () -> s.bark("jorin", "m10.last.1"));
					s.after(200, () -> s.bark("jorin", "m10.last.2"));
					s.after(420, () -> s.bark("jorin", "m10.last.3"));
				});
	}

	// --- What stands there -----------------------------------------------------------------------------

	/** The stones as they are in this part: all of them awake, or dark but for some of the great ones (bits). */
	static void place(VoyageSession s, boolean awake, int lit) {
		s.showNow("choir.awake", awake);
		s.showNow("choir.lamps", true);

		for (int i = 1; i <= 5; i++) {
			s.showNow("choir.tone." + i, !awake && (lit >> i & 1) != 0);
			s.showNow("choir.rise." + i, false);
			s.showNow("choir.half." + i, false);
		}
	}

	/** He, as he looks in this part: there, for whoever begins with it; else where he stands just now (what goes before ends there). */
	static Actor jorin(VoyageSession s, String look, double z) {
		Actor before = s.actor("jorin");
		boolean stays = before != null && !before.hidden && !s.restored() && before.pos().distanceTo(new Vec3(X, Y, Z)) < WIDE;
		Actor jorin = s.cast("jorin", look, stays ? before.where() : Where.map(X, Y, z, 180.0F));
		jorin.look = look;
		return jorin;
	}

	private static RingDuelist duel(VoyageSession s, RingDuelist him, int from) {
		him.styles(ENDS, RingDuelist.Style.HUNTER, RingDuelist.Style.SILENCE, RingDuelist.Style.TIDE, RingDuelist.Style.TIDE);
		him.from(from);
		him.arena(new Vec3(X, Y, Z), WIDE);
		return him;
	}

	/** Whoever had to begin here again and again is hit less hard. */
	private static void helps(VoyageSession s, RingDuelist him, String count) {
		if (s.restored()) {
			s.add(count, 1);
		}

		him.power = s.count(count) > 3 ? 0.6F : s.count(count) > 1 ? 0.8F : 1.0F;
	}

	/** Who was brought here sits on the floor before the lowest step, wrapped in his cloak. */
	static Actor taken(VoyageSession s) {
		boolean elin = Quay.elinTaken(s);
		Actor who = s.cast(elin ? "elin" : "wenna", "choir.wenna");
		who.pose(Actor.Pose.GROUND).act(elin ? "count" : "listen");
		return who;
	}

	/** She sits apart and looks on. */
	static Actor sits(VoyageSession s) {
		Actor thorne = s.cast("thorne", "choir.thorne.seat");
		thorne.pose(Actor.Pose.SIT).hold("");
		thorne.attentive = false;
		return thorne;
	}

	static void sleeps(VoyageSession s) {
		sits(s).act("sleep");
	}

	/**
	 * On the way in the stones show for the first time what they keep: one of the children from the ship, for a moment, beside
	 * the player's way (as in the ship itself). Whoever has seen that knows them again when all of them stand there.
	 */
	private static void remembers(VoyageSession s) {
		if (!s.has("m10.awake") || s.filming() || s.talking()) {
			return;
		}

		if (!s.has("tmp.m10.first") && s.pos().z > 338.6) {
			s.set("tmp.m10.first");
			// Ahead of the player, one to each side of the way to the middle: so both stand in the picture wherever one has come in.
			Vec3 here = s.pos();
			Vec3 way = new Vec3(Ring.X - here.x, 0.0, Ring.Z - here.z).normalize();
			Vec3 side = new Vec3(-way.z, 0.0, way.x);
			// (The nearer one to the left: the hand is on the right.)
			Vec3 near = here.add(way.scale(5.8)).add(side.scale(-2.1));
			Vec3 next = here.add(way.scale(7.8)).add(side.scale(2.7));
			first(s, 1, near, 1.8F).lookAt(s.eye(), 90.0F, true);
			s.effect("glow", near.add(0.0, 0.8, 0.0), 1.4);
			s.sound("voyage.force_echo", near, 0.8F, 0.9F);
			s.after(16, () -> {
				first(s, 2, next, 1.7F).lookAt(s.eye(), 90.0F, true);
				s.effect("glow", next.add(0.0, 0.8, 0.0), 1.4);
				s.sound("voyage.force_echo", next, 0.6F, 1.0F);
			});
			s.after(26, () -> s.bark("me", "m10.first"));
			s.after(130, () -> {
				first(s, 1, near, 1.0F);
				first(s, 2, next, 1.0F);
			});
			s.after(146, () -> {
				s.away("kid.first.1");
				s.away("kid.first.2");
			});
		}
	}

	private static Actor first(VoyageSession s, int which, Vec3 at, float strong) {
		return echo(s, "kid.first." + which, "echo:child:" + (which * 9 + 31), new Where(Where.PLANET, new Vec3(at.x, Ring.Y, at.z), 0.0F), strong);
	}

	/** One of those who were on the ship, as the stones remember them; the broken stone remembers nobody. */
	static Actor kid(VoyageSession s, int number, float strong) {
		return echo(s, "kid." + number, "echo:child:" + (number * 3 + 1), Where.of("choir.echo." + number), strong);
	}

	/** Someone the stones remember, there from now on (or moved, or fainter). */
	static Actor echo(VoyageSession s, String key, String look, Where where, float strong) {
		Actor kid = s.actor(key);

		if (kid == null) {
			kid = s.cast(key, look, where);
			kid.name = "";
			kid.attentive = false;
			kid.safe = true;
		} else if (kid.distance(where.at()) > 0.1) {
			kid.at(where);
		}

		kid.progress = strong;
		return kid;
	}

	// --- The first two parts ----------------------------------------------------------------------------

	private static void hunts(VoyageSession s) {
		Actor jorin = s.actor("jorin");

		if (jorin == null || s.filming()) {
			return;
		}

		int said = s.count("tmp.m10.h");
		float share = jorin.health / jorin.maxHealth;

		if (s.player().getHealth() < 6.0F && !s.has("tmp.m10.low")) {
			s.set("tmp.m10.low");
			s.bark("jorin", "m10.h.low");
		} else if (said < 6 && s.age() > 60 && share < 1.0F - said * 0.055F && s.every("m10.speaks", 170)) {
			s.bark("jorin", "m10.h." + (said + 1));
			s.count("tmp.m10.h", said + 1);
		}
	}

	/** Nobody helps, nothing sounds. They count, one for each step he goes down; the tenth is not there. */
	private static void counts(VoyageSession s) {
		Actor jorin = s.actor("jorin");

		if (jorin == null || s.filming()) {
			return;
		}

		float share = Mth.clamp((ENDS[0] - jorin.health / jorin.maxHealth) / (ENDS[0] - ENDS[1]), 0.0F, 1.0F);
		int done = s.count("tmp.m10.k");

		if (done < 9 && share * 10.0F > done + 0.6F && s.every("m10.counts", 34)) {
			int number = done + 1;
			s.count("tmp.m10.k", number);
			// Round the ring, each a third further on, so that one has to look for them.
			int who = 1 + (number * 10) % KIDS;
			Actor kid = s.actor("kid." + who);

			if (kid != null) {
				kid.progress = 1.0F;
				kid.act("nod");
				s.bark(kid.key, "m10.k." + number);
				Fx.draw(s, "pulse", kid.pos().add(0.0, 0.8, 0.0), kid.pos().add(0.0, 0.8, 0.0), 0.9, 20, 0x9CD8FF);
			}
		} else if (done == 9 && s.every("m10.counts", 60)) {
			s.count("tmp.m10.k", 10);
			Actor kid = s.actor("kid.27");

			if (kid != null) {
				kid.progress = 1.0F;
				s.bark(kid.key, "m10.k.who");
			}
		}

		if (s.age() > 260 && s.count("tmp.m10.s") < 3 && s.every("m10.hushes", 250)) {
			s.bark("jorin", "m10.s." + (s.add("tmp.m10.s", 1) + 1));
		}

		for (int i = 1; i <= KIDS; i++) {
			Actor kid = s.actor("kid." + i);

			if (kid != null) {
				kid.lookAt(s.eye(), 3.0F, false);
			}
		}
	}

	/** The ring on the floor ({@code ringstaff}: dead; {@code ringsaber}: awake again, as bright as its progress). */
	static Actor dropped(VoyageSession s, String thing) {
		Actor ring = s.actor(RING);
		String look = "laid:" + thing;

		if (ring == null) {
			ring = s.cast(RING, look, new Where(Where.PLANET, DROPPED, 118.0F));
			ring.name = "";
			ring.attentive = false;
			ring.safe = true;
			ring.radius = 0.0F;
		}

		ring.look = look;
		return ring;
	}

	/** Without a blade: half-way through, a blow leaves a crack in the helmet; the last one breaks it ({@code m10.shell}). */
	private static final class Bare extends RingDuelist {
		private static final float CRACKS = (ENDS[0] + ENDS[1]) / 2.0F;

		Bare(VoyageSession s, Actor actor) {
			super(s, actor);
		}

		@Override
		public float struck(VoyageSession s, Actor a, Hit hit) {
			float damage = super.struck(s, a, hit);

			if (damage > 0.0F && a.look.equals("jorin") && a.health - damage < a.maxHealth * CRACKS) {
				a.look = "jorin:cracked";
				s.sound("voyage.helm_split", a.eye(), 1.3F, 1.0F);
				s.effect("debris", a.eye(), 0.3);
				s.shake(0.5, 8);
			}

			return damage;
		}
	}

	/** The last of it: he guards nothing any more. */
	private static final class Last extends RingDuelist {
		Last(VoyageSession s, Actor actor) {
			super(s, actor);
		}

		@Override
		protected void enters(VoyageSession s, int phase) {
			super.enters(s, phase);
			this.piece = "music.voyage_truth";
			this.tempo = 0.96F;
			this.rest = 24;
			this.power = 0.8F;
		}

		@Override
		protected List<Move> follows(VoyageSession s, Move move) {
			return List.of();
		}

		@Override
		protected float share(VoyageSession s, Hit hit, float from, boolean behind) {
			return Math.max(0.55F, super.share(s, hit, from, behind));
		}
	}
}
