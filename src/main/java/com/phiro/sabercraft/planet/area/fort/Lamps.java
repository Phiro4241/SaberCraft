package com.phiro.sabercraft.planet.area.fort;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;

/** Phase 34: the Empire's lamps of one place: it remembers where they hang, so that an overlay can put them all out or make the alarm lamps shine. */
public final class Lamps {
	/** Where its prop really stands, its twin takes exactly that place; and the cell it hangs on. */
	private record Lamp(String id, double x, double y, double z, float yaw, int variant, BlockPos cell, int lx, int ly, int lz, int level) {
	}

	private final Canvas c;
	private final List<Lamp> cold = new ArrayList<>();
	private final List<Lamp> alarm = new ArrayList<>();

	public Lamps(Canvas c) {
		this.c = c;
	}

	/** A lamp whose light falls {@code ahead} cells before it and {@code down} under it. {@code id} has a dead twin {@code id_off}. */
	public void hang(String id, double x, double y, double z, double yaw, double ahead, double down, int level) {
		this.hang(id, 0, x, y, z, yaw, ahead, down, level);
	}

	public void hang(String id, int variant, double x, double y, double z, double yaw, double ahead, double down, int level) {
		double a = Math.toRadians(yaw);
		Lamp lamp = this.lamp(id, id, x, y, z, (float) yaw, variant, (int) Math.floor(x - Math.sin(a) * ahead), (int) Math.floor(y - down), (int) Math.floor(z + Math.cos(a) * ahead), level);
		Works.light(this.c, lamp.lx, lamp.ly, lamp.lz, level);
		this.cold.add(lamp);
	}

	private Lamp lamp(String prop, String id, double x, double y, double z, float yaw, int variant, int lx, int ly, int lz, int level) {
		if (!this.c.prop(prop, x, y, z, yaw, variant)) {
			return new Lamp(id, x, y, z, yaw, variant, BlockPos.containing(x, y + 0.001, z), lx, ly, lz, level);
		}

		OsmaraMap.Prop placed = this.c.placed();
		return new Lamp(id, placed.x(), placed.y(), placed.z(), yaw, variant, BlockPos.of(placed.cell()), lx, ly, lz, level);
	}

	/** Light without a lamp of its own: it goes out with the others. */
	public void field(int x, int y, int z, int level) {
		if (this.c.isAir(x, y, z)) {
			Works.light(this.c, x, y, z, level);
			this.cold.add(new Lamp("", x + 0.5, y, z + 0.5, 0.0F, 0, new BlockPos(x, y, z), x, y, z, level));
		}
	}

	public void spot(double x, double y, double z, double yaw, int level) {
		this.hang("fort_spot", x, y, z, yaw, 1.6, 0.6, level);
	}

	public void tube(double x, double y, double z, double yaw, int level) {
		this.hang("fort_tube", x, y, z, yaw, 1.0, 0.0, level);
	}

	public void search(double x, double y, double z, double yaw, int level) {
		this.hang("fort_searchlight", x, y, z, yaw, 2.0, -1.0, level);
	}

	/** An alarm lamp: dead until {@link #ring}. */
	public void alarm(double x, double y, double z, double yaw) {
		double a = Math.toRadians(yaw);
		this.alarm.add(this.lamp("fort_alarm_off", "fort_alarm", x, y, z, (float) yaw, 0, (int) Math.floor(x - Math.sin(a)), (int) Math.floor(y), (int) Math.floor(z + Math.cos(a)), 7));
	}

	/** (In an overlay.) The alarm lamps shine red. */
	public void ring() {
		for (Lamp lamp : this.alarm) {
			remove(this.c, lamp.cell.getX(), lamp.cell.getY(), lamp.cell.getZ(), 0);
			this.c.prop("fort_alarm", lamp.x, lamp.y, lamp.z, lamp.yaw, 0);
			Works.light(this.c, lamp.lx, lamp.ly, lamp.lz, lamp.level);
		}
	}

	/** (In an overlay.) Lamps that have a red twin ({@code id_red}) turn red; their light stays. */
	public void redden(String... ids) {
		for (Lamp lamp : this.cold) {
			if (List.of(ids).contains(lamp.id)) {
				remove(this.c, lamp.cell.getX(), lamp.cell.getY(), lamp.cell.getZ(), 0);
				this.c.prop(lamp.id + "_red", lamp.x, lamp.y, lamp.z, lamp.yaw, lamp.variant);
			}
		}
	}

	/** (In an overlay.) The lamps are dead: all, or those whose place hashes under {@code share}. */
	public void out(double share, int seed) {
		for (Lamp lamp : this.cold) {
			if (this.c.random((int) lamp.x, (int) lamp.y, (int) lamp.z, seed) < share) {
				if (!lamp.id.isEmpty()) {
					remove(this.c, lamp.cell.getX(), lamp.cell.getY(), lamp.cell.getZ(), 0);
					this.c.prop(lamp.id + "_off", lamp.x, lamp.y, lamp.z, lamp.yaw, lamp.variant);
				}

				if (this.c.get(lamp.lx, lamp.ly, lamp.lz).is(Blocks.LIGHT)) {
					this.c.air(lamp.lx, lamp.ly, lamp.lz);
				}
			}
		}
	}

	/** (In an overlay.) Takes away what stands there: a prop's anchor and the cells it fills, {@code reach} cells round its foot, {@code reach + 1} up. */
	public static void remove(Canvas c, double x, double y, double z, int reach) {
		int cx = (int) Math.floor(x);
		int cy = (int) Math.floor(y + 0.001);
		int cz = (int) Math.floor(z);

		for (int px = cx - reach; px <= cx + reach; px++) {
			for (int pz = cz - reach; pz <= cz + reach; pz++) {
				for (int py = cy; py <= cy + reach + (reach > 0 ? 1 : 0); py++) {
					BlockState there = c.get(px, py, pz);

					if (OsmaraBlocks.anchor(there)) {
						// (Not air: a new prop would hang on this cell again, and with its anchor the old one would be back.)
						c.set(px, py, pz, Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 0));
					} else if (there.is(Blocks.BARRIER)) {
						c.air(px, py, pz);
					}
				}
			}
		}
	}
}
