package com.phiro.sabercraft.voyage.quest.s1;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.vehicle.Floats;

/**
 * Phase 34: out there in the dark: who is loud sees nothing. Two nets to haul (the boat has to stay
 * where it is while the fog draws at it), somebody who circles below, and a buoy that travels.
 */
final class Night {
	static final Vec3 FIRST = new Vec3(606.0, Sea.FOG - 0.3, 456.0);
	static final Vec3 SECOND = new Vec3(634.0, Sea.FOG - 0.3, 492.0);
	/** Where the third one has always lain. */
	private static final Vec3 THIRD = new Vec3(616.0, Sea.FOG - 0.3, 520.0);
	/** How near one has to be for the net to come up, and from where on it slips back. */
	private static final double NEAR = 6.2;
	private static final double FAR = 8.5;
	/** How fast the boat drifts away at most (blocks a tick). */
	private static final double DRIFT = 0.035;

	private Night() {
	}

	static void stages(Quest quest) {
		night(quest.stage("out").at(s -> Sea.on(563.0, 454.0, -96.0F)).goal(s -> FIRST))
				.enter(s -> {
					Sea.aboard(s, Sea.on(563.0, 454.0, -96.0F), false);
					buoy(s, "s1.buoy", FIRST);
				})
				.tick(Night::out)
				.until(s -> s.near(FIRST, NEAR));
		night(quest.stage("first").at(s -> Sea.on(599.0, 454.0, -100.0F)).goal(s -> FIRST))
				.enter(s -> {
					Sea.aboard(s, Sea.on(599.0, 454.0, -100.0F), true);
					buoy(s, "s1.buoy", FIRST);
					begins(s, new Haul(FIRST, 620, new Vec3(0.0042, 0.0, 0.0016)));
					s.after(20, () -> s.bark("bo", "s1.first.1"));
					s.after(60, () -> s.hint("hint.s1.stay"));
				})
				.tick(Night::first);
		night(quest.stage("second").at(s -> Sea.on(611.0, 463.0, -40.0F)).goal(s -> SECOND))
				.enter(s -> {
					Sea.aboard(s, Sea.on(611.0, 463.0, -40.0F), true);
					buoy(s, "s1.buoy.2", SECOND);
					begins(s, new Haul(SECOND, 700, new Vec3(-0.0036, 0.0, 0.0044)));
					s.after(30, () -> s.bark("bo", "s1.second.1"));
				})
				.tick(Night::second);
		night(quest.stage("bell").at(s -> Sea.on(630.0, 500.0, 30.0F)))
				.enter(s -> {
					s.fresh(Bell.class, Bell::new);
					Sea.aboard(s, Sea.on(630.0, 500.0, 30.0F), true);
				})
				.tick(Night::bell);
	}

	/** What holds for all of them. */
	static Quest.Stage night(Quest.Stage stage) {
		return stage.held().hour(22.6, true).tide(1.0F).weather(0.0F).music("music.voyage_basin_night");
	}

	static Actor buoy(VoyageSession s, String key, Vec3 at) {
		Actor buoy = s.cast(key, "prop:w_buoy", new Where(Where.PLANET, at.add(0.0, -0.35, 0.0), 0.0F));
		buoy.attentive = false;
		buoy.name = "";
		return buoy;
	}

	private static void swims(VoyageSession s, String key, Vec3 at, double restless) {
		Actor buoy = s.actor(key);

		if (buoy != null) {
			double t = s.time() * 0.07;
			// (Run into, it swings on its chain and comes back.)
			double[] pushed = Floats.moored(s, key);
			buoy.x = at.x + Math.sin(t * 0.6) * 0.15 + pushed[0];
			buoy.y = at.y - 0.35 + Math.sin(t) * 0.09 + restless * Math.sin(t * 9.0) * 0.12 - Math.min(0.3, Math.hypot(pushed[0], pushed[1]) * 0.14);
			buoy.z = at.z + Math.cos(t * 0.5) * 0.15 + pushed[1];
			buoy.roll = (float) (Math.sin(t * 0.8) * 7.0 + restless * Math.sin(t * 7.0) * 14.0 + pushed[3]);
			buoy.pitch = (float) (Math.cos(t * 0.7) * 6.0 + pushed[2]);
		}
	}

