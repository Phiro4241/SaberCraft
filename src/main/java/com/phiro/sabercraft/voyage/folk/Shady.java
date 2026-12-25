package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: small happenings with soldiers, a thief, and somebody who wants a bout. */
final class Shady {
	private Shady() {
	}

	/** Two soldiers and a porter whose papers are in order. */
	static final class Patrol extends Happening {
		private Place at;
		private int line;
		private int drawn;

		Patrol() {
			super("patrol");
		}

		@Override
		boolean fits(VoyageSession s) {
			return !s.done("m8") && s.hour() > 7.5 && s.hour() < 19.0 && s.in("area.keelhaven") && !Life.of(s).watch.rests(s);
		}

		@Override
		boolean begin() {
			this.at = Happenings.near(this.s, 8.0, 38.0, false, "town.market.mid", "town.idle.7", "town.idle.5", "town.quay.plaza", "town.idle.3", "town.idle.18", "town.square");

			if (this.at == null) {
				return false;
			}

			this.middle = this.at.at();
			Soul porter = this.comes("evporter", "man:17", this.at, 1.3, new Stop.Acted("carry", "basket"), null);
			Soul first = porter == null ? null : this.comes("evtroop1", "storm:41", this.beside(this.at, 0.4, 1.7, 180.0F), 1.45, Stop.Acted.NONE, null);
			Soul second = first == null ? null : this.comes("evtroop2", "storm:58", this.beside(this.at, -0.9, 1.5, 160.0F), 1.45, Stop.Acted.NONE, null);
			this.to("comes");
			return second != null;
		}

		private boolean there() {
			return this.people.values().stream().noneMatch(soul -> soul.walker.busy());
		}

		@Override
		void talk(Soul soul) {
			Soul porter = this.who("evporter");
			Soul first = this.who("evtroop1");

			if (this.is("thanks") && soul == porter) {
				this.thank(porter);
				return;
			}

			if (!this.is("asks") && !this.is("comes") || porter == null || first == null) {
				super.talk(soul);
				return;
			}

			this.to("talks");
			this.open("talk", () -> {
				if (this.chose("fight")) {
					this.strike();
				} else if (this.chose("free")) {
					this.went(true);
					this.s.add("c2.kind", 1);
					this.march();
					this.to("thanks");
				} else {
					this.to("asks");
					this.since = 500;
				}
			}, first, porter);
		}

		private void thank(Soul porter) {
			this.to("talks");
			this.open("thanks", () -> this.over = true, porter);
		}

		private void march() {
			Place away = Happenings.round(this.s, this.life, this.middle, 18.0, 60.0);

			for (String key : List.of("evtroop1", "evtroop2")) {
				this.act(this.who(key), "", "");
				this.go(this.who(key), away, 1.45, "", "", null);
			}
		}

		private void strike() {
			List<Soul> squad = new ArrayList<>();

			for (String key : List.of("evtroop1", "evtroop2")) {
				Soul soul = this.who(key);

				if (soul != null) {
					squad.add(soul);
				}
			}

			this.went(true);
			this.over = true;
			this.life.watch.strike(this.s, squad);
		}

		@Override
		void tick() {
			Soul porter = this.who("evporter");
			Soul first = this.who("evtroop1");
			Soul second = this.who("evtroop2");

			if (porter == null || first == null || second == null) {
				this.over = true;
				return;
			}

			switch (this.step) {
				case "comes" -> {
					if (this.there()) {
						this.to("asks");
						this.act(porter, "handsup", "_");
					} else if (this.since > 900) {
						this.over = true;
					}
				}
				case "asks" -> {
					this.look(porter, first.a.pos());
					this.look(first, porter.a.pos());
					this.look(second, porter.a.pos());

					if (this.since % 96 == 20 && !this.s.talking() && this.far(this.middle) < 20.0) {
						boolean turn = this.line++ % 2 == 0;
						this.say(turn ? first : porter, turn ? "troop" : "porter");
						this.act(turn ? first : porter, turn ? this.s.random.nextBoolean() ? "point" : "read" : "shrug", turn ? "" : "_");
					}

					// A lit blade is an answer, too.
					this.drawn = Kit.drawn(this.s) && this.far(first.a.pos()) < 9.0 ? this.drawn + 1 : 0;

					if (this.drawn == 12) {
						this.say(first, "blade");
						first.a.act("aim");
						second.a.act("aim");
					} else if (this.drawn > 90) {
						this.strike();
					} else if (this.since > 1050 && !this.s.talking()) {
						this.say(first, "takes");
						this.went(false);
						this.march();
						this.act(first, "carry", "basket");
						this.act(porter, "cry", "_");
						this.to("leaves");
					}
				}
				case "thanks" -> {
					if (this.since == 1) {
						this.act(porter, "", "basket");
					}

					if (this.since > 70 && this.far(porter.a.pos()) < 6.0 && !this.s.talking()) {
						this.thank(porter);
					} else if (this.since > 400) {
						this.over = true;
					}
				}
				case "leaves" -> {
					if (this.since == 90) {
						this.say(porter, "alone");
					} else if (this.since > 200) {
						this.over = true;
					}
				}
				default -> {
				}
			}
		}
	}

