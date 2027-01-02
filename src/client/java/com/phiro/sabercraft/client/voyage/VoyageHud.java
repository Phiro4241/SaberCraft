package com.phiro.sabercraft.client.voyage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.lang.KeyNames;
import com.phiro.sabercraft.client.voyage.ui.GameInk;
import com.phiro.sabercraft.client.voyage.ui.HudArt;
import com.phiro.sabercraft.client.voyage.ui.Ink;
import com.phiro.sabercraft.client.voyage.ui.Sheet;
import com.phiro.sabercraft.client.voyage.ui.SheetHud;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.OsmaraWorld;
import com.phiro.sabercraft.voyage.Script;

/**
 * Phase 34: what stands on the screen in the second chapter: what is to be done, the way to it, what
 * the player points at, words of others, hints, what was found. As little as possible, and nothing
 * at all in films and conversations.
 */
public final class VoyageHud implements HudElement {
	public static final int LAMP = 0xE8B868;
	public static final int TEXT = 0xE8EEF6;
	public static final int DIM = 0x9AA6B4;

	private static final Map<String, Integer> COLOURS = new HashMap<>();
	private static final Map<String, Float> PITCHES = new HashMap<>();

	/** Words for a while: what kind, the text, how long still, how long in all. */
	private static final class Passing {
		final String kind;
		final String key;
		final String under;
		int age;
		final int length;

		Passing(String kind, String key, String under, int length) {
			this.kind = kind;
			this.key = key;
			this.under = under;
			this.length = length;
		}
	}

	private static @Nullable Passing hint;

	/** A hint that is told once ({@code Lessons}): it waits until there is quiet for it. */
	private static final class Lesson {
		final String id;
		final String key;
		final boolean fight;
		final int length;
		/** Ticks it has been on the screen, -1: it waits; and for how long there has been quiet by now. */
		int age = -1;
		int quiet;
		/** For how long nothing but what people say has kept it waiting. */
		int patience;

		Lesson(String id, String key, boolean fight) {
			this.id = id;
			this.key = key;
			this.fight = fight;
			this.length = Mth.clamp(com.phiro.sabercraft.voyage.Film.reading(key) + 60, 130, 230);
		}
	}

	private static @Nullable Lesson lesson;
	/** How high the lines low in the picture stand by now. */
	private static float lift;
	/** Where the highest of those lines begins, 0: there is none. */
	private static float lowest;
	/** The same in the last picture. */
	private static float before;
	/** Whether it stands under the crosshair just now what the use key does. */
	private static boolean prompted;
	private static @Nullable Passing title;
	/** Whether what comes over the radio reaches to where large words stand, and for how long those have waited by now. */
	private static boolean spoken;
	/** How far down it reached in the last picture (0: nothing comes over the radio). */
	private static float radio;
	private static int waited;
	private static final List<Passing> toasts = new ArrayList<>();
	private static final List<Passing> lines = new ArrayList<>();
	/** Those of them that stood low in the picture when it was last drawn, the oldest first. */
	private static final List<Passing> LOW = new ArrayList<>();
	private static final Map<Passing, CompoundTag> speakers = new HashMap<>();
	private static final List<Object[]> gains = new ArrayList<>();
	private static int fadeAge = -1;
	private static int fadeIn;
	private static int fadeStay;
	private static int fadeOut;
	private static String fadeWords = "";
	/** Ticks since it was shut because the planet is not there yet; -1: open. */
	private static int curtain = -1;
	/** Whether the server waits to hear that the planet is there in this game, too. */
	private static boolean lands;
	private static int opens;
	private static final int OPENS = 16;
	private static String goalShown = "";
	private static int goalAge;
	/** How many parts of it were done when it was drawn last (-1: none was drawn). */
	private static int goalDone = -1;

	/** The colour of someone's name and how high their voice is. */
	public static void voice(String who, int colour, float pitch) {
		COLOURS.put(who, colour);
		PITCHES.put(who, pitch);
	}

	private static int said;

	static {
		voice("me", 0x9CE0A0, 1.0F);
		voice("m31", 0xE8C860, 1.8F);
		voice("r2v7", 0xE8C860, 1.5F);
		voice("rorrak", 0xD8B088, 0.7F);
	}

	public static int colour(String who, boolean radio) {
		return COLOURS.getOrDefault(base(who), radio ? 0x8CC0FF : LAMP);
	}

	static float pitch(String who) {
		return PITCHES.getOrDefault(base(who), 1.0F);
	}

	/** Phase 34: whoever has a second name ({@code jorin.named}) still has the same voice. */
	private static String base(String who) {
		int dot = who.indexOf('.');
		return dot < 0 ? who : who.substring(0, dot);
	}

	/** Someone's name by the word the script has for them. */
	static Component name(String who) {
		return who.equals("me") ? Component.translatable("sabercraft.story.name.funke") : Component.translatable(Script.PREFIX + "who." + who);
	}

