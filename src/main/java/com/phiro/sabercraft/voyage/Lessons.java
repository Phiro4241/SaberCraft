package com.phiro.sabercraft.voyage;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;

/**
 * Phase 34: the hints that are told once: each at the first moment it is of use, one after the other.
 * The client waits until nothing else is said, shown or going on, writes them where all hints stand and
 * says when they could be read: only then is {@code hinted.<id>} set, so that nobody misses one because
 * a film began or the game ended. Whoever has long been past that moment is told as soon as it holds
 * again. What a player already does by themselves they are not told.
 */
public final class Lessons implements Feature {
	/** {@code when}: whether it is of use now; {@code fight}: it belongs into a fight, all others wait until it is quiet. */
	private record Lesson(String id, String key, boolean fight, Predicate<VoyageSession> when) {
	}

	private static final int GAP = 300;
	private static final List<Lesson> ALL = List.of(
			new Lesson("heal", "hint.heal", true, s -> due(s, "heal") && s.threatened()),
			new Lesson("focus", "hint.focus", true, s -> due(s, "focus") && s.threatened()),
			new Lesson("guard", "hint.guard", true, s -> due(s, "guard") && s.threatened() && !s.has("tmp.fists")),
			new Lesson("call", "hint.call", true, s -> s.has(Call.OWN) && s.threatened() && s.on(Where.PLANET) && !s.has("call.off") && s.zone("in.").isEmpty()),
			skill("skill.echo"), skill("skill.pull"), skill("skill.push"), skill("skill.leap"), skill("skill.lamplight"), skill("up.throw"),
			new Lesson("speeder", "hint.speeder.call", false, s -> s.has("has.speeder") && open(s) && !Vehicles.riding(s) && !Vehicles.playing(s) && s.zone("in.").isEmpty() && (goal(s) > 60.0 || s.done("m2"))),
			new Lesson("chart", "hint.chart", false, s -> open(s) && (s.done("m2") || s.at("m2.ask") || s.at("m2.tower") || s.at("m2.out"))),
			new Lesson("travel", "hint.chart.travel", false, s -> s.done("m2") && s.has("hinted.chart") && open(s) && s.travelRefused() == null && goal(s) > 160.0),
			new Lesson("lamp", "hint.lamp", false, s -> s.done("m1") && s.has("has.lamp") && !s.has("tmp.lamp") && open(s) && s.night() && !Vehicles.riding(s) && s.zone("in.").isEmpty()),
			new Lesson("journal", "hint.journal", false, s -> s.has("hinted.chart") && open(s) && s.travelRefused() == null && s.stages().stream().filter(stage -> !stage.silent).count() > 1),
			new Lesson("story", "hint.story", false, s -> s.has("hinted.chart") && open(s) && s.travelRefused() == null && s.past("m2.tower")),
			new Lesson("menu", "hint.menu", false, s -> s.has("hinted.chart") && open(s) && s.travelRefused() == null && s.left("lesson.menu") <= 0));

	/** What a session keeps of it. */
	private static final class Told {
		/** What the parts of the chapter say is of use now. */
		final Set<String> due = new HashSet<>();
		/** What the client is about to tell, or null. */
		@Nullable Lesson asked;
	}

	private static Lesson skill(String id) {
		return new Lesson(id, "hint." + id, false, s -> s.has(id) && !s.has("tmp.silence"));
	}

	private static Told of(VoyageSession s) {
		return s.data(Told.class, Told::new);
	}

	private static boolean due(VoyageSession s, String id) {
		return of(s).due.contains(id);
	}

	/** Out on the coast. */
	private static boolean open(VoyageSession s) {
		return s.on(Where.PLANET);
	}

	/** A moment of its own (a memory, a speech): nothing on the screen but itself, whatever there is to learn can wait. */
	private static boolean apart(VoyageSession s) {
		return Force.listening(s) || s.actor("m10.singer") != null || s.stages().stream().anyMatch(stage -> stage.silent && !stage.travels());
	}

	/** How far it is to what is to be done; 0: nowhere. */
	private static double goal(VoyageSession s) {
		var at = s.marker();
		return at == null ? 0.0 : at.distanceTo(s.pos());
	}

	/** From somewhere else in the chapter: now it is of use (told once, however often this is called). */
	public static void teach(VoyageSession s, String id) {
		if (!s.has("hinted." + id)) {
			of(s).due.add(id);
		}
	}

	/** The player does it by themselves: nobody has to tell them. */
	public static void known(VoyageSession s, String id) {
		if (!s.has("hinted." + id)) {
			s.set("hinted." + id);
		}
	}

	@Override
	public void tick(VoyageSession s) {
		if (s.time() % 10 != 0 || s.failing()) {
			return;
		}

		Told told = of(s);

		boolean fight = s.threatened();

		if (told.asked != null) {
			// (One that waits for quiet makes way as soon as a fight begins: that has its own.)
			if (!s.has("hinted." + told.asked.id) && told.asked.when.test(s) && !Vehicles.playing(s) && told.asked.fight == fight && (fight || !apart(s))) {
				return;
			}

			// (Its moment has passed before there was quiet for it: another time.)
			told.asked = null;
			cue(s, "", "", false);
		}

		if (s.filming() || s.talking() || Vehicles.playing(s) || !fight && apart(s)) {
			return;
		}

		for (Lesson lesson : ALL) {
			if (lesson.fight == fight && (fight || s.left("lesson.gap") <= 0) && !s.has("hinted." + lesson.id) && lesson.when.test(s)) {
				told.asked = lesson;
				cue(s, lesson.id, lesson.key, lesson.fight);
				return;
			}
		}
	}

	private static void cue(VoyageSession s, String id, String key, boolean fight) {
		CompoundTag tag = new CompoundTag();
		tag.putString("id", id);
		tag.putString("key", key);
		tag.putBoolean("fight", fight);
		s.cue("lesson", tag);
	}

	@Override
	public boolean action(VoyageSession s, String action, String text, CompoundTag data) {
		switch (action) {
			case "lesson" -> {
				Told told = of(s);

				if (told.asked != null && told.asked.id.equals(text)) {
					known(s, text);
					told.asked = null;
					s.timer("lesson.gap", GAP);

					if (text.equals("chart")) {
						s.timer("lesson.menu", 1200);
					}
				}

				return true;
			}
			// (Whoever presses the key knows it. The chapter does the rest.)
			case "chart" -> known(s, "chart");
			case "ride.call" -> {
				if (s.has("has.speeder")) {
					known(s, "speeder");
				}
			}
			case "lamp" -> known(s, "lamp");
			default -> {
			}
		}

		return false;
	}
}
