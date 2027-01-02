package com.phiro.sabercraft.voyage.quest.s4;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Ground;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.vehicle.Course;
import com.phiro.sabercraft.voyage.vehicle.Rider;

/** Phase 34: a light that leaves the course at the nineteenth gate, where it goes, and who else comes there. */
public final class Light {
	/** The middle of the ring of boats, the place where one is missing, and the edge one sees it from. */
	static final Vec3 RING = new Vec3(716.5, 53.0, 689.5);
	private static final Vec3 PLACE = new Vec3(726.6, 52.0, 692.2);
	private static final Vec3 LAMP = new Vec3(724.6, 53.0, 692.1);
	private static final Vec3 CANS = new Vec3(723.3, 53.0, 687.6);
	private static final double[] BROW = {700.3, 694.2};
	/** Where there is room on both sides: in the dark nobody sees a rock in time. */
	private static final double[] WAY = {497.5, 735.5, 508, 736.5, 520, 737, 536, 739, 552, 740.5, 564, 741.5, 575, 742.6, 585, 740.5, 593, 736, 606, 733, 620, 734, 632, 737, 646, 737.4, 658, 736.8, 668, 734.7, 678, 732.5, 686.5, 728.6, 693.4, 722.2, 697, 713.5, 697.6, 704, 698, 695.5};
	private static final double[] COMES = {741, 733, 736, 719, 729, 705, 721.5, 698.5};
	private static final String[] LINES = {"s4.l.0", "s4.l.1", "s4.l.2", "s4.l.3", "s4.l.4", "s4.l.5"};
	/** When (share of the way) she says them. */
	private static final double[] WHEN = {0.03, 0.17, 0.33, 0.50, 0.66, 0.77};

	private static final class Kept {
		/** The light, how far along the way it is, how fast it goes (blocks a tick). */
		@Nullable Actor light;
		double along;
		double speed;
		boolean goes;
		boolean down;
		/** Whether the one who came has got off by now. */
		boolean parked;
		@Nullable Rider kesh;
		int looked;
		int lost;
	}

	private Light() {
	}

	/** From the nineteenth gate to the edge over the boats. */
	public static Course way() {
		return Course.through("s4.way", WAY);
	}

	static Where brow(double side, float yaw) {
		double x = BROW[0];
		double z = BROW[1] + side;
		return Where.map(x, Grid.ground(x, z), z, yaw);
	}

	// --- After it ----------------------------------------------------------------------------------------------------------------

	public static void ride(VoyageSession s) {
		Course way = way();
		Actor juna = s.cast("juna", new Where(Where.PLANET, way.at(0.0), way.yaw(0.5)));
		juna.act("").hold("");
		sit(s, way, 0.5);
		Actor craft = s.cast("s4.light", "speeder:light", new Where(Where.PLANET, way.at(8.0), way.yaw(8.0)));
		craft.attentive = false;
		craft.radius = 0.8F;
		craft.height = 1.2F;
		craft.name = "";
		Kept kept = s.data(Kept.class, Kept::new);
		kept.light = craft;
		kept.along = 7.0;
		kept.speed = 0.0;
		glide(kept, way);
		kept.goes = false;
		kept.down = false;
		s.after(50, () -> kept.goes = true);
		s.fade(0, 6, 20, "");
	}

	/** Both on the speeder, so far along the way; without a lamp. */
	private static void sit(VoyageSession s, Course way, double along) {
		Vehicles.speeder(s, Grid.beside(way, along * 2.0, 1.5).facing(way.yaw(along)).plus(0.0, 0.6, 0.0), true);
		Vehicles.with(s, "juna");
		Vehicles.lamp(s, false);
		// (With somebody on the back nobody races: about half a minute to the edge.)
		Vehicles.calm(s, 0.46F);
	}

	/** It is only a light that somebody's ride has left: it runs along the way as it is, over the ground as it is. */
	private static void glide(Kept kept, Course way) {
		Vec3 at = way.at(kept.along);
		double y = 0.0;

		for (int i = -2; i <= 2; i++) {
			Vec3 near = way.at(kept.along + i);
			y += Ground.at(near.x, near.z) / 5.0;
		}

		Vec3 ahead = way.at(kept.along + 2.0);
		Vec3 behind = way.at(kept.along - 2.0);
		double rise = Ground.at(ahead.x, ahead.z) - Ground.at(behind.x, behind.z);
		Actor craft = kept.light;
		float yaw = way.yaw(kept.along);
		craft.x = at.x;
		craft.y = Math.max(y, Ground.at(at.x, at.z) - 0.3) + 0.6;
		craft.z = at.z;
		// (Towards the edge it comes upright and level: that is how it goes down from there.)
		float lean = (float) Math.clamp((way.metres(way.length() - 2.0 - kept.along) - 8.0) / 10.0, 0.0, 1.0);
		craft.roll += (Math.clamp((yaw - craft.yaw) * 5.0F, -16.0F, 16.0F) * lean - craft.roll) * 0.2F;
		craft.yaw = yaw;
		craft.headYaw = yaw;
		craft.pitch += ((float) -Math.toDegrees(Math.atan2(rise, 8.0)) * 0.7F * lean - craft.pitch) * 0.2F;
		craft.progress = (float) Math.min(1.0, kept.speed / 1.2);
		craft.moved = (float) kept.speed;
	}

