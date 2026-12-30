package com.phiro.sabercraft.voyage.quest.m4;

import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.ability.SaberAbilities;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Route;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.HammerCaptain;

/** Phase 34: the yard of the fort: its captain, the gate that somebody holds open, and who gets out. */
public final class Yard {
	/** Where the player comes up from the cells. */
	public static final Where STAIR = Where.map(415.6, 106.0, 108.0, 75.0F);
	/** Where he stops and talks: before the barriers, near enough to see his face. */
	public static final Where CAPTAIN = Where.map(407.6, 106.0, 110.2, -105.0F);
	private static final Vec3 MIDDLE = Where.of("fort.yard.middle").at();
	/** How long he can hold it (ticks): Elin counts to a hundred meanwhile. */
	private static final int HOLDS = 1720;

	private Yard() {
	}

	public static void init() {
		// (He does not stop where the film left him: he comes up to them while he speaks.)
		Hooks.on("m4.closer", s -> {
			Actor captain = s.actor("stroud");

			if (captain != null) {
				s.walk(captain, Where.map(411.3, 106.0, 109.2, -106.0F), 1.5, null);
			}
		});
		Hooks.on("m4.child", s -> {
			Companions.leave(s, "elin");
			s.walk("elin", "fort.guardroom", 2.2, () -> s.dismiss("elin"));
		});
	}

	/** As long as the alarm goes: lamps, the gate at half, the ways out of the yard shut. */
	public static void alarm(VoyageSession s) {
		s.showNow("fort.alarm", true);
		s.showNow("fort.gate.half", true);
		s.showNow("fort.dark", s.has("m4.power"));
	}

	public static void shut(VoyageSession s) {
		for (String door : List.of("stair", "vaults", "garage")) {
			s.showNow("fort.shut." + door, true);
		}
	}

	/** Behind the black before the film: the yard is empty but for those it is about, and he is outside the gate still. */
	static void empty(VoyageSession s) {
		shut(s);
		Garrison.gone(s);
		behindGlass(s);
		s.cast("elin", STAIR.step(-0.9, 0.0, 0.1));
		s.cast("stroud", Where.map(386.0, 106.0, 112.4, -90.0F));
	}

	/** He stands up there behind the glass. */
	public static Actor behindGlass(VoyageSession s) {
		return s.cast("hale", "fort.control.desk").act("steer");
	}

	/** The captain, ready to fight from that phase on. Only whoever begins here again finds him where the fight begins; else he goes on from where he stands. */
	public static void fight(VoyageSession s, int phase) {
		Holder holder = s.data(Holder.class, Holder::new);
		Actor actor = s.actor("stroud");

		if (phase == 2 && !s.restored() && holder.captain != null && actor != null && actor.brain == holder.captain && holder.captain.phase() == 2) {
			SaberAbilities.freshForStory(s.player());
			return;
		}

		if (actor == null || s.restored() || phase == 2) {
			actor = s.cast("stroud", phase == 1 ? CAPTAIN : Where.map(402.0, 106.0, 112.0, -90.0F));
		}

		HammerCaptain captain = new HammerCaptain(s, actor);
		holder.captain = captain;
		holder.least = 0.0F;
		holder.since = 0;

		int lost = s.restored() ? s.add("help.m4.stroud", 1) : s.count("help.m4.stroud");
		// (Those who are still busy with their supper come late.)
		int helpers = (s.has("m4.stew") ? 1 : 2) - (lost > 1 ? 1 : 0);

		if (!s.has("m4.alone") && helpers > 0) {
			captain.helpers("storm", helpers, "fort.yard.door.1", "fort.yard.door.2");
		}

		captain.arena(MIDDLE, 13.0);

		if (!s.has("m4.power")) {
			for (int i = 1; i <= 3; i++) {
				int number = i;
				captain.hazard(Where.of("fort.coupling." + i).at(), 2.6, 90, x -> !burst(x, number));
			}
		}

		captain.beaten(x -> {
			x.set("m4.stroud.beaten");
			x.after(50, () -> x.go("m4", "after"));
		});

		if (phase == 1) {
			captain.turn(2, x -> x.go("m4", "stroud2"));
		} else {
			captain.from(2);
		}

		// Whoever has lost to him is told what they may not have seen, and he is tired in the end as well.
		if (lost > 1) {
			actor.health *= phase == 1 ? lost > 3 ? 0.72F : 0.84F : lost > 3 ? 0.55F : 0.75F;
		}

		if (s.restored() && !s.has("m4.power")) {
			s.after(90, () -> s.radio("hale", lost % 2 == 1 ? "m4.fight.tip.1" : "m4.fight.tip.2"));
		}

		captain.begin(s, "who.stroud");
	}

	/** Whether that coupling has gone already (its own flag would be forgotten between the two halves of the fight). */
	private static boolean burst(VoyageSession s, int number) {
		return s.has("tmp.w.fort.coupling." + number + ".burst");
	}

