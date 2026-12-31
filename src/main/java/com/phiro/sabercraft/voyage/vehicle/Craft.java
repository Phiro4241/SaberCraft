package com.phiro.sabercraft.voyage.vehicle;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Voyage;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: what ships, lifts, boats and crates among the actors are besides being drawn: solid for the
 * player (on both sides alike), and seen from further off than people. The boxes are in the space of the
 * model: zero at its feet, the front at +z.
 */
public final class Craft {
	/** A craft that stands or moves somewhere, for its boxes; pitch: how far its front is down (a boat on a slope). */
	public record Standing(String look, int state, double x, double y, double z, float yaw, float pitch, float scale, boolean moves) {
	}

	/** Who knows the crafts near a player: the client its drawn ones (set by it), the server its session's. */
	@FunctionalInterface
	public interface Source {
		void each(Consumer<Standing> to);
	}

	/** The player's own client's. */
	public static @Nullable Source client;
	/** (Asked for by the server and by the client, each in its own thread.) */
	private static final Map<String, double[][]> BOXES = new ConcurrentHashMap<>();
	/** The ramp of the Falcon: hinge (x, y, z), length, half its width; it comes down to -z. */
	public static final double[] RAMP = {-4.6, 2.75, -3.0, 6.8, 1.15};
	/** So many kinds of skiff stand differently in the way (their loads). */
	public static final int SKIFFS = 2;
	private static final double[][] NONE = new double[0][];
	/** The hulls, made from the models that are drawn (see the tool that writes the file). */
	private static final String FILE = "/assets/" + SaberCraft.MOD_ID + "/planet/hulls.txt";
	private static volatile @Nullable Map<String, double[][]> hulls;

	private Craft() {
	}

	/** How much further than people it is told to the client (ships are seen from afar). */
	public static float far(String look) {
		return switch (kind(look)) {
			case "falcon", "freighter", "shuttle", "xwing", "tie", "petrel", "windwheel", "singer" -> 4.0F;
			case "skiff", "fogboat" -> 2.0F;
			case "speeder", "lift", "gulls", "strider", "ray", "calf", "crabmother", "oldtooth", "warden", "anchor" -> 1.6F;
			default -> 1.0F;
		};
	}

	public static String kind(String look) {
		int colon = look.indexOf(':');
		return colon < 0 ? look : look.substring(0, colon);
	}

	/** Whether it is a ship, a lift, a thing: whatever has no feet. */
	public static boolean vessel(String look) {
		return switch (kind(look)) {
			case "falcon", "xwing", "tie", "petrel", "needle", "hulk", "fence", "shuttle", "freighter", "skiff", "fogboat", "speeder", "lift", "crate", "lamp", "windwheel", "pennants" -> true;
			default -> false;
		};
	}

	/** Whether one can stand on its deck, if it is solid, also while it moves: it takes one along. */
	public static boolean carries(String look) {
		return kind(look).equals("fogboat");
	}

