package com.phiro.sabercraft.test.preview;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.prop.TechProps;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Films;
import com.phiro.sabercraft.voyage.Point;

/**
 * Phase 34: whether the harbours' technology leaves the story its room: {@code --views out.txt}. Two questions: does a thing stand in a film's view or before its lens
 * (only cameras at fixed places; those that go with somebody have to be looked at), and does one stand where the story's code puts somebody ({@code Where.map} in the
 * sources; pairs of numbers there have no height, so they are only a hint).
 */
final class TechRoom {
	private static final String NUMBER = "(-?\\d+(?:\\.\\d+)?)F?";
	private static final Pattern PLACE = Pattern.compile("Where\\.map\\(" + NUMBER + ", *" + NUMBER + ", *" + NUMBER);
	private static final Pattern PAIR = Pattern.compile("\\{" + NUMBER + ", *" + NUMBER + "[,}]");
	/** So near to the lens nothing may be, as far as the camera sees it: a small thing fills half the picture then. */
	private static final double LENS = 1.5;
	private static final double SEES = 0.55;
	private static final int STEPS = 12;

	/** A thing: its sheets' corners in the map and the bounds of them all. */
	private record Thing(OsmaraMap.Prop prop, List<float[]> quads, AABB box) {
		String words() {
			return String.format(Locale.ROOT, "%s at %.2f %.2f %.2f", this.prop.type().id, this.prop.x(), this.prop.y(), this.prop.z());
		}
	}

	private TechRoom() {
	}

	static int views(String out) throws IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		List<Thing> things = new ArrayList<>();

		for (List<OsmaraMap.Prop> props : map.allProps()) {
			for (OsmaraMap.Prop prop : props) {
				if (TechProps.ours(prop.type().id) && (prop.overlay() == null || prop.overlay().startsWith("tech."))) {
					things.add(thing(prop));
				}
			}
		}

		Set<String> told = new TreeSet<>();
		int open = 0;

		for (Film film : Films.all()) {
			for (int i = 0; i < film.shots().size(); i++) {
				Film.Shot shot = film.shots().get(i);

				if (!shot.black && !shot.eyes && !shot(things, film.id + " shot " + i, shot, told)) {
					open++;
				}
			}
		}

		try (Stream<Path> files = Files.walk(Path.of(System.getProperty("preview.root", "."), "src/main/java/com/phiro/sabercraft/voyage"))) {
			for (Path file : files.filter(path -> path.toString().endsWith(".java")).sorted().toList()) {
				places(things, file, told);
			}
		}

