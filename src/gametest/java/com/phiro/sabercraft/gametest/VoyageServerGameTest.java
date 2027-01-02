package com.phiro.sabercraft.gametest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.story.Stories;
import com.phiro.sabercraft.voyage.Voyage;

/**
 * Phase 34: the second chapter on a dedicated server, over a real connection: into it, a part of a
 * mission, the line cut in the middle and back, and out again with one's own things.
 */
public class VoyageServerGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		context.runOnClient(client -> client.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE);
		OsmaraMap.get().buildAll();

		try (TestDedicatedServerContext server = context.worldBuilder().createServer()) {
			try (var connection = server.connect()) {
				context.waitTicks(60);
				server.runCommand("give @a minecraft:stick 3");
				context.waitTicks(10);
				new VoyagePlay(context, server).play("net", script("net"));
			}

			context.waitTicks(40);

			try (var connection = server.connect()) {
				new VoyagePlay(context, server).play("net2", script("net2"));
				server.runOnServer(s -> {
					ServerPlayer player = s.getPlayerList().getPlayers().getFirst();

					if (Voyage.session(player) != null || Stories.playing(player)) {
						throw new AssertionError("still in the chapter");
					}

					if (player.getInventory().countItem(net.minecraft.world.item.Items.STICK) != 3) {
						throw new AssertionError("the player's own things are not back: " + player.getInventory().getNonEquipmentItems());
					}
				});
			}
		}
	}

	private static String script(String name) {
		try {
			return Files.readString(FabricLoader.getInstance().getModContainer("sabercraft-gametest").orElseThrow().findPath("assets/sabercraft-gametest/play/" + name + ".play").orElseThrow(),
					StandardCharsets.UTF_8);
		} catch (IOException error) {
			throw new AssertionError(error);
		}
	}
}
