package com.phiro.sabercraft.test.preview;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.planet.Gale;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.area.lighthouse.Climb;

/**
 * Development tool ({@code PlanetPreview --leaps}): goes the way up the sea stack with the movement of an ordinary player (walking,
 * running, the plain jump, climbing by walking against the wall; no leap, no sneaking) on the finished map. Every gap is jumped
 * many times: from the very edge and from well before it, running and walking, in a calm and in the middle of a gust, let go of
 * in time and a little too late. Prints how wide and how high each one is and how many tries landed.
 */
final class LeapCheck {
	private static final double HALF = 0.3;
	private static final double HIGH = 1.8;
	/** How long before the edge one may jump at the latest and still has to land (blocks); how many ticks too late somebody lets go of the key. */
	private static final double[] EARLY = {0.05, 0.2, 0.35, 0.5, 0.65};
	private static final int[] LATE = {0, 3, 6};

	private final OsmaraMap map = OsmaraMap.get();
	private Vec3 at;
	private Vec3 speed = Vec3.ZERO;
	private boolean ground = true;
	private boolean bumped;

	private LeapCheck() {
	}

	static int run() {
		int faults = 0;
		int i = 0;

		for (Climb.Leg leg : Climb.LEGS) {
			i++;
			faults += switch (leg.kind()) {
				case JUMP -> gap(i, leg);
				case WALK, CLIMB -> walk(i, leg);
			};
		}

		System.out.println(faults + " faults");
		return faults == 0 ? 0 : 1;
	}

	private static int walk(int i, Climb.Leg leg) {
		LeapCheck body = new LeapCheck();
		body.at = leg.from();
		boolean climb = leg.kind() == Climb.Kind.CLIMB;
		int ticks = 0;

		while (ticks < (climb ? 260 : 200) && !body.near(leg.to(), 0.25)) {
			// (Up the wall one goes straight ahead; the last bit to where one wants to stand.)
			Vec3 to = climb && body.at.y < leg.to().y - 0.01 ? new Vec3(Math.abs(leg.to().x - leg.from().x) > 1 ? leg.to().x : body.at.x, 0, Math.abs(leg.to().z - leg.from().z) > 1 ? leg.to().z : body.at.z) : leg.to();
			body.tick(to, true, false, false, 0.0);
			ticks++;
		}

		boolean good = body.near(leg.to(), 0.25) && Math.abs(body.at.y - leg.to().y) < 0.3;

		if (!good || climb) {
			System.out.printf(Locale.ROOT, "%s%2d %s %s -> %s: %s after %d ticks%n", good ? "      " : "FAULT ", i, leg.kind(), text(leg.from()), text(leg.to()), good ? "there" : "stands at " + text(body.at), ticks);
		}

		return good ? 0 : 1;
	}

	private static int gap(int i, Climb.Leg leg) {
		double[] edges = edges(leg);
		double wide = edges[1] - edges[0];
		int[][] landed = new int[2][2];
		int[][] tries = new int[2][2];
		List<String> bad = new ArrayList<>();

		for (int wind = 0; wind <= (leg.wind() ? 1 : 0); wind++) {
			for (int run = 0; run <= 1; run++) {
				for (double early : EARLY) {
					for (int late : LATE) {

						// (In a gust one is told to wait: there the worst tries do not count.)
						if (wind == 1 && (early > 0.5 || late > 3)) {
							continue;
						}

						tries[wind][run]++;
						LeapCheck body = new LeapCheck();
						String end = body.leap(leg, edges[0] - early, run == 1, wind, late);

						if (end == null) {
							landed[wind][run]++;
						} else if (run == 1) {
							bad.add(String.format(Locale.ROOT, "%.2f before the edge, let go %d late%s: %s", early, late, wind == 1 ? ", in a gust" : "", end));
						}
					}
				}
			}
		}

		// Running every try has to land, with the wind as well.
		boolean good = bad.isEmpty();
		System.out.printf(Locale.ROOT, "%s%2d JUMP %s -> %s: gap %.2f, up %+.2f; running %d of %d, walking %d of %d%s%n", good ? "      " : "FAULT ", i, text(leg.from()), text(leg.to()), wide, leg.to().y - leg.from().y,
				landed[0][1], tries[0][1], landed[0][0], tries[0][0], leg.wind() ? String.format(Locale.ROOT, "; in a gust running %d of %d, walking %d of %d", landed[1][1], tries[1][1], landed[1][0], tries[1][0]) : "");

		for (int k = 0; k < Math.min(6, bad.size()); k++) {
			System.out.println("            " + bad.get(k));
		}

		return good ? 0 : 1;
	}

