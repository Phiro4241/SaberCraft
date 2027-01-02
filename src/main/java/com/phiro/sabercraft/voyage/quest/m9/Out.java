package com.phiro.sabercraft.voyage.quest.m9;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Blow;
import com.phiro.sabercraft.voyage.fight.Fx;

/** Phase 34: out of the station against the clock: past everybody who leaves it, or under shutters that come down behind one. */
public final class Out {
	/** Where the ship stands, and the foot of its ramp. */
	public static final Where PAD = Where.map(712.0, 140.0, 99.0, -90.0F);
	public static final double RAMP_X = 702.6;
	public static final double RAMP_Z = 103.6;
	static final Vec3 RAMP = new Vec3(RAMP_X, 140.0, RAMP_Z);

	/** How long one has (ticks). */
	private static final int TIME = 1700;
	private static final Vec3 LOBBY = new Vec3(668.0, 140.0, 95.0);

	private static final class Run {
		final Set<String> been = new HashSet<>();
		int left;
	}

	private Out() {
	}

	public static void stages(Quest quest) {
		quest.stage("run")
				.at("dusk.observation")
				.goal(Out::way)
				.silent()
				.held()
				.hour(5.0, true)
				.music("music.voyage_chase")
				.enter(Out::begin)
				.tick(Out::tick)
				.until(s -> s.near(RAMP, 3.4));
	}

	/** The next corner of the way: down the west stair, across the hall, out at the front. */
	private static Vec3 way(VoyageSession s) {
		Vec3 me = s.pos();

		if (me.y > 157.4) {
			return Where.of("dusk.deck.door").at().add(0.0, 1.6, 0.0);
		} else if (me.y > 155.0) {
			return new Vec3(652.6, 157.4, 48.6);
		} else if (me.y > 141.2) {
			return new Vec3(652.6, 141.6, 49.4);
		} else if (me.z < 56.0 && me.x < 690.0) {
			return new Vec3(668.0, 141.6, 57.0);
		} else if (me.z < 104.0 && me.x < 690.0) {
			return Where.of("dusk.gate.in").at().add(0.0, 1.6, 1.0);
		}

		return RAMP.add(0.0, 2.0, 0.0);
	}

	private static void begin(VoyageSession s) {
		Run run = s.data(Run.class, Run::new);

		if (s.restored()) {
			s.add("help.m9.run", 1);
		}

		run.left = TIME + (s.count("help.m9.run") > 0 ? 400 : 0) + switch (s.difficulty()) {
			case EASY -> 300;
			case HARD -> -300;
			default -> 0;
		};
		Dusk.opened(s, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 14, 15);

		for (int n = 1; n <= 4; n++) {
			s.show("dusk.anchor." + n + ".cut", true);
		}

		Shaft.open(s);
		s.show("dusk.sealed", false);
		Dusk.alarm(s);
		s.sound("voyage.alarm_loop");
		String mate = Dusk.mate(s);
		Actor ahead = s.cast(mate, "dusk.deck.door");
		ahead.at(Where.of("dusk.deck.door"));
		Companions.follow(s, mate);
		Companions.fights(s, mate, false);
		s.after(6, () -> Dusk.say(s, "run"));
		Actor corin = s.cast("corin", "dusk.lobby.seat");
		corin.pose(Actor.Pose.SIT).act("count");
		corin.attentive = false;

		if (s.has("c2.thorne.open")) {
			leaving(s);
		}

		s.after(200, () -> s.radio("dax", "m9.run.dax.1"));
	}

	/** Everyone who worked and slept here is on the way out: they come past in the hall and at the gate. */
	private static void leaving(VoyageSession s) {
		Actor nurse = s.cast("nurse", "scientist:21", Where.map(664.6, 140.0, 101.4, 180.0F));
		nurse.act("beckon").named("who.nurse");

		for (int i = 0; i < 12; i++) {
			boolean sick = i % 2 == 0;
			Actor one = s.cast("out." + i, sick ? "patient:" + (3 + i * 5) : "scientist:" + (2 + i), Where.map(665.4 + i % 2 * 0.9, 140.0, 84.0 + i * 1.3, 0.0F));
			one.attentive = false;
			int wait = 60 + i * 45;
			one.hidden = i > 5;
			s.after(wait, () -> {
				one.hidden = false;
				s.walk(one, Where.map(690.0 + one.id % 4, 140.0, 105.5 + one.id % 3, -90.0F), sick ? 1.7 : 2.3, () -> one.act(sick ? "warm" : "lookout"));
			});
		}
	}

