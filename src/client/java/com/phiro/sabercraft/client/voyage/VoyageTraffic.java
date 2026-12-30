package com.phiro.sabercraft.client.voyage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: how much is heard of the ships that merely go by up there. In the streets and out in the open they belong
 * to the day; while somebody says something that matters, in a film, in a fight, under a roof, deep down and at the
 * places nobody comes to there is nothing to be heard of them, although they still can be seen. What was already
 * to be heard when a conversation begins dies away.
 */
public final class VoyageTraffic {
	/** The areas ships are heard over as they are, and those where only something of them arrives. All others: not at all. */
	private static final String[] OPEN = {"area.keelhaven", "area.uppertown", "area.farms", "area.saltflats", "area.wreck"};
	private static final String[] FAR = {"area.mistwharf", "area.lighthouse", "area.fort"};
	private static final String[] LONELY = {"area.choir", "area.trench", "area.names", "area.cemetery", "area.oldquay", "area.dusk", "area.gauge9", "area.cove", "area.ribvalley", "quarter.tunnels"};
	private static float share;
	private static int playing;

	private VoyageTraffic() {
	}

	static void init() {
		VoyageClient.on("sky", tag -> pass(tag.getStringOr("id", ""), tag.getFloatOr("volume", 1.0F), tag.getFloatOr("pitch", 1.0F), VoyageClient.at(tag)));
	}

	/** 1: as loud as they are, 0: nothing of them is heard. */
	public static float share() {
		return share;
	}

	/** How loud a fly-by is at this moment (0: none is heard), for the tests. */
	public static String told() {
		return String.format(java.util.Locale.ROOT, "share %.2f playing %d", share, playing);
	}

	static void tick(Minecraft client) {
		playing = Math.max(0, playing - 1);

		if (client.isPaused()) {
			return;
		}

		float wanted = wanted(client);
		// (It goes quickly, it comes back slowly: not between two sentences.)
		share = Mth.approach(share, wanted, wanted < share ? 0.07F : 0.008F);
	}

	private static float wanted(Minecraft client) {
		if (!VoyageClient.active() || client.player == null || client.level == null || !VoyageClient.state().getStringOr("place", "").equals(Where.PLANET)) {
			return 0.0F;
		}

		if (FilmPlayer.running() || VoyageMusic.fighting() || VoyageMusic.told() || client.gui.screen() instanceof TalkScreen || VoyageSilence.on()) {
			return 0.0F;
		}

		Vec3 at = VoyageAmbience.ear();

		if (any(at, LONELY)) {
			return 0.0F;
		}

		float place = any(at, OPEN) ? 1.0F : any(at, FAR) ? 0.4F : 0.7F;

		if (VoyageHud.speaking()) {
			place *= 0.2F;
		}

		if (VoyageMusic.serious()) {
			place *= 0.45F;
		}

		return place * VoyageAmbience.sky();
	}

	private static boolean any(Vec3 at, String[] zones) {
		for (String zone : zones) {
			if (VoyagePlaces.in(at, zone)) {
				return true;
			}
		}

		return false;
	}

	private static void pass(String id, float volume, float pitch, @Nullable Vec3 at) {
		Minecraft client = Minecraft.getInstance();

		if (at != null && client.level != null && wanted(client) > 0.05F && share > 0.05F) {
			client.getSoundManager().play(new Pass(id, volume, pitch, at));
		}
	}

	/** One of them going by: it is as loud as the moment allows, to its end. */
	private static final class Pass extends AbstractTickableSoundInstance {
		private final float loud;

		Pass(String id, float volume, float pitch, Vec3 at) {
			super(SoundEvent.createVariableRangeEvent(SaberCraft.id(id)), SoundSource.NEUTRAL, RandomSource.create());
			this.loud = volume;
			this.volume = volume * share;
			this.pitch = pitch;
			this.x = at.x;
			this.y = at.y;
			this.z = at.z;
		}

		@Override
		public void tick() {
			this.volume = this.loud * share;
			playing = 2;

			if (share <= 0.01F) {
				this.stop();
			}
		}
	}
}
