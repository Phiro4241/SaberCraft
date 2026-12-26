package com.phiro.sabercraft.test.preview;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import javax.imageio.ImageIO;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.Mth;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.vehicle.Course;

/**
 * Development tool (Phase 34, not part of the mod): measures the courses for speeders without the game: how narrow their bends are, how
 * rough the ground is, how much room there is beside the line, how far one sees along it from the saddle.
 *
 * <pre>
 * survey name[,name]                 the numbers of these courses (a, b, c, chase.m3): summary, and every place that is worse than it should be
 * every name                         a line every ten blocks
 * picture x0 z0 x1 z1 scale out.png [name...]   the land from above with these courses on it
 * cams name step [from to]           where the camera is every so many blocks (for PlanetPreview --cam)
 * clutter name wide                  every prop and every standing block within so many blocks of the line
 * heights out.bin                    two numbers (floats) for every column of the map, z by z: the bare land, and the top of what stands there
 * line x z x z ...                   the numbers of a line that is not in the map yet (closed if it ends where it begins)
 * </pre>
 */
public final class CourseSurvey {
	/** Eyes behind the saddle, as the camera has them. */
	private static final double EYE = 2.9;
	private static final double BACK = 4.6;

	private static OsmaraMap map;

	private CourseSurvey() {
	}

	/** What is measured at a point of a line. */
	record Point(double along, Vec3 at, double floor, double radius, int turn, double climb, double step, double left, double right, double sight) {
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		map = OsmaraMap.get();
		map.buildAll();

		switch (args[0]) {
			case "survey" -> {
				for (String name : args[1].split(",")) {
					tell(name, measure(points(name)), false);
				}
			}
			case "every" -> tell(args[1], measure(points(args[1])), true);
			case "line" -> {
				double[][] gates = new double[(args.length - 1) / 2][];

				for (int i = 0; i < gates.length; i++) {
					gates[i] = new double[] {Double.parseDouble(args[i * 2 + 1]), Double.parseDouble(args[i * 2 + 2])};
				}

				double[] xz = new double[gates.length * 2];

				for (int i = 0; i < xz.length; i++) {
					xz[i] = gates[i / 2][i % 2];
				}

				tell("line", measure(points(Course.through("line", xz))), false);
			}
			case "picture" -> picture(args);
			case "heights" -> heights(args[1]);
			case "clutter" -> clutter(args[1], Double.parseDouble(args[2]));
			case "cams" -> cams(args[1], Integer.parseInt(args[2]), args.length > 3 ? Integer.parseInt(args[3]) : 0, args.length > 4 ? Integer.parseInt(args[4]) : 100000);
			default -> throw new IllegalArgumentException(args[0]);
		}

		System.exit(0);
	}

	private static List<Vec3> points(String name) {
		return points(name.equals("chase.m3") ? com.phiro.sabercraft.voyage.quest.m3.ChaseCourse.get() : Course.of(name));
	}

	/** A point every block. */
	private static List<Vec3> points(Course course) {
		List<Vec3> all = new ArrayList<>();
		double step = 1.0 / course.metres(1.0);

		for (double at = 0.0; at < course.length(); at += step) {
			all.add(course.at(at));
		}

		return all;
	}

	// --- What stands there ------------------------------------------------------------------------------------------------------

	static VoxelShape shape(int x, int y, int z) {
		VoxelShape own = map.shape(x, y, z);

		if (own != null) {
			return own;
		}

		BlockState state = map.at(x, y, z);
		return state.isAir() ? net.minecraft.world.phys.shapes.Shapes.empty() : state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
	}

	/** The height of what one drives over there, looked for from a little above a height downwards. */
	static double floor(double x, double from, double z) {
		int bx = Mth.floor(x);
		int bz = Mth.floor(z);

		for (int y = Mth.floor(from + 1.6); y > from - 12; y--) {
			VoxelShape shape = shape(bx, y, bz);
			double top = shape.isEmpty() ? Double.NEGATIVE_INFINITY : shape.max(net.minecraft.core.Direction.Axis.Y, z - bz, x - bx);

			if (top != Double.NEGATIVE_INFINITY) {
				return y + top;
			}
		}

		return Double.NaN;
	}

