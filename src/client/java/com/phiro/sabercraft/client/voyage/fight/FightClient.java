package com.phiro.sabercraft.client.voyage.fight;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.ability.SaberAbilityClient;
import com.phiro.sabercraft.client.lang.KeyNames;
import com.phiro.sabercraft.client.story.StoryClient;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageInput;
import com.phiro.sabercraft.network.VoyageActorsPayload;
import com.phiro.sabercraft.saber.SaberVariant;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.vehicle.Craft;

/**
 * Phase 34: the fights and the Force of the second chapter on the client: what the server tells of
 * them, what the keys do there, and what one bumps into (people a little, crates and lifts wholly).
 */
public final class FightClient {
	/** What the server last told of the fight ({@code Battle.tell}). */
	static CompoundTag told = new CompoundTag();
	/** How sure each enemy is of the player (percent), by actor. */
	static final Map<Integer, Integer> MINDS = new HashMap<>();
	static float seen;
	static int age;

	private static boolean braced;
	private static boolean lampHeld;
	private static int lampTicks;
	private static boolean pullHeld;
	private static boolean jumpWas;
	private static boolean leapt;
	/** For how many ticks more the second press of the jump key counts while the leap is not ready yet. */
	private static int leapWanted;
	private static final int LEAP_KEPT = 6;
	private static int airTicks;
	/** Where each solid actor was a tick ago, for who stands on it. */
	private static final Map<Integer, Vec3> WAS = new HashMap<>();
	private static final Identifier WADES = SaberCraft.id("voyage_wades");
	private static int slipAge = 100;
	private static int swingAge = 100;

	private FightClient() {
	}

	public static void init() {
		VoyageClient.on("fight", tag -> {
			told = tag;
			MINDS.clear();
			ListTag minds = tag.getListOrEmpty("minds");

			for (int i = 0; i < minds.size(); i++) {
				CompoundTag one = minds.getCompoundOrEmpty(i);
				MINDS.put(one.getIntOr("id", 0), one.getIntOr("mind", 0));
			}
		});
		FightFx.init();
		FightScene.init();
		ForceScene.init();
		FightHud.init();
		// Before Minecraft reads the clicks (the key that swaps the hands is the bacta here).
		ClientTickEvents.START_CLIENT_TICK.register(FightClient::before);
		ClientTickEvents.END_CLIENT_TICK.register(FightClient::tick);
	}

	/** The key for the bacta: the one that swaps the hands otherwise (there is nothing to swap here). */
	static KeyMapping healKey() {
		return Minecraft.getInstance().options.keySwapOffhand;
	}

	private static void before(Minecraft client) {
		if (!VoyageClient.active() || client.player == null) {
			return;
		}

		boolean pressed = false;

		while (healKey().consumeClick()) {
			pressed = true;
		}

		if (pressed && VoyageInput.free(client)) {
			VoyageClient.send("heal", "");
		}
	}

	private static void tick(Minecraft client) {
		if (!client.isPaused()) {
			HeldBlades.tick(client);
			FilmPose.tick(client);
		}

		if (!VoyageClient.active() || client.player == null || client.level == null) {
			if (!told.isEmpty()) {
				clear();
			} else if (client.player != null) {
				wade(client.player, false);
			}

			return;
		}

		if (client.isPaused()) {
			return;
		}

		age++;
		seen += (told.getIntOr("seen", 0) / 100.0F - seen) * 0.35F;
		FightFx.tick(client);
		FightHud.tick(client);
		FightScene.tick(client);
		ForceScene.tick(client);
		ForceHand.tick(client, pullHeld, ForceScene.weight());
		carry(client);
		fists(client);
		leap(client);
		climb(client);
	}

	private static void clear() {
		if (Minecraft.getInstance().player != null) {
			wade(Minecraft.getInstance().player, false);
		}

		told = new CompoundTag();
		MINDS.clear();
		WAS.clear();
		seen = 0.0F;
		FightFx.clear();
		FightScene.clear();
		ForceScene.clear();
		ForceHand.clear();
	}

	// --- Keys ---------------------------------------------------------------------------------------------------

	/** Whether the keys of the Force and the whirl are this chapter's now ({@code SaberAbilityClient} asks). */
	public static boolean takesKeys() {
		return VoyageClient.active();
	}

