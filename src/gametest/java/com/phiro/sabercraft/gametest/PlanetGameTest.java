package com.phiro.sabercraft.gametest;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.OsmaraWorld;
import com.phiro.sabercraft.test.preview.PlanetFlicker;
import com.phiro.sabercraft.test.preview.PlanetFloats;
import com.phiro.sabercraft.test.preview.PlanetShelves;

/**
 * Phase 34: the planet of chapter 2 in the game: its land comes, looks as painted and carries a
 * player. {@code PLANET_VIEWS} ("name:x,y,z,yaw,pitch;...", map space, or "name:mark") takes other pictures.
 */
public class PlanetGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		int distance = Integer.parseInt(System.getenv().getOrDefault("PLANET_DISTANCE", "10"));
		context.runOnClient(client -> {
			client.options.renderDistance().set(distance);
			client.options.setCameraType(CameraType.FIRST_PERSON);
		});

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(20);
			OsmaraMap.get().buildAll();
			floats();
			shelves();
			flickers();
			clicks(context, world);
			world.getServer().runCommand("gamemode spectator @a");
			context.runOnClient(client -> hide(client, true));
			String views = System.getenv().getOrDefault("PLANET_VIEWS",
					"cliffs:420,100,330,160,15;salt:330,90,440,-60,8;highland:160,112,170,-140,8;trench:690,44,440,170,5");

			for (String view : views.split(";")) {
				String name = view.substring(0, view.indexOf(':'));
				String what = view.substring(view.indexOf(':') + 1);
				double[] at = new double[5];

				if (what.indexOf(',') < 0) {
					OsmaraMap.Mark mark = OsmaraMap.get().mark(what);
					at = new double[] {mark.x(), mark.y(), mark.z(), mark.yaw(), 0.0};
				} else {
					String[] parts = what.split(",");

					for (int i = 0; i < 5; i++) {
						at[i] = Double.parseDouble(parts[i]);
					}
				}

				long start = System.nanoTime();
				world.getServer().runCommand(String.format(Locale.ROOT, "execute in sabercraft:osmara run tp @a %.3f %.3f %.3f %.1f %.1f",
						Osmara.origin(0).getX() + at[0], at[1], Osmara.origin(0).getZ() + at[2], at[3], at[4]));
				context.waitTicks(10);
				int missing = 0;

				for (int i = 0; i < 60; i++) {
					context.waitTicks(5);
					int now = context.computeOnClient(client -> missing(client, distance));

					if (now == 0) {
						missing = 0;
						break;
					}

					missing = now;
				}

				long loaded = System.nanoTime();

				for (int i = 0; i < 60 && !context.computeOnClient(client -> client.levelRenderer.hasRenderedAllSections()); i++) {
					context.waitTicks(5);
				}

				context.waitTicks(3);
				SaberCraft.LOGGER.info("PHASE34 {} chunks missing", missing);
				SaberCraft.LOGGER.info("PHASE34 view {} loaded in {} s, drawn in {} s, {} fps", name, String.format(Locale.ROOT, "%.1f", (loaded - start) / 1.0E9),
						String.format(Locale.ROOT, "%.1f", (System.nanoTime() - loaded) / 1.0E9), context.computeOnClient(client -> client.getFps()));
				context.takeScreenshot("planet_" + name);
			}

			context.runOnClient(client -> hide(client, false));
			world.getServer().runCommand("execute in minecraft:overworld run tp @a 0 -60 0");
			context.waitTicks(30);
		}
	}

	/**
	 * Nothing on the planet may hang in the air: every part of a thing touches the rest of it, every thing stands, hangs or leans on something, ropes end
	 * somewhere, and no thing lost the cell it is drawn from. What may (flames in glass, what flies) is listed in {@link PlanetFloats} with its reason.
	 */
	private static void floats() {
		long start = System.nanoTime();
		List<String> faults = PlanetFloats.faults();
		SaberCraft.LOGGER.info("PHASE34 {} things float, looked for {} s", faults.size(), String.format(Locale.ROOT, "%.1f", (System.nanoTime() - start) / 1.0E9));

		if (!faults.isEmpty()) {
			throw new AssertionError(faults.size() + " things on the planet hang in the air:\n" + String.join("\n", faults.subList(0, Math.min(40, faults.size()))));
		}
	}

	/** Furniture stands with its foot on a floor or hangs on a wall, and nothing stands before a ladder. */
	private static void shelves() {
		List<String> faults = PlanetShelves.check();
		SaberCraft.LOGGER.info("PHASE34 {} things stand badly", faults.size());

		if (!faults.isEmpty()) {
			throw new AssertionError(faults.size() + " things on the planet stand over nothing, or before a ladder:\n" + String.join("\n", faults.subList(0, Math.min(40, faults.size()))));
		}
	}

	/** Nothing larger than a hand lies in exactly the plane of something else that looks the same way: it would flicker. */
	private static void flickers() {
		long start = System.nanoTime();
		List<String> faults = PlanetFlicker.faults(0.8);
		SaberCraft.LOGGER.info("PHASE34 {} things flicker, looked for {} s", faults.size(), String.format(Locale.ROOT, "%.1f", (System.nanoTime() - start) / 1.0E9));

		if (!faults.isEmpty()) {
			throw new AssertionError(faults.size() + " things on the planet flicker:\n" + String.join("\n", faults.subList(0, Math.min(40, faults.size()))));
		}
	}

	/**
	 * What the planet is built of stays as it is, however often one clicks on it, with an empty hand and with something in it: every kind of block round the
	 * bar and in the town's streets. Doors still open there, and a note block in an ordinary world is still tuned.
	 */
	private static void clicks(ClientGameTestContext context, TestSingleplayerContext world) {
		world.getServer().runCommand("gamemode survival @a");

		for (String place : List.of("town.cantina.in", "town.market.mid", "travel.lighthouse", "travel.wreck")) {
			OsmaraMap.Mark mark = OsmaraMap.get().mark(place);
			world.getServer().runCommand(String.format(Locale.ROOT, "execute in sabercraft:osmara run tp @a %.3f %.3f %.3f",
					Osmara.origin(0).getX() + mark.x(), mark.y() + 0.1, Osmara.origin(0).getZ() + mark.z()));
			context.waitTicks(60);
			String told = world.getServer().computeOnServer(server -> clicked(server.getPlayerList().getPlayers().getFirst()));
			SaberCraft.LOGGER.info("PHASE34 clicks at {}: {}", place, told);

			if (told.startsWith("!")) {
				throw new AssertionError("a click changed the planet at " + place + ": " + told);
			}
		}

		world.getServer().runCommand("execute in minecraft:overworld run tp @a 0 -60 0");
		context.waitTicks(20);
		boolean tuned = world.getServer().computeOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			BlockPos pos = player.blockPosition().offset(2, 0, 0);
			player.level().setBlockAndUpdate(pos, Blocks.NOTE_BLOCK.defaultBlockState());
			BlockState before = player.level().getBlockState(pos);
			click(player, pos, ItemStack.EMPTY);
			boolean changed = player.level().getBlockState(pos) != before;
			player.level().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
			return changed;
		});

		if (!tuned) {
			throw new AssertionError("a note block outside of the planet is not tuned any more");
		}
	}

	private static String clicked(ServerPlayer player) {
		ServerLevel level = player.level();
		Map<BlockState, BlockPos> kinds = new LinkedHashMap<>();
		BlockPos here = player.blockPosition();

		for (BlockPos pos : BlockPos.betweenClosed(here.offset(-28, -10, -28), here.offset(28, 14, 28))) {
			BlockState state = level.getBlockState(pos);

			if (!state.isAir()) {
				kinds.putIfAbsent(state, pos.immutable());
			}
		}

		int notes = 0;
		int doors = 0;

		for (Map.Entry<BlockState, BlockPos> kind : kinds.entrySet()) {
			BlockState state = kind.getKey();
			BlockPos pos = kind.getValue();
			notes += state.is(Blocks.NOTE_BLOCK) ? 1 : 0;

			if (OsmaraWorld.opens(state, pos)) {
				click(player, pos, ItemStack.EMPTY);
				boolean moved = level.getBlockState(pos) != state;
				click(player, pos, ItemStack.EMPTY);

				if (moved && level.getBlockState(pos) != state) {
					return "! a door does not shut again: " + state;
				}

				doors += moved ? 1 : 0;
				continue;
			}

			for (ItemStack stack : List.of(ItemStack.EMPTY, new ItemStack(Items.STICK), ItemStack.EMPTY)) {
				for (int i = 0; i < 3; i++) {
					click(player, pos, stack.copy());
				}

				state.attack(level, pos, player);

				if (level.getBlockState(pos) != state) {
					return "! " + state + " became " + level.getBlockState(pos) + " at " + pos;
				}
			}
		}

		player.closeContainer();
		return kinds.size() + " kinds of blocks, " + notes + " of them note blocks, " + doors + " doors opened and shut";
	}

	private static void click(ServerPlayer player, BlockPos pos, ItemStack stack) {
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		player.gameMode.useItemOn(player, player.level(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
	}

	private static void hide(net.minecraft.client.Minecraft client, boolean hidden) {
		if (client.gui.hud.isHidden() != hidden) {
			client.gui.hud.toggle();
		}
	}

	/** How many of the chunks round the player have not come yet. */
	private static int missing(net.minecraft.client.Minecraft client, int distance) {
		int count = 0;
		int cx = client.player.chunkPosition().x();
		int cz = client.player.chunkPosition().z();

		for (int x = -distance + 1; x < distance; x++) {
			for (int z = -distance + 1; z < distance; z++) {
				if (x * x + z * z < (distance - 1) * (distance - 1)
						&& client.level.getChunk(cx + x, cz + z, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false) == null) {
					count++;
				}
			}
		}

		return count;
	}
}
