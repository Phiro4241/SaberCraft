package com.phiro.sabercraft.voyage;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.voyage.fight.Boss;
import com.phiro.sabercraft.voyage.fight.Foe;
import com.phiro.sabercraft.voyage.folk.Sight;
import com.phiro.sabercraft.voyage.folk.StreetsIdle;
import com.phiro.sabercraft.voyage.quest.Sit;

/**
 * Development tool, Phase 34: goes through all stages of all quests by itself, each as after a login (everything set up
 * from nothing) and as the stage before it leads on to it, in several courses the story can take ({@link #VARIANTS}: who is
 * aboard, who was saved, who was chosen), and looks at where everybody is: see {@link Stands}. Films and conversations are
 * let run at once, nobody has to look on; the client hears nothing of it. A stage takes a fraction of a second.
 */
public final class StageRun {
	/** One course of the story: flags, each with the stage from which on it holds. */
	private record Variant(String name, Map<String, String> flags, Set<String> done) {
		/** The stage in which one gets into the station with whoever came along (there are four, and one goes through one of them). */
		private String way() {
			return this.flags.containsKey("c2.mate.rorrak") ? "wall" : this.flags.containsKey("c2.mate.tamsin") ? "rope" : this.flags.containsKey("c2.mate.hale") ? "coat" : "gate";
		}
	}

	private static Variant variant(String name, String done, String... flags) {
		Map<String, String> all = new TreeMap<>();

		for (String flag : flags) {
			String[] parts = flag.split("@");

			for (String one : parts[0].split(" ")) {
				all.put(one, parts[1]);
			}
		}

		return new Variant(name, all, done.isEmpty() ? Set.of() : Set.of(done.split(" ")));
	}

	private static final String TASKS = "c2.barricades c2.boats c2.nets c2.bell c2.lamps c2.infirmary c2.gate c2.kettle";
	private static final List<Variant> VARIANTS = List.of(
			variant("all", "s1 s2 s3 s4 s5 s6", "ch1.trust.hale ch1.opt.prisoner@m1.wake", "c2.hale.heard@m3.legs", "c2.hale.saved c2.prisoners@m4.saved", "c2.mother.spared@m5.climb", "c2.jorin.spoke@m5.tremor",
					"c2.ilyra.forgive@m6.leap", "c2.lamp.lit@m6.home", "c2.fleet.wait m7.tilde.aboard@m7.voice", TASKS + "@m8.dusk", "c2.denn.free@m9.plan", "c2.taken.wenna@m9.plan", "c2.mate.kestrel@m9.go",
					"c2.thorne.open@m9.run", "c2.jorin.home@m10.dawn"),
			variant("few", "", "c2.hale.cold@m3.legs", "c2.hale.left@m4.left", "c2.mother.killed@m5.climb", "c2.jorin.fought@m5.tremor", "c2.ilyra.blame@m6.leap", "c2.fleet.refuse c2.mira.left@m7.voice",
					"c2.oswin.dead c2.taken.elin@m9.plan", "c2.mate.rorrak@m9.go", "c2.hale.dead@m9.keeper", "c2.thorne.seal@m9.run", "c2.jorin.deep@m10.dawn"),
			variant("won", "s1 s4", "ch1.trust.hale@m1.wake", "c2.hale.heard c2.tamsin@m3.glint", "c2.hale.saved@m4.saved", "c2.mother.spared@m5.climb", "c2.jorin.spoke@m5.tremor", "c2.ilyra.silent@m6.leap", "c2.lamp.lit@m6.home",
					"c2.fleet.station@m7.voice", "c2.barricades c2.bell c2.infirmary@m8.dusk", "c2.taken.elin@m9.plan", "c2.mate.tamsin@m9.go", "c2.thorne.open@m9.run", "c2.jorin.quay@m10.dawn"),
			variant("hale", "s2 s3 s5", "ch1.opt.prisoner@m1.wake", "c2.hale.cold@m3.legs", "c2.hale.saved@m4.saved", "c2.mother.killed@m5.climb", "c2.jorin.fought@m5.tremor", "c2.ilyra.forgive@m6.leap", "c2.fleet.wait@m7.voice",
					"c2.boats c2.nets c2.gate@m8.dusk", "c2.oswin.dead c2.taken.wenna@m9.plan", "c2.mate.hale@m9.go", "c2.thorne.seal@m9.run", "c2.jorin.home@m10.dawn"));

	private static final double RADIUS = 40.0;
	private static final double SEEN = 26.0;
	/** Put somewhere else before the player's eyes: further than one goes in a tick. */
	private static final double POPS = 0.75;

	/** Which way the player sat down (NaN: they do not sit). */
	private float sat = Float.NaN;
	private final VoyageSession s;
	private final Variant variant;
	private final Book book;
	private final Field line;
	private final Field shown;
	/** What was found: by its name, with where first and how often. */
	private final Map<String, String> found;
	private final Map<String, Integer> times;
	private final Set<String> poses;
	/** Two of the town who were in each other in a film, and when to look again. */
	private final Map<String, Integer> passing = new HashMap<>();
	private final Map<String, Integer> since = new HashMap<>();
	private final Map<Integer, Vec3> were = new HashMap<>();
	private String title = "";
	private String wasPlace = "";
	private Vec3 wasAt = Vec3.ZERO;
	/** Black until that tick, from that one on. */
	private int darkFrom = -1;
	private int darkTo = -1;
	/** Where this run has put the player last, to see what is at the marker. */
	private @Nullable Vec3 put;
	private boolean cut = true;
	private int turn;
	private long chunk = Long.MIN_VALUE;

