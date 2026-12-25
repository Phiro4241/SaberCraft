package com.phiro.sabercraft.planet.area.dusk;

import java.util.function.DoubleUnaryOperator;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Phase 34: how the station is built: ground plans without corners ({@link Plan}), white shells with rounded shoulders, vaulted ceilings, and passages
 * that leave a round room at any angle.
 */
final class Soft {
	private Soft() {
	}

	// --- Ground plans --------------------------------------------------------------------------------

	/** A rectangle with round corners ({@code hx, hz}: half its sides, {@code r}: the corners' radius); with {@code hx = hz = r} a circle. */
	record Plan(double x, double z, double hx, double hz, double r) {
		static Plan circle(double x, double z, double r) {
			return new Plan(x, z, r, r, r);
		}

		/** The room whose cells are x0..x1, z0..z1. */
		static Plan cells(int x0, int z0, int x1, int z1, double r) {
			return new Plan((x0 + x1 + 1) / 2.0, (z0 + z1 + 1) / 2.0, (x1 - x0 + 1) / 2.0, (z1 - z0 + 1) / 2.0, r);
		}

		Plan grow(double by) {
			return new Plan(this.x, this.z, this.hx + by, this.hz + by, this.r + by);
		}

		/** How far outside a point lies (inside: below 0). */
		double at(double px, double pz) {
			double dx = Math.abs(px - this.x) - (this.hx - this.r);
			double dz = Math.abs(pz - this.z) - (this.hz - this.r);
			return Math.hypot(Math.max(dx, 0.0), Math.max(dz, 0.0)) + Math.min(Math.max(dx, dz), 0.0) - this.r;
		}

		double cell(int px, int pz) {
			return this.at(px + 0.5, pz + 0.5);
		}

		int x0() {
			return (int) Math.floor(this.x - this.hx) - 1;
		}

		int x1() {
			return (int) Math.ceil(this.x + this.hx) + 1;
		}

		int z0() {
			return (int) Math.floor(this.z - this.hz) - 1;
		}

		int z1() {
			return (int) Math.ceil(this.z + this.hz) + 1;
		}

		/** The side on which the edge lies nearest, as one walks outward. */
		Direction out(int px, int pz) {
			double gx = this.cell(px + 1, pz) - this.cell(px - 1, pz);
			double gz = this.cell(px, pz + 1) - this.cell(px, pz - 1);
			return Math.abs(gx) >= Math.abs(gz) ? gx > 0 ? Direction.EAST : Direction.WEST : gz > 0 ? Direction.SOUTH : Direction.NORTH;
		}
	}

	interface Cell {
		void at(int x, int z, double outside);
	}

	/** Every cell of a plan (its middle inside), with how deep inside it lies (a negative number). */
	static void each(Plan plan, Cell cell) {
		for (int x = plan.x0(); x <= plan.x1(); x++) {
			for (int z = plan.z0(); z <= plan.z1(); z++) {
				double d = plan.cell(x, z);

				if (d < 0.0) {
					cell.at(x, z, d);
				}
			}
		}
	}

	static void fill(Canvas c, Plan plan, int y0, int y1, Paint paint) {
		each(plan, (x, z, d) -> {
			for (int y = y0; y <= y1; y++) {
				BlockState state = paint.at(x, y, z);

				if (state != null) {
					c.set(x, y, z, state);
				}
			}
		});
	}

	static void fill(Canvas c, Plan plan, int y0, int y1, Object material) {
		BlockState state = Canvas.state(material);
		fill(c, plan, y0, y1, (x, y, z) -> state);
	}

	/** An empty room of that plan with a floor under it. */
	static void room(Canvas c, Plan plan, int y, int top, Paint floor) {
		fill(c, plan, y, top, Blocks.AIR);
		fill(c, plan, y - 1, y - 1, floor);
	}

	/** The innermost cells of the walls round a plan: only where there is a wall. */
	static void lining(Canvas c, Plan plan, int y0, int y1, Paint paint) {
		Plan round = plan.grow(1.45);
		each(round, (x, z, d) -> {
			if (plan.cell(x, z) < 0.0) {
				return;
			}

			if (plan.cell(x + 1, z) >= 0.0 && plan.cell(x - 1, z) >= 0.0 && plan.cell(x, z + 1) >= 0.0 && plan.cell(x, z - 1) >= 0.0) {
				return;
			}

			for (int y = y0; y <= y1; y++) {
				if (!c.open(x, y, z)) {
					BlockState state = paint.at(x, y, z);

					if (state != null) {
						c.set(x, y, z, state);
					}
				}
			}
		});
	}

	/**
	 * A ceiling that comes down to the walls in a curve: at the wall it hangs {@code drop} below {@code y} (the first solid cell in the middle), and
	 * reaches its height {@code reach} cells into the room.
	 */
	static void cove(Canvas c, Plan plan, int y, double drop, double reach) {
		each(plan, (x, z, d) -> {
			double t = Math.min(-d, reach) / reach;
			double low = y - drop * (1.0 - Math.sqrt(1.0 - (1.0 - t) * (1.0 - t)));
			int cell = (int) Math.floor(low);
			double rest = low - cell;

			for (int yy = cell + 1; yy < y; yy++) {
				if (c.isAir(x, yy, z)) {
					c.set(x, yy, z, Blocks.SMOOTH_QUARTZ);
				}
			}

			if (cell < y && c.isAir(x, cell, z)) {
				if (rest < 0.25) {
					c.set(x, cell, z, Blocks.SMOOTH_QUARTZ);
				} else if (rest < 0.8) {
					c.set(x, cell, z, topSlab());
				}
			}
		});
	}

