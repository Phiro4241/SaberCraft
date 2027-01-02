package com.phiro.sabercraft.voyage.quest.s3;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Side;

/**
 * Phase 34: the third memory: a night in a gale, a rope, and a boat at its other end. One pulls while
 * the wind draws breath and stands while it blows. What he did in the end cannot be changed: whoever
 * lets go is corrected.
 */
final class Storm {
	private static final Where AT = Where.map(354.6, Memory.F, 363.0, -90.0F);
	private static final Vec3 COIL = new Vec3(356.3, Memory.F, 362.6);
	private static final Vec3 ROPE = new Vec3(357.5, Memory.F + 1.05, 363.0);
	/** Where the fog stands that night: just below the edge. */
	private static final double FOG = 82.7;
	private static final double EDGE = 359.4;
	private static final double Z = 363.4;
	private static final double FIRST = 21.0;
	private static final double LAST = 4.6;
	private static final double SHORE = 1.7;
	private static final int CALM = 92;
	private static final int BLOW = 58;

	private enum Part {
		BEFORE, PULL, HOLD, GONE, ONE, ASHORE
	}

	private static final class Night {
		Part part = Part.BEFORE;
		double far = FIRST;
		int wind;
		int gusts;
		int idle;
		int bad;
		float tight;
		/** The last pull goes through his arms. */
		int pull;
		int since;
	}

	private Storm() {
	}

	static void stage(Quest quest) {
		Memory.stage(quest, "storm", 3, 23.2, AT).weather(1.0F).music("none")
				.enter(s -> {
					s.fogAt(FOG);
					s.tideNow();
					s.fresh(Night.class, Night::new);
					s.unset("tmp.s3.gust");
					Actor boat = Memory.figure(s, "s3.boat", "fogboat", EDGE + FIRST, Z, 90.0F, "boat", (int) FIRST);
					boat.y = FOG;
					// (His lamp in the fog all round him: else the boat is a dark thing in the dark.)
					Actor glow = s.cast("s3.glow", "fogglow:FFB45A:3:3", Where.map(EDGE + FIRST, FOG - 0.6, Z, 0.0F));
					glow.attentive = false;
					glow.name = "";
					glow.progress = 0.75F;
					Actor young = Memory.figure(s, "s3.young", "docker:9", EDGE + FIRST, Z, 90.0F, "", 0);
					young.name = "who.s3.young";
					young.close("s3.boat");
					// (The rope he hauls at is the one in our hands: s3.line.)
					young.hold("none");
					Actor coil = s.cast("s3.coil", "prop:rope_coil:1", Where.map(COIL.x, COIL.y, COIL.z, 30.0F));
					coil.attentive = false;
					coil.name = "";
					s.after(36, () -> Droid.line(s, 301));
					s.after(110, () -> Droid.line(s, 302));
					s.after(150, () -> s.overhear("s3.young", "s3.storm.1"));
					s.after(200, () -> {
						s.sound("voyage.rope_creak", COIL, 1.0F, 1.2F);
						s.sound("droid.step", COIL, 1.0F, 1.2F);
						Droid.line(s, 303);
						Side.spot(s, "s3.rope", COIL.add(0.0, 0.25, 0.0)).text("s3.rope").radius(0.9F).reach(3.6F).then(Storm::takes);
					});
				})
				.leave(s -> s.fogAt(Double.NaN))
				.tick(Storm::tick);
	}

	private static void takes(VoyageSession s) {
		s.unspot("s3.rope");
		s.dismiss("s3.coil");
		Actor rope = s.cast("s3.line", "line:hands>s3.young", new Where(Where.PLANET, s.pos(), 0.0F));
		rope.attentive = false;
		rope.name = "";
		rope.progress = 0.3F;
		Droid.arms(s, Droid.ROPE);
		s.sound("voyage.rope_creak", null, 0.9F, 0.8F);
		Night night = s.data(Night.class, Night::new);
		night.part = Part.PULL;
		night.wind = 0;
		pull(s);
		s.after(50, () -> s.hint("hint.s3.gust"));
	}

