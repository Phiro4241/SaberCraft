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
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: a race: a start row, a countdown, gates in their order, rivals who drive as well as they can
 * (and only a little better when they are behind), the ghost of the player's best time.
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
	}

	private static final int COUNTDOWN = 84;
	/** Every so many ticks a point of the ghost's way is kept. */
	private static final int GHOST = 4;
	private static final double GATE = 6.5;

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
	private int age;
	private int gate = 1;
	private int ticks;
	private double along;
	private int off;
	private double far;
	private int over = -1;
	private int place = 1;
	private Result result = new Result(0, 0, false, true);

	public Race(VoyageSession s, Course course, List<Rival> rivals, Show show, Consumer<Result> then) {
		this.course = course;
		this.then = then;
		this.rivals = List.copyOf(rivals);
		this.show = show;
		this.ahead = new boolean[rivals.size()];
		this.turned = new int[rivals.size()];
		this.homeAt = new int[rivals.size()];
		this.ghost = load(s);
		double[] lanes = {-3.2, 3.2, -6.0, 6.0};
		Course.Gate start = course.gates.getFirst();
		Vehicles.speeder(s, new Where(Where.PLANET, start.at().add(0.0, 0.6, 0.0), course.yaw(0.5)), true);
		hold(s, true);

		for (int i = 0; i < rivals.size(); i++) {
			Rival rival = rivals.get(i);
			Where where = new Where(Where.PLANET, start.at(), course.yaw(0.5));
			Actor craft = s.cast("race.craft." + i, rival.craft, where);
			Actor person = s.cast("race.rider." + i, rival.who, where);
			craft.attentive = false;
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
		tag.putInt("best", s.count("race." + course.name + ".best"));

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
			case EASY -> 0.14;
			case NORMAL -> 0.10;
			case HARD -> 0.05;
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

		// Past it on the wrong side, or far away: a word, then back to the last gate.
		// (Once it has been missed only turning round counts: whoever races on is fetched back, however fast.)
		double far = d.horizontalDistance();
		boolean returns = far < this.far - 0.05 && far < 80.0;
		boolean lost = past > 9.0 && past < 60.0 && side < 60.0 || far > 170.0 || this.off >= 20;
		this.off = !lost ? 0 : returns && this.off >= 20 ? this.off : this.off + 1;
		this.far = far;

		if (this.off == 20) {
			this.word(s, "missed", 0);
			this.show.missed(s, this);
		}

		if (this.off > 100) {
			this.off = 0;
			this.back(s);
		}
	}

	/** Back to the last gate, with a little speed. */
	private void back(VoyageSession s) {
		Course.Gate last = this.course.gates.get(this.gate - 1);
		s.fade(4, 4, 8, "");
		s.after(5, () -> {
			Vehicles.speeder(s, new Where(Where.PLANET, last.at().add(0.0, 0.7, 0.0), last.yaw()), true);
			this.along = this.course.gateAt[this.gate - 1];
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
		if (action.equals("ride.back") && this.over < 0 && this.age > COUNTDOWN) {
			this.back(s);
			return true;
		}

		if (action.equals("ride.giveup") && this.over < 0) {
			this.end(s, true);
			return true;
		}

		return false;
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
			text.append(", ").append(this.rivals.get(i).who).append(' ').append((int) this.riders.get(i).along).append(this.homeAt[i] > 0 ? " home at " + this.homeAt[i] : "");
		}

		return text.toString();
	}

	/** Blocks a rival is ahead of the player (behind: negative). */
	public double lead(int rival) {
		return this.course.metres(this.riders.get(rival).along - this.along);
	}

	// --- The ghost ------------------------------------------------------------------------------------

	private Path file(VoyageSession s) {
		return s.server.getWorldPath(LevelResource.ROOT).resolve("sabercraft").resolve("story").resolve(s.player + ".ghost." + this.course.name.replaceAll("[^a-z0-9_]", "_"));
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