	private StageRun(VoyageSession s, Variant variant, Book book) {
		this.s = s;
		this.variant = variant;
		this.book = book;
		this.found = book.found;
		this.times = book.times;
		this.poses = book.poses;

		try {
			this.line = VoyageTalk.class.getDeclaredField("line");
			this.shown = VoyageTalk.class.getDeclaredField("shown");
			this.line.setAccessible(true);
			this.shown.setAccessible(true);
		} catch (ReflectiveOperationException error) {
			throw new IllegalStateException(error);
		}
	}

	/** What a whole run has found so far (kept between the calls of a script: a quest at a time, so that the game breathes). */
	public static final class Book {
		final Map<String, String> found = new TreeMap<>();
		final Map<String, Integer> times = new TreeMap<>();
		final Set<String> poses = new TreeSet<>();
		/** Who had to be moved by {@link Room}: fine for the player, but whoever wrote the scene meant something else. */
		final Map<String, String> moves = new TreeMap<>();
		/** Who was suddenly there before the player's eyes. */
		final Map<String, String> comes = new TreeMap<>();
		/** Which opponents had no way to the player (behind a door that opens later: fine; else nobody can finish that fight). */
		final Map<String, String> shut = new TreeMap<>();
		/** Whether one can walk from where a stage begins to where its marker points (no way: it is to be leapt, climbed or ridden to; else something stands in the way). */
		final Map<String, String> ways = new TreeMap<>();
		/** Whom the story wants one to speak to and what it wants one to use, but one cannot get there or not see it (behind a door that opens later: fine). */
		final Map<String, String> far = new TreeMap<>();
		/** Markers one can stand at, and nothing comes of it: nobody to speak to, nothing to use, and the marker leads no further. */
		final Map<String, String> quiet = new TreeMap<>();
		private final Map<Set<String>, Ways> maps = new HashMap<>();
		/** The films that were looked at, shot by shot. */
		final Set<String> films = new TreeSet<>();
		/** Tell everybody who is there in the end (for a look at one stage). */
		public boolean who;
		int stages;
		long ticks;
		double seconds;

		public List<String> lines() {
			List<String> lines = new ArrayList<>();
			this.found.forEach((key, text) -> lines.add(text + " [" + this.times.get(key) + "x]"));
			return lines;
		}

		public String tell() {
			return String.format(Locale.ROOT, "%d stages, %d ticks in %.0f s, %d faults, %d moved", this.stages, this.ticks, this.seconds, this.found.size(), this.moves.size());
		}

		public void write(Path out) throws IOException {
			Files.createDirectories(out);
			Files.write(out.resolve("stages.txt"), this.lines());
			Files.write(out.resolve("poses.txt"), this.poses);
			Files.write(out.resolve("moves.txt"), this.moves.values());
			Files.write(out.resolve("comes.txt"), this.comes.values());
			Files.write(out.resolve("shut.txt"), this.shut.values());
			Files.write(out.resolve("far.txt"), this.far.values());
			Files.write(out.resolve("ways.txt"), this.ways.values());
			Files.write(out.resolve("quiet.txt"), this.quiet.values());
			// (Which films nothing has shown.)
			Files.write(out.resolve("films.txt"), Films.all().stream().map(film -> film.id).filter(id -> !this.films.contains(id)).toList());
		}
	}

	/** The names of all stages (of the quests whose name matches), in their order: {@code m4.home}. */
	public static List<String> stages(String which) {
		Pattern wanted = Pattern.compile(which.isEmpty() || which.equals("all") ? ".*" : which.replace(".", "\\.").replace("*", ".*") + "(\\..*)?");
		List<String> all = new ArrayList<>();

		for (Quest quest : Quests.all()) {
			for (String stage : quest.order()) {
				if (wanted.matcher(quest.id + "." + stage).matches()) {
					all.add(quest.id + "." + stage);
				}
			}
		}

		return all;
	}

	public static int variants() {
		return VARIANTS.size();
	}

	/** One stage in one course of the story, both ways into it. */
	public static void run(ServerPlayer player, String stage, int course, int ticks, boolean fresh, Book book) {
		VoyageSession s = Voyage.session(player);

		if (s == null) {
			throw new IllegalStateException("not in the chapter");
		}

		StreetsIdle.await();
		Variant variant = VARIANTS.get(course);
		long start = System.nanoTime();
		StageRun run = new StageRun(s, variant, book);
		s.listener = run::hears;
		Room.told = text -> book.moves.computeIfAbsent(text.replaceAll("^MOVED \\S+ ", ""), key -> text + run.where());

		try {
			String quest = stage.substring(0, stage.indexOf('.'));
			List<String> order = Quests.get(quest).order();
			int at = order.indexOf(stage.substring(quest.length() + 1));
			run.title = stage + " (" + variant.name + ")";
			run.enter(stage);
			Vec3 from = s.pos();
			book.ticks += run.goes(stage, ticks);
			book.stages++;
			run.way(stage, from);
			run.marked(stage);
			com.phiro.sabercraft.SaberCraft.LOGGER.info("MUSIC {} [{}] in {} {} {} {}", stage, s.musicTold(), s.place(), s.zone("area."), s.zone("quarter."), s.zone("in."));

			if (book.who) {
				run.who();
			}

			if (fresh && at > 0) {
				String before = quest + "." + (stage.equals("m9.ward") ? variant.way() : order.get(at - 1));
				run.title = before + " -> " + stage + " (" + variant.name + ")";
				run.enter(before);
				book.ticks += run.goes(before, 30);

				String now = s.progress.quests.get(quest);

				// (In this course the story goes round that stage: the one before has already led to a later one.)
				if (order.indexOf(now) <= at) {
					if (!stage.equals(quest + "." + now) && s.active(quest)) {
						run.leads(stage);
					}

					book.ticks += run.goes(stage, ticks);
					book.stages++;

					if (book.who) {
						run.who();
					}
				}
			}
		} finally {
			run.stops(start);
		}
	}

