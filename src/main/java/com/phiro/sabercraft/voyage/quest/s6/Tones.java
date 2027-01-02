package com.phiro.sabercraft.voyage.quest.s6;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Sight;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: something in the town reports what it sees. It is found by ear (the nearer, and the straighter one looks at it, the faster it beeps), it sits
 * where nobody looks, and it flies on twice. The third time it calls for help.
 */
public final class Tones {
	private static final int CALLS = 900;
	private static final Vec3[] HIDES = {new Vec3(294.55, 87.05, 269.6), new Vec3(295.5, 88.35, 238.5), new Vec3(312.35, 86.05, 293.45)};
	private static final Vec3 BOARD = new Vec3(266.6, 88.9, 233.4);
	/** Where it lands as it flees through the lane. */
	private static final Vec3[] PERCHES = {new Vec3(316.2, 86.0, 290.4), new Vec3(318.4, 86.0, 285.6), new Vec3(308.3, 86.0, 283.9)};
	/** Where those who heard it call come from: down the lane, or round the corner of the house if one looks that way. */
	private static final List<Where> PATROL = List.of(Where.map(306.5, 86.0, 273.0, 0.0F), Where.map(305.4, 86.0, 270.6, 0.0F), Where.map(300.5, 86.0, 271.6, -60.0F), Where.map(298.4, 86.0, 270.6, -60.0F));
	private static final Sight SIGHT = new Sight("s6.d.seen.")
			.add("0", s -> hides(s, 0), 9.0, 0.7, 14, s -> found(s, 0))
			.add("1", s -> hides(s, 1), 12.0, 0.8, 14, s -> found(s, 1))
			.add("2", s -> hides(s, 2), 8.0, 0.8, 14, s -> found(s, 2));

	private static final class Kept {
		int flight = -1;
		int fled;
		int moves;
		Vec3 from = Vec3.ZERO;
		Vec3 to = Vec3.ZERO;
		int since;
		boolean over;
	}

	private Tones() {
	}

	private static Vec3 place(VoyageSession s, int i) {
		return i == 1 && s.done("m8") ? BOARD : HIDES[i];
	}

	private static Vec3 hides(VoyageSession s, int i) {
		return s.count("s6.d.at") == i && s.actor("s6.probe") != null ? place(s, i).add(0.0, 0.3, 0.0) : null;
	}

	private static Actor probe(VoyageSession s, Vec3 at) {
		Actor probe = s.cast("s6.probe", "probe", new Where(Where.PLANET, at, Where.look(at, s.pos()))).named("who.s6.probe");
		probe.scale = 0.42F;
		probe.attentive = false;
		return probe;
	}

	// --- By ear ------------------------------------------------------------------------------------------------------------------------

	public static void listen(VoyageSession s) {
		Kept kept = s.data(Kept.class, Kept::new);
		int i = s.count("s6.d.at");

		if (i > 2 || !s.on(Where.PLANET)) {
			return;
		}

		if (kept.flight >= 0) {
			flies(s, kept);
			return;
		}

		Vec3 at = place(s, i);
		double off = s.pos().distanceTo(at);

		if (off < 60.0 && s.actor("s6.probe") == null) {
			probe(s, at);
		}

		Vec3 to = at.subtract(s.eye());
		double facing = to.normalize().dot(s.player().getViewVector(1.0F));
		int pause = (int) Math.clamp(3.0 + Math.min(off, 70.0) * 0.42 * (1.45 - 0.75 * facing), 3.0, 60.0);

		if (!s.talking() && !s.filming() && off < 260.0 && s.every("s6.beep", pause)) {
			s.sound("voyage.ui_tick", null, 0.42F, off < 10.0 ? 1.9F : 1.6F);
		}

		if (off < 9.0 && !s.has("s6.d.warm." + i)) {
			s.set("s6.d.warm." + i);
			Finds.say(s, "s6.d.warm");
		}

		// (The one who pays is nervous when somebody looks up there.)
		if (i == 1 && !s.done("m8") && off < 9.0 && s.actor("denn") != null && s.near(s.actor("denn").pos(), 16.0) && !s.has("s6.d.nervous")) {
			s.set("s6.d.nervous");
			s.after(50, () -> s.bark("denn", "s6.d.denn"));
		}

		SIGHT.tick(s);
	}

	private static void found(VoyageSession s, int i) {
		Kept kept = s.data(Kept.class, Kept::new);
		Finds.say(s, "s6.d.found." + (i + 1) + (i == 1 && s.done("m8") ? "b" : ""));
		s.sound("voyage.probe_alert", place(s, i), 0.8F, 1.5F);

		if (i == 2) {
			s.after(40, s::next);
			return;
		}

		kept.flight = 0;
	}

