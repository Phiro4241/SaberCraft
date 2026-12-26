package com.phiro.sabercraft.voyage.vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: after someone who flees on a speeder: along a course, they always a little ahead. They throw
 * crates behind them, geysers burst beside the way, what one passes closely gives a push. Too far
 * behind for too long: they are gone.
 *
 * <p>Tuned with a few words before it begins to matter: {@code chase.throwing(90).geysers("flats.geyser").limit(120)}.
 */
public final class Chase {
	private final Course course;
	private final Runnable then;
	private final Rider rider;
	private final Actor actor;
	/** Whose it is: what happens on the way happens in that quest. */
	private final String quest;
	private final List<Crate> crates = new ArrayList<>();
	private final List<Geyser> geysers = new ArrayList<>();
	private final List<At> marks = new ArrayList<>();
	private double along;
	private double gap;
	private int age;
	private int far;
	private int throwing = 95;
	private int nextThrow = 160;
	private double limit = 120.0;
	private double lead = 26.0;
	private boolean done;

	private static final class Crate {
		final Actor actor;
		Vec3 v;
		int age;
		boolean passed;

		Crate(Actor actor, Vec3 v) {
			this.actor = actor;
			this.v = v;
		}
	}

	private static final class Geyser {
		final Vec3 at;
		int wait;
		int burst = -1;

		Geyser(Vec3 at) {
			this.at = at;
		}
	}

	private record At(double along, Consumer<VoyageSession> then) {
	}

