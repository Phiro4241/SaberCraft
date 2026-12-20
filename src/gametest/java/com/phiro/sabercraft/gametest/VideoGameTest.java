package com.phiro.sabercraft.gametest;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.character.Outfit;
import com.phiro.sabercraft.client.ImmersionConfig;
import com.phiro.sabercraft.client.character.OutfitClient;
import com.phiro.sabercraft.client.sky.PlanetSky;
import com.phiro.sabercraft.client.droid.DroidControl;
import com.phiro.sabercraft.client.story.DialogScreen;
import com.phiro.sabercraft.client.story.StoryCinema;
import com.phiro.sabercraft.client.story.StoryClient;
import com.phiro.sabercraft.droid.DroidEntity;
import com.phiro.sabercraft.droid.DroidType;
import com.phiro.sabercraft.droid.Droids;
import com.phiro.sabercraft.interior.DestroyerInterior;
import com.phiro.sabercraft.interior.FalconInterior;
import com.phiro.sabercraft.network.StoryActionPayload;
import com.phiro.sabercraft.network.StoryStatePayload;
import com.phiro.sabercraft.story.Figure;
import com.phiro.sabercraft.story.Story;
import com.phiro.sabercraft.story.StorySession;
import com.phiro.sabercraft.story.StoryTesting;
import com.phiro.sabercraft.client.ship.ShipClient;
import com.phiro.sabercraft.gametest.video.Video;
import com.phiro.sabercraft.ship.ShipType;
import com.phiro.sabercraft.ship.Starships;

/**
 * Footage for SaberCraft's promo short (portrait 1080 x 1920, 60 fps). It runs only when the
 * environment variable {@code SABERCRAFT_VIDEO} names a folder for the clips, so the normal test
 * run and CI skip it at once; {@code SABERCRAFT_VIDEO_ONLY=a,b} takes only some scenes.
 *
 * <p>Everything is the game itself: scenes are set up with the mod's own sabers, ships, story and
 * films; the video clock (see {@link Video}) makes every clip a steady 60 fps however slowly the
 * frames are drawn. It checks nothing.
 */
public class VideoGameTest implements FabricClientGameTest {
	static final int WIDTH = 1080;
	static final int HEIGHT = 1920;
	/** The Star Destroyer's hangar deck and reactor floor, the Falcon's deck (plot space). */
	static final int H = DestroyerInterior.HANGAR + 1;
	static final int R = DestroyerInterior.REACTOR_BOTTOM;
	static final int FF = FalconInterior.FLOOR + 1;
	/** A wider look for the films (made for a wide screen) in the tall frame. */
	static final float FILM_FOV = 86.0F;

	ClientGameTestContext context;
	TestServerContext server;
	UUID self;
	Path dir;
	Set<String> only = Set.of();
	Vec3 home;

	@Override
	public void runTest(ClientGameTestContext context) {
		String out = System.getenv("SABERCRAFT_VIDEO");

		if (out == null || out.isBlank()) {
			return;
		}

		this.context = context;
		this.dir = Path.of(out);
		String filter = System.getenv("SABERCRAFT_VIDEO_ONLY");

		if (filter != null && !filter.isBlank()) {
			this.only = Set.of(filter.split(","));
		}

		context.getInput().resizeWindow(WIDTH, HEIGHT);
		context.runOnClient(client -> {
			client.options.renderDistance().set(10);
			client.options.setCameraType(CameraType.FIRST_PERSON);
			client.options.guiScale().set(3);
			client.options.bobView().set(false);
			client.options.fov().set(70);
		});

		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			context.waitTicks(200);
			this.server = singleplayer.getServer();
			this.server.runCommand("gamerule advance_time false");
			this.server.runCommand("gamerule advance_weather false");
			this.server.runCommand("gamerule spawn_mobs false");
			this.server.runCommand("weather clear");
			this.server.runCommand("time set day");
			this.server.runCommand("difficulty normal");
			this.server.runCommand("gamerule send_command_feedback false");
			this.server.runCommand("gamerule show_death_messages false");
			this.server.runCommand("kill @e[type=!player]");
			this.self = context.computeOnClient(client -> client.player.getUUID());
			this.server.runCommand("gamemode creative @a");
			this.home = this.on(s -> this.me(s).position());
			context.runOnClient(client -> Video.installClock());

			try {
				this.scene("probe", this::probe);
				this.scene("ignite", this::ignite);
				this.scene("hook", this::hook);
				this.scene("hook2", this::hook2);
				this.scene("colors", this::colors);
				this.scene("combat", this::combat);
				this.scene("force", this::force);
				this.scene("flight", this::flight);
				this.scene("flight2", this::flight2);
				this.scene("jump", this::storyJump);
				this.scene("hale", this::storyHale);
				this.scene("disguise", this::storyDisguise);
				this.scene("sneak", this::storySneak);
				this.scene("vent", this::storyVent);
				this.scene("reactor", this::storyReactor);
				this.scene("cell", this::storyCell);
				this.scene("takedown", this::storyTakedown);
				this.scene("saber", this::storySaber);
				this.scene("pursuit", this::storyPursuit);
				this.scene("duel", this::storyDuel);
				this.scene("grip2", this::grip2);
				this.scene("disguise2", this::storyDisguise2);
				this.scene("sneak2", this::storySneak2);
				this.scene("takedown2", this::storyTakedown2);
				this.scene("cell2", this::storyCell2);
				this.scene("duel2", this::storyDuel2);
				this.scene("duel3", this::storyDuel3);
				this.scene("vent3", this::storyVent3);
				this.scene("duel4", this::storyDuel4);
				this.scene("duel5", this::storyDuel5);
				this.scene("takedown3", () -> {
					this.bright();
					this.storyTakedown2();
				});
				this.scene("saber2", () -> {
					this.bright();
					this.storySaber();
				});
				this.scene("sneak3", this::storySneak3);
				this.scene("vent2", () -> {
					this.bright();
					this.storyVent();
				});
				this.scene("cell3", this::storyCell3);
				this.scene("hale2", () -> {
					this.bright();
					this.storyHale();
				});
			} finally {
				context.runOnClient(client -> {
					Video.stopClip(client);
					Video.camera(null);
					Video.director(null);
					Video.uninstallClock();
				});
			}
		}

