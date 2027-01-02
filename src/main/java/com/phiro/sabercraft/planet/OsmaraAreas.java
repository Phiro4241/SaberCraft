package com.phiro.sabercraft.planet;

import java.util.List;

import com.phiro.sabercraft.planet.area.Cove;
import com.phiro.sabercraft.planet.area.CustomsFort;
import com.phiro.sabercraft.planet.area.Gauge9;
import com.phiro.sabercraft.planet.area.Highlands;
import com.phiro.sabercraft.planet.area.Keelhaven;
import com.phiro.sabercraft.planet.area.Lighthouse;
import com.phiro.sabercraft.planet.area.Mistwharf;
import com.phiro.sabercraft.planet.area.OldQuay;
import com.phiro.sabercraft.planet.area.RibValley;
import com.phiro.sabercraft.planet.area.SaltFlats;
import com.phiro.sabercraft.planet.area.StationDusk;
import com.phiro.sabercraft.planet.area.Trench;
import com.phiro.sabercraft.planet.area.UpperTown;
import com.phiro.sabercraft.planet.area.Wilds;

/** Phase 34: the planet's areas in the order they are built (a later one may build on an earlier one's work). */
public final class OsmaraAreas {
	private OsmaraAreas() {
	}

	static List<Area> all() {
		return List.of(
				new Wilds(),
				new Highlands(),
				new UpperTown(),
				new Keelhaven(),
				new OldQuay(),
				new Lighthouse(),
				new Mistwharf(),
				new SaltFlats(),
				new RibValley(),
				new Trench(),
				new CustomsFort(),
				new StationDusk(),
				new Gauge9(),
				new Cove());
	}
}
