package com.phiro.sabercraft.client.planet;

import java.util.Set;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;

import com.phiro.sabercraft.network.PlanetStatePayload;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraWorld;
import com.phiro.sabercraft.planet.area.tech.TechKit;

/** Phase 34: what the client knows of the planet it is on: its hour, tide and weather, and what is shown there. */
public final class OsmaraClient {
	private static volatile boolean active;
	private static volatile PlanetStatePayload state = PlanetStatePayload.CALM;
	private static double hour = PlanetStatePayload.CALM.hour();
	private static double hourBefore = hour;
	private static float tide;
	private static float tideBefore;
	private static float weather;
	private static float weatherBefore;

	private OsmaraClient() {
	}

	public static void init() {
		OsmaraWorld.seen = OsmaraClient::overlays;
		OsmaraModels.init();
		OsmaraAir.init();
		Shine.init();
		Outside.init();
		AirEffects.init();
		ClientPlayNetworking.registerGlobalReceiver(PlanetStatePayload.TYPE, (payload, context) -> receive(payload));
		ClientTickEvents.START_CLIENT_TICK.register(OsmaraClient::tick);
		// (Before the first chunk of the new level comes, so all of them are drawn right.)
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, level) -> active = Osmara.is(level));
	}

	private static void receive(PlanetStatePayload payload) {
		boolean jump = payload.jump() || !active;
		Set<String> before = state.overlays();
		state = payload;
		redraw(before, payload.overlays());

		if (jump) {
			hour = hourBefore = payload.hour();
			tide = tideBefore = payload.tide();
			weather = weatherBefore = payload.weather();
		}
	}

	/**
	 * A projector's second and third picture ({@link TechKit#turned}) hang on the same kind of block, so nothing changes in the world when one follows the other: their
	 * sections are drawn anew from here. (Other overlays change blocks.)
	 */
	private static void redraw(Set<String> before, Set<String> after) {
		Minecraft client = Minecraft.getInstance();

		if (before.equals(after) || client.level == null || client.player == null || !Osmara.is(client.level)) {
			return;
		}

		BlockPos origin = Osmara.origin(Osmara.index(client.player.getX()));

		for (String name : after) {
			BlockPos at = before.contains(name) ? null : TechKit.turnedAt(name);

			if (at != null) {
				int x = SectionPos.blockToSectionCoord(origin.getX() + at.getX());
				int z = SectionPos.blockToSectionCoord(origin.getZ() + at.getZ());

				for (int y = client.level.getMinSectionY(); y <= client.level.getMaxSectionY(); y++) {
					if (Math.abs(SectionPos.sectionToBlockCoord(y) - client.player.getY()) < 48.0) {
						client.level.setSectionRangeDirty(x, y, z, x, y, z);
					}
				}
			}
		}
	}

	private static void tick(Minecraft client) {
		boolean now = client.level != null && Osmara.is(client.level);

		if (now && !active) {
			OsmaraWorld.prepare();
		}

		if (!now && active) {
			FogSea.clear();
			Surges.clear();
			Puffs.clear();
		}

		active = now;
		hourBefore = hour;
		tideBefore = tide;
		weatherBefore = weather;

		if (!client.isPaused()) {
			Outside.tick(client);
		}

		if (!now && !Outside.aboard() || client.isPaused()) {
			return;
		}

		PlanetStatePayload to = state;
		// The clock runs on between the server's words, and is drawn gently to what it said.
		double off = wrap(to.hour() - hour);
		hour = hour + to.speed() + (Math.abs(off) < 0.05 ? off * 0.02 : off * 0.04);
		// (Never slower than the server lets it rise: what floats on it would hang in the air.)
		tide += Math.clamp((to.tide() - tide) * 0.2F, -0.1F, 0.1F);
		weather += Math.clamp(to.weather() - weather, -0.004F, 0.004F);
		state = to.later();

		if (!now) {
			return;
		}

		OsmaraAir.tick();
		Shine.tick(client);
		Weather.tick(client);
		FogSea.tick(client);
		Motes.tick(client);
		Surges.tick(client);
		Puffs.tick(client);
	}

	private static double wrap(double hours) {
		return hours - Math.floor(hours / 24.0 + 0.5) * 24.0;
	}

	/** Whether the player is on the planet (or in the space over it). */
	public static boolean active() {
		return active;
	}

	/** Whether the player is in the space over the planet. */
	public static boolean space() {
		Minecraft client = Minecraft.getInstance();
		return active && client.player != null && Osmara.mapX(client.player.getBlockX()) > Osmara.ORBIT_OFFSET / 2;
	}

	/** Whether an overlay is shown on this planet. */
	public static boolean shown(String overlay) {
		return state.overlays().contains(overlay);
	}

	public static Set<String> overlays() {
		return state.overlays();
	}

	/** The hour of the day there, 0 to 24. */
	public static double hour(float partial) {
		double h = hourBefore + (hour - hourBefore) * partial;
		return h - Math.floor(h / 24.0) * 24.0;
	}

	/** How high the fog stands (blocks, world height), 0: none. */
	public static float tide(float partial) {
		return tideBefore + (tide - tideBefore) * partial;
	}

	/** How bad the weather is, 0 (clear) to 1 (salt storm). */
	public static float weather(float partial) {
		return weatherBefore + (weather - weatherBefore) * partial;
	}

	/** The corner of the planet the player is on, or null. */
	public static @Nullable BlockPos origin() {
		Minecraft client = Minecraft.getInstance();
		return active && client.player != null ? Osmara.origin(Osmara.index(client.player.getX())) : null;
	}
}
