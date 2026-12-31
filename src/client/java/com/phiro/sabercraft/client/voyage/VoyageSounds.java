package com.phiro.sabercraft.client.voyage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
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
		VoyageClient.on("sound", tag -> play(tag.getStringOr("id", ""), tag.getFloatOr("volume", 1.0F), tag.getFloatOr("pitch", 1.0F), VoyageClient.at(tag), tag.getIntOr("ticks", 0)));
		VoyageClient.on("unsound", tag -> Beds.end(tag.getStringOr("id", "")));
		VoyageClient.on("music", tag -> piece = tag.getStringOr("piece", ""));
		// (From one picture of a film on: another piece than the film began with.)
		VoyageClient.on("film.music", tag -> FilmPlayer.music(tag.getStringOr("piece", "")));
	}

	static void clear() {
		piece = "";
		VoyageMusic.clear();
		Beds.clear();
		VoyageVoices.clear();
		VoyageAmbience.clear();
		VoyageDroids.clear();
	}

	static void tick(Minecraft client) {
		VoyageVoices.tick();
		VoyageMusic.tick(client);
		Beds.tick();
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

	/** A key, a click, a page of what lies over the game: heard while the game stands still, too. */
	public static void ui(String id, float volume, float pitch) {
		if (!id.isEmpty() && Identifier.isValidPath(id)) {
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(SaberCraft.id(id)), pitch, volume));
		}
	}

	/** Plays a sound of the mod: everywhere, or at a place (world). */
	public static void play(String id, float volume, float pitch, @Nullable Vec3 at) {
		play(id, volume, pitch, at, 0);
	}

	/** The same; what goes on by itself (see {@link Beds}) for so many ticks (0: as long as its recording is). */
	private static void play(String id, float volume, float pitch, @Nullable Vec3 at, int ticks) {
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

		int lasts = ticks > 0 ? ticks : Beds.natural(id);

		if (lasts > 0) {
			Beds.play(id, at, volume, pitch, lasts);
			return;
		}

		SoundEvent event = SoundEvent.createVariableRangeEvent(SaberCraft.id(id));

		if (at == null) {
			// (Not as a sound of the menus: those go on while the game stands still.)
			client.getSoundManager().play(new SimpleSoundInstance(event.location(), SoundSource.NEUTRAL, volume, pitch, SoundInstance.createUnseededRandom(), false, 0,
					SoundInstance.Attenuation.NONE, 0.0, 0.0, 0.0, true));
		} else {
			client.getSoundManager().play(new SimpleSoundInstance(event, SoundSource.NEUTRAL, volume, pitch, client.level.getRandom(), at.x, at.y, at.z));
		}
	}
}
