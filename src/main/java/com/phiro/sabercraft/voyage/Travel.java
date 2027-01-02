package com.phiro.sabercraft.voyage;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: the chart: where everything is that one may know of (tasks, people met, the ship, the
 * speeder), and the journeys between places one has been to: a moment of black, and one is there,
 * later in the day.
 *
 * <p>The client asks with {@code chart}, and travels with {@code travel <place>} or
 * {@code travel ship}. Whether one may is {@link VoyageSession#travelRefused()}.
 */
public final class Travel implements Feature {
	/** Where the ship stands on the chart when the area has no mark for it yet. */
	private static final Vec3 DOCK = new Vec3(318.0, 85.0, 224.0);

	@Override
	public boolean action(VoyageSession session, String action, String text, CompoundTag data) {
		switch (action) {
			case "chart" -> tell(session);
			case "travel" -> {
				String refused = to(session, text);

				if (refused != null) {
					CompoundTag tag = new CompoundTag();
					tag.putString("refused", refused);
					session.cue("travel", tag);
				}
			}
			default -> {
				return false;
			}
		}

		return true;
	}

	/** Goes to a place one knows, or to the {@code ship}. Returns a text key why not, or null: on the way. */
	public static @Nullable String to(VoyageSession s, String id) {
		String refused = refused(s);

		if (refused != null) {
			return refused;
		}

		boolean ship = "ship".equals(id);
		Places.Place place = Places.of(id);

		if (!ship && (place == null || !place.way() || !s.progress().places.contains(id))) {
			return "map.travel.unknown";
		}

		Where where = ship ? ship(s) : Where.of(java.util.Objects.requireNonNull(place.arrival()));

		if (s.on(where.place()) && s.near(where.at(), 7.0)) {
			return "map.travel.here";
		}

		double hours = ship && s.on(Where.FALCON) ? 0.0 : Places.hours(from(s), ship ? DOCK.x : place.x(), ship ? DOCK.z : place.z());
		boolean ride = Vehicles.riding(s) && !Vehicles.boating(s) && !ship;
		s.data(Way.class, Way::new).until = s.time() + 46;
		s.fade(12, 24, 20, "map.on_the_way");
		s.after(13, () -> {
			Vehicles.off(s);
			s.put(where);
			Vehicles.off(s);

			if (ride) {
				Vehicles.arrive(s, where);
			}

			if (!s.still() && hours > 0.0) {
				s.hour((s.hour() + hours) % 24.0);
			}

			if (!ship) {
				s.safe(where);
			}
		});
		s.after(34, () -> s.sound(ship ? "voyage.door_imp" : ride ? "voyage.speeder_idle" : "voyage.steps_crowd", null, 0.35F, 1.0F));
		return null;
	}

	/** On the way (nothing else may be begun then). */
	private static final class Way {
		int until;
	}

	/** Why one may not travel now (a text key), or null. */
	static @Nullable String refused(VoyageSession s) {
		String refused = s.travelRefused();

		if (refused != null) {
			return refused;
		}

		if (s.time() < s.data(Way.class, Way::new).until) {
			return "map.travel.not_now";
		}

		if (s.on(Where.SPACE) || s.on(Where.FALCON) && !s.has("falcon.landed")) {
			return "map.travel.flying";
		}

		if (s.has("tmp.no_travel") || Vehicles.playing(s)) {
			return "map.travel.quest";
		}

		return null;
	}

	/** Aboard again: up the ramp. */
	private static Where ship(VoyageSession s) {
		return Where.of(Where.known("falcon:ramp") ? "falcon:ramp" : "falcon:hold");
	}

	/** Where the player is on the chart (aboard: where the ship stands). */
	private static Vec3 from(VoyageSession s) {
		return s.on(Where.PLANET) ? s.pos() : dock();
	}

	private static Vec3 dock() {
		return Where.known("town.dock.pad") ? Where.of("town.dock.pad").at() : DOCK;
	}

	// --- What the chart shows ----------------------------------------------------------------------------------

	private static void tell(VoyageSession s) {
		CompoundTag tag = new CompoundTag();
		tag.putString("walked", s.progress().walked);
		tag.putString("place", s.place());
		tag.putDouble("hour", s.hour());
		tag.putFloat("tide", s.tide());
		tag.putBoolean("still", s.still());
		tag.putBoolean("sea", Places.sea(s));
		String refused = refused(s);

		if (refused != null) {
			tag.putString("refused", refused);
		}

		if (!s.on(Where.PLANET)) {
			VoyageSession.put(tag, from(s));
		}

		ListTag ways = new ListTag();

		for (Places.Place place : Places.all()) {
			if (place.way()) {
				CompoundTag way = new CompoundTag();
				way.putString("id", place.id());
				Vec3 at = Where.of(java.util.Objects.requireNonNull(place.arrival())).at();
				way.putBoolean("low", Places.low(at.y));
				ways.add(way);
			}
		}

		tag.put("ways", ways);
		ListTag marks = new ListTag();

		if (s.has("falcon.landed") || s.on(Where.FALCON)) {
			marks.add(mark("ship", "", dock()));
		}

		if (s.has("has.speeder") && !Vehicles.riding(s)) {
			Actor speeder = s.actor(Vehicles.SPEEDER);
			marks.add(mark("speeder", "", speeder != null ? speeder.pos() : new Vec3(s.count("speeder.x") / 10.0, s.count("speeder.y") / 10.0, s.count("speeder.z") / 10.0)));
		}

		for (Quest.Stage stage : s.stages()) {
			if (stage.goal == null || stage.silent && !stage.quest.main()) {
				continue;
			}

			Vec3[] at = new Vec3[1];
			s.asQuest(stage.quest.id, () -> at[0] = stage.goal.apply(s));

			if (at[0] != null) {
				CompoundTag mark = mark(stage.quest.main() ? "main" : "side", stage.quest.id, stage.goalPlace.equals(Where.PLANET) ? at[0] : dock());
				mark.putBoolean("aboard", !stage.goalPlace.equals(Where.PLANET));
				marks.add(mark);
			}
		}

		for (String key : s.progress().people) {
			Actor actor = s.actor(key);

			if (actor != null && !actor.hidden && actor.place.equals(Where.PLANET) && !actor.name.isEmpty()) {
				marks.add(mark("person", actor.name, actor.pos()));
			}
		}

		for (Finds.Find find : Finds.hinted(s)) {
			marks.add(mark("hint", "", Finds.place(s, find.mark()).at()));
		}

		com.phiro.sabercraft.voyage.quest.FreePlay.marks(s, marks::add);
		com.phiro.sabercraft.voyage.quest.s4.Rerun.marks(s, marks::add);
		tag.put("marks", marks);
		s.cue("chart", tag);
	}

	private static CompoundTag mark(String kind, String id, Vec3 at) {
		CompoundTag tag = new CompoundTag();
		tag.putString("kind", kind);
		tag.putString("id", id);
		VoyageSession.put(tag, at);
		return tag;
	}

	@Override
	public void state(VoyageSession session, CompoundTag state) {
		state.putBoolean("chart", OsmaraMap.get().ready() || session.time() > 0);
	}
}
