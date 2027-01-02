package com.phiro.sabercraft.voyage;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.force.ForceData;

/**
 * Phase 34: walls that are none, gratings, a slab in a floor: what gives way to a push and stays
 * open ({@code open.*} of the map). Before one can push, a look at it says that there is something
 * ({@code secret.<name>}); afterwards the light on it does. What it says as it gives way is
 * {@code secret.<name>.open}. While a quest named here goes on the thing is that quest's.
 */
public final class Secrets implements Feature {
	/** One of them. {@code thing}: what is pushed, a little in front of it. {@code quest}: whose way it is while that goes on. */
	private record Secret(String open, Vec3 thing, String sound, String quest) {
		String name() {
			return this.open.substring(5);
		}
	}

	private static final List<Secret> ALL = List.of(
			new Secret("open.cove.1", new Vec3(88.5, 78.7, 438.1), "voyage.door_stone", ""),
			new Secret("open.dusk.vent", new Vec3(646.0, 142.0, 103.1), "voyage.grate", ""),
			new Secret("open.dusk.grate", new Vec3(668.0, 131.4, 113.1), "voyage.grate", ""),
			new Secret("open.fort.grate", new Vec3(411.1, 89.0, 123.5), "voyage.grate", "m4"),
			new Secret("open.fort.hole", new Vec3(383.9, 105.0, 82.5), "voyage.grate", "m4"),
			new Secret("open.trench.1", new Vec3(719.0, 25.4, 246.1), "voyage.door_stone", ""),
			new Secret("open.w1", new Vec3(50.1, 55.3, 652.0), "voyage.door_heavy", ""),
			new Secret("open.w2", new Vec3(258.0, 108.1, 45.9), "voyage.door_stone", ""),
			new Secret("open.w3", new Vec3(512.5, 63.1, 170.1), "voyage.grate", ""),
			new Secret("open.town.grate", new Vec3(265.0, 77.0, 302.8), "voyage.grate", ""));
	private static final double NEAR = 20.0;

	@Override
	public void tick(VoyageSession s) {
		if (s.time() % 10 != 6 || !s.on(Where.PLANET) || s.filming() || !OsmaraMap.get().ready()) {
			return;
		}

		for (Secret secret : ALL) {
			String key = "secret." + secret.name();
			boolean there = s.near(secret.thing, NEAR) && !s.has("w." + secret.open) && (secret.quest.isEmpty() || !s.active(secret.quest));
			boolean lever = ForceData.of(s).levers.containsKey(key);

			if (there && s.has("skill.push")) {
				if (!lever) {
					s.asQuest("", () -> Force.lever(s, key, Where.map(secret.thing.x, secret.thing.y, secret.thing.z, 0.0F), x -> gives(x, secret, key)).push());
				}

				s.unspot(key);
				continue;
			}

			if (lever) {
				Force.unlever(s, key);
			}

			if (there && s.near(secret.thing, 8.0) && s.spot(key) == null) {
				s.asQuest("", () -> s.spot(key, secret.thing).text("look").radius(0.9F).reach(3.6F).secret().then(x -> Finds.say(x, key)));
			} else if (!there) {
				s.unspot(key);
			}
		}
	}

	private static void gives(VoyageSession s, Secret secret, String key) {
		Force.unlever(s, key);
		s.show(secret.open, true);
		s.sound(secret.sound, secret.thing, 1.0F, 0.8F);
		s.effect("dust", secret.thing, 1.4);
		s.effect("dust", secret.thing.add(0.0, 0.9, 0.0), 0.9);
		s.shake(0.7, 14);
		s.after(26, () -> Finds.say(s, key + ".open"));
	}
}
