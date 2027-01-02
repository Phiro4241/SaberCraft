package com.phiro.sabercraft.voyage.quest.m9;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Warden;

/** Phase 34: the films of the ninth mission. */
public final class DuskFilms {
	/** Where one stands when its cage has come down. */
	public static final Where CAGED = Where.map(668.0, 140.0, 62.2, 0.0F);

	private DuskFilms() {
	}

	public static List<Film> all() {
		List<Film> all = new ArrayList<>(List.of(keeper(), cage(), core(), out(true), out(false)));

		for (String mate : Dusk.MATES) {
			all.add(flight(mate, false));
			all.add(flight(mate, true));
		}

		return all;
	}

	/** Where the Falcon lets each of them off: where it hovers there (its ramp to the edge), and the way to it (tick, x, y, z), the last leg; the way it comes nose first. */
	private record Drop(Where hover, double from, double[][] way, Point[] wide, Point[] foot, double[][] away) {
	}

	private static Drop drop(String mate) {
		double[][] south = {{0, 742.0, 116.0, 222.0}, {54, 716.0, 126.0, 178.0}, {44, 699.0, 138.0, 147.0}, {52, 692.6, 140.6, 132.4}};
		double[][] out = {{46, 692.6, 139.0, 150.0}, {50, 706.0, 126.0, 196.0}, {60, 748.0, 112.0, 272.0}};
		Point[] cliff = {Point.at(748.0, 157.0, 172.0), Point.at(698.0, 138.0, 136.0), Point.at(738.0, 153.0, 164.0), Point.at(690.0, 141.0, 122.0)};
		return switch (mate) {
			// Below the wall of the laundry, on the ledge in the west.
			case "rorrak" -> new Drop(Where.map(591.0, 131.8, 55.0, 90.0F), -90.0, new double[][] {{0, 592.0, 118.0, 178.0}, {52, 566.0, 125.0, 118.0}, {48, 570.0, 131.0, 74.0}, {50, 591.0, 131.8, 55.0}},
					new Point[] {Point.at(548.0, 150.0, 18.0), Point.at(588.0, 131.0, 72.0), Point.at(556.0, 147.0, 24.0), Point.at(600.0, 134.0, 54.0)},
					new Point[] {Point.near("", 3.3, 1.7, -1.7), Point.near("", -6.0, 1.5, 2.2), Point.near("", 3.0, 1.6, -1.6), Point.near("", -7.0, 1.9, 2.4)},
					new double[][] {{46, 573.0, 130.0, 55.0}, {50, 536.0, 120.0, 72.0}, {60, 470.0, 110.0, 118.0}});
			// On the slope before the staff's door.
			case "hale" -> new Drop(Where.map(751.0, 139.4, 36.4, -90.0F), 90.0, new double[][] {{0, 798.0, 128.0, 140.0}, {54, 800.0, 144.0, 82.0}, {46, 780.0, 146.0, 44.0}, {50, 751.0, 139.4, 36.4}},
					new Point[] {Point.at(786.0, 160.0, -6.0), Point.at(772.0, 142.0, 52.0), Point.at(780.0, 157.0, 0.0), Point.at(742.0, 141.0, 42.0)},
					new Point[] {Point.near("", -3.3, 1.8, 1.9), Point.near("", 6.0, 1.5, -1.8), Point.near("", -3.0, 1.7, 1.8), Point.near("", 7.0, 2.0, -2.0)},
					new double[][] {{46, 769.0, 141.0, 36.4}, {50, 800.0, 146.0, 60.0}, {60, 830.0, 128.0, 140.0}});
			case "tamsin" -> new Drop(Where.map(692.6, 140.6, 132.4, 0.0F), 180.0, south, cliff,
					new Point[] {Point.near("", -1.2, 1.8, -3.4), Point.near("", 6.0, 1.2, 4.0), Point.near("", -1.0, 1.7, -3.2), Point.near("", 7.0, 1.6, 4.4)}, out);
			default -> new Drop(Where.map(692.6, 140.6, 132.4, 0.0F), 180.0, south, cliff,
					new Point[] {Point.near("", -2.9, 1.8, -2.9), Point.near("", 1.8, 1.4, 6.0), Point.near("", -2.6, 1.7, -2.7), Point.near("", 2.0, 1.9, 7.0)}, out);
		};
	}

