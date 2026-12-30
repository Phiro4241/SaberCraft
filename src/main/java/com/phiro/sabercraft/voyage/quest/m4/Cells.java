package com.phiro.sabercraft.voyage.quest.m4;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the cells under the yard, who sits in them, and what else lies about in the house. */
public final class Cells {
	/** Who sits where, the people of it, what one hears when they stand in the corridor. */
	private record Cell(int number, String id, List<String> people) {
	}

	private static final List<Cell> CELLS = List.of(new Cell(1, "wim", List.of("wim")), new Cell(2, "jesk", List.of("jesk")), new Cell(3, "dockers", List.of("till", "brook")),
			new Cell(5, "pell", List.of("pell")));
	private static final String[][] LOOKS = {{"wim", "old:3"}, {"jesk", "man:5"}, {"till", "docker:1"}, {"brook", "docker:4"}, {"pell", "fisher:2"}};

	/** The fire in the mess room. */
	private static final Vec3 FIRE = new Vec3(414.3, 106.35, 91.0);

	private Cells() {
	}

	public static void init() {
		Hooks.on("m4.code.right", s -> {
			s.set("m4.code");
			s.sound("voyage.game_ok", s.pos(), 0.7F, 0.8F);
			s.unspot("m4.code");
			s.asQuest("m4", () -> doors(s));
		});
		Hooks.on("m4.code.wrong", s -> {
			s.sound("voyage.game_bad", s.pos(), 0.8F, 0.8F);
			Fights.noise(s, s.pos(), 12.0);
			s.asQuest("m4", () -> s.after(50, () -> {
				if (!s.has("m4.code")) {
					s.radio("kestrel", "m4.help.code.2");
				}
			}));
		});
		// (She asks again; whoever has forgotten what he said on the wreck is told once more.)
		Hooks.on("m4.steps.wrong", s -> s.asQuest("m4", () -> s.after(80, () -> {
			if (!s.has("m4.elin.trust")) {
				s.radio("kestrel", "m4.help.steps");
			}
		})));

		for (Cell cell : CELLS) {
			Hooks.on("m4.free." + cell.id, s -> free(s, cell));
		}

		Hooks.on("m4.lamp", Cells::lamp);
	}

	/** Everyone who still sits there, the doors as they are. */
	public static void people(VoyageSession s) {
		for (Cell cell : CELLS) {
			boolean free = s.has("m4.freed." + cell.id);
			s.show("fort.cell." + cell.number + ".open", free || s.has("m4.cell." + cell.number));

			for (int i = 0; i < cell.people.size(); i++) {
				String who = cell.people.get(i);
				Where in = Where.of("fort.cell." + cell.number);

				if (free) {
					waits(s, cell, i);
				} else {
					Actor actor = put(s, who, in.plus(i * 0.9, 0.0, i * 0.4));
					actor.pose(who.equals("till") || who.equals("brook") ? Actor.Pose.STAND : Actor.Pose.GROUND);
					actor.act(who.equals("pell") ? "eat" : who.equals("wim") ? "sleep" : who.equals("jesk") ? "think" : "talk");
				}
			}
		}

		s.show("fort.cell.4.open", s.has("m4.cell.4"));
		s.show("fort.cell.6.open", s.has("m4.cell.6"));

		if (s.has("m4.code")) {
			doors(s);
		} else {
			// (The keypad on the wall by the stairs.)
			s.spot("m4.code", new Vec3(421.5, 100.45, 110.15));
		}
	}

	private static Actor put(VoyageSession s, String who, Where where) {
		for (String[] look : LOOKS) {
			if (look[0].equals(who)) {
				return s.cast(who, look[1], where).named("who." + who);
			}
		}

		throw new IllegalArgumentException(who);
	}

	/** After the code each door can be opened. */
	private static void doors(VoyageSession s) {
		for (int i = 1; i <= 6; i++) {
			if (!s.has("m4.cell." + i)) {
				int number = i;
				s.spot("m4.cell." + i, "fort.cell." + i + ".door").then(x -> open(x, number)).text("m4.cell").radius(0.8F).reach(2.8F);
			} else if (i == 4 && !s.has("m4.lamp")) {
				scratched(s);
			}
		}

		talks(s);
	}

	private static void talks(VoyageSession s) {
		for (Cell cell : CELLS) {
			if (s.has("m4.cell." + cell.number) && !s.has("m4.freed." + cell.id)) {
				for (String who : cell.people) {
					Actor actor = s.actor(who);

					if (actor != null) {
						actor.talk("m4." + cell.id);
					}
				}
			}
		}
	}

