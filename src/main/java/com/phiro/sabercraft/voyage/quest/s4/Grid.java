package com.phiro.sabercraft.voyage.quest.s4;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Ground;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.vehicle.Course;

/**
 * Phase 34: who stands about at the start of a race. They are only there while the player is near
 * (else nobody could buy anything of them all day), and wave from beside the course while it runs.
 */
public final class Grid {
	/** Somebody beside the line: who, look, blocks along from the start, blocks to the right of the line, what they do, what they hold. */
	private record Stand(String key, String look, double along, double side, String act, String held) {
	}

	private static final List<Stand> CROWD = List.of(new Stand("s4.fan.1", "docker:14", 9.0, 8.6, "point", ""), new Stand("s4.fan.2", "woman:11", 12.0, 9.2, "warm", ""),
			new Stand("s4.fan.3", "fisher:9", 15.0, 8.4, "drink", "mug"), new Stand("s4.fan.4", "child:13", 17.0, 7.8, "wave", ""), new Stand("s4.fan.5", "man:21", 8.0, -8.8, "crossed", ""),
			new Stand("s4.fan.6", "farmer:5", 11.0, -9.4, "talk", ""), new Stand("s4.fan.7", "old:8", 14.0, -8.6, "listen", "lantern"), new Stand("s4.fan.8", "docker:23", 18.0, -8.2, "wave", ""));

	private static final class Kept {
		boolean up;
		boolean settled;
		int cheer;
	}

	private Grid() {
	}

	/** The board with the best times of a course, where it is read: a step on from where one stands before it. */
	static Vec3 board(String id) {
		Where before = Where.of("wilds.race." + id);
		return before.at().add(Vec3.directionFromRotation(0.0F, before.yaw()).scale(0.85)).add(0.0, 1.35, 0.0);
	}

	/** Beside a course: so many blocks along it, so many to the right, looking at the line. */
	public static Where beside(Course course, double blocks, double side) {
		double along = blocks / 2.0;
		Vec3 at = course.at(along);
		double a = Math.toRadians(course.yaw(along));
		double x = at.x - Math.cos(a) * side;
		double z = at.z - Math.sin(a) * side;
		Vec3 there = new Vec3(x, ground(x, z), z);
		return new Where(Where.PLANET, there, Where.look(there, at));
	}

	public static double ground(double x, double z) {
		return Ground.at(x, z);
	}

	public static Course course(String id) {
		Course course = Course.of(id);

		if (course == null) {
			throw new IllegalStateException("no course " + id);
		}

		return course;
	}

	/** Where the player stands when a race has been talked about or is over. */
	public static Where front(String id) {
		Course course = course(id);
		Where juna = asks(course, id);
		Vec3 line = course.at(id.equals("a") ? 2.0 : 0.5);
		Vec3 at = juna.at().add(line.subtract(juna.at()).multiply(1.0, 0.0, 1.0).normalize().scale(2.6));
		at = new Vec3(at.x, ground(at.x, at.z), at.z);
		return new Where(Where.PLANET, at, Where.look(at, juna.at()));
	}

	/** What somebody says at the start, and only there: at work in the town they have other things to say. */
	public static @Nullable String says(VoyageSession s, String who, String talk) {
		return s.actor(who) instanceof Actor actor && actor.quest.equals("s4") ? talk : null;
	}

	/** A stage begins in which people wait at a start: whoever was there is put up anew. */
	public static void begin(VoyageSession s) {
		s.data(Kept.class, Kept::new).up = false;
	}

