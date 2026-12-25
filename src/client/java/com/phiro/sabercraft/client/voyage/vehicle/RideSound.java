package com.phiro.sabercraft.client.voyage.vehicle;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.voyage.vehicle.RideBody;

/** Phase 34: a sound that goes on: engines of vehicles, one's own and others', wind. Louder and higher as {@code change} says. */
public final class RideSound extends AbstractTickableSoundInstance {
	/** The voices of others' vehicles, by their number. */
	private static final Map<Integer, RideSound> OTHERS = new HashMap<>();
	private final BooleanSupplier goesOn;
	private final Consumer<RideSound> change;
	private float loud;
	private float high = 1.0F;

	/** far: heard over the usual distance times this. */
	public RideSound(String id, boolean everywhere, BooleanSupplier goesOn, Consumer<RideSound> change) {
		super(SoundEvent.createVariableRangeEvent(SaberCraft.id(id)), SoundSource.NEUTRAL, RandomSource.create());
		this.looping = true;
		this.delay = 0;
		this.volume = 0.001F;
		this.relative = everywhere;
		this.attenuation = everywhere ? SoundInstance.Attenuation.NONE : SoundInstance.Attenuation.LINEAR;
		this.goesOn = goesOn;
		this.change = change;
		change.accept(this);
	}

	/** How it should sound now. */
	public void set(double volume, double pitch) {
		this.loud = (float) volume;
		this.high = (float) pitch;
	}

	public void at(Vec3 at) {
		this.x = at.x;
		this.y = at.y;
		this.z = at.z;
	}

	@Override
	public boolean canStartSilent() {
		return true;
	}

	@Override
	public void tick() {
		if (!this.goesOn.getAsBoolean()) {
			this.loud = 0.0F;

			if (this.volume < 0.02F) {
				this.stop();
				return;
			}
		} else {
			this.change.accept(this);
		}

		this.volume += (this.loud - this.volume) * 0.22F;
		this.pitch += (this.high - this.pitch) * 0.25F;
	}

	/** The voices of the player's own vehicle. */
	static void start(Minecraft client) {
		RideBody b = RideClient.body;

		if (b == null) {
			return;
		}

		BooleanSupplier on = () -> RideClient.body == b;
		String loop = b.boat ? "voyage.boat_loop" : "voyage.speeder_loop";

		if (!b.boat) {
			client.getSoundManager().play(new RideSound("voyage.speeder_idle", true, on, s -> s.set(0.42 * (1.0 - Math.min(1.0, b.speed() * 1.3)), 0.92 + 0.35 * RideClient.power)));
		}

		client.getSoundManager().play(new RideSound(loop, true, on, s -> {
			double fast = b.speed() / b.tune().speed();
			s.set(b.boat ? 0.30 + 0.35 * RideClient.power : Math.min(1.0, fast * 1.4) * (0.34 + 0.30 * RideClient.power), 0.72 + 0.34 * fast + 0.16 * RideClient.power + (b.flying ? 0.07 : 0.0));
		}));
	}

	/** Once a tick: the nearest others who drive get a voice. */
	static void others(Minecraft client) {
		OTHERS.keySet().removeIf(id -> ActorScene.actor(id) == null);

		if (OTHERS.size() >= 4) {
			return;
		}

		for (ActorView a : ActorScene.actors()) {
			boolean boat = a.model.equals("fogboat");

			if (!boat && !a.model.equals("speeder") || a.variant.equals("light") || a.distance > 48.0 || a.speed < 0.08F || OTHERS.containsKey(a.def.id())) {
				continue;
			}

			int id = a.def.id();
			RideSound sound = new RideSound(boat ? "voyage.boat_loop" : "voyage.speeder_loop", false, () -> ActorScene.actor(id) != null, s -> {
				ActorView now = ActorScene.actor(id);

				if (now != null) {
					s.at(Vec3.atLowerCornerOf(ActorScene.origin()).add(now.x, now.y, now.z));
					s.set(Math.min(1.0, now.speed * 1.5) * 0.85, 0.75 + 0.35 * now.speed + 0.04 * Math.floorMod(id, 5));
				}
			});
			OTHERS.put(id, sound);
			client.getSoundManager().play(sound);
			return;
		}
	}

	static void clear() {
		OTHERS.clear();
	}
}
