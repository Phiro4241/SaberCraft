package com.phiro.sabercraft.voyage.quest.m7;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the films of the seventh mission. */
public final class Films7 {
	private static final String SHIP = Cove7.SHIP;
	private static final String RED = "m7.red";

	private Films7() {
	}

	public static List<Film> all() {
		return List.of(order(), cloth(), off(), boats(), rise(), tall(), voice(), quiet(), missed(), blast(), fog());
	}

	/** What comes at twelve, as it was agreed. */
	public static String noon(VoyageSession s) {
		return s.has("c2.fleet.station") ? "m7.noon.station" : s.has("c2.fleet.refuse") ? "m7.noon.refuse" : "m7.noon.wait";
	}

	/** Twelve o'clock, all of it, and then {@code next}. */
	public static void twelve(VoyageSession s, Consumer<VoyageSession> next) {
		String film = noon(s);
		s.film(film, x -> {
			if (film.equals("m7.noon.station")) {
				x.film("m7.noon.blast", next);
			} else {
				next.accept(x);
			}
		});
	}

	private static void with(VoyageSession s, String key, Consumer<Actor> then) {
		Actor actor = s.actor(key);

		if (actor != null) {
			then.accept(actor);
		}
	}

	private static Actor figure(VoyageSession s, String key, String look, Where where) {
		Actor actor = s.cast(key, look, where);
		actor.attentive = false;
		actor.name = "";
		return actor;
	}

	private static Actor craft(VoyageSession s, String key, String look, String place, Track track) {
		Vec3 at = track.at(0.0F);
		Actor craft = s.cast(key, look, new Where(place, at, track.way(1.0F, 0.0F)[0]));
		craft.attentive = false;
		craft.state = 2;
		craft.progress = 0.8F;
		craft.ride(track, null);
		return craft;
	}

	// --- A voice from the wall --------------------------------------------------------------------------------------------------

	private static Film order() {
		return Film.of("m7.order").stand(s -> Morning.among()).end(s -> Morning.among()).music("none")
				.at(0, Morning::asleep)
				// She is asleep over her dials, and everything on them moves.
				.shot(104, Point.by("kestrel", 1.62, 1.56, 1.25), Point.by("kestrel", 0.0, 1.22, 0.36), Point.by("kestrel", 1.45, 1.5, 1.18), Point.by("kestrel", 0.0, 1.28, 0.3)).fov(0.76).free().fadeIn(8)
				.show(2, s -> s.sound("voyage.comm_in", null, 1.0F, 0.7F))
				.radio(12, "m7.fleet", "m7.order.1")
				.at(40, s -> with(s, "kestrel", a -> {
					a.act("");
					a.react(8, a.yaw, s.time());
				}))
				.at(66, s -> with(s, "kestrel", a -> a.act("type")))
				.shot(132, Point.at(17.6, 8.8, 26.9), Point.at(14.95, 8.0, 29.35), Point.at(17.3, 8.7, 27.2), Point.at(14.95, 8.05, 29.35)).fov(0.8).free()
				.at(0, s -> with(s, "dax", a -> {
					a.act("");
					a.react(8, a.yaw, s.time());
				}))
				.radio(4, "m7.fleet", "m7.order.2")
				.shot(124, Point.by("dax", -0.5, 1.6, 1.35), Point.by("dax", 0.0, 1.5, 0.0), Point.by("dax", -0.35, 1.58, 1.25), Point.by("dax", 0.0, 1.5, 0.0)).fov(0.7).free()
				.radio(0, "m7.fleet", "m7.order.3")
				.at(0, s -> with(s, "dax", a -> {
					a.at(Where.falcon(18.2, 7.0, 30.6, 175.0F));
					a.pose(Actor.Pose.STAND).act("");
				}))
				// Everybody hears it, and everybody looks the same way.
				.shot(92, Point.at(23.6, 8.95, 29.4), Point.at(18.4, 8.1, 27.0), Point.at(23.0, 8.85, 29.1), Point.at(18.3, 8.15, 27.0)).fov(0.9).free()
				.at(0, Morning::awake)
				.radio(2, "m7.fleet", "m7.order.4")
				.shot(122, Point.by("mira", 0.35, 1.62, 1.55), Point.by("mira", 0.0, 1.52, 0.0), Point.by("mira", 0.2, 1.58, 0.95), Point.by("mira", 0.0, 1.52, 0.0)).fov(0.66).free()
				.radio(10, "m7.fleet", "m7.order.5")
				.fadeOut(8);
	}

