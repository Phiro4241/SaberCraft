package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: what lies about to be found: shells that keep a voice, datapads, parts of a saber,
 * crystals, pouches and crates, and small things worth a look. {@link #TABLE} says what lies on
 * the marks {@code find.<part>.1..n} of each part of the coast and on {@code find.w1..n} of the wilds.
 * What a pouch or a crate has to say for itself is {@code found.<part>.<n>}, if there is such a text.
 *
 * <p>What was found is kept as {@code got.<id>} ({@code got.shell.3}, {@code got.crystal.blue}).
 * A thing to look at is any text {@code look.<mark>} in the script whose mark exists.
 * Other parts of the chapter give finds of their own with {@code s.item("crystal.yellow")}.
 */
public final class Finds implements Feature {
	/** Something laid out. {@code worth}: credits in it. {@code when}: it is there only then. {@code need}: it can be taken only then. */
	public record Find(String id, String kind, String part, String mark, Where where, int worth, @Nullable Cond when, @Nullable Cond need) {
		public String flag() {
			return "got." + this.id;
		}
	}

	/** The parts of the coast by their marks, the place of the chart each belongs to, what lies there: {@code id[:credits][?when][!need]}, {@code -} for nothing. */
	private static final String[][] TABLE = {
			{"town", "keelhaven", "shell.5", "pad.1", "part.guardian", "shell.1", "shell.2", "crate.1:20", "credits.2:10", "credits.3:8", "credits.1:9"},
			{"upper", "uppertown", "crate.2:20", "credits.4:10", "credits.18:7", "credits.17:9", "credits.19:5", "crate.15:18", "credits.20:7", "crate.16:20"},
			{"highlands", "farms", "shell.4", "part.tano", "pad.10", "crate.3:22", "credits.5:11", "credits.21:8", "credits.22:7", "credits.23:6"},
			{"oldquay", "oldquay", "shell.12?done:m6", "part.anakin", "shell.10", "credits.6:12", "crate.4:20", "credits.24:8", "credits.25:7"},
			{"lighthouse", "lighthouse", "shell.11", "crystal.blue", "credits.7:10", "crate.5:20", "credits.26:11"},
			{"trench", "trench", "crystal.purple", "shell.8", "part.dooku", "pad.9", "crate.6:28", "credits.27:12", "crate.17:24", "credits.28:14", "credits.29:9", "credits.30:9"},
			{"fort", "fort", "part.skywalker", "shell.7", "pad.2", "pad.3", "credits.8:15", "crate.7:28"},
			{"dusk", "dusk", "crystal.red", "pad.4", "pad.5", "credits.9:15", "crate.8:30", "credits.31:12"},
			{"flats", "saltflats", "shell.6", "part.standard", "pad.8", "credits.10:10", "crate.9:22", "credits.32:6", "credits.33:5"},
			{"ribs", "ribvalley", "shell.9", "part.kenobi", "credits.11:12", "crate.10:24", "credits.34:8"},
			{"gauge", "gauge9", "pad.6", "credits.12:10", "crate.11:20", "credits.35:6"},
			{"mist", "mistwharf", "shell.3", "part.ezra", "credits.13:9", "crate.12:18", "credits.36:6"},
			{"cove", "cove", "credits.14:12", "pad.7", "crate.13:28", "crystal.mute", "credits.37:14"},
			// The wilds: 1 the end of the old railway, 5 pipes in the wind, 10 a clock of stones, 15 a hermit's, 20 a ferry,
			// 25 a cave to listen in, 30 a town as small as a table, 35 behind the salt that falls, 40 over a maze.
			{"w", "", "crystal.white!skill.echo,skill.push,skill.pull,skill.leap,skill.lamplight", "crate.14:26", "credits.15:9", "credits.16:7",
					"credits.38:5", "credits.39:8", "credits.40:12", "credits.41:6", "crate.18:18", "credits.42:7", "credits.43:8", "credits.44:5", "crate.19:22", "credits.45:6",
					"credits.46:4", "credits.47:10", "credits.48:5", "credits.49:9", "credits.50:6", "crate.20:18", "credits.51:7", "credits.52:3", "crate.21:18", "credits.53:12",
					"credits.54:7", "credits.55:9", "credits.56:8", "credits.57:5", "credits.58:11", "credits.59:4", "credits.60:6", "credits.61:7", "credits.62:5", "credits.63:6",
					"credits.64:8", "crate.22:20", "credits.65:10", "credits.66:7", "credits.67:5", "crate.23:22", "crate.24:26", "crate.25:20", "credits.68:9"}};
	/** Things to look at that are not before one who stands on their mark (map space). */
	private static final Map<String, Vec3> THINGS = Map.ofEntries(thing("town.cantina.stage", 287.6, 84.9, 282.5), thing("town.tower.bell", 260.9, 112.3, 250.5), thing("town.roofs.3", 288.5, 99.75, 265.2),
			thing("town.quay.lamp", 344.0, 88.95, 264.72), thing("town.medic.desk", 287.25, 87.85, 225.0), thing("upper.school", 200.75, 101.3, 254.9), thing("upper.tarn.desk", 227.5, 109.9, 214.25),
			thing("cemetery.tree", 200.75, 106.1, 158.3), thing("house.kitchen.table", 304.75, 85.8, 363.05), thing("cove.map", 87.5, 78.9, 425.75), thing("cove.bunk", 74.7, 78.36, 435.6),
			thing("gauge.window", 160.2, 45.75, 632.5), thing("mist.smoke", 571.8, 78.64, 381.0), thing("wreck.galley", 428.95, 57.25, 579.3), thing("farms.barn", 133.4, 109.2, 129.4),
			thing("wilds.swing", 531.2, 60.6, 152.6), thing("wilds.hermit", 441.2, 58.2, 403.5), thing("wilds.hermit.table", 436.4, 55.82, 402.7), thing("wilds.fold", 86.5, 100.25, 329.35),
			thing("wilds.giant", 141.5, 110.8, 51.4), thing("wilds.frontrow", 407.22, 78.7, 327.07), thing("wilds.buoys", 436.1, 58.3, 322.2), thing("wilds.anchor", 398.5, 67.1, 358.5),
			thing("wilds.pod", 65.9, 64.3, 570.9), thing("wilds.boatcave.door", 31.6, 68.1, 489.3), thing("wilds.labyrinth", 535.9, 54.7, 533.05), thing("wilds.watch", 260.2, 73.55, 720.95),
			thing("wilds.crash", 547.9, 60.5, 63.4), thing("wilds.orchard", 213.2, 53.8, 505.4));
	private static final String FALLEN = "w.town.tower.fallen";
	/** Where the bell lies once the tower has lost its head. */
	private static final Vec3 BELL = new Vec3(280.5, 88.0, 237.4);
	/** The places that are somewhere else once the world has changed there: the tower without its head; what somebody carried out of the burning house. */
	private static final Map<String, Moved> MOVED = Map.of("town.tower.bell", new Moved(FALLEN, Where.map(279.0, 87.0, 239.4, -145.0F)),
			"view.1", new Moved(FALLEN, Where.map(257.5, 99.5, 251.5, -70.0F)), "find.mist.2", new Moved("w.mist.burnt", Where.map(534.6, 76.0, 428.6, 30.0F)));
	/** How many of each there are in all (some come from quests). */
	public static final Map<String, Integer> ALL = new LinkedHashMap<>();
	/** Within so many blocks a thing is there, and can be used. */
	private static final double NEAR = 58.0;
	private static final double HAND = 10.0;
	/** So far down a thing falls whose floor is gone. */
	private static final double DEEP = 48.0;
	private static @Nullable List<Find> laid;
	private static @Nullable List<String> looks;

	static {
		ALL.put("shell", 12);
		ALL.put("part", 8);
		ALL.put("crystal", 6);
		ALL.put("pad", 10);
		ALL.put("core", 5);
		ALL.put("lamp", 7);
		ALL.put("view", 6);
	}

	/** Everything laid out on the map as it is. */
	public static synchronized List<Find> all() {
		if (laid != null) {
			return laid;
		}

		List<Find> list = new ArrayList<>();

		for (String[] part : TABLE) {
			String prefix = part[0].equals("w") ? "find.w" : "find." + part[0] + ".";

			for (int i = 2; i < part.length; i++) {
				String mark = prefix + (i - 1);

				if (part[i].equals("-")) {
					continue;
				}

				if (Where.known(mark)) {
					list.add(find(part[i], part[1], mark));
				} else {
					SaberCraft.LOGGER.warn("Voyage: no place on the map for {}: {}", part[i], mark);
				}
			}
		}

		laid = List.copyOf(list);
		return laid;
	}

	private static Find find(String text, String part, String mark) {
		Cond need = null;
		Cond when = null;
		int at = text.indexOf('!');

		if (at > 0) {
			need = Cond.of(text.substring(at + 1));
			text = text.substring(0, at);
		}

		at = text.indexOf('?');

		if (at > 0) {
			when = Cond.of(text.substring(at + 1));
			text = text.substring(0, at);
		}

		at = text.indexOf(':');
		int worth = at > 0 ? Integer.parseInt(text.substring(at + 1)) : 0;
		String id = at > 0 ? text.substring(0, at) : text;
		return new Find(id, id.substring(0, id.indexOf('.')), part, mark, Where.of(mark), worth, when, need);
	}

	/** The marks with something to look at. */
	private static synchronized List<String> looks() {
		if (looks == null) {
			String prefix = Script.PREFIX + "look.";
			looks = Script.texts(false).keySet().stream().filter(key -> key.startsWith(prefix)).map(key -> key.substring(prefix.length())).filter(Where::known).toList();
		}

		return looks;
	}

	/** The map was built anew (tests). */
	public static synchronized void forget() {
		laid = null;
		looks = null;
	}

	/** What a map bought from a trader or the tide chart shows of what is still to be found. */
	static List<Find> hinted(VoyageSession s) {
		List<Find> list = new ArrayList<>();
		boolean everything = s.has("got.tidechart");

		for (Find find : all()) {
			if (!s.has(find.flag()) && (everything || s.has("map." + region(find))) && (find.when == null || find.when.test(s)) && !find.kind.equals("credits")) {
				list.add(find);
			}
		}

		return list;
	}

	/** Which of the three maps shows it: {@code town}, {@code basin}, {@code heights}. */
	private static String region(Find find) {
		return switch (find.part) {
			case "keelhaven", "uppertown", "oldquay" -> "town";
			case "farms", "fort", "dusk", "cove", "gauge9" -> "heights";
			default -> "basin";
		};
	}

	// --- In the world --------------------------------------------------------------------------------------------

	@Override
	public void tick(VoyageSession s) {
		if (s.time() % 10 != 3 || !s.on(Where.PLANET) || s.filming() || !OsmaraMap.get().ready()) {
			return;
		}

		Vec3 at = s.pos();

		for (Find find : all()) {
			double off = place(s, find.mark).at().distanceToSqr(at);
			String key = "find." + find.id;
			boolean got = s.has(find.flag());
			boolean crate = find.kind.equals("crate");
			boolean there = off < NEAR * NEAR && (!got || crate) && (find.when == null || find.when.test(s));
			Actor actor = s.actor(key);

			if (actor != null && s.time() % 40 == 3 && ground(s, actor.where(), 0.0, 0.0) < -90.0 && below(s, actor.where()) != null) {
				// (What it lay on has just burnt away or fallen: it is laid anew.)
				s.remove(actor);
				s.unspot(key);
				actor = null;
			}

			if (!there) {
				if (actor != null && (got && !crate || off > (NEAR + 12.0) * (NEAR + 12.0))) {
					s.remove(actor);
					s.unspot(key);
				}

				continue;
			}

			if (actor == null) {
				actor = lay(s, find, key);
				actor.state = got ? 1 : 0;
			}

			// (It may lie a good way below its mark.)
			off = actor.pos().distanceToSqr(at);

			if (!got && off < HAND * HAND && s.spot(key) == null) {
				Vec3 lies = actor.pos().add(0.0, 0.25, 0.0);
				s.asQuest("", () -> s.spot(key, lies).text("find." + find.kind).hold(crate ? 22 : 0).radius(0.75F).reach(3.4F).then(x -> take(x, find)));
			} else if (off > (HAND + 4.0) * (HAND + 4.0) || got) {
				s.unspot(key);
			}
		}

		for (String mark : looks()) {
			String key = "look." + mark;
			Vec3 stands = place(s, mark).at();
			double off = stands.distanceToSqr(at);

			if (off < HAND * HAND && s.spot(key) == null && !s.has(key) && free(s, stands)) {
				s.asQuest("", () -> s.spot(key, ahead(s, mark)).text("look").radius(0.9F).reach(3.6F).secret().then(x -> look(x, key)));
			} else if (off > (HAND + 4.0) * (HAND + 4.0)) {
				s.unspot(key);
			}
		}
	}

	/** Where a named place (of a find, to look at, to look out from) is as the world is now. */
	static Where place(VoyageSession s, String mark) {
		return MOVED.get(mark) instanceof Moved moved && s.has(moved.flag) ? moved.where : Where.of(mark);
	}

	private record Moved(String flag, Where where) {
	}

	/** Whether nothing a quest needs is just there. */
	private static boolean free(VoyageSession s, Vec3 at) {
		for (Quest.Stage stage : s.stages()) {
			for (String use : stage.uses.keySet()) {
				if (s.spot(use) instanceof Spot spot && spot.at.distanceToSqr(at) < 4.0) {
					return false;
				}
			}
		}

		return true;
	}

	private static Map.Entry<String, Vec3> thing(String mark, double x, double y, double z) {
		return Map.entry(mark, new Vec3(x, y, z));
	}

	/** What one looks at from a mark: a little before it, as far as nothing is in the way, or the thing itself where that is somewhere else. */
	private static Vec3 ahead(VoyageSession s, String mark) {
		if (mark.equals("town.tower.bell") && s.has(FALLEN)) {
			return BELL;
		}

		if (THINGS.get(mark) instanceof Vec3 thing) {
			return thing;
		}

		Where where = place(s, mark);
		Vec3 from = s.world(where.at().add(0.0, 1.35, 0.0));
		double rad = Math.toRadians(where.yaw());
		// (The boards of the races hang higher than what lies about.)
		Vec3 way = new Vec3(-Math.sin(rad), mark.startsWith("wilds.race.") ? 0.24 : -0.22, Math.cos(rad));
		var hit = s.level(where.place()).clip(new ClipContext(from, from.add(way.scale(1.9)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
		double far = hit.getType() == HitResult.Type.BLOCK ? Math.max(0.3, hit.getLocation().distanceTo(from) - 0.2) : 1.7;
		return where.at().add(0.0, 1.35, 0.0).add(way.scale(far));
	}

	/**
	 * The place itself, on whatever really lies there (sand, a table): a mark may be a little off.
	 * Where steps of the ground meet, it goes a hand's breadth aside to the evenest spot, so that nothing sinks into an edge.
	 */
	private static Where settled(VoyageSession s, Where where) {
		Vec3 best = null;
		double least = 1.0E9;

		for (int i = 0; i < 9; i++) {
			// The middle first, then the sides, then the corners.
			int cell = new int[] {4, 1, 3, 5, 7, 0, 2, 6, 8}[i];
			double dx = (cell % 3 - 1) * 0.28;
			double dz = (cell / 3 - 1) * 0.28;
			double low = 1.0E9;
			double high = -1.0E9;

			for (int k = 0; k < 5; k++) {
				double y = ground(s, where, dx + (k == 0 ? 0.0 : (k & 1) == 0 ? 0.17 : -0.17), dz + (k == 0 ? 0.0 : k > 2 ? 0.17 : -0.17));
				low = Math.min(low, y);
				high = Math.max(high, y);
			}

			if (high < -90.0) {
				continue;
			}

			double cost = high - low + Math.abs(high) * 0.3 + i * 0.004;

			if (cost < least - 1.0E-6) {
				least = cost;
				best = new Vec3(dx, high, dz);
			}
		}

		return best != null ? where.plus(best.x, best.y, best.z) : below(s, where) instanceof Where fallen ? fallen : where;
	}

	/** Where a thing comes to lie whose floor is gone (after a fire, after the tower's fall): on what is below; null if there is nothing. */
	private static @Nullable Where below(VoyageSession s, Where where) {
		Vec3 at = s.world(where.at());
		var hit = s.level(where.place()).clip(new ClipContext(at, at.add(0.0, -DEEP, 0.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
		return hit.getType() == HitResult.Type.BLOCK && !hit.isInside() ? where.plus(0.0, hit.getLocation().y - at.y, 0.0) : null;
	}

	/** How much higher than the mark the ground really is there, as one sees it (thin layers count whole); -99 if there is none. */
	private static double ground(VoyageSession s, Where where, double dx, double dz) {
		Vec3 at = s.world(where.at()).add(dx, 0.0, dz);
		double y = -99.0;

		for (ClipContext.Block shape : new ClipContext.Block[] {ClipContext.Block.COLLIDER, ClipContext.Block.VISUAL}) {
			for (double up = 0.45; up < 1.4; up += 0.45) {
				Vec3 from = at.add(0.0, up, 0.0);
				var hit = s.level(where.place()).clip(new ClipContext(from, at.add(0.0, -1.2, 0.0), shape, ClipContext.Fluid.NONE, CollisionContext.empty()));

				if (hit.getType() == HitResult.Type.BLOCK && !hit.isInside() && hit.getLocation().y < from.y - 0.01) {
					y = Math.max(y, hit.getLocation().y - at.y);
					break;
				}
			}
		}

		return y;
	}

	private static Actor lay(VoyageSession s, Find find, String key) {
		Actor actor = new Actor(key, "find:" + find.kind, settled(s, place(s, find.mark)));
		actor.radius = find.kind.equals("crate") ? 0.42F : 0.2F;
		actor.height = find.kind.equals("crate") ? 0.6F : 0.3F;
		actor.solid = find.kind.equals("crate");
		actor.attentive = false;
		actor.progress = find.kind.equals("crystal") ? colour(find.id) / 16.0F : 0.0F;
		s.asQuest("", () -> s.add(actor));
		return actor;
	}

	/** The colours of the crystals, by number, for their model. */
	private static int colour(String id) {
		return switch (id) {
			case "crystal.blue" -> 0;
			case "crystal.purple" -> 1;
			case "crystal.yellow" -> 2;
			case "crystal.red" -> 3;
			case "crystal.white" -> 4;
			default -> 5;
		};
	}

	/** Taken by the player. */
	public static void take(VoyageSession s, Find find) {
		if (s.has(find.flag())) {
			return;
		}

		String key = "find." + find.id;

		if (find.need != null && !find.need.test(s)) {
			say(s, "find." + find.id.substring(find.id.indexOf('.') + 1) + ".no");
			s.sound("voyage.force_fail", place(s, find.mark).at(), 0.4F, 1.2F);
			return;
		}

		s.unspot(key);
		Actor actor = s.actor(key);

		if (find.kind.equals("crate")) {
			s.set(find.flag());

			if (actor != null) {
				actor.state = 1;
			}

			s.sound("voyage.door_wood", place(s, find.mark).at(), 0.6F, 1.5F);
			s.sound("voyage.ui_coin", null, 0.6F, 1.0F);
			s.give(find.worth);
			int told = story(s, find);

			// (What one needs just now is in it, too.)
			if (s.count("bacta") < com.phiro.sabercraft.voyage.fight.Healing.most(s)) {
				s.add("bacta", 1);
				s.after(told, () -> say(s, "find.crate.bacta"));
			} else if (s.has("has.lamp") && Lamps.ember(s) < 0.7F) {
				Lamps.fill(s, 0.5F);
				s.after(told, () -> say(s, "find.crate.oil"));
			}

			return;
		}

		if (actor != null) {
			s.remove(actor);
		}

		s.effect("glow", (s.actor("find." + find.id) instanceof Actor it ? it.pos() : place(s, find.mark).at()).add(0.0, 0.3, 0.0), 0.7);

		switch (find.kind) {
			case "credits" -> {
				s.set(find.flag());
				s.sound("voyage.ui_coin", null, 0.6F, 1.1F);
				s.give(find.worth);
				story(s, find);
			}
			case "shell" -> {
				s.item(find.id);
				s.add("shells", 1);
				s.sound("voyage.sea_memory", null, 0.6F, 1.0F);
				s.after(50, () -> s.resonance(1));
				speak(s, find.id, 1, 24);
			}
			case "pad" -> {
				s.item(find.id);
				s.sound("voyage.ui_item", null, 0.6F, 1.0F);
				CompoundTag tag = new CompoundTag();
				tag.putString("id", find.id);
				s.open("read", tag);
			}
			default -> {
				s.item(find.id);
				s.sound(find.kind.equals("crystal") ? "voyage.ui_skill" : "voyage.ui_item", null, 0.7F, 1.0F);
				s.after(30, () -> say(s, find.id + ".about"));

				if (find.kind.equals("crystal")) {
					s.after(20, () -> s.resonance(find.id.endsWith("mute") ? 5 : 2));
				}
			}
		}
	}

	/** What a pouch or a crate has to say for itself. Returns how long that takes. */
	private static int story(VoyageSession s, Find find) {
		String key = "found." + find.mark.substring(5);

		if (!Script.has(key)) {
			return 1;
		}

		s.after(6, () -> say(s, key));
		return Film.reading(key) + 50;
	}

	/** What was found, lit, seen and met while a finished mission was played once more belongs to the story, too. */
	static void bring(VoyageProgress from, VoyageProgress to) {
		for (String flag : from.flags) {
			if (!flag.startsWith("got.") && !flag.startsWith("look.") && !flag.startsWith("lit.lamp.") || !to.flags.add(flag)) {
				continue;
			}

			int resonance = 0;

			if (flag.startsWith("got.shell.")) {
				to.counts.merge("shells", 1, Integer::sum);
				resonance = 1;
			} else if (flag.startsWith("got.lamp.")) {
				resonance = 3;
			} else if (flag.startsWith("got.crystal.")) {
				resonance = flag.endsWith("mute") ? 5 : 2;
			} else if (flag.startsWith("look.")) {
				to.counts.merge("looks", 1, Integer::sum);
			}

			if (resonance > 0) {
				to.counts.merge("resonance", resonance, Integer::sum);
			}

			if (OsmaraMap.get().ready()) {
				all().stream().filter(find -> find.flag().equals(flag) && find.worth > 0).forEach(find -> to.counts.merge("credits", find.worth, Integer::sum));
			}
		}

		to.places.addAll(from.places);
		to.people.addAll(from.people);
	}

	/** The voice in a shell, line after line. */
	private static void speak(VoyageSession s, String shell, int line, int in) {
		String key = shell + "." + line;

		if (!Script.has(key)) {
			return;
		}

		s.after(in, () -> {
			if (!s.filming() && !s.talking() && !s.failing()) {
				s.radio(shell, key);
				speak(s, shell, line + 1, Film.reading(key) + 26);
			}
		});
	}

	private static void look(VoyageSession s, String key) {
		s.set(key);
		s.add("looks", 1);
		s.unspot(key);
		say(s, key);
		s.sound("voyage.ui_tick", null, 0.4F, 0.8F);
	}

	/** A thought, low in the picture, for as long as it takes to read. */
	public static void say(VoyageSession s, String key) {
		CompoundTag tag = new CompoundTag();
		tag.putString("key", key);
		tag.putInt("ticks", Film.reading(key) + 30);
		s.cue("thought", tag);
	}

	// --- What the journal shows ------------------------------------------------------------------------------------------

	@Override
	public void state(VoyageSession s, CompoundTag state) {
		if (!OsmaraMap.get().ready()) {
			return;
		}

		Map<String, int[]> parts = new LinkedHashMap<>();

		for (Find find : all()) {
			if (find.kind.equals("credits")) {
				continue;
			}

			int[] n = parts.computeIfAbsent(find.part, part -> new int[2]);
			n[1]++;

			if (s.has(find.flag())) {
				n[0]++;
			}
		}

		for (String mark : looks()) {
			OsmaraMap.Zone zone = OsmaraMap.get().zone(Where.of(mark).at(), "area.");
			int[] n = parts.computeIfAbsent(zone == null ? "" : zone.name().substring(5), part -> new int[2]);
			n[1]++;

			if (s.has("look." + mark)) {
				n[0]++;
			}
		}

		CompoundTag tag = new CompoundTag();
		parts.forEach((part, n) -> tag.putIntArray(part.isEmpty() ? "wilds" : part, n));
		state.put("finds", tag);
	}
}