	private static boolean solid(double x, double low, double high, double z) {
		int bx = Mth.floor(x);
		int bz = Mth.floor(z);

		for (int y = Mth.floor(low); y <= Mth.floor(high); y++) {
			for (AABB box : shape(bx, y, bz).toAabbs()) {
				if (box.move(bx, y, bz).contains(x, Mth.clamp(y + 0.5 * (box.minY + box.maxY), low, high), z)) {
					return true;
				}
			}
		}

		return false;
	}

	/** How much room there is beside the line until something stands there that a speeder does not come over. */
	private static double room(Vec3 at, double floor, double sx, double sz) {
		double here = floor;

		for (double d = 0.5; d < 12.0; d += 0.5) {
			double x = at.x + sx * d;
			double z = at.z + sz * d;
			double there = floor(x, here, z);

			if (Double.isNaN(there) || there < here - 3.0 || there > here + 1.05 || solid(x, there + 0.9, there + 2.2, z)) {
				return d - 0.5;
			}

			here = there;
		}

		return 12.0;
	}

	/** How far along the line one sees its ground from behind the saddle. */
	private static double sight(List<Vec3> line, double[] floors, int i) {
		Vec3 here = line.get(i);
		Vec3 back = line.get(Math.max(0, i - 5));
		Vec3 way = here.subtract(back).multiply(1.0, 0.0, 1.0);
		way = way.lengthSqr() < 1.0E-6 ? Vec3.ZERO : way.normalize();
		Vec3 eye = new Vec3(here.x - way.x * BACK, floors[i] + EYE, here.z - way.z * BACK);
		int hidden = 0;

		for (int k = i + 6; k < Math.min(line.size(), i + 120); k += 2) {
			Vec3 to = new Vec3(line.get(k).x, floors[k] + 0.6, line.get(k).z);
			double far = to.distanceTo(eye);
			boolean clear = true;

			for (double d = 1.0; d < far - 1.0 && clear; d += 0.5) {
				Vec3 p = eye.lerp(to, d / far);
				clear = !solid(p.x, p.y, p.y, p.z);
			}

			hidden = clear ? 0 : hidden + 1;

			if (hidden > 2) {
				return k - 6 - i;
			}
		}

		return Math.min(120, line.size() - i);
	}

	private static List<Point> measure(List<Vec3> line) {
		int n = line.size();
		double[] floors = new double[n];
		double last = line.getFirst().y;

		for (int i = 0; i < n; i++) {
			double f = floor(line.get(i).x, Math.max(last, line.get(i).y), line.get(i).z);
			floors[i] = Double.isNaN(f) ? last : f;
			last = floors[i];
		}

		boolean closed = line.getFirst().subtract(line.getLast()).horizontalDistance() < 30.0;
		List<Point> all = new ArrayList<>();

		for (int i = 0; i < n; i++) {
			Vec3 a = line.get(closed ? Math.floorMod(i - 5, n) : Math.max(0, i - 5));
			Vec3 b = line.get(i);
			Vec3 c = line.get(closed ? (i + 5) % n : Math.min(n - 1, i + 5));
			double one = Math.hypot(b.x - a.x, b.z - a.z);
			double two = Math.hypot(c.x - b.x, c.z - b.z);
			double three = Math.hypot(c.x - a.x, c.z - a.z);
			double cross = (b.x - a.x) * (c.z - a.z) - (b.z - a.z) * (c.x - a.x);
			double radius = Math.abs(cross) < 1.0E-6 ? 999.0 : Math.min(999.0, one * two * three / (2.0 * Math.abs(cross)));
			double climb = (floors[Math.min(n - 1, i + 6)] - floors[Math.max(0, i - 6)]) / 12.0;
			double step = i == 0 ? 0.0 : floors[i] - floors[i - 1];
			double far = Math.max(1.0E-6, three);
			double sx = -(c.z - a.z) / far;
			double sz = (c.x - a.x) / far;
			all.add(new Point(i, b, floors[i], radius, cross > 0 ? 1 : -1, climb, step, room(b, floors[i], -sx, -sz), room(b, floors[i], sx, sz), sight(line, floors, i)));
		}

		return all;
	}

