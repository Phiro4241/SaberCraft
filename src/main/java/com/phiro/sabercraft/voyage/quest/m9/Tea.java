package com.phiro.sabercraft.voyage.quest.m9;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Sit;

/** Phase 34: the way up, the room with two chairs, three seconds in which there is nothing, and what is decided after them. */
public final class Tea {
	/** How long it is quiet. */
	public static final int SILENCE = 62;

	/** The top of it. */
	private static final Where SEAT = Where.map(669.9, 158.5, 72.9, 90.0F);

	private Tea() {
	}

	/** The player's chair: turned to her, the table between them. */
	static Where chair() {
		return Where.map(669.9, 158.0, 72.9, 90.0F);
	}

	static void sit(VoyageSession s) {
		s.set("m9.sat");
		Sit.down(s, SEAT);
		s.sound("voyage.cloth_flap", null, 0.35F, 1.2F);
	}

	/** She, on her chair, a cup in the hand. */
	static Actor host(VoyageSession s) {
		Actor thorne = s.cast("thorne", "dusk.thorne");
		thorne.pose(Actor.Pose.SIT).hold("cup");
		return thorne;
	}

	/** The core stands behind the player, the window behind her; the doors as they are by now. */
	private static void room(VoyageSession s) {
		Dusk.opened(s, 3, 4, 5, 6, 7, 8, 9, 10);

		for (int n = 1; n <= 4; n++) {
			s.show("dusk.anchor." + n + ".cut", true);
		}
	}

	/** What she means to leave with: it stands on the deck behind the glass from the beginning. */
	static Actor shuttle(VoyageSession s) {
		Actor shuttle = s.actor("m9.shuttle");
		return shuttle != null ? shuttle : s.cast("m9.shuttle", "shuttle", DuskFilms.SHUTTLE);
	}

	public static void stages(Quest quest) {
		rise(quest);
		talk(quest);
		light(quest);
		quest.stage("core")
				.at(s -> Where.map(669.2, 158.0, 70.4, 160.0F))
				.held()
				.hour(4.8, true)
				.film("m9.core");
		choice(quest);
	}

	private static void rise(Quest quest) {
		quest.stage("rise")
				.brief()
				.at("dusk.warden.out")
				.goal(s -> s.pos().y < 155.0 ? Where.of("dusk.deck.2").at().add(0.0, 1.6, 0.0)
						: s.pos().y < 157.4 ? Where.of("dusk.deck.door").at().add(0.0, 1.6, 0.0) : Where.of("dusk.thorne").at().add(0.0, 1.6, 0.0))
				.held()
				.hour(4.6, true)
				.enter(s -> {
					room(s);
					Keeper.rises(s);
					Keeper.wreck(s);
					shuttle(s);
					s.showNow("dusk.dark", true);
					Dusk.follow(s, false);
					host(s);
					s.after(70, () -> Dusk.voice(s, "rise"));
				})
				.tick(s -> {
					if (s.near("dusk.deck.door", 7.0) && s.pos().y > 154.0 && !s.has("tmp.m9.door")) {
						s.set("tmp.m9.door");
						Dusk.say(s, "door");
						Companions.stay(s, Dusk.mate(s), Where.of("dusk.deck.door"));
					}
				})
				.until(s -> s.in("in.dusk.observation") && s.pos().y > 157.0);
	}

	private static void talk(Quest quest) {
		quest.stage("chairs")
				.at("dusk.observation")
				.goal(s -> Where.of("dusk.seat").at().add(0.0, 1.7, 0.0))
				.held()
				.hour(4.7, true)
				.music("music.voyage_thorne")
				.enter(s -> {
					room(s);
					shuttle(s);
					Keeper.open(s);
					host(s);
					s.unset("m9.sat");
					Companions.stay(s, Dusk.mate(s), Where.of("dusk.deck.door"));
					s.spot("m9.photo", new Vec3(663.2, 158.2, 76.7)).text("m9.photo").secret();
				})
				.use("m9.photo", s -> {
					s.set("m9.photo");
					s.unspot("m9.photo");
					s.show("dusk.photo.turned", true);
					s.sound("story.latch", new Vec3(663.2, 158.2, 76.7), 0.5F, 1.3F);
					s.talk("m9.picture");
				})
				.tick(s -> {
					if (!s.has("tmp.m9.tea") && !s.talking() && s.age() > 20 && s.near(new Vec3(668.4, 158.0, 73.0), 2.9)) {
						s.set("tmp.m9.tea");
						s.talk("m9.thorne", s::next, "thorne");
					}
				});
	}