	/** It rides ahead, never far, and waits if it has to. */
	public static void follow(VoyageSession s) {
		Kept kept = s.data(Kept.class, Kept::new);

		if (kept.light == null) {
			return;
		}

		Course way = way();
		Vec3 me = s.pos();
		double mine = 0.0;
		double best = Double.MAX_VALUE;

		for (int i = 0; i <= way.length(); i++) {
			double far = way.line[i].distanceToSqr(me);

			if (far < best) {
				best = far;
				mine = i;
			}
		}

		for (int i = 0; i < LINES.length; i++) {
			if (mine > WHEN[i] * way.length() && !s.has("tmp." + LINES[i])) {
				s.set("tmp." + LINES[i]);
				s.bark("juna", LINES[i]);
				break;
			}
		}

		if (!kept.goes) {
			return;
		}

		// Far off the way (down in the canyon, up in the hills): back to where they left it.
		kept.lost = best > 1300.0 && !s.has("tmp.s4.halt") ? kept.lost + 1 : 0;

		if (kept.lost == 80) {
			double back = Math.max(0.5, mine - 2.0);
			s.fade(8, 8, 16, "");
			s.after(9, () -> sit(s, way, back));
		}

		if (kept.down) {
			return;
		}

		double lead = way.metres(kept.along - mine);
		double want = lead > 62.0 ? 0.0 : Math.clamp(0.46 + (24.0 - lead) * 0.016, 0.1, 0.95);
		kept.speed += (want - kept.speed) * 0.07;
		kept.along += kept.speed / way.metres(1.0);
		glide(kept, way);

		if (lead > 62.0 && best < 3600.0 && s.every("s4.l.far", 500)) {
			s.bark("juna", "s4.l.far");
		}

		if (kept.along >= way.length() - 2.0) {
			// Down the slope and into the ring, to the one place that is free. There it stands.
			kept.down = true;
			Actor craft = kept.light;
			craft.progress = 0.2F;
			craft.ride(Track.flight(craft.x, craft.y, craft.z).heading(craft.yaw, kept.speed).stops().to(26, 701.2, 62.8, 690.4).to(28, 711.0, 55.6, 689.0).to(30, 719.0, 53.6, 690.6).to(30, 723.2, 53.6, 691.6).level(), null);
		}
	}

	public static boolean arrived(VoyageSession s) {
		return s.data(Kept.class, Kept::new).down && s.near(new Vec3(BROW[0], s.pos().y, BROW[1]), 12.0);
	}

	// --- Down there ----------------------------------------------------------------------------------------------------------------

	public static Where edge() {
		return brow(1.6, -84.0F);
	}

	public static void boats(VoyageSession s) {
		Kept kept = s.data(Kept.class, Kept::new);
		kept.light = null;
		kept.kesh = null;
		s.cast("juna", brow(-1.6, -100.0F)).act("").hold("");

		if (!s.has("s4.truth")) {
			Actor light = s.cast("s4.light", "speeder:light", Where.map(723.2, 53.6, 691.6, -75.0F));
			light.attentive = false;
			light.radius = 0.8F;
			light.height = 1.2F;
			light.name = "";
			look(s, "place", PLACE);
			look(s, "lamp", LAMP);
			look(s, "can", CANS);
		}

		for (int i = 0; i < 3; i++) {
			Actor cans = s.cast("s4.cans." + i, "prop:canisters:" + i, Where.map(CANS.x + i * 0.75 - 0.3, Grid.ground(CANS.x, CANS.z), CANS.z - i * 0.4, 40.0F * i));
			cans.attentive = false;
			cans.name = "";
		}
	}

	private static void look(VoyageSession s, String what, Vec3 at) {
		String flag = "s4.saw." + what;

		if (s.has(flag)) {
			return;
		}

		s.spot("s4.look." + what, new Vec3(at.x, Grid.ground(at.x, at.z) + 0.7, at.z)).text("s4.look").radius(0.85F).hold(8).then(x -> {
			x.unspot("s4.look." + what);
			x.set(flag);
			x.count("tmp.s4.words", 0);
			Finds.say(x, "s4.look." + what);

			if (!what.equals("lamp")) {
				x.after(100, () -> Finds.say(x, "s4.look." + what + (what.equals("place") ? "2" : "s")));
			}
		});
	}

