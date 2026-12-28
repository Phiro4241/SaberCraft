package com.phiro.sabercraft.planet.area.upper;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Phase 34: the House of Names, the town's church under the hull of the largest ship that ever lay here ({@link Keel}).
 * From the forecourt one steps through the stern under a low loft and then stands in the nave: walls of carved boards on
 * both sides, small lamps on their upper edge, wheels and floats of light, a ship on four cords, and where the seams have
 * parted the day falls in. At the end the altar, behind it the keeper's chamber, below the oldest bows.
 */
final class HouseOfNames {
	static final int FEET = 104;
	private static final int STERN = (int) Keel.STERN;
	private static final int LOFT = 110;
	/** The nave's south end: the front of the keeper's chamber. */
	private static final int SCREEN = 305;
	private static final BlockState AIR = Blocks.AIR.defaultBlockState();

	private final Canvas c;
	private final Keel.Field field = new Keel.Field();
	/** How many clear blocks lie on each side of the axis at the floor, by z - STERN. */
	private final int[] room = new int[44];

	private HouseOfNames(Canvas c) {
		this.c = c;
	}

	static void build(Canvas c) {
		HouseOfNames house = new HouseOfNames(c);
		house.hull();
		house.shafts();
		house.floor();
		house.stern();
		house.nave();
		house.loft();
		house.altar();
		house.chamber();
		house.crypt();
		// (After the walls: they hang on cells that stay open.)
		house.planks();
		house.lights();
		house.names();
	}

	// --- The shell ---------------------------------------------------------------------------------------

	private void hull() {
		for (int z = STERN; z < STERN + 44; z++) {
			double half = z == STERN ? 0.0 : Math.min(Keel.half(FEET + 0.5, z + 0.5), Keel.half(FEET + 4.0, z + 0.5)) - Keel.THICK;
			this.room[z - STERN] = Math.clamp((int) Math.floor(half - 0.15), 0, 8);
		}

		for (int z = STERN; z <= STERN + 43; z++) {
			for (int x = 180; x <= 207; x++) {
				boolean first = true;

				for (int y = FEET; y <= FEET + 21; y++) {
					double half = Keel.half(y + 0.5, Math.max(z + 0.5, STERN + 0.01));
					double across = Math.abs(x + 0.5 - Keel.AXIS);
					Keel.Field.Near near = this.field.at(x, y, z);

					if (near == null) {
						continue;
					}

					double depth = near.depth();

					if (z == STERN) {
						if (across < half - 0.35) {
							this.c.set(x, y, z, sternBoard(x, y));
							first = this.foundation(x, z, first);
						}

						continue;
					}

					if (depth >= Keel.CORE && depth < Keel.CORE + 1.0) {
						this.c.set(x, y, z, this.skin(near, x));
						first = this.foundation(x, z, first);
					} else if (depth >= Keel.CORE + 1.0) {
						this.c.set(x, y, z, depth < Keel.THICK - 0.1 ? Blocks.BARRIER.defaultBlockState() : AIR);
						first = this.foundation(x, z, first);
					} else if (depth > 0.05) {
						this.c.set(x, y, z, Blocks.BARRIER);
					} else if (depth > -1.6) {
						this.c.air(x, y, z);
					}
				}
			}
		}
	}

	/** Where a seam stands open the day falls straight down: a column or two under it must be clear of timber. */
	private void shafts() {
		for (int slot = 1; slot < Keel.SLOTS.length; slot++) {
			for (int bay = 3; bay < 11; bay++) {
				for (int side = -1; side <= 1; side += 2) {
					if (!Keel.open(slot, bay, side)) {
						continue;
					}

					double[] p = Keel.at((bay + 0.5) * Keel.RIB, Keel.SLOTS[slot][0], side, 1.3);
					int x = (int) Math.floor(p[0]);
					int z = (int) Math.floor(p[2]);

					for (int y = FEET + 6; y <= FEET + 20; y++) {
						for (int i = 0; i < 2; i++) {
							if (this.c.get(x, y, z + i).is(Blocks.WARPED_HYPHAE)) {
								this.c.set(x, y, z + i, Blocks.BARRIER);
							}
						}
					}
				}
			}
		}
	}

