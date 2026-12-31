package com.phiro.sabercraft.voyage.quest.m8;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.story.StoryDifficulty;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the second front: the gate between the dock and the square. People press against it from
 * the one side, a lieutenant wants it shut, and a boy in a helmet has the key. Then those who came
 * with the shuttle.
 */
final class GateFront {
	private static final Where START = Where.map(281.8, 87.0, 241.4, -100.0F);
	/** The way through the gatehouse, and the field that shuts it. */
	private static final Vec3 GATE = new Vec3(299.6, 86.0, 238.5);
	/** Where all of them come by on their way in. */
	private static final Vec3 THROUGH = new Vec3(300.5, 86.0, 239.5);
	private static final Where DENN = Where.map(296.9, 86.0, 238.3, 90.0F);
	private static final Where VOSK = Where.map(293.4, 86.0, 239.8, 110.0F);
	/** His two men behind him: there to be seen while he talks, and the first to come when it is over. */
	private static final List<Where> MEN = List.of(Where.map(297.8, 86.0, 236.9, 90.0F), Where.map(295.0, 86.0, 240.6, 90.0F));
	/** The same and a third, who has kept his back to the wall of the passage. */
	private static final List<Where> THREE = List.of(MEN.get(0), MEN.get(1), Where.map(298.2, 86.0, 240.4, 90.0F));
	/** Where nothing bars the end of the market: from the quay through it, and into the backs of whoever holds the gate. */
	private static final List<Where> FLANK = List.of(Where.map(305.6, 86.0, 266.8, 90.0F), Where.map(306.4, 86.0, 274.6, 180.0F), Where.map(308.0, 86.0, 262.8, 90.0F));
	/** Where their shuttle comes down. */
	private static final Where STANDS = Where.map(314.5, 104.6, 202.0, 142.0F);
	/** From here one sees the two of them through the field. */
	private static final Vec3 TALK = new Vec3(290.4, 86.0, 238.6);
	/** What feeds the field: a box on the wall of the passage, on this side of it. */
	private static final Where FUSE = Where.map(293.5, 87.6, 236.5, 0.0F);
	/** Those who want in, and where they run then. */
	private static final List<String> LOOKS = List.of("woman:4", "child:12", "docker:6", "man:2", "old:4", "child:9", "farmer:1", "woman:7");
	private static final List<Where> IN = List.of(Where.map(292.0, 86.0, 239.4, 90.0F), Where.map(278.0, 87.0, 243.6, 90.0F), Where.of("town.market"), Night.SHELTER, Night.WITHIN);
	private static final Where BACK = Where.map(301.4, 86.0, 232.4, 0.0F);
	/** Up the stairs from the dock, round the corner: from the town side of the gate nobody sees them begin. */
	private static final List<Where> COME = List.of(Where.map(301.5, 86.0, 233.0, 0.0F), Where.map(305.5, 83.0, 232.6, 0.0F), Where.map(305.4, 83.0, 230.6, 0.0F));

	private GateFront() {
	}

	static void stages(Quest quest) {
		Night.at(quest, "gatehouse", 21.3, Night.EDGE + 0.02F)
				.at(s -> Where.map(308.0, 86.0, 262.8, 90.0F))
				.music("music.voyage_tide")
				.goal(s -> new Vec3(293.5, 88.6, 239.0))
				.enter(GateFront::shut)
				.tick(s -> {
					if (s.near(TALK, 5.4) && !s.has("tmp.m8.seen") && !s.talking()) {
						s.set("tmp.m8.seen");
						s.talk("m8.gatehouse", "denn", "m8.officer");
					}
				})
				.until(s -> (s.has("m8.gate.turned") || s.has("m8.gate.forced")) && !s.talking());

		Night.at(quest, "landing", 21.4, Night.EDGE + 0.03F)
				.at(s -> Where.map(283.0, 87.0, 239.8, -90.0F))
				.armed()
				.music("music.voyage_fight_1")
				.goal(s -> s.has("m8.gate.open") ? null : FUSE.at().add(0.0, 1.5, 0.0))
				.enter(GateFront::landing)
				.part("gate", "m8.gate.open")
				.tick(GateFront::fights)
				.until(s -> s.has("tmp.m8.beaten") && !s.talking());
	}

