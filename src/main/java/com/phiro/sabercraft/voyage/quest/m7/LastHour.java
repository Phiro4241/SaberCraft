package com.phiro.sabercraft.voyage.quest.m7;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Sit;

/** Phase 34: the hour before noon, in which everybody is somewhere and nobody does anything. */
public final class LastHour {
	private static final Where PAD = Where.of("town.dock.pad2");

	private LastHour() {
	}

	private static Actor thing(VoyageSession s, String key, String look, Where where) {
		Actor thing = s.cast(key, look, where);
		thing.attentive = false;
		return thing;
	}

	/** Where the player gets out. */
	public static Where out() {
		return Where.map(312.6, 104.0, 206.2, 180.0F);
	}

	public static void enter(VoyageSession s) {
		Kit.hands(s, false);
		Actor ship = thing(s, Cove7.SHIP, "petrel:0", PAD.facing(-60.0F));
		ship.state = 0;
		ship.progress = 0.0F;
		people(s);
		seat(s);

		if (!s.has("m7.back")) {
			Actor juna = s.cast("juna", Where.map(303.0, 104.0, 206.0, -90.0F));
			s.after(30, () -> {
				s.overhear("juna", "m7.cheer");
				s.walk(juna, Where.map(310.9, 104.0, 206.6, -100.0F), 4.8, () -> s.talk("m7.back", "juna"));
			});
		} else {
			s.cast("juna", Where.map(311.0, 104.0, 199.0, -20.0F)).act("tinker");
		}
	}

	/** Those who are down at the quay by now. */
	static void people(VoyageSession s) {
		s.cast("sefa", Where.map(346.8, 86.0, 268.6, -40.0F)).pose(Actor.Pose.STAND).act("write").hold("book");
		s.cast("dax", Where.map(336.6, 85.96, 261.5, -40.0F)).pose(Actor.Pose.SIT).act("drink").hold("mug");
		thing(s, "m7.box", "prop:crate_small:1", Where.map(336.6, 86.0, 261.5, 20.0F));
		s.cast("mira", "town.bastion.seat").pose(Actor.Pose.SIT).act(s.has("c2.fleet.wait") ? "read" : "think").hold(s.has("c2.fleet.wait") ? "letter" : "");
		s.cast("kestrel", Where.map(331.0, 86.0, 261.85, -135.0F)).pose(Actor.Pose.KNEEL).act("repair").hold("wrench");
		s.cast("kesh", Where.map(348.6, 86.0, 261.0, -84.0F)).pose(Actor.Pose.STAND).act("lookout").hold("").look = "kesh:sling";
		s.cast("elin", "town.quay.bench2.seat").pose(Actor.Pose.SIT).act("").hold("");
		s.cast("wenna", Where.map(326.4, 86.0, 265.8, -70.0F)).pose(Actor.Pose.STAND).act("listen").hold("cane");
		s.cast("rorrak", Where.map(330.0, 86.0, 263.4, -60.0F)).pose(Actor.Pose.STAND).act("crossed").hold("");

		if (Morning.hale(s)) {
			s.cast("hale", Where.map(344.3, 86.0, 260.2, -70.0F)).pose(Actor.Pose.STAND).act("").hold("").look = "hale:jacket";
		}

		if (Morning.tamsin(s)) {
			s.cast("tamsin", Where.map(335.4, 86.0, 246.6, -60.0F)).pose(Actor.Pose.STAND).act("eat").hold("apple");
		}

		if (!s.has("m7.tilde.aboard")) {
			Harbour7.tilde(s);
		}

		if (!s.has("m7.hat") || s.has("m7.hat.laid")) {
			thing(s, "m7.hat", "hat", Harbour7.hat());
		}

		// The one that came back: she lies in the dry basin.
		Actor boat = thing(s, "m7.boat.0", "freighter:0", Where.map(368.0, 57.4, 268.0, 200.0F));
		boat.state = 0;
		boat.roll = 11.0F;
	}

	/** The bench: first the hat goes there, if one carries it; then one sits. */
	private static void seat(VoyageSession s) {
		Vec3 at = Harbour7.bench().at().add(0.0, 0.5, 0.0);

		if (s.has("m7.hat") && !s.has("m7.hat.laid")) {
			s.spot("m7.hat", at).text("m7.hat").radius(0.9F).hold(8).then(x -> {
				x.unspot("m7.hat");
				x.set("m7.hat.laid");
				thing(x, "m7.hat", "hat", Harbour7.hat());
				x.sound("voyage.cloth_flap", at, 0.4F, 1.3F);
				x.bark("me", "m7.hat");
				x.after(50, () -> seat(x));
			});
			return;
		}

		s.spot("m7.sit", at.add(s.has("m7.tilde.aboard") ? Vec3.ZERO : Harbour7.bench().step(1.3, 0.0, 0.0).at().subtract(Harbour7.bench().at()))).text("m7.sit").radius(0.9F).then(x -> {
			x.unspot("m7.sit");
			Sit.down(x, place(x));
			x.sound("voyage.cloth_flap", at, 0.4F, 1.2F);
			x.after(24, () -> x.talk("m7.bench", x::next, "m7.tilde"));
		});
	}

	/** Where the player sits: beside the hat, whoever sits on its other side. */
	static Where place(VoyageSession s) {
		return s.has("m7.tilde.aboard") ? Harbour7.bench().plus(0.0, 0.45, 0.0) : Harbour7.bench().step(1.3, 0.45, 0.0);
	}
}
