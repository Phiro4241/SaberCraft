package com.phiro.sabercraft.client.voyage.ui;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelSummary;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.menu.MenuLook;
import com.phiro.sabercraft.client.menu.MenuPages;
import com.phiro.sabercraft.client.menu.TitleStyle;
import com.phiro.sabercraft.client.story.StoryClient;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.network.StoryActionPayload;
import com.phiro.sabercraft.network.StoryStatePayload;
import com.phiro.sabercraft.network.VoyageActionPayload;
import com.phiro.sabercraft.planet.OsmaraWorld;
import com.phiro.sabercraft.voyage.Missions;
import com.phiro.sabercraft.voyage.Script;

/**
 * Phase 34: opens the choice of the chapter ({@link ChaptersSheet}): from the story's page of the
 * menu, from within the second chapter with the menu's key, and from the title screen, where it is
 * about the world with a story that was played last (read from its files; what is chosen happens as
 * soon as that world is open).
 */
public final class Chapters {
	private static final List<String> LEVELS = List.of("easy", "normal", "hard");

	/** What was chosen on the title screen, to be done when the world is open. */
	private record Later(int chapter, String what, String text, List<String> before) {
	}

	private static final List<Later> LATER = new java.util.ArrayList<>();
	private static int waited;

	private Chapters() {
	}

