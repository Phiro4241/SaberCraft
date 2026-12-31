package com.phiro.sabercraft.voyage.fight;

import java.util.ArrayList;
import java.util.List;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Ways;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: where animals do not go: through doors, and into the rooms people live and work in. Caves, wrecks and ruins are theirs as much as anybody's. Whoever
 * was put into a room by the story moves about in it, and whoever has got into one by accident gets out again.
 */
public final class Rooms {
	/** Named as rooms, but open to everything that lives out there. */
	private static final List<String> OPEN = List.of("in.wreck", "in.ruin", "in.skullcave", "in.wilds.", "in.mine", "in.cove", "in.choir", "in.light.cave", "in.farms.barn");
	private static @Nullable Int2ObjectOpenHashMap<List<OsmaraMap.Zone>> columns;

	private Rooms() {
	}

	private static synchronized Int2ObjectOpenHashMap<List<OsmaraMap.Zone>> columns() {
		Int2ObjectOpenHashMap<List<OsmaraMap.Zone>> all = columns;

		if (all == null) {
			all = new Int2ObjectOpenHashMap<>();

			for (OsmaraMap.Zone zone : OsmaraMap.get().zones()) {
				if (!zone.indoors() || !zone.name().startsWith("in.") || OPEN.stream().anyMatch(zone.name()::startsWith)) {
					continue;
				}

				AABB box = zone.box();

				for (int x = Mth.floor(box.minX); x < Mth.ceil(box.maxX); x++) {
					for (int z = Mth.floor(box.minZ); z < Mth.ceil(box.maxZ); z++) {
						all.computeIfAbsent(x * Osmara.SIZE + z, unused -> new ArrayList<>(2)).add(zone);
					}
				}
			}

			columns = all;
		}

		return all;
	}

	/** The room of people a place on the ground lies in, or null: out in the open. */
	public static @Nullable String at(double x, double y, double z) {
		List<OsmaraMap.Zone> there = columns().get(Mth.floor(x) * Osmara.SIZE + Mth.floor(z));

		if (there != null) {
			for (OsmaraMap.Zone zone : there) {
				if (zone.box().contains(x, y + 0.6, z)) {
					return zone.name();
				}
			}
		}

		return null;
	}

	static @Nullable String at(Actor actor) {
		return actor.place.equals(Where.PLANET) ? at(actor.x, actor.y, actor.z) : null;
	}

	/** What is shut to an animal: every door, and every room but the one it is in or belongs to. */
	static Ways.Shut shut(VoyageSession s, Actor animal, Vec3 home) {
		Ways ways = s.ways(animal.place);

		if (!animal.place.equals(Where.PLANET)) {
			return (x, floor, z) -> ways.door(Mth.floor(x), floor, Mth.floor(z));
		}

		String here = at(animal);
		String own = at(home.x, home.y, home.z);
		return (x, floor, z) -> {
			if (ways.door(Mth.floor(x), floor, Mth.floor(z))) {
				return true;
			}

			String room = at(x, floor, z);
			return room != null && !room.equals(here) && !room.equals(own);
		};
	}
}
