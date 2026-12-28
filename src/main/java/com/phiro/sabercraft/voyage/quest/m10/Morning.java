package com.phiro.sabercraft.voyage.quest.m10;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.area.oldquay.HeightMarks;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Skies;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.m6.Supper;
import com.phiro.sabercraft.voyage.quest.m9.Dusk;

/**
 * Phase 34: the morning after it. A town one walks through, a last word from everybody, a book, a
 * door frame; in the evening supper aboard, something that was recorded, and the pages at the end.
 */
public final class Morning {
	private static final Where FOOT = Where.map(341.4, 66.0, 291.4, -108.0F);
	/** On the quay, the great lamp and the water before one: where everything stays open afterwards. */
	private static final Where AFTER = Where.map(330.0, 86.0, 261.5, -82.0F);
	private static final String STILL = "tmp.m10.evening";

	private Morning() {
	}

	/** Whether he is alive (else there is a briefcase nobody opens). */
	private static boolean hale(VoyageSession s) {
		return (s.has("c2.hale.saved") || s.has("c2.hale.found")) && !s.has("c2.hale.dead");
	}

	private static boolean home(VoyageSession s) {
		return s.has("c2.jorin.home");
	}

	public static void stages(Quest quest) {
		words(quest.stage("morning"))
				.at(s -> FOOT)
				.goal(Morning::way)
				.hour(8.6)
				.weather(0.0F)
				.tide(0.08F)
				.music("music.voyage_epilogue")
				.enter(s -> {
					Kit.hands(s, false);
					town(s);
				})
				.tick(Morning::tick)
				.part("book", "m10.book")
				.part("frame", "m10.frame")
				.until(s -> s.has("m10.book") && s.has("m10.frame") && !s.talking());

		// As long as one likes; the evening begins where the ship stands.
		words(quest.stage("late"))
				.at("house.door")
				.goal(s -> Where.of("falcon.outside").at().add(0.0, 2.0, 0.0))
				.tide(0.08F)
				.music("music.voyage_epilogue")
				.enter(Morning::town)
				.tick(Morning::tick)
				.tick(s -> {
					if (!s.has(STILL) && !s.talking() && s.near("falcon.outside", 9.0)) {
						s.set(STILL);
						s.fade(30, 40, 30, "m10.evening");
						s.after(44, s::next);
					}
				})
				.until(s -> false);

		words(quest.stage("night"))
				.at("falcon.outside")
				.goal(s -> RAMP.add(0.0, 1.6, 0.0))
				.hour(20.7)
				.tide(0.08F)
				.music("music.voyage_aboard")
				.enter(s -> {
					town(s);

					if (!s.restored()) {
						s.tp(Where.of("falcon.outside"));
					}

					s.dismiss("dax");
					s.cast("rorrak", new Where(Where.PLANET, RAMP.add(-1.9, 0.0, -1.5), 60.0F)).act("eat");
					s.cast("m31", new Where(Where.PLANET, RAMP.add(-2.9, 0.0, -0.2), 100.0F));
					s.spot("m10.supper", RAMP.add(0.0, 1.2, 0.0)).text("m10.supper").radius(1.8F).reach(4.4F);
				})
				.use("m10.supper", s -> s.talk("m10.supper", () -> {
					if (s.has("tmp.m10.sat")) {
						s.next();
					}
				}, "rorrak"))
				// (Whoever simply walks up the ramp has sat down as well.)
				.until(s -> s.on(Where.FALCON));

		quest.stage("supper")
				.at("falcon.outside")
				.silent()
				.held()
				.empty()
				.hour(20.9, true)
				.enter(s -> {
					Kit.hands(s, false);
					s.film(home(s) ? "m10.hook.home" : "m10.hook", VoyageSession::next);
				});

		quest.stage("pages")
				.at("falcon.outside")
				.silent()
				.held()
				.empty()
				.hour(5.95, true)
				.tide(0.5F)
				.weather(0.0F)
				.enter(s -> {
					Supper.glow(s, false);
					s.show("town.quay.lamp.lit", true);
					Kit.hands(s, false);
					s.film("m10.pages", x -> {
						x.set("chapter2.done");
						x.set(Skies.FREE);
						x.progress().finished = true;
						x.next();
					});
				});
	}

