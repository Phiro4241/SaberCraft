package com.phiro.sabercraft.client.voyage.quest;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageHud;
import com.phiro.sabercraft.client.voyage.ui.HudArt;
import com.phiro.sabercraft.voyage.Script;

/**
 * Phase 34: the world as a loading droid keeps it, while {@code tmp.s3.droid} holds: everything has a
 * label and a weight (an actor's name, with its state as the number in it), and what he thinks of it
 * is written below, line by line, in the words of a register: the text {@code s3.line.<n>}, n being
 * the count {@code tmp.s3.line}, its number the count {@code tmp.s3.n}.
 */
public final class DroidEye implements HudElement {
	private static final int AMBER = 0xFFC46A;
	private static final int KEPT = 3;

	private record Written(Component text, int since) {
	}

	private static final List<Written> LINES = new ArrayList<>();
	/** Where his words stood last: from the left, from above, how wide. */
	private static final List<int[]> ROWS = new ArrayList<>();
	private static int shown;

	private DroidEye() {
	}

	static void init() {
		HudElementRegistry.addFirst(SaberCraft.id("droid_eye"), new DroidEye());
	}

	/** Whether the player is in it (their own hands are not seen then). */
	public static boolean on() {
		return VoyageClient.active() && VoyageClient.has("tmp.s3.droid");
	}

	private static Component text(String key, int number) {
		return Component.translatable(Script.PREFIX + key, number);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		if (!on()) {
			LINES.clear();
			shown = 0;
			return;
		}

		Minecraft client = Minecraft.getInstance();
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		glass(graphics, width, height);
		labels(graphics, client, width, height);
		register(graphics, client.font, width, height);
	}

	/** An old lens: warm, darker at its edges, with the lines of its own picture. */
	private static void glass(GuiGraphicsExtractor graphics, int width, int height) {
		graphics.fill(0, 0, width, height, 0x14D08830);

		for (int y = VoyageClient.age() / 2 % 3; y < height; y += 3) {
			graphics.fill(0, y, width, y + 1, 0x0C000000);
		}

		for (int i = 0; i < 14; i++) {
			int dark = (14 - i) * 6 << 24;
			int in = i * 3;
			graphics.fill(in, 0, in + 3, height, dark);
			graphics.fill(width - in - 3, 0, width - in, height, dark);
			graphics.fill(0, in, width, in + 3, dark);
			graphics.fill(0, height - in - 3, width, height - in, dark);
		}

		int c = 0x70000000 | AMBER;

		for (int side = 0; side < 4; side++) {
			int x = side % 2 == 0 ? 20 : width - 21;
			int y = side < 2 ? 18 : height - 19;
			int dx = side % 2 == 0 ? 1 : -1;
			int dy = side < 2 ? 1 : -1;
			graphics.fill(Math.min(x, x + dx * 14), y, Math.max(x, x + dx * 14) + 1, y + 1, c);
			graphics.fill(x, Math.min(y, y + dy * 10), x + 1, Math.max(y, y + dy * 10) + 1, c);
		}

		Font font = Minecraft.getInstance().font;
		graphics.text(font, text("s3.unit", VoyageClient.count("tmp.s3.core")), 28, 24, 0xB0000000 | AMBER, false);
	}

