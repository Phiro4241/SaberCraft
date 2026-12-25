package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Skies;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: small happenings: something broke, went out, got stuck. */
final class Trouble {
	private Trouble() {
	}

	/** A barrow loses its wheel; what was on it lies about. */
	static final class Cart extends Happening {
		private Actor cart;
		private final List<Actor> load = new ArrayList<>();
		private boolean helped;

		Cart() {
			super("cart");
		}

		@Override
		boolean fits(VoyageSession s) {
			return s.hour() > 6.5 && s.hour() < 18.5 && s.weather() < 0.6 && s.in("area.keelhaven");
		}

		@Override
		boolean begin() {
			Place to = Happenings.near(this.s, 7.0, 30.0, false, "town.market.mid", "town.idle.5", "town.idle.7", "town.quay.plaza", "town.idle.2", "town.quay.north", "town.market.quay", "town.square");
			Place from = to == null ? null : Happenings.round(this.s, this.life, to.at(), 13.0, 48.0);

			if (from == null || Life.inside(from)) {
				return false;
			}

			Soul carter = this.person("evcarter", "farmer:31", from);

			if (carter == null) {
				return false;
			}

			this.middle = to.at();
			this.cart = this.thing("ev.cart.barrow", "prop:handcart:1", ahead(carter.a, 1.9), carter.a.yaw + 180.0F);
			this.go(carter, to, 1.25, "push", "_", this::breaks);
			this.to("comes");
			return true;
		}

		private void breaks() {
			Soul carter = this.who("evcarter");

			if (carter == null) {
				this.over = true;
				return;
			}

			Vec3 at = this.cart.pos();
			this.middle = at;
			this.s.sound("voyage.wood_break", at, 0.9F, 1.1F);
			this.s.effect("dust", at.add(0.0, 0.3, 0.0), 1.0);
			this.cart.look = "prop:handcart:2";
			this.cart.y -= 0.1;
			carter.a.react(8, carter.a.yaw, this.s.time());
			String[] looks = {"prop:crate_small:2", "prop:sack_open:1", "prop:basket:1", "prop:crate_small:5"};
			double[][] off = {{1.3, 0.4}, {-1.25, -0.5}, {1.0, -1.4}, {-1.1, 1.0}};

			for (int i = 0; i < 4 && this.load.size() < 3; i++) {
				Where where = new Where(Where.PLANET, at, this.cart.yaw).step(off[i][0], 0.0, off[i][1]);
				Vec3 floor = this.ground(where.at(), 0.6);

				if (floor == null) {
					continue;
				}

				Actor thing = this.thing("ev.cart.load" + i, looks[i], floor, this.cart.yaw + 40.0F + i * 77.0F);
				this.load.add(thing);
				String name = "load" + i;
				this.spot(name, floor.add(0.0, 0.3, 0.0), "pick", 10, () -> {
					this.unspot(name);
					this.helped = true;
					this.joined = true;
					this.pick(thing);
				});
			}

			this.to("broke");
			this.say(carter, "broke");
		}

		private void pick(Actor thing) {
			if (this.load.remove(thing)) {
				this.drop(thing);
				this.s.sound("voyage.ui_item", thing.pos(), 0.5F, 0.8F);
				this.s.effect("dust", thing.pos(), 0.4);

				if (!this.load.isEmpty() && this.helped) {
					this.say(this.who("evcarter"), "pick");
				}
			}
		}

		@Override
		void talk(Soul soul) {
			if (this.is("broke") && !this.helped) {
				this.open("talk", () -> {
					if (this.chose("no")) {
						this.joined = true;
						this.since = Math.max(this.since, 700);
					}
				}, soul);
			} else {
				super.talk(soul);
			}
		}

