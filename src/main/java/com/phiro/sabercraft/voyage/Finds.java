package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.Comparator;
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
 * crystals, pouches and crates, and small things worth a look. {@link #TABLE} says what belongs to
 * which part of the coast; it is laid out on the marks {@code find.<part>.1..n} there, the most
 * important first, what is left over on {@code find.w1..n} of the wilds.
 *
 * <p>What was found is kept as {@code got.<id>} ({@code got.shell.3}, {@code got.crystal.blue}).
 * A thing to look at is any text {@code look.<mark>} in the script whose mark exists.
 * Other parts of the chapter give finds of their own with {@code s.item("crystal.yellow")}.
 */
public final class Finds implements Feature {
	/** Something laid out. {@code worth}: credits in it. {@code when}: it is there only then. {@code need}: it can be taken only then. */
	public record Find(String id, String kind, String part, Where where, int worth, @Nullable Cond when, @Nullable Cond need) {
		public String flag() {
			return "got." + this.id;
		}
	}

	/** The parts of the coast by their marks, the place of the chart each belongs to, what lies there: {@code id[:credits][?when][!need]}. */
	private static final String[][] TABLE = {
			{"town", "keelhaven", "shell.1", "pad.1", "part.guardian", "shell.2", "credits.1:12", "crate.1:26", "credits.2:15", "credits.3:10"},
			{"upper", "uppertown", "shell.5", "credits.4:14", "crate.2:24", "credits.17:12"},
			{"highlands", "farms", "shell.4", "part.tano", "pad.10", "crate.3:30", "credits.5:16"},
			{"oldquay", "oldquay", "shell.12?done:m6", "part.anakin", "shell.10", "credits.6:20", "crate.4:26"},
			{"lighthouse", "lighthouse", "shell.11", "crystal.blue", "credits.7:16", "crate.5:28"},
			{"trench", "trench", "crystal.purple", "shell.8", "part.dooku", "pad.9", "crate.6:38"},
			{"fort", "fort", "part.skywalker", "shell.7", "pad.2", "pad.3", "credits.8:25", "crate.7:38"},
			{"dusk", "dusk", "crystal.red", "pad.4", "pad.5", "credits.9:25", "crate.8:42"},
			{"flats", "saltflats", "shell.6", "part.standard", "pad.8", "credits.10:18", "crate.9:32"},
			{"ribs", "ribvalley", "shell.9", "part.kenobi", "credits.11:20", "crate.10:34"},
			{"gauge", "gauge9", "pad.6", "credits.12:18", "crate.11:30"},
			{"mist", "mistwharf", "shell.3", "part.ezra", "credits.13:16", "crate.12:26"},
			{"cove", "cove", "crystal.mute", "pad.7", "crate.13:40", "credits.14:22"},
			{"w", "", "crystal.white!skill.echo,skill.push,skill.pull,skill.leap,skill.lamplight", "crate.14:34", "credits.15:15", "credits.16:12"}};
	/** How many of each there are in all (some come from quests). */
	public static final Map<String, Integer> ALL = new LinkedHashMap<>();
	/** Within so many blocks a thing is there, and can be used. */
	private static final double NEAR = 58.0;
	private static final double HAND = 10.0;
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
		List<String[]> over = new ArrayList<>();
		int missing = 0;

		for (String[] part : TABLE) {
			boolean wild = part[0].equals("w");
			List<Where> marks = marks(wild ? "find.w" : "find." + part[0] + ".");

			for (int i = 2; i < part.length; i++) {
				if (i - 2 < marks.size()) {
					list.add(find(part[i], part[1], marks.get(i - 2)));
				} else {
					over.add(new String[] {part[i], part[1]});
				}
			}

			if (wild) {
				int next = part.length - 2;

				for (String[] one : over) {
					if (next < marks.size()) {
						// (Those left over lie all over the wilds, not next to each other.)
						int at = part.length - 2 + (next - part.length + 2) * 7 % Math.max(1, marks.size() - part.length + 2);
						list.add(find(one[0], "", marks.get(taken(list, marks, at))));
						next++;
					} else {
						missing++;
					}
				}
			}
		}

		if (missing > 0) {
			SaberCraft.LOGGER.warn("Voyage: no place on the map for {} of the things to be found", missing);
		}

		laid = List.copyOf(list);
		return laid;
	}

	private static int taken(List<Find> list, List<Where> marks, int from) {
		for (int i = 0; i < marks.size(); i++) {
			Where where = marks.get((from + i) % marks.size());

			if (list.stream().noneMatch(find -> find.where.at().equals(where.at()))) {
				return (from + i) % marks.size();
			}
		}

		return from % marks.size();
	}

	/** The marks with that beginning and a number after it, in order. */
	private static List<Where> marks(String prefix) {
		return OsmaraMap.get().marks(prefix).stream().filter(mark -> mark.name().substring(prefix.length()).matches("\\d+"))
				.sorted(Comparator.comparingInt(mark -> Integer.parseInt(mark.name().substring(prefix.length())))).map(mark -> Where.of(mark.name())).toList();
	}

	private static Find find(String text, String part, Where where) {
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
		return new Find(id, id.substring(0, id.indexOf('.')), part, where, worth, when, need);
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
			double off = find.where.at().distanceToSqr(at);
			String key = "find." + find.id;
			boolean got = s.has(find.flag());
			boolean crate = find.kind.equals("crate");
			boolean there = off < NEAR * NEAR && (!got || crate) && (find.when == null || find.when.test(s));
			Actor actor = s.actor(key);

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

			if (!got && off < HAND * HAND && s.spot(key) == null) {
				Vec3 lies = actor.pos().add(0.0, 0.25, 0.0);
				s.asQuest("", () -> s.spot(key, lies).text("find." + find.kind).hold(crate ? 22 : 0).radius(0.75F).reach(3.4F).then(x -> take(x, find)));
			} else if (off > (HAND + 4.0) * (HAND + 4.0) || got) {
				s.unspot(key);
			}
		}

		for (String mark : looks()) {
			String key = "look." + mark;
			double off = Where.of(mark).at().distanceToSqr(at);

			if (off < HAND * HAND && s.spot(key) == null && !s.has(key) && free(s, Where.of(mark).at())) {
				s.asQuest("", () -> s.spot(key, Where.of(mark).at().add(0.0, 1.0, 0.0)).text("look").radius(0.8F).reach(3.2F).secret().then(x -> look(x, key)));
			} else if (off > (HAND + 4.0) * (HAND + 4.0)) {
				s.unspot(key);
			}
		}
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

	/** The place itself, on whatever really lies there (sand, a table): a mark may be a little off. */
	private static Where settled(VoyageSession s, Where where) {
		Vec3 at = s.world(where.at());

		for (double up = 0.45; up < 1.4; up += 0.45) {
			Vec3 from = at.add(0.0, up, 0.0);
			var hit = s.level(where.place()).clip(new ClipContext(from, at.add(0.0, -1.2, 0.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));

			if (hit.getType() == HitResult.Type.BLOCK && !hit.isInside() && hit.getLocation().y < from.y - 0.01) {
				return where.plus(0.0, hit.getLocation().y - at.y, 0.0);
			}
		}

		return where;
	}

	private static Actor lay(VoyageSession s, Find find, String key) {
		Actor actor = new Actor(key, "find:" + find.kind, settled(s, find.where));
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
			s.sound("voyage.force_fail", find.where.at(), 0.4F, 1.2F);
			return;
		}

		s.unspot(key);
		Actor actor = s.actor(key);

		if (find.kind.equals("crate")) {
			s.set(find.flag());

			if (actor != null) {
				actor.state = 1;
			}

			s.sound("voyage.door_wood", find.where.at(), 0.6F, 1.5F);
			s.sound("voyage.ui_coin", null, 0.6F, 1.0F);
			s.give(find.worth);

			// (What one needs just now is in it, too.)
			if (s.count("bacta") < com.phiro.sabercraft.voyage.fight.Healing.most(s)) {
				s.add("bacta", 1);
				say(s, "find.crate.bacta");
			} else if (s.has("has.lamp") && Lamps.ember(s) < 0.7F) {
				Lamps.fill(s, 0.5F);
				say(s, "find.crate.oil");
			}

			return;
		}

		if (actor != null) {
			s.remove(actor);
		}

		s.effect("glow", (s.actor("find." + find.id) instanceof Actor it ? it.pos() : find.where.at()).add(0.0, 0.3, 0.0), 0.7);

		switch (find.kind) {
			case "credits" -> {
				s.set(find.flag());
				s.sound("voyage.ui_coin", null, 0.6F, 1.1F);
				s.give(find.worth);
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
