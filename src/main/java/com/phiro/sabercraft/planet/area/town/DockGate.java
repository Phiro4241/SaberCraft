package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.DockKit.AIR;
import static com.phiro.sabercraft.planet.area.town.DockKit.STONE;
import static com.phiro.sabercraft.planet.area.town.DockKit.against;
import static com.phiro.sabercraft.planet.area.town.DockKit.wall;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/**
 * Phase 34: the dock gate towards the town: a vaulted passage 5 wide at z 236..240, over it the rooms where the harbour guard slept; the Empire has taken the office
 * beside it. Everything Imperial can go again ({@link DockChanges#checkpointGone}).
 */
final class DockGate {
	private DockGate() {
	}

	static void build(Canvas c) {
		house(c);
		office(c);
		store(c);
		upstairs(c);
		walls(c);
		checkpoint(c);
	}

	private static void house(Canvas c) {
		DockKit.level(c, 292, 222, 301, 248, 85, 110, DockKit.PROMENADE, STONE);
		c.fill(292, 80, 230, 297, 84, 246, STONE);
		c.fill(292, 86, 230, 297, 90, 246, STONE);
		c.fill(292, 85, 231, 297, 85, 246, (x, y, z) -> z >= 236 && z <= 240 ? null : STONE.at(x, y, z));
		c.clear(293, 86, 231, 296, 89, 234);
		c.clear(293, 86, 242, 296, 89, 245);
		c.fill(293, 85, 231, 296, 85, 234, OsmaraBlocks.IMP_FLOOR);
		c.fill(293, 85, 242, 296, 85, 245, OsmaraBlocks.QUAY);
		Building.arch(c, 292, 86, 238, Direction.WEST, 5, 5, 6, OsmaraBlocks.QUAY);
		// What is left of a portcullis.
		c.fill(294, 89, 236, 294, 90, 240, (x, y, z) -> c.isAir(x, y, z) && !(z == 239 && y == 89) ? DockKit.BARS : null);

		// Pilasters left and right.
		for (int x : new int[] {291, 298}) {
			for (int z : new int[] {235, 241}) {
				if (x >= 292) {
					c.fill(x, 86, z, x, 89, z, OsmaraBlocks.QUAY);
					c.set(x, 90, z, OsmaraBlocks.QUAY.stairs(Direction.WEST, true));
					c.set(x, 86, z, OsmaraBlocks.QUAY.full());
				}
			}
		}

		// The storey above, plastered.
		Building.Style s = Building.Style.plaster(OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.ROOF_CLAY, 71);
		c.walls(292, 91, 230, 297, 91, 246, Building.axis(Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState(), Direction.Axis.Z));
		int y = Building.storey(c, 292, 92, 230, 297, 246, s, 3);
		Building.brackets(c, 298, 92, 231, 298, 245, Direction.EAST, OsmaraBlocks.DRIFTWOOD);
		c.fill(298, 91, 231, 298, 91, 245, (x, yy, z) -> z % 3 == 0 ? OsmaraBlocks.DRIFTWOOD.stairs(Direction.WEST, true) : AIR);
		Building.hip(c, 292, y, 230, 297, 246, s.gable().over(1).holes(0.05));

		for (int z : new int[] {232, 235, 241, 244}) {
			Building.window(c, Building.Window.SHUTTERED, 297, 93, z, Direction.EAST, s, z);
			Building.window(c, Building.Window.SHUTTERED, 292, 93, z, Direction.WEST, s, z + 3);
		}

		Building.window(c, Building.Window.ROUND, 297, 92, 238, Direction.EAST, s, 4);
		Building.window(c, Building.Window.SMALL, 294, 93, 230, Direction.NORTH, s, 5);
		Building.window(c, Building.Window.BARRED, 292, 88, 244, Direction.WEST, s, 6);
		Building.chimney(c, 295, 95, 245, 5, s, 6);
		c.prop("dock_letters", 291.5, 91.1, 238.5, 90.0F, 0);
		Building.weather(c, 292, 86, 230, 297, 95, 246, 0.25, 71);
	}