	/** Called every tick of a stage in which people wait at a start. {@code riders}: whether the others stand by their speeders. */
	public static void tick(VoyageSession s, String id, boolean riders) {
		Kept kept = s.data(Kept.class, Kept::new);
		double off = s.on(Where.PLANET) ? s.pos().distanceTo(course(id).at(0.0)) : 1000.0;

		if (s.tide() > 0.3F) {
			// The fog stands there now: nobody waits in that.
			if (kept.up) {
				kept.up = false;
				clear(s);
			}

			if (off < 14.0 && !s.filming() && s.every("s4.fog", 2400)) {
				Finds.say(s, "s4.fog");
			}

			return;
		}

		// (The first start is close to the town: who is at work there stays there until one sets out.)
		double from = id.equals("a") ? 58.0 : 95.0;

		if (!kept.up && off < from && !s.filming()) {
			kept.up = true;
			kept.settled = false;
			set(s, id, riders);
			s.spot("s4.board." + id, board(id)).text("s4.board").radius(0.9F).reach(3.6F);
		} else if (kept.up && off > from * 1.25) {
			kept.up = false;
			clear(s);
		} else if (kept.up && !kept.settled && off < 60.0) {
			kept.settled = settle(s);
		}
	}

	/** Where she waits who puts the races on, beside the track: at the first start further along. */
	private static Where asks(Course course, String id) {
		return id.equals("a") ? beside(course, 7.4, -6.5) : beside(course, 1.0, -7.4);
	}

	public static void set(VoyageSession s, String id, boolean riders) {
		Course course = course(id);
		s.cast("juna", asks(course, id)).act("count").hold("datapad");

		if (id.equals("c")) {
			craft(s, "s4.craft.juna", 5, course, 0.6, -3.2);
			return;
		}

		s.cast("nilo", beside(course, 4.0, 7.6)).act("weigh").hold("purse");
		crowd(s, course, 0.0);

		if (riders) {
			craft(s, "s4.craft.kesh", 1, course, 0.6, -3.2);
			craft(s, "s4.craft.twin", 2, course, 1.8, 3.2);
			Where kesh = beside(course, 4.4, -6.3);
			s.cast("kesh", kesh.facing(Where.look(kesh.at(), beside(course, 0.6, -3.2).at()))).act("tinker");
			s.cast("twin", beside(course, 2.6, 6.3)).act("stretch");
		}
	}

	/** People with lamps beside the course from there on (blocks from its start). */
	public static void crowd(VoyageSession s, Course course, double from) {
		boolean dark = s.hour() > 17.6 || s.hour() < 6.6;

		for (Stand stand : CROWD) {
			Where where = beside(course, from + stand.along, stand.side);

			// (Not on a rock or down a drop.)
			if (Math.abs(where.at().y - course.at((from + stand.along) / 2.0).y) > 3.0) {
				continue;
			}

			Actor fan = s.cast(stand.key, stand.look, where);
			fan.name = "who.s4.fan";
			fan.talks = false;
			fan.act(stand.act).hold(dark ? "lantern" : stand.held);
		}
	}

	private static void craft(VoyageSession s, String key, int paint, Course course, double blocks, double side) {
		Where where = beside(course, blocks, side);
		Actor craft = s.cast(key, "speeder:" + paint, where.facing(course.yaw(0.5)));
		craft.attentive = false;
		craft.solid = true;
		craft.radius = 0.8F;
		craft.height = 1.2F;
	}

	/** Everybody on what is really under their feet, now that it is there. False: for some of them it is not there yet. */
	static boolean settle(VoyageSession s) {
		boolean all = true;

		for (Actor actor : List.copyOf(s.actors())) {
			// (Those who look on when one rides for the time alone belong to no quest.)
			if (!actor.quest.equals("s4") && !actor.key.startsWith("s4.fan.") || actor.key.startsWith("race.")) {
				continue;
			}

			if (!s.level().isLoaded(BlockPos.containing(s.world(actor.pos())))) {
				all = false;
				continue;
			}

			double floor = s.ways(Where.PLANET).floor(actor.x, actor.y, actor.z, 3.0);

			if (Double.isNaN(floor)) {
				continue;
			}

			Vec3 even = actor.key.contains(".craft.") ? null : even(s, new Vec3(actor.x, floor, actor.z));

			if (even != null) {
				actor.x = even.x;
				actor.y = even.y;
				actor.z = even.z;
			} else {
				actor.y = step(s, actor, floor);
			}
		}

		return all;
	}