	private static final Vec3[] CHASED = {new Vec3(806.0, 106.0, 342.0), new Vec3(771.0, 108.0, 279.0), new Vec3(742.0, 114.0, 222.0), new Vec3(716.0, 122.0, 170.0)};

	private static Track chased() {
		return Track.flight(CHASED[0].x, CHASED[0].y, CHASED[0].z).to(50, CHASED[1].x, CHASED[1].y, CHASED[1].z).to(50, CHASED[2].x, CHASED[2].y, CHASED[2].z).to(60, CHASED[3].x, CHASED[3].y, CHASED[3].z);
	}

	private static Actor falcon(VoyageSession s, Track track) {
		Vec3 at = track.at(0.0F);
		Actor falcon = s.cast("m9.falcon", "falcon", Where.map(at.x, at.y, at.z, track.way(0.0F, 0.0F)[0]));
		falcon.state = 2;
		falcon.endRide();
		falcon.ride(track, null);
		return falcon;
	}

	private static void gone(VoyageSession s) {
		Actor falcon = s.actor("m9.falcon");

		if (falcon != null) {
			s.remove(falcon);
		}
	}

	/** Which film shows the flight there. */
	public static String flown(VoyageSession s) {
		return "m9.flight." + Dusk.mate(s) + (s.has("c2.fleet.station") ? ".strike" : "");
	}

	/** Low over the fog towards the house in its lamps; up to the cliff, where it brakes, swings round and lets two off; then these two on foot, and it is gone. */
	private static Film flight(String mate, boolean strike) {
		Drop drop = drop(mate);
		Film film = Film.of("m9.flight." + mate + (strike ? ".strike" : ""))
				.stand(WaysIn::start)
				.end(WaysIn::start)
				.music("music.voyage_dusk")
				.shot(120, Point.by("m9.falcon", 9.0, 7.0, -30.0), Point.by("m9.falcon", -1.0, 3.0, 40.0), Point.by("m9.falcon", 5.0, 6.0, -25.0), Point.by("m9.falcon", -1.0, 4.0, 40.0))
				.free().without().fadeIn(24).fov(0.92, 0.84)
				.at(0, s -> falcon(s, chased()))
				.show(6, s -> s.sound("voyage.falcon_land", CHASED[1], 2.0F, 1.1F))
				.radio(20, "dax", "m9.flight.1");

		if (strike) {
			film.shot(130, Point.at(742, 170, 150), Point.at(700, 141, 100), Point.at(736, 166, 144), Point.at(690, 141, 100))
					.free().without()
					.at(0, s -> gone(s))
					.radio(4, "vane", "m9.flight.strike");

			double[][] hits = {{698, 104}, {682, 109}, {712, 99}, {660, 109}, {722, 104}};

			for (int i = 0; i < hits.length; i++) {
				Vec3 at = new Vec3(hits[i][0], 140.5, hits[i][1]);
				film.show(66 + i * 9, s -> {
					com.phiro.sabercraft.voyage.fight.Fx.draw(s, "bolt", at.add(30.0, 90.0, 20.0), at, 0.5, 7, 0x80FF9A);
					s.after(5, () -> {
						s.effect("blast", at, 2.4);
						s.effect("debris", at, 1.6);
						s.sound("ship.explode", at, 2.0F, 0.9F);
						s.shake(1.0, 16);
					});
				});
			}
		}

		film.shot(176, drop.wide[0], drop.wide[1], drop.wide[2], drop.wide[3])
				.free().without().fov(0.9, 0.8)
				.at(0, s -> {
					Vec3 from = new Vec3(drop.way[0][1], drop.way[0][2], drop.way[0][3]);
					Vec3 last = chased().at(120.0F);

					// (Seen from over there now, and still where it was.)
					if (!strike && last.distanceTo(from) < 40.0) {
						from = last;
					}

					Track in = Track.flight(from.x, from.y, from.z);

					for (int i = 1; i < drop.way.length; i++) {
						in.to((int) drop.way[i][0], drop.way[i][1], drop.way[i][2], drop.way[i][3]);
					}

					falcon(s, in.stops().arrives(drop.from).swing(92, 156, 180.0));
				})
				.show(70, s -> s.sound("voyage.falcon_land", drop.hover.at(), 2.0F, 1.0F))
				.radio(12, "thorne", "m9.flight.2")
				.shot(112, drop.foot[0], drop.foot[1], drop.foot[2], drop.foot[3])
				.fov(0.94)
				.at(0, s -> {
					Where me = WaysIn.start(s);
					Actor along = s.cast(Dusk.mate(s), beside(s, me));
					along.act("lookout");
					Vec3 at = drop.hover.at();
					Track out = Track.flight(at.x, at.y, at.z);

					for (double[] leg : drop.away) {
						out.to((int) leg[0], leg[1], leg[2], leg[3]);
					}

					falcon(s, out.starts().heading(drop.hover.yaw(), Double.NaN));
				})
				.show(2, s -> s.sound("voyage.falcon_start", drop.hover.at(), 1.6F, 1.1F))
				.radio(8, "dax", "m9.flight.3")
				.title(38, 64, "quest.m9", "")
				.at(111, s -> gone(s))
				.fadeOut(10);
		return film;
	}

