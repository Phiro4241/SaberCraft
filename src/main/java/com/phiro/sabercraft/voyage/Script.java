package com.phiro.sabercraft.voyage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import net.fabricmc.loader.api.FabricLoader;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;

/**
 * Phase 34: the words of the second chapter. They stand in plain text files
 * ({@code assets/sabercraft/voyage/*.txt}), German and English side by side, and hold both the
 * single texts (goals, hints, names, signs) and the conversations with everything that hangs on
 * their answers.
 *
 * <pre>
 * # a comment
 * $goal.m1.slip = Hol Pip aus dem Nebel. | Get Pip out of the fog.
 *
 * == m1.sefa                                  a conversation
 * sefa: Zweck des Aufenthalts? | Purpose of your stay?
 * * Urlaub. | Vacation. -&gt; joke &lt;&lt;set m1.joked&gt;&gt;
 * + [ch1.trust.hale] Wegen Hale. | Because of Hale.      (+ is offered once only)
 * sefa: Trag dich ein. | Sign the book.       (goes on here after an answer without a target)
 * -&gt; END
 * &#64;joke                                      (right before answers: these are offered again, under whatever was said last)
 * sefa^: Sehr witzig. | Very funny.           (^ over the comlink)
 * ~: Sie schreibt lange. | She writes for a long time.   (a stage direction)
 * [credits&gt;=40] sefa: ...                    (said only if that holds)
 * &lt;&lt;give 20; do m1.open&gt;&gt;
 * [night / fog] -&gt; late
 *
 * == ~dock.idle                               a pool of short calls (one is picked)
 * Vorsicht, nass. | Mind, it's wet.
 * [done:m4] Hast du die Feste gesehen? | Seen the fort?
 * </pre>
 *
 * Answers stand under the last of several ways to say a line ({@code [a] ..}, {@code [!a] ..}) and are offered
 * whichever of them is said. A line that begins with {@code |} is the English of the line before it. Every text becomes the
 * translation key {@code sabercraft.v.<key>}, the lines of a conversation
 * {@code sabercraft.v.<conversation>.<line>} and their answers {@code ....<line>.<answer>}.
 */
public final class Script {
	/** What the translation keys of these texts begin with. */
	public static final String PREFIX = SaberCraft.MOD_ID + ".v.";
	/** The label that ends a conversation. */
	public static final String END = "END";

	/** One step of a conversation: a line said, a jump, something done. */
	public sealed interface Step permits Say, Jump, Do {
	}

	/** How a line is said: in person, over the comlink, or as a stage direction. */
	public enum Voice {
		HERE, RADIO, SCENE
	}

	/** A line: its number in the conversation, who says it, on what condition, the answers and what happens as it is said. */
	public record Say(int number, String speaker, Voice voice, Cond when, List<Answer> answers, List<Command> commands) implements Step {
	}

	/** An answer: its number, whether it is offered once only, where it leads ({@code null}: on). */
	public record Answer(int number, boolean once, Cond when, @Nullable String target, List<Command> commands) {
	}

	/** Goes on at a label. */
	public record Jump(Cond when, String target) implements Step {
	}

	/** Something done between two lines. */
	public record Do(Cond when, List<Command> commands) implements Step {
	}

	/** A command: its word and the rest of it. */
	public record Command(String word, String rest) {
		public String arg(int index) {
			String[] parts = this.rest.isEmpty() ? new String[0] : this.rest.split("\\s+");
			return index < parts.length ? parts[index] : "";
		}
	}

	/** A conversation (or a pool of calls, its name beginning with {@code ~}). */
	public record Talk(String id, List<Step> steps, Map<String, Integer> labels, java.util.Set<String> asks) {
		public String key(int line) {
			return PREFIX + this.id + "." + line;
		}

		/** Whether a label stands between a line and its answers: going there means to ask the same again. */
		public boolean asks(String label) {
			return this.asks.contains(label);
		}
	}

	/** Everything read from the files. */
	private static final Map<String, Talk> TALKS = new HashMap<>();
	private static final Map<String, String> GERMAN = new LinkedHashMap<>();
	private static final Map<String, String> ENGLISH = new LinkedHashMap<>();
	private static final List<String> PROBLEMS = new ArrayList<>();
	private static boolean read;

	private Script() {
	}

	/** The conversation with that name, or null. */
	public static synchronized @Nullable Talk talk(String id) {
		load();
		return TALKS.get(id);
	}

	public static synchronized Map<String, Talk> talks() {
		load();
		return Map.copyOf(TALKS);
	}

	/** All texts of a language by their translation key ({@code de}: German, else English). */
	public static synchronized Map<String, String> texts(boolean german) {
		load();
		return german ? GERMAN : ENGLISH;
	}

