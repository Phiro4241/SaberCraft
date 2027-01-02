package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

/**
 * Phase 34: a film of the second chapter, written down once for both sides: the client moves the
 * camera and shows the words, the server moves the people and does what happens at its tick. When
 * it is skipped, everything that would still have happened happens at once, so the state after a
 * film never depends on whether it was watched.
 *
 * <p>All times of lines and events are counted from the beginning of the shot they are written after.
 */
public final class Film {
	/** How a shot's camera gets from its first to its last place. */
	public enum Ease {
		SMOOTH, EVEN, OUT, IN
	}

	/** The light on faces, where there is none ({@link Shot#light}). */
	public static final int LIGHT = 6;

	/** A shot. */
	public static final class Shot {
		public final int from;
		public final int to;
		public final Point camera;
		public final Point look;
		public final Point cameraEnd;
		public final Point lookEnd;
		public float fov = 1.0F;
		public float fovEnd = 1.0F;
		public Ease ease = Ease.SMOOTH;
		public float shake;
		/** Seen through the eyes of the player (no camera of its own). */
		public boolean eyes;
		public boolean black;
		/** The camera is kept out of walls and people (not for places far out in the open or in space). */
		public boolean fitted = true;
		/** The world without colour (0: as it is, 1: grey), for memories and dreams. */
		public float grey;
		/** Out of black at its beginning, into black at its end (ticks; white with {@link #white}). */
		public int fadeIn;
		public int fadeOut;
		public boolean white;
		/** The player's body is not seen. */
		public boolean without;
		/** People are never darker than by a lamp of this strength (0 to 15), as on any film set. */
		public int light = LIGHT;

		Shot(int from, int to, Point camera, Point look, Point cameraEnd, Point lookEnd) {
			this.from = from;
			this.to = to;
			this.camera = camera;
			this.look = look;
			this.cameraEnd = cameraEnd;
			this.lookEnd = lookEnd;
		}

		/** The same shot at another time. */
		private Shot at(int from, int to) {
			if (from == this.from && to == this.to) {
				return this;
			}

			Shot shot = new Shot(from, to, this.camera, this.look, this.cameraEnd, this.lookEnd);
			shot.fov = this.fov;
			shot.fovEnd = this.fovEnd;
			shot.ease = this.ease;
			shot.shake = this.shake;
			shot.eyes = this.eyes;
			shot.black = this.black;
			shot.fitted = this.fitted;
			shot.grey = this.grey;
			shot.fadeIn = this.fadeIn;
			shot.fadeOut = this.fadeOut;
			shot.white = this.white;
			shot.without = this.without;
			shot.light = this.light;
			return shot;
		}
	}

	/** Words: who says them, from when to when. */
	public record Line(int from, int to, String speaker, String key, Script.Voice voice) {
	}

	/** A title in the picture. */
	public record Title(int from, int to, String key, String under) {
	}

	/** Something that happens. */
	record Event(int at, Consumer<VoyageSession> then) {
	}

	public final String id;
	private final List<Shot> shots = new ArrayList<>();
	private final List<Line> lines = new ArrayList<>();
	private final List<Title> titles = new ArrayList<>();
	private final List<Event> events = new ArrayList<>();
	private int length;
	private @Nullable Function<VoyageSession, Where> stand;
	private @Nullable Function<VoyageSession, Where> end;
	/** The music during the film (null: what plays goes on; {@code none}: silence). */
	public @Nullable String music;
	/** Whether one press of the key skips it (if not, it asks once more until it has been seen). */
	public boolean skips = true;
	/** The player has the blade put away in it, however they came. */
	public boolean sheathed;

	private Film(String id) {
		this.id = id;
	}

	public static Film of(String id) {
		return new Film(id);
	}

	// --- Writing it ------------------------------------------------------------------------------------

	/** Where the player stands in it (put there behind black; also where the world is loaded round). */
	public Film stand(String where) {
		return this.stand(session -> Where.of(where));
	}

	public Film stand(Function<VoyageSession, Where> where) {
		this.stand = where;
		return this;
	}

	/** Where the player is after it (left out: where they stood in it). */
	public Film end(String where) {
		return this.end(session -> Where.of(where));
	}

