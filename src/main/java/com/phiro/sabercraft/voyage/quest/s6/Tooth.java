package com.phiro.sabercraft.voyage.quest.s6;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Lamps;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.OldTooth;

/**
 * Phase 34: the beast behind the ribs. It can be beaten. Once the old net has torn it can also be let go: a lamp that burns, the blade out, and the nerve to
 * stand still while it makes up its mind.
 */
public final class Tooth {
	private static final Vec3 DEN = new Vec3(600.5, 44.0, 684.5);
	private static final int CALM = 70;

	private static final class Kept {
		@Nullable OldTooth boss;
		int calm;
		int since;
		boolean told;
		boolean over;
	}

	private Tooth() {
	}

	public static void begins(VoyageSession s) {
		Kept kept = s.data(Kept.class, Kept::new);
		kept.calm = 0;
		kept.since = 0;
		kept.told = false;
		kept.over = false;
		Lamps.clear(s, "ribs.den.lamp.");
		// (Where the film has left it, if somebody has seen that.)
		Where from = s.actor("oldtooth") instanceof Actor seen && !s.restored() && seen.pos().distanceTo(FilmsS6.OUT.at()) < 3.0 ? new Where(Where.PLANET, seen.pos(), seen.yaw) : Where.of("ribs.den.hole");
		Actor beast = s.cast("oldtooth", "oldtooth", from);
		OldTooth boss = new OldTooth(s, beast);
		boss.arena(DEN, 16.0).turn(2, x -> tears(x, kept)).beaten(x -> falls(x, kept));
		kept.boss = boss;
		boss.begin(s, "who.oldtooth");
	}

	private static void tears(VoyageSession s, Kept kept) {
		kept.since = s.age();
		s.set("tmp.s6.torn");
		net(s, kept.boss != null && kept.boss.fell() != null ? kept.boss.fell() : s.actor("oldtooth") instanceof Actor beast ? beast.pos() : DEN);
		s.after(26, () -> Finds.say(s, "s6.b.net"));
	}

	/** The net where it fell (near the middle, so that one finds it). */
	private static void net(VoyageSession s, Vec3 at) {
		Vec3 to = at.subtract(DEN);
		double far = Math.hypot(to.x, to.z);
		Vec3 lies = far > 8.0 ? DEN.add(to.x / far * 8.0, 0.0, to.z / far * 8.0) : new Vec3(at.x, DEN.y, at.z);
		Actor net = s.cast("s6.net", "prop:net_heap:1", new Where(Where.PLANET, lies, 40.0F));
		net.attentive = false;
		net.name = "";
	}

	private static void falls(VoyageSession s, Kept kept) {
		kept.over = true;
		s.set("s6.b.dead");
		s.after(50, () -> Finds.say(s, "s6.b.falls"));
		s.after(110, s::next);
	}

	public static void tick(VoyageSession s) {
		Kept kept = s.data(Kept.class, Kept::new);
		OldTooth boss = kept.boss;
		Actor beast = s.actor("oldtooth");

		if (boss == null || beast == null || kept.over || boss.phase() < 2 || kept.since == 0 || s.age() - kept.since < 60) {
			return;
		}

		if (!kept.told && s.age() - kept.since > 170) {
			kept.told = true;
			Finds.say(s, "s6.b.calm");
		}

		boolean light = s.has("tmp.lamp") || Lamps.lit(s, "ribs.den.lamp.", 6) > 0;

		if (Kit.drawn(s) || !light) {
			kept.calm = Math.max(0, kept.calm - 3);
			return;
		}

		kept.calm++;

		if (kept.calm == 14) {
			// It has seen that nobody strikes any more; it wants to look at that.
			boss.halt();
			beast.act("stalk");
			beast.stop();
			Finds.say(s, "s6.b.slows");
			s.sound("voyage.jaw_growl", beast.eye(), 0.8F, 0.5F);
		}

		if (kept.calm > 14) {
			beast.lookAt(s.eye(), 5.0F, false);
		}

		if (kept.calm >= CALM) {
			kept.over = true;
			goes(s, beast, boss);
		}
	}

	/** One struck after all: it goes on. */
	public static boolean waits(VoyageSession s) {
		Kept kept = s.data(Kept.class, Kept::new);
		return !kept.over && kept.calm > 14;
	}

	private static void goes(VoyageSession s, Actor beast, OldTooth boss) {
		boss.leaves(s);
		s.set("s6.b.free");
		s.music("music.voyage_lullaby");
		Vec3 to = s.pos().add(beast.pos().subtract(s.pos()).multiply(1.0, 0.0, 1.0).normalize().scale(4.4));
		s.walk(beast, new Where(Where.PLANET, to, Where.look(to, s.pos())), 1.6, () -> {
			beast.act("sniff");
			s.sound("voyage.breath", beast.eye(), 0.9F, 0.6F);
			s.after(50, () -> {
				Finds.say(s, "s6.b.goes");
				beast.act("");
				s.walk(beast, Where.of("ribs.den.hole"), 1.5, null);
				s.after(130, s::next);
			});
		});
	}

	/** Afterwards: what is left there. */
	public static void after(VoyageSession s) {
		if (s.actor("s6.net") == null) {
			net(s, DEN.add(2.0, 0.0, 3.0));
		}

		if (s.has("s6.b.free")) {
			Actor beast = s.cast("oldtooth", "oldtooth", Where.of("ribs.den.hole"));
			beast.state |= OldTooth.FREE;
			beast.attentive = false;
			beast.act("sleep");
		}
	}
}
