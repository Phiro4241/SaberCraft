package com.phiro.sabercraft.voyage.quest.s3;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Side;

/**
 * Phase 34: the fifth memory, damaged and all there: the last one is carried aboard, and the ramp has
 * to be shut. He stops halfway by himself; a hand beside his gets it done.
 */
final class Ramp {
	private static final Where AT = Where.map(341.4, Memory.F, 362.6, -90.0F);
	private static final Vec3 DOOR = new Vec3(352.4, Memory.F, 362.4);
	private static final Vec3 LEVER = new Vec3(350.9, Memory.F, 359.9);
	/** To the right of the way, so that what she says does not lie over what he writes. */
	private static final Vec3 WOMAN = new Vec3(344.4, Memory.F, 363.8);
	private static final Vec3 SMALL = new Vec3(343.96, Memory.F, 363.62);
	private static final Vec3 BOY = new Vec3(349.7, Memory.F, 359.3);
	private static final double FOG = 84.7;
	/** Whoever sits on the benches in there (their tops are 0.84 up) is there. */
	private static final double BENCH = 0.34;
	/** How often the lever goes down: at the second he stops. */
	private static final int STROKES = 5;
	private static final int WALLS = 8;

	private static final class Night {
		boolean carries;
		/** Where the small one was before the arms had it, or before it was let go. */
		Vec3 from = SMALL;
		/** How long it has been on its way into the arms, or out of them. */
		int held;
		boolean sits;
		int strokes;
		float shut;
		boolean waits;
		boolean gone;
		boolean home;
		int alone;
	}

	private Ramp() {
	}

	static void stage(Quest quest) {
		Memory.stage(quest, "ramp", 5, 22.8, AT).weather(0.0F).music("none")
				.enter(s -> {
					s.fogAt(FOG);
					s.tideNow();
					s.fresh(Night.class, Night::new);
					Actor door = s.cast("s3.door", "hatch", new Where(Where.PLANET, DOOR, 90.0F));
					door.attentive = false;
					door.name = "";
					door.progress = 1.0F;
					Actor lever = s.cast("s3.lever", "prop:fort_lever", new Where(Where.PLANET, LEVER, 90.0F));
					lever.attentive = false;
					lever.name = "";
					// (Its belly is only drawn; one does not walk through it, and out behind it over the edge.)
					for (int i = 0; i < WALLS; i++) {
						Actor wall = s.cast("s3.wall." + i, "thing:wall", new Where(Where.PLANET, new Vec3(DOOR.x + 1.15, Memory.F, DOOR.z + (i - (WALLS - 1) / 2.0) * 1.9), 0.0F));
						wall.attentive = false;
						wall.talks = false;
						wall.name = "";
						wall.solid = true;
						wall.radius = 1.0F;
						wall.height = 4.0F;
					}

					Actor woman = Memory.figure(s, "s3.woman", "ilyra", WOMAN.x, WOMAN.z, Where.look(WOMAN, SMALL), "woman", 0);
					woman.act("hug");
					Actor small = Memory.figure(s, "s3.small", "child:7", SMALL.x, SMALL.z, Where.look(SMALL, WOMAN), "", 19);
					small.name = "who.s3.small";
					small.scale = 0.72F;
					small.act("hug").close("s3.woman");
					Actor boy = Memory.figure(s, "s3.boy", "child:2", BOY.x, BOY.z, 40.0F, "", 0);
					boy.name = "who.s3.boy";
					boy.hold("lantern");

					// Those who are aboard already, on the two benches.
					for (int i = 0; i < 8; i++) {
						if (i == 1) {
							// (That place is still free.)
							continue;
						}

						Actor kid = Memory.figure(s, "s3.aboard." + i, "child:" + (10 + i * 3), DOOR.x + 0.95 + i / 2 * 0.86, DOOR.z + (i % 2 == 0 ? 1.02 : -1.02), i % 2 == 0 ? 180.0F : 0.0F, "", 0);
						kid.y = Memory.F + BENCH;
						kid.radius = 0.0F;
						kid.scale = 0.88F;
						kid.pose(Actor.Pose.SIT);
						kid.close("s3.door");
					}

					s.after(34, () -> Droid.line(s, 501));
					s.after(92, () -> Droid.line(s, 502));
					s.after(130, () -> {
						Memory.turns(woman, Where.look(woman.pos(), s.pos()), 180.0F);
						s.overhear("s3.woman", "s3.ramp.1");
						Side.spot(s, "s3.small", small.pos().add(0.0, 0.7, 0.0)).text("s3.small").radius(0.9F).reach(3.6F).hold(14).then(Ramp::lifts);
					});
				})
				.leave(s -> s.fogAt(Double.NaN))
				.tick(Ramp::tick);
	}

