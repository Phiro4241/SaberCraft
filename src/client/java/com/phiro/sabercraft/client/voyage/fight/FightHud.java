package com.phiro.sabercraft.client.voyage.fight;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.lang.KeyNames;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageHud;
import com.phiro.sabercraft.network.VoyageActorsPayload;
import com.phiro.sabercraft.voyage.Actor;

/**
 * Phase 34: what of a fight stands on the screen: the eye and whom it belongs to while one hides,
 * where a hurt came from, the Focus and the bacta beside the hotbar, the strength of wounded
 * enemies over their heads, and a boss's name and strength at the top. Nothing that is full, calm
 * or over.
 */
public final class FightHud implements HudElement {
	private static final int[] MIND = {0xFFF2E6B8, 0xFFF0B050, 0xFFE8503C};

	/** The boss's strength as shown (it runs after the real one), what it lost just now, how it came in. */
	private static float bossHealth = 1.0F;
	private static float bossGhost = 1.0F;
	private static float bossIn;
	private static CompoundTag boss = new CompoundTag();
	private static float focusShown;
	private static int calm = 1000;

	private FightHud() {
	}

	static void init() {
		HudElementRegistry.addLast(SaberCraft.id("voyage_fight"), new FightHud());
	}

	static void tick(Minecraft client) {
		CompoundTag told = FightClient.told;
		CompoundTag now = told.getCompoundOrEmpty("boss");
		boolean there = !now.isEmpty();

		if (there) {
			if (!now.getStringOr("name", "").equals(boss.getStringOr("name", ""))) {
				bossHealth = 1.0F;
				bossGhost = 1.0F;
				bossIn = 0.0F;
			}

			boss = now;
			float health = now.getIntOr("health", 1000) / 1000.0F;
			bossHealth += (health - bossHealth) * 0.5F;
			bossGhost = health > bossGhost ? health : bossGhost + (health - bossGhost) * 0.07F;
		}

		bossIn = Mth.clamp(bossIn + (there ? 0.05F : -0.05F), 0.0F, 1.0F);
		focusShown += (told.getIntOr("focus", 100) / 100.0F - focusShown) * 0.3F;
		calm = told.getBooleanOr("fight", false) || told.getBooleanOr("hunted", false) || client.player.getHealth() < client.player.getMaxHealth() ? 0 : calm + 1;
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
		ForceScene.hud(graphics, client, client.font, width, height, partial);
		edges(graphics, width, height, partial);
		hurtFrom(graphics, client, width, height, partial);
		wounded(graphics, client, width, height, partial);
		mates(graphics, client, width, height, partial);
		minds(graphics, client, width, height, partial);
		hit(graphics, width, height, partial);
		beside(graphics, client, width, height, partial);
		healing(graphics, client.font, width, height);
		boss(graphics, client.font, width, partial);
	}

	// --- Over the whole view ----------------------------------------------------------------------------------

	private static void edges(GuiGraphicsExtractor graphics, int width, int height, float partial) {
		int flash = FightFx.flashNow(partial);

		if (flash != 0) {
			graphics.fill(0, 0, width, height, flash);
		}

		float hurt = FightFx.hurtAge + partial;

		if (hurt < 14.0F) {
			int alpha = Math.round((1.0F - hurt / 14.0F) * Math.min(150.0F, 60.0F + FightFx.hurtMuch * 16.0F));
			int edge = alpha << 24 | 0xC01008;
			graphics.fillGradient(0, 0, width, height / 5, edge, 0x00C01008);
			graphics.fillGradient(0, height - height / 5, width, height, 0x00C01008, edge);
		}

		if (FightClient.told.getIntOr("focused", 0) > 0) {
			float in = Math.min(1.0F, (FightFx.focusAge + partial) / 6.0F);
			int edge = Math.round(in * 90.0F) << 24 | 0x3A6CC8;
			graphics.fillGradient(0, 0, width, height / 4, edge, 0x003A6CC8);
			graphics.fillGradient(0, height - height / 4, width, height, 0x003A6CC8, edge);
			graphics.fill(0, 0, width, height, Math.round(in * 26.0F) << 24 | 0x203A70);
		}
	}

