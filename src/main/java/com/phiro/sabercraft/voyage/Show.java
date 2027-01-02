package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;

/**
 * Phase 34: what somebody does for a moment on top of what they are doing: the gestures a conversation tells of. Written into
 * the scripts as {@code <<does who gesture[:thing][@where][*seconds], gesture ...>>}: the gestures of {@link Gestures}, one
 * after another; {@code look} (only a look), {@code work} (on with what they did before they were spoken to), and a few steps:
 * {@code shift stepback closer retreat circle go glide}, {@code chirp} (a droid's head).
 * <p>
 * Nothing of it is kept in the actor's own {@link Actor#act} and {@link Actor#held}: the next line ends it, and so does the end
 * of the conversation, however it ends; then they are as they were. Only what they put down stays out of their hands until the
 * conversation is over, and whoever took a step goes back to their place.
 */
public final class Show {
	/** How an act begins that is a gesture made once, from its beginning (for the figures). */
	public static final String MARK = "!";
	/** Blocks a tick, for a step or two. */
	private static final double STEP = 0.05;
	private static final List<String> MOVES = List.of("shift", "stepback", "closer", "retreat", "circle", "go", "glide");
	/** Looks for which nobody keeps their back to whoever they talk to. */
	private static final List<String> LOWERED = List.of("down", "hands", "belt", "aside", "past");

	/** One of the things done. {@code ticks} 0: as long as it takes. */
	record Part(String act, String thing, String at, int ticks) {
		static @Nullable Part of(String text) {
			String rest = text.trim();
			int ticks = 0;
			int star = rest.indexOf('*');

			if (star >= 0) {
				ticks = Math.round(Float.parseFloat(rest.substring(star + 1)) * 20.0F);
				rest = rest.substring(0, star);
			}

			int at = rest.indexOf('@');
			String where = at < 0 ? "" : rest.substring(at + 1);
			rest = at < 0 ? rest : rest.substring(0, at);
			int colon = rest.indexOf(':');
			return rest.isEmpty() ? null : new Part(colon < 0 ? rest : rest.substring(0, colon), colon < 0 ? "" : rest.substring(colon + 1), where, ticks);
		}

		/** Whether there is such a thing to do. */
		boolean known() {
			return this.act.equals("look") || this.act.equals("work") || this.act.equals("chirp") || MOVES.contains(this.act) || Gestures.of(this.act) != null;
		}
	}

	private List<Part> parts = List.of();
	private int at;
	private long since;
	/** What is in their hands since the last of it, null: what they hold anyway. */
	private @Nullable String hands;
	/** What they did before they were spoken to ({@code work}). */
	private String work = "";
	/** Where they look, null: nowhere in particular. */
	private @Nullable Vec3 look;
	private boolean body;
	/** What stood behind the @ of that look. */
	private String looksTo = "";
	/** Where they stood when it began, NaN: they have not left it. */
	private double homeX = Double.NaN;
	private double homeZ;
	/** What is still to go of a step. */
	private double goX;
	private double goZ;
	private double left;
	private int turn = 1;

	/** Does all that now ({@code text}: as in a script, behind the name). */
	static void does(VoyageSession s, Actor actor, String text) {
		List<Part> parts = parts(text);

		if (parts.isEmpty() || actor.down() || actor.walking() || actor.brain != null) {
			return;
		}

		if (actor.show == null) {
			actor.show = new Show();
		}

		actor.show.begin(s, actor, parts);
	}

	static List<Part> parts(String text) {
		List<Part> parts = new ArrayList<>();

		for (String one : text.split(",")) {
			Part part = Part.of(one);

			if (part != null && part.known()) {
				parts.add(part);
			} else {
				SaberCraft.LOGGER.warn("Voyage: nobody can do {}", one.trim());
			}
		}

		return parts;
	}

	/** What of it nobody can do or find (for tests), "": all is well. */
	public static String faults(String text) {
		StringBuilder faults = new StringBuilder();

		for (String one : text.split(",")) {
			Part part = Part.of(one);

			if (part == null || !part.known()) {
				faults.append(one.trim()).append(' ');
			}
		}

		return faults.toString();
	}

	/** The things named in it, for the tests. */
	public static List<String> things(String text) {
		List<String> things = new ArrayList<>();

		for (String one : text.split(",")) {
			Part part = Part.of(one);

			if (part != null && !part.thing.isEmpty()) {
				things.add(part.thing);
			}
		}

		return things;
	}

	/** The places it looks at or goes to, for the tests. */
	public static List<String> targets(String text) {
		List<String> targets = new ArrayList<>();

		for (String one : text.split(",")) {
			Part part = Part.of(one);

			if (part != null && !part.at.isEmpty()) {
				targets.add(part.at);
			}
		}

		return targets;
	}

