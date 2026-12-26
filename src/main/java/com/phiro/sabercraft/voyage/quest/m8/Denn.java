package com.phiro.sabercraft.voyage.quest.m8;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: what a guard may not say aloud, his aunt, and a jacket. */
final class Denn {
	private static final String ID = "denn";
	private static final Where HEDDA = Where.map(280.9, 88.0, 291.6, 160.0F);
	/** The desk in the checkpoint's little room, between the cups and the paper boat. */
	private static final Vec3 TABLE = Where.map(293.55, 86.79, 232.55, 0.0F).at();
	private static final Where BESIDE = Where.map(294.0, 86.0, 234.2, 160.0F);

	private Denn() {
	}

	static void stages(Quest quest) {
		Quest.Stage stage = Afternoon.at(quest, ID, Afternoon.task(ID))
				.goal(Denn::way)
				.enter(Denn::begin)
				.talk("m8.hedda", s -> s.has("m8.d.jacket") ? "m8.denn.hedda.again" : "m8.denn.hedda")
				.talk("denn", s -> s.has("m8.d.laid") ? "m8.denn.sleeve" : "m8.denn.wait")
				.talk("m8.officer", "m8.denn.officer")
				.part("hedda", "m8.d.jacket")
				.part("jacket", s -> s.has("m8.d.laid"), s -> s.has("m8.d.jacket"));
		stage.use("m8.table", s -> {
			s.unspot("m8.table");
			s.set("m8.d.laid");
			s.sound("voyage.cloth_flap", TABLE, 0.8F, 1.0F);
			laid(s);
			s.after(16, () -> comes(s));
		});
		stage.tick(s -> {
			if (s.has("m8.d.jacket") && !s.has("m8.d.laid") && s.spot("m8.table") == null) {
				s.spot("m8.table", TABLE).text("m8.table").radius(1.0F);
			}

			if (s.has("m8.d.told") && !s.talking() && !s.has("tmp.m8.end")) {
				s.set("tmp.m8.end");
				s.after(30, () -> Afternoon.done(s, ID));
			}
		});
	}

	private static void begin(VoyageSession s) {
		s.cast("denn", "town.checkpoint").hold("rifle");
		guard(s);
		Actor hedda = s.cast("m8.hedda", "old:9", HEDDA).named("who.m8.hedda");
		hedda.act("sweep");
		hedda.hold("broom");

		if (s.has("m8.d.laid")) {
			laid(s);
			s.cast("denn", BESIDE).hold("rifle");
		}
	}

	/** The one who is not to hear it. */
	static void guard(VoyageSession s) {
		Actor officer = s.cast("m8.officer", "officer:2", Where.map(296.6, 86.0, 236.6, 40.0F)).named("who.m8.officer");
		officer.hold("datapad");
		officer.act("read");
		officer.attentive = false;
	}

	/** He makes his round, and today it leads past the desk. */
	private static void comes(VoyageSession s) {
		Actor denn = s.actor("denn");

		if (denn != null) {
			s.walk(denn, BESIDE, 2.3, () -> {
				denn.lookAt(TABLE, 60.0F, true);

				if (s.near(TABLE, 5.0) && !s.talking()) {
					s.talk("m8.denn.sleeve", "denn");
				}
			});
		}
	}

	private static void laid(VoyageSession s) {
		Town.thing(s, "m8.jacket", "prop:jacket_folded", new Where(Where.PLANET, TABLE, -78.0F));
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		return s.has("m8.d.told") ? null : s.has("m8.d.jacket") ? TABLE.add(0.0, 0.7, 0.0) : HEDDA.at().add(0.0, 2.2, 0.0);
	}
}