		@Override
		void tick() {
			Soul carter = this.who("evcarter");

			if (carter == null) {
				this.over = true;
				return;
			}

			switch (this.step) {
				case "comes" -> {
					push(this.cart, carter.a, 1.9);

					if (this.age % 60 == 20 && carter.a.moved > 0.01F) {
						this.s.sound("voyage.cart", this.cart.pos(), 0.5F, 1.0F);
					}

					if (this.age > 1200) {
						this.over = true;
					}
				}
				case "broke" -> {
					this.call(carter, "call", 260);

					if (!carter.walker.busy() && this.since % 130 == 30) {
						this.act(carter, this.since % 260 == 30 ? "hips" : "think", "");
					}

					if (this.load.isEmpty()) {
						this.to(this.helped ? "thanks" : "mends");
					} else if (this.since > 700 && !carter.walker.busy() && this.since % 160 == 0) {
						// By himself, then.
						Actor thing = this.load.getFirst();
						Vec3 at = this.ground(thing.pos().lerp(carter.a.pos(), 0.7 / Math.max(0.8, thing.distance(carter.a.pos()))), 0.6);
						this.go(carter, at == null ? null : new Place("ev.cart", new Where(Where.PLANET, at, Where.look(at, thing.pos())), Place.Kind.STAND), 1.4, "", "", () -> {
							for (int i = 0; i < 4; i++) {
								if (thing.key.endsWith("load" + i)) {
									this.unspot("load" + i);
								}
							}

							this.pick(thing);
						});
					}
				}
				case "thanks" -> {
					if (this.far(carter.a.pos()) < 7.0 && !this.s.talking()) {
						this.open("thanks", () -> this.to("mends"), carter);
						this.went(true);
						this.s.add("c2.kind", 1);
						this.to("talks");
					} else if (this.since > 300) {
						this.went(true);
						this.to("mends");
					}
				}
				case "mends" -> {
					if (this.since == 1) {
						this.unspot("load0");

						if (!this.helped) {
							this.went(false);
						}
					}

					this.look(carter, this.cart.pos());

					if (this.since == 10) {
						this.act(carter, "hammer", "hammer");
					}

					if (this.since > 10 && this.since < 170 && this.since % 14 == 0) {
						this.s.sound("voyage.hammer", this.cart.pos(), 0.5F, 1.1F);
					}

					if (this.since == 180) {
						this.cart.look = "prop:handcart:1";
						this.cart.y += 0.1;
						Place away = Happenings.round(this.s, this.life, carter.a.pos(), 16.0, 60.0);
						this.go(carter, away, 1.25, "push", "_", () -> this.over = true);
						this.to("leaves");
					}
				}
				case "leaves" -> {
					push(this.cart, carter.a, 1.9);

					if (this.since > 900) {
						this.over = true;
					}
				}
				default -> {
				}
			}
		}
	}

	/** Two dockers and one crate: whose turn is it? */
	static final class Quarrel extends Happening {
		private Actor crate;
		private int line;

		Quarrel() {
			super("quarrel");
		}

		@Override
		boolean fits(VoyageSession s) {
			return s.hour() > 6.0 && s.hour() < 19.5 && s.in("area.keelhaven");
		}

		@Override
		boolean begin() {
			Place at = Happenings.near(this.s, 9.0, 42.0, true, "town.quay.plaza", "town.idle.15", "town.idle.11", "town.idle.16", "town.quay.south", "town.idle.12", "town.idle.14", "town.idle.5", "town.idle.17");

			if (at == null) {
				return false;
			}

			this.middle = at.at();
			Soul one = this.person("evdock1", "docker:14", this.beside(at, 1.25, 0.0, 90.0F));
			Soul two = one == null ? null : this.person("evdock2", "docker:53", this.beside(at, -1.25, 0.0, -90.0F));

			if (two == null) {
				return false;
			}

			this.crate = this.thing("ev.quarrel.crate", "crate:0", at.at(), at.where().yaw() + 12.0F);
			this.crate.solid = true;
			this.crate.radius = 0.5F;
			this.crate.height = 1.0F;
			this.to("shouts");
			return true;
		}

		@Override
		void talk(Soul soul) {
			Soul one = this.who("evdock1");
			Soul two = this.who("evdock2");

			if (!this.is("shouts") || one == null || two == null) {
				super.talk(soul);
				return;
			}

			this.s.set("tmp.ev.heads", this.s.random.nextBoolean());
			this.to("talks");
			this.open("talk", () -> {
				boolean both = this.chose("both");
				boolean first = this.chose("one");
				boolean second = this.chose("two");

				if (both || first || second) {
					this.went(true);
					this.s.add("c2.kind", 1);
					this.carry(both, first);
				} else {
					this.to("shouts");
					this.since = 700;
				}
			}, one, two);
		}

		private void carry(boolean both, boolean first) {
			Soul one = this.who("evdock1");
			Soul two = this.who("evdock2");
			this.drop(this.crate);
			this.s.sound("voyage.rope_creak", this.middle, 0.5F, 1.2F);
			Place away = Happenings.round(this.s, this.life, this.middle, 14.0, 50.0);
			this.to("leaves");
			this.go(first || both ? one : two, away, 1.15, "carry", "crate", () -> this.over = true);

			if (both) {
				this.go(two, away, 1.05, "carry", "box", null);
			} else {
				this.home(first ? two : one);
			}
		}

