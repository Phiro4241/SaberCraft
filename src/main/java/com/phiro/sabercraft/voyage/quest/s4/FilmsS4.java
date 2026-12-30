package com.phiro.sabercraft.voyage.quest.s4;

import java.util.List;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.vehicle.Course;

/** Phase 34: the films of the races: three looks along a start row, and two mornings after. */
public final class FilmsS4 {
	private FilmsS4() {
	}

	public static List<Film> all() {
		return List.of(row("a"), row("b"), row("c"), walks(), board());
	}

	private static Point by(Course course, double blocks, double side, double up) {
		Where at = Grid.beside(course, Math.max(blocks, 0.0), side);
		double floor = Math.max(at.at().y, course.at(Math.max(blocks, 0.0) / 2.0).y);
		// (A course has nothing before its line: straight back from there.)
		double back = Math.min(blocks, 0.0);
		double a = Math.toRadians(course.yaw(0.5));
		return Point.at(at.at().x - Math.sin(a) * back, floor + up, at.at().z + Math.cos(a) * back);
	}

	private static Point line(Course course, double blocks, double up) {
		return Point.at(course.at(blocks / 2.0).x, course.at(blocks / 2.0).y + up, course.at(blocks / 2.0).z);
	}

	/** Before the lamps go on: along the row, then from behind over the shoulders. */
	private static Film row(String id) {
		Course course = Grid.course(id);
		Film film = Film.of("s4.row." + id).stand(s -> new Where(Where.PLANET, course.at(0.0), course.yaw(0.5))).music("voyage_race")
				.at(0, s -> places(s, id, course))
				.shot(64, by(course, 7.5, -5.6, 0.7), by(course, 0.6, -2.0, 1.1), by(course, 6.6, 3.8, 0.9), by(course, 0.6, 2.2, 1.1)).fadeIn(10).fov(0.8)
				.show(6, s -> s.sound("voyage.speeder_boost", course.at(1.0), 0.6F, 0.7F));

		if (!id.equals("c")) {
			film.shot(56, by(course, 20.0, -2.0, 1.4), by(course, 12.0, 9.0, 1.4), by(course, 17.0, -2.4, 1.5), by(course, 14.0, 9.0, 1.5)).fov(0.75)
					.show(4, s -> s.sound("voyage.crowd_cheer", course.at(6.0), 0.9F, 1.0F));
		}

		return film.shot(64, by(course, -6.0, 1.8, 2.6), line(course, 14.0, 0.8), by(course, -4.0, 0.6, 2.0), line(course, 16.0, 0.8)).fadeOut(8);
	}

	/** The row as the race will have it, for the film. */
	private static void places(VoyageSession s, String id, Course course) {
		com.phiro.sabercraft.voyage.Vehicles.speeder(s, new Where(Where.PLANET, course.at(0.0).add(0.0, 0.6, 0.0), course.yaw(0.5)), true);
		Grid.crowd(s, course, 0.0);
		String[][] row = id.equals("c") ? new String[][] {{"juna", "5", "-3.2", "0.5"}} : new String[][] {{"kesh", "1", "-3.2", "0.5"}, {"twin", "2", "3.2", "1.1"}};

		for (String[] one : row) {
			// (What stood there parked is what they sit on now.)
			s.dismiss("s4.craft." + one[0]);
			Where where = Grid.beside(course, Double.parseDouble(one[3]) * 2.0, Double.parseDouble(one[2])).facing(course.yaw(0.5)).plus(0.0, 0.5, 0.0);
			Actor craft = s.cast("s4.row." + one[0], "speeder:" + one[1], where);
			craft.attentive = false;
			Actor rider = s.cast(one[0], where);
			rider.act("").hold("");
			rider.pose(Actor.Pose.RIDE);
		}
	}

