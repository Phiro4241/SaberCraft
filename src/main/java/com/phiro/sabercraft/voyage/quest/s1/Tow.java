package com.phiro.sabercraft.voyage.quest.s1;

import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: something hangs in the old net, and the boat hangs on it. It pulls, and one has to
 * follow; it rests, and one closes in while the line comes aboard. A line that is taut for too long
 * goes: then one has to come close enough for another.
 */
final class Tow {
	private static final List<Vec3> WAY = List.of(new Vec3(590.0, 0.0, 536.0), new Vec3(612.0, 0.0, 534.0), new Vec3(638.0, 0.0, 522.0), new Vec3(650.0, 0.0, 498.0), new Vec3(642.0, 0.0, 470.0), new Vec3(618.0, 0.0, 456.0), new Vec3(594.0, 0.0, 464.0),
			new Vec3(588.0, 0.0, 484.0), new Vec3(604.0, 0.0, 500.0), new Vec3(602.0, 0.0, 518.0), new Vec3(586.0, 0.0, 520.0), new Vec3(573.0, 0.0, 506.0));
	private static final double ALL = length();
	private static final double RUN = 0.36;
	private static final double REST = 0.07;
	/** From here on the line is taut, and there it screams. */
	private static final double TAUT = 9.0;
	private static final double SCREAMS = 15.5;

	private static final class Line {
		double along;
		double pace;
		/** 0 slack .. 1 it goes. */
		double strain;
		boolean gone;
		boolean runs;
		int until;
		int turn;
		int since;
		int snaps;
		int hit;
		double side;
	}

	private Tow() {
	}

	private static double length() {
		double all = 0.0;

		for (int i = 1; i < WAY.size(); i++) {
			all += WAY.get(i).distanceTo(WAY.get(i - 1));
		}

		return all;
	}

	static void stages(Quest quest) {
		Night.night(quest.stage("tow").at(s -> Sea.on(583.0, 531.0, -60.0F)).goal(s -> s.actor("s1.calf") == null ? null : s.actor("s1.calf").pos()))
				.music("music.voyage_creatures")
				.enter(Tow::enter)
				.tick(Tow::tick);
	}

	private static void enter(VoyageSession s) {
		Sea.aboard(s, Sea.on(583.0, 531.0, -60.0F), true);
		s.dismiss("s1.buoy.3");
		Line line = s.data(Line.class, Line::new);
		// (The bow it makes begins where the boat is.)
		line.along = 0.0;
		Vec3 at = s.pos().add(Sea.trim(s).way.scale(9.0));
		Actor calf = s.cast("s1.calf", "calf", new Where(Where.PLANET, new Vec3(at.x, Sea.FOG - 2.6, at.z), -80.0F));
		calf.attentive = false;
		calf.name = "";
		calf.state = 1;
		calf.act("thrash");
		rope(s);
		line.until = s.time() + 100;
		s.after(18, () -> s.bark("bo", "s1.tow.1"));
		s.after(60, () -> s.hint("hint.s1.tow"));
	}

	private static void rope(VoyageSession s) {
		Actor rope = s.cast("s1.line", "line:ride>s1.calf", new Where(Where.PLANET, s.pos(), 0.0F));
		rope.attentive = false;
		rope.name = "";
		s.sound("voyage.rope_creak", s.pos(), 1.0F, 0.9F);
	}

	private static void tick(VoyageSession s) {
		Sea.Trim trim = Sea.tick(s);
		Line line = s.data(Line.class, Line::new);
		Actor calf = s.actor("s1.calf");

		if (calf == null) {
			return;
		}

		line.since++;
		Vec3 me = s.pos();
		double off = Sea.flat(me, calf.pos());
		moods(s, line, calf, off);
		swims(s, line, calf, off);
		behind(s, line, me);

		if (line.gone) {
			again(s, line, calf, off);
			return;
		}

		// The boat hangs on it.
		Vec3 pull = calf.pos().subtract(me);
		pull = new Vec3(pull.x, 0.0, pull.z).normalize();
		double taut = Mth.clamp((off - TAUT) / (SCREAMS - TAUT), 0.0, 1.4);

		if (taut > 0.0) {
			Vehicles.drag(s, pull.scale(0.0125 * taut + 0.002), 0.0);
		}

		line.strain = Mth.clamp(line.strain + (off > SCREAMS ? 0.013 + (off - SCREAMS) * 0.004 : -0.012), 0.0, 1.0);
		Actor rope = s.actor("s1.line");

		if (rope != null) {
			rope.x = me.x;
			rope.y = me.y;
			rope.z = me.z;
			rope.progress = (float) Mth.clamp(off / SCREAMS * 0.62 + line.strain * 0.4, 0.0, 1.0);
		}

		if (line.strain > 0.25 && s.every("s1.creak", 22)) {
			s.sound("voyage.rope_creak", me, 1.0F, 0.9F + (float) line.strain * 0.7F);
		}

		if (line.strain > 0.45 && s.every("s1.taut", 170)) {
			s.bark("bo", "s1.tow.taut");
		}

		if (line.strain >= 1.0) {
			line.gone = true;
			line.snaps++;
			s.add("s1.snaps", 1);
			s.dismiss("s1.line");
			s.sound("voyage.string_snap", me, 1.4F, 0.6F);
			s.shake(1.0, 12);
			Vehicles.push(s, pull.scale(-0.12), 0.2);
			s.after(10, () -> s.bark("bo", "s1.tow.snap"));
			s.after(70, () -> s.bark("bo", "s1.tow.snap.2"));
		}

		// Too close: it hits out.
		if (off < 4.2 && s.time() > line.hit) {
			line.hit = s.time() + 90;
			calf.act("thrash");
			s.sound("voyage.crab_slam", calf.pos(), 0.7F, 1.4F);
			s.effect("fogpuff", calf.pos(), 2.6);
			Vehicles.push(s, pull.scale(-0.3).add(0.0, 0.16, 0.0), 0.5);
			s.bark("bo", "s1.tow.close");
		}

		Sea.looks(s, calf.pos(), line.runs ? "hawser" : off < TAUT + 1.0 ? "haul" : "hawser");

		if (line.along >= ALL - 1.0) {
			s.next();
		}
	}

