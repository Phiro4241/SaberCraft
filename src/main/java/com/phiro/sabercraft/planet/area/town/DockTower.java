package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.DockKit.AIR;
import static com.phiro.sabercraft.planet.area.town.DockKit.WALL;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Phase 34: the two towers of the sea gate: in the north the control tower, the bridge of a ship that was too good for scrap set on the old gate house;
 * in the south the gears of the gate that is stuck, and the bastion with its terrace over the bay.
 */
final class DockTower {
	private static final Paint WHITE = Canvas.worn(41, 0.16F, OsmaraBlocks.HULL_WHITE, OsmaraBlocks.HULL_RUST, OsmaraBlocks.HULL_GREY);
	private static final BlockState GLASS = Blocks.GLASS_PANE.defaultBlockState();

	private DockTower() {
	}

	static void build(Canvas c) {
		north(c);
		bridge(c);
		south(c);
		bastion(c);
	}

	// --- North ---------------------------------------------------------------------------------------

	private static void north(Canvas c) {
		// The foot: down to the sea floor, thicker below.
		for (int x = 338; x <= 351; x++) {
			for (int z = 196; z <= 212; z++) {
				int top = x <= 349 ? 93 : x == 350 ? 74 : 67;

				if (x == 349 && z >= 205) {
					top = 91;
				}

				for (int y = top; y > 50; y--) {
					if (y > 79 || c.open(x, y, z) || x >= 348 && !c.open(x, y, z)) {
						c.set(x, y, z, WALL.at(x, y, z));
					}
				}

				c.clear(x, top + 1, z, x, 126, z);
			}
		}

		c.clear(337, 94, 196, 337, 126, 212);
		c.fill(337, 80, 197, 337, 93, 208, WALL);
		// Corner stones, courses.
		c.walls(338, 86, 196, 349, 86, 212, (x, y, z) -> c.open(x, y, z) ? null : Blocks.CHISELED_NETHER_BRICKS.defaultBlockState());
		c.walls(338, 93, 196, 349, 93, 212, (x, y, z) -> c.open(x, y, z) ? null : OsmaraBlocks.QUAY_BLOCK.state());
		// The slot of the northern leaf, open above.
		c.clear(344, 80, 203, 345, 93, 212);
		// The machine room beside it: winch and gears, a stair winds up to the bridge.
		c.clear(339, 80, 203, 342, 84, 211);
		c.fill(339, 79, 203, 342, 79, 211, DockKit.DECK);
		c.clear(338, 80, 209, 338, 81, 209);
		c.clear(337, 80, 209, 337, 85, 212);
		c.fill(343, 81, 204, 343, 83, 210, (x, y, z) -> z % 2 == 0 ? DockKit.BARS : null);
		c.clear(339, 80, 198, 341, 95, 202);
		Building.spiral(c, 340, 80, 200, 1, 95, OsmaraBlocks.STEEL, OsmaraBlocks.HULL_RUST.state());
		c.clear(339, 80, 202, 341, 81, 202);
		c.fill(339, 79, 198, 341, 79, 202, OsmaraBlocks.DECK_PLATE);
		c.fill(339, 82, 202, 341, 94, 202, WALL);
		// Light falls into the stair.
		for (int y = 84; y <= 92; y += 4) {
			c.set(338, y, 200, GLASS);
			c.set(338, y + 1, 200, GLASS);
		}

		Building.lamp(c, "lamp_cage", 339.5, 82.2, 205.5, -90.0F, 1);
		c.prop("gate_gear", 340.5, 82.0, 211.5, 180.0F, 0);
		c.prop("winch", 341.2, 80, 206.3, 90.0F, 2);
		c.prop("tool_rack", 339.5, 81.4, 207.0, -90.0F, 4);
		c.prop("bucket", 339.5, 80, 209.6, 10.0F, 2);
		c.prop("machine_tall", 342.4, 80, 203.6, 90.0F, 1);
		Building.run(c, "cable", 0, Direction.WEST, new int[] {342, 83, 209}, new int[] {342, 83, 204});
		Building.light(c, 341, 83, 209, 10);
		Building.light(c, 340, 88, 199, 8);
		c.mark("town.dock.gears", 340.5, 80, 208.5, 180);

		// Outside: scale of the water, rings, a lamp over the way in, a sign.
		c.prop("tide_gauge", 337.5, 80, 212.4, 90.0F, 0);
		c.prop("sign_board", 337.5, 84.6, 210.0, 90.0F, 3);
	}

