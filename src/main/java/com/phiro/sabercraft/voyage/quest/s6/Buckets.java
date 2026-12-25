package com.phiro.sabercraft.voyage.quest.s6;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: five buckets on a square at night; one of them has legs and walks as soon as nobody looks. */
public final class Buckets {
	private static final double[][] PLACES = {{279.6, 87.0, 240.8}, {273.2, 87.0, 241.9}, {277.9, 87.0, 246.5}, {272.4, 86.0, 250.6}, {276.6, 86.0, 256.4}, {275.0, 87.0, 244.6}, {270.6, 87.0, 245.6}, {277.4, 87.0, 249.4}};
	private static final int COUNT = 5;
	/** Where it sits when it has been found, and who stands round it. */
	public static final Vec3 SITS = new Vec3(275.4, 87.0, 245.6);
	public static final Where BEFORE = Where.map(275.4, 87.0, 242.6, 0.0F);

	private static final class Kept {
		int[] at = {0, 1, 2, 3, 4};
		int crab = 2;
		int unseen;
		int next;
		int wrong;
		int twitch;
		boolean found;
	}

	private Buckets() {
	}

	private static Where place(int i) {
		return Where.map(PLACES[i][0], PLACES[i][1], PLACES[i][2], i * 67.0F);
	}

	private static Actor thing(VoyageSession s, String key, String look, Where where) {
		Actor actor = s.cast(key, look, where);
		actor.attentive = false;
		actor.name = "";
		return actor;
	}

	public static void begins(VoyageSession s) {
		Kept kept = s.data(Kept.class, Kept::new);
		kept.found = false;
		kept.wrong = 0;
		kept.next = 90;

		for (int i = 0; i < COUNT; i++) {
			kept.at[i] = i;
			put(s, kept, i);
		}
	}

	private static void put(VoyageSession s, Kept kept, int i) {
		Where where = place(kept.at[i]);
		thing(s, "s6.bucket." + i, "prop:bucket:3", where);
		s.spot("s6.bucket." + i, where.at().add(0.0, 0.35, 0.0)).text("s6.bucket").radius(0.5F).reach(3.2F).hold(8).then(x -> lift(x, i));
	}

	/** Whether that place is in the picture. */
	private static boolean looks(VoyageSession s, Vec3 at) {
		Vec3 to = at.add(0.0, 0.3, 0.0).subtract(s.eye());
		return to.length() < 24.0 && to.normalize().dot(s.player().getViewVector(1.0F)) > 0.55;
	}

	public static void tick(VoyageSession s) {
		Kept kept = s.data(Kept.class, Kept::new);

		if (kept.found) {
			return;
		}

		Vec3 now = place(kept.at[kept.crab]).at();
		Actor bucket = s.actor("s6.bucket." + kept.crab);
		kept.next--;

		if (looks(s, now)) {
			kept.unseen = 0;

			// Whoever has been wrong often enough, or takes long, sees it breathe.
			if ((kept.wrong >= 3 || s.age() > 1500) && bucket != null && s.near(now, 9.0) && s.every("s6.breath", 70)) {
				kept.twitch = 9;

				if (!s.has("tmp.s6.hint")) {
					s.set("tmp.s6.hint");
					Finds.say(s, "s6.c.hint");
				}
			}
		} else {
			kept.unseen++;
		}

		if (bucket != null) {
			kept.twitch = Math.max(0, kept.twitch - 1);
			bucket.y = now.y + (kept.twitch > 0 ? 0.05 * Math.sin(kept.twitch * Math.PI / 4.5) * Math.signum(kept.twitch) : 0.0);
			bucket.roll = kept.twitch > 0 ? (float) (5.0 * Math.sin(kept.twitch * 1.4)) : 0.0F;
		}

		if (kept.unseen > 26 && kept.next <= 0) {
			moves(s, kept);
		}
	}

	private static void moves(VoyageSession s, Kept kept) {
		List<Integer> free = new ArrayList<>();

		for (int p = 0; p < PLACES.length; p++) {
			int place = p;
			boolean taken = java.util.Arrays.stream(kept.at).anyMatch(at -> at == place);

			if (!taken && !looks(s, place(p).at()) && !s.near(place(p).at(), 3.0)) {
				free.add(p);
			}
		}

		if (free.isEmpty()) {
			return;
		}

		kept.at[kept.crab] = free.get(s.random.nextInt(free.size()));
		kept.next = 130;
		put(s, kept, kept.crab);
		Vec3 at = place(kept.at[kept.crab]).at();

		for (int i = 0; i < 3; i++) {
			s.after(i * 5, () -> s.sound("voyage.crab_click", at, 0.8F, 1.7F));
		}

		if (!s.has("tmp.s6.clack")) {
			s.set("tmp.s6.clack");
			s.after(18, () -> Finds.say(s, "s6.c.clack"));
		}
	}