	/** It runs, it rests; Bo sees it coming. */
	private static void moods(VoyageSession s, Line line, Actor calf, double off) {
		if (s.time() < line.until || line.gone) {
			return;
		}

		line.runs = !line.runs;
		line.until = s.time() + (line.runs ? 190 : 150);

		if (line.runs) {
			line.turn++;
			calf.act("dive");
			s.sound("voyage.singer_call", calf.pos(), 1.6F, 1.55F + 0.1F * (line.turn % 3));
			s.bark("bo", "s1.tow.run." + Math.min(3, line.turn));
		} else {
			calf.act("thrash");
			s.bark("bo", "s1.tow.rest." + Math.min(3, Math.max(1, line.turn)));
			s.after(50, () -> {
				if (s.actor("s1.calf") != null) {
					s.actor("s1.calf").act("sing");
				}
			});
		}
	}

	private static void swims(VoyageSession s, Line line, Actor calf, double off) {
		// (A rope that hangs slack gives way: it goes on only as fast as the boat comes after.)
		double wanted = line.gone ? 0.0 : line.runs ? off > SCREAMS + 5.0 ? 0.12 : RUN : REST;
		line.pace += Mth.clamp(wanted - line.pace, -0.012, 0.012);
		line.along = Math.min(ALL, line.along + line.pace);
		Vec3 on = Night.on(WAY, line.along, false);
		Vec3 to = Night.on(WAY, line.along + 3.0, false);
		double t = s.time() * 0.06;
		Vec3 at = new Vec3(on.x + Math.sin(t) * 1.1, Sea.FOG - (line.runs ? 1.25 : 0.95) + Math.sin(t * 1.6) * 0.35, on.z + Math.cos(t * 0.8) * 1.1);
		Vec3 step = at.subtract(calf.pos());

		if (step.length() > 0.62) {
			// (From where it was as the stage began it comes onto its way.)
			step = step.normalize().scale(0.62);
		}

		calf.x += step.x;
		calf.y += step.y;
		calf.z += step.z;
		calf.driven = (float) Math.max(0.05, step.horizontalDistance());
		float yaw = Where.look(on, to.distanceTo(on) < 0.2 ? on.add(to.subtract(Night.on(WAY, line.along - 3.0, false))) : to);
		calf.yaw += Mth.clamp(Mth.wrapDegrees(yaw - calf.yaw), -3.2F, 3.2F);
		calf.headYaw = calf.yaw;
		calf.pitch = (float) Mth.clamp(-step.y * 60.0, -18.0, 18.0);

		if (line.pace > 0.2 && line.since % 6 == 0) {
			s.effect("fogpuff", calf.pos().add((s.random.nextDouble() - 0.5) * 2.0, 1.1, (s.random.nextDouble() - 0.5) * 2.0), 1.3);
		}
	}

	/** Torn: it waits, exhausted, till somebody is near enough to throw. */
	private static void again(VoyageSession s, Line line, Actor calf, double off) {
		Sea.looks(s, calf.pos(), "point");

		if (off < 8.0) {
			line.gone = false;
			line.strain = 0.0;
			line.runs = false;
			line.until = s.time() + 110;
			calf.act("sing");
			rope(s);
			s.bark("bo", "s1.tow.1");
		}
	}

	/** What follows them, a little way off: lights, once a back. */
	private static void behind(VoyageSession s, Line line, Vec3 me) {
		Actor lights = s.actor("s1.below");
		Vec3 way = Sea.trim(s).way;

		if (line.along > ALL * 0.28 && lights == null) {
			Vec3 at = me.subtract(way.scale(58.0));
			lights = s.cast("s1.below", "fogglow:5FD8E8:7:7", new Where(Where.PLANET, new Vec3(at.x, Sea.FOG - 8.0, at.z), 0.0F));
			lights.attentive = false;
			lights.name = "";
			lights.progress = 0.0F;
			s.sound("voyage.singer_call", at, 3.0F, 0.72F);
			s.after(60, () -> s.bark("bo", "s1.tow.behind"));
		}

		if (lights != null) {
			Vec3 to = me.subtract(way.scale(32.0));
			Vec3 step = new Vec3(to.x - lights.x, 0.0, to.z - lights.z).scale(0.02);
			lights.x += step.x;
			lights.z += step.z;
			lights.y = Sea.FOG - 4.4 + Math.sin(s.time() * 0.03) * 1.6;
			lights.progress = Math.min(0.6F, lights.progress + 0.006F);
			lights.yaw = Where.look(lights.pos(), me);

			if (line.since % 260 == 0) {
				s.sound("voyage.singer_call", lights.pos(), 2.4F, 0.72F);
			}

			if (line.since % 9 == 0) {
				s.effect("fogpuff", new Vec3(lights.x, Sea.FOG - 0.1, lights.z), 2.8);
			}
		}

		if (line.along > ALL - 26.0 && !s.has("tmp.s1.last")) {
			s.set("tmp.s1.last");
			s.bark("bo", "s1.tow.bank");
		}
	}
}
