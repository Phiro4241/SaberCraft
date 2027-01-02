package com.phiro.sabercraft.voyage.quest.m4;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Brain;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Ground;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: away from the fort: down the road under fire, over the heath by night, a stop at the edge of the fog. */
public final class Home {
	/** Where the speeders stand, on the road. */
	private static final double[] ROAD = {335.0, 142.5, 62.0};
	/** Round the outside, off the road: x, z. */
	private static final double[][] WAY = {{304.0, 118.0}, {262.0, 96.0}, {238.0, 128.0}, {258.0, 176.0}, {294.0, 190.0}, {320.0, 186.0}};
	/** The edge over the basin, looking out: the fort on its cliff to the left, the fog below. */
	private static final double[] EDGE = {339.9, 181.48, -108.0};
	/** What Elin says on the way (after so many legs). */
	private static final List<String> SAYS = List.of("m4.ride.fort", "m4.ride.1", "m4.ride.2", "m4.ride.3", "m4.ride.4");

	private Home() {
	}

	static Where ground(double x, double z, double yaw) {
		return Where.map(x, Ground.at(x, z), z, (float) yaw);
	}

	public static Where road() {
		return ground(ROAD[0], ROAD[1], ROAD[2]);
	}

	public static Where edge() {
		return ground(EDGE[0], EDGE[1], EDGE[2]);
	}

	public static void init() {
		Hooks.on("m4.hale.sits", s -> {
			Actor hale = s.actor("hale");
			Actor kestrel = s.actor("kestrel");

			if (hale != null && kestrel != null) {
				Companions.leave(s, "hale");
				hale.stop();
				Where beside = kestrel.where().step(0.9, 0.0, -0.58);

				// (He limps up to it first.)
				if (hale.distance(beside.at()) > 1.6) {
					s.walk(hale, ground(beside.at().x, beside.at().z, beside.yaw()), 2.6, () -> {
						sits(s);

						if (s.has("tmp.goes")) {
							goes(s);
						}
					});
				} else {
					sits(s);
				}
			}
		});
		Hooks.on("m4.kestrel.goes", s -> {
			Actor hale = s.actor("hale");

			if (hale != null && hale.pose != Actor.Pose.RIDE && hale.walking()) {
				// (Whoever has clicked the words away is faster than a man who limps: she waits for him.)
				s.set("tmp.goes");
			} else {
				goes(s);
			}
		});
	}

	/** Off they go, both on her speeder. */
	private static void goes(VoyageSession s) {
		sits(s);

		for (String key : List.of("m4.speeder.kestrel", "kestrel", "hale")) {
			Actor actor = s.actor(key);

			if (actor != null) {
				Vec3 at = actor.pos();
				// (It stands: it gathers speed first.)
				Track track = Track.from(at.x, at.y, at.z).rest(1);

				for (double[] leg : new double[][] {{26.0, 310.0, 152.0}, {30.0, 270.0, 168.0}, {30.0, 230.0, 190.0}}) {
					Where to = ground(leg[1], leg[2], 0.0);
					track.to((int) leg[0], to.at().x, to.at().y + 0.4, to.at().z);
				}

				actor.ride(track, () -> s.dismiss(key));
			}
		}

		s.sound("voyage.speeder_boost", s.pos(), 1.0F, 1.0F);
	}

	/** Behind her on the speeder. */
	private static void sits(VoyageSession s) {
		Actor hale = s.actor("hale");
		Actor kestrel = s.actor("kestrel");

		if (hale != null && kestrel != null && hale.pose != Actor.Pose.RIDE) {
			hale.stop();
			hale.at(behind(kestrel.where()));
			hale.pose = Actor.Pose.RIDE;
			hale.act("");
		}
	}

	private static Where behind(Where on) {
		return on.step(0.0, 0.0, -0.58);
	}

	/** Kestrel on somebody's speeder, the player's own beside it. */
	public static void speeders(VoyageSession s, boolean kestrel) {
		Where road = road();
		Vehicles.park(s, road);

		if (kestrel) {
			Where there = ground(ROAD[0] - 1.0, ROAD[1] - 3.4, ROAD[2]).plus(0.0, 0.45, 0.0);
			s.cast("m4.speeder.kestrel", "speeder:3", there);
			s.cast("kestrel", there).pose(Actor.Pose.RIDE);
		}
	}

	/** Out of the gate, with one who limps and one who counts. */
	public static void run(VoyageSession s) {
		s.showNow("fort.alarm", true);
		speeders(s, true);
		// (Where the film before has left them.)
		s.cast("hale", Where.map(380.4, 106.0, 113.4, 60.0F)).act("kneelhurt");
		Companions.follow(s, "hale");
		Companions.fights(s, "hale", false);
		Companions.mustLive(s, "hale", "fail.m4.hale");
		s.cast("elin", Where.map(379.7, 106.0, 112.6, 60.0F));
		Companions.follow(s, "elin");
		Companions.fights(s, "elin", false);
		Fights.attack(Garrison.man(s, "h.wall.1", "storm", "hunt", "fort.wall.3"));
		Fights.attack(Garrison.man(s, "h.wall.2", "storm", "hunt", "fort.wall.4"));
		boolean droids = !s.has("m4.shed");
		s.after(120, () -> {
			Fights.wave(s, "hunt2", "storm", (s.has("m4.stew") ? 2 : 3) - (droids ? 1 : 0), "fort.crane", "fort.patrol.c.2");

			// (What sleeps in the shed comes along, if nobody has bolted it.)
			if (droids) {
				Fights.attack(Garrison.man(s, "h.probe", "probe", "hunt", "fort.crane"));
				s.after(30, () -> s.bark("elin", "m4.run.probe"));
			} else {
				s.after(100, () -> s.radio("kestrel", "m4.run.shed"));
			}
		});

		if (s.has("ch1.opt.prisoner") || s.has("c2.tamsin")) {
			s.after(60, () -> s.radio("tamsin", "m4.run.tamsin"));
		} else {
			s.after(60, () -> s.radio("kestrel", "m4.run.kestrel"));
		}

		s.after(20, () -> s.bark("hale", "m4.run.1"));
		s.after(170, () -> s.bark("hale", "m4.run.2"));
		s.after(240, () -> s.bark("elin", "m4.run.3"));
	}