	public Chase(VoyageSession s, Actor actor, Course course, Runnable then) {
		this.course = course;
		this.then = then;
		this.actor = actor;
		this.quest = s.current();
		Where start = new Where(Where.PLANET, course.at(0.0).add(0.0, 0.7, 0.0), course.yaw(0.5));

		if (!Vehicles.riding(s) || s.pos().distanceTo(start.at()) > 30.0) {
			Vehicles.speeder(s, start, true);
		} else {
			Vehicles.lock(s, true);
		}

		Actor craft = s.cast("chase.craft", "speeder:7", start);
		craft.attentive = false;
		craft.quest = "";
		this.rider = new Rider(course, craft, actor, Math.min(course.length() * 0.5, this.lead / 2.0), 0.0);
		this.rider.place(s);
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "chase");
		s.cue("ride.game", tag);
		s.music("voyage_chase");
	}

	/** They throw something every so many ticks (0: never). */
	public Chase throwing(int ticks) {
		this.throwing = ticks;
		this.nextThrow = 60 + ticks;
		return this;
	}

	/** How far ahead they try to stay, and how far behind one may fall (blocks). */
	public Chase limit(double lead, double limit) {
		this.lead = lead;
		this.limit = limit;
		return this;
	}

	/** Geysers that burst as one comes near: marks {@code prefix.1..n}. */
	public Chase geysers(String prefix) {
		for (int i = 1; Where.known(prefix + "." + i); i++) {
			this.geysers.add(new Geyser(Where.of(prefix + "." + i).at()));
		}

		return this;
	}

	public Chase geyser(Vec3 at) {
		this.geysers.add(new Geyser(at));
		return this;
	}

	/** Something that happens when the player has come that share of the way (0..1): a word, a herd. */
	public Chase when(double share, Consumer<VoyageSession> then) {
		this.marks.add(new At(share * this.course.length(), then));
		return this;
	}

	/** Blocks between the two. */
	public double gap() {
		return this.gap;
	}

	public Rider rider() {
		return this.rider;
	}

	/** Returns whether it goes on. */
	public boolean tick(VoyageSession s) {
		this.age++;
		Vec3 player = s.pos();
		this.along = this.course.follow(player, this.along);
		this.gap = this.course.metres(this.rider.along - this.along);

		// They drive so that it stays close: faster when one is near, slower when one falls back.
		double want = this.lead;
		this.rider.pace = Math.clamp(1.0 + (want - this.gap) / 55.0, 0.62, 1.42);
		this.rider.lane = Math.sin(this.age * 0.021) * 3.0;
		this.rider.tick(s, List.of(this.rider), null);

		this.throwThings(s, player);
		this.burst(s, player);

		while (!this.marks.isEmpty() && this.marks.stream().anyMatch(m -> m.along <= this.along)) {
			At first = this.marks.stream().filter(m -> m.along <= this.along).findFirst().orElseThrow();
			this.marks.remove(first);
			s.asQuest(this.quest, () -> first.then.accept(s));
		}

		if (this.age % 4 == 0) {
			CompoundTag tag = new CompoundTag();
			tag.putString("what", "gap");
			tag.putFloat("gap", (float) this.gap);
			tag.putFloat("limit", (float) this.limit);
			tag.putFloat("share", (float) (this.along / this.course.length()));
			s.cue("ride.game", tag);
		}

		// Off the way or far behind: a warning, then lost.
		double beside = this.course.at(this.along).subtract(player).horizontalDistance();
		boolean lost = this.gap > this.limit || beside > 70.0;
		this.far = lost ? this.far + 1 : Math.max(0, this.far - 2);

		if (this.far == 15) {
			s.hint("hint.chase.far");
		}

		if (this.far > 130) {
			s.fail("fail.lost");
			return true;
		}

		if (this.rider.finished && this.along > this.course.length() - 14.0) {
			this.done = true;
			return false;
		}

		return true;
	}

	private void throwThings(VoyageSession s, Vec3 player) {
		if (this.throwing > 0 && this.age > this.nextThrow && this.gap > 9.0 && this.gap < 60.0 && !this.rider.finished) {
			this.nextThrow = this.age + this.throwing + s.random.nextInt(40);
			Vec3 from = this.rider.pos(s).add(0.0, 0.9, 0.0);
			Actor crate = new Actor("chase.crate." + this.age, "crate:" + s.random.nextInt(3), new Where(Where.PLANET, from, s.random.nextInt(360)));
			crate.attentive = false;
			crate.scale = 0.9F;
			s.add(crate);
			// Aimed at where the player will be, not quite.
			Vec3 back = player.subtract(from).multiply(1.0, 0.0, 1.0).normalize();
			this.crates.add(new Crate(crate, back.scale(0.18).add((s.random.nextDouble() - 0.5) * 0.12, 0.30, (s.random.nextDouble() - 0.5) * 0.12)));
			this.actor.act("throw");
			s.sound("voyage.speeder_throw", from, 0.8F, 1.0F);
		}

		OsmaraMap map = OsmaraMap.get();

		for (Crate c : List.copyOf(this.crates)) {
			c.age++;
			Actor a = c.actor;
			double floor = map.surface((int) Math.floor(a.x), (int) Math.floor(a.z)) + 1.0;
			c.v = c.v.add(0.0, -0.035, 0.0);
			a.x += c.v.x;
			a.y += c.v.y;
			a.z += c.v.z;

			if (a.y < floor) {
				a.y = floor;
				c.v = new Vec3(c.v.x * 0.55, Math.abs(c.v.y) > 0.12 ? Math.abs(c.v.y) * 0.4 : 0.0, c.v.z * 0.55);

				if (c.age < 40) {
					s.effect("dust", a.pos(), 0.7);
				}
			}

			a.pitch += (float) (c.v.length() * 40.0);
			a.moved = 0.0F;
			double near = a.pos().add(0.0, 0.5, 0.0).distanceTo(player.add(0.0, 0.6, 0.0));

			if (near < 1.75) {
				s.effect("debris", a.pos().add(0.0, 0.5, 0.0), 1.2);
				s.effect("sparks", a.pos().add(0.0, 0.7, 0.0), 1.0);
				s.sound("voyage.speeder_crash", a.pos(), 0.9F, 1.1F);
				s.shake(1.1, 12);
				Vehicles.push(s, new Vec3((s.random.nextDouble() - 0.5) * 0.3, 0.12, (s.random.nextDouble() - 0.5) * 0.3), 0.48);
				s.remove(a);
				this.crates.remove(c);
			} else {
				if (near < 3.4 && !c.passed) {
					c.passed = true;
					this.close(s);
				}

				if (c.age > 260) {
					s.remove(a);
					this.crates.remove(c);
				}
			}
		}
	}

	/** Closely past something: a small push for the bold. */
	private void close(VoyageSession s) {
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "close");
		s.cue("ride.game", tag);
	}

	private void burst(VoyageSession s, Vec3 player) {
		for (Geyser g : this.geysers) {
			double near = g.at.subtract(player).horizontalDistance();

			if (g.burst < 0) {
				if (g.wait > 0) {
					g.wait--;
				} else if (near < 30.0) {
					g.burst = 0;
				}

				continue;
			}

			g.burst++;

			if (g.burst < 16) {
				if (g.burst % 5 == 1) {
					s.effect("steam", g.at, 0.7);
				}
			} else if (g.burst == 16) {
				s.sound("voyage.geyser", g.at, 1.6F, 1.0F);
				s.effect("saltburst", g.at, 2.4);
				s.shake(0.4, 10);
			} else if (g.burst < 42) {
				if (g.burst % 3 == 0) {
					s.effect("spray", g.at.add(0.0, 0.4, 0.0), 2.6);
				}

				if (near < 2.6 && player.y - g.at.y < 6.0) {
					Vehicles.push(s, new Vec3(0.0, 0.75, 0.0), 0.75);
					g.burst = 42;
				} else if (near < 6.0 && g.burst % 12 == 0) {
					this.close(s);
				}
			} else if (g.burst > 60) {
				g.burst = -1;
				g.wait = 160;
			}
		}
	}

	public boolean action(VoyageSession s, String action) {
		return false;
	}

	/** Clears it away; the one who fled stays where they are. */
	public void stop(VoyageSession s) {
		s.remove(this.rider.craft);

		for (Crate c : this.crates) {
			s.remove(c.actor);
		}

		this.crates.clear();
		this.actor.pose = Actor.Pose.STAND;
		this.actor.pitch = 0.0F;
		this.actor.roll = 0.0F;
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "clear");
		s.cue("ride.game", tag);
		Vehicles.lock(s, false);
		s.music("");
	}

	public void tell(VoyageSession s) {
		if (this.done) {
			this.then.run();
		}
	}

	public @Nullable Actor who() {
		return this.actor;
	}
}
