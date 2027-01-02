package com.phiro.sabercraft.client.ability;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.HumanoidArm;

import com.phiro.sabercraft.ability.SaberAbility;
import com.phiro.sabercraft.client.combat.CombatConfig;
import com.phiro.sabercraft.client.lang.KeyNames;
import com.phiro.sabercraft.client.story.StoryCinema;
import com.phiro.sabercraft.client.voyage.ui.HudPlate;
import com.phiro.sabercraft.saber.SaberVariant;

/**
 * Small cooldown display next to the hotbar: the stamina while it is not full, then one line per
 * ability that is cooling down, with its key and a bar that runs out. Nothing is shown while
 * everything is ready, so the HUD stays clean.
 */
final class AbilityHud implements HudElement {
	private static final int BAR_WIDTH = 30;
	private static final int LINE = 9;

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();

		// Phase 32: nor in a film (a cutscene: the boss fight's scenes and the others), nor in a story
		// conversation (her words before the duel and after it), nor with the HUD hidden. (Drawn after
		// the screen, these lines came through a film's black bars and over the dialog box before.)
		if (!CombatConfig.get().abilityHud || client.player == null
				|| !SaberVariant.canHold(client.player.getMainHandItem()) || client.gui.hud.isHidden() || StoryCinema.hidesHud()
				|| com.phiro.sabercraft.client.voyage.vehicle.Glass.on()
				|| client.gui.screen() instanceof com.phiro.sabercraft.client.story.DialogScreen) {
			return;
		}

		Font font = client.font;
		// Beside the hotbar, on the side without the off-hand slot.
		boolean right = client.player.getMainArm() == HumanoidArm.RIGHT;
		int y = graphics.guiHeight() - 12;
		float partial = delta.getGameTimeDeltaPartialTick(false);

		// Stamina, only while it is not full.
		float max = SaberAbilityClient.maxStamina();
		float stamina = SaberAbilityClient.stamina();

		if (max > 0.0F && stamina < max - 0.01F) {
			Component label = Component.translatable("sabercraft.hud.stamina");
			int labelWidth = Math.min(font.width(label), 50);
			int width = labelWidth + 3 + BAR_WIDTH;
			int x = right ? graphics.guiWidth() / 2 + 96 : graphics.guiWidth() / 2 - 96 - width;
			float share = Math.clamp(stamina / max, 0.0F, 1.0F);
			// Red once a dodge is no longer possible.
			boolean low = stamina < SaberAbilityClient.cost(SaberAbility.DASH, client.player);
			graphics.text(font, label, x, y - 1, low ? HudPlate.WRONG : HudPlate.WORDS, true);
			int barX = x + labelWidth + 3;
			HudPlate.bar(graphics, barX, y + 2, BAR_WIDTH, 2.5F, share, low ? 0xFF6048 : 0xFFC878, 1.0F);
			y -= LINE;
			drawn++;
		}

		for (SaberAbility ability : SaberAbility.values()) {
			SaberAbilityClient.Cooldown cooldown = SaberAbilityClient.cooldown(ability);
			boolean active = ability == SaberAbility.GUARD && SaberAbilityClient.isGuarding()
					|| ability == SaberAbility.GRIP && SaberAbilityClient.isGripping();

			if (!active && (cooldown == null || cooldown.left() <= 0)) {
				continue;
			}

			Component key = KeyNames.of(SaberAbilityClient.keyOf(ability));
			int labelWidth = Math.min(font.width(key), 40);
			int width = labelWidth + 3 + BAR_WIDTH;
			int x = right ? graphics.guiWidth() / 2 + 96 : graphics.guiWidth() / 2 - 96 - width;
			float share = active ? 1.0F : Math.max(0.0F, (cooldown.left() - partial)) / cooldown.total();
			int color = active ? 0xFFA8E0F0 : HudPlate.QUIET;

			graphics.text(font, key, x, y - 1, color, true);
			int barX = x + labelWidth + 3;
			HudPlate.bar(graphics, barX, y + 2, BAR_WIDTH, 2.5F, share, active ? 0x6FC4E8 : 0x9DB0B2, 1.0F);
			y -= LINE;
			drawn++;
		}
	}

	/** Phase 32, for the tests: lines drawn (the stamina, a cooldown), counted each frame they are drawn. */
	static int drawn;
}
