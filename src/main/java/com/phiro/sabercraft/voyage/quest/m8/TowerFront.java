package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.story.StoryDifficulty;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Battle;
import com.phiro.sabercraft.voyage.fight.Mate;
import com.phiro.sabercraft.voyage.force.Movable;
import com.phiro.sabercraft.voyage.quest.Side;

/**
 * Phase 34: the third front: the foot of the bell tower. What they have put there ticks, faster and
 * faster; the well is deep enough for it. Whoever put it there is not going to be fetched any more.
 */
final class TowerFront {
	/** Something that ticks: where it lies, and how long it has. */
	private record Charge(String id, Where at, int ticks) {
	}

	private static final List<Charge> CHARGES = List.of(
			new Charge("a", Where.map(270.2, 87.0, 245.6, 0.0F), 1150),
			new Charge("b", Where.map(270.6, 86.0, 252.6, 40.0F), 1700),
			new Charge("c", Where.map(266.4, 87.0, 241.8, 80.0F), 1450));
	/** Where his men are when it begins. */
	private static final List<Where> STARTS = List.of(Where.map(272.8, 86.0, 251.6, -90.0F), Where.map(273.4, 87.0, 245.0, -90.0F), Where.map(269.6, 86.0, 254.6, -90.0F));
	/** Where he sits when it is over: at the foot of the tower, and the player and Kestrel before him. */
	private static final Where SITS = Where.map(271.6, 87.0, 249.4, 180.0F);
	private static final Where FACES = Where.map(271.3, 87.0, 246.8, 0.0F);
	private static final Where BESIDE = Where.map(273.4, 87.0, 247.4, 42.0F);
	private static final Where WELL = Where.of("town.well");
	/** The side nobody has looked at. */
	private static final Vec3 BACK = new Vec3(255.4, 91.0, 255.0);

	private static final Vec3 BELL = Where.of("town.tower.bell").at();

	private TowerFront() {
	}

	static void stages(Quest quest) {
		Night.at(quest, "tower", 22.7, Night.KNEE - 0.03F)
				.at(s -> Where.map(279.4, 87.0, 238.4, 60.0F))
				.armed()
				.music("music.voyage_fight_2")
				.goal(TowerFront::way)
				.enter(TowerFront::begin)
				.part("charges", s -> s.has("tmp.m8.quiet"))
				.part("men", s -> Fights.cleared(s, "m8.t"))
				.tick(TowerFront::tick)
				.until(s -> s.has("tmp.m8.stands") && !s.talking());
	}

	/** With a barricade in their way they only got two of them as far as this. */
	private static List<Charge> charges(VoyageSession s) {
		return s.has("c2.barricades") ? CHARGES.subList(0, 2) : CHARGES;
	}

	private static void begin(VoyageSession s) {
		Town.clear(s);
		Night.lamps(s, true);

		if (s.restored() || STARTS.stream().noneMatch(at -> Battle.watched(s, at.at())) && CHARGES.stream().noneMatch(charge -> Battle.watched(s, charge.at.at()))) {
			lay(s);
		} else {
			// (Whoever looks that way just now does not see them turn up out of nothing.)
			s.unseen(() -> lay(s));
		}
	}

	private static void lay(VoyageSession s) {
		s.set("tmp.m8.laid");

		for (Charge charge : charges(s)) {
			Movable movable = Force.movable(s, "m8.charge." + charge.id, "prop:canisters", charge.at, 0.6).size(0.5, 0.9);
			movable.actor.attentive = false;
			movable.to(WELL, x -> drowned(x, charge));
			s.timer("m8.fuse." + charge.id, charge.ticks + (Night.help(s) ? 500 : 0));
		}

		Actor vosk = Fights.foe(s, "m8.vosk", "officer", "officer:2", Where.map(271.6, 87.0, 248.4, -90.0F));
		vosk.named("who.m8.officer");
		Fights.group(vosk, "m8.t");
		Fights.tough(vosk, Night.help(s) ? 1.2F : 1.6F, 1.0F);
		// (He sends the others first.)
		Fights.calm(vosk);
		// (They still have their backs turned: long enough to get hold of the first of the charges.)
		Fights.truce(s, 80);
		Fights.wave(s, "m8.t", "shock", 1, STARTS.subList(0, 1));
		Fights.wave(s, "m8.t", "storm", Night.help(s) ? 1 : 2, STARTS.subList(1, 3));
		Night.posted(s, "mira", Where.map(282.2, 87.0, 239.8, 60.0F));
		s.overhear("mira", "m8.tower.1");
		Night.vial(s, 2, 200);
		Where hatch = Where.map(277.5, 87.0, 247.6, 90.0F);

		if (s.restored()) {
			// (Begun again she is there from the first picture on: nobody has walked anywhere yet that she could come from.)
			Night.posted(s, "kestrel", hatch);
		}

		s.after(90, () -> {
			// Out of a roof hatch, with her tools between her teeth.
			Night.posted(s, "kestrel", hatch);
			s.bark("kestrel", "m8.tower.2");
			s.after(70, () -> s.hint("hint.m8.well"));
		});
	}

