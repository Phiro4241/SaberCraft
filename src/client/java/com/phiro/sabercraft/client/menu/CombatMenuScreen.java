package com.phiro.sabercraft.client.menu;

import java.util.List;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;

import com.phiro.sabercraft.client.SaberCraftClient;
import com.phiro.sabercraft.client.ability.SaberAbilityClient;
import com.phiro.sabercraft.client.combat.CombatConfig;
import com.phiro.sabercraft.client.droid.DroidControl;
import com.phiro.sabercraft.client.lang.KeyNames;

/**
 * Combat, powers and keys: the keys of all moves and powers at a glance (changed in the vanilla
 * key settings, button below), and the client options of the combat animations. What a power
 * does, its cooldown and stamina cost are decided by the server.
 */
public class CombatMenuScreen extends SaberMenuScreen {
	private static final List<KeyMapping> KEYS = List.of(SaberAbilityClient.GUARD_KEY, SaberAbilityClient.SPIN_KEY, SaberAbilityClient.DASH_KEY,
			SaberAbilityClient.PUSH_KEY, SaberAbilityClient.GRIP_KEY, SaberAbilityClient.PULL_KEY, SaberAbilityClient.JUMP_KEY,
			SaberCraftClient.CUSTOMIZE_KEY, DroidControl.ABILITY_KEY, DroidControl.ORDER_KEY);

	public CombatMenuScreen() {
		super(Component.translatable("sabercraft.menu.combat.title"));
	}

	@Override
	protected Tab tab() {
		return Tab.COMBAT;
	}

	@Override
	protected void initPanel() {
		CombatConfig config = CombatConfig.get();
		this.toggle(0, 4, "sabercraft.option.combat_animations", config.combatAnimations, v -> {
			config.combatAnimations = v;
			CombatConfig.save();
		});
		this.toggle(1, 4, "sabercraft.option.ready_stance", config.readyStance, v -> {
			config.readyStance = v;
			CombatConfig.save();
		});
		this.toggle(0, 5, "sabercraft.option.ability_hud", config.abilityHud, v -> {
			config.abilityHud = v;
			CombatConfig.save();
		});
		this.toggle(1, 5, "sabercraft.option.landing_animation", config.landingAnimation, v -> {
			config.landingAnimation = v;
			CombatConfig.save();
		});
		this.toggle(0, 6, "sabercraft.option.hit_marks", config.hitMarks, v -> {
			config.hitMarks = v;
			CombatConfig.save();
		});
		this.toggle(1, 6, "sabercraft.option.finisher_effects", config.finisherEffects, v -> {
			config.finisherEffects = v;
			CombatConfig.save();
		});
		// Phase 13: how varied the attacks are.
		this.toggle(0, 3, "sabercraft.option.move_variety", config.moveVariety, v -> {
			config.moveVariety = v;
			CombatConfig.save();
		});
		this.slider(1, 3, "sabercraft.option.signature_moves", 0.0F, 3.0F, config.signatureMoves, SaberMenuScreen::percent, v -> {
			config.signatureMoves = v;
			CombatConfig.save();
		});
		// The note on server settings moved into the tooltip of the keys button (Phase 13).
		this.button(0, 7, Component.translatable("sabercraft.menu.combat.keys"), () -> {
			this.minecraft.gui.setScreen(new KeyBindsScreen(this, this.minecraft.options));
			return true;
		}).setTooltip(Tooltip.create(Component.translatable("sabercraft.menu.combat.note")));
		this.button(1, 7, Component.translatable("sabercraft.menu.done"), () -> {
			this.onClose();
			return true;
		});
	}

	@Override
	protected void extractPanel(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		// The keys in two columns: name left, key right.
		for (int i = 0; i < KEYS.size(); i++) {
			KeyMapping key = KEYS.get(i);
			int x = this.column(i % 2);
			int y = this.row(0) + i / 2 * 12;
			float wide = this.look.key(KeyNames.of(key).getString(), x + this.columnWide - 4, y);
			this.look.words(Component.translatable(key.getName()), x, y, this.columnWide - 10 - wide, TEXT);
		}

	}
}