	/** An officer looks into crates at the gate of the dock; one of them should stay shut. */
	static final class Inspection extends Happening {
		private Actor crate;
		private int line;

		Inspection() {
			super("inspection");
		}

		@Override
		boolean fits(VoyageSession s) {
			return s.done("m1") && !s.done("m8") && s.hour() > 7.0 && s.hour() < 18.5 && Where.known("town.dock.gate") && s.pos().distanceTo(Where.of("town.dock.gate").at()) < 45.0;
		}

		@Override
		boolean begin() {
			Place at = Happenings.near(this.s, 7.0, 45.0, true, "town.dock.gate", "town.idle.14");

			if (at == null) {
				return false;
			}

			this.middle = at.at();

			if (this.person("evofficer", "officer:4", this.beside(at, 0.7, 1.9, 180.0F)) == null || this.person("evdocker", "docker:29", at) == null
					|| this.person("evtroop1", "storm:12", this.beside(at, -1.4, 2.1, 150.0F)) == null) {
				return false;
			}

			Vec3 floor = this.ground(at.where().step(-0.2, 0.0, 0.95).at(), 0.6);
			this.crate = this.thing("ev.inspection.crate", "prop:crate_small:4", floor == null ? at.at() : floor, at.where().yaw() + 8.0F);
			this.act(this.who("evofficer"), "write", "datapad");
			this.act(this.who("evtroop1"), "guard", "");
			this.to("looks");
			return true;
		}

		@Override
		void talk(Soul soul) {
			if (!this.is("looks")) {
				super.talk(soul);
			} else if (soul.key.equals("evdocker")) {
				this.open("docker", null, soul);
			} else {
				Soul officer = this.who("evofficer");

				if (officer != null) {
					this.to("talks");
					this.open("officer", () -> {
						if (this.chose("free")) {
							this.went(true);
							this.s.add("c2.kind", 1);
							this.to("free");
						} else {
							this.to("looks");
							this.since = Math.max(this.since, 500);
						}
					}, officer);
				}
			}
		}

		@Override
		void tick() {
			Soul officer = this.who("evofficer");
			Soul docker = this.who("evdocker");

			if (officer == null || docker == null) {
				this.over = true;
				return;
			}

			switch (this.step) {
				case "looks" -> {
					if (this.since % 120 == 40 && !this.s.talking() && this.far(this.middle) < 18.0) {
						boolean turn = this.line++ % 2 == 0;
						this.say(turn ? officer : docker, turn ? "officer" : "docker");
						this.act(turn ? officer : docker, turn ? "write" : "think", turn ? "datapad" : "");
					}

					if (this.since > 1400 && !this.s.talking()) {
						this.say(officer, "opens");
						this.act(officer, "open", "_");
						this.to("opens");
					}
				}
				case "opens" -> {
					if (this.since == 70) {
						this.drop(this.crate);
						this.went(false);
						this.act(this.who("evtroop1"), "", "");
						this.act(docker, "handsup", "_");
						this.say(docker, "caught");
					} else if (this.since > 170) {
						this.over = true;
					}
				}
				case "free" -> {
					if (this.since == 1) {
						this.drop(this.crate);
						this.go(docker, Happenings.round(this.s, this.life, this.middle, 12.0, 45.0), 1.7, "carry", "crate", () -> this.over = true);
						this.look(officer, this.s.pos());
					} else if (this.since == 50) {
						this.say(docker, "free");
					} else if (this.since > 500) {
						this.over = true;
					}
				}
				default -> {
				}
			}
		}
	}

	/** Somebody runs across the market with something that is not theirs. */
	static final class Thief extends Happening {
		private final List<Place> way = new ArrayList<>();
		private boolean purse;

		Thief() {
			super("thief");
		}

