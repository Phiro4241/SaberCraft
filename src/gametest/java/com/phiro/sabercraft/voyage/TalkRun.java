package com.phiro.sabercraft.voyage;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/** Development tool, Phase 34: holds conversations by itself, from beginning to end, each with several choices of answers. */
public final class TalkRun {
	private TalkRun() {
	}

	/** Every conversation whose name begins so. What went wrong is told, and how many there were. */
	@SuppressWarnings("unchecked")
	public static String all(VoyageSession s, String prefix) {
		List<String> bad = new ArrayList<>();
		int talks = 0;
		int lines = 0;

		try {
			Field at = VoyageTalk.class.getDeclaredField("line");
			Field shown = VoyageTalk.class.getDeclaredField("shown");
			at.setAccessible(true);
			shown.setAccessible(true);

			for (Script.Talk talk : Script.talks().values().stream().sorted(java.util.Comparator.comparing(Script.Talk::id)).toList()) {
				if (!talk.id().startsWith(prefix) || talk.id().startsWith("~")) {
					continue;
				}

				talks++;

				for (int turn = 0; turn < 4; turn++) {
					String[] who = talk.steps().stream().filter(step -> step instanceof Script.Say say && s.actor(say.speaker()) != null).map(step -> ((Script.Say) step).speaker()).distinct().toArray(String[]::new);
					s.talk(talk.id(), null, who.length == 0 ? new String[0] : new String[] {who[0]});
					int n = 0;

					while (s.talk != null) {
						VoyageTalk run = s.talk;
						Script.Say say = (Script.Say) at.get(run);
						List<Script.Answer> answers = (List<Script.Answer>) shown.get(run);

						if (++n > 80 || say == null) {
							bad.add(talk.id() + (say == null ? " stands still" : " does not end"));
							run.close(false);
							break;
						}

						lines++;

						if (!say.answers().isEmpty() && answers.isEmpty()) {
							bad.add(talk.id() + "." + say.number() + " leaves nothing to answer");
						}

						if (answers.isEmpty()) {
							run.next(say.number());
						} else {
							run.answer(say.number(), answers.get((turn + n / 3) % answers.size()).number());
						}
					}

					if (n == 0) {
						break;
					}
				}
			}
		} catch (ReflectiveOperationException error) {
			throw new IllegalStateException(error);
		}

		return talks + " conversations, " + lines + " lines held, " + bad.size() + " faults " + bad;
	}
}