	private static void pull(VoyageSession s) {
		Side.spot(s, "s3.pull", ROPE).text("s3.pull").radius(2.2F).reach(4.6F).hold(15).then(Storm::pulls);
	}

	private static void pulls(VoyageSession s) {
		Night night = s.data(Night.class, Night::new);

		if (night.part == Part.ONE) {
			s.unspot("s3.pull");
			night.pull = 20;
			night.far = SHORE;
			s.sound("voyage.rope_creak", null, 1.0F, 0.6F);
			s.after(24, () -> ashore(s, night));
			return;
		}

		if (night.part != Part.PULL) {
			return;
		}

		night.idle = 0;

		if (night.wind > CALM) {
			night.bad++;
			night.far = Math.min(FIRST, night.far + 2.2);
			night.tight = 1.0F;
			s.shake(0.7, 14);
			s.sound("voyage.rope_creak", null, 1.0F, 0.5F);
			s.sound("voyage.house_creak", null, 0.8F, 1.6F);
			Droid.line(s, night.bad % 2 == 1 ? 306 : 313);
			return;
		}

		night.pull = 14;
		night.far -= 2.7;
		s.sound("voyage.rope_creak", null, 0.8F, 1.0F);
		s.sound("droid.step", s.pos(), 0.8F, 0.6F);
		Droid.line(s, 304, Math.max(4, (int) Math.round(night.far)));

		if (night.far <= LAST) {
			night.far = LAST;
			last(s, night);
		}

		pull(s);

		if (night.part != Part.PULL) {
			s.unspot("s3.pull");
		}
	}

	private static void tick(VoyageSession s) {
		Night night = s.data(Night.class, Night::new);
		Actor boat = s.actor("s3.boat");
		Actor young = s.actor("s3.young");
		night.since++;
		blows(s, night);

		if (boat == null || young == null) {
			return;
		}

		double t = s.time();
		double at = night.part == Part.GONE ? Math.min(40.0, boat.x - EDGE + 0.5) : boat.x - EDGE + Math.clamp(night.far - (boat.x - EDGE), -0.14, 0.12);
		double wild = night.wind > CALM || night.part == Part.HOLD ? 1.0 : 0.45;
		boat.x = EDGE + at;
		boat.z = Z + Math.sin(t * 0.031) * 0.5 * Math.min(1.0, at / 5.0);
		boat.y = FOG - 0.1 + Math.sin(t * 0.09) * 0.32 * wild + Math.sin(t * 0.047) * 0.2;
		boat.yaw = 90.0F + (float) Math.sin(t * 0.05) * 9.0F * (float) wild;
		boat.roll = (float) (Math.sin(t * 0.083) * 13.0 * wild);
		boat.pitch = (float) (Math.cos(t * 0.09) * 8.0 * wild);
		boat.state = (int) Math.round(at);
		Actor glow = s.actor("s3.glow");

		if (glow != null) {
			glow.x = boat.x;
			glow.y = FOG - 0.5;
			glow.z = boat.z;
			glow.progress = night.part == Part.GONE ? 0.3F : 0.7F + 0.12F * (float) Math.sin(t * 0.21);
		}

		if (night.part != Part.ASHORE) {
			young.x = boat.x - 0.9;
			young.y = boat.y + 0.32;
			young.z = boat.z;
			young.yaw = 90.0F;
			young.headYaw = 90.0F;
			String act = night.part == Part.BEFORE ? "wave" : night.part == Part.HOLD || night.wind > CALM ? "cower" : "haul";

			if (!young.act.equals(act)) {
				young.act(act);
			}
		}

		Actor rope = s.actor("s3.line");

		if (rope != null) {
			Vec3 me = s.pos();
			rope.x = me.x;
			rope.y = me.y;
			rope.z = me.z;
			float want = night.part == Part.HOLD ? 1.0F : night.pull > 0 ? 0.85F : night.wind > CALM ? 0.95F : 0.55F;
			night.tight += (want - night.tight) * 0.18F;
			rope.progress = night.tight;
		}

		if (night.pull > 0) {
			night.pull--;
			Droid.pulled(s, 1.0F - night.pull / 14.0F);
		} else {
			Droid.pulled(s, 0.0F);
		}

		if (night.part == Part.PULL && ++night.idle == 190) {
			s.overhear("s3.young", "s3.storm.2");
			night.idle = -200;
		}
	}

