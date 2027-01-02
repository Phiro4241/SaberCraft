package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Feature;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.s4.Rerun;

/**
 * Phase 34: once the story is over the coast stays open. That is told one time, right after the end titles, with whatever is
 * left to be done and who to ask for it; from then on the same stands on the chart. (Side quests only: what is hidden stays so.)
 */
public final class FreePlay implements Feature {
	/** Set once it has been told. */
	public static final String TOLD = "free.told";
	/** Set when the last film of the story is over. */
	private static final String OVER = "chapter2.done";

	/** Who asks for a side quest (empty: nobody, it is heard over any wireless), and where that is if they are nowhere to be seen. */
	private record Offer(String quest, String who, Vec3 at) {
	}

	private static final List<Offer> OFFERS = List.of(
			new Offer("s1", "bo", new Vec3(330.0, 86.0, 264.0)),
			new Offer("s2", "oda", new Vec3(260.0, 95.0, 240.0)),
			new Offer("s3", "seventeen", new Vec3(320.0, 80.0, 240.0)),
			new Offer("s4", "juna", new Vec3(320.0, 80.0, 240.0)),
			new Offer("s5", "", new Vec3(325.6, 87.0, 251.7)),
			new Offer("s6", "hesk", new Vec3(290.0, 86.0, 260.0)));

	/** Whether the story is over and the coast is the player's own. */
	public static boolean on(VoyageSession s) {
		return s.has(OVER) && s.progress().replay.isEmpty();
	}

	@Override
	public void tick(VoyageSession s) {
		if (!on(s) || s.has(TOLD) || s.filming() || s.talking() || s.failing() || s.reading() || s.stages().stream().anyMatch(stage -> stage.quest.main())) {
			return;
		}

		s.set(TOLD);
		CompoundTag tag = new CompoundTag();
		tag.put("free", open(s));
		tag.putBoolean("race", s.done(Rerun.QUEST));
		s.card(tag);
	}

	/** What there is still to be done: the quest, who to ask or whether it goes on already, and where. */
	private static ListTag open(VoyageSession s) {
		ListTag list = new ListTag();

		for (Offer offer : OFFERS) {
			if (s.done(offer.quest)) {
				continue;
			}

			CompoundTag one = new CompoundTag();
			one.putString("quest", offer.quest);
			one.putString("who", offer.who);
			one.putBoolean("begun", s.active(offer.quest));

			if (!s.active(offer.quest)) {
				VoyageSession.put(one, at(s, offer));
			}

			list.add(one);
		}

		return list;
	}

	private static Vec3 at(VoyageSession s, Offer offer) {
		Actor who = offer.who.isEmpty() ? null : s.actor(offer.who);
		return who == null || !who.place.equals(Where.PLANET) ? offer.at : who.pos();
	}

	/** For the chart: where somebody has something to be done ({@code offer}: the quest and who), once the story is over. */
	public static void marks(VoyageSession s, java.util.function.Consumer<CompoundTag> to) {
		if (!on(s)) {
			return;
		}

		for (Offer offer : OFFERS) {
			if (!s.done(offer.quest) && !s.active(offer.quest)) {
				CompoundTag tag = new CompoundTag();
				tag.putString("kind", "offer");
				tag.putString("id", offer.quest);
				tag.putString("who", offer.who);
				VoyageSession.put(tag, at(s, offer));
				to.accept(tag);
			}
		}
	}
}
