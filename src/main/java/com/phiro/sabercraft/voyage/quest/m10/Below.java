package com.phiro.sabercraft.voyage.quest.m10;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Battle;
import com.phiro.sabercraft.voyage.fight.CrabMother;
import com.phiro.sabercraft.voyage.fight.Healing;
import com.phiro.sabercraft.voyage.quest.m9.Dusk;

/** Phase 34: from the lift's foot to the ring: past a gate that is no more, or through one that is guarded. */
public final class Below {
	private static final String ID = Quay.ID;
	static final Where FOOT = Where.map(659.5, 21.0, 306.0, -80.0F);
	/** Behind the hole in the wall, where one has the whole ring before one's eyes. */
	private static final Vec3 INSIDE = new Vec3(668.5, 20.6, 337.5);

	private Below() {
	}

	/** Whether she lives, and remembers. */
	static boolean spared(VoyageSession s) {
		return !s.has("c2.mother.killed");
	}

	public static void stages(Quest quest) {
		quest.stage("down")
				.at(s -> FOOT)
				.silent()
				.held()
				.hour(5.95, true)
				.tide(Quay.TIDE)
				.enter(s -> {
					s.showNow("choir.gate.lamps", true);
					holders(s, true);
					s.film(RingFilms.down(s), x -> x.go(ID, spared(x) ? "way" : "guard"));
				});

		quest.stage("way")
				.at(s -> FOOT)
				.goal(s -> s.has("w.choir.wall.broken") ? s.pos().z < 320.0 ? new Vec3(657.6, 22.8, 321.0) : INSIDE : Where.of("choir.gate").at().add(0.0, 1.6, 0.0))
				.held()
				.hour(5.95, true)
				.tide(Quay.TIDE)
				.music("music.voyage_trench")
				.enter(s -> {
					s.show("choir.gate.open", false);
					s.show("choir.gate.fallen", true);
					s.show("choir.wall.broken", false);
					holders(s, false);
					s.showNow("choir.gate.lamps", true);
					trooper(s, Where.map(678.9, 20.0, 311.3, 90.0F));
				})
				.talk("trooper", "m10.trooper")
				.tick(s -> {
					if (within(s)) {
						// There is no guard for those who come through the wall.
						s.go(ID, "ring");
					} else if (!s.has("w.choir.wall.broken") && !s.has("tmp.m10.mother") && !s.talking() && s.near(Where.of("choir.gate").at(), 6.5)) {
						s.set("tmp.m10.mother");
						s.film("m10.mother", x -> {
							x.radio("kestrel", "m10.mother.4");
							Actor mother = x.actor("mother");

							if (mother != null) {
								mother.act("sleep");
							}
						});
					}
				});

		quest.stage("guard")
				.at(s -> FOOT)
				.goal(s -> s.has("tmp.m10.cleared") ? s.pos().z < 319.0 ? Where.of("choir.gate.in").at().add(0.0, 1.6, 0.0) : Where.of("choir.gate.in").at().add(0.0, 1.0, 6.5) : null)
				.held()
				.armed()
				.hour(5.95, true)
				.tide(Quay.TIDE)
				.enter(Below::guard)
				.tick(s -> {
					if (!s.has("tmp.m10.second")) {
						second(s);
					} else if (Fights.cleared(s, "m10.guard") && !s.has("tmp.m10.cleared")) {
						s.set("tmp.m10.cleared");
						s.music("music.voyage_trench");
						s.after(30, () -> cleared(s));
					}
				})
				.until(s -> s.has("tmp.m10.cleared") && within(s));
	}

	/** Inside the cave, wherever one came in. */
	private static boolean within(VoyageSession s) {
		Vec3 me = s.pos();
		return !s.talking() && Math.hypot(me.x - Ring.X, me.z - Ring.Z) < 35.5;
	}

	/** Those who hold the lift until the player is back. */
	static void holders(VoyageSession s, boolean film) {
		s.cast("kestrel", Where.map(655.6, 21.0, 301.6, -30.0F)).hold(film ? "spoon" : "pistol").act("lookout");
		s.cast("rorrak", Where.map(656.4, 21.0, 309.4, -70.0F)).act("crossed");

		if (Dusk.here(s, "tamsin")) {
			s.cast("tamsin", Where.map(654.6, 21.0, 307.0, -60.0F)).hold("rope");
		}

		if (Quay.haleRides(s)) {
			s.cast("hale", Where.map(654.4, 21.0, 299.2, -40.0F)).pose(Actor.Pose.GROUND);
		}
	}

