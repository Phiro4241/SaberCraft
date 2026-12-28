package com.phiro.sabercraft.client.voyage.vehicle;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageHud;
import com.phiro.sabercraft.client.voyage.fight.KeyWords;
import com.phiro.sabercraft.client.voyage.ui.Ink;
import com.phiro.sabercraft.client.voyage.ui.Sheet;
import com.phiro.sabercraft.voyage.quest.m4.Scout;
import com.phiro.sabercraft.voyage.quest.m4.Watch;

/**
 * Phase 34: what stands in the field glass ({@link Glass}): the ring in the middle, which grows warm near
 * something worth a look and fills while the view rests on it; the marks on what is known; the list of
 * what was found and what is still open; what he says beside one. Nothing of it covers the middle.
 */
public final class GlassHud {
	private static final int DARK = 0x04141A;
	/** How long (ticks) it stands there what was recognised. */
	private static final float CARD = 110.0F;
	/** How long the words about how it is done stay at first. */
	private static final float HOW = 420.0F;

	/** What somebody says just now: their name, the words, how strong. */
	public record Voice(String name, String words, float in) {
	}

	private GlassHud() {
	}

	public static void draw(Ink ink, Minecraft client, int width, int height, float partial, float time, @Nullable Voice voice) {
		float cx = ink.width / 2.0F;
		float cy = ink.height / 2.0F;
		marks(ink, client, width, height, cx, cy, voice != null ? 0.72F : 0.84F);
		reticle(ink, client, cx, cy, partial, time);
		pointer(ink, client, width, height, cx, cy, time);
		boolean known = Scout.THINGS.stream().anyMatch(thing -> VoyageClient.has(thing.flag()));
		float how = known ? 0.0F : Mth.clamp((HOW - Glass.age() - partial) / 20.0F, 0.0F, 1.0F) * Mth.clamp((Glass.age() + partial - 8.0F) / 10.0F, 0.0F, 1.0F);

		if (how > 0.01F) {
			how(ink, cx, how);
		} else {
			keys(ink, cx);
		}

		card(ink, cx, cy, partial);
		float top = list(ink, cx, time);

		if (voice != null) {
			voice(ink, cx, top - 6.0F, voice);
		}
	}

	private static String text(String key) {
		return KeyWords.fill(VoyageClient.text(key)).getString();
	}

	// --- The middle --------------------------------------------------------------------------------------------------

	private static void reticle(Ink ink, Minecraft client, float cx, float cy, float partial, float time) {
		float warm = Glass.warm(partial);
		float rest = Glass.rest(partial);
		boolean known = Glass.known() != null && rest <= 0.0F;
		float r = 21.0F - 6.0F * warm;
		int tone = Ink.mix(Ink.tone(Sheet.SALT, 0.55F), Ink.tone(Sheet.LAMP, 0.95F), warm);
		// A cross of fine lines, open in the middle.
		int fine = Ink.tone(Sheet.SALT, 0.45F);

		for (int i = -1; i <= 1; i += 2) {
			ink.line(cx + i * 4.0F, cy, cx + i * 8.0F, cy, 0.8F, fine);
			ink.line(cx, cy + i * 4.0F, cx, cy + i * 8.0F, 0.8F, fine);
			ink.line(cx + i * 30.0F, cy, cx + i * 58.0F, cy, 0.6F, Ink.tone(Sheet.SALT, 0.22F));
		}

		if (warm > 0.02F) {
			ink.glow(cx, cy, r + 9.0F, Ink.tone(Sheet.LAMP, 0.16F * warm * (0.8F + 0.2F * (float) Math.sin(time * 5.0F))));
		}

		// Four pieces of a ring; the nearer, the narrower and the longer they are, until it is closed.
		float half = 24.0F + 21.0F * warm;

		for (int i = 0; i < 4; i++) {
			float middle = 45.0F + 90.0F * i;
			ink.arc(cx, cy, r, middle - half, middle + half, 1.0F + 0.5F * warm, tone);
		}

		if (rest > 0.0F) {
			ink.arc(cx, cy, r, 270.0F, 270.0F + 360.0F * rest, 3.0F, Ink.tone(Sheet.LAMP, 1.0F));
		} else if (known) {
			ink.ring(cx, cy, r, 1.2F, Ink.tone(Sheet.GOOD, 0.75F));
		}

		float age = Glass.freshAge() + partial;

		if (Glass.fresh() != null && age < 16.0F) {
			float out = age / 16.0F;
			ink.ring(cx, cy, 15.0F + 26.0F * out, 2.4F * (1.0F - out) + 0.4F, Ink.tone(Sheet.GOOD, 1.0F - out));
		}

		// How far away it is: what one looks at, else whatever is behind the cross.
		Vec3 eye = client.player.getEyePosition(1.0F);
		Vec3 on = Glass.sight();

		if (on == null) {
			HitResult hit = client.level.clip(new ClipContext(eye, eye.add(client.player.getViewVector(1.0F).scale(400.0)), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, client.player));
			on = hit.getType() == HitResult.Type.MISS ? null : hit.getLocation();
		}

		String far = on == null ? "---" : Integer.toString((int) Math.round(on.distanceTo(eye)));
		ink.text(far + " m", cx + 62.0F, cy - 4.0F, Ink.tone(Sheet.SALT, 0.6F), Sheet.SMALL);
	}

