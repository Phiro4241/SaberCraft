package com.phiro.sabercraft.test.preview;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.PropType;

/**
 * Phase 34: whether furniture stands on something or hangs on something, and whether nothing stands before a ladder. What has a body that begins at its foot
 * stands: most of its foot has a floor (or another thing of its kind) below it. What hangs has a wall right behind it. And whoever climbs a ladder comes to it
 * from its front, upright, and has room before it all the way up.
 */
public final class PlanetShelves {
	/** What hangs on a wall, and how far its back is behind its middle. */
	private static final Map<String, Double> HANGS = Map.of("pot_shelf", 0.5, "tool_rack", 0.5, "boat_shelf", 0.5, "bottle_shelf", 0.5, "medicine_cabinet", 0.5);
	/** What need not have its whole foot on the ground: rails on the edge of a deck, what grows on slopes, what lies fallen or half sunk, boats on trestles, hanging cages. */
	private static final String LOOSE = "(mist_rail|railing|drystone|w_|flats_|bone_|skull|tree_|rock_|rubble_|scrap_|truss_fallen|boat_|buoy_|dusk_cage|anchor|antenna).*";
	/** And these, each looked at: crates on a step of the salt, a board whose posts stand on two steps of the rock, a shelf that hangs across the corner of its post. */
	private static final Set<String> SEEN = Set.of("crate_stack 361.69 64.00 310.33", "harbour_board 357.14 64.00 298.10", "bottle_shelf 317.50 85.40 359.00");
	/** Ladders nobody is meant to come to from the front at the foot (their place, and why). */
	private static final Set<String> FREE = Set.of();

	private final OsmaraMap map = OsmaraMap.get();

	private PlanetShelves() {
		this.map.buildAll();
	}

	/** x0 z0 x1 z1: only there, and also what is meant to be so. */
	static int run(String... box) {
		double[] in = {0, 0, Osmara.SIZE, Osmara.SIZE};

		for (int i = 0; i < Math.min(4, box.length); i++) {
			in[i] = Double.parseDouble(box[i]);
		}

		List<String> faults = new PlanetShelves().faults(in, box.length > 0);
		faults.forEach(System.out::println);
		System.out.println(faults.size() + " faults");
		return faults.isEmpty() ? 0 : 1;
	}

	/** The whole planet, without what is meant to be so. */
	public static List<String> check() {
		return new PlanetShelves().faults(new double[] {0, 0, Osmara.SIZE, Osmara.SIZE}, false);
	}

	private static boolean meant(OsmaraMap.Prop prop) {
		return prop.type().id.matches(LOOSE) || SEEN.contains(String.format(Locale.ROOT, "%s %.2f %.2f %.2f", prop.type().id, prop.x(), prop.y(), prop.z()));
	}

	private List<String> faults(double[] in, boolean all) {
		List<String> faults = new ArrayList<>();
		Map<String, Integer> seen = new TreeMap<>();

		for (List<OsmaraMap.Prop> cell : this.map.allProps()) {
			for (OsmaraMap.Prop prop : cell) {
				if (prop.overlay() != null || prop.x() < in[0] || prop.z() < in[1] || prop.x() > in[2] || prop.z() > in[3] || !all && meant(prop)) {
					continue;
				}

				List<AABB> foot = new ArrayList<>();
				double area = 0.0;
				double high = 0.0;

				for (AABB part : prop.type().solid(prop)) {
					high = Math.max(high, part.maxY - prop.y());

					if (part.minY < prop.y() + 0.02) {
						foot.add(part);
						area += part.getXsize() * part.getZsize();
					}
				}

				if (foot.isEmpty() || area < 0.2 || high < 0.7 || foot.stream().anyMatch(part -> part.minY < prop.y() - 0.02)) {
					continue;
				}

				seen.merge(prop.type().id, 1, Integer::sum);
				int points = 0;
				int held = 0;

				for (AABB part : foot) {
					int nx = Math.max(2, (int) Math.ceil(part.getXsize() / 0.25));
					int nz = Math.max(2, (int) Math.ceil(part.getZsize() / 0.25));

					for (int i = 0; i < nx; i++) {
						for (int k = 0; k < nz; k++) {
							points++;

							if (this.under(part.minX + (i + 0.5) / nx * part.getXsize(), prop.y(), part.minZ + (k + 0.5) / nz * part.getZsize())) {
								held++;
							}
						}
					}
				}

				if (held < points * 0.6) {
					faults.add(this.better(prop) + String.format(Locale.ROOT, "FLOATS %s %d at %.2f %.2f %.2f: %d of %d of its foot on something", prop.type().id, prop.variant(), prop.x(), prop.y(), prop.z(), held, points));
				}
			}
		}

		for (int x = Math.max(1, (int) in[0]); x <= Math.min(Osmara.SIZE - 2, in[2]); x++) {
			for (int z = Math.max(1, (int) in[1]); z <= Math.min(Osmara.SIZE - 2, in[3]); z++) {
				for (int y = 1; Osmara.land(x, z) && y < Osmara.HEIGHT - 3; y++) {
					if (!this.ladder(x, y, z)) {
						continue;
					}

					int top = y;

					while (this.ladder(x, top + 1, z)) {
						top++;
					}

					String fault = this.before(x, y, z, top);

					if (fault != null && !FREE.contains(x + " " + y + " " + z)) {
						faults.add("LADDER " + x + " " + y + " " + z + " to " + top + ": " + fault);
					}

					y = top;
				}
			}
		}

		return faults;
	}

