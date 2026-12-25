package com.phiro.sabercraft.voyage.quest.s2;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Side;

/** Phase 34: the stone on the slope: what is to be seen there, what it has kept, and who comes up with flowers. */
public final class Grave {
	static final Vec3 STONE = new Vec3(193.6, 103.1, 146.6);
	static final Vec3 LAMP = new Vec3(193.7, 104.25, 147.8);
	private static final Vec3 FLOWERS = new Vec3(194.55, 103.4, 147.4);
	private static final Vec3 GROUND = new Vec3(195.5, 103.35, 147.8);
	/** From where the bell comes, near enough to be heard. */
	static final Vec3 BELL = new Vec3(206.0, 112.0, 164.0);
	private static final Vec3 PATH = new Vec3(204.4, 104.4, 162.6);

	private Grave() {
	}

	// --- The four looks --------------------------------------------------------------------------------------------------------

	public static void looks(Quest quest) {
		quest.stage("grave")
				.goal(s -> STONE.add(0.0, 1.3, 0.0))
				.part("stone", "s2.saw.stone")
				.part("lamp", "s2.saw.lamp")
				.part("flowers", "s2.saw.flowers")
				.part("ground", "s2.saw.ground")
				.enter(s -> {
					look(s, "stone", STONE.add(0.2, 0.75, 0.15), 0.6F, "s2.see.stone.1", "s2.see.stone.2");
					look(s, "lamp", LAMP, 0.35F, "s2.see.lamp.1", "s2.see.lamp.2");
					look(s, "flowers", FLOWERS, 0.4F, "s2.see.flowers.1", s.has("s1.knot") ? "s2.see.flowers.knot" : "s2.see.flowers.2");
					look(s, "ground", GROUND, 0.6F, "s2.see.ground.1", "s2.see.ground.2");
					whole(s);
				});
	}

	private static void look(VoyageSession s, String what, Vec3 at, float radius, String... thoughts) {
		if (s.has("s2.saw." + what)) {
			return;
		}

		Side.spot(s, "s2." + what, at).text("s2." + what).radius(radius).reach(3.4F).hold(8).then(x -> {
			x.unspot("s2." + what);
			x.set("s2.saw." + what);
			x.sound(what.equals("lamp") ? "voyage.salt_crunch" : "voyage.cloth_flap", at, 0.4F, 1.3F);
			int read = Side.think(x, thoughts);
			x.after(Math.max(1, read - 20), () -> whole(x));
		});
	}

	private static void whole(VoyageSession s) {
		if (s.has("s2.saw.stone") && s.has("s2.saw.lamp") && s.has("s2.saw.flowers") && s.has("s2.saw.ground") && !s.has("tmp.s2.all")) {
			s.set("tmp.s2.all");
			s.note("s2.grave");
			s.after(Side.think(s, "s2.see.all"), () -> s.next("s2", "grave"));
		}
	}

	// --- What it has kept ------------------------------------------------------------------------------------------------------

	public static void after(Quest quest) {
		quest.stage("echo")
				.goal(s -> Force.listening(s) ? null : STONE.add(0.0, 1.3, 0.0))
				.enter(Grave::echo)
				.tick(s -> Side.release(s, "bo", "oswin", "wenna", "oda"));

		quest.stage("bo")
				.at("cemetery.grave")
				.goal(s -> s.actor("bo") != null && s.actor("bo").quest.equals("s2") ? s.actor("bo").eye().add(0.0, 0.5, 0.0) : STONE.add(0.0, 1.3, 0.0))
				.tick(Grave::climbs);
	}

	private static Where by(VoyageSession s, double along, double beside, float yaw) {
		// (Along: out from the stone over the grave; beside: to its right as one stands before it.)
		return Side.ground(s, STONE.x + 0.848 * along + 0.53 * beside, 103.6, STONE.z + 0.53 * along - 0.848 * beside, yaw);
	}

	private static Where facing(Where where, Vec3 to) {
		return where.facing(Where.look(where.at(), to));
	}

