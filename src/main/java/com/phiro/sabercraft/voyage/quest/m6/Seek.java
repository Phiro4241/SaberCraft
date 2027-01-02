package com.phiro.sabercraft.voyage.quest.m6;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Sit;

/**
 * Phase 34: hide and seek, as one of the two who play it. Four places to creep into; nobody can lose.
 * Whoever answers the whistle gives themselves away, and is remembered for it ({@code c2.whistled}).
 *
 * <p>{@code tmp.seek}: 1 he counts, 2 he looks, 3 he waits for an answer, 4 it is over.
 */
public final class Seek {
	/** A place to hide: what one points at, where one sits then, where he stands with his back to it. */
	private record Hide(String id, Vec3 at, Where seat, Where near) {
	}

	private static final List<Hide> HIDES = List.of(
			new Hide("stairs", new Vec3(288.7, 85.55, 354.2), Where.map(287.75, 85.0, 354.2, -90.0F), Where.map(290.9, 85.0, 355.2, -70.0F)),
			new Hide("table", new Vec3(308.3, 85.45, 356.5), Where.map(308.4, 85.0, 355.9, 62.0F), Where.map(304.3, 85.0, 358.4, 90.0F)),
			new Hide("kitchen", new Vec3(302.4, 85.5, 365.7), Where.map(302.6, 85.0, 365.7, 170.0F), Where.map(302.2, 85.0, 361.2, 180.0F)),
			new Hide("pantry", new Vec3(288.8, 85.5, 363.5), Where.map(288.3, 85.0, 363.6, -120.0F), Where.map(290.5, 85.0, 361.2, -90.0F)));
	private static final Where WALL = Where.map(296.45, 85.0, 354.75, 180.0F);
	private static final Where SHOES = Where.map(295.9, 85.0, 357.4, -110.0F);
	private static final int COUNTS = 470;

	private Seek() {
	}

	public static void enter(VoyageSession s) {
		Small.shrink(s);
		s.showNow("house.night22", true);
		// (The cup of today does not stand on the table of that evening.)
		s.dismiss("m6.cup");
		Kit.hands(s, false);

		if (s.has("m6.whistled")) {
			s.fade(0, 14, 16, "");
			s.after(4, () -> begins(s));
		} else {
			s.film("m6.whistle", x -> {
				x.set("m6.whistled");
				begins(x);
			});
		}
	}

	private static Actor boy(VoyageSession s) {
		Actor boy = s.actor("m6.boy");

		if (boy == null) {
			boy = s.cast("m6.boy", "child:2", Where.map(294.2, 85.0, 359.4, 90.0F));
			boy.named("who.m6.boy");
		}

		boy.attentive = false;
		return boy;
	}

	private static void begins(VoyageSession s) {
		s.dismiss("m6.small");
		Actor boy = boy(s);
		boy.at(Where.map(294.2, 85.0, 359.4, 90.0F));
		boy.pose(Actor.Pose.STAND).act("beckon");
		s.after(4, () -> s.bark("m6.boy", "m6.whistle.8"));
		s.after(66, () -> {
			boy.act("");
			s.walk(boy, WALL, 2.6, () -> {
				boy.act("cry");
				s.bark("m6.boy", "m6.seek.1");
				s.count("tmp.seek", 1);
			});
		});
		s.after(120, () -> s.hint("m6.seek.hint"));

		for (int i = 0; i < HIDES.size(); i++) {
			int n = i;
			s.spot("m6.hide." + HIDES.get(i).id, HIDES.get(i).at).text("m6.hide").radius(1.0F).reach(2.8F).then(x -> hides(x, n));
		}
	}

	private static void hides(VoyageSession s, int which) {
		HIDES.forEach(hide -> s.unspot("m6.hide." + hide.id));
		s.count("tmp.hid", which + 1);
		s.sound("voyage.cloth_flap", null, 0.6F, 1.5F);
		Sit.down(s, HIDES.get(which).seat);
		s.after(30, () -> s.sound("voyage.breath", null, 0.5F, 1.7F));

		// (Nobody has to sit there until twenty-nine.)
		if (s.count("tmp.t") < COUNTS - 90) {
			s.count("tmp.t", COUNTS - 90);
		}
	}