	/** Those keys, every tick: what is pressed is told to the server, which knows what it does. */
	public static void keys(Minecraft client, LocalPlayer player, boolean guarding) {
		boolean free = VoyageInput.free(client) && !guarding;

		if (clicked(SaberAbilityClient.PUSH_KEY) && free && VoyageClient.has("skill.push")) {
			force("push", 0);
			ForceHand.push();
		}

		clicked(SaberAbilityClient.PULL_KEY);
		boolean pull = SaberAbilityClient.PULL_KEY.isDown() && free && VoyageClient.has("skill.pull");

		if (pull != pullHeld) {
			pullHeld = pull;
			force(pull ? "pull" : "release", 0);
		}

		if (clicked(SaberAbilityClient.SPIN_KEY) && free && VoyageClient.has("up.throw")) {
			VoyageClient.send("throw", "");
		}

		if (clicked(SaberAbilityClient.JUMP_KEY) && free) {
			tryLeap(client, player);
		}

		clicked(SaberAbilityClient.GRIP_KEY);
		boolean lamp = SaberAbilityClient.GRIP_KEY.isDown() && free && VoyageClient.has("skill.lamplight");

		if (lamp != lampHeld) {
			lampHeld = lamp;
			lampTicks = 0;
			force(lamp ? "lamp" : "lamp.off", 0);
		} else if (lamp) {
			lampTicks++;
		}
	}

	/** Keys that need no blade in the hand: the guard key braces, the dash key slips aside. */
	private static void fists(Minecraft client) {
		boolean on = VoyageClient.has("tmp.fists") && VoyageInput.free(client);
		boolean brace = on && SaberAbilityClient.GUARD_KEY.isDown();

		if (brace != braced) {
			braced = brace;
			VoyageClient.send("brace", brace ? "on" : "off");
		}

		slipAge++;
		swingAge++;
	}

	/** The attack key with an empty hand while someone is after the player: the blade first. */
	public static void draw(Minecraft client) {
		if ((told.getBooleanOr("hunted", false) || told.getBooleanOr("fight", false)) && SaberVariant.canHold(client.player.getInventory().getItem(0))) {
			client.player.getInventory().setSelectedSlot(0);
		}
	}

	/** Whether the player fights with bare hands now. */
	public static boolean fists() {
		return VoyageClient.has("tmp.fists");
	}

	/** An arm goes through the air (not at every click of whoever clicks away). */
	public static void swings() {
		if (swingAge > 8) {
			swingAge = 0;
			FightFx.sound("voyage.fist_swing", 0.7F, 1.1F, null);
		}
	}

	/** The dash key without a blade. */
	public static void slip(Minecraft client, LocalPlayer player) {
		if (slipAge > 24 && VoyageInput.free(client) && player.onGround()) {
			slipAge = 0;
			var input = player.input.keyPresses;
			double side = (input.left() ? 1.0 : 0.0) - (input.right() ? 1.0 : 0.0);
			double ahead = (input.forward() ? 1.0 : 0.0) - (input.backward() ? 1.0 : 0.0);

			if (side == 0.0 && ahead == 0.0) {
				ahead = -1.0;
			}

			Vec3 look = Vec3.directionFromRotation(0.0F, player.getYRot());
			Vec3 way = new Vec3(look.x * ahead + look.z * side, 0.0, look.z * ahead - look.x * side).normalize().scale(0.72);
			player.setDeltaMovement(way.x, 0.16, way.z);
			VoyageClient.send("slip", "");
			FightFx.sound("voyage.fist_swing", 0.8F, 0.8F, null);
		}
	}

	static boolean clicked(KeyMapping key) {
		boolean clicked = false;

		while (key.consumeClick()) {
			clicked = true;
		}

		return clicked;
	}

	private static void force(String what, int value) {
		CompoundTag tag = new CompoundTag();
		tag.putInt("value", value);
		VoyageClient.send("force", what, tag);
	}

	/** A hand of water does not hold anybody back: one goes through it as over land. */
	private static void wade(LocalPlayer player, boolean shallow) {
		AttributeInstance pace = player.getAttribute(Attributes.WATER_MOVEMENT_EFFICIENCY);

		if (pace != null && pace.hasModifier(WADES) != shallow) {
			if (shallow) {
				pace.addTransientModifier(new AttributeModifier(WADES, 1.0, AttributeModifier.Operation.ADD_VALUE));
			} else {
				pace.removeModifier(WADES);
			}
		}
	}

