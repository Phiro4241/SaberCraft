package com.phiro.sabercraft.voyage.quest.m9;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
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
		return List.of(flight(false), flight(true), keeper(), cage(), core(), out(true), out(false));
	}

	/** Low over the fog, up along the cliff, the house in its lamps; then two on foot. */
	private static Film flight(boolean strike) {
		Film film = Film.of(strike ? "m9.flight.strike" : "m9.flight")
				.stand(WaysIn::start)
				.end(WaysIn::start)
				.music("music.voyage_dusk")
				.shot(130, Point.at(714, 122, 214), Point.at(690, 134, 150), Point.at(708, 128, 204), Point.at(668, 150, 80))
				.free().without().fadeIn(24).fov(0.92, 0.84)
				.at(0, s -> {
					Actor falcon = s.cast("m9.falcon", "falcon", Where.map(790.0, 112.0, 300.0, 140.0F));
					falcon.state = 2;
					falcon.ride(Track.flight(790.0, 110.0, 300.0).to(50, 724.0, 118.0, 226.0).to(50, 664.0, 126.0, 176.0).to(50, 610.0, 142.0, 118.0).to(60, 560.0, 154.0, 60.0).to(100, 445.0, 196.0, -55.0).to(300, 100.0, 262.0, -400.0), null);
				})
				.show(20, s -> s.sound("voyage.falcon_land", new Vec3(700.0, 124.0, 200.0), 2.0F, 1.1F))
				.radio(34, "dax", "m9.flight.1");

		if (strike) {
			film.shot(130, Point.at(742, 170, 150), Point.at(700, 141, 100), Point.at(736, 166, 144), Point.at(690, 141, 100))
					.free().without()
					.radio(4, "mira", "m9.flight.strike");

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

		film.shot(142, Point.at(700, 157, 142), Point.at(668, 150, 92), Point.at(690, 153, 136), Point.at(668, 147, 96))
				.free().without().ease(Film.Ease.EVEN)
				.radio(12, "thorne", "m9.flight.2")
				.shot(96, Point.by("", 1.2, 1.8, 3.2), Point.by("", -0.2, 1.4, 0.0), Point.by("", 0.8, 1.5, 2.9), Point.by("", -0.3, 1.5, 0.0))
				.fov(0.86)
				.at(0, s -> {
					Where me = WaysIn.start(s);
					Actor mate = s.cast(Dusk.mate(s), beside(s, me));
					mate.act("lookout");
					Actor falcon = s.actor("m9.falcon");

					if (falcon != null) {
						s.remove(falcon);
					}
				})
				.radio(8, "dax", "m9.flight.3")
				.title(34, 60, "quest.m9", "")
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
				.at(30, s -> {
					s.show("dusk.door.4", false);
					s.sound("voyage.door_heavy", new Vec3(668.0, 141.0, 50.0), 1.6F, 0.7F);
					s.shake(0.5, 10);
				})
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

	/** She takes it out of its place, and the light goes with it. */
	private static Film core() {
		return Film.of("m9.core")
				.stand(s -> Where.map(669.4, 158.0, 71.4, 175.0F))
				.end(s -> Where.map(669.2, 158.0, 70.4, 150.0F))
				.music("music.voyage_thorne")
				.great()
				.shot(84, Point.at(661.4, 159.5, 69.6), Point.at(667.6, 159.2, 72.4), Point.at(661.8, 159.6, 68.4), Point.at(668.0, 159.4, 68.6))
				.fadeIn(8)
				.at(0, s -> {
					Tea.host(s).hold("cup");
				})
				.at(14, s -> {
					Actor thorne = s.actor("thorne");
					thorne.at(Where.map(666.4, 158.0, 71.8, 180.0F));
					thorne.pose(Actor.Pose.STAND).hold("").act("");
				})
				.at(30, s -> s.walk(s.actor("thorne"), Where.map(668.0, 158.0, 60.2, 180.0F), 1.5, null))
				.shot(112, Point.at(664.9, 159.3, 56.6), Point.at(668.0, 159.5, 60.0), Point.at(665.5, 159.4, 57.2), Point.at(668.0, 159.6, 60.2))
				.fov(0.82, 0.74)
				.at(0, s -> s.actor("thorne").act("warm"))
				.say(12, "thorne", "m9.core.1")
				.show(92, s -> s.sound("voyage.arc_charge", new Vec3(668.0, 159.0, 58.6), 1.0F, 0.7F))
				.shot(120, Point.at(669.7, 159.8, 66.6), Point.at(668.05, 159.4, 61.0), Point.at(669.3, 159.65, 65.2), Point.at(668.05, 159.45, 61.0))
				.fov(0.72, 0.68).free()
				.at(0, s -> {
					s.show("dusk.core.gone", true);
					Actor thorne = s.actor("thorne");
					thorne.at(Where.map(668.0, 158.0, 61.0, 0.0F));
					thorne.act("").hold("core");
					s.sound("ship.power_down");
				})
				.say(16, "thorne", "m9.core.2")
				.black(46)
				.at(0, s -> {
					s.showNow("dusk.dark", true);
					s.dismiss("thorne");
					s.sound("voyage.coupling_burst", new Vec3(668.0, 159.0, 60.0), 0.8F, 0.6F);
				})
				.show(18, s -> s.sound("voyage.door_imp"))
				// Two chairs, and behind the windows somebody who does not look back.
				.shot(150, Point.at(668.3, 159.8, 64.4), Point.at(668.0, 160.0, 80.0), Point.at(668.2, 159.6, 66.4), Point.at(668.0, 160.4, 82.0))
				.fadeIn(16).without().free().fov(0.88, 0.78)
				.at(0, s -> {
					Actor shuttle = s.cast("m9.shuttle", "shuttle", Where.map(704.0, 143.0, 112.0, 60.0F));
					shuttle.state = 2;
					shuttle.ride(Track.flight(704.0, 143.0, 112.0).to(46, 688.0, 153.0, 113.0).to(54, 666.0, 160.6, 113.0).to(54, 636.0, 167.0, 119.0).to(50, 590.0, 173.0, 142.0), null);
				})
				.show(4, s -> s.sound("ship.flyby_heavy", new Vec3(670.0, 160.0, 100.0), 1.4F, 0.8F))
				.radio(40, "thorne", "m9.core.3")
				.fadeOut(10);
	}

	/** Up and away, and what the sky does then. */
	private static Film out(boolean open) {
		Film film = Film.of(open ? "m9.out.open" : "m9.out.seal")
				.stand(s -> Where.map(Out.RAMP_X - 0.6, 140.0, Out.RAMP_Z, -90.0F))
				.end("falcon.outside")
				.music("none")
				.shot(64, Point.at(694.6, 141.4, 108.4), Point.at(702.8, 141.5, 103.6), Point.at(695.4, 141.6, 109.4), Point.at(703.4, 142.0, 103.4))
				.radio(8, "dax", "m9.out.1")
				.radio(48, "me", "m9.out.2")
				.shot(120, Point.at(676, 146, 128), Point.at(710, 143, 99), Point.at(672, 154, 134), Point.near("m9.falcon", 0.0, 0.0, 0.0))
				.free().without().fov(0.95, 1.0)
				.at(0, s -> {
					Actor falcon = s.actor("m9.falcon") != null ? s.actor("m9.falcon") : s.cast("m9.falcon", "falcon", Out.PAD);
					falcon.state = 2;
					falcon.ride(Track.flight(712.0, 140.0, 99.0).heading(-90.0, 0.0).to(52, 735.0, 143.0, 101.0).to(32, 766.0, 150.0, 126.0).to(30, 758.0, 157.0, 176.0).to(32, 708.0, 162.0, 216.0).to(40, 640.0, 167.0, 270.0).to(56, 556.0, 173.0, 346.0).lift(4, 62, 12.0), null);
					s.dismiss("corin");
					s.dismiss(Dusk.mate(s));
				})
				.show(4, s -> s.sound("voyage.falcon_start", new Vec3(712.0, 142.0, 99.0), 2.0F, 1.0F));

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
				.radio(26, "kestrel", "m9.out.4")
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