	// --- Shells --------------------------------------------------------------------------------------

	/** The white skin: clean, a band of grey plates every few rows and at the foot. */
	static Paint white(int foot, int seam) {
		return (x, y, z) -> {
			int k = Math.floorMod(y - foot, seam);

			if (y <= foot) {
				return OsmaraBlocks.IMP_PANEL.state();
			}

			return k == 0 ? OsmaraBlocks.IMP_PANEL.state() : Blocks.SMOOTH_QUARTZ.defaultBlockState();
		};
	}

	static BlockState slab() {
		return Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
	}

	static BlockState topSlab() {
		return Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
	}

	static BlockState stairs(Direction high, boolean down) {
		return Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, high).setValue(StairBlock.HALF, down ? Half.TOP : Half.BOTTOM);
	}

	/**
	 * A roof over a plan, its height over {@code y} by how deep one stands inside: whole cells, stairs where it is steep, slabs where it is flat.
	 */
	static void roof(Canvas c, Plan plan, int y, DoubleUnaryOperator height, Paint paint) {
		each(plan, (x, z, d) -> {
			double h = height.applyAsDouble(-d);
			double steep = height.applyAsDouble(-d + 0.5) - height.applyAsDouble(Math.max(0.0, -d - 0.5));
			int whole = (int) Math.floor(h);
			double rest = h - whole;

			for (int yy = y; yy < y + whole; yy++) {
				c.set(x, yy, z, paint.at(x, yy, z));
			}

			if (steep > 0.7 && rest >= 0.3 && rest < 0.85) {
				c.set(x, y + whole, z, stairs(plan.out(x, z).getOpposite(), false));
			} else if (rest >= 0.85) {
				c.set(x, y + whole, z, paint.at(x, y + whole, z));
			} else if (rest >= 0.3) {
				c.set(x, y + whole, z, slab());
			}
		});
	}

	/** The curve of a round shoulder: {@code rise} high, {@code reach} wide, then flat (or rising on slowly by {@code on} per cell). */
	static DoubleUnaryOperator shoulder(double rise, double reach, double on) {
		return d -> {
			double t = 1.0 - Math.min(d, reach) / reach;
			return rise * Math.sqrt(Math.max(0.0, 1.0 - t * t)) + Math.max(0.0, d - reach) * on;
		};
	}

	// --- Round things --------------------------------------------------------------------------------

	/** Which way a point lies from a middle, in degrees, 0..360 (0 east, 90 south, 180 west, 270 north). */
	static double angle(double cx, double cz, double x, double z) {
		double a = Math.toDegrees(Math.atan2(z - cz, x - cx));
		return a < 0.0 ? a + 360.0 : a;
	}

	/** Whether an angle lies between two others, going up from {@code a0} to {@code a1} (which may be over 360). */
	static boolean between(double angle, double a0, double a1) {
		double a = angle;

		while (a < a0) {
			a += 360.0;
		}

		while (a >= a0 + 360.0) {
			a -= 360.0;
		}

		return a <= a1;
	}

	/** A part of a ring: between two radii and two angles. */
	static void ring(Canvas c, double cx, double cz, double r0, double r1, double a0, double a1, int y0, int y1, Paint paint) {
		for (int x = (int) Math.floor(cx - r1); x <= Math.ceil(cx + r1); x++) {
			for (int z = (int) Math.floor(cz - r1); z <= Math.ceil(cz + r1); z++) {
				double r = Math.hypot(x + 0.5 - cx, z + 0.5 - cz);

				if (r < r0 || r >= r1 || !between(angle(cx, cz, x + 0.5, z + 0.5), a0, a1)) {
					continue;
				}

				for (int y = y0; y <= y1; y++) {
					BlockState state = paint.at(x, y, z);

					if (state != null) {
						c.set(x, y, z, state);
					}
				}
			}
		}
	}

	/** A straight passage out of a round room: along the ray at {@code angle}, {@code half} to each side of it, from radius {@code r0} to {@code r1}. */
	static void way(Canvas c, double cx, double cz, double angle, double r0, double r1, double half, int y0, int y1, Paint paint) {
		double ax = Math.cos(Math.toRadians(angle));
		double az = Math.sin(Math.toRadians(angle));

		for (int x = (int) Math.floor(cx - r1 - half); x <= Math.ceil(cx + r1 + half); x++) {
			for (int z = (int) Math.floor(cz - r1 - half); z <= Math.ceil(cz + r1 + half); z++) {
				double dx = x + 0.5 - cx;
				double dz = z + 0.5 - cz;
				double along = dx * ax + dz * az;

				if (along < r0 || along >= r1 || Math.abs(dz * ax - dx * az) > half) {
					continue;
				}

				for (int y = y0; y <= y1; y++) {
					BlockState state = paint.at(x, y, z);

					if (state != null) {
						c.set(x, y, z, state);
					}
				}
			}
		}
	}

	static final Paint AIR = (x, y, z) -> Blocks.AIR.defaultBlockState();

	/** The point at an angle and a distance from a middle. */
	static double px(double cx, double angle, double r) {
		return cx + Math.cos(Math.toRadians(angle)) * r;
	}

	static double pz(double cz, double angle, double r) {
		return cz + Math.sin(Math.toRadians(angle)) * r;
	}

	/** The yaw of somebody who looks along an angle (0 east, 90 south). */
	static float yaw(double angle) {
		double yaw = angle - 90.0;
		return (float) (yaw > 180.0 ? yaw - 360.0 : yaw);
	}
}