	// --- Under the cloth ----------------------------------------------------------------------------------------------------------

	private static Film cloth() {
		Vec3 pad = Cove7.PAD.at();
		return Film.of("m7.cloth").stand(s -> Where.map(83.6, 77.0, 465.0, 160.0F)).end(s -> Where.map(83.6, 77.0, 463.4, 150.0F)).music("music.voyage_dawn")
				.at(0, s -> {
					Cove7.enter(s, true);
					with(s, "m7.board", a -> a.at(Where.map(88.9, 77.0, 461.6, 64.0F)));
					// Behind her stern, each at a rope to a corner of the cloth.
					with(s, "juna", a -> a.at(Where.map(84.0, 77.0, 446.4, 0.0F)).pose(Actor.Pose.STAND).pulls("haul", new Vec3(84.4, 78.3, 450.7)));
					with(s, "rorrak", a -> a.at(Where.map(89.0, 77.0, 446.4, 0.0F)).pulls("haul", new Vec3(88.6, 78.3, 450.7)));
				})
				// From below: a sail, and something in it.
				.shot(96, Point.at(pad.x + 3.4, pad.y + 0.7, pad.z + 9.4), Point.at(pad.x, pad.y + 2.6, pad.z + 1.0), Point.at(pad.x + 2.2, pad.y + 0.8, pad.z + 8.6), Point.at(pad.x, pad.y + 2.6, pad.z + 1.0)).fov(0.86).fadeIn(10).free().without()
				.say(4, "juna", "m7.cloth.1")
				.show(40, s -> s.sound("voyage.cloth_flap", pad, 1.4F, 0.6F))
				.at(42, s -> with(s, SHIP, a -> a.state |= Cove7.DRAWN))
				.show(62, s -> {
					s.sound("voyage.cloth_flap", pad, 1.2F, 0.7F);
					s.effect("dust", pad.add(0.0, 1.0, -5.0), 2.0);
				})
				// All of her.
				.shot(118, Point.at(pad.x - 11.5, pad.y + 6.4, pad.z + 6.4), Point.at(pad.x, pad.y + 2.2, pad.z), Point.at(pad.x - 9.6, pad.y + 5.2, pad.z + 8.4), Point.at(pad.x, pad.y + 2.2, pad.z)).fov(0.84).free().without()
				.say(8, "juna", "m7.cloth.2")
				.shot(110, Point.at(pad.x + 1.9, pad.y + 3.5, pad.z + 7.2), Point.at(pad.x + 0.2, pad.y + 3.2, pad.z + 0.6), Point.at(pad.x + 3.6, pad.y + 3.9, pad.z + 4.2), Point.at(pad.x + 0.6, pad.y + 3.4, pad.z - 1.2)).fov(0.72).free()
				.at(0, s -> with(s, SHIP, a -> a.state = Cove7.DARK))
				.say(6, "juna", "m7.cloth.3")
				// She says the name to the ship, not to anybody else.
				.shot(84, Point.by("juna", 0.5, 1.55, 1.45), Point.by("juna", 0.0, 1.42, 0.0), Point.by("juna", 0.36, 1.52, 1.3), Point.by("juna", 0.0, 1.42, 0.0)).fov(0.66).free()
				.at(0, s -> with(s, "juna", a -> a.at(Where.map(83.5, 77.0, 458.6, -110.0F)).act("")))
				.say(10, "juna", "m7.cloth.4")
				.shot(96, Point.at(pad.x - 5.9, pad.y + 4.7, pad.z + 2.9), Point.at(pad.x - 4.4, pad.y + 2.9, pad.z - 0.4), Point.at(pad.x - 5.4, pad.y + 4.4, pad.z + 2.3), Point.at(pad.x - 4.3, pad.y + 2.9, pad.z - 0.6)).fov(0.66).free()
				.say(8, "juna", "m7.cloth.5")
				.fadeOut(8);
	}

	// --- Out ---------------------------------------------------------------------------------------------------------------------------

	private static void both(VoyageSession s, String place, Track mine, Track his) {
		craft(s, SHIP, "petrel:0", place, mine);
		craft(s, RED, "petrel:1", place, his);
	}