	/** Whether there is a text with that key (without {@link #PREFIX}). */
	public static synchronized boolean has(String key) {
		load();
		return ENGLISH.containsKey(PREFIX + key);
	}

	/** What is wrong in the files (for the log and the tests). */
	public static synchronized List<String> problems() {
		load();
		return List.copyOf(PROBLEMS);
	}

	private static void load() {
		if (read) {
			return;
		}

		read = true;
		Path folder = FabricLoader.getInstance().getModContainer(SaberCraft.MOD_ID).flatMap(mod -> mod.findPath("assets/" + SaberCraft.MOD_ID + "/voyage")).orElse(null);

		if (folder == null) {
			PROBLEMS.add("no folder with the words of the second chapter");
			return;
		}

		try (Stream<Path> files = Files.list(folder)) {
			for (Path file : files.filter(path -> path.getFileName().toString().endsWith(".txt")).sorted().toList()) {
				read(file.getFileName().toString(), Files.readAllLines(file, StandardCharsets.UTF_8));
			}
		} catch (IOException error) {
			PROBLEMS.add("could not read the words of the second chapter: " + error);
		}

		check();

		for (String problem : PROBLEMS) {
			SaberCraft.LOGGER.warn("Voyage script: {}", problem);
		}
	}

	// --- Reading -----------------------------------------------------------------------------------

	/** Reads the lines of one file. */
	static void read(String file, List<String> lines) {
		new Reader(file).read(lines);
	}

	private static final class Reader {
		private final String file;
		private int number;
		private @Nullable String id;
		private List<Step> steps = new ArrayList<>();
		private Map<String, Integer> labels = new HashMap<>();
		private java.util.Set<String> asks = new java.util.HashSet<>();
		private int says;

		Reader(String file) {
			this.file = file;
		}

		void read(List<String> raw) {
			// Lines that belong together (the English of a text on a line of its own) are joined first.
			List<String> lines = new ArrayList<>();
			List<Integer> numbers = new ArrayList<>();

			for (int i = 0; i < raw.size(); i++) {
				String line = raw.get(i).strip();

				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}

				if (line.startsWith("|") && !lines.isEmpty()) {
					lines.set(lines.size() - 1, lines.getLast() + " " + line);
				} else {
					lines.add(line);
					numbers.add(i + 1);
				}
			}

			for (int i = 0; i < lines.size(); i++) {
				this.number = numbers.get(i);

				try {
					this.line(lines.get(i));
				} catch (RuntimeException error) {
					this.problem(error.getMessage() == null ? error.toString() : error.getMessage());
				}
			}

			this.close();
		}

		private void problem(String what) {
			PROBLEMS.add(this.file + ":" + this.number + ": " + what);
		}

		private void line(String line) {
			if (line.startsWith("$")) {
				int equals = line.indexOf('=');

				if (equals < 0) {
					throw new IllegalArgumentException("a text without '='");
				}

				this.text(line.substring(1, equals).strip(), line.substring(equals + 1));
				return;
			}

			if (line.startsWith("==")) {
				this.close();
				this.id = line.substring(2).strip();
				this.steps = new ArrayList<>();
				this.labels = new HashMap<>();
				this.asks = new java.util.HashSet<>();
				this.says = 0;

				if (this.id.isEmpty() || this.id.contains(" ")) {
					throw new IllegalArgumentException("a conversation needs a name without spaces");
				}

				return;
			}

			if (this.id == null) {
				throw new IllegalArgumentException("outside a conversation: " + line);
			}

			if (line.startsWith("@")) {
				if (this.labels.put(line.substring(1).strip(), this.steps.size()) != null) {
					throw new IllegalArgumentException("label twice: " + line);
				}

				return;
			}

			boolean once = line.startsWith("+ ");

			if (once || line.startsWith("* ")) {
				this.answer(line.substring(2).strip(), once);
				return;
			}

			Cond when = Cond.ALWAYS;

			if (line.startsWith("[")) {
				int close = line.indexOf(']');

				if (close < 0) {
					throw new IllegalArgumentException("a condition without its end");
				}

				when = Cond.of(line.substring(1, close));
				line = line.substring(close + 1).strip();
			}

			if (line.startsWith("->")) {
				this.steps.add(new Jump(when, line.substring(2).strip()));
				return;
			}

			if (line.startsWith("<<")) {
				this.steps.add(new Do(when, commands(line)));
				return;
			}

			// (The commands may stand at the end or before the English.)
			List<Command> commands = List.of();
			int open = line.indexOf("<<");

			if (open >= 0) {
				int shut = line.indexOf(">>", open);
				commands = commands(line.substring(open));
				line = (line.substring(0, open) + line.substring(shut + 2)).strip();
			}

			String speaker = "";
			Voice voice = Voice.HERE;
			int number = this.says++;

			if (!this.id.startsWith("~")) {
				int colon = line.indexOf(':');

				if (colon <= 0 || line.substring(0, colon).contains(" ")) {
					throw new IllegalArgumentException("a line without a speaker: " + line);
				}

				speaker = line.substring(0, colon);
				line = line.substring(colon + 1);

				if (speaker.equals("~")) {
					speaker = "";
					voice = Voice.SCENE;
				} else if (speaker.endsWith("^")) {
					speaker = speaker.substring(0, speaker.length() - 1);
					voice = Voice.RADIO;
				}
			}

			this.text(this.id + "." + number, line);
			this.steps.add(new Say(number, speaker, voice, when, new ArrayList<>(), commands));
		}

