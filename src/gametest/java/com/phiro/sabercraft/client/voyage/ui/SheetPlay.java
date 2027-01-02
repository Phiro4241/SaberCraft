package com.phiro.sabercraft.client.voyage.ui;

import java.util.Map;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.lang.SaberLanguage;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Games;
import com.phiro.sabercraft.voyage.Pathfinder;
import com.phiro.sabercraft.voyage.Shops;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: the commands of {@code VoyagePlay} for the chapter's own screens:
 *
 * <pre>
 * ui book [chart|journal|finds|abilities|looks]   opens the book
 * ui shop nilo / ui game router id [step] / ui lamp / ui finds      the server opens a trader or a game; the hand lamp; looks for the marks anew
 * ui press id                 presses something on the screen;  ui point id: only points at it;  ui ids: what is there (log)
 * ui click id [2]             the same with the real mouse: the cursor goes there and the button is pressed (a number: so often, a tick apart)
 * ui tap key [2]              clicks a button of an ordinary screen with the real mouse: the one whose words hold this text
 * ui keep id [ticks]          holds the real mouse button down on that box for so long (default 24)
 * ui solve [seconds]          plays the open game to its end
 * ui is book|shop|game|read|chapters|none [seconds]        waits until such a screen (or none) is open, fails otherwise
 * ui chapters                 the choice of the chapter (in the chapter: its menu);  ui menu saber: a page of SaberCraft's menu by its name
 * ui found place ...          these places are on the chart
 * ui finish m1                a quest is over;  ui replay m1|-: fails unless that mission is played once more (or none)
 * ui lang de|en / ui scale 3 / ui size 1280 720 / ui close
 * </pre>
 */
public final class SheetPlay {
	/** Does something in the session of the player. */
	public interface Server {
		void run(java.util.function.Consumer<VoyageSession> act);
	}

	private static final Map<String, Class<? extends Sheet>> KINDS = Map.of("book", Book.class, "shop", ShopSheet.class, "game", GameSheet.class, "read", ReadSheet.class, "chapters", ChaptersSheet.class);

	private SheetPlay() {
	}

	/** The real mouse goes to a place on the screen (as the interface counts) and clicks there. */
	private static void mouse(ClientGameTestContext context, double x, double y, int times) {
		double scale = context.computeOnClient(client -> (double) client.getWindow().getScreenWidth() / client.getWindow().getGuiScaledWidth());
		context.getInput().setCursorPos(x * scale, y * scale);
		context.waitTicks(2);

		for (int i = 0; i < times; i++) {
			context.getInput().pressMouse(org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT);
			context.waitTick();
		}

		context.waitTicks(3);
	}

	/** One of these commands outside a played script: {@code menu(context, "click", "go.1")}. */
	public static void menu(ClientGameTestContext context, String... words) {
		String[] all = new String[words.length + 1];
		all[0] = "ui";
		System.arraycopy(words, 0, all, 1, words.length);
		run(context, act -> {
			throw new AssertionError("there is no session of the second chapter here");
		}, all);
	}

	/** Whether such a screen is open (on the game's own thread). */
	public static boolean shows(String kind) {
		return KINDS.get(kind).isInstance(SheetScreen.shown());
	}