	private static boolean all(VoyageSession s) {
		return s.has("s4.saw.place") && s.has("s4.saw.lamp") && s.has("s4.saw.can");
	}

	public static void tick(VoyageSession s) {
		Kept kept = s.data(Kept.class, Kept::new);
		Actor light = s.actor("s4.light");

		// It goes out when somebody stands where he stood.
		if (light != null && s.pos().distanceTo(light.pos()) < 5.0) {
			s.sound("voyage.lamp_out", light.pos(), 0.7F, 0.8F);
			s.effect("glow", light.pos().add(0.0, 1.0, 0.0), 1.4);
			s.remove(light);
		}

		if (kept.kesh == null) {
			if (all(s) && !s.has("s4.truth") && !s.has("tmp.s4.comes")) {
				s.set("tmp.s4.comes");
				s.after(190, () -> comes(s));
			}

			return;
		}

		if (!kept.kesh.finished) {
			kept.kesh.tick(s, List.of(), s.pos());

			if (kept.kesh.finished) {
				s.after(24, () -> down(s));
			}
		} else if (!kept.parked && kept.kesh.body.speed() > 0.02) {
			kept.kesh.tick(s, List.of(), null);
		}
	}

	/** Somebody rides along the shore without a lamp. */
	private static void comes(VoyageSession s) {
		Kept kept = s.data(Kept.class, Kept::new);
		Course course = Course.through("s4.comes", COMES);
		Where start = new Where(Where.PLANET, course.at(0.0), course.yaw(0.5));
		Actor craft = s.cast("s4.craft.kesh", "speeder:1", start);
		craft.attentive = false;
		craft.state = 1;
		Actor kesh = s.cast("kesh", start);
		kesh.act("").hold("");
		kept.kesh = new Rider(course, craft, kesh, 0.3, 0.0);
		kept.kesh.pace = 0.62;
		kept.kesh.place(s);
		Finds.say(s, "s4.comes");
	}

	private static void down(VoyageSession s) {
		Actor kesh = s.actor("kesh");

		if (kesh == null) {
			return;
		}

		if (s.actor("s4.craft.kesh") instanceof Actor craft) {
			// (Without a hand on it, it settles on the ground.)
			s.data(Kept.class, Kept::new).parked = true;
			craft.ride(Track.from(craft.x, craft.y, craft.z).to(24, craft.x, Grid.ground(craft.x, craft.z), craft.z).level(), null);
		}

		Where beside = new Where(Where.PLANET, new Vec3(kesh.x + 1.3, Grid.ground(kesh.x + 1.3, kesh.z), kesh.z), 180.0F);
		kesh.at(beside);
		kesh.pose(Actor.Pose.STAND).hold("lantern");
		s.sound("voyage.cloth_flap", kesh.pos(), 0.6F, 1.0F);
		s.walk(kesh, Where.map(723.3, Grid.ground(723.3, 693.6), 693.6, -130.0F), 1.5, () -> {
			kesh.act("light");
			s.after(20, () -> s.talk("s4.kesh", () -> said(s), "kesh"));
		});
	}

	/** What comes of it: he goes up himself, or one goes, or she has long heard it. */
	private static void said(VoyageSession s) {
		if (s.has("s4.by.kesh")) {
			s.film("s4.walks", x -> x.go("s4", "board"));
		} else if (s.has("s4.by.me")) {
			Actor kesh = s.actor("kesh");

			if (kesh != null) {
				kesh.act("sit_floor");
			}

			s.next("s4", "boats");
		} else {
			Actor juna = s.cast("juna", Where.map(717.4, Grid.ground(717.4, 690.6), 690.6, -80.0F));
			juna.act("crossed");
			s.talk("s4.heard", () -> s.go("s4", "board"), "juna", "kesh");
		}
	}

	/** Where the one who talks and the others stand while the stage in which she is told goes on. */
	public static void waits(VoyageSession s) {
		s.cast("juna", brow(-1.6, -100.0F)).act("").hold("");
		Actor kesh = s.cast("kesh", Where.map(719.8, Grid.ground(719.8, 694.8), 694.8, 40.0F));
		kesh.act("sit_floor").hold("");
		Actor craft = s.cast("s4.craft.kesh", "speeder:1", Where.map(721.5, Grid.ground(721.5, 698.5), 698.5, 140.0F));
		craft.attentive = false;
	}
}