	// --- Out of the village ----------------------------------------------------------------------------------------------------

	private static void out(VoyageSession s) {
		Sea.Trim trim = Sea.tick(s);
		int age = s.age();
		swims(s, "s1.buoy", FIRST, 0.0);

		if (age == 50) {
			s.bark("bo", "s1.out.1");
		} else if (age == 230) {
			// (Not before the keys of the boat have gone from the screen.)
			s.hint("hint.s1.slow");
		}

		if (!s.has("tmp.s1.dark") && s.pos().x > 574.0) {
			s.set("tmp.s1.dark");
			Sea.looks(s, null, "touch");
			s.after(16, () -> {
				s.set("tmp.boat.dark");
				s.sound("voyage.cloth_flap", s.pos(), 0.9F, 0.8F);
				s.sound("voyage.lamp_out", s.pos(), 0.6F, 0.7F);
				Sea.looks(s, null, "lookout");
			});
			s.after(50, () -> s.bark("bo", "s1.out.2"));
			s.after(110, () -> veils(s));
		}

		veil(s, trim);

		if (s.near(FIRST, 24.0) && !s.has("tmp.s1.there")) {
			s.set("tmp.s1.there");
			Sea.looks(s, FIRST, "point");
			s.after(20, () -> s.bark("bo", "s1.out.4"));
		}
	}

	// --- Rays ------------------------------------------------------------------------------------------------------------------

	/** Three of them that come along as long as it is quiet. */
	private static final class Veils {
		/** 1: right beside the boat, 0: away, below. */
		double trust;
		boolean told;
		boolean scared;
	}

	private static void veils(VoyageSession s) {
		for (int i = 0; i < 3; i++) {
			if (s.actor("s1.veil." + i) == null) {
				Actor ray = s.cast("s1.veil." + i, "ray", new Where(Where.PLANET, s.pos().add(-14.0, -7.0, (i - 1) * 9.0), -90.0F));
				ray.attentive = false;
				ray.name = "";
				ray.scale = i == 1 ? 0.8F : 1.0F;
			}
		}

		s.fresh(Veils.class, Veils::new);
		s.after(60, () -> s.sound("voyage.ray_song", s.pos().add(4.0, 0.0, -6.0), 1.0F, 1.1F));
		s.after(80, () -> s.bark("bo", "s1.out.3"));
	}

	static void veil(VoyageSession s, Sea.Trim trim) {
		if (s.actor("s1.veil.0") == null) {
			return;
		}

		Veils veils = s.data(Veils.class, Veils::new);
		veils.trust = Mth.clamp(veils.trust + (trim.speed > Sea.LOUD ? -0.016 : 0.007), 0.0, 1.0);

		if (veils.trust > 0.95 && !veils.told) {
			veils.told = true;
			s.bark("bo", "s1.out.slow");
			s.sound("voyage.ray_song", s.pos(), 0.9F, 1.25F);
		} else if (veils.trust < 0.1 && veils.told && !veils.scared) {
			veils.scared = true;
			s.bark("bo", "s1.out.fast");
		}

		Vec3 me = s.pos();
		double t = s.time() * 0.045;

		for (int i = 0; i < 3; i++) {
			Actor ray = s.actor("s1.veil." + i);

			if (ray == null) {
				continue;
			}

			double side = (i == 0 ? -1.0 : i == 1 ? 1.0 : -1.6) * (4.2 + (1.0 - veils.trust) * 16.0) + Math.sin(t * 0.7 + i * 2.0) * 1.2;
			double ahead = (i == 2 ? -5.0 : 1.5 + i) + Math.sin(t * 0.5 + i * 1.3) * 3.0;
			double up = Mth.lerp(veils.trust, -5.5, 0.35 + Math.sin(t * 1.3 + i * 2.1) * 0.9);
			Vec3 to = new Vec3(me.x + trim.way.x * ahead - trim.way.z * side, Sea.FOG + up, me.z + trim.way.z * ahead + trim.way.x * side);
			Vec3 step = to.subtract(ray.pos()).scale(0.05);
			double most = 0.5;

			if (step.length() > most) {
				step = step.normalize().scale(most);
			}

			ray.x += step.x;
			ray.y += step.y;
			ray.z += step.z;
			ray.driven = (float) step.length();
			float yaw = step.horizontalDistance() > 0.03 ? (float) Math.toDegrees(Math.atan2(-step.x, step.z)) : ray.yaw;
			ray.yaw += Mth.clamp(Mth.wrapDegrees(yaw - ray.yaw), -3.0F, 3.0F);
			ray.headYaw = ray.yaw;
			ray.pitch = (float) Mth.clamp(-step.y * 160.0, -22.0, 22.0);
		}
	}