	// --- The town ------------------------------------------------------------------------------------------------------

	/** The ship on its pad, the ramp down (she lies there anyway; not so in a test). */
	private static void docked(VoyageSession s) {
		if (s.has("falcon.landed") && s.actor("falcon") == null) {
			Actor ship = s.cast("falcon", "falcon", Where.of("town.dock.pad"));
			ship.attentive = false;
			ship.state = 1;
		}
	}

	/** The foot of the ramp of the ship in the dock. */
	private static final Vec3 RAMP = new Vec3(315.1, 80.0, 229.1);

	/** What everybody has to say. */
	private static Quest.Stage words(Quest.Stage stage) {
		for (String who : List.of("dax", "kestrel", "rorrak", "tamsin", "mira", "oswin", "denn", "tarn", "juna", "marl", "bo", "oda", "pip", "ansa", "nurse", "corin", "stroud", "rusk", "merrit", "caro", "seventeen")) {
			stage.talk(who, "m10.end." + who);
		}

		return stage
				.talk("m31", "m10.end.rorrak")
				.talk("sefa", "m10.book")
				.talk("bexa", "m10.end.pasks")
				.talk("nilo", "m10.end.pasks")
				.talk("wenna", s -> home(s) ? "m10.end.two" : "m10.end.wenna")
				.talk("jorin", s -> s.has("tmp.m10.waits") && !s.has("m10.frame") ? "m10.frame" : "m10.end.two")
				.talk("elin", s -> s.has("tmp.m10.waits") && !s.has("m10.frame") ? "m10.frame" : "m10.end.elin")
				.talk("hale", s -> Quay.elinTaken(s) && s.has("tmp.m10.waits") ? "m10.end.arm" : "m10.end.hale")
				.use("m10.frame", s -> s.talk("m10.frame"))
				.use("m10.cups", s -> s.talk("m10.end.elin"))
				.use("m10.helmet", s -> s.talk("m10.end.helmet"));
	}

	private static Vec3 way(VoyageSession s) {
		Vec3 me = s.pos();

		if (!s.has("m10.book")) {
			Actor sefa = s.actor("sefa");
			return sefa == null ? null : me.y < 79.5 && me.z > 274.0 ? Where.of("town.slip.middle").at().add(0.0, 1.6, 0.0)
					: me.y < 85.0 && me.z > 270.0 ? Where.of("town.slip.top").at().add(0.0, 1.6, 0.0) : sefa.pos().add(0.0, 2.3, 0.0);
		} else if (me.x > 300.0 && me.z < 312.0) {
			return Where.of("town.gate.south").at().add(0.0, 1.8, 0.0);
		} else if (me.z < 322.0) {
			return Where.of("oldquay.gate").at().add(0.0, 1.8, 0.0);
		}

		return me.y < 88.0 && !s.near("house.door", 4.0) ? Where.of("house.door").at().add(0.0, 1.6, 0.0) : Where.of("house.frame").at().add(0.0, 1.5, 0.0);
	}

	private static Actor put(VoyageSession s, String key, double x, double y, double z, float yaw, String act) {
		Actor actor = s.cast(key, Where.map(x, y, z, yaw));
		actor.act(act);
		return actor;
	}