	/** Where there is ground beside the player: at the right, else at the left. */
	private static Where beside(VoyageSession s, Where me) {
		for (double side : new double[] {-1.2, 1.2, -0.8, 0.8}) {
			for (double ahead : new double[] {-0.5, 0.2, 0.8}) {
				Where where = me.step(side, 0.0, ahead);
				double floor = s.ways(where.place()).floor(where.at().x, where.at().y, where.at().z, 0.8);

				if (!Double.isNaN(floor)) {
					return where.step(0.0, floor - where.at().y, 0.0);
				}
			}
		}

		return me.step(0.0, 0.0, -0.8);
	}

	/** What hangs under the roof of the hall. */
	private static Film keeper() {
		return Film.of("m9.keeper")
				.stand(s -> Where.map(668.0, 140.0, 55.0, 0.0F))
				.end("dusk.warden.in")
				.music("music.voyage_omen")
				.shot(74, Point.at(668.0, 141.0, 61.5), Point.at(668.0, 141.7, 53.0), Point.at(668.0, 140.9, 63.5), Point.at(668.0, 141.8, 53.0))
				.fadeIn(10)
				.at(0, s -> {
					Actor warden = s.cast("warden", "warden", Where.map(668.0, 145.6, 76.5, 180.0F));
					warden.hold("rail:151.50");
					warden.attentive = false;
				})
				// (Both leaves come out of the wall behind one's back, and meet.)
				.at(14, s -> s.show("dusk.door.4", false))
				.show(44, s -> s.sound("voyage.door_heavy", new Vec3(668.0, 141.0, 50.0), 1.2F, 0.7F))
				.shot(86, Point.at(664.6, 140.6, 58.4), Point.at(668.0, 147.2, 70.0), Point.at(665.2, 140.6, 59.4), Point.at(666.4, 149.0, 74.0))
				.fov(1.05, 0.9)
				.show(6, s -> s.sound("voyage.warden_rail", new Vec3(668.0, 149.0, 74.0), 1.6F, 0.8F))
				.at(6, s -> {
					Track track = Track.from(668.0, 145.6, 76.5);

					for (int i = 1; i <= 7; i++) {
						double a = Math.PI / 2.0 + i * 0.36;
						track.to(11, 668.0 + Math.cos(a) * 10.5, 145.6, 66.0 + Math.sin(a) * 10.5);
					}

					s.actor("warden").ride(track.level(), null);
				})
				.shot(64, Point.near("warden", 4.2, -1.2, -2.6), Point.near("warden", 0.0, 1.0, 0.0), Point.near("warden", 3.4, -0.6, -2.2), Point.near("warden", 0.0, 1.2, 0.0))
				.fov(0.8)
				.at(0, s -> s.actor("warden").endRide())
				.show(8, s -> s.sound("voyage.probe_alert", new Vec3(660.0, 146.0, 60.0), 1.4F, 0.5F))
				.show(30, s -> s.sound("voyage.warden_beam", new Vec3(660.0, 146.0, 60.0), 1.0F, 0.8F))
				.shot(60, Point.by("", 1.7, 2.3, -3.4), Point.near("warden", 0.0, 0.8, 0.0), Point.by("", 1.4, 2.1, -2.9), Point.near("warden", 0.0, 0.8, 0.0))
				.show(20, s -> s.sound("story.siren"))
				.fadeOut(6);
	}