	private static Film off() {
		return Film.of("m7.off").stand(s -> Where.of("cove.pad.out")).music("music.voyage_dawn")
				// The rock face, a curtain of old sails, and then somebody comes through it.
				.shot(58, Point.at(94.5, 71.0, 519.0), Point.at(87.5, 79.0, 490.0), Point.at(93.0, 69.5, 517.0), Point.at(89.0, 86.0, 498.0)).fov(0.9, 1.05).ease(Film.Ease.IN).fadeIn(4).white().free().without()
				// (It does not stand on its place in the cave any more.)
				.at(0, s -> s.dismiss(SHIP))
				.at(6, s -> craft(s, SHIP, "petrel:0", Where.PLANET, Track.flight(87.5, 79.0, 456.0).to(26, 87.5, 78.6, 486.0).to(18, 88.6, 80.0, 511.0).to(26, 104.0, 90.0, 562.0).to(24, 142.0, 98.0, 606.0)))
				.show(24, s -> {
					s.sound("voyage.engine_pass", new Vec3(88.0, 78.0, 500.0), 3.0F, 1.0F);
					s.effect("dust", new Vec3(87.5, 74.0, 491.0), 4.0);
				})
				.show(34, s -> s.shake(0.7, 18))
				.radio(22, "juna", "m7.off.1")
				// Low over the trench, two of them.
				.shot(118, Point.by(SHIP, 7.0, 4.6, -15.0), Point.by(SHIP, -1.5, 0.6, 14.0), Point.by(SHIP, 3.5, 3.2, -13.0), Point.by(SHIP, -3.0, 1.6, 16.0)).fov(0.92).free().without()
				.at(0, s -> both(s, Where.PLANET, Track.flight(196.0, 74.0, 560.0).to(65, 284.0, 81.0, 482.0).to(65, 372.0, 90.0, 402.0), beside()))
				.show(4, s -> s.sound("voyage.ship_loop", null, 0.7F, 1.0F))
				.show(28, s -> s.sound("voyage.engine_pass", null, 0.9F, 1.25F))
				.radio(46, "kesh", "m7.off.2")
				.show(80, s -> s.sound("voyage.gull", null, 0.7F, 1.1F))
				.fadeOut(10);
	}

	/** The same minute in town. (A film of its own: only the land round where the player stands is there to be seen.) */
	private static Film boats() {
		return Film.of("m7.boats").stand(s -> Where.map(342.4, 86.0, 268.4, -90.0F)).music("music.voyage_dawn")
				// Past the town: three old boats let go of the quay.
				.shot(136, Point.at(342.4, 88.2, 269.4), Point.at(358.0, 89.4, 264.0), Point.at(342.7, 88.3, 269.2), Point.at(362.0, 101.0, 254.0)).fov(1.0).fadeIn(8).without().free()
				.at(0, s -> {
					quayside(s);

					for (int i = 0; i < 3; i++) {
						double[] at = Harbour7.BOATS[i];
						double ahead = i == 1 ? 1.0 : -1.0;
						craft(s, "m7.boat." + i, "freighter:" + i, Where.PLANET, Track.flight(at[0], at[1], at[2]).heading(i == 1 ? 0.0 : 180.0, 0.0).to(100 + i * 8, at[0] + 3.0, at[1] + 7.0, at[2] + ahead * 17.0).to(70, at[0] + 16.0, at[1] + 30.0, at[2] + ahead * 58.0).lift(0, 70 + i * 8, 7.0));
					}
				})
				.show(2, s -> s.sound("voyage.ship_start", new Vec3(358.0, 88.0, 268.0), 2.0F, 0.8F))
				.at(52, s -> both(s, Where.PLANET, Track.flight(300.0, 115.0, 420.0).to(48, 372.0, 113.0, 270.0).to(50, 420.0, 138.0, 110.0), Track.flight(286.0, 123.0, 436.0).to(52, 362.0, 119.0, 280.0).to(50, 408.0, 146.0, 116.0)))
				.show(86, s -> s.sound("voyage.engine_pass", new Vec3(366.0, 96.0, 270.0), 2.4F, 1.0F))
				.radio(14, "dax", "m7.off.3")
				.show(100, s -> s.sound("voyage.bell", null, 0.5F, 1.0F))
				// The one who counts.
				.shot(136, Point.by("sefa", 0.6, 1.6, 1.8), Point.by("sefa", 0.0, 1.5, 0.0), Point.by("sefa", 0.4, 1.56, 1.45), Point.by("sefa", 0.0, 1.5, 0.0)).fov(0.7).without().free()
				.at(0, s -> with(s, "sefa", a -> a.act("").headPitch = -24.0F))
				.at(26, s -> with(s, "sefa", a -> a.act("write").headPitch = 14.0F))
				.say(12, "sefa", "m7.off.4")
				.fadeOut(12).white();
	}