	private void begin(VoyageSession s, Actor actor, List<Part> parts) {
		this.parts = parts;
		this.at = -1;
		this.next(s, actor);
	}

	/** On to the next of it; the last look and the last gesture of the kind that goes on stay until the next line. */
	private void next(VoyageSession s, Actor actor) {
		this.keep(actor);
		this.at++;
		this.since = s.time();
		this.left = 0.0;
		Part part = this.part();

		if (part == null) {
			return;
		}

		if (!part.at.isEmpty()) {
			this.face(s, actor, part.at);
		} else if (part.act.equals("look")) {
			this.look = null;
		}

		if (MOVES.contains(part.act)) {
			this.move(s, actor, part);
		}
	}

	private @Nullable Part part() {
		return this.at >= 0 && this.at < this.parts.size() ? this.parts.get(this.at) : null;
	}

	/** What the gesture that ends now leaves in the hands. */
	private void keep(Actor actor) {
		Part part = this.part();
		Gestures.Gesture gesture = part == null ? null : Gestures.of(part.act);

		if (gesture == null || !gesture.thing()) {
			return;
		}

		String moments = gesture.moments();
		int gone = Math.max(moments.lastIndexOf(" gone"), Math.max(moments.lastIndexOf(" drop"), moments.lastIndexOf(" laid")));
		boolean has = gone < 0 || moments.lastIndexOf(" take") > gone;
		String now = this.held(actor);
		int plus = now.indexOf('+');

		if (has) {
			this.hands = now;
		} else {
			this.hands = plus < 0 ? "none" : now.substring(0, plus);
		}
	}

	/** What they hold while that goes on. */
	private String held(Actor actor) {
		Part part = this.part();
		String base = this.hands != null ? this.hands : actor.held;

		if (part == null || part.thing.isEmpty() || part.act.equals("work")) {
			return part != null && part.act.equals("work") ? actor.held : base;
		}

		// (Something small in the other hand stays there.)
		int plus = base.indexOf('+');
		String first = plus < 0 ? base : base.substring(0, plus);
		Gestures.Gesture gesture = Gestures.of(part.act);
		boolean both = gesture != null && (gesture.moments().contains("B=") || gesture.moments().contains("O=")) || gesture == null || gesture.acts();
		return first.equals(part.thing) || both || !ONE.contains(first) ? part.thing : first + '+' + part.thing;
	}

	/** What fits into one hand, or hangs from the shoulder, and leaves the other one free. */
	private static final java.util.Set<String> ONE = java.util.Set.of("mug", "cup", "glass", "bottle", "bread", "tool", "wrench", "hammer", "knife", "spoon", "flower", "cane", "torch", "lantern", "pipe", "datapad", "lute");

	/** The act the figures show, null: what the actor does by itself. */
	@Nullable String act() {
		Part part = this.part();

		if (part == null) {
			return null;
		}

		if (part.act.equals("work")) {
			return this.work.isEmpty() ? null : this.work;
		}

		return Gestures.of(part.act) == null ? null : MARK + part.act;
	}

	/** What is in the hands, null: what the actor holds. */
	@Nullable String hands(Actor actor) {
		Part part = this.part();

		if (part != null && (part.act.equals("work") || !part.thing.isEmpty())) {
			return this.held(actor);
		}

		return this.hands;
	}

	long since() {
		return this.since;
	}

	/** Told by the conversation: what they did before it. */
	void work(String act) {
		this.work = act;
	}

	/** Whether the eyes are elsewhere than with the player. */
	boolean looks() {
		return this.look != null;
	}

	/** Whether it is only the eyes that leave whoever they talk to: lowered, at their own hands, a little to the side. */
	boolean lowers() {
		return this.look != null && LOWERED.contains(this.looksTo);
	}

	/** The same look from how they stand now. */
	void again(VoyageSession s, Actor actor) {
		this.turn = this.looksTo.equals("aside") ? -this.turn : this.turn;
		this.face(s, actor, this.looksTo);
	}

	/** The next line: only what was put down stays out of the hands. */
	void rest(Actor actor) {
		this.keep(actor);
		this.parts = List.of();
		this.at = 0;
		this.look = null;
		this.left = 0.0;
	}

	/** Holds something else now, by order of the script. */
	void holds() {
		this.hands = null;
	}

