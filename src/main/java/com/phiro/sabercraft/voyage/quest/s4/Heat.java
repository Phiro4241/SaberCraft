package com.phiro.sabercraft.voyage.quest.s4;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.story.StoryDifficulty;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.vehicle.Course;
import com.phiro.sabercraft.voyage.vehicle.Race;
import com.phiro.sabercraft.voyage.vehicle.Rider;

/**
 * Phase 34: what makes three courses into three races: who calls over the radio, what the others try,
 * and a light that rides ahead in the last one.
 */
public final class Heat implements Race.Show {
	private record Word(String who, String key, int until) {
	}

	/** A cloud of salt in the way: where, how long yet. */
	private static final class Dust {
		final Vec3 at;
		int left = 26;

		Dust(Vec3 at) {
			this.at = at;
		}
	}

	public final String id;
	/** Whether the one in red rides to the end these days. */
	private final boolean free;
	private final Deque<Word> words = new ArrayDeque<>();
	private final List<Dust> dust = new ArrayList<>();
	private int age;
	private int quiet;
	private int nextDust = 260;
	private int opening;
	private boolean dusted;
	private int swapped;
	/** The one whose brother never comes stands beside the road by now. */
	private boolean aside;
	private boolean told;
	private @Nullable Rider light;
	private int lightStops = -1;

	public Heat(String id, boolean free) {
		this.id = id;
		this.free = free;
	}

	@Override
	public Race.Show again() {
		return new Heat(this.id, this.free);
	}

	public static int laps(String id) {
		return id.equals("a") ? 3 : 2;
	}

	public static List<Race.Rival> rivals(String id) {
		return switch (id) {
			case "a" -> List.of(new Race.Rival("kesh", "speeder:1", 1.0, -1.9), new Race.Rival("twin", "speeder:2", 0.97, 1.9));
			case "b" -> List.of(new Race.Rival("kesh", "speeder:1", 1.0, -1.9), new Race.Rival("twin", "speeder:2", 1.02, 1.7));
			default -> List.of(new Race.Rival("juna", "speeder:5", 1.03, 1.8));
		};
	}

	// --- Words -------------------------------------------------------------------------------------------------------------------------

	/** Said as soon as nobody else talks, if that is within a few seconds. */
	private void say(String who, String key) {
		this.words.add(new Word(who, key, this.age + 90));
	}

	private void only(VoyageSession s, String who, String key) {
		if (!s.has("tmp.said." + key)) {
			s.set("tmp.said." + key);
			this.say(who, key);
		}
	}

	private void speak(VoyageSession s) {
		if (this.quiet > 0) {
			this.quiet--;
			return;
		}

		Word word = this.words.poll();

		while (word != null && word.until < this.age) {
			word = this.words.poll();
		}

		if (word != null) {
			s.radio(word.who, word.key);
			this.quiet = Math.max(45, com.phiro.sabercraft.voyage.Film.reading(word.key) + 6);
		}
	}

	// --- The race ------------------------------------------------------------------------------------------------------------------------

	@Override
	public void grid(VoyageSession s, Race race) {
		Course course = race.course();

		if (this.id.equals("c") && !this.free) {
			Vehicles.lamp(s, false);
			race.rider(0).craft.state = 1;
			Actor craft = s.cast("s4.light", "speeder:light", new Where(Where.PLANET, course.at(5.0), course.yaw(5.0)));
			craft.attentive = false;
			craft.radius = 0.8F;
			craft.height = 1.2F;
			craft.name = "";
			this.light = new Rider(course, craft, null, 6.0, 0.0);
			this.light.racer = true;
			this.light.place(s);
			Grid.crowd(s, course, course.metres(course.gateAt[11]));
		} else {
			// (Half of them at the start, where it comes round again.)
			Grid.crowd(s, course, 0.0);
			Grid.settle(s);
		}
	}

	@Override
	public void go(VoyageSession s, Race race) {
		if (this.id.equals("c") && this.free) {
			return;
		}

		if (this.id.equals("c")) {
			this.say("dax", "s4.c.go");
			this.say("juna", "s4.c.off");
			this.say("dax", "s4.c.mine");
		} else {
			this.say("juna", "s4." + this.id + ".go");
		}
	}