	/** The red one: beside the other, over her and to the far side, because she can. */
	private static Track beside() {
		double[][] off = {{4.0, 18.0, 7.0}, {15.0, 13.0, 9.0}, {25.0, 2.0, 11.0}, {30.0, -9.0, 6.0}, {34.0, -13.0, 3.0}};
		Track track = null;

		for (int i = 0; i < off.length; i++) {
			double u = i / (double) (off.length - 1);
			// (Ahead, to the right, up.)
			double x = 196.0 + 176.0 * u + 0.744 * off[i][0] + 0.668 * off[i][1];
			double y = 74.0 + 16.0 * u + off[i][2];
			double z = 560.0 - 158.0 * u - 0.668 * off[i][0] + 0.744 * off[i][1];
			track = track == null ? Track.flight(x, y, z).bank(1.6) : track.to(32, x, y, z);
		}

		return track;
	}

	/** Those who stay, and wave as if it were an outing. */
	private static void quayside(VoyageSession s) {
		s.cast("sefa", Where.map(348.6, 86.0, 266.6, -88.0F)).pose(Actor.Pose.STAND).act("write").hold("book");
		s.dismiss("m7.plank");
		String[] looks = {"woman:4", "man:8", "child:3", "old:4", "docker:2", "woman:9", "child:6", "fisher:1"};
		double[][] at = {{347.0, 262.2}, {348.7, 263.4}, {349.4, 264.6}, {347.6, 268.2}, {346.2, 268.6}, {349.0, 262.0}, {348.0, 260.4}, {345.6, 259.6}};

		for (int i = 0; i < looks.length; i++) {
			figure(s, "m7.wave." + i, looks[i], Where.map(at[i][0], 86.0, at[i][1], -84.0F + i * 5.0F % 17.0F)).act(i % 3 == 1 ? "" : "wave");
		}
	}

	/** Out of the blue into the black. */
	private static Film rise() {
		return Film.of("m7.rise").stand(s -> Where.space(0.0, 120.0, 0.0, 0.0F)).end(s -> Where.space(0.0, 120.0, 0.0, 0.0F))
				.shot(108, Point.at(-9.0, 131.0, 44.0), Point.near(SHIP, 0.0, 2.0, 0.0), Point.at(-6.0, 133.0, 40.0), Point.near(SHIP, 0.0, 2.0, 0.0)).fov(0.9).fadeIn(14).white().free().without()
				// (One flight each through both shots.)
				.at(0, s -> {
					both(s, Where.SPACE, Track.flight(26.0, 44.0, -104.0).to(100, 0.0, 124.0, 24.0).to(56, 3.0, 135.0, 92.0).to(74, 8.0, 142.0, 170.0).to(60, 11.0, 146.0, 230.0),
							Track.flight(48.0, 40.0, -122.0).to(108, 17.0, 126.0, 20.0).to(52, 20.0, 138.0, 84.0).to(72, 22.0, 147.0, 163.0).to(60, 23.0, 152.0, 226.0));

					for (int i = 0; i < 3; i++) {
						craft(s, "m7.boat." + i, "freighter:" + i, Where.SPACE, Track.flight(-70.0 + i * 44.0, 128.0 + i % 2 * 12.0, 170.0 + i * 22.0).to(400, -64.0 + i * 46.0, 150.0 + i % 2 * 12.0, 380.0 + i * 22.0));
					}
				})
				.show(58, s -> s.sound("voyage.engine_pass", null, 1.0F, 1.1F))
				// The boats, small, and what is waiting behind them.
				.shot(110, Point.by(SHIP, -9.0, 5.0, -24.0), Point.by(SHIP, 5.0, 0.0, 40.0), Point.by(SHIP, -5.0, 4.0, -20.0), Point.by(SHIP, 4.0, 2.0, 40.0)).fov(0.9).free().without()
				.at(0, Wheelhouse::sky)
				.fadeOut(8);
	}

	// --- Somebody very large ----------------------------------------------------------------------------------------------------------------