	private static void office(Canvas c) {
		int y = 86;
		c.walls(293, y, 231, 296, y + 3, 234, (x, yy, z) -> null);
		// Their plates stand before the old wall outside, their lamps hang inside.
		c.fill(297, y, 230, 297, y + 3, 234, (x, yy, z) -> yy == y + 3 ? OsmaraBlocks.IMP_STRIP.state() : yy == y ? OsmaraBlocks.IMP_PANEL_DARK.state() : OsmaraBlocks.IMP_PANEL.state());
		c.fill(297, y + 1, 232, 297, y + 2, 233, Blocks.GLASS_PANE);
		c.set(294, y + 4, 232, OsmaraBlocks.IMP_LIGHT);
		c.set(295, y, 235, AIR);
		c.set(295, y + 1, 235, AIR);
		c.set(294, y + 1, 235, Blocks.GLASS_PANE);
		c.set(295, y + 2, 235, OsmaraBlocks.IMP_PANEL_DARK);
		Building.light(c, 294, y + 2, 232, 14);
		against(c, "desk_papers", 293, y, 232, Direction.EAST, 0.4, 1);
		against(c, "console", 294, y, 231, Direction.SOUTH, 0.0, 1);
		against(c, "machine_tall", 296, y, 231, Direction.SOUTH, 0.0, 2);
		wall(c, "poster", 293, y + 1.1, 234, Direction.EAST, 0);
		wall(c, "map_wall", 293, y + 1.3, 232, Direction.EAST, 0);
		c.prop("crate_imperial", 296.4, y, 233.0, 90.0F, 1);
		c.prop("cups", 293.45, y + 0.78, 232.45, 0.0F, 2);
		c.prop("toy_boat", 293.4, y + 0.78, 233.2, 100.0F, 5);
		c.mark("town.checkpoint.desk", 294.7, y, 232.9, 90);
		c.zone("in.checkpoint", 293, y - 1, 231, 297, y + 4, 235, true);
	}

	/** South of the passage: what the dock's people had to leave here. */
	private static void store(Canvas c) {
		int y = 86;
		Building.Style s = Building.Style.stone(OsmaraBlocks.ROOF_CLAY, 72);
		Building.door(c, Building.Door.PLAIN, 295, y, 241, Direction.NORTH, s, 2);
		c.fill(293, y, 245, 293, 91, 245, Canvas.facing(Blocks.LADDER, Direction.EAST));
		against(c, "chest", 296, y, 245, Direction.WEST, 0.0, 1);
		// (Locked: what is in there is wanted once.)
		against(c, "fort_locker", 293, y, 243, Direction.EAST, -0.2, 1);
		c.prop("lute", 296.5, y, 243.6, 90.0F, 0);
		c.prop("fish_crate", 296.44, y, 242.52, 4.0F, 3);
		// (In the corner: people come and go through here, and up the ladder.)
		c.prop("net_heap", 295.25, y, 245.25, 90.0F, 2);
		c.prop("accordion", 296.5, y + 0.32, 242.52, 30.0F, 1);
		wall(c, "notices", 296, y + 1.3, 244, Direction.WEST, 3);
		Building.lamp(c, "lamp_cage", 294.5, y + 1.8, 245.5, 180.0F, 3);
		c.mark("town.checkpoint.store", 295.4, y, 243.0, 180);
		c.mark("town.checkpoint.locker", 294.6, y, 243.2, 90);
		c.zone("in.dock.gate", 293, y - 1, 242, 297, y + 10, 246, true);
	}

	private static void upstairs(Canvas c) {
		int y = 92;
		c.set(293, 91, 245, Canvas.facing(Blocks.LADDER, Direction.EAST));
		Building.railing(c, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState(), 0.0, new int[] {294, y, 244}, new int[] {294, y, 245});
		c.prop("bed_bunk", 293.7, y, 232.2, 0.0F, 7);
		c.prop("bed_bunk", 295.5, y, 232.2, 0.0F, 9);
		c.prop("chest", 296.4, y, 234.2, 90.0F, 0);
		Building.lamp(c, "stove_small", 296.3, y, 236.2, 90.0F, 0);
		c.prop("table_plank", 294.6, y, 239.0, 90.0F, 1);
		c.prop("cups", 294.5, y + 0.76, 238.6, 0.0F, 0);
		c.prop("plates", 294.7, y + 0.76, 239.4, 0.0F, 1);
		c.prop("stool", 293.8, y, 239.2, 0.0F, 0);
		c.prop("chair_wood", 295.6, y, 238.8, 90.0F, 2);
		c.prop("rug_long", 294.6, y + 0.01, 236.4, 90.0F, 1);
		wall(c, "coat_rack", 293, y, 242, Direction.EAST, 4);
		c.prop("books_stack", 296.4, y, 243.4, 0.0F, 1);
		c.prop("lifebuoy", 296.5, y + 0.6, 242.5, 90.0F, 1);
		wall(c, "picture", 294, y + 1.0, 245, Direction.NORTH, 3);
		c.prop("dock_telescope", 296.2, y, 239.9, -90.0F, 1);
		Building.lamp(c, "lamp_oil_hung", 294.5, y + 2, 238.5, 0.0F, 1);
		Building.light(c, 295, y + 1, 243, 7);
		c.mark("town.dock.gateroom", 295.4, y, 240.6, 0);
	}

