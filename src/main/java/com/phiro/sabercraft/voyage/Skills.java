package com.phiro.sabercraft.voyage;

import java.util.List;

import org.jspecify.annotations.Nullable;

/**
 * Phase 34: what can be learnt. The five abilities ({@code skill.*}) come with the story; the
 * techniques ({@code up.*}) are learnt with resonance, each from one that is known already. The flag
 * is the name; the texts are {@code <name>} and {@code <name>.about}.
 */
public final class Skills {
	/**
	 * @param cost resonance; 0: it comes with the story
	 * @param from what has to be known first (empty: nothing)
	 * @param x    where it stands among the others (0..1 across, 0..1 down)
	 */
	public record Skill(String id, int cost, String from, float x, float y) {
	}

	private static final List<Skill> ALL = List.of(
			new Skill("skill.focus", 0, "", 0.50F, 0.52F),
			new Skill("skill.echo", 0, "", 0.50F, 0.13F),
			new Skill("skill.push", 0, "", 0.80F, 0.32F),
			new Skill("skill.pull", 0, "", 0.20F, 0.32F),
			new Skill("skill.leap", 0, "", 0.76F, 0.70F),
			new Skill("skill.lamplight", 0, "", 0.24F, 0.70F),
			new Skill("up.focus2", 12, "skill.focus", 0.50F, 0.32F),
			new Skill("up.wide", 7, "skill.focus", 0.37F, 0.75F),
			new Skill("up.riposte", 10, "up.wide", 0.37F, 0.94F),
			new Skill("up.return", 6, "skill.focus", 0.63F, 0.75F),
			new Skill("up.push2", 9, "skill.push", 0.94F, 0.16F),
			new Skill("up.throw", 10, "skill.pull", 0.06F, 0.16F),
			new Skill("up.leap2", 8, "skill.leap", 0.94F, 0.86F),
			new Skill("up.air", 8, "skill.leap", 0.66F, 0.94F));

	private Skills() {
	}

	public static List<Skill> all() {
		return ALL;
	}

	public static @Nullable Skill of(String id) {
		for (Skill skill : ALL) {
			if (skill.id.equals(id)) {
				return skill;
			}
		}

		return null;
	}

	/** Whether it is known. (Focus the player brings along from the first chapter.) */
	public static boolean known(VoyageSession s, String id) {
		return "skill.focus".equals(id) || s.has(id);
	}

	/** Learns a technique. Returns a text key why not, or null: learnt. */
	public static @Nullable String learn(VoyageSession s, String id) {
		Skill skill = of(id);

		if (skill == null || skill.cost == 0 || known(s, id)) {
			return "ui.skill.known";
		}

		if (!skill.from.isEmpty() && !known(s, skill.from)) {
			return "ui.skill.need";
		}

		if (s.count("resonance") < skill.cost) {
			return "ui.skill.poor";
		}

		s.add("resonance", -skill.cost);
		s.set(id);
		s.sound("voyage.ui_skill", null, 0.7F, 1.0F);
		return null;
	}
}
