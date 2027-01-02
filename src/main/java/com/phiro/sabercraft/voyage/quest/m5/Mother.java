package com.phiro.sabercraft.voyage.quest.m5;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.CrabMother;
import com.phiro.sabercraft.voyage.fight.Healing;

/** Phase 34: whoever lives between the halls and the ring, what she guards, and what becomes of her. */
public final class Mother {
	/** Where she drags herself to in the end: before what lies in the hollow. */
	static final Where LAST = Where.map(757.4, 20.0, 372.8, 60.0F);
	private static final Vec3 TUNNEL = new Vec3(749.4, 20.0, 402.0);

	private @Nullable CrabMother fight;

	private Mother() {
	}

	private static Mother of(VoyageSession s) {
		return s.data(Mother.class, Mother::new);
	}

	public static void enter(VoyageSession s) {
		s.show("ruin.door3.open", true);
		Actor actor = s.cast("mother", "crabmother", Where.of("ruin.arena").facing(180.0F));
		actor.safe = true;
		actor.attentive = false;
		actor.act("sleep");
		Healing.place(s, "m5.bacta", Where.map(751.0, 20.0, 362.0, 0.0F));

		if (s.has("m5.mother.met")) {
			s.after(16, () -> begins(s));
		}
	}

	public static void tick(VoyageSession s) {
		if (!s.has("m5.mother.met") && s.pos().y < 21.5 && s.pos().z > 364.6 && s.pos().z < 390.0) {
			s.set("m5.mother.met");
			s.film("m5.mother", Mother::begins);
		}

		CrabMother fight = of(s).fight;

		// (Whoever has to begin again begins with the part they had got to.)
		if (fight != null && fight.phase() > s.count("m5.mother.phase")) {
			s.count("m5.mother.phase", fight.phase());
		}
	}

	private static void begins(VoyageSession s) {
		Actor actor = s.actor("mother");

		if (actor == null || of(s).fight != null) {
			return;
		}

		actor.act("");
		heaps(s, true);
		CrabMother fight = new CrabMother(s, actor);

		for (int i = 1; i <= 6; i++) {
			int pillar = i;
			double a = Math.toRadians((i - 1) * 60 + 30);
			fight.pillar(new Vec3(752.5 + Math.sin(a) * 8.8, 20.0, 378.5 + Math.cos(a) * 8.8), 1.2, x -> x.showNow("ruin.pillar." + pillar + ".broken", true));
		}

		fight.arena(Where.of("ruin.arena").at(), 14.0).beaten(Mother::beaten);

		if (s.count("m5.mother.phase") > 1) {
			fight.from(s.count("m5.mother.phase"));
		}

		of(s).fight = fight;
		fight.begin(s, "who.crabmother");
	}

	/** The ways out of her cave: stones come down before them when she rears up, and give way again when she falls. Seen and heard, unless it has been so for long. */
	private static void heaps(VoyageSession s, boolean shut) {
		boolean was = s.has("tmp.w.ruin.arena.shut");
		s.showNow("ruin.arena.shut", shut);

		if (was != shut && !s.restored()) {
			for (Vec3 at : List.of(new Vec3(752.5, 21.0, 364.0), new Vec3(741.0, 21.0, 372.0), new Vec3(752.0, 21.0, 396.5))) {
				s.effect("rubble", at, 3.4);
				s.sound("voyage.rubble_fall", at, 0.9F, shut ? 0.9F : 1.1F);
			}
		}
	}

	private static void beaten(VoyageSession s) {
		s.overMusic("none");
		s.after(56, () -> s.next("m5", "mother"));
	}

	// --- Afterwards --------------------------------------------------------------------------------------------------------

