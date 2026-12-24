package com.phiro.sabercraft.interior;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.ability.AbilityConfig;
import com.phiro.sabercraft.ship.ShipEntity;
import com.phiro.sabercraft.ship.ShipFeatures;
import com.phiro.sabercraft.ship.ShipType;
import com.phiro.sabercraft.ship.Starships;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 14: walkable interiors of the big ships.
 *
 * <p>The rooms are real blocks in a dimension of their own, {@code sabercraft:ship_interiors} (a
 * void with the space sky, see {@code data/sabercraft/dimension}). Each owner gets one plot per
 * ship type with an interior, built once from its {@link InteriorPlan} the first time anyone boards
 * it, and kept from then on: chests keep what is put in them, and a new ship of the same type (after
 * one was shot down) has the same rooms. Plots are 1024 blocks apart: x by owner, z by plan, so the
 * plan of any spot can be told from its coordinates (the client uses that for the ambient sound).
 *
 * <p>Getting on: sneak and use the landed ship (Falcon), stand sneaking below the hangar of a
 * Star Destroyer (its tractor beam lifts you in), or the hangar menu. Getting off: stand a moment on
 * the ramp (Falcon) or the hangar exit (Star Destroyer). The lever at the helm puts the owner into
 * the pilot's seat. Who is aboard is never lost: logging out keeps you in the room, logging in
 * again finds you there, falling out of the rooms puts you back at the entry, and when the ship is
 * destroyed everyone aboard gets out next to the wreck in an escape pod.
 *
 * <p>Plots and the last known place of each ship are saved in {@code sabercraft/interiors.json} in
 * the world folder.
 */