	/** Somebody up on the wreck has a rifle: from time to time one of them thinks better of it. */
	public static void running(VoyageSession s) {
		if (s.age() > 100 && (s.has("ch1.opt.prisoner") || s.has("c2.tamsin")) && s.every("m4.shot", 110)) {
			for (Actor actor : List.copyOf(s.actors())) {
				if (actor.side == Actor.Side.ENEMY && !actor.down() && actor.distance(s.pos()) < 40.0) {
					s.sound("voyage.wood_break", actor.pos(), 1.0F, 1.6F);
					s.effect("sparks", actor.pos().add(0.0, 1.2, 0.0), 0.8);
					actor.react(3, actor.yaw, s.time());
					Fights.hit(s, actor, new Brain.Hit(Brain.Kind.BOLT, 9.0F, actor.pos().add(-20.0, 24.0, -10.0), true));
					break;
				}
			}
		}

		if (s.near(road().at(), 26.0) && s.every("m4.here", 100000)) {
			s.bark("kestrel", "m4.run.4");
		}
	}

	// --- Over the heath ------------------------------------------------------------------------------------------

	public static void ride(VoyageSession s) {
		Where road = road();
		s.cast("elin", road);
		Vehicles.speeder(s, road, true);
		Vehicles.with(s, "elin");
		boolean saved = s.has("c2.hale.saved");
		s.after(40, () -> s.radio("kestrel", "m4.ride.k.road"));
		s.after(170, () -> s.radio("kestrel", saved ? "m4.ride.k.saved" : "m4.ride.k.left"));
		s.after(290, () -> s.radio("kestrel", saved ? "m4.ride.k.saved.2" : "m4.ride.k.left.2"));
		// They come to fetch somebody who is not there any more.
		Actor shuttle = s.cast("m4.shuttle", "shuttle", Where.map(180.0, 170.0, 40.0, -80.0F));
		shuttle.state = 2;
		shuttle.ride(Track.flight(180.0, 172.0, 40.0).to(140, 290.0, 158.0, 84.0).to(125, 390.0, 147.0, 122.0).to(90, 432.5, 142.0, 136.6).stops().lift(320, 410, -14.0), null);

		for (int i = 0; i < 2; i++) {
			String key = "m4.tie." + i;
			Actor tie = s.cast(key, "tie", Where.map(150.0, 176.0, 30.0 + i * 26.0, -80.0F));
			tie.ride(Track.flight(150.0, 178.0, 30.0 + i * 26.0).to(110, 290.0, 166.0, 70.0 + i * 26.0).to(110, 440.0, 160.0, 116.0 + i * 30.0).to(140, 620.0, 190.0, 160.0 + i * 40.0), () -> s.dismiss(key));
		}

		s.after(60, () -> s.sound("voyage.tie_pass", s.pos().add(0.0, 30.0, -20.0), 2.0F, 1.0F));
	}

	public static Vec3 next(VoyageSession s) {
		int leg = s.count("tmp.leg");
		return leg >= WAY.length ? edge().at() : ground(WAY[leg][0], WAY[leg][1], 0.0).at();
	}

	public static void riding(VoyageSession s) {
		int leg = s.count("tmp.leg");
		Vec3 to = next(s);
		double off = to.subtract(s.pos()).horizontalDistance();

		if (leg < WAY.length) {
			if (off < 20.0) {
				s.add("tmp.leg", 1);

				if (leg < SAYS.size()) {
					s.bark("elin", SAYS.get(leg));
				}
			}
		} else if (off < 18.0 && !s.has("tmp.there")) {
			s.set("tmp.there");
			s.fade(9, 8, 16, "");
			s.after(10, () -> s.go("m4", "halt"));
		}
	}

	// --- The edge ------------------------------------------------------------------------------------------------

	/** Both sit there, legs over the edge; the fort burns behind the bay. */
	public static void sit(VoyageSession s) {
		Where edge = edge();
		Vehicles.off(s);
		Vehicles.park(s, ground(EDGE[0] - 6.0, EDGE[1] + 2.5, 130.0));
		s.tp(edge);
		s.set("tmp.sits");
		// (Whoever sits there sits half a block over the floor of a chair.)
		s.cast("elin", edge.step(-0.85, -0.5, -0.16)).pose(Actor.Pose.SIT);

		for (int i = 0; i < 6; i++) {
			double x = 372.0 + i * 11.0;
			double z = 158.0 + (i * 37) % 60;
			Actor ray = s.cast("m4.ray." + i, "ray", Where.map(x, 66.0 + (i * 7) % 9, z, i * 50.0F));
			ray.scale = 1.0F + (i % 3) * 0.35F;
			Track track = Track.from(ray.x, ray.y, ray.z);

			for (int k = 1; k <= 9; k++) {
				track.to(200, x + Math.sin(k * 0.7 + i) * 26.0, 66.0 + (i * 7 + k * 3) % 9, z + k * 11.0 - 40.0);
			}

			ray.ride(track, null);
		}
	}
}