	/** She has crept before the hollow and gets no further. Nobody says what is to be done. */
	public static void falls(VoyageSession s) {
		// (Whoever left in the middle of what follows is asked again.)
		s.unset("c2.mother.spared");
		s.unset("c2.mother.killed");
		heaps(s, false);
		s.overMusic("none");
		Actor actor = s.actor("mother");

		if (actor == null) {
			actor = s.cast("mother", "crabmother", LAST);
			lies(s, actor);
			return;
		}

		Actor she = actor;
		she.brain = null;
		she.safe = true;
		she.state &= ~(CrabMother.OVER | CrabMother.BARE | CrabMother.UNDER);
		she.act("");
		s.sound("voyage.mother_step", she.pos(), 1.0F, 0.8F);
		double far = she.pos().distanceTo(LAST.at());

		if (far > 1.0) {
			she.state |= CrabMother.SIDLES;
			s.walk(she, LAST, Math.max(1.6, far / 4.0), () -> lies(s, she));
			// (Should anything be in her way, she gets no further than there.)
			s.after(160, () -> {
				if (!she.act.equals("stunned") && !s.has("c2.mother.spared") && !s.has("c2.mother.killed")) {
					she.stop();
					lies(s, she);
				}
			});
		} else {
			lies(s, she);
		}
	}

	private static void lies(VoyageSession s, Actor she) {
		if (she.act.equals("stunned")) {
			return;
		}

		she.state &= ~CrabMother.SIDLES;
		she.act("stunned");
		she.solid = true;
		s.sound("voyage.crab_slam", she.pos(), 0.9F, 0.6F);
		s.effect("dust", she.pos(), 2.0);
		s.count("tmp.swing", s.time());
		s.spot("m5.lower", she.pos().add(0.0, 1.9, 0.0)).text("m5.lower").radius(2.2F).reach(6.5F).hold(30).then(Mother::spare);
		s.after(26, () -> s.bark("me", "m5.mother.eggs"));
		s.after(130, () -> s.hint("m5.mother.hint"));
	}

	public static void mercy(VoyageSession s) {
		Actor she = s.actor("mother");

		if (she == null || !she.act.equals("stunned") || s.has("c2.mother.spared") || s.has("c2.mother.killed")) {
			return;
		}

		she.lookAt(s.eye(), 1.2F, true);

		if (s.time() % 44 == 0) {
			s.sound("voyage.breath", she.eye(), 1.2F, 0.45F);
		}

		// (The last blow of the fight is not the answer.)
		boolean swings = s.player().swinging && Kit.drawn(s);

		if (swings && s.time() - s.count("tmp.swing") > 34 && s.pos().distanceTo(she.pos()) < 5.6 && ahead(s, she)) {
			kill(s);
		}
	}

	private static boolean ahead(VoyageSession s, Actor she) {
		Vec3 to = she.pos().add(0.0, 1.6, 0.0).subtract(s.eye()).normalize();
		return to.dot(s.player().getLookAngle()) > 0.55;
	}

	private static void spare(VoyageSession s) {
		s.unspot("m5.lower");
		s.set("c2.mother.spared");
		s.film("m5.spared", x -> {
			Actor she = x.actor("mother");

			if (she != null) {
				she.solid = false;
				// (She goes to her own way out, sideways; nobody has to wait for it.)
				CrabMother gone = of(x).fight != null ? of(x).fight : new CrabMother(x, she);
				gone.leaves(x, TUNNEL, null);
			}

			x.resonance(1);
			x.after(70, () -> x.next("m5", "mercy"));
		});
	}

	private static void kill(VoyageSession s) {
		s.unspot("m5.lower");
		s.set("c2.mother.killed");
		s.film("m5.killed", x -> x.after(40, () -> x.next("m5", "mercy")));
	}

	/** Behind the black before a film: she lies where its pictures look for her. */
	static void before(VoyageSession s) {
		Actor she = s.actor("mother");

		if (she != null && she.pos().distanceTo(LAST.at()) > 0.3) {
			she.at(LAST);
		}
	}

	/** For the film: she lies still. */
	static void dead(VoyageSession s) {
		Actor she = s.actor("mother");

		if (she != null) {
			she.brain = null;
			she.state &= ~(CrabMother.OVER | CrabMother.BARE | CrabMother.UNDER);
			she.act("dead");
		}
	}
}
