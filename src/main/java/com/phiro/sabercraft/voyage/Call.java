package com.phiro.sabercraft.voyage;

import java.util.Comparator;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.fight.Boss;
import com.phiro.sabercraft.voyage.fight.Fx;

/**
 * Phase 34: the call over the comlink ({@code up.call}, sold by a trader): once a day the ship
 * comes in low over the player and fires at whoever is after them there. A mission that has no use
 * for it sets {@code call.off} (nobody answers).
 *
 * <p>The client asks with {@code call} (the key of the hand lamp while sneaking).
 */
public final class Call implements Feature {
	static final String OWN = "up.call";
	private static final double REACH = 28.0;
	private static final int MOST = 6;
	/** How long the ship needs until it is over the player. */
	private static final int COMING = 34;

	@Override
	public boolean action(VoyageSession s, String action, String text, CompoundTag data) {
		if (!action.equals("call")) {
			return false;
		}

		if (s.has(OWN) && !s.filming() && !s.talking() && !s.failing() && s.actor("call.ship") == null) {
			String no = refused(s);

			if (no == null) {
				come(s);
			} else if (no.isEmpty()) {
				s.sound("story.radio", null, 0.5F, 0.7F);
			} else {
				s.radio("dax", no);
			}
		}

		return true;
	}

	/** Why not (what is answered, empty: nothing at all), or null. */
	private static @Nullable String refused(VoyageSession s) {
		if (s.has("call.off") || !s.on(Where.PLANET) && !s.on(Where.FALCON)) {
			return "";
		}

		if (s.on(Where.FALCON)) {
			return "call.aboard";
		}

		if (!s.zone("in.").isEmpty()) {
			return "call.roof";
		}

		if (s.count("call.day") == s.progress().day) {
			return "call.today";
		}

		return targets(s).isEmpty() ? "call.whom" : null;
	}

	/** Who is after the player out here, the nearest first. */
	private static List<Actor> targets(VoyageSession s) {
		Vec3 at = s.pos();
		return s.actors().stream().filter(actor -> actor.side == Actor.Side.ENEMY || actor.side == Actor.Side.WILD && actor.brain != null)
				.filter(actor -> !actor.down() && !actor.hidden && !actor.safe && actor.pos().distanceTo(at) < REACH).sorted(Comparator.comparingDouble(actor -> actor.distance(at))).limit(MOST).toList();
	}

	private static void come(VoyageSession s) {
		s.progress().counts.put("call.day", s.progress().day);
		s.radio("dax", "call.yes." + (1 + s.progress().day % 3));
		s.after(26, () -> s.asQuest("", () -> pass(s)));
	}

	/** It comes from where it stands, over the player and away. */
	private static void pass(VoyageSession s) {
		Vec3 at = s.pos();
		Vec3 way = new Vec3(at.x - 318.0, 0.0, at.z - 224.0);
		way = way.length() < 40.0 ? Vec3.directionFromRotation(0.0F, s.player().getYRot()) : way.normalize();
		Vec3 from = at.subtract(way.scale(120.0));
		Vec3 to = at.add(way.scale(150.0));
		double low = at.y + 17.0;

		for (int i = -60; i <= 70; i += 10) {
			Vec3 under = at.add(way.scale(i));

			if (under.x > 1.0 && under.z > 1.0 && under.x < 767.0 && under.z < 767.0) {
				low = Math.max(low, OsmaraMap.get().surface((int) under.x, (int) under.z) + 12.0);
			}
		}

		Actor ship = s.cast("call.ship", "falcon", Where.map(from.x, low + 34.0, from.z, Where.look(from, to)));
		ship.attentive = false;
		ship.safe = true;
		ship.ride(Track.flight(from.x, low + 34.0, from.z).to(COMING, at.x, low, at.z).to(38, to.x, low + 62.0, to.z), () -> s.remove(ship));
		s.sound("voyage.falcon_start", at, 0.7F, 1.25F);
		s.after(COMING - 12, () -> s.sound("voyage.freighter_pass", at, 1.0F, 1.1F));
		s.after(COMING - 7, () -> s.asQuest("", () -> fire(s, ship)));
	}

	private static void fire(VoyageSession s, Actor ship) {
		int turn = 0;

		for (Actor target : targets(s)) {
			int wait = 1 + turn++ * 4;
			s.after(wait, () -> {
				s.sound("ship.falcon.laser", ship.pos(), 1.0F, 0.95F + (float) Math.random() * 0.1F);
				Fx.draw(s, "bolt", ship.pos().add(0.0, -0.6, 0.0), target.pos().add(0.0, 0.4, 0.0), 3.0, 4, 0xFF7A4A);
			});
			s.after(wait + 4, () -> {
				Vec3 at = target.pos();
				s.effect("blast", at.add(0.0, 0.2, 0.0), 1.6);
				s.effect("dust", at, 2.2);
				s.effect("debris", at, 1.0);
				s.sound("ship.small_blast", at, 0.9F, 1.0F);
				s.shake(0.35, 8);
				Fights.hit(s, target, new Brain.Hit(Brain.Kind.BLAST, target.brain instanceof Boss ? 5.0F : 24.0F, ship.pos(), true));
			});
		}
	}
}