	private static Film tall() {
		return Film.of("m7.tall").stand(s -> Where.space(0.0, 120.0, 0.0, 0.0F)).end(s -> Where.space(0.0, 122.5, 0.2, 0.0F)).music("none")
				.at(0, s -> {
					Wheelhouse.sky(s);
					Wheelhouse.ship(s, false).yaw = 20.0F;
				})
				// So quiet that one hears the hull cool down.
				.shot(110, Point.at(21.0, 127.0, -31.0), Point.at(0.0, 124.0, 6.0), Point.at(18.0, 126.0, -28.0), Point.at(-2.0, 127.0, 12.0)).fov(0.86).fadeIn(18).free().without()
				.show(30, s -> s.sound("voyage.house_creak", null, 0.4F, 1.4F))
				.show(84, s -> s.sound("voyage.comm_in", null, 1.0F, 0.6F))
				.at(88, Films7::giant)
				// Behind a very small ship.
				.shot(132, Point.at(9.0, 118.0, -30.0), Point.at(0.0, 128.0, 60.0), Point.at(6.0, 117.0, -27.0), Point.at(0.0, 137.0, 60.0)).fov(1.0).free().without()
				.at(0, Films7::giant)
				.say(10, "vane", "m7.tall.1")
				.shot(118, Point.at(-30.0, 158.0, 84.0), Point.at(0.0, 166.0, 150.0), Point.at(-26.0, 160.0, 92.0), Point.at(0.0, 167.0, 150.0)).fov(0.86).free().without()
				.at(0, Films7::giant)
				.say(4, "vane", "m7.tall.2")
				.at(74, s -> with(s, "vane", a -> a.headPitch = 34.0F))
				.shot(118, Point.at(-24.0, 128.0, -20.0), Point.at(2.0, 133.0, 40.0), Point.at(-21.0, 127.0, -19.0), Point.at(2.0, 131.0, 34.0)).fov(1.0).free().without()
				.at(0, Films7::giant)
				.say(6, "vane", "m7.tall.3")
				.at(86, s -> with(s, "vane", a -> a.scale = 20.0F))
				.at(92, s -> with(s, "vane", a -> a.scale = 5.0F))
				.at(98, s -> s.dismiss("vane"))
				.show(86, s -> s.sound("voyage.comm_out", null, 0.8F, 1.3F))
				.fadeOut(8);
	}

	/** As tall as a cathedral: the setting for harbours. */
	private static void giant(VoyageSession s) {
		Actor vane = s.cast("vane", "echo:vane", Where.space(0.0, 58.0, 150.0, 180.0F));
		vane.attentive = false;
		vane.scale = 66.0F;
		vane.state = 64;
		vane.act("");
	}

	// --- A voice on every channel --------------------------------------------------------------------------------------------------------------