	// --- Three seconds -------------------------------------------------------------------------------

	private static void light(Quest quest) {
		quest.stage("light")
				.at(s -> chair())
				.held()
				.hour(4.75, true)
				.music("music.voyage_thorne")
				.enter(s -> {
					room(s);
					shuttle(s);
					Actor thorne = host(s);
					thorne.hold("").act("listen");
					Companions.stay(s, Dusk.mate(s), Where.of("dusk.deck.door"));
					Kit.fit(s);

					if (s.has("m9.sat") && !Sit.sits(s)) {
						Sit.down(s, SEAT);
					}

					s.after(10, () -> s.hint("hint.m9.draw"));
				})
				.tick(Tea::quiet)
				.leave(Sit::up);
	}

	private static final class Quiet {
		int since = -1;
		int lit;
	}

	private static void quiet(VoyageSession s) {
		Quiet q = s.data(Quiet.class, Quiet::new);

		if (q.since < 0) {
			q.lit = Kit.drawn(s) ? q.lit + 1 : 0;

			if (s.age() == 360) {
				s.bark("thorne", "m9.count");
			}

			// One has it in the hand for a moment, hears it hum.
			if (q.lit >= 44 || s.age() > 430) {
				q.since = 0;
				s.sound("voyage.choir_awake", new Vec3(668.0, 152.0, 60.0), 1.2F, 0.7F);
				s.sound("voyage.arc_charge", new Vec3(668.0, 159.0, 58.6), 1.0F, 0.6F);
			}

			return;
		}

		q.since++;

		if (q.since == 6 || q.since == 18 || q.since == 28) {
			s.shake(0.25 + q.since * 0.02, 10);
		}

		if (q.since == 34) {
			// The hum has risen to where it hurts, and then there is nothing.
			s.set("tmp.silence");
			silence(s, SILENCE);
			s.showNow("dusk.dark", true);
			s.actor("thorne").act("sleep");
		} else if (q.since == 34 + SILENCE) {
			s.unset("tmp.silence");
			s.showNow("dusk.dark", false);
			s.sound("voyage.breath");
			s.sound("voyage.silence_off");
			s.shake(0.7, 14);
			s.actor("thorne").act("listen");
		} else if (q.since == 34 + SILENCE + 50) {
			s.talk("m9.after", s::next, "thorne");
		}
	}

	/** Nothing is heard, nothing burns, nothing is written on the screen, for so many ticks. */
	public static void silence(VoyageSession s, int ticks) {
		CompoundTag tag = new CompoundTag();
		tag.putInt("ticks", ticks);
		s.cue("silence", tag);
	}

	// --- The console ---------------------------------------------------------------------------------

	private static void choice(Quest quest) {
		quest.stage("choice")
				.at(s -> Where.map(669.2, 158.0, 70.4, 150.0F))
				.goal(s -> Where.of("dusk.observation.console").at().add(0.0, 1.3, 0.0))
				.held()
				.hour(4.9, true)
				.music("music.voyage_grave")
				.enter(s -> {
					room(s);
					Shaft.open(s);
					Dusk.alarm(s);
					s.sound("voyage.alarm_loop");
					Companions.stay(s, Dusk.mate(s), Where.of("dusk.deck.door"));
					Fights.calmAll(s);
					Vec3 console = Where.of("dusk.observation.console").at();
					s.spot("m9.console", console.add(-0.5, 1.1, -0.6)).text("m9.console").radius(0.9F);
					s.after(24, () -> Dusk.say(s, "after"));
				})
				.use("m9.console", s -> {
					s.unset("c2.thorne.open");
					s.unset("c2.thorne.seal");
					s.talk("m9.choice");
				})
				.tick(Shaft::fell)
				.until(s -> !s.talking() && (s.has("c2.thorne.open") || s.has("c2.thorne.seal")));
	}
}