	/** Nobody hears what is said up there. */
	private static Film walks() {
		return Film.of("s4.walks").stand(s -> Where.map(719.0, Grid.ground(719.0, 692.4), 692.4, 80.0F)).music("music.voyage_lullaby")
				.at(0, s -> {
					Actor kesh = s.cast("kesh", Where.map(712.4, Grid.ground(712.4, 691.8), 691.8, 80.0F));
					kesh.act("").hold("lantern");
					// (The way up is a long one, round by the south.)
					s.walk(kesh, Where.map(711.8, Grid.ground(711.8, 702.0), 702.0, 0.0F), 1.7, null);
					s.cast("juna", Light.brow(-1.8, -100.0F)).act("").hold("");
				})
				.shot(110, Point.at(718.6, 54.8, 690.4), Point.at(712.5, 54.1, 693.6), Point.at(717.4, 54.9, 690.3), Point.at(712.0, 54.0, 700.0)).fadeIn(12).fov(0.8).without()
				.shot(116, Point.at(701.2, 66.9, 689.6), Point.at(699.8, 65.0, 699.0), Point.at(701.5, 66.7, 690.0), Point.at(699.9, 65.2, 698.0)).fov(0.72).without().free()
				.at(0, s -> {
					Actor kesh = s.cast("kesh", Where.map(699.5, Grid.ground(699.5, 706.0), 706.0, 180.0F));
					kesh.act("").hold("lantern");
					s.walk(kesh, Light.brow(0.2, -140.0F), 2.0, null);
				})
				.shot(120, Point.at(704.6, 66.8, 689.8), Point.at(700.3, 66.2, 693.4), Point.at(703.9, 66.9, 690.1), Point.at(700.3, 66.3, 693.4)).fov(0.7).without().free()
				.at(0, s -> {
					Actor kesh = s.cast("kesh", Light.brow(0.2, -95.0F));
					kesh.stop();
					kesh.act("").hold("lantern");
				})
				.at(30, s -> act(s, "kesh", "talk"))
				.at(84, s -> act(s, "kesh", ""))
				.at(96, s -> act(s, "juna", "shakehead"))
				// From behind them, over the ring of boats and the one lamp in it.
				.shot(150, Point.at(696.6, 68.6, 693.4), Point.at(703.0, 65.0, 693.2), Point.at(694.8, 70.2, 692.6), Point.at(706.0, 63.0, 693.0)).fov(0.8).without().fadeOut(24)
				.at(20, s -> act(s, "kesh", "sit_floor"))
				.at(66, s -> act(s, "juna", "sit_floor"));
	}

	private static void act(VoyageSession s, String key, String act) {
		if (s.actor(key) instanceof Actor actor) {
			actor.act(act);
		}
	}

	/** Pale wood where a number was. */
	private static Film board() {
		return Film.of("s4.board").stand(s -> Board.STAND).music("music.voyage_basin")
				.at(0, Board::people)
				.shot(80, Point.at(425.9, 54.7, 458.4), Point.at(424.2, 53.6, 456.5), Point.at(425.7, 54.4, 457.7), Point.at(424.1, 53.65, 456.5)).fadeIn(24).fov(0.72).without()
				.at(0, s -> kneels(s, "scrub"))
				.show(10, s -> s.sound("voyage.chair_scrape", Board.JUNA.at(), 0.4F, 1.6F))
				.say(26, "juna", "s4.film.1")
				.shot(104, Point.at(425.9, 54.3, 461.9), Point.at(428.2, 54.02, 462.2), Point.at(425.6, 54.4, 461.5), Point.at(428.2, 54.02, 462.2)).fov(0.62).without()
				.say(10, "kesh", "s4.film.2")
				.shot(58, Point.at(422.3, 54.4, 457.9), Point.at(424.1, 53.9, 456.6), Point.at(422.5, 54.6, 456.9), Point.at(424.1, 54.0, 456.7)).fov(0.62).without()
				.at(0, s -> kneels(s, "write"))
				.say(8, "juna", "s4.film.3")
				.shot(96, Point.at(425.8, 54.2, 456.9), Point.at(424.0, 53.8, 456.5), Point.at(425.5, 54.3, 457.4), Point.at(424.0, 53.7, 456.3)).fov(0.6, 0.56).without()
				.show(6, s -> s.sound("voyage.chair_scrape", Board.JUNA.at(), 0.35F, 1.9F))
				.show(30, s -> s.sound("voyage.chair_scrape", Board.JUNA.at(), 0.35F, 1.8F))
				.say(34, "", "s4.film.4")
				.shot(90, Point.at(432.0, 57.5, 452.6), Point.at(421.0, 53.0, 464.0), Point.at(433.4, 58.6, 451.2), Point.at(420.0, 53.0, 465.0)).fov(0.9).fadeOut(16)
				.at(80, Board::people);
	}

	/** On her knees before the board, the blade in her hand. */
	private static void kneels(VoyageSession s, String act) {
		if (s.actor("juna") instanceof Actor juna) {
			juna.pose(Actor.Pose.KNEEL);
			juna.act(act);
		}
	}
}
