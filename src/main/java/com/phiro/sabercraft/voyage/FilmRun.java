package com.phiro.sabercraft.voyage;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Phase 34: a film going on, on the server: it begins when the client says that the world round it
 * is there, lets everything happen at its tick, and at its end (or when it is skipped) leaves
 * everything as the film leaves it.
 */
final class FilmRun {
	/** How long the client's word is waited for at most (ticks), and how long the way into black takes. */
	private static final int WAIT = 300;
	private static final int DIP = 9;

	private final VoyageSession session;
	final Film film;
	private final String quest;
	private final @Nullable Runnable then;
	private int age = -1;
	private int waited;
	private int event;
	private boolean over;
	private boolean placed;
	private @Nullable Where stand;
	private Vec3 paceFrom = Vec3.ZERO;
	private @Nullable Vec3 paceTo;
	private int paceSince;
	private int paceTicks = 1;
	boolean skipping;
	private int lookedAt = -1;
	private @Nullable Vec3 camera;
	private final Point.Stage stage = new Point.Stage() {
		@Override
		public Vec3 feet(String key) {
			Actor actor = key.isEmpty() ? null : FilmRun.this.session.actor(key);
			return actor == null ? FilmRun.this.session.pos() : actor.pos();
		}

		@Override
		public float yaw(String key) {
			Actor actor = key.isEmpty() ? null : FilmRun.this.session.actor(key);
			return actor == null ? FilmRun.this.session.player().getYRot() : actor.yaw;
		}
	};

	FilmRun(VoyageSession session, Film film, String quest, @Nullable Runnable then) {
		this.session = session;
		this.film = film;
		this.quest = quest;
		this.then = then;
	}

	/** How far it is (ticks; below 0: it has not begun yet). */
	int age() {
		return this.age;
	}

	/** Where the camera is now (null before the first picture, and where it is the player's own eyes). */
	@Nullable Vec3 camera() {
		if (this.age < 0) {
			return null;
		}

		if (this.lookedAt != this.age) {
			this.lookedAt = this.age;
			this.camera = null;

			for (Film.Shot shot : this.film.shots()) {
				if (this.age >= shot.from && this.age < shot.to && !shot.eyes && !shot.black) {
					double t = (this.age - shot.from) / (double) (shot.to - shot.from);
					this.camera = shot.camera.in(this.stage).lerp(shot.cameraEnd.in(this.stage), t);
				}
			}
		}

		return this.camera;
	}

	void begin() {
		ServerPlayer player = this.session.player();
		player.stopUsingItem();
		player.setDeltaMovement(Vec3.ZERO);
		player.setInvulnerable(true);
		CompoundTag tag = new CompoundTag();
		tag.putString("id", this.film.id);
		tag.putInt("dip", DIP);
		tag.putBoolean("skips", this.skips());
		this.session.cue("film", tag);
		this.session.dirty = true;
	}

	/** Whether one press skips it: a few ask once more until they have been seen. */
	boolean skips() {
		return this.film.skips || this.session.has("film." + this.film.id);
	}

	private void place() {
		this.placed = true;
		Where at = this.film.stand(this.session);

		if (at != null) {
			this.session.tp(at);
		}

		if (this.film.sheathed) {
			Kit.hands(this.session, false);
		}

		this.stand = this.here();
	}

	/** Behind a cut of the camera the player stands somewhere else: from there on that is their place in the picture. */
	void stand(Where at) {
		this.session.tp(at);
		this.stand = this.here();
	}

	/** Within the picture the player takes a step or two on their own feet: to there (as the map has it), in so many ticks. */
	void pace(Vec3 to, int ticks) {
		if (this.stand == null || this.age < 0) {
			return;
		}

		this.paceFrom = this.stand.at();
		this.paceTo = to;
		this.paceSince = this.age;
		this.paceTicks = Math.max(1, ticks);
		Vec3 there = this.session.world(to);
		CompoundTag tag = new CompoundTag();
		tag.putDouble("x", there.x);
		tag.putDouble("z", there.z);
		tag.putInt("ticks", this.paceTicks);
		this.session.cue("film.pace", tag);
	}

	/** Where the player has to be now while that goes on, and how far off they may be. */
	private double paces() {
		if (this.paceTo == null || this.stand == null) {
			return 0.04;
		}

		double t = Math.min(1.0, (this.age - this.paceSince) / (double) this.paceTicks);
		this.stand = new Where(this.stand.place(), this.paceFrom.lerp(this.paceTo, t), this.stand.yaw());

		if (this.age > this.paceSince + this.paceTicks + 8) {
			this.paceTo = null;
			this.stand = this.here();
			return 0.04;
		}

		// (The client walks them, so that the legs move; it is a moment behind or ahead.)
		return 1.4;
	}