	private static void trooper(VoyageSession s, Where where) {
		Actor trooper = s.cast("trooper", "prisoner:14", where);
		trooper.pose(Actor.Pose.GROUND).named("who.trooper");
	}

	private static void guard(VoyageSession s) {
		s.show("choir.gate.open", true);
		s.showNow("choir.gate.lamps", true);
		holders(s, false);

		if (s.restored()) {
			s.add("help.m10.guard", 1);
		}

		// (Whoever had to begin here again and again meets fewer of the best of them.)
		int fell = s.count("help.m10.guard");
		List<Where> posts = List.of(Where.map(688.7, 21.0, 308.4, 90.0F), Where.map(690.5, 21.0, 311.5, 90.0F), Where.map(692.2, 21.0, 306.8, 90.0F));

		for (int i = 0; i < posts.size(); i++) {
			Fights.group(Fights.attack(Fights.foe(s, "m10.g" + i, i == 1 ? "heavy" : i == 0 || fell > 1 ? "storm" : "elite", posts.get(i))), "m10.guard");
		}

		Healing.place(s, "m10.gate", Where.map(690.5, 21.0, 319.0, 0.0F));
		s.music("music.voyage_fight_2");
		s.after(16, () -> s.bark("m10.g1", "m10.gate.order"));
		s.after(45 * 20, () -> s.set("tmp.m10.long"));
		if (s.has("c2.fleet.wait")) {
			// Somebody kept their word up there.
			s.after(110, () -> {
				s.radio("rebel", "m10.gate.rebels");
				helper(s, "m10.r1", Where.map(662.0, 21.0, 303.0, -90.0F), Where.map(650.6, 21.0, 303.6, -90.0F));
				helper(s, "m10.r2", Where.map(662.6, 19.8, 306.6, -90.0F), Where.map(650.6, 21.0, 305.8, -90.0F));
			});
		} else {
			s.after(90, () -> helper(s, "rusk", Where.map(661.6, 21.0, 304.0, -90.0F), Where.map(650.6, 21.0, 304.6, -90.0F)));
		}

		s.after(60, () -> s.radio("kestrel", "m10.gate.open"));
	}

	/** Somebody who helps at the gate: there at once if the player looks elsewhere, else they come over from the lift, as soon as nobody would see them turn up. */
	private static void helper(VoyageSession s, String key, Where post, Where lift) {
		for (Where from : List.of(post, lift)) {
			if (!Battle.pictured(s, from.at())) {
				Fights.post(Fights.ally(s, key, "friend", from), post);
				return;
			}
		}

		s.after(4, () -> helper(s, key, post, lift));
	}

	/** The rest of the guard comes out of the gate once the first are down (the hard way: when one is left), or when it drags on. */
	private static void second(VoyageSession s) {
		int left = s.difficulty() == com.phiro.sabercraft.story.StoryDifficulty.HARD ? 1 : 0;

		if (s.has("tmp.m10.long") || Fights.alive(s, "m10.guard") <= left) {
			s.set("tmp.m10.second");
			Fights.wave(s, "m10.guard", "elite", s.count("help.m10.guard") > 0 ? 1 : 2, List.of(Where.of("choir.gate.in"), Where.map(692.5, 21.0, 323.0, 180.0F)));
			s.after(20, () -> order(s, 5));
		}
	}

	/** The first of them gives his order, as soon as he has come (he may still wait round the corner). */
	private static void order(VoyageSession s, int tries) {
		if (s.actor("m10.guard.w1") != null) {
			s.bark("m10.guard.w1", "m10.gate.order2");
		} else if (tries > 0) {
			s.after(14, () -> order(s, tries - 1));
		}
	}

	/** What the last of those who came along say when it is over there. */
	static void cleared(VoyageSession s) {
		if (s.has("c2.fleet.wait")) {
			s.radio("rebel", "m10.gate.done");
		} else {
			s.radio("rusk", "m10.gate.alone");
		}
	}

	static void calm(Actor mother) {
		mother.state &= ~(CrabMother.OVER | CrabMother.BARE | CrabMother.UNDER | CrabMother.SIDLES);
	}
}
