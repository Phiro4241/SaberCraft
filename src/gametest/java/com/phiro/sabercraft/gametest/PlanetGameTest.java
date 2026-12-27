package com.phiro.sabercraft.gametest;

import java.util.List;
import java.util.Locale;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.client.CameraType;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.test.preview.PlanetFloats;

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