	/** It has fallen from its rail, and does what it was built for. */
	private static Film cage() {
		return Film.of("m9.cage")
				.stand(s -> CAGED)
				.end(s -> CAGED)
				.shot(46, Point.at(665.7, 140.5, 63.4), Point.at(668.0, 141.6, 66.0), Point.at(665.9, 140.45, 63.0), Point.at(668.0, 142.0, 66.0))
				.fov(0.86)
				.at(0, s -> {
					Actor warden = s.cast("warden", "warden", Where.map(668.0, 140.0, 66.0, 180.0F));
					warden.attentive = false;
					warden.state = Warden.FLOOR | Warden.MOOD * 3 | Warden.DAMAGE * 2 | Warden.ARM << 4;
					warden.act("shake");
				})
				.show(4, s -> s.sound("voyage.warden_rail", new Vec3(668.0, 141.0, 66.0), 1.3F, 0.5F))
				.show(6, s -> s.effect("sparks", new Vec3(668.0, 142.4, 66.0), 1.2))
				.show(26, s -> s.sound("voyage.probe_alert", new Vec3(668.0, 141.0, 66.0), 1.4F, 0.5F))
				.show(30, s -> s.sound("voyage.winch", new Vec3(668.0, 148.0, 66.0), 1.4F, 0.6F))
				.shot(82, Point.at(676.4, 147.2, 56.6), Point.at(667.6, 141.4, 65.0), Point.at(675.4, 146.6, 55.6), Point.at(667.6, 141.4, 64.8))
				.free().fov(0.9, 0.84)
				.at(0, s -> {
					Keeper.falls(s);
					s.actor("warden").act("scan");
				})
				.at(9, Keeper::shut)
				.show(9, s -> {
					s.sound("voyage.crab_slam", new Vec3(668.0, 141.0, 66.0), 1.5F, 0.7F);
					s.sound("voyage.door_heavy", new Vec3(668.0, 141.0, 66.0), 1.5F, 0.6F);
					s.effect("dust", new Vec3(664.4, 140.4, 62.4), 2.6);
					s.effect("dust", new Vec3(671.6, 140.4, 69.6), 2.6);
					s.effect("dust", new Vec3(671.6, 140.4, 62.4), 2.6);
					s.shake(1.6, 22);
				})
				.radio(22, "thorne", "m9.voice.cage")
				.shot(40, Point.by("", 1.1, 2.0, -0.8), Point.near("warden", 0.0, 0.9, 0.0), Point.by("", 0.9, 1.9, -0.6), Point.near("warden", 0.0, 1.0, 0.0))
				.at(6, s -> s.actor("warden").act("ready"))
				.fadeOut(4);
	}

	/** Where she stands at the opened floor, the core in her outstretched hand over it, and where the player stands across from her. */
	private static final Where HATCH = Where.map(668.0, 158.0, 63.62, 0.0F);
	private static final Vec3 OVER = new Vec3(668.1, 158.9, 64.25);
	private static final Vec3 SHAFT = new Vec3(668.0, 154.6, 66.0);
	private static final Vec3 HALL = new Vec3(668.0, 139.6, 66.0);