	private static Film voice() {
		return Film.of("m7.voice").stand("town.market.mid").end(s -> LastHour.out()).music("music.voyage_thorne")
				// A morning like others.
				.shot(122, Point.at(352.0, 104.0, 300.0), Point.at(300.0, 94.0, 256.0), Point.at(349.6, 103.0, 296.4), Point.at(300.0, 94.0, 256.0)).fov(0.86).fadeIn(14).without().free()
				.at(0, Films7::town)
				.show(6, s -> s.sound("voyage.market_murmur", null, 0.6F, 1.0F))
				.show(24, s -> s.sound("voyage.comm_in", null, 0.9F, 0.8F))
				.radio(30, "thorne", "m7.voice.1")
				.shot(178, Point.at(267.8, 88.7, 266.4), Point.at(275.0, 87.2, 261.0), Point.at(268.7, 88.4, 265.3), Point.at(275.2, 87.2, 261.0)).fov(0.86).without().free()
				.at(16, s -> stop(s, "m7.t.3", "nilo", "m7.t.0", "m7.t.1", "bexa", "m7.t.2"))
				.radio(2, "thorne", "m7.voice.2")
				.radio(63, "thorne", "m7.voice.2b")
				.shot(148, Point.at(296.2, 85.7, 278.4), Point.at(298.6, 85.5, 281.0), Point.at(296.5, 85.65, 278.7), Point.at(298.6, 85.5, 281.0)).fov(0.78).without().free()
				.at(22, s -> stop(s, "marl"))
				.radio(18, "thorne", "m7.voice.3")
				.shot(194, Point.at(349.9, 87.7, 269.2), Point.at(345.8, 86.9, 263.2), Point.at(349.3, 87.5, 268.2), Point.at(345.8, 86.9, 262.8)).fov(0.84).without().free()
				.at(26, s -> stop(s, "sefa", "m7.k.0", "m7.k.1", "m7.k.2", "m7.q.0", "m7.q.1"))
				.radio(18, "thorne", "m7.voice.4")
				.radio(110, "thorne", "m7.voice.4b")
				.shot(120, Point.at(283.9, 89.0, 218.8), Point.at(284.1, 88.35, 222.4), Point.at(284.0, 88.9, 219.3), Point.at(284.15, 88.4, 222.4)).fov(0.84).without().free()
				.at(14, s -> stop(s, "ansa"))
				.radio(28, "thorne", "m7.voice.5")
				// A hand that holds another one tighter.
				.shot(120, Point.at(285.4, 88.1, 244.1), Point.at(282.7, 88.1, 241.5), Point.at(285.1, 88.05, 243.8), Point.at(282.7, 88.1, 241.5)).fov(0.78).without().free()
				.at(0, s -> {
					figure(s, "m7.mother", "woman:4", Where.map(282.6, 87.0, 241.5, -40.0F)).act("");
					figure(s, "m7.kid", "child:3", Where.map(282.2, 87.0, 241.84, -40.0F)).act("handhold").close("m7.mother");
				})
				.radio(6, "thorne", "m7.voice.6")
				.at(80, s -> with(s, "m7.mother", a -> a.lookAt(new Vec3(282.2, 87.8, 241.84), 60.0F, false)))
				// Nobody on the quay says a word.
				.shot(168, Point.at(343.0, 88.7, 267.2), Point.at(362.0, 84.0, 258.0), Point.at(343.6, 88.4, 267.0), Point.at(362.0, 86.0, 258.0)).fov(0.92).without().free()
				.at(0, s -> {
					String[] looks = {"docker:4", "woman:2", "old:4", "child:8", "fisher:2"};
					double[][] at = {{348.4, 262.0}, {349.3, 263.9}, {349.1, 265.6}, {348.55, 265.2}, {345.8, 267.3}};

					for (int i = 0; i < looks.length; i++) {
						figure(s, "m7.w." + i, looks[i], Where.map(at[i][0], 86.0, at[i][1], -86.0F + i * 53 % 24)).act(i == 3 ? "handhold" : "");
					}
				})
				.radio(16, "thorne", "m7.voice.7")
				.show(86, s -> s.sound("voyage.comm_out", null, 0.8F, 0.7F))
				.show(100, s -> s.sound("voyage.fog_rise", null, 0.35F, 0.7F))
				.fadeOut(24);
	}

	private static void stop(VoyageSession s, String... who) {
		for (int i = 0; i < who.length; i++) {
			String key = who[i];
			s.after(i * 5, () -> with(s, key, a -> {
				a.stop();
				a.act(key.equals("m7.t.1") || key.equals("m7.q.1") ? "lookout" : "listen");
			}));
		}
	}

	/** The town at eleven: everybody is in the middle of something. */
	private static void town(VoyageSession s) {
		s.cast("bexa", "town.market.bexa").act("weigh").hold("scales");
		s.cast("nilo", "town.market.nilo").act("tinker").hold("tool");
		figure(s, "m7.t.0", "woman:6", Where.map(274.6, 86.0, 262.4, 120.0F)).act("talk").hold("basket");
		figure(s, "m7.t.1", "docker:3", Where.map(275.9, 86.0, 260.6, 60.0F)).act("carry").hold("crate");
		// (Between the stalls, not through them.)
		s.walk(figure(s, "m7.t.3", "docker:5", Where.map(282.6, 86.0, 263.2, 90.0F)).hold("sack"), Where.map(271.4, 86.0, 265.6, 90.0F), 1.15, null);
		figure(s, "m7.t.2", "old:5", Where.map(273.2, 86.0, 266.2, 200.0F)).act("").hold("cane");
		s.cast("marl", "town.cantina.marl").act("polish").hold("mug");
		s.cast("sefa", Where.map(348.0, 86.0, 266.6, -100.0F)).act("write").hold("book");
		String[] kids = {"child:1", "child:8", "child:3"};

		for (int i = 0; i < 3; i++) {
			Actor kid = figure(s, "m7.k." + i, kids[i], Where.map(345.6 + i * 1.05, 86.0, 260.7 + i % 2 * 0.9, 40.0F + i * 110.0F));
			kid.act(i == 1 ? "dance" : "laugh");
			kid.scale = 0.85F + i * 0.07F;
		}

		figure(s, "m7.q.0", "fisher:2", Where.map(343.8, 86.0, 267.6, -60.0F)).act("mend").hold("net");
		figure(s, "m7.q.1", "man:7", Where.map(343.2, 86.0, 261.2, -132.0F)).act("talk");
		s.cast("ansa", Where.map(284.3, 87.0, 222.0, 172.0F)).act("write").hold("slate");
	}

