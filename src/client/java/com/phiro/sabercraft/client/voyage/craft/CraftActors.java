package com.phiro.sabercraft.client.voyage.craft;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.Still;
import com.phiro.sabercraft.client.planet.Weather;
import com.phiro.sabercraft.client.voyage.ActorModels;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.vehicle.RideClient;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.vehicle.Craft;

/**
 * Phase 34: ships, boats and speeders among the actors. The bits of {@code state} are the same for all
 * ships: 1 the ramp is down (the Falcon), 2 it flies, 4 its legs are out though it flies. A ship that moves
 * flies by itself. {@code progress}: how hard its engines work besides (0..1).
 */
public final class CraftActors {
	private static final int[] STRIPES = {0xB8402E, 0x3E6EA8, 0xC8983A, 0x4E8A5A, 0x7A5AA0};

	private CraftActors() {
	}

	public static void init() {
		ActorModels.add("speeder", 128.0F, 2.6F, (b, a, detail) -> {
			// (The player sits on it: then it is drawn where the player is.)
			if (a.variant.equals("light")) {
				// (speeder:light: only the light of a ride that was, and its lamp.)
				Speeder.ghost(b, 0xFFB45C, a.time);
				Speeder.ghostLamp(b, a.time);
			} else if (!a.key().equals(Vehicles.SPEEDER) || !RideClient.riding()) {
				// (state 1: it drives without its lamp.)
				Speeder.draw(b, number(a), a.speed < 0.03F ? 0.0F : 0.25F + 0.75F * a.progress(), a.speed > 0.03F && Lamps.on() && (a.state() & 1) == 0, detail, a.time);
			}
		});
		ActorModels.add("fogboat", 160.0F, 3.4F, (b, a, detail) -> Boats.fogboat(b, Math.min(1.0F, a.speed * 2.0F), Lamps.on(), detail, a.time, 0.0F));
		ActorModels.add("skiff", 200.0F, 6.0F, (b, a, detail) -> {
			// (state 1: it comes without a light, and its engines are nearly out.)
			boolean dark = (a.state() & 1) != 0;
			Boats.skiff(b, number(a), dark ? -0.6F : Math.min(1.0F, a.speed * 1.5F), Lamps.on() && !dark, detail, a.time);
		});
		ActorModels.add("falcon", 416.0F, 18.0F, (b, a, detail) -> {
			fly(a, 0.35F);
			Falcon.draw(b, soft(a, 3, (a.state() & 1) != 0 && a.memory[0] < 0.4F ? 1.0F : 0.0F, 0.6F), legs(a), a.memory[1], Lamps.on() || a.memory[0] > 0.1F, detail, a.time);
		});
		ActorModels.add("freighter", 416.0F, 18.0F, (b, a, detail) -> {
			fly(a, 0.25F);
			Haulers.draw(b, number(a), legs(a), a.memory[1], Lamps.on(), detail, a.time);
		});
		ActorModels.add("shuttle", 384.0F, 9.0F, (b, a, detail) -> {
			// (state 8: its ramp is shut though it stands; 16: its wings stay up though it flies.)
			float out = a.memory[0];
			fly(a, 0.4F);

			if ((a.state() & 16) != 0) {
				a.memory[0] = Math.min(out, a.memory[0]);
			}

			Shuttle.draw(b, smooth(a.memory[0]), 1.0F - legs(a), soft(a, 6, (a.state() & 10) != 0 || a.speed > 0.05F ? 0.0F : 1.0F, 0.6F), a.memory[1], detail, a.time);
		});
		ActorModels.add("xwing", 320.0F, 8.0F, (b, a, detail) -> {
			fly(a, 0.6F);
			// (state 8: its wings open for a fight.)
			Fighters.xwing(b, STRIPES[Math.floorMod(number(a), STRIPES.length)], soft(a, 3, (a.state() & 8) != 0 ? 1.0F : 0.0F, 0.9F), 1.0F - legs(a), a.memory[1], detail, a.time, a.memory[0] > 0.02F);
		});
		// tie:0 as it is built, :1 one that rams, :2 what is left of one, :3 its wing.
		ActorModels.add("tie", 320.0F, 5.0F, (b, a, detail) -> {
			if (number(a) > 1) {
				Ties.broken(b, number(a) - 2, detail, a.time);
				return;
			}

			Ties.fighter(b, a.variant.equals("ram") || number(a) == 1 ? 1 : 0, 0.7F + 0.3F * a.progress(), detail, a.time);
		});
		// petrel:0 the player's, :1 the racer's. State 16: a cloth lies over her, 32: it is being drawn off, 64: her lamp is dark, 128: one sits in her, 256: somebody works on her from below.
		ActorModels.add("petrel", 416.0F, 8.0F, (b, a, detail) -> {
			fly(a, 0.7F);
			b.translate(0.0, Stormcraft.PETREL_HIGH, 0.0);
			Stormcraft.petrel(b, number(a), 1.0F - legs(a), a.memory[1], (a.state() & 128) != 0 ? 3 : Math.min(2, detail), a.time, 0.0F, (a.state() & 64) == 0);

			if ((a.state() & 128) != 0) {
				Stormcraft.wheelhouse(b, new float[] {0.86F, 0.62F, 0.1F}, false, false, 6.0F * Mth.sin(a.time * 0.4F), 2.0F * Mth.sin(a.time * 0.7F), a.time);
			}

			if ((a.state() & 256) != 0) {
				Stormcraft.belly(b, a.time);
			}

			if ((a.state() & 48) != 0) {
				Stormcraft.drape(b, soft(a, 3, (a.state() & 32) != 0 ? 1.0F : 0.0F, 0.42F), a.time);
			}
		});
		ActorModels.add("needle", 416.0F, 12.0F, (b, a, detail) -> {
			b.translate(0.0, 0.0, 0.0).scale(2.1F, 2.1F, 2.1F);
			Stormcraft.blade(b, 1.0F, detail, a.time);
		});
		// hulk:0 a star destroyer of the blockade, :1 the greater part of a dead one, :2 its bow; fence: a post of what hangs round the planet.
		ActorModels.add("hulk", 1024.0F, 200.0F, (b, a, detail) -> Still.draw(b, a.def.id(), number(a) == 1 ? Destroyer::stern : number(a) == 2 ? Destroyer::bow : Destroyer::whole));
		ActorModels.add("fence", 1024.0F, 80.0F, (b, a, detail) -> Blockade.post(b, true));
		// (Its state: how high the wheel hangs over which its rope runs, Craft.wheel. lift:1: the tray on the crane of the customs fort.)
		ActorModels.add("lift", 160.0F, 16.0F, (b, a, detail) -> {
			float over = a.state() == 0 ? 12.1F : (float) (a.state() / Craft.WHEEL - ActorScene.origin().getY() - a.y);

			if (number(a) == 1) {
				Harbour.tray(b, over);
			} else {
				Harbour.lift(b, a.time, detail, Lamps.on(), over);
			}
		});
		ActorModels.add("crate", 72.0F, 1.6F, (b, a, detail) -> Harbour.crate(b, number(a), detail));
		// state 1: it burns, 2: it does not, 0: as the hour says.
		ActorModels.add("lamp", 128.0F, 4.0F, (b, a, detail) -> Harbour.lamp(b, number(a), a.state() == 1 || a.state() == 0 && Lamps.on(), detail, a.time));
		ActorModels.add("gulls", 160.0F, 18.0F, (b, a, detail) -> Gulls.draw(b, Math.max(5, number(a)), detail, a.time, Math.floorMod(a.def.id(), 11)));
		ActorModels.add("windwheel", 384.0F, 6.0F, (b, a, detail) -> {
			float partial = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
			double turned = Weather.wind(partial) * (24.0 + Math.floorMod(a.def.id(), 5)) + a.def.id() * 47.0;
			Harbour.windwheel(b, (float) (turned % 360.0), number(a), detail);
		});
	}