	private static void town(VoyageSession s) {
		docked(s);

		for (String overlay : List.of("town.water", "town.festive", "town.cups", "oldquay.open", "town.checkpoint.gone", "house.lit")) {
			s.show(overlay, true);
		}

		for (String overlay : List.of("town.lamps.out", "town.barricades")) {
			s.show(overlay, false);
		}

		if (s.has("c2.lamp.lit") || home(s)) {
			s.show("town.quay.lamp.lit", true);
		}

		// The foot of the slip: a boat that wants to stand upright, and somebody with wet feet.
		Quay.boat(s, "m10.boat.dry", new Vec3(345.6, 66.0, 288.0), -90.0F);
		put(s, "bo", 342.4, 65.5, 289.8, -110.0F, "laugh");

		if (s.has("c2.stroud.free")) {
			put(s, "stroud", 345.8, 65.5, 289.75, 180.0F, "push").hold("");
		}

		Vec3 wet = wet(s, new Vec3(346.5, 66.0, 294.0), 7);
		Where stands = new Where(Where.PLANET, wet == null ? new Vec3(347.5, 65.5, 289.5) : wet, -60.0F);
		s.cast("rorrak", stands).act("think");
		s.cast("m31", new Where(Where.PLANET, new Vec3(341.2, 66.0, 288.5), -60.0F));
		hatched(s);

		// The quay.
		put(s, "dax", 345.6, 87.5, 263.6, -90.0F, "lookout");
		put(s, "sefa", 338.4, 86.0, 262.6, 100.0F, "write").hold("book");
		put(s, "kestrel", 333.2, 86.0, 263.3, 172.0F, "write").hold("datapad");
		s.cast("m10.crate", "find:crate", Where.map(333.0, 86.0, 262.3, 12.0F)).attentive = false;

		if (Dusk.here(s, "tamsin")) {
			put(s, "tamsin", 348.5, 86.0, 262.5, -100.0F, "lookout").hold("rope");
		}

		family(s);

		// Between the harbour office and the long tables.
		put(s, "mira", 326.6, 86.0, 261.9, -110.0F, "think").hold("mug");

		if (!s.has("c2.oswin.dead")) {
			put(s, "oswin", 323.6, 86.0, 267.4, -60.0F, "listen");
			put(s, "denn", 313.4, 86.0, 266.2, -100.0F, "drink").hold("mug");
		} else {
			put(s, "denn", 323.6, 86.0, 267.4, 60.0F, "lookout").hold("rope");
		}

		put(s, "tarn", 310.5, 86.0, 265.3, -96.0F, "crossed");
		put(s, "marl", 319.0, 86.0, 265.2, 200.0F, "serve");
		put(s, "merrit", 316.4, 86.0, 265.0, -30.0F, "drink").hold("mug");
		put(s, "caro", 314.4, 86.0, 262.4, -80.0F, "sing").hold("lute");
		put(s, "oda", 329.4, 86.0, 266.4, -100.0F, "count");
		put(s, "pip", 326.8, 86.0, 270.2, 150.0F, "point");
		put(s, "m10.kid.1", "child:3", 326.4, 86.0, 268.7, -30.0F).pose(Actor.Pose.GROUND);
		put(s, "m10.kid.2", "child:8", 326.5, 86.0, 267.5, -50.0F).pose(Actor.Pose.GROUND);
		put(s, "juna", 321.6, 86.0, 258.5, 90.0F, "weld").hold("wrench");
		put(s, "ansa", 323.6, 86.0, 263.0, 80.0F, "drink").hold("mug");
		put(s, "bexa", 335.2, 86.0, 266.7, -8.0F, "lookout");
		put(s, "nilo", 336.3, 86.0, 266.7, 14.0F, "lookout");
		put(s, "seventeen", 311.6, 86.0, 274.8, -120.0F, "");

		if (s.has("c2.thorne.open")) {
			s.cast("nurse", "scientist:21", Where.map(338.6, 86.0, 266.9, -20.0F)).named("who.nurse").pose(Actor.Pose.GROUND).act("think");
		}

		if (s.has("c2.corin")) {
			put(s, "corin", 346.2, 86.0, 260.0, -165.0F, "count").pose(Actor.Pose.SIT);
			s.actor("corin").at(Where.of("town.quay.bench2.seat"));
		}
	}

	private static Actor put(VoyageSession s, String key, String look, double x, double y, double z, float yaw) {
		Actor actor = s.actor(key);

		if (actor == null) {
			actor = s.cast(key, look, Where.map(x, y, z, yaw));
			actor.name = "";
		}

		return actor;
	}

