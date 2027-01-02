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
			if (mark.name().startsWith("lane.") || mark.name().startsWith("rope.") || mark.name().startsWith("flag.")) {
				// (Ways of ships, wheels and rings that ropes run over, the tops of flag poles: in the air.)
				continue;
			}

			int x = (int) Math.floor(mark.x());
			int y = (int) Math.floor(mark.y() + 0.01);
			int z = (int) Math.floor(mark.z());
			BlockState feet = map.at(x, y, z);
			BlockState head = map.at(x, y + 1, z);
			boolean free = open(feet) && open(head) || map.shape(x, y, z) != null || map.shape(x, y + 1, z) != null
					// (Somebody sits on a step: a seat is half a block above its mark, and that is the step's top.)
					|| mark.name().endsWith(".seat") && Math.abs(mark.y() + 0.5 - (y + 1)) < 0.05 && open(head) && open(map.at(x, y + 2, z));
			boolean floor = map.at(x, y - 1, z).blocksMotion() || feet.blocksMotion();

			if (!free || !floor) {
				System.out.println("FAULT mark " + mark.name() + " at " + mark.at() + (free ? ": nothing under it (" : ": in a block (") + feet + ")");
				faults++;
			}
		}

		System.out.println(faults + " faults");
		return faults == 0 ? 0 : 1;
	}

	/** Where whoever stands at a named place would stand in something (a rail, a table): prints them, how high it reaches and what things are there. */
	static int tight() {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		int count = 0;

		for (OsmaraMap.Mark mark : map.marks()) {
			if (mark.name().startsWith("lane.") || mark.name().endsWith("seat") || mark.name().endsWith("bed")) {
				continue;
			}

			double high = top(map, mark.x(), mark.y(), mark.z(), 0.2);

			if (high > 0.2) {
				StringBuilder near = new StringBuilder();
				map.allProps().forEach(list -> list.forEach(prop -> {
					if (prop.overlay() == null && Math.hypot(prop.x() - mark.x(), prop.z() - mark.z()) < 3.0 && prop.type().solid(prop).stream()
							.anyMatch(box -> box.intersects(mark.x() - 0.2, mark.y() + 0.2, mark.z() - 0.2, mark.x() + 0.2, mark.y() + 1.6, mark.z() + 0.2))) {
						near.append(' ').append(prop.type().id);
					}
				}));
				System.out.printf(java.util.Locale.ROOT, "TIGHT %s at %.2f %.2f %.2f: %.2f high%s%s%n", mark.name(), mark.x(), mark.y(), mark.z(), high, near.isEmpty() ? ", blocks" : near, free(map, mark));
				count++;
			}
		}

		System.out.println(count + " places");
		return 0;
	}

	/** The nearest point beside a place where there is room and the same floor. */
	private static String free(OsmaraMap map, OsmaraMap.Mark mark) {
		double[] best = null;

		for (int i = -20; i <= 20; i++) {
			for (int k = -20; k <= 20; k++) {
				double x = mark.x() + i * 0.1;
				double z = mark.z() + k * 0.1;
				double far = Math.hypot(i, k) * 0.1;

				if ((best == null || far < best[2]) && top(map, x, mark.y(), z, 0.32) < 0.05 && top(map, x, mark.y() - 0.3, z, 0.1) > 0.15) {
					best = new double[] {x, z, far};
				}
			}
		}

		return best == null ? "; no room beside it" : String.format(java.util.Locale.ROOT, "; free at %.1f %.1f (%.1f away)", best[0], best[1], best[2]);
	}

	/** How high over somebody's feet something solid reaches where he stands, up to his chest. */
	private static double top(OsmaraMap map, double x, double y, double z, double half) {
		double high = 0.0;

		for (int cx = (int) Math.floor(x - half); cx <= (int) Math.floor(x + half); cx++) {
			for (int cy = (int) Math.floor(y); cy <= (int) Math.floor(y + 1.2); cy++) {
				for (int cz = (int) Math.floor(z - half); cz <= (int) Math.floor(z + half); cz++) {
					BlockState state = map.at(cx, cy, cz);
					net.minecraft.world.phys.shapes.VoxelShape shape = map.shape(cx, cy, cz);

					if (shape == null) {
						shape = com.phiro.sabercraft.planet.OsmaraBlocks.anchor(state) ? net.minecraft.world.phys.shapes.Shapes.empty()
								: state.getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, new net.minecraft.core.BlockPos(cx, cy, cz));
					}

					for (net.minecraft.world.phys.AABB box : shape.toAabbs()) {
						net.minecraft.world.phys.AABB there = box.move(cx, cy, cz);

						if (there.intersects(x - half, y + 0.01, z - half, x + half, y + 1.2, z + half)) {
							high = Math.max(high, there.maxY - y);
						}
					}
				}
			}
		}

		return high;
	}

	/** (What only a thing hangs on is no block.) */
	private static boolean open(BlockState state) {
		return !state.blocksMotion() || com.phiro.sabercraft.planet.OsmaraBlocks.anchor(state);
	}

	/** All lines of the films: which film, who says it, and its key. */
	static void lines() throws ReflectiveOperationException, java.io.IOException {
		words();

		for (com.phiro.sabercraft.voyage.Film film : com.phiro.sabercraft.voyage.Films.all()) {
			for (com.phiro.sabercraft.voyage.Film.Line line : film.lines()) {
				System.out.println("LINE " + film.id + " " + (line.speaker().isEmpty() ? "-" : line.speaker()) + " " + line.key().substring(line.key().startsWith("sabercraft.v.") ? 13 : 0));
			}
		}
	}

	private static void words() throws ReflectiveOperationException, java.io.IOException {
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
	}

	/** Whether the words of every film can be read: prints those that are over (the next one, the film's end) too soon. */
	static int films() throws ReflectiveOperationException, java.io.IOException {
		int faults = 0;
		words();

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

		// (Which pictures stay longer than they were written, so that one can read: a ship in them must not have arrived by then.)
		for (java.util.function.Supplier<java.util.List<com.phiro.sabercraft.voyage.Film>> list : com.phiro.sabercraft.voyage.quest.FilmList.all()) {
			for (com.phiro.sabercraft.voyage.Film written : list.get()) {
				com.phiro.sabercraft.voyage.Film film = com.phiro.sabercraft.voyage.Films.get(written.id);

				for (int i = 0; i < written.shots().size(); i++) {
					int more = film.shots().get(i).to - film.shots().get(i).from - written.shots().get(i).to + written.shots().get(i).from;

					if (more > 0) {
						System.out.printf("WAITS %s shot %d: %d + %d%n", film.id, i, written.shots().get(i).to - written.shots().get(i).from, more);
					}
				}
			}
		}

		System.out.println(faults + " faults, all films " + com.phiro.sabercraft.voyage.Films.all().stream().mapToInt(com.phiro.sabercraft.voyage.Film::length).sum() / 20 + " s");
		return faults == 0 ? 0 : 1;
	}

	/** Named places a little above what is under them: whoever is put there hangs in the air until their first step. */
	static void hanging() {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();

		for (OsmaraMap.Mark mark : map.marks()) {
			int x = (int) Math.floor(mark.at().x);
			int z = (int) Math.floor(mark.at().z);
			double floor = Double.NEGATIVE_INFINITY;

			for (int y = (int) Math.floor(mark.at().y + 0.01); y > mark.at().y - 3.0; y--) {
				net.minecraft.world.phys.shapes.VoxelShape shape = map.shape(x, y, z);
				shape = shape == null ? map.at(x, y, z).getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO) : shape;

				for (net.minecraft.world.phys.AABB box : shape.toAabbs()) {
					if (y + box.maxY <= mark.at().y + 0.3 && mark.at().x - x > box.minX - 0.25 && mark.at().x - x < box.maxX + 0.25 && mark.at().z - z > box.minZ - 0.25 && mark.at().z - z < box.maxZ + 0.25) {
						floor = Math.max(floor, y + box.maxY);
					}
				}
			}

			double above = mark.at().y - floor;

			if (above > 0.15 && above < 1.05) {
				System.out.println(String.format(java.util.Locale.ROOT, "HANGS %.2f %s %.2f %.2f %.2f", above, mark.name(), mark.at().x, mark.at().y, mark.at().z));
			}
		}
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

	/** Which places people go to lose what bears them while an overlay is shown: for looking through, residents keep away from them by themselves. */
	static void lost() throws java.io.IOException {
		for (String overlay : new java.util.TreeSet<>(OsmaraMap.get().overlays())) {
			java.util.List<String> names = OsmaraMap.get().marks().stream().map(mark -> com.phiro.sabercraft.voyage.folk.Place.of(mark.name())).filter(java.util.Objects::nonNull)
					.filter(place -> com.phiro.sabercraft.voyage.folk.Ground.gone(java.util.Set.of(overlay), place)).map(com.phiro.sabercraft.voyage.folk.Place::name).sorted().toList();

			if (!names.isEmpty()) {
				System.out.println("LOST " + overlay + ": " + String.join(" ", names));
			}
		}

		// What one looks at from a mark ("look.<mark>" in the texts): what stands there goes with an overlay.
		OsmaraMap map = OsmaraMap.get();
		com.phiro.sabercraft.voyage.OfflineScript.read(java.nio.file.Path.of(System.getProperty("preview.root", ".")));
		String prefix = com.phiro.sabercraft.voyage.Script.PREFIX + "look.";
		int looks = 0;

		for (String key : new java.util.TreeSet<>(com.phiro.sabercraft.voyage.Script.texts(false).keySet())) {
			if (!key.startsWith(prefix) || map.marks().stream().noneMatch(mark -> mark.name().equals(key.substring(prefix.length())))) {
				continue;
			}

			looks++;
			OsmaraMap.Mark there = map.mark(key.substring(prefix.length()));
			double rad = Math.toRadians(there.yaw());
			net.minecraft.world.phys.Vec3 seen = new net.minecraft.world.phys.Vec3(there.x() - Math.sin(rad) * 1.3, there.y() + 1.1, there.z() + Math.cos(rad) * 1.3);
			java.util.List<OsmaraMap.Prop> near = map.allProps().stream().flatMap(java.util.List::stream).filter(prop -> prop.overlay() == null && seen.distanceToSqr(prop.x(), prop.y(), prop.z()) < 2.9).toList();

			for (String overlay : new java.util.TreeSet<>(map.overlays())) {
				java.util.List<String> gone = near.stream().filter(prop -> {
					net.minecraft.core.BlockPos cell = net.minecraft.core.BlockPos.of(prop.cell());
					var then = map.overlaid(overlay, cell.getX(), cell.getY(), cell.getZ());
					return then != null && !com.phiro.sabercraft.planet.OsmaraBlocks.anchor(then);
				}).map(prop -> prop.type().id).toList();

				if (!gone.isEmpty()) {
					System.out.println("LOOK " + there.name() + " in " + overlay + ": without " + gone + " of " + near.stream().map(prop -> prop.type().id).toList());
				}
			}
		}

		System.out.println("LOOK: " + looks + " places to look at");
	}
}
