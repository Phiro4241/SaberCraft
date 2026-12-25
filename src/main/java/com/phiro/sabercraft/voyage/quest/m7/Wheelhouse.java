package com.phiro.sabercraft.voyage.quest.m7;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Sit;

/** Phase 34: a talk between somebody at a ship's wheel and somebody on her dashboard who is as tall as a mug. */
public final class Wheelhouse {
	static final Vec3 AT = new Vec3(0.0, 120.0, 0.0);
	/** Her middle over her feet, and the eye of the one who sits at the wheel, over her middle. */
	private static final double HIGH = 2.3;
	private static final Where SEAT = Where.space(AT.x, AT.y + HIGH + 1.22 - 0.98, AT.z + 0.22, 0.0F);

	private Wheelhouse() {
	}

	static Actor thing(VoyageSession s, String key, String look, Where where) {
		Actor thing = s.cast(key, look, where);
		thing.attentive = false;
		return thing;
	}

	/** What hangs about up there. */
	static void sky(VoyageSession s) {
		thing(s, "m7.hulk.1", "hulk:1", Where.space(-150.0, 96.0, 330.0, 64.0F)).roll = 24.0F;
		thing(s, "m7.hulk.2", "hulk:1", Where.space(210.0, 150.0, 420.0, -40.0F)).roll = -38.0F;
		thing(s, "m7.fence.1", "fence", Where.space(330.0, 40.0, 560.0, 0.0F));
		thing(s, "m7.fence.2", "fence", Where.space(180.0, 40.0, 640.0, 0.0F));
		thing(s, "m7.fence.3", "fence", Where.space(20.0, 40.0, 690.0, 0.0F));
	}

	static Actor ship(VoyageSession s, boolean inside) {
		Actor ship = thing(s, Cove7.SHIP, "petrel:0", Where.space(AT.x, AT.y, AT.z, 0.0F));
		ship.state = inside ? 2 | 128 : 2;
		ship.progress = 0.05F;
		return ship;
	}

	public static void enter(VoyageSession s) {
		Kit.hands(s, false);
		sky(s);
		ship(s, true);
		Sit.down(s, SEAT);
		Actor vane = s.cast("vane", "echo:vane", Where.space(AT.x + 0.21, AT.y + HIGH + 0.745, AT.z + 1.52, 168.0F));
		vane.attentive = false;
		vane.scale = 0.19F;
		vane.state = 64;
		vane.act("");
		s.after(s.restored() ? 40 : 26, () -> s.talk("m7.vane", s::next, "vane", "mira"));
	}

	/** Nothing under the feet, and nothing that pulls. */
	public static void tick(VoyageSession s) {
		if (!s.on(Where.SPACE) || s.filming()) {
			return;
		}

		ServerPlayer player = s.player();
		player.noPhysics = true;
		player.setDeltaMovement(Vec3.ZERO);
		player.resetFallDistance();
		player.connection.resetFlyingTicks();

		if (s.pos().distanceToSqr(SEAT.at()) > 0.5) {
			Sit.down(s, SEAT);
		}

		if (s.every("m7.creak", 240)) {
			s.sound("voyage.rope_creak", s.eye(), 0.25F, 0.8F);
		}
	}

	public static void leave(VoyageSession s) {
		Sit.up(s);
		s.player().noPhysics = false;
	}
}