		@Override
		void tick() {
			Soul one = this.who("evdock1");
			Soul two = this.who("evdock2");

			if (one == null || two == null) {
				this.over = true;
				return;
			}

			if (this.is("shouts")) {
				this.look(one, two.a.pos());
				this.look(two, one.a.pos());

				if (this.since % 78 == 20 && !this.s.talking() && this.far(this.middle) < 19.0) {
					boolean turn = this.line++ % 2 == 0;
					this.say(turn ? one : two, turn ? "one" : "two");
					this.act(turn ? one : two, this.s.random.nextBoolean() ? "point" : "shrug", "");
					this.act(turn ? two : one, this.s.random.nextBoolean() ? "crossed" : "shakehead", "");
				}

				if (this.since > 1150) {
					two.a.react(2, one.a.yaw, this.s.time());
					this.say(two, "gives");
					this.went(false);
					this.carry(false, false);
				}
			} else if (this.is("leaves") && this.since > 800) {
				this.over = true;
			}
		}
	}

	/** One of the lamps of the town went out, and whoever looks after them is not as tall as she was. */
	static final class Lamp extends Happening {
		private int number;
		private Place at;

		Lamp() {
			super("lamp");
		}

		private String overlay() {
			return "town.lamp." + this.number + ".out";
		}

		@Override
		boolean fits(VoyageSession s) {
			return (s.hour() > 18.4 && s.hour() < 23.0 || s.hour() > 3.5 && s.hour() < 5.6) && s.in("area.keelhaven") && !s.has("w.town.lamps.out") && !s.has("tmp.w.town.lamps.out");
		}

		@Override
		boolean begin() {
			this.at = Happenings.near(this.s, 8.0, 40.0, true, "town.lamp.1", "town.lamp.2", "town.lamp.3", "town.lamp.4", "town.lamp.5", "town.lamp.6");

			if (this.at == null) {
				return false;
			}

			this.number = Integer.parseInt(this.at.name().substring(10));

			if (this.s.has("w." + this.overlay()) || this.s.has("tmp.w." + this.overlay())) {
				return false;
			}

			this.middle = this.at.at();

			if (this.comes("evlight", "old:12", this.beside(this.at, 0.7, -0.1, -20.0F), 1.2, new Stop.Acted("", "torch"), null) == null) {
				return false;
			}

			this.s.showNow(this.overlay(), true);
			this.s.sound("voyage.lamp_out", this.middle.add(0.0, 2.4, 0.0), 0.7F, 1.0F);
			Vec3 hand = this.at.where().step(0.0, 1.6, 1.1).at();
			this.spot("light", hand, "lamp", 40, () -> this.lit(true)).radius(0.8F).reach(4.0F);
			this.to("dark");
			return true;
		}

		private void lit(boolean good) {
			this.unspot("light");
			Vec3 head = this.at.where().step(0.0, 2.5, 1.2).at();
			this.s.showNow(this.overlay(), false);
			this.s.sound("voyage.lamp_on", head, 1.0F, 1.0F);
			this.s.effect("lampflare", head, 1.0);
			this.went(good);
			this.joined = true;
			this.to(good ? "thanks" : "leaves");
		}

		@Override
		void talk(Soul soul) {
			if (this.is("dark")) {
				this.open("talk", null, soul);
			} else {
				super.talk(soul);
			}
		}

		@Override
		void tick() {
			Soul light = this.who("evlight");

			if (light == null) {
				this.over = true;
				return;
			}

			switch (this.step) {
				case "dark" -> {
					if (!light.walker.busy()) {
						this.look(light, this.at.where().step(0.0, 0.0, 1.3).at());

						if (this.since % 200 == 60) {
							this.act(light, "stretch", "torch");
						} else if (this.since % 200 == 130) {
							this.act(light, "hips", "torch");
						}
					}

					this.call(light, "call", 280);

					if (this.since > 1500 && !this.s.talking() && !light.walker.busy()) {
						this.act(light, "light", "torch");
						this.to("alone");
					}
				}
				case "alone" -> {
					if (this.since > 60) {
						this.say(light, "alone");
						this.lit(false);
					}
				}
				case "thanks" -> {
					if (this.since > 24 && this.far(light.a.pos()) < 8.0 && !this.s.talking() && !light.walker.busy()) {
						this.s.add("c2.kind", 1);
						this.open("thanks", () -> this.over = true, light);
						this.to("talks");
					} else if (this.since > 300) {
						this.over = true;
					}
				}
				case "leaves" -> {
					if (this.since > 80) {
						this.over = true;
					}
				}
				default -> {
				}
			}
		}

		@Override
		void clear() {
			if (this.number > 0) {
				this.s.showNow(this.overlay(), false);
			}
		}
	}

