package com.phiro.sabercraft.client.voyage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;

/**
 * Phase 34: what sounds for as long as something goes on (a beam that burns, a winch, wind in a scene). Such a recording has neither beginning nor end of its own: here
 * it swells in and dies away, lasts as long as it is meant to, and is gone with what made it: a scene that is over or skipped takes its beds along. Asked for
 * again while it still sounds at about the same place, it goes on instead of beginning a second time over the first.
 */
final class Beds {
	/** The recordings that run round (tools/synth_voyage_sfx.py: {@code loop}), and how many seconds each takes for it. */
	private static final Map<String, Integer> ROUND = Map.ofEntries(
			Map.entry("reactor_calm", 6), Map.entry("reactor_strain", 4), Map.entry("fog_wind", 14), Map.entry("wind_high", 18), Map.entry("wind_plain", 18), Map.entry("wind_canyon", 18), Map.entry("sea_memory", 20), Map.entry("cat_purr", 3),
			Map.entry("speeder_idle", 4), Map.entry("speeder_loop", 4), Map.entry("boat_loop", 6), Map.entry("lift_loop", 4), Map.entry("crane_loop", 5), Map.entry("winch", 3),
			Map.entry("market_murmur", 20), Map.entry("weld_loop", 5), Map.entry("cart", 5), Map.entry("steps_crowd", 8), Map.entry("children_far", 16), Map.entry("mill_turn", 6),
			Map.entry("salt_rain", 12), Map.entry("kelp_hum", 16), Map.entry("imp_air", 10), Map.entry("wind_inside", 16), Map.entry("cantina_murmur", 53), Map.entry("cantina_talk", 37),
			Map.entry("market_crowd", 47), Map.entry("market_talk", 31), Map.entry("steps_town", 41), Map.entry("dock_work", 43), Map.entry("town_inside", 41), Map.entry("tech_hum", 26),
			Map.entry("tech_light", 22), Map.entry("tech_mast", 24), Map.entry("tech_drives", 30), Map.entry("echo_loop", 8), Map.entry("force_hold", 6), Map.entry("magnet_loop", 4),
			Map.entry("probe_hum", 4), Map.entry("machine_roll", 4), Map.entry("machine_fan", 4), Map.entry("machine_brush", 3), Map.entry("warden_beam", 3), Map.entry("warden_rail", 3),
			Map.entry("warden_field", 4), Map.entry("alarm_loop", 4), Map.entry("fire_loop", 10), Map.entry("crowd_panic", 10), Map.entry("flight_falcon_loop", 4), Map.entry("flight_xwing_loop", 4),
			Map.entry("ship_loop", 4));
	/** So near each other two of a kind are one. */
	private static final double SAME = 6.0;
	private static final int IN = 4;
	private static final int OUT = 14;
	private static final List<Bed> BEDS = new ArrayList<>();

	private Beds() {
	}

	/** How many ticks a recording that runs round lasts if nobody says otherwise; 0: it has an end of its own. */
	static int natural(String id) {
		return id.startsWith("voyage.") ? ROUND.getOrDefault(id.substring(7), 0) * 20 : 0;
	}

	/** It is to be heard for so many ticks from now on (everywhere, or at a place of the world). */
	static void play(String id, @Nullable Vec3 at, float volume, float pitch, int ticks) {
		boolean film = FilmPlayer.running();

		for (Bed bed : BEDS) {
			if (bed.id.equals(id) && bed.film == film && !bed.isStopped() && (bed.at == null ? at == null : at != null && at.distanceToSqr(bed.at) < SAME * SAME)) {
				bed.left = Math.max(bed.left, ticks);
				bed.loud = volume;
				bed.tone = pitch;
				bed.put(at);
				return;
			}
		}

		Bed bed = new Bed(id, at, volume, pitch, ticks, film);
		BEDS.add(bed);
		Minecraft.getInstance().getSoundManager().play(bed);
	}

	/** One of a kind ends now, wherever it is: with what made it. */
	static void end(String id) {
		for (Bed bed : BEDS) {
			if (bed.id.equals(id)) {
				bed.left = Math.min(bed.left, 6);
			}
		}
	}

	static void tick() {
		BEDS.removeIf(AbstractTickableSoundInstance::isStopped);
	}

	static void clear() {
		for (Bed bed : BEDS) {
			bed.end();
			Minecraft.getInstance().getSoundManager().stop(bed);
		}

		BEDS.clear();
	}

	/** For the tests: what lies under everything else now. */
	static List<String> describe() {
		return BEDS.stream().filter(bed -> !bed.isStopped()).map(bed -> bed.id + " " + Math.round(bed.getVolume() * 100.0F)).toList();
	}

	private static final class Bed extends AbstractTickableSoundInstance {
		private final String id;
		private final boolean film;
		private @Nullable Vec3 at;
		private float loud;
		private float tone;
		private int left;

		Bed(String id, @Nullable Vec3 at, float volume, float pitch, int ticks, boolean film) {
			super(SoundEvent.createVariableRangeEvent(SaberCraft.id(id)), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
			this.id = id;
			this.film = film;
			this.loud = volume;
			this.tone = pitch;
			this.left = ticks;
			this.looping = true;
			this.delay = 0;
			this.volume = volume * 0.2F;
			this.pitch = pitch;
			this.relative = at == null;
			this.attenuation = at == null ? SoundInstance.Attenuation.NONE : SoundInstance.Attenuation.LINEAR;
			this.put(at);
		}

		private void put(@Nullable Vec3 to) {
			this.at = to;

			if (to != null) {
				this.x = to.x;
				this.y = to.y;
				this.z = to.z;
			}
		}

		@Override
		public void tick() {
			if (this.film && !FilmPlayer.running()) {
				// (Its scene is over, or was skipped.)
				this.left = Math.min(this.left, OUT);
			}

			this.left--;
			float full = Math.max(0.05F, this.loud);
			this.volume = this.left > 0 && this.left >= OUT ? Mth.approach(this.volume, this.loud, full / IN) : Mth.approach(this.volume, 0.0F, full / OUT);
			this.pitch = Mth.approach(this.pitch, this.tone, 0.05F);

			if (this.left <= 0) {
				this.stop();
			}
		}

		void end() {
			this.stop();
		}

		@Override
		public boolean canStartSilent() {
			return true;
		}
	}
}
