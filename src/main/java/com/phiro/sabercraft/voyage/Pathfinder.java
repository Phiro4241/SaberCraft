package com.phiro.sabercraft.voyage;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: finding one's way: a place entered for the first time is found (its name across the
 * screen, from then on it is on the chart), the ground one has walked clears on the chart, and from
 * the viewpoints ({@code view.1} to {@code view.6}) one learns the land all round.
 */
public final class Pathfinder implements Feature {
	private static final int VIEWS = 6;
	private static final double SEEN = 150.0;

	/** The chart as this session knows it. */
	private static final class Walked {
		boolean[] cells = new boolean[0];
		int cell = -1;
	}

	private static Walked of(VoyageSession s) {
		Walked walked = s.data(Walked.class, Walked::new);

		if (walked.cells.length == 0) {
			walked.cells = Places.walked(s.progress.walked);
		}

		return walked;
	}

	@Override
	public void begin(VoyageSession session) {
		for (int i = 1; i <= VIEWS; i++) {
			String mark = "view." + i;

			if (Where.known(mark) && !session.has("got." + mark)) {
				int number = i;
				session.spot(mark, mark).text("view").hold(14).radius(1.4F).reach(4.5F).then(s -> look(s, number));
			}
		}
	}

	@Override
	public void tick(VoyageSession session) {
		if (session.time() % 10 != 0 || !session.on(Where.PLANET) || session.filming()) {
			return;
		}

		Vec3 at = session.pos();
		Walked walked = of(session);
		int cx = (int) Math.floor(at.x / Places.CELL);
		int cz = (int) Math.floor(at.z / Places.CELL);

		if (cx + cz * Places.CELLS != walked.cell) {
			walked.cell = cx + cz * Places.CELLS;
			clear(session, at, 30.0);
		}

		if (session.talking()) {
			return;
		}

		String zone = session.zone("area.");

		if (!zone.isEmpty()) {
			found(session, zone.substring(5));
		}
	}

	/** A place is found (nothing if it was known). */
	public static void found(VoyageSession session, String name) {
		if (!session.progress().places.add(name)) {
			return;
		}

		session.title("place." + name, "place." + name + ".about");
		session.sound("voyage.ui_note", null, 0.8F, 0.75F);
		session.dirty = true;

		if (OsmaraMap.get().hasMark("travel." + name)) {
			session.toast("place", "place." + name);
		}
	}

	/** The chart is clear round a point from now on. */
	static void clear(VoyageSession session, Vec3 at, double reach) {
		Walked walked = of(session);
		boolean changed = false;

		for (int i = 0; i < walked.cells.length; i++) {
			double x = (i % Places.CELLS + 0.5) * Places.CELL;
			double z = (i / Places.CELLS + 0.5) * Places.CELL;

			if (!walked.cells[i] && Math.hypot(x - at.x, z - at.z) <= reach && Osmara.land((int) x, (int) z)) {
				walked.cells[i] = true;
				changed = true;
			}
		}

		if (changed) {
			session.progress.walked = Places.text(walked.cells);
			session.keep();
		}
	}

	/** Looking out from a viewpoint: what lies round it is on the chart, places by their name. */
	private static void look(VoyageSession session, int number) {
		String view = "view." + number;

		if (session.has("got." + view)) {
			return;
		}

		session.set("got." + view);
		session.unspot(view);
		Vec3 at = session.pos();
		clear(session, at, SEEN);

		for (Places.Place place : Places.all()) {
			if (Math.hypot(place.x() - at.x, place.z() - at.z) < SEEN + 40.0) {
				session.set("seen." + place.id());
			}
		}

		session.title(view, view + ".about");
		session.sound("voyage.wind_high", null, 0.7F, 1.0F);
		session.after(16, () -> session.sound("voyage.ui_note", null, 0.8F, 0.6F));
		session.after(40, () -> session.resonance(2));
	}
}