	private static void labels(GuiGraphicsExtractor graphics, Minecraft client, int width, int height) {
		Vec3 eye = ActorScene.eye();
		List<ActorView> named = new ArrayList<>();
		// (Nor on what he has written.)
		List<int[]> taken = new ArrayList<>(ROWS);

		for (ActorView actor : ActorScene.actors()) {
			if (actor.def.name().startsWith("s3.tag.")) {
				named.add(actor);
			}
		}

		// (The nearest first; whoever would stand on another's label has none for now.)
		named.sort(Comparator.comparingDouble(actor -> eye.distanceToSqr(actor.x, actor.y, actor.z)));

		for (ActorView actor : named) {
			String name = actor.def.name();
			double off = new Vec3(actor.x, actor.y, actor.z).distanceTo(eye);

			if (off > 17.0) {
				continue;
			}

			Vec3 top = Vec3.atLowerCornerOf(ActorScene.origin()).add(actor.x, actor.y + actor.def.height() * actor.def.scale() + 0.22, actor.z);
			float[] at = VoyageHud.project(client, top, width, height);

			if (at == null || at[0] < 24 || at[0] > width - 24 || at[1] < 14 || at[1] > height - 60) {
				continue;
			}

			int alpha = (int) (Mth.clamp((17.0 - off) / 5.0, 0.0, 1.0) * 215.0);
			Component text = text(name, actor.state());
			int wide = client.font.width(text);
			int x = (int) at[0] - wide / 2;
			int y = (int) at[1] - 9;

			if (taken.stream().anyMatch(one -> x < one[0] + one[2] + 8 && one[0] < x + wide + 8 && Math.abs(y - one[1]) < 13)) {
				continue;
			}

			taken.add(new int[] {x, y, wide});
			graphics.fill(x - 3, y - 2, x + wide + 3, y + 9, alpha / 2 << 24 | 0x1A1208);
			graphics.fill(x - 3, y + 9, x + wide + 3, y + 10, alpha << 24 | AMBER);
			graphics.text(client.font, text, x, y, Math.max(8, alpha) << 24 | AMBER, false);
		}
	}

	/** The last lines he wrote; the newest letter by letter. */
	private static void register(GuiGraphicsExtractor graphics, Font font, int width, int height) {
		int line = VoyageClient.count("tmp.s3.line");
		int now = VoyageClient.age();

		if (line != shown) {
			shown = line;

			if (line > 0) {
				LINES.add(new Written(text("s3.line." + line % 1000, VoyageClient.count("tmp.s3.n")), now));
			}

			while (LINES.size() > KEPT) {
				LINES.removeFirst();
			}
		}

		// (Up on the left: low in the picture stand what others say and what one may do.)
		int most = Math.min(230, width / 2 - 40);
		int y = Math.max(38, (int) VoyageHud.radio() + 4);
		ROWS.clear();

		for (int i = 0; i < LINES.size(); i++) {
			Written written = LINES.get(i);
			int age = now - written.since;
			boolean newest = i == LINES.size() - 1;
			String all = written.text.getString().toUpperCase(Locale.ROOT);
			String seen = newest ? all.substring(0, Math.min(all.length(), age + 1)) : all;
			List<FormattedCharSequence> rows = font.split(Component.literal(seen), most);
			int alpha = newest ? 0xF4 : (int) (Mth.clamp(1.0F - (now - LINES.get(i + 1).since) / 100.0F, 0.0F, 1.0F) * 0x80);

			if (alpha < 8) {
				continue;
			}

			int high = rows.size() * 11;
			graphics.fill(26, y - 2, 27, y + high - 2, alpha << 24 | AMBER);

			for (int row = 0; row < rows.size(); row++) {
				int wide = font.width(rows.get(row));
				ROWS.add(new int[] {29, y + row * 11, wide});
				graphics.fill(29, y + row * 11 - 2, 29 + wide + 6, y + row * 11 + 9, alpha * 5 / 8 << 24 | 0x140E06);
				graphics.text(font, rows.get(row), 32, y + row * 11, alpha << 24 | AMBER, false);
			}

			if (newest && age < all.length() + 40 && age / 5 % 2 == 0 && !rows.isEmpty()) {
				// The place where he writes on.
				int end = 32 + font.width(rows.getLast()) + 2;
				graphics.fill(end, y + high - 11, end + 4, y + high - 4, alpha << 24 | AMBER);
			}

			y += high + 5;
		}

		if (!ROWS.isEmpty()) {
			// (What the others say keeps off it, too: below it, not above, where his number stands.)
			HudArt.taken(20.0F, 18.0F, 40.0F + ROWS.stream().mapToInt(row -> row[2]).max().orElse(0), y);
		}
	}
}