	/** The way on foot over the planet, as it is in that stage, from where it begins to its marker. */
	private void way(String stage, Vec3 from) {
		String quest = stage.substring(0, stage.indexOf('.'));
		String now = this.s.progress.quests.get(quest);
		Quest.Stage at = now == null ? null : Quests.get(quest).get(now);
		VoyageSession.Goal goal = at == null || !stage.equals(quest + "." + now) ? null : this.s.goal(at);

		if (goal == null || !goal.place().equals(Where.PLANET) || !this.s.place().equals(Where.PLANET) || goal.at().distanceTo(from) < 3.0) {
			return;
		}

		Set<String> shown = Set.copyOf(this.s.overlays());
		Ways ways = this.book.maps.computeIfAbsent(shown, Ways::over);
		double floor = ways.floor(goal.at().x, goal.at().y - 1.0, goal.at().z, 3.0);
		Vec3 to = new Vec3(goal.at().x, Double.isNaN(floor) ? goal.at().y - 1.0 : floor, goal.at().z);
		List<Vec3> way = ways.beside(new Where(Where.PLANET, from, 0.0F), false, new Where(Where.PLANET, to, 0.0F), Double.isNaN(floor), 90000);
		StringBuilder text = new StringBuilder(String.format(Locale.ROOT, "%s: %.1f %.1f %.1f to %.1f %.1f %.1f ", this.title, from.x, from.y, from.z, to.x, to.y, to.z));

		if (way == null) {
			text.append("NONE");
		} else {
			Vec3 before = from;
			double length = 0.0;

			for (Vec3 point : way) {
				length += point.distanceTo(before);

				if (ways.thing(Mth.floor(point.x), point.y, Mth.floor(point.z))) {
					text.append(String.format(Locale.ROOT, "OVER %.1f %.1f %.1f ", point.x, point.y, point.z));
				}

				before = point;
			}

			text.append(String.format(Locale.ROOT, "%.0f blocks", length));
		}

		this.book.ways.put(this.title, text.toString());

		if (way == null || text.indexOf("OVER") > 0) {
			com.phiro.sabercraft.SaberCraft.LOGGER.info("WAYS {}", text);
		}
	}

	/** Whether something comes of it when one goes where the marker is: it leads on, or there is somebody to speak to or something to do. */
	private void marked(String stage) {
		VoyageSession s = this.s;
		String quest = stage.substring(0, stage.indexOf('.'));
		String name = stage.substring(quest.length() + 1);

		for (int i = 0; i < 16; i++) {
			Quest.Stage at = s.stage(quest);
			VoyageSession.Goal goal = at == null || !name.equals(s.progress.quests.get(quest)) || s.film != null || s.talk != null ? null : s.goal(at);

			if (goal == null || !s.on(goal.place())) {
				return;
			}

			Ways ways = s.on(Where.PLANET) ? this.book.maps.computeIfAbsent(Set.copyOf(s.overlays()), Ways::over) : s.ways(s.place());
			double floor = ways.floor(goal.at().x, goal.at().y - 1.6, goal.at().z, 3.0);
			Vec3 to = beside(s, ways, new Vec3(goal.at().x, Double.isNaN(floor) ? goal.at().y - 1.6 : floor, goal.at().z));
			String before = this.told();
			s.tp(new Where(goal.place(), to, s.player().getYRot()));
			this.put = to;
			this.cut = true;
			this.load();
			this.goes(stage, 30, 900);

			if (s.film != null || s.talk != null || !name.equals(s.progress.quests.get(quest)) || !before.equals(this.told()) || this.something()) {
				return;
			}

			VoyageSession.Goal next = s.goal(at);

			if (next == null) {
				return;
			}

			if (next.at().distanceTo(goal.at()) < 1.5) {
				this.book.quiet.put(this.title, String.format(Locale.ROOT, "%s: nothing at %.1f %.1f %.1f (floor %.1f)%s", this.title, goal.at().x, goal.at().y, goal.at().z, floor, Double.isNaN(floor) ? " NO FLOOR" : ""));
				return;
			}
		}
	}

	/** Where one would stand to speak to whoever is there: a step before them, not in their place. */
	private static Vec3 beside(VoyageSession s, Ways ways, Vec3 at) {
		if (s.actors().stream().noneMatch(a -> !a.hidden && s.on(a.place) && a.radius > 0.0F && a.pos().distanceTo(at) < 0.9)) {
			return at;
		}

		for (int i = 0; i < 8; i++) {
			Vec3 to = at.add(Math.cos(i * Math.PI / 4.0) * 1.3, 0.0, Math.sin(i * Math.PI / 4.0) * 1.3);
			// (Whoever sits may do so higher than one stands before them.)
			double floor = ways.ground(to.x, at.y, to.z, 1.1);

			if (!Double.isNaN(floor) && !ways.touches(to.x, floor, to.z) && s.actors().stream().noneMatch(a -> !a.hidden && s.on(a.place) && a.pos().distanceTo(to) < 0.9)) {
				return new Vec3(to.x, floor, to.z);
			}
		}

		return at;
	}