	/** A gull in a net, and a fisher it has bitten twice already. */
	static final class Gull extends Happening {
		private Actor gull;
		private int cuts;

		Gull() {
			super("gull");
		}

		@Override
		boolean fits(VoyageSession s) {
			return s.hour() > 5.5 && s.hour() < 19.5 && s.in("area.keelhaven") && s.weather() < 0.7;
		}

		@Override
		boolean begin() {
			Place at = Happenings.near(this.s, 8.0, 46.0, true, "town.quay.gate", "town.quay.south", "town.idle.17", "town.quay.edge", "town.idle.13", "town.slip.top", "town.idle.20");

			if (at == null || this.person("evfisher", "fisher:8", this.beside(at, 0.9, -1.4, -25.0F)) == null) {
				return false;
			}

			this.middle = at.at();
			this.thing("ev.gull.net", "prop:net_heap:1", at.at(), at.where().yaw());
			this.gull = this.thing("ev.gull.bird", "gull:6", at.at().add(0.0, 0.28, 0.0), at.where().yaw() + 120.0F);
			this.gull.radius = 0.25F;
			this.gull.height = 0.42F;
			this.gull.act("shake");
			this.cut();
			this.to("stuck");
			return true;
		}

		private void cut() {
			this.spot("cut" + this.cuts, this.gull.pos().add(0.0, 0.2, 0.0), "cut", 26, () -> {
				this.unspot("cut" + this.cuts);
				this.cuts++;
				this.joined = true;
				this.s.sound("voyage.gull", this.gull.pos(), 1.0F, 1.2F);
				this.s.effect("dust", this.gull.pos(), 0.3);

				if (this.cuts < 3) {
					this.say(this.who("evfisher"), "bite");
					this.gull.yaw += 70.0F;
					this.cut();
				} else {
					this.fly(true);
				}
			});
		}

		private void fly(boolean good) {
			this.unspot("cut" + this.cuts);
			this.gull.act("fly");
			this.went(good);
			this.to(good ? "free" : "alone");

			if (good) {
				this.s.add("c2.kind", 1);
				this.s.after(20, () -> this.s.resonance(1));
			}
		}

		@Override
		void talk(Soul soul) {
			if (this.is("stuck")) {
				this.open("talk", null, soul);
			} else if (this.is("free") && this.since > 60) {
				this.open("free", () -> this.over = true, soul);
				this.to("talks");
			} else {
				super.talk(soul);
			}
		}

		@Override
		void tick() {
			Soul fisher = this.who("evfisher");

			if (this.is("stuck")) {
				if (this.since % 50 == 10) {
					this.gull.act(this.since % 100 == 10 ? "shake" : "call");
					this.gull.yaw += (float) (this.s.random.nextGaussian() * 25.0);
				}

				if (this.since % 110 == 40) {
					this.s.sound("voyage.gull", this.gull.pos(), 0.8F, 1.25F);
				}

				this.call(fisher, "call", 260);
				this.look(fisher, this.gull.pos());

				if (this.since % 240 == 100) {
					this.act(fisher, "hips", "");
				}

				if (this.since > 1500 && !this.s.talking()) {
					this.act(fisher, "mend", "knife");
					this.fly(false);
				}

				return;
			}

			if (this.gull != null) {
				// Off and away, in a wide bow.
				double rad = Math.toRadians(this.gull.yaw);
				double quick = Math.min(0.42, this.since * 0.012);
				this.gull.x -= Math.sin(rad) * quick;
				this.gull.z += Math.cos(rad) * quick;
				this.gull.y += Math.min(0.2, 0.03 + this.since * 0.006);
				this.gull.yaw += 1.6F;
				this.gull.driven = (float) quick;

				if (this.gull.y > this.middle.y + 34.0) {
					this.drop(this.gull);
					this.gull = null;
				}
			}

			if (this.since == 45) {
				this.say(fisher, this.is("alone") ? "alone" : "free");
			}

			if (this.since > 420 && !this.is("talks")) {
				this.over = true;
			}
		}
	}

	/** A small ship comes down with a burst pipe. */
	static final class Ship extends Happening {
		private static final String PAD = "town.dock.pad2";
		private Actor ship;
		private boolean leaks = true;

		Ship() {
			super("ship");
		}

		@Override
		boolean fits(VoyageSession s) {
			return Where.known(PAD) && s.pos().distanceTo(Where.of(PAD).at()) < 62.0 && s.hour() > 6.0 && s.hour() < 21.0 && s.tide() < 1.0F && s.weather() < 0.6;
		}

