package com.phiro.sabercraft.voyage.quest.m5;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.vehicle.Craft;

/**
 * Phase 34: out of the depth before the fog. The way from the ring to the shaft with stones coming
 * down, then the shaft: three cages on three ropes, small decks between them. Whoever steps into the
 * first sets it all going; from then on the cages go up and down by themselves, always the same way,
 * so that one can see when to step over. The fog comes up behind, slower when one is slow.
 */
public final class Cages {
	private static final double X = 652.0;
	private static final double A = 302.0;
	private static final double B = 308.0;
	private static final double C = 314.0;
	private static final double FOOT = 21.0;
	private static final double MID = 35.0;

	/** Between which heights a cage goes now. */
	private record Job(double low, double high, int ticks, int rest) {
	}

	private final Map<String, Job> jobs = new HashMap<>();
	private double fog = Double.NaN;
	private int under;

	private Cages() {
	}

	private static Cages of(VoyageSession s) {
		return s.data(Cages.class, Cages::new);
	}

	// --- The fog -----------------------------------------------------------------------------------------------------------

	private static void fogFrom(VoyageSession s, double height) {
		of(s).fog = height;
		s.fogAt(height);
		s.tideNow();
	}

	/** It comes on; {@code pace} blocks a second as long as one is not far ahead of it. */
	private static void rises(VoyageSession s, double pace, double most) {
		Cages d = of(s);
		double feet = s.pos().y;
		double ahead = feet - d.fog;
		double speed = pace / 20.0 * (ahead > 13.0 ? 2.4 : ahead > 8.0 ? 1.3 : ahead < 3.0 ? 0.45 : 1.0);
		d.fog = Math.min(most, d.fog + speed);
		s.fogAt(d.fog);

		if (s.time() % 24 == 0 && ahead < 7.0) {
			s.effect("fogpuff", new Vec3(s.pos().x + s.random.nextDouble() * 6.0 - 3.0, d.fog + 0.3, s.pos().z + s.random.nextDouble() * 6.0 - 3.0), 1.4);
		}

		if (ahead < -1.2) {
			d.under++;

			if (d.under % 18 == 1) {
				s.sound("voyage.heartbeat", null, 1.0F, 1.1F);
			}

			if (d.under > 90) {
				s.add("help.m5.tide", 1);
				s.fail("fail.m5.tide");
			}
		} else {
			d.under = 0;
		}
	}

	/** Gone, as if nothing had been (the night's own tide goes on). */
	public static void calm(VoyageSession s) {
		s.fogAt(Double.NaN);
	}

	// --- The way to the shaft --------------------------------------------------------------------------------------------------

	public static void run(VoyageSession s) {
		s.show("choir.gate.open", true);
		fogFrom(s, s.restored() ? 11.0 : 8.0);
		s.after(30, () -> s.bark("me", "m5.run.1"));
	}

	public static void runs(VoyageSession s) {
		rises(s, 0.34, 18.4);

		if (s.every("m5.quake", 170)) {
			s.sound("voyage.quake", null, 0.9F, 1.0F);
			s.shake(0.7, 40);
		}

		// What the vault lets go of falls where one will be, and says so first.
		if (s.every("m5.falls", 46) && s.pos().y < 40.0) {
			Vec3 ahead = s.player().getDeltaMovement().multiply(26.0, 0.0, 26.0);
			Vec3 at = s.pos().add(ahead.length() > 7.0 ? ahead.normalize().scale(7.0) : ahead).add(s.random.nextDouble() * 5.0 - 2.5, 0.0, s.random.nextDouble() * 5.0 - 2.5);
			double floor = s.ways(Where.PLANET).floor(at.x, s.pos().y + 1.0, at.z, 5.0);

			if (!Double.isNaN(floor)) {
				rock(s, new Vec3(at.x, floor, at.z));
			}
		}

		if (!s.has("tmp.called") && s.near("trench.lift.foot", 26.0)) {
			s.set("tmp.called");
			s.bark("rusk", "m5.run.2");
		}
	}

	private static void rock(VoyageSession s, Vec3 at) {
		String key = "m5.rock." + s.add("tmp.rocks", 1);
		s.effect("dust", at.add(0.0, 0.1, 0.0), 0.5);
		s.effect("dust", at.add(0.0, 6.0, 0.0), 0.7);
		s.after(16, () -> {
			Actor rock = s.cast(key, "stone:rock:" + s.count("tmp.rocks"), Where.map(at.x, at.y + 9.0, at.z, s.random.nextInt(360)));
			rock.attentive = false;
			rock.scale = 1.5F;
			rock.ride(Track.from(at.x, at.y + 9.0, at.z).to(5, at.x, at.y + 5.4, at.z).to(5, at.x, at.y, at.z), () -> {
				s.sound("voyage.crab_slam", at, 0.8F, 0.9F);
				s.effect("debris", at, 1.0);
				s.effect("dust", at, 1.4);
				s.shake(0.4, 8);

				if (s.pos().distanceTo(at) < 1.5) {
					s.player().hurtServer(s.level(), s.level().damageSources().generic(), 3.0F);
				}

				s.after(60, () -> s.gone(key));
			});
		});
	}