	private String told() {
		return this.s.progress.flags.hashCode() + " " + this.s.progress.counts.hashCode();
	}

	/** Whether the player has something before them to speak to, use, fight, pull or push. */
	private boolean something() {
		VoyageSession s = this.s;

		for (Actor a : s.actors()) {
			if (s.on(a.place) && !a.hidden && (a.side == Actor.Side.ENEMY ? !a.down() && a.distance(s.pos()) < 24.0 : a.distance(s.pos()) < 5.5 && s.conversation(a) != null)) {
				return true;
			}
		}

		for (Spot spot : s.spots()) {
			if (s.on(spot.place) && !spot.quest.isEmpty() && s.near(spot.at, spot.reach + spot.radius + 2.2)) {
				return true;
			}
		}

		return com.phiro.sabercraft.voyage.force.ForceData.of(s).movables.values().stream().anyMatch(movable -> movable.middle().distanceTo(s.eye()) < 14.0);
	}

	/** Which films no stage has shown so far (they come later in one: after a conversation, at a choice, at the end). */
	public static List<String> films(Book book, String which) {
		Pattern wanted = Pattern.compile(which.isEmpty() || which.equals("all") ? ".*" : which.replace(".", "\\.").replace("*", ".*") + "(\\..*)?");
		return Films.all().stream().map(film -> film.id).filter(id -> !book.films.contains(id) && wanted.matcher(id).matches() && Quests.get(id.substring(0, Math.max(0, id.indexOf('.')))) != null).toList();
	}

	/** The stages out of which films come that do not have their name (by how the film's name begins). */
	private static final Map<String, String> OUT_OF = Map.of("m8.goes", "m8.comes", "m10.down", "m10.down", "m10.rise", "m10.tide", "m10.hush", "m10.hunter", "m10.shell", "m10.hush", "m10.fall", "m10.last", "m10.deep", "m10.edge", "m10.home", "m10.edge", "m10.quay", "m10.edge");

	/** In which course a film can be seen that is not to be seen in all: who has a part in it is there. */
	private static final Map<String, Integer> IN = Map.of("m10.down", 2);

	/** One film by itself, in the stage it comes out of: the one that is called like it, else the first one of its quest. */
	public static void film(ServerPlayer player, String id, int course, Book book) {
		VoyageSession s = Voyage.session(player);

		if (s == null) {
			throw new IllegalStateException("not in the chapter");
		}

		StreetsIdle.await();
		long start = System.nanoTime();
		int in = IN.entrySet().stream().filter(entry -> (id + ".").startsWith(entry.getKey() + ".")).map(Map.Entry::getValue).findFirst().orElse(course);
		StageRun run = new StageRun(s, VARIANTS.get(in), book);
		s.listener = run::hears;
		Room.told = text -> book.moves.computeIfAbsent(text.replaceAll("^MOVED \\S+ ", ""), key -> text + run.where());

		try {
			String quest = id.substring(0, id.indexOf('.'));
			List<String> order = Quests.get(quest).order();
			String stage = OUT_OF.entrySet().stream().filter(entry -> (id + ".").startsWith(entry.getKey() + ".")).map(Map.Entry::getValue).findFirst()
					.orElse(quest + "." + order.stream().filter(name -> (id + ".").startsWith(quest + "." + name + ".")).findFirst().orElse(order.getFirst()));
			run.title = "film " + id + " out of " + stage + " (" + run.variant.name + ")";
			// (Nobody is still where the film before left them.)
			s.actors().clear();
			run.enter(stage);
			book.ticks += run.goes(stage, 40);

			if (s.film != null) {
				s.film.abort();
			}

			if (s.talk != null) {
				s.talk.close(false);
			}

			s.asQuest(quest, () -> s.film(id, null));
			run.cut = true;
			book.ticks += run.goes(stage, 2, 6000);
		} finally {
			run.stops(start);
		}
	}

	private void stops(long start) {
		VoyageSession s = this.s;
		s.listener = null;
		Room.told = null;

		if (s.talk != null) {
			s.talk.close(false);
		}

		if (s.film != null) {
			s.film.abort();
		}

		s.player().setInvulnerable(false);
		this.book.seconds += (System.nanoTime() - start) / 1.0E9;
	}

	/** Afterwards the player is where one is after a login. */
	public static void over(ServerPlayer player) {
		VoyageProgress progress = new VoyageProgress();
		progress.started = true;
		progress.finished = true;
		progress.flags.add("falcon.landed");
		Voyage.enterForTest(player, progress);
	}

	// --- Setting it up -------------------------------------------------------------------------------------------------------------

	/** Whether that stage comes at or after the other one in the story. */
	private static boolean from(String stage, String since) {
		Quest quest = Quests.get(stage.substring(0, stage.indexOf('.')));
		Quest other = Quests.get(since.substring(0, since.indexOf('.')));

		if (quest == null || other == null || !quest.main()) {
			return true;
		}

		if (quest != other) {
			return quest.number > other.number;
		}

		int begins = quest.order().indexOf(since.substring(since.indexOf('.') + 1));

		if (begins < 0) {
			throw new IllegalArgumentException("no stage " + since);
		}

		return quest.order().indexOf(stage.substring(stage.indexOf('.') + 1)) >= begins;
	}

