package com.phiro.sabercraft.voyage.vehicle;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Ground;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: a race: a start row, a word about the course (whoever has never driven it is shown it and says when they are ready), a
 * countdown, gates in their order, rivals who drive as well as they can (and only a little better when they are behind), the ghost of
 * the player's best time. Whoever leaves the course is told and put back on it; from the menu of the race it can be begun anew or given up.
 */
public final class Race {
	/** How it ended: the player's place, the ticks it took, whether that is their best, whether they gave up. */
	public record Result(int place, int ticks, boolean best, boolean gaveUp) {
	}

	/**
	 * Someone to race against: their look, the paint of their speeder, how well they drive (1 = as well as the
	 * course can be driven; the difficulty takes something off), blocks beside the line where they like to drive.
	 */
	public record Rival(String who, String craft, double pace, double lane) {
		public Rival(String who, int paint, double pace) {
			this(who, "speeder:" + paint, pace, 0.0);
		}
	}

	/** What somebody makes of a race while it runs: words over the radio, tricks, a crowd. */
	public interface Show {
		/** Everybody stands on the start. */
		default void grid(VoyageSession s, Race race) {
		}

		default void go(VoyageSession s, Race race) {
		}

		/** Every tick from the start to the player's finish. */
		default void tick(VoyageSession s, Race race) {
		}

		/** The player went through a gate (counted over all rounds, 1 is the first after the start). */
		default void gate(VoyageSession s, Race race, int gate) {
		}

		/** The player and a rival changed places. */
		default void passed(VoyageSession s, Race race, int rival, boolean byPlayer) {
		}

		default void missed(VoyageSession s, Race race) {
		}

		/** A rival is home before the player. */
		default void home(VoyageSession s, Race race, int rival) {
		}

		default void end(VoyageSession s, Race race, Result result) {
		}

		/** The player opened the throttle before it was green (told once in a race). */
		default void early(VoyageSession s, Race race) {
		}

		/** The race is begun anew: whoever makes something of it that time. */
		default Show again() {
			return this;
		}
	}

	private static final int COUNTDOWN = 84;
	/** So much of the count is over at once when somebody has said that they are ready. */
	private static final int READY = 12;
	/** Every so many ticks a point of the ghost's way is kept. */
	private static final int GHOST = 4;
	private static final double GATE = 8.0;
	/** Whoever is further from the line than that is not on the course any more. */
	private static final double WIDE = 22.0;
	/** Ticks from the word that a gate was missed until the player is fetched back. */
	private static final int FETCH = 55;

	private final Course course;
	private final Consumer<Result> then;
	private final List<Rider> riders = new ArrayList<>();
	private final List<Rival> rivals;
	private final Show show;
	/** Who was ahead of the player a moment ago, and for how long the other way round. */
	private final boolean[] ahead;
	private final int[] turned;
	private final int[] homeAt;
	private final List<Integer> finishedAt = new ArrayList<>();
	private final List<int[]> track = new ArrayList<>();
	private final List<int[]> ghost;
	/** Whether the player is still being shown the course. */
	private boolean waits;
	/** Ticks since everybody stands on the start and it counts. */
	private int age;
	private int gate = 1;
	private int ticks;
	private double along;
	/** Since when the next gate has been missed, or the course been left; how far away it was a moment ago. */
	private int off;
	private double far;
	private int astray;
	/** Since when they have been going the wrong way round, and where they were a tick ago. */
	private int wrong;
	private Vec3 last = Vec3.ZERO;
	private int fetched;
	private boolean early;
	private boolean restart;
	private int over = -1;
	private int place = 1;
	private Result result = new Result(0, 0, false, true);

	public Race(VoyageSession s, Course course, List<Rival> rivals, Show show, Consumer<Result> then) {
		this(s, course, rivals, show, then, false);
	}