	// --- The shaft --------------------------------------------------------------------------------------------------------------

	private static Actor cage(VoyageSession s, String key, double z, double y) {
		Actor cage = s.cast(key, "lift", Where.map(X, y, z, 0.0F));
		cage.attentive = false;
		cage.safe = true;
		cage.state = Craft.wheel(com.phiro.sabercraft.planet.area.trench.Descent.WHEEL);
		return cage;
	}

	/** That cage goes up and down from now on between two heights. */
	private static void job(VoyageSession s, String key, double low, double high, int ticks, int rest) {
		Job job = new Job(low, high, slow(s, ticks), rest);
		Cages d = of(s);

		if (job.equals(d.jobs.get(key))) {
			return;
		}

		d.jobs.put(key, job);
		Actor cage = s.actor(key);

		if (cage != null) {
			// (From where it is just now. Nobody ends its ride before: that would put it where the ride was to end, with whoever stands on it.)
			goes(s, key, job, Math.abs(cage.y - low) > Math.abs(cage.y - high) ? low : high);
		}
	}

	private static int slow(VoyageSession s, int ticks) {
		return s.count("help.m5.tide") + s.count("help.m5.cages") > 1 ? ticks * 3 / 2 : ticks;
	}

	private static void goes(VoyageSession s, String key, Job job, double to) {
		Actor cage = s.actor(key);

		if (cage == null || of(s).jobs.get(key) != job) {
			return;
		}

		int ticks = Math.max(8, (int) Math.round(job.ticks * Math.abs(to - cage.y) / Math.max(0.5, job.high - job.low)));
		cage.ride(Track.from(cage.x, cage.y, cage.z).rest(job.rest).to(ticks, cage.x, to, cage.z), () -> {
			s.sound("voyage.lift_stop", cage.pos(), 0.8F, 1.05F);
			goes(s, key, job, to == job.low ? job.high : job.low);
		});
	}

	/** Whether the player stands in that cage. */
	private static boolean aboard(VoyageSession s, String key) {
		Actor cage = s.actor(key);
		Vec3 at = s.pos();
		return cage != null && Math.abs(at.x - cage.x) < 1.95 && Math.abs(at.z - cage.z) < 1.95 && at.y > cage.y - 0.6 && at.y < cage.y + 1.8;
	}

	/** At the foot: the first cage waits. */
	public static void enter(VoyageSession s) {
		s.show("choir.lamp", false);
		s.show("choir.gate.open", true);
		cage(s, "cageA", A, FOOT);
		cage(s, "cageB", B, 27.4);
		cage(s, "cageC", C, 31.4);
		// (On top they rest level with a deck: higher, one would knock one's head at the next.)
		job(s, "cageB", 27.4, 32.0, 62, 24);
		job(s, "cageC", 31.4, 35.0, 52, 26);
		Actor rusk = s.cast("rusk", "rusk", Where.map(657.6, FOOT, 302.4, 90.0F));
		rusk.pulls("crank", new Vec3(X - 0.25, com.phiro.sabercraft.planet.area.trench.Descent.WHEEL, A));
		rusk.attentive = false;

		if (Double.isNaN(of(s).fog) || s.restored()) {
			fogFrom(s, 16.5);
		}
	}

	public static void tick(VoyageSession s) {
		rises(s, 0.30, 46.0);
		Actor first = s.actor("cageA");

		if (first != null && !s.has("tmp.up") && aboard(s, "cageA") && first.y < FOOT + 0.1) {
			s.set("tmp.up");
			s.bark("rusk", "m5.cage.1");
			s.sound("voyage.lift_loop", first.pos(), 1.0F, 1.0F);
			first.ride(Track.from(X, FOOT, A).rest(8).to(slow(s, 92), X, 28.0, A), () -> {
				s.sound("voyage.lift_stop", first.pos(), 1.2F, 0.8F);
				s.shake(0.5, 10);
				s.bark("rusk", "m5.cage.2");
				s.after(slow(s, 76), () -> snaps(s, first));
			});
			// He takes the miners' ladder, as he always does.
			s.after(70, () -> s.walk("rusk", "trench.escape.1", 2.4, () -> s.gone("rusk")));
		}

		if (s.pos().y > 31.6 && !s.has("tmp.third")) {
			s.set("tmp.third");
			s.bark("rusk", "m5.cage.3");
		}

		if (s.every("m5.quake", 240)) {
			s.sound("voyage.quake", null, 0.6F, 1.1F);
			s.shake(0.5, 24);
		}
	}