	public static void run(ClientGameTestContext context, Server server, String[] words) {
		String what = words[1];
		String first = words.length > 2 ? words[2] : "";

		switch (what) {
			case "book" -> {
				context.runOnClient(client -> Sheets.book(first));
				context.waitTicks(3);
			}
			case "shop" -> {
				server.run(s -> Shops.open(s, first));
				context.waitTicks(4);
			}
			case "game" -> {
				server.run(s -> Games.open(s, first, words[3], words.length > 4 ? Integer.parseInt(words[4]) : 2, x -> SaberCraft.LOGGER.info("PLAY game {} solved", words[3])));
				context.waitTicks(4);
			}
			case "chapters" -> {
				context.runOnClient(client -> client.gui.setScreen(Chapters.screen(null)));
				context.waitTicks(10);
			}
			case "menu" -> {
				context.runOnClient(client -> com.phiro.sabercraft.client.menu.MenuPages.open(first));
				context.waitTicks(3);
			}
			case "finish" -> server.run(s -> {
				// (Nobody goes on talking about it: the next mission waits until all has been said.)
				s.hush();
				s.finish(first);
			});
			case "replay" -> {
				String[] is = {""};
				server.run(s -> is[0] = s.progress().replay.isEmpty() ? "-" : s.progress().replay);

				if (!first.equals(is[0])) {
					throw new AssertionError("played once more: " + is[0]);
				}
			}
			case "lamp" -> {
				context.runOnClient(client -> VoyageClient.send("lamp", ""));
				context.waitTicks(4);
			}
			case "found" -> server.run(s -> {
				for (int i = 2; i < words.length; i++) {
					Pathfinder.found(s, words[i]);
				}
			});
			case "size" -> {
				context.getInput().resizeWindow(Integer.parseInt(first), Integer.parseInt(words[3]));
				context.waitTicks(5);
			}
			case "finds" -> server.run(s -> Finds.forget());
			case "press" -> {
				String error = context.computeOnClient(client -> {
					Sheet sheet = SheetScreen.shown();
					return sheet == null ? "no screen" : sheet.pressForTest(first) ? "" : "nothing to press: " + first + " in " + sheet.boxesForTest();
				});

				if (!error.isEmpty()) {
					throw new AssertionError(error);
				}

				context.waitTicks(3);
			}
			case "click" -> {
				float[] box = context.computeOnClient(client -> SheetScreen.shown() == null ? null : SheetScreen.shown().boxForTest(first));

				if (box == null) {
					throw new AssertionError("nothing to click: " + first + " in " + context.<String, RuntimeException>computeOnClient(client -> SheetScreen.shown() == null ? String.valueOf(client.gui.screen()) : String.valueOf(SheetScreen.shown().boxesForTest())));
				}

				mouse(context, (box[0] + box[2]) / 2.0, (box[1] + box[3]) / 2.0, words.length > 3 ? Integer.parseInt(words[3]) : 1);
			}
			case "keep" -> {
				float[] box = context.computeOnClient(client -> SheetScreen.shown() == null ? null : SheetScreen.shown().boxForTest(first));

				if (box == null) {
					throw new AssertionError("nothing to hold: " + first + " in " + context.<String, RuntimeException>computeOnClient(client -> SheetScreen.shown() == null ? String.valueOf(client.gui.screen()) : String.valueOf(SheetScreen.shown().boxesForTest())));
				}

				double scale = context.computeOnClient(client -> (double) client.getWindow().getScreenWidth() / client.getWindow().getGuiScaledWidth());
				context.getInput().setCursorPos((box[0] + box[2]) / 2.0 * scale, (box[1] + box[3]) / 2.0 * scale);
				context.waitTicks(2);
				context.getInput().holdMouse(org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT);
				context.waitTicks(words.length > 3 ? Integer.parseInt(words[3]) : 24);
				context.getInput().releaseMouse(org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT);
				context.waitTicks(3);
			}
			case "tap" -> {
				String text = first.replace('_', ' ');
				double[] at = context.computeOnClient(client -> client.gui.screen() == null ? null : client.gui.screen().children().stream()
						.filter(net.minecraft.client.gui.components.AbstractWidget.class::isInstance).map(net.minecraft.client.gui.components.AbstractWidget.class::cast)
						.filter(one -> one.visible && one.getMessage().getString().contains(text)).findFirst()
						.map(one -> new double[] {one.getX() + one.getWidth() / 2.0, one.getY() + one.getHeight() / 2.0}).orElse(null));

				if (at == null) {
					throw new AssertionError("no button with the words " + text + " on " + context.<String, RuntimeException>computeOnClient(client -> String.valueOf(client.gui.screen())));
				}

				mouse(context, at[0], at[1], words.length > 3 ? Integer.parseInt(words[3]) : 1);
			}
			case "point" -> {
				context.runOnClient(client -> SheetScreen.shown().pointForTest(first));
				context.waitTicks(2);
			}
			case "ids" -> SaberCraft.LOGGER.info("PLAY screen {}", context.<String, RuntimeException>computeOnClient(client -> SheetScreen.shown() == null ? "" : String.join(" ", SheetScreen.shown().boxesForTest())));
			case "solve" -> {
				int most = first.isEmpty() ? 400 : Integer.parseInt(first) * 20;

				for (int i = 0; i < most; i++) {
					boolean open = context.computeOnClient(client -> {
						if (SheetScreen.shown() instanceof GameSheet game) {
							if (!game.over()) {
								game.solveForTest();
							}

							return true;
						}

						return false;
					});

					if (!open) {
						// (The server hears of it a moment later.)
						context.waitTicks(6);
						return;
					}

					context.waitTicks(2);
				}

				throw new AssertionError("not solved in time");
			}
			case "is" -> {
				int most = words.length > 3 ? Integer.parseInt(words[3]) * 20 : 20;

				for (int i = 0; ; i++) {
					@Nullable String is = context.computeOnClient(client -> {
						Sheet sheet = SheetScreen.shown();
						return client.gui.screen() == null ? "none" : sheet == null ? client.gui.screen().getClass().getSimpleName() : KINDS.entrySet().stream().filter(k -> k.getValue().isInstance(sheet)).map(Map.Entry::getKey).findFirst().orElse(sheet.getClass().getSimpleName());
					});

					if (first.equals(is)) {
						return;
					}

					if (i >= most) {
						throw new AssertionError("the screen is " + is);
					}

					context.waitTick();
				}
			}
			case "lang" -> {
				context.runOnClient(client -> SaberLanguage.set(first.equals("de") ? SaberLanguage.GERMAN : SaberLanguage.ENGLISH));
				context.waitTicks(4);
			}
			case "scale" -> {
				context.runOnClient(client -> {
					client.options.guiScale().set(Integer.parseInt(first));
					client.resizeGui();
				});
				context.waitTicks(3);
			}
			case "close" -> {
				context.runOnClient(client -> client.gui.setScreen(null));
				context.waitTicks(3);
			}
			default -> throw new IllegalArgumentException("no such ui command");
		}
	}
}