	/** How far along the line from {@code from} to {@code to} the floor ends and where the other one begins. */
	private static double[] edges(Climb.Leg leg) {
		LeapCheck probe = new LeapCheck();
		double length = leg.to().subtract(leg.from()).horizontalDistance();
		double out = -1.0;

		for (double t = 0.0; t <= length; t += 0.01) {
			Vec3 at = leg.from().lerp(leg.to(), t / length);
			double floor = out < 0 ? leg.from().y : leg.to().y;
			boolean stands = probe.solid(new AABB(at.x - 0.001, floor - 0.1, at.z - 0.001, at.x + 0.001, floor - 0.02, at.z + 0.001));

			if (out < 0 && !stands) {
				out = t;
			} else if (out >= 0 && stands) {
				return new double[] {out, t};
			}
		}

		return new double[] {Math.max(0.0, out), length};
	}

	/** One try: null when one stands on the other side at the end. */
	private String leap(Climb.Leg leg, double takeOff, boolean run, int wind, int late) {
		Vec3 way = leg.to().subtract(leg.from()).multiply(1.0, 0.0, 1.0).normalize();
		// (As much of a run as there is floor for, two blocks at most.)
		double back = 0.0;

		while (back < 2.0 && this.solid(this.box(leg.from().subtract(way.scale(back + 0.1)).add(0.0, -0.55, 0.0))) && !this.solid(this.box(leg.from().subtract(way.scale(back + 0.1)).add(0.0, 0.02, 0.0)))) {
			back += 0.1;
		}

		this.at = leg.from().subtract(way.scale(back)).add(0.0, 0.02, 0.0);
		boolean jumped = false;
		int over = 0;

		for (int tick = 0; tick < 120; tick++) {
			double along = this.at.subtract(leg.from()).dot(way);
			boolean jump = !jumped && this.ground && along >= takeOff - 0.14;
			boolean there = this.at.subtract(leg.to()).dot(way) >= -0.35;
			over = there ? over + 1 : 0;

			if (jumped && this.ground && over > late + 14) {
				break;
			}

			this.tick(leg.to().add(way.scale(3.0)), over <= late, run, jump, wind);
			jumped |= jump;

			if (this.at.y < Math.min(leg.from().y, leg.to().y) - 1.2) {
				return "falls at " + text(this.at);
			}
		}

		// (Further than meant and up the next step is as good.)
		return this.ground && this.at.y > leg.to().y - 0.6 && this.at.y < leg.to().y + 2.6 ? null : "ends at " + text(this.at);
	}

	private boolean near(Vec3 to, double r) {
		return Math.hypot(this.at.x - to.x, this.at.z - to.z) < r;
	}

	/** One tick as the game moves a player: the jump, the keys, the wind, the move, then friction and gravity. */
	private void tick(Vec3 to, boolean forward, boolean run, boolean jump, double wind) {
		Vec3 way = to.subtract(this.at).multiply(1.0, 0.0, 1.0);
		way = way.lengthSqr() < 1.0E-6 ? Vec3.ZERO : way.normalize();
		double vx = this.speed.x;
		double vy = this.speed.y;
		double vz = this.speed.z;

		if (jump && this.ground) {
			vy = 0.42;

			if (run) {
				vx += way.x * 0.2;
				vz += way.z * 0.2;
			}
		}

		BlockPos below = BlockPos.containing(this.at.x, this.at.y - 0.5, this.at.z);
		double slip = this.ground ? this.map.at(below.getX(), below.getY(), below.getZ()).getBlock().getFriction() : 1.0;
		double push = forward ? 0.98 * (this.ground ? 0.1 * (run ? 1.3 : 1.0) : run ? 0.026 : 0.02) : 0.0;
		vx += way.x * push;
		vz += way.z * push;
		boolean hold = this.holds();

		if (wind > 0.0 && !hold && !Gale.lee(this.at, pos -> this.map.at(pos.getX(), pos.getY(), pos.getZ()).isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO))) {
			Vec3 gust = Gale.push(wind, this.ground);
			vx += gust.x;
			vz += gust.z;
		}

		if (hold) {
			vx = Math.clamp(vx, -0.15, 0.15);
			vz = Math.clamp(vz, -0.15, 0.15);
			vy = Math.max(vy, -0.15);
		}

		Vec3 moved = this.move(new Vec3(vx, vy, vz));
		vx = moved.x;
		vy = moved.y;
		vz = moved.z;

		if (this.bumped && this.holds()) {
			vy = 0.2;
		}