	private static final class Holder {
		HammerCaptain captain;
		/** The least strength he has had, and for how long nothing has been taken from it. */
		float least;
		int since;
		int tips;
	}

	/** Whoever strikes at his shield for half a minute without anything coming of it is told what does. */
	private static void stuck(VoyageSession s, Holder holder, Actor actor) {
		if (actor.health < holder.least - 1.0F || holder.least <= 0.0F) {
			holder.least = actor.health;
			holder.since = 0;
		} else if (++holder.since > 560) {
			holder.since = 0;
			int tip = holder.tips++ % 3;

			if (tip == 0 || s.has("m4.power")) {
				s.radio("hale", tip % 2 == 0 ? "m4.fight.tip.3" : "m4.fight.tip.1");
			} else {
				s.radio("hale", tip == 1 ? "m4.fight.tip.1" : "m4.fight.tip.2");
			}
		}
	}

	/** What the yard does while they fight: couplings burst, the magnet comes down when he stands under it. */
	public static void fighting(VoyageSession s) {
		Holder holder = s.data(Holder.class, Holder::new);
		HammerCaptain captain = holder.captain;
		Actor actor = s.actor("stroud");

		if (captain == null || actor == null) {
			return;
		}

		if (captain.awake()) {
			stuck(s, holder, actor);
		}

		for (int i = 1; i <= 3; i++) {
			if (!s.has("m4.power") && !burst(s, i) && captain.isStunned() && actor.distance(Where.of("fort.coupling." + i).at()) < 3.2) {
				s.showNow("fort.coupling." + i + ".burst", true);
				s.sound("voyage.coupling_burst", actor.pos(), 1.4F, 1.0F);
				s.effect("sparks", Where.of("fort.coupling." + i).at().add(0.0, 1.4, 0.0), 2.0);
				s.shake(0.8, 14);
				s.after(30, () -> s.radio("hale", s.random.nextBoolean() ? "m4.fight.coupling.1" : "m4.fight.coupling.2"));
			}
		}

		if (captain.phase() < 2 || s.has("m4.power") || s.has("tmp.magnet")) {
			return;
		}

		// (Whoever looked up at it from the wreck knows it at once.)
		if (s.age() > (Watch.knows(s, "magnet") ? 40 : 160) && !s.has("tmp.told")) {
			s.set("tmp.told");
			s.radio("hale", Watch.knows(s, "magnet") ? "m4.fight.magnet.seen" : "m4.fight.magnet.1");
		}

		if (s.has("tmp.told") && s.age() > 90 && actor.distance(MIDDLE) < 2.4 && s.add("tmp.under", 1) > 6) {
			s.set("tmp.magnet");
			s.showNow("fort.magnet.low", true);
			s.sound("voyage.magnet_loop", MIDDLE.add(0.0, 4.0, 0.0), 1.4F, 1.0F);
			s.shake(1.0, 20);
			s.effect("dust", MIDDLE.add(0.0, 0.3, 0.0), 2.0);
			captain.tearShield(s);
			s.after(24, () -> s.radio("hale", "m4.fight.magnet.2"));
		}
	}

	/** Their captain is beaten: those who came to help him go back in, each by the door that is nearest. */
	public static void retreat(VoyageSession s) {
		for (Actor man : List.copyOf(s.actors())) {
			if (man.side != Actor.Side.ENEMY || man.key.equals("stroud") || man.down()) {
				continue;
			}

			Fights.calm(man);
			man.brain = null;
			man.side = Actor.Side.NEUTRAL;
			man.safe = true;
			man.stop();
			man.act("");
			String in = man.z < 112.0 ? "fort.mess" : "fort.power";
			s.walk(man, Where.of(in), 2.6, () -> s.dismiss(man.key));
		}
	}

	/** Beaten, on one knee, the hammer beside him: there where he fell. (Only whoever comes back later finds him near the middle.) */
	public static void kneels(VoyageSession s) {
		Actor actor = s.actor("stroud");

		if (actor == null || s.restored()) {
			actor = s.cast("stroud", Where.map(409.6, 106.0, 109.6, 80.0F));
		}

		// (No enemy any more: one can speak to him.)
		actor.brain = null;
		actor.side = Actor.Side.NEUTRAL;
		actor.health = Math.max(1.0F, actor.health);
		actor.pose = Actor.Pose.KNEEL;
		actor.act("kneelhurt");
	}

	/** Whoever goes round him is turned to, slowly, on his knee. */
	public static void turns(VoyageSession s) {
		Actor actor = s.actor("stroud");

		if (actor != null && !s.talking() && actor.distance(s.pos()) < 9.0) {
			boolean behind = Math.abs(Mth.wrapDegrees(Where.look(actor.pos(), s.pos()) - actor.yaw)) > 40.0F;
			actor.lookAt(s.eye(), 3.0F, behind);
		}
	}

	// --- The gate ------------------------------------------------------------------------------------------------

	/** What is to be heard while he holds it (at which tick of the stage, who, what). */
	private record Word(int at, String who, String key, boolean radio) {
	}