	void tick(VoyageSession s, Actor actor) {
		Part part = this.part();

		if (part != null && this.look != null) {
			boolean stands = this.body && actor.pose == Actor.Pose.STAND;
			actor.lookAt(this.look, 9.0F, stands && Math.abs(Mth.wrapDegrees(yaw(actor, this.look) - actor.yaw)) > 45.0F);
		}

		if (this.left > 0.0) {
			this.step(s, actor);
		}

		if (part == null) {
			return;
		}

		long age = s.time() - this.since;

		if (part.act.equals("chirp")) {
			// (No hands, no face: the head turns to and fro.)
			actor.headYaw = actor.yaw + (float) Math.sin(age * 0.42) * 26.0F;
		}

		Gestures.Gesture gesture = Gestures.of(part.act);
		int ticks = part.ticks > 0 ? part.ticks : gesture != null ? gesture.ticks() : part.act.equals("work") ? 50 : part.act.equals("look") ? 34 : 26;
		boolean last = this.at == this.parts.size() - 1;

		if (age < ticks || last && (gesture != null && gesture.holds() || part.act.equals("look") || part.act.equals("work"))) {
			return;
		}

		if (last) {
			// (The look stays where it was last.)
			this.keep(actor);
			this.parts = List.of(new Part("look", "", "", 0));
			this.at = 0;
			this.since = s.time();
			return;
		}

		this.next(s, actor);
	}

	private static float yaw(Actor actor, Vec3 to) {
		return (float) Math.toDegrees(Math.atan2(actor.x - to.x, to.z - actor.z));
	}

	/** Turns to what stands behind the @. */
	private void face(VoyageSession s, Actor actor, String at) {
		Vec3 eye = actor.eye();
		Vec3 me = s.eye();
		float to = yaw(actor, me);
		this.looksTo = at;
		this.body = false;
		// (Who lowers the eyes beside whoever they talk to does not turn the face away with it.)
		float half = actor.yaw + Mth.clamp(Mth.wrapDegrees(to - actor.yaw) * 0.5F, -42.0F, 42.0F);

		switch (at) {
			case "you" -> this.look = null;
			case "down" -> this.look = eye.add(ahead(half, 1.0)).add(0.0, -1.15, 0.0);
			case "hands" -> this.look = eye.add(ahead(actor.yaw + (half - actor.yaw) * 0.4F, 0.55)).add(0.0, -0.42, 0.0);
			case "belt" -> this.look = eye.add(ahead(actor.yaw + 24.0F, 0.5)).add(0.0, -0.75, 0.0);
			case "up" -> this.look = eye.add(ahead(actor.yaw, 2.0)).add(0.0, 1.7, 0.0);
			case "front" -> this.look = eye.add(ahead(actor.yaw, 4.0));
			case "left" -> this.look = eye.add(ahead(actor.yaw - 62.0F, 4.0));
			case "right" -> this.look = eye.add(ahead(actor.yaw + 62.0F, 4.0));
			case "aside" -> {
				this.turn = -this.turn;
				this.look = eye.add(ahead(actor.yaw + this.turn * 48.0F, 4.0)).add(0.0, -0.5, 0.0);
			}
			case "past" -> this.look = eye.add(ahead(to + 20.0F, 6.0)).add(0.0, 0.1, 0.0);
			case "behind" -> this.look = eye.add(ahead(actor.yaw + 100.0F, 3.0));
			case "away" -> {
				// (With the back to who they talk to: whoever sits turns away only the head.)
				this.look = eye.add(ahead(to + (actor.pose == Actor.Pose.STAND ? 150.0F : 65.0F), 4.0)).add(0.0, -0.25, 0.0);
				this.body = true;
			}
			case "north", "east", "south", "west" -> {
				this.look = eye.add(ahead(at.equals("south") ? 0.0F : at.equals("west") ? 90.0F : at.equals("north") ? 180.0F : -90.0F, 12.0));
				this.body = true;
			}
			default -> {
				this.look = this.found(s, actor, at);
				this.body = true;
			}
		}
	}

	private static Vec3 ahead(float yaw, double far) {
		return new Vec3(-Mth.sin(yaw * Mth.DEG_TO_RAD) * far, 0.0, Mth.cos(yaw * Mth.DEG_TO_RAD) * far);
	}

	/** Somebody, a mark, a point x/y/z (as marks have them), {@code other} (whoever else has part in it), {@code ship}. */
	private @Nullable Vec3 found(VoyageSession s, Actor actor, String at) {
		if (at.equals("other")) {
			Actor near = null;

			for (Actor one : s.actors()) {
				if (one != actor && s.talking(one.key) && !one.hidden && one.place.equals(actor.place) && (near == null || one.distance(actor.pos()) < near.distance(actor.pos()))) {
					near = one;
				}
			}

			return near == null ? null : near.eye();
		}

		Actor one = s.actor(at);

		if (one != null) {
			return one.place.equals(actor.place) && !one.hidden ? one.eye() : null;
		}

		if (at.indexOf('/') > 0) {
			String[] v = at.split("/");
			Vec3 point = Where.map(Double.parseDouble(v[0]), Double.parseDouble(v[1]), Double.parseDouble(v[2]), 0.0F).at();
			return actor.place.equals(Where.PLANET) ? point : null;
		}

		try {
			Where where = Where.of(at);
			return where.place().equals(actor.place) ? where.at().add(0.0, 1.4, 0.0) : null;
		} catch (RuntimeException e) {
			return null;
		}
	}