	private static void tell(String name, List<Point> all, boolean every) {
		double least = all.stream().mapToDouble(Point::radius).min().orElse(0);
		double steep = all.stream().mapToDouble(p -> Math.abs(p.climb)).max().orElse(0);
		double step = all.stream().mapToDouble(p -> Math.abs(p.step)).max().orElse(0);
		double room = all.stream().mapToDouble(p -> Math.min(p.left, p.right)).min().orElse(0);
		double sight = all.stream().limit(Math.max(1, all.size() - 60)).mapToDouble(Point::sight).min().orElse(0);
		System.out.printf(Locale.ROOT, "COURSE %s: %d blocks, narrowest bend r %.0f, bends below 22: %.0f %% of the way, steepest %.2f, highest step %.2f, least room %.1f, shortest sight %.0f%n", name, all.size(), least,
				100.0 * all.stream().filter(p -> p.radius < 22.0).count() / all.size(), steep, step, room, sight);
		StringBuilder ramps = new StringBuilder();

		for (int i = 6; i + 1 < all.size(); i++) {
			Vec3 at = all.get(i).at;
			Vec3 way = all.get(i + 1).at.subtract(at).normalize();
			boolean ramp = false;

			for (double side = -4.0; side <= 4.0; side += 1.0) {
				ramp |= map.at(Mth.floor(at.x - way.z * side), Mth.floor(all.get(i).floor + 1.4), Mth.floor(at.z + way.x * side)).getBlock().getDescriptionId().contains("crimson_");
			}

			if (ramp && (ramps.isEmpty() || i - Integer.parseInt(ramps.substring(ramps.lastIndexOf(" ") + 1)) > 12)) {
				ramps.append(' ').append(i);
			}
		}

		System.out.println("  ramps at" + ramps);
		int from = -1;
		String was = "";

		for (int i = 0; i <= all.size(); i++) {
			String now = i == all.size() ? "" : worse(all.get(i), i, all.size());

			if (!now.equals(was)) {
				if (!was.isEmpty()) {
					Point p = all.get((from + i) / 2);
					System.out.printf(Locale.ROOT, "  %4d-%-4d %-28s near %.0f %.0f (r %.0f %s, room %.1f/%.1f, sight %.0f, step %.2f, climb %.2f)%n", from, i - 1, was, p.at.x, p.at.z, p.radius, p.turn > 0 ? "right" : "left",
							p.left, p.right, p.sight, p.step, p.climb);
				}

				from = i;
				was = now;
			}

			if (every && i < all.size() && i % 10 == 0) {
				Point p = all.get(i);
				System.out.printf(Locale.ROOT, "%4d  %.1f %.1f %.1f  r %.0f %s room %.1f/%.1f sight %.0f step %.2f climb %.2f%n", i, p.at.x, p.floor, p.at.z, p.radius, p.turn > 0 ? "right" : "left", p.left, p.right, p.sight, p.step,
						p.climb);
			}
		}
	}

	private static void clutter(String name, double wide) {
		List<Vec3> all = points(name);

		for (List<OsmaraMap.Prop> props : map.allProps()) {
			for (OsmaraMap.Prop prop : props) {
				int at = nearest(all, prop.x(), prop.z());
				double off = Math.hypot(all.get(at).x - prop.x(), all.get(at).z - prop.z());

				if (off < wide && !prop.type().id.startsWith("w_race")) {
					System.out.printf(Locale.ROOT, "%4d off %4.1f  %s v%d at %.1f %.2f %.1f%s%n", at, off, prop.type().id, prop.variant(), prop.x(), prop.y(), prop.z(),
							prop.overlay() == null ? "" : " (" + prop.overlay() + ")");
				}
			}
		}

		java.util.Set<BlockPos> seen = new java.util.HashSet<>();
		int r = (int) Math.ceil(wide);

		for (int i = 0; i < all.size(); i++) {
			double floor = floor(all.get(i).x, map.surface(Mth.floor(all.get(i).x), Mth.floor(all.get(i).z)) + 2.0, all.get(i).z);

			for (int x = -r; x <= r; x++) {
				for (int z = -r; z <= r; z++) {
					BlockPos pos = BlockPos.containing(all.get(i).x + x, floor + 1.4, all.get(i).z + z);

					if (Math.hypot(pos.getX() + 0.5 - all.get(i).x, pos.getZ() + 0.5 - all.get(i).z) > wide || !seen.add(pos.atY(0))) {
						continue;
					}

					for (int y = 0; y < 3; y++) {
						BlockPos p = pos.above(y);

						if (!shape(p.getX(), p.getY(), p.getZ()).isEmpty()) {
							System.out.printf(Locale.ROOT, "%4d block %s at %d %d %d (floor %.2f)%n", i, map.at(p.getX(), p.getY(), p.getZ()).getBlock().getDescriptionId(), p.getX(), p.getY(), p.getZ(), floor);
							break;
						}
					}
				}
			}
		}
	}