	static void unveil(VoyageSession s) {
		for (int i = 0; i < 3; i++) {
			Actor ray = s.actor("s1.veil." + i);

			if (ray != null) {
				String key = ray.key;
				Vec3 at = ray.pos();
				ray.ride(Track.from(at.x, at.y, at.z).to(50, at.x + (i - 1) * 8.0, at.y - 9.0, at.z - 10.0), () -> s.dismiss(key));
			}
		}
	}

	// --- Hauling ---------------------------------------------------------------------------------------------------------------

	/** A net that is being hauled in. */
	private static final class Haul {
		final Vec3 at;
		final int ticks;
		/** How the fog draws at the boat (blocks a tick, every tick). */
		final Vec3 drift;
		double up;
		int told = 5;
		boolean slips;
		boolean on;
		boolean done;

		Haul(Vec3 at, int ticks, Vec3 drift) {
			this.at = at;
			this.ticks = ticks;
			this.drift = drift;
		}
	}

	/** The one that is on now. */
	private static final class Work {
		@Nullable Haul haul;
		/** Whoever goes round below: 0 not yet, 1 comes, 2 is under the boat, 3 gone. */
		int pass;
		int since;
		int passes;
		boolean heard;
	}

	private static void begins(VoyageSession s, Haul haul) {
		boolean heard = s.data(Work.class, Work::new).heard;
		Work work = s.fresh(Work.class, Work::new);
		work.haul = haul;
		work.heard = heard;
		// (Each net comes up for itself.)
		s.unset("tmp.s1.up");
	}

	/**
	 * The fog draws at the boat, slower than one walks; the net it hangs on takes the way off it (by
	 * itself a boat glides for a long time) and never lets it go far.
	 */
	private static void drifts(VoyageSession s, Haul haul, Vec3 me, double off) {
		Sea.Trim trim = Sea.trim(s);
		boolean ends = off > FAR + 2.5;
		Vec3 there = new Vec3(haul.at.x - me.x, 0.0, haul.at.z - me.z).normalize();
		Vec3 way = ends ? there : haul.drift.normalize();
		double into = way.dot(there);

		if (!ends && into > 0.2) {
			// (Past the buoy, not against it: leaning on it the boat would lie still by itself.)
			Vec3 past = way.subtract(there.scale(into));
			way = (past.lengthSqr() > 0.02 ? past.normalize() : new Vec3(-there.z, 0.0, there.x)).scale(0.92).subtract(there.scale(off < 4.6 ? 0.39 : 0.0)).normalize();
		}

		double most = ends ? DRIFT * 2.0 : DRIFT;
		double along = trim.way.dot(way) * trim.speed;
		Vehicles.drag(s, along < most ? way.scale(Math.min(haul.drift.length() * (ends ? 2.0 : 1.0), (most - along) * 0.12)) : Vec3.ZERO, 0.03);
	}