	/** The way is shut: a field between two posts, and those behind it. */
	private static void shut(VoyageSession s) {
		Town.clear(s);
		Night.lamps(s, true);
		field(s);
		Actor denn = s.cast("denn", DENN);
		denn.hold("");
		denn.act("");
		Actor officer = s.cast("m8.officer", "officer:2", VOSK).named("who.m8.officer");
		officer.hold("pistol");
		officer.act("point");
		Fights.waiting(s, "m8.g1", "storm", Night.wave(s, 2), MEN);
		waiting(s);
		Night.vial(s, 1, 130);

		// Over the roofs, with its lights on, so low that one ducks.
		if (!s.restored()) {
			Actor shuttle = Town.thing(s, "m8.shuttle", "shuttle", Where.map(420.0, 158.0, 266.0, 90.0F));
			s.sound("voyage.freighter_pass", Where.map(340.0, 110.0, 250.0, 0.0F).at(), 5.0F, 0.9F);
			shuttle.ride(Track.flight(420.0, 158.0, 266.0).to(75, 366.0, 134.0, 250.0).to(65, 332.0, 121.0, 226.0).to(70, STANDS.at().x, 116.0, STANDS.at().z).arrives(STANDS.yaw()).stops().lift(180, 280, STANDS.at().y - 116.0), () -> s.sound("voyage.ship_land", Where.of("town.dock.pad2").at(), 4.0F, 0.8F));
			s.after(50, () -> s.radio("kestrel", "m8.land.1"));
			s.after(s.has("c2.infirmary") ? 270 : 210, () -> s.radio("kestrel", "m8.land.2"));
		} else {
			Town.thing(s, "m8.shuttle", "shuttle", STANDS);
		}

		// Out of a cellar on the way.
		s.after(40, () -> s.sound("voyage.children_far", Where.of("town.cantina.door").at(), 1.4F, 0.9F));
	}

	private static void field(VoyageSession s) {
		Town.thing(s, "m8.fusebox", "prop:junction_box", FUSE);

		for (int i = 0; i < 3; i++) {
			Actor field = Town.thing(s, "m8.field." + i, "prop:gate_field", Where.map(GATE.x, GATE.y, 236.6 + i * 1.9, 90.0F));
			field.solid = true;
			field.body(0.95F, 2.6F);
		}
	}

	private static void waiting(VoyageSession s) {
		for (int i = 0; i < LOOKS.size(); i++) {
			Actor one = Town.thing(s, "m8.wait." + i, LOOKS.get(i), Town.ground(s, 301.2 + i % 2 * 0.65, 86.0, 236.2 + i / 2 * 1.25 + i % 2 * 0.62, 90.0F));
			one.act(i % 2 == 0 ? "beckon" : "knock");
			one.hold(i == 5 ? "doll" : i == 3 ? "basket" : "");
		}
	}

	private static void landing(VoyageSession s) {
		Night.lamps(s, true);

		if (s.actor("m8.shuttle") == null) {
			Town.thing(s, "m8.shuttle", "shuttle", STANDS);
		}

		if (!s.has("m8.gate.open")) {
			if (s.actor("m8.field.0") == null) {
				field(s);
				waiting(s);
			}

			Force.lever(s, "m8.fuse", FUSE.plus(0.0, 0.5, -0.1), GateFront::open);
		}

		Actor denn = s.actor("denn");

		if (denn == null) {
			denn = s.cast("denn", DENN);
		}

		// Their lieutenant does not fight himself as long as there is somebody he can send.
		Actor vosk = s.actor("m8.officer") == null ? s.cast("m8.officer", "officer:2", VOSK).named("who.m8.officer") : s.actor("m8.officer");
		vosk.talks = false;
		vosk.hold("pistol");
		vosk.act("point");
		s.after(10, () -> s.bark("m8.officer", "m8.land.5"));
		s.after(80, () -> s.walk(vosk, BACK, 4.4, () -> s.gone("m8.officer")));
		// (They have only just come round the corner: a moment to see the box and those behind the field.)
		Fights.truce(s, 80);
		Fights.wave(s, "m8.g1", "storm", Night.wave(s, 3), THREE);
		Night.posted(s, "rorrak", Where.map(284.4, 87.0, 241.4, -90.0F));

		if (Afternoon.tamsin(s)) {
			Night.posted(s, "tamsin", Where.map(281.8, 87.0, 236.4, -90.0F));
		}

		Night.defender(s, "marl", "", "thug", "hammer", Where.map(285.0, 87.0, 236.4, -90.0F));
		Fights.cover(s, "town.barricade.1", "town.checkpoint.store");

		if (s.has("m8.gate.turned")) {
			// He has turned the key: from here on he stands on this side of it.
			denn.look = "denn:bare";
			s.set("c2.denn.free");
			s.show("town.checkpoint.gone", true);
			Night.defender(s, "denn", "", "gunman", "rifle", Where.map(284.0, 87.0, 238.6, -90.0F));

			if (!s.has("m8.gate.open")) {
				open(s);
			}
		} else {
			denn.act("cower");
			denn.talks = false;
			s.after(60, () -> s.bark("m8.wait.2", "m8.land.shut"));
			s.hint("hint.m8.fuse");
		}
	}