	public static void tick(VoyageSession s) {
		Actor boy = s.actor("m6.boy");

		if (boy == null) {
			return;
		}

		if (s.every("m6.far", 210)) {
			s.sound("voyage.children_far", new Vec3(294.0, 87.0, 374.0), 0.7F, 1.0F);
		}

		int state = s.count("tmp.seek");

		if (state == 1) {
			int t = s.add("tmp.t", 1);

			if (t % 15 == 0 && t > 60) {
				s.sound("voyage.voice_high", boy.eye(), 0.35F, 0.95F);
			}

			if (t == 210) {
				s.bark("m6.boy", "m6.seek.2");
			} else if (t == 330 && s.count("tmp.hid") == 0) {
				s.bark("me", "m6.seek.hurry");
			} else if (t >= COUNTS) {
				s.count("tmp.seek", 2);
				boy.act("");
				boy.yaw = 0.0F;
				s.bark("m6.boy", "m6.seek.3");
				s.after(44, () -> {
					if (s.count("tmp.hid") > 0) {
						looks(s, boy, HIDES.get(s.count("tmp.hid") - 1));
					} else {
						caught(s, boy);
					}
				});
			}
		} else if (state == 3 && s.left("m6.waits") == 0) {
			// He gives up.
			s.count("tmp.seek", 4);
			s.unspot("m6.whistle");
			s.bark("m6.boy", "m6.seek.9");
			boy.act("shrug");
			s.after(56, () -> tells(s, boy));
		}

		if (state == 3 && s.left("m6.waits") == 150) {
			s.sound("voyage.whistle_song", boy.eye(), 0.9F, 1.0F);
		}
	}

	/** Behind the clock; among the shoes; and then right before the place where somebody holds their breath. */
	private static void looks(VoyageSession s, Actor boy, Hide hide) {
		boy.yaw = 180.0F;
		boy.act("lookout");
		s.bark("m6.boy", "m6.seek.4");
		s.after(66, () -> {
			boy.act("");
			s.walk(boy, SHOES, 1.8, () -> {
				boy.act("point");
				s.bark("m6.boy", "m6.seek.5");
				s.after(96, () -> {
					boy.act("");
					s.walk(boy, hide.near, 1.7, () -> stands(s, boy, hide));
				});
			});
		});
	}

	private static void stands(VoyageSession s, Actor boy, Hide hide) {
		boy.act("crossed");
		s.bark("m6.boy", "m6.seek.6");
		s.sound("voyage.heartbeat", null, 0.5F, 1.4F);
		s.after(80, () -> {
			boy.act("whistle");
			s.sound("voyage.whistle_song", boy.eye(), 1.0F, 1.0F);
			s.timer("m6.waits", 300);
			s.count("tmp.seek", 3);
			Vec3 front = hide.seat.step(0.0, 0.55, 1.0).at();
			s.spot("m6.whistle", front).text("m6.whistle").radius(1.4F).reach(3.0F).then(x -> answers(x, boy));
		});
	}

	/** One gives oneself away. */
	private static void answers(VoyageSession s, Actor boy) {
		s.unspot("m6.whistle");
		s.count("tmp.seek", 4);
		s.set("c2.whistled");
		s.sound("voyage.whistle_try", null, 1.0F, 1.2F);
		s.after(22, () -> {
			boy.act("laugh");
			boy.yaw = Where.look(boy.pos(), s.pos());
			s.bark("m6.boy", "m6.seek.8");
		});
		s.after(84, () -> tells(s, boy));
	}

	private static void caught(VoyageSession s, Actor boy) {
		s.count("tmp.seek", 4);
		HIDES.forEach(hide -> s.unspot("m6.hide." + hide.id));
		Vec3 to = s.pos();
		Vec3 way = boy.pos().subtract(to).normalize();
		s.walk(boy, Where.map(to.x + way.x * 1.1, to.y, to.z + way.z * 1.1, 0.0F), 3.4, () -> {
			boy.yaw = Where.look(boy.pos(), s.pos());
			boy.act("laugh");
			s.bark("m6.boy", "m6.seek.7");
			s.after(60, () -> tells(s, boy));
		});
	}

	/** What he says then, down on one knee, so that they are of one height. */
	private static void tells(VoyageSession s, Actor boy) {
		boy.yaw = Where.look(boy.pos(), s.pos());
		boy.act("");
		boy.pose(Actor.Pose.KNEEL);
		s.after(16, () -> s.bark("m6.boy", "m6.seek.10"));
		s.after(120, () -> s.bark("me", "m6.seek.11"));
		s.after(190, () -> s.bark("m6.boy", "m6.seek.12"));
		s.after(252, () -> s.next("m6", "seek"));
	}

	public static void leave(VoyageSession s) {
		Sit.up(s);
		Small.grow(s);
		s.dismiss("m6.boy");
		s.dismiss("m6.small");
		s.showNow("house.night22", false);
	}
}