	private void enter(String stage) {
		VoyageSession s = this.s;
		int dot = stage.indexOf('.');
		Quest quest = Quests.get(stage.substring(0, dot));
		VoyageProgress before = s.progress;
		VoyageProgress progress = new VoyageProgress();
		progress.started = true;
		progress.active = true;
		progress.stashed = before.stashed;
		progress.returnDimension = before.returnDimension;
		progress.returnX = before.returnX;
		progress.returnY = before.returnY;
		progress.returnZ = before.returnZ;
		progress.returnMode = before.returnMode;
		progress.ownDroids = before.ownDroids;
		progress.difficulty = "easy";

		for (Quest main : Quests.main()) {
			// (A side quest: in the middle of the story.)
			if (quest.main() ? main.number < quest.number : main.number < 7) {
				progress.quests.put(main.id, VoyageProgress.DONE);
			}
		}

		String now = quest.main() ? stage : "m7.wake";

		for (Map.Entry<String, String> flag : this.variant.flags.entrySet()) {
			if (from(now, flag.getValue())) {
				if (flag.getKey().equals("c2.prisoners")) {
					progress.counts.put("c2.prisoners", 3);
				} else {
					progress.flags.add(flag.getKey());
				}
			}
		}

		if (!quest.main() || quest.number > 1) {
			progress.flags.addAll(List.of("falcon.landed", "has.lamp", "pip.saved"));
		}

		if (!quest.main() || quest.number > 2) {
			progress.flags.addAll(List.of("has.speeder", "skill.echo", "skill.push", "skill.pull", "skill.leap"));

			for (String side : this.variant.done) {
				if (!side.equals(quest.id)) {
					progress.quests.put(side, VoyageProgress.DONE);
				}
			}
		}

		progress.flags.add("lessons.off");
		progress.quests.put(quest.id, stage.substring(dot + 1));
		progress.tracked = quest.id;
		progress.latest = quest.id;
		s.progress = progress;
		s.failing();
		this.sat = Float.NaN;
		this.darkFrom = -1;
		this.darkTo = -1;
		s.putBack();
		this.cut = true;
		this.since.clear();
		this.were.clear();
		this.load();
	}

	/** On to a stage as the one before it would, at once: the player where it goes on, if that is far. */
	private void leads(String stage) {
		VoyageSession s = this.s;
		int dot = stage.indexOf('.');

		if (s.talk != null) {
			s.talk.close(false);
		}

		if (s.film != null) {
			s.film.skip();
		}

		s.go(stage.substring(0, dot), stage.substring(dot + 1));
		Quest.Stage next = s.stage(stage.substring(0, dot));
		Where at = next == null ? null : next.begins(s);

		if (at != null && s.film == null && (!at.place().equals(s.place()) || at.at().distanceTo(s.pos()) > 30.0)) {
			s.tp(at);
			this.cut = true;
		}

		this.load();
	}

	/** The land round the player is there. */
	private void load() {
		Vec3 at = this.s.world(this.s.pos());
		int cx = Mth.floor(at.x) >> 4;
		int cz = Mth.floor(at.z) >> 4;
		long now = (long) cx << 32 | cz & 0xFFFFFFFFL;

		if (now == this.chunk && this.s.place().equals(this.wasPlace)) {
			return;
		}

		this.chunk = now;
		ServerLevel level = this.s.level();
		int r = this.s.on(Where.PLANET) ? 3 : 1;

		for (int x = -r; x <= r; x++) {
			for (int z = -r; z <= r; z++) {
				level.getChunk(cx + x, cz + z);
			}
		}
	}

	// --- Letting it go --------------------------------------------------------------------------------------------------------------

	private void hears(String kind, CompoundTag tag) {
		if (kind.equals("fade")) {
			// (A new one goes on from the black that is there.)
			int now = this.s.time();
			int in = tag.getIntOr("in", 0);
			this.darkFrom = this.darkTo >= now ? Math.min(this.darkFrom, now + in) : now + in;
			this.darkTo = now + in + tag.getIntOr("stay", 0) + 2;
		} else if (kind.equals("film.end") || kind.equals("film.placed") || kind.equals("film.go")) {
			this.cut = true;
		}
	}

	/** So many ticks (those of films and conversations not counted), or until the stage after next. */
	private int goes(String stage, int most) {
		int ticks = this.goes(stage, most, most * 30);
		this.posts();
		this.reached();
		return ticks;
	}

	/** Whether everybody who keeps watch can get to where they are meant to, and who is shut off from the player. */
	private void posts() {
		for (Actor a : List.copyOf(this.s.actors())) {
			if (a.hidden || a.down() || !(a.brain instanceof Foe foe) || foe.friendly() || foe.guard || a.brain instanceof Boss || !this.s.on(a.place) || a.distance(this.s.pos()) > 60.0) {
				continue;
			}

			Vec3 lost = foe.cutOff(this.s);

			if (lost != null) {
				this.note("post " + a.key + " " + Mth.floor(lost.x) + " " + Mth.floor(lost.z), String.format(Locale.ROOT, "NO WAY TO ITS POST at %.1f %.1f %.1f: ", lost.x, lost.y, lost.z) + Stands.tell(a), this.s.time());
			} else if (!foe.reaches(this.s, this.s.pos())) {
				this.book.shut.computeIfAbsent(a.key + " " + Mth.floor(a.x) + " " + Mth.floor(a.z), key -> "SHUT OFF FROM THE PLAYER: " + Stands.tell(a) + this.where());
			}
		}
	}