	private static final List<Word> WORDS = List.of(new Word(10, "elin", "m4.gate.1", false), new Word(70, "hale", "m4.gate.2", true), new Word(190, "hale", "m4.gate.3", true),
			new Word(260, "elin", "m4.gate.4", false), new Word(330, "men", "m4.gate.men", true), new Word(390, "hale", "m4.gate.5", true), new Word(500, "hale", "m4.gate.6", true),
			new Word(560, "elin", "m4.gate.7", false), new Word(860, "hale", "m4.gate.hale.1", true));

	public static void gate(VoyageSession s) {
		alarm(s);
		behindGlass(s);

		// (She comes out of the guardroom, where she was sent.)
		if (s.actor("elin") == null || s.restored()) {
			s.cast("elin", s.restored() ? Where.map(392.2, 106.0, 111.2, -90.0F) : Where.of("fort.guardroom"));
		}

		Companions.follow(s, "elin");
		Companions.fights(s, "elin", false);
		kneels(s);
		Cells.out(s);
		// Three on the landing before his door.
		for (int i = 0; i < 3; i++) {
			Actor man = Garrison.man(s, "g.door." + i, i == 0 ? "officer" : "storm", "door", "fort.switch.gate");
			man.at(Where.map(389.6 + (i - 1) * 1.1, 112.0, 107.2 + i * 0.9, 0.0F));
			Fights.guard(man);
		}

		s.spot("m4.lever", Where.of("fort.switch.gate").at().add(0.0, 1.0, 0.6)).hold(36).radius(1.0F);
	}

	/** Where the marker is at the gate: nowhere while there are two ways (each has its own mark), then up to the lever. */
	public static @Nullable Vec3 where(VoyageSession s) {
		return s.has("tmp.up") ? Route.to(s, Where.of("fort.switch.gate").at()) : null;
	}

	/** Upstairs, where he is, or on the stair there. */
	private static boolean up(VoyageSession s) {
		return s.pos().y > 107.6 && s.pos().x < 396.0;
	}

	public static void holding(VoyageSession s) {
		int age = s.age();

		for (Word word : WORDS) {
			// (Who goes up at once has no time for all of it.)
			if (age == word.at && (!s.has("tmp.up") || word.radio && word.at > 300)) {
				if (word.radio) {
					s.radio(word.who.equals("men") ? "storm" : word.who, word.key);
				} else {
					s.bark(word.who, word.key);
				}
			}
		}

		if (age % 60 == 20 && age > 300) {
			s.sound("voyage.door_heavy", Where.of("fort.control").at(), 1.2F, 0.7F);
		}

		String zone = s.zone("in.fort.");

		if (!s.has("tmp.up") && (zone.startsWith("in.fort.guardroom") || up(s))) {
			s.set("tmp.up");
			s.count("tmp.counted", 0);
			Companions.stay(s, "elin", Where.map(389.9, 106.0, 111.0, 0.0F));
			s.bark("elin", "m4.gate.wait.1");
			s.after(70, () -> s.bark("elin", "m4.gate.wait.2"));
		}

		if (!s.has("tmp.up") && age == 640) {
			s.radio("kestrel", "m4.help.gate");
		}

		if (s.has("tmp.up")) {
			counts(s);

			if (up(s) && !s.has("tmp.seen") && s.pos().y > 111.0) {
				s.set("tmp.seen");
				Fights.raise(s, "door");
				s.bark("hale", "m4.gate.hale.2");
			}

			if (Fights.cleared(s, "door") && !s.has("tmp.asked")) {
				s.set("tmp.asked");
				s.after(16, () -> s.bark("hale", "m4.gate.hale.3"));
			}
		}

		// Through under it, she beside one: that was the decision.
		if (s.pos().x < 385.0 && s.pos().y < 109.0 && !s.has("tmp.gone")) {
			s.set("tmp.gone");
			s.set("c2.hale.left");
			s.go("m4", "left");
			return;
		}

		if (age > HOLDS + (s.has("tmp.asked") ? 160 : 0)) {
			s.fail("fail.m4.shut");
		}
	}

	/** Her counting is the clock. */
	private static void counts(VoyageSession s) {
		int began = s.add("tmp.counted", 1);
		int each = (HOLDS - 300) / 100;
		int number = began / each;

		if (began % each == 0 && (number % 10 == 0 && number > 0 && number < 100 || number == 95)) {
			s.radio("elin", "m4.gate.c." + number);
		}
	}

	/** The box is on the lever: it holds a little longer than a man does. */
	public static void lever(VoyageSession s) {
		if (!Fights.cleared(s, "door")) {
			return;
		}

		s.unspot("m4.lever");
		s.sound("voyage.door_heavy", s.pos(), 1.0F, 0.9F);
		s.bark("hale", "m4.gate.hale.4");
		s.set("c2.hale.saved");
		s.after(44, () -> s.go("m4", "saved"));
	}
}
