package com.phiro.sabercraft.voyage.vehicle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
	/** A craft that stands or moves somewhere, for its boxes. */
	public record Standing(String look, int state, double x, double y, double z, float yaw, boolean moves) {
	}

	/** Who knows the crafts near a player: the client its drawn ones (set by it), the server its session's. */
	@FunctionalInterface
	public interface Source {
		void each(Consumer<Standing> to);
	}

	/** The player's own client's. */
	public static @Nullable Source client;
	private static final Map<String, double[][]> BOXES = new HashMap<>();
	/** The ramp of the Falcon: hinge (x, y, z), length, half its width; it comes down to -z. */
	public static final double[] RAMP = {-4.6, 2.75, -3.0, 6.8, 1.15};
	private static final float[][] FALCON_FEET = {{-2.9F, 8.4F}, {2.9F, 8.4F}, {-7.0F, -4.6F}, {7.0F, -4.6F}, {-1.9F, -8.2F}, {1.9F, -8.2F}};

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
						add.accept(new Standing(a.look, a.state, corner.x + a.x, corner.y + a.y, corner.z + a.z, a.yaw, a.moved > 0.02F));
					}
				}
			}
		} else if (client != null) {
			client.each(add);
		}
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
		// Turned by a right angle a box stays one; else it is cut into small ones first.
		boolean straight = Math.abs(sin * cos) < 1.0E-3;

		for (double[] b : list) {
			if (c.y + b[4] < near.minY - 0.7 || c.y + b[1] > near.maxY + 0.7) {
				continue;
			}

			int nx = straight ? 1 : Math.max(1, (int) Math.ceil((b[3] - b[0]) / 0.8));
			int nz = straight ? 1 : Math.max(1, (int) Math.ceil((b[5] - b[2]) / 0.8));

			for (int i = 0; i < nx; i++) {
				for (int k = 0; k < nz; k++) {
					double mx = b[0] + (b[3] - b[0]) * (i + 0.5) / nx;
					double mz = b[2] + (b[5] - b[2]) * (k + 0.5) / nz;
					double hx = (b[3] - b[0]) * 0.5 / nx;
					double hz = (b[5] - b[2]) * 0.5 / nz;
					double wx = c.x + mx * cos - mz * sin;
					double wz = c.z + mx * sin + mz * cos;
					// (Askew: a little less than what holds it all.)
					double ex = straight ? Math.abs(hx * cos) + Math.abs(hz * sin) : Math.max(hx, hz) * 1.1;
					double ez = straight ? Math.abs(hx * sin) + Math.abs(hz * cos) : Math.max(hx, hz) * 1.1;

					if (wx + ex < near.minX - 0.7 || wx - ex > near.maxX + 0.7 || wz + ez < near.minZ - 0.7 || wz - ez > near.maxZ + 0.7) {
						continue;
					}

					to.add(Shapes.create(wx - ex, c.y + b[1], wz - ez, wx + ex, c.y + b[4], wz + ez));
				}
			}
		}
	}

	/** The boxes of a kind (x0 y0 z0 x1 y1 z1); state as for its model. */
	public static double[][] list(String kind, int number, int state) {
		return switch (kind) {
			case "falcon" -> (state & 2) != 0 ? new double[0][] : BOXES.computeIfAbsent((state & 1) != 0 ? "falcon.down" : "falcon.up", key -> falcon(key.endsWith("down")));
			// The tray of a crane: three high sides, open to the +z of it.
			case "lift" -> number == 1 ? BOXES.computeIfAbsent("lift1", key -> new double[][] {{-1.2, -0.3, -1.2, 1.2, 0.16, 1.2}, {-1.2, 0.16, -1.2, 1.2, 1.3, -1.08}, {-1.2, 0.16, -1.2, -1.08, 1.3, 1.2},
					{1.08, 0.16, -1.2, 1.2, 1.3, 1.2}}) : BOXES.computeIfAbsent(kind, key -> new double[][] {{-2.0, -0.34, -2.0, 2.0, 0.0, 2.0}, {1.87, 0.0, -2.0, 1.99, 1.10, 2.0}, {-1.99, 0.0, -2.0, -1.87, 1.10, 2.0},
					{1.86, 0.0, 1.86, 1.98, 2.9, 1.98}, {-1.98, 0.0, 1.86, -1.86, 2.9, 1.98}, {1.86, 0.0, -1.98, 1.98, 2.9, -1.86}, {-1.98, 0.0, -1.98, -1.86, 2.9, -1.86}});
			case "crate" -> BOXES.computeIfAbsent("crate" + Math.floorMod(number, 3), key -> switch (Math.floorMod(number, 3)) {
				case 0 -> new double[][] {{-0.5, 0.0, -0.5, 0.5, 1.0, 0.5}};
				case 1 -> new double[][] {{-0.38, 0.0, -0.38, 0.38, 1.05, 0.38}};
				default -> new double[][] {{-0.55, 0.0, -1.0, 0.55, 0.87, 1.0}};
			});
			case "lamp" -> Math.floorMod(number, 3) == 0 ? BOXES.computeIfAbsent("lamp", key -> new double[][] {{-0.16, 0.0, -0.16, 0.16, 3.2, 0.16}}) : new double[0][];
			case "speeder" -> BOXES.computeIfAbsent(kind, key -> new double[][] {{-0.30, 0.15, -1.1, 0.30, 0.85, 1.3}});
			case "fogboat" -> BOXES.computeIfAbsent(kind, key -> new double[][] {{-0.9, -0.3, -2.0, 0.9, 0.5, 2.0}});
			case "freighter" -> (state & 2) != 0 ? new double[0][]
					: BOXES.computeIfAbsent("freighter" + Math.floorMod(number, 3), key -> switch (Math.floorMod(number, 3)) {
						case 0 -> new double[][] {{-2.9, 0.7, -15.6, 2.9, 2.6, 13.5}, {-3.9, 2.6, -16.0, 3.9, 4.6, 12.0}, {-1.6, 2.6, 12.0, 1.6, 6.0, 16.6}, {-5.7, 1.6, -15.2, -2.9, 4.4, -10.6},
								{2.9, 1.6, -15.2, 5.7, 4.4, -10.6}, {-2.4, 0.0, 9.0, 2.4, 1.0, 11.0}, {-3.4, 0.0, -9.0, 3.4, 1.0, -7.0}};
						case 1 -> new double[][] {{-2.2, 2.8, -12.0, 2.2, 5.0, 13.6}, {-2.7, 3.6, -14.4, 2.7, 9.8, -9.0}, {-1.9, 0.0, 9.0, -1.3, 2.8, 11.0}, {1.3, 0.0, 9.0, 1.9, 2.8, 11.0},
								{-2.9, 0.0, -9.0, -2.3, 2.8, -7.0}, {2.3, 0.0, -9.0, 2.9, 2.8, -7.0}, {-5.4, 2.7, -15.0, -2.4, 5.7, -10.2}, {2.4, 2.7, -15.0, 5.4, 5.7, -10.2}};
						default -> new double[][] {{-1.9, 1.2, -8.2, 1.9, 2.8, 7.6}, {-2.6, 2.8, -8.5, 2.6, 4.5, 6.8}, {-0.8, 2.8, 6.8, 0.8, 5.4, 9.8}};
					});
			case "petrel" -> (state & 2) != 0 ? new double[0][] : BOXES.computeIfAbsent(kind, key -> new double[][] {{-1.0, 1.4, -4.2, 1.0, 2.9, 4.6}, {-1.3, 0.0, -3.0, -1.0, 0.3, 2.6}, {1.0, 0.0, -3.0, 1.3, 0.3, 2.6}, {-0.7, 2.9, -0.9, 0.7, 3.8, 1.6},
					{-4.1, 2.7, -2.9, -1.0, 4.1, 1.3}, {1.0, 2.7, -2.9, 4.1, 4.1, 1.3}, {-6.9, 2.5, -2.4, -4.1, 3.3, 0.2}, {4.1, 2.5, -2.4, 6.9, 3.3, 0.2}, {-2.0, 1.8, -4.7, 2.0, 2.2, -3.3}});
			case "shuttle" -> (state & 2) != 0 ? new double[0][] : BOXES.computeIfAbsent(kind, key -> new double[][] {{-1.6, 1.2, -4.6, 1.6, 3.8, 3.6}, {-0.3, 0.0, 1.8, 0.3, 1.2, 2.6}, {-1.3, 0.0, -3.2, -0.7, 1.2, -2.2},
					{0.7, 0.0, -3.2, 1.3, 1.2, -2.2}});
			default -> new double[0][];
		};
	}

	private static double[][] falcon(boolean down) {
		List<double[]> list = new ArrayList<>();

		// The saucer: strips of three discs; the shaft of the ramp stays open while it is down.
		double[][] discs = {{7.6, 2.68, 5.6}, {10.2, 2.95, 5.0}, {11.0, 3.40, 4.5}};

		for (int d = 0; d < 3; d++) {
			double r = discs[d][0];

			for (int i = 0; i < 22; i++) {
				double z0 = -11.0 + i;
				double z = Math.min(Math.abs(z0), Math.abs(z0 + 1.0));

				if (z >= r) {
					continue;
				}

				double half = Math.sqrt(r * r - z * z);

				if (down && z0 >= RAMP[2] - RAMP[3] - 0.2 && z0 < RAMP[2] - 1.0) {
					double x0 = RAMP[0] - RAMP[4];
					double x1 = RAMP[0] + RAMP[4];

					if (-half < x0) {
						list.add(new double[] {-half, discs[d][1], z0, x0, discs[d][2], z0 + 1.0});
					}

					list.add(new double[] {x1, discs[d][1], z0, half, discs[d][2], z0 + 1.0});
				} else {
					list.add(new double[] {-half, discs[d][1], z0, half, discs[d][2], z0 + 1.0});
				}
			}
		}

		for (float[] f : FALCON_FEET) {
			list.add(new double[] {f[0] - 0.62, 0.0, f[1] - 1.0, f[0] + 0.62, 0.16, f[1] + 1.0});
			list.add(new double[] {f[0] - 0.42, 0.0, f[1] - 0.42, f[0] + 0.42, 2.9, f[1] + 0.42});
		}

		for (int side = -1; side <= 1; side += 2) {
			for (int i = 0; i < 8; i++) {
				double z = 9.2 + i;
				double out = 5.9 - 2.55 * i / 7.0;
				list.add(new double[] {Math.min(side * 1.55, side * out), 3.45, z, Math.max(side * 1.55, side * out), 4.5, z + 1.0});
			}
		}

		// The cockpit and its passage.
		list.add(new double[] {-12.9, 2.9, 4.4, -10.3, 5.5, 9.4});
		list.add(new double[] {-10.6, 3.1, 1.0, -7.6, 5.0, 6.0});

		if (down) {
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

			list.add(new double[] {RAMP[0] - RAMP[4], 2.2, RAMP[2] - 1.1, RAMP[0] + RAMP[4], 5.0, RAMP[2] - 0.9});
		}

		return list.toArray(new double[0][]);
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
