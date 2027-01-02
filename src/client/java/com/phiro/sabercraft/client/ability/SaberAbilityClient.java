package com.phiro.sabercraft.client.ability;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.platform.InputConstants;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.ability.DodgeDirection;
import com.phiro.sabercraft.ability.SaberAbility;
import com.phiro.sabercraft.ability.SaberManeuver;
import com.phiro.sabercraft.ability.StyleTraits;
import com.phiro.sabercraft.client.SaberCraftClient;
import com.phiro.sabercraft.client.combat.CombatLibrary;
import com.phiro.sabercraft.client.combat.CombatMove;
import com.phiro.sabercraft.client.combat.CombatState;
import com.phiro.sabercraft.client.combat.CombatStyle;
import com.phiro.sabercraft.client.effect.SaberEffects;
import com.phiro.sabercraft.client.saber.SaberHandState;
import com.phiro.sabercraft.client.saber.SaberTracker;
import com.phiro.sabercraft.client.sound.SaberSounds;
import com.phiro.sabercraft.network.AbilityCooldownPayload;
import com.phiro.sabercraft.network.AbilityEventPayload;
import com.phiro.sabercraft.network.AbilitySettingsPayload;
import com.phiro.sabercraft.network.SaberFinisherPayload;
import com.phiro.sabercraft.network.StaminaPayload;
import com.phiro.sabercraft.saber.SaberVariant;
import com.phiro.sabercraft.network.UseAbilityPayload;

/**
 * Client side of the abilities: the keys, the animations and sounds when an ability is used, and
 * the cooldown display.
 *
 * <p>The keys only send a request. The server decides, and tells every client that can see the
 * player what happened, so everybody sees the same spin or push. Your own animation starts right
 * on the key press, so it feels instant on a server with lag; the server's answer is then only
 * used for the cooldown.
 */
public final class SaberAbilityClient {
	public static final Identifier MOVE_PUSH = SaberCraft.id("force_push");
	public static final Identifier MOVE_DASH = SaberCraft.id("dash");
	public static final Identifier MOVE_GRIP = SaberCraft.id("force_grip");
	/** The shot from the stun blaster in Ezra Bridger's hilt (Phase 10). */
	public static final Identifier MOVE_HILT_SHOT = SaberCraft.id("imp_blast");
	public static final Identifier MOVE_PULL = SaberCraft.id("force_pull");
	public static final Identifier MOVE_JUMP = SaberCraft.id("force_jump");

	public static final KeyMapping GUARD_KEY = key("guard", InputConstants.KEY_R);
	public static final KeyMapping SPIN_KEY = key("spin", InputConstants.KEY_Z);
	public static final KeyMapping PUSH_KEY = key("push", InputConstants.KEY_B);
	public static final KeyMapping DASH_KEY = key("dash", InputConstants.KEY_LALT);
	public static final KeyMapping GRIP_KEY = key("grip", InputConstants.KEY_H);
	public static final KeyMapping PULL_KEY = key("pull", InputConstants.KEY_J);
	public static final KeyMapping JUMP_KEY = key("jump", InputConstants.KEY_K);

	/** Upward speed of the force jump at strength 1, about five blocks high. */
	private static final double JUMP_SPEED = 0.95;

	/** Ticks after a predicted use in which the server's start event for yourself is skipped. */
	private static final int PREDICTION_TICKS = 20;

	private static final Map<SaberAbility, Cooldown> COOLDOWNS = new EnumMap<>(SaberAbility.class);
	private static final Map<SaberAbility, Integer> PREDICTED = new EnumMap<>(SaberAbility.class);
	private static boolean guardSent;
	/** The server ended the stance while the key was still held: wait for a release. */
	private static boolean guardBlocked;
	private static int ticks;
	/** The server's settings, or the defaults until a server with SaberCraft sent them. */
	private static AbilitySettingsPayload settings = AbilitySettingsPayload.NONE;
	private static float stamina;
	private static boolean gripSent;
	/** Who holds whom with the force grip: holder entity id to target entity id, with the age. */
	private static final Map<Integer, int[]> GRIPS = new HashMap<>();

	private SaberAbilityClient() {
	}

	/** A cooldown as shown in the HUD. */
	public record Cooldown(int left, int total) {
	}

	private static KeyMapping key(String name, int key) {
		return new KeyMapping("key.sabercraft." + name, InputConstants.Type.KEYSYM, key, SaberCraftClient.KEY_CATEGORY);
	}