	private static void echo(VoyageSession s) {
		Force.echo(s, "s2.grave", new Where(Where.PLANET, STONE.add(1.2, 0.7, 0.75), 0.0F), e -> {
			Where kneels = facing(by(s, 0.75, 0.95, 0.0F), STONE);
			Where lamp = facing(by(s, 1.5, -1.3, 0.0F), LAMP);
			Where digs = facing(by(s, 0.7, 1.15, 0.0F), STONE.add(1.1, 0.0, 0.7));
			Where foot = facing(by(s, 2.7, 0.7, 0.0F), STONE);
			Where shroud = new Where(Where.PLANET, by(s, 1.35, 0.0, 0.0F).at().add(0.0, 0.12, 0.0), 32.0F);
			Where spade = new Where(Where.PLANET, by(s, 1.9, 1.25, 0.0F).at(), 30.0F);
			e.music("music.voyage_oldquay");

			// She sets a stone.
			e.figure("she", "ilyra", kneels).pose(0, "she", Actor.Pose.KNEEL).act(0, "she", "hammer");
			e.sound(14, "voyage.hammer", kneels).sound(32, "voyage.hammer", kneels).sound(50, "voyage.hammer", kneels);
			e.act(66, "she", "").say(72, "she", "s2.echo.1");
			e.pose(128, "she", Actor.Pose.STAND).act(140, "she", "touch").say(144, "she", "s2.echo.2");
			e.walk(300, "she", lamp, 1.0).act(330, "she", "pour").sound(338, "voyage.water_drip", lamp).act(400, "she", "");
			e.walk(410, "she", foot, 1.0).leave(450, "she");

			// And another year somebody comes at night.
			e.sound(446, "voyage.wind_high").sound(470, "voyage.wind_plain");
			e.at(478, x -> {
				ghost(x, "s2.shroud", "shroud", shroud);
				ghost(x, "s2.spade", "spade", spade);
			});
			e.enter(480, "he", "bo", digs).pose(480, "he", Actor.Pose.KNEEL).act(490, "he", "mend").sound(496, "voyage.rope_creak", digs);
			e.at(520, x -> x.bark("me", "s2.echo.sleeve"));
			e.act(610, "he", "").say(616, "he", "s2.echo.3").say(700, "he", "s2.echo.4");
			e.at(780, x -> x.dismiss("s2.shroud")).sound(778, "voyage.salt_crunch", digs).sound(796, "voyage.salt_crunch", digs);
			e.act(790, "he", "repair").sound(824, "voyage.salt_crunch", digs).sound(846, "voyage.salt_crunch", digs).sound(868, "voyage.salt_crunch", digs);

			for (int i = 0; i < 7; i++) {
				e.at(890 + i * 32, x -> x.sound("voyage.bell", BELL, 1.6F, 0.92F));
			}

			e.pose(912, "he", Actor.Pose.STAND).act(920, "he", "listen");
			e.say(1096, "he", "s2.echo.5");
			// (And one more.)
			e.at(1160, x -> x.sound("voyage.bell_extra", BELL, 1.8F, 0.92F));
			e.pose(1184, "he", Actor.Pose.KNEEL).act(1186, "he", "cower").say(1192, "he", "s2.echo.6");
			e.lasts(1300);
			e.then(x -> {
				x.dismiss("s2.shroud");
				x.dismiss("s2.spade");
				x.next("s2", "echo");
			});
		});
	}

	private static void ghost(VoyageSession s, String key, String what, Where where) {
		Actor thing = s.cast(key, "thing:" + what + ":ghost", where);
		thing.attentive = false;
		thing.name = "";
	}

	// --- Bo --------------------------------------------------------------------------------------------------------------------

	private static void climbs(VoyageSession s) {
		Actor bo = s.actor("bo");

		if (!s.near(STONE, 26.0) || !Side.quiet(s) || s.talking()) {
			return;
		}

		if (bo == null || !bo.quest.equals("s2")) {
			if (s.age() < 50) {
				return;
			}

			bo = s.cast("bo", Side.ground(s, PATH.x, PATH.y, PATH.z, 150.0F));
			bo.hold("flower");
			bo.talk = "";
			Actor up = bo;
			s.sound("voyage.salt_crunch", bo.pos(), 0.8F, 0.8F);
			s.walk(bo, Side.ground(s, 197.6, 103.6, 149.4, 125.0F), 1.25, () -> up.act("think"));
			return;
		}

		if (!s.has("tmp.s2.bo") && (!bo.walking() && s.near(bo.pos(), 5.0) || s.near(bo.pos(), 3.0))) {
			s.set("tmp.s2.bo");
			Actor there = bo;
			// (Not into one's face, wherever one stands.)
			there.stop();
			there.act("");
			s.after(16, () -> s.talk("s2.bo", () -> {
				s.set("s2.bo");
				there.hold("");
				Side.past(s, there, facing(by(s, 1.9, 1.0, 0.0F), STONE), 1.0, () -> {
					there.pose(Actor.Pose.KNEEL);
					there.act("pray");
				});
				s.next("s2", "bo");
			}, "bo"));
		}
	}
}
