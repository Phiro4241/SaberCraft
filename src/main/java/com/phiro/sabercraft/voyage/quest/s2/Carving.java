package com.phiro.sabercraft.voyage.quest.s2;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Side;

/**
 * Phase 34: the free board. The first stroke is the same for both names; nobody asks which it is to
 * be, one simply makes the second one, or puts the knife down.
 */
public final class Carving {
	static final Where BEFORE = Where.map(199.75, 104.0, 299.8, -90.0F);
	private static final Where ODA = Where.map(200.5, 104.0, 301.75, -140.0F);
	private static final Where BOARD = Where.map(201.5, 105.0, 300.0, 90.0F);
	/** The stem of the first letter, on the wall. */
	private static final Vec3 STEM = new Vec3(201.9, 105.47, 299.75);

	private Carving() {
	}

	public static void stages(Quest quest) {
		quest.stage("tell")
				.goal(s -> {
					Actor oda = s.actor("oda");
					return oda == null ? Leads.ODA.at().add(0.0, 2.0, 0.0) : oda.eye().add(0.0, 0.5, 0.0);
				})
				.enter(s -> s.unset("tmp.s2.told"))
				.tick(s -> {
					Side.release(s, "bo", "oswin", "wenna");
					Side.fetch(s, "oda", Leads.ODA, 16.0, "scrub");
				})
				.talk("oda", s -> Side.quiet(s) ? "s2.tell" : null)
				.until(s -> s.has("tmp.s2.told"));

		quest.stage("carve")
				.at(s -> BEFORE)
				.goal(s -> STEM)
				.held()
				.empty()
				.music("music.voyage_names")
				.enter(Carving::begins);
	}

	private static void begins(VoyageSession s) {
		Kit.hands(s, false);
		// (From wherever the two have spoken: over to the wall.)
		s.fade(10, 8, 12, "");
		s.after(11, () -> {
			s.tp(BEFORE);
			Actor oda = s.cast("oda", ODA);
			oda.act("crossed");
			oda.talk = "";
			oda.talks = false;
		});
		s.after(34, () -> first(s, 1));
	}

	private static void cut(VoyageSession s, String name, int strokes, double from, double to, int ticks) {
		Actor cuts = s.cast("s2.cuts", "carve:" + name + ":" + strokes, BOARD);
		cuts.attentive = false;
		cuts.name = "";
		cuts.progress = (float) from;

		for (int i = 1; i <= ticks; i++) {
			double far = from + (to - from) * i / ticks;
			s.after(i, () -> cuts.progress = (float) far);
		}

		for (int i = 0; i < ticks; i += 9) {
			s.after(i, () -> {
				s.sound("voyage.salt_crunch", STEM, 0.5F, 1.5F + s.random.nextFloat() * 0.3F);
				s.effect("dust", STEM.add(-0.12, -0.1, 0.0), 0.25);
			});
		}
	}

	private static void first(VoyageSession s, int half) {
		Side.spot(s, "s2.stroke", STEM).text("s2.stroke").hold(half == 1 ? 34 : 44).radius(0.4F).reach(3.0F).then(x -> {
			x.unspot("s2.stroke");
			cut(x, "tam", 1, half == 1 ? 0.0 : 0.55, half == 1 ? 0.55 : 1.0, 26);

			if (half == 1) {
				x.after(30, () -> x.bark("oda", "s2.carve.1"));
				x.after(66, () -> first(x, 2));
				return;
			}

			String stop = x.done("m6") ? "s2.carve.2" : "s2.carve.2.before";
			x.after(30, () -> x.bark("oda", stop));
			x.after(30 + Film.reading(stop) * 2 / 3, () -> second(x));
		});
	}

	/** What it becomes. */
	private static void second(VoyageSession s) {
		Side.spot(s, "s2.cross", STEM.add(0.0, 0.2, 0.0)).text("s2.cross").hold(40).radius(0.15F).reach(3.0F).then(x -> becomes(x, "tam"));

		// (The other name nobody can know before.)
		if (s.done("m6")) {
			Side.spot(s, "s2.hook", STEM.add(0.0, -0.2, -0.08)).text("s2.hook").hold(40).radius(0.15F).reach(3.0F).then(x -> becomes(x, "jorin"));
		}

		Side.spot(s, "s2.lay", new Vec3(201.7, 105.0, 300.35)).text("s2.lay").hold(30).radius(0.2F).reach(3.0F).then(x -> {
			choice(x);
			x.set("s2.none");
			x.sound("voyage.salt_crunch", STEM, 0.4F, 0.9F);
			x.after(24, () -> x.bark("oda", "s2.carve.none"));
			x.after(90, () -> x.talk("s2.none.board", () -> over(x, "names.carved.stroke"), "oda"));
		});
	}

	private static void choice(VoyageSession s) {
		s.unspot("s2.cross");
		s.unspot("s2.hook");
		s.unspot("s2.lay");
	}

	private static void becomes(VoyageSession s, String name) {
		choice(s);
		s.set("s2." + name);
		cut(s, name, 2, 0.0, 1.0, 26);
		s.after(36, () -> s.bark("oda", "s2.carve." + name));
		s.after(36 + Film.reading("s2.carve." + name), () -> over(s, "names.carved." + name));
	}

	private static void over(VoyageSession s, String overlay) {
		s.fade(20, 56, 26, "s2.evening");
		s.after(26, () -> {
			s.show(overlay, true);
			s.dismiss("s2.cuts");
			s.next("s2", "carve");
		});
	}
}