	/** The wind draws breath, and blows. */
	private static void blows(VoyageSession s, Night night) {
		if (s.every("s3.gale", 74)) {
			s.sound("voyage.wind_high", s.pos().add(3.0, 3.0, 0.0), 0.8F, 0.8F);
		}

		if (s.every("s3.drops", 47)) {
			s.sound("voyage.salt_rain", s.pos().add(0.0, 2.0, 1.0), 0.6F, 1.0F);
		}

		if (night.part != Part.PULL) {
			return;
		}

		night.wind++;

		if (night.wind == CALM - 14) {
			// One hears it come. (The flag is for whoever plays it by script.)
			s.set("tmp.s3.gust");
			s.sound("voyage.fog_wind", s.pos().add(6.0, 1.0, 0.0), 1.6F, 0.75F);
		} else if (night.wind == CALM) {
			night.gusts++;
			s.shake(0.45, BLOW);

			if (night.gusts <= 2 || night.gusts % 3 == 0) {
				Droid.line(s, 305);
			}
		} else if (night.wind > CALM) {
			night.far = Math.min(FIRST, night.far + 0.011);

			if (night.wind >= CALM + BLOW) {
				night.wind = 0;
				s.unset("tmp.s3.gust");
			}
		}
	}

	// --- The last gust -----------------------------------------------------------------------------------------------------------------

	private static void last(VoyageSession s, Night night) {
		night.part = Part.HOLD;
		s.unspot("s3.pull");
		s.shake(1.1, 90);
		s.sound("voyage.fog_wind", s.pos().add(6.0, 1.0, 0.0), 2.0F, 0.55F);
		s.sound("voyage.house_creak", null, 1.0F, 1.5F);
		s.after(16, () -> Droid.line(s, 307));
		s.after(20, () -> s.overhear("s3.young", "s3.storm.3"));
		s.after(30, () -> {
			Side.spot(s, "s3.hold", ROPE.add(0.0, 0.35, 0.0)).text("s3.hold").radius(0.75F).reach(4.6F).hold(46).then(Storm::breaks);
			Side.spot(s, "s3.let", ROPE.add(-0.1, -0.75, 1.0)).text("s3.let").radius(0.45F).reach(4.6F).then(Storm::lets);
		});
	}

	private static void lets(VoyageSession s) {
		Night night = s.data(Night.class, Night::new);
		s.unspot("s3.hold");
		s.unspot("s3.let");
		s.dismiss("s3.line");
		Droid.arms(s, Droid.OUT);
		night.part = Part.GONE;
		s.sound("voyage.string_snap", null, 1.0F, 0.6F);
		s.after(10, () -> s.overhear("s3.young", "s3.storm.3"));
		s.after(34, () -> {
			s.fade(6, 34, 8, "");
			s.sound("voyage.stone_wrong", null, 0.7F, 0.6F);
		});
		s.after(44, () -> {
			night.far = LAST;
			Actor boat = s.actor("s3.boat");

			if (boat != null) {
				boat.x = EDGE + LAST;
			}

			Actor rope = s.cast("s3.line", "line:hands>s3.young", new Where(Where.PLANET, s.pos(), 0.0F));
			rope.attentive = false;
			rope.name = "";
			rope.progress = 1.0F;
			night.part = Part.HOLD;
			Droid.arms(s, Droid.ROPE);
		});
		s.after(72, () -> {
			Droid.line(s, 308);
			s.shake(1.0, 60);
			Side.spot(s, "s3.hold", ROPE.add(0.0, 0.35, 0.0)).text("s3.hold").radius(2.0F).reach(4.6F).hold(46).then(Storm::breaks);
		});
	}

