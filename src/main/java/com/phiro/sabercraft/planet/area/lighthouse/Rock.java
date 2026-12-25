package com.phiro.sabercraft.planet.area.lighthouse;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: chisel and trowel for the sea stack: ledges, steps and hollows of the same rock as the
 * wall they belong to. All heights are the feet's (the cell one stands in; the rock's top is one lower).
 */
final class Rock {
	/** The stack's axis: rock grows towards it. */
	static final double AXIS_X = 470.5;
	static final double AXIS_Z = 231.5;
	private static final Noise ROUGH = new Noise(47110L);

	private final Canvas c;

	Rock(Canvas c) {
		this.c = c;
	}

	/** The rock of the wall behind a cell, looked for towards the stack's axis. */
	BlockState like(int x, int y, int z) {
		double dx = AXIS_X - x;
		double dz = AXIS_Z - z;
		double l = Math.max(1.0, Math.hypot(dx, dz));

		for (int i = 0; i < 12; i++) {
			BlockState there = this.c.get((int) Math.floor(x + 0.5 + dx / l * i), y, (int) Math.floor(z + 0.5 + dz / l * i));

			if (natural(there)) {
				return there;
			}
		}

		return y % 23 < 3 ? OsmaraBlocks.SHELFSTONE_BAND.state() : OsmaraBlocks.SHELFSTONE.state();
	}

	private static boolean natural(BlockState s) {
		return s == OsmaraBlocks.SHELFSTONE.state() || s == OsmaraBlocks.SHELFSTONE_BAND.state() || s == OsmaraBlocks.SHELFSTONE_DARK.state()
				|| s == OsmaraBlocks.BARNACLE_STONE.state();
	}

	private boolean hollow(int x, int y, int z) {
		return this.c.open(x, y, z) || this.c.get(x, y, z).is(Blocks.SNOW);
	}

	/**
	 * A ledge: an oval of cells one stands on, {@code rx} by {@code rz} blocks from its middle to its edge, on a foot of rock that
	 * runs back into the wall. Where the wall is in the way, it is hollowed out ({@code room} blocks high).
	 */
	void ledge(double x, double z, int feet, double rx, double rz, int room) {
		double dx = AXIS_X - x;
		double dz = AXIS_Z - z;
		double l = Math.max(1.0, Math.hypot(dx, dz));
		int deep = 2 + (int) Math.round(Math.max(rx, rz));

		for (int k = 0; k <= deep; k++) {
			// Every layer further down is smaller and lies further back.
			double small = 1.0 - k / (deep + 1.0) * 0.75;
			double cx = x + dx / l * k * 0.75;
			double cz = z + dz / l * k * 0.75;

			for (int i = (int) Math.floor(cx - rx - 1); i <= cx + rx + 1; i++) {
				for (int j = (int) Math.floor(cz - rz - 1); j <= cz + rz + 1; j++) {
					double e = Math.hypot((i + 0.5 - cx) / (rx * small), (j + 0.5 - cz) / (rz * small));
					double rough = k == 0 ? 0.0 : ROUGH.at(i * 0.45, (feet - k) * 0.45, j * 0.45) * 0.35;

					if (e <= 1.0 + rough && this.hollow(i, feet - 1 - k, j)) {
						this.c.set(i, feet - 1 - k, j, this.like(i, feet - 1 - k, j));
					}
				}
			}
		}

		this.room(x, z, feet, rx, rz, room);
	}

	/** Takes away the rock over an oval, rounder towards the top; the floor under it becomes whole. */
	void room(double x, double z, int feet, double rx, double rz, int room) {
		for (int i = (int) Math.floor(x - rx - 1); i <= x + rx + 1; i++) {
			for (int j = (int) Math.floor(z - rz - 1); j <= z + rz + 1; j++) {
				double e = Math.hypot((i + 0.5 - x) / rx, (j + 0.5 - z) / rz);

				if (e > 1.0) {
					continue;
				}

				for (int k = 0; k < room; k++) {
					double high = k / (double) room;

					if (e <= 1.0 - high * high * 0.45 || k < 3) {
						this.c.air(i, feet + k, j);
					}
				}

				if (this.hollow(i, feet - 1, j)) {
					this.c.set(i, feet - 1, j, this.like(i, feet - 1, j));
				}
			}
		}
	}

	/** A hollow in the rock like a bubble (a cave's room), its floor flat at {@code feet}. */
	void cave(double x, int feet, double z, double rx, double high, double rz, double wild) {
		for (int i = (int) Math.floor(x - rx - 2); i <= x + rx + 2; i++) {
			for (int j = (int) Math.floor(z - rz - 2); j <= z + rz + 2; j++) {
				for (int k = 0; k <= high + 2; k++) {
					double e = Math.pow((i + 0.5 - x) / rx, 2) + Math.pow((j + 0.5 - z) / rz, 2) + Math.pow(k / high, 2);

					if (e <= 1.0 + ROUGH.at(i * 0.3, (feet + k) * 0.3, j * 0.3) * wild) {
						this.c.air(i, feet + k, j);
					}
				}
			}
		}
	}

	/** Makes sure that rock stands behind something to climb: a slab of wall, {@code deep} cells towards the axis along x, and nothing before it. */
	void wall(int x, int z, int feet, int top, int wide, int deep, int before) {
		for (int y = feet; y <= top; y++) {
			for (int j = z; j < z + wide; j++) {
				for (int i = 0; i < deep; i++) {
					if (this.hollow(x + i, y, j)) {
						this.c.set(x + i, y, j, this.like(x + i, y, j));
					}
				}

				for (int i = 1; i <= before; i++) {
					this.c.air(x - i, y, j);
				}
			}
		}
	}

	/** Salt that the storms drove together: a soft heap from the ground up; {@code h} high in its middle, thin at its edge. */
	void drift(double x, double z, double rx, double rz, double h, int from) {
		for (int i = (int) Math.floor(x - rx); i <= x + rx; i++) {
			for (int j = (int) Math.floor(z - rz); j <= z + rz; j++) {
				double e = Math.hypot((i + 0.5 - x) / rx, (j + 0.5 - z) / rz) + ROUGH.at(i * 0.16, j * 0.16) * 0.22;

				if (e >= 1.0) {
					continue;
				}

				int top = this.c.top(i, j, from);
				double high = h * (1.0 - e * e) + 0.2;
				int whole = (int) high;

				for (int k = 1; k <= whole; k++) {
					if (this.hollow(i, top + k, j)) {
						this.c.set(i, top + k, j, OsmaraBlocks.SOFT_SALT.full());
					}
				}

				int layers = (int) ((high - whole) * 8.0);

				if (whole == 0 && layers > 0 && this.c.isAir(i, top + 1, j)) {
					this.c.set(i, top + 1, j, OsmaraBlocks.layer(Math.min(layers, 4)));
				}
			}
		}
	}
}
