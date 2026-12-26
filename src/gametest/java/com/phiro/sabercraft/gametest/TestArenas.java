package com.phiro.sabercraft.gametest;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.CrabMother;
import com.phiro.sabercraft.voyage.fight.OldTooth;
import com.phiro.sabercraft.voyage.fight.Warden;

/** Phase 34: bare arenas on flat ground for the great beasts, until their places on the map are built. */
final class TestArenas {
	/** What of them still stands, for the bot (it sees them). */
	static final List<Vec3> PILLARS = new ArrayList<>();
	/** The last one who fought there. */
	static CrabMother mother;

	private TestArenas() {
	}

	/** Pillars of stone, 2 wide and 5 high, or gone. */
	private static void pillar(VoyageSession s, Vec3 at, boolean stands) {
		BlockPos foot = BlockPos.containing(s.world(at.add(-0.5, 0.2, -0.5)));

		for (int i = 0; i < 20; i++) {
			s.level().setBlock(foot.offset(i & 1, i / 4, i >> 1 & 1), stands ? Blocks.CALCITE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
		}

		// (The ways are found anew.)
		s.showNow("test.pillar", stands);
	}

	static void duel(VoyageSession s, String kind, int phase) {
		Kit.hands(s, true);
		Vec3 look = Vec3.directionFromRotation(0.0F, s.player().getYRot());
		Vec3 ahead = s.pos().add(look.scale(9.0));
		double floor = s.ways(s.place()).floor(ahead.x, ahead.y, ahead.z, 4.0);
		Vec3 middle = new Vec3(ahead.x, Double.isNaN(floor) ? ahead.y : floor, ahead.z);
		Where at = new Where(s.place(), middle, s.player().getYRot() + 180.0F);

		for (Vec3 old : PILLARS) {
			pillar(s, old, false);
		}

		PILLARS.clear();

		switch (kind) {
			case "crab" -> {
				Actor actor = s.cast("boss", "crabmother", at);
				CrabMother boss = new CrabMother(s, actor);
				mother = boss;

				for (int i = 0; i < 6; i++) {
					double a = (i + 0.5) * Math.PI / 3.0;
					Vec3 foot = new Vec3(Math.floor(middle.x + Math.cos(a) * 9.5), middle.y, Math.floor(middle.z + Math.sin(a) * 9.5));
					pillar(s, foot, true);
					PILLARS.add(foot);
					boss.pillar(foot, 1.2, x -> {
						PILLARS.remove(foot);
						pillar(x, foot, false);
					});
				}

				boss.arena(middle, 14.0).from(phase).beaten(x -> x.set("tmp.won")).begin(s, "who.crabmother");
			}
			case "warden" -> {
				Actor actor = s.cast("boss", "warden", at.step(8.5, 0.0, 0.0));
				Warden boss = new Warden(s, actor).rail(12.0, 8.5).cage(8.0);

				for (int i = 0; i < 4; i++) {
					double a = (i + 0.5) * Math.PI / 2.0;
					Vec3 foot = middle.add(Math.cos(a) * 12.5, 0.0, Math.sin(a) * 12.5);
					double under = s.ways(s.place()).floor(foot.x, foot.y, foot.z, 3.0);
					boss.anchor(new Where(s.place(), new Vec3(foot.x, Double.isNaN(under) ? foot.y : under, foot.z), 0.0F), null);
				}

				boss.arena(middle, 15.0).from(phase).beaten(x -> x.set("tmp.won")).begin(s, "who.warden");
			}
			default -> new OldTooth(s, s.cast("boss", "oldtooth", at)).arena(middle, 15.0).from(phase).beaten(x -> x.set("tmp.won")).begin(s, "who.oldtooth");
		}
	}
}