	/** Out of the water over an edge a block above it: it is enough to go on against it. */
	private static void climb(Minecraft client) {
		LocalPlayer player = client.player;
		wade(player, player.isInWater() && player.getFluidHeight(FluidTags.WATER) < 0.6);

		if (!player.isInWater() || !player.horizontalCollision || player.getVehicle() != null || !client.options.keyUp.isDown() || !VoyageInput.free(client)) {
			return;
		}

		AABB here = player.getBoundingBox();
		AABB ahead = here.move(Vec3.directionFromRotation(0.0F, player.getYRot()).scale(0.4));

		for (double up = 0.5; up <= 1.8; up += 0.1) {
			if (client.level.noCollision(player, ahead.move(0.0, up, 0.0)) && client.level.noCollision(player, here.move(0.0, up, 0.0))) {
				Vec3 way = player.getDeltaMovement();
				player.setDeltaMovement(way.x, Math.max(way.y, 0.45), way.z);
				return;
			}
		}
	}

	/** The jump key once more in the air. */
	private static void leap(Minecraft client) {
		LocalPlayer player = client.player;
		boolean jump = client.options.keyJump.isDown();
		// (Whoever hangs on a ladder has a hold as well.)
		boolean held = player.onGround() || player.onClimbable();
		airTicks = held ? 0 : airTicks + 1;

		if (held) {
			leapt = false;
			leapWanted = 0;
		}

		if (jump && !jumpWas && airTicks > 2) {
			leapWanted = LEAP_KEPT;
		}

		if (leapWanted > 0) {
			// (Pressed a moment too soon after the last one: it comes as soon as the strength is back, and nobody has to press twice.)
			leapWanted = leapWanted > 1 && ForceScene.leapWaits() ? leapWanted - 1 : 0;

			if (leapWanted == 0 && VoyageInput.free(client)) {
				tryLeap(client, player);
			}
		}

		jumpWas = jump;
	}

	private static void tryLeap(Minecraft client, LocalPlayer player) {
		if (leapt || !VoyageClient.has("skill.leap") || player.isInWater() || player.getVehicle() != null || VoyageClient.has("tmp.silence") || ForceScene.leapWaits() || SaberAbilityClient.stamina() < 14.0F) {
			return;
		}

		leapt = !player.onGround();
		Vec3 aim = ForceScene.ledge();
		Vec3 speed = com.phiro.sabercraft.voyage.force.Leap.speed(player.position(), player.getLookAngle(), aim, VoyageClient.has("up.leap2"));
		player.setDeltaMovement(speed);
		player.resetFallDistance();
		CompoundTag tag = new CompoundTag();
		VoyageClient.send("force", "leap", tag);
		FightScene.leapt(player.position());
	}

	/** How much lower everything else at the top begins while a boss's strength stands there. */
	public static float foot() {
		return FightHud.foot();
	}

	// --- What one bumps into -----------------------------------------------------------------------------------------

	private static AABB box(ActorView actor) {
		float s = actor.def.scale();
		double r = actor.def.radius() * s;
		Vec3 at = Vec3.atLowerCornerOf(ActorScene.origin()).add(actor.x, actor.y, actor.z);
		return new AABB(at.x - r, at.y, at.z - r, at.x + r, at.y + actor.def.height() * s, at.z + r);
	}

	/** The solid things of the chapter in a part of the world, for the player's steps ({@code EntityCollideMixin}). */
	public static List<VoxelShape> solids(AABB area, List<VoxelShape> known) {
		if (!VoyageClient.active() || FilmPlayer.running()) {
			return known;
		}

		List<VoxelShape> all = null;

		for (ActorView actor : ActorScene.actors()) {
			// (A boat has a deck of its own shape, and takes one along by itself: CraftFeel.)
			if (actor.flag(VoyageActorsPayload.SOLID) && !Craft.carries(actor.def.look())) {
				AABB box = box(actor);

				if (box.intersects(area.inflate(1.0E-7))) {
					if (all == null) {
						all = new ArrayList<>(known);
					}

					all.add(Shapes.create(box));
				}
			}
		}

		return all == null ? known : all;
	}