	static void init() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof TitleScreen && TitleStyle.enabled()) {
				entry(client, screen, width, height);
			}
		});
	}

	/** On the title screen, right of the first button: a small one of our own. */
	private static void entry(Minecraft client, Screen screen, int width, int height) {
		int x = width / 2 + 104;
		int most = width - x - 4;
		Component words = Component.translatable(Script.PREFIX + "chap.entry");
		int wide = Math.min(client.font.width(words) + 14, most);

		if (most < 20) {
			return;
		}

		Button button = Button.builder(wide < client.font.width(words) + 6 ? Component.literal("II") : words, b -> {
			LATER.clear();
			// (Whoever looks at the chapters may soon go into the second one.)
			OsmaraWorld.prepare();
			SheetScreen.open(new ChaptersSheet(new Title(), "choose"), screen);
		}).bounds(x, height / 4 + 48, wide < client.font.width(words) + 6 ? 20 : wide, 20).build();
		button.setTooltip(Tooltip.create(Component.translatable(Script.PREFIX + "chap.entry.about")));
		Screens.getWidgets(screen).add(button);
	}

	/** The choice, in a world; {@code before}: where Escape leads back to. */
	public static Screen screen(@Nullable Screen before) {
		StoryClient.send(StoryActionPayload.STATE, "", 0);

		if (!VoyageClient.active()) {
			// (What it needs is made ready meanwhile, there and here.)
			com.phiro.sabercraft.planet.OsmaraWorld.prepare();
			VoyageClient.send("state", "");
		}

		return page(VoyageClient.active() || StoryClient.active() ? "inside" : "choose", before);
	}

	/** The menu of the chapter one is in, at one of its pages. */
	public static Screen page(String page) {
		return page(page, null);
	}

	/** The first chapter has just ended for the first time: the chapters, the second one chosen. (Nothing begins by itself.) */
	public static void onward() {
		Minecraft client = Minecraft.getInstance();

		if (client.gui.screen() == null && ClientPlayNetworking.canSend(VoyageActionPayload.TYPE) && !VoyageClient.state().getBooleanOr("started", false)) {
			screen(null);
			client.gui.setScreen(SheetScreen.of(new ChaptersSheet(new World(), "choose").onward(), null));
		}
	}

	private static Screen page(String page, @Nullable Screen before) {
		ChaptersSheet sheet = new ChaptersSheet(new World(), page);
		return SheetScreen.of(MenuLook.stayed() ? sheet.stays() : sheet, before);
	}

	static void tick(Minecraft client) {
		if (LATER.isEmpty()) {
			waited = 0;
			return;
		}

		if (client.player == null || client.level == null) {
			waited = 0;
			return;
		}

		// (The world has just been entered: it knows first who is in which chapter.)
		if (++waited > 20 && ClientPlayNetworking.canSend(VoyageActionPayload.TYPE)) {
			List<Later> now = List.copyOf(LATER);
			LATER.clear();
			now.forEach(one -> {
				boolean in = one.chapter == 1 ? StoryClient.active() : VoyageClient.active();

				if (!in || !one.what.equals("go")) {
					send(one.chapter, one.what, one.text, one.before);
				}
			});
		}
	}

	/** Does it in the world one is in. */
	private static void send(int chapter, String what, String text, List<String> before) {
		if (chapter == 1) {
			if (what.equals("difficulty")) {
				StoryClient.send(StoryActionPayload.DIFFICULTY, "", Math.max(0, LEVELS.indexOf(text)));
				return;
			}

			if (VoyageClient.active()) {
				VoyageClient.send("leave", "");
			}

			switch (what) {
				case "go" -> StoryClient.send(StoryActionPayload.CONTINUE, "", 0);
				case "anew" -> StoryClient.send(StoryActionPayload.RESTART, "", 0);
				case "mission" -> StoryClient.send(StoryActionPayload.MISSION, "", Integer.parseInt(text));
				default -> StoryClient.send(StoryActionPayload.LEAVE, "", 0);
			}

			return;
		}

		CompoundTag data = new CompoundTag();
		data.putString("before", String.join("\n", before));

		switch (what) {
			case "difficulty" -> VoyageClient.send("difficulty", text);
			case "go" -> VoyageClient.send("enter", "continue", data);
			case "anew" -> VoyageClient.send("enter", "restart", data);
			case "again" -> VoyageClient.send("enter", "again", data);
			case "mission" -> VoyageClient.send("enter", text, data);
			default -> VoyageClient.send("leave", "");
		}
	}

	/** The world one is in. */
	private static final class World implements ChaptersSheet.Link {
		@Override
		public boolean over() {
			return StoryClient.active() && StoryClient.has("chapter.done");
		}

		@Override
		public CompoundTag first() {
			StoryStatePayload state = StoryClient.state();
			CompoundTag tag = new CompoundTag();

			if (state != null) {
				tag.putBoolean("known", true);
				tag.putBoolean("saved", state.saved());
				tag.putBoolean("active", state.active());
				tag.putInt("mission", state.mission());
				tag.putInt("missions", Math.max(1, state.missions()));
				tag.putIntArray("completed", state.completed().stream().mapToInt(Integer::intValue).toArray());
				tag.putBoolean("finished", state.finished());
				tag.putString("difficulty", LEVELS.get(StoryClient.difficulty()));
				tag.putString("objective", state.objective().isEmpty() ? "" : Component.translatable("sabercraft.menu.story.objective", Component.translatable(state.objective())).getString());
			}

			return tag;
		}

		@Override
		public CompoundTag second() {
			return VoyageClient.state();
		}

		@Override
		public boolean known() {
			return ClientPlayNetworking.canSend(VoyageActionPayload.TYPE);
		}

		@Override
		public void ask() {
			StoryClient.send(StoryActionPayload.STATE, "", 0);
			VoyageClient.send("state", "");
		}

		@Override
		public void act(int chapter, String what, String text, List<String> before) {
			send(chapter, what, text, before);

			if (!what.equals("difficulty")) {
				Minecraft.getInstance().gui.setScreen(null);
			}
		}

		@Override
		public String mission(int number) {
			return name(number);
		}

		@Override
		public void page(String which) {
			Sheets.book("");
		}

		@Override
		public List<String> journal() {
			StoryStatePayload state = StoryClient.state();
			return state == null ? List.of() : state.journal().reversed().stream().map(one -> Component.translatable("sabercraft.story.journal." + one).getString()).toList();
		}

		@Override
		public List<Rail.Entry> rail() {
			// (Whoever goes to another page of the menu from here sees the glass stay.)
			MenuLook.stays();
			return MenuPages.entries();
		}

		@Override
		public void area(String id) {
			MenuPages.open(id);
		}

		@Override
		public boolean german() {
			return MenuPages.german();
		}

		@Override
		public void speak(boolean german) {
			MenuPages.speak(german, () -> {
			});
		}
	}

	private static String name(int number) {
		return Component.translatable("sabercraft.story.mission.m" + (number + 1)).getString();
	}

	/** On the title screen: the world with a story that was played last. */
	private static final class Title implements ChaptersSheet.Link {
		private CompoundTag first = new CompoundTag();
		private CompoundTag second = new CompoundTag();
		private String id = "";
		private String name = "";
		private boolean looked;

		/** What was found in the worlds' files. */
		private record Found(String id, String name, CompoundTag first, CompoundTag second) {
		}

		/** (All of it away from the thread that draws: the screen answers and moves meanwhile.) */
		Title() {
			Minecraft client = Minecraft.getInstance();
			UUID player = client.getUser().getProfileId();
			var source = client.getLevelSource();
			java.util.concurrent.CompletableFuture.supplyAsync(source::findLevelCandidates, net.minecraft.util.Util.ioPool()).thenCompose(source::loadLevelSummaries)
					.thenApplyAsync(worlds -> find(worlds, player), net.minecraft.util.Util.ioPool()).whenCompleteAsync((found, error) -> {
						if (error != null) {
							SaberCraft.LOGGER.warn("Could not look through the worlds", error);
						} else if (found != null) {
							this.id = found.id;
							this.name = found.name;
							this.first = found.first;
							this.second = found.second;
						}

						this.looked = true;
					}, client);
		}

		private static @Nullable Found find(List<LevelSummary> worlds, UUID player) {
			LevelSummary last = worlds.stream().filter(world -> !world.isDisabled() && !world.requiresManualConversion())
					.max(Comparator.<LevelSummary>comparingInt(world -> story(world, player) ? 1 : 0).thenComparingLong(LevelSummary::getLastPlayed)).orElse(null);

			if (last == null) {
				return null;
			}

			Path folder = folder(last.getLevelId());
			return new Found(last.getLevelId(), last.getLevelName(), first(read(folder.resolve(player + ".json"))),
					second(read(folder.resolve(player + ".ch2.json")), read(folder.resolve(player + ".ch2.replay.json"))));
		}

		private static Path folder(String level) {
			return Minecraft.getInstance().getLevelSource().getLevelPath(level).resolve("sabercraft").resolve("story");
		}

		private static boolean story(LevelSummary world, UUID player) {
			Path folder = folder(world.getLevelId());
			return Files.isRegularFile(folder.resolve(player + ".json")) || Files.isRegularFile(folder.resolve(player + ".ch2.json"));
		}

		private static JsonObject read(Path file) {
			if (Files.isRegularFile(file)) {
				try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
					if (JsonParser.parseReader(reader) instanceof JsonObject object) {
						return object;
					}
				} catch (IOException | RuntimeException error) {
					SaberCraft.LOGGER.warn("Could not read {}", file, error);
				}
			}

			return new JsonObject();
		}

		private static boolean is(JsonObject from, String name) {
			return from.get(name) instanceof JsonElement one && one.isJsonPrimitive() && one.getAsBoolean();
		}

		private static CompoundTag first(JsonObject save) {
			CompoundTag tag = new CompoundTag();
			tag.putBoolean("known", true);
			tag.putBoolean("saved", !save.isEmpty());
			tag.putInt("mission", save.has("mission") ? save.get("mission").getAsInt() : 0);
			tag.putInt("missions", 6);
			tag.putIntArray("completed", save.get("completed") instanceof JsonArray done ? done.asList().stream().mapToInt(JsonElement::getAsInt).toArray() : new int[0]);
			tag.putBoolean("finished", is(save, "finished"));
			tag.putString("difficulty", save.has("difficulty") ? save.get("difficulty").getAsString() : "normal");
			return tag;
		}

		/** As the server tells it ({@code Voyage.summary}). */
		private static CompoundTag second(JsonObject save, JsonObject again) {
			CompoundTag tag = new CompoundTag();
			tag.putBoolean("started", is(save, "started"));
			tag.putBoolean("finished", is(save, "finished"));
			tag.putString("difficulty", save.has("difficulty") ? save.get("difficulty").getAsString() : "normal");
			tag.putInt("day", save.has("day") ? save.get("day").getAsInt() : 1);
			tag.putString("replay", again.has("replay") ? again.get("replay").getAsString() : "");
			ListTag main = new ListTag();

			for (String mission : Missions.MAIN) {
				CompoundTag one = new CompoundTag();
				one.putString("id", mission);
				one.putInt("number", main.size() + 1);
				one.putBoolean("open", save.get("snapshots") instanceof JsonObject open && open.has(mission));
				one.putBoolean("done", save.get("quests") instanceof JsonObject quests && quests.has(mission) && quests.get(mission).getAsString().equals("done"));
				main.add(one);
			}

			tag.put("main", main);
			return tag;
		}

		@Override
		public CompoundTag first() {
			return this.first;
		}

		@Override
		public CompoundTag second() {
			return this.second;
		}

		@Override
		public String mission(int number) {
			return name(number);
		}

		@Override
		public String world() {
			return this.name.isEmpty() ? "" : this.name;
		}

		@Override
		public boolean known() {
			return !this.looked || !this.id.isEmpty();
		}

		@Override
		public void act(int chapter, String what, String text, List<String> before) {
			if (this.id.isEmpty()) {
				return;
			}

			LATER.add(new Later(chapter, what, text, before));

			if (what.equals("difficulty")) {
				(chapter == 1 ? this.first : this.second).putString("difficulty", text);
				return;
			}

			Minecraft client = Minecraft.getInstance();
			client.createWorldOpenFlows().openWorld(this.id, () -> {
				LATER.clear();
				client.gui.setScreen(new TitleScreen());
			});
		}

		@Override
		public String key() {
			return com.phiro.sabercraft.client.Hints.keyName(com.phiro.sabercraft.client.SaberCraftClient.CUSTOMIZE_KEY).getString();
		}

		@Override
		public boolean german() {
			return MenuPages.german();
		}

		@Override
		public void speak(boolean german) {
			MenuPages.speak(german, () -> {
			});
		}

		@Override
		public void page(String which) {
			LATER.clear();
			Minecraft.getInstance().gui.setScreen(new SelectWorldScreen(new TitleScreen()));
		}
	}
}
