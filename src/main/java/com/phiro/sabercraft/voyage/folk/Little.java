package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Battle;

/** Phase 34: small happenings: children, a cat, a letter, a bottle in the water. */
final class Little {
	private Little() {
	}

	/** A child lost its cat; the cat is not lost at all, it says. */
	static final class Cat extends Happening {
		private Actor cat;
		private boolean told;
		private @Nullable Vec3 was;
		/** How often in a row it has not got any further. */
		private int stuck;

		Cat() {
			super("cat");
		}

		@Override
		boolean fits(VoyageSession s) {
			return s.hour() > 7.5 && s.hour() < 19.5 && s.in("area.keelhaven") && s.weather() < 0.7;
		}

		@Override
		boolean begin() {
			Place at = Happenings.near(this.s, 5.0, 30.0, false, "town.commons.play", "town.idle.10", "town.quay.south", "town.idle.1", "town.idle.9", "town.square", "town.idle.8", "town.quay.plaza");

			if (at == null || this.comes("evkid", "child:9", at, 1.5, new Stop.Acted("cry", ""), null) == null) {
				return false;
			}

			Place hides = null;

			for (int i = 0; i < 6 && hides == null; i++) {
				Place place = Happenings.round(this.s, this.life, at.at(), 14.0, 42.0);
				hides = place == null || Life.inside(place) ? null : place;
			}

			if (hides == null) {
				return false;
			}

			this.middle = at.at();
			this.cat = this.thing("evcat", "cat:3", hides.at(), hides.where().yaw() + 40.0F);
			this.cat.radius = 0.25F;
			this.cat.height = 0.42F;
			this.cat.act("sit");
			this.spot("take", hides.at().add(0.0, 0.3, 0.0), "cat", 8, this::comesAlong).radius(0.5F).reach(3.0F);
			this.to("lost");
			return true;
		}

		private void comesAlong() {
			this.unspot("take");
			this.joined = true;
			this.s.sound("voyage.cat_purr", this.cat.pos(), 0.9F, 1.0F);
			this.s.hint("ev.cat.follows");
			this.to("follows");
		}

		@Override
		void talk(Soul soul) {
			if (this.is("lost") && !this.told) {
				this.open("talk", () -> {
					if (this.chose("no")) {
						this.since = Math.max(this.since, 1000);
					} else {
						this.told = true;
						this.act(soul, "", "");
					}
				}, soul);
			} else {
				super.talk(soul);
			}
		}

		/** The cat goes after somebody. */
		private void after(Vec3 at, double near) {
			double d = this.cat.distance(at);

			if (d < near) {
				if (this.cat.walking()) {
					this.cat.stop();
				}

				this.cat.act(this.age % 200 < 120 ? "sit" : "look");
				this.cat.lookAt(at.add(0.0, 1.0, 0.0), 14.0F, true);
			} else if (this.age % 14 == 0) {
				Vec3 now = this.cat.pos();
				this.stuck = this.was != null && this.was.distanceToSqr(now) < 0.09 ? this.stuck + 1 : 0;
				this.was = now;
				// (Up to somebody; when no way leads there, as far as the nearest free ground.)
				Vec3 floor = this.stuck % 4 < 2 ? this.ground(at, 1.6) : null;
				floor = floor == null ? this.ground(now.lerp(at, 1.0 - near * 0.7 / d), 1.6) : floor;

				if (this.stuck > 6 || d > 16.0) {
					Vec3 step = Battle.watched(this.s, now) ? null : Companions.step(this.s);

					if (step != null && step.distanceTo(at) < d) {
						this.cat.at(new Where(Where.PLANET, step, Where.look(step, at)));
						this.stuck = 0;
						return;
					}
				}

				if (floor != null) {
					this.s.walk(this.cat, new Where(Where.PLANET, floor, Where.look(now, floor)), d > 6.0 ? 5.4 : 3.2, null);
				}
			}
		}