	private static void open(VoyageSession s, int number) {
		s.set("m4.cell." + number);
		s.show("fort.cell." + number + ".open", true);
		s.unspot("m4.cell." + number);
		s.sound("voyage.door_imp", Where.of("fort.cell." + number + ".door").at(), 0.7F, 0.9F);
		Fights.noise(s, s.pos(), 4.0);
		talks(s);

		for (Cell cell : CELLS) {
			if (cell.number == number) {
				s.after(12, () -> s.talk("m4." + cell.id, cell.people.toArray(new String[0])));
			}
		}

		if (number == 6) {
			Finds.say(s, "m4.cell.empty");
		} else if (number == 4) {
			scratched(s);
		}
	}

	private static void free(VoyageSession s, Cell cell) {
		if (s.has("m4.freed." + cell.id)) {
			return;
		}

		s.set("m4.freed." + cell.id);
		s.add("c2.prisoners", cell.people.size());

		for (int i = 0; i < cell.people.size(); i++) {
			Actor actor = s.actor(cell.people.get(i));
			int n = i;

			if (actor != null) {
				actor.talk("");
				actor.pose = Actor.Pose.STAND;
				s.walk(actor, place(cell, i), 1.4, () -> waits(s, cell, n));
			}
		}

		s.after(50, () -> s.bark(cell.people.getFirst(), "m4.freed." + cell.id));
	}

	/** Where they wait until the gate goes: in their own open doors, out of the way. */
	private static Where place(Cell cell, int i) {
		// (Two blocks wide, the middle of each a multiple of six from the first; two of them stand side by side.)
		double middle = 406.0 + (cell.number - 1) % 3 * 6.0;
		boolean north = cell.number < 4;
		return Where.map(middle + (cell.people.size() > 1 ? i - 0.5 : 0.0), 99.0, north ? 109.7 : 115.3, north ? 0.0F : 180.0F);
	}

	private static void waits(VoyageSession s, Cell cell, int i) {
		String who = cell.people.get(i);
		Actor actor = s.actor(who) != null ? s.actor(who) : put(s, who, place(cell, i));
		actor.at(place(cell, i));
		actor.act(who.equals("pell") ? "eat" : who.equals("jesk") ? "lookout" : who.equals("wim") ? "warm" : "crossed");
	}

	/** They run up from the cells, over the yard and out under the gate, one after the other: whoever is nearest to the stair first. */
	public static void out(VoyageSession s) {
		int n = 0;

		for (int c : new int[] {2, 1, 3, 0}) {
			Cell cell = CELLS.get(c);

			if (!s.has("m4.freed." + cell.id)) {
				continue;
			}

			for (int i = cell.people.size() - 1; i >= 0; i--) {
				String who = cell.people.get(i);
				Actor actor = s.actor(who) != null && !s.restored() ? s.actor(who) : put(s, who, place(cell, i));
				double speed = who.equals("wim") ? 2.9 : 4.6;
				int k = n++;
				actor.talk("");
				s.after(10 + k * 16, () -> s.walk(actor, Where.of("fort.cells.stair"), speed, () -> {
					s.walk(actor, Where.map(372.0 + k, 105.0, 119.0 + k * 0.5, 40.0F), speed, () -> s.dismiss(who));

					if (k == 0) {
						s.bark(who, "m4.gate.wim");
					}
				}));
			}
		}
	}

	/** Whether everybody is out who can be let out. */
	public static boolean empty(VoyageSession s) {
		return CELLS.stream().allMatch(cell -> s.has("m4.freed." + cell.id));
	}

	public static boolean any(VoyageSession s) {
		return s.count("c2.prisoners") > 0;
	}

	// --- The fourth one ------------------------------------------------------------------------------------------

	/** Somebody waited here once: ten lamps in the plaster, and for whoever can hear it his voice. */
	private static void scratched(VoyageSession s) {
		s.spot("m4.lamp", Where.of("fort.cell.4").at().add(0.0, 1.25, 1.6)).radius(0.8F).reach(3.2F).then(x -> x.talk("m4.lamp"));
		Force.echo(s, "fort.cell", Where.of("fort.cell.4"), e -> e.figure("boy", "child:4", "fort.cell.4").pose(0, "boy", Actor.Pose.GROUND).say(30, "boy", "m4.boy.1").say(95, "boy", "m4.boy.2")
				.say(200, "boy", "m4.boy.3").lasts(270));
	}

	private static void lamp(VoyageSession s) {
		s.set("m4.lamp");
		s.unspot("m4.lamp");
		s.sound("voyage.breath", s.pos(), 0.6F, 1.2F);
	}

	// --- Elin ----------------------------------------------------------------------------------------------------

	public static void elinIn(VoyageSession s) {
		s.cast("elin", "fort.elin").act("count");
	}

	/** She holds on to the player's sleeve from here on. */
	public static void elinGoes(VoyageSession s) {
		if (s.actor("elin") == null) {
			s.cast("elin", Where.of("fort.elin.door"));
		}

		Companions.follow(s, "elin");
		Companions.fights(s, "elin", false);
	}

