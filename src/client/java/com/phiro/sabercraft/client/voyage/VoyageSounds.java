package com.phiro.sabercraft.client.voyage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;

/** Phase 34: the sounds and the music the server asks for in the second chapter. */
public final class VoyageSounds {
	private static String piece = "";

	private VoyageSounds() {
	}

	static void init() {
		VoyageTraffic.init();
		VoyageClient.on("sound", tag -> play(tag.getStringOr("id", ""), tag.getFloatOr("volume", 1.0F), tag.getFloatOr("pitch", 1.0F), VoyageClient.at(tag)));
		VoyageClient.on("music", tag -> piece = tag.getStringOr("piece", ""));
	}

	static void clear() {
		piece = "";
		VoyageMusic.clear();
		VoyageAmbience.clear();
		VoyageDroids.clear();
	}

	static void tick(Minecraft client) {
		VoyageMusic.tick(client);
		VoyageTraffic.tick(client);
		VoyageAmbience.tick(client);
		VoyageDroids.tick(client);
	}

	/** The piece the story asks for now (empty: as the place has it, {@code none}: silence). */
	public static String piece() {
		String film = FilmPlayer.music();
		return film != null ? film : piece;
	}

	/** The piece to be played now, or null: silence (see {@link VoyageMusic}). */
	public static @Nullable String wanted() {
		return VoyageMusic.wanted();
	}

	/** The mood of it, for how fast it changes (see {@code StoryMusic}). */
	public static String mood() {
		return VoyageMusic.mood();
	}

	/** Plays a sound of the mod: everywhere, or at a place (world). */
	public static void play(String id, float volume, float pitch, @Nullable Vec3 at) {
		Minecraft client = Minecraft.getInstance();

		if (id.isEmpty() || client.level == null || !Identifier.isValidPath(id)) {
			return;
		}

		if (id.equals("voyage.silence_on")) {
			// (At most a minute, should nobody say that it is over.)
			VoyageAmbience.hush(1200);
		} else if (id.equals("voyage.silence_off")) {
			VoyageAmbience.hush(20);
		}

		SoundEvent event = SoundEvent.createVariableRangeEvent(SaberCraft.id(id));

		if (at == null) {
			client.getSoundManager().play(SimpleSoundInstance.forUI(event, pitch, volume));
		} else {
			client.getSoundManager().play(new SimpleSoundInstance(event, SoundSource.NEUTRAL, volume, pitch, client.level.getRandom(), at.x, at.y, at.z));
		}
	}
}
