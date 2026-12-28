package com.phiro.sabercraft.test.preview;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.client.voyage.OfflineActor;
import com.phiro.sabercraft.client.voyage.figure.Moves;
import com.phiro.sabercraft.client.voyage.figure.PoseCheck;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.folk.ActPlaces;

/**
 * Development tool, Phase 34 ({@code PlanetPreview --seats out.txt [marks and rows whose names contain this]}): whether
 * anybody's head, trunk or limbs are inside of something. Everybody is set down where the days, the
 * rounds and the seats of the map have them, does what they do there, and the pieces of the body are
 * held against the surfaces of the things and the blocks around. Told as well: seats with nothing
 * under them, and places too near to each other for two.
 */
final class SeatCheck {
	/** So deep something may be in somebody before one sees it (a head is looked at more closely). */
	private static final float HEAD = 0.05F;
	private static final float BODY = 0.075F;
	private static final Map<OsmaraMap.Prop, float[]> SURFACES = new HashMap<>();

	private SeatCheck() {
	}

	private record Case(String who, String place, Where where, Actor.Pose pose, String act, String held) {
	}

	static int run(String out, String[] only) throws IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		Map<String, Case> cases = new LinkedHashMap<>();

		for (OsmaraMap.Mark mark : map.marks("")) {
			if (mark.name().endsWith(".seat")) {
				cases.put(mark.name() + " SIT", new Case("(seat)", mark.name(), Where.of(mark.name()), Actor.Pose.SIT, "", ""));
			}
		}

		for (ActPlaces.Row row : ActPlaces.all()) {
			if (!row.walking() && Where.PLANET.equals(row.where().place())) {
				cases.putIfAbsent(row.place() + " " + row.pose() + " " + row.act(), new Case(row.who(), row.place(), row.where(), row.pose(), row.act(), row.held()));
			}
		}

		for (String line : Files.readAllLines(Path.of(System.getProperty("preview.root", "."), "src/gametest/resources/assets/sabercraft-gametest/works.txt"))) {
			if (!line.isBlank() && !line.startsWith("#")) {
				String[] n = line.trim().split("\\s+");
				String[] act = n[1].split(":", 2);
				Where where = Character.isDigit(n[3].charAt(0)) ? Where.map(Double.parseDouble(n[3]), Double.parseDouble(n[4]), Double.parseDouble(n[5]), Float.parseFloat(n[6])) : Where.of(n[3]);
				cases.putIfAbsent(line, new Case(n[0], n[3], where, Actor.Pose.valueOf(n[2]), act[0], act.length > 1 ? act[1] : ""));
			}
		}

		story(cases);
		Map<String, String> told = new TreeMap<>();
		int count = 0;

		for (Case one : cases.values()) {
			if (only.length > 0 && !one.place.contains(only[0]) && !one.who.contains(only[0])) {
				continue;
			}

			count++;
			look(map, one, told);
		}