	/** Returns whether the net is up. */
	private static boolean haul(VoyageSession s, Haul haul, boolean held) {
		Vec3 me = s.pos();
		double off = Sea.flat(me, haul.at);
		Actor line = s.actor("s1.line");

		if (haul.done) {
			return true;
		}

		if (!haul.on) {
			if (off > NEAR) {
				return false;
			}

			haul.on = true;
			line = s.cast("s1.line", "line:ride>" + (haul.at == FIRST ? "s1.buoy" : "s1.buoy.2"), new Where(Where.PLANET, me, 0.0F));
			line.attentive = false;
			line.name = "";
			s.sound("voyage.rope_creak", me, 0.8F, 1.0F);
		}

		if (line != null) {
			line.x = me.x;
			line.y = me.y;
			line.z = me.z;
			line.progress = (float) Mth.clamp(0.35 + (off - 3.0) * 0.09 + Math.sin(s.time() * 0.2) * 0.05, 0.0, 1.0);
		}

		drifts(s, haul, me, off);

		if (off < NEAR && !held) {
			haul.up += 1.0 / haul.ticks;
			Sea.looks(s, haul.at, "haul");

			if (haul.slips) {
				haul.slips = false;
				s.bark("bo", "s1.haul.back");
			}

			if (s.every("s1.winch", 46)) {
				s.sound("voyage.winch", me, 0.5F, 0.8F + (float) haul.up * 0.25F);
			}
		} else if (off > FAR) {
			haul.up = Math.max(0.0, haul.up - 0.6 / haul.ticks);
			Sea.looks(s, haul.at, "hawser");

			if (!haul.slips) {
				haul.slips = true;
				s.bark("bo", "s1.haul.off");
				s.sound("voyage.rope_creak", me, 1.0F, 0.7F);
			}
		}

		int left = 4 - (int) (haul.up * 4.4);

		if (left < haul.told && left >= 1) {
			haul.told = left;
			s.bark("bo", "s1.fathom." + left);
		}

		if (haul.up >= 1.0) {
			haul.done = true;
			s.sound("voyage.water_drip", haul.at, 1.0F, 0.7F);
			s.effect("fogpuff", haul.at.add(0.0, 0.4, 0.0), 1.8);
			s.dismiss("s1.line");
			Sea.looks(s, null, "hold");
		}

		return haul.done;
	}

	private static void first(VoyageSession s) {
		Sea.Trim trim = Sea.tick(s);
		Work work = s.data(Work.class, Work::new);
		swims(s, "s1.buoy", FIRST, 0.0);
		veil(s, trim);

		if (work.haul == null || !haul(s, work.haul, false)) {
			return;
		}

		if (!s.has("tmp.s1.up")) {
			s.set("tmp.s1.up");
			Actor bo = s.actor("bo");

			if (bo != null) {
				bo.hold("fish");
			}

			s.after(24, () -> s.bark("bo", "s1.first.2"));
			s.after(100, () -> s.bark("bo", "s1.first.3"));
			s.after(160, () -> s.bark("bo", "s1.first.4"));
			s.after(230, () -> {
				if (s.actor("bo") != null) {
					s.actor("bo").hold("");
				}

				s.next();
			});
		}
	}

	// --- Whoever goes round below ----------------------------------------------------------------------------------------------

	private static void second(VoyageSession s) {
		Sea.Trim trim = Sea.tick(s);
		Work work = s.data(Work.class, Work::new);
		Haul haul = work.haul;
		swims(s, "s1.buoy.2", SECOND, 0.0);
		veil(s, trim);

		if (haul == null) {
			return;
		}

		if (!haul.on && Sea.flat(s.pos(), SECOND) > 26.0) {
			Sea.looks(s, s.age() > 24 && s.age() < 90 ? SECOND : null, s.age() > 24 && s.age() < 90 ? "point" : "lookout");
		}

		boolean up = haul(s, haul, work.pass == 1 || work.pass == 2);
		passes(s, work, haul, trim);

		if (up && work.pass != 1 && work.pass != 2 && !s.has("tmp.s1.up")) {
			s.set("tmp.s1.up");
			unveil(s);
			s.after(30, () -> s.bark("bo", "s1.second.3"));
			s.after(100, () -> s.bark("me", "s1.second.4"));
			s.after(180, () -> s.bark("bo", "s1.second.5"));
			s.after(250, () -> s.bark("me", "s1.second.6"));
			s.after(330, () -> {
				s.set("s1.plate");
				s.next();
			});
		}
	}