	/** Keeps memory 0 (flies: 0..1) and 1 (its engines: 0..1), 2 (the clock); quick: how fast they change (a second). */
	private static void fly(ActorView a, float quick) {
		boolean flies = (a.state() & 2) != 0 || a.speed > 0.05F;
		float passed = passed(a);
		float power = flies ? Math.max(a.progress(), Math.min(1.0F, 0.30F + a.speed * 0.9F)) : a.progress();

		if (passed < 0.0F) {
			// Seen for the first time: as it is.
			a.memory[0] = flies ? 1.0F : 0.0F;
			a.memory[1] = power;
			return;
		}

		a.memory[4] = passed;
		a.memory[0] = Mth.approach(a.memory[0], flies ? 1.0F : 0.0F, passed * quick);
		a.memory[1] += (power - a.memory[1]) * Math.min(1.0F, passed * 1.8F);
	}

	private static float smooth(float t) {
		return t * t * (3.0F - 2.0F * t);
	}

	/** 1: its legs are in. */
	private static float legs(ActorView a) {
		return soft(a, 5, (a.state() & 4) != 0 ? 0.0F : a.memory[0], 0.5F);
	}

	/** A value that follows another one, so many units a second. */
	private static float soft(ActorView a, int slot, float want, float quick) {
		if (a.memory[slot + 8] == 0.0F) {
			a.memory[slot + 8] = 1.0F;
			a.memory[slot] = want;
		}

		a.memory[slot] = Mth.approach(a.memory[slot], want, a.memory[4] * quick);
		float t = a.memory[slot];
		return t * t * (3.0F - 2.0F * t);
	}

	private static float passed(ActorView a) {
		float before = a.memory[2];
		a.memory[2] = a.time + 1.0F;
		return before == 0.0F ? -1.0F : Mth.clamp(a.time + 1.0F - before, 0.0F, 0.2F);
	}

	/** The number after the colon of its look. */
	static int number(ActorView a) {
		try {
			return a.variant.isEmpty() ? 0 : Integer.parseInt(a.variant);
		} catch (NumberFormatException e) {
			return a.variant.hashCode();
		}
	}
}