	/** Those round the lamp: who sits beside whom depends on nearly everything. */
	private static void family(VoyageSession s) {
		boolean elin = Quay.elinTaken(s);

		if (hale(s)) {
			Actor hale = s.cast("hale", "town.quay.bench.seat");
			hale.look = "hale:plain";
			hale.pose(Actor.Pose.SIT).hold("").act("");
		}

		if (elin && hale(s) && !s.has("m10.frame")) {
			Actor asleep = s.cast("elin", Where.of("town.quay.bench.seat").step(0.62, 0.0, 0.0));
			asleep.pose(Actor.Pose.SIT).act("sleep");
			asleep.attentive = false;
		} else {
			cups(s);
		}

		if (home(s)) {
			Actor jorin = s.cast("jorin", "jorin:bare", Where.map(342.18, 86.0, 264.8, 90.0F));
			jorin.look = "jorin:bare";
			jorin.pose(Actor.Pose.SIT).hold("").act("");
			put(s, "wenna", 342.18, 86.0, 265.95, 90.0F, "listen").pose(Actor.Pose.SIT);
		} else if (s.has("c2.jorin.deep")) {
			put(s, "wenna", 347.5, 86.0, 267.2, -100.0F, "listen").pose(Actor.Pose.GROUND);
		} else {
			put(s, "wenna", 342.18, 86.0, 265.5, 90.0F, "listen").pose(Actor.Pose.SIT);
			Endings.helmet(s, Where.map(342.0, 86.5, 264.65, 80.0F));
			s.spot("m10.helmet", new Vec3(342.0, 86.8, 264.65)).text("m10.helmet").radius(0.4F);
		}
	}

	private static void cups(VoyageSession s) {
		Actor elin = put(s, "elin", 345.9, 86.0, 267.75, 180.0F, "count");
		elin.pose(Actor.Pose.STAND);
		elin.attentive = true;
	}

	/** The great one down at the water with her young; or those who came out of the eggs, and whom they follow. */
	private static void hatched(VoyageSession s) {
		Actor rusk = put(s, "rusk", 339.7, 66.5, 288.4, -70.0F, "shrug");

		if (!Below.spared(s)) {
			for (int i = 0; i < 4; i++) {
				small(s, i, rusk.pos().add(-0.3 + i * 0.75 % 1.6, 0.0, 1.0 + i * 0.35), 150.0F + i * 24.0F);
			}

			return;
		}

		Vec3 sits = floor(s, 372.0, 296.0);
		Actor mother = s.actor("mother");

		if (mother == null) {
			mother = s.cast("mother", "crabmother", new Where(Where.PLANET, sits, 95.0F));
		}

		Below.calm(mother);
		mother.attentive = false;
		mother.act("sleep");

		for (int i = 0; i < 4; i++) {
			small(s, i, floor(s, 362.0 + i % 2 * 2.6, 290.0 + i * 3.1), 60.0F + i * 40.0F);
		}
	}

	private static void small(VoyageSession s, int n, Vec3 at, float yaw) {
		Actor crab = s.actor("m10.small." + n);

		if (crab == null) {
			crab = s.cast("m10.small." + n, "crab:small", new Where(Where.PLANET, at, yaw));
			crab.name = "";
		}

		crab.attentive = false;
		crab.safe = true;
		crab.act(n % 2 == 0 ? "wave" : "eat");
	}

	private static Vec3 floor(VoyageSession s, double x, double z) {
		return new Vec3(x, OsmaraMap.get().surface((int) Math.floor(x), (int) Math.floor(z)) + 1.0, z);
	}

	/** The nearest place where a hand of water stands. */
	private static @Nullable Vec3 wet(VoyageSession s, Vec3 near, int reach) {
		ServerLevel level = s.level(Where.PLANET);
		BlockPos origin = s.origin(Where.PLANET);
		Vec3 best = null;

		for (int x = -reach; x <= reach; x++) {
			for (int z = -reach; z <= reach; z++) {
				for (int y = -4; y <= 2; y++) {
					BlockPos at = BlockPos.containing(near.x + x, near.y + y, near.z + z);
					BlockState state = level.getBlockState(at.offset(origin));

					if (state.getValueOrElse(BlockStateProperties.WATERLOGGED, false) && level.getBlockState(at.offset(origin).above()).isAir()) {
						Vec3 stands = new Vec3(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5);

						if (best == null || stands.distanceToSqr(near) < best.distanceToSqr(near)) {
							best = stands;
						}
					}
				}
			}
		}

		return best;
	}