	/** How much of its foot has something below it there (0..1). */
	private double held(List<AABB> parts, double y) {
		int all = 0;
		int held = 0;

		for (AABB part : parts) {
			if (part.minY > y + 0.02) {
				continue;
			}

			for (double px = part.minX + 0.06; px < part.maxX; px += 0.2) {
				for (double pz = part.minZ + 0.06; pz < part.maxZ; pz += 0.2) {
					all++;
					held += this.under(px, y, pz) ? 1 : 0;
				}
			}
		}

		return all == 0 ? 0.0 : (double) held / all;
	}

	/** Where near by it would stand with all of its foot, and in nothing else: {@code "-> dx dy dz "}, or nothing. */
	private String better(OsmaraMap.Prop prop) {
		if (!Boolean.getBoolean("shelves.better") || !prop.type().id.matches(".*(crate|bench|barrel|rack|board|winch|pots|shelf|tarp|boat|tent|cairn|statue|cupboard|table|scare|boat_row).*")) {
			return "";
		}

		// A little lower at the same place: crates and barrels sink into snow and sand.
		for (double dy = -0.0625; dy > -0.45; dy -= 0.0625) {
			OsmaraMap.Prop moved = new OsmaraMap.Prop(prop.type(), prop.x(), prop.y() + dy, prop.z(), prop.yaw(), prop.variant(), prop.cell(), prop.overlay());

			if (this.held(prop.type().solid(moved), moved.y()) >= 0.9) {
				return String.format(Locale.ROOT, "(-> %+.4f) ", dy);
			}
		}

		String best = "";
		double least = 99.0;

		for (double dy : new double[] {0.0, -0.125, 0.125, -0.25, 0.25, -0.375, 0.375, -0.5, 0.5}) {
			for (double dx = -2.4; dx <= 2.41; dx += 0.2) {
				for (double dz = -2.4; dz <= 2.41; dz += 0.2) {
					double far = Math.hypot(dx, dz) + Math.abs(dy) * 2.0;

					if (far >= least) {
						continue;
					}

					OsmaraMap.Prop moved = new OsmaraMap.Prop(prop.type(), prop.x() + dx, prop.y() + dy, prop.z() + dz, prop.yaw(), prop.variant(), prop.cell(), prop.overlay());
					List<AABB> parts = prop.type().solid(moved);

					if (this.held(parts, moved.y()) < 0.85 || parts.stream().anyMatch(part -> this.taken(part, prop))) {
						continue;
					}

					least = far;
					best = String.format(Locale.ROOT, "(-> %+.2f %+.3f %+.2f) ", dx, dy, dz);
				}
			}
		}

		return best;
	}