		@Override
		boolean fits(VoyageSession s) {
			return s.hour() > 8.0 && s.hour() < 19.0 && Where.known("town.market.mid") && s.pos().distanceTo(Where.of("town.market.mid").at()) < 34.0 && s.weather() < 0.6;
		}

		@Override
		boolean begin() {
			Place at = Happenings.near(this.s, 5.0, 26.0, false, "town.market.mid", "town.idle.7", "town.idle.5", "town.market.quay");

			if (at == null) {
				return false;
			}

			this.middle = at.at();

			if (this.comes("evtrader", "old:41", at, 1.2, Stop.Acted.NONE, null) == null || this.comes("evthief", "child:44", this.beside(at, 1.1, -0.6, 90.0F), 1.5, Stop.Acted.NONE, null) == null) {
				return false;
			}

			for (String name : List.of("town.idle.6", "town.wash", "town.idle.10", "town.gate.south")) {
				Place place = Place.of(name);

				if (place != null) {
					this.way.add(place);
				}
			}

			this.to("comes");
			return !this.way.isEmpty();
		}

		@Override
		void talk(Soul soul) {
			if (this.is("back") && soul.key.equals("evtrader")) {
				this.to("talks");
				this.open("back", () -> this.over = true, soul);
			} else if (this.is("runs") && soul.key.equals("evthief")) {
				this.caught(soul);
			} else {
				super.talk(soul);
			}
		}

		private void run(Soul thief) {
			if (this.way.isEmpty()) {
				this.went(false);
				this.over = true;
				return;
			}

			Place next = this.way.removeFirst();
			this.go(thief, next, 4.7, "", "sack", () -> this.run(thief));
		}

		private void caught(Soul thief) {
			thief.walker.elsewhere();
			thief.a.stop();
			this.to("talks");
			this.open("caught", () -> {
				if (this.chose("back")) {
					this.purse = true;
					this.act(thief, "cry", "_");
					this.home(thief);
					this.s.hint("ev.thief.purse");
					this.to("back");
				} else {
					// (Whatever was said: off they go.)
					this.went(this.chose("kind"));
					this.to("gone");
				}
			}, thief);
		}

		@Override
		void tick() {
			Soul trader = this.who("evtrader");
			Soul thief = this.who("evthief");

			if (trader == null || thief == null && !this.purse) {
				this.over = true;
				return;
			}

			switch (this.step) {
				case "comes" -> {
					if (!trader.walker.busy() && !thief.walker.busy() && (this.far(this.middle) < 15.0 || this.since > 700)) {
						this.act(thief, "", "sack");
						trader.a.react(2, thief.a.yaw, this.s.time());
						this.say(trader, "call");
						this.to("runs");
						this.run(thief);
					} else if (this.since > 1000) {
						this.over = true;
					}
				}
				case "runs" -> {
					if (this.since == 70) {
						this.say(trader, "call");
						this.act(trader, "point", "");
					}

					if (this.far(thief.a.pos()) < 2.3 && !this.s.talking() && this.since > 15) {
						this.caught(thief);
					} else if (this.since > 700) {
						this.went(false);
						this.over = true;
					}
				}
				case "back" -> {
					if (this.since > 1200) {
						this.over = true;
					} else if (this.since % 200 == 60) {
						this.act(trader, "cry", "");
					}
				}
				case "gone" -> {
					if (this.since > 30) {
						this.over = true;
					}
				}
				default -> {
				}
			}
		}
	}

	/** A bout on the deck over the quay: three touches, blunt staff, nobody gets hurt much. */
	static final class Duel extends Happening {
		private static final String DECK = "town.training";
		private static final int TOUCHES = 3;
		private Actor foe;
		private float before;
		private float health;
		private int mine;
		private int theirs;
		private int touched = -99;

		Duel() {
			super("duel");
		}

		@Override
		boolean fits(VoyageSession s) {
			return s.done("m1") && Where.known(DECK) && s.pos().distanceTo(Where.of(DECK).at()) < 48.0 && s.hour() > 8.0 && s.hour() < 19.5 && s.weather() < 0.5 && !s.has("unarmed") && s.player().getHealth() > 14.0F;
		}

		@Override
		boolean begin() {
			Place at = Happenings.near(this.s, 5.0, 40.0, false, "town.idle.17", "town.quay.south", "town.idle.20", "town.quay.north", "town.quay.plaza", DECK);

			if (at == null || this.comes("evfencer", "docker:61", at, 1.5, new Stop.Acted("", "staff"), null) == null) {
				return false;
			}

			this.middle = at.at();
			this.to("asks");
			return true;
		}