	/** She hears them before the player does, and says so. */
	public static void hears(VoyageSession s) {
		if (s.talking() || s.filming() || s.timer("m4.hears")) {
			return;
		}

		Actor near = Garrison.heard(s, 15.0);

		if (near == null || Fights.seen(s) > 0.6F) {
			return;
		}

		s.timer("m4.hears", 170);
		Vec3 off = near.pos().subtract(s.pos());
		double turned = net.minecraft.util.Mth.wrapDegrees(Where.look(Vec3.ZERO, off) - s.player().getYRot());
		s.call("elin", "m4.elin." + (Math.abs(turned) < 40.0 ? "ahead" : Math.abs(turned) > 135.0 ? "behind" : turned > 0.0 ? "right" : "left"));
	}

	// --- What lies about -----------------------------------------------------------------------------------------

	/** The corners nobody has to look into. */
	public static void corners(VoyageSession s) {
		if (!s.has("m4.stew")) {
			s.spot("m4.stew", new Vec3(414.3, 106.8, 91.0)).radius(0.7F);
		}

		if (!s.has("m4.log")) {
			s.spot("m4.log", new Vec3(434.7, 118.88, 112.66)).radius(0.5F);
		}

		if (!s.has("m4.lists")) {
			s.spot("m4.lists", new Vec3(393.4, 99.75, 102.6)).radius(0.6F);
		} else if (!s.has("m4.lists.burnt")) {
			s.spot("m4.lists.burn", FIRE).radius(0.7F);
		}

		if (!s.has("m4.pebbles")) {
			s.spot("m4.pebbles", new Vec3(393.4, 99.55, 105.9)).radius(0.5F);
		}

		if (!s.has("m4.power")) {
			s.spot("m4.power", new Vec3(415.4, 107.0, 127.45)).hold(24);
		}

		if (!s.has("m4.shed")) {
			s.spot("m4.shed", new Vec3(396.5, 105.2, 81.05)).hold(16).radius(0.9F);
		}

		s.spot("m4.noise.generator", new Vec3(386.3, 104.9, 80.4)).then(x -> noise(x, "generator", "voyage.hammer", 20.0));
		s.spot("m4.noise.bell", new Vec3(423.5, 108.3, 115.4)).then(x -> noise(x, "bell", "voyage.bell_low", 34.0));
		s.spot("m4.noise.radio", new Vec3(403.4, 113.1, 94.55)).then(x -> noise(x, "radio", "story.radio", 16.0));
		s.showNow("fort.dark", s.has("m4.power"));
		s.show("fort.shed.shut", s.has("m4.shed"));
	}

	private static void noise(VoyageSession s, String what, String sound, double far) {
		if (s.every("m4.noise." + what, 300)) {
			Vec3 at = Where.of("fort.distract." + what).at();
			s.sound(sound, at.add(0.0, 1.0, 0.0), 1.2F, 0.9F);
			Fights.noise(s, at, far);
		}
	}

	public static void stew(VoyageSession s) {
		s.set("m4.stew");
		s.unspot("m4.stew");
		Finds.say(s, "m4.stew.1");
		s.sound("voyage.salt_crunch", s.pos(), 0.8F, 1.0F);
		s.after(130, () -> s.bark("f.mess.2", "m4.mess.4"));
	}

	public static void log(VoyageSession s) {
		s.set("m4.log");
		s.unspot("m4.log");
		s.note("m4.log");
	}

	public static void lists(VoyageSession s) {
		s.set("m4.lists");
		s.unspot("m4.lists");
		Finds.say(s, "m4.lists.1");
		corners(s);
	}

	public static void burn(VoyageSession s) {
		s.set("m4.lists.burnt");
		s.unspot("m4.lists.burn");
		Finds.say(s, "m4.lists.2");
		s.sound("voyage.lamp_on", s.pos(), 1.0F, 0.7F);
		s.effect("sparks", FIRE, 0.8);
	}

	public static void pebbles(VoyageSession s) {
		s.set("m4.pebbles");
		s.unspot("m4.pebbles");
		Finds.say(s, "m4.pebbles.1");
		s.item("m4.pebbles");
	}

	public static void power(VoyageSession s) {
		s.set("m4.power");
		s.unspot("m4.power");
		s.showNow("fort.dark", true);
		Finds.say(s, "m4.power.1");
		s.sound("voyage.lift_stop", s.pos(), 1.0F, 0.6F);
		Fights.noise(s, s.pos(), 14.0);
	}

	public static void shed(VoyageSession s) {
		s.set("m4.shed");
		s.unspot("m4.shed");
		s.show("fort.shed.shut", true);
		Finds.say(s, "m4.shed.1");
		s.sound("voyage.probe_hum", s.pos(), 0.7F, 0.8F);
	}
}