	/** Its rope goes; it comes back up once it lies below, for whoever was too slow. */
	private static void snaps(VoyageSession s, Actor cage) {
		s.sound("voyage.rope_creak", cage.pos(), 1.4F, 0.7F);
		s.shake(0.5, 14);
		s.effect("sparks", cage.pos().add(0.0, 3.0, 0.0), 1.0);
		s.after(12, () -> {
			s.sound("voyage.wood_break", cage.pos(), 1.2F, 0.8F);
			cage.ride(Track.from(X, cage.y, A).to(8, X, cage.y - 1.6, A).to(9, X, FOOT, A), () -> {
				s.sound("voyage.crab_slam", cage.pos(), 1.4F, 0.6F);
				s.effect("dust", cage.pos(), 2.0);
				s.shake(0.8, 14);
				s.player().resetFallDistance();
				s.after(30, () -> s.unset("tmp.up"));
			});
		});
	}

	/** On the planks half way up. */
	public static boolean half(VoyageSession s) {
		Vec3 at = s.pos();
		return at.y > MID - 0.2 && at.y < MID + 2.0 && s.player().onGround() && !aboard(s, "cageB") && !aboard(s, "cageC") && !aboard(s, "cageA");
	}

	/** From the planks to the top. */
	public static void upper(VoyageSession s) {
		if (s.actor("cageB") == null) {
			cage(s, "cageB", B, 34.4);
			cage(s, "cageC", C, 42.4);
		}

		job(s, "cageB", 34.4, 39.0, 62, 22);
		job(s, "cageC", 38.0, 42.6, 60, 14);
		Actor rusk = s.cast("rusk", "rusk", Where.map(645.1, MID, 302.3, -90.0F));
		rusk.pulls("crank", new Vec3(X - 2.55, com.phiro.sabercraft.planet.area.trench.Descent.WHEEL, A));
		rusk.attentive = false;
		s.after(16, () -> s.bark("rusk", "m5.cage.4"));

		if (Double.isNaN(of(s).fog) || s.restored()) {
			fogFrom(s, 27.0);
		}
	}

	public static void uppers(VoyageSession s) {
		rises(s, 0.26, 45.2);
		Vec3 at = s.pos();

		// Over the first deck the second rope takes up again, higher.
		if (!s.has("tmp.higher") && at.y > 38.6 && at.z < 306.2 && s.player().onGround() && !aboard(s, "cageB")) {
			s.set("tmp.higher");
			s.bark("rusk", "m5.cage.5");
			job(s, "cageB", 38.6, 43.0, 60, 22);
		}

		if (s.has("tmp.higher") && at.y < 37.6 && s.player().onGround()) {
			// (Fallen back: from the beginning.)
			s.unset("tmp.higher");
			job(s, "cageB", 34.4, 39.0, 62, 22);
		}

		if (!s.has("tmp.last") && aboard(s, "cageC") && at.y > 41.0) {
			s.set("tmp.last");
			of(s).jobs.remove("cageC");
			Actor last = s.actor("cageC");
			last.ride(Track.from(X, last.y, C).rest(6).to(slow(s, 50), X, 45.6, C), () -> {
				s.sound("voyage.rope_creak", last.pos(), 1.6F, 0.6F);
				s.sound("voyage.lift_stop", last.pos(), 1.4F, 0.6F);
				s.effect("sparks", last.pos().add(0.0, 3.0, 0.0), 1.4);
				s.shake(1.0, 16);
				s.after(16, () -> s.next("m5", "rise"));
			});
		}
	}

	/** In the film: the last cage goes down without them. */
	static void drops(VoyageSession s) {
		Actor last = s.actor("cageC");

		if (last != null) {
			last.ride(Track.from(last.x, last.y, last.z).to(10, last.x, last.y - 3.0, last.z).to(16, last.x, FOOT, last.z), () -> s.dismiss("cageC"));
		}
	}

	public static void clear(VoyageSession s) {
		for (String key : new String[] {"cageA", "cageB", "cageC"}) {
			s.dismiss(key);
		}

		of(s).jobs.clear();
	}

	/** The cages in the morning: the first one waits at the top. */
	public static Actor waits(VoyageSession s) {
		cage(s, "cageB", B, FOOT);
		cage(s, "cageC", C, MID);
		return cage(s, "cageA", A, 47.0);
	}

	/** The ride down in the morning: the first cage, slowly, with a halt where the rope has always caught. */
	public static void down(VoyageSession s) {
		Actor cage = waits(s);
		cage.ride(Track.from(X, 47.0, A).rest(50).to(210, X, 36.0, A).to(8, X, 35.0, A).rest(56).to(16, X, 34.4, A).to(230, X, 23.0, A).to(34, X, FOOT, A), () -> {
			s.sound("voyage.lift_stop", cage.pos(), 1.2F, 0.8F);
			s.shake(0.4, 10);
			s.set("tmp.down");
		});
	}
}