	/** Whether the player can walk up to everybody the story has something to say with, and to everything that is to be used, and sees them from there. */
	private void reached() {
		VoyageSession s = this.s;

		if (s.film != null || s.talk != null || s.place().equals(Where.SPACE)) {
			return;
		}

		for (Actor a : List.copyOf(s.actors())) {
			if (s.on(a.place) && !a.hidden && a.side != Actor.Side.ENEMY && a.distance(s.pos()) < 90.0 && s.conversation(a) != null) {
				this.reached("who " + a.key, a.pos().add(0.0, 1.1, 0.0), a.y, 4.4, 1.4);
			}
		}

		for (Spot spot : s.spots()) {
			if (s.on(spot.place) && !spot.quest.isEmpty() && s.near(spot.at, 90.0)) {
				this.reached("thing " + spot.id, spot.at, spot.at.y - 1.0, spot.reach + spot.radius, spot.radius + 0.7);
			}
		}
	}

	private void reached(String key, Vec3 to, double feet, double reach, double slack) {
		VoyageSession s = this.s;
		Ways ways = s.on(Where.PLANET) ? this.book.maps.computeIfAbsent(Set.copyOf(s.overlays()), Ways::over) : s.ways(s.place());
		boolean seen = false;
		int asked = 0;

		for (double far : new double[] {1.5, 2.3, 3.1, 0.8, 3.9}) {
			for (int turn = 0; turn < 360; turn += 30) {
				Vec3 at = to.add(Math.cos(Math.toRadians(turn)) * far, 0.0, Math.sin(Math.toRadians(turn)) * far);
				double floor = ways.floor(at.x, feet, at.z, 2.4);

				if (Double.isNaN(floor)) {
					continue;
				}

				Vec3 on = new Vec3(at.x, floor, at.z);
				Vec3 eye = s.world(on).add(0.0, 1.62, 0.0);
				Vec3 end = s.world(to);

				if (eye.distanceTo(end) > reach || !s.level().noCollision(s.player(), s.player().getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(s.world(on)).deflate(0.02))) {
					continue;
				}

				net.minecraft.world.phys.HitResult hit = s.level().clip(new net.minecraft.world.level.ClipContext(eye, end, net.minecraft.world.level.ClipContext.Block.COLLIDER,
						net.minecraft.world.level.ClipContext.Fluid.NONE, s.player()));

				if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS && hit.getLocation().distanceTo(end) > slack) {
					continue;
				}

				seen = true;

				if (asked++ < 5 && ways.find(s.pos(), on, 90000) != null) {
					return;
				}
			}
		}

		String text = String.format(Locale.ROOT, "%s %s at %.1f %.1f %.1f", seen ? "NO WAY TO" : "NOWHERE TO SEE", key, to.x, to.y, to.z) + this.where();