	private static void breaks(VoyageSession s) {
		Night night = s.data(Night.class, Night::new);
		s.unspot("s3.hold");
		s.unspot("s3.let");
		Vec3 ahead = Droid.ahead(s);
		Vec3 arm = s.eye().add(ahead.scale(0.7)).add(ahead.z * 0.45, -0.5, -ahead.x * 0.45);
		s.sound("voyage.coupling_burst", arm, 0.9F, 1.2F);
		s.sound("voyage.string_snap", null, 0.8F, 0.4F);
		s.effect("sparks", arm, 0.7);
		s.shake(1.6, 16);
		Droid.arms(s, Droid.ONE_ARM);
		Droid.line(s, 309);
		s.after(12, () -> s.effect("sparks", arm.add(0.0, -0.3, 0.0), 0.4));
		s.after(56, () -> {
			night.part = Part.ONE;
			Droid.line(s, 310);
			Side.spot(s, "s3.pull", ROPE).text("s3.pull").radius(2.4F).reach(4.6F).hold(34).then(Storm::pulls);
		});
	}

	// --- Ashore ----------------------------------------------------------------------------------------------------------------------------

	private static void ashore(VoyageSession s, Night night) {
		Actor young = s.actor("s3.young");

		if (young == null) {
			return;
		}

		night.part = Part.ASHORE;
		s.dismiss("s3.line");
		Droid.arms(s, Droid.ONE_ARM);
		Vec3 from = young.pos();
		young.act("");
		young.ride(Track.from(from.x, from.y, from.z).to(6, from.x - 0.6, from.y + 0.7, from.z).to(6, 357.9, Memory.F + 0.75, 363.0).to(5, 356.9, Memory.F, 362.6).level(), () -> {
			s.sound("voyage.salt_crunch", young.pos(), 1.0F, 0.8F);
			young.pose(Actor.Pose.KNEEL);
			young.yaw = Where.look(young.pos(), s.pos());
		});
		s.after(48, () -> young.pose(Actor.Pose.STAND).act("laugh"));
		int at = 62;
		at = says(s, at, "s3.young", 4);
		at = replies(s, at, 315);
		int look = at;
		s.after(look, () -> {
			Vec3 me = s.pos();
			Vec3 ahead = Droid.ahead(s);
			// (To the arm that hangs.)
			Vec3 to = me.add(ahead.scale(0.85)).add(ahead.z * 0.5, 0.0, -ahead.x * 0.5);
			young.act("");
			s.walk(young, Where.map(Math.min(357.2, to.x), Memory.F, to.z, Where.look(to, me)), 1.5, () -> young.act("touch"));
		});
		at = says(s, at + 14, "s3.young", 6);
		at = replies(s, at, 316);
		int tie = at;
		s.after(tie, () -> {
			young.act("tinker");
			s.sound("voyage.cloth_flap", young.eye(), 0.8F, 1.1F);
		});
		at = says(s, at + 6, "s3.young", 8);
		int tell = at + 26;
		s.after(tell, () -> young.act("listen"));
		at = says(s, tell, "s3.young", 9);
		at = replies(s, at, 317);
		s.after(at, () -> Droid.line(s, 311));
		s.after(at + Film.reading("s3.line.311"), () -> Memory.ends(s, "s3.see.clock"));
	}

	private static int replies(VoyageSession s, int at, int n) {
		s.after(Math.max(1, at), () -> Droid.says(s, n));
		return at + Film.reading("s3.line." + n) + 4;
	}

	private static int says(VoyageSession s, int at, String who, int n) {
		String key = "s3.storm." + n;
		s.after(Math.max(1, at), () -> s.overhear(who, key));
		return at + Film.reading(key) + 4;
	}
}