	/**
	 * Kestrel sees to the last of them by herself, and then to the others as well, one after the other,
	 * once there is nobody left who shoots at her (or it has gone wrong here before).
	 */
	private static void works(VoyageSession s) {
		Mate kestrel = Companions.mate(s, "kestrel");

		if (s.age() < 240 || kestrel != null && kestrel.busy()) {
			return;
		}

		Charge next = null;

		for (Charge charge : charges(s)) {
			Movable movable = Force.movable(s, "m8.charge." + charge.id);

			if (movable != null && !movable.held() && !movable.placed() && !s.has("tmp.m8.gone." + charge.id)
					&& (charge.id.equals("b") || next == null && (Night.help(s) || Fights.alive(s, "m8.t") == 0))) {
				next = charge;
			}
		}

		if (next == null) {
			return;
		}

		Charge charge = next;
		Vec3 at = Force.movable(s, "m8.charge." + charge.id).actor.pos();
		Companions.task(s, "kestrel", new Where(Where.PLANET, at.add(1.1, 0.0, 0.2), 90.0F), "repair", s.difficulty() == StoryDifficulty.EASY ? 160 : 260, () -> {
			Movable movable = Force.movable(s, "m8.charge." + charge.id);

			// (Somebody has carried it off from under her hands: then it is in good hands.)
			if (movable == null || movable.held() || movable.actor.pos().distanceTo(at) > 2.0 || s.has("tmp.m8.gone." + charge.id)) {
				return;
			}

			s.set("tmp.m8.gone." + charge.id);
			s.sound("voyage.game_ok", movable.actor.pos(), 1.4F, 1.0F);

			if (s.add("tmp.m8.off", 1) == 1) {
				s.bark("kestrel", "m8.tower.3");
			}
		});
	}

	/** As long as somebody carries one of their own charges through the air, none of them shoots at it. */
	private static void carried(VoyageSession s) {
		boolean carries = false;

		for (Charge charge : charges(s)) {
			Movable movable = Force.movable(s, "m8.charge." + charge.id);
			carries |= movable != null && movable.held() && !s.has("tmp.m8.gone." + charge.id);
		}

		if (carries) {
			Fights.truce(s, 16);
		}

		if (carries != s.has("tmp.m8.carries")) {
			s.set("tmp.m8.carries", carries);
			int said = s.count("tmp.m8.shouts");
			Actor one = shouts(s);

			if (one != null && said < 2 && (carries || said == 1)) {
				s.add("tmp.m8.shouts", 1);
				s.overhear(one.key, carries ? "m8.tower.ours" : "m8.tower.now");
			}
		}
	}

	/** One of them who is on his feet. */
	private static @Nullable Actor shouts(VoyageSession s) {
		for (int i = 1; i <= 5; i++) {
			Actor one = s.actor("m8.t.w" + i);

			if (one != null && !one.down()) {
				return one;
			}
		}

		return null;
	}

	private static void drowned(VoyageSession s, Charge charge) {
		if (s.has("tmp.m8.gone." + charge.id)) {
			return;
		}

		s.set("tmp.m8.gone." + charge.id);
		s.after(8, () -> {
			s.dismiss("m8.charge." + charge.id);
			s.sound("voyage.flight_blast", WELL.at().add(0.0, -4.0, 0.0), 2.4F, 0.6F);
			s.effect("dust", WELL.at().add(0.0, 1.6, 0.0), 3.0);
			s.shake(0.5, 18);
			// (Everybody has to look at that first.)
			Fights.truce(s, 45);
		});
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		Vec3 best = null;

		for (Charge charge : charges(s)) {
			Movable movable = Force.movable(s, "m8.charge." + charge.id);

			if (movable != null && !s.has("tmp.m8.gone." + charge.id)) {
				if (movable.held()) {
					return WELL.at().add(0.0, 2.4, 0.0);
				}

				Vec3 at = movable.actor.pos().add(0.0, 1.8, 0.0);

				if (best == null || s.pos().distanceToSqr(at) < s.pos().distanceToSqr(best)) {
					best = at;
				}
			}
		}

		return best;
	}