	/** On what is known already stays a small mark with its name ({@code foot}: how far down, before the words there begin). */
	private static void marks(Ink ink, Minecraft client, int width, int height, float cx, float cy, float foot) {
		for (Scout.Thing thing : Scout.THINGS) {
			if (!VoyageClient.has(thing.flag())) {
				continue;
			}

			float[] on = VoyageHud.project(client, thing.mark().add(Vec3.atLowerCornerOf(ActorScene.origin())), width, height);

			if (on == null || !inside(on[0], on[1], ink, 0.90F)) {
				continue;
			}

			ink.glow(on[0], on[1], 9.0F, Ink.tone(Sheet.GOOD, 0.25F));
			ink.diamond(on[0], on[1], 4.6F, Ink.tone(DARK, 0.75F));
			ink.diamond(on[0], on[1], 3.2F, Ink.tone(Sheet.GOOD, 0.95F));
			// (Not across the ring.)
			boolean low = on[1] > cy - 8.0F;
			String name = text("glass.name." + thing.id());
			float w = ink.width(name, Sheet.SMALL) / 2.0F + 3.0F;
			float y = on[1] + (low ? 7.0F : -16.0F);
			boolean told = Glass.fresh() == thing && Glass.freshAge() < CARD || Glass.known() == thing;

			if (!told && y + 9.0F < ink.height * foot && (Math.abs(on[0] - cx) > w + 20.0F || Math.abs(y + 4.0F - cy) > 28.0F)) {
				ink.glass(on[0] - w, y - 1.5F, on[0] + w, y + 8.5F, 2.0F, Ink.tone(DARK, 0.6F), Ink.tone(DARK, 0.6F));
				ink.middle(name, on[0], y, Ink.tone(Sheet.GOOD, 1.0F), Sheet.SMALL);
			}
		}
	}

	/** Whether a point lies in the two round holes. */
	private static boolean inside(float x, float y, Ink ink, float share) {
		float r = ink.height * 0.49F * share;
		float dy = y - ink.height / 2.0F;
		return Math.abs(dy) < r && Math.abs(x - ink.width / 2.0F) < ink.height * 0.30F + Math.sqrt(r * r - dy * dy);
	}

