package com.phiro.sabercraft.voyage.quest.m9;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Healing;

/** Phase 34: the rooms of the station: the ward and its quiet room, the archive, the way down, the cells. */
public final class Wards {
	/** The melody somebody taps there: which stone, and after how many ticks (once round). */
	private static final int[][] TAPS = {{0, 4}, {9, 1}, {18, 5}, {24, 4}, {32, 3}};
	private static final int ROUND = 84;

	private Wards() {
	}

	public static void hooks() {
		Hooks.on("m9.quiet", s -> Dusk.open(s, 8));
		Hooks.on("m9.cell", s -> Dusk.open(s, 12));
		Hooks.on("m9.tune", s -> {
			int at = 0;

			for (int stone : new int[] {4, 1, 5, 4, 3, 2, 3, 4}) {
				at += stone == 2 ? 14 : 8;
				s.after(at, () -> s.sound("voyage.stone_" + stone, Where.of("dusk.corin").at(), 0.35F, 1.0F));
			}
		});
	}

	public static void stages(Quest quest) {
		ward(quest);
		archive(quest);
		down(quest);
	}

	// --- The ward ------------------------------------------------------------------------------------

	private static void ward(Quest quest) {
		quest.stage("ward")
				.at(Wards::in)
				.goal(s -> {
					if (!s.has("tmp.m9.inward")) {
						return Where.of("dusk.ward.door").at().add(0.0, 1.6, 0.0);
					}

					Actor next = s.actor(s.has("m9.nurse") ? "corin" : "nurse");
					return next == null ? null : next.pos().add(0.0, 2.2, 0.0);
				})
				.held()
				.hour(3.8, true)
				.music("music.voyage_dusk")
				.enter(s -> {
					Dusk.opened(s, 7);

					if (Dusk.mate(s).equals("rorrak")) {
						// (The way they came in: open too for whoever begins here.)
						s.show("dusk.wall.broken", true);
					}

					if (s.restored()) {
						s.unset(Sentries.WOKEN);
					}

					Dusk.follow(s, false);
					people(s);

					if (!s.restored()) {
						// (Nobody here has been beaten yet.)
						s.forget("m9.down.");
						s.forget("m9.gone.");
					}

					Sentries.house(s);
					s.after(50, () -> Dusk.voice(s, "ward"));
					s.after(170, () -> Dusk.say(s, "ring"));

					if (s.has("m9.nurse")) {
						Dusk.opened(s, 8);
					}
				})
				.tick(s -> {
					if (!s.has("tmp.m9.inward") && s.in("in.dusk.ward")) {
						s.set("tmp.m9.inward");
						s.after(30, () -> Dusk.say(s, "ward"));
					}

					Sentries.tick(s);
					taps(s);
				})
				.talk("nurse", s -> Sentries.roused(s) ? "m9.nurse.later" : "m9.nurse")
				.talk("corin", s -> Sentries.roused(s) ? "m9.corin.later" : "m9.corin")
				.talk("oldpatient", "m9.oldpatient")
				.use("m9.bed.1", s -> s.talk("m9.bed.1"))
				.use("m9.bed.2", s -> s.talk("m9.bed.2"))
				.use("m9.bed.3", s -> s.talk("m9.bed.3"))
				.part("nurse", "m9.nurse")
				.part("corin", "m9.corin")
				.until(s -> s.has("m9.corin") && !s.talking());
	}

	/** Where one comes in, by the way one took. */
	private static Where in(VoyageSession s) {
		return switch (Dusk.mate(s)) {
			case "rorrak" -> Where.of("dusk.low.3");
			case "tamsin" -> Where.of("dusk.gallery");
			case "hale" -> Where.of("dusk.staff");
			default -> Where.of("dusk.lobby");
		};
	}

	static void people(VoyageSession s) {
		Dusk.staff(s, "nurse", "scientist:21", "dusk.ward.nurse", "write").talk("m9.nurse").named("who.nurse");
		int[] beds = {1, 2, 3, 6, 7, 9, 10, 12};

		for (int i = 0; i < beds.length; i++) {
			Dusk.sleeper(s, "bed." + beds[i], 3 + i * 5, beds[i]);
		}

		// On the edge of the bed, the feet on the floor.
		Actor old = s.cast("oldpatient", "old:12", Where.map(625.0, 140.1, 70.28, 180.0F));
		old.pose(Actor.Pose.SIT).act("think").talk("m9.oldpatient").named("who.oldpatient");
		Actor corin = s.cast("corin", "dusk.corin.bed");
		corin.pose(Actor.Pose.SIT).act("count").talk("m9.corin");
		corin.attentive = false;

		if (!s.at("m9.ward")) {
			return;
		}

		Dusk.staff(s, "helper", "scientist:9", "dusk.treatment", "type");
		Actor round = Dusk.staff(s, "rounds", "scientist:4", "dusk.ward.bed11", "read");
		round.hold("datapad");
		s.spot("m9.bed.1", Where.of("dusk.ward.bed1").at().add(-1.42, 0.5, 0.0)).text("m9.bed").radius(0.7F);
		s.spot("m9.bed.2", Where.of("dusk.ward.bed9").at().add(1.42, 0.5, 0.0)).text("m9.bed").radius(0.7F);
		s.spot("m9.bed.3", Where.of("dusk.ward.bed12").at().add(1.42, 0.5, 0.0)).text("m9.bed").radius(0.7F);
	}