	public static void init() {
		KeyMappingHelper.registerKeyMapping(GUARD_KEY);
		KeyMappingHelper.registerKeyMapping(SPIN_KEY);
		KeyMappingHelper.registerKeyMapping(PUSH_KEY);
		KeyMappingHelper.registerKeyMapping(DASH_KEY);
		KeyMappingHelper.registerKeyMapping(GRIP_KEY);
		KeyMappingHelper.registerKeyMapping(PULL_KEY);
		KeyMappingHelper.registerKeyMapping(JUMP_KEY);
		ClientTickEvents.END_CLIENT_TICK.register(SaberAbilityClient::tick);
		ClientPlayNetworking.registerGlobalReceiver(AbilityEventPayload.TYPE, (payload, context) -> onEvent(context.client(), payload));
		ClientPlayNetworking.registerGlobalReceiver(SaberFinisherPayload.TYPE, (payload, context) -> {
			if (context.client().level != null && context.client().level.getEntity(payload.attackerId()) instanceof LivingEntity attacker
					&& context.client().level.getEntity(payload.targetId()) instanceof LivingEntity target) {
				SaberEffects.onFinisher(attacker, target);
			}
		});
		ClientPlayNetworking.registerGlobalReceiver(AbilityCooldownPayload.TYPE, (payload, context) ->
				COOLDOWNS.put(payload.ability(), new Cooldown(payload.ticks(), Math.max(1, payload.total()))));
		ClientPlayNetworking.registerGlobalReceiver(AbilitySettingsPayload.TYPE, (payload, context) -> {
			settings = payload;
			stamina = payload.staminaMax();
			ManeuverController.setSpeedScale(payload.dodgeSpeed());
		});
		ClientPlayNetworking.registerGlobalReceiver(StaminaPayload.TYPE, (payload, context) -> stamina = payload.stamina());
		ClientTickEvents.START_CLIENT_TICK.register(ManeuverController::tick);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			reset();
			settings = AbilitySettingsPayload.NONE;
			ManeuverController.setSpeedScale(1.0F);
		});
		// No attacks while the stance is up, the server would ignore them anyway.
		ClientPreAttackCallback.EVENT.register((client, player, clicks) -> guardSent);
		HudElementRegistry.addLast(SaberCraft.id("ability_cooldowns"), new AbilityHud());
	}

	public static @Nullable Cooldown cooldown(SaberAbility ability) {
		return COOLDOWNS.get(ability);
	}

	public static boolean isGuarding() {
		return guardSent;
	}

	/** Whether your own force grip holds something right now. */
	public static boolean isGripping() {
		Minecraft client = Minecraft.getInstance();
		return client.player != null && GRIPS.containsKey(client.player.getId());
	}

	/** The stamina the server last sent. */
	public static float stamina() {
		return stamina;
	}

	/** Phase 32, for the tests: lines the ability HUD drew (the stamina, a cooldown), summed over frames. */
	public static int hudLinesForTest() {
		return AbilityHud.drawn;
	}

	/** Most stamina, 0 if the server has none (turned off, or no SaberCraft on the server). */
	public static float maxStamina() {
		return settings.staminaMax();
	}

	/** Stamina the ability would cost now, as the server counts it. */
	public static float cost(SaberAbility ability, LocalPlayer player) {
		return switch (ability) {
			case DASH -> settings.cost(ability) * StyleTraits.of(SaberVariant.styleOf(player.getMainHandItem())).dodgeCost();
			default -> settings.cost(ability);
		};
	}

	public static KeyMapping keyOf(SaberAbility ability) {
		return switch (ability) {
			case GUARD -> GUARD_KEY;
			case SPIN -> SPIN_KEY;
			case PUSH -> PUSH_KEY;
			case DASH -> DASH_KEY;
			case GRIP -> GRIP_KEY;
			case PULL -> PULL_KEY;
			case JUMP -> JUMP_KEY;
		};
	}

	/** Forgets all cooldowns, for tests that reset the server side as well. */
	public static void resetForTests() {
		reset();
	}

	private static void reset() {
		COOLDOWNS.clear();
		PREDICTED.clear();
		ManeuverController.reset();
		guardSent = false;
		guardBlocked = false;
		gripSent = false;
		GRIPS.clear();
	}

	private static void tick(Minecraft client) {
		ticks++;
		COOLDOWNS.replaceAll((ability, cooldown) -> new Cooldown(Math.max(0, cooldown.left() - 1), cooldown.total()));
		LocalPlayer player = client.player;

		if (player == null) {
			drain();
			return;
		}

		boolean lit = litSaber(player);
		boolean screenOpen = client.gui.screen() != null;
		boolean wantGuard = GUARD_KEY.isDown() && lit && !screenOpen && player.isAlive();

		if (!GUARD_KEY.isDown()) {
			guardBlocked = false;
		}

		if (wantGuard && !guardSent && !guardBlocked && ready(SaberAbility.GUARD) && rested(player, SaberAbility.GUARD)) {
			if (send(player, SaberAbility.GUARD, true)) {
				guardSent = true;
				setGuarding(player, true);
				PREDICTED.put(SaberAbility.GUARD, ticks);
			}
		} else if (!wantGuard && guardSent) {
			guardSent = false;
			send(player, SaberAbility.GUARD, false);
			setGuarding(player, false);
		}

		// Phase 34: in the second chapter the Force and the thrown blade are its own (it tells the server).
		if (com.phiro.sabercraft.client.voyage.fight.FightClient.takesKeys()) {
			com.phiro.sabercraft.client.voyage.fight.FightClient.keys(client, player, guardSent);

			if (lit || !com.phiro.sabercraft.client.voyage.fight.FightClient.fists()) {
				trigger(client, player, DASH_KEY, SaberAbility.DASH, lit);
			} else if (DASH_KEY.consumeClick()) {
				com.phiro.sabercraft.client.voyage.fight.FightClient.slip(client, player);
			}

			while (GUARD_KEY.consumeClick()) {
			}

			return;
		}

		// The grip is held like the stance; the server picks the target and starts the animation.
		boolean wantGrip = GRIP_KEY.isDown() && lit && !screenOpen && player.isAlive() && !guardSent;

		if (wantGrip && !gripSent && ready(SaberAbility.GRIP) && rested(player, SaberAbility.GRIP)) {
			gripSent = send(player, SaberAbility.GRIP, true);
		} else if (!wantGrip && gripSent) {
			gripSent = false;
			send(player, SaberAbility.GRIP, false);
		}

		while (GRIP_KEY.consumeClick()) {
		}

		tickGrips(client);
		trigger(client, player, SPIN_KEY, SaberAbility.SPIN, lit);
		trigger(client, player, PULL_KEY, SaberAbility.PULL, lit);
		trigger(client, player, JUMP_KEY, SaberAbility.JUMP, lit);
		trigger(client, player, PUSH_KEY, SaberAbility.PUSH, lit);
		trigger(client, player, DASH_KEY, SaberAbility.DASH, lit);
		// Clicks of the guard key itself are not needed, only whether it is held.
		while (GUARD_KEY.consumeClick()) {
		}
	}

	private static void drain() {
		for (SaberAbility ability : SaberAbility.values()) {
			while (keyOf(ability).consumeClick()) {
			}
		}
	}

	private static void trigger(Minecraft client, LocalPlayer player, KeyMapping key, SaberAbility ability, boolean lit) {
		boolean pressed = false;

		while (key.consumeClick()) {
			pressed = true;
		}

		if (!pressed || client.gui.screen() != null || !player.isAlive() || guardSent || gripSent) {
			return;
		}

		if (!lit) {
			player.sendOverlayMessage(Component.translatable("sabercraft.ability.no_saber"));
			return;
		}

		if (!ready(ability)) {
			return;
		}

		if (!rested(player, ability)) {
			player.sendOverlayMessage(Component.translatable("sabercraft.ability.exhausted"));
			return;
		}

		int data = 0;

		if (ability == SaberAbility.JUMP && !player.onGround()) {
			return;
		}

		if (ability == SaberAbility.DASH) {
			Input input = player.input.keyPresses;
			data = DodgeDirection.fromInput(input.forward(), input.backward(), input.left(), input.right()).ordinal();
		}

		if (send(player, ability, true, data)) {
			// The pull needs the server to pick the target; everything else starts right away.
			if (ability != SaberAbility.PULL) {
				PREDICTED.put(ability, ticks);
				start(player, ability, data);
			}
		}
	}

	/** Enough stamina for the ability, so the server will not refuse it. */
	private static boolean rested(LocalPlayer player, SaberAbility ability) {
		return settings.staminaMax() <= 0.0F || stamina >= cost(ability, player);
	}

	private static boolean ready(SaberAbility ability) {
		Cooldown cooldown = COOLDOWNS.get(ability);
		return cooldown == null || cooldown.left() <= 0;
	}

	private static boolean send(LocalPlayer player, SaberAbility ability, boolean pressed) {
		return send(player, ability, pressed, 0);
	}

	private static boolean send(LocalPlayer player, SaberAbility ability, boolean pressed, int data) {
		if (!ClientPlayNetworking.canSend(UseAbilityPayload.TYPE)) {
			if (pressed) {
				player.sendOverlayMessage(Component.translatable("sabercraft.ability.no_server"));
			}

			return false;
		}

		ClientPlayNetworking.send(new UseAbilityPayload(ability, pressed, data));
		return true;
	}

	/** A lit saber in the main hand, the hand the server checks. */
	private static boolean litSaber(LivingEntity entity) {
		SaberHandState state = SaberTracker.INSTANCE.state(entity, InteractionHand.MAIN_HAND);
		return state != null && state.isActive() && state.extension(1.0F) > 0.8F;
	}

	private static void onEvent(Minecraft client, AbilityEventPayload payload) {
		if (client.level == null || !(client.level.getEntity(payload.entityId()) instanceof LivingEntity entity)) {
			return;
		}

		boolean self = entity == client.player;

		switch (payload.event()) {
			case START -> {
				Integer predicted = PREDICTED.get(payload.ability());

				if (self && predicted != null && ticks - predicted <= PREDICTION_TICKS) {
					PREDICTED.remove(payload.ability());
					return;
				}

				if (payload.ability() == SaberAbility.GUARD) {
					setGuarding(entity, true);
				} else {
					start(entity, payload.ability(), payload.data());
				}
			}
			case STOP -> {
				if (payload.ability() == SaberAbility.GRIP) {
					GRIPS.remove(entity.getId());
					CombatState combat = SaberTracker.INSTANCE.combat(entity);

					if (combat != null && combat.move() != null && MOVE_GRIP.equals(combat.move().id())) {
						combat.stop(SaberTracker.INSTANCE.time(0.0F));
					}

					return;
				}

				setGuarding(entity, false);

				if (self && guardSent) {
					guardSent = false;
					guardBlocked = true;
				}
			}
			case DEFLECT -> {
				boolean precise = payload.data() == 1;
				play(entity, precise ? SaberSounds.PARRY : SaberSounds.CLASH, precise ? 0.9F : 0.75F, 1.15F);
				SaberEffects.onBlock(entity, precise, null);
				CombatState combat = SaberTracker.INSTANCE.combat(entity);

				if (combat != null && combat.isGuarding()) {
					react(entity, style -> precise ? style.parry() : style.guardHit());
				}
			}
			case BLOCK, PARRY -> {
				boolean parry = payload.event() == AbilityEventPayload.Event.PARRY;
				play(entity, parry ? SaberSounds.PARRY : SaberSounds.CLASH, parry ? 1.0F : 0.85F);
				SaberEffects.onBlock(entity, parry, attacker(entity, payload));
				react(entity, style -> parry ? style.parry() : style.guardHit());
			}
			case GUARD_BREAK -> {
				// The block took more than the stamina left: the stance is gone and the blade knocked aside.
				setGuarding(entity, false);

				if (self && guardSent) {
					guardSent = false;
					guardBlocked = true;
				}

				play(entity, SaberSounds.CLASH, 1.0F, 0.7F);
				SaberEffects.onBlock(entity, false, attacker(entity, payload));
				react(entity, CombatStyle::guardBreak);
			}
			case UNBALANCED -> SaberEffects.onUnbalanced(entity);
			case EVADE -> play(entity, SaberSounds.DASH, 0.5F);
			case SHOT -> {
				// Ezra's hilt fired its stun blaster: the arm snaps forward, whatever the style.
				CombatState combat = SaberTracker.INSTANCE.combat(entity);
				CombatMove move = CombatLibrary.INSTANCE.move(MOVE_HILT_SHOT);

				if (combat != null && move != null) {
					combat.play(move, SaberTracker.INSTANCE.time(0.0F));
				}
			}
		}
	}

	/** Plays the animation, sound and effect of an ability on any entity. */
	private static void start(LivingEntity entity, SaberAbility ability, int data) {
		CombatState combat = SaberTracker.INSTANCE.combat(entity);
		float now = SaberTracker.INSTANCE.time(0.0F);
		CombatMove move = null;
		CombatStyle style = combat != null ? combat.style() : null;

		switch (ability) {
			case GUARD -> setGuarding(entity, true);
			case SPIN -> move = style != null ? style.special() : null;
			case PUSH -> {
				move = CombatLibrary.INSTANCE.move(MOVE_PUSH);
				play(entity, SaberSounds.PUSH, 1.0F);
			}
			case GRIP -> {
				move = CombatLibrary.INSTANCE.move(MOVE_GRIP);
				GRIPS.put(entity.getId(), new int[] {data, 0});
				play(entity, SaberSounds.FORCE_GRIP, 0.9F);
			}
			case PULL -> {
				move = CombatLibrary.INSTANCE.move(MOVE_PULL);
				play(entity, SaberSounds.FORCE_PULL, 1.0F);

				if (entity.level().getEntity(data) instanceof Entity target) {
					SaberEffects.onPull(entity, target);
				}
			}
			case JUMP -> {
				move = CombatLibrary.INSTANCE.move(MOVE_JUMP);
				play(entity, SaberSounds.FORCE_JUMP, 1.0F);

				if (entity instanceof LocalPlayer player) {
					forceJump(player);
				}
			}
			case DASH -> {
				// Style and direction pick the move: a roll, a lunge, a step or a flip.
				DodgeDirection direction = DodgeDirection.byId(data);
				move = style != null ? style.dodges().get(direction) : null;

				if (move == null) {
					move = CombatLibrary.INSTANCE.move(MOVE_DASH);
				}

				play(entity, SaberSounds.DASH, 0.9F);

				if (entity instanceof LocalPlayer player) {
					ManeuverController.start(player, SaberManeuver.of(SaberVariant.styleOf(player.getMainHandItem()), direction), direction);
				}
			}
		}

		if (combat != null && move != null) {
			combat.play(move, now);
		}

		SaberEffects.onAbility(entity, ability);
	}

	/**
	 * The force jump of your own player. Movement runs on the client in Minecraft, so the jump is
	 * applied here, with the strength the server sent; the server waives the fall damage.
	 */
	private static void forceJump(LocalPlayer player) {
		Vec3 look = player.getLookAngle();
		Vec3 flat = new Vec3(look.x, 0.0, look.z);
		flat = flat.lengthSqr() > 1.0E-4 ? flat.normalize() : Vec3.ZERO;
		Input input = player.input.keyPresses;
		double forward = input.forward() || player.isSprinting() ? 0.45 : 0.1;
		Vec3 motion = player.getDeltaMovement();
		player.setDeltaMovement(motion.x + flat.x * forward, JUMP_SPEED * settings.jumpStrength(), motion.z + flat.z * forward);
		player.needsSync = true;
	}

	/** Effects of every running force grip, and its end if the target is gone on this client. */
	private static void tickGrips(Minecraft client) {
		if (client.level == null || GRIPS.isEmpty()) {
			return;
		}

		GRIPS.values().removeIf(grip -> {
			Entity target = client.level.getEntity(grip[0]);

			if (target == null || !target.isAlive()) {
				return false;
			}

			SaberEffects.onGripTick(target, grip[1]++);
			return grip[1] > 20 * 60;
		});
	}

	/** Plays a reaction move of the entity's style, if it has one. */
	private static void react(LivingEntity entity, java.util.function.Function<CombatStyle, @Nullable CombatMove> pick) {
		CombatState combat = SaberTracker.INSTANCE.combat(entity);
		CombatStyle style = combat != null ? combat.style() : null;
		CombatMove move = style != null ? pick.apply(style) : null;

		if (move != null) {
			combat.play(move, SaberTracker.INSTANCE.time(0.0F));
		}
	}

	private static void setGuarding(LivingEntity entity, boolean guarding) {
		CombatState combat = SaberTracker.INSTANCE.combat(entity);

		if (combat != null && combat.isGuarding() != guarding) {
			combat.setGuarding(guarding, SaberTracker.INSTANCE.time(0.0F));

			if (guarding) {
				play(entity, SaberSounds.GUARD, 0.8F);
			}
		}
	}

	/** The attacker of a blocked hit, sent as its entity id plus one (Phase 10). */
	private static @Nullable Entity attacker(Entity blocker, AbilityEventPayload payload) {
		return payload.data() > 0 ? blocker.level().getEntity(payload.data() - 1) : null;
	}

	private static void play(Entity entity, SoundEvent sound, float volume) {
		play(entity, sound, volume, 1.0F);
	}

	private static void play(Entity entity, SoundEvent sound, float volume, float basePitch) {
		float pitch = basePitch * (0.95F + entity.getRandom().nextFloat() * 0.1F);
		Minecraft.getInstance().getSoundManager().play(new EntityBoundSoundInstance(
				sound, entity.getSoundSource(), volume, pitch, entity, entity.getRandom().nextLong()));
	}
}