	/** The bridge: 13 wide, its windows look over the dock and out to sea; wings on both sides, a mast, a funnel that never belonged to it. */
	private static void bridge(Canvas c) {
		int y = 95;
		int[] west = {339, 338, 338, 338, 338, 338, 338, 338, 338, 339, 340};
		int[] east = {349, 350, 350, 350, 350, 350, 350, 350, 350, 349, 347};

		// Floor, walls, roof: a rounded front to the south.
		for (int i = 0; i < west.length; i++) {
			int z = 196 + i;

			for (int x = west[i]; x <= east[i]; x++) {
				boolean edge = i == 0 || i == west.length - 1 || x == west[i] || x == east[i] || x < west[i + 1] || x > east[i + 1] || x < west[i - 1] || x > east[i - 1];
				c.set(x, y - 1, z, DockKit.DECK.at(x, y - 1, z));
				c.clear(x, y, z, x, y + 3, z);
				c.set(x, y + 4, z, edge ? OsmaraBlocks.HULL_GREY.state() : WHITE.at(x, y + 4, z));

				if (edge) {
					c.set(x, y, z, WHITE.at(x, y, z));
					c.set(x, y + 3, z, WHITE.at(x, y + 3, z));
					boolean post = (x + z) % 4 == 0 || i == 0 && x % 3 != 0;
					c.set(x, y + 1, z, post ? WHITE.at(x, y + 1, z) : GLASS);
					c.set(x, y + 2, z, post ? OsmaraBlocks.HULL_TEAL.state() : GLASS);
				}

				// Below it hangs on brackets where it stands out.
				if (x > 349 || z > 212) {
					c.set(x, y - 2, z, OsmaraBlocks.STEEL.stairs(Direction.WEST, true));
				}
			}
		}

		// The eaves.
		for (int x = 338; x <= 351; x++) {
			for (int z = 196; z <= 208; z++) {
				if (c.isAir(x, y + 4, z) && (!c.isAir(x - 1, y + 4, z) || !c.isAir(x + 1, y + 4, z) || !c.isAir(x, y + 4, z - 1)) && c.isAir(x, y + 3, z)) {
					c.set(x, y + 4, z, OsmaraBlocks.STEEL.slab());
				}
			}
		}

		// The balcony round the front, over the gate, down to the edge of the tower.
		for (int x = 338; x <= 349; x++) {
			for (int z = 205; z <= 212; z++) {
				if (c.isAir(x, y, z) || z > 206) {
					boolean slot = (x == 344 || x == 345) && z >= 207;
					c.set(x, y - 1, z, slot ? OsmaraBlocks.GRATING.state() : DockKit.DECK.at(x, y - 1, z));
					c.clear(x, y, z, x, y + 3, z);
				}
			}
		}

		c.clear(338, y - 1, 212, 349, y + 3, 212);
		c.fill(338, y - 1, 211, 349, y - 1, 211, OsmaraBlocks.HULL_YELLOW);
		// The slot stays open for the leaf's top.
		// Doors: to the balcony, to the wing in the west.
		Building.Style s = Building.Style.hull(OsmaraBlocks.HULL_WHITE, 43);
		Building.door(c, Building.Door.PLAIN, 338, y, 203, Direction.WEST, s, 2);
		Building.door(c, Building.Door.PLAIN, 343, y, 206, Direction.SOUTH, s, 2);
		// The wing: hangs out over the rock, a way leads up from it to the hill.
		c.fill(334, y - 1, 201, 337, y - 1, 205, DockKit.DECK);
		c.clear(334, y, 200, 337, y + 5, 206);
		c.fill(336, y - 2, 201, 337, y - 2, 205, (x, yy, z) -> c.open(x, yy, z) ? OsmaraBlocks.STEEL.stairs(Direction.EAST, true) : null);

		// Roof: mast, dish, lamps, the funnel, a gull's nest behind it.
		int r = y + 5;
		c.prop("mast_rigging", 344.5, r, 201.5, 90.0F, 2);
		c.prop("dish", 347.5, r, 199.0, -40.0F, 0);
		c.prop("antenna", 341.5, r, 198.5, 20.0F, 1);
		c.cylinder(341.5, r, 203.0, 1.3, r + 2, (x, yy, z) -> (yy == r + 1 ? OsmaraBlocks.HULL_TEAL : OsmaraBlocks.HULL_RUST).state());
		c.set(341, r + 3, 202, OsmaraBlocks.QUAY.wall);
		c.prop("wind_sock", 348.5, r, 203.5, -60.0F, 1);
		DockKit.line(c, "span_wire", 344.5, r + 7.0, 201.5, 338.5, r + 0.2, 197.5);
		DockKit.line(c, "span_wire", 344.5, r + 7.0, 201.5, 349.5, r + 0.2, 205.0);
		c.prop("porthole_lit", 351.5, y + 0.2, 199.5, -90.0F, 0);
		c.prop("lifebuoy", 351.5, y + 0.1, 202.5, -90.0F, 0);

		// Inside: whoever stands here talks the ships in.
		c.prop("console", 343.4, y, 204.9, 180.0F, 0);
		c.prop("console", 346.6, y, 204.7, 200.0F, 2);
		c.prop("dock_wheel", 344.9, y, 203.0, 0.0F, 0);
		c.prop("engine_telegraph", 346.4, y, 202.6, 0.0F, 0);
		c.prop("machine_tall", 349.3, y, 198.0, 90.0F, 0);
		c.prop("machine_tall", 349.3, y, 199.1, 90.0F, 1);
		c.prop("holo_table", 346.6, y, 199.8, 0.0F, 1);
		c.prop("chair_arm", 343.2, y, 201.4, 15.0F, 1);
		c.prop("map_wall", 345.5, y + 1.1, 197.5, 0.0F, 1);
		c.prop("desk_papers", 343.2, y, 197.6, 0.0F, 1);
		c.prop("table_side", 349.2, y, 203.4, 0.0F, 3);
		c.prop("kettle", 349.2, y + 0.6, 203.4, 40.0F, 2);
		c.prop("radio", 342.7, y + 0.78, 197.5, 10.0F, 1);
		c.prop("coat_rack", 339.5, y, 205.0, -90.0F, 3);
		c.prop("kelp_pot", 349.2, y, 204.5, 0.0F, 1);
		c.prop("photos", 348.0, y + 1.2, 197.5, 0.0F, 2);
		c.prop("rug_round", 345.0, y + 0.01, 201.4, 0.0F, 1);
		Building.lamp(c, "lamp_oil_hung", 344.5, y + 3, 201.5, 0.0F, 0);
		Building.light(c, 348, y + 2, 200, 12);
		Building.light(c, 341, y + 2, 204, 12);
		Building.light(c, 347, y + 2, 205, 12);
		Building.railing(c, OsmaraBlocks.STEEL.slab(), 1.0, new int[] {339, y, 199}, new int[] {339, y, 200});
		c.mark("town.dock.control", 344.5, y, 201.9, 0);
		c.mark("town.dock.control.chair.seat", 343.18, y, 201.49, 15);
		c.mark("town.dock.balcony", 342.5, y, 209.5, 0);
		c.zone("in.dock.control", 338, y - 1, 196, 351, y + 4, 207, true);
	}