	public Film end(Function<VoyageSession, Where> where) {
		this.end = where;
		return this;
	}

	public Film music(String piece) {
		this.music = piece;
		return this;
	}

	/** One of the great moments: the first time, one press of the key alone does not skip it. */
	public Film great() {
		this.skips = false;
		return this;
	}

	/** A shot that stands still. */
	public Film shot(int ticks, Point camera, Point look) {
		return this.shot(ticks, camera, look, camera, look);
	}

	/** A shot that glides from one place (and look) to another. */
	public Film shot(int ticks, Point camera, Point look, Point cameraEnd, Point lookEnd) {
		this.shots.add(new Shot(this.length, this.length + ticks, camera, look, cameraEnd, lookEnd));
		this.length += ticks;
		return this;
	}

	/** Goes on from where the last shot ended, without a cut. */
	public Film glide(int ticks, Point cameraEnd, Point lookEnd) {
		Shot last = this.shots.getLast();
		this.shot(ticks, last.cameraEnd, last.lookEnd, cameraEnd, lookEnd);
		this.shots.getLast().fov = last.fovEnd;
		this.shots.getLast().fovEnd = last.fovEnd;
		this.shots.getLast().fitted = last.fitted;
		this.shots.getLast().grey = last.grey;
		this.shots.getLast().without = last.without;
		return this;
	}

	/** Seen through the player's eyes. */
	public Film eyes(int ticks) {
		this.shot(ticks, Point.near("", 0, 1.62, 0), Point.by("", 0, 1.62, 4));
		this.shots.getLast().eyes = true;
		return this;
	}

	/** Nothing to be seen (words and sounds go on). */
	public Film black(int ticks) {
		this.shot(ticks, Point.near("", 0, 2, 0), Point.by("", 0, 1.62, 4));
		this.shots.getLast().black = true;
		return this;
	}

	/** The last shot is seen closer (below 1) or wider. */
	public Film fov(double from, double to) {
		this.shots.getLast().fov = (float) from;
		this.shots.getLast().fovEnd = (float) to;
		return this;
	}

	public Film fov(double fov) {
		return this.fov(fov, fov);
	}

	public Film ease(Ease ease) {
		this.shots.getLast().ease = ease;
		return this;
	}

	public Film shake(double strength) {
		this.shots.getLast().shake = (float) strength;
		return this;
	}

	/** The camera of the last shot goes where it is told, through whatever is there (space, high above the land). */
	public Film free() {
		this.shots.getLast().fitted = false;
		return this;
	}

	public Film grey(double amount) {
		this.shots.getLast().grey = (float) amount;
		return this;
	}

	public Film fadeIn(int ticks) {
		this.shots.getLast().fadeIn = ticks;
		return this;
	}

	public Film fadeOut(int ticks) {
		this.shots.getLast().fadeOut = ticks;
		return this;
	}

	/** The fades of the last shot are white. */
	public Film white() {
		this.shots.getLast().white = true;
		return this;
	}

	/** How dark people may be in the last shot (a lamp of that strength is always on them). */
	public Film lit(int light) {
		this.shots.getLast().light = light;
		return this;
	}

	/** The blade is put away before its first picture. */
	public Film sheathed() {
		this.sheathed = true;
		return this;
	}

	/** Without the player's body in the last shot. */
	public Film without() {
		this.shots.getLast().without = true;
		return this;
	}

	private int start() {
		return this.shots.isEmpty() ? 0 : this.shots.getLast().from;
	}

	/** Words from that tick of the last shot on, for as long as they take to read. */
	public Film say(int at, String speaker, String key) {
		return this.say(at, speaker, key, Script.Voice.HERE);
	}

	public Film radio(int at, String speaker, String key) {
		return this.say(at, speaker, key, Script.Voice.RADIO);
	}

	private Film say(int at, String speaker, String key, Script.Voice voice) {
		int from = this.start() + at;
		int to = from + reading(key);

		// (One at a time: whoever speaks next takes the word.)
		for (int i = 0; i < this.lines.size(); i++) {
			Line other = this.lines.get(i);

			if (other.from < from && other.to > from) {
				this.lines.set(i, new Line(other.from, from, other.speaker, other.key, other.voice));
			} else if (other.from > from) {
				to = Math.min(to, other.from);
			}
		}

		this.lines.add(new Line(from, to, speaker, key, voice));
		return this;
	}