	/** At the rim: which way to turn to what he has just described. */
	private static void pointer(Ink ink, Minecraft client, int width, int height, float cx, float cy, float time) {
		for (Scout.Thing thing : Scout.THINGS) {
			if (!VoyageClient.has(Watch.POINT + thing.id()) || VoyageClient.has(thing.flag())) {
				continue;
			}

			Vec3 to = thing.boxes().getFirst().getCenter().add(Vec3.atLowerCornerOf(ActorScene.origin())).subtract(client.player.getEyePosition(1.0F));
			float side = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-to.x, to.z)) - client.player.getYRot());
			float down = (float) Math.toDegrees(-Math.atan2(to.y, to.horizontalDistance())) - client.player.getXRot();

			if (Math.hypot(side, down) < 5.0) {
				return;
			}

			float turn = (float) Math.toDegrees(Math.atan2(down, side));
			float r = ink.height * 0.27F + 2.5F * (float) Math.sin(time * 5.0F);

			for (int i = 0; i < 2; i++) {
				ink.push().move(cx, cy).turn(turn).move(r + i * 9.0F, 0.0F);
				ink.path(new float[] {-5.0F, -9.0F, 4.0F, 0.0F, -5.0F, 9.0F}, false, 2.6F, Ink.tone(Sheet.LAMP, i == 0 ? 0.55F : 1.0F));
				ink.pop();
			}
		}
	}

	// --- Words round it ----------------------------------------------------------------------------------------------

	/** How it is done: which keys, what to do, what happens then. */
	private static void how(Ink ink, float cx, float in) {
		List<String> rows = new ArrayList<>();
		float wide = Math.min(330.0F, ink.width * 0.6F);

		for (int i = 1; i <= 3; i++) {
			rows.addAll(ink.split(text("glass.how." + i), wide, Ink.TEXT));
		}

		float w = 0.0F;

		for (String row : rows) {
			w = Math.max(w, ink.width(row, Ink.TEXT));
		}

		float y = ink.height * 0.115F;
		float h = rows.size() * 11.0F + 8.0F;
		ink.push().pale(in);
		ink.glass(cx - w / 2.0F - 10.0F, y, cx + w / 2.0F + 10.0F, y + h, 4.0F, Ink.tone(DARK, 0.80F), Ink.tone(DARK, 0.80F));
		ink.edge(cx - w / 2.0F - 10.0F, y, cx + w / 2.0F + 10.0F, y + h, 4.0F, Ink.tone(Sheet.LAMP, 0.55F));

		for (int i = 0; i < rows.size(); i++) {
			ink.middle(rows.get(i), cx, y + 5.0F + i * 11.0F, Ink.tone(Sheet.WORDS, 1.0F), Ink.TEXT);
		}

		ink.pop();
	}

	/** The same in short, as long as the glass is up. */
	private static void keys(Ink ink, float cx) {
		String words = text(VoyageClient.has("tmp.m4.enough") ? "glass.keys.enough" : "glass.keys");
		float w = ink.width(words, Sheet.SMALL) / 2.0F + 6.0F;
		float y = ink.height * 0.055F;
		boolean enough = VoyageClient.has("tmp.m4.enough");
		ink.glass(cx - w, y - 3.0F, cx + w, y + 10.0F, 3.0F, Ink.tone(DARK, 0.55F), Ink.tone(DARK, 0.55F));
		ink.middle(words, cx, y, Ink.tone(enough ? 0xFFE2B0 : Sheet.WORDS, enough ? 1.0F : 0.75F), Sheet.SMALL);
	}

	/** Over the ring: what that was, and what it is good for. */
	private static void card(Ink ink, float cx, float cy, float partial) {
		Scout.Thing fresh = Glass.fresh();
		float age = Glass.freshAge() + partial;
		Scout.Thing thing = fresh;
		float in = fresh == null ? 0.0F : Mth.clamp(Math.min(age / 5.0F, (CARD - age) / 12.0F), 0.0F, 1.0F);
		boolean anew = in > 0.0F;

		if (!anew) {
			// (Looked at once more: what it was.)
			thing = Glass.known();
			in = thing != null && Glass.rest(partial) <= 0.0F ? 0.9F : 0.0F;
		}

		if (thing == null || in <= 0.0F) {
			return;
		}

		String name = text("glass.name." + thing.id());
		String kind = text(thing.way() ? "glass.way" : "glass.spot");
		String title = anew ? text("glass.found") + ": " + name : name;
		List<String> rows = ink.split(text("glass.means." + thing.id()), Math.min(340.0F, ink.width * 0.66F), Ink.TEXT);
		float w = Math.max(ink.width(title, Ink.TEXT), ink.width(kind, Sheet.SMALL));

		for (String row : rows) {
			w = Math.max(w, ink.width(row, Ink.TEXT));
		}

		float h = 24.0F + rows.size() * 10.0F;
		// (High enough to leave free what one is looking at, and the mark that has just been set on it.)
		float y = Math.max(ink.height * 0.055F + 13.0F, cy - 48.0F - h);
		ink.push().pale(in);
		ink.glass(cx - w / 2.0F - 9.0F, y, cx + w / 2.0F + 9.0F, y + h, 3.0F, Ink.tone(DARK, 0.78F), Ink.tone(DARK, 0.78F));

		if (anew) {
			ink.edge(cx - w / 2.0F - 9.0F, y, cx + w / 2.0F + 9.0F, y + h, 3.0F, Ink.tone(Sheet.GOOD, 0.8F));
		}

		ink.middle(title, cx, y + 4.0F, Ink.tone(Sheet.GOOD, 1.0F), Ink.TEXT);
		ink.middle(kind, cx, y + 13.0F, Ink.tone(Sheet.DIM, 1.0F), Sheet.SMALL);

		for (int i = 0; i < rows.size(); i++) {
			ink.middle(rows.get(i), cx, y + 22.0F + i * 10.0F, Ink.tone(Sheet.WORDS, 1.0F), Ink.TEXT);
		}

		ink.pop();
	}

	/** At the foot: how many of them are known, their names, empty places for the rest. Returns where it begins. */
	private static float list(Ink ink, float cx, float time) {
		List<String> ways = new ArrayList<>();
		List<String> spots = new ArrayList<>();

		for (Scout.Thing thing : Scout.THINGS) {
			if (VoyageClient.has(thing.flag())) {
				(thing.way() ? ways : spots).add(text("glass.name." + thing.id()));
			}
		}

		if (VoyageClient.has(Scout.SAW + "pad")) {
			spots.add(text("glass.name.pad"));
		}

		int all = 3 + Scout.WEAK;
		int found = Math.min(3, ways.size()) + Math.min(Scout.WEAK, spots.size());
		String count = text("glass.count").replace("%n", Integer.toString(found)).replace("%m", Integer.toString(all));
		float one = row(ink, 0.0F, 0.0F, "glass.ways", ways, 3, false);
		float two = row(ink, 0.0F, 0.0F, "glass.weak", spots, Scout.WEAK, false);
		boolean beside = one + two + 26.0F < ink.width * 0.80F;
		float w = Math.max(ink.width(count, Ink.TEXT) + all * 9.0F + 8.0F, beside ? one + two + 26.0F : Math.max(one, two));
		float h = beside ? 29.0F : 41.0F;
		float y = ink.height - h - 6.0F;
		ink.glass(cx - w / 2.0F - 10.0F, y, cx + w / 2.0F + 10.0F, y + h, 4.0F, Ink.tone(DARK, 0.80F), Ink.tone(DARK, 0.80F));
		float x = cx - (ink.width(count, Ink.TEXT) + all * 9.0F + 6.0F) / 2.0F;

		for (int i = 0; i < all; i++) {
			place(ink, x + 3.0F + i * 9.0F, y + 9.0F, i < found);
		}

		ink.text(count, x + all * 9.0F + 6.0F, y + 5.0F, Ink.tone(found == all ? Sheet.GOOD : Sheet.WORDS, 1.0F), Ink.TEXT);

		if (beside) {
			row(ink, cx - (one + two + 26.0F) / 2.0F, y + 18.0F, "glass.ways", ways, 3, true);
			row(ink, cx - (one + two + 26.0F) / 2.0F + one + 26.0F, y + 18.0F, "glass.weak", spots, Scout.WEAK, true);
		} else {
			row(ink, cx - one / 2.0F, y + 18.0F, "glass.ways", ways, 3, true);
			row(ink, cx - two / 2.0F, y + 30.0F, "glass.weak", spots, Scout.WEAK, true);
		}

		return y;
	}

	/** A line of it: what they are, the names of those known, an empty place for each that is not. Returns how wide it is. */
	private static float row(Ink ink, float x, float y, String title, List<String> names, int places, boolean draw) {
		String head = text(title);
		float at = x;

		if (draw) {
			ink.text(head, at, y, Ink.tone(Sheet.DIM, 1.0F), Sheet.SMALL);
		}

		at += ink.width(head, Sheet.SMALL) + 7.0F;

		for (int i = 0; i < places; i++) {
			boolean known = i < names.size();
			String name = known ? names.get(i) : text("glass.open");

			if (draw) {
				place(ink, at + 2.5F, y + 3.6F, known);
				ink.text(name, at + 7.5F, y, Ink.tone(known ? Sheet.GOOD : Sheet.DIM, known ? 1.0F : 0.8F), Sheet.SMALL);
			}

			at += 7.5F + ink.width(name, Sheet.SMALL) + 8.0F;
		}

		if (names.size() > places) {
			// (More than are needed: how many more. Their marks have their names.)
			String more = "+" + (names.size() - places);

			if (draw) {
				ink.text(more, at, y, Ink.tone(Sheet.GOOD, 1.0F), Sheet.SMALL);
			}

			at += ink.width(more, Sheet.SMALL) + 8.0F;
		}

		return at - x - 8.0F;
	}

	private static void place(Ink ink, float x, float y, boolean known) {
		if (known) {
			ink.diamond(x, y, 3.0F, Ink.tone(Sheet.GOOD, 1.0F));
		} else {
			ink.diamond(x, y, 3.0F, Ink.tone(Sheet.SALT, 0.7F));
			ink.diamond(x, y, 1.9F, Ink.tone(DARK, 1.0F));
		}
	}

	/** What is said beside one, over the list ({@code foot}: where it ends). */
	private static void voice(Ink ink, float cx, float foot, Voice voice) {
		String words = (voice.name().isEmpty() ? "" : voice.name() + ": ") + voice.words();
		List<String> rows = ink.split(words, Math.min(340.0F, ink.width * 0.66F), Ink.TEXT);
		float w = 0.0F;

		for (String row : rows) {
			w = Math.max(w, ink.width(row, Ink.TEXT));
		}

		float h = rows.size() * 10.0F + 7.0F;
		ink.push().pale(voice.in());
		ink.glass(cx - w / 2.0F - 8.0F, foot - h, cx + w / 2.0F + 8.0F, foot, 3.0F, Ink.tone(DARK, 0.78F), Ink.tone(DARK, 0.78F));

		for (int i = 0; i < rows.size(); i++) {
			ink.middle(rows.get(i), cx, foot - h + 4.0F + i * 10.0F, Ink.tone(0xE8F0EC, 1.0F), Ink.TEXT);
		}

		ink.pop();
	}
}