	/** An arc round the crosshair, its middle at that angle (0 ahead, 90 to the right), filled from the middle. */
	public static void arc(GuiGraphicsExtractor graphics, int cx, int cy, float radius, float angle, float span, float fill, int argb, int empty) {
		int steps = Math.max(6, Math.round(span * radius * 0.012F * 1.6F));

		for (int i = 0; i <= steps; i++) {
			float t = i / (float) steps;
			float a = (angle - span / 2.0F + span * t) * Mth.DEG_TO_RAD;
			int x = Math.round(cx + Mth.sin(a) * radius);
			int y = Math.round(cy - Mth.cos(a) * radius);
			int colour = Math.abs(t - 0.5F) * 2.0F <= fill ? argb : empty;

			if (colour >>> 24 > 4) {
				graphics.fill(x - 1, y - 1, x + 1, y + 1, colour);
			}
		}
	}

	private static float angle(Minecraft client, Vec3 world, float partial) {
		Vec3 to = world.subtract(client.player.getEyePosition(partial));
		return Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-to.x, to.z)) - client.player.getViewYRot(partial));
	}

	private static void hurtFrom(GuiGraphicsExtractor graphics, Minecraft client, int width, int height, float partial) {
		for (int i = 0; i < FightFx.FROM.length; i++) {
			Vec3 from = FightFx.FROM[i];
			float age = FightFx.FROM_AGE[i] + partial;

			if (from == null || age > 26.0F || from.distanceToSqr(client.player.getEyePosition(partial)) < 0.05) {
				continue;
			}

			int alpha = Math.round((1.0F - age / 26.0F) * 220.0F);
			float angle = angle(client, from, partial);

			for (int r = 0; r < 3; r++) {
				arc(graphics, width / 2, height / 2, 36.0F + r * 2.0F, angle, 40.0F - r * 6.0F, 1.0F, alpha << 24 | 0xE0281C, 0);
			}
		}
	}

	/** A stroke that counted: four short lines at the crosshair. */
	private static void hit(GuiGraphicsExtractor graphics, int width, int height, float partial) {
		float age = FightFx.hitAge + partial;

		if (age > 6.0F) {
			return;
		}

		int alpha = Math.round((1.0F - age / 6.0F) * 230.0F);
		int colour = alpha << 24 | (FightFx.hitHeavy ? 0xFFE8B0 : 0xF0F0F0);
		int cx = width / 2;
		int cy = height / 2;
		int from = FightFx.hitHeavy ? 5 : 4;

		for (int i = 0; i < (FightFx.hitHeavy ? 4 : 3); i++) {
			int o = from + i;
			graphics.fill(cx - o - 1, cy - o - 1, cx - o, cy - o, colour);
			graphics.fill(cx + o, cy - o - 1, cx + o + 1, cy - o, colour);
			graphics.fill(cx - o - 1, cy + o, cx - o, cy + o + 1, colour);
			graphics.fill(cx + o, cy + o, cx + o + 1, cy + o + 1, colour);
		}
	}

	// --- Being seen -----------------------------------------------------------------------------------------------

	/** The eye under the crosshair opens as they notice; a thin arc shows where each of them is. */
	private static void minds(GuiGraphicsExtractor graphics, Minecraft client, int width, int height, float partial) {
		if (FightClient.told.getBooleanOr("hunted", false) || FightClient.MINDS.isEmpty() && FightClient.seen < 0.03F) {
			return;
		}

		int cx = width / 2;
		int cy = height / 2;
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());

		for (var entry : FightClient.MINDS.entrySet()) {
			ActorView actor = ActorScene.actor(entry.getKey());

			if (actor == null || actor.pose == Actor.Pose.DOWN) {
				continue;
			}

			int mind = entry.getValue();
			arc(graphics, cx, cy, 22.0F, angle(client, corner.add(actor.x, actor.y, actor.z), partial), 34.0F, mind / 100.0F, colour(mind), 0x38FFFFFF);
		}

		eye(graphics, cx, cy + 32, FightClient.seen, colour(Math.round(FightClient.seen * 100.0F)));
	}

	/** An almond that opens the more they have seen (0 to 1). */
	public static void eye(GuiGraphicsExtractor graphics, int cx, int y, float seen, int colour) {
		int open = Math.round(1.0F + seen * 3.0F);

		for (int x = -6; x <= 6; x++) {
			int h = Math.round(open * (1.0F - x * x / 40.0F));
			graphics.fill(cx + x, y - h, cx + x + 1, y - h + 1, colour);
			graphics.fill(cx + x, y + h, cx + x + 1, y + h + 1, colour);
		}

		if (seen > 0.2F) {
			graphics.fill(cx - 1, y - Math.min(2, open - 1), cx + 2, y + Math.min(2, open - 1) + 1, colour);
		}
	}

	/** The colour of what somebody has noticed by now (0 to 100). */
	public static int colour(int mind) {
		return mind < 45 ? MIND[0] : mind < 85 ? MIND[1] : MIND[2];
	}

	/** Small bars over enemies who are hurt. */
	private static void wounded(GuiGraphicsExtractor graphics, Minecraft client, int width, int height, float partial) {
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		int bossId = boss.getIntOr("id", 0);

		for (ActorView actor : ActorScene.actors()) {
			if (!actor.flag(VoyageActorsPayload.HURT) || !actor.flag(VoyageActorsPayload.ENEMY) && !actor.flag(VoyageActorsPayload.WILD) || actor.pose == Actor.Pose.DOWN
					|| actor.distance > 26.0 || actor.id == bossId) {
				continue;
			}

			float[] on = VoyageHud.project(client, corner.add(actor.x, actor.y + actor.def.height() * actor.def.scale() + 0.28, actor.z), width, height);

			if (on == null) {
				continue;
			}

			int wide = actor.distance < 9.0 ? 24 : 16;
			int x = Math.round(on[0]) - wide / 2;
			int y = Math.round(on[1]);
			int alpha = Math.round(Mth.clamp((float) (26.0 - actor.distance) / 8.0F, 0.0F, 1.0F) * 220.0F);

			if (alpha > 8) {
				graphics.fill(x - 1, y - 1, x + wide + 1, y + 2, alpha / 2 << 24 | 0x0A1018);
				graphics.fill(x, y, x + Math.max(1, Math.round(wide * actor.health())), y + 1, alpha << 24 | 0xE86A50);
			}
		}
	}

	/** Those who go with the player: hurt, at work, or on their knees (then one finds them wherever one looks). */
	private static void mates(GuiGraphicsExtractor graphics, Minecraft client, int width, int height, float partial) {
		ListTag mates = FightClient.told.getListOrEmpty("mates");
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());

		for (int i = 0; i < mates.size(); i++) {
			CompoundTag mate = mates.getCompoundOrEmpty(i);
			ActorView actor = ActorScene.actor(mate.getIntOr("id", 0));

			if (actor == null) {
				continue;
			}

			Vec3 at = corner.add(actor.x, actor.y + actor.def.height() * actor.def.scale() + 0.3, actor.z);
			float[] on = VoyageHud.project(client, at, width, height);
			boolean seen = on != null && on[0] > 20 && on[0] < width - 20 && on[1] > 20 && on[1] < height - 50;
			int down = mate.getIntOr("down", 0);

			if (down > 0) {
				float x = seen ? on[0] : width / 2.0F + Mth.clamp(angle(client, at, partial) / 60.0F, -1.0F, 1.0F) * (width / 2.0F - 26.0F);
				float y = seen ? on[1] - 6.0F : height / 2.0F + 14.0F;
				int beat = Math.round(170.0F + 85.0F * Mth.sin((FightClient.age + partial) * 0.3F));
				int cx = Math.round(x);
				int cy = Math.round(y);
				// A hand's breadth of red that runs out, and whose it is.
				graphics.fill(cx - 13, cy - 1, cx + 13, cy + 2, 0xA00A1018);
				graphics.fill(cx - 12, cy, cx - 12 + 24 * down / 100, cy + 1, beat << 24 | 0xFF6A50);

				if (!seen || actor.distance > 9.0) {
					graphics.centeredText(client.font, VoyageClient.text(actor.def.name()), cx, cy - 11, beat << 24 | 0xFFC8B8);
				}
			} else if (seen && actor.distance < 24.0) {
				int work = mate.getIntOr("work", 0);
				int share = work > 0 ? work : mate.getIntOr("health", 100);
				int x = Math.round(on[0]) - 10;
				int y = Math.round(on[1]);
				graphics.fill(x - 1, y - 1, x + 21, y + 2, 0x700A1018);
				graphics.fill(x, y, x + Math.max(1, 20 * share / 100), y + 1, 0xC0000000 | (work > 0 ? VoyageHud.LAMP : 0x7CC48A));
			}
		}
	}

	// --- Beside the hotbar --------------------------------------------------------------------------------------------

	/** The Focus and the bacta, at the left of the hotbar, only while they matter. */
	private static void beside(GuiGraphicsExtractor graphics, Minecraft client, int width, int height, float partial) {
		float in = Mth.clamp((90.0F - calm) / 20.0F, 0.0F, 1.0F);

		if (in <= 0.02F) {
			return;
		}

		Font font = client.font;
		int alpha = Math.round(in * 255.0F);
		int right = width / 2 - 98;
		int y = height - 13;
		int most = VoyageClient.has("up.focus2") ? 2 : 1;
		boolean on = FightClient.told.getIntOr("focused", 0) > 0;
		Component key = KeyNames.of(FightClient.focusKey());

		focus(graphics, font, right, y, alpha, focusShown, most, on, key);
		int bacta = VoyageClient.count("bacta");
		int all = Math.max(bacta, FightClient.told.getIntOr("bacta_most", 1));

		if (all > 1 || bacta > 0 || VoyageClient.count("bacta.max") > 0) {
			y -= 11;
			int x = right - 5;

			for (int i = all - 1; i >= 0; i--) {
				boolean there = i < bacta;
				// A small phial.
				graphics.fill(x + 1, y, x + 4, y + 1, alpha << 24 | (there ? 0xE8EEF6 : 0x4A5460));
				graphics.fill(x, y + 1, x + 5, y + 8, alpha << 24 | (there ? 0x58C8D8 : 0x2A323C));

				if (there) {
					graphics.fill(x + 1, y + 2, x + 2, y + 6, alpha << 24 | 0xB8F0F4);
				}

				x -= 8;
			}

			Component heal = KeyNames.of(FightClient.healKey());
			graphics.text(font, heal, x + 4 - font.width(heal), y, alpha << 24 | (bacta > 0 && client.player.getHealth() < client.player.getMaxHealth() - 1.0F ? 0xB8F0F4 : VoyageHud.DIM));
		}
	}

	/** The Focus: {@code share} of {@code most} bars, ending at {@code right}, and its key. */
	public static void focus(GuiGraphicsExtractor graphics, Font font, int right, int y, int alpha, float shown, int most, boolean on, Component key) {
		for (int i = most - 1; i >= 0; i--) {
			float share = Mth.clamp(shown - i, 0.0F, 1.0F);
			boolean full = share > 0.985F;
			int x = right - 30 - (most - 1 - i) * 34;
			graphics.fill(x, y + 3, x + 30, y + 6, alpha / 2 << 24 | 0x0A1018);
			graphics.fill(x, y + 3, x + Math.round(30 * share), y + 6, alpha << 24 | (on ? 0xD0E4FF : full ? 0x78AEF4 : 0x3C64A0));

			if (full) {
				graphics.fill(x, y + 2, x + 30, y + 3, alpha / 2 << 24 | 0xB8D4FF);
			}
		}

		int kx = right - 30 - (most - 1) * 34 - 4 - font.width(key);
		graphics.text(font, key, kx, y, alpha << 24 | (shown >= 0.985F ? 0xB8D4FF : VoyageHud.DIM));
	}

	private static void healing(GuiGraphicsExtractor graphics, Font font, int width, int height) {
		int share = FightClient.told.getIntOr("heal", 0);

		if (share > 0 && share < 100) {
			graphics.fill(width / 2 - 26, height / 2 + 44, width / 2 + 26, height / 2 + 47, 0x900A1018);
			graphics.fill(width / 2 - 25, height / 2 + 45, width / 2 - 25 + share / 2, height / 2 + 46, 0xFF58C8D8);
		}
	}

	// --- The boss ----------------------------------------------------------------------------------------------------------

	static float foot() {
		return boss.isEmpty() ? 0.0F : foot(bossIn);
	}

	/** Name and strength: a thin line of light that narrows to its ends, cut where a phase ends. */
	private static void boss(GuiGraphicsExtractor graphics, Font font, int width, float partial) {
		if (bossIn <= 0.01F || boss.isEmpty()) {
			return;
		}

		ListTag marks = boss.getListOrEmpty("marks");
		int[] at = new int[marks.size()];

		for (int i = 0; i < at.length; i++) {
			at[i] = marks.getIntOr(i, 0);
		}

		boss(graphics, font, width, VoyageClient.text(boss.getStringOr("name", "")), bossIn, bossHealth, bossGhost, at, boss.getIntOr("poise", 0));
	}

	/** So much room it takes at the top when it is there (0 to 1). */
	public static float foot(float come) {
		return 24.0F * come * come * (3.0F - 2.0F * come);
	}

	/** {@code come}: how far it has come in; {@code health} and what it was just now (0 to 1); {@code marks}: where a phase ends (thousandths). */
	public static void boss(GuiGraphicsExtractor graphics, Font font, int width, Component name, float come, float health, float was, int[] marks, int poise) {
		float in = come * come * (3.0F - 2.0F * come);
		int alpha = Math.round(in * 255.0F);
		int half = Math.min(112, width / 4);
		int cx = width / 2;
		int y = 22;
		int shown = Math.round(half * (0.3F + 0.7F * in));
		graphics.centeredText(font, name, cx, y - 13, Math.max(5, alpha) << 24 | 0xF4EFE4);
		graphics.fill(cx - shown - 1, y - 1, cx + shown + 1, y + 5, alpha * 5 / 9 << 24 | 0x080C14);
		// Tapering ends.
		graphics.fill(cx - shown - 4, y + 1, cx - shown - 1, y + 3, alpha << 24 | VoyageHud.LAMP);
		graphics.fill(cx + shown + 1, y + 1, cx + shown + 4, y + 3, alpha << 24 | VoyageHud.LAMP);
		int wide = shown * 2;
		int ghost = Math.round(wide * was);
		int left = Math.round(wide * health);
		graphics.fill(cx - shown, y, cx - shown + ghost, y + 4, alpha << 24 | 0xF0DCC0);
		graphics.fillGradient(cx - shown, y, cx - shown + left, y + 4, alpha << 24 | 0xD85A44, alpha << 24 | 0x9C2C28);

		for (int mark : marks) {
			int x = cx - shown + Math.round(wide * mark / 1000.0F);
			graphics.fill(x - 1, y - 1, x + 1, y + 5, alpha << 24 | 0x080C14);
			boolean past = health * 1000.0F <= mark + 1;
			graphics.fill(x - 1, y + 6, x + 1, y + 8, alpha << 24 | (past ? 0x5A6470 : VoyageHud.LAMP));
		}

		if (poise > 0) {
			// How much its guard still stands: a hair under the bar, from the middle outwards.
			int p = Math.round(shown * poise / 100.0F);
			graphics.fill(cx - p, y + 5, cx + p, y + 6, alpha * 3 / 4 << 24 | 0xE8E0C8);
		}
	}
}