	private static void walls(Canvas c) {
		// From the steps of the north road to the house.
		c.fill(292, 80, 222, 292, 88, 229, STONE);
		c.fill(292, 89, 222, 292, 89, 229, (x, y, z) -> z % 3 == 0 ? null : OsmaraBlocks.QUAY.slab());
		// Along the street behind the dock.
		c.fill(292, 80, 247, 292, 88, 249, STONE);
		c.fill(292, 80, 249, 305, 88, 249, STONE);
		c.fill(292, 89, 249, 305, 89, 249, (x, y, z) -> x % 4 == 1 ? OsmaraBlocks.QUAY.full() : OsmaraBlocks.QUAY.slab());

		for (int x = 296; x <= 304; x += 4) {
			c.fill(x, 86, 248, x, 87, 248, OsmaraBlocks.QUAY);
			c.set(x, 88, 248, OsmaraBlocks.QUAY.stairs(Direction.SOUTH));
		}

		c.prop("vines_wall", 298.5, 88, 248.5, 180.0F, 2);
		c.prop("vines_wall", 302.5, 88, 248.5, 180.0F, 5);
		c.prop("notices", 294.5, 87.2, 248.5, 180.0F, 7);
		c.prop("bench_iron", 302.4, 86, 247.9, 180.0F, 1);
		c.prop("crate_stack", 299.0, 86, 247.9, 170.0F, 0);
		c.prop("barrel", 297.5, 86, 248.2, 0.0F, 1);
		c.prop("cargo_pallet", 299.4, 86, 226.0, 10.0F, 0);
		c.prop("cargo_pallet", 298.0, 86, 224.2, 80.0F, 2);
		c.prop("handcart", 300.0, 86, 243.8, 200.0F, 2);
		c.prop("sign_post", 300.2, 86, 233.6, -30.0F, 1);
		c.prop("vines_wall", 293.5, 88, 225.5, -90.0F, 1);
		c.prop("poster", 293.5, 87.0, 227.5, -90.0F, 1);
		c.prop("poster", 293.5, 87.2, 228.4, -90.0F, 5);
		c.prop("bench_wood", 293.9, 86, 224.4, -90.0F, 0);
		c.mark("town.dock.gate", 299.5, 86, 238.5, -90);
		c.mark("town.idle.14", 299.8, 86, 229.6, -90);
	}

	private static void checkpoint(Canvas c) {
		int y = 86;
		c.prop("checkpoint_scanner", 295.5, y, 238.5, 90.0F, 0);
		c.prop("checkpoint_barrier_up", 299.6, y, 238.5, -90.0F, 0);
		c.prop("checkpoint_sign", 298.5, y + 1.3, 242.5, -90.0F, 0);
		c.prop("checkpoint_sign", 291.5, y + 1.3, 233.5, 90.0F, 1);
		c.prop("crate_imperial", 299.2, y, 242.4, 12.0F, 0);
		c.prop("crate_imperial", 299.0, y + 0.9, 242.5, -8.0F, 2);
		c.prop("banner", 298.5, y + 7.6, 241.5, -90.0F, 14);
		c.mark("town.checkpoint", 300.6, y, 237.6, 90);
		c.mark("town.checkpoint.guard1", 299.4, y, 235.2, -90);
		c.mark("town.checkpoint.guard2", 300.8, y, 241.6, -120);
	}
}
