package com.phiro.sabercraft.voyage.folk;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.VoyageSession;

/** Phase 34: small happenings of the evening and the night. */
final class Late {
	private Late() {
	}

	/** Somebody in his nightshirt before his own door. */
	static final class Locked extends Happening {
		private Place door;
		private int knocks;

		Locked() {
			super("locked");
		}

		@Override
		boolean fits(VoyageSession s) {
			return (s.hour() > 21.5 || s.hour() < 4.5) && (s.in("area.keelhaven") || s.in("area.uppertown")) && s.weather() < 0.8;
		}

		@Override
		boolean begin() {
			this.door = Happenings.near(this.s, 7.0, 48.0, true, "town.house3.door", "upper.house2.door", "town.house8.door", "town.house1.door");

			if (this.door == null) {
				return false;
			}

			this.middle = this.door.at();

			if (this.person("evlocked", "man:33", this.door) == null) {
				return false;
			}

			this.knocks();
			this.to("waits");
			return true;
		}

		private void knocks() {
			// (The mark stands before the door and looks at it.)
			Vec3 at = this.door.where().step(0.0, 1.35, 1.0).at();
			this.spot("knock", at, "knock", 0, () -> {
				this.joined = true;
				this.knocks++;

				for (int i = 0; i < 3; i++) {
					this.s.after(i * 5, () -> this.s.sound("voyage.hammer", at, 0.45F, 0.62F));
				}

				if (this.knocks >= 3) {
					this.unspot("knock");
					this.to("opens");
				} else {
					String key = this.s.pick("ev.locked.wife" + this.knocks);

					if (key != null) {
						this.s.after(28, () -> this.s.bark("evwife", key));
					}
				}
			}).radius(0.8F);
		}

		@Override
		void talk(Soul soul) {
			if (this.is("waits")) {
				this.open("talk", null, soul);
			} else {
				super.talk(soul);
			}
		}

		@Override
		void tick() {
			Soul man = this.who("evlocked");

			if (man == null) {
				this.over = true;
				return;
			}

			switch (this.step) {
				case "waits" -> {
					this.call(man, "call", 260);

					if (this.since % 160 == 40) {
						this.act(man, this.since % 320 == 40 ? "knock" : "warm", "_");
					}

					if (this.since > 1500 && !this.s.talking()) {
						this.unspot("knock");
						this.s.sound("voyage.door_wood", this.middle, 0.7F, 1.0F);
						this.say(man, "alone");
						this.went(false);
						this.to("in");
					}
				}
				case "opens" -> {
					if (this.since == 40) {
						this.s.sound("voyage.door_wood", this.middle, 0.8F, 1.0F);
						this.open("door", () -> {
							this.went(true);
							this.s.add("c2.kind", 1);
							this.to("in");
						}, man);
						this.to("talks");
					}
				}
				case "in" -> {
					if (this.since > 25) {
						this.over = true;
					}
				}
				default -> {
				}
			}
		}
	}

	/** Somebody sings, and does not know the way home. */
	static final class Singer extends Happening {
		private Place home;
		private boolean waits;

		Singer() {
			super("singer");
		}

		@Override
		boolean fits(VoyageSession s) {
			return (s.hour() > 20.3 || s.hour() < 1.5) && s.in("area.keelhaven") && s.weather() < 0.8;
		}

		@Override
		boolean begin() {
			Place at = Happenings.near(this.s, 6.0, 40.0, false, "town.idle.18", "town.idle.7", "town.quay.plaza", "town.idle.5", "town.square", "town.idle.8", "town.quay.north", "town.idle.9");

			if (at == null || this.comes("evsinger", "docker:77", at, 0.9, new Stop.Acted("sing", "mug"), null) == null) {
				return false;
			}

			this.middle = at.at();
			this.home = Happenings.near(this.s, 0.0, 70.0, false, "town.house8.door", "town.house3.door", "town.house1.door", "town.gate.south", "town.house5.door");

			for (int i = 0; i < 6 && (this.home == null || this.home.at().distanceTo(at.at()) < 18.0); i++) {
				this.home = Happenings.near(this.s, 0.0, 70.0, false, "town.house8.door", "town.house3.door", "town.house1.door", "town.gate.south", "town.house5.door");
			}

			this.to("sings");
			return this.home != null;
		}

		private void walk(Soul singer) {
			this.waits = false;
			this.go(singer, this.home, 1.15, "sing", "mug", () -> this.to("there"));
		}

		@Override
		void talk(Soul soul) {
			if (this.is("sings")) {
				this.open("talk", () -> {
					if (this.chose("home")) {
						this.to("goes");
						this.walk(soul);
					} else if (this.chose("hush")) {
						this.went(false);
						this.to("sulks");
					} else {
						this.joined = false;
						this.act(soul, "sing", "mug");
					}
				}, soul);
			} else if (this.is("goes")) {
				if (soul.walker.busy()) {
					Talks.halt(soul, this.s.time() + 20);
				}

				this.waits = true;
				super.talk(soul);
			} else {
				super.talk(soul);
			}
		}

		@Override
		void tick() {
			Soul singer = this.who("evsinger");

			if (singer == null) {
				this.over = true;
				return;
			}

			switch (this.step) {
				case "sings" -> {
					if (this.since % 210 == 60 && !this.s.talking()) {
						if (!singer.walker.busy()) {
							this.act(singer, "sing", "mug");
						}

						this.say(singer, "song");
					}

					if (this.since > 1800 && !this.s.talking()) {
						if (!this.joined) {
							this.went(false);
						}

						this.over = true;
					}
				}
				case "goes" -> {
					this.middle = singer.a.pos();
					double d = this.far(singer.a.pos());

					if (!this.waits && d > 10.0 && singer.walker.busy()) {
						// Not alone.
						singer.walker.elsewhere();
						singer.a.stop();
						this.waits = true;
						this.act(singer, "beckon", "mug");
						this.say(singer, "wait");
					} else if (this.waits && d < 5.0 && singer.held < this.s.time() && !this.s.talking()) {
						this.walk(singer);
					} else if (!this.waits && !singer.walker.busy() && this.since % 40 == 39 && this.is("goes")) {
						this.walk(singer);
					}

					if (this.since % 230 == 100 && !this.waits) {
						this.say(singer, "song");
					}

					if (this.since > 2200) {
						this.over = true;
					}
				}
				case "there" -> {
					if (this.far(singer.a.pos()) < 9.0 && !this.s.talking()) {
						this.went(true);
						this.s.add("c2.kind", 1);
						this.to("talks");
						this.open("home", () -> this.over = true, singer);
					} else if (this.since > 300) {
						this.over = true;
					}
				}
				case "sulks" -> {
					if (this.since > 40) {
						this.over = true;
					}
				}
				default -> {
				}
			}
		}
	}
}
