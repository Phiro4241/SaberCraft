package com.phiro.sabercraft.planet.area.town;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: every lamp outdoors in this half of the town in one table: what lights them at night and what {@code town.lamps.out} puts out. */
final class DockLamps {
	/** A lamp: its prop, where its foot stands (y -1: on the ground), its mark {@code town.lamp.<number>} beside it (0: none). */
	private record Lamp(String id, double x, double y, double z, float yaw, int variant, int number) {
	}

	private static final Lamp[] ALL = {
			// The dock.
			new Lamp("floodlight", 302.7, 83, 211.0, -60, 1, 0), new Lamp("floodlight", 332.5, 86, 244.6, 165, 0, 0), new Lamp("landing_post", 305.6, 83, 214.5, 0, 0, 0),
			new Lamp("landing_post", 305.6, 83, 221.5, 0, 0, 0), new Lamp("lamp_cage", 329.5, 81.4, 239.5, 180, 2, 0), new Lamp("lamp_wall", 337.5, 83.0, 210.5, 90, 0, 0),
			new Lamp("landing_post", 305.8, 104, 200.4, 0, 2, 0), new Lamp("landing_post", 305.8, 104, 207.4, 0, 2, 0), new Lamp("lamp_crook", 335.4, 95, 205.4, 180, 1, 0),
			new Lamp("lantern", 293.5, -1, 222.5, 0, 1, 0), new Lamp("lamp_street", 303.4, 104, 205.3, 0, 3, 0),
			// The gate and the street behind the dock.
			new Lamp("lamp_wall", 291.5, 88.2, 234.5, 90, 1, 0), new Lamp("lamp_wall", 291.5, 88.2, 242.5, 90, 0, 0), new Lamp("lantern_hung", 295.5, 89, 238.5, 0, 0, 0),
			new Lamp("lamp_double", 300.4, 86, 232.4, 90, 2, 0), new Lamp("lamp_wall", 308.5, 88.6, 249.5, 180, 1, 0), new Lamp("lamp_wall", 316.5, 88.4, 257.6, -90, 0, 0),
			// The quay.
			new Lamp("lamp_street", 325.0, 86, 260.6, 0, 0, 7), new Lamp("lamp_street", 325.0, 86, 269.0, 90, 1, 8), new Lamp("lamp_street", 313.8, 86, 274.4, 180, 2, 9),
			new Lamp("lamp_street", 330.0, 86, 284.6, 270, 3, 10), new Lamp("lamp_street", 329.9, 86, 298.0, 0, 4, 11), new Lamp("lamp_street", 319.0, 86, 248.4, 90, 5, 12),
			new Lamp("lamp_wall", 321.1, 87.9, 259.5, 0, 0, 0), new Lamp("lamp_cage", 327.5, 82.0, 268.5, -90, 3, 0),
			new Lamp("lamp_cage", 322.5, 83.0, 276.5, 0, 1, 0), new Lamp("lamp_cage", 330.5, 80.0, 282.5, 90, 2, 0), new Lamp("lamp_street", 344.6, -1, 274.4, 0, 4, 0),
			new Lamp("lamp_cage", 331.5, 88.4, 285.5, 90, 1, 0), new Lamp("lamp_cage", 338.5, 69.2, 285.5, -90, 0, 0),
			// The two lights of the harbour's mouth, the crane's tip, the walls towards the sea.
			new Lamp("landing_post", 345.0, 91, 214.4, 0, 2, 0), new Lamp("landing_post", 345.0, 91.5, 230.6, 0, 1, 0), new Lamp("lamp_cage", 350.5, 83.0, 208.5, -90, 1, 0),
			new Lamp("landing_post", 349.5, 88, 239.5, -90, 2, 0), new Lamp("lamp_cage", 338.5, 83.0, 251.5, 0, 0, 0), new Lamp("lantern_hung", 334.8, 92, 288.0, 0, 0, 0),
			new Lamp("lamp_crook", 332.3, 86, 249.3, 90, 0, 0), new Lamp("lantern", 340.5, 86.6, 267.5, 0, 2, 0), new Lamp("lamp_cage", 326.5, 88.6, 249.5, 180, 3, 0),
			new Lamp("lamp_crook", 313.4, 86, 302.4, 90, 2, 0), new Lamp("lamp_crook", 328.4, 97, 314.6, 180, 1, 0)};

	/** Where the two masts' light falls: on the pad and before the hall. */
	private static final int[][] POOLS = {{318, 83, 219}, {331, 83, 219}, {318, 83, 230}, {331, 83, 230}, {324, 83, 213}, {310, 83, 226}, {339, 83, 225}};

	private DockLamps() {
	}

	static void build(Canvas c) {
		for (Lamp lamp : ALL) {
			double y = lamp.y < 0 ? c.ground(lamp.x, lamp.z) : lamp.y;
			Building.lamp(c, lamp.id, lamp.x, y, lamp.z, lamp.yaw, lamp.variant);

			if (lamp.number > 0) {
				c.mark("town.lamp." + lamp.number, lamp.x - 1.0, y, lamp.z, -90);
			}
		}

		for (int[] at : POOLS) {
			Building.light(c, at[0], at[1], at[2], 13);
		}
	}

	/** In an overlay: all dark, their glass dead. */
	static void out(Canvas c) {
		for (int[] at : POOLS) {
			if (c.get(at[0], at[1], at[2]).is(Blocks.LIGHT)) {
				c.set(at[0], at[1], at[2], DockKit.NOTHING);
			}
		}

		for (Lamp lamp : ALL) {
			int x = (int) Math.floor(lamp.x);
			int z = (int) Math.floor(lamp.z);
			double y = lamp.y < 0 ? c.ground(lamp.x, lamp.z) : lamp.y;
			int foot = (int) Math.floor(y + 0.001);

			// Their light.
			for (int i = -1; i <= 1; i++) {
				for (int j = -1; j <= 1; j++) {
					for (int k = 0; k <= 7; k++) {
						BlockState state = c.get(x + i, foot + k, z + j);

						if (state.is(Blocks.LIGHT)) {
							c.set(x + i, foot + k, z + j, DockKit.NOTHING);
						}
					}
				}
			}

			// The cell it hangs on, then its dead twin on the next one.
			boolean small = lamp.id.equals("lamp_wall") || lamp.id.equals("lamp_cage") || lamp.id.startsWith("lantern");
			c.unhang(new BlockPos(x, foot, z), prop -> prop.type().id.equals(lamp.id));

			if (small) {
				c.unhang(new BlockPos(x, foot + 1, z), prop -> prop.type().id.equals(lamp.id));
			}

			c.prop(lamp.id + "_off", lamp.x, y, lamp.z, lamp.yaw, lamp.variant);
		}
	}
}
