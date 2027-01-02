package com.phiro.sabercraft.client.voyage.vehicle;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.lang.KeyNames;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageHud;
import com.phiro.sabercraft.client.voyage.ui.GameInk;
import com.phiro.sabercraft.client.voyage.ui.Ink;
import com.phiro.sabercraft.client.voyage.ui.Sheet;
import com.phiro.sabercraft.voyage.Script;
import com.phiro.sabercraft.voyage.vehicle.RideBody;

/** Phase 34: what stands on the screen while riding: how fast, the keys for a while, a race (what it is about, the count, the way), a chase. */
public final class RideHud implements HudElement {
	public static final int INK = 0x0A1018;
	private static final int GOOD = 0x8CF0A8;
	private static final int BAD = 0xF07850;
	/** How long the keys are still shown, and whether the boat's. */
	private static int keysFor;
	private static boolean keysBoat;
	/** How much higher the keys stand because somebody says something low in the picture, and whether there is no room for them just now. */
	private static float raised;
	private static float raisedBefore;
	private static float raisedTo;
	private static boolean crowded;
	private static float speedShown;
	private static double clock;
	/** How far up from the lower edge the card before a race reaches: what is said low in the picture stands over it. */
	private static float foot;

	private RideHud() {
	}

	static void init() {
		HudElementRegistry.addLast(SaberCraft.id("ride"), new RideHud());
		HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR, RideHud::walking);
		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, RideHud::walking);
		HudElementRegistry.replaceElement(VanillaHudElements.HELD_ITEM_TOOLTIP, RideHud::walking);
	}

	/** Out of the way while the player sits in something, and behind the first chapter's last card. */
	private static HudElement walking(HudElement vanilla) {
		return (graphics, delta) -> {
			if (!Seat.bare() && !com.phiro.sabercraft.client.story.StoryClient.ended()) {
				vanilla.extractRenderState(graphics, delta);
			}
		};
	}

	static void keys(boolean boat) {
		keysFor = 200;
		keysBoat = boat;
	}

	/** A text of the script with something put in for each {@code %s}. */
	public static Component words(String key, Object... with) {
		return Component.translatable(com.phiro.sabercraft.voyage.Script.PREFIX + key, with);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();

		if (client.player == null || !VoyageClient.active() || FilmPlayer.running() || client.gui.hud.isHidden() || client.gui.screen() != null) {
			return;
		}

		float partial = delta.getGameTimeDeltaPartialTick(false);
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		Font font = client.font;
		RideBody b = RideClient.body;
		float dip = RideGame.dip(partial);
		foot = 0.0F;

		if (dip > 0.01F) {
			graphics.fill(0, 0, width, height, alpha(dip));
		}

		if (card()) {
			intro(new GameInk(graphics), client.options, partial);
			return;
		}

		if (b != null) {
			// (Nobody has to know the keys of an engine that is off, nor how fast it goes.)
			if (!VoyageClient.has("tmp.boat.dead")) {
				speed(graphics, font, width, height, b, partial);
				keys(graphics, client.options, font, width, height, partial);
			}
		}

		if (RideGame.racing) {
			race(graphics, client, font, width, height, partial);
		}

		if (RideGame.chasing) {
			chase(graphics, font, width, partial);
		}

		if (RideGame.closeAge < 24) {
			float t = (RideGame.closeAge + partial) / 24.0F;
			big(graphics, font, VoyageClient.text("ride.close"), width / 2, height / 3, 1.3F + 0.2F * t, alpha(1.0F - t) | 0xFFE0A0);
		}
	}

	/** How much higher lines low in the picture have to stand just now. */
	public static float foot() {
		return Math.max(0.0F, foot - 44.0F);
	}

	/** The keys have been read already. */
	static void read() {
		keysFor = 0;
	}

	/** Whether the card stands there that tells what a race is about. */
	public static boolean card() {
		return RideGame.racing && RideGame.readyAge < 8 && RideGame.intro;
	}

	/** Whether the keys are being shown just now. */
	public static boolean telling() {
		return keysFor > 0;
	}

	/** Before the first race on a course: what it is about, how one steers, and the key that says one is ready. */
	private static void intro(GameInk ink, Options options, float partial) {
		float in = Mth.clamp((RideGame.introAge + partial - 8.0F) / 12.0F, 0.0F, 1.0F) * (RideGame.readyAge < 0 ? 1.0F : 1.0F - Mth.clamp((RideGame.readyAge + partial) / 8.0F, 0.0F, 1.0F));
		boolean tight = ink.height < 260.0F;
		float wide = Math.min(312.0F, ink.width - 12.0F);
		float x0 = ink.snap((ink.width - wide) / 2.0F);
		float x1 = x0 + wide;
		float text = wide - 24.0F;
		List<String> about = new ArrayList<>(ink.split(VoyageClient.text("race.about").getString(), text, Ink.TEXT));
		String own = "race.about." + RideGame.name;

		if (Script.has(own)) {
			about.addAll(ink.split(VoyageClient.text(own).getString(), text, Ink.TEXT));
		}

		Object[][] rows = {{options.keyUp, "ride.key.go"}, {options.keyDown, "ride.key.brake"}, {options.keyLeft, options.keyRight, "ride.key.steer"}, {options.keySprint, "ride.key.boost"},
				{options.keyJump, "ride.key.hop"}, {options.keyShift, "race.key.menu"}};
		float row = tight ? 13.0F : 14.0F;
		// (While the camera is out there the card stays low: the course is what there is to see. The keys come after it.)
		float steer = RideGame.touring() ? 0.0F : row * 3.0F + 4.0F;
		float high = 22.0F + about.size() * 10.0F + 6.0F + steer + 19.0F;
		float y1 = ink.height - (tight ? 5.0F : 14.0F);
		float y = y1 - high;
		foot = ink.height - y;
		ink.push().pale(in).move(0.0F, (1.0F - in) * 8.0F);
		ink.fill(x0, y, x1, y1, Ink.tone(0x04141A, 0.86F));
		ink.thread(x0, x1, y, Ink.tone(Sheet.LAMP, 0.75F));
		String title = "race.title." + RideGame.name;
		ink.text(VoyageClient.text(Script.has(title) ? title : "race.title").getString(), x0 + 12.0F, y + 7.0F, Ink.tone(Sheet.LAMP, 1.0F), Ink.TEXT);
		String much = RideGame.laps > 1 ? words("race.laps", RideGame.laps).getString() : "";

		if (RideGame.of > 1) {
			much += (much.isEmpty() ? "" : ", ") + (RideGame.of == 2 ? VoyageClient.text("race.rival").getString() : words("race.rivals", RideGame.of - 1).getString());
		}

		ink.right(much, x1 - 12.0F, y + 7.0F, Ink.tone(Sheet.DIM, 1.0F), Ink.TEXT);
		y += 20.0F;

		for (String line : about) {
			ink.text(line, x0 + 12.0F, y, Ink.tone(Sheet.WORDS, 1.0F), Ink.TEXT);
			y += 10.0F;
		}

		y += 6.0F;

		for (int i = 0; i < rows.length && steer > 0.0F; i++) {
			float x = x0 + 12.0F + (i % 2) * (text / 2.0F + 4.0F);
			float ry = y + (i / 2) * row;

			for (int k = 0; k < rows[i].length - 1; k++) {
				x += cap(ink, key(rows[i][k]).getString(), x, ry, text / 4.0F, false) + 3.0F;
			}

			float room = x0 + 12.0F + (i % 2 + 1) * (text / 2.0F) - x - 2.0F;
			ink.text(ink.fit(VoyageClient.text((String) rows[i][rows[i].length - 1]).getString(), room, Ink.TEXT), x + 2.0F, ry, Ink.tone(Sheet.WORDS, 0.92F), Ink.TEXT);
		}

		y += steer;
		// (Whoever has no key to jump says it with the one to use things.)
		String yes = KeyNames.of(options.keyJump.isUnbound() ? options.keyUse : options.keyJump).getString();
		String words = VoyageClient.text("race.ready").getString();
		float all = ink.width(yes, Ink.TEXT) + 8.0F + 6.0F + ink.width(words, Ink.TEXT);
		float pulse = 0.72F + 0.28F * (float) Math.sin((RideGame.introAge + partial) * 0.16);
		ink.glow(ink.width / 2.0F, y + 5.0F, all * 0.55F, Ink.tone(Sheet.LAMP, 0.10F * pulse));
		float x = ink.width / 2.0F - all / 2.0F;
		x += cap(ink, yes, x, y + 1.0F, text, true) + 6.0F;
		ink.text(words, x, y + 1.0F, Ink.tone(0xFFE2B0, pulse), Ink.TEXT);
		ink.pop();
		ink.layer();
	}

	/** A key as a small cap. Returns how wide it is. */
	private static float cap(GameInk ink, String key, float x, float y, float most, boolean warm) {
		String fits = ink.fit(key, most, Ink.TEXT);
		float w = Math.max(12.0F, ink.width(fits, Ink.TEXT) + 8.0F);
		int tone = warm ? Sheet.LAMP : Sheet.SALT;
		ink.glass(x, y - 2.0F, x + w, y + 9.0F, 2.0F, Ink.tone(tone, warm ? 0.26F : 0.16F), Ink.tone(tone, 0.07F));
		ink.edge(x, y - 2.0F, x + w, y + 9.0F, 2.0F, Ink.tone(tone, warm ? 0.9F : 0.5F));
		ink.middle(fits, x + w / 2.0F, y, Ink.tone(warm ? 0xFFE2B0 : Sheet.SALT, 1.0F), Ink.TEXT);
		return w;
	}

	public static int alpha(float a) {
		return Math.max(4, Math.min(255, Math.round(a * 255.0F))) << 24;
	}

	public static void big(GuiGraphicsExtractor graphics, Font font, Component words, int x, int y, float scale, int argb) {
		var pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(x, y);
		pose.scale(scale, scale);
		graphics.centeredText(font, words, 0, 0, argb);
		pose.popMatrix();
	}

	/** A row of small lamps that light up with the speed. */
	private static void speed(GuiGraphicsExtractor graphics, Font font, int width, int height, RideBody b, float partial) {
		double now = RideClient.ticks + partial;
		float dt = (float) Mth.clamp(now - clock, 0.0, 3.0);
		clock = now;
		speedShown += ((float) b.speed() - speedShown) * Math.min(1.0F, dt * 0.3F);
		float most = (float) b.tune().boost();
		float normal = (float) (b.tune().speed() / b.tune().boost());
		int lamps = 30;
		int x = width / 2 - lamps * 2;
		int y = height - 20;
		int lit = Math.round(Math.min(1.0F, speedShown / most) * lamps);

		for (int i = 0; i < lamps; i++) {
			float t = i / (float) (lamps - 1);
			int high = 3 + Math.round(6.0F * t * t);
			int colour = t > normal ? 0xFF7A3C : 0xE8B868;
			graphics.fill(x + i * 4 - 1, y + 7 - high, x + i * 4 + 4, y + 9, 0x500A1018);
			graphics.fill(x + i * 4, y + 8 - high, x + i * 4 + 3, y + 8, i < lit ? 0xFF000000 | colour : 0x70000000 | 0xA8B0BA);
		}

		// The number stands where the lamps end: large, with its unit under it.
		String number = Integer.toString(Math.round(speedShown * 72.0F));
		var pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(x + lamps * 4 + 8.0F, y - 5.0F);
		pose.scale(1.5F, 1.5F);
		graphics.text(font, number, 0, 0, 0xFF000000 | VoyageHud.TEXT);
		pose.popMatrix();
		graphics.text(font, "km/h", x + lamps * 4 + 11 + Math.round(font.width(number) * 1.5F), y + 1, 0xC0000000 | VoyageHud.TEXT);
	}

	/** The keys, for a while after the first time one gets on. */
	private static void keys(GuiGraphicsExtractor graphics, Options options, Font font, int width, int height, float partial) {
		if (keysFor <= 0) {
			return;
		}

		int count = keysBoat ? RideClient.lock ? 3 : 4 : RideClient.lock && !RideGame.racing ? 5 : 6;
		// (Over what is said low in the picture. Where that leaves no room under the goals, they wait until it has been said; and until large words are gone.)
		float over = VoyageHud.lowest() > 0.0F ? Math.max(0.0F, height - 46.0F - VoyageHud.lowest() + 4.0F) : 0.0F;
		crowded = VoyageHud.titled() || over > 0.0F && height - 46.0F - over - count * 14.0F - 7.0F < Math.max(12.0F, com.phiro.sabercraft.client.voyage.ui.HudArt.goalsFoot());

		if (crowded) {
			return;
		}

		raisedTo = over;
		int bottom = height - 46 - Math.round(Mth.lerp(partial, raisedBefore, raised));
		float in = Mth.clamp(Math.min((200.0F - keysFor + partial) / 12.0F, (keysFor - partial) / 20.0F), 0.0F, 1.0F);

		if (keysBoat && RideClient.lock) {
			// (Out there nobody gets off.)
			card(graphics, font, width - 12, bottom, in, new Object[] {options.keyUp, "ride.key.go"}, new Object[] {options.keyDown, "ride.key.brake"},
					new Object[] {options.keyLeft, options.keyRight, "ride.key.steer"});
		} else if (keysBoat) {
			card(graphics, font, width - 12, bottom, in, new Object[] {options.keyUp, "ride.key.go"}, new Object[] {options.keyDown, "ride.key.brake"},
					new Object[] {options.keyLeft, options.keyRight, "ride.key.steer"}, new Object[] {options.keyShift, "ride.key.off"});
		} else {
			boolean race = RideGame.racing;
			Object[][] rows = {{options.keyUp, "ride.key.go"}, {options.keyDown, "ride.key.brake"}, {options.keyLeft, options.keyRight, "ride.key.steer"}, {options.keySprint, "ride.key.boost"},
					{options.keyJump, "ride.key.hop"}, {options.keyShift, race ? "race.key.menu" : "ride.key.off"}};
			// (Where nobody gets off, nobody is told how.)
			card(graphics, font, width - 12, bottom, in, RideClient.lock && !race ? java.util.Arrays.copyOf(rows, 5) : rows);
		}
	}

	/** Rows of keys and what they do, its lower right corner at (right, bottom). */
	public static void card(GuiGraphicsExtractor graphics, Font font, int right, int bottom, float in, Object[]... rows) {
		if (in <= 0.03F) {
			return;
		}

		int keysWide = 0;
		int wordsWide = 0;

		for (Object[] row : rows) {
			int w = 0;

			for (int i = 0; i + 1 < row.length; i++) {
				w += keyWide(font, row[i]) + 3;
			}

			keysWide = Math.max(keysWide, w);
			wordsWide = Math.max(wordsWide, font.width(VoyageClient.text((String) row[row.length - 1])));
		}

		int wide = keysWide + 6 + wordsWide;
		int x = right - wide + Math.round((1.0F - in) * 14.0F);
		int y = bottom - rows.length * 14;
		int a = Math.round(in * 255.0F);
		graphics.fill(x - 7, y - 5, x + wide + 6, bottom + 1, a / 2 << 24 | INK);
		graphics.fill(x + wide + 6, y - 5, x + wide + 7, bottom + 1, a << 24 | VoyageHud.LAMP);
		com.phiro.sabercraft.client.voyage.ui.HudArt.taken(x - 7, y - 5, x + wide + 7, bottom + 1);

		for (Object[] row : rows) {
			int kx = x + keysWide;

			for (int i = row.length - 2; i >= 0; i--) {
				int w = keyWide(font, row[i]);
				kx -= w;
				graphics.outline(kx, y - 1, w, 11, a << 24 | VoyageHud.LAMP);
				graphics.text(font, key(row[i]), kx + 4, y + 1, a << 24 | VoyageHud.LAMP);
				kx -= 3;
			}

			graphics.text(font, VoyageClient.text((String) row[row.length - 1]), x + keysWide + 6, y + 1, a << 24 | VoyageHud.TEXT);
			y += 14;
		}
	}

	private static Component key(Object key) {
		return key instanceof net.minecraft.client.KeyMapping mapping ? KeyNames.of(mapping) : VoyageClient.text((String) key);
	}

	private static int keyWide(Font font, Object key) {
		return font.width(key(key)) + 7;
	}

	static void tick() {
		if (keysFor > 0 && RideClient.since > 30 && !RideClient.hold && !FilmPlayer.running() && !crowded) {
			keysFor--;
		}

		if (RideClient.body == null) {
			keysFor = 0;
		}

		if (keysFor <= 0) {
			crowded = false;
			raisedTo = 0.0F;
		}

		raisedBefore = raised;
		// (Up at once, down again gently.)
		raised = raisedTo > raised ? raisedTo : Math.max(raisedTo, raised - 4.0F);
	}

	public static String time(int ticks) {
		int hundredths = Math.max(0, ticks) * 5;
		return hundredths / 6000 + ":" + String.format("%02d", hundredths / 100 % 60) + comma() + hundredths / 10 % 10;
	}

	private static String comma() {
		return Minecraft.getInstance().getLanguageManager().getSelected().startsWith("de") ? "," : ".";
	}

	private static void race(GuiGraphicsExtractor graphics, Minecraft client, Font font, int width, int height, float partial) {
		int middle = width / 2;

		// The count: three lamps, dark at first, then all of them green.
		boolean waiting = RideGame.counting();

		if (waiting || RideGame.count == 0 && RideGame.countAge < 24) {
			float t = RideGame.countAge + partial;
			int y = height / 4;
			boolean go = RideGame.count == 0;
			float fade = go ? Mth.clamp((24.0F - t) / 10.0F, 0.0F, 1.0F) : 1.0F - RideGame.dip(partial);

			for (int i = 0; i < 3; i++) {
				boolean on = go || RideGame.count > 0 && i < 4 - RideGame.count;
				int colour = go ? GOOD : 0xFF9A40;
				int cx = middle + (i - 1) * 30;
				disc(graphics, cx, y, 11, alpha(0.75F * fade) | INK);
				disc(graphics, cx, y, 8, on ? alpha(fade) | colour : alpha(0.6F * fade) | 0x3A424C);

				if (on) {
					float flash = i == 3 - RideGame.count || go ? Math.max(0.0F, 1.0F - t / 8.0F) : 0.0F;
					disc(graphics, cx, y, 8 + Math.round(5.0F * flash), alpha(0.6F * flash * fade) | 0xFFF4D8);
				}
			}

			if (go) {
				big(graphics, font, VoyageClient.text("race.go"), middle, y + 20, 2.0F + 0.02F * t, alpha(fade) | 0xF4EFE4);
			} else {
				String title = "race.title." + RideGame.name;

				if (Script.has(title) && fade > 0.05F) {
					graphics.centeredText(font, VoyageClient.text(title), middle, y - 26, alpha(fade) | VoyageHud.LAMP);
				}

				if (RideGame.earlyAge < 40) {
					told(graphics, font, "race.early", middle, y + 20, Mth.clamp((40.0F - RideGame.earlyAge - partial) / 10.0F, 0.0F, 1.0F));
				}
			}
		}

		if (RideGame.time < 0) {
			return;
		}

		// The board at the top: place, time, gates.
		boolean over = RideGame.finishAge >= 0;
		int half = 100;
		graphics.fillGradient(middle - half, 0, middle + half, 25, 0xA0000000 | INK, 0x300A1018);
		graphics.fill(middle - half, 25, middle + half, 26, 0x90000000 | VoyageHud.LAMP);
		String time = time(RideGame.time);
		var pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(middle, 4.0F);
		pose.scale(1.5F, 1.5F);
		graphics.centeredText(font, time, 0, 0, 0xFF000000 | (over && RideGame.finishBest ? GOOD : VoyageHud.TEXT));
		pose.popMatrix();
		int gates = Math.max(1, RideGame.GATES.size() - 1);

		if (RideGame.of > 1) {
			graphics.text(font, words("race.place", RideGame.place, RideGame.of), middle - half + 6, 7, 0xFF000000 | (RideGame.place == 1 ? GOOD : VoyageHud.LAMP));
		}

		String count = RideGame.laps > 1 ? words("race.lap", RideGame.lap(), RideGame.laps).getString() : Math.min(gates, RideGame.gate - 1) + "/" + gates;
		graphics.text(font, count, middle + half - 6 - font.width(count), 7, 0xFF000000 | VoyageHud.DIM);
		int done = Math.round((half * 2 - 12) * (RideGame.gate - 1) / (float) gates);
		graphics.fill(middle - half + 6, 21, middle + half - 6, 22, 0x60FFFFFF);
		graphics.fill(middle - half + 6, 20, middle - half + 6 + done, 23, 0xFF000000 | VoyageHud.LAMP);

		for (int i = 1; i < RideGame.laps; i++) {
			int x = middle - half + 6 + Math.round((half * 2 - 12) * i / (float) RideGame.laps);
			graphics.fill(x, 19, x + 1, 24, 0xC0000000 | VoyageHud.TEXT);
		}

		if (RideGame.splitKnown && RideGame.gateAge < 50 && !over) {
			float a = Mth.clamp((50.0F - RideGame.gateAge - partial) / 14.0F, 0.0F, 1.0F);
			boolean ahead = RideGame.split >= 0;
			String words = (ahead ? "\u2212" : "+") + Math.abs(RideGame.split) / 20 + comma() + Math.abs(RideGame.split) % 20 / 2;
			graphics.text(font, words, middle + half - 6 - font.width(words), 30, alpha(a) | (ahead ? GOOD : BAD));
		}

		if (!over) {
			if (RideGame.countAge > 24) {
				way(graphics, client, font, width, height, partial);
				bend(graphics, font, middle, partial);
			}

			int y = height / 3 + 14;
			float pulse = 0.75F + 0.25F * (float) Math.sin((RideClient.ticks + partial) * 0.35);

			// (One thing at a time: what matters most.)
			if (RideGame.missedAge < 60) {
				told(graphics, font, "race.missed", middle, y, pulse);
			} else if (RideGame.astrayAge < 60) {
				told(graphics, font, "race.astray", middle, y, pulse);
			} else if (RideGame.wrongAge < 24) {
				told(graphics, font, "race.wrong", middle, y, pulse);
			}
		} else {
			float t = RideGame.finishAge + partial;
			float a = Mth.clamp(t / 6.0F, 0.0F, 1.0F);
			boolean won = RideGame.place == 1;
			big(graphics, font, words(RideGame.of > 1 ? won ? "race.won" : "race.finished" : "race.home", RideGame.place), middle, height / 4, 2.4F - 0.4F * a, alpha(a) | (won ? 0xF4EFE4 : 0xC8D0DA));

			if (RideGame.finishBest) {
				graphics.centeredText(font, VoyageClient.text("race.best"), middle, height / 4 + 26, alpha(a) | GOOD);
			}
		}
	}

	/** A word of warning in the middle, on a dark strip, so that it can be read before any ground. */
	private static void told(GuiGraphicsExtractor graphics, Font font, String key, int middle, int y, float strong) {
		var rows = font.split(VoyageClient.text(key), Math.min(320, graphics.guiWidth() - 40));
		int wide = 0;

		for (var row : rows) {
			wide = Math.max(wide, font.width(row));
		}

		graphics.fill(middle - wide / 2 - 8, y - 4, middle + wide / 2 + 8, y + rows.size() * 10 + 3, alpha(0.62F * strong) | INK);

		for (var row : rows) {
			graphics.text(font, row, middle - font.width(row) / 2, y, alpha(strong) | 0xFFA070);
			y += 10;
		}
	}

	/** The next gate: how far it is, over its arc; and at the edge which way it is, when it is out of sight. */
	private static void way(GuiGraphicsExtractor graphics, Minecraft client, Font font, int width, int height, float partial) {
		if (RideGame.gate >= RideGame.GATES.size() || RideClient.body == null) {
			return;
		}

		Vec3 at = RideGame.GATES.get(RideGame.gate).at().add(0.0, 6.4, 0.0).add(Vec3.atLowerCornerOf(ActorScene.origin()));
		float[] on = VoyageHud.project(client, at, width, height);
		double far = RideGame.toGate(RideClient.body.pos(partial));
		String metres = Math.round(far) + " m";

		if (on != null && on[0] > 20 && on[0] < width - 20 && on[1] > -40 && on[1] < height - 20) {
			int x = Mth.clamp(Math.round(on[0]), 24, width - 24);
			int y = Math.max(46, Math.round(on[1]) - 12);

			// (Not among the words of a radio call: its arc is seen anyway.)
			if (far > 9.0 && !(VoyageHud.calling() && x < 165 && y < 100)) {
				float strong = Mth.clamp((float) (far - 9.0) / 8.0F, 0.0F, 1.0F);
				int half = font.width(metres) / 2;
				graphics.fill(x - half - 4, y - 2, x + half + 4, y + 9, alpha(0.45F * strong) | INK);
				graphics.text(font, metres, x - half, y, alpha(strong) | 0xFFD8A0);

				for (int i = 0; i < 4; i++) {
					graphics.fill(x - 3 + i, y + 10 + i, x + 4 - i, y + 11 + i, alpha(strong) | 0xFFB458);
				}
			}

			return;
		}

		float turn = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-(at.x - client.player.getX()), at.z - client.player.getZ())) - client.player.getYRot());
		boolean right = turn > 0.0F;
		int x = right ? width - 26 : 26;
		int y = height / 2 - 8;
		float pulse = 0.6F + 0.4F * (float) Math.sin((RideClient.ticks + partial) * 0.4);
		chevrons(graphics, x, y, right, 2, pulse, 0xFFB458);
		graphics.text(font, metres, right ? width - 14 - font.width(metres) : 14, y + 22, alpha(0.9F) | 0xFFD8A0);
	}

	/** So many arrow heads that point to one side. */
	private static void chevrons(GuiGraphicsExtractor graphics, int x, int y, boolean right, int many, float strong, int rgb) {
		for (int k = 0; k < many; k++) {
			for (int i = 0; i < 9; i++) {
				int off = (right ? 1 : -1) * (Math.min(i, 8 - i) + k * 7);
				graphics.fill(x + off, y + i * 2, x + off + 3, y + i * 2 + 2, alpha(strong * (k == 0 ? 1.0F : 0.75F)) | rgb);
			}
		}
	}

	/** The next bend, under the board: which way it goes, how sharp it is, how far off. */
	private static void bend(GuiGraphicsExtractor graphics, Font font, int middle, float partial) {
		float sharp = Math.abs(RideGame.bend);

		if (sharp < RideGame.BEND || RideGame.line == null || RideGame.missedAge < 60) {
			return;
		}

		boolean right = RideGame.bend > 0.0F;
		double far = Math.max(0.0, RideGame.line.metres(RideGame.bendAt - RideGame.along));
		int many = sharp > 42.0F ? 3 : sharp > 33.0F ? 2 : 1;
		float in = Mth.clamp((float) (66.0 - far) / 10.0F, 0.0F, 1.0F);
		String metres = far > 6.0 ? Math.round(far / 5.0) * 5 + " m" : "";
		int tone = many == 3 ? 0xFF8A50 : 0xFFC878;
		int words = metres.isEmpty() ? 0 : font.width(metres) + 6;
		int wide = many * 7 + words;
		int left = middle - wide / 2;
		int y = 33;
		graphics.fill(left - 6, y - 3, left + wide + 6, y + 21, alpha(0.45F * in) | INK);
		// (On the side it goes to.)
		chevrons(graphics, right ? left + words : left + many * 7 - 3, y, right, many, in, tone);

		if (words > 0) {
			graphics.text(font, metres, right ? left : left + wide - words + 6, y + 5, alpha(0.9F * in) | VoyageHud.TEXT);
		}
	}

	/** How far ahead they are: a lamp on a line, red where one loses them. */
	private static void chase(GuiGraphicsExtractor graphics, Font font, int width, float partial) {
		int half = 80;
		// (In a small window what is to be done reaches up to it: then it stands beside that.)
		int middle = Math.max(half + 12, Math.min(width / 2, Math.round(width * com.phiro.sabercraft.client.voyage.ui.HudArt.goalsFrom()) - half - 10));
		int y = 13;
		float share = Mth.clamp(RideGame.gapShown / Math.max(1.0F, RideGame.limit), 0.0F, 1.0F);
		boolean danger = share > 0.72F;
		float pulse = danger ? 0.6F + 0.4F * (float) Math.sin((RideClient.ticks + partial) * 0.5) : 1.0F;
		graphics.fillGradient(middle - half - 10, 0, middle + half + 10, y + 16, 0xA0000000 | INK, 0x200A1018);
		graphics.fill(middle - half, y, middle + half, y + 3, 0x70FFFFFF & 0x708A94A0);
		int red = middle - half + Math.round(half * 2 * 0.72F);
		graphics.fill(red, y, middle + half, y + 3, 0x90000000 | BAD);
		int at = middle - half + Math.round(half * 2 * share);
		graphics.fill(middle - half, y, at, y + 3, alpha(pulse) | (danger ? BAD : VoyageHud.LAMP));
		disc(graphics, middle - half, y + 1, 4, 0xFF000000 | GOOD);
		disc(graphics, at, y + 1, 5, alpha(pulse) | (danger ? BAD : 0xFFE0A0));
		String far = Math.round(RideGame.gapShown) + " m";
		graphics.text(font, far, Mth.clamp(at - font.width(far) / 2, middle - half, middle + half - font.width(far)), y + 7, 0xFF000000 | VoyageHud.TEXT);
	}

	public static void disc(GuiGraphicsExtractor graphics, int x, int y, int r, int argb) {
		for (int dy = -r; dy <= r; dy++) {
			int w = (int) Math.round(Math.sqrt((r + 0.3) * (r + 0.3) - dy * dy));
			graphics.fill(x - w, y + dy, x + w + 1, y + dy + 1, argb);
		}
	}
}
