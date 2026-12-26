package com.phiro.sabercraft.client.voyage.vehicle;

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
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageHud;
import com.phiro.sabercraft.voyage.vehicle.RideBody;

/** Phase 34: what stands on the screen while riding: how fast, the keys for a while, a race, a chase. */
public final class RideHud implements HudElement {
	public static final int INK = 0x0A1018;
	private static final int GOOD = 0x8CF0A8;
	private static final int BAD = 0xF07850;
	/** How long the keys are still shown, and whether the boat's. */
	private static int keysFor;
	private static boolean keysBoat;
	private static float speedShown;
	private static double clock;

	private RideHud() {
	}

	static void init() {
		HudElementRegistry.addLast(SaberCraft.id("ride"), new RideHud());
		HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR, RideHud::walking);
		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, RideHud::walking);
		HudElementRegistry.replaceElement(VanillaHudElements.HELD_ITEM_TOOLTIP, RideHud::walking);
	}

	/** Out of the way while the player sits in something. */
	private static HudElement walking(HudElement vanilla) {
		return (graphics, delta) -> {
			if (!Seat.bare()) {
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

		float in = Mth.clamp(Math.min((200.0F - keysFor + partial) / 12.0F, (keysFor - partial) / 20.0F), 0.0F, 1.0F);

		if (keysBoat && RideClient.lock) {
			// (Out there nobody gets off.)
			card(graphics, font, width - 12, height - 46, in, new Object[] {options.keyUp, "ride.key.go"}, new Object[] {options.keyDown, "ride.key.brake"},
					new Object[] {options.keyLeft, options.keyRight, "ride.key.steer"});
		} else if (keysBoat) {
			card(graphics, font, width - 12, height - 46, in, new Object[] {options.keyUp, "ride.key.go"}, new Object[] {options.keyDown, "ride.key.brake"},
					new Object[] {options.keyLeft, options.keyRight, "ride.key.steer"}, new Object[] {options.keyShift, "ride.key.off"});
		} else {
			card(graphics, font, width - 12, height - 46, in, new Object[] {options.keyUp, "ride.key.go"}, new Object[] {options.keyDown, "ride.key.brake"},
					new Object[] {options.keyLeft, options.keyRight, "ride.key.steer"}, new Object[] {options.keySprint, "ride.key.boost"}, new Object[] {options.keyJump, "ride.key.hop"},
					new Object[] {options.keyShift, "ride.key.off"});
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
		return key instanceof net.minecraft.client.KeyMapping mapping ? mapping.getTranslatedKeyMessage() : VoyageClient.text((String) key);
	}

	private static int keyWide(Font font, Object key) {
		return font.width(key(key)) + 7;
	}

	static void tick() {
		if (keysFor > 0 && RideClient.since > 30 && !RideClient.hold && !FilmPlayer.running()) {
			keysFor--;
		}

		if (RideClient.body == null) {
			keysFor = 0;
		}
	}

	static String time(int ticks) {
		int hundredths = Math.max(0, ticks) * 5;
		return hundredths / 6000 + ":" + String.format("%02d", hundredths / 100 % 60) + comma() + hundredths / 10 % 10;
	}

	private static String comma() {
		return Minecraft.getInstance().getLanguageManager().getSelected().startsWith("de") ? "," : ".";
	}

	private static void race(GuiGraphicsExtractor graphics, Minecraft client, Font font, int width, int height, float partial) {
		int middle = width / 2;

		// The count: three lamps, then all of them green.
		if (RideGame.count >= 0 && RideGame.countAge < (RideGame.count == 0 ? 24 : 40)) {
			float t = RideGame.countAge + partial;
			int y = height / 4;

			for (int i = 0; i < 3; i++) {
				boolean on = RideGame.count == 0 || i < 4 - RideGame.count;
				int colour = RideGame.count == 0 ? GOOD : 0xFF9A40;
				float fade = RideGame.count == 0 ? Mth.clamp((24.0F - t) / 10.0F, 0.0F, 1.0F) : 1.0F;
				int cx = middle + (i - 1) * 30;
				disc(graphics, cx, y, 11, alpha(0.75F * fade) | INK);
				disc(graphics, cx, y, 8, on ? alpha(fade) | colour : alpha(0.6F * fade) | 0x3A424C);

				if (on) {
					float flash = i == 3 - RideGame.count || RideGame.count == 0 ? Math.max(0.0F, 1.0F - t / 8.0F) : 0.0F;
					disc(graphics, cx, y, 8 + Math.round(5.0F * flash), alpha(0.6F * flash * fade) | 0xFFF4D8);
				}
			}

			if (RideGame.count == 0) {
				big(graphics, font, VoyageClient.text("race.go"), middle, y + 20, 2.0F + 0.02F * t, alpha(Mth.clamp((24.0F - t) / 10.0F, 0.0F, 1.0F)) | 0xF4EFE4);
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
			graphics.centeredText(font, words, middle, 30, alpha(a) | (ahead ? GOOD : BAD));
		}

		if (!over) {
			way(graphics, client, width, height, partial);

			if (RideGame.missedAge < 90) {
				float pulse = 0.65F + 0.35F * (float) Math.sin((RideGame.missedAge + partial) * 0.35);
				graphics.centeredText(font, VoyageClient.text("race.missed"), middle, height / 3 + 14, alpha(pulse) | BAD);
			}

			float up = RideClient.givingUp();

			if (up > 0.1F) {
				graphics.centeredText(font, VoyageClient.text("race.giveup"), middle, height / 2 + 30, 0xFF000000 | VoyageHud.TEXT);
				graphics.fill(middle - 40, height / 2 + 42, middle + 40, height / 2 + 44, 0x80000000);
				graphics.fill(middle - 40, height / 2 + 42, middle - 40 + Math.round(80.0F * up), height / 2 + 44, 0xFF000000 | VoyageHud.LAMP);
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

	/** Shows which way the next gate is when it is out of sight. */
	private static void way(GuiGraphicsExtractor graphics, Minecraft client, int width, int height, float partial) {
		if (RideGame.gate >= RideGame.GATES.size()) {
			return;
		}

		Vec3 at = RideGame.GATES.get(RideGame.gate).at().add(0.0, 4.4, 0.0).add(Vec3.atLowerCornerOf(ActorScene.origin()));
		float[] on = VoyageHud.project(client, at, width, height);

		if (on != null && on[0] > 20 && on[0] < width - 20 && on[1] > 10 && on[1] < height - 20) {
			return;
		}

		float turn = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-(at.x - client.player.getX()), at.z - client.player.getZ())) - client.player.getYRot());
		boolean right = turn > 0.0F;
		int x = right ? width - 26 : 26;
		int y = height / 2 - 8;
		float pulse = 0.6F + 0.4F * (float) Math.sin((RideClient.ticks + partial) * 0.4);

		for (int k = 0; k < 2; k++) {
			for (int i = 0; i < 9; i++) {
				int off = (right ? 1 : -1) * (Math.min(i, 8 - i) + k * 7);
				graphics.fill(x + off, y + i * 2, x + off + 3, y + i * 2 + 2, alpha(pulse * (k == 0 ? 1.0F : 0.6F)) | 0xFFB458);
			}
		}
	}

	/** How far ahead they are: a lamp on a line, red where one loses them. */
	private static void chase(GuiGraphicsExtractor graphics, Font font, int width, float partial) {
		int half = 80;
		int middle = width / 2;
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