	private boolean foundation(int x, int z, boolean first) {
		if (first) {
			this.c.down(x, FEET - 1, z, Canvas.mix(5, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.QUAY));
		}

		return false;
	}

	/** Dark timber between the planks; where a seam stands open, something that lets the day in. */
	private BlockState skin(Keel.Field.Near near, int x) {
		int bay = Math.clamp((int) (near.t() / Keel.RIB), 0, 15);

		for (int slot = 0; slot < Keel.SLOTS.length; slot++) {
			if (Math.abs(near.a() - Keel.SLOTS[slot][0]) < 0.024 && Keel.open(slot, bay, x + 0.5 < Keel.AXIS ? -1.0 : 1.0)) {
				return Blocks.BARRIER.defaultBlockState();
			}
		}

		return Blocks.WARPED_HYPHAE.defaultBlockState();
	}

	/** The stern's boards: upright timber below, painted planks round the window, plain ones on high. */
	private static BlockState sternBoard(int x, int y) {
		BlockState beam = Blocks.STRIPPED_WARPED_STEM.defaultBlockState();

		if (y < FEET + 6) {
			return Math.floorMod(x, 5) == 0 ? Blocks.WARPED_STEM.defaultBlockState() : beam;
		}

		if (y < FEET + 14) {
			return Math.floorMod(x - 191, 7) == 6 ? beam : Noise.hash(x / 2, y, 4, 77) < 0.05 ? OsmaraBlocks.DRIFTWOOD.full() : OsmaraBlocks.BOATWOOD.full();
		}

		return Building.axis(Noise.hash(x / 3, y, 5, 77) < 0.3 ? Blocks.WARPED_STEM.defaultBlockState() : beam, Direction.Axis.X);
	}

	/** The floor: pale tiles, a dark border, a runner of masonry down the middle. */
	private void floor() {
		for (int z = STERN; z <= STERN + 41; z++) {
			int r = this.room[z - STERN] + 1;

			for (int x = 194 - r; x < 194 + r; x++) {
				double across = Math.abs(x + 0.5 - Keel.AXIS);
				boolean border = across > r - 2.0;
				Object tile = border ? OsmaraBlocks.QUAY : across < 2.0 ? Blocks.END_STONE : (x + z & 1) == 0 && Noise.hash(x, z, 3, 71) < 0.7 ? OsmaraBlocks.TILES_FLOOR : OsmaraBlocks.SHELFSTONE;
				this.c.set(x, FEET - 1, z, Canvas.state(tile));
			}
		}
	}

	/** The stern as a front: a portal, the round window, bands of carving, two figures with lamps. */
	private void stern() {
		int z = STERN;
		// The window: held open by nothing one sees.
		for (int x = 191; x <= 196; x++) {
			for (int y = 111; y <= 116; y++) {
				if (Math.hypot(x + 0.5 - 194.0, y + 0.5 - 114.0) < 2.45) {
					this.c.set(x, y, z, Blocks.BARRIER);
				}
			}
		}

		this.c.prop("names_window", 194, 114, z + 0.5, 180);

		// The portal: a frame of beams, a pair of doors, lights over and beside them.
		BlockState beam = Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();
		this.c.fill(190, FEET, z, 197, FEET + 4, z, beam);
		this.c.fill(190, FEET + 4, z, 197, FEET + 4, z, Building.axis(beam, Direction.Axis.X));
		this.c.fill(191, FEET, z, 196, FEET + 3, z, OsmaraBlocks.DRIFTWOOD.full());
		this.c.fill(192, FEET + 2, z, 195, FEET + 3, z, Blocks.GLASS_PANE.defaultBlockState());
		this.c.fill(191, FEET + 1, z, 191, FEET + 2, z, Blocks.GLASS_PANE.defaultBlockState());
		this.c.fill(196, FEET + 1, z, 196, FEET + 2, z, Blocks.GLASS_PANE.defaultBlockState());
		this.c.fill(192, FEET, z, 195, FEET + 1, z, beam);
		this.c.set(193, FEET + 2, z, Building.axis(beam, Direction.Axis.X));
		this.c.set(194, FEET + 2, z, Building.axis(beam, Direction.Axis.X));

		for (int i = 0; i < 2; i++) {
			for (int h = 0; h < 2; h++) {
				BlockState door = OsmaraBlocks.BOATWOOD.door(Direction.SOUTH, h == 1, i == 0);
				this.c.set(193 + i, FEET + h, z, door.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOOR_HINGE,
						i == 0 ? net.minecraft.world.level.block.state.properties.DoorHingeSide.RIGHT : net.minecraft.world.level.block.state.properties.DoorHingeSide.LEFT));
			}
		}