	/** Whoever stands on a moving thing goes with it; and nobody stands inside of anybody. */
	private static void carry(Minecraft client) {
		LocalPlayer player = client.player;

		if (FilmPlayer.running() || player.isSpectator() || player.getVehicle() != null) {
			WAS.clear();
			return;
		}

		AABB me = player.getBoundingBox();

		for (ActorView actor : ActorScene.actors()) {
			if (actor.flag(VoyageActorsPayload.SOLID) && !Craft.carries(actor.def.look())) {
				AABB box = box(actor);
				Vec3 now = new Vec3(actor.x, actor.y, actor.z);
				Vec3 was = WAS.put(actor.id, now);

				if (was != null) {
					Vec3 moved = now.subtract(was);
					AABB before = box.move(moved.scale(-1.0));
					boolean on = Math.abs(me.minY - before.maxY) < 0.12 && me.maxX > before.minX && me.minX < before.maxX && me.maxZ > before.minZ && me.minZ < before.maxZ;

					if (on && moved.lengthSqr() > 1.0E-7 && moved.lengthSqr() < 4.0) {
						player.move(MoverType.SHULKER_BOX, new Vec3(moved.x, 0.0, moved.z));
						player.setPos(player.getX(), box.maxY, player.getZ());
						player.setOnGround(true);
						player.resetFallDistance();
						me = player.getBoundingBox();
						continue;
					}
				}

				if (me.deflate(0.02).intersects(box)) {
					// Something moved into the player: out at the nearer side.
					double left = box.maxX - me.minX;
					double right = me.maxX - box.minX;
					double back = box.maxZ - me.minZ;
					double front = me.maxZ - box.minZ;
					double up = box.maxY - me.minY;
					double least = Math.min(Math.min(left, right), Math.min(back, front));

					if (up < 0.5) {
						player.setPos(player.getX(), box.maxY, player.getZ());
					} else if (least == left) {
						player.move(MoverType.SHULKER_BOX, new Vec3(Math.min(0.4, left), 0.0, 0.0));
					} else if (least == right) {
						player.move(MoverType.SHULKER_BOX, new Vec3(-Math.min(0.4, right), 0.0, 0.0));
					} else if (least == back) {
						player.move(MoverType.SHULKER_BOX, new Vec3(0.0, 0.0, Math.min(0.4, back)));
					} else {
						player.move(MoverType.SHULKER_BOX, new Vec3(0.0, 0.0, -Math.min(0.4, front)));
					}

					me = player.getBoundingBox();
				}

				continue;
			}

			if (actor.pose == Actor.Pose.DOWN || actor.pose == Actor.Pose.LIE || actor.def.radius() < 0.15F || actor.def.radius() * actor.def.scale() > 1.6F) {
				continue;
			}

			if (Craft.list(Craft.kind(actor.def.look()), Craft.number(actor.def.look()), actor.state()).length > 0) {
				// What has walls and a floor of its own (a lift, a boat) lets one stand in the middle of it.
				continue;
			}

			Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
			double dx = player.getX() - corner.x - actor.x;
			double dz = player.getZ() - corner.z - actor.z;
			double dy = player.getY() - corner.y - actor.y;
			double room = actor.def.radius() * actor.def.scale() + 0.32;
			double off = Math.hypot(dx, dz);

			if (off < room && off > 1.0E-3 && dy > -1.7 && dy < actor.def.height() * actor.def.scale() - 0.1) {
				// Through one's own people one gets: they step aside.
				boolean own = actor.flag(VoyageActorsPayload.FRIEND) && actor.flag(VoyageActorsPayload.LED);
				double push = Math.min(0.12, (room - off) * 0.35) * (own ? 0.25 : 1.0);
				player.push(dx / off * push, 0.0, dz / off * push);
			}
		}

		WAS.keySet().removeIf(id -> ActorScene.actor(id) == null);
	}

	/** How long the blade has been held up (ticks), -1: it is not. */
	static int lamp() {
		return lampHeld ? lampTicks : -1;
	}

	/** The blade in the player's own view: held up while it is a lamp ({@code SaberCombat}). */
	public static com.phiro.sabercraft.client.combat.FirstPersonPose hand(com.phiro.sabercraft.client.combat.FirstPersonPose pose, float partial) {
		return VoyageClient.active() ? ForceScene.hand(pose, partial) : pose;
	}

	/** The Focus key of the first chapter ({@code StoryClient} passes it on). */
	public static void focus() {
		VoyageClient.send("focus", "");
	}

	static KeyMapping focusKey() {
		return StoryClient.FOCUS_KEY;
	}

	static String keyName(KeyMapping key) {
		return KeyNames.of(key).getString();
	}

	/** Whether it stands beside the crosshair what the Force can do there now. */
	public static boolean labels() {
		return ForceScene.labels();
	}
}