		if (this.book.far.putIfAbsent(this.title + " " + key, text) == null) {
			SaberCraft.LOGGER.info("FAR {}", text);
		}
	}

	private int goes(String stage, int most, int longest) {
		VoyageSession s = this.s;
		ServerPlayer player = s.player();
		String quest = stage.substring(0, stage.indexOf('.'));
		int free = 0;
		int all = 0;
		int shot = -1;

		while (free < most && all < longest) {
			all++;

			try {
				if (s.film != null) {
					if (s.film.age() < 0) {
						s.film.ready(s.film.film.id);
					}
				} else if (s.talk != null) {
					if (all % 6 == 0) {
						this.talks();
					}
				} else {
					free++;
				}

				s.tick();
			} catch (RuntimeException error) {
				SaberCraft.LOGGER.warn("Stages: {} broke at {}", this.title, all, error);
				this.note("broke " + stage + error, "BROKE: " + error, all);
				return all;
			}

			player.setHealth(player.getMaxHealth());
			this.load();
			boolean jumped = !s.place().equals(this.wasPlace) || s.pos().distanceToSqr(this.wasAt) > 9.0;
			this.wasPlace = s.place();
			this.wasAt = s.pos();
			int now = s.time();
			FilmRun film = s.film;
			boolean black = now >= this.darkFrom && now <= this.darkTo;

			if (film != null) {
				this.book.films.add(film.film.id);
				int is = film.age() < 1 ? -1 : film.film.shotAt(film.age() - 1);
				Film.Shot seen = is < 0 ? null : film.film.shots().get(is);
				this.cut |= is != shot || seen == null || seen.black || seen.fadeIn > 0 && film.age() - seen.from <= 2 || seen.fadeOut > 0 && seen.to - film.age() <= 1;
				shot = is;

				if (seen != null && !seen.black) {
					int in = film.age() - 1 - seen.from;
					int half = (seen.to - seen.from) / 2;

					if (in == 1 || in == half || in == seen.to - seen.from - 1) {
						this.looks(film.film.id + " shot " + is, true, seen.eyes || seen.without);
					}

					this.again(film.film.id + " shot " + is);
				}
			} else {
				shot = -1;

				if (all % 5 == 1) {
					this.looks("", false, false);
				}
			}

			this.pops(this.cut || jumped || black || s.room.unseen() || now < this.darkTo && now >= this.darkFrom);
			this.cut = false;

			if (all % 5 == 0) {
				StreetsIdle.await();
			}

			if (!s.active(quest)) {
				return all;
			}
		}

		return all;
	}

	/** One line on, or an answer. */
	@SuppressWarnings("unchecked")
	private void talks() {
		try {
			VoyageTalk talk = this.s.talk;
			Script.Say say = (Script.Say) this.line.get(talk);

			if (say == null) {
				talk.close(true);
				return;
			}

			List<Script.Answer> answers = (List<Script.Answer>) this.shown.get(talk);

			if (answers.isEmpty()) {
				talk.next(say.number());
			} else {
				talk.answer(say.number(), answers.get(this.turn++ % answers.size()).number());
			}
		} catch (ReflectiveOperationException error) {
			throw new IllegalStateException(error);
		}
	}

	// --- Looking --------------------------------------------------------------------------------------------------------------------

	private String where() {
		String film = "";

		if (this.s.film != null) {
			int age = Math.max(0, this.s.film.age());
			int shot = this.s.film.film.shotAt(age);
			film = ", film " + this.s.film.film.id + " shot " + shot + (this.s.film.film.shots().isEmpty() ? "" : " after " + (age - this.s.film.film.shots().get(shot).from));
		}

		return " (" + this.title + film + ", tick " + this.s.time() + ")";
	}

	private void note(String key, String text, int age) {
		this.times.merge(key, 1, Integer::sum);
		this.found.computeIfAbsent(key, k -> {
			String line = text + " (" + this.title + ", now " + this.s.stages().stream().filter(stage -> stage.quest.id.equals(this.s.progress.latest)).map(stage -> stage.quest.id + "." + stage.id).toList() + ", tick " + age + ")";
			SaberCraft.LOGGER.info("STAGES {}", line);
			return line;
		});
	}

	/** Two of the town who were in each other in a picture of a film a moment ago: whether they still are. */
	private void again(String film) {
		if (this.passing.isEmpty() || this.passing.values().stream().noneMatch(at -> at <= this.s.time())) {
			return;
		}

		Map<String, String> now = Stands.look(this.s, RADIUS, true);

		for (Map.Entry<String, Integer> entry : Map.copyOf(this.passing).entrySet()) {
			if (entry.getValue() <= this.s.time()) {
				this.passing.remove(entry.getKey());

				if (entry.getValue() == this.s.time() && now.containsKey(entry.getKey())) {
					this.note(film + " " + entry.getKey(), film + ": " + now.get(entry.getKey()), this.s.time());
				}
			}
		}
	}

	private void looks(String film, boolean once, boolean without) {
		VoyageSession s = this.s;
		Map<String, String> now = Stands.look(s, RADIUS, once);

		if (!without) {
			String me = Stands.player(s);

			if (me != null) {
				now.put("player " + Mth.floor(s.pos().x) + " " + Mth.floor(s.pos().z), me);
			}

			// (Where a stage begins and where a film leaves them, not where this run has put them; on a lift and on whatever moves, that moves with them.)
			if (!once && film.isEmpty() && (this.put == null || this.put.distanceTo(s.pos()) > 1.0) && !Vehicles.riding(s) && !com.phiro.sabercraft.voyage.vehicle.Craft.onLift(s) && Stands.stuck(s)) {
				now.put("stuck " + Mth.floor(s.pos().x) + " " + Mth.floor(s.pos().z), String.format(Locale.ROOT, "THE PLAYER IS STUCK at %s %.2f %.2f %.2f", s.place(), s.pos().x, s.pos().y, s.pos().z));
			}
		}

		for (Map.Entry<String, String> entry : now.entrySet()) {
			// (Two of the town who pass each other behind it all, or one of them who has to squeeze past somebody: once more a moment later.)
			if (once && (entry.getKey().startsWith("two passing ") || entry.getKey().startsWith("two ") && !entry.getValue().contains(", of "))) {
				this.passing.putIfAbsent(entry.getKey(), s.time() + 7);
				continue;
			}

			// (What is over within a third of a second is a step in passing; a picture of a film is a picture.)
			if (this.since.merge(entry.getKey(), 1, Integer::sum) == (once ? 1 : 3)) {
				this.note(film + " " + entry.getKey(), (film.isEmpty() ? "" : film + ": ") + entry.getValue(), s.time());
			}
		}

		this.since.keySet().retainAll(now.keySet());

		for (Actor a : s.actors()) {
			if (!a.hidden && !a.walking() && a.brain == null && a.track() == null && s.on(a.place) && a.pose != Actor.Pose.STAND && a.pose != Actor.Pose.RIDE && a.pose != Actor.Pose.DOWN && a.pose != Actor.Pose.SWIM && a.distance(s.pos()) < RADIUS && Stands.someone(a)
					&& a.close.isEmpty() && a.pos().equals(this.were.get(a.id)) && !Room.carried(s, a)) {
				this.poses.add(String.format(Locale.ROOT, "%s %s %s %.2f %.2f %.2f %.0f %s %s %s %.2f %s", a.quest.isEmpty() ? "-" : a.quest, a.key, a.look, a.x, a.y, a.z, a.yaw, a.pose, a.act.isEmpty() ? "-" : a.act.startsWith("talk") || a.act.equals("listen") ? "talk" : a.act,
						a.held.isEmpty() ? "-" : a.held, a.scale, a.place));
			}
		}

		// (Their body stays the way they sat down, whichever way they look: see Seat.)
		boolean sits = s.has("tmp.sits") || Sit.sits(s);

		if (sits) {
			this.sat = Sit.sits(s) ? s.count(Sit.COUNT) - 1000.0F : Float.isNaN(this.sat) ? s.player().getYRot() : this.sat;
			// (Their legs are straight: on a floor they lie on it, over an edge they hang, see RiderPose.)
			Vec3 at = s.world(s.pos().add(-Math.sin(Math.toRadians(this.sat)) * 0.6, 0.0, Math.cos(Math.toRadians(this.sat)) * 0.6));
			double floor = Room.top(s, s.place(), new AABB(at.x - 0.1, at.y - 0.6, at.z - 0.1, at.x + 0.1, at.y + 0.1, at.z + 0.1), Double.MAX_VALUE);
			boolean flat = floor > at.y - 0.1;
			this.poses.add(String.format(Locale.ROOT, "%s (player) man:7 %.2f %.2f %.2f %.0f %s - - 1.00 %s", s.progress.latest, s.pos().x, s.pos().y - (flat ? 0.0 : 0.5), s.pos().z, this.sat, flat ? "GROUND" : "SIT", s.place()));
		} else {
			this.sat = Float.NaN;
		}
	}

	private void who() {
		for (Actor a : this.s.actors()) {
			if (this.s.on(a.place) && a.distance(this.s.pos()) < RADIUS) {
				SaberCraft.LOGGER.info("STAGES there: {} {}{}{}", this.title, a.quest.isEmpty() ? "" : a.quest + ": ", Stands.tell(a), (a.hidden ? " hidden" : "") + (a.walking() ? " walks" : "") + (a.solid ? " solid" : ""));
			}
		}

		SaberCraft.LOGGER.info("STAGES there: {} player {} {} {}", this.title, this.s.place(), this.s.pos(), this.s.progress.flags.stream().filter(flag -> flag.startsWith("tmp.")).toList());
	}

	/** Who is suddenly somewhere else before the player's eyes, or there who was not. */
	private void pops(boolean unseen) {
		VoyageSession s = this.s;
		Map<Integer, Vec3> now = new HashMap<>();
		boolean first = this.were.isEmpty();

		for (Actor a : s.actors()) {
			if (!Stands.someone(a) || !s.on(a.place)) {
				continue;
			}

			now.put(a.id, a.pos());
			Vec3 before = this.were.get(a.id);

			if (!unseen && !first && before == null && s.film == null && a.distance(s.pos()) < SEEN && Sight.seen(s, a.pos())) {
				this.book.comes.computeIfAbsent(a.key + " " + Mth.floor(a.x) + " " + Mth.floor(a.z), key -> "COMES FROM NOWHERE: " + Stands.tell(a) + String.format(Locale.ROOT, ", %.0f off", a.distance(s.pos())) + this.where());
			}

			if (!unseen && before != null && (Sight.seen(s, before) || Sight.seen(s, a.pos())) && a.distance(s.pos()) < SEEN && before.distanceTo(s.pos()) < SEEN && (this.shows(before) || this.shows(a.pos()))) {
				double far = before.distanceTo(a.pos());

				if (far > POPS && (Math.hypot(before.x - a.x, before.z - a.z) > 0.6 || far > 1.7) && a.side != Actor.Side.ENEMY && !a.act.equals("land") && !a.act.equals("leap")) {
					String film = s.film == null ? "" : s.film.film.id + " shot " + s.film.film.shotAt(s.film.age()) + ": ";
					this.note("pops " + film + a.key + " " + Mth.floor(a.x) + " " + Mth.floor(a.z), film + String.format(Locale.ROOT, "POPS %.1f FROM %.1f %.1f %.1f: ", far, before.x, before.y, before.z) + Stands.tell(a), s.time());
				}
			}
		}

		this.were.clear();
		this.were.putAll(now);
	}

	/** Whether that is in front of the camera of the film that runs, where the shot begins or where it ends (without a film, and through the player's eyes: always). */
	private boolean shows(Vec3 at) {
		FilmRun film = this.s.film;

		if (film == null || film.film.shots().isEmpty()) {
			return true;
		}

		Film.Shot shot = film.film.shots().get(film.film.shotAt(Math.max(0, film.age() - 1)));

		if (shot.eyes) {
			return true;
		}

		Point.Stage stage = new Point.Stage() {
			@Override
			public Vec3 feet(String key) {
				Actor a = key.isEmpty() ? null : StageRun.this.s.actor(key);
				return a == null ? StageRun.this.s.pos() : a.pos();
			}

			@Override
			public float yaw(String key) {
				Actor a = key.isEmpty() ? null : StageRun.this.s.actor(key);
				return a == null ? StageRun.this.s.player().getYRot() : a.yaw;
			}
		};

		for (int i = 0; i < 2; i++) {
			Vec3 camera = (i == 0 ? shot.camera : shot.cameraEnd).in(stage);
			Vec3 look = (i == 0 ? shot.look : shot.lookEnd).in(stage).subtract(camera);
			Vec3 to = at.add(0.0, 1.0, 0.0).subtract(camera);

			if (to.length() < 3.0 || look.dot(to) > 0.0) {
				return true;
			}
		}

		return false;
	}
}