		@Override
		void tick() {
			Soul kid = this.who("evkid");

			if (kid == null) {
				this.over = true;
				return;
			}

			switch (this.step) {
				case "lost" -> {
					if (this.since % 130 == 60) {
						this.s.sound("voyage.cat_meow", this.cat.pos().add(0.0, 0.3, 0.0), 1.1F, 1.0F);
						this.cat.act(this.since % 260 == 60 ? "wash" : "sit");
					}

					if (!this.told && !kid.walker.busy() && this.since % 240 == 20) {
						this.act(kid, "cry", "");
					}

					this.call(kid, "call", 260);

					if (this.since > (this.told ? 2300 : 1400) && !this.s.talking()) {
						// It comes home when it is hungry.
						this.unspot("take");
						this.to("itself");
					}
				}
				case "follows" -> {
					this.after(this.s.pos(), 2.2);

					if (this.cat.distance(kid.a.pos()) < 11.0 && this.far(kid.a.pos()) < 9.0) {
						this.to("home");
					} else if (this.since > 1600) {
						this.to("itself");
					}
				}
				case "home" -> {
					this.after(kid.a.pos(), 1.1);
					this.look(kid, this.cat.pos());

					if (this.since == 10) {
						this.act(kid, "", "");
						kid.a.react(8, kid.a.yaw, this.s.time());
					}

					if (this.cat.distance(kid.a.pos()) < 1.6 && this.far(kid.a.pos()) < 8.0 && !this.s.talking() || this.since > 200) {
						this.went(true);
						this.s.add("c2.kind", 1);
						this.to("talks");
						this.open("found", () -> {
							this.act(kid, "wave", "");
							this.to("leaves");
						}, kid);
					}
				}
				case "itself" -> {
					this.after(kid.a.pos(), 1.1);

					if (this.cat.distance(kid.a.pos()) < 1.8 || this.since > 400) {
						this.say(kid, "itself");
						this.went(false);
						this.to("leaves");
					}
				}
				case "leaves" -> {
					if (this.since == 60) {
						this.home(kid);
					}

					this.after(kid.a.pos(), 1.0);

					if (this.since > 500) {
						this.over = true;
					}
				}
				default -> {
				}
			}
		}
	}

	/** Three children, and somebody tall who has to seek. */
	static final class Hide extends Happening {
		private static final String[] KIDS = {"evkid1", "evkid2", "evkid3"};
		private static final String[] LOOKS = {"child:6", "child:17", "child:30"};
		private final List<String> hidden = new ArrayList<>();
		private Place base;

		Hide() {
			super("hide");
		}

		@Override
		boolean fits(VoyageSession s) {
			return s.hour() > 8.5 && s.hour() < 18.0 && s.in("area.keelhaven") && s.weather() < 0.4 && s.count("c2.feared") < 8;
		}

		@Override
		boolean begin() {
			this.base = Happenings.near(this.s, 5.0, 40.0, false, "town.commons.play", "town.idle.10", "town.idle.9", "town.idle.17", "town.quay.south");

			if (this.base == null) {
				return false;
			}

			this.middle = this.base.at();

			for (int i = 0; i < 3; i++) {
				if (this.comes(KIDS[i], LOOKS[i], this.beside(this.base, (i - 1) * 0.9, i == 1 ? 0.5 : 0.0, (i - 1) * -20.0F), 3.4, new Stop.Acted("", ""), null) == null) {
					return false;
				}
			}

			this.to("asks");
			return true;
		}

		@Override
		void talk(Soul soul) {
			if (this.is("asks")) {
				Soul[] all = java.util.Arrays.stream(KIDS).map(this::who).filter(java.util.Objects::nonNull).toArray(Soul[]::new);
				this.open("talk", () -> {
					if (this.chose("yes")) {
						this.to("counts");
						this.s.fade(12, 74, 16, "ev.hide.count");
					} else {
						this.went(false);
						this.to("leaves");
					}
				}, all);
			} else if (this.is("seeks") && this.hidden.contains(soul.key)) {
				this.found(soul);
			} else {
				super.talk(soul);
			}
		}

