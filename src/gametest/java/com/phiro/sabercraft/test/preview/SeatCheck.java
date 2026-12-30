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
import com.phiro.sabercraft.client.voyage.figure.Figures;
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
	private static final float PILLOW = 0.19F;
	private static final Map<OsmaraMap.Prop, float[]> SURFACES = new java.util.concurrent.ConcurrentHashMap<>();

	private SeatCheck() {
	}

	private record Case(String who, String look, String place, Where where, Actor.Pose pose, String act, String held) {
		Case(String who, String place, Where where, Actor.Pose pose, String act, String held) {
			this(who, who.contains("child") || who.equals("pip") || place.startsWith("house.beds.") || place.contains(".kid") || place.startsWith("fort.elin") ? "child:3" : "man:7", place, where, pose, act, held);
		}
	}

	static int run(String out, String[] only) throws IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		Map<String, Case> cases = new LinkedHashMap<>();

		for (OsmaraMap.Mark mark : map.marks("")) {
			if (mark.name().startsWith("house.beds.")) {
				// (Nobody sleeps there any more; dolls and books lie on some.)
				continue;
			}

			if (mark.name().endsWith(".seat")) {
				cases.put(mark.name() + " SIT", new Case("(seat)", mark.name(), Where.of(mark.name()), Actor.Pose.SIT, "", ""));
			} else if (mark.name().endsWith(".bed") && !mark.name().equals("dusk.corin.bed") && !mark.name().equals("dusk.hale.bed")) {
				// (On those two one only sits.)
				cases.put(mark.name() + " LIE sleep", new Case("(bed)", mark.name(), Where.of(mark.name()), Actor.Pose.LIE, "sleep", ""));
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
		played(cases);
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
		OfflineActor actor = new OfflineActor(one.look, 7, 100.0F);
		actor.pose = one.pose;
		actor.act = one.act;
		actor.held = one.held;
		actor.yaw = 0.0F;
		actor.head = 0.0F;
		Figures.testEdge = one.pose == Actor.Pose.SIT && edge(map, one.where.at(), one.where.yaw(), 1.0);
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

				if (dx * dx + dz * dz < 1.7 && dy > -0.6 && dy < 2.2) {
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
				// (In a pillow a head sinks in.)
				boolean head = part.name().equals("head");
				boolean lies = one.pose == Actor.Pose.LIE;
				// (Legs that hang over an edge lean on it.)
				float most = head ? lies ? PILLOW : HEAD : lies ? 0.12F : one.pose == Actor.Pose.SIT && part.name().endsWith("shin") ? 0.1F : BODY;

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

				// (How deep: so far in from its sides there is still something of it in there.)
				// (A bed stands along a wall and with its head to one: an arm may lie half in it, feet and hair touch it.)
				float limb = head ? 0.22F : 0.14F;

				for (float in = lies ? head ? 0.13F : part.name().endsWith("arm") ? limb : 0.135F : head ? BODY : most; in < limb; in += 0.02F) {
					String block = block(map, part, at, scale, cos, sin, in);

					if (block == null) {
						break;
					}

					worst.merge(part.name() + " in block " + block, in, Math::max);
				}
			}
		}

		if (one.pose == Actor.Pose.SIT) {
			double top = seat(map, at, scale, near);

			if (Double.isNaN(top)) {
				// (Whoever is to sit where there is no seat sits down on the ground, see Room.)
				double floor = ground(map, at, yaw, scale, near, Actor.Pose.GROUND);

				if (Double.isNaN(floor) || Math.abs(floor) > 0.17) {
					worst.put("NOTHING to sit on", 1.0F);
				}
			} else if (Math.abs(top - Moves.SEAT) > 0.07) {
				worst.put(String.format(Locale.ROOT, "SITS %.2f too %s", Math.abs(top - Moves.SEAT), top < Moves.SEAT ? "high" : "low"), 1.0F);
			}
		}

		if (one.pose == Actor.Pose.LEAN && !leans(map, at, yaw, scale, near, Moves.rail(one.act))) {
			worst.put("NOTHING to lean on", 1.0F);
		}

		if (one.pose == Actor.Pose.LIE) {
			double top = bed(map, at, yaw, scale, near);

			if (Double.isNaN(top)) {
				worst.put("NOTHING to lie on", 1.0F);
			} else if (Math.abs(top) > 0.125) {
				worst.put(String.format(Locale.ROOT, "LIES %.2f too %s", Math.abs(top), top < 0.0 ? "high" : "low"), 1.0F);
			}

			if (one.who.equals("(bed)") && !inBed(at, one.where.yaw(), near)) {
				worst.put("NOT IN THE BED", 1.0F);
			}
		} else if (one.pose != Actor.Pose.STAND && one.pose != Actor.Pose.SIT && one.pose != Actor.Pose.RIDE && one.pose != Actor.Pose.SWIM && one.pose != Actor.Pose.DOWN) {
			double top = ground(map, at, yaw, scale, near, one.pose);

			if (Double.isNaN(top)) {
				worst.put("NO GROUND under them", 1.0F);
			} else if (Math.abs(top) > (map.at((int) Math.floor(at.x), (int) Math.floor(at.y + 0.05), (int) Math.floor(at.z)).is(net.minecraft.world.level.block.Blocks.SNOW) ? 0.3 : 0.17)) {
				worst.put(String.format(Locale.ROOT, "STANDS %.2f too %s", Math.abs(top), top < 0.0 ? "high" : "low"), 1.0F);
			}
		}

		if (one.pose == Actor.Pose.STAND && com.phiro.sabercraft.voyage.Ways.door(map.at((int) Math.floor(at.x), (int) Math.floor(at.y + 0.1), (int) Math.floor(at.z)))) {
			worst.put("IN A DOORWAY", 1.0F);
		}

		if (one.pose == Actor.Pose.STAND) {
			for (OsmaraMap.Mark mark : map.marks("")) {
				if (mark.name().endsWith(".seat") && Math.abs(mark.y() - at.y) < 1.2 && Math.hypot(mark.x() - at.x, mark.z() - at.z) < 0.66) {
					worst.put(String.format(Locale.ROOT, "ON THE KNEES of whoever sits on %s, %.2f", mark.name(), Math.hypot(mark.x() - at.x, mark.z() - at.z)), 1.0F);
				}
			}
		}

		if (!worst.isEmpty()) {
			StringBuilder words = new StringBuilder();

			if (one.pose == Actor.Pose.LIE) {
				// (Where the bed is, as somebody sees it who lies there: to their left, up, ahead, how it is turned.)
				for (Object[] thing : near) {
					OsmaraMap.Prop prop = (OsmaraMap.Prop) thing[0];

					if (prop.type().id.contains("bed") || prop.type().id.equals("hammock")) {
						double dx = prop.x() - at.x;
						double dz = prop.z() - at.z;
						worst.put(String.format(Locale.ROOT, "(%s %.2f %.2f %.2f turned %.0f)", prop.type().id, cos * dx + sin * dz, prop.y() - at.y, -sin * dx + cos * dz, net.minecraft.util.Mth.wrapDegrees(prop.yaw() - one.where.yaw())), 1.0F);
					}
				}
			}

			worst.forEach((what, deep) -> words.append("; ").append(what).append(deep == 1.0F ? "" : String.format(Locale.ROOT, " %.2f", deep)));
			told.put(one.place + " " + one.pose + " " + one.act, String.format(Locale.ROOT, "%-34s %-6s %-9s %-14s %.1f %.2f %.1f %.0f  %s", one.place, one.pose, one.act, one.who, at.x, at.y, at.z, one.where.yaw(), words.substring(2)));
		}
	}

	/** How high what they lie on is over where they are set to (the middle of what is under the trunk); NaN: nothing there. */
	private static double bed(OsmaraMap map, Vec3 at, double yaw, double scale, List<Object[]> near) {
		List<Double> tops = new ArrayList<>();

		for (int i = 0; i < 9; i++) {
			tops.add(top(map, at, yaw, scale, near, (i % 3 - 1) * 0.13, -0.5 + i / 3 * 0.3, 0.07, -0.55, 0.62));
		}

		tops.removeIf(top -> top.isNaN());
		java.util.Collections.sort(tops);
		return tops.size() < 5 ? Double.NaN : tops.get(tops.size() / 2);
	}

	/** Whether there is a bed right there, turned as they lie (a cupboard bed one lies across). */
	private static boolean inBed(Vec3 at, double yaw, List<Object[]> near) {
		for (Object[] thing : near) {
			OsmaraMap.Prop prop = (OsmaraMap.Prop) thing[0];
			String id = prop.type().id;
			double turn = Math.abs(net.minecraft.util.Mth.wrapDegrees(prop.yaw() + (id.equals("bed_box") ? 90.0 : 0.0) - yaw));

			if ((id.contains("bed") || id.equals("hammock") || id.equals("dusk_cot")) && Math.hypot(prop.x() - at.x, prop.z() - at.z) < 0.45 && Math.abs(prop.y() - at.y) < 1.0 && (turn < 20.0 || id.equals("hammock") || id.equals("bed_box") && turn > 160.0)) {
				return true;
			}
		}

		return false;
	}

	/** The same for whoever stands, kneels or sits there on the ground: the highest under both feet. */
	private static double ground(OsmaraMap map, Vec3 at, double yaw, double scale, List<Object[]> near, Actor.Pose pose) {
		double best = Double.NaN;

		for (int side = -1; side <= 1; side += 2) {
			double top = top(map, at, yaw, scale, near, side * 0.11, pose == Actor.Pose.GROUND ? 0.0 : 0.02, 0.08, -0.6, 0.3);

			if (!Double.isNaN(top) && !(top <= best)) {
				best = top;
			}
		}

		return best;
	}

	/** The highest surface (of things and blocks) at a point beside and before them, between two heights over where they are set to; NaN: none. */
	private static double top(OsmaraMap map, Vec3 at, double yaw, double scale, List<Object[]> near, double side, double ahead, double wide, double low, double high) {
		double top = Double.NaN;

		for (Object[] thing : near) {
			float[] points = (float[]) thing[1];

			for (int p = 0; p < points.length; p += 3) {
				if (points[p + 1] > low && points[p + 1] < high && Math.abs(points[p] - side) < wide && Math.abs(points[p + 2] - ahead) < wide && !(points[p + 1] <= top)) {
					top = points[p + 1];
				}
			}
		}

		double x = at.x + (Math.cos(yaw) * side - Math.sin(yaw) * ahead) * scale;
		double z = at.z + (Math.sin(yaw) * side + Math.cos(yaw) * ahead) * scale;

		for (int y = (int) Math.floor(at.y + low); y <= at.y + high; y++) {
			for (AABB box : PlanetFloats.shape(map, null, (int) Math.floor(x), y, (int) Math.floor(z))) {
				if (box.minX <= x - Math.floor(x) && box.maxX >= x - Math.floor(x) && box.minZ <= z - Math.floor(z) && box.maxZ >= z - Math.floor(z)) {
					double h = (y + box.maxY - at.y) / scale;

					if (h > low && h < high && !(h <= top)) {
						top = h;
					}
				}
			}
		}

		return top;
	}

	/** The block that part of a body is in, so far in from its sides, or null. */
	private static @org.jspecify.annotations.Nullable String block(OsmaraMap map, PoseCheck.Part part, Vec3 at, double scale, double cos, double sin, float in) {
		for (int k = 0; k < 45; k++) {
			double[] p = part.at(k % 3 - 1, k / 9 / 2.0 - 1.0, k / 3 % 3 - 1, in);
			double x = at.x + scale * (cos * p[0] - sin * p[2]);
			double y = at.y + scale * p[1];
			double z = at.z + scale * (sin * p[0] + cos * p[2]);
			int bx = (int) Math.floor(x);
			int by = (int) Math.floor(y);
			int bz = (int) Math.floor(z);

			// (Whoever kneels in the silt has their legs in it.)
			if (map.at(bx, by, bz).is(net.minecraft.world.level.block.Blocks.SNOW)) {
				continue;
			}

			for (AABB box : PlanetFloats.shape(map, null, bx, by, bz)) {
				if (box.contains(x - bx, y - by, z - bz)) {
					return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(map.at(bx, by, bz).getBlock()).getPath();
				}
			}
		}

		return null;
	}

	/** Whether there is what somebody leans on: a rail under their forearms, or a wall behind their back. */
	private static boolean leans(OsmaraMap map, Vec3 at, double yaw, double scale, List<Object[]> near, boolean rail) {
		double sin = Math.sin(Math.toRadians(yaw));
		double cos = Math.cos(Math.toRadians(yaw));

		for (Object[] thing : near) {
			float[] points = (float[]) thing[1];

			for (int p = 0; p < points.length; p += 3) {
				if (Math.abs(points[p]) < 0.2 && (rail ? points[p + 1] > 0.9 && points[p + 1] < 1.12 && points[p + 2] > 0.3 && points[p + 2] < 0.56 : points[p + 1] > 1.0 && points[p + 1] < 1.4 && points[p + 2] > -0.4 && points[p + 2] < -0.12)) {
					return true;
				}
			}
		}

		for (double far = rail ? 0.34 : -0.4; far < (rail ? 0.52 : -0.12); far += 0.03) {
			double x = at.x - sin * far * scale;
			double z = at.z + cos * far * scale;
			double y = at.y + (rail ? 1.0 : 1.2) * scale;

			for (AABB box : PlanetFloats.shape(map, null, (int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z))) {
				if (box.contains(x - Math.floor(x), y - Math.floor(y), z - Math.floor(z)) && (!rail || Math.floor(y) + box.maxY < at.y + 1.15 * scale)) {
					return true;
				}
			}
		}

		return false;
	}

	/** Whether there is no floor under the feet of somebody who sits there: their legs hang over an edge (as {@code Figures.edge} finds in the game). */
	static boolean edge(OsmaraMap map, Vec3 at, double yaw, double scale) {
		double sin = Math.sin(Math.toRadians(yaw));
		double cos = Math.cos(Math.toRadians(yaw));

		for (int side = -1; side <= 1; side += 2) {
			double x = at.x + (cos * side * 0.12 - sin * 0.5) * scale;
			double z = at.z + (sin * side * 0.12 + cos * 0.5) * scale;

			for (int y = (int) Math.floor(at.y - 0.3) - 1; y <= at.y + 0.42; y++) {
				for (AABB box : PlanetFloats.shape(map, null, (int) Math.floor(x), y, (int) Math.floor(z))) {
					if (y + box.maxY >= at.y - 0.3 && y + box.maxY <= at.y + 0.421) {
						return false;
					}
				}
			}
		}

		return true;
	}

	/** How high what they sit on is over the mark they are set to; NaN: nothing there. */
	private static double seat(OsmaraMap map, Vec3 at, double scale, List<Object[]> near) {
		double top = Double.NaN;

		for (Object[] thing : near) {
			float[] points = (float[]) thing[1];

			for (int p = 0; p < points.length; p += 3) {
				double dy = points[p + 1] * scale;

				// (A cushion that leans on the back is not what one sits on.)
				if (dy > 0.05 && dy < 0.7 && Math.hypot(points[p], points[p + 2] + 0.03) * scale < 0.13 && !(dy <= top)) {
					top = dy;
				}
			}
		}

		for (double up = 0.05; up < 0.7; up += 0.02) {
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

					// (A ray, a thing; whoever sits on a crate that was put there too is looked at in the game.)
					String there = m.group(4) == null ? "-" : m.group(4) + ", ";
					String deep = m.group(6) == null ? "-" : ", " + m.group(6);

					if (m.group(1).endsWith(".ray") || all.stream().anyMatch(other -> other.contains("\"prop:") && other.contains(there) && other.contains(deep))) {
						continue;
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

	/** Everybody who sat, lay, knelt or leant anywhere while the story went by itself ({@code stages all} writes that list, see StageRun). */
	private static void played(Map<String, Case> cases) throws IOException {
		for (String line : Files.readAllLines(Path.of(System.getProperty("preview.root", "."), "src/gametest/resources/assets/sabercraft-gametest/poses.txt"))) {
			String[] n = line.split(" ");

			if (n.length == 12 && Where.PLANET.equals(n[11])) {
				Actor.Pose pose = Actor.Pose.valueOf(n[7]);
				Where where = Where.map(Double.parseDouble(n[3]), Double.parseDouble(n[4]), Double.parseDouble(n[5]), Float.parseFloat(n[6]));
				String place = n[0] + ":" + n[3] + "," + n[4] + "," + n[5];
				cases.putIfAbsent("played " + place + n[6] + n[2] + pose + n[8], new Case(n[1] + "/" + n[2], n[2], place, where, pose, n[8].equals("-") ? "" : n[8], n[9].equals("-") ? "" : n[9]));
			}
		}
	}

	/** Points on the surfaces of a prop, four centimetres apart. */
	static float[] surface(OsmaraMap.Prop prop) {
		return SURFACES.computeIfAbsent(prop, key -> {
			PropModels.Model model = PropModels.of(prop.type().id);

			if (model == null) {
				return new float[0];
			}

			List<BlockQuads.Quad> quads = new ArrayList<>();
			model.draw(new MeshBuilder(PlanetPreview.sink(quads, prop.x(), prop.y(), prop.z(), prop.yaw())), prop.variant());
			List<Float> all = new ArrayList<>();

			// (Light is nothing one could be in, nor is grass.)
			quads.removeIf(q -> q.bright && !q.shade || prop.type().id.equals("tuft") || prop.type().id.equals("crop"));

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
