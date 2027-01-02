package com.phiro.sabercraft.planet;

import java.util.Arrays;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Phase 34: what there is to hold on to where one climbs: which way it faces, at which heights its rungs or knots
 * are, how broad it is. Whoever climbs is drawn with their hands and feet on these.
 */
public final class Holds {
	/** What one climbs on: each is climbed a little differently. */
	public enum Kind {
		/** Rungs between two rails. */
		LADDER(0.0, false),
		/** The same, broad enough for two. */
		BROAD(0.0, false),
		/** Rungs on two ropes: it gives. */
		ROPE(1.0, false),
		/** A net of ropes: hands and feet where the ropes cross. */
		NET(0.7, true),
		/** Roots and creepers on a wall. */
		ROOTS(0.25, true);

		/** How far it gives under who hangs on it (0 to 1). */
		public final double loose;
		/** Whether one holds on far apart, with the knees out. */
		public final boolean wide;

		Kind(double loose, boolean wide) {
			this.loose = loose;
			this.wide = wide;
		}
	}

	/**
	 * Something to climb. x, z: the middle of its front (world), where the rungs are; yaw: which way somebody looks who
	 * climbs it; rows: the heights of its rungs, from below; half: how far it goes to each side; columns: how far from
	 * the middle, to the right, its upright ropes are (a net only); ledge: how high the edge is one climbs out over, for
	 * the hands, or NaN.
	 */
	public record Hold(Kind kind, double x, double z, float yaw, double[] rows, double half, double @Nullable [] columns, double ledge) {
		/** To the right of who climbs, along the front. */
		public double rightX() {
			return -Math.cos(Math.toRadians(this.yaw));
		}

		public double rightZ() {
			return -Math.sin(Math.toRadians(this.yaw));
		}

		/** Towards the front. */
		public double aheadX() {
			return -Math.sin(Math.toRadians(this.yaw));
		}

		public double aheadZ() {
			return Math.cos(Math.toRadians(this.yaw));
		}

		/** How far to the right of the middle a place is. */
		public double side(double px, double pz) {
			return (px - this.x) * this.rightX() + (pz - this.z) * this.rightZ();
		}

		/** How far before the front a place is. */
		public double before(double px, double pz) {
			return (this.x - px) * this.aheadX() + (this.z - pz) * this.aheadZ();
		}

		/** The number of the rung nearest to a height. */
		public int row(double y) {
			int at = Arrays.binarySearch(this.rows, y);

			if (at >= 0) {
				return at;
			}

			int over = -at - 1;

			if (over == 0) {
				return 0;
			}

			return over >= this.rows.length || y - this.rows[over - 1] < this.rows[over] - y ? over - 1 : over;
		}
	}

	/** How one of the looks is made (the numbers are those of its model): the first rung, the way to the next, how many, how far before the prop's middle, how broad. */
	private record Look(Kind kind, double first, double step, int count, double before, double half, int broken) {
	}

	private Holds() {
	}

	private static @Nullable Look look(OsmaraMap.Prop prop) {
		int v = prop.variant();
		return switch (prop.type().id) {
			case "ladder_wood_2" -> new Look(Kind.LADDER, 0.2, 0.4, 5, 0.36, 0.3, v % 6);
			case "rope_ladder_2" -> new Look(Kind.ROPE, 0.2, 0.4, 5, 0.37, 0.27, v % 7);
			case "dusk_rope_ladder" -> new Look(Kind.ROPE, 0.35, 0.44, 9, 0.33, 0.3, -1);
			case "ladder_broad" -> new Look(Kind.BROAD, 0.24, 0.4, Math.clamp(v % 16, 2, 12) * 5 / 2, 0.33, 0.8, -1);
			case "wreck_ladder" -> new Look(Kind.LADDER, 0.3, 0.36, 14, 0.0, 0.24, 8);
			case "cargo_net_4" -> new Look(Kind.NET, 0.14, 0.47, 9, 0.3, 1.45, -1);
			case "vines_wall" -> new Look(Kind.ROOTS, -0.6, 0.3, 6, 0.4, 0.4, -1);
			default -> null;
		};
	}

	/** What one holds on to in this cell of the world, or null: nothing that one could see. */
	public static @Nullable Hold at(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);

		if (!state.is(BlockTags.CLIMBABLE)) {
			return null;
		}

		int low = pos.getY();
		int high = low;
		BlockPos.MutableBlockPos at = pos.mutable();

		while (low - 1 > pos.getY() - 24 && level.getBlockState(at.setY(low - 1)).is(BlockTags.CLIMBABLE)) {
			low--;
		}

		while (high + 1 < pos.getY() + 24 && level.getBlockState(at.setY(high + 1)).is(BlockTags.CLIMBABLE)) {
			high++;
		}

		if (state.hasProperty(LadderBlock.FACING)) {
			Direction out = state.getValue(LadderBlock.FACING);
			double[] rows = new double[(high - low + 1) * 4];

			for (int i = 0; i < rows.length; i++) {
				rows[i] = low + 0.125 + i * 0.25;
			}

			return new Hold(Kind.LADDER, pos.getX() + 0.5 - out.getStepX() * 0.44, pos.getZ() + 0.5 - out.getStepZ() * 0.44, out.getOpposite().toYRot(), rows, 0.3, null, ledge(level, pos.atY(high), out.getOpposite()));
		}