		this.speed = new Vec3(vx * slip * 0.91, (vy - 0.08) * 0.98, vz * slip * 0.91);
	}

	private boolean holds() {
		return this.map.at((int) Math.floor(this.at.x), (int) Math.floor(this.at.y), (int) Math.floor(this.at.z)).is(OsmaraBlocks.CLIMB.block);
	}

	private AABB box(Vec3 at) {
		return new AABB(at.x - HALF, at.y, at.z - HALF, at.x + HALF, at.y + HIGH, at.z + HALF);
	}

	/** Moves the body against everything solid; returns the speed that is left. */
	private Vec3 move(Vec3 v) {
		Vec3 got = this.slide(this.box(this.at), v);
		boolean lands = v.y != got.y && v.y < 0.0;

		// Up a step of half a block or a little more.
		if ((this.ground || lands) && (got.x != v.x || got.z != v.z)) {
			Vec3 up = this.slide(this.box(this.at), new Vec3(0.0, 0.6, 0.0));
			AABB raised = this.box(this.at.add(up));
			Vec3 on = this.slide(raised, new Vec3(v.x, 0.0, v.z));
			Vec3 down = this.slide(this.box(this.at.add(up).add(on)), new Vec3(0.0, -up.y, 0.0));
			Vec3 step = up.add(on).add(down);

			if (step.horizontalDistanceSqr() > got.horizontalDistanceSqr() + 1.0E-9) {
				this.at = this.at.add(step);
				this.ground = true;
				this.bumped = Math.abs(step.x - v.x) > 1.0E-7 || Math.abs(step.z - v.z) > 1.0E-7;
				return new Vec3(Math.abs(step.x - v.x) > 1.0E-7 ? 0.0 : v.x, 0.0, Math.abs(step.z - v.z) > 1.0E-7 ? 0.0 : v.z);
			}
		}

		this.at = this.at.add(got);
		this.ground = lands;
		this.bumped = Math.abs(got.x - v.x) > 1.0E-7 || Math.abs(got.z - v.z) > 1.0E-7;
		return new Vec3(Math.abs(got.x - v.x) > 1.0E-7 ? 0.0 : v.x, Math.abs(got.y - v.y) > 1.0E-7 ? 0.0 : v.y, Math.abs(got.z - v.z) > 1.0E-7 ? 0.0 : v.z);
	}

	private Vec3 slide(AABB box, Vec3 v) {
		List<AABB> walls = this.walls(box.expandTowards(v).inflate(0.01));
		double y = v.y;

		for (AABB wall : walls) {
			y = along(y, box.minY, box.maxY, wall.minY, wall.maxY, over(box.minX, box.maxX, wall.minX, wall.maxX) && over(box.minZ, box.maxZ, wall.minZ, wall.maxZ));
		}

		box = box.move(0.0, y, 0.0);
		double x = v.x;
		double z = v.z;

		for (int pass = 0; pass < 2; pass++) {
			if ((pass == 0) == (Math.abs(v.x) >= Math.abs(v.z))) {
				for (AABB wall : walls) {
					x = along(x, box.minX, box.maxX, wall.minX, wall.maxX, over(box.minY, box.maxY, wall.minY, wall.maxY) && over(box.minZ, box.maxZ, wall.minZ, wall.maxZ));
				}

				box = box.move(x, 0.0, 0.0);
			} else {
				for (AABB wall : walls) {
					z = along(z, box.minZ, box.maxZ, wall.minZ, wall.maxZ, over(box.minX, box.maxX, wall.minX, wall.maxX) && over(box.minY, box.maxY, wall.minY, wall.maxY));
				}

				box = box.move(0.0, 0.0, z);
			}
		}

		return new Vec3(x, y, z);
	}

	private static boolean over(double a0, double a1, double b0, double b1) {
		return a0 < b1 - 1.0E-7 && a1 > b0 + 1.0E-7;
	}

	private static double along(double v, double a0, double a1, double b0, double b1, boolean over) {
		if (over && v > 0.0 && a1 <= b0 + 1.0E-7) {
			return Math.min(v, Math.max(0.0, b0 - a1));
		}

		return over && v < 0.0 && a0 >= b1 - 1.0E-7 ? Math.max(v, Math.min(0.0, b1 - a0)) : v;
	}

	private boolean solid(AABB box) {
		for (AABB wall : this.walls(box)) {
			if (wall.intersects(box)) {
				return true;
			}
		}

		return false;
	}

	/** Everything solid that touches a box: the blocks' own shapes, and what the props collide with. */
	private List<AABB> walls(AABB box) {
		List<AABB> walls = new ArrayList<>();

		for (int x = (int) Math.floor(box.minX); x <= box.maxX; x++) {
			for (int y = (int) Math.floor(box.minY) - 1; y <= box.maxY; y++) {
				for (int z = (int) Math.floor(box.minZ); z <= box.maxZ; z++) {
					BlockState state = this.map.at(x, y, z);

					if (state.isAir()) {
						continue;
					}

					VoxelShape said = this.map.shape(x, y, z);

					if (said != null && (state.is(Blocks.BARRIER) || OsmaraBlocks.anchor(state) || state.is(Blocks.SNOW))) {
						for (AABB part : said.toAabbs()) {
							walls.add(part.move(x, y, z));
						}
					}

					if (said == null || !state.is(Blocks.BARRIER)) {
						for (AABB part : state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs()) {
							walls.add(part.move(x, y, z));
						}
					}
				}
			}
		}

		return walls;
	}

	private static String text(Vec3 at) {
		return String.format(Locale.ROOT, "%.2f %.2f %.2f", at.x, at.y, at.z);
	}
}
