package com.phiro.sabercraft.client.voyage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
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
	private static @Nullable Passing title;
	private static final List<Passing> toasts = new ArrayList<>();
	private static final List<Passing> lines = new ArrayList<>();
	private static final Map<Passing, CompoundTag> speakers = new HashMap<>();
	private static final List<Object[]> gains = new ArrayList<>();
	private static int fadeAge = -1;
	private static int fadeIn;
	private static int fadeStay;
	private static int fadeOut;
	private static String fadeWords = "";
	private static String goalShown = "";
	private static int goalAge;

	/** The colour of someone's name and how high their voice is. */
	public static void voice(String who, int colour, float pitch) {
		COLOURS.put(who, colour);
		PITCHES.put(who, pitch);
	}

	static {
		voice("me", 0x9CE0A0, 1.0F);
		voice("m31", 0xE8C860, 1.8F);
		voice("r2v7", 0xE8C860, 1.5F);
		voice("rorrak", 0xD8B088, 0.7F);
	}

	static int colour(String who, boolean radio) {
		return COLOURS.getOrDefault(who, radio ? 0x8CC0FF : LAMP);
	}

	static float pitch(String who) {
		return PITCHES.getOrDefault(who, 1.0F);
	}

	/** Someone's name by the word the script has for them. */
	static Component name(String who) {
		return who.equals("me") ? Component.translatable("sabercraft.story.name.funke") : Component.translatable(Script.PREFIX + "who." + who);
	}

	static void init() {
		HudElementRegistry.addLast(SaberCraft.id("voyage"), new VoyageHud());
		VoyageClient.on("hint", tag -> hint = new Passing("hint", tag.getStringOr("key", ""), "", 90));
		VoyageClient.on("toast", tag -> toasts.add(new Passing(tag.getStringOr("kind", ""), tag.getStringOr("key", ""), "", 100)));
		VoyageClient.on("title", tag -> title = new Passing("title", tag.getStringOr("key", ""), tag.getStringOr("under", ""), 110));
		VoyageClient.on("line", tag -> {
			Passing line = new Passing(tag.getBooleanOr("radio", false) ? "radio" : "bark", tag.getStringOr("key", ""), tag.getStringOr("who", ""),
					com.phiro.sabercraft.voyage.Film.reading(tag.getStringOr("key", "")) + 20);
			lines.removeIf(old -> old.under.equals(line.under) || line.kind.equals("radio") && old.kind.equals("radio"));
			lines.add(line);
			speakers.put(line, tag);

			if (line.kind.equals("radio")) {
				VoyageSounds.play("story.radio", 0.45F, 1.0F, null);
			}
		});
		VoyageClient.on("fade", tag -> {
			fadeIn = tag.getIntOr("in", 10);
			fadeStay = tag.getIntOr("stay", 10);
			fadeOut = tag.getIntOr("out", 10);
			fadeWords = tag.getStringOr("key", "");
			fadeAge = 0;
		});
		VoyageClient.on("gain", tag -> gains.add(new Object[] {tag.getStringOr("what", ""), tag.getIntOr("amount", 0), 0}));
		VoyageClient.on("quest", tag -> {
			boolean main = tag.getIntOr("number", 0) > 0;
			String quest = tag.getStringOr("quest", "");

			if (tag.getBooleanOr("done", false)) {
				toasts.add(new Passing(main ? "main.done" : "side.done", "quest." + quest, "", 130));
			} else if (main) {
				title = new Passing("quest", "quest." + quest, "", 120);
			} else {
				toasts.add(new Passing("side", "quest." + quest, "", 130));
			}
		});
	}

	static void clear() {
		hint = null;
		title = null;
		toasts.clear();
		lines.clear();
		speakers.clear();
		gains.clear();
		fadeAge = -1;
		goalShown = "";
	}

	static void tick(Minecraft client) {
		TalkScreen.tickAll(client);

		if (client.isPaused()) {
			return;
		}

		if (fadeAge >= 0 && ++fadeAge > fadeIn + fadeStay + fadeOut) {
			fadeAge = -1;
		}

		if (hint != null && ++hint.age > hint.length) {
			hint = null;
		}

		if (!FilmPlayer.running()) {
			if (title != null && ++title.age > title.length) {
				title = null;
			}

			if (!toasts.isEmpty() && ++toasts.getFirst().age > toasts.getFirst().length) {
				toasts.removeFirst();
			}

			gains.removeIf(gain -> (int) (gain[2] = (int) gain[2] + 1) > 70);
		}

		lines.removeIf(line -> ++line.age > line.length);
		speakers.keySet().retainAll(lines);
		goalAge++;
	}

	// --- Drawing --------------------------------------------------------------------------------------------------

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();

		if (client.player == null || !VoyageClient.active()) {
			return;
		}

		float partial = delta.getGameTimeDeltaPartialTick(false);
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		Font font = client.font;
		boolean plain = !FilmPlayer.running() && !client.gui.hud.isHidden() && (client.gui.screen() == null || client.gui.screen().isInGameUi() && !TalkScreen.is(client.gui.screen()));

		if (plain && client.gui.screen() == null) {
			if (!com.phiro.sabercraft.client.voyage.flight.FlightClient.flying()) {
				goals(graphics, font, width);
				marker(graphics, client, font, width, height, partial);
				things(graphics, client, width, height, partial);
				prompt(graphics, client, font, width, height, partial);
			}

			hints(graphics, font, width, height, partial);
			passing(graphics, client, font, width, height, partial);
		}

		cover(graphics, font, width, height, partial);
	}

	private static float in(Passing p, float partial, float edge) {
		return Mth.clamp(Math.min(p.age + partial, p.length - p.age - partial) / edge, 0.0F, 1.0F);
	}

	/** What is to be done, at the top right. */
	private static void goals(GuiGraphicsExtractor graphics, Font font, int width) {
		CompoundTag quest = tracked();

		if (quest == null || quest.getStringOr("goal", "").isEmpty()) {
			return;
		}

		String goal = quest.getStringOr("goal", "");

		if (!goal.equals(goalShown)) {
			goalShown = goal;
			goalAge = 0;
		}

		int wide = Math.min(170, width / 3);
		int x = width - wide - 8;
		int y = 8;
		List<FormattedCharSequence> rows = font.split(VoyageClient.text(goal), wide - 10);
		ListTag parts = quest.getListOrEmpty("parts");
		int high = 14 + rows.size() * 10;

		for (int i = 0; i < parts.size(); i++) {
			high += font.split(VoyageClient.text(parts.getCompoundOrEmpty(i).getStringOr("key", "")), wide - 20).size() * 10 + 1;
		}

		float fresh = Mth.clamp(1.0F - goalAge / 50.0F, 0.0F, 1.0F);
		graphics.fillGradient(x - 4, y - 3, width, y + high, 0x500A1018, 0x780A1018);
		graphics.fill(x - 4, y - 3, x - 3, y + high, 0xFF000000 | LAMP);

		if (fresh > 0.0F) {
			graphics.fill(x - 3, y - 3, width, y + high, Math.round(fresh * 60.0F) << 24 | LAMP);
		}

		graphics.text(font, VoyageClient.text("quest." + quest.getStringOr("id", "")), x + 2, y, 0xFF000000 | LAMP);
		y += 12;

		for (FormattedCharSequence row : rows) {
			graphics.text(font, row, x + 2, y, 0xFF000000 | TEXT);
			y += 10;
		}

		for (int i = 0; i < parts.size(); i++) {
			CompoundTag part = parts.getCompoundOrEmpty(i);
			boolean done = part.getBooleanOr("done", false);
			y += 1;
			graphics.outline(x + 3, y + 1, 5, 5, 0xFF000000 | (done ? 0x7CC48A : DIM));

			if (done) {
				graphics.fill(x + 4, y + 2, x + 7, y + 5, 0xFF7CC48A);
			}

			for (FormattedCharSequence row : font.split(VoyageClient.text(part.getStringOr("key", "")), wide - 20)) {
				graphics.text(font, row, x + 12, y, 0xFF000000 | (done ? 0x6E7A88 : 0xC4CEDA));
				y += 10;
			}
		}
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

	/** A small lamp in the direction of what is to be done, and how far it is. */
	private static void marker(GuiGraphicsExtractor graphics, Minecraft client, Font font, int width, int height, float partial) {
		Vec3 at = marker();

		if (at == null) {
			return;
		}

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
			y = height / 2.0F - 6.0F;
		}

		int alpha = Math.round(Mth.clamp((float) (distance - 3.0) / 4.0F, 0.0F, 1.0F) * (seen ? 210.0F : 150.0F));
		diamond(graphics, x, y, 4, Math.max(5, alpha) << 24 | LAMP);
		String far = Math.round(distance) + " m";
		graphics.text(font, far, Math.round(x) - font.width(far) / 2, Math.round(y) + 7, Math.max(5, alpha) << 24 | TEXT);
	}

	static void diamond(GuiGraphicsExtractor graphics, float x, float y, int r, int argb) {
		int cx = Math.round(x);
		int cy = Math.round(y);

		for (int dy = -r; dy <= r; dy++) {
			int w = r - Math.abs(dy);
			graphics.fill(cx - w, cy + dy, cx + w + 1, cy + dy + 1, argb);
		}
	}

	/** Small lights on what can be used near by. */
	private static void things(GuiGraphicsExtractor graphics, Minecraft client, int width, int height, float partial) {
		Vec3 eye = client.player.getEyePosition(partial);

		for (VoyageInput.Thing thing : VoyageInput.things()) {
			double distance = thing.at().distanceTo(eye);

			if (!thing.shown() || distance > 9.0 || distance < 0.8) {
				continue;
			}

			float[] on = project(client, thing.at(), width, height);

			if (on != null) {
				int alpha = Math.round(Mth.clamp((float) (9.0 - distance) / 3.0F, 0.0F, 1.0F) * 170.0F);
				diamond(graphics, on[0], on[1], 1, Math.max(5, alpha) << 24 | 0xFFE6B8);
			}
		}
	}

	/** What the use key does now, under the crosshair. */
	private static void prompt(GuiGraphicsExtractor graphics, Minecraft client, Font font, int width, int height, float partial) {
		VoyageInput.Target target = VoyageInput.target(client, partial);

		if (target == null) {
			return;
		}

		Component words = target.actor() != null ? Component.empty().append(name(target.actor())) : VoyageClient.text("use." + target.thing().text());
		Component key = client.options.keyUse.getTranslatedKeyMessage();
		int keyWide = font.width(key) + 8;
		int wide = keyWide + 6 + font.width(words);
		int x = (width - wide) / 2;
		int y = height / 2 + 16;
		graphics.fill(x - 4, y - 3, x + wide + 4, y + 11, 0x8C0A1018);
		graphics.outline(x, y - 1, keyWide, 11, 0xFF000000 | LAMP);
		graphics.text(font, key, x + 4, y + 1, 0xFF000000 | LAMP);
		graphics.text(font, words, x + keyWide + 6, y + 1, 0xFF000000 | TEXT);
		float held = VoyageInput.held(target, partial);

		if (held > 0.0F) {
			graphics.fill(x - 4, y + 12, x + wide + 4, y + 14, 0x8C0A1018);
			graphics.fill(x - 4, y + 12, x - 4 + Math.round((wide + 8) * held), y + 14, 0xFF000000 | LAMP);
		}
	}

	static Component name(ActorView actor) {
		return actor.def.name().isEmpty() ? VoyageClient.text("use.talk") : VoyageClient.text(actor.def.name());
	}

	private static void hints(GuiGraphicsExtractor graphics, Font font, int width, int height, float partial) {
		if (hint == null) {
			return;
		}

		int alpha = Math.round(in(hint, partial, 8.0F) * 255.0F);

		if (alpha < 5) {
			return;
		}

		List<FormattedCharSequence> rows = font.split(com.phiro.sabercraft.client.voyage.fight.KeyWords.fill(VoyageClient.text(hint.key)), Math.min(300, width - 40));
		int y = height - 62 - rows.size() * 10;

		for (FormattedCharSequence row : rows) {
			graphics.centeredText(font, row, width / 2, y, alpha << 24 | TEXT);
			y += 10;
		}
	}

	private static void passing(GuiGraphicsExtractor graphics, Minecraft client, Font font, int width, int height, float partial) {
		if (title != null) {
			float in = in(title, partial, 16.0F);

			if (title.kind.equals("quest")) {
				title(graphics, font, width, height, title.key, title.key + ".about", in);
			} else {
				title(graphics, font, width, height, title.key, title.under, in);
			}
		}

		int y = 8;

		for (Passing line : lines) {
			CompoundTag tag = speakers.get(line);

			if (tag == null) {
				continue;
			}

			int alpha = Math.round(in(line, partial, 6.0F) * 255.0F);

			if (alpha < 5) {
				continue;
			}

			if (line.kind.equals("radio")) {
				List<FormattedCharSequence> rows = font.split(VoyageClient.text(line.key), Math.min(220, width / 2 - 30));
				graphics.fill(8, y, 9, y + 13 + rows.size() * 10, alpha << 24 | 0x8CC0FF);
				graphics.fillGradient(9, y, 9 + Math.min(230, width / 2 - 20), y + 13 + rows.size() * 10, alpha / 2 << 24 | 0x0A1220, alpha / 3 << 24 | 0x0A1220);
				graphics.text(font, name(line.under), 14, y + 2, alpha << 24 | colour(line.under, true));
				int ry = y + 12;

				for (FormattedCharSequence row : rows) {
					graphics.text(font, row, 14, ry, alpha << 24 | 0xD6E6FA);
					ry += 10;
				}

				y = ry + 6;
			} else {
				bark(graphics, client, font, width, height, line, tag, alpha);
			}
		}

		if (!toasts.isEmpty()) {
			toast(graphics, font, height, toasts.getFirst(), in(toasts.getFirst(), partial, 8.0F));
		}

		int gy = height - 70;

		for (Object[] gain : gains) {
			String what = (String) gain[0];
			int amount = (int) gain[1];
			float t = (int) gain[2] + partial;
			int alpha = Math.round(Mth.clamp(Math.min(t / 5.0F, (70.0F - t) / 12.0F), 0.0F, 1.0F) * 255.0F);

			if (alpha >= 5) {
				Component words = what.equals("credits") || what.equals("resonance")
						? Component.literal((amount >= 0 ? "+" : "") + amount + " ").append(VoyageClient.text("gain." + what)) : VoyageClient.text("item." + what);
				graphics.text(font, words, width - 12 - font.width(words), gy, alpha << 24 | (what.equals("resonance") ? 0x9CD8E8 : LAMP));
				gy -= 11;
			}
		}
	}

	/** What someone near says, over their head. */
	private static void bark(GuiGraphicsExtractor graphics, Minecraft client, Font font, int width, int height, Passing line, CompoundTag tag, int alpha) {
		ActorView actor = ActorScene.actor(tag.getIntOr("actor", 0));

		if (actor == null || actor.distance > 22.0) {
			return;
		}

		Vec3 at = Vec3.atLowerCornerOf(ActorScene.origin()).add(actor.x, actor.y + actor.def.height() * actor.def.scale() + 0.35, actor.z);
		float[] on = project(client, at, width, height);

		if (on == null) {
			return;
		}

		List<FormattedCharSequence> rows = font.split(VoyageClient.text(line.key), 160);
		int wide = 0;

		for (FormattedCharSequence row : rows) {
			wide = Math.max(wide, font.width(row));
		}

		int far = Math.round(Mth.clamp((float) (22.0 - actor.distance) / 8.0F, 0.0F, 1.0F) * alpha);

		if (far < 5) {
			return;
		}

		int x = Mth.clamp(Math.round(on[0]), wide / 2 + 6, width - wide / 2 - 6);
		int y = Math.max(6, Math.round(on[1]) - rows.size() * 10);
		graphics.fill(x - wide / 2 - 4, y - 3, x + wide / 2 + 4, y + rows.size() * 10, far * 5 / 9 << 24 | 0x080C14);

		for (FormattedCharSequence row : rows) {
			graphics.centeredText(font, row, x, y, far << 24 | 0xEEF0F4);
			y += 10;
		}
	}

	private static void toast(GuiGraphicsExtractor graphics, Font font, int height, Passing toast, float in) {
		int alpha = Math.round(in * 255.0F);

		if (alpha < 5) {
			return;
		}

		Component kind = VoyageClient.text("toast." + toast.kind);
		Component words = VoyageClient.text(toast.key);
		int wide = Math.max(font.width(kind), Math.min(190, font.width(words))) + 16;
		List<FormattedCharSequence> rows = font.split(words, 190);
		int x = Math.round((in - 1.0F) * 16.0F) + 8;
		int y = height / 3;
		graphics.fill(x, y, x + wide, y + 17 + rows.size() * 10, alpha * 5 / 8 << 24 | 0x0A1018);
		graphics.fill(x, y, x + 2, y + 17 + rows.size() * 10, alpha << 24 | LAMP);
		graphics.text(font, kind, x + 8, y + 4, alpha << 24 | LAMP);

		for (int i = 0; i < rows.size(); i++) {
			graphics.text(font, rows.get(i), x + 8, y + 15 + i * 10, alpha << 24 | TEXT);
		}
	}

	/** Large words in the upper third, with smaller ones under them. */
	static void title(GuiGraphicsExtractor graphics, Font font, int width, int height, String key, String under, float in) {
		int alpha = Math.round(in * 255.0F);

		if (alpha < 5) {
			return;
		}

		Component words = VoyageClient.text(key);
		float scale = Math.min(2.6F, (width - 40.0F) / Math.max(1, font.width(words)));
		int y = height / 4;
		var pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(width / 2.0F, y);
		pose.scale(scale, scale);
		graphics.centeredText(font, words, 0, 0, alpha << 24 | 0xF4EFE4);
		pose.popMatrix();
		int half = Math.round(font.width(words) * scale / 2.0F * (0.4F + 0.6F * in));
		int ly = y + Math.round(scale * 9.0F) + 3;
		graphics.fill(width / 2 - half, ly, width / 2 + half, ly + 1, alpha * 2 / 3 << 24 | LAMP);

		if (!under.isEmpty() && Script.has(under)) {
			for (FormattedCharSequence row : font.split(VoyageClient.text(under), Math.min(320, width - 40))) {
				graphics.centeredText(font, row, width / 2, ly + 6, alpha << 24 | 0xB6C0CC);
				ly += 10;
			}
		}
	}

	/** Black over everything: a fade, and the way back out of a film. */
	private static void cover(GuiGraphicsExtractor graphics, Font font, int width, int height, float partial) {
		float black = FilmPlayer.afterglow(partial);

		if (fadeAge >= 0) {
			float t = fadeAge + partial;
			float now = t < fadeIn ? t / Math.max(1, fadeIn) : t < fadeIn + fadeStay ? 1.0F : 1.0F - (t - fadeIn - fadeStay) / Math.max(1, fadeOut);
			black = Math.max(black, Mth.clamp(now, 0.0F, 1.0F));
		}

		int alpha = Math.round(black * 255.0F);

		if (alpha > 0) {
			graphics.fill(0, 0, width, height, alpha << 24);

			if (!fadeWords.isEmpty() && fadeAge >= 0 && alpha > 8) {
				graphics.centeredText(font, VoyageClient.text(fadeWords), width / 2, height / 2 - 5, alpha << 24 | 0xD8D4CA);
			}
		}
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