	private static void once(VoyageSession s, String what, Runnable then) {
		if (s.data(Run.class, Run::new).been.add(what)) {
			then.run();
		}
	}

	private static void tick(VoyageSession s) {
		Run run = s.data(Run.class, Run::new);
		Vec3 me = s.pos();
		boolean open = s.has("c2.thorne.open");

		if (--run.left <= 0) {
			s.fail("fail.m9.late");
			return;
		}

		if (Shaft.fell(s)) {
			return;
		}

		if (run.left == 420) {
			s.radio("dax", "m9.run.dax.2");
		}

		if (run.left % 150 == 0 || run.left < 500 && run.left % 70 == 0) {
			s.shake(0.5 + (TIME - run.left) * 0.0006, 26);
			s.sound("voyage.quake", null, 0.5F, 0.9F);
		}

		// Things that give way as one comes past, each seen a moment before.
		falls(s, "deck", me.y > 155.0 && me.y < 157.4 && me.x < 672.0, new Vec3(656.0, 156.0, 53.0), 3.0);
		falls(s, "ring", me.y < 141.5 && me.z < 56.0 && me.x > 654.0, new Vec3(665.0, 140.0, 47.0), 2.6);
		falls(s, "hall", me.y < 142.0 && me.z > 56.0 && me.z < 70.0, new Vec3(668.0, 140.0, 70.0), 3.4);
		falls(s, "lobby", me.y < 142.0 && me.z > 86.0 && me.z < 96.0, new Vec3(669.6, 140.0, 99.0), 2.6);
		falls(s, "court", me.y < 142.0 && me.z > 106.6 && me.x > 672.0, new Vec3(686.0, 140.0, 106.4), 3.0);

		if (me.y < 154.0 && me.y > 142.0 && s.every("m9.steam", 34)) {
			Vec3 at = me.add(s.player().getLookAngle().multiply(4.0, 0.0, 4.0)).add(0.0, 0.6, 0.0);
			s.effect("steam", at, 1.4);
			s.sound("voyage.steam", at, 0.8F, 1.0F);
		}

		if (me.y < 142.0 && me.z > 52.0) {
			once(s, "ship", () -> {
				Actor falcon = s.cast("m9.falcon", "falcon", Where.map(640.0, 182.0, 250.0, -150.0F));
				falcon.state = 2;
				falcon.ride(Track.flight(640.0, 182.0, 250.0).to(44, 670.0, 172.0, 190.0).to(33, 684.0, 164.0, 146.0).to(30, 692.0, 158.5, 114.0).to(48, 712.0, 156.0, 99.0).arrives(PAD.yaw()).stops().lift(112, 190, -16.0), () -> {
					falcon.at(PAD);
					falcon.state = 1;
				});
				s.sound("voyage.falcon_land", PAD.at(), 1.6F, 1.0F);
			});
		}

		if (me.z > 78.0 && me.y < 142.0) {
			once(s, "people", () -> {
				if (open) {
					s.bark("nurse", "m9.run.nurse.1");
					s.after(90, () -> s.bark("nurse", "m9.run.nurse.2"));
				} else {
					s.radio("nurse", "m9.run.seal.1");
					s.after(150, () -> s.radio("nurse", "m9.run.seal.2"));
				}
			});
		}

		Actor corin = s.actor("corin");

		if (corin != null && corin.distance(me) < 10.0 && Math.abs(me.y - LOBBY.y) < 2.0) {
			once(s, "corin", () -> {
				corin.pose(Actor.Pose.STAND).act("");
				s.bark("corin", "m9.run.corin");
				s.set("c2.corin");
				s.walk(corin, Where.map(RAMP.x + 0.6, 140.0, RAMP.z + 1.8, -90.0F), 4.4, null);
			});
		}

		if (me.z > 107.4 || me.x > 690.0) {
			once(s, "gate", () -> {
				s.radio("dax", "m9.run.dax.3");

				if (!open) {
					// Behind one the station shuts for good.
					s.show("dusk.sealed", true);
					s.sound("voyage.door_heavy", new Vec3(668.0, 141.0, 107.0), 1.8F, 0.6F);
					s.sound("voyage.crab_slam", new Vec3(668.0, 141.0, 107.0), 1.2F, 0.6F);
					s.shake(1.1, 18);

					if (corin != null && corin.z < 107.0) {
						corin.at(Where.map(674.0, 140.0, 109.0, -90.0F));
						s.set("c2.corin");
						s.walk(corin, Where.map(RAMP.x + 0.6, 140.0, RAMP.z + 1.8, -90.0F), 4.4, null);
					}
				}
			});
		}
	}