	/**
	 * She takes it out of its place, and what the threat is can be seen in one picture before anybody gives way to it: the hand,
	 * the core that hangs from it, the open floor with the burning reactor far below, and the player across from her, who puts the
	 * blade away. Then she goes, and one sees where and with what; nothing of it happens behind a black picture.
	 */
	private static Film core() {
		return Film.of("m9.core")
				.stand(s -> Where.map(669.4, 158.0, 71.4, 175.0F))
				.end(s -> Where.map(669.2, 158.0, 70.4, 150.0F))
				.music("music.voyage_thorne")
				.great()
				.shot(66, Point.at(661.4, 159.5, 69.6), Point.at(667.6, 159.2, 70.4), Point.at(661.9, 159.6, 67.6), Point.at(668.0, 159.3, 64.6))
				.fadeIn(8)
				.at(0, s -> {
					Tea.shuttle(s);
					Tea.host(s).hold("");
					Actor thorne = s.actor("thorne");
					thorne.at(Where.map(666.5, 158.0, 70.4, 180.0F));
					thorne.pose(Actor.Pose.STAND).act("");
				})
				.at(4, s -> s.walk(s.actor("thorne"), Where.map(667.6, 158.0, 60.4, 180.0F), 2.3, null))
				.say(8, "thorne", "m9.core.1")
				// The stand, its claws, her hands: they close round it, it comes loose, she lifts it out.
				.shot(84, Point.at(665.9, 159.55, 57.2), Point.at(668.05, 159.12, 58.8), Point.at(666.3, 159.5, 57.0), Point.at(668.05, 159.22, 58.9))
				.fov(0.62, 0.54)
				.at(0, s -> {
					Actor thorne = s.actor("thorne");
					thorne.at(Where.map(668.0, 158.0, 59.26, 180.0F));
					thorne.hold("core").act("!takecore");
					Shaft.claws(s, 24, 34);
				})
				.show(6, s -> s.sound("voyage.arc_charge", new Vec3(668.0, 159.0, 58.6), 1.0F, 0.7F))
				.at(40, s -> {
					s.showNow("dusk.alarm", true);
					s.show("dusk.core.gone", true);
					s.showNow("dusk.core.loose", false);
					s.sound("ship.power_down");
				})
				// The hatch before her feet, shut; the lever at its edge.
				.shot(78, Point.at(665.0, 159.3, 68.5), Point.at(668.3, 158.5, 64.3), Point.at(665.3, 160.0, 69.0), Point.at(668.1, 158.1, 65.2))
				.ease(Film.Ease.SMOOTH).fov(0.8, 0.86)
				.at(0, s -> {
					s.dismiss("m9.shaft.claws");
					Shaft.clears(s);
					Shaft.ready(s);
					Actor thorne = s.actor("thorne");
					thorne.at(HATCH);
					thorne.hold("corehand").act("!pulllever");
					Shaft.lever(s, 12);
				})
				.show(26, s -> Shaft.opens(s))
				.at(62, s -> s.actor("thorne").act("!overhang"))
				// What she has set going, from below: the floor of the hall opens over the fire, and the pipe comes down to it.
				.shot(72, Point.at(660.2, 141.5, 74.4), Point.at(667.6, 145.6, 66.2), Point.at(660.6, 141.7, 73.7), Point.at(668.0, 142.4, 66.0))
				.ease(Film.Ease.SMOOTH).free().without().fov(0.98, 0.86)
				.at(0, s -> Shaft.falls(s))
				.show(10, s -> s.effect("furnace", HALL, 1.6))
				.show(26, s -> s.effect("furnace", HALL, 1.8))
				// Down past her hand, through the pipe and into the fire; only then back until the player is in the picture too.
				.shot(96, Point.at(667.3, 162.3, 66.9), Point.at(668.0, 150.0, 65.9), Point.at(661.9, 161.5, 66.9), Point.at(668.0, 158.4, 66.3))
				.ease(Film.Ease.SMOOTH).free().fov(0.9, 0.86)
				.at(0, s -> {
					Shaft.open(s);
					Actor thorne = s.actor("thorne");
					thorne.at(HATCH);
					thorne.hold("corehand").act("!overhang");
					Kit.hands(s, true);
					s.stand(Where.map(668.7, 158.0, 70.3, 176.0F));
				})
				.show(0, s -> {
					s.effect("furnace", SHAFT, 1.2);
					s.sound("voyage.reactor_fail", SHAFT, 0.9F, 0.8F);
				})
				.show(24, s -> s.effect("furnace", SHAFT, 1.2))
				.show(48, s -> s.effect("furnace", SHAFT, 1.4))
				.show(72, s -> s.effect("furnace", SHAFT, 1.5))
				.say(34, "thorne", "m9.core.2")
				.show(66, s -> s.pace(new Vec3(668.5, 158.0, 69.3), 16))
				.glide(176, Point.at(662.5, 161.0, 66.7), Point.at(668.0, 158.6, 66.1))
				.free().fov(0.86, 0.74)
				.show(0, s -> s.effect("furnace", SHAFT, 1.6))
				// Her fingers open for a moment, and close again.
				.at(8, s -> s.actor("thorne").act("!letslip"))
				.show(10, s -> {
					s.sound("voyage.arc_charge", OVER, 1.0F, 1.5F);
					s.effect("electric", OVER, 0.7);
					s.effect("furnace", SHAFT, 2.0);
					s.shake(0.35, 8);
				})
				.at(18, s -> Kit.hands(s, false))
				.at(24, s -> com.phiro.sabercraft.voyage.quest.Sit.gesture(s, 1))
				.show(30, s -> s.pace(new Vec3(668.7, 158.0, 70.5), 22))
				.show(36, s -> s.effect("furnace", SHAFT, 1.5))
				.say(40, "thorne", "m9.core.2b")
				.at(52, s -> s.actor("thorne").act("!overhang"))
				.show(58, s -> s.effect("furnace", SHAFT, 1.5))
				.show(80, s -> s.effect("furnace", SHAFT, 1.6))
				.show(102, s -> s.effect("furnace", SHAFT, 1.5))
				.show(124, s -> s.effect("furnace", SHAFT, 1.6))
				.show(146, s -> s.effect("furnace", SHAFT, 1.5))
				// The open floor lies between them; behind her a door, and behind that her ship.
				.shot(84, Point.at(670.6, 160.1, 72.2), Point.at(666.0, 158.9, 59.0), Point.at(670.3, 160.0, 71.4), Point.at(664.6, 159.0, 56.0))
				.fov(0.84, 0.76)
				.at(0, s -> {
					com.phiro.sabercraft.voyage.quest.Sit.gesture(s, 0);
					s.stand(Where.map(668.7, 158.0, 70.5, 170.0F));
					Actor thorne = s.actor("thorne");
					thorne.at(Where.map(667.4, 158.0, 62.6, 0.0F));
					thorne.act("").hold("core");
				})
				.show(0, s -> s.effect("furnace", SHAFT, 1.5))
				.say(4, "thorne", "m9.core.2c")
				.at(18, s -> {
					s.showNow("dusk.deck.north", true);
					s.walk(s.actor("thorne"), Where.map(663.8, 158.0, 55.0, 159.0F), 2.9, null);
				})
				.show(30, s -> s.effect("furnace", SHAFT, 1.6))
				.show(56, s -> s.effect("furnace", SHAFT, 1.5))
				// Out on the deck: up the ramp into the light of its hold.
				.shot(70, Point.at(666.3, 157.5, 47.4), Point.at(661.6, 157.5, 51.3), Point.at(665.9, 157.4, 47.1), Point.at(660.4, 158.2, 51.6))
				.ease(Film.Ease.SMOOTH).without().free().fov(0.9, 0.84)
				.at(0, s -> {
					s.showNow("dusk.deck.north", false);
					Tea.shuttle(s).progress = 0.22F;
					s.actor("thorne").ride(Track.from(663.4, 158.0, 53.9).to(8, 662.95, 157.0, 52.6).to(8, 662.5, 156.1, 51.4).to(7, 662.75, 156.0, 50.5).to(7, 662.1, 156.35, 50.6).to(10, 660.9, 157.15, 51.05).to(15, 659.1, 158.4, 51.75).to(8, 658.1, 158.4, 52.13).walks(),
							() -> s.dismiss("thorne"));
				})
				// The ramp shuts, its jets blow the dust off the deck, and it lifts.
				.shot(104, Point.at(669.6, 158.3, 41.4), Point.at(659.6, 158.8, 51.6), Point.at(670.0, 158.9, 41.0), Point.near("m9.shuttle", 0.0, 2.2, 0.0))
				.ease(Film.Ease.IN).without().free().fov(0.84, 0.9)
				.at(0, s -> {
					s.dismiss("thorne");
					Tea.shuttle(s).state = 8;
				})
				.show(0, s -> s.sound("ship.ramp", SHUTTLE.at(), 1.3F, 0.9F))
				.at(20, s -> Tea.shuttle(s).progress = 0.6F)
				.show(18, s -> s.sound("voyage.ship_start", SHUTTLE.at(), 1.5F, 1.0F))
				.at(36, s -> Tea.shuttle(s).progress = 1.0F)
				.at(46, s -> {
					Actor shuttle = Tea.shuttle(s);
					// (Its legs stay out until it is over the railing, and its wings up until it is past the masts.)
					shuttle.state = 2 | 4 | 8 | 16;
					// It rises beside the round room, turns on the spot and goes out through the nearest gap between two masts:
					// over their lower ring, under the upper one, and no wire crosses its way.
					shuttle.ride(Track.flight(SHUTTLE.at().x, SHUTTLE.at().y, SHUTTLE.at().z).starts().heading(150.0, 0.0).swing(-2, -1, 99.0).swing(2, 58, -99.0)
							.to(46, 657.0, 156.2, 50.6).to(30, 655.5, 156.6, 44.3).to(26, 656.5, 158.4, 33.0).to(26, 664.0, 161.0, 18.0).to(28, 684.0, 165.0, 2.0).to(34, 724.0, 172.0, -12.0)
							.to(50, 800.0, 184.0, -30.0).to(60, 920.0, 200.0, -40.0).lift(4, 48, 6.6), null);
				})
				.at(84, s -> Tea.shuttle(s).state = 2 | 8 | 16)
				.show(28, s -> blown(s, 0.3))
				.show(34, s -> blown(s, 0.5))
				.show(40, s -> blown(s, 0.8))
				.show(45, s -> blown(s, 1.0))
				.show(50, s -> blown(s, 1.0))
				.show(55, s -> blown(s, 0.9))
				.show(60, s -> blown(s, 0.6))
				.show(66, s -> blown(s, 0.3))
				.show(60, s -> s.sound("ship.flyby_heavy", SHUTTLE.at(), 1.5F, 0.8F))
				// From beside the round room one sees it go: between the masts, out over the ice and away.
				.shot(122, Point.at(649.8, 160.6, 60.2), Point.near("m9.shuttle", 0.0, 2.6, 0.0), Point.at(649.6, 160.9, 60.6), Point.near("m9.shuttle", 0.0, 1.0, 0.0))
				.ease(Film.Ease.SMOOTH).without().free().fov(0.86, 0.8)
				.at(40, s -> Tea.shuttle(s).state = 2 | 8)
				.show(0, s -> s.effect("furnace", SHAFT, 1.6))
				.show(26, s -> s.effect("furnace", SHAFT, 1.7))
				.show(52, s -> s.effect("furnace", SHAFT, 1.8))
				.radio(12, "thorne", "m9.core.3")
				// What she left behind burns below the player's feet.
				.shot(112, Point.at(671.3, 162.6, 70.2), Point.at(668.0, 155.0, 65.4), Point.at(670.4, 162.0, 69.2), Point.at(668.0, 153.0, 65.8))
				.free().fov(0.9, 0.8)
				.at(0, s -> s.stand(Where.map(668.5, 158.0, 69.6, 176.0F)))
				.show(0, s -> {
					s.effect("furnace", SHAFT, 2.0);
					s.sound("voyage.reactor_fail", SHAFT, 1.2F, 0.7F);
				})
				.show(24, s -> s.effect("furnace", SHAFT, 2.1))
				.show(48, s -> s.effect("furnace", SHAFT, 2.2))
				.show(50, s -> s.shake(0.5, 24))
				.show(72, s -> s.effect("furnace", SHAFT, 2.3))
				.show(96, s -> s.effect("furnace", SHAFT, 2.4))
				.radio(4, "thorne", "m9.core.4")
				.fadeOut(8);
	}

