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
		Where at = Grid.beside(course, blocks, side);
		double floor = Math.max(at.at().y, course.at(blocks / 2.0).y);
		return Point.at(at.at().x, floor + up, at.at().z);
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
		Grid.crowd(s, course, 0.0);
		String[][] row = id.equals("c") ? new String[][] {{"juna", "5", "-3.2", "0.5"}} : new String[][] {{"kesh", "1", "-3.2", "0.5"}, {"twin", "2", "3.2", "1.1"}};

		for (String[] one : row) {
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
					kesh.act("").hold("");
					s.walk(kesh, Light.brow(-0.2, 60.0F), 1.7, null);
					s.cast("juna", Light.brow(-1.8, -100.0F)).act("").hold("");
				})
				.shot(110, Point.at(722.0, 55.0, 687.4), Point.at(708.0, 58.0, 692.4), Point.at(720.0, 55.4, 687.8), Point.at(704.0, 61.0, 693.4)).fadeIn(12).fov(0.8)
				.shot(120, Point.at(703.0, 67.6, 701.4), Point.at(697.6, 67.4, 694.6), Point.at(701.8, 67.6, 700.6), Point.at(697.6, 67.4, 694.6)).fov(0.7).free()
				.at(0, s -> {
					Actor kesh = s.cast("kesh", Light.brow(0.6, 172.0F));
					kesh.stop();
					kesh.act("");
				})
				.at(40, s -> act(s, "kesh", "talk"))
				.at(96, s -> act(s, "juna", "shakehead"))
				.shot(130, Point.at(724.6, 54.6, 696.4), Point.at(700.0, 63.0, 694.0), Point.at(724.9, 54.4, 695.6), Point.at(700.0, 63.0, 694.0)).fov(0.6).fadeOut(24)
				.at(10, s -> act(s, "kesh", ""))
				.at(60, s -> act(s, "kesh", "sit_floor"));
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
				.shot(80, Point.at(427.4, 54.7, 459.6), Point.at(423.4, 54.5, 456.8), Point.at(426.6, 54.7, 459.0), Point.at(423.4, 54.5, 456.8)).fadeIn(24).fov(0.72)
				.at(0, s -> act(s, "juna", "scrub"))
				.show(10, s -> s.sound("voyage.chair_scrape", Board.JUNA.at(), 0.4F, 1.6F))
				.say(26, "juna", "s4.film.1")
				.shot(84, Point.at(425.2, 54.9, 459.4), Point.at(428.0, 54.5, 462.0), Point.at(425.5, 54.9, 459.6), Point.at(428.0, 54.5, 462.0)).fov(0.62).free()
				.say(10, "kesh", "s4.film.2")
				.shot(58, Point.at(421.2, 54.6, 456.0), Point.at(423.5, 54.5, 457.6), Point.at(421.35, 54.6, 456.1), Point.at(423.5, 54.5, 457.6)).fov(0.6).free()
				.at(0, s -> act(s, "juna", ""))
				.say(8, "juna", "s4.film.3")
				.shot(96, Point.at(424.7, 55.1, 459.0), Point.at(423.4, 54.7, 456.4), Point.at(424.5, 55.05, 458.8), Point.at(423.4, 54.7, 456.4)).fov(0.56).free()
				.at(0, s -> act(s, "juna", "write"))
				.show(6, s -> s.sound("voyage.chair_scrape", Board.JUNA.at(), 0.35F, 1.9F))
				.show(30, s -> s.sound("voyage.chair_scrape", Board.JUNA.at(), 0.35F, 1.8F))
				.say(34, "~", "s4.film.4")
				.shot(90, Point.at(432.0, 57.5, 452.6), Point.at(421.0, 53.0, 464.0), Point.at(433.4, 58.6, 451.2), Point.at(420.0, 53.0, 465.0)).fov(0.9).fadeOut(16)
				.at(0, s -> act(s, "juna", ""));
	}
}