	private Where here() {
		return new Where(this.session.place(), this.session.pos(), this.session.player().getYRot());
	}

	/** The client has the world round the player and the black before the first picture. */
	void ready(String id) {
		if (id.equals(this.film.id) && this.placed && this.age < 0) {
			this.age = 0;
			this.start();
		}
	}

	private void start() {
		CompoundTag tag = new CompoundTag();
		tag.putString("id", this.film.id);
		this.session.cue("film.go", tag);
	}

	void tick() {
		ServerPlayer player = this.session.player();

		if (this.age < 0) {
			this.waited++;

			if (this.waited == DIP) {
				this.place();
				CompoundTag tag = new CompoundTag();
				tag.putString("id", this.film.id);
				this.session.cue("film.placed", tag);
			}

			if (this.waited > WAIT) {
				this.age = 0;
				this.start();
			}

			return;
		}

		double off = this.paces();

		if (this.stand != null && this.film.stand(this.session) != null) {
			if (!this.session.on(this.stand.place())) {
				// (Something else that goes on has taken the player to another place: the picture is still here.)
				this.session.tp(this.stand);
			} else if (this.session.pos().distanceToSqr(this.stand.at()) > off) {
				// Pushed or fallen: back to the place in the picture.
				Vec3 at = this.session.world(this.stand.at());
				player.teleportTo(at.x, at.y, at.z);
			}
		}

		player.setDeltaMovement(Vec3.ZERO);

		while (this.event < this.film.events().size() && this.film.events().get(this.event).at() <= this.age) {
			Film.Event now = this.film.events().get(this.event++);
			this.session.asQuest(this.quest, () -> now.then().accept(this.session));

			if (this.over) {
				return;
			}
		}

		this.cut();
		this.age++;

		if (this.age >= this.film.length()) {
			this.finish();
		}
	}

	/** A new picture begins, and everybody is where they belong in it: the client turns to it with this word, not before. */
	private void cut() {
		for (int i = 1; i < this.film.shots().size(); i++) {
			if (this.film.shots().get(i).from == this.age) {
				CompoundTag tag = new CompoundTag();
				tag.putString("id", this.film.id);
				tag.putInt("shot", i);
				this.session.cue("film.cut", tag);
			}
		}
	}

	/** The player skips it: everything that would still have happened, at once. */
	void skip() {
		if (this.over) {
			return;
		}

		this.skipping = true;
		this.session.atOnce();

		if (!this.placed) {
			this.place();
		}

		while (this.event < this.film.events().size()) {
			Film.Event now = this.film.events().get(this.event++);
			this.session.asQuest(this.quest, () -> now.then().accept(this.session));
		}

		// Whoever is still on their way is there.
		for (Actor actor : java.util.List.copyOf(this.session.actors())) {
			actor.endRide();
			Vec3 goal = actor.goal();

			if (goal != null && actor.quest.equals(this.quest)) {
				actor.arriveNow();
			}
		}

		this.finish();
	}

	private void finish() {
		this.over = true;

		if (!this.film.skips) {
			this.session.set("film." + this.film.id);
		}

		Where end = this.film.end(this.session);

		// (Somewhere else: it stays black until those who live there are there.)
		boolean far = end != null && (!end.place().equals(this.session.place()) || end.at().distanceTo(this.session.pos()) > 20.0);

		if (end != null) {
			this.session.put(end);
		}

		this.close();

		if (far) {
			this.session.fade(0, 9, 10, "");
		}

		if (this.then != null) {
			this.then.run();

			if (far && this.session.film != null) {
				// (Straight into the next one, which comes out of black by itself.)
				this.session.fade(0, 0, 1, "");
			}
		}
	}

	/** Broken off (the player is put back, or leaves): nothing follows from it. */
	void abort() {
		if (!this.over) {
			this.over = true;
			this.close();
		}
	}

	private void close() {
		this.session.player().setInvulnerable(false);

		if (this.session.film == this) {
			this.session.film = null;
			this.session.tideAfterFilm();
		}

		CompoundTag tag = new CompoundTag();
		tag.putString("id", this.film.id);
		this.session.cue("film.end", tag);
		this.session.dirty = true;
	}
}