	private static void tick(VoyageSession s) {
		if (!s.has("tmp.m10.waits") && s.pos().z > 306.0 && !s.has("m10.frame")) {
			// They have gone ahead: somebody has to hold the knife.
			s.set("tmp.m10.waits");
			Actor elin = s.cast("elin", Where.of("house.frame").step(1.3, 0.0, 0.9));
			elin.at(Where.of("house.frame").step(1.3, 0.0, 0.9).facing(150.0F));
			elin.pose(Actor.Pose.STAND).act("look");
			elin.attentive = true;

			if (home(s)) {
				Actor jorin = s.actor("jorin");
				jorin.at(Where.of("house.frame").step(-0.9, 0.0, 0.7).facing(30.0F));
				jorin.pose(Actor.Pose.STAND).act("think");
			} else {
				elin.hold("knife");
			}

			s.spot("m10.frame", Where.of("house.frame").at().add(0.5, 1.3, 0.0)).text("m10.frame").radius(0.9F);
		}

		if (s.has("m10.frame")) {
			s.unspot("m10.frame");
		}

		if (s.has("m10.frame") && s.has("tmp.m10.waits") && s.pos().z < 318.0) {
			// Back at the lamp before one is there oneself.
			s.unset("tmp.m10.waits");
			family(s);
		}

		if (s.every("m10.waves", 220)) {
			s.sound("voyage.sea_memory", new Vec3(356.0, 66.0, 288.0), 0.9F, 0.9F + s.random.nextFloat() * 0.2F);
		} else if (s.every("m10.gulls", 800 + s.random.nextInt(900))) {
			s.sound("voyage.gull_far", s.pos().add(18.0 + s.random.nextInt(24), 14.0, s.random.nextInt(50) - 25.0), 0.5F, 0.94F + s.random.nextFloat() * 0.12F);
		}

		if (s.has("c2.jorin.deep") && s.every("m10.calls", 640)) {
			s.sound("voyage.singer_call", new Vec3(430.0, 66.0, 300.0), 2.0F, 0.8F);
		}
	}

	// --- The films ------------------------------------------------------------------------------------------------------

	public static List<Film> all() {
		return List.of(hook(false), hook(true), pages());
	}

	/** Supper; and what is on the recording where nothing should be. */
	private static Film hook(boolean home) {
		return Film.of(home ? "m10.hook.home" : "m10.hook")
				.stand("falcon:couch.1")
				.end("falcon.outside")
				.music("music.voyage_aboard")
				.shot(150, Point.at(14.7, 9.4, 27.5), Point.at(19.0, 8.0, 28.4), Point.at(15.1, 9.2, 27.6), Point.at(19.0, 8.0, 28.4))
				.fadeIn(24).without().free()
				.at(0, s -> table(s, home))
				.at(6, s -> s.actor("dax").act("serve"))
				.say(40, "dax", "m10.hook.1")
				.at(110, s -> s.actor("elin").act("laugh"))
				.shot(214, Point.at(17.7, 8.6, 28.9), Point.at(18.7, 8.5, 26.5), Point.at(17.8, 8.6, 28.6), Point.at(18.7, 8.5, 26.5))
				.fov(0.78).without().free()
				.at(0, s -> s.actor("kestrel").act("tinker"))
				.say(14, "kestrel", "m10.hook.2")
				.say(120, "kestrel", "m10.hook.3")
				.at(176, s -> s.music("none"))
				.show(190, s -> s.sound("voyage.comm_in", null, 0.9F, 1.0F))
				// Three seconds; then the ones that should not be there.
				.shot(246, Point.at(17.9, 8.3, 28.5), Point.at(18.6, 8.3, 26.6), Point.at(18.1, 8.35, 28.0), Point.at(18.6, 8.42, 26.6))
				.fov(0.7).without().free()
				.say(48, "dax", "m10.hook.4")
				.say(108, "kestrel", "m10.hook.5")
				.show(166, s -> far(s, 0))
				.show(175, s -> far(s, 1))
				.show(184, s -> far(s, 2))
				.show(193, s -> far(s, 3))
				.show(206, s -> far(s, 4))
				.show(215, s -> far(s, 5))
				.show(226, s -> far(s, 6))
				.shot(76, Point.by("dax", 0.5, 1.55, 2.1), Point.by("dax", 0.0, 1.5, 0.0), Point.by("dax", 0.4, 1.55, 1.9), Point.by("dax", 0.0, 1.5, 0.0))
				.fov(0.8).without()
				.at(0, s -> s.actor("dax").act("listen"))
				.say(12, "dax", "m10.hook.6")
				.shot(190, Point.at(17.5, 8.65, 28.8), Point.at(18.7, 8.55, 26.5), Point.at(17.8, 8.6, 28.3), Point.at(18.7, 8.55, 26.5))
				.fov(0.66).without().free()
				.at(0, s -> s.actor("kestrel").act("listen"))
				.say(12, "kestrel", "m10.hook.7")
				.shot(70, Point.by("dax", 0.5, 1.55, 2.1), Point.by("dax", 0.0, 1.5, 0.0), Point.by("dax", 0.4, 1.55, 1.9), Point.by("dax", 0.0, 1.5, 0.0))
				.fov(0.74).without()
				.say(8, "dax", "m10.hook.8")
				.shot(90, Point.at(17.4, 8.35, 28.4), Point.at(16.98, 8.0, 30.2), Point.at(17.3, 8.3, 28.6), Point.at(16.98, 8.0, 30.2))
				.fov(0.74).without().free()
				.at(0, s -> s.actor("elin").act("count"))
				.say(18, "elin", "m10.hook.9")
				.shot(180, Point.at(16.3, 8.85, 27.9), Point.at(14.73, 8.4, 29.6), Point.at(16.0, 8.75, 28.2), Point.at(14.73, 8.45, 29.6))
				.fov(0.76).without().free()
				.show(10, s -> far(s, 0))
				.show(19, s -> far(s, 1))
				.show(28, s -> far(s, 2))
				.show(37, s -> far(s, 3))
				.show(50, s -> far(s, 4))
				.show(59, s -> far(s, 5))
				.show(70, s -> far(s, 6))
				.say(100, home ? Endings.NAMED : "wenna", "m10.hook.10")
				.fadeOut(24);
	}

