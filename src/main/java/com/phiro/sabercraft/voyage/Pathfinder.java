package com.phiro.sabercraft.voyage;

import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: finding one's way: a place entered for the first time is found (its name across the
 * screen, from then on it is on the map), and lamps and other safe places are kept to be put back at.
 */
public final class Pathfinder implements Feature {
	@Override
	public void tick(VoyageSession session) {
		if (session.time() % 10 != 0 || !session.on(Where.PLANET) || session.filming() || session.talking()) {
			return;
		}

		String zone = session.zone("area.");

		if (zone.isEmpty()) {
			return;
		}

		String name = zone.substring(5);

		if (session.progress().places.add(name)) {
			session.title("place." + name, "place." + name + ".about");
			session.dirty = true;

			if (OsmaraMap.get().hasMark("travel." + name)) {
				session.toast("place", "place." + name);
			}
		}
	}
}