		// A small roof over it on two old ribs.
		for (int x = 189; x <= 198; x++) {
			this.c.set(x, FEET + 5, z - 1, OsmaraBlocks.ROOF_SEA.stairs(Direction.SOUTH));
			this.c.set(x, FEET + 4, z - 2, OsmaraBlocks.ROOF_SEA.stairs(Direction.SOUTH));
			this.c.set(x, FEET + 4, z - 1, OsmaraBlocks.DRIFTWOOD.full());
		}

		for (int x : new int[] {189, 198}) {
			this.c.fill(x, FEET, z - 2, x, FEET + 3, z - 2, Blocks.STRIPPED_CRIMSON_STEM);
			this.c.set(x, FEET + 3, z - 1, OsmaraBlocks.DRIFTWOOD.stairs(Direction.SOUTH, true));
		}

		for (int i = 0; i < 8; i++) {
			double[] foot = HullPieces.sternFoot(i);
			this.c.prop("names_stern", foot[0], foot[1], foot[2], 0, i);
		}

		this.c.prop("names_stern", 194, FEET + 5.3 + 0.75, z - 0.28, 0, 8);
		this.c.prop("names_stern", 194, FEET + 13.4, z - 0.28, 0, 9);
		this.c.prop("names_stern", 194, FEET + 14.9, z - 0.3, 0, 10);
		this.c.prop("figurehead", 188.0, FEET + 8.2, z - 0.5, 180, 0);
		this.c.prop("figurehead", 200.0, FEET + 8.2, z - 0.5, 180, 0);
		Building.light(this.c, 188.0, FEET + 9, z - 1.5, 9);
		Building.light(this.c, 200.0, FEET + 9, z - 1.5, 9);
		Building.lamp(this.c, "lantern_hung", 192.0, FEET + 3, z - 0.5, 180, 0);
		Building.lamp(this.c, "lantern_hung", 196.0, FEET + 3, z - 0.5, 180, 0);
		Building.lamp(this.c, "porthole_lit", 187.5, FEET + 2, z - 0.5, 180, 0);
		Building.lamp(this.c, "porthole_lit", 200.5, FEET + 2, z - 0.5, 180, 1);
	}

	private void planks() {
		for (int v = 0; v < HullPieces.COUNT; v++) {
			HullPieces.Piece piece = HullPieces.of(v);
			double[] out = piece.outerFoot();
			double[] in = piece.innerFoot();
			this.c.prop("names_hull", out[0], out[1], out[2], 0, v);
			this.c.prop("names_vault", in[0], in[1], in[2], 0, v);
		}

		for (int v = 0; v < 8; v++) {
			double[] foot = HullPieces.keelFoot(v);
			this.c.prop("names_keel", foot[0], foot[1], foot[2], 0, v);
		}

		double[] top = Keel.at(0.03, 1.0, 1.0);
		this.c.prop("names_rudder", 194, top[1] + 0.9, top[2], 180);
		Building.light(this.c, 194.5, top[1] + 7.5, top[2] - 1.5, 13);
	}

	// --- The nave ----------------------------------------------------------------------------------------

	private void nave() {
		// Behind the boards the space below the curve is closed.
		for (int z = STERN + 1; z <= SCREEN; z++) {
			int r = this.room[z - STERN];

			for (int side = -1; side <= 1; side += 2) {
				for (int y = FEET; y <= FEET + 4; y++) {
					for (int d = r; d < 12; d++) {
						int x = side < 0 ? 193 - d : 194 + d;

						if (this.clear(x, y, z) && this.within(x, y, z)) {
							this.c.set(x, y, z, OsmaraBlocks.NAME_WALL);
						}
					}
				}

				// A ledge on it that carries lamps.
				int x = side < 0 ? 193 - r : 194 + r;

				if (this.clear(x, FEET + 5, z)) {
					this.c.set(x, FEET + 5, z, OsmaraBlocks.DRIFTWOOD.slab());
				}
			}
		}

		// The boards, as far as the walls run straight.
		for (int side = -1; side <= 1; side += 2) {
			int z = STERN + 1;

			while (z < SCREEN - 1) {
				if (this.room[z - STERN] != this.room[z + 1 - STERN]) {
					z++;
					continue;
				}

				double x = 194 + side * (this.room[z - STERN] - 0.5);
				// (Beside the free place hangs one without a lamp before its neighbour.)
				this.c.prop("names_panel", x, FEET, z + 1, side < 0 ? -90 : 90, z * 3 + (side > 0 ? z == 298 ? 1001 : 1 : 0));

				if (z > STERN + 8) {
					this.c.prop("names_lamps", x, FEET + 4.0, z + 1, side < 0 ? -90 : 90, z + (side > 0 ? 40 : 0));
				}

				if (z % 4 == 1) {
					this.c.prop("names_lamps", x + side * 0.85, FEET + 5.66, z + 1, side < 0 ? -90 : 90, z * 5 + (side > 0 ? 1 : 0));
				}

				z += 2;
			}
		}

		// Benches, a wide aisle.
		for (int row = 0; row < 6; row++) {
			for (int side = -1; side <= 1; side += 2) {
				double z = 283.6 + row * 1.85;
				this.c.prop("names_bench", 194 + side * 3.75, FEET, z, 0, row * 2 + (side > 0 ? 1 : 0));
			}
		}

		this.c.prop("names_rose", 194, FEET, 297.5, 0);
		this.c.prop("names_ship", 194, FEET + 7.6, 291.2, 0);
		Building.light(this.c, 193.5, FEET + 7, 291.5, 6);

		for (double z : new double[] {285.0, 298.5}) {
			this.c.prop("names_wheel", 194.0, FEET + 9, z, z > 290 ? 15 : 0);
			Building.light(this.c, 193.5, FEET + 7, z, 14);
			int cz = (int) Math.floor(z);

			for (int y = FEET + 10; y <= FEET + 18; y++) {
				if (this.c.isAir(194, y, cz)) {
					this.c.prop("chain_hung", 194.0, y, z, 0, 0);
					y++;
				}
			}
		}

		// Floats with a flame in them, a slow cloud under the vault.
		for (int i = 0; i < 46; i++) {
			double z = 282.6 + 20.6 * Noise.hash(i, 1, 0, 801);
			double x = 194 + 12.6 * (Noise.hash(i, 2, 0, 801) - 0.5);

			if (Math.abs(x - 194) < 1.7 && z < 300.5) {
				x += x < 194 ? -1.7 : 1.7;
			}

			int y = this.vault((int) Math.floor(x), (int) Math.floor(z));
			int cord = 3 + (int) (Noise.hash(i, 3, 0, 801) * 13);

			if (y > FEET + 9) {
				// (Not lower than one can reach with a pole.)
				cord = Math.min(cord, (int) ((y - FEET - 4.5) * 2));
				this.c.prop("names_float", x, y, z, 360 * Noise.hash(i, 4, 0, 801), i * 16 + cord);

				if (i % 5 == 0) {
					Building.light(this.c, x, y - cord * 0.5 + 0.5, z, 8);
				}
			}
		}

		// The day through the open seams.
		for (int slot = 0; slot < Keel.SLOTS.length; slot++) {
			for (int bay = 0; bay < 12; bay++) {
				for (int side = -1; side <= 1; side += 2) {
					if (slot == 0 || !Keel.open(slot, bay, side)) {
						continue;
					}

					double[] p = Keel.at((bay + 0.5) * Keel.RIB, Keel.SLOTS[slot][0], side, Keel.THICK + 0.12);
					this.c.prop("names_beam", p[0], p[1], p[2], side < 0 ? -90 + 14 : 90 + 14, slot * 40 + bay * 2 + side);
				}
			}
		}

		// What people leave: flowers on a bench, a child's boat, a coat.
		this.c.prop("toy_boat", 191.2, FEET + 0.47, 287.3, 20, 3);
		this.c.prop("grave_flowers", 197.4, FEET, 295.0, 0, 1);
		this.c.prop("cushions", 200.6, FEET, 296.9, 0, 2);
		this.c.prop("crate_open", 187.2, FEET, 292.8, 90, 0);
		this.c.prop("rug_long", 194.0, FEET + 0.01, 286.0, 90, 1);
		this.c.prop("rug_long", 194.0, FEET + 0.01, 290.0, 90, 1);
	}

	private boolean within(int x, int y, int z) {
		Keel.Field.Near near = this.field.at(x, y, z);
		return near != null && near.depth() > Keel.CORE;
	}

	private boolean clear(int x, int y, int z) {
		BlockState state = this.c.get(x, y, z);
		return state.isAir() || state.is(Blocks.BARRIER) || OsmaraBlocks.anchor(state);
	}

	/** The highest open cell under the planks, or 0. */
	private int vault(int x, int z) {
		for (int y = FEET + 18; y > FEET + 5; y--) {
			Keel.Field.Near near = this.field.at(x, y, z);

			if (near != null && near.depth() > Keel.THICK + 0.5 && this.clear(x, y, z)) {
				return y;
			}
		}

		return 0;
	}

	// --- The loft over the door -----------------------------------------------------------------------------

	private void loft() {
		BlockState beam = Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();

		for (int z = STERN + 1; z <= STERN + 7; z++) {
			for (int x = 184; x <= 203; x++) {
				Keel.Field.Near near = this.field.at(x, LOFT - 1, z);

				if (near != null && near.depth() > Keel.CORE + 1.0) {
					this.c.set(x, LOFT - 1, z, z == STERN + 7 ? Building.axis(beam, Direction.Axis.X) : OsmaraBlocks.DRIFTWOOD.full());
				}
			}
		}

		for (int x : new int[] {190, 197}) {
			this.c.fill(x, FEET, STERN + 7, x, LOFT - 2, STERN + 7, Blocks.STRIPPED_CRIMSON_STEM);
			this.c.set(x - 1, LOFT - 2, STERN + 7, OsmaraBlocks.DRIFTWOOD.stairs(Direction.EAST, true));
			this.c.set(x + 1, LOFT - 2, STERN + 7, OsmaraBlocks.DRIFTWOOD.stairs(Direction.WEST, true));
		}

		// Up to it: a winding stair in the corner.
		Building.spiral(this.c, 188, FEET, STERN + 4, 1, LOFT, OsmaraBlocks.DRIFTWOOD, beam);

		for (int x = 185; x <= 202; x++) {
			if (this.clear(x, LOFT, STERN + 7)) {
				this.c.set(x, LOFT, STERN + 7, OsmaraBlocks.DRIFTWOOD.fence);
			}
		}

		this.c.prop("names_organ", 194.6, LOFT, STERN + 1.7, 0);
		this.c.prop("stool", 194.6, LOFT, STERN + 3.3, 180, 1);
		this.c.prop("settle", 200.3, LOFT, STERN + 4.6, 90, 3);
		this.c.prop("books_stack", 200.2, LOFT, STERN + 6.1, 30, 1);
		this.c.prop("lute", 199.0, LOFT, STERN + 1.8, -20, 0);
		this.c.prop("music_drum", 190.6, LOFT, STERN + 5.9, 0, 1);
		Building.lamp(this.c, "lamp_floor", 198.4, LOFT, STERN + 6.1, 180, 1);
		Building.lamp(this.c, "lantern_hung", 191.0, LOFT - 2, STERN + 3.5, 0, 0);
		Building.lamp(this.c, "lantern_hung", 197.0, LOFT - 2, STERN + 3.5, 0, 0);
		// Below: a table with new lamps, a book of names, the salt bowl.
		this.c.prop("table_side", 199.4, FEET, STERN + 1.8, 0, 2);
		this.c.prop("books_stack", 199.4, FEET + 0.62, STERN + 1.8, 200, 2);
		this.c.prop("crate_open", 200.2, FEET, STERN + 5.2, 90, 0);
		this.c.prop("bench_wood", 200.4, FEET, STERN + 3.4, 90, 2);
		this.c.prop("coat_rack", 191.6, FEET, STERN + 1.5, 0, 5);
	}

	// --- The altar and the chamber ----------------------------------------------------------------------------

	private void altar() {
		for (int z = 301; z < SCREEN; z++) {
			for (int x = 190; x <= 197; x++) {
				this.c.set(x, FEET, z, z == 301 || x == 190 || x == 197 ? OsmaraBlocks.MASONRY.slab() : Blocks.END_STONE.defaultBlockState());
			}
		}

		this.c.prop("names_altar", 194, FEET + 1, 303.6, 180);
		Building.light(this.c, 194.5, FEET + 4, 302.5, 14);
		Building.lamp(this.c, "candles", 191.6, FEET + 1, 303.8, 180, 0);
		Building.lamp(this.c, "candles", 196.5, FEET + 1, 303.6, 180, 2);
		this.c.prop("grave_flowers", 192.5, FEET + 1, 302.6, 0, 0);
		this.c.prop("shells", 195.8, FEET + 1, 302.6, 0, 1);
	}

	private void chamber() {
		BlockState beam = Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();

		// The screen between nave and chamber, boards on it, higher than the chamber.
		for (int x = 184; x <= 203; x++) {
			for (int y = FEET; y <= FEET + 5; y++) {
				if (!this.within(x, y, SCREEN)) {
					continue;
				}

				if (this.clear(x, y, SCREEN) && y < FEET + 5) {
					this.c.set(x, y, SCREEN, OsmaraBlocks.NAME_WALL);
				} else if (this.clear(x, y, SCREEN)) {
					this.c.set(x, y, SCREEN, Building.axis(beam, Direction.Axis.X));
				}
			}
		}

		for (int z = SCREEN + 1; z <= SCREEN + 8; z++) {
			for (int x = 184; x <= 203; x++) {
				for (int y = FEET + 3; y <= FEET + 4; y++) {
					if (this.clear(x, y, z) && this.within(x, y, z)) {
						this.c.set(x, y, z, OsmaraBlocks.DRIFTWOOD.full());
					}
				}

				// Boards along its walls, so that the room is square to the eye.
				for (int y = FEET; y <= FEET + 2; y++) {
					double d = Math.abs(x + 0.5 - 194.0);

					if (d > this.room[z - STERN] && this.clear(x, y, z) && this.within(x, y, z)) {
						this.c.set(x, y, z, OsmaraBlocks.DRIFTWOOD.full());
					}
				}
			}
		}

		for (int i = 0; i < 6; i++) {
			this.c.prop("names_panel", 188.0 + i * 2.0, FEET + (i > 0 && i < 5 ? 1 : 0), SCREEN - 0.5, 180, 60 + i);
		}

		// The door to it.
		int dx = 199;
		this.c.set(dx, FEET, SCREEN, OsmaraBlocks.DRIFTWOOD.door(Direction.SOUTH, false, true));
		this.c.set(dx, FEET + 1, SCREEN, OsmaraBlocks.DRIFTWOOD.door(Direction.SOUTH, true, true));
		this.c.set(dx, FEET + 2, SCREEN, Building.axis(beam, Direction.Axis.X));
		double z = SCREEN + 1;
		// Her bench under a window in the planks, her bed, a stove; shavings and names everywhere.
		this.c.prop("names_carving", 193.0, FEET, z + 0.55, 0, 0);
		this.c.prop("shelf_tools", 193.0, FEET + 1.2, z + 0.5, 0, 4);
		this.c.prop("stool", 193.0, FEET, z + 1.7, 180, 0);
		this.c.prop("bed_box", 190.3, FEET, z + 3.6, -90, 5);
		Building.lamp(this.c, "stove_small", 197.6, FEET, z + 3.2, 90, 0);
		this.c.prop("table_side", 196.9, FEET, z + 1.9, 0, 1);
		this.c.prop("chair_arm", 195.7, FEET, z + 3.6, 150, 0);
		this.c.prop("kettle", 196.9, FEET + 0.62, z + 1.9, 40, 0);
		this.c.prop("shelf_books", 190.0, FEET + 1.0, z + 0.5, 0, 7);
		this.c.prop("rug_round", 194.4, FEET + 0.01, z + 2.9, 0, 1);
		this.c.prop("names_board", 196.2, FEET + 0.9, z + 0.5, 0, 3);
		this.c.prop("chest", 194.2, FEET, z + 5.0, 180, 2);
		this.c.prop("doll", 194.1, FEET + 0.62, z + 5.0, 170, 3);
		Building.lamp(this.c, "lamp_oil_hung", 194.5, FEET + 2, z + 2.5, 0, 0);
		// On its roof: what has no other place, a bell, more lamps.
		for (int i = 0; i < 9; i++) {
			double a = Math.toRadians(-64 + 16 * i);
			double x = 194 + Math.sin(a) * 6.2;
			double z1 = SCREEN - 1.2 + Math.cos(a) * 3.4;
			this.c.prop("names_lamps", x, FEET + 5.0 + 0.55 * Math.cos(a), z1 + 0.5, (float) (180 - Math.toDegrees(a) * 0.7), 91 + i);
		}

		Building.light(this.c, 191.5, FEET + 6, SCREEN + 1.5, 13);
		Building.light(this.c, 196.5, FEET + 6, SCREEN + 1.5, 13);
		Building.light(this.c, 194.0, FEET + 9, SCREEN + 3.5, 12);
	}

	// --- Below -------------------------------------------------------------------------------------------

	private void crypt() {
		int x0 = 186;
		int x1 = 201;
		int z0 = 282;
		int z1 = 303;
		int y = FEET - 7;
		this.c.fill(x0 - 1, y - 1, z0 - 1, x1 + 1, y + 5, z1 + 1, Canvas.worn(41, 0.25F, OsmaraBlocks.QUAY, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.BARNACLE_STONE));
		this.c.clear(x0, y, z0, x1, y + 4, z1);
		this.c.fill(x0, y - 1, z0, x1, y - 1, z1, Canvas.worn(42, 0.2F, OsmaraBlocks.SHELFSTONE_DARK, OsmaraBlocks.RIPPLE_SAND, OsmaraBlocks.QUAY_BLOCK));

		// Two rows of pillars carry the floor of the nave on low arches.
		for (int x : new int[] {190, 197}) {
			for (int z = z0 + 3; z <= z1 - 3; z += 5) {
				Building.pillar(this.c, x, y, z, 5, OsmaraBlocks.QUAY, false);

				for (Direction d : Direction.Plane.HORIZONTAL) {
					this.c.set(x + d.getStepX(), y + 4, z + d.getStepZ(), OsmaraBlocks.QUAY.stairs(d.getOpposite(), true));
				}
			}

			this.c.fill(x, y + 4, z0, x, y + 4, z0 + 1, OsmaraBlocks.QUAY.topSlab().getBlock());
		}

		// The stair down along the west wall.
		for (int i = 0; i < 7; i++) {
			int z = 302 - i;
			int step = FEET - 1 - i;

			for (int x = 186; x <= 187; x++) {
				this.c.clear(x, step + 1, z, x, Math.min(FEET - 1, step + 4), z);
				this.c.set(x, step, z, OsmaraBlocks.MASONRY.stairs(Direction.SOUTH));
				this.c.fill(x, y, z, x, step - 1, z, OsmaraBlocks.QUAY_BLOCK);
			}

			this.c.fill(188, y, z, 188, FEET - 2, z, i < 4 ? Canvas.state(OsmaraBlocks.QUAY_BLOCK) : AIR);
		}

		for (int z = 298; z <= 302; z++) {
			this.c.set(188, FEET, z, OsmaraBlocks.DRIFTWOOD.fence);
			this.c.set(188, FEET - 1, z, OsmaraBlocks.QUAY.full());
		}

		for (int x = 186; x <= 187; x++) {
			this.c.set(x, FEET, 297, OsmaraBlocks.DRIFTWOOD.fence);
		}

		// The first bows, from the time before the town: each under its own lamp.
		this.c.prop("hull_bow", 194.0, y, 293.0, 0, 0);
		Building.lamp(this.c, "candles", 192.2, y, 296.2, 0, 0);
		Building.lamp(this.c, "candles", 195.9, y, 296.0, 0, 2);
		this.c.prop("grave_flowers", 194.0, y, 296.3, 0, 2);
		this.c.prop("shells", 193.3, y, 297.4, 30, 2);

		for (int i = 0; i < 4; i++) {
			double z = 284.2 + i * 5.0;
			this.c.prop("grave_bow", 200.0, y, z, 90, new int[] {3, 6, 11, 7}[i] + 8 * i);
			this.c.prop("names_board", 201.5, y + 2.4, z + 1.6, 90, i);

			if (i < 2) {
				this.c.prop("grave_bow", 187.6, y, z, -90, new int[] {8, 14}[i] + 40);
				this.c.prop("names_board", 186.5, y + 2.4, z + 1.6, -90, 7 + i);
			}

			Bits.glow(this.c, "grave_lamp", 199.0, y, z + 1.6, 0, i, 10);
		}

		this.c.prop("bone_rib", 189.0, y, 283.0, -20, 1);
		this.c.prop("boat_row_broken", 193.8, y, 286.0, 80, 1);
		this.c.prop("chest", 192.0, y, 283.0, 0, 2);
		this.c.prop("sign_scratch", 196.0, y + 1.1, 282.5, 0, 0);
		Building.lamp(this.c, "candles", 197.0, y, 282.7, 0, 1);
		this.c.mark("find.upper.2", 196.0, y, 283.4, 180);
		this.c.prop("rubble", 199.6, y, 302.4, 0, 3);
		this.c.prop("ladder_leaning", 196.4, y, 303.5, 180, 0);
		Building.lamp(this.c, "lantern_hung", 194.0, y + 4, 300.5, 0, 0);
		Building.lamp(this.c, "lantern_hung", 189.0, y + 4, 293.5, 0, 0);
		Building.lamp(this.c, "lantern_hung", 193.5, y + 4, 288.5, 0, 1);
	}

	// --- Light, names -----------------------------------------------------------------------------------------

	private void lights() {
		for (int z = STERN + 10; z < SCREEN - 1; z += 4) {
			for (int side = -1; side <= 1; side += 2) {
				Building.light(this.c, 194 + side * (this.room[z - STERN] - 0.5), FEET + 5, z, 13);
			}
		}

		Building.light(this.c, 194.5, FEET + 14, 280.5, 7);
	}

	private void names() {
		this.c.mark("names.door", 194.0, FEET, 271.5, 0);
		this.c.mark("names.altar", 194.0, FEET, 299.6, 0);
		this.c.mark("names.wall", 188.2, FEET, 289.0, 90);
		this.c.mark("names.oda", 193.0, FEET, SCREEN + 2.7, 180);
		this.c.mark("names.oda.bed", 190.18, FEET + 0.65, SCREEN + 4.4, 0);
		this.c.mark("names.oda.table.seat", 195.7, FEET, SCREEN + 4.6, 150);
		this.c.mark("names.loft", 194.5, LOFT, STERN + 5.0, 180);
		this.c.mark("names.crypt", 194.0, FEET - 7, 298.6, 180);
		this.c.mark("names.in", 194.0, FEET, 283.0, 0);
		this.c.mark("names.bench.seat", 191.2, FEET, 291.0, 0);
		this.c.mark("names.idle.1", 199.3, FEET, 288.0, -90);
		this.c.mark("names.idle.2", 189.0, FEET, 294.6, 45);
		this.c.mark("travel.names", 194.0, FEET, 268.5, 0);
		// The free place, by itself on the east wall, a lamp on either side.
		double x = 194 + this.room[299 - STERN] - 0.5;
		this.c.prop("names_plaque", x, FEET + 1.0, 300.0, 90, 0);
		this.c.mark("names.new", x - 1.6, FEET, 300.0, -90);
		this.carved("names.carved.jorin", x, 1);
		this.carved("names.carved.tam", x, 2);
		this.carved("names.carved.stroke", x, 4);
		this.c.zone("area.names", 180, 95, 256, 209, 130, 320, false);
		this.c.zone("in.names", 184, FEET - 0.5, 274.6, 204, 123, 315, true);
		this.c.zone("in.names.crypt", 185, FEET - 8, 281, 203, FEET - 1, 304, true);
	}

	/** The free place with something on it, and a small lamp before it. (A prop alone is no change of the land that a client would see at once; the light is.) */
	private void carved(String overlay, double x, int kind) {
		this.c.overlay(overlay, () -> {
			this.c.prop("names_plaque", x - 0.03, FEET + 1.0, 300.0, 90, kind);
			Building.light(this.c, x - 1.0, FEET + 2, 300.0, 10);
		});
	}
}
