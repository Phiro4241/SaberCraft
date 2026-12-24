package com.phiro.sabercraft.voyage;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import com.phiro.sabercraft.SaberCraft;

/** Phase 34: the file of the second chapter (see {@link VoyageProgress}), written whole or not at all. */
public final class VoyageStore {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Gson SMALL = new Gson();

	private VoyageStore() {
	}

	private static Path file(MinecraftServer server, UUID player) {
		return server.getWorldPath(LevelResource.ROOT).resolve("sabercraft").resolve("story").resolve(player + ".ch2.json");
	}

	public static boolean exists(MinecraftServer server, UUID player) {
		return Files.isRegularFile(file(server, player));
	}

	/** The progress of a player (a new one when there is none). A file that cannot be read is kept aside, not overwritten. */
	public static VoyageProgress load(MinecraftServer server, UUID player) {
		Path file = file(server, player);

		if (!Files.isRegularFile(file)) {
			return new VoyageProgress();
		}

		try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			VoyageProgress progress = GSON.fromJson(reader, VoyageProgress.class);
			return progress != null ? progress.complete() : new VoyageProgress();
		} catch (IOException | RuntimeException error) {
			SaberCraft.LOGGER.warn("Could not read the second chapter's progress {}", file, error);

			try {
				Files.copy(file, file.resolveSibling(player + ".ch2.unreadable.json"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException copy) {
				SaberCraft.LOGGER.warn("Could not keep the unreadable file {}", file, copy);
			}

			return new VoyageProgress();
		}
	}

	public static void save(MinecraftServer server, UUID player, VoyageProgress progress) {
		Path file = file(server, player);

		try {
			Files.createDirectories(file.getParent());
			Path temp = file.resolveSibling(player + ".ch2.json.tmp");

			try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
				GSON.toJson(progress, writer);
			}

			Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (IOException error) {
			SaberCraft.LOGGER.warn("Could not save the second chapter's progress {}", file, error);
		}
	}

	/** The state now as a text (for playing a main quest again), without the older ones in it. */
	static String snapshot(VoyageProgress progress) {
		VoyageProgress copy = SMALL.fromJson(SMALL.toJson(progress), VoyageProgress.class).complete();
		copy.snapshots.clear();
		copy.flags.removeIf(flag -> flag.startsWith("tmp."));
		return SMALL.toJson(copy);
	}

	static VoyageProgress read(String snapshot) {
		return SMALL.fromJson(snapshot, VoyageProgress.class).complete();
	}
}
