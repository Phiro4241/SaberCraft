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
			boolean free = open(feet) && open(head) || map.shape(x, y, z) != null || map.shape(x, y + 1, z) != null;
			boolean floor = map.at(x, y - 1, z).blocksMotion() || feet.blocksMotion();

			if (!free || !floor) {
				System.out.println("FAULT mark " + mark.name() + " at " + mark.at() + (free ? ": nothing under it (" : ": in a block (") + feet + ")");
				faults++;
			}
		}

		System.out.println(faults + " faults");
		return faults == 0 ? 0 : 1;
	}

	/** (What only a thing hangs on is no block.) */
	private static boolean open(BlockState state) {
		return !state.blocksMotion() || com.phiro.sabercraft.planet.OsmaraBlocks.anchor(state);
	}

	/** Whether the words of every film can be read: prints those that are over (the next one, the film's end) too soon. */
	static int films() throws ReflectiveOperationException, java.io.IOException {
		int faults = 0;
		// (Without the game's loader the words have to be read by hand.)
		Class<?> script = com.phiro.sabercraft.voyage.Script.class;
		java.lang.reflect.Field read = script.getDeclaredField("read");
		read.setAccessible(true);
		read.setBoolean(null, true);
		java.lang.reflect.Method lines = script.getDeclaredMethod("read", String.class, java.util.List.class);
		lines.setAccessible(true);

		try (java.util.stream.Stream<java.nio.file.Path> files = java.nio.file.Files.list(java.nio.file.Path.of(System.getProperty("preview.root", "."), "src/main/resources/assets/sabercraft/voyage"))) {
			for (java.nio.file.Path file : files.filter(path -> path.toString().endsWith(".txt")).sorted().toList()) {
				lines.invoke(null, file.getFileName().toString(), java.nio.file.Files.readAllLines(file));
			}
		}

		for (com.phiro.sabercraft.voyage.Film film : com.phiro.sabercraft.voyage.Films.all()) {
			for (com.phiro.sabercraft.voyage.Film.Line line : film.lines()) {
				int needs = com.phiro.sabercraft.voyage.Film.reading(line.key());
				int has = Math.min(line.to(), film.length()) - line.from();

				if (has < needs * 0.85) {
					int shot = film.shotAt(line.from());
					System.out.printf("FAULT %s shot %d (+%d): %s has %d of %d ticks%n", film.id, shot, line.from() - film.shots().get(shot).from, line.key(), has, needs);
					faults++;
				}
			}
		}

		System.out.println(faults + " faults");
		return faults == 0 ? 0 : 1;
	}

	/** Whether one can stand at places (lines of {@code x y z what}): prints those in a block or without a floor, with the height that would be right. */
	static int feet(java.nio.file.Path file) {
		OsmaraMap map = OsmaraMap.get();
		int faults = 0;

		try {
			for (String line : java.nio.file.Files.readAllLines(file)) {
				String[] words = line.strip().split("\\s+", 4);
				double y = Double.parseDouble(words[1]);
				int x = (int) Math.floor(Double.parseDouble(words[0]));
				int z = (int) Math.floor(Double.parseDouble(words[2]));
				int from = (int) Math.floor(y + 0.01);
				int floor = Integer.MIN_VALUE;

				for (int by = from + 2; by > from - 40 && floor == Integer.MIN_VALUE; by--) {
					if (map.at(x, by - 1, z).blocksMotion() && !map.at(x, by, z).blocksMotion() && !map.at(x, by + 1, z).blocksMotion()) {
						floor = by;
					}
				}

				boolean good = floor == from || floor == from + 1 && y > from + 0.3 || floor == from + 1 && !map.at(x, from, z).isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO);
				System.out.println((good ? "ok    " : "FAULT ") + line + "   floor " + (floor == Integer.MIN_VALUE ? "-" : floor) + " " + map.at(x, from - 1, z).getBlock());
				faults += good ? 0 : 1;
			}
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}

		System.out.println(faults + " faults");
		return faults == 0 ? 0 : 1;
	}
}
