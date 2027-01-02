package com.phiro.sabercraft.voyage.fight;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Brain;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Spot;
import com.phiro.sabercraft.voyage.VoyageSession;

/** Phase 34: what goes on in every tick of a session's fights, and what the screen is told of them. */
public final class Battle {
	private static final String BEHIND = "fight.takedown";

	private Battle() {
	}

	public static void tick(VoyageSession s) {
		FightData d = FightData.of(s);
		d.measure();
		d.follow(s);
		d.friends = false;

		for (Actor actor : s.actors()) {
			if (actor.side == Actor.Side.FRIEND && actor.brain != null && !actor.safe && !actor.down() && actor.place.equals(s.place())) {
				d.friends = true;
				break;
			}
		}

		if (s.filming()) {
			d.truceUntil = Math.max(d.truceUntil, s.time() + 24);
			Strikes.brace(s, false);
		}

		Bolts.tick(s);
		Waves.tick(s);
		SaberThrow.tick(s);
		Focus.tick(s);
		Healing.tick(s);
		Ashore.tick(s);
		d.settle(s);

		for (Squad squad : List.copyOf(d.squads.values())) {
			squad.tick(s);
		}

		boolean bare = s.has("tmp.fists");

		if (bare && Kit.drawn(s)) {
			// No blade lights now, whatever the hand reaches for.
			Kit.hands(s, false);
		} else if (!bare && d.bare && s.threatened()) {
			Kit.hands(s, true);
		}

		d.bare = bare;
		boolean drawn = Kit.drawn(s);

		if (drawn && !d.drawn && !s.filming()) {
			Jaw.blade(s);
		}

		d.drawn = drawn;

		if (s.time() % 3 == 0) {
			seenNow(s, d);
			behind(s, d);
			tell(s, d);
			music(s, d);
		}

		if (d.bossActor != null && (s.actor(d.bossActor.key) != d.bossActor)) {
			d.bossActor = null;
			d.boss = null;
		}

		Vec3 me = s.pos();
		me = me.y < -12.0 ? null : me;

		if (me == null && !s.failing() && !s.filming()) {
			s.fail("fail.fall");
		}
	}

	// --- Stealth ------------------------------------------------------------------------------------------------

	private static void seenNow(VoyageSession s, FightData d) {
		float most = 0.0F;

		for (Squad squad : d.squads.values()) {
			for (Foe foe : squad.men) {
				if (foe.actor.side != Actor.Side.ENEMY || foe.actor.down() || !foe.actor.place.equals(s.place())) {
					continue;
				}

				most = Math.max(most, foe.awake() ? 1.0F : Math.min(0.99F, foe.suspicion));
			}
		}

		d.seen = most;
	}

	public static float seen(VoyageSession s) {
		return FightData.of(s).seen;
	}

	/** Whether the player looks at that place now. */
	public static boolean watched(VoyageSession s, Vec3 at) {
		Vec3 to = at.add(0.0, 1.0, 0.0).subtract(s.eye());
		return to.length() < 60.0 && to.normalize().dot(s.player().getLookAngle()) > 0.5
				&& (open(s, at.add(0.0, 1.0, 0.0)) || open(s, at.add(0.0, 1.75, 0.0)));
	}

	/** Whether somebody who stands there can be on the player's screen now, however wide the picture is (and wider than that, for who turns round quickly). */
	public static boolean pictured(VoyageSession s, Vec3 at) {
		Vec3 to = at.add(0.0, 1.0, 0.0).subtract(s.eye());
		return to.length() < 72.0 && (to.length() < 3.0 || to.normalize().dot(s.player().getLookAngle()) > 0.2)
				&& (open(s, at.add(0.0, 1.0, 0.0)) || open(s, at.add(0.0, 1.75, 0.0)) || open(s, at.add(0.0, 0.3, 0.0)));
	}

	/** Whether the player could see that point from here (through panes, and past what one only bumps into). */
	private static boolean open(VoyageSession s, Vec3 at) {
		return s.level().clip(new ClipContext(s.world(s.eye()), s.world(at), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, s.player())).getType() == HitResult.Type.MISS;
	}

	/** One who suspects nothing, from behind: the use key takes them down. */
	private static void behind(VoyageSession s, FightData d) {
		Foe found = null;
		double best = 2.5;

		if (!s.filming() && !s.talking()) {
			for (Squad squad : d.squads.values()) {
				for (Foe foe : squad.men) {
					Actor a = foe.actor;
					double off = a.distance(s.pos());

					if (off < best && foe instanceof Soldier && a.side == Actor.Side.ENEMY && !a.safe && !a.down() && foe.unaware()
							&& Math.abs(Mth.wrapDegrees(Body.yaw(s.pos().x - a.x, s.pos().z - a.z) - a.yaw)) > 105.0F) {
						best = off;
						found = foe;
					}
				}
			}
		}

		if (found == null) {
			if (s.spot(BEHIND) != null) {
				s.unspot(BEHIND);
			}

			return;
		}

		Foe foe = found;
		Vec3 at = foe.actor.pos().add(0.0, foe.actor.height * 0.7, 0.0);
		Spot spot = new Spot(BEHIND, s.place(), at).text("takedown").radius(0.75F).reach(2.6F).then(session -> takedown(session, foe));
		s.asQuest("", () -> s.spot(spot));
	}