	/** One of the seven, far away: another tune, on the same five stones. */
	private static final float[] SECOND = {0.749F, 0.891F, 1.0F, 1.189F, 1.0F, 1.335F, 1.189F};

	private static void far(VoyageSession s, int n) {
		s.sound("voyage.tone_far", null, 0.85F, SECOND[n]);
	}

	private static void table(VoyageSession s, boolean home) {
		Supper.glow(s, true);
		s.cast("dax", Where.falcon(20.0, 7.0, 27.2, 60.0F)).pose(Actor.Pose.STAND).hold("");
		s.cast("kestrel", Where.falcon(18.7, 7.0, 26.4, 30.0F)).pose(Actor.Pose.STAND).hold("datapad");
		Actor elin = s.cast("elin", "falcon:couch.0");
		elin.pose(Actor.Pose.SIT).hold("");
		elin.attentive = false;

		if (home) {
			Actor jorin = s.cast("jorin", "jorin:bare", Where.of("falcon:couch.2"));
			jorin.look = "jorin:bare";
			jorin.named("who.jorin.named").pose(Actor.Pose.SIT).hold("mug");
			s.cast("wenna", Where.of("falcon:hold.west")).pose(Actor.Pose.STAND).hold("mug");
		} else {
			s.cast("wenna", "falcon:couch.2").pose(Actor.Pose.SIT).hold("mug");
		}

		s.cast("rorrak", "falcon:hold.east").pose(Actor.Pose.STAND).act("eat");
		s.cast("m31", "falcon:hold.ladder");

		s.cast("mira", "falcon:station.seat").pose(Actor.Pose.SIT).act("sleep");

		if (hale(s)) {
			Actor hale = s.cast("hale", "falcon:hold.south");
			hale.look = "hale:plain";
			hale.pose(Actor.Pose.STAND).hold("cup").act("drink");
		}

		if (Dusk.here(s, "tamsin")) {
			s.cast("tamsin", "falcon:hold.north").pose(Actor.Pose.STAND).act("crossed");
		}
	}

	// --- The last pages ------------------------------------------------------------------------------------------------------