	private static int nearest(List<Vec3> all, double x, double z) {
		int best = 0;
		double far = Double.MAX_VALUE;

		for (int i = 0; i < all.size(); i++) {
			double d = Math.hypot(all.get(i).x - x, all.get(i).z - z);

			if (d < far) {
				far = d;
				best = i;
			}
		}

		return best;
	}

	private static void heights(String out) throws Exception {
		int n = com.phiro.sabercraft.planet.Osmara.SIZE;
		float[] all = new float[n * n * 2];
		IntStream.range(0, n).parallel().forEach(z -> {
			for (int x = 0; x < n; x++) {
				int y = 230;

				while (y > 1 && shape(x, y, z).isEmpty() && map.at(x, y, z).getFluidState().isEmpty()) {
					y--;
				}

				VoxelShape shape = shape(x, y, z);
				all[(z * n + x) * 2] = map.surface(x, z) + 1.0F;
				all[(z * n + x) * 2 + 1] = (float) (y + (shape.isEmpty() ? 0.9 : shape.max(net.minecraft.core.Direction.Axis.Y)));
			}
		});
		java.nio.ByteBuffer bytes = java.nio.ByteBuffer.allocate(all.length * 4).order(java.nio.ByteOrder.LITTLE_ENDIAN);
		bytes.asFloatBuffer().put(all);
		java.nio.file.Files.write(java.nio.file.Path.of(out), bytes.array());
	}

	private static void cams(String name, int step, int from, int to) {
		List<Point> all = measure(points(name));

		for (int i = from; i < Math.min(to, all.size()); i += step) {
			Vec3 a = all.get(Math.max(0, i - 4)).at;
			Vec3 b = all.get(Math.min(all.size() - 1, i + 4)).at;
			double yaw = Math.toDegrees(Math.atan2(-(b.x - a.x), b.z - a.z));
			double r = Math.toRadians(yaw);
			Vec3 at = all.get(i).at;
			System.out.printf(Locale.ROOT, "%.2f,%.2f,%.2f,%.0f,13,74%n", at.x + Math.sin(r) * BACK, all.get(i).floor + EYE, at.z - Math.cos(r) * BACK, yaw);
		}
	}

	private static String worse(Point p, int i, int n) {
		String text = "";
		text += p.radius < 18.0 ? "BEND " : p.radius < 24.0 ? "bend " : "";
		text += Math.min(p.left, p.right) < 3.0 ? "ROOM " : Math.min(p.left, p.right) < 4.5 ? "room " : "";
		text += p.sight < 24.0 && i < n - 60 ? "SIGHT " : p.sight < 36.0 && i < n - 60 ? "sight " : "";
		text += Math.abs(p.step) > 0.55 ? "STEP " : "";
		text += Math.abs(p.climb) > 0.42 ? "CLIMB " : "";
		return text.trim();
	}

	// --- From above -----------------------------------------------------------------------------------------------------------------

