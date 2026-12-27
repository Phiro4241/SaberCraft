package com.phiro.sabercraft.voyage.quest.m5;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: who is where in the fifth mission, depending on who came along so far. */
public final class Mission5Crew {
	private Mission5Crew() {
	}

	public static boolean tamsin(VoyageSession s) {
		return s.has("ch1.opt.prisoner") || s.has("c2.tamsin");
	}

	/** Won over in this chapter, not in the first. */
	public static boolean won(VoyageSession s) {
		return s.has("c2.tamsin") && !s.has("ch1.opt.prisoner");
	}

	/** The morning aboard. */
	public static void aboard(VoyageSession s) {
		s.cast("elin", "falcon:couch.1").pose(Actor.Pose.SIT).act("write").hold("drawing");
		s.cast("kestrel", "falcon:station.seat").pose(Actor.Pose.SIT).act("tinker");
		s.cast("mira", "falcon:hold.north").act("read").hold("datapad");
		s.cast("dax", Where.falcon(24.4, 7.0, 34.4, -60.0F)).act("weigh");
		s.cast("rorrak", "falcon:galley").act("cook");
		s.cast("m31", Where.falcon(17.6, 7.0, 32.2, 150.0F));

		if (s.has("ch1.opt.prisoner")) {
			s.cast("tamsin", Where.falcon(20.2, 7.0, 32.4, 160.0F)).act("drink").hold("mug");
		}

		if (s.has("c2.hale.saved")) {
			hale(s);
		}
	}

	/** Hale sleeps in the sick bay up in the town. */
	public static void hale(VoyageSession s) {
		s.cast("hale", "town.medic.bed1.bed").pose(Actor.Pose.LIE);
	}

	/** Those who hold the rope, at the head of the shaft. */
	public static void rope(VoyageSession s) {
		if (tamsin(s)) {
			s.cast("tamsin", Where.map(642.9, 47.0, 302.0, 90.0F)).act("repair");
		} else {
			s.cast("dax", Where.map(644.6, 47.0, 304.4, -80.0F)).act("think");
			s.cast("rorrak", Where.map(643.4, 47.0, 302.0, 90.0F)).pulls("haul", new Vec3(642.05, 48.3, 302.0));
		}
	}

	/** At night, after it: at the edge of the planks. */
	public static void top(VoyageSession s) {
		if (tamsin(s)) {
			s.cast("tamsin", Where.map(652.6, 47.0, 311.3, 0.0F)).pose(Actor.Pose.KNEEL).act("beckon");
		} else {
			s.cast("rorrak", Where.map(652.6, 47.0, 311.2, 0.0F)).pose(Actor.Pose.KNEEL).act("beckon");
			s.cast("dax", Where.map(650.4, 47.0, 310.9, -40.0F)).act("handsup");
		}
	}

	/** Then: on the planks, out of breath, the fog below them. */
	public static void after(VoyageSession s) {
		if (tamsin(s)) {
			Actor tamsin = s.cast("tamsin", Where.map(646.6, 47.0, 311.2, 150.0F));
			tamsin.act("sit_floor");
		} else {
			s.cast("dax", Where.map(646.7, 47.0, 311.4, 150.0F)).act("sit_floor");
			s.cast("rorrak", Where.map(643.4, 47.0, 312.4, -120.0F)).act("stretch");
		}

		Actor rusk = s.cast("rusk", Where.map(652.6, 47.0, 310.4, -90.0F));
		rusk.act("think");
	}
}