	/** Up and away over the roofs; one hears what it had to say here. */
	private static void flies(VoyageSession s, Kept kept) {
		Actor probe = s.actor("s6.probe");
		kept.flight++;
		int i = s.count("s6.d.at");

		if (probe != null && kept.flight > 16) {
			double t = (kept.flight - 16) / 50.0;
			Vec3 to = HIDES[Math.min(2, i + 1)].subtract(place(s, i)).multiply(1.0, 0.0, 1.0).normalize();
			probe.y += 0.10 + t * 0.34;
			probe.x += to.x * t * 0.5;
			probe.z += to.z * t * 0.5;
		}

		if (kept.flight == 66) {
			s.dismiss("s6.probe");
			s.radio("s6.probe", "s6.d.log." + (i + 1));
		}

		if (kept.flight > 80) {
			kept.flight = -1;
			s.count("s6.d.at", i + 1);
		}
	}

	/** Where it is, for whoever has looked for a while. */
	public static Vec3 mark(VoyageSession s) {
		Vec3 at = place(s, Math.min(2, s.count("s6.d.at")));
		return s.age() > 2400 && s.pos().distanceTo(at) > 14.0 ? at.add(0.0, 0.8, 0.0) : null;
	}

	// --- In the lane ----------------------------------------------------------------------------------------------------------------------

	public static void corner(VoyageSession s) {
		Kept kept = s.data(Kept.class, Kept::new);
		kept.flight = -1;
		kept.fled = 0;
		kept.moves = 0;
		kept.over = false;
		kept.since = 0;
		sits(s, kept, HIDES[2]);
		s.after(30, () -> s.radio("s6.probe", "s6.d.calls"));
	}

	private static void sits(VoyageSession s, Kept kept, Vec3 at) {
		Actor probe = Fights.thing(s, "s6.probe", "probe", new Where(Where.PLANET, at, Where.look(at, s.pos())), 9.0F, x -> smashed(x));
		probe.scale = 0.42F;
		probe.named("who.s6.probe");
		kept.from = at;
		s.spot("s6.pull", at.add(0.0, 0.45, 0.0)).text("s6.pull").radius(0.7F).reach(3.4F).hold(22);
	}

	public static void cornered(VoyageSession s) {
		Kept kept = s.data(Kept.class, Kept::new);
		Actor probe = s.actor("s6.probe");

		if (kept.over || probe == null) {
			return;
		}

		kept.since++;

		if (kept.moves > 0) {
			// From one perch to the next, just over one's head.
			double t = 1.0 - --kept.moves / 26.0;
			Vec3 at = kept.from.lerp(kept.to, t).add(0.0, 2.6 * 4.0 * t * (1.0 - t), 0.0);
			probe.at(new Where(Where.PLANET, at, Where.look(kept.from, kept.to)));

			if (kept.moves == 0) {
				sits(s, kept, kept.to);
			}
		} else if (kept.fled < PERCHES.length && s.near(kept.from, 3.0) && kept.since > 24) {
			s.unspot("s6.pull");
			kept.to = PERCHES[kept.fled++];
			kept.moves = 26;
			s.sound("voyage.probe_hum", kept.from, 0.9F, 1.6F);
		}

		if (kept.since % 300 == 280 && kept.since < CALLS) {
			s.radio("s6.probe", "s6.d.calls");
		}

		if (kept.since == CALLS) {
			if (s.done("m8")) {
				Finds.say(s, "s6.d.nobody");
			} else {
				Finds.say(s, "s6.d.called");
				s.after(50, () -> Fights.wave(s, "s6.guard", "storm", 2, PATROL));
			}
		}
	}

	/** The transmitter in one's hand: now it talks. */
	public static void pulled(VoyageSession s) {
		Kept kept = s.data(Kept.class, Kept::new);
		kept.over = true;
		s.unspot("s6.pull");
		Actor probe = s.actor("s6.probe");

		if (probe != null) {
			probe.brain = null;
			probe.safe = true;
			s.effect("electric", probe.pos().add(0.0, 0.5, 0.0), 0.5);
		}

		s.sound("voyage.glass_break", kept.from, 0.4F, 1.6F);
		Finds.say(s, "s6.d.pulled");
		s.after(60, () -> s.talk("s6.probe", s::next));
	}

	private static void smashed(VoyageSession s) {
		Kept kept = s.data(Kept.class, Kept::new);

		if (kept.over) {
			return;
		}

		kept.over = true;
		s.unspot("s6.pull");
		s.set("s6.d.smashed");

		if (s.actor("s6.probe") instanceof Actor probe) {
			// (Struck out of the air as it fled: it falls all the way.)
			double floor = s.ways(Where.PLANET).floor(probe.x, probe.y + 0.2, probe.z, 5.0);

			if (!Double.isNaN(floor)) {
				probe.at(new Where(Where.PLANET, new Vec3(probe.x, floor, probe.z), probe.yaw));
			}
		}

		s.after(20, () -> Finds.say(s, "s6.d.broken"));
		s.after(100, () -> s.radio("s6.probe", "s6.d.last"));
		s.after(190, s::next);
	}

	public static List<Vec3> places() {
		return List.of(HIDES[0], HIDES[1], HIDES[2], BOARD, PERCHES[0], PERCHES[1], PERCHES[2]);
	}
}