	private static void picture(String[] args) throws Exception {
		int x0 = Integer.parseInt(args[1]);
		int z0 = Integer.parseInt(args[2]);
		int x1 = Integer.parseInt(args[3]);
		int z1 = Integer.parseInt(args[4]);
		int k = Integer.parseInt(args[5]);
		int w = x1 - x0;
		int h = z1 - z0;
		double[] tops = new double[w * h];
		int[] ground = new int[w * h];
		IntStream.range(0, h).parallel().forEach(j -> {
			for (int i = 0; i < w; i++) {
				int x = x0 + i;
				int z = z0 + j;
				int y = 210;

				while (y > 1 && shape(x, y, z).isEmpty() && map.at(x, y, z).getFluidState().isEmpty()) {
					y--;
				}

				VoxelShape shape = shape(x, y, z);
				tops[i + j * w] = y + (shape.isEmpty() ? 0.9 : shape.max(net.minecraft.core.Direction.Axis.Y));
				BlockState state = map.at(x, y, z);
				ground[i + j * w] = state.is(net.minecraft.world.level.block.Blocks.BARRIER) ? 0xD02090 : state.getFluidState().isEmpty() ? colour(state) : 0x3070C0;
			}
		});
		BufferedImage image = new BufferedImage(w * k, h * k, BufferedImage.TYPE_INT_RGB);

		for (int j = 0; j < h; j++) {
			for (int i = 0; i < w; i++) {
				double y = tops[i + j * w];
				double west = i > 0 ? tops[i - 1 + j * w] : y;
				double north = j > 0 ? tops[i + (j - 1) * w] : y;
				double light = Mth.clamp(0.85 + Mth.clamp((y - west + y - north) * 0.14, -0.55, 0.45) + (y - 62) * 0.012, 0.15, 1.5);
				int c = ground[i + j * w];
				int rgb = (int) Math.min(255, (c >> 16 & 255) * light) << 16 | (int) Math.min(255, (c >> 8 & 255) * light) << 8 | (int) Math.min(255, (c & 255) * light);

				for (int a = 0; a < k; a++) {
					for (int b = 0; b < k; b++) {
						image.setRGB(i * k + a, j * k + b, rgb);
					}
				}
			}
		}

		Graphics2D g = image.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 5 + 2 * k));
		g.setColor(new Color(255, 255, 255, 120));

		for (int x = (x0 + 19) / 20 * 20; x < x1; x += 20) {
			g.drawLine((x - x0) * k, 0, (x - x0) * k, h * k);
			g.drawString("" + x, (x - x0) * k + 2, 5 + 2 * k);
		}

		for (int z = (z0 + 19) / 20 * 20; z < z1; z += 20) {
			g.drawLine(0, (z - z0) * k, w * k, (z - z0) * k);
			g.drawString("" + z, 2, (z - z0) * k - 2);
		}

		for (int a = 7; a < args.length; a++) {
			List<Point> all;
			List<Vec3> marks = new ArrayList<>();

			if (args[a].contains(":")) {
				// (A line that is not in the map: x:z/x:z...)
				String[] parts = args[a].split("/");
				double[] xz = new double[parts.length * 2];

				for (int i = 0; i < parts.length; i++) {
					xz[i * 2] = Double.parseDouble(parts[i].split(":")[0]);
					xz[i * 2 + 1] = Double.parseDouble(parts[i].split(":")[1]);
				}

				Course course = Course.through("line", xz);
				course.gates.forEach(gate -> marks.add(gate.at()));
				all = measure(points(course));
				tell("line", all, false);
			} else {
				Course course = args[a].equals("chase.m3") ? com.phiro.sabercraft.voyage.quest.m3.ChaseCourse.get() : Course.of(args[a]);
				course.gates.forEach(gate -> marks.add(gate.at()));
				all = measure(points(course));
			}

			g.setStroke(new BasicStroke(2.0F));

			for (int i = 1; i < all.size(); i++) {
				Point p = all.get(i);
				Point q = all.get(i - 1);
				g.setColor(p.radius < 18 ? Color.RED : p.radius < 24 ? Color.ORANGE : p.sight < 30 && i < all.size() - 60 ? Color.CYAN : Color.GREEN);
				g.drawLine((int) ((q.at.x - x0) * k), (int) ((q.at.z - z0) * k), (int) ((p.at.x - x0) * k), (int) ((p.at.z - z0) * k));

				if (Math.min(p.left, p.right) < 3.0) {
					g.setColor(Color.MAGENTA);
					g.fillRect((int) ((p.at.x - x0) * k) - 2, (int) ((p.at.z - z0) * k) - 2, 5, 5);
				}
			}

			for (int i = 0; i < marks.size(); i++) {
				Vec3 m = marks.get(i);
				g.setColor(Color.WHITE);
				g.fillOval((int) ((m.x - x0) * k) - 3, (int) ((m.z - z0) * k) - 3, 7, 7);
				g.drawString("" + i, (int) ((m.x - x0) * k) + 5, (int) ((m.z - z0) * k) + 4);
			}
		}

		g.dispose();
		ImageIO.write(image, "png", new File(args[6]));
		System.out.println(args[6]);
	}

	private static int colour(BlockState state) {
		return state.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).col;
	}
}