		Files.write(Path.of(out), told);
		System.out.println(things.size() + " things, " + told.size() + " in the way of the story; " + open + " shots go with somebody and are not checked");
		return 0;
	}

	private static Thing thing(OsmaraMap.Prop prop) {
		double cos = Math.cos(Math.toRadians(prop.yaw()));
		double sin = Math.sin(Math.toRadians(prop.yaw()));
		List<float[]> quads = new ArrayList<>();
		double[] box = {1e9, 1e9, 1e9, -1e9, -1e9, -1e9};

		for (float[] q : PlanetFloats.local(prop)) {
			float[] turned = new float[12];

			for (int i = 0; i < 12; i += 3) {
				turned[i] = (float) (prop.x() + q[i] * cos - q[i + 2] * sin);
				turned[i + 1] = (float) (prop.y() + q[i + 1]);
				turned[i + 2] = (float) (prop.z() + q[i] * sin + q[i + 2] * cos);

				for (int k = 0; k < 3; k++) {
					box[k] = Math.min(box[k], turned[i + k]);
					box[3 + k] = Math.max(box[3 + k], turned[i + k]);
				}
			}

			quads.add(turned);
		}

		return new Thing(prop, quads, quads.isEmpty() ? new AABB(prop.x(), prop.y(), prop.z(), prop.x(), prop.y(), prop.z()) : new AABB(box[0], box[1], box[2], box[3], box[4], box[5]));
	}

	/** False: the camera goes with somebody. */
	private static boolean shot(List<Thing> things, String name, Film.Shot shot, Set<String> told) {
		Point.Stage nobody = new Point.Stage() {
			@Override
			public Vec3 feet(String key) {
				throw new UnsupportedOperationException(key);
			}

			@Override
			public float yaw(String key) {
				throw new UnsupportedOperationException(key);
			}
		};

		for (int step = 0; step <= STEPS; step++) {
			double share = (double) step / STEPS;
			Vec3 eye;
			Vec3 look;

			try {
				eye = shot.camera.in(nobody).lerp(shot.cameraEnd.in(nobody), share);
			} catch (RuntimeException goes) {
				return false;
			}

			try {
				look = shot.look.in(nobody).lerp(shot.lookEnd.in(nobody), share);
			} catch (RuntimeException goes) {
				// (Then at least the lens is free.)
				look = eye;
			}

			double length = look.distanceTo(eye);
			Vec3 way = length < 1.0E-3 ? Vec3.ZERO : look.subtract(eye).scale(1.0 / length);
			Vec3 end = eye.add(way.scale(Math.min(length, 80.0)));

			for (Thing thing : things) {
				if (!thing.box.inflate(LENS).contains(eye) && (length < 1.0E-3 || !thing.box.contains(eye) && thing.box.clip(eye, end).isEmpty())) {
					continue;
				}

				for (float[] q : thing.quads) {
					if (PlanetFloats.toQuad(eye.x, eye.y, eye.z, q, 0) < LENS && seen(eye, way, q)) {
						told.add(String.format(Locale.ROOT, "LENS %s: %s", name, thing.words()));
						break;
					}
				}

				for (float[] q : thing.quads) {
					double far = hit(eye, way, q);

					if (far > 0.0 && far < Math.min(length - 0.3, 80.0)) {
						told.add(String.format(Locale.ROOT, "VIEW %s: %s, %.0f of %.0f m away", name, thing.words(), far, length));
						break;
					}
				}
			}
		}

		return true;
	}

	/** Whether some of a sheet near the lens is before it, not beside or behind it. */
	private static boolean seen(Vec3 eye, Vec3 way, float[] q) {
		float[] points = PlanetFloats.points(q, 0.1, 30);

		for (int i = 0; i < points.length; i += 3) {
			Vec3 to = new Vec3(points[i], points[i + 1], points[i + 2]).subtract(eye);

			if (to.length() < LENS && (way == Vec3.ZERO || to.dot(way) > SEES * to.length())) {
				return true;
			}
		}

		return false;
	}

	/** How far along a ray a sheet with four corners is met, or -1. */
	private static double hit(Vec3 eye, Vec3 way, float[] q) {
		return Math.max(hit(eye, way, q, 0, 3, 6), hit(eye, way, q, 0, 6, 9));
	}

	private static double hit(Vec3 eye, Vec3 way, float[] q, int a, int b, int c) {
		Vec3 corner = new Vec3(q[a], q[a + 1], q[a + 2]);
		Vec3 one = new Vec3(q[b], q[b + 1], q[b + 2]).subtract(corner);
		Vec3 other = new Vec3(q[c], q[c + 1], q[c + 2]).subtract(corner);
		Vec3 across = way.cross(other);
		double det = one.dot(across);

		if (Math.abs(det) < 1.0E-9) {
			return -1.0;
		}

		Vec3 from = eye.subtract(corner);
		double u = from.dot(across) / det;
		Vec3 up = from.cross(one);
		double v = way.dot(up) / det;
		return u < 0.0 || v < 0.0 || u + v > 1.0 ? -1.0 : other.dot(up) / det;
	}

	private static void places(List<Thing> things, Path file, Set<String> told) throws IOException {
		List<String> lines = Files.readAllLines(file);

		for (int i = 0; i < lines.size(); i++) {
			String from = file.getFileName() + ":" + (i + 1);
			Matcher place = PLACE.matcher(lines.get(i));

			while (place.find()) {
				double x = Double.parseDouble(place.group(1));
				double y = Double.parseDouble(place.group(2));
				double z = Double.parseDouble(place.group(3));
				AABB body = new AABB(x - 0.24, y + 0.1, z - 0.24, x + 0.24, y + 1.75, z + 0.24);

				for (Thing thing : things) {
					if (thing.box.intersects(body) && meets(thing, body)) {
						told.add(String.format(Locale.ROOT, "STANDS %s (%.2f %.2f %.2f): %s", from, x, y, z, thing.words()));
					}
				}
			}

			Matcher pair = PAIR.matcher(lines.get(i));

			while (pair.find()) {
				double x = Double.parseDouble(pair.group(1));
				double z = Double.parseDouble(pair.group(2));

				for (Thing thing : things) {
					AABB body = new AABB(x - 0.24, thing.prop.y() + 0.1, z - 0.24, x + 0.24, thing.prop.y() + 1.75, z + 0.24);

					if (x > 20.0 && z > 20.0 && thing.box.intersects(body) && !thing.prop.type().solid(thing.prop).isEmpty() && meets(thing, body)) {
						told.add(String.format(Locale.ROOT, "MAYBE %s {%.2f, %.2f}: %s", from, x, z, thing.words()));
					}
				}
			}
		}
	}

	/** Whether a sheet of a thing or its collision reaches into a box. */
	private static boolean meets(Thing thing, AABB body) {
		if (thing.prop.type().solid(thing.prop).stream().anyMatch(box -> box.intersects(body))) {
			return true;
		}

		for (float[] q : thing.quads) {
			float[] points = PlanetFloats.points(q, 0.08, 40);

			for (int i = 0; i < points.length; i += 3) {
				if (body.contains(points[i], points[i + 1], points[i + 2])) {
					return true;
				}
			}
		}

		return false;
	}
}