	/** The way is free: they stream through it. */
	private static void open(VoyageSession s) {
		s.set("m8.gate.open");
		Force.unlever(s, "m8.fuse");
		s.sound("voyage.coupling_burst", GATE, 1.4F, 1.1F);
		s.effect("electric", FUSE.at().add(0.0, 0.5, 0.0), 1.0);
		s.effect("electric", GATE.add(0.0, 1.4, 0.0), 1.6);

		for (int i = 0; i < 3; i++) {
			s.dismiss("m8.field." + i);
		}

		s.sound("voyage.steps_crowd", GATE, 1.8F, 1.1F);

		// (Whoever stands nearest to the way through goes first, or the others would have to go through them.)
		List<Actor> waiting = new ArrayList<>();

		for (int i = 0; i < LOOKS.size(); i++) {
			Actor one = s.actor("m8.wait." + i);

			if (one != null) {
				waiting.add(one);
			}
		}

		waiting.sort(Comparator.comparingDouble(one -> one.distance(THROUGH)));

		for (int i = 0; i < waiting.size(); i++) {
			Actor one = waiting.get(i);
			s.after(1 + i * 14, () -> Exodus.go(s, one, IN, 4.2 + one.id % 4 * 0.15));
		}

		s.after(20, () -> s.bark("m8.wait.0", "m8.land.in"));
	}

	private static void fights(VoyageSession s) {
		Exodus.tick(s);

		if (!s.has("tmp.m8.second") && Fights.alive(s, "m8.g1") == 0 && s.has("m8.gate.open") && s.age() > 160) {
			s.set("tmp.m8.second");
			boolean held = s.has("c2.barricades");
			s.bark("marl", held ? "m8.land.held" : "m8.land.through");
			s.after(56, () -> Fights.wave(s, "m8.g2", "storm", Night.wave(s, held ? 3 : 2), COME));

			if (!held) {
				// Two more come in from behind: that is what the barricade would have been for.
				s.after(110, () -> Fights.wave(s, "m8.g2", "storm", Night.wave(s, 2), FLANK));
			}

			// (The one with the staff walks. He has never had to run.)
			s.after(150, () -> {
				if (!Night.help(s)) {
					Fights.wave(s, "m8.g2", "shock", 1, COME);
				}

				s.set("tmp.m8.through");
			});
		}

		// The last of them, when the others lie there: one with a heavy gun, and somebody who keeps his side free.
		if (s.has("tmp.m8.through") && !s.has("tmp.m8.last") && Fights.alive(s, "m8.g2") == 0) {
			s.set("tmp.m8.last");
			boolean heavy = !Night.help(s) && s.difficulty() != StoryDifficulty.EASY;
			Night.vial(s, 1, 10);
			s.after(50, () -> {
				Fights.wave(s, "m8.g2", "storm", 1, COME);
				s.timer("m8.last", 40);
				s.set("tmp.m8.third");
			});

			if (heavy) {
				s.after(66, () -> Fights.wave(s, "m8.g2", "heavy", 1, COME));
			}
		}

		if (s.has("tmp.m8.third") && !s.has("tmp.m8.dying") && !s.timer("m8.last") && s.age() > 260 && Fights.cleared(s, "m8.g2") && Fights.alive(s, "m8.g1") == 0) {
			s.set("tmp.m8.dying");
			s.music("none");
			s.after(46, () -> s.bark("marl", "m8.land.3"));
			// Then somebody up on the pad decides that a town is easier to hold in the dark.
			s.after(130, () -> s.radio("m8.officer", "m8.land.4"));
			s.after(214, () -> {
				for (int i = 0; i < 4; i++) {
					Vec3 at = new Vec3(279.0 + i * 4.0, 90.5, 246.0 - i * 3.0);
					s.after(i * 5, () -> {
						s.effect("blast", at, 1.2);
						s.sound("voyage.flight_blast", at, 2.0F, 0.9F + s.random.nextFloat() * 0.2F);
					});
				}

				s.shake(0.8, 30);
				// (With the last lamp it is black for a moment. After that one stands where all have run to: in the middle of the market.)
				s.after(8, () -> s.unseen(() -> {
					if (s.pos().distanceTo(Darkness.MIDDLE) > 1.6) {
						s.put(new Where(Where.PLANET, Darkness.MIDDLE, 90.0F));
					}

					s.set("tmp.m8.beaten");
				}));
			});
		}
	}

	static @Nullable Vec3 gate() {
		return GATE;
	}
}