	/** Where the small one is now. */
	private static Vec3 small(VoyageSession s) {
		Actor small = s.actor("s3.small");
		return small == null ? SMALL : small.pos();
	}

	private static void lifts(VoyageSession s) {
		Night night = s.data(Night.class, Night::new);
		s.unspot("s3.small");
		night.carries = true;
		night.from = small(s);
		Droid.lifts(s);
		s.sound("voyage.cloth_flap", null, 0.6F, 1.0F);
		s.sound("voyage.heartbeat", null, 0.7F, 1.35F);
		Droid.line(s, 503);
		Actor woman = s.actor("s3.woman");

		if (woman != null) {
			woman.act("point");
			woman.yaw = Where.look(woman.pos(), DOOR);
			woman.headYaw = woman.yaw;
		}

		s.after(60, () -> {
			if (woman != null) {
				// She has twenty-seven others to see to.
				s.walk(woman, Where.map(DOOR.x + 0.6, Memory.F + 0.42, DOOR.z, -90.0F), 1.5, () -> s.gone("s3.woman"));
			}
		});
		Side.spot(s, "s3.up", new Vec3(DOOR.x - 1.4, Memory.F + 1.5, DOOR.z)).text("s3.up").radius(1.6F).reach(3.6F).hold(24).then(Ramp::up);
	}

	private static void up(VoyageSession s) {
		s.unspot("s3.up");
		Droid.line(s, 504);
		s.after(50, () -> {
			Droid.line(s, 505);

			for (int i = 0; i < 10; i++) {
				int n = i;
				s.after(1 + i * 6, () -> s.sound("voyage.ui_tick", null, 0.6F, 1.1F - n * 0.045F));
			}
		});
		s.after(118, () -> {
			Night night = s.data(Night.class, Night::new);
			night.from = small(s);
			night.carries = false;
			night.sits = true;
			night.held = 0;
			Droid.empty(s);
			s.bark("s3.small", "s3.ramp.2");
			s.sound("voyage.voice_high_1", DOOR.add(1.5, 1.2, 0.0), 1.0F, 1.2F);
		});
		s.after(178, () -> lever(s));
	}

	private static void lever(VoyageSession s) {
		Side.spot(s, "s3.ramp", LEVER.add(0.0, 0.95, 0.0)).text("s3.ramp").radius(1.0F).reach(3.4F).hold(22).then(Ramp::pulls);
	}

	private static void pulls(VoyageSession s) {
		Night night = s.data(Night.class, Night::new);
		s.unspot("s3.ramp");
		night.strokes++;
		s.sound("voyage.winch", LEVER, 0.8F, 0.9F);
		s.sound("voyage.door_heavy", DOOR, 0.5F, 0.7F);
		night.shut = night.strokes / (float) STROKES;

		if (night.strokes == 2) {
			night.waits = true;
			s.after(26, () -> Droid.line(s, 506, 40));
			s.after(70, () -> Droid.line(s, 514));
			s.after(140, () -> refuses(s));
			return;
		}

		if (night.strokes == 3) {
			Droid.line(s, 507);
		}

		if (night.strokes >= STROKES) {
			s.after(30, () -> shut(s, night));
		} else {
			if (night.strokes != 3) {
				Droid.line(s, 506, night.strokes * 100 / STROKES);
			}

			s.after(26, () -> lever(s));
		}
	}

	/** The left arm does not. And then there is somebody who says it, the smallest word there is. */
	private static void refuses(VoyageSession s) {
		Actor boy = s.actor("s3.boy");

		if (boy == null) {
			return;
		}

		s.overhear("s3.boy", "s3.ramp.3");
		s.after(70, () -> s.overhear("s3.boy", "s3.ramp.4"));
		s.after(140, () -> {
			Vec3 to = LEVER.add(-0.35, 0.0, -0.75);
			s.walk(boy, new Where(Where.PLANET, to, Where.look(to, LEVER)), 1.6, () -> {
				boy.act("push");
				s.overhear("s3.boy", "s3.ramp.5");
				Droid.arms(s, Droid.OUT);
				s.after(30, () -> lever(s));
			});
		});
	}