	// --- A step or two -----------------------------------------------------------------------------------------------

	private void move(VoyageSession s, Actor actor, Part part) {
		if (actor.pose != Actor.Pose.STAND) {
			return;
		}

		float to = yaw(actor, s.pos());
		double off = Math.hypot(s.pos().x - actor.x, s.pos().z - actor.z);
		this.turn = -this.turn;

		switch (part.act) {
			case "shift" -> this.go(ahead(actor.yaw + this.turn * 90.0F, 1.0), 0.16);
			case "stepback" -> this.go(ahead(to, -1.0), 0.4);
			case "retreat" -> this.go(ahead(to, -1.0), 0.9);
			case "closer" -> this.go(ahead(to, 1.0), Mth.clamp(off - 1.25, 0.0, 0.7));
			case "circle" -> this.go(ahead(to + this.turn * 75.0F, 1.0), 0.8);
			case "glide" -> this.go(ahead(to, 1.0), Mth.clamp(off - 1.4, 0.0, 0.5));
			default -> {
				Vec3 at = this.look;

				if (at != null) {
					double far = Math.hypot(at.x - actor.x, at.z - actor.z);
					this.go(new Vec3((at.x - actor.x) / Math.max(0.01, far), 0.0, (at.z - actor.z) / Math.max(0.01, far)), Mth.clamp(far - 0.8, 0.0, 1.2));
				}
			}
		}
	}

	private void go(Vec3 to, double far) {
		this.goX = to.x;
		this.goZ = to.z;
		this.left = far;
	}

	private void step(VoyageSession s, Actor actor) {
		double step = Math.min(STEP, this.left);
		this.left -= step;

		if (!stepped(s, actor, actor.x + this.goX * step, actor.z + this.goZ * step, this)) {
			this.left = 0.0;
		}
	}

	/** One tick of a step: on even ground, into nobody and nothing. */
	private static boolean stepped(VoyageSession s, Actor actor, double x, double z, @Nullable Show show) {
		Ways ways = s.ways(actor.place);
		double floor = ways.ground(x, actor.y, z, 0.3);

		if (Double.isNaN(floor) || Math.abs(floor - actor.y) > 0.13) {
			return false;
		}

		if (show != null) {
			double dx = x - actor.x;
			double dz = z - actor.z;
			double l = Math.max(1.0E-4, Math.hypot(dx, dz));

			for (int side = -1; side <= 1; side++) {
				// (Room for the shoulders, too.)
				double far = ways.ground(x + dx / l * 0.32 - dz / l * 0.28 * side, actor.y, z + dz / l * 0.32 + dx / l * 0.28 * side, 0.3);

				if (Double.isNaN(far) || Math.abs(far - actor.y) > 0.13) {
					return false;
				}
			}

			for (Actor other : s.actors()) {
				if (other != actor && !other.hidden && other.place.equals(actor.place) && Math.abs(other.y - actor.y) < 1.2 && Math.hypot(other.x - x, other.z - z) < 0.4 + Math.min(1.2, other.radius)
						&& Math.hypot(other.x - x, other.z - z) < Math.hypot(other.x - actor.x, other.z - actor.z)) {
					return false;
				}
			}

			if (Double.isNaN(show.homeX)) {
				show.homeX = actor.x;
				show.homeZ = actor.z;
			}
		}

		actor.driven = (float) Math.hypot(x - actor.x, z - actor.z);
		actor.x = x;
		actor.z = z;
		actor.y = floor;
		return true;
	}

	/** The conversation is over: back to one's place, if one has left it. */
	void end(VoyageSession s, Actor actor) {
		actor.show = null;

		if (!Double.isNaN(this.homeX)) {
			home(s, actor, this.homeX, this.homeZ, 60);
		}
	}

	private static void home(VoyageSession s, Actor actor, double x, double z, int more) {
		if (s.actor(actor.key) != actor || actor.walking() || actor.down() || actor.show != null || actor.pose != Actor.Pose.STAND) {
			return;
		}

		double far = Math.hypot(x - actor.x, z - actor.z);

		if (far > 1.6) {
			// (Something else has put them somewhere else.)
			return;
		}

		if (far < 0.02 || more <= 0) {
			actor.x = x;
			actor.z = z;
			return;
		}

		double step = Math.min(STEP, far);
		stepped(s, actor, actor.x + (x - actor.x) / far * step, actor.z + (z - actor.z) / far * step, null);
		s.after(1, () -> home(s, actor, x, z, more - 1));
	}
}
