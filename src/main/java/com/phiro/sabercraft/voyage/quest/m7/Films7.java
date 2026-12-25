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
		return List.of(order(), cloth(), off(), rise(), tall(), voice(), quiet(), missed(), fog());
	}

	/** What comes at twelve, as it was agreed. */
	public static String noon(VoyageSession s) {
		return s.has("c2.fleet.station") ? "m7.noon.station" : s.has("c2.fleet.refuse") ? "m7.noon.refuse" : "m7.noon.wait";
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
				.shot(104, Point.by("kestrel", 0.95, 1.35, 1.05), Point.by("kestrel", 0.0, 1.02, 0.1), Point.by("kestrel", 0.75, 1.3, 1.15), Point.by("kestrel", 0.0, 1.02, 0.1)).fov(0.72).fadeIn(8)
				.show(2, s -> s.sound("voyage.comm_in", null, 1.0F, 0.7F))
				.radio(12, "m7.fleet", "m7.order.1")
				.at(40, s -> with(s, "kestrel", a -> {
					a.act("");
					a.react(8, a.yaw, s.time());
				}))
				.at(66, s -> with(s, "kestrel", a -> a.act("type")))
				.shot(132, Point.at(14.6, 9.25, 24.2), Point.at(20.2, 7.9, 30.6), Point.at(14.9, 9.1, 24.6), Point.at(20.2, 7.9, 30.6)).fov(0.86)
				.at(0, s -> with(s, "dax", a -> {
					a.act("");
					a.react(8, a.yaw, s.time());
				}))
				.radio(4, "m7.fleet", "m7.order.2")
				.at(70, s -> with(s, "dax", a -> {
					a.at(Where.falcon(17.2, 7.0, 31.2, 175.0F));
					a.pose(Actor.Pose.STAND);
				}))
				.shot(98, Point.by("dax", -0.5, 1.6, 1.35), Point.by("dax", 0.0, 1.5, 0.0), Point.by("dax", -0.35, 1.58, 1.25), Point.by("dax", 0.0, 1.5, 0.0)).fov(0.7)
				.radio(0, "m7.fleet", "m7.order.3")
				.at(0, s -> with(s, "dax", a -> {
					a.at(Where.falcon(18.2, 7.0, 30.6, 175.0F));
					a.pose(Actor.Pose.STAND).act("");
				}))
				// Everybody hears it, and everybody looks the same way.
				.shot(92, Point.at(21.0, 8.9, 25.0), Point.at(20.6, 8.2, 33.0), Point.at(20.4, 8.8, 25.6), Point.at(20.4, 8.2, 33.0)).fov(0.9)
				.at(0, Morning::awake)
				.radio(2, "m7.fleet", "m7.order.4")
				.shot(122, Point.by("mira", 0.35, 1.62, 1.55), Point.by("mira", 0.0, 1.52, 0.0), Point.by("mira", 0.2, 1.58, 0.95), Point.by("mira", 0.0, 1.52, 0.0)).fov(0.66).free()
				.radio(6, "m7.fleet", "m7.order.5")
				.fadeOut(8);
	}

	// --- Under the cloth ----------------------------------------------------------------------------------------------------------

	private static Film cloth() {
		Vec3 pad = Cove7.PAD.at();
		return Film.of("m7.cloth").stand(s -> Where.map(83.6, 77.0, 465.0, 160.0F)).end(s -> Where.map(83.6, 77.0, 463.4, 150.0F)).music("music.voyage_dawn")
				.at(0, s -> {
					Cove7.enter(s, true);
					Cove7.out(s);
					with(s, "juna", a -> a.at(Where.map(82.4, 77.0, 451.6, 90.0F)).act("haul"));
					with(s, "rorrak", a -> a.at(Where.map(90.6, 77.0, 451.4, -90.0F)).act("haul"));
				})
				// From below: a sail, and something in it.
				.shot(96, Point.at(pad.x + 3.4, pad.y + 0.7, pad.z + 9.4), Point.at(pad.x, pad.y + 2.6, pad.z + 1.0), Point.at(pad.x + 2.2, pad.y + 0.8, pad.z + 8.6), Point.at(pad.x, pad.y + 2.6, pad.z + 1.0)).fov(0.86).fadeIn(10)
				.say(4, "juna", "m7.cloth.1")
				.show(40, s -> s.sound("voyage.cloth_flap", pad, 1.4F, 0.6F))
				.at(42, s -> with(s, SHIP, a -> a.state |= Cove7.DRAWN))
				.show(62, s -> {
					s.sound("voyage.cloth_flap", pad, 1.2F, 0.7F);
					s.effect("dust", pad.add(0.0, 1.0, -5.0), 2.0);
				})
				// All of her.
				.shot(118, Point.at(pad.x - 11.5, pad.y + 6.4, pad.z + 6.4), Point.at(pad.x, pad.y + 2.2, pad.z), Point.at(pad.x - 9.6, pad.y + 5.2, pad.z + 8.4), Point.at(pad.x, pad.y + 2.2, pad.z)).fov(0.84)
				.say(8, "juna", "m7.cloth.2")
				.shot(110, Point.at(pad.x + 1.9, pad.y + 3.5, pad.z + 7.2), Point.at(pad.x + 0.2, pad.y + 3.2, pad.z + 0.6), Point.at(pad.x + 3.6, pad.y + 3.9, pad.z + 4.2), Point.at(pad.x + 0.6, pad.y + 3.4, pad.z - 1.2)).fov(0.72).free()
				.at(0, s -> with(s, SHIP, a -> a.state = Cove7.DARK))
				.say(6, "juna", "m7.cloth.3")
				// She says the name to the ship, not to anybody else.
				.shot(84, Point.by("juna", 0.5, 1.55, 1.45), Point.by("juna", 0.0, 1.42, 0.0), Point.by("juna", 0.36, 1.52, 1.3), Point.by("juna", 0.0, 1.42, 0.0)).fov(0.66).free()
				.at(0, s -> with(s, "juna", a -> a.at(Where.map(83.5, 77.0, 458.6, -110.0F)).act("")))
				.say(10, "juna", "m7.cloth.4")
				.shot(96, Point.at(pad.x - 6.6, pad.y + 2.0, pad.z + 2.6), Point.at(pad.x - 4.4, pad.y + 3.0, pad.z - 0.6), Point.at(pad.x - 6.0, pad.y + 2.0, pad.z + 2.0), Point.at(pad.x - 4.2, pad.y + 3.0, pad.z - 0.8)).fov(0.7).free()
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
				.shot(92, Point.at(101.0, 66.0, 546.0), Point.at(87.0, 65.0, 508.0), Point.at(100.0, 67.0, 548.0), Point.at(88.0, 68.0, 520.0)).fov(0.84).fadeIn(4).white().free().without()
				.at(16, s -> craft(s, SHIP, "petrel:0", Where.PLANET, Track.from(86.5, 62.0, 486.0).to(28, 86.8, 64.0, 520.0).to(46, 92.0, 74.0, 596.0).to(60, 118.0, 84.0, 700.0)))
				.show(24, s -> {
					s.sound("voyage.engine_pass", new Vec3(88.0, 65.0, 520.0), 2.4F, 1.1F);
					s.effect("dust", new Vec3(86.5, 62.0, 509.0), 3.0);
				})
				.show(30, s -> s.shake(0.5, 14))
				.radio(40, "juna", "m7.off.1")
				// Low over the fog, two of them.
				.shot(118, Point.by(SHIP, 7.0, 4.6, -15.0), Point.by(SHIP, -1.5, 0.6, 14.0), Point.by(SHIP, 3.5, 3.2, -13.0), Point.by(SHIP, -3.0, 1.6, 16.0)).fov(0.92).free().without()
				.at(0, s -> both(s, Where.PLANET, Track.from(196.0, 70.0, 560.0).to(130, 372.0, 78.0, 402.0), Track.from(170.0, 86.0, 580.0).to(60, 266.0, 74.0, 484.0).to(70, 362.0, 80.0, 388.0)))
				.show(4, s -> s.sound("voyage.ship_loop", null, 0.7F, 1.0F))
				.radio(26, "kesh", "m7.off.2")
				.show(60, s -> s.sound("voyage.gull", null, 0.7F, 1.1F))
				// Past the town: three old boats let go of the quay.
				.shot(136, Point.at(340.4, 88.4, 262.6), Point.at(366.0, 88.6, 270.0), Point.at(340.6, 88.6, 262.8), Point.at(372.0, 100.0, 262.0)).fov(0.96).without()
				.at(0, s -> {
					quayside(s);

					for (int i = 0; i < 3; i++) {
						double[] at = Harbour7.BOATS[i];
						Actor boat = craft(s, "m7.boat." + i, "freighter:" + i, Where.PLANET, Track.from(at[0], at[1], at[2]).to(70, at[0] + 4.0, at[1] + 5.0, at[2]).to(140, at[0] + 60.0, at[1] + 70.0, at[2] - 30.0));
						boat.yaw = -70.0F;
					}
				})
				.show(2, s -> s.sound("voyage.ship_start", new Vec3(358.0, 88.0, 268.0), 2.0F, 0.8F))
				.at(56, s -> both(s, Where.PLANET, Track.from(330.0, 96.0, 420.0).to(44, 368.0, 97.0, 270.0).to(50, 420.0, 130.0, 110.0), Track.from(318.0, 104.0, 436.0).to(48, 360.0, 104.0, 280.0).to(50, 408.0, 138.0, 116.0)))
				.show(88, s -> s.sound("voyage.engine_pass", new Vec3(366.0, 96.0, 270.0), 2.4F, 1.0F))
				.radio(14, "dax", "m7.off.3")
				.show(100, s -> s.sound("voyage.bell", null, 0.5F, 1.0F))
				// The one who counts.
				.shot(112, Point.by("sefa", 0.6, 1.6, 1.7), Point.by("sefa", 0.0, 1.5, 0.0), Point.by("sefa", 0.45, 1.56, 1.45), Point.by("sefa", 0.0, 1.5, 0.0)).fov(0.7).without()
				.at(0, s -> with(s, "sefa", a -> a.act("lookout")))
				.at(34, s -> with(s, "sefa", a -> a.act("write")))
				.say(16, "sefa", "m7.off.4")
				.fadeOut(12).white();
	}

	/** Those who stay, and wave as if it were an outing. */
	private static void quayside(VoyageSession s) {
		s.cast("sefa", Where.map(345.0, 86.0, 268.4, -80.0F)).pose(Actor.Pose.STAND).act("write").hold("book");
		String[] looks = {"woman:4", "man:8", "child:3", "old:4", "docker:2", "woman:9", "child:6", "fisher:1"};
		double[][] at = {{346.8, 263.4}, {347.6, 265.0}, {347.0, 266.2}, {343.8, 271.6}, {347.4, 271.6}, {346.6, 274.0}, {347.9, 273.0}, {346.2, 259.8}};

		for (int i = 0; i < looks.length; i++) {
			figure(s, "m7.wave." + i, looks[i], Where.map(at[i][0], 86.0, at[i][1], -84.0F + i * 5.0F % 17.0F)).act(i % 3 == 1 ? "" : "wave");
		}
	}

	/** Out of the blue into the black. */
	private static Film rise() {
		return Film.of("m7.rise").stand(s -> Where.space(0.0, 120.0, 0.0, 0.0F)).end(s -> Where.space(0.0, 120.0, 0.0, 0.0F))
				.shot(120, Point.at(26.0, 118.0, 20.0), Point.near(SHIP, 0.0, 1.0, 0.0), Point.at(24.0, 122.0, 26.0), Point.near(SHIP, 0.0, 1.0, 0.0)).fov(0.86).fadeIn(14).white().free().without()
				.at(0, s -> {
					both(s, Where.SPACE, Track.from(0.0, 40.0, -96.0).to(74, 4.0, 116.0, 10.0).to(90, 8.0, 150.0, 190.0), Track.from(16.0, 34.0, -112.0).to(78, 17.0, 119.0, 2.0).to(90, 24.0, 156.0, 180.0));

					for (int i = 0; i < 3; i++) {
						craft(s, "m7.boat." + i, "freighter:" + i, Where.SPACE, Track.from(-70.0 + i * 44.0, 128.0 + i % 2 * 12.0, 170.0 + i * 22.0).to(400, -64.0 + i * 46.0, 150.0 + i % 2 * 12.0, 380.0 + i * 22.0));
					}
				})
				.show(58, s -> s.sound("voyage.engine_pass", null, 1.0F, 1.1F))
				// The boats, small, and what is waiting behind them.
				.shot(110, Point.by(SHIP, -9.0, 5.0, -24.0), Point.by(SHIP, 5.0, 0.0, 40.0), Point.by(SHIP, -5.0, 4.0, -20.0), Point.by(SHIP, 4.0, 2.0, 40.0)).fov(0.9).free().without()
				.at(0, s -> {
					Wheelhouse.sky(s);
					both(s, Where.SPACE, Track.from(4.0, 130.0, 60.0).to(120, 8.0, 140.0, 190.0), Track.from(20.0, 134.0, 52.0).to(120, 22.0, 146.0, 184.0));
				})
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
				.shot(110, Point.at(21.0, 127.0, -31.0), Point.at(0.0, 124.0, 6.0), Point.at(18.0, 126.0, -28.0), Point.at(0.0, 125.0, 8.0)).fov(0.86).fadeIn(18).free().without()
				.show(30, s -> s.sound("voyage.house_creak", null, 0.4F, 1.4F))
				.show(84, s -> s.sound("voyage.comm_in", null, 1.0F, 0.6F))
				.at(88, Films7::giant)
				.shot(128, Point.at(4.5, 119.0, -21.0), Point.at(0.0, 143.0, 60.0), Point.at(3.0, 118.0, -19.0), Point.at(0.0, 149.0, 60.0)).fov(1.0).free().without()
				.at(0, Films7::giant)
				.say(10, "vane", "m7.tall.1")
				.shot(112, Point.at(-13.0, 158.0, 36.0), Point.at(0.0, 163.0, 72.0), Point.at(-11.0, 159.0, 39.0), Point.at(0.0, 163.5, 72.0)).fov(0.86).free().without()
				.at(0, Films7::giant)
				.say(4, "vane", "m7.tall.2")
				.at(74, s -> with(s, "vane", a -> a.headPitch = 34.0F))
				.shot(118, Point.at(-22.0, 126.0, -8.0), Point.at(2.0, 132.0, 40.0), Point.at(-20.0, 125.0, -9.0), Point.at(2.0, 128.0, 30.0)).fov(0.96).free().without()
				.at(0, Films7::giant)
				.say(6, "vane", "m7.tall.3")
				.at(86, s -> with(s, "vane", a -> a.scale = 9.0F))
				.at(92, s -> with(s, "vane", a -> a.scale = 2.6F))
				.at(98, s -> s.dismiss("vane"))
				.show(86, s -> s.sound("voyage.comm_out", null, 0.8F, 1.3F))
				.fadeOut(8);
	}

	/** As tall as a cathedral: the setting for harbours. */
	private static void giant(VoyageSession s) {
		Actor vane = s.cast("vane", "echo:vane", Where.space(0.0, 118.0, 74.0, 180.0F));
		vane.attentive = false;
		vane.scale = 25.0F;
		vane.act("");
	}

	// --- A voice on every channel --------------------------------------------------------------------------------------------------------------

	private static Film voice() {
		return Film.of("m7.voice").stand("town.market.mid").end(s -> LastHour.out()).music("music.voyage_thorne")
				// A morning like others.
				.shot(104, Point.at(352.0, 104.0, 300.0), Point.at(300.0, 94.0, 256.0), Point.at(350.0, 103.0, 297.0), Point.at(300.0, 94.0, 256.0)).fov(0.86).fadeIn(14).without()
				.at(0, Films7::town)
				.show(6, s -> s.sound("voyage.market_murmur", null, 0.6F, 1.0F))
				.show(24, s -> s.sound("voyage.comm_in", null, 0.9F, 0.8F))
				.radio(30, "thorne", "m7.voice.1")
				.shot(152, Point.at(279.4, 88.2, 266.8), Point.at(273.2, 87.3, 262.6), Point.at(279.0, 88.0, 266.2), Point.at(273.2, 87.3, 262.6)).fov(0.8).without()
				.at(16, s -> stop(s, "bexa", "nilo", "m7.t.0", "m7.t.1", "m7.t.2"))
				.radio(4, "thorne", "m7.voice.2")
				.shot(136, Point.at(296.2, 85.7, 278.4), Point.at(298.6, 85.5, 281.0), Point.at(296.5, 85.65, 278.7), Point.at(298.6, 85.5, 281.0)).fov(0.78).without()
				.at(22, s -> stop(s, "marl"))
				.radio(2, "thorne", "m7.voice.3")
				.shot(158, Point.at(341.6, 87.5, 256.4), Point.at(347.0, 86.8, 264.6), Point.at(342.4, 87.4, 257.2), Point.at(347.0, 86.8, 264.6)).fov(0.84).without()
				.at(26, s -> stop(s, "sefa", "m7.k.0", "m7.k.1", "m7.k.2", "m7.q.0", "m7.q.1"))
				.radio(4, "thorne", "m7.voice.4")
				.shot(104, Point.at(286.4, 88.6, 227.0), Point.at(284.0, 88.2, 221.4), Point.at(286.1, 88.5, 226.4), Point.at(284.0, 88.2, 221.4)).fov(0.78).without()
				.at(14, s -> stop(s, "ansa"))
				.radio(6, "thorne", "m7.voice.5")
				// A hand that holds another one tighter.
				.shot(120, Point.at(285.2, 87.9, 243.9), Point.at(282.7, 87.8, 241.5), Point.at(284.9, 87.8, 243.6), Point.at(282.7, 87.75, 241.5)).fov(0.7).without()
				.at(0, s -> {
					figure(s, "m7.mother", "woman:3", Where.map(282.9, 87.0, 241.2, -40.0F)).act("handhold");
					figure(s, "m7.kid", "child:5", Where.map(282.2, 87.0, 241.8, -46.0F)).act("");
				})
				.radio(6, "thorne", "m7.voice.6")
				.at(88, s -> with(s, "m7.mother", a -> a.act("hug")))
				// Far out it lies quite still, in the middle of the day.
				.shot(168, Point.at(352.6, 90.6, 262.0), Point.at(420.0, 74.0, 250.0), Point.at(351.8, 92.0, 262.4), Point.at(420.0, 76.0, 250.0)).fov(0.96).without()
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
		figure(s, "m7.t.2", "old:5", Where.map(272.2, 86.0, 264.6, 200.0F)).act("").hold("cane");
		s.cast("marl", "town.cantina.marl").act("scrub").hold("mug");
		s.cast("sefa", Where.map(348.0, 86.0, 266.6, -100.0F)).act("write").hold("book");
		String[] kids = {"child:1", "child:8", "child:3"};

		for (int i = 0; i < 3; i++) {
			Actor kid = figure(s, "m7.k." + i, kids[i], Where.map(345.4 + i * 1.1, 86.0, 262.8 + i % 2 * 1.3, 40.0F + i * 110.0F));
			kid.act(i == 1 ? "dance" : "laugh");
			kid.scale = 0.85F + i * 0.07F;
		}

		figure(s, "m7.q.0", "fisher:2", Where.map(343.8, 86.0, 267.6, -60.0F)).act("mend").hold("net");
		figure(s, "m7.q.1", "man:7", Where.map(348.8, 86.0, 261.2, -120.0F)).act("talk");
		s.cast("ansa", Where.map(284.2, 87.0, 221.0, -150.0F)).act("write").hold("slate");
	}

	// --- Twelve -----------------------------------------------------------------------------------------------------------------------------------

	/** The bell, and all of them on the quay, their heads back. */
	private static Film begins(String id) {
		return Film.of(id).stand(LastHour::place).end(s -> Harbour7.bench().step(0.8, 0.0, 1.2).facing(-90.0F)).music("none")
				.at(0, s -> {
					LastHour.people(s);
					crowd(s);
				})
				.shot(96, Point.at(259.4, 110.6, 247.0), Point.at(263.4, 111.2, 250.2), Point.at(259.7, 110.4, 247.4), Point.at(263.4, 111.0, 250.2)).fov(0.8).fadeIn(12).without()
				.at(0, s -> s.cast("oswin", "town.tower.rope").act("ring"))
				.show(18, s -> s.sound("voyage.bell", new Vec3(263.6, 109.0, 250.2), 3.0F, 1.0F))
				.show(62, s -> s.sound("voyage.bell", new Vec3(263.6, 109.0, 250.2), 3.0F, 1.0F))
				.shot(112, Point.at(351.4, 87.3, 274.6), Point.at(341.0, 87.4, 260.6), Point.at(351.0, 87.5, 273.4), Point.at(341.0, 87.6, 260.0)).fov(0.9)
				.show(12, s -> s.sound("voyage.bell", null, 0.5F, 1.0F))
				.show(56, s -> s.sound("voyage.bell", null, 0.5F, 1.0F))
				.show(100, s -> s.sound("voyage.bell", null, 0.5F, 1.0F));
	}

	private static void crowd(VoyageSession s) {
		String[] looks = {"woman:4", "man:8", "docker:2", "old:4", "child:3", "fisher:1", "woman:9"};
		double[][] at = {{343.6, 262.0}, {345.4, 264.8}, {346.4, 268.4}, {344.6, 270.8}, {342.8, 260.0}, {347.0, 261.0}, {342.0, 271.0}};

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
				.shot(96, Point.by("mira", 0.6, 1.6, 1.6), Point.by("mira", 0.0, 1.5, 0.0), Point.by("mira", 0.5, 1.58, 1.4), Point.by("mira", 0.0, 1.5, 0.0)).fov(0.68)
				.show(4, s -> s.sound("voyage.bell", null, 0.5F, 1.0F))
				.say(30, "mira", "m7.noon.wait.1")
				// Nothing. All of it.
				.shot(124, Point.at(343.0, 87.7, 266.4), Point.at(392.0, 106.0, 252.0), Point.at(343.4, 87.7, 266.2), Point.at(392.0, 120.0, 252.0)).fov(0.94)
				.show(70, s -> s.sound("voyage.gull", null, 0.7F, 1.0F))
				.shot(150, Point.at(343.0, 87.5, 259.4), Point.at(340.4, 87.5, 261.9), Point.at(342.8, 87.5, 259.7), Point.at(340.4, 87.5, 261.9)).fov(0.74)
				.say(6, "dax", "m7.noon.wait.2")
				.say(48, "mira", "m7.noon.wait.3")
				.say(96, "dax", "m7.noon.wait.4")
				.fadeOut(20);
	}

	private static Film missed() {
		Vec3 jetty = Where.of("mist.jetty").at();
		return begins("m7.noon.station")
				.shot(84, Point.by("mira", 0.6, 1.6, 1.6), Point.by("mira", 0.0, 1.5, 0.0), Point.by("mira", 0.5, 1.58, 1.4), Point.by("mira", 0.0, 1.5, 0.0)).fov(0.68)
				.show(4, s -> s.sound("voyage.bell", null, 0.5F, 1.0F))
				.say(26, "mira", "m7.noon.station.1")
				// It comes without a sound; the sound comes after it.
				.shot(110, Point.at(577.0, 96.0, 470.0), jetty(0.0, 6.0, 0.0), Point.at(574.0, 95.0, 467.0), jetty(0.0, 4.0, 0.0)).fov(0.9).without()
				.at(20, s -> {
					s.show("mist.burnt", true);
					s.effect("blast", jetty.add(0.0, 2.0, 0.0), 6.0);
					s.effect("debris", jetty.add(0.0, 2.0, 0.0), 4.0);
				})
				.show(20, s -> s.fade(0, 2, 12, ""))
				.show(26, s -> {
					s.sound("voyage.flight_blast", null, 1.2F, 0.5F);
					s.shake(1.2, 26);
				})
				.radio(54, "kestrel", "m7.noon.station.2")
				.shot(150, Point.at(531.0, 80.4, 415.0), jetty(0.0, 1.4, 0.0), Point.at(532.4, 80.2, 417.0), jetty(0.0, 1.4, 0.0)).fov(0.86).without()
				.at(0, s -> {
					String[] looks = {"fisher:3", "woman:8", "child:2", "old:7", "fisher:6"};

					for (int i = 0; i < looks.length; i++) {
						figure(s, "m7.m." + i, looks[i], Where.map(533.6 + i * 1.7, 78.0, 418.4 + i % 2 * 0.9, 0.0F)).act(i == 1 ? "hug" : i == 4 ? "hips" : "");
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
				.shot(84, Point.by("mira", 0.6, 1.6, 1.6), Point.by("mira", 0.0, 1.5, 0.0), Point.by("mira", 0.5, 1.58, 1.4), Point.by("mira", 0.0, 1.5, 0.0)).fov(0.68)
				.show(4, s -> s.sound("voyage.bell", null, 0.5F, 1.0F))
				.say(26, "mira", "m7.noon.refuse.1")
				// In the middle of the day.
				.shot(170, Point.at(346.4, 88.0, 262.0), Point.at(392.0, 80.0, 250.0), Point.at(345.8, 88.6, 262.4), Point.at(392.0, 86.0, 250.0)).fov(0.96)
				.show(4, s -> s.sound("voyage.fog_rise", null, 0.9F, 0.9F))
				.say(70, "sefa", "m7.noon.refuse.2")
				.shot(236, Point.at(343.0, 87.5, 262.8), Point.at(340.0, 87.5, 263.6), Point.at(342.6, 87.5, 262.9), Point.at(340.0, 87.5, 263.6)).fov(0.8)
				.say(6, "kestrel", "m7.noon.refuse.3")
				.radio(84, "vane", "m7.noon.refuse.4")
				.say(168, "kestrel", "m7.noon.refuse.5")
				.fadeOut(22);

		// (Counted from the last shot.)
		for (int i = 0; i <= 40; i++) {
			double high = 66.0 + 22.5 * Math.min(1.0, i / 34.0);
			film.at(-166 + i * 5, s -> s.fogAt(high));
		}

		return film;
	}
}