	private static void shut(VoyageSession s, Night night) {
		Droid.line(s, 508);

		for (int i = 0; i < 8; i++) {
			s.dismiss("s3.aboard." + i);
		}

		s.dismiss("s3.small");
		s.sound("voyage.door_heavy", DOOR, 1.2F, 0.55F);
		Droid.arms(s, Droid.IDLE);
		s.after(56, () -> Droid.line(s, 509));
		s.after(96, () -> {
			Actor door = s.actor("s3.door");
			Actor boy = s.actor("s3.boy");

			if (boy != null) {
				boy.act("");
				s.walk(boy, Where.map(348.6, Memory.F, 360.9, -90.0F), 1.4, () -> boy.act("wave"));
			}

			if (door != null) {
				s.sound("voyage.ship_start", DOOR, 1.4F, 0.8F);
				s.shake(0.6, 70);

				for (int i = 0; i < 6; i++) {
					double z = DOOR.z - 5.0 + i * 2.0;
					s.after(1 + i * 5, () -> s.effect("steam", new Vec3(DOOR.x + 0.6, Memory.F + 0.4, z), 1.2));
				}

				// Straight up, and away over the edge into the white.
				door.ride(Track.from(DOOR.x, DOOR.y, DOOR.z).to(50, DOOR.x + 0.4, DOOR.y + 2.6, DOOR.z).to(50, DOOR.x + 8.0, DOOR.y + 7.0, DOOR.z).to(60, DOOR.x + 52.0, DOOR.y + 17.0, DOOR.z - 4.0).level(), () -> s.dismiss("s3.door"));
			}
		});
		s.after(190, () -> s.sound("voyage.freighter_pass", new Vec3(372.0, 98.0, 362.0), 1.2F, 0.9F));
		s.after(290, () -> {
			night.gone = true;

			for (int i = 0; i < WALLS; i++) {
				s.dismiss("s3.wall." + i);
			}

			Actor boy = s.actor("s3.boy");

			if (boy != null) {
				boy.act("");
				Memory.turns(boy, Where.look(boy.pos(), s.pos()), 180.0F);
			}

			s.overhear("s3.boy", "s3.ramp.6");
		});
		s.after(290 + Film.reading("s3.ramp.6"), () -> {
			night.home = true;
			s.hint("hint.s3.home");
		});
	}

	private static void tick(VoyageSession s) {
		Night night = s.data(Night.class, Night::new);
		Vec3 me = s.pos();
		Actor small = s.actor("s3.small");

		if (small != null) {
			// (Who sits on one's arm does not push one back.)
			small.radius = night.carries || night.sits ? 0.0F : 0.27F;
		}

		if (night.sits && small != null && night.held <= 40) {
			// The last place on the left.
			Vec3 seat = DOOR.add(0.75, BENCH, -1.0);
			small.pose(Actor.Pose.SIT);

			if (++night.held == 10) {
				small.at(new Where(Where.PLANET, seat, 40.0F)).pose(Actor.Pose.SIT).act("").close("s3.door");
				small.headPitch = 0.0F;
			} else if (night.held < 10) {
				Vec3 at = night.from.lerp(seat, Droid.eased(night.held));
				small.x = at.x;
				small.y = at.y + Math.sin(Math.PI * night.held / 9.0) * 0.18;
				small.z = at.z;
				Memory.turns(small, 40.0F, 24.0F);
			}
		} else if (night.carries && small != null) {
			// On his arm, the head at his neck.
			double yaw = Math.toRadians(s.player().getYRot());
			Vec3 ahead = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
			Vec3 left = new Vec3(Math.cos(yaw), 0.0, Math.sin(yaw));
			Vec3 at = me.add(ahead.scale(0.62)).add(left.scale(0.3));
			double in = Droid.eased(++night.held);
			small.x = Mth.lerp(in, night.from.x, at.x);
			small.y = Mth.lerp(in, night.from.y, me.y + 0.62 + Math.sin(s.time() * 0.11) * 0.01);
			small.z = Mth.lerp(in, night.from.z, at.z);
			small.pose(Actor.Pose.SIT);
			Memory.turns(small, s.player().getYRot() + 180.0F, in < 1.0 ? 24.0F : 180.0F);
			small.headYaw = small.yaw - 30.0F;
			small.headPitch = 14.0F;
		}

		Actor door = s.actor("s3.door");

		if (door != null) {
			float want = 1.0F - night.shut;
			door.progress += Math.clamp(want - door.progress, -0.011F, 0.011F);
		}

		Actor lever = s.actor("s3.lever");

		if (lever != null) {
			lever.state = night.strokes;
		}

		if (s.every("s3.bellbuoy", 240)) {
			s.sound("voyage.bell_low", new Vec3(400.0, 80.0, 380.0), 0.4F, 0.8F);
		}

		if (night.home && !s.has("tmp.s3.ends")) {
			night.alone++;

			if (night.alone == 40 || me.x < 344.5 && night.alone > 20 && s.count("tmp.s3.line") % 1000 != 510) {
				Droid.line(s, 510);
			}

			if (me.x < 339.6 || night.alone > 700) {
				Memory.ends(s, "s3.out");
			}
		}
	}
}
