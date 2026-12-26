package com.phiro.sabercraft.voyage.quest.m3;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Sight;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.Wildlife;
import com.phiro.sabercraft.voyage.vehicle.Chase;
import com.phiro.sabercraft.voyage.vehicle.Course;

/** Phase 34: somebody on the ridge has a field glass and forgot the sun; and the ride after him. */
public final class Ridge {
	private static final Sight SIGHT = new Sight("tmp.m3.").add("glint", s -> eyes(), 170.0, 7.0, 10, s -> s.set("tmp.caught"));
	/** Those of the herd that crosses the way: where from, where to. */
	private static final double[][] HERD = {{456.0, 611.0, 416.0, 607.0}, {459.0, 606.0, 414.0, 602.0}, {462.0, 612.0, 418.0, 610.0}, {466.0, 607.0, 420.0, 604.0}, {470.0, 610.0, 424.0, 608.0}};

	private Ridge() {
	}

	public static Vec3 eyes() {
		return Where.of("wreck.ridge").at().add(0.0, 0.9, 0.0);
	}

	/** He lies up there. */
	public static void lies(VoyageSession s) {
		Actor hale = s.cast("hale", "wreck.ridge");
		hale.pose = Actor.Pose.KNEEL;
		hale.act("lookout").hold("binoculars");
		hale.attentive = false;
	}

	/** Every other second the sun in his glass, until the player has looked there. */
	public static void flashes(VoyageSession s) {
		if (s.age() % 34 == 10) {
			s.effect("glint", eyes().add(0.4, 0.2, -0.3), 2.2);
		}

		SIGHT.tick(s);
	}

	/** After him. */
	public static void chase(VoyageSession s) {
		Course course = ChaseCourse.get();
		Wildlife.quiet(s, true);
		Actor hale = s.cast("hale", Where.of("chase.m3.0"));
		hale.hold("");
		Chase chase = Vehicles.chase(s, hale, course, () -> s.next());
		chase.throwing(105).geysers("flats.geyser").limit(24.0, 120.0);
		says(chase, course, 1.0, "kestrel", "m3.chase.1");
		says(chase, course, 7.0, "kestrel", "m3.chase.2");
		chase.when(share(course, 11.4), x -> {
			x.radio(Traces.aboard(x) || x.has("m3.tamsin.met") ? "tamsin" : "kestrel", "m3.chase.3");
			herd(x);
		});
		says(chase, course, 18.0, "kestrel", "m3.chase.4");
		says(chase, course, 21.6, "kestrel", "m3.chase.5");
		says(chase, course, 28.0, "kestrel", "m3.chase.6");
	}

	private static void says(Chase chase, Course course, double gate, String who, String key) {
		chase.when(share(course, gate), s -> s.radio(who, key));
	}

	/** How far along the course a gate stands (0..1). */
	private static double share(Course course, double gate) {
		int i = Math.min((int) gate, course.gateAt.length - 2);
		return (course.gateAt[i] + (course.gateAt[i + 1] - course.gateAt[i]) * (gate - i)) / course.length();
	}

	/** Five striders cross in a long line, unhurried until somebody comes. */
	private static void herd(VoyageSession s) {
		for (int i = 0; i < HERD.length; i++) {
			double[] h = HERD[i];
			Where from = ground(h[0], h[1], 90.0);
			Where to = ground(h[2], h[3], 90.0);
			String key = "m3.herd." + i;
			Actor strider = s.cast(key, "strider", from);
			strider.attentive = false;
			strider.scale = i == 2 ? 0.6F : 1.0F;
			s.after(i * 9, () -> s.walk(strider, to, 5.6, null));
		}

		s.after(10, () -> s.sound("voyage.strider_call", ground(HERD[0][0], HERD[0][1], 0.0).at(), 2.0F, 1.0F));
	}

	/** Whoever rides into them is thrown aside, and so are they. */
	public static void riding(VoyageSession s) {
		for (int i = 0; i < HERD.length; i++) {
			Actor strider = s.actor("m3.herd." + i);

			if (strider == null || !Vehicles.riding(s)) {
				continue;
			}

			double near = strider.pos().subtract(s.pos()).horizontalDistance();

			if (near < 1.9 && s.every("m3.bump", 30)) {
				Vec3 off = s.pos().subtract(strider.pos()).multiply(1.0, 0.0, 1.0).normalize();
				Vehicles.push(s, off.scale(0.35).add(0.0, 0.1, 0.0), 0.5);
				strider.react(2, Where.look(Vec3.ZERO, off), s.time());
				s.sound("voyage.strider_call", strider.pos(), 1.4F, 1.3F);
				s.effect("dust", strider.pos(), 1.0);
			}
		}
	}

	/** On the bare ground there. */
	public static Where ground(double x, double z, double yaw) {
		return Where.map(x, com.phiro.sabercraft.planet.OsmaraMap.get().surface((int) Math.floor(x), (int) Math.floor(z)) + 1.0, z, (float) yaw);
	}

	/** (For the film: he runs down the back of the ridge to his speeder.) */
	static void runs(VoyageSession s) {
		Actor hale = s.actor("hale");
		Where back = Where.of("wreck.ridge.back");
		// (It stands as he will ride off.)
		s.cast("m3.speeder", "speeder:7", back.plus(0.0, 0.45, 0.0).facing(Where.look(back.at(), Where.of("chase.m3.1").at()))).attentive = false;

		if (hale != null) {
			hale.hold("").act("");
			hale.pose = Actor.Pose.STAND;
			s.walk(hale, back.step(0.9, 0.0, -0.4), 5.6, null);
		}
	}

	/** (And off.) */
	static void rides(VoyageSession s) {
		Actor hale = s.actor("hale");
		Actor craft = s.actor("m3.speeder");

		if (hale == null || craft == null) {
			return;
		}

		Vec3 from = craft.pos();
		Where one = Where.of("chase.m3.1");
		Where two = Where.of("chase.m3.2");
		hale.stop();
		hale.at(craft.where());
		hale.pose = Actor.Pose.RIDE;
		hale.ride(way(from, one, two), null);
		craft.ride(way(from, one, two), null);
		s.sound("voyage.speeder_boost", from, 2.0F, 1.0F);
		s.effect("dust", from, 2.0);
	}

	private static Track way(Vec3 from, Where one, Where two) {
		return Track.flight(from.x, from.y, from.z).starts().to(30, one.at().x, one.at().y + 0.6, one.at().z).to(24, two.at().x, two.at().y + 0.6, two.at().z).to(26, two.at().x + 4.0, two.at().y + 0.6, two.at().z - 22.0);
	}
}
