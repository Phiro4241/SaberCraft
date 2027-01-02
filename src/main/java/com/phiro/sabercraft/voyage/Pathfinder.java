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
	/** While this flag is set no place is announced: its name would fall into a scene. */
	public static final String HUSH = "tmp.places.hush";
	private static final double SEEN = 150.0;

	/** The viewpoint in the bell tower. */
	private static final String FIRST = "view.1";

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
		for (var mark : OsmaraMap.get().marks("view.")) {
			spot(session, mark.name());
		}
	}

	private static void spot(VoyageSession session, String view) {
		if (!session.has(flag(view))) {
			Where at = Finds.place(session, view);
			session.spot(view, at.plus(0.0, 1.1, 0.0)).text("view").hold(14).radius(1.4F).reach(4.5F).then(s -> look(s, view));
		}
	}

	@Override
	public void tick(VoyageSession session) {
		if (session.time() % 10 != 0 || !session.on(Where.PLANET) || session.filming() || session.has("tmp.elsewhere")) {
			// (Elsewhere: in what somebody remembers. Nobody finds a place there.)
			return;
		}

		Vec3 at = session.pos();
		Walked walked = of(session);

		// (Its tower has fallen: one looks out from what is left of it.)
		if (session.spot(FIRST) instanceof Spot spot && spot.at.distanceToSqr(Finds.place(session, FIRST).at()) > 9.0) {
			spot(session, FIRST);
		}
		int cx = (int) Math.floor(at.x / Places.CELL);
		int cz = (int) Math.floor(at.z / Places.CELL);

		if (cx + cz * Places.CELLS != walked.cell) {
			walked.cell = cx + cz * Places.CELLS;
			clear(session, at, 30.0);
		}

		// (Nor in a race or up in space: its name would stand in the middle of the picture. The place is still there afterwards.)
		if (session.talking() || session.has(HUSH) || Vehicles.playing(session) || Flight.flying(session)) {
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

		session.title("place." + name, Places.about(name, Places.sea(session)));
		session.sound("voyage.ui_note", null, 0.8F, 0.75F);
		session.dirty = true;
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
	private static void look(VoyageSession session, String view) {
		if (session.has(flag(view))) {
			return;
		}

		session.set(flag(view));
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
		session.after(40, () -> session.resonance(view.matches("view\\.\\d+") ? 2 : 1));
	}

	/** The six great ones ({@code view.1} to {@code view.6}) are counted among the finds, those with a name are not. */
	private static String flag(String view) {
		return (view.matches("view\\.\\d+") ? "got." : "seen.") + view;
	}
}