	/** Twice while the net comes up. */
	private static void passes(VoyageSession s, Work work, Haul haul, Sea.Trim trim) {
		Vec3 me = s.pos();
		work.since++;

		if (work.pass == 0) {
			if (haul.on && haul.up > (work.passes == 0 ? 0.24 : 0.7) && work.passes < 2) {
				work.pass = 1;
				work.since = 0;
				work.heard = false;
				Sea.looks(s, null, "handsup");
				s.bark("bo", work.passes == 0 ? "s1.second.2" : "s1.second.again");
				s.sound("voyage.singer_deep", me.add(-20.0, -14.0, 14.0), 1.4F, 0.6F);
				s.after(30, () -> s.hint("hint.s1.hands"));
				Vec3 way = work.passes == 0 ? new Vec3(0.82, 0.0, -0.57) : new Vec3(-0.64, 0.0, -0.77);
				Vec3 from = me.subtract(way.scale(62.0));
				Vec3 to = me.add(way.scale(120.0));
				Actor lights = s.cast("s1.below", "fogglow:5FD8E8:7:7", new Where(Where.PLANET, new Vec3(from.x, Sea.FOG - 9.0, from.z), 0.0F));
				lights.attentive = false;
				lights.name = "";
				lights.progress = 0.55F;
				lights.ride(Track.from(from.x, Sea.FOG - 9.0, from.z).to(130, me.x + way.x * 8.0, Sea.FOG - 4.6, me.z + way.z * 8.0).to(150, to.x, Sea.FOG - 11.0, to.z), () -> s.dismiss("s1.below"));
			}

			return;
		}

		if (work.pass == 1 && work.since > 96) {
			work.pass = 2;
			work.since = 0;
			s.sound("voyage.sea_memory", me, 1.2F, 0.6F);
		}

		if (work.pass == 2) {
			// It lifts the boat by a hand's breadth and puts it down again.
			if (work.since < 60 && work.since % 4 == 0) {
				Vehicles.drag(s, new Vec3(0.0, 0.035, 0.0), 0.0);
			}

			if (work.since % 5 == 0 && work.since < 110) {
				s.effect("fogpuff", new Vec3(me.x + (s.random.nextDouble() - 0.5) * 9.0, Sea.FOG - 0.2, me.z + (s.random.nextDouble() - 0.5) * 9.0), 1.6);
			}
		}

		// (The drift is no engine; and whoever had way on gets the time to lose it.)
		if (!work.heard && (work.pass == 2 && trim.speed > 0.2 || work.pass == 1 && work.since > 70 && trim.speed > 0.24)) {
			work.heard = true;
			s.add("s1.heard", 1);
			Vehicles.push(s, new Vec3((s.random.nextDouble() - 0.5) * 0.3, 0.26, 0.22), 0.4);
			s.shake(1.4, 24);
			s.sound("voyage.singer_deep", me, 2.0F, 0.8F);
			s.sound("voyage.house_creak", me, 1.0F, 0.7F);
			haul.up = Math.max(0.0, haul.up - 0.14);
			haul.told = 5;
			s.after(26, () -> s.bark("bo", "s1.second.loud"));
		}

		if (work.pass == 2 && work.since > 130) {
			work.pass = 0;
			work.passes++;
			work.since = 0;
			Sea.looks(s, SECOND, "haul");

			if (!work.heard && work.passes == 1) {
				s.bark("bo", "s1.second.quiet");
			}
		}
	}

	// --- The buoy that travels -------------------------------------------------------------------------------------------------

