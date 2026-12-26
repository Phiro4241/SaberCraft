package com.phiro.sabercraft.voyage.quest.s6;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Feature;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: what became of the four: somebody at the dock or in the birds' street, something in the well, a lantern that is none, and one who lies on a hill at night. */
public final class After implements Feature {
	private static final Vec3 WELL = new Vec3(276.5, 87.0, 238.0);
	private static final double[][] ROUND = {{274.6, 239.9}, {277.4, 239.8}, {276.0, 240.5}, {273.2, 238.6}, {278.3, 238.2}};
	private static final Where LAMP = Where.map(294.55, 87.05, 269.6, 180.0F);
	private static final Where YARD = Where.map(312.35, 86.05, 293.45, 180.0F);
	private static final Where HILL = Where.map(600.5, 44.3, 672.0, 0.0F);

	@Override
	public void tick(VoyageSession s) {
		if (s.time() % 10 != 8) {
			crabShell(s);
			return;
		}

		boolean may = s.on(Where.PLANET) && !s.filming() && s.life();

		for (Quest.Stage stage : s.stages()) {
			may &= stage.travels();
		}

		vesko(s, may);
		crab(s, may);
		lamp(s, may);
		beast(s, may);
	}

	private static boolean ours(VoyageSession s, String key) {
		return s.actor(key) instanceof Actor actor && actor.quest.isEmpty();
	}

	private static void gone(VoyageSession s, String key) {
		if (ours(s, key)) {
			s.remove(s.actor(key));
		}
	}

	private static void vesko(VoyageSession s, boolean may) {
		boolean dock = s.has("s6.a.dock");
		boolean back = s.has("s6.a.caught") && s.done("m10");
		boolean there = may && s.has("s6.a.done") && (dock || s.has("s6.a.free") || back) && s.hour() > 6.5 && s.hour() < 20.0;
		Where where = dock ? Boots.DOCK : Boots.PAINTS;

		if (!there || !s.near(where.at(), 60.0)) {
			gone(s, "vesko");
			return;
		}

		if (s.actor("vesko") == null) {
			s.asQuest("", () -> {
				Actor vesko = Boots.vesko(s, where, "who.vesko");
				vesko.talks = true;
				vesko.talk = dock ? "s6.vesko.dock" : back ? "s6.vesko.back" : "s6.vesko.home";

				if (dock) {
					vesko.act("beckon").hold("lantern");
				}
			});
		}
	}

	/** At night it goes round the well in its new house, and now and then somebody finds a coin there. */
	private static void crab(VoyageSession s, boolean may) {
		boolean there = may && s.has("s6.c.done") && s.night() && s.near(WELL, 40.0);

		if (!there) {
			gone(s, "s6.crab");
			gone(s, "s6.crab.shell");
			s.unspot("s6.coin");
			return;
		}

		if (s.actor("s6.crab") == null) {
			s.asQuest("", () -> Buckets.crab(s, Where.map(ROUND[0][0], 87.0, ROUND[0][1], 0.0F)));
			return;
		}

		Actor crab = s.actor("s6.crab");

		if (crab.quest.isEmpty() && !crab.walking()) {
			// (It stands still for whoever comes near, and is a pot.)
			if (!s.near(crab.pos(), 4.0) && s.every("s6.crab", 60)) {
				double[] to = ROUND[s.random.nextInt(ROUND.length)];
				s.asQuest("", () -> s.walk(crab, Where.map(to[0], 87.0, to[1], 0.0F), 1.1, null));
			}
		}

		if (!s.timer("s6.coin.next") && s.spot("s6.coin") == null) {
			s.asQuest("", () -> s.spot("s6.coin", WELL.add(0.0, 1.0, 0.9)).text("find.credits").radius(0.5F).reach(3.2F).then(x -> {
				x.unspot("s6.coin");
				x.timer("s6.coin.next", 24000);
				x.give(2);
				x.sound("voyage.ui_coin");
				com.phiro.sabercraft.voyage.Finds.say(x, "s6.crab.coin");
			}));
		}
	}

	private static void crabShell(VoyageSession s) {
		Actor crab = s.actor("s6.crab");

		if (crab != null && crab.quest.isEmpty()) {
			s.asQuest("", () -> Buckets.wears(s, crab));
		}
	}

	/** It has found its place. */
	private static void lamp(VoyageSession s, boolean may) {
		boolean loop = s.has("s6.d.loop");
		Where where = loop ? LAMP : YARD;
		boolean there = may && s.has("s6.d.done") && (loop || s.has("s6.d.rest")) && s.near(where.at(), 40.0);

		if (!there) {
			gone(s, "s6.probe");
			return;
		}

		if (s.actor("s6.probe") == null) {
			s.asQuest("", () -> {
				Actor probe = s.cast("s6.probe", "probe", where).named("who.s6.probe");
				probe.scale = 0.42F;
			});
		}

		if (loop && s.near(where.at(), 7.0) && !s.talking() && s.every("s6.lamp", 2400)) {
			s.bark("s6.probe", "s6.lamp." + (1 + s.add("s6.lamp", 1) % 3));
		}
	}

	private static boolean lies(VoyageSession s) {
		return s.tide() < 0.16F && (s.hour() > 15.5 || s.hour() < 9.5);
	}

	/** Without the net it lies before its hollow, early and late in the day, while there is no fog down there; and nothing else that hunts comes near. */
	private static void beast(VoyageSession s, boolean may) {
		boolean there = may && s.has("s6.b.free") && s.has("s6.b.done") && lies(s) && s.near(HILL.at(), 64.0) && !s.near(HILL.at(), 12.0);

		if (!there) {
			if (!s.near(HILL.at(), 12.0) || !may || !lies(s)) {
				gone(s, "oldtooth");
			}

			return;
		}

		if (s.actor("oldtooth") == null) {
			s.asQuest("", () -> {
				Actor beast = s.cast("oldtooth", "oldtooth", HILL);
				beast.state |= com.phiro.sabercraft.voyage.fight.OldTooth.FREE;
				beast.safe = true;
				beast.act("sleep");
			});
		}
	}
}