		SaberCraft.LOGGER.info("VIDEO: done, clips in {}", this.dir);
	}

	/** One scene: on its own, whatever the others did. */
	void scene(String name, Runnable scene) {
		if (!this.only.isEmpty() && !this.only.contains(name)) {
			return;
		}

		SaberCraft.LOGGER.info("VIDEO scene {}", name);
		long start = System.nanoTime();

		try {
			scene.run();
		} catch (Throwable error) {
			SaberCraft.LOGGER.error("VIDEO scene {} failed", name, error);
		} finally {
			try {
				this.context.runOnClient(client -> {
					Video.stopClip(client);
					Video.camera(null);
					Video.director(null);
					Video.hideScreens = false;
					Video.fovOverride = 0.0F;
				});
				this.context.getInput().releaseKey(options -> options.keyUp);
				this.context.getInput().releaseKey(options -> options.keyShift);
				this.context.getInput().releaseKey(options -> options.keyAttack);
				this.context.getInput().releaseKey(com.phiro.sabercraft.client.ability.SaberAbilityClient.GUARD_KEY);
				this.context.getInput().releaseKey(com.phiro.sabercraft.client.ability.SaberAbilityClient.GRIP_KEY);
				this.server.runCommand("tick unfreeze");

				if (this.context.computeOnClient(client -> client.player.isDeadOrDying())) {
					this.context.runOnClient(client -> client.player.respawn());
					this.context.waitTicks(40);
				}

				this.context.setScreen(() -> null);
				this.hud(false);
				this.context.runOnClient(client -> {
					client.options.setCameraType(CameraType.FIRST_PERSON);
					ImmersionConfig.get().planet = "";
					OutfitClient.choose("");
				});
				this.server.runCommand("gamemode creative @a");
				this.server.runCommand("kill @e[type=!player]");
				this.server.runCommand("clear @a");
				this.server.runCommand("effect clear @a");
				this.server.runCommand("time set day");
				this.server.runCommand(String.format(Locale.ROOT, "execute in minecraft:overworld run tp @a %.2f %.2f %.2f 0 0", this.home.x, this.home.y, this.home.z));
				this.context.waitTicks(20);
			} catch (Throwable error) {
				SaberCraft.LOGGER.error("VIDEO after scene {}", name, error);
			}

			SaberCraft.LOGGER.info("VIDEO scene {} took {} s", name, (System.nanoTime() - start) / 1_000_000_000L);
		}
	}

	// --- Scenes ------------------------------------------------------------------------------------------------

	/** A first look: Vader ignites his saber at dusk on Mustafar, the camera circling in front of him. */
	void probe() {
		this.clearing(8);
		this.context.runOnClient(client -> {
			OutfitClient.choose(Outfit.VADER.id().toString());
			ImmersionConfig.get().planet = "mustafar";
		});
		this.server.runCommand("gamemode survival @a");
		this.server.runCommand("item replace entity @a hotbar.0 with " + saber("dark_lord", "red"));
		this.select(1);
		this.server.runCommand("time set 13000");
		this.context.getInput().lookAt(180.0F, 0.0F);
		this.hud(true);
		this.waitSky();
		this.context.waitTicks(40);
		Vec3 at = this.on(s -> this.me(s).position());
		this.camera(orbit(() -> at.add(0.0, 1.35, 0.0), 2.6, 0.15, 150.0F, 210.0F, 3.0, 55.0F));
		this.record("probe_ignite", () -> {
			this.context.waitTicks(10);
			this.select(0);
			this.context.waitTicks(50);
		});
	}


	/** Ignitions, close: Vader's red blade on Mustafar, Kenobi's blue on Tatooine, Luke's green on Endor. */
	void ignite() {
		this.igniteOne(Outfit.VADER, "dark_lord", "red", "mustafar", 13600, "ignite_red");
		this.igniteOne(Outfit.OBI_WAN, "kenobi", "blue", "tatooine", 12600, "ignite_blue");
		this.igniteOne(Outfit.LUKE, "skywalker", "green", "endor", 13200, "ignite_green");
		this.igniteOne(Outfit.AHSOKA, "tano", "white", "naboo", 13400, "ignite_white");
	}

	/** The short's first image: an ignition close to the lens, then strikes at it (several looks to choose from). */
	void hook() {
		this.hookOne(Outfit.VADER, "dark_lord", "red", "mustafar", 12750, false, "hook_red");
		this.hookOne(Outfit.VADER, "dark_lord", "red", "mustafar", 13400, true, "hook_rednv");
		this.hookOne(Outfit.OBI_WAN, "kenobi", "blue", "tatooine", 12600, false, "hook_blue");
		this.hookOne(Outfit.LUKE, "skywalker", "green", "endor", 12750, false, "hook_green");
	}

	/** The first image again, staged: Vader on Mustafar's black rock between pools of lava (their glow lights him). */
	void hook2() {
		this.clearing(12);
		this.server.runCommand("execute as @p at @s run fill ~-12 ~-1 ~-12 ~12 ~-1 ~12 minecraft:blackstone");
		this.server.runCommand("execute as @p at @s run fill ~-12 ~-2 ~-12 ~12 ~-2 ~12 minecraft:blackstone");
		int[][] pools = {{-3, -5, -2, -4}, {3, -6, 5, -5}, {-6, -1, -5, 1}, {4, 1, 5, 3}, {-2, 4, 0, 5}, {2, -3, 2, -3}, {-5, -8, -3, -8}, {6, -9, 8, -8}, {-9, -5, -8, -3}, {0, -10, 1, -9}};

		for (int[] pool : pools) {
			this.server.runCommand(String.format(Locale.ROOT, "execute as @p at @s run fill ~%d ~-1 ~%d ~%d ~-1 ~%d minecraft:lava", pool[0], pool[1], pool[2], pool[3]));
		}

		int[][] embers = {{-1, -3}, {1, -6}, {4, -2}, {-4, 2}, {-7, -6}, {7, -4}, {2, 2}, {-2, -8}, {5, -11}, {-6, 4}};

		for (int[] ember : embers) {
			this.server.runCommand(String.format(Locale.ROOT, "execute as @p at @s run setblock ~%d ~-1 ~%d minecraft:magma_block", ember[0], ember[1]));
		}

		this.context.runOnClient(client -> {
			OutfitClient.choose(Outfit.VADER.id().toString());
			ImmersionConfig.get().planet = "mustafar";
		});
		this.server.runCommand("gamemode survival @a");
		this.server.runCommand("effect give @a minecraft:fire_resistance infinite 0 true");
		this.server.runCommand("item replace entity @a hotbar.0 with " + saber("dark_lord", "red"));
		this.select(1);
		this.server.runCommand("time set 12900");
		this.context.getInput().lookAt(180.0F, 0.0F);
		this.hud(true);
		this.waitSky();
		this.context.waitTicks(40);
		Vec3 at = this.on(s -> this.me(s).position());
		// from (start, end), at (start, end), roll (start, end), field of view; the push-in takes 1.2 s
		double[][] looks = {
				{0.35, 0.30, -2.05, 0.30, 0.38, -1.75, 0.22, 1.45, 0.0, 0.25, 1.55, 0.0, -6.0, -3.0, 84.0},
				{1.10, 2.60, -0.55, 1.02, 2.50, -0.50, 0.05, 1.40, 0.0, 0.05, 1.45, 0.0, 0.0, 0.0, 84.0},
				{0.95, 1.30, -3.10, 0.80, 1.30, -2.60, 0.28, 1.35, 0.0, 0.30, 1.38, 0.0, -12.0, -7.0, 64.0},
				{0.90, 0.45, -5.60, 0.80, 0.50, -5.00, 0.25, 1.25, 0.0, 0.25, 1.30, 0.0, 0.0, 0.0, 58.0},
				{-0.90, 0.60, -2.30, -0.70, 0.70, -2.00, 0.30, 1.50, 0.0, 0.32, 1.58, 0.0, 9.0, 5.0, 80.0},
				{0.25, 1.45, -3.60, 0.25, 1.40, -2.90, 0.25, 1.30, 0.0, 0.25, 1.32, 0.0, 0.0, 0.0, 62.0},
		};

		for (int i = 0; i < looks.length; i++) {
			double[] l = looks[i];
			this.camera((t, p) -> {
				double k = ease(Mth.clamp((t - 0.2) / 1.2, 0.0, 1.0));
				Vec3 from = at.add(Mth.lerp(k, l[0], l[3]), Mth.lerp(k, l[1], l[4]), Mth.lerp(k, l[2], l[5]));
				Vec3 to = at.add(Mth.lerp(k, l[6], l[9]), Mth.lerp(k, l[7], l[10]), Mth.lerp(k, l[8], l[11]));
				return look(from, to, (float) Mth.lerp(k, l[12], l[13]), (float) l[14]);
			});
			this.record("hook2_" + (char) ('a' + i), () -> {
				this.context.waitTicks(4);
				this.select(0);
				this.context.waitTicks(17);

				for (int n = 0; n < 3; n++) {
					this.context.getInput().pressKey(options -> options.keyAttack);
					this.context.waitTicks(10);
				}

				this.context.waitTicks(6);
			});
			this.select(1);
			this.context.waitTicks(30);
		}

		this.camera(null);
		this.server.runCommand("effect clear @a");
		this.server.runCommand("execute as @p at @s run fill ~-12 ~-1 ~-12 ~12 ~-1 ~12 minecraft:grass_block");
	}

	private void hookOne(Outfit outfit, String hilt, String color, String planet, int time, boolean nightVision, String name) {
		this.clearing(8);
		this.context.runOnClient(client -> {
			OutfitClient.choose(outfit.id().toString());
			ImmersionConfig.get().planet = planet;
		});
		this.server.runCommand("gamemode survival @a");
		this.server.runCommand("item replace entity @a hotbar.0 with " + saber(hilt, color));
		this.select(1);
		this.server.runCommand("time set " + time);

		if (nightVision) {
			this.server.runCommand("effect give @a minecraft:night_vision infinite 0 true");
		}

		this.context.getInput().lookAt(180.0F, 0.0F);
		this.hud(true);
		this.waitSky();
		this.context.waitTicks(30);
		Vec3 at = this.on(s -> this.me(s).position());
		// The player faces north (-z), the right hand to the east (+x): the blade stands up and out to +x.
		// Each look: from (start, end), at (start, end), roll (start, end), field of view; a push-in over 1.2 s.
		double[][] looks = {
				{0.30, 1.35, -2.15, 0.36, 1.32, -1.60, 0.55, 1.55, 0.0, 0.60, 1.62, 0.0, 0.0, 0.0, 60.0},
				{0.80, 0.35, -1.55, 0.68, 0.45, -1.30, 0.45, 1.55, 0.0, 0.48, 1.65, 0.0, -10.0, -5.0, 68.0},
				{-0.65, 1.15, -1.85, -0.42, 1.22, -1.50, 0.55, 1.55, 0.0, 0.58, 1.62, 0.0, 14.0, 9.0, 60.0},
				{1.45, 2.55, -1.25, 1.30, 2.40, -1.05, 0.20, 1.20, 0.0, 0.22, 1.25, 0.0, 0.0, 0.0, 72.0},
				{0.55, 1.50, -3.10, 0.50, 1.45, -2.30, 0.50, 1.45, 0.0, 0.52, 1.50, 0.0, -14.0, -8.0, 56.0},
		};

		for (int i = 0; i < looks.length; i++) {
			double[] l = looks[i];
			this.camera((t, p) -> {
				double k = ease(Mth.clamp((t - 0.2) / 1.2, 0.0, 1.0));
				Vec3 from = at.add(Mth.lerp(k, l[0], l[3]), Mth.lerp(k, l[1], l[4]), Mth.lerp(k, l[2], l[5]));
				Vec3 to = at.add(Mth.lerp(k, l[6], l[9]), Mth.lerp(k, l[7], l[10]), Mth.lerp(k, l[8], l[11]));
				return look(from, to, (float) Mth.lerp(k, l[12], l[13]), (float) l[14]);
			});
			this.record(name + "_" + (char) ('a' + i), () -> {
				this.context.waitTicks(4);
				this.select(0);
				this.context.waitTicks(17);

				for (int n = 0; n < 4; n++) {
					this.context.getInput().pressKey(options -> options.keyAttack);
					this.context.waitTicks(10);
				}

				this.context.waitTicks(6);
			});
			this.select(1);
			this.context.waitTicks(30);
		}

		// The spin, close and low, the blade sweeping past the lens (the spin's cooldown is six seconds).
		this.select(0);
		this.context.waitTicks(40);
		double[][] spins = {{0.25, 0.55, -1.75, 0.2, 1.35, 0.0, -6.0, 72.0}, {-0.9, 1.25, -1.9, 0.1, 1.3, 0.0, 8.0, 66.0}, {0.2, 2.9, -1.3, 0.0, 1.0, 0.0, 0.0, 74.0}};

		for (int i = 0; i < spins.length; i++) {
			double[] l = spins[i];
			this.camera((t, p) -> look(at.add(l[0], l[1], l[2] + 0.12 * Math.min(t, 2.0)), at.add(l[3], l[4], l[5]), (float) l[6], (float) l[7]));
			this.record(name + "_spin" + (char) ('a' + i), () -> {
				this.context.waitTicks(5);
				this.context.getInput().pressKey(com.phiro.sabercraft.client.ability.SaberAbilityClient.SPIN_KEY);
				this.context.waitTicks(34);
			});
			this.context.waitTicks(100);
		}

		this.camera(null);
		this.server.runCommand("effect clear @a");
	}

	private void igniteOne(Outfit outfit, String hilt, String color, String planet, int time, String name) {
		this.clearing(8);
		this.context.runOnClient(client -> {
			OutfitClient.choose(outfit.id().toString());
			ImmersionConfig.get().planet = planet;
		});
		this.server.runCommand("gamemode survival @a");
		this.server.runCommand("item replace entity @a hotbar.0 with " + saber(hilt, color));
		this.select(1);
		this.server.runCommand("time set " + time);
		this.context.getInput().lookAt(180.0F, 0.0F);
		this.hud(true);
		this.waitSky();
		this.context.waitTicks(30);
		Vec3 at = this.on(s -> this.me(s).position());
		// The player faces north (-z); their right hand is to the east (+x).
		// A: low and close at the right hand, looking up past the hilt as the blade grows.
		this.camera((t, p) -> {
			double k = ease(Mth.clamp(t / 3.0, 0.0, 1.0));
			Vec3 from = at.add(0.9 - 0.25 * k, 0.55 + 0.1 * k, -1.65 + 0.15 * k);
			Vec3 to = at.add(0.35, 1.45 + 0.2 * k, 0.0);
			return look(from, to, (float) (-6.0 + 4.0 * k), 62.0F);
		});
		this.record(name + "_low", () -> {
			this.context.waitTicks(8);
			this.select(0);
			this.context.waitTicks(44);
		});
		this.select(1);
		this.context.waitTicks(30);
		// B: a slow push-in from the front, a little to the right, the whole figure.
		this.camera((t, p) -> {
			double k = ease(Mth.clamp(t / 3.0, 0.0, 1.0));
			Vec3 from = at.add(1.2 - 0.3 * k, 1.25, -3.6 + 1.0 * k);
			Vec3 to = at.add(0.25, 1.25, 0.0);
			return look(from, to, 0.0F, 58.0F);
		});
		this.record(name + "_front", () -> {
			this.context.waitTicks(8);
			this.select(0);
			this.context.waitTicks(44);
		});
		// C: the guard raised, the camera circling.
		this.camera(orbit(() -> at.add(0.2, 1.4, 0.0), 2.4, 0.1, 205.0F, 150.0F, 2.5, 60.0F));
		this.record(name + "_guard", () -> {
			this.context.getInput().holdKey(com.phiro.sabercraft.client.ability.SaberAbilityClient.GUARD_KEY);
			this.context.waitTicks(40);
			this.context.getInput().releaseKey(com.phiro.sabercraft.client.ability.SaberAbilityClient.GUARD_KEY);
		});
		this.camera(null);
	}

	/** "Customize your lightsaber": one hand, the hotbar turned through six sabers, each igniting. */
	void colors() {
		this.clearing(8);
		this.context.runOnClient(client -> {
			OutfitClient.choose(Outfit.ANAKIN.id().toString());
			ImmersionConfig.get().planet = "coruscant";
		});
		this.server.runCommand("gamemode survival @a");
		String[][] sabers = {{"anakin", "blue"}, {"dark_lord", "red"}, {"skywalker", "green"}, {"guardian", "purple"}, {"sentinel", "yellow"}, {"tano", "white"}};

		for (int i = 0; i < sabers.length; i++) {
			this.server.runCommand("item replace entity @a hotbar." + i + " with " + saber(sabers[i][0], sabers[i][1]));
		}

		this.select(8);
		this.server.runCommand("time set 14000");
		this.context.getInput().lookAt(180.0F, 0.0F);
		this.hud(true);
		this.waitSky();
		this.context.waitTicks(30);
		Vec3 at = this.on(s -> this.me(s).position());
		this.camera((t, p) -> {
			double k = Mth.clamp(t / 6.0, 0.0, 1.0);
			Vec3 from = at.add(1.6 - 0.4 * k, 1.35, -2.4 + 0.3 * k);
			Vec3 to = at.add(0.3, 1.3, 0.0);
			return look(from, to, 0.0F, 60.0F);
		});
		this.record("colors_cycle", () -> {
			this.context.waitTicks(6);

			for (int i = 0; i < sabers.length; i++) {
				this.select(i);
				this.context.waitTicks(i == 0 ? 24 : 16);
			}

			this.context.waitTicks(10);
		});
		// The first-person view of the same.
		this.camera(null);
		this.select(8);
		this.context.getInput().lookAt(150.0F, 8.0F);
		this.context.waitTicks(20);
		this.record("colors_fp", () -> {
			this.context.waitTicks(4);

			for (int i = 0; i < sabers.length; i++) {
				this.select(i);
				this.context.waitTicks(14);
			}
		});
	}

	/** Swings and the spin attack with their trails, the camera circling. */
	void combat() {
		this.clearing(8);
		this.context.runOnClient(client -> {
			OutfitClient.choose(Outfit.LUKE.id().toString());
			ImmersionConfig.get().planet = "endor";
		});
		this.server.runCommand("gamemode survival @a");
		this.server.runCommand("item replace entity @a hotbar.0 with " + saber("skywalker", "green"));
		this.select(0);
		this.server.runCommand("time set 13300");
		this.context.getInput().lookAt(180.0F, 0.0F);
		this.hud(true);
		this.waitSky();
		this.context.waitTicks(40);
		Vec3 at = this.on(s -> this.me(s).position());
		this.camera(orbit(() -> at.add(0.0, 1.2, 0.0), 3.2, 0.3, 140.0F, 230.0F, 4.0, 62.0F));
		this.record("combat_swings", () -> {
			for (int i = 0; i < 4; i++) {
				this.context.getInput().pressKey(options -> options.keyAttack);
				this.context.waitTicks(11);
			}

			this.context.getInput().pressKey(com.phiro.sabercraft.client.ability.SaberAbilityClient.SPIN_KEY);
			this.context.waitTicks(36);
		});
		this.camera(orbit(() -> at.add(0.0, 1.0, 0.0), 2.6, -0.4, 200.0F, 150.0F, 2.0, 66.0F));
		this.record("combat_spin", () -> {
			this.context.waitTicks(4);
			this.context.getInput().pressKey(com.phiro.sabercraft.client.ability.SaberAbilityClient.SPIN_KEY);
			this.context.waitTicks(36);
		});
	}

	/** The Force: a creeper lifted by the grip, zombies thrown back by a push (over the shoulder, for the tall frame). */
	void force() {
		this.clearing(12);
		this.context.runOnClient(client -> {
			OutfitClient.choose(Outfit.OBI_WAN.id().toString());
			ImmersionConfig.get().planet = "tatooine";
		});
		this.server.runCommand("gamemode creative @a");
		this.server.runCommand("item replace entity @a hotbar.0 with " + saber("kenobi", "blue"));
		this.select(0);
		this.server.runCommand("time set 12800");
		this.context.getInput().lookAt(180.0F, 2.0F);
		this.hud(true);
		this.waitSky();
		Vec3 at = this.on(s -> this.me(s).position());
		this.server.runCommand(String.format(Locale.ROOT, "summon minecraft:creeper %.2f %.2f %.2f {PersistenceRequired:1b,Rotation:[0f,0f],attributes:[{id:\"minecraft:movement_speed\",base:0.0}]}",
				at.x, at.y, at.z - 3.6));
		this.context.waitTicks(30);
		// Low behind the left shoulder, looking up past the player at the creeper.
		this.camera((t, p) -> {
			double k = ease(Mth.clamp(t / 3.5, 0.0, 1.0));
			Vec3 from = at.add(-0.75 + 0.15 * k, 0.55 - 0.1 * k, 1.9 - 0.4 * k);
			Vec3 to = at.add(0.15, 1.7 + 1.1 * k, -3.6);
			return look(from, to, 0.0F, 70.0F);
		});
		this.record("force_grip", () -> {
			this.context.waitTicks(5);
			this.context.getInput().holdKey(com.phiro.sabercraft.client.ability.SaberAbilityClient.GRIP_KEY);
			this.context.waitTicks(25);
			this.smoothLook(180.0F, 2.0F, 180.0F, -22.0F, 25);
			this.context.getInput().releaseKey(com.phiro.sabercraft.client.ability.SaberAbilityClient.GRIP_KEY);
			this.context.waitTicks(15);
		});
		this.camera(null);
		this.server.runCommand("kill @e[type=minecraft:creeper]");
		this.context.getInput().lookAt(180.0F, 2.0F);
		this.zombies(at);
		// Over the right shoulder: they fly away from the camera.
		this.camera((t, p) -> {
			double k = ease(Mth.clamp(t / 3.0, 0.0, 1.0));
			Vec3 from = at.add(0.85 - 0.1 * k, 0.75, 2.1 - 0.3 * k);
			Vec3 to = at.add(-0.2, 1.3, -4.0);
			return look(from, to, 0.0F, 72.0F);
		});
		this.record("force_push", () -> {
			this.context.waitTicks(12);
			this.context.getInput().pressKey(com.phiro.sabercraft.client.ability.SaberAbilityClient.PUSH_KEY);
			this.context.waitTicks(40);
		});
		this.server.runCommand("kill @e[type=minecraft:zombie]");
		this.context.waitTicks(10);
		this.zombies(at);
		// From behind them: they fly at the camera.
		this.camera((t, p) -> {
			double k = ease(Mth.clamp(t / 3.0, 0.0, 1.0));
			Vec3 from = at.add(0.7, 1.0 + 0.2 * k, -6.8 + 0.5 * k);
			Vec3 to = at.add(0.0, 1.4, 0.0);
			return look(from, to, 0.0F, 70.0F);
		});
		this.record("force_push_back", () -> {
			this.context.waitTicks(14);
			this.context.getInput().pressKey(com.phiro.sabercraft.client.ability.SaberAbilityClient.PUSH_KEY);
			this.context.waitTicks(36);
		});
		this.server.runCommand("kill @e[type=minecraft:zombie]");
	}

	private void zombies(Vec3 at) {
		for (double[] spot : new double[][] {{-1.3, -2.7}, {0.0, -2.4}, {1.3, -2.7}, {-0.7, -3.8}, {0.7, -3.8}}) {
			this.server.runCommand(String.format(Locale.ROOT, "summon minecraft:zombie %.2f %.2f %.2f {PersistenceRequired:1b,Rotation:[0f,0f],equipment:{head:{id:\"minecraft:iron_helmet\",count:1}},"
					+ "attributes:[{id:\"minecraft:movement_speed\",base:0.0}]}", at.x + spot[0], at.y, at.z + spot[1]));
		}

		this.context.waitTicks(30);
	}

	/** Starships with a camera of our own: close behind the X-Wing, and round the Falcon in flight. */
	void flight2() {
		this.clearing(6);
		this.server.runCommand("gamemode survival @a");
		this.cine(ShipType.XWING, "endor", 12700, "flight2_xwing", 9.0, 2.4, 1.6, 62.0F);
		this.cine(ShipType.FALCON, "tatooine", 12400, "flight2_falcon", 22.0, 6.0, 4.0, 60.0F);
		this.cine(ShipType.TIE_INTERCEPTOR, "mustafar", 12800, "flight2_tie", 8.0, 2.0, -1.4, 62.0F);
	}

	private void cine(ShipType type, String planet, int time, String name, double back, double up, double side, float fov) {
		this.context.runOnClient(client -> ImmersionConfig.get().planet = planet);
		this.server.runCommand("time set " + time);
		this.server.runOnServer(s -> Starships.resetCooldowns());
		this.context.waitTicks(20);
		this.server.runOnServer(s -> Starships.command(this.me(s), "board", type.id()));

		for (int i = 0; i < 80 && this.context.computeOnClient(client -> ShipClient.piloting(client) == null); i++) {
			this.context.waitTick();
		}

		this.context.waitTicks(5);
		this.hud(true);
		this.context.getInput().lookAt(0.0F, -12.0F);
		this.context.getInput().holdKey(options -> options.keyUp);
		this.context.getInput().holdKeyFor(options -> options.keyJump, 50);
		this.context.getInput().lookAt(0.0F, -2.0F);
		this.waitSky();
		this.context.waitTicks(20);
		Tracker heading = new Tracker(0.5);
		this.camera((t, p) -> {
			LocalPlayer player = mc().player;
			net.minecraft.world.entity.Entity ship = player == null ? null : player.getVehicle();

			if (ship == null) {
				return null;
			}

			Vec3 pos = ship.getPosition(p);
			Vec3 v = ship.getDeltaMovement().multiply(1.0, 0.0, 1.0);
			Vec3 dir = heading.at(t, v.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, 1.0) : v.normalize()).normalize();
			Vec3 right = new Vec3(-dir.z, 0.0, dir.x);
			double swing = Math.sin(t * 0.6) * 0.4;
			Vec3 from = pos.subtract(dir.scale(back)).add(0.0, up, 0.0).add(right.scale(side * (1.0 + swing)));
			Vec3 to = pos.add(dir.scale(back * 0.5)).add(0.0, up * 0.25, 0.0);
			return look(from, to, (float) (-6.0 * swing), fov);
		});
		this.record(name + "_chase", () -> {
			this.context.waitTicks(10);
			this.context.getInput().holdKey(options -> options.keyAttack);
			this.context.waitTicks(20);
			this.context.getInput().releaseKey(options -> options.keyAttack);
			this.smoothLook(0.0F, -2.0F, -40.0F, -6.0F, 34);
			this.context.waitTicks(6);
		});
		// Round the ship as it flies: from its front quarter to its side.
		this.camera((t, p) -> {
			LocalPlayer player = mc().player;
			net.minecraft.world.entity.Entity ship = player == null ? null : player.getVehicle();

			if (ship == null) {
				return null;
			}

			Vec3 pos = ship.getPosition(p);
			Vec3 v = ship.getDeltaMovement().multiply(1.0, 0.0, 1.0);
			Vec3 dir = heading.at(100.0 + t, v.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, 1.0) : v.normalize()).normalize();
			double k = ease(Mth.clamp(t / 3.5, 0.0, 1.0));
			double a = Math.toRadians(35.0 + 75.0 * k);
			Vec3 right = new Vec3(-dir.z, 0.0, dir.x);
			Vec3 offset = dir.scale(Math.cos(a) * back).add(right.scale(Math.sin(a) * back));
			Vec3 from = pos.add(offset).add(0.0, up * 0.4, 0.0);
			return look(from, pos.add(0.0, up * 0.15, 0.0), 0.0F, fov);
		});
		this.record(name + "_orbit", () -> this.context.waitTicks(70));
		this.camera(null);
		this.context.getInput().releaseKey(options -> options.keyUp);
		this.context.waitTicks(5);
		this.server.runCommand("gamemode creative @a");
		this.server.runOnServer(s -> Starships.command(this.me(s), "dismiss", type.id()));
		this.context.waitTicks(30);
		this.server.runCommand(String.format(Locale.ROOT, "tp @a %.2f %.2f %.2f 0 0", this.home.x, this.home.y, this.home.z));
		this.context.waitTicks(30);
		this.server.runCommand("gamemode survival @a");
	}

	/** Starships: the X-Wing flying past the camera and from behind, a TIE Interceptor, the Falcon, the Star Destroyer. */
	void flight() {
		this.clearing(6);
		this.server.runCommand("gamemode survival @a");
		String camera = this.context.computeOnClient(client -> ImmersionConfig.get().shipCamera);
		this.context.runOnClient(client -> ImmersionConfig.get().shipCamera = ImmersionConfig.CAMERA_CHASE);

		try {
			this.fly(ShipType.XWING, "endor", 12600, "flight_xwing");
			this.fly(ShipType.TIE_INTERCEPTOR, "mustafar", 12800, "flight_tie");
			this.fly(ShipType.FALCON, "tatooine", 12300, "flight_falcon");
			this.fly(ShipType.TIE_FIGHTER, "coruscant", 13000, "flight_tie_fighter");
		} finally {
			this.context.runOnClient(client -> ImmersionConfig.get().shipCamera = camera);
		}
	}

	private void fly(ShipType type, String planet, int time, String name) {
		this.context.runOnClient(client -> ImmersionConfig.get().planet = planet);
		this.server.runCommand("time set " + time);
		this.server.runOnServer(s -> Starships.resetCooldowns());
		this.context.waitTicks(20);
		this.server.runOnServer(s -> Starships.command(this.me(s), "board", type.id()));

		for (int i = 0; i < 80 && this.context.computeOnClient(client -> ShipClient.piloting(client) == null); i++) {
			this.context.waitTick();
		}

		this.context.waitTicks(5);
		this.context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
		this.hud(true);
		this.context.getInput().lookAt(0.0F, -8.0F);
		this.context.getInput().holdKey(options -> options.keyUp);
		this.context.getInput().holdKeyFor(options -> options.keyJump, 30);
		this.context.waitTicks(30);
		this.context.getInput().lookAt(0.0F, 0.0F);
		this.waitSky();
		this.context.waitTicks(20);
		// The chase camera (the mod's own), firing, a turn.
		this.record(name + "_chase", () -> {
			this.context.waitTicks(10);
			this.context.getInput().holdKey(options -> options.keyAttack);
			this.context.waitTicks(16);
			this.context.getInput().releaseKey(options -> options.keyAttack);
			this.smoothLook(0.0F, 0.0F, -35.0F, -4.0F, 30);
			this.context.waitTicks(10);
		});
		// Past a camera that waits ahead, beside the way.
		Vec3[] spot = new Vec3[1];
		this.context.runOnClient(client -> {
			net.minecraft.world.entity.Entity ship = client.player.getVehicle();
			Vec3 pos = ship == null ? client.player.position() : ship.position();
			Vec3 dir = ship == null ? client.player.getLookAngle() : ship.getDeltaMovement().normalize();

			if (dir.lengthSqr() < 1.0E-4) {
				dir = client.player.getLookAngle();
			}

			Vec3 side = new Vec3(-dir.z, 0.0, dir.x).normalize();
			spot[0] = pos.add(dir.scale(type == ShipType.FALCON ? 55.0 : 70.0)).add(side.scale(type == ShipType.FALCON ? 9.0 : 5.0)).add(0.0, -1.5, 0.0);
		});
		this.camera((t, p) -> {
			LocalPlayer player = mc().player;
			net.minecraft.world.entity.Entity ship = player == null ? null : player.getVehicle();
			Vec3 target = ship == null ? spot[0] : ship.getPosition(p).add(0.0, 1.0, 0.0);
			return look(spot[0], target, 0.0F, 58.0F);
		});
		this.record(name + "_pass", () -> this.context.waitTicks(70));
		this.camera(null);
		this.context.getInput().releaseKey(options -> options.keyUp);
		this.context.waitTicks(5);
		this.server.runCommand("gamemode creative @a");
		this.server.runOnServer(s -> Starships.command(this.me(s), "dismiss", type.id()));
		this.context.waitTicks(30);
		this.server.runCommand(String.format(Locale.ROOT, "tp @a %.2f %.2f %.2f 0 0", this.home.x, this.home.y, this.home.z));
		this.context.waitTicks(30);
		this.server.runCommand("gamemode survival @a");
	}

	/** Turns the player's look smoothly over that many ticks (every frame, not every tick). */
	void smoothLook(float yaw0, float pitch0, float yaw1, float pitch1, int ticks) {
		double seconds = ticks / 20.0;
		this.context.runOnClient(client -> Video.director(t -> {
			LocalPlayer player = mc().player;

			if (player != null) {
				double k = ease(Mth.clamp(t / seconds, 0.0, 1.0));
				player.setYRot((float) Mth.lerp(k, yaw0, yaw1));
				player.setXRot((float) Mth.lerp(k, pitch0, pitch1));
			}
		}));
		this.context.waitTicks(ticks);
		this.context.runOnClient(client -> Video.director(null));
	}

	// --- The story: Nightshade -----------------------------------------------------------------------------

	/** The game's brightness settings for the dark ship (as a player would set them in the menus). */
	void bright() {
		// SABERCRAFT_VIDEO_BRIGHT: the story's brightness level of the menu (2 "bright", 3 "Maximal").
		String level = System.getenv("SABERCRAFT_VIDEO_BRIGHT");
		int chosen = level == null || level.isBlank() ? 2 : Integer.parseInt(level.trim());
		this.context.runOnClient(client -> {
			ImmersionConfig.get().storyBrightness = chosen;
			client.options.gamma().set(1.0);
		});
	}

	/** The trooper's armour on the player: one hero through all the story's shots. */
	void armour() {
		this.server.runOnServer(s -> {
			if (this.session(s) != null) {
				StoryTesting.putOnArmour(this.session(s));
			}
		});
		this.context.waitTicks(2);
	}

	/** The saber the story gives (Ilyra's green blade) in the hand. */
	void storySaberInHand() {
		this.server.runOnServer(s -> {
			ServerPlayer me = this.me(s);
			me.getInventory().setItem(me.getInventory().getSelectedSlot(), com.phiro.sabercraft.story.Chapter1.reward());
		});
	}

	/** Mission 1: Dax takes the Falcon in: the cockpit as the hyperspace tunnel opens, then the film of the arrival. */
	void storyJump() {
		this.server.runCommand("gamemode survival @a");
		this.enter(0, "m1.cockpit", 30);
		this.unseen();
		this.dump("m1.cockpit");
		BlockPos falcon = this.on(s -> this.session(s).falcon);
		Vec3 base = Vec3.atLowerCornerOf(falcon);
		this.putIn(falcon, new Vec3(44.0, FF, 26.8), 180.0F, 4.0F);
		this.hud(true);
		this.context.runOnClient(client -> {
			Video.hideScreens = true;
			Video.fovOverride = FILM_FOV;
		});
		this.camera(notInFilm((t, p) -> {
			double k = ease(Mth.clamp(t / 8.0, 0.0, 1.0));
			Vec3 from = base.add(44.0 - 0.5 * k, FF + 1.8 - 0.15 * k, 27.6 - 2.4 * k);
			Vec3 to = base.add(43.3, FF + 1.5, 15.0);
			return look(from, to, 0.0F, 78.0F);
		}));
		this.server.runOnServer(s -> this.session(s).talk("m1_dax", this.session(s).figure("dax")));
		this.waitLine(40);
		this.context.waitTicks(10);
		this.record("story_jump", () -> {
			this.context.waitTicks(16);
			this.converse("go");

			for (int i = 0; i < 300 && !this.filmOn(); i++) {
				this.context.waitTick();
			}

			for (int i = 0; i < 500 && this.filmOn(); i++) {
				this.context.waitTick();
			}
		});
	}

	/** Mission 3: Hale comes in and bolts the door; then the choice: trust him, or not. */
	void storyHale() {
		this.server.runCommand("gamemode survival @a");
		this.context.runOnClient(client -> Video.fovOverride = FILM_FOV);
		this.enter(2, "m3.hale", 0);
		this.dump("m3.hale");
		this.hud(true);
		String film = this.film(40);
		SaberCraft.LOGGER.info("VIDEO hale film {}", film);

		if (film != null) {
			this.record("story_hale_in", () -> {
				for (int i = 0; i < 400 && this.filmOn(); i++) {
					this.context.waitTick();
				}

				this.context.waitTicks(10);
			});
		}

		this.context.runOnClient(client -> Video.fovOverride = 0.0F);
		// On to his offer (the line with three answers), quickly and unseen.
		this.context.runOnClient(client -> Video.hideScreens = true);
		this.waitLine(80);

		for (int i = 0; i < 20 && !this.line().endsWith("m3_hale.want") && !this.line().isEmpty(); i++) {
			List<String> answers = this.on(s -> StoryTesting.answers(this.session(s)));
			int index = answers.indexOf("want");
			this.context.runOnClient(client -> StoryClient.send(StoryActionPayload.ANSWER, "", answers.isEmpty() ? -1 : Math.max(index, 0)));
			this.context.waitTicks(4);
		}

		SaberCraft.LOGGER.info("VIDEO hale line {} answers {}", this.line(), this.on(s -> StoryTesting.answers(this.session(s))));
		this.context.runOnClient(client -> Video.hideScreens = false);
		this.faceFigure("hale", 1.55);
		this.context.waitTicks(1);
		this.record("story_hale_choice", () -> {
			this.context.waitTicks(150);
			this.context.getInput().pressKey(GLFW.GLFW_KEY_DOWN);
			this.context.waitTicks(14);
			this.context.getInput().pressKey(GLFW.GLFW_KEY_DOWN);
			this.context.waitTicks(20);
			this.context.getInput().pressKey(GLFW.GLFW_KEY_UP);
			this.context.waitTicks(20);
		});
		this.context.runOnClient(client -> Video.hideScreens = true);
	}

	/** Mission 4: in a trooper's armour among troopers, followed from behind. */
	void storyDisguise() {
		this.server.runCommand("gamemode survival @a");
		this.enter(3, "m4.brief", 20);
		this.unseen();
		this.server.runOnServer(s -> StoryTesting.putOnArmour(this.session(s)));
		this.dump("m4.brief");
		this.hud(true);
		this.context.runOnClient(client -> Video.hideScreens = true);
		this.context.waitTicks(20);
		BlockPos d = this.destroyer();
		this.putIn(d, new Vec3(46.5, H, -0.5), 90.0F, 4.0F);
		this.context.waitTicks(10);
		this.camera(follow(90.0F, new Vec3(0.9, 1.75, -2.6), new Vec3(0.0, 1.45, 3.0), 70.0F, 0.0));
		this.record("story_disguise_walk", () -> {
			this.context.getInput().holdKey(options -> options.keyUp);
			this.context.waitTicks(70);
			this.context.getInput().releaseKey(options -> options.keyUp);
			this.context.waitTicks(10);
		});
		// From the front, walking towards the camera.
		this.putIn(d, new Vec3(46.5, H, -0.5), 90.0F, 4.0F);
		this.context.waitTicks(10);
		this.camera(follow(90.0F, new Vec3(-0.6, 1.5, 3.2), new Vec3(0.0, 1.5, 0.0), 66.0F, 0.0));
		this.record("story_disguise_front", () -> {
			this.context.getInput().holdKey(options -> options.keyUp);
			this.context.waitTicks(60);
			this.context.getInput().releaseKey(options -> options.keyUp);
		});
	}

	/** Mission 1: the dark maintenance room; a trooper with a lamp walks his round past the hiding player. */
	void storySneak() {
		this.server.runCommand("gamemode survival @a");
		this.enter(0, "m1.droid", 20);
		this.unseen();
		this.dump("m1.droid");
		this.hud(true);
		this.context.runOnClient(client -> Video.hideScreens = true);
		BlockPos d = this.destroyer();
		Vec3 base = Vec3.atLowerCornerOf(d);
		Vec3 hide = this.freeSpot(d, new Vec3[] {new Vec3(2.0, H, 0.0), new Vec3(2.0, H, 1.5), new Vec3(2.0, H, -1.5), new Vec3(1.5, H, 2.5), new Vec3(11.5, H, 0.0)});
		SaberCraft.LOGGER.info("VIDEO sneak hide at {}", hide);
		this.putIn(d, hide, -90.0F, 0.0F);
		this.context.getInput().holdKey(options -> options.keyShift);
		this.context.waitTicks(10);
		// Low behind the player, past them at the trooper's round.
		this.camera((t, p) -> {
			double k = ease(Mth.clamp(t / 6.0, 0.0, 1.0));
			Vec3 at = base.add(hide);
			Vec3 from = at.add(-1.3 + 0.2 * k, 0.75 + 0.1 * k, 1.1 - 0.5 * k);
			Vec3 to = at.add(2.2, 1.0, -1.2);
			return look(from, to, 0.0F, 72.0F);
		});
		this.record("story_sneak_a", () -> this.context.waitTicks(130));
		// Crouching along, the lamp behind.
		this.camera(follow(-90.0F, new Vec3(-0.9, 1.1, -2.2), new Vec3(0.0, 0.8, 2.0), 72.0F, 0.0));
		this.record("story_sneak_b", () -> {
			this.context.getInput().holdKey(options -> options.keyUp);
			this.context.waitTicks(60);
			this.context.getInput().releaseKey(options -> options.keyUp);
		});
		this.context.getInput().releaseKey(options -> options.keyShift);
	}

	/** The crawl way from the hidden room to the detention block: crawling, first person. */
	void storyVent() {
		this.server.runCommand("gamemode survival @a");
		this.enter(4, "m5.route", 20);
		this.unseen();
		this.hud(true);
		this.context.runOnClient(client -> Video.hideScreens = true);
		BlockPos d = this.destroyer();
		this.putIn(d, new Vec3(24.5, H, -3.2), 0.0F, 6.0F);
		this.context.waitTicks(20);
		String pose = this.context.computeOnClient(client -> String.valueOf(client.player.getPose()));
		SaberCraft.LOGGER.info("VIDEO vent pose {}", pose);
		this.record("story_vent", () -> {
			this.context.getInput().holdKey(options -> options.keyUp);
			this.context.waitTicks(80);
			this.context.getInput().releaseKey(options -> options.keyUp);
		});
		// The crawl way of Mission 2, into the hangar: the hatch.
		BlockPos hatch = DestroyerInterior.HATCHES.get(0).cell();
		this.putIn(d, new Vec3(hatch.getX() - 4.5, H, hatch.getZ() + 0.5), -90.0F, 4.0F);
		this.context.waitTicks(20);
		this.record("story_vent_hatch", () -> {
			this.context.getInput().holdKey(options -> options.keyUp);
			this.context.waitTicks(70);
			this.context.getInput().releaseKey(options -> options.keyUp);
		});
	}

	/** The reactor: its shaft, the camera rising past the rings. */
	void storyReactor() {
		this.server.runCommand("gamemode survival @a");
		this.enter(3, "m4.download", 20);
		this.unseen();
		this.dump("m4.download");
		this.hud(true);
		this.context.runOnClient(client -> Video.hideScreens = true);
		BlockPos d = this.destroyer();
		Vec3 base = Vec3.atLowerCornerOf(d);
		this.putIn(d, new Vec3(48.0, R, 24.5), 90.0F, 10.0F);
		this.context.waitTicks(20);
		this.camera((t, p) -> {
			double k = ease(Mth.clamp(t / 5.0, 0.0, 1.0));
			Vec3 from = base.add(48.6 - 1.0 * k, R + 1.4 + 2.5 * k, 24.5 + 0.4 * k);
			Vec3 to = base.add(40.5, R + 3.0 + 4.0 * k, 24.5);
			return look(from, to, 0.0F, 80.0F);
		});
		this.record("story_reactor", () -> this.context.waitTicks(100));
	}

	/** Mission 5: Hale's trap: the cell's field snaps shut; M-31 works it open again. */
	void storyCell() {
		this.server.runCommand("gamemode survival @a");
		this.enter(4, "m5.route", 20);
		this.unseen();
		this.flags("trust.hale", "droid.m31");
		this.server.runOnServer(s -> Story.updateDroids(this.session(s)));
		this.dump("m5.route");
		this.hud(true);
		this.context.runOnClient(client -> Video.hideScreens = true);
		BlockPos d = this.destroyer();
		Vec3 base = Vec3.atLowerCornerOf(d);
		this.context.waitTicks(20);
		this.putIn(d, new Vec3(31.5, H, 0.2), 0.0F, 0.0F);
		this.context.waitTicks(4);
		// Outside the cell, low: the player walks in, the field comes on.
		this.camera((t, p) -> {
			double k = ease(Mth.clamp(t / 6.0, 0.0, 1.0));
			Vec3 from = base.add(30.2 + 0.4 * k, H + 1.3, -1.6 + 0.6 * k);
			Vec3 to = base.add(31.6, H + 1.2, 5.0);
			return look(from, to, 0.0F, 70.0F);
		});
		this.record("story_cell_trap", () -> {
			this.context.getInput().holdKey(options -> options.keyUp);

			for (int i = 0; i < 40 && !"m5.cell".equals(this.step()); i++) {
				this.context.waitTick();
			}

			this.context.getInput().releaseKey(options -> options.keyUp);

			if (!"m5.cell".equals(this.step())) {
				this.put(new Vec3(31.5, H, 6.5), 180.0F, 0.0F);
			}

			for (int i = 0; i < 60 && !this.on(s -> this.session(s).has("m5.trapped")); i++) {
				if (!this.line().isEmpty()) {
					List<String> answers = this.on(s -> StoryTesting.answers(this.session(s)));
					this.context.runOnClient(client -> StoryClient.send(StoryActionPayload.ANSWER, "", answers.isEmpty() ? -1 : 0));
				}

				this.context.waitTicks(2);
			}

			this.context.waitTicks(50);
		});
		this.converse();
		SaberCraft.LOGGER.info("VIDEO cell trapped {} step {}", this.on(s -> this.session(s).has("m5.trapped")), this.step());
		// Facing out through the field; M-31 at its emitter, then the way out.
		this.server.runOnServer(s -> this.me(s).setYRot(180.0F));
		this.context.getInput().lookAt(180.0F, 0.0F);
		this.camera((t, p) -> {
			double k = ease(Mth.clamp(t / 9.0, 0.0, 1.0));
			Vec3 from = base.add(32.9 - 0.6 * k, H + 1.5, -0.8 - 0.3 * k);
			Vec3 to = base.add(31.4, H + 1.1, 4.0);
			return look(from, to, 0.0F, 70.0F);
		});
		this.record("story_cell_open", () -> {
			for (int attempt = 0; attempt < 3 && this.on(s -> StoryTesting.cellFieldStage(this.session(s))) == 0 && !this.on(s -> this.session(s).has("cell2.open")); attempt++) {
				this.context.getInput().pressKey(DroidControl.ABILITY_KEY);
				this.context.waitTicks(10);

				if (this.on(s -> StoryTesting.cellFieldStage(this.session(s))) == 0) {
					this.server.runOnServer(s -> {
						DroidEntity droid = Droids.droid(this.me(s), DroidType.MOUSE);

						if (droid != null) {
							droid.teleportToOwner();
						}
					});
					this.context.waitTicks(10);
				}
			}

			for (int i = 0; i < 300 && !this.on(s -> this.session(s).has("cell2.open")); i++) {
				this.context.waitTick();
			}

			this.context.waitTicks(10);
			this.context.getInput().holdKey(options -> options.keyUp);
			this.context.waitTicks(40);
			this.context.getInput().releaseKey(options -> options.keyUp);
		});
	}

	/** Mission 5: crouching up behind the detention block's guard, and overpowering him (its film). */
	void storyTakedown() {
		this.server.runCommand("gamemode survival @a");
		this.enter(4, "m5.r2", 30);
		this.dump("m5.r2");
		this.hud(true);
		this.context.runOnClient(client -> {
			Video.hideScreens = true;
			Video.fovOverride = FILM_FOV;
		});
		BlockPos d = this.destroyer();
		Vec3 base = Vec3.atLowerCornerOf(d);
		// Wait for him to look away from the door (into the room, his back to where the player comes from).
		Object[] guard = this.on(s -> {
			Figure g = this.session(s).figure("det_guard");
			return g == null ? null : new Object[] {g.position(), g.yaw};
		});

		if (guard == null) {
			SaberCraft.LOGGER.info("VIDEO takedown: no guard");
			return;
		}

		this.server.runOnServer(s -> StoryTesting.unseen(this.session(s), 100000));
		this.server.runOnServer(s -> {
			Figure g = this.session(s).figure("det_guard");
			g.yaw = (float) guard[1];
		});
		Vec3 post = (Vec3) guard[0];
		Vec3 look = this.on(s -> this.session(s).figure("det_guard").look());
		Vec3 flat = new Vec3(look.x, 0.0, look.z).normalize();
		Vec3 start = post.subtract(flat.scale(4.2));
		float yaw = (float) Math.toDegrees(Math.atan2(-flat.x, flat.z));
		SaberCraft.LOGGER.info("VIDEO takedown guard {} yaw {} start {}", post, guard[1], start);
		this.putIn(d, start, yaw, 8.0F);
		this.context.getInput().holdKey(options -> options.keyShift);
		this.context.waitTicks(10);
		Vec3 side = new Vec3(-flat.z, 0.0, flat.x);
		Vec3 mid = base.add(post.subtract(flat.scale(2.0)));
		this.camera(notInFilm((t, p) -> {
			double k = ease(Mth.clamp(t / 4.0, 0.0, 1.0));
			Vec3 from = mid.add(side.scale(3.4 - 0.6 * k)).add(flat.scale(-0.8 + 0.6 * k)).add(0.0, 0.9 + 0.2 * k, 0.0);
			return look(from, mid.add(flat.scale(0.6)).add(0.0, 1.0, 0.0), 0.0F, 70.0F);
		}));
		this.record("story_takedown", () -> {
			this.context.getInput().holdKey(options -> options.keyUp);

			for (int i = 0; i < 80; i++) {
				this.context.waitTick();
				double away = this.on(s -> this.session(s).local(Story.DESTROYER).distanceTo(post));

				if (away < 1.55) {
					break;
				}
			}

			this.context.getInput().releaseKey(options -> options.keyUp);
			this.context.waitTicks(3);
			this.server.runOnServer(s -> StoryTesting.takedownCrouched(this.session(s)));
			String film = this.film(10);
			SaberCraft.LOGGER.info("VIDEO takedown film {}", film);

			for (int i = 0; i < 200 && this.filmOn(); i++) {
				this.context.waitTick();
			}

			this.context.waitTicks(10);
		});
		this.context.getInput().releaseKey(options -> options.keyShift);
	}

	/** Mission 6: the lab: the saber in its field; taking it (its film). */
	void storySaber() {
		this.server.runCommand("gamemode survival @a");
		this.enter(5, "m6.saber", 20);
		this.armour();
		this.unseen();
		this.dump("m6.saber");
		this.hud(true);
		this.context.runOnClient(client -> {
			Video.hideScreens = true;
			Video.fovOverride = FILM_FOV;
		});
		BlockPos d = this.destroyer();
		Vec3 base = Vec3.atLowerCornerOf(d);
		Vec3 field = Vec3.atCenterOf(DestroyerInterior.SABER_FIELD);
		this.putIn(d, new Vec3(44.5, R, 46.5), 0.0F, 10.0F);
		this.context.waitTicks(10);
		this.camera(notInFilm((t, p) -> {
			double k = ease(Mth.clamp(t / 4.0, 0.0, 1.0));
			Vec3 from = base.add(field).add(0.9 - 0.5 * k, 0.9 - 0.2 * k, -3.2 + 1.4 * k);
			return look(from, base.add(field).add(0.0, 0.6, 0.0), 0.0F, 66.0F);
		}));
		this.record("story_saber_push", () -> this.context.waitTicks(80));
		this.camera(null);
		this.server.runOnServer(s -> this.session(s).talk("m6_saber", null));
		this.waitLine(40);
		this.record("story_saber_take", () -> {
			this.converse("take");
			this.film(40);

			for (int i = 0; i < 400 && this.filmOn(); i++) {
				this.context.waitTick();
			}

			this.context.waitTicks(10);
		});
	}

	/** Mission 6: the way to the hangar under fire; the saber's guard turns the bolts. */
	void storyPursuit() {
		this.server.runCommand("gamemode survival @a");
		this.enter(5, "m6.escape2", 10);
		this.flags("saber.taken");
		this.server.runCommand("effect give @a minecraft:resistance 100000 4 true");
		this.server.runCommand("effect give @a minecraft:regeneration 100000 4 true");
		this.server.runCommand("item replace entity @a weapon.mainhand with " + saber("skywalker", "blue"));
		this.dump("m6.escape2");
		this.hud(true);
		this.context.runOnClient(client -> Video.hideScreens = true);
		this.put(new Vec3(36.5, H, -4.0), 180.0F, 2.0F);
		this.context.waitTicks(10);
		this.context.getInput().holdKey(com.phiro.sabercraft.client.ability.SaberAbilityClient.GUARD_KEY);
		// Over the shoulder, towards the troopers.
		this.camera(follow(180.0F, new Vec3(0.85, 1.85, -2.3), new Vec3(-0.2, 1.4, 6.0), 70.0F, 0.0));
		this.record("story_pursuit_back", () -> this.context.waitTicks(90));
		// From the front, low: the bolts come at the camera and off the blade.
		this.camera(follow(180.0F, new Vec3(-1.1, 1.0, 2.4), new Vec3(0.1, 1.45, 0.0), 68.0F, 0.0));
		this.record("story_pursuit_front", () -> this.context.waitTicks(90));
		this.context.getInput().releaseKey(com.phiro.sabercraft.client.ability.SaberAbilityClient.GUARD_KEY);
	}

	/** Mission 6: the Shadowblade: his film, the fight, the lock, his ring of blades, his throw. */
	void storyDuel() {
		this.server.runCommand("gamemode survival @a");
		this.enter(5, "m6.duel", 0);
		this.flags("saber.taken", "droid.m31", "droid.r2v7");
		this.server.runOnServer(s -> Story.updateDroids(this.session(s)));
		this.server.runCommand("effect give @a minecraft:resistance 100000 4 true");
		this.server.runCommand("effect give @a minecraft:regeneration 100000 4 true");
		this.server.runCommand("item replace entity @a weapon.mainhand with " + saber("skywalker", "blue"));
		this.dump("m6.duel");
		this.hud(true);
		this.context.runOnClient(client -> {
			Video.hideScreens = true;
			Video.fovOverride = FILM_FOV;
		});
		this.put(new Vec3(40.5, H, -21.0), 180.0F, 0.0F);
		String film = this.film(200);
		SaberCraft.LOGGER.info("VIDEO duel film {}", film);

		if (film != null) {
			this.record("story_duel_film", () -> {
				for (int i = 0; i < 400 && this.filmOn(); i++) {
					this.context.waitTick();
				}

				this.context.waitTicks(4);
			});
		}

		this.skipFilms(300);
		this.converse();
		this.dump("m6.duel fight");
		// The fight, from the side of the line between them.
		this.camera(this.duelSide(4.6, 1.3, 1.0));
		this.record("story_duel_fight", () -> {
			for (int i = 0; i < 10; i++) {
				this.faceHim();
				this.context.getInput().pressKey(options -> options.keyAttack);
				this.context.waitTicks(i % 3 == 2 ? 16 : 9);
			}
		});
		this.camera(this.duelSide(-3.8, 0.9, 1.0));
		this.record("story_duel_fight2", () -> {
			for (int i = 0; i < 8; i++) {
				this.faceHim();

				if (i == 3) {
					this.context.getInput().holdKeyFor(com.phiro.sabercraft.client.ability.SaberAbilityClient.GUARD_KEY, 14);
				} else {
					this.context.getInput().pressKey(options -> options.keyAttack);
					this.context.waitTicks(10);
				}
			}
		});
		this.camera(null);
		// Half his strength: the lock (its film), the second blade.
		this.server.runOnServer(s -> StoryTesting.halfStrength(this.session(s), this.session(s).figure("shadow"), this.me(s)));
		String mid = this.film(40);
		SaberCraft.LOGGER.info("VIDEO duel mid film {}", mid);

		if (mid != null) {
			this.record("story_duel_mid", () -> {
				for (int i = 0; i < 400 && this.filmOn(); i++) {
					this.context.waitTick();
				}

				this.context.waitTicks(4);
			});
		}

		this.skipFilms(60);
		this.converse();
		// His ring of blades, spinning; the camera low and close round him.
		this.faceHim();
		this.camera(this.duelOrbit(4.2, 0.6, 1.0));
		this.record("story_duel_ring", () -> {
			this.server.runOnServer(s -> StoryTesting.spinNow(this.session(s), this.session(s).figure("shadow")));
			this.context.waitTicks(70);
		});
		// His throw: the staff comes spinning at the player.
		this.server.runOnServer(s -> {
			StorySession session = this.session(s);
			Figure him = session.figure("shadow");
			Vec3 at = him.position();
			Vec3 me = session.local(Story.DESTROYER);
			Vec3 away = me.subtract(at).multiply(1.0, 0.0, 1.0).normalize();
			Vec3 spot = StoryTesting.openSpot(session, him, 7.0, at.add(away.scale(7.0)));
			Vec3 world = spot.add(Vec3.atLowerCornerOf(session.destroyer));
			this.me(s).teleportTo(s.getLevel(com.phiro.sabercraft.interior.ShipInteriors.DIMENSION), world.x, world.y, world.z, java.util.Set.of(), 0.0F, 0.0F, true);
		});
		this.context.waitTicks(4);
		this.faceHim();
		this.camera(this.duelBehind(2.6, 1.7, 1.0));
		this.record("story_duel_throw", () -> {
			this.context.waitTicks(4);
			this.server.runOnServer(s -> StoryTesting.throwNow(this.session(s), this.session(s).figure("shadow")));

			for (int i = 0; i < 12; i++) {
				this.faceHim();
				this.context.waitTicks(5);
			}
		});
		this.camera(null);
	}

	/** Redo: walking into the hangar between its door guards, in their armour; followed. */
	void storyDisguise2() {
		this.server.runCommand("gamemode survival @a");
		this.bright();
		this.enter(3, "m4.brief", 20);
		this.unseen();
		this.server.runOnServer(s -> StoryTesting.putOnArmour(this.session(s)));
		this.hud(true);
		this.context.runOnClient(client -> Video.hideScreens = true);
		this.context.waitTicks(20);
		BlockPos d = this.destroyer();
		this.putIn(d, new Vec3(40.5, H, -7.5), 180.0F, 2.0F);
		this.context.waitTicks(10);
		this.camera(follow(180.0F, new Vec3(0.9, 1.9, -2.7), new Vec3(-0.1, 1.5, 3.5), 70.0F, 0.0));
		this.record("story_disguise_walk2", () -> {
			this.context.getInput().holdKey(options -> options.keyUp);
			this.context.waitTicks(80);
			this.context.getInput().releaseKey(options -> options.keyUp);
		});
		// From in front, low, the player walking at the camera, the guards behind.
		this.putIn(d, new Vec3(40.5, H, -10.0), 180.0F, 2.0F);
		this.context.waitTicks(10);
		this.camera(follow(180.0F, new Vec3(-0.7, 0.9, 3.4), new Vec3(0.0, 1.55, 0.0), 68.0F, 0.0));
		this.record("story_disguise_front2", () -> {
			this.context.getInput().holdKey(options -> options.keyUp);
			this.context.waitTicks(70);
			this.context.getInput().releaseKey(options -> options.keyUp);
		});
	}

	/** Redo: crouching past the hangar's door guards, behind their backs. */
	void storySneak2() {
		this.server.runCommand("gamemode survival @a");
		this.bright();
		this.enter(1, "m2.kestrel", 20);
		this.unseen();
		this.dump("m2.kestrel");
		this.hud(true);
		this.context.runOnClient(client -> Video.hideScreens = true);
		BlockPos d = this.destroyer();
		this.putIn(d, new Vec3(40.5, H, -12.0), 180.0F, 0.0F);
		this.context.getInput().holdKey(options -> options.keyShift);
		this.context.waitTicks(12);
		this.camera(follow(180.0F, new Vec3(-1.0, 0.55, -2.1), new Vec3(0.1, 1.0, 4.0), 72.0F, 0.0));
		this.record("story_sneak_guards", () -> {
			this.context.getInput().holdKey(options -> options.keyUp);
			this.context.waitTicks(90);
			this.context.getInput().releaseKey(options -> options.keyUp);
		});
		// Low from the side, the guards' backs in front.
		this.putIn(d, new Vec3(40.5, H, -12.0), 180.0F, 0.0F);
		this.context.waitTicks(8);
		this.camera(follow(180.0F, new Vec3(1.9, 0.6, 0.6), new Vec3(-0.3, 0.8, 1.2), 70.0F, 0.0));
		this.record("story_sneak_side", () -> {
			this.context.getInput().holdKey(options -> options.keyUp);
			this.context.waitTicks(80);
			this.context.getInput().releaseKey(options -> options.keyUp);
		});
		this.context.getInput().releaseKey(options -> options.keyShift);
	}

	/** Redo 2: the hangar entrance guard from the front, the player creeping along the wall behind his back. */
	void storySneak3() {
		this.server.runCommand("gamemode survival @a");
		this.bright();
		this.enter(1, "m2.kestrel", 20);
		this.armour();
		this.unseen();
		this.hud(true);
		this.context.runOnClient(client -> Video.hideScreens = true);
		BlockPos d = this.destroyer();
		Vec3 base = Vec3.atLowerCornerOf(d);
		this.putIn(d, new Vec3(40.2, H, -16.65), 270.0F, 10.0F);
		this.context.getInput().holdKey(options -> options.keyShift);
		this.context.waitTicks(12);
		Tracker smooth = new Tracker(0.25);
		this.camera(notInFilm((t, p) -> {
			LocalPlayer player = mc().player;

			if (player == null) {
				return null;
			}

			Vec3 at = smooth.at(t, player.getPosition(p));
			Vec3 from = base.add(48.3, H + 1.7, -23.2);
			return look(from, at.add(-0.4, 0.75, 0.0), 0.0F, 52.0F);
		}));
		this.record("story_sneak_front", () -> {
			this.context.getInput().holdKey(options -> options.keyUp);
			this.context.waitTicks(85);
			this.context.getInput().releaseKey(options -> options.keyUp);
		});
		// Low behind the player along the wall, the guard's back ahead.
		this.putIn(d, new Vec3(39.4, H, -16.65), 270.0F, 10.0F);
		this.context.waitTicks(10);
		this.camera(follow(270.0F, new Vec3(-0.85, 0.8, -2.3), new Vec3(-0.2, 0.75, 3.5), 66.0F, 0.0));
		this.record("story_sneak_behind", () -> {
			this.context.getInput().holdKey(options -> options.keyUp);
			this.context.waitTicks(70);
			this.context.getInput().releaseKey(options -> options.keyUp);
		});
		this.context.getInput().releaseKey(options -> options.keyShift);
	}

	/** Redo: up behind the detention block's guard, crouching; the takedown (its film). */
	void storyTakedown2() {
		this.server.runCommand("gamemode survival @a");
		this.bright();
		this.enter(4, "m5.r2", 30);
		this.armour();
		this.hud(true);
		this.context.runOnClient(client -> {
			Video.hideScreens = true;
			Video.fovOverride = FILM_FOV;
		});
		BlockPos d = this.destroyer();
		this.server.runOnServer(s -> StoryTesting.unseen(this.session(s), 100000));
		Vec3 post = this.on(s -> this.session(s).figure("det_guard").position());
		Vec3 look = this.on(s -> this.session(s).figure("det_guard").look());
		Vec3 flat = new Vec3(look.x, 0.0, look.z).normalize();
		Vec3 start = post.subtract(flat.scale(3.4));
		float yaw = (float) Math.toDegrees(Math.atan2(-flat.x, flat.z));
		this.putIn(d, start, yaw, 6.0F);
		this.context.getInput().holdKey(options -> options.keyShift);
		this.context.waitTicks(10);
		this.camera(notInFilm(follow(yaw, new Vec3(0.55, 1.25, -1.5), new Vec3(-0.1, 1.2, 3.0), 72.0F, 0.0)));
		this.record("story_takedown2", () -> {
			this.context.getInput().holdKey(options -> options.keyUp);
			this.context.waitTicks(36);
			this.context.getInput().releaseKey(options -> options.keyUp);
			this.context.waitTicks(2);
			// Right behind him as he stands now, and the takedown.
			this.server.runOnServer(s -> {
				StorySession session = this.session(s);
				Figure guard = session.figure("det_guard");
				Vec3 back = guard.position().subtract(guard.look().multiply(1.0, 0.0, 1.0).normalize().scale(1.4));
				Vec3 world = back.add(Vec3.atLowerCornerOf(session.destroyer));
				this.me(s).teleportTo(s.getLevel(com.phiro.sabercraft.interior.ShipInteriors.DIMENSION), world.x, world.y, world.z, java.util.Set.of(), guard.yaw, 0.0F, true);
				StoryTesting.takedownCrouched(session);
			});
			String film = this.film(10);
			SaberCraft.LOGGER.info("VIDEO takedown2 film {}", film);

			for (int i = 0; i < 200 && this.filmOn(); i++) {
				this.context.waitTick();
			}

			this.context.waitTicks(6);
		});
		this.context.getInput().releaseKey(options -> options.keyShift);
	}

	/** Redo: in the cell, behind the player, the field ahead; M-31 works it open, out. */
	void storyCell2() {
		this.server.runCommand("gamemode survival @a");
		this.bright();
		this.enter(4, "m5.route", 20);
		this.unseen();
		this.flags("trust.hale", "droid.m31");
		this.server.runOnServer(s -> Story.updateDroids(this.session(s)));
		this.hud(true);
		this.context.runOnClient(client -> Video.hideScreens = true);
		this.context.waitTicks(20);
		this.put(new Vec3(31.5, H, 6.5), 180.0F, 0.0F);

		for (int i = 0; i < 80 && !this.on(s -> this.session(s).has("m5.trapped")); i++) {
			if (!this.line().isEmpty()) {
				this.context.runOnClient(client -> StoryClient.send(StoryActionPayload.ANSWER, "", -1));
			}

			this.context.waitTicks(2);
		}

		this.converse();
		this.context.waitTicks(40);
		this.put(new Vec3(31.5, H, 5.0), 180.0F, 0.0F);
		this.context.waitTicks(10);
		this.camera(follow(180.0F, new Vec3(0.55, 1.75, -1.5), new Vec3(-0.1, 1.3, 3.0), 72.0F, 0.0));
		this.record("story_cell_open2", () -> {
			this.context.waitTicks(10);

			for (int attempt = 0; attempt < 3 && this.on(s -> StoryTesting.cellFieldStage(this.session(s))) == 0 && !this.on(s -> this.session(s).has("cell2.open")); attempt++) {
				this.context.getInput().pressKey(DroidControl.ABILITY_KEY);
				this.context.waitTicks(10);

				if (this.on(s -> StoryTesting.cellFieldStage(this.session(s))) == 0) {
					this.server.runOnServer(s -> {
						DroidEntity droid = Droids.droid(this.me(s), DroidType.MOUSE);

						if (droid != null) {
							droid.teleportToOwner();
						}
					});
					this.context.waitTicks(10);
				}
			}

			for (int i = 0; i < 300 && !this.on(s -> this.session(s).has("cell2.open")); i++) {
				this.context.waitTick();
			}

			this.context.waitTicks(8);
			this.context.getInput().holdKey(options -> options.keyUp);
			this.context.waitTicks(40);
			this.context.getInput().releaseKey(options -> options.keyUp);
		});
	}

	/** Redo 2: the cell from the corridor, the field falling, the player stepping out. */
	void storyCell3() {
		this.server.runCommand("gamemode survival @a");
		this.bright();
		this.enter(4, "m5.route", 20);
		this.armour();
		this.unseen();
		this.flags("trust.hale", "droid.m31");
		this.server.runOnServer(s -> Story.updateDroids(this.session(s)));
		this.hud(true);
		this.context.runOnClient(client -> Video.hideScreens = true);
		this.context.waitTicks(20);
		this.put(new Vec3(31.5, H, 6.5), 180.0F, 0.0F);

		for (int i = 0; i < 80 && !this.on(s -> this.session(s).has("m5.trapped")); i++) {
			if (!this.line().isEmpty()) {
				this.context.runOnClient(client -> StoryClient.send(StoryActionPayload.ANSWER, "", -1));
			}

			this.context.waitTicks(2);
		}

		this.converse();
		this.context.waitTicks(40);
		this.put(new Vec3(31.5, H, 5.0), 180.0F, 0.0F);
		this.context.waitTicks(10);
		Vec3 base = Vec3.atLowerCornerOf(this.destroyer());
		this.camera(notInFilm((t, p) -> look(base.add(31.1, H + 1.5, -0.45), base.add(31.5, H + 1.15, 4.6), 0.0F, 66.0F)));
		this.record("story_cell_front", () -> {
			this.context.waitTicks(10);

			for (int attempt = 0; attempt < 3 && this.on(s -> StoryTesting.cellFieldStage(this.session(s))) == 0 && !this.on(s -> this.session(s).has("cell2.open")); attempt++) {
				this.context.getInput().pressKey(DroidControl.ABILITY_KEY);
				this.context.waitTicks(10);

				if (this.on(s -> StoryTesting.cellFieldStage(this.session(s))) == 0) {
					this.server.runOnServer(s -> {
						DroidEntity droid = Droids.droid(this.me(s), DroidType.MOUSE);

						if (droid != null) {
							droid.teleportToOwner();
						}
					});
					this.context.waitTicks(10);
				}
			}

			for (int i = 0; i < 300 && !this.on(s -> this.session(s).has("cell2.open")); i++) {
				this.context.waitTick();
			}

			this.context.waitTicks(8);
			this.context.getInput().holdKey(options -> options.keyUp);
			this.context.waitTicks(16);
			this.context.getInput().releaseKey(options -> options.keyUp);
			this.context.waitTicks(20);
		});
	}

	/** Redo: the grip from behind and to the right, the creeper rising beyond the player. */
	void grip2() {
		this.clearing(12);
		this.context.runOnClient(client -> {
			OutfitClient.choose(Outfit.OBI_WAN.id().toString());
			ImmersionConfig.get().planet = "tatooine";
		});
		this.server.runCommand("gamemode creative @a");
		this.server.runCommand("item replace entity @a hotbar.0 with " + saber("kenobi", "blue"));
		this.select(0);
		this.server.runCommand("time set 12800");
		this.context.getInput().lookAt(180.0F, 2.0F);
		this.hud(true);
		this.waitSky();
		Vec3 at = this.on(s -> this.me(s).position());
		this.server.runCommand(String.format(Locale.ROOT, "summon minecraft:creeper %.2f %.2f %.2f {PersistenceRequired:1b,Rotation:[0f,0f],attributes:[{id:\"minecraft:movement_speed\",base:0.0}]}",
				at.x, at.y, at.z - 3.8));
		this.context.waitTicks(30);
		this.camera((t, p) -> {
			double k = ease(Mth.clamp(t / 3.5, 0.0, 1.0));
			Vec3 from = at.add(1.4 - 0.2 * k, 0.9 + 0.15 * k, 3.2 - 0.5 * k);
			Vec3 to = at.add(-0.1, 1.5 + 0.9 * k, -2.6);
			return look(from, to, 0.0F, 68.0F);
		});
		this.record("force_grip2", () -> {
			this.context.waitTicks(5);
			this.context.getInput().holdKey(com.phiro.sabercraft.client.ability.SaberAbilityClient.GRIP_KEY);
			this.context.waitTicks(25);
			this.smoothLook(180.0F, 2.0F, 180.0F, -24.0F, 25);
			this.context.getInput().releaseKey(com.phiro.sabercraft.client.ability.SaberAbilityClient.GRIP_KEY);
			this.context.waitTicks(15);
		});
		this.server.runCommand("kill @e[type=minecraft:creeper]");
	}

	/** Redo of the duel with the story's own (green) saber, the fight moved into the open hangar. */
	void storyDuel2() {
		this.server.runCommand("gamemode survival @a");
		this.bright();
		this.enter(5, "m6.duel", 0);
		this.flags("saber.taken", "droid.m31", "droid.r2v7");
		this.server.runOnServer(s -> Story.updateDroids(this.session(s)));
		this.server.runCommand("effect give @a minecraft:resistance 100000 4 true");
		this.server.runCommand("effect give @a minecraft:regeneration 100000 4 true");
		this.storySaberInHand();
		this.hud(true);
		this.context.runOnClient(client -> {
			Video.hideScreens = true;
			Video.fovOverride = FILM_FOV;
		});
		this.put(new Vec3(40.5, H, -21.0), 180.0F, 0.0F);
		String film = this.film(200);

		if (film != null) {
			this.record("story_duel2_film", () -> {
				for (int i = 0; i < 400 && this.filmOn(); i++) {
					this.context.waitTick();
				}

				this.context.waitTicks(4);
			});
		}

		this.skipFilms(300);
		this.converse();
		this.storySaberInHand();
		this.put(new Vec3(40.5, H, -34.0), 0.0F, 0.0F);
		this.context.waitTicks(30);
		this.dump("duel2 fight");
		this.camera(this.duelSide(3.4, 1.1, 1.0));
		this.record("story_duel2_fight", () -> {
			for (int i = 0; i < 10; i++) {
				this.faceHim();
				this.context.getInput().pressKey(options -> options.keyAttack);
				this.context.waitTicks(i % 3 == 2 ? 14 : 9);
			}
		});
		this.camera(this.duelSide(-3.0, 0.7, 1.1));
		this.record("story_duel2_fight2", () -> {
			for (int i = 0; i < 9; i++) {
				this.faceHim();

				if (i == 4) {
					this.context.getInput().holdKeyFor(com.phiro.sabercraft.client.ability.SaberAbilityClient.GUARD_KEY, 14);
				} else {
					this.context.getInput().pressKey(options -> options.keyAttack);
					this.context.waitTicks(10);
				}
			}
		});
		this.camera(null);
		this.server.runOnServer(s -> StoryTesting.halfStrength(this.session(s), this.session(s).figure("shadow"), this.me(s)));
		String mid = this.film(40);

		if (mid != null) {
			this.record("story_duel2_mid", () -> {
				for (int i = 0; i < 400 && this.filmOn(); i++) {
					this.context.waitTick();
				}

				this.context.waitTicks(4);
			});
		}

		this.skipFilms(60);
		this.converse();
		this.put(new Vec3(40.5, H, -38.0), 0.0F, 0.0F);
		this.context.waitTicks(30);
		this.faceHim();
		this.camera(this.duelOrbit(3.0, 0.45, 1.1));
		this.record("story_duel2_ring", () -> {
			this.server.runOnServer(s -> StoryTesting.spinNow(this.session(s), this.session(s).figure("shadow")));
			this.context.waitTicks(70);
		});
		this.server.runOnServer(s -> {
			StorySession session = this.session(s);
			Figure him = session.figure("shadow");
			Vec3 at = him.position();
			Vec3 me = session.local(Story.DESTROYER);
			Vec3 away = me.subtract(at).multiply(1.0, 0.0, 1.0).normalize();
			Vec3 spot = StoryTesting.openSpot(session, him, 6.5, at.add(away.scale(6.5)));
			Vec3 world = spot.add(Vec3.atLowerCornerOf(session.destroyer));
			this.me(s).teleportTo(s.getLevel(com.phiro.sabercraft.interior.ShipInteriors.DIMENSION), world.x, world.y, world.z, java.util.Set.of(), 0.0F, 0.0F, true);
		});
		this.context.waitTicks(4);
		this.faceHim();
		this.camera(this.behindHim(2.2, 1.9));
		this.record("story_duel2_throw", () -> {
			this.context.waitTicks(4);
			this.server.runOnServer(s -> StoryTesting.throwNow(this.session(s), this.session(s).figure("shadow")));

			for (int i = 0; i < 12; i++) {
				this.faceHim();
				this.context.waitTicks(5);
			}
		});
		this.camera(null);
	}

	/** The crawl way seen from inside it, ahead of the player (looking back at them crawling towards the camera). */
	void storyVent3() {
		this.server.runCommand("gamemode survival @a");
		this.bright();
		this.enter(4, "m5.route", 20);
		this.armour();
		this.unseen();
		this.hud(true);
		this.context.runOnClient(client -> Video.hideScreens = true);
		BlockPos d = this.destroyer();
		// ahead (z), up, to the side, and whether the camera goes along with the player
		double[][] looks = {{2.3, 0.5, 0.0, 1.0}, {3.1, 0.62, 0.22, 1.0}, {4.2, 0.45, 0.0, 0.0}, {1.7, 0.4, -0.2, 1.0}};

		for (int i = 0; i < looks.length; i++) {
			double[] l = looks[i];
			this.putIn(d, new Vec3(24.5, H, -3.2), 0.0F, 6.0F);
			this.context.waitTicks(20);
			Vec3 start = this.context.computeOnClient(client -> client.player.position());
			Tracker me = new Tracker(0.15);
			this.camera((t, p) -> {
				LocalPlayer player = mc().player;

				if (player == null) {
					return null;
				}

				Vec3 at = me.at(t, player.getPosition(p));
				Vec3 from = (l[3] > 0.5 ? at : start).add(l[2], l[1], l[0]);
				return look(from, at.add(0.0, 0.32, 0.0), 0.0F, 74.0F);
			});
			this.record("story_vent3_" + (char) ('a' + i), () -> {
				this.context.getInput().holdKey(options -> options.keyUp);
				this.context.waitTicks(60);
				this.context.getInput().releaseKey(options -> options.keyUp);
			});
			this.camera(null);
		}
	}

	/** The duel once more, for the short's fight: lower and closer, his moves seen from in front (several looks of each). */
	void storyDuel3() {
		this.server.runCommand("gamemode survival @a");
		this.bright();
		this.enter(5, "m6.duel", 0);
		this.armour();
		this.flags("saber.taken", "droid.m31", "droid.r2v7");
		this.server.runOnServer(s -> Story.updateDroids(this.session(s)));
		this.server.runCommand("effect give @a minecraft:resistance 100000 4 true");
		this.server.runCommand("effect give @a minecraft:regeneration 100000 4 true");
		this.storySaberInHand();
		this.hud(true);
		this.context.runOnClient(client -> {
			Video.hideScreens = true;
			Video.fovOverride = FILM_FOV;
		});
		this.put(new Vec3(40.5, H, -21.0), 180.0F, 0.0F);
		String film = this.film(200);

		if (film != null) {
			this.record("story_duel3_film", () -> {
				for (int i = 0; i < 400 && this.filmOn(); i++) {
					this.context.waitTick();
				}

				this.context.waitTicks(4);
			});
		}

		this.skipFilms(300);
		this.converse();
		this.storySaberInHand();
		this.put(new Vec3(40.5, H, -34.0), 0.0F, 0.0F);
		this.context.waitTicks(30);
		this.dump("duel3");
		// His spin, from in front of him: low and close, then a little higher from the side.
		double[][] spins = {{2.7, 0.5, 0.35, 1.45, 76.0}, {3.3, -1.4, 1.15, 1.25, 70.0}, {2.2, 0.0, 2.6, 0.9, 80.0}};

		for (int i = 0; i < spins.length; i++) {
			double[] l = spins[i];
			this.apart(6.5);
			this.camera(this.beforeHim(l[0], l[1], l[2], l[3], (float) l[4]));
			this.record("story_duel3_spin" + (char) ('a' + i), () -> {
				this.context.waitTicks(5);
				this.server.runOnServer(s -> StoryTesting.spinNow(this.session(s), this.session(s).figure("shadow")));

				for (int n = 0; n < 13; n++) {
					this.faceHim();
					this.context.waitTicks(4);
				}
			});
			this.context.waitTicks(30);
		}

		// His throw: the staff coming at the camera (beside the player), and from his side.
		for (int i = 0; i < 3; i++) {
			this.apart(7.0);
			this.camera(i == 0 ? this.duelBehind(1.5, 1.45, 1.2) : i == 1 ? this.beforeHim(4.6, 0.9, 1.1, 1.3, 62.0F) : this.duelSide(4.2, 1.3, 1.2));
			this.record("story_duel3_throw" + (char) ('a' + i), () -> {
				this.context.waitTicks(5);
				this.server.runOnServer(s -> StoryTesting.throwNow(this.session(s), this.session(s).figure("shadow")));

				for (int n = 0; n < 13; n++) {
					this.faceHim();
					this.context.waitTicks(4);
				}
			});
			this.context.waitTicks(40);
		}

		// His rush with the ring, at the camera.
		for (int i = 0; i < 2; i++) {
			this.apart(7.0);
			this.camera(i == 0 ? this.duelBehind(1.6, 1.35, 1.2) : this.beforeHim(5.2, -0.8, 0.6, 1.3, 66.0F));
			this.record("story_duel3_rush" + (char) ('a' + i), () -> {
				this.context.waitTicks(5);
				this.server.runOnServer(s -> StoryTesting.rushNow(this.session(s), this.session(s).figure("shadow")));

				for (int n = 0; n < 14; n++) {
					this.faceHim();
					this.context.waitTicks(4);
				}
			});
			this.context.waitTicks(40);
		}

		// The exchange of blows, close: from each side, over the player's shoulder, over his.
		for (int i = 0; i < 4; i++) {
			this.apart(2.4);
			this.camera(i == 0 ? this.duelSide(2.5, 1.15, 1.15) : i == 1 ? this.duelSide(-2.2, 0.55, 1.25) : i == 2 ? this.duelBehind(1.9, 1.55, 1.3) : this.behindHim(1.9, 1.75));
			this.record("story_duel3_blows" + (char) ('a' + i), () -> {
				for (int n = 0; n < 9; n++) {
					this.faceHim();
					this.context.getInput().pressKey(options -> options.keyAttack);
					this.context.waitTicks(n % 3 == 2 ? 12 : 8);
				}
			});
			this.context.waitTicks(20);
		}

		this.camera(null);
		// Half his strength: the scene in the middle of the fight, then the ring's mode.
		this.server.runOnServer(s -> StoryTesting.halfStrength(this.session(s), this.session(s).figure("shadow"), this.me(s)));
		String mid = this.film(40);

		if (mid != null) {
			this.record("story_duel3_mid", () -> {
				for (int i = 0; i < 400 && this.filmOn(); i++) {
					this.context.waitTick();
				}

				this.context.waitTicks(4);
			});
		}

		this.skipFilms(60);
		this.converse();
		double[][] rings = {{2.9, 0.6, 0.4, 1.45, 76.0}, {3.6, -1.5, 1.2, 1.25, 68.0}};

		for (int i = 0; i < rings.length; i++) {
			double[] l = rings[i];
			this.apart(6.5);
			this.server.runOnServer(s -> StoryTesting.ringModeNow(this.session(s), this.session(s).figure("shadow")));
			this.camera(this.beforeHim(l[0], l[1], l[2], l[3], (float) l[4]));
			this.record("story_duel3_ring" + (char) ('a' + i), () -> {
				for (int n = 0; n < 16; n++) {
					this.faceHim();
					this.context.waitTicks(4);
				}
			});
			this.context.waitTicks(20);
		}

		this.apart(2.4);
		this.camera(this.duelSide(2.6, 1.0, 1.2));
		this.record("story_duel3_blows2", () -> {
			for (int n = 0; n < 9; n++) {
				this.faceHim();
				this.context.getInput().pressKey(options -> options.keyAttack);
				this.context.waitTicks(n % 3 == 2 ? 12 : 8);
			}
		});
		this.camera(null);
	}

	/** Redo of the exchange of blows: three-quarter views that hold both fighters in an upright picture. */
	void storyDuel4() {
		this.server.runCommand("gamemode survival @a");
		this.bright();
		this.enter(5, "m6.duel", 0);
		this.armour();
		this.flags("saber.taken", "droid.m31", "droid.r2v7");
		this.server.runOnServer(s -> Story.updateDroids(this.session(s)));
		this.server.runCommand("effect give @a minecraft:resistance 100000 4 true");
		this.server.runCommand("effect give @a minecraft:regeneration 100000 4 true");
		this.storySaberInHand();
		this.hud(true);
		this.context.runOnClient(client -> {
			Video.hideScreens = true;
			Video.fovOverride = FILM_FOV;
		});
		this.put(new Vec3(40.5, H, -21.0), 180.0F, 0.0F);
		this.film(200);
		this.skipFilms(300);
		this.converse();
		this.storySaberInHand();
		this.put(new Vec3(40.5, H, -34.0), 0.0F, 0.0F);
		this.context.waitTicks(30);
		// across the line between them, along it (from the middle toward him), height, the look along and up, the lens
		double[][] views = {{2.4, -2.4, 1.4, 0.4, 1.0, 70.0}, {-2.4, 2.6, 1.5, -0.3, 1.0, 70.0}, {3.8, 0.0, 0.45, 0.0, 0.95, 84.0}, {2.8, -1.6, 2.6, 0.2, 0.8, 72.0}, {-2.2, -2.0, 0.6, 0.5, 1.1, 76.0}};

		for (int i = 0; i < views.length; i++) {
			double[] v = views[i];
			this.apart(2.4);
			this.camera(this.duelAngle(v[0], v[1], v[2], v[3], v[4], (float) v[5]));
			this.record("story_duel4_" + (char) ('a' + i), () -> {
				for (int n = 0; n < 9; n++) {
					this.faceHim();
					this.context.getInput().pressKey(options -> options.keyAttack);
					this.context.waitTicks(n % 3 == 2 ? 12 : 8);
				}
			});
			this.context.waitTicks(20);
		}

		this.camera(null);
	}

	/** Redo of the exchange of blows for an upright picture: over each fighter's shoulder with a long lens. */
	void storyDuel5() {
		this.server.runCommand("gamemode survival @a");
		this.bright();
		this.enter(5, "m6.duel", 0);
		this.armour();
		this.flags("saber.taken", "droid.m31", "droid.r2v7");
		this.server.runOnServer(s -> Story.updateDroids(this.session(s)));
		this.server.runCommand("effect give @a minecraft:resistance 100000 4 true");
		this.server.runCommand("effect give @a minecraft:regeneration 100000 4 true");
		this.storySaberInHand();
		this.hud(true);
		this.context.runOnClient(client -> {
			Video.hideScreens = true;
			Video.fovOverride = FILM_FOV;
		});
		this.put(new Vec3(40.5, H, -21.0), 180.0F, 0.0F);
		this.film(200);
		this.skipFilms(300);
		this.converse();
		this.storySaberInHand();
		this.put(new Vec3(40.5, H, -34.0), 0.0F, 0.0F);
		this.context.waitTicks(30);
		// over whom (0 the player, 1 him), back, to the side, height, the look's height on the other, the lens
		double[][] views = {{0, 1.3, 0.55, 1.75, 1.25, 48.0}, {1, 1.4, -0.6, 1.85, 1.2, 48.0}, {0, 1.0, -0.5, 0.7, 1.5, 56.0}, {1, 1.1, 0.5, 0.75, 1.3, 56.0}, {0, 1.7, 0.7, 2.1, 1.0, 44.0}, {1, 2.0, 0.0, 2.2, 1.0, 44.0}};

		for (int i = 0; i < views.length; i++) {
			double[] v = views[i];
			this.apart(2.4);
			this.camera(this.shoulder(v[0] > 0.5, v[1], v[2], v[3], v[4], (float) v[5]));
			this.record("story_duel5_" + (char) ('a' + i), () -> {
				for (int n = 0; n < 9; n++) {
					this.faceHim();
					this.context.getInput().pressKey(options -> options.keyAttack);
					this.context.waitTicks(n % 3 == 2 ? 12 : 8);
				}
			});
			this.context.waitTicks(20);
		}

		// From the side, far enough for both and their blades.
		this.apart(2.4);
		this.camera(this.duelAngle(5.8, 0.0, 0.9, 0.0, 1.0, 84.0F));
		this.record("story_duel5_side", () -> {
			for (int n = 0; n < 9; n++) {
				this.faceHim();
				this.context.getInput().pressKey(options -> options.keyAttack);
				this.context.waitTicks(n % 3 == 2 ? 12 : 8);
			}
		});
		this.camera(null);
	}

	/** Over one fighter's shoulder at the other (back along the line between them, to the side, up), a long lens. */
	Video.Shot shoulder(boolean overHim, double back, double side, double height, double look, float fov) {
		Tracker near = new Tracker(0.2);
		Tracker far = new Tracker(0.3);
		Tracker dir = new Tracker(0.6);
		return notInFilm((t, p) -> {
			LocalPlayer player = mc().player;
			Vec3 him = figureAt("shadow", p);

			if (player == null || him == null) {
				return null;
			}

			Vec3 me = player.getPosition(p);
			Vec3 n = near.at(t, overHim ? him : me);
			Vec3 f = far.at(t, overHim ? me : him);
			Vec3 line = f.subtract(n).multiply(1.0, 0.0, 1.0);
			line = dir.at(t, line.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, -1.0) : line.normalize());
			Vec3 across = new Vec3(-line.z, 0.0, line.x);
			Vec3 from = n.subtract(line.scale(back)).add(across.scale(side)).add(0.0, height, 0.0);
			return look(from, f.add(0.0, look, 0.0), 0.0F, fov);
		});
	}

	/** The camera off the line between the two (across it, along it from the middle toward him), on the middle. */
	Video.Shot duelAngle(double side, double along, double height, double lookAlong, double lookUp, float fov) {
		Tracker middle = new Tracker(0.3);
		Tracker dir = new Tracker(0.7);
		return notInFilm((t, p) -> {
			LocalPlayer player = mc().player;
			Vec3 him = figureAt("shadow", p);

			if (player == null || him == null) {
				return null;
			}

			Vec3 me = player.getPosition(p);
			Vec3 m = middle.at(t, me.add(him).scale(0.5));
			Vec3 line = him.subtract(me).multiply(1.0, 0.0, 1.0);
			line = dir.at(t, line.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, -1.0) : line.normalize());
			Vec3 across = new Vec3(-line.z, 0.0, line.x);
			Vec3 from = m.add(across.scale(side)).add(line.scale(along)).add(0.0, height, 0.0);
			return look(from, m.add(line.scale(lookAlong)).add(0.0, lookUp, 0.0), 0.0F, fov);
		});
	}

	/** Sets the player that far from him (an open place, on the side the player is on), facing him. */
	void apart(double distance) {
		this.server.runOnServer(s -> {
			StorySession session = this.session(s);
			Figure him = session.figure("shadow");
			Vec3 at = him.position();
			Vec3 me = session.local(Story.DESTROYER);
			Vec3 away = me.subtract(at).multiply(1.0, 0.0, 1.0);
			away = away.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, -1.0) : away.normalize();
			Vec3 spot = StoryTesting.openSpot(session, him, distance, at.add(away.scale(distance)));
			Vec3 world = spot.add(Vec3.atLowerCornerOf(session.destroyer));
			this.me(s).teleportTo(s.getLevel(com.phiro.sabercraft.interior.ShipInteriors.DIMENSION), world.x, world.y, world.z, java.util.Set.of(), 0.0F, 0.0F, true);
		});
		this.context.waitTicks(4);
		this.faceHim();
	}

	/** In front of him, on the line to the player (dist along it, side across it): looking up at him. */
	Video.Shot beforeHim(double dist, double side, double height, double look, float fov) {
		Tracker him = new Tracker(0.3);
		Tracker dir = new Tracker(0.9);
		return notInFilm((t, p) -> {
			LocalPlayer player = mc().player;
			Vec3 h0 = figureAt("shadow", p);

			if (player == null || h0 == null) {
				return null;
			}

			Vec3 h = him.at(t, h0);
			Vec3 line = player.getPosition(p).subtract(h).multiply(1.0, 0.0, 1.0);
			line = dir.at(t, line.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, 1.0) : line.normalize());
			Vec3 across = new Vec3(-line.z, 0.0, line.x);
			Vec3 from = h.add(line.scale(dist)).add(across.scale(side)).add(0.0, height, 0.0);
			return look(from, h.add(0.0, look, 0.0), 0.0F, fov);
		});
	}

	/** Behind him, over his shoulder, at the player. */
	Video.Shot behindHim(double back, double height) {
		Tracker target = new Tracker(0.3);
		Tracker him = new Tracker(0.25);
		return notInFilm((t, p) -> {
			LocalPlayer player = mc().player;
			Vec3 h0 = figureAt("shadow", p);

			if (player == null || h0 == null) {
				return null;
			}

			Vec3 h = him.at(t, h0);
			Vec3 m = target.at(t, player.getPosition(p));
			Vec3 line = m.subtract(h).multiply(1.0, 0.0, 1.0).normalize();
			Vec3 side = new Vec3(-line.z, 0.0, line.x);
			Vec3 from = h.subtract(line.scale(back)).add(side.scale(0.9)).add(0.0, height, 0.0);
			return look(from, m.add(0.0, 1.1, 0.0), 0.0F, 66.0F);
		});
	}

	// --- Story helpers ---------------------------------------------------------------------------------------

	/** The camera beside the fight: on the side of the line from the player to him, looking at the middle. */
	Video.Shot duelSide(double side, double height, double fromMiddle) {
		Tracker middle = new Tracker(0.35);
		Tracker across = new Tracker(0.8);
		return notInFilm((t, p) -> {
			LocalPlayer player = mc().player;
			Vec3 him = figureAt("shadow", p);

			if (player == null || him == null) {
				return null;
			}

			Vec3 me = player.getPosition(p);
			Vec3 m = middle.at(t, me.add(him).scale(0.5));
			Vec3 line = him.subtract(me).multiply(1.0, 0.0, 1.0);
			line = line.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, -1.0) : line.normalize();
			Vec3 a = across.at(t, new Vec3(-line.z, 0.0, line.x));
			double drift = 0.12 * t;
			Vec3 from = m.add(a.scale(side)).add(line.scale(drift - 0.3)).add(0.0, height, 0.0);
			return look(from, m.add(0.0, fromMiddle, 0.0), 0.0F, 70.0F);
		});
	}

	/** Circling him, low, slowly. */
	Video.Shot duelOrbit(double radius, double height, double look) {
		Tracker center = new Tracker(0.25);
		return notInFilm((t, p) -> {
			Vec3 him = figureAt("shadow", p);

			if (him == null) {
				return null;
			}

			Vec3 c = center.at(t, him);
			double bearing = Math.toRadians(-40.0 + 24.0 * t);
			Vec3 from = c.add(-Math.sin(bearing) * radius, height, Math.cos(bearing) * radius);
			return look(from, c.add(0.0, look, 0.0), 0.0F, 72.0F);
		});
	}

	/** Behind the player, over the shoulder, at him. */
	Video.Shot duelBehind(double back, double height, double look) {
		Tracker target = new Tracker(0.3);
		Tracker me = new Tracker(0.2);
		return notInFilm((t, p) -> {
			LocalPlayer player = mc().player;
			Vec3 him = figureAt("shadow", p);

			if (player == null || him == null) {
				return null;
			}

			Vec3 m = me.at(t, player.getPosition(p));
			Vec3 h = target.at(t, him);
			Vec3 line = h.subtract(m).multiply(1.0, 0.0, 1.0).normalize();
			Vec3 side = new Vec3(-line.z, 0.0, line.x);
			Vec3 from = m.subtract(line.scale(back)).add(side.scale(0.8)).add(0.0, height, 0.0);
			return look(from, h.add(0.0, look, 0.0), 0.0F, 66.0F);
		});
	}

	/** Following the player at a fixed bearing (not their head): an offset (right, up, forward) turned by that yaw. */
	static Video.Shot follow(float yaw, Vec3 offset, Vec3 lookAt, float fov, double settle) {
		double r = Math.toRadians(yaw);
		Vec3 forward = new Vec3(-Math.sin(r), 0.0, Math.cos(r));
		Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
		Tracker smooth = new Tracker(0.12);
		return notInFilm((t, p) -> {
			LocalPlayer player = mc().player;

			if (player == null) {
				return null;
			}

			Vec3 at = smooth.at(t, player.getPosition(p));
			Vec3 from = at.add(right.scale(offset.x)).add(0.0, offset.y, 0.0).add(forward.scale(offset.z));
			Vec3 to = at.add(right.scale(lookAt.x)).add(0.0, lookAt.y, 0.0).add(forward.scale(lookAt.z));
			return look(from, to, 0.0F, fov);
		});
	}

	/** A shot that leaves the camera to the films while one plays. */
	static Video.Shot notInFilm(Video.Shot shot) {
		return (t, p) -> StoryCinema.active() ? null : shot.at(t, p);
	}

	/** Where that figure stands as drawn now (world space), by its kind. */
	static @Nullable Vec3 figureAt(String kind, float partial) {
		StoryStatePayload state = StoryClient.state();

		if (state == null) {
			return null;
		}

		BlockPos origin = state.destroyer();

		for (StoryClient.Pose pose : StoryClient.figures(origin, partial)) {
			if (kind.equals(pose.fig().kind())) {
				return new Vec3(origin.getX() + pose.x(), origin.getY() + pose.y(), origin.getZ() + pose.z());
			}
		}

		return null;
	}

	/** A value followed smoothly over time (the camera does not shake with every step). */
	static final class Tracker {
		private final double tau;
		private double last = -1.0;
		private @Nullable Vec3 value;

		Tracker(double tau) {
			this.tau = tau;
		}

		Vec3 at(double t, Vec3 target) {
			if (this.value == null || t < this.last) {
				this.value = target;
				this.last = t;
				return target;
			}

			if (t > this.last) {
				double k = 1.0 - Math.exp(-(t - this.last) / this.tau);
				this.value = this.value.add(target.subtract(this.value).scale(k));
				this.last = t;
			}

			return this.value;
		}
	}

	void faceHim() {
		this.faceFigure("shadow", 1.2);
	}

	void faceFigure(String key, double height) {
		this.server.runOnServer(s -> {
			StorySession session = this.session(s);

			if (session == null || session.figure(key) == null) {
				return;
			}

			Vec3 at = session.figure(key).position().add(Vec3.atLowerCornerOf(session.destroyer)).add(0.0, height, 0.0);
			this.me(s).lookAt(EntityAnchorArgument.Anchor.EYES, at);
		});
		this.context.waitTick();
	}

	/** Who is about (for choosing the shots). */
	void dump(String what) {
		this.server.runOnServer(s -> {
			StorySession session = this.session(s);

			if (session == null) {
				SaberCraft.LOGGER.info("VIDEO dump {}: no story", what);
				return;
			}

			SaberCraft.LOGGER.info("VIDEO dump {}: step {} player {}", what, StoryTesting.step(session), session.local(Story.DESTROYER));

			for (Figure figure : session.figures) {
				SaberCraft.LOGGER.info("VIDEO   {} {} at {} yaw {} mode {}", figure.key, figure.kind(), figure.position(), figure.yaw, figure.mode);
			}
		});
	}

	/** The first of those places (plot space) where one fits standing. */
	Vec3 freeSpot(BlockPos origin, Vec3[] places) {
		return this.on(s -> {
			net.minecraft.server.level.ServerLevel level = s.getLevel(com.phiro.sabercraft.interior.ShipInteriors.DIMENSION);

			for (Vec3 place : places) {
				BlockPos feet = BlockPos.containing(place.add(Vec3.atLowerCornerOf(origin)));

				if (level.getBlockState(feet).isAir() && level.getBlockState(feet.above()).isAir() && !level.getBlockState(feet.below()).isAir()) {
					return place;
				}

				SaberCraft.LOGGER.info("VIDEO not free: {} ({}, {}, {})", place, level.getBlockState(feet.below()), level.getBlockState(feet), level.getBlockState(feet.above()));
			}

			return places[0];
		});
	}

	BlockPos destroyer() {
		return this.on(s -> this.session(s).destroyer);
	}

	void enter(int mission, String step, int settle) {
		if (this.on(s -> this.session(s) != null)) {
			this.leave();
		}

		this.server.runOnServer(s -> StoryTesting.fileAt(s, this.self, mission, step));
		this.context.runOnClient(client -> StoryClient.send(StoryActionPayload.CONTINUE, "", 0));

		for (int i = 0; i < 200; i++) {
			this.context.waitTick();

			if (step.equals(this.step())) {
				this.context.waitTicks(settle);
				return;
			}
		}

		throw new AssertionError("the story does not continue at " + step);
	}

	String step() {
		return this.on(s -> this.session(s) == null ? "" : StoryTesting.step(this.session(s)));
	}

	String line() {
		return this.on(s -> this.session(s) == null ? "" : StoryTesting.line(this.session(s)));
	}

	void waitLine(int ticks) {
		for (int i = 0; i < ticks && this.line().isEmpty(); i++) {
			this.context.waitTick();
		}
	}

	boolean filmOn() {
		return this.context.computeOnClient(client -> StoryCinema.active());
	}

	void leave() {
		this.context.runOnClient(client -> StoryClient.send(StoryActionPayload.LEAVE, "", 0));
		this.context.waitTicks(40);
	}

	void unseen() {
		this.server.runOnServer(s -> StoryTesting.unseen(this.session(s), 100000));
	}

	void flags(String... flags) {
		this.server.runOnServer(s -> {
			for (String flag : flags) {
				this.session(s).set(flag);
			}
		});
	}

	/** The player at that place of the story's Star Destroyer (plot space). */
	void put(Vec3 local, float yaw, float pitch) {
		this.putIn(this.destroyer(), local, yaw, pitch);
	}

	void putIn(BlockPos origin, Vec3 local, float yaw, float pitch) {
		this.server.runCommand(String.format(Locale.ROOT, "execute in sabercraft:ship_interiors run tp @a %.3f %.3f %.3f %.1f %.1f", origin.getX() + local.x,
				origin.getY() + local.y, origin.getZ() + local.z, yaw, pitch));
		this.context.waitTicks(6);
	}

	void converse(String... prefer) {
		for (int i = 0; i < 80; i++) {
			if (this.line().isEmpty()) {
				return;
			}

			List<String> answers = this.on(s -> StoryTesting.answers(this.session(s)));
			int index = answers.isEmpty() ? -1 : 0;

			for (String wanted : prefer) {
				if (answers.contains(wanted)) {
					index = answers.indexOf(wanted);
					break;
				}
			}

			int chosen = index;
			this.context.runOnClient(client -> StoryClient.send(StoryActionPayload.ANSWER, "", chosen));
			this.context.waitTicks(3);
		}
	}

	@Nullable String film(int ticks) {
		for (int i = 0; i < ticks; i++) {
			String film = this.context.computeOnClient(client -> StoryCinema.filmForTest());

			if (film != null) {
				return film;
			}

			this.context.waitTick();
		}

		return null;
	}

	void skip(String film) {
		this.context.runOnClient(client -> StoryClient.send(StoryActionPayload.SKIP, film, 0));
		this.context.runOnClient(client -> StoryCinema.skipForTest());
		this.context.waitTicks(5);
	}

	void skipFilms(int ticks) {
		for (int i = 0; i < ticks / 5; i++) {
			String film = this.context.computeOnClient(client -> StoryCinema.filmForTest());

			if (film != null) {
				this.skip(film);
			} else if (this.on(s -> this.session(s) != null && this.session(s).has("tmp.duel"))) {
				return;
			} else if (this.on(s -> this.session(s) != null && this.session(s).dialog != null)) {
				this.server.runOnServer(s -> StoryTesting.answer(this.session(s), 0));
			}

			this.context.waitTicks(5);
		}
	}

	@Nullable StorySession session(MinecraftServer server) {
		ServerPlayer player = this.me(server);
		return player == null ? null : Story.sessionForTest(player).orElse(null);
	}

	// --- Recording helpers ----------------------------------------------------------------------------------

	/** Records what the action does: from now (this tick) until it returns. */
	void record(String name, Runnable action) {
		this.context.runOnClient(client -> Video.startClip(client, this.dir, name));

		try {
			action.run();
		} finally {
			this.context.runOnClient(Video::stopClip);
		}
	}

	void camera(Video.@Nullable Shot path) {
		this.context.runOnClient(client -> Video.camera(path));
	}

	/**
	 * A camera circling a point: from one bearing to another (degrees, 0 = south of the point, the
	 * way Minecraft's yaw counts), always looking at it, eased in and out.
	 */
	static Video.Shot orbit(Supplier<Vec3> center, double radius, double height, float fromBearing, float toBearing, double seconds, float fov) {
		return (t, partial) -> {
			double k = ease(Mth.clamp(t / seconds, 0.0, 1.0));
			double bearing = Math.toRadians(Mth.lerp(k, fromBearing, toBearing));
			Vec3 c = center.get();
			Vec3 pos = c.add(-Math.sin(bearing) * radius, height, Math.cos(bearing) * radius);
			return look(pos, c, 0.0F, fov);
		};
	}

	/** A pose at a place, looking at a point. */
	static Video.Pose look(Vec3 from, Vec3 to, float roll, float fov) {
		Vec3 d = to.subtract(from);
		float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
		return new Video.Pose(from, yaw, pitch, roll, fov);
	}

	static double ease(double k) {
		return k * k * (3.0 - 2.0 * k);
	}

	// --- World helpers (as in MediaGameTest) -------------------------------------------------------------------

	void clearing(int size) {
		this.server.runCommand(String.format(Locale.ROOT, "tp @a %.2f %.2f %.2f 0 0", this.home.x, this.home.y, this.home.z));
		this.context.waitTicks(5);
		this.server.runCommand("execute as @p at @s run fill ~-" + size + " ~ ~-" + size + " ~" + size + " ~12 ~" + size + " minecraft:air");
		this.server.runCommand("execute as @p at @s run fill ~-" + size + " ~-1 ~-" + size + " ~" + size + " ~-1 ~" + size + " minecraft:grass_block");
		this.context.waitTicks(20);
	}

	void select(int slot) {
		this.context.runOnClient(client -> client.player.getInventory().setSelectedSlot(slot));
	}

	void waitSky() {
		for (int i = 0; i < 240 && !this.context.computeOnClient(client -> PlanetSky.ready()); i++) {
			this.context.waitTicks(5);
		}
	}

	void hud(boolean hidden) {
		this.context.runOnClient(client -> {
			if (client.gui.hud.isHidden() != hidden) {
				client.gui.hud.toggle();
			}

			client.gui.hud.getChat().clearMessages(false);
			client.gui.toastManager().clear();
		});
	}

	static String saber(String hilt, String color) {
		return "minecraft:netherite_sword[minecraft:custom_model_data={strings:[\"sabercraft:" + hilt + "\",\"sabercraft:" + color + "\"]}]";
	}

	<T> T on(Function<MinecraftServer, T> what) {
		return this.server.computeOnServer(what::apply);
	}

	@Nullable ServerPlayer me(MinecraftServer server) {
		return server.getPlayerList().getPlayer(this.self);
	}

	static Minecraft mc() {
		return Minecraft.getInstance();
	}
}