		private void found(Soul kid) {
			this.hidden.remove(kid.key);
			kid.a.pose = Actor.Pose.STAND;
			kid.a.react(8, kid.a.yaw, this.s.time());
			this.say(kid, "found");
			this.s.sound("voyage.game_ok", null, 0.4F, 1.2F);
			int place = kid.key.charAt(5) - '1';
			this.go(kid, this.beside(this.base, (place - 1) * 0.9, place == 1 ? 0.5 : 0.0, (place - 1) * -20.0F), 3.4, "", "", null);
		}

		@Override
		void tick() {
			switch (this.step) {
				case "asks" -> {
					this.call(this.who("evkid2"), "call", 240);

					if (this.since % 90 == 30) {
						this.act(this.who(KIDS[this.s.random.nextInt(3)]), this.s.random.nextBoolean() ? "beckon" : "dance", "");
					}

					if (this.since > 1100 && !this.s.talking()) {
						this.went(false);
						this.to("leaves");
					}
				}
				case "counts" -> {
					if (this.since == 30) {
						List<Place> free = Happenings.nooks(this.s, this.life, this.middle, 7.0, 27.0);

						for (String key : KIDS) {
							Soul kid = this.who(key);

							if (kid != null && !free.isEmpty()) {
								Place at = free.removeFirst();
								free.removeIf(other -> other.at().distanceTo(at.at()) < 5.0);
								kid.walker.put(at);
								kid.a.pose = Actor.Pose.CROUCH;
								kid.a.act("");
								this.hidden.add(key);
							}
						}

						if (this.hidden.isEmpty()) {
							this.over = true;
						}
					} else if (this.since == 100) {
						this.s.hint("ev.hide.seek");
						this.to("seeks");
					}
				}
				case "seeks" -> {
					for (String key : List.copyOf(this.hidden)) {
						Soul kid = this.who(key);

						if (kid == null) {
							this.hidden.remove(key);
							continue;
						}

						kid.held = this.s.time() + 10;

						if (this.far(kid.a.pos()) < 2.7 && Sight.clear(this.s, kid.a.eye(), this.s.eye())) {
							this.found(kid);
						}
					}

					if (this.since % 120 == 70 && !this.hidden.isEmpty()) {
						// (One of them cannot keep it in.)
						Soul kid = this.who(this.hidden.get(this.s.random.nextInt(this.hidden.size())));

						if (kid != null) {
							this.s.sound("voyage.voice_high", kid.a.eye(), 0.9F, 1.35F);

							if (this.far(kid.a.pos()) < 14.0) {
								this.say(kid, "giggle");
							}
						}
					}

					if (this.hidden.isEmpty()) {
						this.to("won");
					} else if (this.since > 1500) {
						this.to("lost");
					}
				}
				case "won" -> {
					Soul kid = this.who("evkid2");

					if (this.since == 60) {
						this.s.hint("ev.hide.back");
					}

					if (kid != null && this.since % 170 == 169 && !kid.walker.busy() && this.far(kid.a.pos()) >= 8.0) {
						this.say(kid, "back");
						this.act(kid, "beckon", "");
					}

					if (kid != null && this.since > 40 && !kid.walker.busy() && this.far(kid.a.pos()) < 8.0 && !this.s.talking()) {
						this.went(true);
						this.s.add("c2.kind", 1);
						this.to("talks");
						this.open("won", () -> this.to("leaves"), kid);
					} else if (this.since > 1500) {
						this.went(true);
						this.to("leaves");
					}
				}
				case "lost" -> {
					if (this.since == 1) {
						for (String key : List.copyOf(this.hidden)) {
							Soul kid = this.who(key);

							if (kid != null) {
								this.found(kid);
							}
						}

						this.say(this.who("evkid2"), "lost");
						this.went(false);
					} else if (this.since > 160) {
						this.to("leaves");
					}
				}
				case "leaves" -> {
					if (this.since > 50) {
						this.over = true;
					}
				}
				default -> {
				}
			}
		}
	}

	/** Somebody old has a letter and broken glasses. */
	static final class Letter extends Happening {
		Letter() {
			super("letter");
		}