	@Override
	public void tick(VoyageSession s, Race race) {
		this.age++;
		this.speak(s);
		Grid.cheer(s);

		switch (this.id) {
			case "a" -> this.kesh(s, race);
			case "b" -> {
				this.kesh(s, race);
				this.twins(s, race);
			}
			default -> this.light(s, race);
		}
	}

	@Override
	public void gate(VoyageSession s, Race race, int gate) {
		int each = (race.course().gates.size() - 1) / race.course().laps;
		int lap = gate / each + 1;
		int here = gate % each;

		if (this.id.equals("c") && this.free) {
			return;
		}

		if (here == 0 && lap <= race.course().laps) {
			if (this.id.equals("c")) {
				this.say("juna", "s4.c.lap2");
			} else {
				this.say("juna", "s4." + this.id + ".lap" + lap);
			}

			return;
		}

		switch (this.id) {
			case "a" -> {
				if (here == 8 && lap == 1) {
					this.say("juna", "s4.a.tower");
				}
			}
			case "b" -> {
				if (here == 8 && lap == 1) {
					this.say("juna", "s4.b.wharf");
				}
			}
			default -> {
				if (lap == 1 && here == 9) {
					this.say("juna", "s4.c.way");
				} else if (lap == 1 && here == 11) {
					this.say("dax", "s4.c.lamps");
				} else if (lap == 1 && here == 20) {
					this.say("juna", "s4.c.never");
				} else if (lap == 2 && here == 7) {
					this.say("dax", "s4.c.sums");
					this.say("juna", "s4.c.line");
				}
			}
		}
	}

	@Override
	public void passed(VoyageSession s, Race race, int rival, boolean byPlayer) {
		String who = race.rivals().get(rival).who();

		if (who.equals("juna")) {
			if (s.every("s4.juna.calls", 400)) {
				this.say("juna", byPlayer ? "s4.c.took" : "s4.c.lost");
			}

			return;
		}

		if (byPlayer && race.place() == 1) {
			this.only(s, "juna", "s4.first");
		} else if (byPlayer || !this.swapping()) {
			this.only(s, "juna", (byPlayer ? "s4.took." : "s4.lost.") + who);
		}
	}

	private boolean swapping() {
		return this.swapped > 0 && this.age - this.swapped < 60;
	}

	@Override
	public void missed(VoyageSession s, Race race) {
		if (this.id.equals("c")) {
			return;
		}

		this.only(s, "juna", "s4.missed");
	}

	@Override
	public void end(VoyageSession s, Race race, Race.Result result) {
		this.words.clear();
	}

	// --- What they try ------------------------------------------------------------------------------------------------------------------------

	/** He opens up when somebody sits right behind him: salt. One sees it coming. And he does not like to be first at the line. */
	private void kesh(VoyageSession s, Race race) {
		Rider kesh = race.rider(0);
		double lead = race.lead(0);
		Vec3 me = s.pos();
		Vec3 at = kesh.pos(s);

		if (this.opening == 0 && this.age > this.nextDust && lead > 5.0 && lead < 17.0 && me.distanceTo(at) < 18.0) {
			this.opening = 1;
			this.dusted = false;
			this.words.clear();
			this.quiet = 0;
			this.say("juna", "s4.dust");
			this.speak(s);
		}

		if (this.opening > 0) {
			this.opening++;

			if (this.opening > 24 && this.opening < 62) {
				this.dust.add(new Dust(at));
				s.effect("saltburst", at.add(0.0, 0.5, 0.0), 1.5);

				if (this.opening % 8 == 0) {
					s.sound("voyage.salt_crunch", at, 1.0F, 0.7F);
				}
			} else if (this.opening > 110) {
				this.opening = 0;
				this.nextDust = this.age + 320;

				if (!this.dusted) {
					this.only(s, "juna", "s4.dodged");
				}
			}
		}

		for (Dust cloud : List.copyOf(this.dust)) {
			if (--cloud.left < 0) {
				this.dust.remove(cloud);
			} else if (!this.dusted && cloud.at.distanceTo(me) < 2.6) {
				this.dusted = true;
				double hard = s.difficulty() == StoryDifficulty.EASY ? 0.25 : 0.4;
				Vehicles.push(s, new Vec3((s.random.nextDouble() - 0.5) * 0.2, 0.05, (s.random.nextDouble() - 0.5) * 0.2), hard);
				s.effect("saltburst", me.add(0.0, 1.0, 0.0), 2.5);
				s.fade(2, 3, 9, "");
				this.say("juna", "s4.dusted");
			}
		}

		// Before the line his hand goes off the throttle.
		double left = race.course().metres(race.course().length() - kesh.along);
		boolean near = !this.free && left < 60.0 && !kesh.finished;
		kesh.limit = near && lead > -4.0 && lead < 170.0 ? s.difficulty() == StoryDifficulty.HARD ? 0.7 : 0.45 : 10.0;

		if (near && lead > 2.0 && kesh.limit < 1.0 && !s.has("tmp.s4.brakes")) {
			s.set("tmp.s4.brakes");
			s.set("s4.kesh.braked");
			this.say("juna", "s4.brakes");
		}
	}