	/** A finger on a bed frame: one hears it long before one sees who it is. */
	static void taps(VoyageSession s) {
		Actor corin = s.actor("corin");

		if (corin == null || s.talking() || !s.near(corin.pos(), 24.0)) {
			return;
		}

		int now = s.time() % ROUND;

		for (int[] tap : TAPS) {
			if (now == tap[0]) {
				s.sound("voyage.stone_" + tap[1], corin.pos().add(0.0, 1.0, 0.0), 0.16F, 1.0F);
				s.sound("story.latch", corin.pos().add(0.0, 1.0, 0.0), 0.22F, 1.9F);
			}
		}
	}

	// --- The archive ---------------------------------------------------------------------------------

	private static void archive(Quest quest) {
		quest.stage("archive")
				.at("dusk.hall.3")
				.goal(s -> s.has("tmp.m9.archive") ? Where.of(s.has("echo.m9.isa") ? "dusk.archive.desk" : "dusk.archive").at().add(0.0, 1.6, 0.0)
						: Where.of("dusk.post.8").at().add(0.0, 1.6, 0.0))
				.held()
				.hour(3.9, true)
				.music("music.voyage_dusk")
				.enter(s -> {
					Dusk.opened(s, 7, 8);
					Dusk.follow(s, false);
					people(s);
					Sentries.house(s);
					Sentries.north(s);
					Dusk.staff(s, "lab", "scientist:15", "dusk.lab.desk", "type").pose(Actor.Pose.SIT);
					s.after(20, () -> Dusk.say(s, "corin"));
					s.spot("m9.file", new Vec3(641.45, 140.86, 27.95)).text("m9.file");
					s.spot("m9.letter", new Vec3(642.35, 140.86, 28.03)).text("m9.letter");
					s.spot("m9.tapes", new Vec3(647.85, 140.75, 23.8)).text("m9.tapes");
					s.spot("m9.table", new Vec3(642.92, 140.88, 23.35)).text("m9.file");
					echo(s);

					if (s.has("w.dusk.door.9")) {
						s.set("tmp.m9.archive");
					}
				})
				.tick(s -> {
					taps(s);
					Sentries.tick(s);
					Actor guard = s.actor("north.door");

					// (Not while somebody stands before it.)
					if (!s.has("tmp.m9.archive") && !s.has("tmp.m9.picking") && s.near("dusk.post.8", 7.0) && (guard == null || guard.down()) && !s.threatened()) {
						s.set("tmp.m9.picking");
						Companions.task(s, Dusk.mate(s), Where.of("dusk.post.8").step(0.0, 0.0, 0.3), Dusk.mate(s).equals("rorrak") ? "push" : "tinker", 50, () -> {
							Dusk.open(s, 9);
							s.set("tmp.m9.archive");
						});
						s.after(260, () -> {
							Dusk.open(s, 9);
							s.set("tmp.m9.archive");
						});
					}

					if (s.in("in.dusk.archive") && s.every("tmp.m9.said", 100000)) {
						s.after(40, () -> Dusk.say(s, "archive"));
					}
				})
				.use("m9.file", s -> s.talk("m9.file.1"))
				.use("m9.letter", s -> {
					boolean first = !s.has("m9.order");
					s.talk("m9.file.4", () -> {
						if (first) {
							s.after(10, () -> Dusk.say(s, "letter"));
						}
					});
				})
				.use("m9.tapes", s -> s.talk("m9.file.2"))
				.use("m9.table", s -> s.talk("m9.file.3"))
				.part("file", "m9.file")
				.until(s -> s.has("tmp.m9.planned"));
	}

	private static void echo(VoyageSession s) {
		if (s.has("echo.m9.isa")) {
			s.after(60, () -> plan(s));
			return;
		}

		Force.echo(s, "m9.isa", Where.map(644.6, 140.0, 25.6, 180.0F), scene -> scene
				.figure("isa", "child:4", Where.map(643.4, 140.0, 24.4, -60.0F))
				.pose(0, "isa", Actor.Pose.GROUND)
				.enter(16, "thorne", "thorne", Where.map(644.6, 140.0, 24.9, 118.0F))
				.pose(16, "thorne", Actor.Pose.KNEEL)
				.act(20, "thorne", "handhold")
				.say(44, "isa", "m9.isa.1")
				.say(104, "thorne", "m9.isa.2")
				.say(160, "isa", "m9.isa.3")
				.say(226, "thorne", "m9.isa.4")
				.say(292, "isa", "m9.isa.5")
				.act(300, "thorne", "listen")
				.say(372, "thorne", "m9.isa.6")
				.lasts(448)
				.gives(1)
				.then(x -> {
					x.set("m9.isa");
					x.after(30, () -> Dusk.say(x, "isa"));
					x.after(130, () -> plan(x));
				}));
	}