		@Override
		boolean begin() {
			Where pad = Where.of(PAD);

			if (!Skies.pad(this.s, LONGEST + 1400) || this.s.actors().stream().anyMatch(a -> a.place.equals(Where.PLANET) && a.distance(pad.at()) < 5.0)) {
				return false;
			}

			this.middle = pad.at();
			this.ship = this.thing("ev.ship", "skiff:5", pad.at().add(0.0, 90.0, 0.0), pad.yaw());
			Skies.land(this.s, this.ship, pad, this::down);
			this.to("comes");
			return true;
		}

		private void down() {
			if (this.over) {
				return;
			}

			Where at = this.ship.where();
			this.s.sound("voyage.steam", at.at(), 1.0F, 0.9F);
			this.s.effect("steam", at.step(1.8, 1.0, 0.0).at(), 2.0);
			Place out = Place.of(PAD + ".side");
			this.person("evpilot", "scientist:21", out);
			this.spot("valve", at.step(at.at().distanceTo(out == null ? at.at() : out.at()) > 1.0 && this.left(at, out) ? 1.5 : -1.5, 1.1, 0.4).at(), "valve", 60, () -> this.fixed(true)).radius(0.9F).reach(4.2F);
			this.to("leaks");
		}

		/** On which side of the ship one can stand. */
		private boolean left(Where at, @Nullable Place out) {
			return out != null && at.step(1.5, 0.0, 0.0).at().distanceTo(out.at()) < at.step(-1.5, 0.0, 0.0).at().distanceTo(out.at());
		}

		private void fixed(boolean good) {
			this.unspot("valve");
			this.leaks = false;
			this.joined = true;
			this.s.sound("voyage.lift_stop", this.ship.pos(), 0.8F, 1.3F);
			this.s.effect("steam", this.ship.pos().add(0.0, 1.2, 0.0), 1.4);
			this.went(good);

			if (good) {
				this.s.add("c2.kind", 1);
			}

			this.to(good ? "thanks" : "waits");
		}

		@Override
		void talk(Soul soul) {
			if (this.is("leaks")) {
				this.open("talk", null, soul);
			} else if (this.is("waits")) {
				this.open("alone", null, soul);
			} else {
				super.talk(soul);
			}
		}

		@Override
		void tick() {
			Soul pilot = this.who("evpilot");

			switch (this.step) {
				case "comes" -> {
					if (this.age == 30) {
						String key = this.s.pick("ev.ship.radio");

						if (key != null) {
							this.s.radio("evpilot", key);
						}
					}

					if (this.age % 4 == 0) {
						this.s.effect(this.age % 12 == 0 ? "sparks" : "steam", this.ship.pos().add(0.0, 1.0, 0.0), 1.2);
					}

					if (this.age > 1500) {
						this.over = true;
					}
				}
				case "leaks" -> {
					if (this.since % 5 == 0) {
						this.s.effect("steam", this.ship.where().step(this.since % 10 == 0 ? 1.2 : -1.2, 1.2, 0.4).at(), 0.9);
					}

					if (this.since % 60 == 10) {
						this.s.sound("voyage.steam", this.ship.pos(), 0.7F, 1.0F);
					}

					this.call(pilot, "call", 220);
					this.look(pilot, this.ship.pos());

					if (this.since % 140 == 40) {
						this.act(pilot, this.since % 280 == 40 ? "handsup" : "think", "");
					}

					if (this.since > 1000 && !this.s.talking()) {
						if (pilot != null) {
							pilot.a.react(2, pilot.a.yaw, this.s.time());
						}

						this.say(pilot, "alone");
						this.fixed(false);
					}
				}
				case "thanks" -> {
					if (pilot != null && this.far(pilot.a.pos()) < 9.0 && !this.s.talking() && this.since > 16) {
						this.open("thanks", () -> this.to("waits"), pilot);
						this.to("talks");
					} else if (this.since > 300) {
						this.to("waits");
					}
				}
				case "waits" -> {
					if (this.since == 60) {
						this.act(pilot, "repair", "wrench");
					}

					if (this.since > 240 && !this.s.talking()) {
						// Aboard, and off: he has a date.
						if (pilot != null) {
							this.s.effect("steam", pilot.a.pos().add(0.0, 1.0, 0.0), 1.6);
							this.life.crowd.gone(this.s, pilot);
						}

						Skies.leave(this.s, this.ship, Float.NaN, null);
						this.to("leaves");
					}
				}
				case "leaves" -> {
					if (this.since > 220) {
						this.over = true;
					}
				}
				default -> {
				}
			}
		}
	}
}
