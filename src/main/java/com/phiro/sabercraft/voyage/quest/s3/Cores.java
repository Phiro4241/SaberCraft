package com.phiro.sabercraft.voyage.quest.s3;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Side;

/**
 * Phase 34: where the cores lie: four places far apart, no marker, only what he remembers of them
 * and the noise each of them makes. Taken up and held to the eye, a core plays what is on it.
 */
final class Cores {
	/** A place: the stage in which it is looked for, where one stands before it, and what it sounds like. */
	record Place(int core, String stage, Where before, Vec3 at, float yaw, String sound, float pitch, int every) {
	}

	static final List<Place> PLACES = List.of(
			new Place(1, "pumps", Where.map(279.8, 76.0, 292.4, 0.0F), new Vec3(280.12, 77.5, 294.32), 160.0F, "voyage.hammer", 1.35F, 46),
			new Place(2, "swing", Where.map(528.4, 59.0, 150.2, -40.0F), new Vec3(529.9, 63.6, 153.02), 20.0F, "voyage.rope_creak", 1.0F, 74),
			new Place(3, "anchor", Where.map(399.8, 67.0, 359.6, 180.0F), new Vec3(394.7, 67.52, 359.2), 60.0F, "voyage.fog_wind", 1.5F, 90),
			new Place(4, "clock", Where.map(403.8, 62.0, 175.5, 100.0F), new Vec3(396.6, 62.02, 175.3), 200.0F, "voyage.ui_tick", 0.7F, 30));

	/** From how far one hears it. */
	private static final double HEARD = 26.0;

	private Cores() {
	}

	/** Once: gone back to wherever the last core lay, at the hour it was. */
	static void back(VoyageSession s) {
		int hour = s.count("s3.hour");

		if (hour > 0) {
			s.count("s3.hour", 0);
			s.hour((hour - 1) / 100.0);
			s.tideNow();
		}
	}

	static void stage(Quest quest, int number) {
		Place place = PLACES.get(number - 1);
		quest.stage(place.stage)
				.talk("seventeen", "s3.where." + place.stage)
				.enter(s -> {
					if (number > 1) {
						s.item("core." + (number - 1));
						back(s);
					}

					// (This one is to be heard again.)
					s.unset("tmp.s3.found");
					lay(s, place);
				})
				.tick(s -> sounds(s, place));
	}

	private static void lay(VoyageSession s, Place place) {
		Actor core = core(s, place.at, place.yaw);

		if (place.core == 1) {
			// The second of the two pipes.
			Actor pipe = s.cast("s3.pipe", "prop:pipe_up_2:4", Where.map(279.75, 76.4, 294.5, 180.0F));
			pipe.attentive = false;
			pipe.name = "";
		}

		core.scale = 1.0F;
		if (place.core == 3) {
			Actor cloth = s.cast("s3.cloth", "thing:cloth", new Where(Where.PLANET, place.at.add(0.0, -0.02, 0.0), 0.0F));
			cloth.attentive = false;
			cloth.name = "";
		}

		Side.spot(s, "s3.core", place.at.add(0.0, 0.12, 0.0)).text("s3.core").radius(0.55F).reach(place.core == 2 ? 4.6F : 3.4F).hold(10).secret().then(x -> takes(x, place));
	}

	static Actor core(VoyageSession s, Vec3 at, float yaw) {
		Actor core = s.cast("s3.core", "find:core", new Where(Where.PLANET, at, yaw));
		core.attentive = false;
		core.name = "";
		return core;
	}

	private static void takes(VoyageSession s, Place place) {
		if (!Side.free(s)) {
			return;
		}

		s.unspot("s3.core");
		s.sound("voyage.ui_item", null, 0.6F, 0.8F);
		s.set("tmp.s3.found");
		s.after(Math.max(20, Side.think(s, "s3.find." + place.core) - 30), () -> eye(s, place.core, place.at));
	}

	/** The core before the eye: the use that begins the memory. */
	static void eye(VoyageSession s, int core, Vec3 at) {
		Side.spot(s, "s3.look", at.add(0.0, 0.12, 0.0)).text("s3.look").radius(0.8F).reach(4.6F).hold(26).then(x -> {
			if (!Side.free(x)) {
				return;
			}

			x.unspot("s3.look");
			x.count("s3.hour", 1 + (int) Math.round(x.hour() * 100.0));
			x.sound("droid.r2d2.interact", at, 0.4F, 0.5F);
			x.sound("voyage.force_echo", null, 0.8F, 0.55F);
			x.fade(16, 24, 0, "");
			x.after(17, x::next);
		});
	}

	private static void sounds(VoyageSession s, Place place) {
		if (!s.on(Where.PLANET) || !s.near(place.at, HEARD) || s.has("tmp.s3.found")) {
			return;
		}

		if (s.every("s3.knock", place.every)) {
			float loud = place.core == 3 ? 1.0F : 0.8F;

			if (place.core == 1) {
				// Always four.
				for (int i = 0; i < 4; i++) {
					s.after(1 + i * 6, () -> s.sound(place.sound, place.at, 0.8F, place.pitch));
				}
			} else {
				s.sound(place.sound, place.at, loud, place.pitch);
			}
		}

		if (place.core == 2 && s.every("s3.giggle", 210)) {
			s.sound("voyage.children_far", place.at, 0.7F, 1.0F);
		}
	}
}
