package com.phiro.sabercraft.test.preview;

import java.util.Locale;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: a floor plan in letters, for finding free places: {@code --plan x0,z0,x1,z1,feet}. A row is a z, a column an x. {@code #} full, {@code D} a door, {@code t} a
 * hatch or shutter, {@code =} stairs, slabs and other parts, {@code b} the solid part of a prop, {@code o} where a prop hangs, {@code .} free with a floor under it, blank: free without
 * one, {@code +} a mark. Under it: the props and marks within three blocks over the feet.
 */
final class PlanetPlan {
	private PlanetPlan() {
	}

	static void run(int x0, int z0, int x1, int z1, int feet) {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		StringBuilder out = new StringBuilder("feet " + feet + "\n     ");

		for (int x = x0; x <= x1; x++) {
			out.append(x % 10 == 0 ? (char) ('0' + x / 10 % 10) : x % 5 == 0 ? '5' : '·');
		}

		out.append('\n');

		for (int z = z0; z <= z1; z++) {
			out.append(String.format(Locale.ROOT, "%4d ", z));

			for (int x = x0; x <= x1; x++) {
				out.append(letter(map, x, feet, z));
			}

			out.append('\n');
		}

		for (OsmaraMap.Prop prop : map.allProps().stream().flatMap(java.util.List::stream).toList()) {
			if (prop.x() >= x0 && prop.x() < x1 + 1 && prop.z() >= z0 && prop.z() < z1 + 1 && prop.y() > feet - 1.2 && prop.y() < feet + 5.5) {
				out.append(String.format(Locale.ROOT, "%s %.1f,%.1f,%.1f %.0f v%d%s%n", prop.type().id, prop.x(), prop.y(), prop.z(), prop.yaw(), prop.variant(), prop.overlay() == null ? "" : " [" + prop.overlay() + "]"));
			}
		}

		for (OsmaraMap.Mark mark : map.marks()) {
			if (mark.x() >= x0 && mark.x() < x1 + 1 && mark.z() >= z0 && mark.z() < z1 + 1 && mark.y() > feet - 1.2 && mark.y() < feet + 4.0) {
				out.append(String.format(Locale.ROOT, "* %s %.1f,%.1f,%.1f %.0f%n", mark.name(), mark.x(), mark.y(), mark.z(), mark.yaw()));
			}
		}

		System.out.println(out);
	}

	private static char letter(OsmaraMap map, int x, int y, int z) {
		for (OsmaraMap.Mark mark : map.marks()) {
			if (Math.floor(mark.x()) == x && Math.floor(mark.z()) == z && Math.abs(mark.y() - y) < 1.0) {
				return '+';
			}
		}

		BlockState state = map.at(x, y, z);

		if (OsmaraBlocks.anchor(state)) {
			return 'o';
		}

		if (state.is(Blocks.BARRIER)) {
			return 'b';
		}

		if (state.isAir() || state.is(Blocks.LIGHT)) {
			return map.at(x, y - 1, z).isAir() ? ' ' : '.';
		}

		return state.getBlock() instanceof DoorBlock ? 'D' : state.getBlock() instanceof TrapDoorBlock ? 't' : state.isSolidRender() ? '#' : '=';
	}
}