		@Override
		void talk(Soul soul) {
			if (this.is("asks")) {
				this.open("talk", () -> {
					if (this.chose("yes")) {
						this.to("goes");
						this.go(soul, Place.of(DECK), 2.0, "", "staff", () -> {
							this.middle = Where.of(DECK).at();
							this.to("ready");
						});
					} else {
						this.went(false);
						this.over = true;
					}
				}, soul);
			} else {
				super.talk(soul);
			}
		}

		private void fight(Soul fencer) {
			Actor old = fencer.a;
			this.people.remove(fencer.key);
			this.life.crowd.lend(fencer);
			this.life.sport = true;
			this.foe = Fights.foe(this.s, old.key, "shock", old.look, old.where());
			this.foe.quest = "";
			Fights.tough(this.foe, 6.0F, 0.45F);
			Fights.attack(this.foe);
			this.foe.hold("staff");
			this.before = this.foe.health;
			this.health = this.s.player().getHealth();
			this.s.sound("voyage.race_go", null, 0.7F, 1.0F);
			this.to("fights");
		}

		/** It is decided. */
		private void done(boolean won) {
			this.s.threatOff();
			Fights.rest(this.s, this.foe);
			this.life.sport = false;
			Soul fencer = this.life.crowd.adopt(this.foe);
			fencer.kept = true;
			this.people.put(fencer.key, fencer);
			this.foe = null;
			fencer.act(new Stop.Acted("", "staff"));
			this.s.set("ev.duel.won", won);
			this.went(true);
			this.s.player().setHealth(Math.max(this.s.player().getHealth(), this.health));
			this.s.sound(won ? "voyage.game_done" : "voyage.game_bad", null, 0.7F, 1.0F);
			this.to("done");
		}

		@Override
		void tick() {
			Soul fencer = this.who("evfencer");

			switch (this.step) {
				case "asks" -> {
					this.call(fencer, "call", 240);

					if (this.since > 1000 && !this.s.talking()) {
						this.went(false);
						this.over = true;
					}
				}
				case "goes" -> {
					if (this.since > 900) {
						this.over = true;
					}
				}
				case "ready" -> {
					if (fencer == null || this.since > 1300) {
						this.over = true;
						return;
					}

					this.look(fencer, this.s.pos());

					if (this.since % 220 == 20) {
						this.say(fencer, this.far(fencer.a.pos()) > 9.0 ? "wait" : "draw");
					}

					if (Kit.drawn(this.s) && this.far(fencer.a.pos()) < 9.0 && Math.abs(this.s.pos().y - fencer.a.y) < 1.5 && !this.s.talking()) {
						this.fight(fencer);
					}
				}
				case "fights" -> {
					if (this.foe == null || this.s.actor(this.foe.key) != this.foe) {
						this.life.sport = false;
						this.over = true;
						return;
					}

					float now = this.s.player().getHealth();
					int time = this.s.time();

					if (this.foe.health < this.before - 1.0F && time - this.touched > 14) {
						this.touched = time;
						this.mine++;
						this.s.hint("ev.duel." + this.mine + "." + this.theirs);
						this.s.sound("voyage.race_gate", null, 0.6F, 1.0F);
					} else if (now < this.health - 0.4F && time - this.touched > 14) {
						this.touched = time;
						this.theirs++;
						this.s.hint("ev.duel." + this.mine + "." + this.theirs);
						this.s.sound("voyage.race_count", null, 0.7F, 0.8F);
						// (A blunt staff: what it takes comes back.)
						this.s.player().setHealth(Math.max(now, this.health - 0.5F));
						now = this.s.player().getHealth();
					}

					this.before = this.foe.health;
					this.health = now;

					if (this.mine >= TOUCHES || this.theirs >= TOUCHES) {
						this.done(this.mine >= TOUCHES);
					} else if (this.since > 1800 || this.far(this.foe.pos()) > 26.0) {
						this.done(this.mine > this.theirs);
					}
				}
				case "done" -> {
					if (fencer == null || this.since > 500) {
						this.over = true;
					} else if (this.since > 24 && !this.s.talking() && this.far(fencer.a.pos()) < 12.0) {
						this.to("talks");
						this.open(this.s.has("ev.duel.won") ? "won" : "lost", () -> this.over = true, fencer);
					}
				}
				default -> {
				}
			}
		}

		@Override
		void clear() {
			if (this.foe != null) {
				Fights.rest(this.s, this.foe);
				this.life.crowd.adopt(this.foe).ends = 0;
				this.foe = null;
				this.s.threatOff();
			}

			this.life.sport = false;
		}
	}
}