	private Race(VoyageSession s, Course course, List<Rival> rivals, Show show, Consumer<Result> then, boolean again) {
		this.waits = !again && !s.has("seen.race." + course.name);
		this.course = course;
		this.then = then;
		this.rivals = List.copyOf(rivals);
		this.show = show;
		this.ahead = new boolean[rivals.size()];
		this.turned = new int[rivals.size()];
		this.homeAt = new int[rivals.size()];
		int best = best(s, course);
		this.ghost = load(s);
		double[] lanes = {-3.2, 3.2, -4.6, 4.6};
		Course.Gate start = course.gates.getFirst();
		this.last = start.at();
		Vehicles.speeder(s, new Where(Where.PLANET, start.at().add(0.0, 0.6, 0.0), course.yaw(0.5)), true);
		hold(s, true);

		for (int i = 0; i < rivals.size(); i++) {
			Rival rival = rivals.get(i);
			Where where = new Where(Where.PLANET, start.at(), course.yaw(0.5));
			Actor craft = s.cast("race.craft." + i, rival.craft, where);
			Actor person = s.cast("race.rider." + i, rival.who, where);
			craft.attentive = false;
			craft.radius = 0.8F;
			craft.height = 1.2F;
			craft.quest = "";
			person.quest = "";
			person.talks = false;
			String name = rival.who.contains(":") ? rival.who.substring(0, rival.who.indexOf(':')) : rival.who;
			person.name = com.phiro.sabercraft.voyage.Script.has("who." + name) ? "who." + name : "";
			Rider rider = new Rider(course, craft, person, 0.5 + (i % 2) * 0.6, lanes[i % 4]);
			rider.racer = true;
			rider.place(s);
			this.riders.add(rider);
		}

		CompoundTag tag = new CompoundTag();
		tag.putString("what", "race");
		ListTag gates = new ListTag();

		for (Course.Gate g : course.gates) {
			CompoundTag one = new CompoundTag();
			VoyageSession.put(one, g.at());
			one.putFloat("yaw", g.yaw());
			gates.add(one);
		}

		tag.put("gates", gates);
		tag.putInt("of", rivals.size() + 1);
		tag.putInt("laps", course.laps);
		tag.putInt("best", best);
		tag.putString("name", course.name);
		tag.putBoolean("intro", this.waits);

		if (!this.ghost.isEmpty()) {
			int[] flat = new int[this.ghost.size() * 4];

			for (int i = 0; i < flat.length; i++) {
				flat[i] = this.ghost.get(i / 4)[i % 4];
			}

			tag.putIntArray("ghost", flat);
		}

		s.cue("ride.game", tag);
		show.grid(s, this);
	}

	/** The same race from the start again. */
	public Race again(VoyageSession s) {
		return new Race(s, this.course, this.rivals, this.show.again(), this.then, true);
	}

	/** The player's best time on a course, 0: none yet. One from before the course ran where it runs now does not count any more. */
	public static int best(VoyageSession s, Course course) {
		String line = "race." + course.name + ".line";
		int hash = 17;

		for (Course.Gate gate : course.gates) {
			hash = hash * 31 + (int) Math.round(gate.at().x * 2.0);
			hash = hash * 31 + (int) Math.round(gate.at().z * 2.0);
		}

		hash = hash & 0xFFFFFF | 1;

		if (s.count(line) != hash) {
			s.count(line, hash);
			s.count("race." + course.name + ".best", 0);

			try {
				Files.deleteIfExists(file(s, course));
			} catch (IOException e) {
				SaberCraft.LOGGER.warn("Voyage: could not remove the old ghost of {}", course.name, e);
			}
		}

		return s.count("race." + course.name + ".best");
	}

	/** How much better or worse rivals drive than they are, by the difficulty. */
	private static double skill(VoyageSession s) {
		return switch (s.difficulty()) {
			case EASY -> 0.72;
			case NORMAL -> 0.85;
			case HARD -> 0.97;
		};
	}

	/** How much slower somebody drives who is far ahead of the player (looks round, enjoys it), by the difficulty. */
	private static double ease(VoyageSession s) {
		return switch (s.difficulty()) {
			case EASY -> 0.30;
			case NORMAL -> 0.24;
			case HARD -> 0.08;
		};
	}