	public static int number(String look) {
		int colon = look.indexOf(':');

		try {
			return colon < 0 ? 0 : Integer.parseInt(look.substring(colon + 1));
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	/** The shapes a player bumps into at a place, besides those there are. */
	public static List<VoxelShape> solids(Entity who, AABB near, List<VoxelShape> shapes) {
		if (!(who instanceof Player player) || !Osmara.is(player.level())) {
			return shapes;
		}

		List<VoxelShape> more = new ArrayList<>(0);
		around(player, near, more);

		if (more.isEmpty()) {
			return shapes;
		}

		more.addAll(shapes);
		return more;
	}

	/** Adds the boxes near a place (world) of all crafts that stand about. */
	private static void around(Player player, AABB near, List<VoxelShape> to) {
		Consumer<Standing> add = c -> boxes(c, near, to);

		if (player instanceof ServerPlayer server) {
			VoyageSession s = Voyage.session(server);

			if (s != null) {
				Vec3 corner = Vec3.atLowerCornerOf(s.origin());

				for (Actor a : s.actors()) {
					if (!a.hidden && a.place.equals(s.place())) {
						add.accept(new Standing(a.look, a.state, corner.x + a.x, corner.y + a.y, corner.z + a.z, a.yaw, a.pitch, a.scale, a.moved > 0.02F && !(a.solid && carries(a.look))));
					}
				}
			}
		} else if (client != null) {
			client.each(add);
		}
	}

	/** Changes whenever one of the crafts standing about in a place does, comes or goes. */
	public static long standing(VoyageSession s, String place) {
		long all = 1L;

		for (Actor a : s.actors()) {
			if (stands(a, place)) {
				all = all * 31L + a.id;
				all = all * 31L + a.look.hashCode() + a.state;
				all = all * 31L + Double.hashCode(a.x) + 7L * Double.hashCode(a.y) + 13L * Double.hashCode(a.z) + 17L * Float.hashCode(a.yaw) + 19L * Float.hashCode(a.scale);
			}
		}

		return all;
	}

	/** What one bumps into on them, in that place's own space. */
	public static List<AABB> boxes(VoyageSession s, String place) {
		List<VoxelShape> shapes = new ArrayList<>();

		for (Actor a : s.actors()) {
			if (stands(a, place)) {
				boxes(new Standing(a.look, a.state, a.x, a.y, a.z, a.yaw, a.pitch, a.scale, false), new AABB(a.pos(), a.pos()).inflate(40.0), shapes);
			}
		}

		return shapes.stream().map(VoxelShape::bounds).toList();
	}

	private static boolean stands(Actor a, String place) {
		return !a.hidden && a.moved <= 0.02F && a.place.equals(place) && list(kind(a.look), number(a.look), a.state).length > 0;
	}

	private static void boxes(Standing c, AABB near, List<VoxelShape> to) {
		String kind = kind(c.look);

		if (c.moves && !kind.equals("lift") || Math.abs(c.x - (near.minX + near.maxX) * 0.5) > 24.0 || Math.abs(c.z - (near.minZ + near.maxZ) * 0.5) > 24.0) {
			return;
		}

		double[][] list = list(kind, number(c.look), c.state);

		if (list.length == 0) {
			return;
		}

		double a = Math.toRadians(c.yaw);
		double sin = Math.sin(a);
		double cos = Math.cos(a);
		double steep = kind.equals("fogboat") ? -Math.sin(Math.toRadians(c.pitch)) : 0.0;
		// Turned by a right angle a box stays one; else it is cut into small ones first.
		boolean straight = Math.abs(sin * cos) < 1.0E-3 && Math.abs(steep) < 0.01;

		for (double[] box : list) {
			double[] b = c.scale == 1.0F ? box : Arrays.stream(box).map(part -> part * c.scale).toArray();

			if (c.y + b[4] < near.minY - 0.7 - Math.abs(steep) * 3.6 || c.y + b[1] > near.maxY + 0.7 + Math.abs(steep) * 3.6) {
				continue;
			}

			double cx = c.x + (b[0] + b[3]) * 0.5 * cos - (b[2] + b[5]) * 0.5 * sin;
			double cz = c.z + (b[0] + b[3]) * 0.5 * sin + (b[2] + b[5]) * 0.5 * cos;
			double wide = (b[3] - b[0] + b[5] - b[2]) * 0.5 + 0.7;

			if (cx + wide < near.minX || cx - wide > near.maxX || cz + wide < near.minZ || cz - wide > near.maxZ) {
				continue;
			}

			int nx = straight ? 1 : Math.max(1, (int) Math.ceil((b[3] - b[0]) / 0.45));
			int nz = straight ? 1 : Math.max(1, (int) Math.ceil((b[5] - b[2]) / 0.45));

			for (int i = 0; i < nx; i++) {
				for (int k = 0; k < nz; k++) {
					double mx = b[0] + (b[3] - b[0]) * (i + 0.5) / nx;
					double mz = b[2] + (b[5] - b[2]) * (k + 0.5) / nz;
					double hx = (b[3] - b[0]) * 0.5 / nx;
					double hz = (b[5] - b[2]) * 0.5 / nz;
					double wx = c.x + mx * cos - mz * sin;
					double wz = c.z + mx * sin + mz * cos;
					// (Askew: a little less than what holds it all.)
					double ex = (Math.abs(hx * cos) + Math.abs(hz * sin)) * (straight ? 1.0 : 0.9);
					double ez = (Math.abs(hx * sin) + Math.abs(hz * cos)) * (straight ? 1.0 : 0.9);

					if (wx + ex < near.minX - 0.7 || wx - ex > near.maxX + 0.7 || wz + ez < near.minZ - 0.7 || wz - ez > near.maxZ + 0.7) {
						continue;
					}

					double up = mz * steep;
					to.add(Shapes.create(wx - ex, c.y + b[1] + up, wz - ez, wx + ex, c.y + b[4] + up, wz + ez));
				}
			}
		}
	}

	/** The boxes of a craft that stands at zero turned like that, as a player bumps into them. */
	public static List<double[]> placed(String kind, int number, int state, float yaw) {
		List<VoxelShape> shapes = new ArrayList<>();
		boxes(new Standing(kind + ":" + number, state, 0.0, 0.0, 0.0, yaw, 0.0F, 1.0F, false), new AABB(-20.0, -5.0, -20.0, 20.0, 30.0, 20.0), shapes);
		return shapes.stream().map(VoxelShape::bounds).map(b -> new double[] {b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ}).toList();
	}

	/** The boxes of a kind (x0 y0 z0 x1 y1 z1); state as for its model. */
	public static double[][] list(String kind, int number, int state) {
		return switch (kind) {
			case "falcon" -> (state & 2) != 0 ? NONE : (state & 1) != 0 ? BOXES.computeIfAbsent("falcon.ramp", key -> ramp(hull("falcon.down"))) : hull("falcon.up");
			// The tray of a crane: three high sides, open to the +z of it.
			case "lift" -> number == 1 ? BOXES.computeIfAbsent("lift1", key -> new double[][] {{-1.2, -0.3, -1.2, 1.2, 0.16, 1.2}, {-1.2, 0.16, -1.2, 1.2, 1.3, -1.08}, {-1.2, 0.16, -1.2, -1.08, 1.3, 1.2},
					{1.08, 0.16, -1.2, 1.2, 1.3, 1.2}}) : BOXES.computeIfAbsent(kind, key -> new double[][] {{-2.0, -0.34, -2.0, 2.0, 0.0, 2.0}, {1.87, 0.0, -2.0, 1.99, 1.10, 2.0}, {-1.99, 0.0, -2.0, -1.87, 1.10, 2.0},
					{1.86, 0.0, 1.86, 1.98, 2.9, 1.98}, {-1.98, 0.0, 1.86, -1.86, 2.9, 1.98}, {1.86, 0.0, -1.98, 1.98, 2.9, -1.86}, {-1.98, 0.0, -1.98, -1.86, 2.9, -1.86},
					{1.55, 0.0, 1.45, 1.78, 0.95, 1.68}});
			case "crate" -> BOXES.computeIfAbsent("crate" + (number == 3 ? 3 : Math.floorMod(number, 3)), key -> switch (number == 3 ? 3 : Math.floorMod(number, 3)) {
				case 3 -> new double[][] {{-0.8, 0.0, -0.63, 0.8, com.phiro.sabercraft.voyage.StepUp.HIGH, 0.63}, {-0.45, 0.0, -1.04, 0.45, com.phiro.sabercraft.voyage.StepUp.LOW, -0.65}};
				case 0 -> new double[][] {{-0.5, 0.0, -0.5, 0.5, 1.0, 0.5}};
				case 1 -> new double[][] {{-0.38, 0.0, -0.38, 0.38, 1.05, 0.38}};
				default -> new double[][] {{-0.55, 0.0, -1.0, 0.55, 0.87, 1.0}};
			});
			case "lamp" -> Math.floorMod(number, 3) == 0 ? BOXES.computeIfAbsent("lamp", key -> new double[][] {{-0.16, 0.0, -0.16, 0.16, 3.2, 0.16}}) : new double[0][];
			case "speeder" -> BOXES.computeIfAbsent(kind, key -> new double[][] {{-0.32, 0.12, -1.75, 0.32, 0.85, 1.75}});
			case "freighter" -> (state & 2) != 0 ? NONE : hull("freighter." + Math.floorMod(number, 3));
			case "skiff" -> hull("skiff." + Math.floorMod(number, SKIFFS));
			case "petrel", "shuttle", "xwing" -> (state & 2) != 0 ? NONE : hull(kind);
			case "tie", "fogboat" -> hull(kind);
			default -> NONE;
		};
	}

	/** The boxes of a hull. */
	private static double[][] hull(String name) {
		if (hulls == null) {
			hulls = read();
		}

		return hulls.getOrDefault(name, NONE);
	}

	private static synchronized Map<String, double[][]> read() {
		Map<String, double[][]> all = new HashMap<>();

		try (InputStream in = Craft.class.getResourceAsStream(FILE)) {
			if (in != null) {
				String name = "";
				List<double[]> boxes = new ArrayList<>();

				for (String line : (new String(in.readAllBytes(), StandardCharsets.UTF_8) + "\n==").lines().toList()) {
					if (line.startsWith("==")) {
						all.put(name, boxes.toArray(double[][]::new));
						boxes.clear();
						name = line.substring(2).trim();
					} else if (!line.isBlank() && !line.startsWith("#")) {
						double[] box = Arrays.stream(line.trim().split(" ")).mapToDouble(number -> Integer.parseInt(number) / 100.0).toArray();
						boxes.add(box);
					}
				}
			}
		} catch (IOException error) {
			SaberCraft.LOGGER.error("Voyage: the ships have no hull", error);
		}

		return all;
	}

	/** The Falcon's hull with its ramp. */
	private static double[][] ramp(double[][] hull) {
		List<double[]> list = new ArrayList<>(List.of(hull));
		// Steps so small that one walks them like a slope; near the top one goes in (or stops).
		double drop = RAMP[1] - 0.06;
		double flat = Math.sqrt(RAMP[3] * RAMP[3] - drop * drop);
		int steps = 28;

		for (int i = 0; i < steps; i++) {
			double z1 = RAMP[2] - flat * i / steps;
			double z0 = RAMP[2] - flat * (i + 1) / steps;
			double y = RAMP[1] - drop * (i + 0.5) / steps;
			list.add(new double[] {RAMP[0] - RAMP[4], Math.max(0.0, y - 0.22), z0, RAMP[0] + RAMP[4], y, z1});
		}

		// The shaft it closes: the door at its upper end, the wall at its lower one, both sides, the ceiling.
		double x0 = RAMP[0] - RAMP[4];
		double x1 = RAMP[0] + RAMP[4];
		double in = RAMP[2] - 1.0;
		double out = RAMP[2] - 6.1;
		list.add(new double[] {x0, 2.2, in - 0.1, x1, 5.2, in + 0.1});
		list.add(new double[] {x0, 2.85, out - 0.12, x1, ceiling(out) + 0.3, out});

		for (int i = 0; i < 6; i++) {
			double z1 = in + (out - in) * i / 6.0;
			double z0 = in + (out - in) * (i + 1) / 6.0;
			list.add(new double[] {x0 - 0.12, 2.55, z0, x0, ceiling(z1) + 0.1, z1});
			list.add(new double[] {x1, 2.55, z0, x1 + 0.12, ceiling(z1) + 0.1, z1});
			list.add(new double[] {x0, ceiling((z0 + z1) / 2.0), z0, x1, ceiling(z1) + 0.2, z1});
		}

		// The two rams that hold it.
		double lower = Math.asin((RAMP[1] - 0.10) / RAMP[3]);
		double[] top = {3.0, RAMP[2] - 1.4};
		double[] foot = {RAMP[1] - Math.sin(lower) * 3.4, RAMP[2] - Math.cos(lower) * 3.4};

		for (int i = 0; i < 8; i++) {
			double y1 = top[0] + (foot[0] - top[0]) * i / 8.0;
			double y0 = top[0] + (foot[0] - top[0]) * (i + 1) / 8.0;
			double z1 = top[1] + (foot[1] - top[1]) * i / 8.0;
			double z0 = top[1] + (foot[1] - top[1]) * (i + 1) / 8.0;
			list.add(new double[] {x0 - 0.1, y0 - 0.05, z0, x0, y1 + 0.05, z1});
			list.add(new double[] {x1, y0 - 0.05, z0, x1 + 0.1, y1 + 0.05, z1});
		}

		return list.toArray(new double[0][]);
	}

	/** How high the shaft of the Falcon's ramp is there (its ceiling comes down towards the rim, ribs hang from it). */
	public static double ceiling(double z) {
		double part = Math.clamp((RAMP[2] - 1.0 - z) / 5.1, 0.0, 1.0);
		return 4.77 - 0.5 * part;
	}

	/** Parts of a block in which a lift is told how high its wheel hangs. */
	public static final double WHEEL = 16.0;

	/** The state of a lift whose rope runs over a wheel at that height (above the place's own zero): the rope is drawn up to there wherever the lift is. */
	public static int wheel(double height) {
		return (int) Math.round(height * WHEEL);
	}

	/** A lift near the player that moves now (its way is then the client's to follow: the server takes the player's word). */
	public static boolean onLift(VoyageSession s) {
		Vec3 pos = s.pos();

		for (Actor a : s.actors()) {
			if (a.moved > 0.0F && a.look.startsWith("lift") && a.place.equals(s.place()) && Math.abs(a.x - pos.x) < 2.6 && Math.abs(a.z - pos.z) < 2.6 && Math.abs(a.y - pos.y) < 4.0) {
				return true;
			}
		}

		return false;
	}

	/** Bumps for a vehicle that is driven: the client's own one. */
	static void forRide(Level level, AABB near, List<VoxelShape> to) {
		if (level.isClientSide() && client != null) {
			client.each(c -> {
				if (!c.look.startsWith("speeder") && !c.look.startsWith("fogboat")) {
					boxes(c, near, to);
				}
			});
		}
	}
}