		@Override
		boolean fits(VoyageSession s) {
			return s.hour() > 8.0 && s.hour() < 19.0 && s.weather() < 0.5 && !s.has("ev.letter.good") && s.in("area.keelhaven");
		}

		@Override
		boolean begin() {
			for (int i = 0; i < 6; i++) {
				Place seat = Happenings.near(this.s, 6.0, 48.0, true, "town.square.seat", "town.quay.bench.seat", "town.quay.bench2.seat", "town.well.seat", "town.bastion.seat", "town.terrace.seat", "town.commons.table.seat");

				if (seat != null && !this.life.isTaken(this.s, seat, "")) {
					Soul gran = this.person("evgran", "old:20", seat);

					if (gran == null) {
						return false;
					}

					this.life.take(this.s, gran, seat);
					this.middle = seat.at();
					this.act(gran, "read", "letter");
					this.to("sits");
					return true;
				}
			}

			return false;
		}

		@Override
		void talk(Soul soul) {
			if (this.is("sits")) {
				this.to("talks");
				this.open("talk", () -> {
					if (this.chose("read")) {
						this.went(true);
						this.s.add("c2.kind", 1);
						this.to("knows");
					} else {
						this.to("sits");
					}

					this.act(soul, "read", "letter");
				}, soul);
			} else {
				super.talk(soul);
			}
		}

		@Override
		void tick() {
			Soul gran = this.who("evgran");

			if (gran == null) {
				this.over = true;
				return;
			}

			if (this.is("sits")) {
				this.call(gran, "call", 300);

				if (this.since > 1900) {
					if (!this.joined) {
						this.went(false);
					}

					this.over = true;
				}
			} else if (this.is("knows") && this.since > 500) {
				this.over = true;
			}
		}
	}

	/** Something glints at the edge of the water. */
	static final class Bottle extends Happening {
		private static final int ALL = 4;
		private Actor bottle;

		Bottle() {
			super("bottle");
		}

		@Override
		boolean fits(VoyageSession s) {
			return s.count("ev.bottle.read") < ALL && s.hour() > 5.0 && s.hour() < 21.0 && s.in("area.keelhaven") && s.pos().x > 296.0;
		}

		@Override
		boolean begin() {
			Place at = Happenings.near(this.s, 5.0, 40.0, true, "town.quay.ledge", "town.slip.middle", "town.slip.foot", "town.quay.edge", "town.quay.gate");

			if (at == null || this.s.tide() > 0.9F) {
				return false;
			}

			Vec3 floor = this.ground(at.where().step(0.6, 0.0, 0.5).at(), 0.6);
			this.middle = floor == null ? at.at() : floor;
			this.bottle = this.thing("ev.bottle", "find:bottle", this.middle, 40.0F);
			this.bottle.radius = 0.2F;
			this.bottle.height = 0.3F;
			this.spot("take", this.middle.add(0.0, 0.15, 0.0), "bottle", 14, this::read).reach(3.2F);
			this.to("lies");
			return true;
		}

		private void read() {
			this.unspot("take");
			this.drop(this.bottle);
			this.joined = true;
			int number = this.s.add("ev.bottle.read", 1);
			this.s.sound("voyage.ui_note", null, 0.8F, 1.0F);
			this.to("reads");
			this.s.talk("ev.bottle.letter" + Math.min(ALL, number), () -> {
				this.s.note("bottle" + Math.min(ALL, number));
				this.went(true);
				this.over = true;
			});
		}

		@Override
		void tick() {
			if (this.is("lies")) {
				if (this.since % 90 == 30 && this.far(this.middle) < 24.0) {
					this.s.sound("voyage.game_ok", this.middle, 0.12F, 1.9F);
				}

				// (It lies there for a while, then the water has it again.)
				if (this.since > 3000 && !Sight.seen(this.s, this.middle)) {
					this.over = true;
				}
			} else if (this.since > 40 && !this.s.talking()) {
				this.over = true;
			}
		}
	}
}
