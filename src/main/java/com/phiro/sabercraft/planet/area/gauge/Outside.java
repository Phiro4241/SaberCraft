package com.phiro.sabercraft.planet.area.gauge;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/** Phase 34: Gauge 9 from outside: a mast, a roof, a hatch; and the stakes with which one man followed the sea. */
final class Outside {
	static final double MAST_X = 168.5;
	static final double MAST_Z = 639.5;
	/** The stakes: the farther the later. */
	private static final double[][] STAKES = {{160.5, 627.4}, {157.6, 625.4}, {155.2, 623.0}, {152.4, 621.6}, {150.2, 618.8}, {147.6, 617.4}, {145.4, 614.6}, {143.0, 613.4}, {140.8, 610.2}};

	private Outside() {
	}

	/** The feet at a point; what props made solid does not count. */
	static double feet(Canvas c, double x, double z) {
		int xx = (int) Math.floor(x);
		int zz = (int) Math.floor(z);

		for (int y = 56; y > 40; y--) {
			BlockState state = c.get(xx, y, zz);

			if (!state.isAir() && !state.is(Blocks.BARRIER) && !OsmaraBlocks.anchor(state)) {
				return c.ground(x, z, y);
			}
		}

		return c.ground(x, z);
	}

	static void build(Canvas c) {
		shores(c);
		turret(c);
		mast(c);
		roof(c);
		way(c);
		stakes(c);
		station(c);
		plain(c);
	}

	/** Where the sea's edge was when each stake was set: a line of dirt, colour and shells; behind the last one its last puddle, dry. */
	private static void shores(Canvas c) {
		double dx = STAKES[8][0] - STAKES[0][0];
		double dz = STAKES[8][1] - STAKES[0][1];
		double l = Math.hypot(dx, dz);
		dx /= l;
		dz /= l;
		Noise wobble = new Noise(7720);

		for (int x = 127; x < 200; x++) {
			for (int z = 592; z < 680; z++) {
				double px = x + 0.5 - STAKES[0][0];
				double pz = z + 0.5 - STAKES[0][1];
				double along = px * dx + pz * dz + wobble.at(x * 0.05, z * 0.05) * 4.0 + wobble.at(x * 0.19, z * 0.19) * 1.2;
				double side = Math.abs(px * dz - pz * dx);
				double pool = Math.hypot((x + 0.5 - 132.6) / 1.15, z + 0.5 - 604.0) + wobble.at(x * 0.3, z * 0.3) * 0.8;
				int top = c.top(x, z);

				if (top < 49 || top > 54) {
					continue;
				}

				if (pool < 5.6) {
					boolean rim = pool > 4.4;

					if (pool < 4.0) {
						c.set(x, 51, z, Blocks.AIR.defaultBlockState());
						c.clear(x, 52, z, x, 54, z);
						c.set(x, 50, z, (Noise.hash(x, 0, z, 7721) < 0.7F ? OsmaraBlocks.DRIED_MUD : OsmaraBlocks.SHELL_GRIT).state());
					} else {
						c.clear(x, 52, z, x, 54, z);
						c.set(x, 51, z, (rim ? OsmaraBlocks.SALT_ROSE : OsmaraBlocks.SALT_OCHRE).state());
					}

					continue;
				}

				for (int i = 0; i < STAKES.length; i++) {
					double at = (STAKES[i][0] - STAKES[0][0]) * dx + (STAKES[i][1] - STAKES[0][1]) * dz;
					double off = Math.abs(along - at - 0.8);

					if (side < 46 - i * 2 && off < (i == 8 ? 0.5 : 0.75) && Noise.hash(x, i, z, 7722) < 1.35 - side / 40.0) {
						c.set(x, 51, z, (i == 8 ? OsmaraBlocks.SHELL_GRIT : i == 5 ? OsmaraBlocks.SALT_ROSE : OsmaraBlocks.SALT_DIRTY).state());

						if (Noise.hash(x, i, z, 7723) < 0.05F) {
							c.prop(Noise.hash(x, i, z, 7724) < 0.6F ? "shells" : "bones", x + 0.5, feet(c, x + 0.5, z + 0.5), z + 0.5, x * 40, x + z);
						}
					}
				}
			}
		}
	}

	/** The round house over the hatch: plates round the blocks, a cap on top. */
	private static void turret(Canvas c) {
		int g = Station.GROUND;

		for (int x : new int[] {170, 174}) {
			for (int z : new int[] {633, 637}) {
				c.clear(x, g, z, x, g + 3, z);
			}
		}

		c.prop("gauge_turret", 172.5, g + 4, 635.5, -90, 0);
		c.solid(new AABB(171.0, g + 4, 634.0, 174.0, g + 4.7, 637.0));
	}