		private void answer(String line, boolean once) {
			if (this.steps.isEmpty() || !(this.steps.getLast() instanceof Say say)) {
				throw new IllegalArgumentException("an answer without a line before it");
			}

			this.back();
			Cond when = Cond.ALWAYS;

			if (line.startsWith("[")) {
				int close = line.indexOf(']');
				when = Cond.of(line.substring(1, close));
				line = line.substring(close + 1).strip();
			}

			List<Command> commands = List.of();
			int open = line.indexOf("<<");

			if (open >= 0) {
				int shut = line.indexOf(">>", open);
				commands = commands(line.substring(open));
				line = (line.substring(0, open) + line.substring(shut + 2)).strip();
			}

			String target = null;
			int arrow = line.lastIndexOf("->");

			if (arrow >= 0) {
				target = line.substring(arrow + 2).strip();
				line = line.substring(0, arrow).strip();
			}

			int number = say.answers.size();
			this.text(this.id + "." + say.number + "." + number, line);
			say.answers.add(new Answer(number, once, when, target, commands));
		}

		/** A label between a line and its answers leads back to that line (to the first of several ways to say it). */
		private void back() {
			int line = this.steps.size() - 1;

			while (line > 0 && this.steps.get(line) instanceof Say say && say.when != Cond.ALWAYS && this.steps.get(line - 1) instanceof Say before && before.when != Cond.ALWAYS
					&& before.answers.isEmpty()) {
				line--;
			}

			for (Map.Entry<String, Integer> label : this.labels.entrySet()) {
				if (label.getValue() == this.steps.size()) {
					label.setValue(line);
					this.asks.add(label.getKey());
				}
			}
		}

		private void text(String key, String both) {
			int bar = both.indexOf('|');

			if (bar < 0) {
				throw new IllegalArgumentException("a text without its English: " + key);
			}

			String german = both.substring(0, bar).strip();
			String english = both.substring(bar + 1).strip();

			if (german.isEmpty() || english.isEmpty()) {
				throw new IllegalArgumentException("an empty text: " + key);
			}

			if (GERMAN.put(PREFIX + key, german) != null) {
				this.problem("text twice: " + key);
			}

			ENGLISH.put(PREFIX + key, english);
		}

		private void close() {
			if (this.id != null) {
				if (TALKS.put(this.id, new Talk(this.id, List.copyOf(this.steps), Map.copyOf(this.labels), java.util.Set.copyOf(this.asks))) != null) {
					this.problem("conversation twice: " + this.id);
				}
			}

			this.id = null;
		}
	}

	private static List<Command> commands(String text) {
		int close = text.indexOf(">>");

		if (close < 0) {
			throw new IllegalArgumentException("commands without their end");
		}

		return parse(text.substring(2, close));
	}

	/** Commands from a line of them ({@code set x; give 20}). */
	public static List<Command> parse(String text) {
		List<Command> list = new ArrayList<>();

		for (String part : text.split(";")) {
			String command = part.strip();

			if (!command.isEmpty()) {
				int space = command.indexOf(' ');
				list.add(space < 0 ? new Command(command, "") : new Command(command.substring(0, space), command.substring(space + 1).strip()));
			}
		}

		return List.copyOf(list);
	}

	/** Labels that do not exist, answers that get the reply to another one. */
	private static void check() {
		for (Talk talk : TALKS.values()) {
			for (Step step : talk.steps) {
				if (step instanceof Jump jump) {
					target(talk, jump.target);
				} else if (step instanceof Say say) {
					for (Answer answer : say.answers) {
						if (answer.target != null) {
							target(talk, answer.target);
						} else if (answer.commands.stream().anyMatch(command -> command.word().equals("do") && command.rest().startsWith("shop."))) {
							// (What follows is meant for those who did not want to see them.)
							PROBLEMS.add("conversation " + talk.id + ": the answer that opens the wares goes on with the reply to the others");
						}
					}
				}
			}
		}
	}

	private static void target(Talk talk, String target) {
		if (!END.equals(target) && !talk.labels.containsKey(target)) {
			PROBLEMS.add("conversation " + talk.id + ": no label " + target);
		}
	}
}