	private static void takedown(VoyageSession s, Foe foe) {
		Actor a = foe.actor;

		if (a.down() || !foe.unaware()) {
			return;
		}

		s.unspot(BEHIND);
		FightData.of(s).count("takedown");
		Squad squad = foe.squad;
		Squad.Alarm alarm = squad.alarm;
		foe.then(s);
		a.react(5, Body.yaw(s.pos().x - a.x, s.pos().z - a.z), s.time());
		a.health = 0.0F;
		s.fall(a);
		a.held = "";
		a.state = 0;
		squad.alarm = alarm;
		s.sound("story.body_fall", a.pos(), 0.45F, 0.9F);
		Fx.send(s, "takedown", a.eye(), a.id);
		Fights.noise(s, a.pos(), 3.0);
	}

	// --- Groups ------------------------------------------------------------------------------------------------------

	public static void regroup(Foe foe, String group) {
		Squad old = foe.squad;

		if (old.id.equals(group)) {
			return;
		}

		old.men.remove(foe);
		old.size--;
		Squad squad = old.data.squad(group);
		foe.squad = squad;
		squad.men.add(foe);
		squad.size++;

		if (old.size <= 0) {
			old.data.squads.remove(old.id);
		}
	}

	public static List<Vec3> cover(VoyageSession s, Vec3 at, double radius) {
		List<Vec3> near = new ArrayList<>();

		for (Vec3 mark : FightData.of(s).cover) {
			if (mark.distanceToSqr(at) < radius * radius) {
				near.add(mark);
			}
		}

		return near;
	}

	public static void throwBlade(VoyageSession s) {
		SaberThrow.use(s);
	}

	// --- The player is hurt --------------------------------------------------------------------------------------------

	/** Anything took health from the player: from where (the screen shows it). */
	public static void hurt(VoyageSession s, DamageSource source, float taken) {
		FightData d = FightData.of(s);
		d.damage += taken;
		d.healing = d.healing > 0 && d.healing < 22 ? 0 : d.healing;
		Vec3 from = d.hurtFrom;
		d.hurtFrom = null;

		if (from == null && source.getSourcePosition() != null) {
			from = s.local(source.getSourcePosition());

			// A bolt: from where it was shot.
			if (source.getDirectEntity() != null) {
				from = from.subtract(source.getDirectEntity().getDeltaMovement().scale(4.0));
			}
		}

		Fx.send(s, "hurt", from == null ? s.eye() : from, Math.round(taken * 10.0F));
	}

	// --- The screen ----------------------------------------------------------------------------------------------------------

	private static void tell(VoyageSession s, FightData d) {
		CompoundTag tag = new CompoundTag();
		tag.putInt("seen", Math.round(d.seen * 100.0F));
		boolean hunted = false;
		ListTag minds = new ListTag();

		for (Squad squad : d.squads.values()) {
			for (Foe foe : squad.men) {
				Actor a = foe.actor;

				if (a.side != Actor.Side.ENEMY || a.down() || !a.place.equals(s.place())) {
					continue;
				}

				hunted |= foe.awake();
				int mind = foe.awake() ? 100 : squad.alarm == Squad.Alarm.SEARCH ? Math.max(60, Math.round(foe.suspicion * 99.0F)) : Math.round(foe.suspicion * 99.0F);

				if (mind > 6 && a.distance(s.pos()) < 48.0) {
					CompoundTag one = new CompoundTag();
					one.putInt("id", a.id);
					one.putInt("mind", mind / 4 * 4);
					minds.add(one);
				}
			}
		}

		tag.put("minds", minds);
		tag.putBoolean("hunted", hunted);
		tag.putBoolean("fight", s.threatened());
		tag.putInt("focus", Math.round(d.focus * 100.0F) / 2 * 2);
		tag.putInt("focused", d.focusTicks > 0 ? 1 : 0);
		tag.putInt("heal", Math.round(Healing.share(s) * 100.0F));
		tag.putInt("bacta_most", Healing.most(s));
		Actor by = d.bossActor;

		if (by != null && by.place.equals(s.place()) && (d.boss == null || d.boss.barred())) {
			CompoundTag boss = new CompoundTag();
			boss.putString("name", d.bossName);
			boss.putInt("id", by.id);
			boss.putInt("health", Math.round(1000.0F * Mth.clamp(by.health / by.maxHealth, 0.0F, 1.0F)));

			if (d.boss != null) {
				d.boss.shown(boss);
			}

			tag.put("boss", boss);
		}

		Companions.told(s, tag);
		String now = tag.toString();

		if (!now.equals(d.told) || s.time() % 60 == 0) {
			d.told = now;
			s.cue("fight", tag);
		}
	}

	private static void music(VoyageSession s, FightData d) {
		String over = Force.music(s);

		if (d.boss != null && d.bossActor != null && !d.bossActor.down()) {
			String own = d.boss.music();

			if (!own.isEmpty()) {
				over = own;
			}
		} else if (s.threatened()) {
			int men = 0;
			int beasts = 0;

			for (Squad squad : d.squads.values()) {
				for (Foe foe : squad.men) {
					if (!foe.actor.down() && foe.awake() && !foe.friendly() && foe.actor.distance(s.pos()) < 48.0) {
						if (foe.actor.side == Actor.Side.WILD) {
							beasts++;
						} else {
							men++;
						}
					}
				}
			}

			if (men + beasts > 0) {
				if (s.time() > d.musicUntil) {
					d.music = men == 0 ? "music.voyage_creatures" : men > 4 ? "music.voyage_fight_2" : "music.voyage_fight_1";
				}

				d.musicUntil = s.time() + 160;
			}
		}

		if (s.time() > d.musicUntil) {
			d.music = "";
		}

		s.fightMusic(d.music);
		s.overMusic(over);
	}

	/** Whether that brain is one that fights by itself. */
	static boolean fights(@Nullable Brain brain) {
		return brain instanceof Foe;
	}
}