	private static void plan(VoyageSession s) {
		Dusk.say(s, "plan");
		s.after(130, () -> s.set("tmp.m9.planned"));
	}

	// --- Down ----------------------------------------------------------------------------------------

	private static void down(Quest quest) {
		quest.stage("down")
				.at("dusk.hall.3")
				.goal("dusk.reactor.door")
				.held()
				.armed()
				.hour(4.0, true)
				.enter(s -> {
					Dusk.opened(s, 7, 8, 9);
					Dusk.follow(s, true);
					Dusk.alarm(s);
					people(s);
					Nodes.calm(s);
					s.sound("story.siren");
					s.after(16, () -> Dusk.voice(s, s.has(Sentries.WOKEN) ? "again" : "down"));
					Sentries.leave(s);
					Sentries.red(s);
					Fights.group(Fights.post(Fights.foe(s, "low.1", "storm", Where.of("dusk.low.3")), Where.of("dusk.low.3")), "low");
					Fights.group(Fights.patrol(Fights.foe(s, "low.2", "storm", Where.of("dusk.patrol.d.4")), "dusk.patrol.d.4", "dusk.patrol.d.3"), "low");
					// (Before the door of the cells, which stays shut until the reactor is off.)
					Fights.group(Fights.foe(s, "low.3", "storm", Where.map(646.4, 130.0, 65.6, 180.0F)), "low");
					Fights.group(Fights.post(Fights.foe(s, "low.4", "shock", Where.map(648.6, 130.0, 54.0, 140.0F)), Where.map(648.6, 130.0, 54.0, 140.0F)), "low");

					if (s.has(Sentries.WOKEN)) {
						Fights.group(Fights.patrol(Fights.foe(s, "low.5", "storm", Where.of("dusk.patrol.d.2")), "dusk.patrol.d.2", "dusk.patrol.d.3"), "low");
					}

					Healing.place(s, "m9.low", Where.of("dusk.low.2"));
				})
				.tick(s -> Nodes.hums(s, (int) s.time(), 0))
				.until(s -> {
					// (Whoever got there past them unseen need not go back for them.)
					boolean there = !s.threatened() && s.near("dusk.reactor.door", 5.0);
					return Fights.cleared(s, "low") ? there : there && !Fights.alarm(s, "low") && s.add("tmp.m9.past", 1) > 40;
				})
				.leave(s -> {
					Sentries.leave(s);

					for (int i = 1; i <= 5; i++) {
						Actor left = s.actor("low." + i);

						if (left != null && !left.down()) {
							s.dismiss(left.key);
						}
					}
				});
	}

	// --- The cells -----------------------------------------------------------------------------------

	/** Who sits there: whoever was left behind, else the one who asked for it in writing. */
	public static void cell(Quest quest) {
		quest.stage("cell")
				.at("dusk.reactor.door")
				.goal(s -> s.has("w.dusk.door.12") || !left(s) ? s.actor(who(s)) == null ? null : s.actor(who(s)).pos().add(0.0, 2.2, 0.0)
						: Where.of("dusk.hale.door").at().add(-1.0, 1.4, 0.0))
				.held()
				.hour(4.3, true)
				.enter(s -> {
					Dusk.opened(s, 5, 6);
					s.showNow("dusk.dark", true);
					Dusk.follow(s, false);

					if (left(s)) {
						Actor hale = s.cast("hale", "dusk.hale.bed");
						hale.look = "hale:plain";
						hale.pose(Actor.Pose.SIT);
						hale.attentive = false;
						hale.side(Actor.Side.NEUTRAL);
						s.spot("m9.cell", new Vec3(637.4, 131.3, 67.0)).text("m9.cell").hold(20);
					} else {
						// (Behind the pane: whoever comes speaks to him through it, and may then open it.)
						Actor stroud = s.cast("stroud", new Where(Where.PLANET, new Vec3(635.5, Where.of("dusk.hale").at().y, 67.0), -90.0F));
						stroud.hold("");

						if (!s.has("m9.stroud")) {
							s.spot("m9.pane", new Vec3(637.05, 131.55, 67.0)).text("m9.pane").radius(0.9F);
						}
					}

					s.spot("m9.notes", new Vec3(641.45, 130.88, 61.4)).text("m9.notes");
				})
				.talk("hale", s -> !left(s) ? null : s.has("m9.notes") || s.has("m9.drawing") ? "m9.found" : "m9.lost")
				.talk("stroud", "m9.stroud")
				.use("m9.cell", s -> {
					Dusk.open(s, 12);
					s.unspot("m9.cell");
				})
				.use("m9.pane", s -> s.talk("m9.stroud"))
				.use("m9.notes", s -> s.talk(left(s) ? "m9.notes.hale" : "m9.notes.stroud"))
				.part("notes", "m9.notes")
				.until(s -> !s.talking() && (left(s) ? s.has("c2.hale.found") || s.has("c2.hale.dead") : s.has("m9.stroud")));
	}

	/** Whether the one who was left behind sits there. */
	public static boolean left(VoyageSession s) {
		return s.has("c2.hale.left");
	}

	private static String who(VoyageSession s) {
		return left(s) ? "hale" : "stroud";
	}
}