	/** How long a text stays to be read (ticks, by its longer language), and as long as whoever speaks it takes. */
	public static int reading(String key) {
		int german = Script.texts(true).getOrDefault(Script.PREFIX + key, "").length();
		int english = Script.texts(false).getOrDefault(Script.PREFIX + key, "").length();
		return Math.max(Math.min(260, 26 + (int) (Math.max(german, english) * 1.25)), spoken(key));
	}

	/** How long a voice needs for it, with a breath after it (0: nobody speaks it). */
	static int spoken(String key) {
		int voice = Voices.ticks(key);
		return voice == 0 ? 0 : voice + 8;
	}

	public Film title(int at, int ticks, String key, String under) {
		this.titles.add(new Title(this.start() + at, this.start() + at + ticks, key, under));
		return this;
	}

	/** Something happens (on the server) at that tick of the last shot; also when the film is skipped. */
	public Film at(int at, Consumer<VoyageSession> then) {
		this.events.add(new Event(this.start() + at, then));
		this.events.sort(Comparator.comparingInt(Event::at));
		return this;
	}

	/** Something that is only to be seen or heard (left out when the film is skipped). */
	public Film show(int at, Consumer<VoyageSession> then) {
		return this.at(at, session -> {
			if (!session.skipping()) {
				then.accept(session);
			}
		});
	}

	/**
	 * Gives all words the time it takes to read them: where the next ones (or the end) would come too early, everything between the two goes on more slowly. To be done
	 * once, when the film is written. (What flies along a track of its own does not know of it: such pictures have to be long enough as they are written.)
	 */
	void settle() {
		this.lines.sort(Comparator.comparingInt(Line::from));

		for (int i = 0; i < this.lines.size(); i++) {
			Line line = this.lines.get(i);
			int next = i + 1 < this.lines.size() ? this.lines.get(i + 1).from : this.length;
			int more = Math.max((int) Math.ceil(reading(line.key) * ENOUGH), spoken(line.key)) - (next - line.from);

			if (more > 0) {
				this.stretch(line.from, next, more);
				this.lines.set(i, new Line(line.from, Math.min(line.from + reading(line.key), next + more), line.speaker, line.key, line.voice));
			}
		}
	}

	/** So much of the time it takes to read them, words have to have. */
	private static final double ENOUGH = 0.92;

	/** What happens between the two times takes so much longer; what comes after them comes later. */
	private void stretch(int from, int to, int more) {
		java.util.function.IntUnaryOperator when = at -> at <= from ? at : at >= to ? at + more : from + Math.round((at - from) * (to - from + more) / (float) (to - from));
		this.shots.replaceAll(shot -> shot.at(when.applyAsInt(shot.from), when.applyAsInt(shot.to)));
		this.lines.replaceAll(line -> new Line(when.applyAsInt(line.from), when.applyAsInt(line.to), line.speaker, line.key, line.voice));
		this.titles.replaceAll(title -> new Title(when.applyAsInt(title.from), when.applyAsInt(title.to), title.key, title.under));
		this.events.replaceAll(event -> new Event(when.applyAsInt(event.at), event.then));
		this.length += more;
	}

	// --- Reading it ------------------------------------------------------------------------------------

	public int length() {
		return this.length;
	}

	public List<Shot> shots() {
		return this.shots;
	}

	public List<Line> lines() {
		return this.lines;
	}

	public List<Title> titles() {
		return this.titles;
	}

	List<Event> events() {
		return this.events;
	}

	/** Whether the player has a place of their own in it. */
	public boolean stands() {
		return this.stand != null;
	}

	@Nullable Where stand(VoyageSession session) {
		return this.stand == null ? null : this.stand.apply(session);
	}

	@Nullable Where end(VoyageSession session) {
		return this.end == null ? null : this.end.apply(session);
	}

	/** The shot shown at that time (ticks), and its number. */
	public int shotAt(float time) {
		for (int i = this.shots.size() - 1; i > 0; i--) {
			if (time >= this.shots.get(i).from) {
				return i;
			}
		}

		return 0;
	}
}