	// --- Twelve -----------------------------------------------------------------------------------------------------------------------------------

	/** The bell, and all of them on the quay, their heads back. */
	private static Film begins(String id) {
		return Film.of(id).stand(LastHour::place).end(s -> Harbour7.bench().step(0.8, 0.0, 1.2).facing(-90.0F)).music("none")
				.at(0, s -> {
					LastHour.people(s);
					crowd(s);
				})
				.shot(96, Point.at(257.4, 107.1, 250.0), Point.at(260.6, 106.3, 251.5), Point.at(257.8, 107.0, 250.1), Point.at(260.8, 106.3, 251.5)).fov(0.84).fadeIn(12).without().free()
				.at(0, s -> s.cast("oswin", "town.tower.rope").act("ring").hold(""))
				.show(18, s -> s.sound("voyage.bell", new Vec3(263.6, 109.0, 250.2), 3.0F, 1.0F))
				.show(62, s -> s.sound("voyage.bell", new Vec3(263.6, 109.0, 250.2), 3.0F, 1.0F))
				.shot(112, Point.at(351.4, 87.3, 274.6), Point.at(341.0, 87.4, 260.6), Point.at(351.0, 87.5, 273.4), Point.at(341.0, 87.6, 260.0)).fov(0.9).free().without()
				.show(12, s -> s.sound("voyage.bell", null, 0.5F, 1.0F))
				.show(56, s -> s.sound("voyage.bell", null, 0.5F, 1.0F))
				.show(100, s -> s.sound("voyage.bell", null, 0.5F, 1.0F));
	}

	private static void crowd(VoyageSession s) {
		String[] looks = {"woman:4", "man:8", "docker:2", "old:4", "child:3", "fisher:1", "woman:9"};
		double[][] at = {{343.8, 261.3}, {347.2, 265.2}, {345.6, 267.6}, {344.4, 269.0}, {342.8, 260.0}, {347.0, 261.0}, {343.4, 270.6}};

		for (int i = 0; i < looks.length; i++) {
			figure(s, "m7.n." + i, looks[i], Where.map(at[i][0], 86.0, at[i][1], -90.0F + i * 37 % 50 - 25.0F)).act(i % 2 == 0 ? "lookout" : "").headPitch = -30.0F;
		}

		with(s, "mira", a -> {
			a.at(Where.map(340.2, 86.0, 262.6, -80.0F));
			a.pose(Actor.Pose.STAND).act("");
		});
		with(s, "dax", a -> {
			a.at(Where.map(341.0, 86.0, 260.8, -64.0F));
			a.pose(Actor.Pose.STAND).act("").hold("mug");
		});
		with(s, "kestrel", a -> {
			a.at(Where.map(339.4, 86.0, 265.0, -96.0F));
			a.pose(Actor.Pose.STAND).act("crossed").hold("");
		});
	}

	private static Film quiet() {
		return begins("m7.noon.wait")
				.shot(96, Point.by("mira", 0.6, 1.6, 1.6), Point.by("mira", 0.0, 1.5, 0.0), Point.by("mira", 0.5, 1.58, 1.4), Point.by("mira", 0.0, 1.5, 0.0)).fov(0.68).free().without()
				.show(4, s -> s.sound("voyage.bell", null, 0.5F, 1.0F))
				.say(30, "mira", "m7.noon.wait.1")
				// Nothing. All of it.
				.shot(124, Point.at(341.6, 87.4, 266.9), Point.at(392.0, 98.0, 262.0), Point.at(342.2, 87.4, 266.9), Point.at(392.0, 116.0, 262.0)).fov(0.94).free().without()
				.show(70, s -> s.sound("voyage.gull", null, 0.7F, 1.0F))
				.shot(188, Point.at(343.0, 87.5, 259.4), Point.at(340.4, 87.5, 261.9), Point.at(342.8, 87.5, 259.7), Point.at(340.4, 87.5, 261.9)).fov(0.74).free().without()
				.say(6, "dax", "m7.noon.wait.2")
				.say(48, "mira", "m7.noon.wait.3")
				.say(96, "dax", "m7.noon.wait.4")
				.fadeOut(20);
	}

	private static Film missed() {
		return begins("m7.noon.station")
				.shot(92, Point.by("mira", 0.6, 1.6, 1.6), Point.by("mira", 0.0, 1.5, 0.0), Point.by("mira", 0.5, 1.58, 1.4), Point.by("mira", 0.0, 1.5, 0.0)).fov(0.68).free().without()
				.show(4, s -> s.sound("voyage.bell", null, 0.5F, 1.0F))
				.say(26, "mira", "m7.noon.station.1")
				.fadeOut(6);
	}

