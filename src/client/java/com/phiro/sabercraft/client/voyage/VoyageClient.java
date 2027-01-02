package com.phiro.sabercraft.client.voyage;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.network.VoyageActionPayload;
import com.phiro.sabercraft.network.VoyageActorsPayload;
import com.phiro.sabercraft.network.VoyagePayload;
import com.phiro.sabercraft.voyage.Script;

/**
 * Phase 34: the second chapter on the client: what the server told of it, and where each kind of
 * word from the server goes ({@link #on}).
 */
public final class VoyageClient {
	private static final Map<String, Consumer<CompoundTag>> KINDS = new HashMap<>();
	/** Texts that were asked for and are not there: each is told of once. */
	private static final Set<String> UNWRITTEN = new HashSet<>();
	private static CompoundTag state = new CompoundTag();
	private static Set<String> flags = Set.of();
	private static Map<String, Integer> counts = Map.of();
	private static int age;

	private VoyageClient() {
	}

	public static void init() {
		ClientPlayNetworking.registerGlobalReceiver(VoyagePayload.TYPE, (payload, context) -> receive(payload));
		ClientPlayNetworking.registerGlobalReceiver(VoyageActorsPayload.TYPE, (payload, context) -> ActorScene.receive(payload));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(VoyageClient::reset));
		ClientTickEvents.END_CLIENT_TICK.register(VoyageClient::tick);
		on("state", VoyageClient::state);
		ActorScene.init();
		VoyageInput.init();
		VoyageHud.init();
		TalkScreen.register();
		FilmPlayer.init();
		VoyageSounds.init();
		VoyageSilence.init();
		VoyageCredits.init();
		VoyageEffects.init();
		VoyageScreens.init();
		com.phiro.sabercraft.client.voyage.vehicle.RideClient.init();
		com.phiro.sabercraft.client.voyage.vehicle.Glass.init();
		com.phiro.sabercraft.client.voyage.climb.Climbing.register();
		com.phiro.sabercraft.client.voyage.craft.CraftFeel.init();
		Shoulders.init();
		ClientTickEvents.END_CLIENT_TICK.register(com.phiro.sabercraft.client.voyage.vehicle.Seat::tick);
		com.phiro.sabercraft.client.voyage.flight.FlightClient.init();
		com.phiro.sabercraft.client.voyage.fight.FightClient.init();
		com.phiro.sabercraft.client.voyage.ui.Sheets.init();
		com.phiro.sabercraft.client.voyage.quest.HeightNames.init();
		com.phiro.sabercraft.client.planet.TowerPieces.init();
		com.phiro.sabercraft.client.planet.SlideScene.init();
		com.phiro.sabercraft.client.voyage.quest.Sitting.init();
		com.phiro.sabercraft.client.voyage.quest.NewNotch.init();
	}

	/** Takes everything the server says of that kind. */
	public static void on(String kind, Consumer<CompoundTag> then) {
		if (KINDS.put(kind, then) != null) {
			throw new IllegalStateException("Taken twice: " + kind);
		}
	}

	private static void receive(VoyagePayload payload) {
		Consumer<CompoundTag> then = KINDS.get(payload.kind());

		if (then == null) {
			SaberCraft.LOGGER.warn("Voyage: nobody takes {}", payload.kind());
		} else {
			then.accept(payload.data());
		}
	}

	private static void state(CompoundTag tag) {
		boolean was = active();
		state = tag;
		Set<String> known = new HashSet<>();
		ListTag list = tag.getListOrEmpty("flags");

		for (int i = 0; i < list.size(); i++) {
			known.add(list.getStringOr(i, ""));
		}

		flags = known;
		Map<String, Integer> numbers = new HashMap<>();
		CompoundTag all = tag.getCompoundOrEmpty("counts");
		all.keySet().forEach(name -> numbers.put(name, all.getIntOr(name, 0)));
		counts = numbers;

		if (was && !active()) {
			left();
		}
	}

	private static void tick(Minecraft client) {
		if (client.level == null) {
			// (Back at the title. What the end of a connection leaves to do for the next tick the game may throw away, so it is seen to here, too.)
			if (!state.isEmpty() || FilmPlayer.running()) {
				reset();
			}

			return;
		}

		if (client.player == null) {
			return;
		}

		age++;
		VoyageHud.tick(client);
		FilmPlayer.tick(client);
		VoyageInput.tick(client);
		VoyageSounds.tick(client);
		VoyageSilence.tick(client);
		VoyageEffects.tick(client);
		ActorScene.tick(client);
	}

	private static void left() {
		ActorScene.clear();
		VoyageHud.clear();
		FilmPlayer.clear();
		TalkScreen.close();
		VoyageSilence.clear();
		VoyageCredits.clear();
		VoyageSounds.clear();
		VoyageEffects.clear();
		VoyageInput.clear();
	}

	private static void reset() {
		state = new CompoundTag();
		flags = Set.of();
		counts = Map.of();
		left();
	}

	/** Whether the player is in the second chapter. */
	public static boolean active() {
		return state.getBooleanOr("in", false);
	}

	/** Everything the server told of the chapter (see {@code VoyageSession.tellState}). */
	public static CompoundTag state() {
		return state;
	}

	public static boolean has(String flag) {
		return flags.contains(flag);
	}

	public static Set<String> flags() {
		return flags;
	}

	public static int count(String name) {
		return counts.getOrDefault(name, 0);
	}

	/** Ticks since the game started (for what is drawn). */
	public static int age() {
		return age;
	}

	/** Tells the server what the player does. */
	public static void send(String action, String text, CompoundTag data) {
		if (ClientPlayNetworking.canSend(VoyageActionPayload.TYPE)) {
			ClientPlayNetworking.send(new VoyageActionPayload(action, text, data));
		}
	}

	public static void send(String action, String text) {
		send(action, text, new CompoundTag());
	}

	/** A text of the chapter's script in the player's language. */
	public static Component text(String key) {
		// (While the mod is being made, a text that nobody has written stands in the log.)
		if (FabricLoader.getInstance().isDevelopmentEnvironment() && !Script.has(key) && UNWRITTEN.add(key)) {
			SaberCraft.LOGGER.warn("Voyage: no text for {}", key);
		}

		return Component.translatable(Script.PREFIX + key);
	}

	public static @Nullable Vec3 at(CompoundTag tag) {
		return tag.contains("x") ? new Vec3(tag.getDoubleOr("x", 0.0), tag.getDoubleOr("y", 0.0), tag.getDoubleOr("z", 0.0)) : null;
	}
}