	private static void page(VoyageSession s, String kind, String head, int ticks, List<String> rows) {
		CompoundTag tag = new CompoundTag();
		tag.putString("kind", kind);
		tag.putString("head", head);
		tag.putInt("ticks", ticks);
		ListTag list = new ListTag();

		for (String row : rows) {
			list.add(StringTag.valueOf(row));
		}

		tag.put("rows", list);
		s.cue("credits", tag);
	}

	/** A line of the book. */
	private static String row(String who, String what) {
		return who + "|credits." + what;
	}

	private static List<String> crew(VoyageSession s) {
		List<String> rows = new ArrayList<>();
		rows.add(row("who.dax", "dax"));
		rows.add(row("who.kestrel", "kestrel"));
		rows.add(row("who.rorrak", "rorrak"));

		if (Dusk.here(s, "tamsin")) {
			rows.add(row("who.tamsin", "tamsin"));
		}

		rows.add(row("who.mira", "mira"));

		rows.add(row("who.hale", s.has("c2.hale.dead") ? "hale.dead" : "hale"));
		return rows;
	}

	private static List<String> ashore(VoyageSession s) {
		List<String> rows = new ArrayList<>();
		rows.add(row("who.elin", "elin"));
		rows.add(row("who.wenna", s.has("c2.jorin.deep") ? "wenna.sea" : "wenna"));
		rows.add(row("who.oswin", s.has("c2.oswin.dead") ? "oswin.dead" : "oswin"));

		if (s.has("c2.corin")) {
			rows.add(row("who.corin", "corin"));
		}

		rows.add("credits.thorne|credits.thorne.to");
		return rows;
	}

	/** A point before the door frame's boards. */
	private static Point frame(double x, double y, double out) {
		return Point.at(HeightMarks.at(x, y, out));
	}

	private static Film pages() {
		return Film.of("m10.pages")
				.stand("town.quay")
				.end(s -> AFTER)
				.music("music.voyage_credits")
				// Low over the first water; far away the great lamp.
				.shot(210, Point.at(423.0, 58.4, 315.6), Point.at(345.0, 71.0, 264.0), Point.at(419.0, 60.6, 313.6), Point.at(345.0, 72.0, 264.0))
				.free().without().fadeIn(50)
				.show(40, s -> page(s, "title", "credits.chapter", 160, List.of("credits.title|")))
				.fadeOut(12)
				// Along the quay, where the lamps still burn.
				.shot(250, Point.at(352.0, 91.0, 275.0), Point.at(330.0, 88.0, 262.0), Point.at(338.0, 91.0, 275.0), Point.at(316.0, 88.0, 262.0))
				.free().without().fadeIn(12)
				.show(12, s -> page(s, "book", "credits.book", 226, crew(s)))
				.fadeOut(12)
				// The Old Quay.
				.shot(250, Point.at(300.6, 89.4, 338.6), Point.at(294.0, 90.0, 352.0), Point.at(305.4, 90.6, 337.6), Point.at(295.0, 90.6, 352.0))
				.free().without().fadeIn(12)
				.show(12, s -> page(s, "book", "credits.book", 226, ashore(s)))
				.fadeOut(12)
				// The frame.
				.shot(230, frame(0.0, 1.4, 2.7), frame(0.0, 1.3, 0.0), frame(0.0, 1.36, 1.5), frame(0.0, 1.3, 0.0))
				.free().fov(0.86).without().fadeIn(12)
				.show(12, s -> page(s, "book", "credits.book", 206, List.of("credits.others|credits.others.to", row("credits.jorin", "jorin." + Endings.ended(s)), "me|credits.back")))
				.fadeOut(12)
				// Up, past the lamp, to where somebody answered.
				.shot(360, Point.at(360.0, 90.0, 282.0), Point.at(344.5, 95.0, 264.0), Point.at(366.0, 104.0, 290.0), Point.at(344.0, 126.0, 262.0))
				.free().without().fadeIn(16)
				.show(20, s -> page(s, "line", "credits.for", 130, List.of()))
				.show(176, s -> page(s, "credit", "", 160, List.of()))
				.show(290, s -> far(s, 0))
				.show(302, s -> far(s, 5))
				.fadeOut(30);
	}
}