		List<String> lines = new ArrayList<>(told.values());
		Files.write(Path.of(out), lines);
		lines.stream().limit(400).forEach(System.out::println);
		System.out.println(count + " people looked at, " + lines.size() + " of them with something in them");
		return lines.isEmpty() ? 0 : 1;
	}

	private static void look(OsmaraMap map, Case one, Map<String, String> told) {
		String look = one.who.contains("child") || one.who.equals("pip") ? "child:3" : "man:7";
		OfflineActor actor = new OfflineActor(look, 7, 100.0F);
		actor.pose = one.pose;
		actor.act = one.act;
		actor.held = one.held;
		actor.yaw = 0.0F;
		actor.head = 0.0F;
		double scale = actor.view.def.scale();
		Vec3 at = one.where.at();
		double yaw = Math.toRadians(one.where.yaw());
		double cos = Math.cos(yaw);
		double sin = Math.sin(yaw);
		List<Object[]> near = new ArrayList<>();

		for (int x = (int) Math.floor(at.x) - 3; x <= at.x + 3; x++) {
			for (int z = (int) Math.floor(at.z) - 3; z <= at.z + 3; z++) {
				for (int y = (int) Math.floor(at.y) - 3; y <= at.y + 5; y++) {
					for (OsmaraMap.Prop prop : map.props(x, y, z)) {
						if (prop.overlay() == null) {
							near.add(new Object[] {prop, surface(prop)});
						}
					}
				}
			}
		}

		// (Into the rig's space, and only what is near enough.)
		for (Object[] thing : near) {
			float[] points = (float[]) thing[1];
			float[] close = new float[points.length];
			int n = 0;

			for (int p = 0; p < points.length; p += 3) {
				double dx = (points[p] - at.x) / scale;
				double dy = (points[p + 1] - at.y) / scale;
				double dz = (points[p + 2] - at.z) / scale;

				if (dx * dx + dz * dz < 1.7 && dy > -0.2 && dy < 2.2) {
					close[n++] = (float) (cos * dx + sin * dz);
					close[n++] = (float) dy;
					close[n++] = (float) (-sin * dx + cos * dz);
				}
			}

			thing[1] = java.util.Arrays.copyOf(close, n);
		}

		Map<String, Float> worst = new TreeMap<>();

		for (int i = 0; i < 90; i++) {
			actor.frame(0.05F);
			List<PoseCheck.Part> parts = PoseCheck.parts(actor);

			if (i < 30 || i % 6 != 0) {
				continue;
			}

			for (PoseCheck.Part part : parts) {
				float most = part.name().equals("head") ? HEAD : BODY;

				for (Object[] thing : near) {
					OsmaraMap.Prop prop = (OsmaraMap.Prop) thing[0];
					float[] points = (float[]) thing[1];

					for (int p = 0; p < points.length; p += 3) {
						float deep = part.depth(points[p], points[p + 1], points[p + 2]);

						if (deep > most) {
							worst.merge(part.name() + " in " + prop.type().id, deep, Math::max);
						}
					}
				}

				for (int k = 0; k < 45; k++) {
					double[] p = part.at(k % 3 - 1, k / 9 / 2.0 - 1.0, k / 3 % 3 - 1, most);
					double x = at.x + scale * (cos * p[0] - sin * p[2]);
					double y = at.y + scale * p[1];
					double z = at.z + scale * (sin * p[0] + cos * p[2]);
					int bx = (int) Math.floor(x);
					int by = (int) Math.floor(y);
					int bz = (int) Math.floor(z);

					for (AABB box : PlanetFloats.shape(map, null, bx, by, bz)) {
						if (box.contains(x - bx, y - by, z - bz)) {
							worst.merge(part.name() + " in block " + net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(map.at(bx, by, bz).getBlock()).getPath(), most, Math::max);
						}
					}
				}
			}
		}

		if (one.pose == Actor.Pose.SIT) {
			double top = seat(map, at, scale, near);

			if (Double.isNaN(top)) {
				worst.put("NOTHING to sit on", 1.0F);
			} else if (Math.abs(top - Moves.SEAT) > 0.07) {
				worst.put(String.format(Locale.ROOT, "SITS %.2f too %s", Math.abs(top - Moves.SEAT), top < Moves.SEAT ? "high" : "low"), 1.0F);
			}
		}

		if (!worst.isEmpty()) {
			StringBuilder words = new StringBuilder();
			worst.forEach((what, deep) -> words.append("; ").append(what).append(deep == 1.0F ? "" : String.format(Locale.ROOT, " %.2f", deep)));
			told.put(one.place + " " + one.pose + " " + one.act, String.format(Locale.ROOT, "%-34s %-6s %-9s %-14s %.1f %.2f %.1f %.0f  %s", one.place, one.pose, one.act, one.who, at.x, at.y, at.z, one.where.yaw(), words.substring(2)));
		}
	}

	/** How high what they sit on is over the mark they are set to; NaN: nothing there. */
	private static double seat(OsmaraMap map, Vec3 at, double scale, List<Object[]> near) {
		double top = Double.NaN;

		for (Object[] thing : near) {
			float[] points = (float[]) thing[1];

			for (int p = 0; p < points.length; p += 3) {
				double dy = points[p + 1] * scale;

				if (dy > 0.05 && dy < 0.85 && Math.hypot(points[p], points[p + 2] + 0.03) * scale < 0.13 && !(dy <= top)) {
					top = dy;
				}
			}
		}

		for (double up = 0.05; up < 0.85; up += 0.02) {
			int bx = (int) Math.floor(at.x);
			int by = (int) Math.floor(at.y + up);
			int bz = (int) Math.floor(at.z);

			for (AABB box : PlanetFloats.shape(map, null, bx, by, bz)) {
				if (box.contains(at.x - bx, at.y + up - by, at.z - bz) && !(up <= top)) {
					top = up;
				}
			}
		}

		return top;
	}

	private static final java.util.regex.Pattern CAST = java.util.regex.Pattern.compile("(?:cast|figure)\\((?:s, )?\"([^\"]+)\", (?:\"[a-z]+:?[0-9]*\", )?(?:\"([a-z0-9]+\\.[a-z0-9.]+)\"|Where\\.of\\(\"([a-z0-9.]+)\"\\)|Where\\.map\\(([-0-9.]+), ([-0-9.]+), ([-0-9.]+), ([-0-9.]+)F?\\))\\)(.*)");
	private static final java.util.regex.Pattern NAME = java.util.regex.Pattern.compile("Actor (\\w+) = ");
	private static final java.util.regex.Pattern ACT = java.util.regex.Pattern.compile("\\.act\\(\"([^\"]*)\"\\)");
	private static final java.util.regex.Pattern HELD = java.util.regex.Pattern.compile("\\.hold\\(\"([^\"]*)\"\\)");
	private static final java.util.regex.Pattern POSE = java.util.regex.Pattern.compile("Pose\\.([A-Z]+)");

	/** Those the missions set down somewhere, as far as one can read it in one line of the source. */
	private static void story(Map<String, Case> cases) throws IOException {
		try (java.util.stream.Stream<Path> files = Files.walk(Path.of(System.getProperty("preview.root", "."), "src/main/java/com/phiro/sabercraft/voyage/quest"))) {
			for (Path file : files.filter(f -> f.toString().endsWith(".java")).sorted().toList()) {
				List<String> all = Files.readAllLines(file);

				for (int n = 0; n < all.size(); n++) {
					String line = all.get(n);
					java.util.regex.Matcher m = CAST.matcher(line);

					if (!m.find()) {
						continue;
					}

					String mark = m.group(2) != null ? m.group(2) : m.group(3);
					Where where;

					if (mark == null) {
						where = Where.map(Double.parseDouble(m.group(4)), Double.parseDouble(m.group(5)), Double.parseDouble(m.group(6)), Float.parseFloat(m.group(7)));
					} else {
						if (OsmaraMap.get().mark(mark) == null) {
							continue;
						}

						where = Where.of(mark);
					}

					String rest = m.group(8);
					java.util.regex.Matcher name = NAME.matcher(line);

					if (name.find()) {
						// (And what the lines after it do with the same one.)
						for (int k = n + 1; k < Math.min(all.size(), n + 6) && !all.get(k).contains(".cast("); k++) {
							if (all.get(k).trim().startsWith(name.group(1) + ".")) {
								rest += all.get(k).trim();
							}
						}
					}

					java.util.regex.Matcher act = ACT.matcher(rest);
					java.util.regex.Matcher held = HELD.matcher(rest);
					java.util.regex.Matcher pose = POSE.matcher(rest);
					String who = file.getFileName().toString().replace(".java", "") + " " + m.group(1);
					String place = mark == null ? String.format(Locale.ROOT, "%.1f,%.1f,%.1f", where.at().x, where.at().y, where.at().z) : mark;
					Actor.Pose how = pose.find() ? Actor.Pose.valueOf(pose.group(1)) : Actor.Pose.STAND;
					String does = act.find() ? act.group(1) : "";
					cases.putIfAbsent("story " + place + " " + how + " " + does, new Case(who, place, where, how, does, held.find() ? held.group(1) : ""));
				}
			}
		}
	}

	/** Points on the surfaces of a prop, four centimetres apart. */
	private static float[] surface(OsmaraMap.Prop prop) {
		return SURFACES.computeIfAbsent(prop, key -> {
			PropModels.Model model = PropModels.of(prop.type().id);

			if (model == null) {
				return new float[0];
			}

			List<BlockQuads.Quad> quads = new ArrayList<>();
			model.draw(new MeshBuilder(PlanetPreview.sink(quads, prop.x(), prop.y(), prop.z(), prop.yaw())), prop.variant());
			List<Float> all = new ArrayList<>();

			for (BlockQuads.Quad q : quads) {
				int n = steps(q.xyz, 0, 3, 9, 6);
				int m = steps(q.xyz, 0, 9, 3, 6);

				for (int a = 0; a <= n; a++) {
					for (int b = 0; b <= m; b++) {
						float u = a / (float) n;
						float v = b / (float) m;

						for (int i = 0; i < 3; i++) {
							all.add((q.xyz[i] * (1 - u) + q.xyz[i + 3] * u) * (1 - v) + (q.xyz[i + 9] * (1 - u) + q.xyz[i + 6] * u) * v);
						}
					}
				}
			}

			float[] points = new float[all.size()];

			for (int i = 0; i < points.length; i++) {
				points[i] = all.get(i);
			}

			return points;
		});
	}

	private static int steps(float[] p, int a, int b, int c, int d) {
		double one = Math.sqrt(Math.pow(p[a] - p[b], 2) + Math.pow(p[a + 1] - p[b + 1], 2) + Math.pow(p[a + 2] - p[b + 2], 2));
		double two = Math.sqrt(Math.pow(p[c] - p[d], 2) + Math.pow(p[c + 1] - p[d + 1], 2) + Math.pow(p[c + 2] - p[d + 2], 2));
		return Math.clamp((int) Math.ceil(Math.max(one, two) / 0.04), 1, 120);
	}
}