public final class ShipInteriors {
	public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION, SaberCraft.id("ship_interiors"));
	/** Plots are this far apart. */
	public static final int SPACING = 1024;
	/** The floor height of every plot's corner. */
	public static final int BASE_Y = 64;
	/** Standing this many ticks on an exit or lift uses it. */
	static final int EXIT_TICKS = 15;
	static final int LIFT_TICKS = 10;
	/** Phase 28: moving more than this (blocks a tick) on a slow lift is not standing still. */
	static final double SLOW_LIFT_MOVE = 0.06;
	/** Phase 28, for the tests: rides on any lift since the game started. */
	private static int liftRides;

	public static int liftRidesForTest() {
		return liftRides;
	}
	/** Sneaking this many checks (half seconds) below a Star Destroyer's hangar lifts you in. */
	static final int TRACTOR_CHECKS = 3;

	/** Who is aboard which interior. Not saved: rebuilt from where players are. */
	private static final Map<UUID, Aboard> ABOARD = new HashMap<>();
	/** The plots: "owner/type" to its index along x. */
	private static final Map<String, Plot> PLOTS = new HashMap<>();
	/** The next free index per plan. */
	private static final Map<String, Integer> NEXT = new HashMap<>();
	/** Where each ship was last seen: "owner/type". */
	private static final Map<String, Place> PLACES = new HashMap<>();
	/** The ships in the world now, for the tractor beam. */
	private static final Map<String, WeakReference<ShipEntity>> SHIPS = new HashMap<>();
	private static final Map<UUID, Integer> TRACTOR = new HashMap<>();
	/** The last answer to a boarding that did not go (only read by tests). */
	private static @Nullable Component lastRefusal;
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static boolean dirty;
	/** Phase 15: raised whenever a plot is built, so clients in the interiors get the new list. */
	private static int plotRevision = 1;
	/** Which list each player in the interiors was sent last. */
	private static final Map<UUID, Integer> SENT_PLOTS = new HashMap<>();
	private static @Nullable Path file;

	/** A plot: its index along x and whether its rooms have been built (and from which plan version). */
	static final class Plot {
		final int index;
		int version;

		Plot(int index, int version) {
			this.index = index;
			this.version = version;
		}
	}

	/** Where a ship was. */
	record Place(String dimension, double x, double y, double z, float yaw) {
		Vec3 position() {
			return new Vec3(this.x, this.y, this.z);
		}
	}

	/** One player walking around in an interior. */
	static final class Aboard {
		final UUID owner;
		final String type;
		final InteriorPlan plan;
		final BlockPos origin;
		int zoneTicks;
		/** Exits and lifts only work once the player stepped off the one they arrived on. */
		boolean armed;
		/** Phase 28: no lift takes the player before this game time (after a ride on a slow lift). */
		long liftReady;
		/** Phase 28: where the player stood the tick before (to tell standing still on a slow lift). */
		@Nullable Vec3 lastLocal;
		/** Phase 30: the lift's ride is shown on the HUD now (so that its end is sent once). */
		boolean liftShown;
		@Nullable String room;
		/** Phase 23: where the player last stood on firm ground (plot space): one caught in a shaft is set back there. */
		@Nullable Vec3 safe;

		Aboard(UUID owner, String type, InteriorPlan plan, BlockPos origin) {
			this.owner = owner;
			this.type = type;
			this.plan = plan;
			this.origin = origin;
		}

		Vec3 local(Vec3 world) {
			return world.subtract(this.origin.getX(), this.origin.getY(), this.origin.getZ());
		}

		Vec3 world(Vec3 local) {
			return local.add(this.origin.getX(), this.origin.getY(), this.origin.getZ());
		}
	}

	private ShipInteriors() {
	}

	public static void init() {
		ServerLifecycleEvents.SERVER_STARTED.register(ShipInteriors::load);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			save();
			ABOARD.clear();
			PLOTS.clear();
			NEXT.clear();
			PLACES.clear();
			SHIPS.clear();
			TRACTOR.clear();
			SENT_PLOTS.clear();
			file = null;
		});
		ServerTickEvents.END_SERVER_TICK.register(ShipInteriors::tick);
		// Phase 18: the crew's remarks now and then.
		ServerTickEvents.END_SERVER_TICK.register(CrewTalk::tick);
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			CrewTalk.forget(handler.getPlayer().getUUID());
			ABOARD.remove(handler.getPlayer().getUUID());
			TRACTOR.remove(handler.getPlayer().getUUID());
			SENT_PLOTS.remove(handler.getPlayer().getUUID());
		});
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> ABOARD.remove(newPlayer.getUUID()));

		// The rooms are no building site (creative players may still change them).
		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> !protectedFor(level, player)
				// Phase 16: nobody breaks anything from a seat (a gunner's attack key fires the guns).
				&& !(player instanceof ServerPlayer seated && Seats.seat(seated) != null));
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (!isInterior(level) || player.isSpectator()) {
				return InteractionResult.PASS;
			}

			// Phase 16: seats and consoles (on both sides, so the client does not use the item in hand).
			if (!player.isShiftKeyDown() && InteriorSystems.handles(level, hit.getBlockPos(), hit.getLocation())) {
				if (player instanceof ServerPlayer serverPlayer && hand == net.minecraft.world.InteractionHand.MAIN_HAND) {
					InteriorSystems.use(serverPlayer, hit.getBlockPos(), hit.getLocation());
				}

				return InteractionResult.SUCCESS;
			}

			if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
				return InteractionResult.PASS;
			}

			Aboard aboard = ABOARD.get(player.getUUID());

			if (aboard != null && hit.getBlockPos().equals(aboard.origin.offset(aboard.plan.helm()))) {
				serverPlayer.sendOverlayMessage(helm(serverPlayer, aboard));
				return InteractionResult.SUCCESS;
			}

			return InteractionResult.PASS;
		});
		UseItemCallback.EVENT.register((player, level, hand) -> {
			ItemStack stack = player.getItemInHand(hand);

			if (protectedFor(level, player) && (stack.getItem() instanceof BucketItem || stack.getItem() instanceof BoatItem
					|| stack.getItem() instanceof SpawnEggItem)) {
				return InteractionResult.FAIL;
			}

			return InteractionResult.PASS;
		});
	}

	/** Phase 16: the owner of the ship whose interior a player is in, or {@code null}. */
	public static @Nullable UUID ownerOf(ServerPlayer player) {
		Aboard aboard = ABOARD.get(player.getUUID());
		return aboard != null ? aboard.owner : null;
	}

	/** Phase 16: the players in the interior with that plot corner. */
	public static List<ServerPlayer> playersIn(MinecraftServer server, BlockPos origin) {
		List<ServerPlayer> players = new ArrayList<>();

		for (Map.Entry<UUID, Aboard> entry : ABOARD.entrySet()) {
			if (entry.getValue().origin.equals(origin) && server.getPlayerList().getPlayer(entry.getKey()) instanceof ServerPlayer player) {
				players.add(player);
			}
		}

		return players;
	}

	/** Phase 16: the plots someone is in now, with their plans. */
	public static Map<BlockPos, InteriorPlan> plotsInUse() {
		Map<BlockPos, InteriorPlan> plots = new HashMap<>();

		for (Aboard aboard : ABOARD.values()) {
			plots.put(aboard.origin, aboard.plan);
		}

		return plots;
	}

	/** Phase 16: the plot corner of a position in the interiors dimension (with its plan), or {@code null}. */
	public static @Nullable BlockPos originAt(double x, double z) {
		InteriorPlan plan = planAt(x, z);
		return plan != null ? origin(plan, Mth.floor(x / SPACING) - 1) : null;
	}

	/** Whether that level is the interiors dimension (on either side). */
	public static boolean isInterior(Level level) {
		return level.dimension().equals(DIMENSION);
	}

	/** Whether a player may not build there: in an interior, unless in creative mode. */
	public static boolean protectedFor(Level level, @Nullable Player player) {
		return (isInterior(level) || com.phiro.sabercraft.planet.Osmara.is(level)) && (player == null || !player.isCreative());
	}

	/** The plan of a spot in the interiors dimension (from its coordinates), or {@code null}. */
	public static @Nullable InteriorPlan planAt(double x, double z) {
		// Phase 18: the row whose corner is nearest. The Star Destroyer reaches north of its corner
		// (the hangar deck lies at negative z): with the row of the corner south of the spot, the
		// whole hangar deck had no plan, so its shaped barriers were full blocks and nothing there
		// could be clicked (flight control's seats, the hatches, the crew).
		int row = Mth.floor(z / SPACING + 0.5) - 1;
		int index = Mth.floor(x / SPACING) - 1;

		if (row < 0 || index < 0 || row >= InteriorPlan.ALL.size()) {
			return null;
		}

		InteriorPlan plan = InteriorPlan.ALL.get(row);
		double lx = x - (index + 1.0) * SPACING;
		double lz = z - (row + 1.0) * SPACING;

		for (net.minecraft.world.level.levelgen.structure.BoundingBox box : plan.volumes()) {
			if (lx >= box.minX() - 8 && lz >= box.minZ() - 8 && lx <= box.maxX() + 9 && lz <= box.maxZ() + 9) {
				return plan;
			}
		}

		return null;
	}

	/** The corner of a plot. */
	public static BlockPos origin(InteriorPlan plan, int index) {
		return new BlockPos((index + 1) * SPACING, BASE_Y, (plan.row() + 1) * SPACING);
	}

	private static String key(UUID owner, String type) {
		return owner + "/" + type;
	}

	// --- Called from the ships ---------------------------------------------------------------------

	/** Whether the player walks around in the interior of their own ship of that type. */
	public static boolean isAboard(ServerPlayer player, ShipType type) {
		Aboard aboard = ABOARD.get(player.getUUID());
		return aboard != null && aboard.owner.equals(player.getUUID()) && aboard.type.equals(type.id());
	}

	/** How many players are aboard that ship's interior. */
	public static int aboardCount(UUID owner, ShipType type) {
		int count = 0;

		for (Aboard aboard : ABOARD.values()) {
			if (aboard.owner.equals(owner) && aboard.type.equals(type.id())) {
				count++;
			}
		}

		return count;
	}

	/** Where the ship of an owner is now (every half second while it is in the world). */
	public static void remember(UUID owner, ShipEntity ship) {
		if (ShipFeatures.of(ship.ship()).interior() == null) {
			return;
		}

		String key = key(owner, ship.ship().id());
		SHIPS.put(key, new WeakReference<>(ship));
		Place old = PLACES.get(key);
		Place now = new Place(ship.level().dimension().identifier().toString(), ship.getX(), ship.getY(), ship.getZ(), ship.getYRot());

		if (old == null || !old.dimension().equals(now.dimension()) || old.position().distanceToSqr(now.position()) > 4.0
				|| Math.abs(Mth.wrapDegrees(old.yaw() - now.yaw())) > 10.0F) {
			PLACES.put(key, now);
			dirty = true;
		}
	}

	/** Sneak-use on a landed ship: aboard it. */
	public static void boardFromOutside(ServerPlayer player, ShipEntity ship) {
		Component message = boardShip(player, ship, false);

		if (message != null) {
			lastRefusal = message;
			player.sendOverlayMessage(message);
		}
	}

	/**
	 * How close the owner has to be for the hangar button to take them aboard where the ship is;
	 * from further away the button calls the ship first (see Starships). The Star Destroyer
	 * hovers high above, so it reaches further.
	 */
	public static double reachSqr(ShipType type) {
		return Math.max(48.0 * 48.0, Starships.boardRangeSqr(type));
	}

	/** The hangar's "interior" button: aboard the own ship, from close by or from its cockpit. */
	public static Component enterOwn(ServerPlayer player, ShipType type) {
		ShipEntity ship = Starships.ship(player);

		if (ShipFeatures.of(type).interior() == null) {
			return Component.translatableWithFallback("sabercraft.interior.none", "This ship has no rooms to walk around in.");
		}

		if (isInterior(player.level())) {
			return Component.translatableWithFallback("sabercraft.interior.already_aboard", "You are already aboard.");
		}

		if (ship == null || ship.ship() != type || ship.level() != player.level() || player.getVehicle() != ship && ship.distanceToSqr(player) > reachSqr(type)) {
			lastRefusal = Component.translatableWithFallback("sabercraft.interior.too_far", "Your ship has to be close by.");
			return lastRefusal;
		}

		Component message = boardShip(player, ship, player.getVehicle() == ship);

		if (message != null) {
			lastRefusal = message;
		}

		return message != null ? message : Component.translatableWithFallback("sabercraft.interior.welcome", "Welcome aboard.");
	}

	/** The ship was destroyed: everyone aboard gets out in an escape pod, next to the wreck. */
	public static void shipLost(MinecraftServer server, UUID owner, ShipType type, ServerLevel level, Vec3 pos) {
		String key = key(owner, type.id());
		PLACES.put(key, new Place(level.dimension().identifier().toString(), pos.x, pos.y, pos.z, 0.0F));
		SHIPS.remove(key);
		dirty = true;
		List<ServerPlayer> crew = new ArrayList<>();

		for (Map.Entry<UUID, Aboard> entry : ABOARD.entrySet()) {
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());

			if (player != null && entry.getValue().owner.equals(owner) && entry.getValue().type.equals(type.id())) {
				crew.add(player);
			}
		}

		int i = 0;

		for (ServerPlayer player : crew) {
			ABOARD.remove(player.getUUID());
			double angle = i++ * 2.4;
			double distance = ShipFeatures.of(type).hullBoxes().stream().mapToDouble(box -> Math.max(box.getXsize(), box.getZsize())).max().orElse(4.0) * 0.6
					+ 3.0;
			Vec3 spot = safeSpot(level, pos.add(Math.cos(angle) * distance, 1.0, Math.sin(angle) * distance));
			teleport(player, level, spot, player.getYRot());
			fairLanding(player, spot, level);
			player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 100, 4));
			player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200));
			player.sendOverlayMessage(Component.translatableWithFallback("sabercraft.interior.escape_pod",
					"The ship is lost! An escape pod brought you down next to the wreck."));
		}
	}

	// --- Boarding and leaving ----------------------------------------------------------------------

	/** Boards the player into the ship's interior; returns the message, or null when all went well (the welcome is sent). */
	static @Nullable Component boardShip(ServerPlayer player, ShipEntity ship, boolean fromCockpit) {
		AbilityConfig config = AbilityConfig.get();
		InteriorPlan plan = InteriorPlan.of(ShipFeatures.of(ship.ship()).interior());
		ServerLevel interiors = player.level().getServer().getLevel(DIMENSION);

		if (plan == null) {
			return Component.translatableWithFallback("sabercraft.interior.none", "This ship has no rooms to walk around in.");
		}

		if (!config.shipInteriors || interiors == null) {
			return Component.translatableWithFallback("sabercraft.interior.disabled", "Ship interiors are turned off on this server.");
		}

		boolean owner = ship.owner().equals(player.getUUID());

		if (!owner && !config.shipInteriorGuests) {
			return Component.translatableWithFallback("sabercraft.interior.owner_only", "Only the owner may come aboard.");
		}

		if (ship.wrecked() || !ship.isAlive()) {
			return null;
		}

		if (!ship.canWalkAboard()) {
			return Component.translatableWithFallback("sabercraft.interior.slow_down", "Slow down first, then you can walk aboard.");
		}

		if (ship.pilot() != null && ship.pilot() != player) {
			return Component.translatableWithFallback("sabercraft.interior.in_flight", "The ship is being flown. Ask the pilot to land.");
		}

		if (player.getVehicle() != null) {
			player.stopRiding();
		}

		remember(ship.owner(), ship);
		BlockPos origin = plot(interiors, ship.owner(), plan);
		Vec3 local = plan.entry();
		float yaw = plan.entryYaw();

		if (fromCockpit && !plan.lifts().isEmpty() && plan.id().equals("star_destroyer")) {
			// From the pilot's seat of a Star Destroyer straight onto its bridge.
			InteriorPlan.Lift bridge = plan.lifts().get(0);
			local = bridge.arrival();
			yaw = bridge.yaw();
		}

		Aboard aboard = new Aboard(ship.owner(), ship.ship().id(), plan, origin);
		ABOARD.put(player.getUUID(), aboard);
		teleport(player, interiors, aboard.world(local), yaw);
		player.connection.send(new ClientboundSoundPacket(sound("ship.ramp"), SoundSource.NEUTRAL, player.getX(), player.getY(), player.getZ(), 0.7F, 1.0F,
				player.getRandom().nextLong()));
		player.sendOverlayMessage(Component.translatableWithFallback("sabercraft.interior.welcome_ship", "Welcome aboard %s.",
				Component.translatableWithFallback(ship.ship().translationKey(), ship.ship().displayName())));
		return null;
	}

	/** Off the ship, next to it (or where it was last seen). */
	static void leave(ServerPlayer player, Aboard aboard) {
		MinecraftServer server = player.level().getServer();
		ABOARD.remove(player.getUUID());
		String key = key(aboard.owner, aboard.type);
		WeakReference<ShipEntity> reference = SHIPS.get(key);
		ShipEntity ship = reference != null ? reference.get() : null;
		ServerLevel level = null;
		Vec3 pos = null;
		float yaw = 0.0F;

		if (ship != null && !ship.isRemoved() && ship.level() instanceof ServerLevel shipLevel) {
			level = shipLevel;
			pos = ship.position();
			yaw = ship.getYRot();
		} else {
			Place place = PLACES.get(key);
			ServerPlayer owner = server.getPlayerList().getPlayer(aboard.owner);
			Starships.Parked parked = owner != null ? Starships.parked(owner) : null;

			if (parked != null && parked.ship().equals(aboard.type)) {
				place = new Place(parked.dimension(), parked.x(), parked.y(), parked.z(), parked.yaw());
			}

			if (place != null) {
				Identifier id = Identifier.tryParse(place.dimension());
				level = id != null ? server.getLevel(ResourceKey.create(Registries.DIMENSION, id)) : null;
				pos = place.position();
				yaw = place.yaw();
			}
		}

		if (level == null || pos == null || level.dimension().equals(DIMENSION)) {
			toSpawn(player);
			return;
		}

		ShipType type = ShipType.byId(aboard.type).orElse(ShipType.FALCON);
		Vec3 wanted = ShipFeatures.toWorld(exitSpot(aboard.plan), pos, yaw, 0.0F, 0.0);
		Vec3 spot = safeSpot(level, wanted);
		teleport(player, level, spot, yaw + 180.0F);
		fairLanding(player, spot, level);
		level.playSound(null, spot.x, spot.y, spot.z, sound("ship.ramp"), SoundSource.NEUTRAL, 0.6F, 1.1F);

		if (type.capital()) {
			player.sendOverlayMessage(Component.translatableWithFallback("sabercraft.interior.lowered", "The tractor beam lowers you down."));
		}
	}

	/** Where people get off, in ship space: behind the Falcon's ramp, below a Star Destroyer's hangar. */
	static Vec3 exitSpot(InteriorPlan plan) {
		return plan.id().equals("star_destroyer") ? new Vec3(0.0, -1.0, 2.0) : new Vec3(1.5, 0.2, -8.0);
	}

	/** The world spawn, when the ship cannot be found at all. */
	private static void toSpawn(ServerPlayer player) {
		ServerLevel overworld = player.level().getServer().overworld();
		BlockPos spawn = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				overworld.getRespawnData().globalPos().pos());
		teleport(player, overworld, Vec3.atBottomCenterOf(spawn), player.getYRot());
		player.sendOverlayMessage(Component.translatableWithFallback("sabercraft.interior.no_ship", "Your ship could not be found. You are back at the spawn."));
	}

	/** The helm lever: the owner takes the controls. */
	static Component helm(ServerPlayer player, Aboard aboard) {
		if (!aboard.owner.equals(player.getUUID())) {
			ServerPlayer owner = player.level().getServer().getPlayerList().getPlayer(aboard.owner);
			return Component.translatableWithFallback("sabercraft.interior.helm_owner", "Only %s can fly this ship.",
					owner != null ? owner.getDisplayName() : Component.literal("?"));
		}

		ShipType type = ShipType.byId(aboard.type).orElse(null);
		ShipEntity ship = type != null ? Starships.ship(player) : null;

		if (ship == null || ship.ship() != type || ship.wrecked() || !(ship.level() instanceof ServerLevel shipLevel)) {
			return Component.translatableWithFallback("sabercraft.interior.helm_offline", "The ship does not answer. Leave by the ramp.");
		}

		ABOARD.remove(player.getUUID());
		teleport(player, shipLevel, ship.position().add(0.0, 1.0, 0.0), ship.getYRot());
		return Starships.takeHelm(player, ship);
	}

	// --- Every tick --------------------------------------------------------------------------------

	private static void tick(MinecraftServer server) {
		ServerLevel interiors = server.getLevel(DIMENSION);

		if (interiors != null) {
			// Players who got here some other way (logged in here, a command): find their plot.
			for (ServerPlayer player : List.copyOf(interiors.players())) {
				Aboard aboard = ABOARD.get(player.getUUID());

				if (aboard == null) {
					adopt(player);
				} else if (player.tickCount % 10 == 0) {
					// Phase 16: moved to another plot (a command, a test): that plot is theirs now.
					BlockPos here = originAt(player.getX(), player.getZ());

					if (here != null && !here.equals(aboard.origin)) {
						ABOARD.remove(player.getUUID());
						adopt(player);
					}
				}
			}
		}

		ABOARD.entrySet().removeIf(entry -> {
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			return player == null || !isInterior(player.level());
		});

		for (Map.Entry<UUID, Aboard> entry : List.copyOf(ABOARD.entrySet())) {
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());

			if (player != null && player.isAlive()) {
				walk(player, entry.getValue());
			}
		}

		if (server.getTickCount() % 10 == 0) {
			tractor(server);
		}

		if (interiors != null) {
			sendPlots(interiors);
		}

		if (dirty && server.getTickCount() % 600 == 0) {
			save();
		}
	}

	/**
	 * Phase 15: tells every modded client in the interiors where the built plots are (when it came
	 * in, and whenever a plot was built), so it draws their detailed rooms and outer hulls.
	 */
	private static void sendPlots(ServerLevel interiors) {
		SENT_PLOTS.keySet().removeIf(id -> !(interiors.getPlayerByUUID(id) instanceof ServerPlayer));
		com.phiro.sabercraft.network.InteriorPlotsPayload payload = null;

		for (ServerPlayer player : interiors.players()) {
			Integer sent = SENT_PLOTS.get(player.getUUID());

			if (sent != null && sent == plotRevision) {
				continue;
			}

			SENT_PLOTS.put(player.getUUID(), plotRevision);

			if (!net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(player, com.phiro.sabercraft.network.InteriorPlotsPayload.TYPE)) {
				continue;
			}

			if (payload == null) {
				payload = plotsPayload();
			}

			net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, payload);
		}
	}

	static com.phiro.sabercraft.network.InteriorPlotsPayload plotsPayload() {
		List<com.phiro.sabercraft.network.InteriorPlotsPayload.Plot> list = new ArrayList<>();

		for (Map.Entry<String, Plot> entry : PLOTS.entrySet()) {
			String[] parts = entry.getKey().split("/", 2);

			if (parts.length == 2 && entry.getValue().version > 0) {
				list.add(new com.phiro.sabercraft.network.InteriorPlotsPayload.Plot(parts[1], entry.getValue().index, entry.getValue().version));
			}
		}

		return new com.phiro.sabercraft.network.InteriorPlotsPayload(list);
	}

	/** A player in the interiors without a known plot: the plot their position is in, or off to the spawn. */
	private static void adopt(ServerPlayer player) {
		InteriorPlan plan = planAt(player.getX(), player.getZ());
		int index = Mth.floor(player.getX() / SPACING) - 1;

		if (plan != null) {
			for (Map.Entry<String, Plot> entry : PLOTS.entrySet()) {
				String[] parts = entry.getKey().split("/", 2);

				if (entry.getValue().index == index && parts.length == 2 && parts[1].equals(plan.id())) {
					try {
						Aboard aboard = new Aboard(UUID.fromString(parts[0]), parts[1], plan, origin(plan, index));
						// Phase 18: someone who logs in aboard an interior built from an older plan got to
						// keep its old blocks (it was rebuilt only when someone came aboard from outside):
						// old full barriers then stood where the new plan has none, invisible walls.
						renew((ServerLevel) player.level(), entry.getValue(), plan, aboard.origin, player);
						ABOARD.put(player.getUUID(), aboard);
						return;
					} catch (IllegalArgumentException ignored) {
						break;
					}
				}
			}
		}

		if (!player.isCreative() && !player.isSpectator()) {
			toSpawn(player);
		}
	}

	/** Phase 23: one who fell into a shaft is set back where they last stood (or on the nearest platform). */
	static void catchFall(ServerPlayer player, Aboard aboard, Vec3 local) {
		ServerLevel level = (ServerLevel) player.level();
		Vec3 back = aboard.safe;

		if (back == null || !standsFirm(level, aboard.world(back))) {
			back = aboard.plan.pitRescue(local);
		}

		teleport(player, level, aboard.world(back), player.getYRot());
		player.setDeltaMovement(Vec3.ZERO);
		player.hurtMarked = true;
		player.resetFallDistance();
		aboard.safe = back;
		player.connection.send(new ClientboundSoundPacket(sound("ship.lift"), SoundSource.NEUTRAL, player.getX(), player.getY(), player.getZ(), 0.7F, 1.35F,
				player.getRandom().nextLong()));
		player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("sabercraft.interior.caught"));
	}

	private static int roofsLeft;

	/** Phase 24: for the tests: how often someone was set back off a roof. */
	public static int roofsLeftForTest() {
		return roofsLeft;
	}

	/** Phase 24: for the tests: {@link #standsFirm}. */
	public static boolean standsFirmForTest(ServerLevel level, Vec3 at) {
		return standsFirm(level, at);
	}

	/** Phase 23: whether there is something firm under the feet at that spot (world space). */
	static boolean standsFirm(ServerLevel level, Vec3 at) {
		AABB under = new AABB(at.x - 0.25, at.y - 0.2, at.z - 0.25, at.x + 0.25, at.y - 0.01, at.z + 0.25);
		AABB body = new AABB(at.x - 0.3, at.y + 0.01, at.z - 0.3, at.x + 0.3, at.y + 1.8, at.z + 0.3);
		return !level.noBlockCollision(null, under) && level.noBlockCollision(null, body);
	}

	/** Phase 23: whether the middle of the feet is over something firm (not only the edge of the body). */
	static boolean overFloor(ServerLevel level, Vec3 at) {
		return !level.noBlockCollision(null, new AABB(at.x - 0.05, at.y - 0.2, at.z - 0.05, at.x + 0.05, at.y - 0.01, at.z + 0.05));
	}

	/** Exits, lifts, room names and the safety net under the rooms. */
	private static void walk(ServerPlayer player, Aboard aboard) {
		Vec3 local = aboard.local(player.position());

		if (local.y < -6.0 && !player.isSpectator()) {
			// Fell out (a creative player broke a floor, an ender pearl): back to the entry.
			teleport(player, (ServerLevel) player.level(), aboard.world(aboard.plan.entry()), aboard.plan.entryYaw());
			player.resetFallDistance();
			return;
		}

		// Phase 23: fell into an open shaft (the reactor's, off a bridge without a railing): caught by a
		// repulsor field and set back, unhurt, where one last stood (a fall there is never the end).
		if (!player.isSpectator() && !player.isCreative() && aboard.plan.pit(local, player.fallDistance)) {
			catchFall(player, aboard, local);
			return;
		}

		// Phase 24: nobody walks on a roof (the bridge's, a wall's top between rooms): whoever stands
		// there somehow (thrown, pushed, a jump nobody foresaw) is back at once where they last stood
		// in a room. The rooms themselves are closed (the walk test finds no way up); this only
		// makes sure of it.
		if (!player.isSpectator() && !player.isCreative() && player.onGround() && aboard.plan.onRoof(local)) {
			ServerLevel level = (ServerLevel) player.level();
			Vec3 back = aboard.safe != null && standsFirm(level, aboard.world(aboard.safe)) ? aboard.safe : aboard.plan.entry();
			teleport(player, level, aboard.world(back), player.getYRot());
			player.setDeltaMovement(Vec3.ZERO);
			player.hurtMarked = true;
			player.resetFallDistance();
			roofsLeft++;
			return;
		}

		// (Only where the middle of the feet is over the floor: set back onto an edge, one fell again.)
		if (player.onGround() && player.tickCount % 2 == 0 && !aboard.plan.pit(local, 0.0) && !aboard.plan.onRoof(local)
				&& overFloor((ServerLevel) player.level(), player.position())) {
			aboard.safe = local;
		}

		AABB exit = null;
		InteriorPlan.Lift lift = null;

		for (AABB area : aboard.plan.exits()) {
			if (area.contains(local)) {
				exit = area;
			}
		}

		for (InteriorPlan.Lift candidate : aboard.plan.lifts()) {
			if (candidate.area().contains(local)) {
				lift = candidate;
			}
		}

		// Phase 28: on a slow lift (the reactor's) only standing still counts, and not while it rests after a ride.
		Vec3 last = aboard.lastLocal;
		aboard.lastLocal = local;
		long now = player.level().getGameTime();

		if (exit == null && lift != null && lift.slow()) {
			double moved = last == null ? 0.0 : Math.hypot(local.x - last.x, local.z - last.z);

			if (now < aboard.liftReady) {
				aboard.zoneTicks = 0;
				liftShown(player, aboard, -1, lift, local);
				return;
			}

			// (Phase 33: a hit's push (a blaster bolt) does not count as stepping off: one who stands
			// on it under fire is taken all the same, as long as they stay on its pad.)
			if (moved > SLOW_LIFT_MOVE && player.hurtTime == 0) {
				aboard.zoneTicks = Math.max(0, aboard.zoneTicks - 2);
				liftShown(player, aboard, aboard.zoneTicks > 0 ? aboard.zoneTicks : -1, lift, local);
				return;
			}
		}

		if (exit == null && lift == null) {
			aboard.armed = true;
			aboard.zoneTicks = 0;
			liftShown(player, aboard, -1, null, local);
		} else if (aboard.armed && !player.isSpectator()) {
			aboard.zoneTicks++;

			if (exit == null && lift != null && lift.slow() && aboard.zoneTicks == 1) {
				// Phase 28: the lift wakes (a soft hum and a word): it goes if one stays.
				// (Phase 30: the word, the way it goes and how far along the ride is are on the HUD now.)
				player.connection.send(new ClientboundSoundPacket(sound("ship.lift"), SoundSource.NEUTRAL, player.getX(), player.getY(), player.getZ(), 0.25F,
						0.6F, player.getRandom().nextLong()));
			}

			if (exit == null && lift != null && lift.slow() && aboard.zoneTicks < lift.ticks()) {
				liftShown(player, aboard, aboard.zoneTicks, lift, local);

				if (aboard.zoneTicks % 10 == 5) {
					// Phase 30: the lift hums on while it goes (rising and falling a little with the way).
					player.connection.send(new ClientboundSoundPacket(sound("ship.lift"), SoundSource.NEUTRAL, player.getX(), player.getY(), player.getZ(), 0.16F,
							lift.arrival().y < local.y ? 0.55F : 0.7F, player.getRandom().nextLong()));
				}
			}

			if (exit != null && aboard.zoneTicks >= EXIT_TICKS) {
				// Phase 19: the story's ships lead where the story goes (the Falcon's ramp into the
				// Star Destroyer's airlock), not out into the world.
				if (com.phiro.sabercraft.story.Stories.exit(player)) {
					aboard.armed = false;
					aboard.zoneTicks = 0;
					return;
				}

				leave(player, aboard);
				return;
			}

			if (lift != null && aboard.zoneTicks >= (lift.slow() ? lift.ticks() : LIFT_TICKS)) {
				aboard.armed = false;
				aboard.zoneTicks = 0;

				// Phase 26: a story may keep it shut (the lift to the bridge in the finale): not again
				// until one has stepped out of it.
				if (com.phiro.sabercraft.story.Story.liftRefused(player, lift.arrival())) {
					return;
				}

				if (lift.slow()) {
					// Phase 30: the HUD shows the arrival a moment.
					liftShown(player, aboard, lift.ticks(), lift, local);
					aboard.liftShown = false;
				}

				teleport(player, (ServerLevel) player.level(), aboard.world(lift.arrival()), lift.yaw());
				player.connection.send(new ClientboundSoundPacket(sound("ship.lift"), SoundSource.NEUTRAL, player.getX(), player.getY(), player.getZ(), 0.6F,
						1.0F, player.getRandom().nextLong()));
				aboard.liftReady = now + lift.cooldown();
				aboard.lastLocal = null;
				liftRides++;
				return;
			}
		}

		if (player.tickCount % 5 == 0) {
			InteriorPlan.Room room = aboard.plan.room(local);
			String id = room != null ? room.id() : null;

			if (id != null && !id.equals(aboard.room)) {
				player.sendOverlayMessage(roomName(aboard.plan, id));
			}

			aboard.room = id;
		}
	}

	/**
	 * Phase 30: tells the player's HUD how far along the slow lift's ride is ({@code ticks} of its
	 * ticks; -1 none: sent once when it ends).
	 */
	private static void liftShown(ServerPlayer player, Aboard aboard, int ticks, InteriorPlan.@Nullable Lift lift, Vec3 local) {
		if (ticks < 0 && !aboard.liftShown || !ServerPlayNetworking.canSend(player, com.phiro.sabercraft.network.LiftPayload.TYPE)) {
			return;
		}

		aboard.liftShown = ticks >= 0;
		int total = lift != null && lift.slow() ? lift.ticks() : 1;
		boolean down = lift != null && lift.arrival().y < local.y;
		ServerPlayNetworking.send(player, new com.phiro.sabercraft.network.LiftPayload(ticks, total, down));
	}

	/** The name of a room, for the overlay. */
	public static Component roomName(InteriorPlan plan, String room) {
		String fallback = room.substring(0, 1).toUpperCase(Locale.ROOT) + room.substring(1).replace('_', ' ');
		return Component.translatableWithFallback("sabercraft.interior.room." + plan.id() + "." + room, fallback);
	}

	/** Sneaking below a Star Destroyer's hangar: the tractor beam lifts you in. */
	private static void tractor(MinecraftServer server) {
		if (!AbilityConfig.get().shipInteriors) {
			return;
		}

		SHIPS.values().removeIf(reference -> reference.get() == null || reference.get().isRemoved());
		java.util.Set<UUID> beamed = new java.util.HashSet<>();

		for (WeakReference<ShipEntity> reference : List.copyOf(SHIPS.values())) {
			ShipEntity ship = reference.get();

			if (ship == null || !ship.ship().capital() || ship.wrecked() || ship.pilot() != null && ship.speed() > 0.05
					|| !(ship.level() instanceof ServerLevel level)) {
				continue;
			}

			Vec3 hangar = ShipFeatures.toWorld(new Vec3(0.0, 0.0, 2.0), ship.position(), ship.getYRot(), 0.0F, 0.0);

			for (ServerPlayer player : List.copyOf(level.players())) {
				double dx = player.getX() - hangar.x;
				double dz = player.getZ() - hangar.z;
				double below = hangar.y - player.getY();

				if (!player.isShiftKeyDown() || player.getVehicle() != null || dx * dx + dz * dz > 7.0 * 7.0 || below < 0.5 || below > 40.0) {
					continue;
				}

				beamed.add(player.getUUID());
				int checks = TRACTOR.merge(player.getUUID(), 1, Integer::sum);
				level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 6, 0.6, 1.2, 0.6, 0.02);

				if (checks >= TRACTOR_CHECKS) {
					TRACTOR.remove(player.getUUID());
					Component message = boardShip(player, ship, false);

					if (message != null) {
						lastRefusal = message;
						player.sendOverlayMessage(message);
					}
				} else {
					player.sendOverlayMessage(Component.translatableWithFallback("sabercraft.interior.tractor", "Tractor beam locked on..."));
				}
			}
		}

		TRACTOR.keySet().retainAll(beamed);
	}

	// --- Plots -------------------------------------------------------------------------------------

	/** The corner of the owner's plot for that plan, built if it is new (or its plan is newer). */
	static BlockPos plot(ServerLevel interiors, UUID owner, InteriorPlan plan) {
		String key = key(owner, plan.id());
		Plot plot = PLOTS.get(key);

		if (plot == null) {
			int index = NEXT.getOrDefault(plan.id(), 0);
			NEXT.put(plan.id(), index + 1);
			plot = new Plot(index, 0);
			PLOTS.put(key, plot);
			dirty = true;
		}

		BlockPos origin = origin(plan, plot.index);

		if (plot.version == 0) {
			build(interiors, plan, origin);
			plot.version = plan.version();
			plotRevision++;
			dirty = true;
			save();
		} else if (plot.version != plan.version() && nobodyAboard(origin)) {
			// Phase 15: an interior from an older plan is rebuilt the next time someone comes aboard
			// (and nobody is inside); what was stored in its chests and barrels moves into the new ones.
			int moved = rebuild(interiors, plan, origin);
			SaberCraft.LOGGER.info("Rebuilt the {} interior at {} from plan version {} to {} ({} item stacks moved)", plan.id(), origin,
					plot.version, plan.version(), moved);
			plot.version = plan.version();
			plotRevision++;
			dirty = true;
			save();
		}

		return origin;
	}

	/**
	 * Phase 18: rebuilds a plot from an older plan for a player found inside it (if nobody else is
	 * aboard), and puts the player at the entry if the new rooms have something where they stand.
	 */
	private static void renew(ServerLevel interiors, Plot plot, InteriorPlan plan, BlockPos origin, ServerPlayer player) {
		if (plot.version == 0 || plot.version == plan.version() || !nobodyAboard(origin)) {
			return;
		}

		int moved = rebuild(interiors, plan, origin);
		SaberCraft.LOGGER.info("Rebuilt the {} interior at {} from plan version {} to {} for a player found aboard ({} item stacks moved)", plan.id(),
				origin, plot.version, plan.version(), moved);
		plot.version = plan.version();
		plotRevision++;
		dirty = true;
		save();

		if (!player.isSpectator() && !interiors.noCollision(player, player.getBoundingBox().deflate(0.01))) {
			Vec3 entry = Vec3.atLowerCornerOf(origin).add(plan.entry());
			player.teleportTo(entry.x, entry.y, entry.z);
		}
	}

	private static boolean nobodyAboard(BlockPos origin) {
		for (Aboard aboard : ABOARD.values()) {
			if (aboard.origin.equals(origin)) {
				return false;
			}
		}

		return true;
	}

	/** Loads the chunks of a box (in plot space) around a plot corner. */
	private static void load(ServerLevel interiors, BlockPos origin, net.minecraft.world.level.levelgen.structure.BoundingBox box) {
		for (int cx = (origin.getX() + box.minX() - 2) >> 4; cx <= (origin.getX() + box.maxX() + 2) >> 4; cx++) {
			for (int cz = (origin.getZ() + box.minZ() - 2) >> 4; cz <= (origin.getZ() + box.maxZ() + 2) >> 4; cz++) {
				interiors.getChunk(cx, cz);
			}
		}
	}

	/** Builds a plan into its plot (loading its chunks). Returns how many blocks were set. */
	static int build(ServerLevel interiors, InteriorPlan plan, BlockPos origin) {
		for (net.minecraft.world.level.levelgen.structure.BoundingBox box : plan.volumes()) {
			load(interiors, origin, box);
		}

		InteriorBuilder builder = new InteriorBuilder(interiors, origin);
		plan.build(builder);
		return builder.placed();
	}

	/**
	 * Phase 15: clears an interior built from an older plan and builds the current one in its place.
	 * Everything in its containers is moved into the containers of the new rooms (in order); what
	 * does not fit is set down at the entry. Returns how many item stacks were moved.
	 */
	static int rebuild(ServerLevel interiors, InteriorPlan plan, BlockPos origin) {
		List<ItemStack> stored = new ArrayList<>();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		net.minecraft.world.level.block.state.BlockState air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
		int flags = net.minecraft.world.level.block.Block.UPDATE_CLIENTS | net.minecraft.world.level.block.Block.UPDATE_KNOWN_SHAPE
				| net.minecraft.world.level.block.Block.UPDATE_SUPPRESS_DROPS;

		for (net.minecraft.world.level.levelgen.structure.BoundingBox box : plan.clearVolumes()) {
			load(interiors, origin, box);

			for (int x = box.minX(); x <= box.maxX(); x++) {
				for (int y = box.minY(); y <= box.maxY(); y++) {
					for (int z = box.minZ(); z <= box.maxZ(); z++) {
						pos.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);

						if (interiors.getBlockState(pos).isAir()) {
							continue;
						}

						if (interiors.getBlockEntity(pos) instanceof net.minecraft.world.Container container) {
							for (int slot = 0; slot < container.getContainerSize(); slot++) {
								ItemStack stack = container.removeItemNoUpdate(slot);

								if (!stack.isEmpty()) {
									stored.add(stack);
								}
							}
						}

						interiors.setBlock(pos, air, flags);
					}
				}
			}
		}

		build(interiors, plan, origin);
		int moved = stored.size();

		if (stored.isEmpty()) {
			return 0;
		}

		for (net.minecraft.world.level.levelgen.structure.BoundingBox box : plan.volumes()) {
			for (int x = box.minX(); x <= box.maxX() && !stored.isEmpty(); x++) {
				for (int y = box.minY(); y <= box.maxY() && !stored.isEmpty(); y++) {
					for (int z = box.minZ(); z <= box.maxZ() && !stored.isEmpty(); z++) {
						pos.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);

						if (interiors.getBlockEntity(pos) instanceof net.minecraft.world.Container container) {
							for (int slot = 0; slot < container.getContainerSize() && !stored.isEmpty(); slot++) {
								if (container.getItem(slot).isEmpty()) {
									container.setItem(slot, stored.removeFirst());
								}
							}

							container.setChanged();
						}
					}
				}
			}
		}

		Vec3 entry = Vec3.atLowerCornerOf(origin).add(plan.entry());

		for (ItemStack stack : stored) {
			net.minecraft.world.entity.item.ItemEntity item = new net.minecraft.world.entity.item.ItemEntity(interiors, entry.x, entry.y + 0.5, entry.z, stack);
			item.setDeltaMovement(Vec3.ZERO);
			interiors.addFreshEntity(item);
		}

		return moved;
	}

	/**
	 * Phase 19: the corner of a ship of the story (an owner of its own per player, so it is never
	 * their real ship), built if it is new or from an older plan.
	 */
	public static BlockPos storyPlot(MinecraftServer server, UUID owner, String type) {
		InteriorPlan plan = InteriorPlan.of(type);
		ServerLevel interiors = server.getLevel(DIMENSION);

		if (plan == null || interiors == null) {
			throw new IllegalStateException("No interiors for the story: " + type);
		}

		return plot(interiors, owner, plan);
	}

	/** Phase 19: puts a player aboard a ship of the story at a place (plot space). */
	public static void storyBoard(ServerPlayer player, UUID owner, String type, Vec3 local, float yaw) {
		MinecraftServer server = player.level().getServer();
		InteriorPlan plan = InteriorPlan.of(type);
		ServerLevel interiors = server.getLevel(DIMENSION);

		if (plan == null || interiors == null) {
			return;
		}

		if (player.getVehicle() != null) {
			player.stopRiding();
		}

		BlockPos origin = plot(interiors, owner, plan);
		Aboard aboard = new Aboard(owner, type, plan, origin);
		ABOARD.put(player.getUUID(), aboard);
		teleport(player, interiors, aboard.world(local), yaw);
		player.setDeltaMovement(Vec3.ZERO);
	}

	/** Phase 15: rebuilds a plot from the current plan now (only for tests). */
	public static int rebuildForTest(MinecraftServer server, BlockPos origin, String plan) {
		InteriorPlan p = InteriorPlan.of(plan);
		ServerLevel interiors = server.getLevel(DIMENSION);
		return p == null || interiors == null ? -1 : rebuild(interiors, p, origin);
	}

	/** Phase 15: marks the owner's plot as built from an older plan (only for tests). */
	public static void agePlotForTest(UUID owner, String plan, int version) {
		Plot plot = PLOTS.get(key(owner, plan));

		if (plot != null) {
			plot.version = version;
		}
	}

	// --- Helpers -----------------------------------------------------------------------------------

	static void teleport(ServerPlayer player, ServerLevel level, Vec3 pos, float yaw) {
		player.teleport(new TeleportTransition(level, pos, Vec3.ZERO, yaw, 0.0F, TeleportTransition.DO_NOTHING));
		player.resetFallDistance();
	}

	/** A free spot for a player near {@code wanted}: never inside blocks. */
	static Vec3 safeSpot(ServerLevel level, Vec3 wanted) {
		for (int ring = 0; ring <= 6; ring++) {
			for (int dy = 0; dy <= 6; dy++) {
				for (int step = 0; step < Math.max(1, ring * 8); step++) {
					double angle = step * Math.PI * 2.0 / Math.max(1, ring * 8);
					Vec3 spot = new Vec3(Math.floor(wanted.x + Math.cos(angle) * ring) + 0.5, Math.floor(wanted.y) + dy,
							Math.floor(wanted.z + Math.sin(angle) * ring) + 0.5);
					AABB body = new AABB(spot.x - 0.3, spot.y, spot.z - 0.3, spot.x + 0.3, spot.y + 1.8, spot.z + 0.3);

					if (level.isInWorldBounds(BlockPos.containing(spot)) && level.noCollision(body) && !level.containsAnyLiquid(body)) {
						return spot;
					}
				}
			}
		}

		return wanted;
	}

	/** Far above the ground (below a hovering Star Destroyer): float down instead of falling. */
	static void fairLanding(ServerPlayer player, Vec3 spot, ServerLevel level) {
		BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(spot));

		if (spot.y - ground.getY() > 3.0) {
			player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 600));
		}
	}

	public static net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> sound(String name) {
		return net.minecraft.core.Holder.direct(net.minecraft.sounds.SoundEvent.createVariableRangeEvent(SaberCraft.id(name)));
	}

	// --- Saving ------------------------------------------------------------------------------------

	private static void load(MinecraftServer server) {
		PLOTS.clear();
		NEXT.clear();
		PLACES.clear();
		file = server.getWorldPath(LevelResource.ROOT).resolve("sabercraft").resolve("interiors.json");

		if (!Files.isRegularFile(file)) {
			return;
		}

		try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			JsonObject root = GSON.fromJson(reader, JsonObject.class);

			if (root == null) {
				return;
			}

			JsonObject plots = root.has("plots") ? root.getAsJsonObject("plots") : new JsonObject();

			for (String key : plots.keySet()) {
				JsonObject plot = plots.getAsJsonObject(key);
				PLOTS.put(key, new Plot(plot.get("index").getAsInt(), plot.has("version") ? plot.get("version").getAsInt() : 0));
			}

			JsonObject next = root.has("next") ? root.getAsJsonObject("next") : new JsonObject();

			for (String key : next.keySet()) {
				NEXT.put(key, next.get(key).getAsInt());
			}

			// Never hand out an index twice, even if "next" was lost.
			for (Map.Entry<String, Plot> entry : PLOTS.entrySet()) {
				String plan = entry.getKey().substring(entry.getKey().indexOf('/') + 1);
				NEXT.merge(plan, entry.getValue().index + 1, Math::max);
			}

			JsonObject places = root.has("ships") ? root.getAsJsonObject("ships") : new JsonObject();

			for (String key : places.keySet()) {
				JsonObject place = places.getAsJsonObject(key);
				PLACES.put(key, new Place(place.get("dimension").getAsString(), place.get("x").getAsDouble(), place.get("y").getAsDouble(),
						place.get("z").getAsDouble(), place.get("yaw").getAsFloat()));
			}
		} catch (IOException | RuntimeException error) {
			SaberCraft.LOGGER.warn("Could not read the ship interiors from {}", file, error);
		}

		dirty = false;
	}

	/** Writes the plots and ship places (when something changed). */
	public static void save() {
		if (file == null || !dirty) {
			return;
		}

		JsonObject root = new JsonObject();
		JsonObject plots = new JsonObject();
		PLOTS.forEach((key, plot) -> {
			JsonObject value = new JsonObject();
			value.addProperty("index", plot.index);
			value.addProperty("version", plot.version);
			plots.add(key, value);
		});
		root.add("plots", plots);
		JsonObject next = new JsonObject();
		NEXT.forEach(next::addProperty);
		root.add("next", next);
		JsonObject places = new JsonObject();
		PLACES.forEach((key, place) -> {
			JsonObject value = new JsonObject();
			value.addProperty("dimension", place.dimension());
			value.addProperty("x", place.x());
			value.addProperty("y", place.y());
			value.addProperty("z", place.z());
			value.addProperty("yaw", place.yaw());
			places.add(key, value);
		});
		root.add("ships", places);

		try {
			Files.createDirectories(file.getParent());
			Path temp = file.resolveSibling("interiors.json.tmp");

			try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
				GSON.toJson(root, writer);
			}

			Files.move(temp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
			dirty = false;
		} catch (IOException error) {
			SaberCraft.LOGGER.warn("Could not save the ship interiors to {}", file, error);
		}
	}

	// --- For the tests -----------------------------------------------------------------------------

	/** The corner of the owner's plot for that plan, building it if needed. */
	public static @Nullable BlockPos plotForTest(MinecraftServer server, UUID owner, String plan) {
		ServerLevel interiors = server.getLevel(DIMENSION);
		InteriorPlan interior = InteriorPlan.of(plan);
		return interiors != null && interior != null ? plot(interiors, owner, interior) : null;
	}

	/** The owner and type of the interior the player is in, or {@code null}. */
	public static @Nullable String aboardKey(ServerPlayer player) {
		Aboard aboard = ABOARD.get(player.getUUID());
		return aboard != null ? key(aboard.owner, aboard.type) : null;
	}

	/** Takes the player off the ship as if they had walked down the ramp. */
	public static boolean leaveForTest(ServerPlayer player) {
		Aboard aboard = ABOARD.get(player.getUUID());

		if (aboard == null) {
			return false;
		}

		leave(player, aboard);
		return true;
	}

	/** Uses the helm lever as the player. */
	public static @Nullable Component helmForTest(ServerPlayer player) {
		Aboard aboard = ABOARD.get(player.getUUID());
		return aboard != null ? helm(player, aboard) : null;
	}

	/** Boards the ship from outside and returns why not, or {@code null} when it went. */
	public static @Nullable Component boardForTest(ServerPlayer player, ShipEntity ship) {
		return boardShip(player, ship, false);
	}

	/** The last answer to a boarding that did not go, for tests. */
	public static @Nullable Component lastRefusalForTest() {
		return lastRefusal;
	}

	/** Runs the tractor beam check now. */
	public static void tractorForTest(MinecraftServer server) {
		tractor(server);
	}
}
