package com.phiro.sabercraft.voyage.fight;

import net.minecraft.server.level.ServerPlayer;

import com.phiro.sabercraft.story.StoryDifficulty;
import com.phiro.sabercraft.voyage.Lessons;
import com.phiro.sabercraft.voyage.Spot;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: getting well again: charges of bacta ({@code count bacta}, at most {@code count
 * bacta.max}, at least one), used with a key: a moment in which one stands still for it (a hit
 * breaks it off, the charge is kept), then half the health comes back. Places to rest fill
 * everything up and are where one is put back. Out of a fight one recovers by oneself.
 */
public final class Healing {
	private static final int HANDS = 22;
	private static final int FLOWS = 20;
	private static final float MUCH = 10.0F;

	private Healing() {
	}

	public static int most(VoyageSession s) {
		return Math.max(1, s.count("bacta.max"));
	}

	/** The healing key. */
	public static void use(VoyageSession s) {
		FightData d = FightData.of(s);
		ServerPlayer player = s.player();

		if (d.healing > 0 || s.filming() || s.talking() || s.failing()) {
			return;
		}

		if (s.count("bacta") <= 0) {
			s.hint("fight.no_bacta");
			s.sound("voyage.force_fail", null, 0.5F, 1.0F);
			return;
		}

		if (player.getHealth() > player.getMaxHealth() - 1.0F) {
			s.hint("fight.well");
			return;
		}

		d.healing = 1;
		Lessons.known(s, "heal");
		s.sound("blaster.vent", null, 0.5F, 1.4F);
	}

	static void tick(VoyageSession s) {
		FightData d = FightData.of(s);
		ServerPlayer player = s.player();

		if (d.healing > 0) {
			d.healing++;

			if (d.healing == HANDS) {
				s.count("bacta", s.count("bacta") - 1);
				s.sound("voyage.ui_skill", null, 0.7F, 1.2F);
				d.count("bacta");
			} else if (d.healing > HANDS) {
				player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + MUCH / FLOWS));

				if (d.healing >= HANDS + FLOWS) {
					d.healing = 0;
				}
			}
		}

		// All is calm: it passes by itself.
		if (s.threatened()) {
			d.healAt = s.time();

			// (Told once, at the moment it is good to know.)
			if (s.count("bacta") > 0 && player.getHealth() < player.getMaxHealth() * 0.5F && !s.has("seen.heal")) {
				Lessons.teach(s, "heal");
			}

			// (In a fight nothing heals by itself, but for the easy way.)
			if (s.difficulty() != StoryDifficulty.EASY && player.getFoodData().getFoodLevel() > 17) {
				player.getFoodData().setFoodLevel(17);
			}
		} else if (s.time() - d.healAt > 80 && s.time() % 8 == 0 && player.getHealth() < player.getMaxHealth() && !s.failing()) {
			player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + 1.0F));
		}
	}

	/** Hands busy with the bacta: how far (0..1), 0: no. */
	static float share(VoyageSession s) {
		int healing = FightData.of(s).healing;
		return healing <= 0 ? 0.0F : Math.min(1.0F, healing / (float) HANDS);
	}

	/** Well again, everything filled up, and one is put back here from now on. */
	public static void rest(VoyageSession s, Where where) {
		if (s.threatened()) {
			s.hint("fight.no_rest");
			return;
		}

		s.fade(8, 10, 12, "");
		s.after(10, () -> {
			s.player().setHealth(s.player().getMaxHealth());
			s.count("bacta", Math.max(s.count("bacta"), most(s)));
			FightData.of(s).focus = Focus.most(s);
			s.safe(where);
		});
	}

	/** Lays out a place to rest at a mark (it stays until the session is put back; residents' lamps and beds use it). */
	public static Spot place(VoyageSession s, String id, Where where) {
		Spot spot = new Spot("rest." + id, where.place(), where.at().add(0.0, 0.8, 0.0)).text("rest").hold(12).radius(0.8F);
		spot.then(session -> rest(session, where));
		return s.spot(spot);
	}
}
