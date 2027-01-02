package com.phiro.sabercraft.client.voyage.ui;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;

/** Phase 34: somebody counts: the number that was just said, the two before it fading to the left of it. */
public final class CountHud implements HudElement {
	private static final int TONE = 0xCFEBDD;
	private static final int SHOWN = 46;
	private static final float SIZE = 1.3F;
	private static final float[] PALE = {1.0F, 0.42F, 0.16F, 0.0F};
	private static final String[] WORDS = {"", "", "", ""};
	private static int age = SHOWN;

	private CountHud() {
	}

	static void init() {
		HudElementRegistry.addLast(SaberCraft.id("voyage_count"), new CountHud());
		VoyageClient.on("count", tag -> {
			if (age >= SHOWN) {
				WORDS[0] = "";
				WORDS[1] = "";
			}

			System.arraycopy(WORDS, 0, WORDS, 1, WORDS.length - 1);
			WORDS[0] = Words.of("s5.n." + tag.getIntOr("n", 1));
			age = 0;
		});
	}

	static void tick() {
		if (age < SHOWN) {
			age++;
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();

		if (age >= SHOWN || !VoyageClient.active() || FilmPlayer.running() || client.gui.hud.isHidden() || client.gui.screen() != null) {
			return;
		}

		GameInk ink = new GameInk(graphics);
		float t = age + delta.getGameTimeDeltaPartialTick(false);
		float all = Mth.clamp((SHOWN - t) / 14.0F, 0.0F, 1.0F);
		float slide = Mth.clamp(t / 4.0F, 0.0F, 1.0F);
		slide = 1.0F - (1.0F - slide) * (1.0F - slide);
		float y = Math.round(ink.height * 0.62F);
		float x = ink.width / 2.0F - ink.width(WORDS[0], SIZE) / 2.0F;
		// The new one comes in where it belongs, the others make room for it.
		float push = (ink.width(WORDS[1], SIZE) / 2.0F + ink.width(WORDS[0], SIZE) / 2.0F + 9.0F) * (1.0F - slide);

		for (int i = 0; i < WORDS.length; i++) {
			if (!WORDS[i].isEmpty()) {
				float before = i == 0 ? 0.0F : PALE[i - 1];
				float alpha = Mth.lerp(slide, before, PALE[i]) * all;

				if (alpha > 0.02F) {
					ink.text(WORDS[i], x + (i == 0 ? 0.0F : push), y, Ink.tone(TONE, alpha), SIZE);
				}
			}

			if (i + 1 < WORDS.length) {
				x -= ink.width(WORDS[i + 1], SIZE) + 9.0F;
			}
		}

		ink.layer();
	}
}