		Hold hold = Osmara.is(level) ? prop(pos, low, high) : null;
		return hold == null ? null : new Hold(hold.kind, hold.x, hold.z, hold.yaw, hold.rows, hold.half, hold.columns, ledge(level, pos.atY(high), Direction.fromYRot(hold.yaw)));
	}

	/** Whether a cell of the map that can be climbed and shows nothing itself has something before it that hands could hold (for the checks). */
	public static boolean seen(int mapX, int y, int mapZ, int low, int high) {
		return prop(new BlockPos(mapX + Osmara.SPACING, y, mapZ + Osmara.SPACING), low, high) != null;
	}

	/** The edge over the top of what one climbs: the floor behind it. */
	private static double ledge(Level level, BlockPos top, Direction ahead) {
		for (int up = 0; up <= 1; up++) {
			BlockPos floor = top.relative(ahead).above(up);
			VoxelShape shape = level.getBlockState(floor).getCollisionShape(level, floor);

			if (shape.isEmpty()) {
				return Double.NaN;
			}

			if (level.getBlockState(floor.above()).getCollisionShape(level, floor.above()).isEmpty()) {
				return floor.getY() + shape.max(Direction.Axis.Y);
			}
		}

		return Double.NaN;
	}

	/** The prop that is the look of a hold that cannot be seen itself. */
	private static @Nullable Hold prop(BlockPos pos, int low, int high) {
		OsmaraMap map = OsmaraMap.get();
		int mx = Osmara.mapX(pos.getX());
		int mz = Osmara.mapZ(pos.getZ());
		OsmaraMap.Prop best = null;
		double nearest = 1.3;

		for (int x = mx - 2; x <= mx + 2; x++) {
			for (int z = mz - 2; z <= mz + 2; z++) {
				for (int y = low - 6; y <= high + 1; y++) {
					for (OsmaraMap.Prop prop : map.props(x, y, z)) {
						Look look = look(prop);

						if (look == null) {
							continue;
						}

						double turn = Math.toRadians(prop.yaw());
						double dx = mx + 0.5 - prop.x();
						double dz = mz + 0.5 - prop.z();
						double side = Math.abs(dx * Math.cos(turn) + dz * Math.sin(turn));
						double before = -dx * Math.sin(turn) + dz * Math.cos(turn) + look.before;
						// How far beside it, and how far off its front, this cell is; what is lower or higher than where one is counts less than what is here.
						double off = Math.max(0.0, side - look.half) + Math.abs(before - 0.4) + 0.02 * Math.max(0.0, Math.abs(prop.y() + look.first + look.step * look.count / 2.0 - pos.getY()) - look.step * look.count / 2.0);

						if (off < nearest) {
							nearest = off;
							best = prop;
						}
					}
				}
			}
		}

		if (best == null) {
			return null;
		}

		Look look = look(best);
		double[] rows = rows(map, best, low, high);

		if (rows.length < 2) {
			return null;
		}

		double turn = Math.toRadians(best.yaw());
		double x = best.x() + Math.sin(turn) * look.before + pos.getX() - mx;
		double z = best.z() - Math.cos(turn) * look.before + pos.getZ() - mz;
		double[] columns = look.kind == Kind.NET ? new double[] {-1.45, -0.87, -0.29, 0.29, 0.87, 1.45} : null;
		return new Hold(look.kind, x, z, Mth.wrapDegrees(best.yaw() + 180.0F), rows, look.half, columns, Double.NaN);
	}

	/** The rungs of all pieces that hang one over the other. */
	private static double[] rows(OsmaraMap map, OsmaraMap.Prop one, int low, int high) {
		double[] rows = new double[256];
		int n = 0;

		for (int x = (int) Math.floor(one.x()) - 2; x <= one.x() + 2; x++) {
			for (int z = (int) Math.floor(one.z()) - 2; z <= one.z() + 2; z++) {
				for (int y = low - 6; y <= high + 2; y++) {
					List<OsmaraMap.Prop> props = map.props(x, y, z);

					for (OsmaraMap.Prop prop : props) {
						Look look = prop.type() == one.type() && Math.abs(prop.x() - one.x()) < 0.2 && Math.abs(prop.z() - one.z()) < 0.2 ? look(prop) : null;

						for (int i = 0; look != null && i < look.count && n < rows.length; i++) {
							double row = prop.y() + look.first + i * look.step;

							if (i != look.broken && row > low - 0.6 && row < high + 2.0) {
								rows[n++] = row;
							}
						}
					}
				}
			}
		}

		rows = Arrays.copyOf(rows, n);
		Arrays.sort(rows);
		int kept = 0;

		// (Where two pieces lap over each other, two rungs are next to each other.)
		for (int i = 0; i < n; i++) {
			if (kept == 0 || rows[i] - rows[kept - 1] > 0.12) {
				rows[kept++] = rows[i];
			}
		}

		return Arrays.copyOf(rows, kept);
	}
}
