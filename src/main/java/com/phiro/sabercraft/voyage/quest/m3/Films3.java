package com.phiro.sabercraft.voyage.quest.m3;

import java.util.List;

import com.phiro.sabercraft.planet.area.flats.Ship;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the films of the third mission. */
public final class Films3 {
	private Films3() {
	}

	public static List<Film> all() {
		return List.of(arrive(true), arrive(false), glint(), bridge());
	}

	private static Point ship(Ship.Part part, double u, double side, double up) {
		net.minecraft.world.phys.Vec3 at = part.at(u, side, up);
		return Point.at(at.x, at.y, at.z);
	}

	/** Over the ground there. */
	private static Point low(double x, double z, double up) {
		return stage -> Ridge.ground(x, z, 0.0).at().add(0.0, up, 0.0);
	}

	/** Noon that is not noon yet, a plain without an edge, and a ship that sits there like a house. */
	private static Film arrive(boolean tamsin) {
		Film film = Film.of(tamsin ? "m3.arrive.tamsin" : "m3.arrive.alone")
				.stand(s -> Where.of("travel.wreck"))
				.music("none")
				.at(0, s -> {
					Vehicles.off(s);
					Vehicles.park(s, Ridge.ground(388.0, 537.5, 160.0));

					if (tamsin) {
						s.cast("tamsin", Ridge.ground(381.6, 545.4, -20.0)).act("hips");
					}
				})
				.shot(130, Point.at(404.0, 70.0, 508.0), Point.at(398.0, 60.0, 566.0), Point.at(396.0, 66.0, 514.0), Point.at(398.0, 60.0, 566.0))
				.fadeIn(26)
				.at(8, s -> s.sound("voyage.wind_high"))
				// (Whoever looks at the ridge sees it already.)
				.show(70, s -> s.effect("glint", Ridge.eyes(), 1.6))
				.shot(110, Point.at(356.0, 54.6, 552.0), ship(Ship.BOW, 6.0, -4.0, 2.4), Point.at(357.4, 54.6, 550.6), ship(Ship.BOW, 10.0, -4.0, 2.8))
				.fov(0.9);

		if (tamsin) {
			return film.say(30, "tamsin", "m3.arrive.1")
					.shot(120, Point.near("tamsin", -1.5, 1.65, -2.3), ship(Ship.BOW, 14.0, -4.0, 4.0), Point.near("tamsin", -1.2, 1.6, -1.9), ship(Ship.BOW, 16.0, -4.0, 4.0))
					.say(30, "tamsin", "m3.arrive.2")
					.fadeOut(8);
		}

		return film.radio(20, "kestrel", "m3.arrive.k")
				.shot(90, Point.by("", 0.8, 1.9, -2.6), ship(Ship.NAVE, 40.0, 0.0, 3.0), Point.by("", 0.6, 1.8, -2.0), ship(Ship.NAVE, 40.0, 0.0, 3.0))
				.fadeOut(8);
	}

	/** He takes the glass from his eyes. Then he runs. */
	private static Film glint() {
		return Film.of("m3.glint")
				.stand(s -> Where.of("travel.wreck"))
				.music("none")
				.at(0, Ridge::lies)
				.shot(44, Point.at(372.0, 66.0, 584.0), Point.from("wreck.ridge", 0.0, 0.8, 0.0))
				.fov(0.32, 0.26)
				.show(12, s -> s.effect("glint", Ridge.eyes().add(0.4, 0.2, -0.3), 1.4))
				.shot(64, Point.by("hale", -0.9, 1.0, -1.5), Point.at(384.0, 58.0, 570.0), Point.by("hale", -0.8, 0.95, -1.3), Point.at(384.0, 58.0, 570.0))
				.at(30, s -> {
					Actor hale = s.actor("hale");

					if (hale != null) {
						hale.hold("").act("");
					}
				})
				.shot(66, low(326.6, 588.4, 1.0), Point.near("hale", 0.0, 1.1, 0.0))
				.at(0, Ridge::runs)
				.radio(10, "tamsin", "m3.glint.3")
				.shot(58, low(327.0, 570.0, 0.8), Point.near("hale", 0.0, 0.9, 0.0))
				.at(0, Ridge::rides)
				.at(56, s -> {
					s.dismiss("m3.speeder");
					s.dismiss("hale");
				})
				.fadeOut(8);
	}

	/** The end of the bridge. */
	private static Film bridge() {
		return Film.of("m3.bridge")
				.stand(s -> Bridge.COMES)
				.music("none")
				.at(0, s -> {
					Vehicles.off(s);
					Vehicles.park(s, Bridge.PARK);
					Bridge.falls(s);
				})
				.shot(52, Point.at(696.0, 56.0, 488.0), Point.at(668.0, 52.0, 473.6), Point.at(697.0, 55.0, 487.0), Point.at(684.0, 51.4, 473.8))
				.at(0, s -> s.sound("voyage.speeder_loop", Where.of("trench.bridge.mid").at(), 2.0F, 1.1F))
				.at(40, Bridge::slides)
				.shot(40, Point.at(706.0, 24.0, 484.0), Point.at(697.0, 40.0, 476.0), Point.at(706.4, 24.0, 484.6), Point.at(700.6, 22.0, 476.6))
				.fov(1.1)
				.at(38, Bridge::hits)
				.shot(96, Point.at(682.4, 51.7, 471.0), Point.near("hale", 0.0, 0.5, 0.0), Point.at(682.0, 51.9, 471.4), Point.near("hale", 0.0, 0.7, 0.0))
				.shake(0.15)
				.at(18, s -> {
					Actor hale = s.actor("hale");

					if (hale != null) {
						hale.stop();
						hale.at(Bridge.edge(-0.6).step(0.0, 0.0, -0.9));
						hale.pose = Actor.Pose.KNEEL;
						hale.act("kneelhurt");
					}
				})
				.shot(150, Point.at(675.2, 52.7, 475.4), Point.at(690.0, 51.0, 473.0), Point.at(676.6, 52.6, 475.0), Point.at(690.0, 51.0, 473.0))
				.at(0, Bridge::sits)
				.say(56, "hale", "m3.bridge.1")
				.fadeOut(10);
	}
}