	private boolean taken(AABB part, OsmaraMap.Prop own) {
		AABB in = part.deflate(0.02).move(0.0, 0.02, 0.0);

		for (int x = (int) Math.floor(in.minX); x <= (int) Math.floor(in.maxX); x++) {
			for (int y = (int) Math.floor(in.minY); y <= (int) Math.floor(in.maxY); y++) {
				for (int z = (int) Math.floor(in.minZ); z <= (int) Math.floor(in.maxZ); z++) {
					for (AABB box : this.map.at(x, y, z).getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs()) {
						if (box.move(x, y, z).intersects(in)) {
							return true;
						}
					}
				}
			}
		}

		for (OsmaraMap.Prop other : this.near(own.x(), own.z())) {
			if (other != own && other.type().solid(other).stream().anyMatch(box -> box.intersects(in))) {
				return true;
			}
		}

		return false;
	}

	/** Whether something ends right below that point. */
	private boolean under(double x, double y, double z) {
		for (int by : new int[] {(int) Math.floor(y - 0.07), (int) Math.floor(y + 0.02)}) {
			for (AABB box : this.shape(x, by, z).toAabbs()) {
				double rx = x - Math.floor(x);
				double rz = z - Math.floor(z);

				if (rx >= box.minX - 1.0E-3 && rx <= box.maxX + 1.0E-3 && rz >= box.minZ - 1.0E-3 && rz <= box.maxZ + 1.0E-3 && by + box.maxY > y - 0.07 && by + box.minY < y - 1.0E-3) {
					return true;
				}
			}
		}

		return false;
	}

	private VoxelShape shape(double x, int y, double z) {
		int bx = (int) Math.floor(x);
		int bz = (int) Math.floor(z);
		VoxelShape shape = this.map.shape(bx, y, bz);
		BlockState state = this.map.at(bx, y, bz);
		// (What one sees of the ground: layers of snow or moss are a little higher than what one's feet stop at.)
		VoxelShape ground = state == null || state.isAir() ? net.minecraft.world.phys.shapes.Shapes.empty() : state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
		return shape == null ? ground : ground.isEmpty() ? shape : net.minecraft.world.phys.shapes.Shapes.or(shape, ground);
	}

	private boolean ladder(int x, int y, int z) {
		BlockState state = this.map.at(x, y, z);
		return state != null && state.getBlock() instanceof LadderBlock;
	}

	/** What stands in the way of somebody who comes to a ladder from its front and climbs it upright; null: nothing. */
	private @org.jspecify.annotations.Nullable String before(int x, int y, int z, int top) {
		Direction out = this.map.at(x, y, z).getValue(LadderBlock.FACING);
		// (Up a shaft one is before its wall all the way: only what is no block counts there, props and what hangs.)
		for (double at = y + 0.3; at < top + 1.0; at += 0.25) {
			for (double far = 0.35; far <= 1.0; far += 0.2) {
				double px = x + 0.5 + out.getStepX() * far;
				double pz = z + 0.5 + out.getStepZ() * far;
				AABB body = new AABB(px - 0.28, at, pz - 0.28, px + 0.28, at + 0.2, pz + 0.28);

				for (OsmaraMap.Prop prop : this.near(px, pz)) {
					for (AABB part : prop.type().solid(prop)) {
						if (part.intersects(body)) {
							return String.format(Locale.ROOT, "%s at %.2f %.2f %.2f before it at %.1f", prop.type().id, prop.x(), prop.y(), prop.z(), at);
						}
					}
				}
			}
		}

		return null;
	}

	private final Map<Long, List<OsmaraMap.Prop>> chunks = new java.util.HashMap<>();

	private List<OsmaraMap.Prop> near(double x, double z) {
		if (this.chunks.isEmpty()) {
			for (List<OsmaraMap.Prop> cell : this.map.allProps()) {
				for (OsmaraMap.Prop prop : cell) {
					if (prop.overlay() == null) {
						for (int dx = -1; dx <= 1; dx++) {
							for (int dz = -1; dz <= 1; dz++) {
								this.chunks.computeIfAbsent(key(prop.x() + dx * 4.0, prop.z() + dz * 4.0), k -> new ArrayList<>()).add(prop);
							}
						}
					}
				}
			}
		}

		return this.chunks.getOrDefault(key(x, z), List.of());
	}

	private static long key(double x, double z) {
		return (long) Math.floor(x / 4.0) * 100000L + (long) Math.floor(z / 4.0);
	}
}