	/** Something comes down there: a shadow on the ground first, then the thing itself. */
	private static void falls(VoyageSession s, String what, boolean now, Vec3 at, double wide) {
		if (!now) {
			return;
		}

		once(s, what, () -> {
			Fx.draw(s, "zone", at, at, wide, 22, 0xFF7038);
			s.sound("story.bridge_creak", at.add(0.0, 3.0, 0.0), 1.0F, 1.2F);
			s.after(22, () -> {
				s.effect("blast", at.add(0.0, 0.8, 0.0), 1.5);
				s.effect("debris", at.add(0.0, 2.0, 0.0), 2.0);
				s.effect("embers", at.add(0.0, 1.0, 0.0), 1.6);
				s.sound("ship.small_blast", at, 1.2F, 0.9F);
				s.shake(1.0, 14);

				if (Math.hypot(s.pos().x - at.x, s.pos().z - at.z) < wide && Math.abs(s.pos().y - at.y) < 3.0 && !Blow.evading(s)) {
					Blow.hurt(s, at, 5.0F * s.difficulty().bossDamage, 0.7);
				}
			});
		});
	}

	/** Everybody who may be waiting at the ramp: whoever came along, and those who were found in there. */
	static final java.util.List<String> CREW = java.util.List.of("kestrel", "rorrak", "tamsin", "hale", "stroud", "corin");

	/** Who goes aboard there as the story stands, in the order in which they go up; whoever came along sees the others in first. */
	public static java.util.List<String> crew(VoyageSession s) {
		java.util.List<String> crew = new java.util.ArrayList<>();

		if (s.has("c2.corin")) {
			crew.add("corin");
		}

		if (s.has("c2.hale.found")) {
			crew.add("hale");
		}

		if (s.has("c2.stroud.free")) {
			crew.add("stroud");
		}

		crew.remove(Dusk.mate(s));
		crew.add(Dusk.mate(s));
		return crew;
	}

	/** One behind the other: across the pad, up the ramp and in; whoever is inside is not out here any more. */
	public static void boards(VoyageSession s) {
		java.util.List<String> crew = crew(s);

		for (int i = 0; i < crew.size(); i++) {
			String who = crew.get(i);
			// (Whoever is last has just so far to go that all of them are in when the picture ends.)
			double from = WAY - BOARDING * PACE + 2.1 * (crew.size() - 1 - i);
			Actor one = s.cast(who, at(from));
			one.at(at(from));
			one.close("m9.falcon").pose(Actor.Pose.STAND).act("");
			one.attentive = false;

			if (who.equals("stroud")) {
				one.hold("");
			}

			Track track = Track.from(at(from).at().x, at(from).at().y, at(from).at().z);

			for (double on = from; on < WAY; on += 5 * PACE) {
				Vec3 at = at(Math.min(WAY, on + 5 * PACE)).at();
				track.to(5, at.x, at.y, at.z);
			}

			one.ride(track.walks(), () -> s.away(who));
		}
	}

	/** Across the pad to the foot of the ramp, up to its hinge, and on into the ship. */
	private static final double[][] STEPS = {{692.0, 140.0, 106.9}, {699.5, 140.0, 106.0}, {702.6, 140.05, 103.6}, {709.0, 142.72, 103.6}, {711.8, 142.75, 103.6}};
	private static final double WAY = 21.1;
	/** So many ticks until everybody is in, and how far one gets in each of them. */
	static final int BOARDING = 100;
	private static final double PACE = 0.13;

	private static Where at(double on) {
		double left = Math.max(0.0, on);

		for (int i = 0; i < STEPS.length - 1; i++) {
			Vec3 a = new Vec3(STEPS[i][0], STEPS[i][1], STEPS[i][2]);
			Vec3 b = new Vec3(STEPS[i + 1][0], STEPS[i + 1][1], STEPS[i + 1][2]);
			double far = a.distanceTo(b);

			if (left <= far || i == STEPS.length - 2) {
				Vec3 at = a.lerp(b, Math.min(1.0, left / far));
				return Where.map(at.x, at.y, at.z, -90.0F);
			}

			left -= far;
		}

		throw new IllegalStateException();
	}
}