	private static void lift(VoyageSession s, int which) {
		Kept kept = s.data(Kept.class, Kept::new);

		if (kept.found) {
			return;
		}

		s.sound("voyage.grate", place(kept.at[which]).at(), 0.4F, 1.7F);

		if (which != kept.crab) {
			kept.wrong = Math.min(4, kept.wrong + 1);
			kept.unseen = 27;
			kept.next = 0;
			Finds.say(s, "s6.c.wrong." + kept.wrong);
			return;
		}

		kept.found = true;
		Vec3 at = place(kept.at[which]).at();
		s.dismiss("s6.bucket." + which);

		for (int i = 0; i < COUNT; i++) {
			s.unspot("s6.bucket." + i);
		}

		crab(s, new Where(Where.PLANET, at, Where.look(at, s.pos())));
		thing(s, "s6.bucket.off", "prop:bucket:3", new Where(Where.PLANET, at.add(0.9, 0.17, 0.3), 70.0F)).roll = 90.0F;
		s.sound("voyage.crab_wake", at, 0.9F, 1.8F);
		s.effect("saltburst", at, 0.4);
		Finds.say(s, "s6.c.found");
		s.after(100, s::next);
	}

	/** Small, pink and without a house. */
	static Actor crab(VoyageSession s, Where where) {
		Actor crab = s.cast("s6.crab", "crab:bare", where);
		crab.scale = 0.34F;
		crab.radius = 0.3F;
		crab.height = 0.4F;
		crab.attentive = false;
		crab.name = "";
		return crab;
	}

	/** What it wears by now, on its back; follows it. */
	static void wears(VoyageSession s, @Nullable Actor crab) {
		String look = s.has("s6.c.helmet") ? "prop:dive_helmet" : s.has("s6.c.pot") ? "prop:soup_pot:34" : s.has("s6.c.bucket") ? "prop:bucket:3" : "";

		if (crab == null || look.isEmpty()) {
			return;
		}

		Actor shell = s.actor("s6.crab.shell");

		if (shell == null) {
			shell = thing(s, "s6.crab.shell", look, crab.where());
			shell.scale = s.has("s6.c.helmet") ? 0.85F : s.has("s6.c.pot") ? 1.2F : 1.1F;
		}

		shell.at(new Where(crab.place, crab.pos().add(0.0, 0.1 + 0.02 * Math.sin(s.time() * 0.35), 0.0), crab.yaw + 180.0F));
	}

	// --- The people from the house ----------------------------------------------------------------------------------------------------------

	public static void scene(VoyageSession s) {
		crab(s, new Where(Where.PLANET, SITS, 180.0F));
		thing(s, "s6.bucket.off", "prop:bucket:3", new Where(Where.PLANET, SITS.add(0.8, 0.17, 0.2), 70.0F)).roll = 90.0F;
		s.cast("bexa", Where.map(273.4, 87.0, 246.6, -140.0F)).act("crossed").hold("");
		s.cast("nilo", Where.map(277.5, 87.0, 246.9, 140.0F)).act("think").hold("lantern");
	}

	/** Three houses to choose from. */
	public static void things(VoyageSession s) {
		thing(s, "s6.shell.helmet", "prop:dive_helmet", new Where(Where.PLANET, SITS.add(-0.9, 0.0, -0.9), 180.0F));
		thing(s, "s6.shell.pot", "prop:soup_pot:31", new Where(Where.PLANET, SITS.add(0.1, 0.0, -1.1), 20.0F));
		s.sound("voyage.cup_down", SITS, 0.8F, 0.6F);
	}

	/** It moves in. */
	public static void in(VoyageSession s) {
		for (String key : List.of("s6.shell.helmet", "s6.shell.pot")) {
			if (s.has(key.equals("s6.shell.pot") ? "s6.c.pot" : "s6.c.helmet")) {
				s.dismiss(key);
			}
		}

		if (s.has("s6.c.bucket")) {
			s.dismiss("s6.bucket.off");
		}

		s.sound("voyage.crab_click", SITS, 1.0F, 1.6F);
		wears(s, s.actor("s6.crab"));
	}
}