	private static void mast(Canvas c) {
		double y = feet(c, MAST_X, MAST_Z);

		for (int i = 0; i < 5; i++) {
			c.prop("gauge_mast", MAST_X, y + i * 6, MAST_Z, 0, i);
		}

		c.solid(new AABB(MAST_X - 0.4, y, MAST_Z - 0.4, MAST_X + 0.4, y + 30, MAST_Z + 0.4));
		c.prop("gauge_lamp_top", MAST_X, y + 30, MAST_Z, 0, 0);
		c.prop("gauge_boat", MAST_X - 0.65, y + 22.6, MAST_Z, 90, 0);
		double hx = MAST_X - 0.7;
		double hz = MAST_Z + 0.6;
		c.solid(new AABB(hx - 0.15, y + 31.8, hz - 0.15, hx + 0.15, y + 32.1, hz + 0.15));
		c.mark("spin.wind.9", hx, y + 32.75, hz, 0);
		// Stays down to the salt.
		Building.span(c, "span_cable", MAST_X, y + 23.8, MAST_Z, MAST_X + 13, feet(c, MAST_X + 13, MAST_Z + 9) + 0.2, MAST_Z + 9, 1);
		Building.span(c, "span_cable", MAST_X, y + 23.8, MAST_Z, MAST_X - 12, feet(c, MAST_X - 12, MAST_Z + 11) + 0.2, MAST_Z + 11, 1);
		Building.span(c, "span_cable", MAST_X, y + 23.8, MAST_Z, MAST_X + 3, feet(c, MAST_X + 3, MAST_Z - 17) + 0.2, MAST_Z - 17, 1);
	}

	/** The barrel roof over the rooms, a drift against its weather side. */
	private static void roof(Canvas c) {
		double y = Station.GROUND - 0.2;
		c.prop("gauge_roof", 163.6, y, 632.6, 0, 0);
		c.prop("vent_roof", 160.6, y + 1.7, 632.4, 0, 1);
		c.prop("dish", 166.6, y + 1.7, 632.9, -60, 1);
		c.prop("antenna", 158.4, feet(c, 158.4, 637.2), 637.2, 20, 1);
	}

	/** From where one arrives to the hatch: oars with rags, a rope between them. */
	private static void way(Canvas c) {
		double[][] at = {{188.4, 626.6}, {184.6, 628.4}, {181.8, 631.4}, {179.0, 633.2}, {176.6, 633.4}};

		for (int i = 0; i < at.length; i++) {
			double y = feet(c, at[i][0], at[i][1]);
			c.prop("flats_oar", at[i][0], y, at[i][1], i * 37, i);

			if (i > 0) {
				double before = feet(c, at[i - 1][0], at[i - 1][1]);
				Building.span(c, "span_rope", at[i - 1][0], before + 1.1, at[i - 1][1], at[i][0], y + 1.1, at[i][1], i);
			}
		}

		c.prop("flats_sledge", 178.4, feet(c, 178.4, 638.4), 638.4, 70, 0);
		c.prop("barrel_open", 176.0, feet(c, 176.0, 637.0), 637.0, 0, 0);
	}

	private static void stakes(Canvas c) {
		for (int i = 0; i < STAKES.length; i++) {
			c.prop("gauge_stake", STAKES[i][0], feet(c, STAKES[i][0], STAKES[i][1]), STAKES[i][1], 40, i);
		}

		// The last one: a chair that looks after the sea; the salt has covered everything but its back; stones somebody piled.
		double x = 139.0;
		double z = 609.4;
		c.prop("chair_wood", x, feet(c, x, z) - 0.12, z, 58, 2);
		c.prop("gauge_cup", x + 0.75, feet(c, x + 0.75, z + 0.5), z + 0.5, 0, 1);
		c.prop("cairn_lamp_off", 137.5, feet(c, 137.5, 611.6), 611.6, 60, 4);
		c.prop("oars", 136.9, feet(c, 136.9, 613.3), 613.3, 60, 0);
		c.prop("tuft_flower", 138.4, feet(c, 138.4, 612.6), 612.6, 0, 0);
		c.prop("shells", 138.6, feet(c, 138.6, 611.0), 611.0, 40, 2);
	}

	/** The instruments a bit away. */
	private static void station(Canvas c) {
		double y = feet(c, 200.6, 661.6);
		c.prop("gauge_shelter", 200.6, y, 661.6, 150, 0);
		c.prop("wind_sock", 203.4, feet(c, 203.4, 659.4), 659.4, 20, 2);
		c.prop("tide_gauge", 197.6, feet(c, 197.6, 663.4) - 0.8, 663.4, 10, 1);
		c.prop("crate_metal", 201.9, feet(c, 201.9, 662.8), 662.8, 40, 2);
		c.prop("gauge_paper", 199.4, feet(c, 199.4, 662.4), 662.4, 40, 1);

		for (int i = 0; i < 4; i++) {
			c.prop("railing_rope_4", 197.0 + i * 0.4, feet(c, 197.0 + i * 0.4, 655.0 - i * 4.4), 655.0 - i * 4.4, 84, i);
		}
	}

	/** What lies on the plain round it. */
	private static void plain(Canvas c) {
		String[] things = {"rock_small", "shells", "flats_slabs", "driftwood", "bones", "flats_slabs", "tuft", "flats_crystals", "rock_cluster", "flats_slabs", "crab_pots", "shell_big"};
		int n = 0;

		for (int i = 0; i < 260 && n < 85; i++) {
			double x = 129 + Noise.hash(i, 3, 11, 7711) * 84;
			double z = 593 + Noise.hash(i, 5, 13, 7712) * 88;

			if (x > 155 && x < 182 && z > 620 && z < 646 || Math.hypot(x - 199.5, z - 660.5) < 6 || Math.hypot(x - 139.5, z - 611.5) < 5 || Math.hypot(x - 190.5, z - 624.5) < 4) {
				continue;
			}

			double y = feet(c, x, z);
			BlockState under = c.get((int) Math.floor(x), (int) Math.floor(y) - 1, (int) Math.floor(z));

			if (y < 40 || under.isAir()) {
				continue;
			}

			String id = things[i % things.length];
			c.prop(id, x, id.equals("flats_slabs") ? y - 0.35 : y, z, i * 47, i);
			n++;
		}
	}
}
