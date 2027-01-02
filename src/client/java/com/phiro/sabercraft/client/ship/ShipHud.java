package com.phiro.sabercraft.client.ship;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import com.phiro.sabercraft.client.ImmersionConfig;
import com.phiro.sabercraft.client.lang.KeyNames;
import com.phiro.sabercraft.client.voyage.ui.HudPlate;
import com.phiro.sabercraft.network.ShipEnergyPayload;
import com.phiro.sabercraft.ship.ShipMarker;
import com.phiro.sabercraft.ship.ShipType;

/**
 * The flight display while flying a starship (Phase 11): a small panel at the top left with
 * the speed (bar and blocks per second), the height, the pitch of the nose and the lasers, the hull
 * (Phase 12), the flight energy with the time left (Phase 13), and the controls under it.
 */
public final class ShipHud implements HudElement {
	private static final int WIDTH = 150;
	private static int bottom;
	private static long drawn;

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		Entity ship = ShipClient.piloting(client);
		ShipType type = ShipMarker.of(ship);

		if (ship == null || type == null || !ImmersionConfig.get().shipHud || client.gui.hud.isHidden()) {
			return;
		}

		ShipClient.Visual visual = ShipClient.visual(ship);
		float speed = visual.speed();
		float share = (float) Math.min(1.0, speed / type.maxSpeed());
		int x = 6;
		int y = 6;
		ShipEnergyPayload energy = ShipClient.energy(ship);
		boolean showEnergy = energy != null && energy.state() != ShipEnergyPayload.UNLIMITED;
		int height = showEnergy ? 69 : 59;
		HudPlate.left(graphics, 0, y - 4, x + WIDTH + 34, y + height - 3, 1.0F);
		graphics.text(client.font, Component.translatable(type.translationKey()), x, y, HudPlate.LAMP);

		// Speed bar: blue when cruising, white near top speed.
		y += 11;
		HudPlate.bar(graphics, x, y, WIDTH, 3, share, share > 0.9F ? 0xE8F4FF : 0x7FC8E0, 1.0F);
		y += 7;
		graphics.text(client.font, Component.translatableWithFallback("sabercraft.ship.hud.speed", "Speed %s m/s", Math.round(speed * 20.0F)), x, y,
				HudPlate.WORDS);
		graphics.text(client.font, Component.translatableWithFallback("sabercraft.ship.hud.height", "Height %s", Math.round(ship.getY())), x + 84, y,
				HudPlate.WORDS);
		y += 10;
		long since = ShipClient.sinceShot();
		boolean firing = since < type.interval() * 50L + 60L;
		Component lasers = Component.translatableWithFallback(firing ? "sabercraft.ship.hud.firing" : "sabercraft.ship.hud.ready",
				firing ? "Lasers firing" : "Lasers ready");
		graphics.text(client.font, lasers, x, y, firing ? HudPlate.WRONG : HudPlate.READY);
		int pitch = Math.round(-ship.getXRot());
		graphics.text(client.font, Component.translatableWithFallback("sabercraft.ship.hud.pitch", "Nose %s°", pitch), x + 84, y, HudPlate.WORDS);

		// Phase 12: the hull, green to red.
		y += 10;
		float hull = ship instanceof LivingEntity living ? Math.clamp(living.getHealth() / type.hull(), 0.0F, 1.0F) : 1.0F;
		int hullColor = hull > 0.6F ? HudPlate.READY : hull > 0.3F ? HudPlate.LAMP : HudPlate.WRONG;
		graphics.text(client.font, Component.translatableWithFallback("sabercraft.ship.hud.hull", "Hull %s %%", Math.round(hull * 100.0F)), x, y,
				hullColor);
		HudPlate.bar(graphics, x + 84, y + 2, WIDTH - 84, 3, hull, hullColor & 0xFFFFFF, 1.0F);

		// Phase 13: the flight energy with the time left, or how long it charges until it flies.
		if (showEnergy) {
			y += 10;
			boolean empty = energy.state() == ShipEnergyPayload.EMPTY;
			float left = energy.energy();
			boolean blink = empty || left < 0.15F;
			int energyColor = empty ? HudPlate.WRONG : left > 0.35F ? 0xFF9FD8E8 : HudPlate.LAMP;

			if (blink && (Util.getMillis() / 400L) % 2L == 0L) {
				energyColor = 0xFFFFFFFF;
			}

			String time = clock(energy.seconds());
			Component label = empty
					? Component.translatableWithFallback("sabercraft.ship.hud.energy_empty", "Energy empty · ready in %s", time)
					: Component.translatableWithFallback("sabercraft.ship.hud.energy", "Energy %s %% · %s", Math.round(left * 100.0F), time);
			graphics.text(client.font, label, x, y, energyColor);
			HudPlate.bar(graphics, x + 112, y + 2, WIDTH - 112, 3, left, energyColor & 0xFFFFFF, 1.0F);
		}

		y = 2 + height + 1;

		// The controls, each with the key as it is bound now, until the pilot has flown for a while.
		if (ship.tickCount < 20 * 60 || speed < 0.05F) {
			net.minecraft.client.Options keys = client.options;
			Component[][] rows = {{both(keys.keyUp, keys.keyDown), means("throttle")}, {both(keys.keyLeft, keys.keyRight), means("turn")},
					{KeyNames.of(keys.keyJump), means("climb")}, {KeyNames.of(keys.keySprint), means("sink")},
					{KeyNames.of(keys.keyAttack), means("fire")}, {KeyNames.of(keys.keyShift), means("leave")}};
			int wide = 0;

			for (Component[] row : rows) {
				wide = Math.max(wide, client.font.width(row[0]));
			}

			HudPlate.left(graphics, 0, y + 3, x + Math.max(WIDTH, wide + 90) + 34, y + 10 + rows.length * 10, 0.8F);
			y += 8;

			for (Component[] row : rows) {
				graphics.text(client.font, row[0], x, y, HudPlate.WORDS);
				graphics.text(client.font, row[1], x + Math.max(84, wide + 8), y, HudPlate.QUIET);
				y += 10;
			}

			y += 2;
		}

		bottom = y;
		drawn = Util.getMillis();
	}

	private static Component both(KeyMapping one, KeyMapping other) {
		return Component.empty().append(KeyNames.of(one)).append(", ").append(KeyNames.of(other));
	}

	private static Component means(String what) {
		return Component.translatable("sabercraft.ship.hud.key." + what);
	}

	/** How far down the left edge the display reaches now (0: nobody flies): cards stand below it. */
	public static int bottom() {
		return Util.getMillis() - drawn < 200L ? bottom : 0;
	}

	/** Seconds as m:ss. */
	static String clock(int seconds) {
		int s = Math.max(0, seconds);
		return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
	}
}