	private static void tick(VoyageSession s) {
		if (!s.has("tmp.m8.laid")) {
			return;
		}

		boolean all = true;

		for (Charge charge : charges(s)) {
			if (s.has("tmp.m8.gone." + charge.id)) {
				continue;
			}

			all = false;
			Movable movable = Force.movable(s, "m8.charge." + charge.id);

			if (movable == null) {
				continue;
			}

			int left = s.left("m8.fuse." + charge.id);

			if (s.every("m8.tick." + charge.id, left > 700 ? 40 : left > 300 ? 20 : left > 120 ? 10 : 5)) {
				s.sound("voyage.ui_tick", movable.actor.pos().add(0.0, 0.8, 0.0), 1.6F, left > 300 ? 0.9F : 1.3F);
				s.effect("electric", movable.actor.pos().add(0.0, 1.0, 0.0), 0.12);
			}

			if (left <= 0) {
				blows(s, charge, movable);
			}
		}

		if (all && !s.has("tmp.m8.quiet")) {
			s.set("tmp.m8.quiet");
		}

		carried(s);
		works(s);

		Actor vosk = s.actor("m8.vosk");

		if (vosk != null && !vosk.down() && !s.has("tmp.m8.himself") && (Fights.alive(s, "m8.t") <= 2 && s.age() > 40 || vosk.health < vosk.maxHealth || s.age() > 700)) {
			s.set("tmp.m8.himself");
			Fights.attack(vosk);
		}

		if (vosk != null && vosk.down()) {
			// (He still has something to say: he stays where he lies, however long the rest takes.)
			vosk.remember("fell", 0.0);
		}

		if (all && Fights.cleared(s, "m8.t") && !s.has("tmp.m8.word")) {
			s.set("tmp.m8.word");
			s.music("none");

			if (vosk == null) {
				s.after(60, () -> last(s));
				return;
			}

			// He sits up; there is nothing left for him to do. (Wherever he fell and wherever the player is: in a moment of
			// black they are where the two see each other.)
			s.after(50, () -> s.unseen(() -> beaten(s, vosk)));
			s.after(90, () -> s.talk("m8.vosk", () -> last(s), "m8.vosk", "mira", "kestrel"));
		}
	}

	private static void beaten(VoyageSession s, Actor vosk) {
		for (Actor actor : List.copyOf(s.actors())) {
			if (actor.down() && actor.key.startsWith("m8.t.") && (actor.distance(SITS.at()) < 2.4 || actor.distance(FACES.at()) < 1.6 || actor.distance(BESIDE.at()) < 1.6)) {
				s.dismiss(actor.key);
			}
		}

		Fights.rest(s, vosk);
		vosk.at(SITS);
		vosk.pose(Actor.Pose.GROUND);
		vosk.talks = true;
		s.put(FACES);

		if (s.actor("kestrel") != null) {
			s.actor("kestrel").at(BESIDE);
			Companions.stay(s, "kestrel", BESIDE);
		}
	}

	private static void blows(VoyageSession s, Charge charge, Movable movable) {
		s.set("tmp.m8.gone." + charge.id);
		Vec3 at = movable.actor.pos();
		s.dismiss("m8.charge." + charge.id);
		s.effect("blast", at.add(0.0, 1.0, 0.0), 2.4);
		s.sound("voyage.flight_blast", at, 3.0F, 0.8F);
		s.shake(1.0, 26);

		if (s.near(at, 5.0)) {
			s.player().hurtServer(s.level(), s.player().damageSources().magic(), 8.0F);
		}

		if (at.distanceTo(Where.of("town.tower.foot").at()) < 12.0 && s.add("tmp.m8.hits", 1) >= 2) {
			s.fail("fail.m8.tower");
		}
	}

	/** One of them nobody has counted. */
	private static void last(VoyageSession s) {
		s.after(24, () -> {
			s.effect("blast", BACK, 3.0);
			s.sound("voyage.flight_blast", BACK, 4.0F, 0.7F);
			s.shake(1.0, 26);
			// (From here on there is a hole in the wall at the tower's back.)
			s.show(TowerFall.CRACKED, true);
			s.effect("debris", BACK.add(0.6, 1.6, -0.6), 3.0);
			s.effect("dust", BACK.add(0.0, 1.0, 0.0), 4.0);
		});
		s.after(34, () -> s.sound("voyage.rubble_fall", BACK, 4.0F, 0.9F));
		s.after(52, () -> s.sound("voyage.tower_groan", BELL, 5.0F, 1.1F));
		s.after(86, () -> s.overhear("oswin", "m8.tower.4"));
		s.after(96, () -> Night.bell(s, 1));
		s.after(150, () -> s.bark("kestrel", "m8.tower.5"));
		s.after(236, () -> {
			// (From where he stands, if he has fought here; else from round a corner.)
			Actor here = s.actor("marl");
			Actor marl = s.cast("marl", here != null && !here.hidden && !here.down() && Where.PLANET.equals(here.place) && here.distance(s.pos()) < 30.0 ? here.where()
					: Side.unseen(s, Where.map(280.4, 87.0, 256.0, 10.0F), s.pos()));
			marl.hold("lantern");
			Vec3 me = s.pos();
			s.walk(marl, new Where(Where.PLANET, me.add(marl.pos().subtract(me).normalize().scale(2.6)), Float.NaN), 5.0, null);
			s.after(30, () -> s.overhear("marl", "m8.tower.6"));
			s.after(110, () -> s.set("tmp.m8.stands"));
		});
	}
}