	private static void hold(VoyageSession s, boolean on) {
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "hold");
		tag.putBoolean("hold", on);
		s.cue("ride", tag);
	}

	/** Returns whether it goes on. */
	public boolean tick(VoyageSession s) {
		if (this.waits) {
			return true;
		}

		this.age++;

		if (this.age == 24 || this.age == 44 || this.age == 64) {
			this.word(s, "count", 3 - (this.age - 24) / 20);
			s.sound("voyage.race_count", null, 0.8F, 1.0F);
		}

		if (this.age < COUNTDOWN) {
			return true;
		}

		if (this.age == COUNTDOWN) {
			hold(s, false);
			this.word(s, "count", 0);
			s.sound("voyage.race_go", null, 0.9F, 1.0F);
			s.music("voyage_race");
			this.show.go(s, this);
		}

		Vec3 player = s.pos();

		if (this.over < 0) {
			this.ticks++;
			this.drive(s, player);
			this.show.tick(s, this);
		}

		// (Nobody is further than the gate they still have to go through.)
		this.along = Math.min(Math.max(this.along, this.course.follow(player, this.along)), Math.max(this.along, this.course.gateAt[Math.min(this.gate, this.course.gates.size() - 1)]));

		for (int i = 0; i < this.riders.size(); i++) {
			Rider rider = this.riders.get(i);
			// (Who is far behind tries a little harder, who is far ahead a little less.)
			double lead = this.course.metres(rider.along - this.along);
			rider.pace = this.rivals.get(i).pace * skill(s) - Math.clamp(lead / 100.0, -1.0, 1.0) * (lead > 0.0 ? ease(s) : 0.05);
			rider.lane += (this.rivals.get(i).lane - rider.lane) * (rider.along > 12.0 ? 0.03 : 0.0);
			rider.tick(s, this.riders, player);

			if (rider.finished && !this.finishedAt.contains(i)) {
				this.finishedAt.add(i);
				this.homeAt[i] = this.age - COUNTDOWN;

				if (this.over < 0) {
					this.show.home(s, this, i);
				}
			}
		}

		int place = 1;

		for (int i = 0; i < this.riders.size(); i++) {
			if (this.finishedAt.contains(i) && this.over < 0 || this.riders.get(i).along > this.along) {
				place++;
			}
		}

		if (this.over < 0) {
			this.place = place;
			this.passing(s);

			if (this.age % 5 == 0) {
				this.word(s, "state", 0);
			}
		} else if (this.age > this.over) {
			return false;
		}

		return true;
	}

	/** Who went past whom: only once it has stayed so for half a second. */
	private void passing(VoyageSession s) {
		for (int i = 0; i < this.riders.size(); i++) {
			boolean ahead = this.finishedAt.contains(i) || this.riders.get(i).along > this.along;

			if (this.ticks < 40) {
				this.ahead[i] = ahead;
				continue;
			}

			this.turned[i] = ahead == this.ahead[i] ? 0 : this.turned[i] + 1;

			if (this.turned[i] > 10) {
				this.turned[i] = 0;
				this.ahead[i] = ahead;
				this.show.passed(s, this, i, !ahead);
			}
		}
	}

	private void drive(VoyageSession s, Vec3 player) {
		if (this.ticks % GHOST == 0 && this.track.size() < 1500) {
			this.track.add(new int[] {(int) (player.x * 10.0), (int) (player.y * 10.0), (int) (player.z * 10.0), (int) s.player().getYRot()});
		}

		Course.Gate next = this.course.gates.get(this.gate);
		Vec3 d = player.subtract(next.at());
		double a = Math.toRadians(next.yaw());
		double past = -d.x * Math.sin(a) + d.z * Math.cos(a);
		double side = Math.abs(d.x * Math.cos(a) + d.z * Math.sin(a));

		if (past > -0.5 && past < 7.0 && side < GATE && Math.abs(d.y) < 9.0) {
			this.gate++;
			this.off = 0;
			s.sound("voyage.race_gate", null, 0.7F, 1.0F + 0.02F * this.gate);
			this.word(s, "gate", this.gate);

			if (this.gate >= this.course.gates.size()) {
				this.end(s, false);
			} else {
				this.show.gate(s, this, this.gate - 1);
			}

			return;
		}

		if (this.fetched > 0) {
			// (Just put back: they have to get going first.)
			this.fetched--;
			this.last = player;
			return;
		}

		// Past it on the wrong side, or far away: a word, then they are fetched back.
		// (Once it has been missed only turning round counts: whoever races on is fetched back, however fast.)
		double far = d.horizontalDistance();
		boolean returns = far < this.far - 0.05 && far < 80.0;
		boolean lost = past > 5.0 && past < 60.0 && side < 60.0 || far > 170.0 || this.off >= 10;
		this.off = !lost ? 0 : returns && this.off >= 10 ? this.off : this.off + 1;
		this.far = far;

		if (this.off == 10) {
			this.word(s, "missed", 0);
			this.show.missed(s, this);
		}

		// Off the course altogether, or fallen down somewhere beside it.
		Vec3 line = this.course.at(this.along);
		double beside = Math.hypot(player.x - line.x, player.z - line.z);
		boolean down = player.y < Ground.at(line.x, line.z) - 6.0 && beside > 9.0;
		this.astray = beside > WIDE || down ? this.astray + 1 : 0;

		if (this.astray == 12 && this.off < 10) {
			this.word(s, "astray", 0);
		}

		// The wrong way round.
		Vec3 way = player.subtract(this.last).multiply(1.0, 0.0, 1.0);
		this.last = player;
		double a2 = Math.toRadians(this.course.yaw(this.along));
		double with = -way.x * Math.sin(a2) + way.z * Math.cos(a2);
		boolean turned = this.off < 10 && way.length() > 0.2 && with < -0.4 * way.length();
		this.wrong = turned ? this.wrong + 1 : way.length() > 0.2 ? 0 : this.wrong;

		if (this.wrong >= 22 && this.wrong % 20 == 2) {
			this.word(s, "wrong", 0);
		}

		if (this.off > 10 + FETCH || this.astray > 12 + FETCH || this.wrong > 110) {
			this.back(s);
		}
	}

	/** Back onto the course, a little before the gate that comes next, already rolling. */
	private void back(VoyageSession s) {
		double to = Math.max(this.course.gateAt[this.gate - 1], this.course.gateAt[this.gate] - 11.0);
		this.off = 0;
		this.astray = 0;
		this.wrong = 0;
		this.fetched = 34;
		this.word(s, "back", 0);
		s.fade(4, 5, 9, "");
		s.after(5, () -> {
			if (this.over >= 0) {
				return;
			}

			Vec3 at = this.course.at(to);
			float yaw = this.course.yaw(to + 0.5);
			Vehicles.speeder(s, new Where(Where.PLANET, new Vec3(at.x, Ground.at(at.x, at.z) + 0.7, at.z), yaw), true);
			double a = Math.toRadians(yaw);
			Vehicles.drag(s, new Vec3(-Math.sin(a) * 0.45, 0.0, Math.cos(a) * 0.45), 0.0);
			this.along = to;
			this.last = at;
		});
	}

	private void end(VoyageSession s, boolean gaveUp) {
		int place = 1 + this.finishedAt.size();
		String count = "race." + this.course.name + ".best";
		int before = s.count(count);
		boolean best = !gaveUp && (before == 0 || this.ticks < before);
		this.place = place;
		this.result = new Result(gaveUp ? this.riders.size() + 1 : place, this.ticks, best, gaveUp);
		this.over = this.age + (gaveUp ? 1 : 70);

		if (best) {
			s.count(count, this.ticks);
			this.save(s);
		}

		CompoundTag tag = new CompoundTag();
		tag.putString("what", "finish");
		tag.putInt("place", this.result.place());
		tag.putInt("ticks", this.ticks);
		tag.putBoolean("best", best);
		s.cue("ride.game", tag);
		s.sound(place == 1 && !gaveUp ? "voyage.race_won" : "voyage.race_done", null, 0.9F, 1.0F);
		this.show.end(s, this, this.result);
	}

	private void word(VoyageSession s, String what, int value) {
		CompoundTag tag = new CompoundTag();
		tag.putString("what", what);
		tag.putInt("value", value);
		tag.putInt("gate", this.gate);
		tag.putInt("place", this.place);
		tag.putInt("ticks", this.ticks);
		s.cue("ride.game", tag);
	}

	public boolean action(VoyageSession s, String action) {
		switch (action) {
			case "ride.ready" -> {
				if (this.waits) {
					this.waits = false;
					this.age = READY;
					s.set("seen.race." + this.course.name);
				}
			}
			case "ride.early" -> {
				if (!this.waits && this.age < COUNTDOWN && !this.early) {
					this.early = true;
					this.show.early(s, this);
				}
			}
			case "ride.back" -> {
				if (this.over < 0 && this.age > COUNTDOWN && this.fetched == 0) {
					this.back(s);
				}
			}
			case "ride.again" -> this.restart = this.over < 0;
			case "ride.giveup" -> {
				if (this.over < 0) {
					this.waits = false;
					this.end(s, true);
				}
			}
			default -> {
				return false;
			}
		}

		return true;
	}

	/** Whether the player wants to begin anew. */
	public boolean restarts() {
		return this.restart;
	}

	/** Clears it away. */
	public void stop(VoyageSession s) {
		for (Rider rider : this.riders) {
			s.remove(rider.craft);

			if (rider.person != null) {
				s.remove(rider.person);
			}
		}

		CompoundTag tag = new CompoundTag();
		tag.putString("what", "clear");
		s.cue("ride.game", tag);
		hold(s, false);
		Vehicles.lock(s, false);
		s.music("");
	}

	public void tell(VoyageSession s) {
		SaberCraft.LOGGER.debug("Voyage: {}", this.tell());
		this.then.accept(this.result);
	}

	public List<Rival> rivals() {
		return this.rivals;
	}

	public Course course() {
		return this.course;
	}

	public Rider rider(int rival) {
		return this.riders.get(rival);
	}

	/** How far the player is along the course (points of its line), and the ticks since the start. */
	public double along() {
		return this.along;
	}

	public int ticks() {
		return this.ticks;
	}

	public int place() {
		return this.place;
	}

	/** For the tests: how it stands. */
	public String tell() {
		StringBuilder text = new StringBuilder(this.course.name + " tick " + this.ticks + " gate " + this.gate + " place " + this.place + " at " + (int) this.along + "/" + this.course.length());

		for (int i = 0; i < this.riders.size(); i++) {
			text.append(", ").append(this.rivals.get(i).who).append(' ').append((int) this.riders.get(i).along).append(this.homeAt[i] > 0 ? " home at " + this.homeAt[i] : "").append(' ').append(this.riders.get(i).tell());
		}

		return text.toString();
	}

	/** Blocks a rival is ahead of the player (behind: negative). */
	public double lead(int rival) {
		return this.course.metres(this.riders.get(rival).along - this.along);
	}

	// --- The ghost ------------------------------------------------------------------------------------

	private static Path file(VoyageSession s, Course course) {
		return s.server.getWorldPath(LevelResource.ROOT).resolve("sabercraft").resolve("story").resolve(s.player + ".ghost." + course.name.replaceAll("[^a-z0-9_]", "_"));
	}

	private Path file(VoyageSession s) {
		return file(s, this.course);
	}

	private void save(VoyageSession s) {
		ByteBuffer out = ByteBuffer.allocate(this.track.size() * 8);
		this.track.forEach(p -> out.putShort((short) p[0]).putShort((short) p[1]).putShort((short) p[2]).putShort((short) p[3]));

		try {
			Files.createDirectories(this.file(s).getParent());
			Files.write(this.file(s), out.array());
		} catch (IOException e) {
			SaberCraft.LOGGER.warn("Voyage: could not keep the ghost of {}", this.course.name, e);
		}
	}

	private List<int[]> load(VoyageSession s) {
		List<int[]> list = new ArrayList<>();

		try {
			if (Files.exists(this.file(s))) {
				ByteBuffer in = ByteBuffer.wrap(Files.readAllBytes(this.file(s)));

				while (in.remaining() >= 8) {
					list.add(new int[] {in.getShort(), in.getShort(), in.getShort(), in.getShort()});
				}
			}
		} catch (IOException e) {
			SaberCraft.LOGGER.warn("Voyage: could not read the ghost of {}", this.course.name, e);
		}

		return list;
	}
}