	/** What the jets of her ship blow off the deck. */
	private static void blown(VoyageSession s, double near) {
		double a = s.random.nextDouble() * Math.PI * 2.0;
		s.effect("dust", SHUTTLE.at().add(Math.cos(a) * 4.2, 0.2, Math.sin(a) * 4.2), 0.5 + 1.6 * near);
	}

	/** Her ship on the deck: its ramp lies before the steps of the north-western door. */
	static final Where SHUTTLE = Where.map(657.86, 156.0, 52.21, -111.0F);

	/** Up and away, and what the sky does then. */
	private static Film out(boolean open) {
		Film film = Film.of(open ? "m9.out.open" : "m9.out.seal")
				// (Beside the ramp, one hand towards the ship: in with all of you.)
				.stand(s -> Where.map(700.9, 140.0, 102.4, -77.0F))
				.end("falcon.outside")
				.music("none")
				.sheathed()
				.shot(Out.BOARDING - 22, Point.at(698.6, 141.7, 110.4), Point.at(703.6, 141.3, 103.2), Point.at(699.6, 141.7, 110.2), Point.at(704.6, 141.6, 103.0))
				.at(0, s -> {
					com.phiro.sabercraft.voyage.quest.Sit.gesture(s, 1);
					Out.boards(s);
				})
				.radio(8, "dax", "m9.out.1")
				.glide(58, Point.at(700.2, 141.7, 109.8), Point.at(705.0, 141.7, 103.0))
				.at(0, s -> {
					com.phiro.sabercraft.voyage.quest.Sit.gesture(s, 0);
				})
				.show(18, s -> s.pace(new Vec3(Out.RAMP_X - 0.2, 140.0, Out.RAMP_Z), 26))
				.radio(4, "me", "m9.out.2")
				.shot(120, Point.at(676, 146, 128), Point.at(710, 143, 99), Point.at(672, 154, 134), Point.near("m9.falcon", 0.0, 0.0, 0.0))
				.free().without().fov(0.95, 1.0)
				.at(0, s -> {
					Out.CREW.forEach(s::away);
					Actor falcon = s.actor("m9.falcon") != null ? s.actor("m9.falcon") : s.cast("m9.falcon", "falcon", Out.PAD);
					falcon.state = 0;
				})
				// (The ramp shuts first.)
				.at(14, s -> {
					Actor falcon = s.actor("m9.falcon");
					falcon.state = 2;
					falcon.ride(Track.flight(712.0, 140.0, 99.0).heading(-90.0, 0.0).to(52, 735.0, 143.0, 101.0).to(32, 766.0, 150.0, 126.0).to(30, 758.0, 157.0, 176.0).to(32, 708.0, 162.0, 216.0).to(40, 640.0, 167.0, 270.0).to(56, 556.0, 173.0, 346.0).lift(4, 62, 12.0), null);
				})
				.show(2, s -> s.sound("voyage.door_heavy", new Vec3(705.0, 141.0, 103.6), 1.4F, 1.1F))
				.show(12, s -> s.sound("voyage.falcon_start", new Vec3(712.0, 142.0, 99.0), 2.0F, 1.0F));

		if (open) {
			film.at(6, s -> {
				// They stand on the pad's edge and look after it; the lamps go out wing by wing.
				for (int i = 0; i < 7; i++) {
					Actor one = s.cast("left." + i, i % 2 == 0 ? "patient:" + (3 + i * 5) : "scientist:" + (2 + i), Where.map(686.0 + i * 1.5, 140.0, 106.4 + i % 3 * 0.8, 150.0F + i * 9.0F));
					one.act(i % 3 == 0 ? "warm" : "lookout");
				}
			});
		}

		return film.shot(130, Point.at(604, 190, 214), Point.at(668, 150, 100), Point.at(596, 194, 224), Point.at(680, 120, 220))
				.free().without().ease(Film.Ease.SMOOTH)
				.at(20, s -> s.showNow("dusk.alarm", false))
				.at(24, s -> s.showNow("dusk.dark", true))
				.show(24, s -> s.sound("ship.power_down"))
				.radio(40, "dax", "m9.out.3")
				.shot(150, Point.at(640, 178, 300), Point.at(690, 60, 356), Point.at(650, 168, 312), Point.at(690, 40, 360))
				.free().without().fov(1.0, 0.86)
				.at(0, s -> s.showNow("choir.light", true))
				.at(1, s -> s.showNow("choir.awake", true))
				.show(10, s -> s.sound("voyage.choir_awake"))
				.show(12, s -> below(s, 12.0))
				.show(34, s -> below(s, 26.0))
				.show(56, s -> below(s, 44.0))
				.show(78, s -> below(s, 60.0))
				.show(100, s -> below(s, 70.0))
				.show(122, s -> below(s, 74.0))
				.radio(26, "me", "m9.out.4")
				.show(90, s -> s.sound("voyage.singer_deep"))
				.fadeOut(20);
	}

	/** The light of the choir, seen from above: it comes up through the fog, wider every time. */
	private static void below(VoyageSession s, double size) {
		double fog = VoyageSession.tideHeight(s.tide()) + 0.6;
		s.effect("deeplight", new Vec3(690.0, fog, 356.0), size);
		s.effect("deeplight", new Vec3(690.0 - size * 0.2, fog + 0.4, 356.0 + size * 0.3), size * 0.45);
		s.effect("deeplight", new Vec3(690.0 + size * 0.35, fog + 0.8, 356.0 - size * 0.1), size * 0.3);
	}
}