	/** Half a lap each. The change takes place where nobody looks. */
	private void twins(VoyageSession s, Race race) {
		Rider twin = race.rider(1);
		Course course = race.course();
		int from = course.gateAt[13];
		int to = course.gateAt[19];

		if (this.swapped == 0 && twin.along > from) {
			boolean seen = this.sees(s, twin.pos(s));

			if (s.has("s4.twin.key")) {
				if (twin.along > course.gateAt[15]) {
					this.swapped = this.age;
				}
			} else if (!seen || twin.along > to) {
				boolean behind = race.lead(1) < 0.0;
				this.swapped = this.age;
				twin.along = Math.max(twin.along, course.gateAt[17]) + 8.0;
				twin.lane = -1.5;
				twin.place(s);
				Vec3 way = twin.body.ahead();
				twin.body.vx = way.x * 1.2;
				twin.body.vz = way.z * 1.2;
				this.told = !(behind && race.lead(1) > 0.0);
			}
		}

		if (this.swapped == 0) {
			return;
		}

		int since = this.age - this.swapped;

		if (s.has("s4.twin.key")) {
			// (Nobody comes out from behind the rock.)
			// (He gets out of the way of the others and stops beside the road.)
			twin.lane = Math.min(8.0, twin.lane + 0.16);
			this.aside |= twin.aside() > 6.6 || since > 200;
			twin.limit = this.aside ? 0.0 : 0.35;

			if (since == 30) {
				this.say("twin", "s4.b.call");
				this.say("juna", "s4.b.call2");
			} else if (since == 260) {
				this.say("juna", "s4.b.out");
			}
		} else if (since == 24) {
			this.say("juna", this.told ? "s4.b.swap2" : "s4.b.swap");
		}
	}

	/** Whether the player looks that way and it is near enough. */
	private boolean sees(VoyageSession s, Vec3 at) {
		Vec3 way = at.subtract(s.pos());
		return way.length() < 70.0 && s.player().getLookAngle().dot(way.normalize()) > 0.25;
	}

	// --- The light --------------------------------------------------------------------------------------------------------------------------------

	private void light(VoyageSession s, Race race) {
		if (this.light == null) {
			return;
		}

		Course course = race.course();
		// (The nineteenth gate of the last round.)
		int each = (course.gates.size() - 1) / course.laps;
		int stop = course.gateAt[course.gates.size() - 1 - each + 19];
		double lead = course.metres(this.light.along - race.along());

		if (this.lightStops < 0) {
			this.light.pace = Math.clamp(1.0 + (34.0 - lead) / 70.0, 0.55, 1.35);

			if (this.light.along > stop - 9.0) {
				this.light.limit = 0.2;
			}

			if (this.light.along >= stop - 1.0) {
				this.lightStops = this.age;
				this.light.limit = 0.0;
				this.words.clear();
				this.say("juna", "s4.c.stop");
			}
		} else if (this.age == this.lightStops + 80) {
			// Four seconds. Then it goes another way.
			Actor craft = this.light.craft;
			this.light = new Rider(Light.way(), craft, null, 0.0, 0.0);
			this.light.place(s);
			this.light.pace = 0.9;
		} else if (this.age == this.lightStops + 130) {
			this.say("juna", "s4.c.broken");
		}

		if (this.lightStops >= 0 && this.age > this.lightStops + 80 && this.light.pos(s).distanceTo(s.pos()) > 150.0) {
			s.remove(this.light.craft);
			this.light = null;
			return;
		}

		this.light.tick(s, List.of(), null);
	}
}