	// --- South ---------------------------------------------------------------------------------------

	private static void south(Canvas c) {
		// The gear house over the slot of the leaf that is stuck.
		c.fill(341, 80, 237, 348, 93, 246, (x, y, z) -> x == 341 || x == 348 || z == 237 || z == 246 || y == 93 ? WALL.at(x, y, z) : AIR);
		c.fill(341, 80, 237, 348, 84, 246, (x, y, z) -> x < 343 || x > 346 ? WALL.at(x, y, z) : null);
		c.fill(342, 85, 238, 347, 85, 245, (x, y, z) -> x == 344 || x == 345 ? null : DockKit.DECK.at(x, y, z));
		// Its slot, to the north and through.
		c.clear(343, 80, 237, 346, 92, 237);
		c.fill(343, 80, 237, 343, 92, 237, WALL);
		c.fill(346, 92, 237, 346, 93, 237, WALL);
		c.fill(341, 92, 237, 348, 92, 237, OsmaraBlocks.HULL_RUST);
		c.fill(349, 58, 240, 349, 74, 243, (x, y, z) -> c.open(x, y, z) ? WALL.at(x, y, z) : null);
		DockBasin.gates(c, false);
		// Courses, a roof of sea-green tiles with a hole where the counterweight went through.
		c.walls(341, 86, 237, 348, 86, 246, (x, y, z) -> c.open(x, y, z) ? null : Blocks.CHISELED_NETHER_BRICKS.defaultBlockState());
		Building.Style s = Building.Style.stone(OsmaraBlocks.ROOF_SEA, 45);
		Building.hip(c, 341, 94, 237, 348, 246, s.gable().over(1).holes(0.12));
		Building.door(c, Building.Door.ARCH, 341, 86, 243, Direction.WEST, s, 1);
		Building.window(c, Building.Window.TALL, 348, 87, 241, Direction.EAST, s, 2);
		Building.window(c, Building.Window.ROUND, 345, 88, 246, Direction.SOUTH, s, 2);
		// The gears: teeth in teeth, one out of its bearing.
		c.prop("gate_gear", 342.5, 88.4, 239.6, -90.0F, 0);
		c.prop("gate_gear", 342.5, 88.9, 242.0, -90.0F, 1);
		c.prop("gate_gear", 347.4, 87.35, 243.6, 78.0F, 2);
		c.prop("chain_hung", 346.5, 92, 239.5, 0.0F, 3);
		c.prop("winch", 347.2, 86, 239.2, -90.0F, 1);
		c.prop("crate_open", 342.7, 86, 245.2, 30.0F, 2);
		c.prop("bucket", 347.3, 86, 245.3, 0.0F, 2);
		Building.lamp(c, "lamp_cage", 342.5, 88.2, 244.9, -90.0F, 2);
		c.prop("poster", 346.6, 87.1, 245.5, 180.0F, 4);
		c.prop("gate_gear", 340.5, 89.6, 240.2, 90.0F, 0);
		c.prop("gate_gear", 349.5, 80.0, 243.0, -90.0F, 1);
		c.mark("town.dock.gearhouse", 343.6, 86, 243.5, 170);
		Building.light(c, 345, 89, 240, 10);
		Building.weather(c, 341, 80, 237, 348, 93, 246, 0.3, 12);
	}