	static void init() {
		HudElementRegistry.addLast(SaberCraft.id("voyage"), new VoyageHud());
		// (The lines under a place's name lie in the middle of the picture, and the crosshair in the middle of them.)
		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (graphics, delta) -> {
			if (!titled()) {
				vanilla.extractRenderState(graphics, delta);
			}
		});
		VoyageClient.on("hint", tag -> hint = new Passing("hint", tag.getStringOr("key", ""), "", Math.max(90, needed(tag.getStringOr("key", "")) + 16)));
		VoyageClient.on("lesson", tag -> {
			String id = tag.getStringOr("id", "");

			// (What stands there already is read to its end.)
			if (lesson == null || lesson.age < 0 || !id.isEmpty()) {
				lesson = id.isEmpty() ? null : new Lesson(id, tag.getStringOr("key", ""), tag.getBooleanOr("fight", false));
			}
		});
		VoyageClient.on("toast", tag -> toasts.add(toast(tag.getStringOr("kind", ""), tag.getStringOr("key", ""))));
		VoyageClient.on("title", tag -> title = large("title", tag.getStringOr("key", ""), tag.getStringOr("under", "")));
		VoyageClient.on("line", tag -> {
			Passing line = new Passing(tag.getBooleanOr("radio", false) ? "radio" : "bark", tag.getStringOr("key", ""), tag.getStringOr("who", ""),
					com.phiro.sabercraft.voyage.Film.reading(tag.getStringOr("key", "")) + 20);
			lines.removeIf(old -> old.under.equals(line.under) || line.kind.equals("radio") && old.kind.equals("radio"));
			lines.add(line);
			speakers.put(line, tag);
			said++;
			VoyageVoices.line(line.key, tag.getIntOr("actor", 0));

			if (line.kind.equals("radio")) {
				VoyageSounds.play("story.radio", 0.45F, 1.0F, null);
			}
		});
		VoyageClient.on("fade", tag -> {
			// (It is dark already, or getting so: it goes on from there, and never flares up in between.)
			float dark = darkness();
			fadeIn = tag.getIntOr("in", 10);
			fadeStay = tag.getIntOr("stay", 10);
			fadeOut = tag.getIntOr("out", 10);
			fadeWords = tag.getStringOr("key", "");
			fadeAge = Math.round(fadeIn * dark);
		});
		VoyageClient.on("curtain", tag -> {
			curtain = tag.getBooleanOr("shut", false) ? 0 : -1;
			opens = 0;
			lands = curtain == 0;

			if (lands) {
				OsmaraWorld.prepare();
			}
		});
		VoyageClient.on("gain", tag -> gains.add(new Object[] {tag.getStringOr("what", ""), tag.getIntOr("amount", 0), 0}));
		VoyageClient.on("quest", tag -> {
			boolean main = tag.getIntOr("number", 0) > 0;
			String quest = tag.getStringOr("quest", "");

			if (tag.getBooleanOr("done", false)) {
				toasts.add(toast(main ? "main.done" : "side.done", "quest." + quest));
			} else if (!main) {
				toasts.add(toast("side", "quest." + quest));
			} else if (!tag.getBooleanOr("read", false)) {
				// (Without a card before it: the player is on their way somewhere.)
				title = large("quest", "quest." + quest, "quest." + quest + ".about");
			}
		});
	}

	/** That line is said from its beginning once more: it stands there for as long as that takes. */
	static void anew(String key) {
		for (Passing line : lines) {
			if (line.key.equals(key)) {
				line.age = Math.min(line.age, 8);
			}
		}
	}

	/** How long that text is to be read, in the language it is shown in (ticks). */
	private static int needed(String key) {
		return key.isEmpty() || !Script.has(key) ? 0 : com.phiro.sabercraft.voyage.Reading.ticks(VoyageClient.text(key).getString());
	}

	/** (Its first word says what kind of news it is.) */
	private static Passing toast(String kind, String key) {
		int letters = VoyageClient.text("toast." + kind).getString().length() + VoyageClient.text(key).getString().length();
		return new Passing(kind, key, "", Math.max(100, com.phiro.sabercraft.voyage.Reading.ticks(letters) + 16));
	}

	private static Passing large(String kind, String key, String under) {
		int letters = VoyageClient.text(key).getString().length() + (under.isEmpty() || !Script.has(under) ? 0 : VoyageClient.text(under).getString().length());
		return new Passing(kind, key, under, Math.max(110, com.phiro.sabercraft.voyage.Reading.ticks(letters) + 32));
	}

	/** Whether the picture is black by now: a fade, or the end of a film. */
	public static boolean black() {
		return blackForTest() > 0.95F || FilmPlayer.afterglow(0.0F) > 0.8F;
	}

	/** Out of the card of a mission: the picture stays black until the server says what comes, then the world comes back. */
	public static void afterCard() {
		if (fadeAge < 0) {
			fadeIn = 0;
			fadeStay = 8;
			fadeOut = 18;
			fadeWords = "";
			fadeAge = 0;
		}

		// (What the card said of the mission before does not have to be said again.)
		toasts.removeIf(toast -> toast.kind.equals("main.done"));
	}

	/** Enter: large words that have been read go at once. Returns whether there were any. */
	public static boolean putAway() {
		if (title == null || waited > 0 || title.age < 10 || title.age > title.length - 16) {
			return false;
		}

		title.age = title.length - 16;
		return true;
	}

	/** Whether somebody says something in passing just now. */
	static boolean speaking() {
		return !lines.isEmpty();
	}

	/** How many lines were said in passing so far. */
	public static int saidForTest() {
		return said;
	}

	/** For the tests: the hint that is told once, whether it stands there, and its words. */
	public static String lessonForTest() {
		return lesson == null ? "none" : lesson.id + (lesson.age < 0 ? " waits " : " stands ") + words(lesson);
	}

	/** Whether somebody speaks over the radio: that stands at the top on the left. */
	public static boolean calling() {
		return lines.stream().anyMatch(line -> line.kind.equals("radio"));
	}

	/** Its words with the keys as they are set now; where one is missing, where to set it. */
	private static String words(Lesson lesson) {
		Component text = VoyageClient.text(lesson.key);
		String words = com.phiro.sabercraft.client.voyage.fight.KeyWords.fill(text).getString();
		return com.phiro.sabercraft.client.voyage.fight.KeyWords.missing(text) ? words + " " + VoyageClient.text("hint.unbound").getString() : words;
	}

	/** Lets a hint that is told once wait, stand there, and tells the server when it has been read. */
	private static void learn(Minecraft client) {
		if (lesson == null) {
			return;
		}

		boolean free = VoyageInput.free(client) && !com.phiro.sabercraft.client.voyage.vehicle.Glass.on() && !client.gui.hud.isHidden() && fadeAge < 0 && curtain < 0 && !com.phiro.sabercraft.client.voyage.vehicle.RideGame.on()
				&& !com.phiro.sabercraft.client.voyage.flight.FlightClient.flying();

		if (lesson.age < 0) {
			boolean busy = title != null || hint != null || calling() || SheetHud.thinking() || com.phiro.sabercraft.client.voyage.vehicle.RideHud.telling();
			boolean fight = VoyageClient.state().getBooleanOr("fight", false);
			boolean may = free && !busy && (lesson.fight || !fight);
			// (In a full street somebody always says something: for that it waits a while only.)
			lesson.patience = may ? lesson.patience + 1 : 0;
			lesson.quiet = may && (lines.isEmpty() || lesson.patience > 160) ? lesson.quiet + 1 : 0;

			if (lesson.quiet > (lesson.fight ? 4 : 20)) {
				lesson.age = 0;
			}

			return;
		}

		if (!free && lesson.age < lesson.length * 0.6F) {
			// (Hardly begun, and something else has the picture: all of it once more, later.)
			lesson.age = -1;
			lesson.quiet = 0;
		} else if (!free || ++lesson.age > lesson.length) {
			VoyageClient.send("lesson", lesson.id);
			lesson = null;
		}
	}

	static void clear() {
		hint = null;
		lesson = null;
		title = null;
		toasts.clear();
		lines.clear();
		speakers.clear();
		gains.clear();
		fadeAge = -1;
		curtain = -1;
		lands = false;
		goalShown = "";
	}

	static void tick(Minecraft client) {
		TalkScreen.tickAll(client);

		if (lands && OsmaraMap.get().ready()) {
			lands = false;
			VoyageClient.send("land", "");
		}

		if (client.isPaused()) {
			return;
		}

		if (curtain >= 0) {
			curtain++;

			if (VoyageClient.active() && ++opens > OPENS) {
				curtain = -1;
			}
		}

		// (While words are read in it the picture stays black.)
		if (fadeAge >= 0 && !(fadeAge >= fadeIn && com.phiro.sabercraft.client.voyage.ui.SheetScreen.shown() instanceof com.phiro.sabercraft.client.voyage.ui.StoryCard) && ++fadeAge > fadeIn + fadeStay + fadeOut) {
			fadeAge = -1;
		}

		if (hint != null && ++hint.age > hint.length) {
			hint = null;
		}

		learn(client);

		if (!FilmPlayer.running()) {
			if (title != null) {
				large(title);
			}

			// (One thing after the other: large words first.)
			if (title == null && SheetHud.above() <= 0.0F && !toasts.isEmpty() && ++toasts.getFirst().age > toasts.getFirst().length) {
				toasts.removeFirst();
			}

			gains.removeIf(gain -> (int) (gain[2] = (int) gain[2] + 1) > 70);
		}

		// (More than two of them low in the picture nobody can read: the oldest has been there long enough.)
		if (LOW.size() > 2 && LOW.getFirst().age > 24) {
			LOW.getFirst().age = Math.max(LOW.getFirst().age, LOW.getFirst().length - 6);
			LOW.clear();
		}

		lines.removeIf(line -> ++line.age > line.length);
		speakers.keySet().retainAll(lines);
		goalAge = title != null || FilmPlayer.running() ? 0 : goalAge + 1;
	}

	// --- Drawing --------------------------------------------------------------------------------------------------

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();

		if (client.player != null && curtain >= 0 && !VoyageClient.active()) {
			curtain(graphics, graphics.guiWidth(), graphics.guiHeight(), delta.getGameTimeDeltaPartialTick(false));
			return;
		}

		if (client.player == null || !VoyageClient.active()) {
			return;
		}

		float partial = delta.getGameTimeDeltaPartialTick(false);
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		Font font = client.font;
		before = lowest;
		lowest = 0.0F;
		boolean plain = !FilmPlayer.running() && !client.gui.hud.isHidden() && (client.gui.screen() == null || client.gui.screen().isInGameUi() && !TalkScreen.is(client.gui.screen()));

		if (plain && client.gui.screen() == null && com.phiro.sabercraft.client.voyage.vehicle.Glass.on()) {
			// (What one sees through a glass has a picture of its own.)
			GameInk ink = new GameInk(graphics);
			prompted = false;
			HudArt.noGoals();
			com.phiro.sabercraft.client.voyage.vehicle.GlassHud.draw(ink, client, width, height, partial, (VoyageClient.age() + partial) / 20.0F, voice(partial));
			ink.layer();
		} else if (plain && client.gui.screen() == null) {
			GameInk ink = new GameInk(graphics);
			prompted = false;
			float time = (VoyageClient.age() + partial) / 20.0F;

			if (!com.phiro.sabercraft.client.voyage.flight.FlightClient.flying()) {
				// (Under the goals: those stay to be read.)
				com.phiro.sabercraft.client.voyage.vehicle.ScoutMarks.draw(ink, client, width, height, partial);
				goals(ink, partial, time);
				marker(ink, client, width, height, partial, time);
				things(ink, client, width, height, partial);
				wants(ink, client, width, height, partial);

				prompt(ink, client, partial);
			}

			lift = Math.max(SheetHud.thoughtHigh(ink), com.phiro.sabercraft.client.voyage.vehicle.RideHud.foot());
			hints(ink, partial);
			passing(ink, client, width, height, partial, time);
			ink.layer();
		}

		cover(graphics, font, width, height, partial);
	}

	/** Large words get older; they wait for the end of a radio call they would stand in, and make way for one that comes later. */
	private static void large(Passing words) {
		// (Nobody reads what a place is called while they fight for their life in it.)
		if (words.key.startsWith("place.") && com.phiro.sabercraft.client.voyage.fight.FightClient.foot() > 0.0F) {
			title = null;
			waited = 0;
			return;
		}

		if ((spoken || SheetHud.above() > 0.0F) && words.age < 8) {
			words.age = 0;

			// (The name of a place that long after one came there says nothing any more.)
			if (++waited > 300 && !words.kind.equals("quest")) {
				title = null;
				waited = 0;
			}

			return;
		}

		waited = 0;

		if (spoken || SheetHud.above() > 0.0F) {
			words.age = Math.max(words.age, words.length - Math.min(16, words.age));
		}

		if (++words.age > words.length) {
			title = null;
		}
	}

	/** How much of the large words shows. */
	private static float titled(float partial) {
		return title == null || waited > 0 ? 0.0F : in(title, partial, 16.0F);
	}

	private static float in(Passing p, float partial, float edge) {
		return Mth.clamp(Math.min(p.age + partial, p.length - p.age - partial) / edge, 0.0F, 1.0F);
	}

	/** What is to be done, at the top right. */
	private static void goals(GameInk ink, float partial, float time) {
		CompoundTag quest = tracked();

		if (quest == null || quest.getStringOr("goal", "").isEmpty() || com.phiro.sabercraft.client.voyage.vehicle.RideGame.busy()) {
			HudArt.noGoals();
			return;
		}

		String goal = quest.getStringOr("goal", "");

		if (!goal.equals(goalShown)) {
			goalShown = goal;
			goalAge = 0;
			goalDone = -1;
		}

		ListTag parts = quest.getListOrEmpty("parts");
		List<String> words = new ArrayList<>();
		boolean[] done = new boolean[parts.size()];
		int ready = 0;

		for (int i = 0; i < done.length; i++) {
			CompoundTag part = parts.getCompoundOrEmpty(i);
			words.add(goalWords(part.getStringOr("key", "")));
			done[i] = part.getBooleanOr("done", false);
			ready += done[i] ? 1 : 0;
		}

		if (ready > goalDone && goalDone >= 0) {
			goalAge = 0;
		}

		goalDone = ready;

		// (Large words have the picture for themselves.)
		float strong = title == null ? 1.0F : Math.max(1.0F - 2.0F * titled(partial), 0.0F);
		// (So does a long thought that had to go up beside them.)
		strong *= 1.0F - 0.9F * SheetHud.above();
		float fresh = title == null ? Mth.clamp(1.0F - (goalAge + partial) / 40.0F, 0.0F, 1.0F) : 0.0F;
		ink.push().pale(strong);
		HudArt.goals(ink, 9.0F + com.phiro.sabercraft.client.voyage.fight.FightClient.foot(), VoyageClient.text("quest." + quest.getStringOr("id", "")).getString(), goalWords(goal), words, done, fresh, time);
		ink.pop();
	}

	/** (What is to be done may name keys.) */
	private static String goalWords(String key) {
		return com.phiro.sabercraft.client.voyage.fight.KeyWords.fill(VoyageClient.text(key)).getString();
	}

	/** The quest shown, or null. */
	public static @Nullable CompoundTag tracked() {
		CompoundTag state = VoyageClient.state();
		String tracked = state.getStringOr("tracked", "");
		ListTag quests = state.getListOrEmpty("quests");

		for (int i = 0; i < quests.size(); i++) {
			CompoundTag quest = quests.getCompoundOrEmpty(i);

			if (quest.getStringOr("id", "").equals(tracked)) {
				return quest;
			}
		}

		return null;
	}

	/** Where the marker is in the world, or null. */
	public static @Nullable Vec3 marker() {
		CompoundTag marker = VoyageClient.state().getCompoundOrEmpty("marker");
		Vec3 at = VoyageClient.at(marker);
		return at == null || !marker.getStringOr("place", "").equals(VoyageClient.state().getStringOr("place", "")) ? null : at.add(Vec3.atLowerCornerOf(ActorScene.origin()));
	}

	/** A small lamp in the direction of what is to be done, and how far it is; a blue one over one's own speeder where it waits. */
	private static void marker(GameInk ink, Minecraft client, int width, int height, float partial, float time) {
		Vec3 waits = VoyageClient.at(VoyageClient.state().getCompoundOrEmpty("speeder"));

		if (waits != null) {
			marker(ink, client, width, height, partial, time, waits.add(Vec3.atLowerCornerOf(ActorScene.origin())), true);
		}

		Vec3 at = marker();

		if (at != null) {
			marker(ink, client, width, height, partial, time, at, false);
			choices(ink, client, width, height, partial, at);
		}
	}

	/** Of several things one may begin with, those the marker does not show: a small light each, and what it is where one looks at it. */
	private static void choices(GameInk ink, Minecraft client, int width, int height, float partial, Vec3 marked) {
		Vec3 eye = client.player.getEyePosition(partial);
		float[] best = null;
		String words = "";
		float near = 34.0F;

		if (title != null) {
			return;
		}

		for (net.minecraft.nbt.Tag tag : VoyageClient.state().getListOrEmpty("choices")) {
			CompoundTag choice = (CompoundTag) tag;
			Vec3 at = VoyageClient.at(choice);

			if (at == null) {
				continue;
			}

			at = at.add(Vec3.atLowerCornerOf(ActorScene.origin()));
			double distance = at.distanceTo(eye);
			float[] on = distance < 5.0 ? null : project(client, at, width, height);

			if (on == null || on[0] < 14.0F || on[0] > width - 14.0F || on[1] < 14.0F || on[1] > height - 50.0F || HudArt.besideGoals(on[0], on[1], 6.0F)[0] != on[0]
					|| HudArt.besideGoals(on[0], on[1], 6.0F)[1] != on[1]) {
				continue;
			}

			float off = (float) Math.hypot(on[0] - width / 2.0F, on[1] - height / 2.0F);
			boolean led = at.distanceToSqr(marked) < 0.01;

			if (!led) {
				HudArt.choice(ink, on[0], on[1], off < 34.0F ? 0.95F : 0.55F);
			}

			if (off < near) {
				near = off;
				best = on;
				words = goalWords(choice.getStringOr("key", "")) + (led ? "" : ", " + Math.round(distance) + " m");
			}
		}

		if (best != null) {
			HudArt.chosen(ink, words, best[0], best[1]);
		}
	}

	private static void marker(GameInk ink, Minecraft client, int width, int height, float partial, float time, Vec3 at, boolean speeder) {
		lead(ink, client, width, height, partial, time, at, speeder, title != null ? titled(partial) : -1.0F);
	}

	/** The way to a place in the world: a small lamp where it is or at the edge; {@code titled}: how much of large words shows (-1: there are none). */
	public static void lead(GameInk ink, Minecraft client, int width, int height, float partial, float time, Vec3 at, boolean speeder, float titled) {
		double distance = at.distanceTo(client.player.getEyePosition(partial));

		if (distance < 3.0) {
			return;
		}

		float[] on = project(client, at, width, height);
		boolean seen = on != null && on[0] > 14 && on[0] < width - 14 && on[1] > 14 && on[1] < height - 50;
		float x;
		float y;

		if (seen) {
			x = on[0];
			y = on[1];
		} else {
			// Out of sight: at the edge, on the side one has to turn to.
			Vec3 to = at.subtract(client.player.getEyePosition(partial));
			float turn = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-to.x, to.z)) - client.player.getViewYRot(partial));
			x = width / 2.0F + Mth.clamp(turn / 60.0F, -1.0F, 1.0F) * (width / 2.0F - 16.0F);
			y = height / 2.0F + (speeder ? 22.0F : -6.0F);
		}

		// (Nor in the words that say what is to be done: at their edge then.)
		float[] free = HudArt.besideGoals(x, y, 12.0F);
		x = free[0];
		y = free[1];

		// (Not across large words.)
		boolean across = titled >= 0.0F && Math.abs(x - width / 2.0F) < width * 0.38F && y > height * 0.16F && y < height * 0.46F;
		float strong = across ? Math.max(1.0F - 2.0F * titled, 0.0F) : 1.0F;
		strong *= Mth.clamp((float) (distance - 3.0) / 4.0F, 0.0F, 1.0F) * (seen ? 0.85F : 0.7F);
		HudArt.marker(ink, x, y, seen, Math.round(distance) + " m", speeder ? strong * 0.85F : strong, time, speeder);
	}

	/** Small lights on what can be used near by. */
	private static void things(GameInk ink, Minecraft client, int width, int height, float partial) {
		Vec3 eye = client.player.getEyePosition(partial);

		for (VoyageInput.Thing thing : VoyageInput.things()) {
			double distance = thing.at().distanceTo(eye);

			if (!thing.shown() || distance > 9.0 || distance < 0.8) {
				continue;
			}

			float[] on = project(client, thing.at(), width, height);

			if (on != null) {
				float strong = Mth.clamp((float) (9.0 - distance) / 3.0F, 0.0F, 1.0F);
				ink.glow(on[0], on[1], 5.0F, Ink.tone(Sheet.LAMP, 0.35F * strong));
				ink.diamond(on[0], on[1], 1.6F, Ink.tone(0xFFE6B8, 0.8F * strong));
			}
		}
	}

	/** A small light over whoever has something new to say, near by and in sight. */
	private static void wants(GameInk ink, Minecraft client, int width, int height, float partial) {
		Vec3 eye = client.player.getEyePosition(partial);

		for (ActorView actor : ActorScene.actors()) {
			if (actor.mark() != 3 || actor.distance > 11.0 || actor.distance < 1.2) {
				continue;
			}

			Vec3 at = Vec3.atLowerCornerOf(ActorScene.origin()).add(actor.x, actor.y + (actor.pose == com.phiro.sabercraft.voyage.Actor.Pose.STAND ? 2.15 : 1.6), actor.z);
			float[] on = project(client, at, width, height);

			if (on != null && client.level.clip(new net.minecraft.world.level.ClipContext(eye, at, net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, client.player))
					.getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
				float strong = Mth.clamp((float) (11.0 - actor.distance) / 3.0F, 0.0F, 1.0F);
				ink.glow(on[0], on[1], 6.0F, Ink.tone(Sheet.LAMP, 0.40F * strong));
				ink.diamond(on[0], on[1], 2.0F, Ink.tone(0xFFE6B8, 0.9F * strong));
			}
		}
	}

	/** Whether it stands under the crosshair what the use key does now. */
	public static boolean prompts() {
		return prompted;
	}

	/** What the use key does now, under the crosshair. */
	private static void prompt(GameInk ink, Minecraft client, float partial) {
		VoyageInput.Target target = VoyageInput.target(client, partial);

		if (target == null) {
			return;
		}

		prompted = true;
		Component words = target.actor() != null ? name(target.actor()) : VoyageClient.text("use." + target.thing().text());
		HudArt.prompt(ink, KeyNames.of(client.options.keyUse).getString(), words.getString(), target.thing() != null && target.thing().hold() > 0, VoyageInput.held(target, partial));
	}

	static Component name(ActorView actor) {
		if (actor.def.name().contains(".tag.")) {
			// (What hangs over them is only what somebody takes them for.)
			return VoyageClient.text("who." + actor.def.key().replaceAll("\\.\\d+$", ""));
		}

		return actor.def.name().isEmpty() ? VoyageClient.text("use.talk") : VoyageClient.text(actor.def.name());
	}

	private static void hints(GameInk ink, float partial) {
		if (hint != null) {
			low(ink, com.phiro.sabercraft.client.voyage.fight.KeyWords.fill(VoyageClient.text(hint.key)).getString(), in(hint, partial, 8.0F));
		}

		if (lesson != null && lesson.age >= 0) {
			low(ink, words(lesson), Mth.clamp(Math.min(lesson.age + partial, lesson.length - lesson.age - partial) / 8.0F, 0.0F, 1.0F));
		}
	}

	/** Whether large words stand in the picture: what a place is called, or a mission. */
	public static boolean titled() {
		return title != null && waited == 0;
	}

	/** Whether it stands at the left what was found, met or done just now. */
	public static boolean toasted() {
		return title == null && SheetHud.above() <= 0.0F && !toasts.isEmpty();
	}

	/** Where the lines low in the picture begin, at the top; 0: there are none. */
	public static float lowest() {
		return lowest;
	}

	/** A line low in the picture, over those that are there already. */
	private static void low(GameInk ink, String words, float in) {
		// (Not across what the use key does now, nor across the words at the crosshair: over both then.)
		float under = prompted ? 36.0F : com.phiro.sabercraft.client.voyage.fight.FightClient.labels() ? 24.0F : -100.0F;

		if (SheetHud.top(ink, words) - lift < ink.height / 2.0F + under) {
			// (Under a title a little lower: its second line ends just above. Not where words stand at the crosshair: there the title makes way.)
			float lower = com.phiro.sabercraft.client.voyage.fight.FightClient.labels() ? 0.0F : Math.min(1.0F, 2.0F * titled(0.0F));
			lift = Math.max(lift, ink.height / 2.0F - 44.0F - 21.0F * lower + SheetHud.overHigh(ink));
		}

		// (In a small window a long list of what is to be done leaves less room.)
		SheetHud.narrow(HudArt.beside(ink, SheetHud.top(ink, words) - lift, SheetHud.wide(ink, words)));

		// (Three of them at once reach up to where a title stands: it makes way for what is said.)
		if (title != null && SheetHud.top(ink, words) - lift < ink.height * 0.24F + 38.0F) {
			title.age = Math.max(title.age, title.length - Math.min(16, title.age));
			// (And what is said comes up as it goes, so that the two never lie one across the other.)
			in *= Mth.clamp(1.0F - titled(0.0F) * 2.0F, 0.0F, 1.0F);
		}

		HudArt.low(ink, words, in, lift);
		lowest = SheetHud.top(ink, words) - lift;
		lift += SheetHud.high(ink, words);
		SheetHud.narrow(0.0F);
	}

	private static void passing(GameInk ink, Minecraft client, int width, int height, float partial, float time) {
		if (title != null && waited == 0) {
			float below = HudArt.title(ink, VoyageClient.text(title.key).getString(), !title.under.isEmpty() && Script.has(title.under) ? VoyageClient.text(title.under).getString() : "", titled(partial), time);

			// (How to send it away is left out as soon as a line stands right below.)
			if (title.length > 150 && (before <= 0.0F || before > below + 13.0F)) {
				ink.middle(VoyageClient.text("card.away").getString(), width / 2.0F, below + 3.0F, Ink.tone(Sheet.DIM, titled(partial) * Mth.clamp((title.age - 30.0F) / 20.0F, 0.0F, 0.9F)), Sheet.SMALL);
			}
		}

		// (In a cockpit what is to be done stands at the top, in the middle.)
		// (And in a race its board does, in a chase how far ahead they are.)
		float y = (com.phiro.sabercraft.client.voyage.flight.FlightClient.flying() ? 25.0F : com.phiro.sabercraft.client.voyage.vehicle.RideGame.board() ? 32.0F : 9.0F) + com.phiro.sabercraft.client.voyage.fight.FightClient.foot();
		HudArt.hush();
		LOW.clear();
		spoken = false;
		float foot = 0.0F;

		for (Passing line : lines) {
			CompoundTag tag = speakers.get(line);

			if (tag == null) {
				continue;
			}

			float in = in(line, partial, 6.0F);

			if (line.kind.equals("radio")) {
				String name = name(line.under).getString();
				String words = VoyageClient.text(line.key).getString();
				spoken |= title != null && HudArt.reaches(ink, name, words, y, VoyageClient.text(title.key).getString(), !title.under.isEmpty() && Script.has(title.under) ? VoyageClient.text(title.under).getString() : "");
				y = HudArt.radio(ink, name, words, colour(line.under, true), y, in, time);
				foot = y;
			} else {
				bark(ink, client, width, height, line, tag, in);
			}
		}

		radio = foot;

		if (toasted()) {
			Passing toast = toasts.getFirst();
			HudArt.toast(ink, icon(toast), VoyageClient.text("toast." + toast.kind).getString(), VoyageClient.text(toast.key).getString(), y, lowest, in(toast, partial, 8.0F), time);
		}

		// (Over what stands low in the picture already.)
		float gy = height - 70.0F - lift;

		for (Object[] gain : gains) {
			String what = (String) gain[0];
			int amount = (int) gain[1];
			float t = (int) gain[2] + partial;
			float in = Mth.clamp(Math.min(t / 5.0F, (70.0F - t) / 12.0F), 0.0F, 1.0F);
			boolean number = what.equals("credits") || what.equals("resonance");
			String words = number ? (amount >= 0 ? "+" : "") + amount + " " + VoyageClient.text("gain." + what).getString() : VoyageClient.text("item." + what).getString();
			HudArt.gain(ink, number ? what : "finds", words, what.equals("resonance") ? Sheet.TEAL : Sheet.LAMP, gy, in, time);
			gy -= 15.0F;
		}
	}

	/** The little picture beside what was found, met or done. */
	private static String icon(Passing toast) {
		return switch (toast.kind) {
			case "place" -> "chart";
			case "person" -> "person";
			case "side" -> "side";
			case "side.done", "main.done" -> "done";
			case "note" -> "journal";
			case "trace" -> "look";
			case "shell" -> "shell";
			default -> "finds";
		};
	}

	/** What was said last by somebody one hears just now, wherever they are; null: nobody says anything. */
	private static com.phiro.sabercraft.client.voyage.vehicle.GlassHud.@Nullable Voice voice(float partial) {
		for (int i = lines.size() - 1; i >= 0; i--) {
			Passing line = lines.get(i);
			CompoundTag tag = speakers.get(line);
			ActorView actor = tag == null ? null : ActorScene.actor(tag.getIntOr("actor", 0));

			if (tag == null || !line.kind.equals("radio") && (actor == null || actor.distance > 12.0)) {
				continue;
			}

			String name = tag.getStringOr("name", "");
			String who = line.kind.equals("radio") ? name(line.under).getString() : Script.has(name) && !name.contains(".tag.") ? VoyageClient.text(name).getString() : "";
			return new com.phiro.sabercraft.client.voyage.vehicle.GlassHud.Voice(who, VoyageClient.text(line.key).getString(), in(line, partial, 6.0F));
		}

		return null;
	}

	/** How far down what comes over the radio reaches (0: nobody calls). */
	public static float radio() {
		return VoyageClient.active() && !lines.isEmpty() ? radio : 0.0F;
	}

	/** What someone near says, over their head. */
	private static void bark(GameInk ink, Minecraft client, int width, int height, Passing line, CompoundTag tag, float in) {
		ActorView actor = ActorScene.actor(tag.getIntOr("actor", 0));

		boolean far = tag.getBooleanOr("far", false);

		// (Nor under the card before a race, where it would shine through.)
		if (actor == null || actor.distance > (far ? 40.0 : 22.0) || com.phiro.sabercraft.client.voyage.vehicle.RideHud.card()) {
			return;
		}

		Vec3 at = Vec3.atLowerCornerOf(ActorScene.origin()).add(actor.x, actor.y + actor.def.height() * actor.def.scale() + 0.35, actor.z);
		float[] on = project(client, at, width, height);

		// (Under a title; or close by and so low in the picture that it would lie across the row with one's own things.)
		boolean under = on != null && (title != null && on[1] < height * 0.66F || on[1] > height * 0.82F && actor.distance < 8.0);

		if (on == null || on[0] < 0.0F || on[0] > width || far && (on[1] < 0.0F || on[1] > height || actor.distance > 14.0) || under) {
			// Close by, but not in the picture (behind one on the saddle, under a title, below): one hears it all the same.
			if (far || actor.distance < 8.0) {
				String name = tag.getStringOr("name", "");
				// (Somebody without a name only says it.)
				String who = Script.has(name) && !name.contains(".tag.") ? VoyageClient.text(name).getString() : actor.def.name().isEmpty() ? "" : name(actor).getString();
				low(ink, (who.isEmpty() ? "" : who + ": ") + VoyageClient.text(line.key).getString(), in);
				LOW.add(line);
			}

			return;
		}

		HudArt.bark(ink, on[0], on[1], ink.split(VoyageClient.text(line.key).getString(), 160.0F, Ink.TEXT), Mth.clamp((float) (22.0 - actor.distance) / 8.0F, 0.0F, 1.0F) * in);
	}

	/** Large words in the upper third, with smaller ones under them (films show them too). */
	static void title(GuiGraphicsExtractor graphics, Font font, int width, int height, String key, String under, float in) {
		if (in > 0.02F) {
			GameInk ink = new GameInk(graphics);
			HudArt.title(ink, VoyageClient.text(key).getString(), !under.isEmpty() && Script.has(under) ? VoyageClient.text(under).getString() : "", in, VoyageClient.age() / 20.0F);
			ink.layer();
		}
	}

	/** What one sees until the planet is there: its name, and a sea that runs out. */
	private static void curtain(GuiGraphicsExtractor graphics, int width, int height, float partial) {
		float t = curtain + partial;
		float in = Mth.clamp(t / 16.0F, 0.0F, 1.0F);
		graphics.fill(0, 0, width, height, Math.round(in * 255.0F) << 24);
		title(graphics, Minecraft.getInstance().font, width, height, "chap.2", "chap.loading", Mth.clamp((t - 10.0F) / 24.0F, 0.0F, 1.0F));

		for (int row = 0; row < 5; row++) {
			float base = height * 0.62F + row * row * 3.0F + row * 5.0F;

			for (int x = 0; x < width; x += 3) {
				float edge = 1.0F - Math.abs(x * 2.0F / width - 1.0F);
				float swell = Mth.sin(x * (0.030F - row * 0.004F) + t * (0.050F + row * 0.008F) + row * 1.7F) + 0.5F * Mth.sin(x * 0.011F - t * 0.021F + row);
				int alpha = Math.round(255.0F * in * Math.min(1.0F, edge * 1.6F) * (0.16F + 0.11F * row) * (0.65F + 0.35F * swell));

				if (alpha > 4) {
					int y = Math.round(base + swell * (1.2F + row * 0.7F));
					graphics.fill(x, y, x + 2, y + 1, Math.min(255, alpha) << 24 | 0x8FB9BE);
				}
			}
		}
	}

	/** Black over everything: a fade, and the way back out of a film. */
	private static void cover(GuiGraphicsExtractor graphics, Font font, int width, int height, float partial) {
		// (This is drawn over the screens too. A card that is black all over by itself would never be seen.)
		if (com.phiro.sabercraft.client.voyage.ui.SheetScreen.shown() instanceof com.phiro.sabercraft.client.voyage.ui.StoryCard card && card.covers()) {
			return;
		}

		float black = FilmPlayer.afterglow(partial);

		if (curtain >= 0) {
			black = Math.max(black, 1.0F - Mth.clamp((opens + partial) / OPENS, 0.0F, 1.0F));
		}

		if (fadeAge >= 0) {
			float t = fadeAge + partial;
			float now = t < fadeIn ? t / Math.max(1, fadeIn) : t < fadeIn + fadeStay ? 1.0F : 1.0F - (t - fadeIn - fadeStay) / Math.max(1, fadeOut);
			black = Math.max(black, Mth.clamp(now, 0.0F, 1.0F));
		}

		int alpha = Math.round(black * 255.0F);

		if (alpha > 0) {
			graphics.fill(0, 0, width, height, alpha << 24);

			if (!fadeWords.isEmpty() && fadeAge >= 0 && alpha > 8) {
				GameInk ink = new GameInk(graphics);
				com.phiro.sabercraft.client.voyage.ui.StoryCard.line(ink, VoyageClient.text(fadeWords).getString(), black);
				ink.layer();
			}
		}
	}

	/** For the tests: how black a fade makes the picture (0 to 1). */
	public static float blackForTest() {
		return curtain >= 0 ? 1.0F : darkness();
	}

	/** How dark a fade makes the picture just now (0 to 1). */
	private static float darkness() {
		if (fadeAge < 0) {
			return 0.0F;
		}

		return Mth.clamp(fadeAge < fadeIn ? (float) fadeAge / Math.max(1, fadeIn) : fadeAge < fadeIn + fadeStay ? 1.0F : 1.0F - (float) (fadeAge - fadeIn - fadeStay) / Math.max(1, fadeOut), 0.0F, 1.0F);
	}

	/** Where a point of the world is on the screen, or null: behind. */
	public static float @Nullable [] project(Minecraft client, Vec3 world, int width, int height) {
		var camera = client.gameRenderer.mainCamera();
		Matrix4f matrix = camera.getViewRotationProjectionMatrix(new Matrix4f());
		Vec3 rel = world.subtract(camera.position());
		Vector4f clip = matrix.transform(new Vector4f((float) rel.x, (float) rel.y, (float) rel.z, 1.0F));
		return clip.w <= 0.05F ? null : new float[] {(clip.x / clip.w + 1.0F) / 2.0F * width, (1.0F - clip.y / clip.w) / 2.0F * height};
	}
}
