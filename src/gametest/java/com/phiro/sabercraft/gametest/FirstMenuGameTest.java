package com.phiro.sabercraft.gametest;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.stream.Stream;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.ui.FirstMenu;

/**
 * The choice of the chapter as the very first thing after the game has started, with the mouse: from
 * when on it answers, how long a picture takes meanwhile, and that nothing takes it away again. The worlds
 * must be there already (folder {@code saves}); without any only the screen itself is looked at. {@code FIRST_WAIT}: ticks before the click,
 * {@code FIRST_CLICKS}: how often in a row, {@code FIRST_GO}: goes on with the second chapter as well.
 */
public class FirstMenuGameTest implements FabricClientGameTest {
	private static String was = "";

	@Override
	public void runTest(ClientGameTestContext context) {
		say("the title is there " + ManagementFactory.getRuntimeMXBean().getUptime() + " ms after the start");
		context.waitForScreen(TitleScreen.class);
		context.runOnClient(FirstMenuGameTest::own);
		context.waitTicks(number("FIRST_WAIT", 0));
		int clicks = number("FIRST_CLICKS", 1);
		double[] at = context.computeOnClient(client -> {
			Screen screen = client.gui.screen();
			AbstractWidget button = screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
					.filter(one -> one.getMessage().getString().equals(net.minecraft.network.chat.Component.translatable(com.phiro.sabercraft.voyage.Script.PREFIX + "chap.entry").getString()))
					.findFirst().orElseThrow(() -> new AssertionError("no button for the chapters"));
			double scale = client.getWindow().getGuiScale();
			return new double[] {(button.getX() + button.getWidth() / 2.0) * scale, (button.getY() + button.getHeight() / 2.0) * scale};
		});
		context.getInput().setCursorPos(at[0], at[1]);
		long begins = System.nanoTime();

		for (int i = 0; i < clicks; i++) {
			context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
		}

		// (Without a world there is no chapter to go on with: the sheet itself has to answer.)
		String sought = context.computeOnClient(FirstMenuGameTest::worlds) ? "go.2" : "page.worlds";
		long open = this.watch(context, begins, sought, 600);
		say("the chapters answer " + open + " ms after the click");
		context.waitTicks(10);
		context.takeScreenshot("first_menu");

		if (!context.computeOnClient(client -> FirstMenu.told()).startsWith("ChaptersSheet")) {
			throw new AssertionError("the chapters are gone again: " + context.computeOnClient(client -> FirstMenu.told()));
		}

		if (number("FIRST_GO", 0) > 0) {
			begins = System.nanoTime();
			double[] go = context.computeOnClient(client -> FirstMenu.middle("go.2"));
			context.getInput().setCursorPos(go[0], go[1]);
			context.waitTick();
			context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);

			for (int i = 0; i < 3000 && !context.computeOnClient(client -> VoyageClient.active()); i++) {
				this.tick(context, begins);
			}

			say("in the chapter " + (System.nanoTime() - begins) / 1000000L + " ms after the second click");
			context.waitTicks(60);
			context.takeScreenshot("first_in");
			context.runOnClient(client -> client.disconnectFromWorld(net.minecraft.network.chat.Component.literal("")));
			context.waitForScreen(TitleScreen.class);
			context.waitFor(client -> client.getSingleplayerServer() == null || client.getSingleplayerServer().isStopped(), 1200);
			context.waitTicks(20);
		} else {
			context.setScreen(TitleScreen::new);
			context.waitForScreen(TitleScreen.class);
		}
	}

	/** Until that thing on the sheet can be pressed. */
	private long watch(ClientGameTestContext context, long begins, String id, int most) {
		for (int i = 0; i < most; i++) {
			if (context.computeOnClient(client -> FirstMenu.answers(id))) {
				return (System.nanoTime() - begins) / 1000000L;
			}

			this.tick(context, begins);
		}

		throw new AssertionError("the chapters do not answer: " + context.computeOnClient(client -> FirstMenu.told()));
	}

	private void tick(ClientGameTestContext context, long begins) {
		long before = System.nanoTime();
		context.waitTick();
		long took = (System.nanoTime() - before) / 1000000L;
		String is = context.computeOnClient(client -> FirstMenu.told());

		if (took > 120 || !is.equals(was)) {
			say((System.nanoTime() - begins) / 1000000L + " ms: " + is + (took > 120 ? " (a tick of " + took + " ms)" : ""));
			was = is;
		}
	}

	private static boolean worlds(Minecraft client) {
		try (Stream<Path> all = Files.list(client.gameDirectory.toPath().resolve("saves"))) {
			return all.anyMatch(Files::isDirectory);
		} catch (IOException e) {
			return false;
		}
	}

	/** The files of the story in the worlds belong to whoever plays now. */
	private static void own(Minecraft client) {
		UUID player = client.getUser().getProfileId();

		try (Stream<Path> all = Files.walk(client.gameDirectory.toPath().resolve("saves"), 5)) {
			for (Path file : all.filter(one -> one.getFileName().toString().endsWith(".ch2.json")).toList()) {
				Path own = file.resolveSibling(player + ".ch2.json");

				if (!Files.exists(own)) {
					Files.copy(file, own);
				}
			}
		} catch (IOException e) {
			say("no worlds");
		}
	}

	private static int number(String name, int other) {
		return Integer.parseInt(System.getenv().getOrDefault(name, String.valueOf(other)));
	}

	private static void say(String text) {
		SaberCraft.LOGGER.info("PLAY first {}", text);
	}
}
