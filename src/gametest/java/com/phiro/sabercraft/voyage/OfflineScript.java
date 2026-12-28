package com.phiro.sabercraft.voyage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import net.minecraft.nbt.CompoundTag;

/** Development tool, Phase 34: the chapter's words read from the source folder, without a game. */
public final class OfflineScript {
	private OfflineScript() {
	}

	public static void read(Path root) throws IOException {
		Script.has("");

		try (Stream<Path> files = Files.list(root.resolve("src/main/resources/assets/sabercraft/voyage"))) {
			for (Path file : files.filter(path -> path.toString().endsWith(".txt") && !path.endsWith("hulls.txt")).sorted().toList()) {
				Script.read(file.getFileName().toString(), Files.readAllLines(file));
			}
		}

		Script.problems().stream().filter(problem -> !problem.startsWith("no folder")).forEach(problem -> System.out.println("script: " + problem));
	}

	public static CompoundTag summary(VoyageProgress progress) {
		return Voyage.summary(progress);
	}
}
