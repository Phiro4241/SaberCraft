package com.phiro.sabercraft.voyage.quest.m9;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Warden;

/**
 * Phase 34: the cage of the great hall and what is left of its keeper. The cage hangs under the ceiling; it
 * comes down round the player in the middle of the fight and goes up again when nobody holds it any more.
 * Whoever is past that fight stands in a hall without it, whichever way they got there.
 */
public final class Keeper {
	private static final String CAGE = "dusk.warden.cage";
	private static final String LIFT = "dusk.warden.lift";
	private static final String MOVING = "m9.cage.moving";
	/** Under the ceiling, and on the floor. */
	private static final double UP = 145.0;
	private static final double DOWN = 140.0;
	private static final int FALLS = 9;
	private static final int RISES = 54;

	private Keeper() {
	}

	/** It stands round the middle of the hall. */
	public static void shut(VoyageSession s) {
		s.dismiss(MOVING);
		s.showNow(LIFT, false);
		s.showNow(CAGE, true);
	}

	/** It is not round anybody. */
	public static void open(VoyageSession s) {
		s.dismiss(MOVING);
		s.showNow(CAGE, false);
		s.showNow(LIFT, false);
	}

	/** (A picture of a film.) It lets go and falls; {@link #shut} when it is down, {@link #FALLS} ticks later. */
	static void falls(VoyageSession s) {
		s.showNow(LIFT, true);
		moving(s, "", UP).ride(Track.from(Dusk.X, UP, Dusk.Z).to(4, Dusk.X, UP - 0.9, Dusk.Z).to(3, Dusk.X, UP - 2.9, Dusk.Z).to(2, Dusk.X, DOWN, Dusk.Z).level(), null);
	}

	/** Nobody holds it any more: its light goes out, and its winch pulls it up again. */
	static void rises(VoyageSession s) {
		if (!s.has("tmp.w." + CAGE)) {
			open(s);
			return;
		}

		s.showNow(CAGE, false);
		s.showNow(LIFT, true);
		moving(s, "dark", DOWN).ride(Track.from(Dusk.X, DOWN, Dusk.Z).to(3, Dusk.X, DOWN + 0.05, Dusk.Z).to(8, Dusk.X, DOWN + 0.9, Dusk.Z).to(30, Dusk.X, UP - 0.7, Dusk.Z)
				.to(RISES - 41, Dusk.X, UP, Dusk.Z).level(), null);
		Vec3 middle = new Vec3(Dusk.X, DOWN + 1.0, Dusk.Z);
		s.sound("ship.power_down", middle, 1.2F, 1.1F);
		s.sound("voyage.winch", middle.add(0.0, 7.0, 0.0), 1.5F, 0.7F);

		for (int i = 0; i < 4; i++) {
			double angle = Math.toRadians(45.0 + i * 90.0);
			s.effect("sparks", new Vec3(Dusk.X - Math.sin(angle) * 5.0, DOWN + 0.4, Dusk.Z + Math.cos(angle) * 5.0), 0.8);
		}

		s.effect("dust", middle, 2.4);
		s.after(RISES, () -> {
			s.sound("voyage.door_heavy", middle.add(0.0, 9.0, 0.0), 1.2F, 0.7F);
			open(s);
		});
	}

	private static Actor moving(VoyageSession s, String variant, double y) {
		Actor cage = s.cast(MOVING, variant.isEmpty() ? "dusk_cage" : "dusk_cage:" + variant, new Where(Where.PLANET, new Vec3(Dusk.X, y, Dusk.Z), 0.0F));
		cage.radius = 0.0F;
		cage.attentive = false;
		return cage;
	}

	/** What lies there afterwards: where it fell, or (for whoever begins later) in the middle. */
	static void wreck(VoyageSession s) {
		if (s.actor("warden") instanceof Actor before && !before.hidden) {
			return;
		}

		Actor warden = s.cast("warden", "warden", Where.of("dusk.warden.middle"));
		warden.state = Warden.FLOOR | Warden.MOOD * 3 | Warden.DAMAGE * 3 | Warden.ARM << 4;
		warden.act("dead");
		warden.attentive = false;
		warden.safe = true;
	}
}