	/** As near as can be, where both feet find the same ground and nothing is in the way (null: nowhere within two steps). */
	private static @Nullable Vec3 even(VoyageSession s, Vec3 at) {
		for (int far = 0; far <= 6; far++) {
			for (int i = 0; i < (far == 0 ? 1 : 12); i++) {
				double x = at.x + Math.cos(i * Math.PI / 6.0) * far * 0.25;
				double z = at.z + Math.sin(i * Math.PI / 6.0) * far * 0.25;
				double top = top(s, x, at.y, z);
				boolean even = !Double.isNaN(top);

				for (int corner = 0; even && corner < 4; corner++) {
					even = Math.abs(top(s, x + (corner % 2 == 0 ? -0.26 : 0.26), at.y, z + (corner < 2 ? -0.26 : 0.26)) - top) < 0.07;
				}

				if (even && s.level().noCollision(new AABB(s.world(new Vec3(x - 0.28, top + 0.08, z - 0.28)), s.world(new Vec3(x + 0.28, top + 1.75, z + 0.28))))) {
					return new Vec3(x, top, z);
				}
			}
		}

		return null;
	}

	/** The highest thing at that very point one could step up or down to from there (NaN: nothing). */
	private static double top(VoyageSession s, double x, double y, double z) {
		Vec3 at = s.world(new Vec3(x, y, z));
		AABB line = new AABB(at.x - 0.01, at.y - 1.1, at.z - 0.01, at.x + 0.01, at.y + 0.62, at.z + 0.01);
		double top = Double.NaN;

		for (VoxelShape shape : s.level().getBlockCollisions(null, line)) {
			for (AABB part : shape.toAabbs()) {
				if (part.intersects(line) && part.maxY < at.y + 0.62 && !(part.maxY <= top)) {
					top = part.maxY;
				}
			}
		}

		return top - at.y + y;
	}

	/** With one foot on a step they stand on it, not in it: the highest thing under both their feet that one could step up to. */
	private static double step(VoyageSession s, Actor actor, double floor) {
		Vec3 at = s.world(new Vec3(actor.x, floor, actor.z));
		AABB feet = new AABB(at.x - 0.23, at.y, at.z - 0.23, at.x + 0.23, at.y + 0.62, at.z + 0.23);
		double top = at.y;

		for (VoxelShape shape : s.level().getBlockCollisions(null, feet)) {
			for (AABB part : shape.toAabbs()) {
				if (part.intersects(feet) && part.maxY < at.y + 0.62) {
					top = Math.max(top, part.maxY);
				}
			}
		}

		return floor + top - at.y;
	}

	public static void clear(VoyageSession s) {
		for (String key : List.of("juna", "nilo", "kesh", "twin", "twin2", "s4.craft.kesh", "s4.craft.twin", "s4.craft.juna")) {
			s.dismiss(key);
		}

		CROWD.forEach(stand -> s.dismiss(stand.key));
	}

	/** While a race goes on: whoever comes past is cheered at. */
	static void cheer(VoyageSession s) {
		Kept kept = s.data(Kept.class, Kept::new);

		if (kept.cheer > 0) {
			kept.cheer--;
			return;
		}

		Vec3 me = s.pos();

		for (Stand stand : CROWD) {
			Actor fan = s.actor(stand.key);

			if (fan != null && fan.pos().distanceTo(me) < 15.0) {
				kept.cheer = 150;
				s.sound("voyage.crowd_cheer", fan.pos(), 0.8F, 0.95F + s.random.nextFloat() * 0.1F);
				s.call(stand.key, "s4.fans");

				for (Stand other : CROWD) {
					if (s.actor(other.key) instanceof Actor one) {
						one.act("wave");
					}
				}

				return;
			}
		}
	}
}
