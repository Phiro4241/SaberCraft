package com.phiro.sabercraft.client.interior;

import java.util.List;

import com.phiro.sabercraft.client.voyage.ActorModels;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.interior.Crew;
import com.phiro.sabercraft.voyage.Actor;
import net.minecraft.util.Mth;

/** Phase 34: the people of the first chapter in the second, drawn by {@link CrewModels} as before. */
public final class CrewActors {
	private CrewActors() {
	}

	public static void init() {
		person("kestrel", Crew.REBEL);
		person("mira", Crew.REBEL);
		person("dax", Crew.SMUGGLER);
		person("rorrak", Crew.WOOKIEE);
		ActorModels.add("tamsin", (b, a, detail) -> draw(b, a, "prisoner", "prisoner"));
		ActorModels.add("hale", (b, a, detail) -> draw(b, a, "hale", Crew.OFFICER));
		ActorModels.add("r2v7", (b, a, detail) -> StoryModels.astromech(b));
		ActorModels.add("m31", (b, a, detail) -> StoryModels.mouse(b));
	}

	private static void person(String key, String kind) {
		ActorModels.add(key, (b, a, detail) -> draw(b, a, key, kind));
	}

	private static void draw(MeshBuilder b, ActorView a, String speaker, String kind) {
		String pose = switch (a.pose) {
			case SIT -> Crew.SIT;
			default -> a.speed > 0.01F ? Crew.PATROL : a.act().equals("talk") ? Crew.TALK : a.act().isEmpty() ? Crew.STAND : Crew.WORK;
		};
		Crew crew = new Crew(kind, pose, 0.0, 0.0, 0.0, 0.0F, List.of(), 0.0, 0.0, "");
		float turn = Mth.wrapDegrees(a.head - a.yaw);
		CrewModels.Gear gear = a.pose == Actor.Pose.DOWN ? new CrewModels.Gear(false, 0, false, 0.0F, 0.0F, true, false) : CrewModels.Gear.NONE;
		CrewModels.figure(b, crew, StoryModels.look(speaker, crew, a.seed()), 0.0, 0.0, 0.0, 0.0F, a.speed > 0.01F ? a.walked * 3.4F : 0.0F, a.time, a.seed(),
				Math.abs(turn) < 2.0F ? Float.NaN : -turn, gear);
	}
}