	/** The terrace behind it: benches, a bell for the fog, a glass on a stand; one sees who comes from the sea, and the lamp. */
	private static void bastion(Canvas c) {
		DockKit.level(c, 326, 243, 340, 250, 85, 100, DockKit.PROMENADE, WALL);
		DockKit.level(c, 341, 247, 347, 250, 85, 100, DockKit.PROMENADE, WALL);
		c.clear(348, 86, 237, 351, 100, 250);
		c.fill(326, 85, 250, 348, 85, 250, DockKit.COPING);
		// An outer walk hangs on the sea side of the gear house.
		c.fill(349, 85, 238, 350, 85, 250, (x, y, z) -> Noise.hash(x, y, z, 7) < 0.12F ? OsmaraBlocks.HULL_RUST.state() : OsmaraBlocks.GRATING.state());
		c.fill(348, 85, 247, 348, 85, 249, DockKit.DECK);

		for (int z = 239; z <= 249; z += 5) {
			c.set(349, 84, z, OsmaraBlocks.STEEL.stairs(Direction.WEST, true));
			c.set(349, 83, z, OsmaraBlocks.STEEL.full());
			c.set(350, 84, z, OsmaraBlocks.STEEL.topSlab());
		}

		c.prop("tide_bell_large", 338.2, 86, 247.4, 180.0F, 1);
		c.prop("bench_iron", 330.6, 86, 249.0, 0.0F, 0);
		c.prop("bench_iron", 334.0, 86, 249.1, 0.0F, 2);
		c.prop("dock_telescope", 345.6, 86, 248.6, -50.0F, 0);
		c.prop("fog_horn", 347.2, 86, 249.0, -60.0F, 2);
		c.prop("planter", 328.2, 86, 249.2, 0.0F, 2);
		c.prop("flag_pole", 341.0, 86, 249.2, -80.0F, 0);
		c.prop("anchor", 327.4, 86, 246.6, 100.0F, 1);
		c.prop("crate_metal", 340.4, 86, 245.0, 85.0F, 1);
		c.prop("lifebuoy", 340.5, 87.0, 244.5, 90.0F, 0);
		c.prop("chair_wood", 349.9, 86, 246.4, -90.0F, 2);
		c.prop("bucket", 349.4, 86, 247.6, 0.0F, 1);
		DockKit.rail(c, "railing", 350.9, 238, 350.9, 250, 86, 4, 48);
		c.mark("town.bastion", 343.4, 86, 248.4, -60);
		c.mark("town.bastion.seat", 334.0, 86, 249.1, 0);
		c.mark("town.bastion.walk", 349.1, 86, 242.1, -90);
		// A parapet with gaps where one leans.
		c.fill(327, 86, 250, 348, 86, 250, (x, y, z) -> x % 6 == 3 || x % 6 == 4 ? AIR : (x % 6 == 0 ? OsmaraBlocks.QUAY.full() : OsmaraBlocks.QUAY.wall.defaultBlockState()));
	}
}