	private static final class Bell {
		double along;
		int beat;
		int since;
	}

	/** It goes in a wide bow, away from whoever comes. */
	private static final List<Vec3> WAY = List.of(new Vec3(604.0, 0.0, 534.0), new Vec3(588.0, 0.0, 545.0), new Vec3(570.0, 0.0, 541.0), new Vec3(560.0, 0.0, 530.0), new Vec3(574.0, 0.0, 521.0), new Vec3(596.0, 0.0, 524.0));

	static Vec3 on(List<Vec3> way, double along, boolean round) {
		double left = along;
		List<Vec3> points = new ArrayList<>(way);

		if (round) {
			points.add(way.getFirst());
		}

		double all = 0.0;

		for (int i = 1; i < points.size(); i++) {
			all += points.get(i).distanceTo(points.get(i - 1));
		}

		left = round ? left % all : Math.min(left, all - 0.01);

		for (int i = 1; i < points.size(); i++) {
			double piece = points.get(i).distanceTo(points.get(i - 1));

			if (left <= piece) {
				return points.get(i - 1).lerp(points.get(i), left / piece);
			}

			left -= piece;
		}

		return points.getLast();
	}

	private static void bell(VoyageSession s) {
		Sea.Trim trim = Sea.tick(s);
		Bell bell = s.data(Bell.class, Bell::new);
		Vec3 me = s.pos();
		bell.since++;

		if (bell.beat == 0) {
			if (bell.since == 40) {
				Sea.looks(s, THIRD, "lookout");
				s.bark("bo", "s1.bell.1");
			} else if (bell.since == 130) {
				s.bark("bo", "s1.bell.2");
				s.after(40, () -> s.hint("hint.s1.listen"));
				bell.beat = 1;
				bell.since = 0;
			}

			return;
		}

		Vec3 at = on(WAY, bell.along, true).add(0.0, Sea.FOG - 0.3, 0.0);
		double off = Sea.flat(me, at);

		if (s.actor("s1.buoy.3") == null) {
			buoy(s, "s1.buoy.3", at);
		}

		if (bell.beat == 1) {
			swims(s, "s1.buoy.3", at, 0.25);
			bell.along += off < 40.0 ? 0.075 : 0.04;
			boolean loud = trim.speed > Sea.LOUD;

			if (s.every("s1.bell", 44)) {
				float much = (float) Mth.clamp(62.0 / (off + 10.0), 0.5, 3.4) * (loud ? 0.25F : 1.0F);
				s.sound("voyage.bell_extra", at, Math.max(1.0F, much), 1.5F);

				if (!loud && off < 46.0) {
					// It glints a little each time it swings.
					s.effect("glint", at.add(0.0, 0.7, 0.0), 0.8);
				}
			}

			if (trim.loud > 90 && s.every("s1.bell.loud", 320)) {
				s.bark("bo", "s1.bell.loud");
			}

			if (off < 34.0 && !s.has("tmp.s1.seen")) {
				s.set("tmp.s1.seen");
				s.bark("bo", "s1.bell.3");
			}

			Sea.looks(s, off < 34.0 ? at : null, off < 34.0 ? "point" : "listen");

			if (off < 8.5) {
				bell.beat = 2;
				bell.since = 0;
				s.music("none");
				s.sound("voyage.water_drip", at, 1.4F, 0.6F);
				s.sound("voyage.singer_call", at.add(0.0, -6.0, 0.0), 0.9F, 1.7F);
				s.bark("bo", "s1.bell.4");
				Sea.looks(s, at, "hawser");
			}
		} else {
			// Down it goes.
			Actor buoy = s.actor("s1.buoy.3");

			if (buoy != null) {
				buoy.y -= bell.since < 30 ? 0.09 : 0.0;
			}

			if (bell.since == 4 || bell.since == 14) {
				s.effect("fogpuff", at, 2.4);
			}

			if (bell.since == 50) {
				s.next();
			}
		}
	}
}