	/** What the bell did not stop. (A film of its own: only the land round where the player stands is there to be seen.) */
	private static Film blast() {
		Vec3 jetty = Where.of("mist.jetty").at();
		return Film.of("m7.noon.blast").stand(s -> Where.map(538.0, 78.0, 406.0, 0.0F)).end(s -> Harbour7.bench().step(0.8, 0.0, 1.2).facing(-90.0F)).music("none")
				// It comes without a sound; the sound comes after it.
				.shot(124, Point.at(577.0, 96.0, 470.0), jetty(0.0, 6.0, 0.0), Point.at(574.0, 95.0, 467.0), jetty(0.0, 4.0, 0.0)).fov(0.9).fadeIn(8).free().without()
				.at(34, s -> {
					s.show("mist.burnt", true);
					s.effect("blast", jetty.add(0.0, 2.0, 0.0), 6.0);
					s.effect("debris", jetty.add(0.0, 2.0, 0.0), 4.0);
				})
				.show(34, s -> s.fade(0, 2, 12, ""))
				.show(40, s -> {
					s.sound("voyage.flight_blast", null, 1.2F, 0.5F);
					s.shake(1.2, 26);
				})
				.radio(68, "kestrel", "m7.noon.station.2")
				.shot(150, Point.at(536.8, 79.95, 406.6), Point.at(531.2, 79.6, 424.0), Point.at(536.5, 79.9, 407.0), Point.at(531.0, 79.6, 424.0)).fov(0.8).free().without()
				.at(0, s -> {
					String[] looks = {"fisher:3", "woman:8", "child:2", "old:7", "fisher:6"};

					for (int i = 0; i < looks.length; i++) {
						figure(s, "m7.m." + i, looks[i], Where.map(533.4 + i * 1.6, 78.0, 408.6 + i % 2 * 0.7, i * 23 % 30 - 14.0F)).act(i == 1 ? "hug" : i == 4 ? "hips" : "");
					}
				})
				.show(4, s -> s.sound("voyage.fire_loop", jetty, 1.6F, 0.9F))
				.radio(8, "mira", "m7.noon.station.3")
				.radio(66, "dax", "m7.noon.station.4")
				.fadeOut(20);
	}

	private static Point jetty(double x, double y, double z) {
		Vec3 at = Where.of("mist.jetty").at();
		return Point.at(at.x + x, at.y + y, at.z + z);
	}

	private static Film fog() {
		Film film = begins("m7.noon.refuse")
				.shot(84, Point.by("mira", 0.6, 1.6, 1.6), Point.by("mira", 0.0, 1.5, 0.0), Point.by("mira", 0.5, 1.58, 1.4), Point.by("mira", 0.0, 1.5, 0.0)).fov(0.68).free().without()
				.show(4, s -> s.sound("voyage.bell", null, 0.5F, 1.0F))
				.say(26, "mira", "m7.noon.refuse.1")
				// In the middle of the day.
				.shot(170, Point.at(346.4, 88.0, 262.0), Point.at(392.0, 80.0, 250.0), Point.at(345.8, 88.6, 262.4), Point.at(392.0, 86.0, 250.0)).fov(0.96).free().without()
				.show(4, s -> s.sound("voyage.fog_rise", null, 0.9F, 0.9F))
				.say(70, "sefa", "m7.noon.refuse.2")
				.shot(264, Point.at(343.0, 87.5, 262.8), Point.at(340.0, 87.5, 263.6), Point.at(342.6, 87.5, 262.9), Point.at(340.0, 87.5, 263.6)).fov(0.8).free().without()
				.say(6, "kestrel", "m7.noon.refuse.3")
				.radio(88, "vane", "m7.noon.refuse.4")
				.say(168, "kestrel", "m7.noon.refuse.5")
				.fadeOut(22);

		// (Counted from the last shot. Up to the edge of the quay, then to their chests: at once each time, by itself it would climb too slowly.)
		for (int i = -166; i <= 230; i++) {
			double high = i < 0 ? 66.0 + 21.1 * Math.pow((i + 166) / 166.0, 0.8) : 87.1 + 0.4 * i / 230.0;
			film.at(i, s -> {
				s.fogAt(high);
				s.tideNow();
			});
		}

		return film;
	}
}
