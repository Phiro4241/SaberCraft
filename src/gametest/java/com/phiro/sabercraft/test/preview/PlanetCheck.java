package com.phiro.sabercraft.test.preview;

import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.PropType;

/** Development tool: builds the whole map and looks for faults ({@code PlanetPreview --check}). */
final class PlanetCheck {
	private PlanetCheck() {
	}

	static int run() {
		OsmaraMap map = OsmaraMap.get();
		int faults = 0;

		for (int i = 0; i < map.areas().size(); i++) {
			long start = System.nanoTime();
			String report = map.report(i);
			System.out.printf("%s (%.1f s)%n", report, (System.nanoTime() - start) / 1.0E9);
		}

		for (PropType type : PropType.all()) {
			if (PropModels.of(type.id) == null) {
				System.out.println("FAULT prop without a model: " + type.id);
				faults++;
			}
		}

		for (OsmaraMap.Mark mark : map.marks()) {
			if (mark.name().startsWith("lane.")) {
				// (Ways of ships: in the air.)
				continue;
			}

			int x = (int) Math.floor(mark.x());
			int y = (int) Math.floor(mark.y() + 0.01);
			int z = (int) Math.floor(mark.z());
			BlockState feet = map.at(x, y, z);
			BlockState head = map.at(x, y + 1, z);
			boolean free = !feet.blocksMotion() && !head.blocksMotion() || map.shape(x, y, z) != null || map.shape(x, y + 1, z) != null;
			boolean floor = map.at(x, y - 1, z).blocksMotion() || feet.blocksMotion();

			if (!free || !floor) {
				System.out.println("FAULT mark " + mark.name() + " at " + mark.at() + (free ? ": nothing under it (" : ": in a block (") + feet + ")");
				faults++;
			}
		}

		System.out.println(faults + " faults");
		return faults == 0 ? 0 : 1;
	}
}
