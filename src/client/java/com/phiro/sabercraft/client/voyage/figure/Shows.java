package com.phiro.sabercraft.client.voyage.figure;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Gestures;

/**
 * Phase 34: the gestures of {@link Gestures} as the figures make them: each is a few moments, and between them hands, head
 * and back go smoothly from one to the next; what a moment does not name is as it would be without the gesture. A thing can
 * come into the hand, leave it, or be put down on what stands before them (and lies there then).
 */
final class Shows {
	/** What becomes of the thing a gesture is made with. */
	static final int HAND = 0;
	static final int GONE = 1;
	static final int LAID = 2;

	/** Which thing something is that is put away shut. */
	private static final String SWAP = "swap:";

	/** One place for a hand: beside the chest, at the head, or on what stands before them. */
	private record Place(float[] v, int belongs) {
	}

	/** One hand at one moment. */
	private record Hand(Place place, float x, float y, float z, float open, char axis, float size, float times) {
	}

	/** One moment. {@code more}: pairs of a stance's channel and what is added there. */
	private record Moment(float time, @Nullable Hand free, @Nullable Hand other, float[] more, float[] tilt, float look, boolean lips, boolean heave, boolean rock, float footUp, float footOn,
			int thing, String swap) {
	}

	private static final Map<String, Place> PLACES = new HashMap<>();
	private static final Map<String, List<Moment>> ALL = new HashMap<>();
	/** Where the thing stands before it is taken, for what is not on a table: x (to their left), its foot over the floor, ahead. */
	private static final Map<String, float[]> LIES = new HashMap<>();
	private static final ThreadLocal<Stance> FROM = ThreadLocal.withInitial(Stance::new);
	private static final ThreadLocal<Stance> TO = ThreadLocal.withInitial(Stance::new);

	private Shows() {
	}

	/** x (outwards), y, z; the elbow's direction; the fingers' and the thumb's; how open. */
	private static void place(String name, char belongs, double... v) {
		float[] f = new float[v.length];

		for (int i = 0; i < v.length; i++) {
			f[i] = (float) v[i];
		}

		PLACES.put(name, new Place(f, belongs));
	}

	static {
		// Before the body.
		place("near", 'c', 0.15, 1.04, 0.29, 0.6, -0.8, -0.3, -0.35, 0.2, 0.9, 0.0, 1.0, 0.0, 0.0);
		place("low", 'c', 0.2, 0.74, 0.34, 0.6, -0.4, -0.6, -0.1, -0.7, 0.7, 0.0, 0.7, 0.7, 0.2);
		place("load", 'c', 0.235, 0.96, 0.33, 0.7, -0.4, -0.7, -0.1, 0.1, 1.0, 0.5, 0.85, 0.0, 0.6);
		place("clasp", 'c', 0.035, 1.03, 0.3, 0.9, -0.5, -0.3, -0.35, 0.35, 0.9, 0.0, 0.9, -0.3, 0.6);
		place("cradle", 'c', 0.05, 1.0, 0.28, 0.8, -0.6, -0.3, -0.55, 0.05, 0.8, 0.0, 1.0, 0.0, 0.0);
		place("fists", 'c', 0.24, 1.14, 0.3, 0.5, -0.8, -0.3, -0.35, 0.6, 0.7, -0.5, 0.6, -0.4, 0.0);
		place("palms", 'c', 0.26, 1.04, 0.42, 0.7, -0.6, -0.3, -0.05, 0.05, 1.0, -1.0, 0.1, 0.0, 1.0);
		place("belly", 'c', 0.05, 0.95, 0.2, 1.0, -0.1, -0.3, -0.95, -0.15, 0.1, 0.1, 0.9, 0.4, 0.9);
		place("heart", 'c', -0.02, 1.17, 0.19, 0.9, -0.5, 0.1, -0.95, 0.2, 0.0, 0.1, 0.95, 0.2, 1.0);
		place("collar", 'c', 0.05, 1.29, 0.2, 0.8, -0.7, 0.1, -0.7, 0.65, -0.1, 0.3, 0.5, 0.6, 0.3);
		place("pocket", 'c', 0.235, 0.8, 0.09, 0.7, 0.2, -0.7, -0.15, -1.0, 0.1, -0.2, 0.1, 0.95, 0.2);
		place("sleeve", 'c', -0.17, 1.0, 0.27, 0.9, -0.5, 0.0, -0.95, -0.1, 0.05, 0.0, 0.5, -0.85, 0.7);
		place("arms", 'c', -0.2, 1.12, 0.17, 0.7, -0.8, 0.2, -0.95, 0.15, -0.25, 0.1, 1.0, 0.1, 0.9);
		place("knees", 'c', 0.2, 0.62, 0.2, 0.7, 0.0, -0.6, 0.0, -0.8, 0.6, -0.9, 0.2, 0.1, 0.7);
		place("pole", 'c', 0.33, 1.08, 0.2, 0.6, -0.6, -0.5, -0.3, 0.0, 1.0, 0.0, 1.0, 0.05, 0.0);
		// Away from it.
		place("out", 'c', 0.12, 1.12, 0.52, 0.6, -0.8, -0.2, -0.05, 0.12, 1.0, 0.75, 0.65, 0.0, 0.0);
		place("open", 'c', 0.36, 1.07, 0.35, 0.35, -0.9, -0.4, 0.3, 0.15, 0.95, 0.9, 0.4, -0.1, 1.0);
		place("show", 'c', 0.12, 1.24, 0.46, 0.7, -0.7, -0.2, -0.3, 0.9, -0.3, 0.6, 0.1, 0.8, 0.0);
		place("ahead", 'c', 0.2, 1.1, 0.42, 0.5, -0.8, -0.4, 0.0, 0.0, 1.0, 0.0, 1.0, 0.0, 0.0);
		place("grab", 'c', 0.16, 1.1, 0.52, 0.6, -0.7, -0.3, -0.1, 0.0, 1.0, 0.0, 1.0, 0.0, 0.0);
		place("beside", 'c', 0.4, 1.02, 0.16, 0.9, -0.2, -0.5, -0.2, 0.3, 0.9, 0.0, 0.9, -0.3, 0.3);
		place("finger", 'c', 0.27, 1.34, 0.28, 0.5, -0.9, 0.0, -0.05, 1.0, 0.15, -0.4, 0.1, -0.8, 0.6);
		place("fist", 'c', 0.23, 1.26, 0.34, 0.6, -0.8, 0.0, -0.25, 0.95, 0.2, 0.7, 0.1, -0.7, 0.0);
		place("wavelow", 'c', 0.36, 1.3, 0.3, 0.5, -0.9, 0.0, 0.05, 1.0, 0.15, -1.0, 0.1, 0.0, 1.0);
		place("high", 'c', 0.32, 1.98, 0.1, 0.9, 0.0, 0.3, 0.0, 1.0, 0.1, -1.0, 0.0, 0.1, 1.0);
		place("toast", 'c', 0.17, 1.42, 0.42, 0.6, -0.8, -0.1, -0.2, 0.1, 1.0, 0.0, 1.0, 0.0, 0.0);
		place("neck", 'c', 0.1, 1.355, -0.175, 0.85, -0.3, 0.25, -0.85, 0.2, -0.4, 0.0, 0.9, 0.3, 0.8);
		// At the head.
		place("lips", 'h', 0.03, 1.455, 0.295, 0.7, -0.8, 0.2, -0.25, 0.95, -0.1, 0.35, 0.2, -0.9, 0.6);
		place("nose", 'h', 0.025, 1.53, 0.285, 0.8, -0.6, 0.3, -0.85, 0.45, -0.05, 0.2, 0.7, 0.5, 0.3);
		place("eyes", 'h', 0.07, 1.62, 0.28, 0.8, -0.6, 0.3, -0.85, 0.5, -0.05, 0.3, 0.85, 0.2, 0.7);
		place("brow", 'h', 0.05, 1.71, 0.275, 0.8, -0.4, 0.4, -0.97, 0.2, 0.0, 0.2, 0.9, 0.3, 0.7);
		place("chin", 'h', 0.04, 1.42, 0.285, 0.7, -0.8, 0.2, -0.45, 0.85, -0.2, 0.6, 0.3, 0.6, 0.3);
		place("ear", 'h', 0.29, 1.58, 0.0, 0.9, -0.5, 0.1, -0.1, 0.95, -0.15, -0.9, 0.0, 0.3, 1.0);
		place("temples", 'h', 0.275, 1.6, 0.04, 0.9, -0.4, 0.1, -0.05, 0.95, 0.25, 0.0, 0.2, -0.95, 0.8);
		place("crown", 'h', 0.275, 1.76, 0.02, 0.95, -0.35, 0.2, -0.25, 0.95, 0.0, 0.1, 0.1, -0.95, 0.6);
		place("sip", 'h', 0.05, 1.47, 0.33, 0.8, -0.6, 0.1, -0.7, 0.25, 0.6, 0.1, 1.0, -0.25, 0.0);
		// On what stands before them; on the floor.
		place("table", 't', 0.15, 0.06, 0.46, 0.75, -0.2, -0.6, -0.2, -0.1, 1.0, -0.8, 0.6, 0.0, 0.0);
		// At the core in its stand; at the lever beside the hatch (the station's uppermost room).
		place("socket", 'f', 0.15, 1.1, 0.6, 0.8, -0.5, -0.3, -0.12, 0.1, 1.0, 0.1, 1.0, 0.0, 0.5);
		place("lever", 'f', 0.52, 1.0, 0.33, 0.7, -0.6, -0.3, 0.05, 0.0, 1.0, -1.0, 0.1, 0.0, 0.0);
		place("floor", 'f', 0.16, 0.07, 0.42, 0.7, 0.0, -0.6, -0.15, -0.45, 0.9, -0.95, 0.2, 0.0, 0.0);

		for (Gestures.Gesture gesture : Gestures.all()) {
			if (!gesture.acts()) {
				ALL.put(gesture.name(), read(gesture));
			}
		}
	}

	private static float number(String text) {
		return text.isEmpty() ? 0.0F : Float.parseFloat(text);
	}

	private static float[] numbers(String text) {
		String[] parts = text.split("/");
		float[] v = new float[3];

		for (int i = 0; i < Math.min(3, parts.length); i++) {
			v[i] = number(parts[i]);
		}

		return v;
	}

	private static List<Moment> read(Gestures.Gesture gesture) {
		List<Moment> moments = new ArrayList<>();
		int thing = HAND;
		String swap = "";

		for (String text : gesture.moments().split(">")) {
			String[] words = text.trim().split("\\s+");
			Hand free = null;
			Hand other = null;
			List<Float> more = new ArrayList<>();
			float[] tilt = new float[3];
			float look = 1.0F;
			boolean lips = false;
			boolean heave = false;
			boolean rock = false;
			float footUp = 0.0F;
			float footOn = 0.0F;

			for (int i = 1; i < words.length; i++) {
				String word = words[i];
				int is = word.indexOf('=');
				String key = is < 0 ? word : word.substring(0, is);
				String value = is < 0 ? "" : word.substring(is + 1);

				switch (key) {
					case "F", "O", "B" -> {
						float open = i + 1 < words.length && words[i + 1].matches("o[.0-9]+") ? number(words[++i].substring(1)) : Float.NaN;
						Hand hand = hand(gesture.name(), value, open);
						free = key.equals("O") ? free : hand;
						other = key.equals("F") ? other : hand;
					}
					case "back" -> add(more, Stance.BACK_PITCH, numbers(value));
					case "head" -> add(more, Stance.HEAD_PITCH, numbers(value));
					case "tilt" -> tilt = numbers(value);
					case "brow" -> add(more, Stance.BROW, number(value));
					case "smile" -> add(more, Stance.SMILE, number(value));
					case "mouth" -> add(more, Stance.MOUTH, number(value));
					case "lids" -> add(more, Stance.LIDS, number(value));
					case "shrug" -> {
						add(more, Stance.SHRUG_R, number(value));
						add(more, Stance.SHRUG_L, number(value));
					}
					case "look" -> look = number(value);
					case "foot" -> {
						float[] foot = numbers(value);
						footUp = foot[0];
						footOn = foot[1];
					}
					case "lips" -> lips = true;
					case "heave" -> heave = true;
					case "rock" -> rock = true;
					case "take" -> thing = HAND;
					case "gone" -> thing = GONE;
					case "drop", "laid" -> thing = LAID;
					case "lies" -> LIES.put(gesture.name(), numbers(value));
					default -> {
						if (word.startsWith(SWAP)) {
							swap = word.substring(SWAP.length());
						} else {
							throw new IllegalStateException("Voyage: gesture " + gesture.name() + ": " + word);
						}
					}
				}
			}

			float[] all = new float[more.size()];

			for (int i = 0; i < all.length; i++) {
				all[i] = more.get(i);
			}

			moments.add(new Moment(number(words[0]), free, other, all, tilt, look, lips, heave, rock, footUp, footOn, thing, swap));
		}

		return moments;
	}

	private static void add(List<Float> more, int channel, float... values) {
		for (int i = 0; i < values.length; i++) {
			if (values[i] != 0.0F) {
				more.add((float) (channel + i));
				more.add(values[i]);
			}
		}
	}

	private static Hand hand(String gesture, String text, float open) {
		int wiggle = text.indexOf('~');
		String at = wiggle < 0 ? text : text.substring(0, wiggle);
		int plus = at.indexOf('+');
		Place place = PLACES.get(plus < 0 ? at : at.substring(0, plus));

		if (place == null) {
			throw new IllegalStateException("Voyage: gesture " + gesture + ": no place " + at);
		}

		float[] off = plus < 0 ? new float[3] : numbers(at.substring(plus + 1));
		char axis = ' ';
		float size = 0.0F;
		float times = 0.0F;

		if (wiggle >= 0) {
			String[] parts = text.substring(wiggle + 1).split(",");
			axis = parts[0].charAt(0);
			size = number(parts[1]);
			times = number(parts[2]);
		}

		return new Hand(place, off[0], off[1], off[2], Float.isNaN(open) ? place.v[12] : open, axis, size, times);
	}

	/** Where the thing of a gesture stands at first, or null: on what is before them. */
	static float @Nullable [] lies(String act) {
		return LIES.get(act);
	}

	static boolean has(String act) {
		return ALL.containsKey(act);
	}

	/** Whether a hand has part in it. */
	static boolean hands(String act) {
		for (Moment moment : ALL.getOrDefault(act, List.of())) {
			if (moment.free != null || moment.other != null) {
				return true;
			}
		}

		return false;
	}

	/** Whether it is made close to the floor. */
	static boolean crouches(String act) {
		Gestures.Gesture gesture = Gestures.of(act);
		return gesture != null && gesture.crouch();
	}

	/** Whether the thing is held for it (and not only while something else is done). */
	private static boolean things(Motion m) {
		Gestures.Gesture gesture = Gestures.of(m.act);
		return gesture != null && gesture.thing();
	}

	/** The hand it is made with (-1 right, 1 left), 0: none is free. */
	private static int side(Motion m) {
		if (things(m)) {
			return m.held.indexOf('+') >= 0 ? 1 : -1;
		}

		if (m.right == null) {
			return -1;
		}

		return m.left == null && !m.right.both && m.right.carry != 2 && m.right.carry != 3 ? 1 : 0;
	}

	/** Makes the gesture that goes on; false: it is none of these. */
	static boolean act(Stance s, Motion m) {
		List<Moment> moments = ALL.get(m.act);

		if (moments == null) {
			return false;
		}

		Gestures.Gesture gesture = Gestures.of(m.act);
		float t = m.age;
		int next = 0;

		while (next < moments.size() && moments.get(next).time <= t) {
			next++;
		}

		Moment before = next == 0 ? null : moments.get(next - 1);
		Moment after = next < moments.size() ? moments.get(next) : gesture.holds() ? before : null;
		float from = before == null ? 0.0F : before.time;
		float to = next < moments.size() ? moments.get(next).time : Math.max(from + 0.3F, gesture.seconds());
		int side = side(m);
		Stance a = FROM.get();
		Stance b = TO.get();
		a.set(s);
		b.set(s);

		if (before != null) {
			moment(a, m, before, side, things(m));
		}

		if (after != null) {
			moment(b, m, after, side, things(m));
		}

		float k = after == before ? 1.0F : Motion.smooth((t - from) / Math.max(0.05F, to - from));
		s.set(a);
		s.toward(b, k);

		if (before != null && before.lips || after != null && after.lips) {
			Acts.lips(s, m);
		}

		return true;
	}

	private static void moment(Stance s, Motion m, Moment moment, int side, boolean thing) {
		if (moment.free != null && side != 0) {
			hand(s, m, moment.free, side);
		}

		if (moment.other != null && side != 0) {
			Things.Thing has = side < 0 ? m.left : m.right;

			if (has == null) {
				hand(s, m, moment.other, -side);
			}
		}

		for (int i = 0; i + 1 < moment.more.length; i += 2) {
			int channel = Math.round(moment.more[i]);
			s.v[channel] = channel == Stance.MOUTH || channel == Stance.LIDS || channel == Stance.BROW ? moment.more[i + 1] : s.v[channel] + moment.more[i + 1];
		}

		int to = side == 0 ? -1 : side;
		s.add(Stance.HEAD_PITCH, moment.tilt[0]);
		s.add(Stance.HEAD_YAW, to * moment.tilt[1]);
		s.add(Stance.HEAD_ROLL, -to * moment.tilt[2]);
		s.v[Stance.LOOK] = Math.min(s.v[Stance.LOOK], moment.look);

		if (moment.heave) {
			float breath = Mth.sin(m.age * 7.0F);
			s.add(Stance.SHRUG_R, breath * 0.022F);
			s.add(Stance.SHRUG_L, breath * 0.022F);
			s.add(Stance.BACK_PITCH, breath * 2.5F);
		}

		if (moment.rock) {
			s.add(Stance.BACK_ROLL, Mth.sin(m.age * 2.0F) * 4.0F);
			s.add(Stance.HEAD_ROLL, Mth.sin(m.age * 2.0F - 0.5F) * 5.0F);
		}

		if ((moment.footUp != 0.0F || moment.footOn != 0.0F) && m.still > 0.5F) {
			int f = Stance.foot(-1);
			s.v[f + Stance.Y] += moment.footUp;
			s.v[f + Stance.Z] += moment.footOn;
			s.v[f + Stance.PITCH] -= moment.footOn * 40.0F;
			s.add(Stance.HIP_X, 0.03F);
		}
	}

	private static void hand(Stance s, Motion m, Hand hand, int side) {
		float[] v = hand.place.v;
		float x = v[0] + hand.x;
		float y = v[1] + hand.y;
		float z = v[2] + hand.z;

		if (hand.axis != ' ') {
			float turn = m.age * hand.times * Mth.TWO_PI;
			float to = Mth.sin(turn) * hand.size;

			switch (hand.axis) {
				case 'x' -> x += to;
				case 'y' -> y += to;
				case 'z' -> z += to;
				default -> {
					// Round and round: on what lies there, or upright before the body.
					x += to;

					if (hand.place.belongs == 't') {
						z += Mth.cos(turn) * hand.size * 0.7F;
					} else {
						y += Mth.cos(turn) * hand.size;
					}
				}
			}
		}

		float floor = 0.0F;
		float face = 0.0F;

		switch (hand.place.belongs) {
			case 'h' -> face = 1.0F;
			case 'f' -> floor = 1.0F;
			case 't' -> {
				float top = m.table(side);

				if (Float.isNaN(top)) {
					// Nothing stands there: the knee, or the air before them.
					boolean sits = m.pose == Actor.Pose.SIT || m.pose == Actor.Pose.GROUND;
					y = (sits ? 0.86F : 0.98F) + hand.y + (y - v[1] - hand.y);
					z -= sits ? 0.18F : 0.08F;
				} else {
					y += top;
					z += m.tableZ - 0.46F;
					floor = 1.0F;
				}
			}
			default -> {
			}
		}

		s.hand(side, x, y, z).hangs(side, 0.0F).belongs(side, floor, face).elbow(side, v[3], v[4], v[5]).wrist(side, v[6], v[7], v[8], v[9], v[10], v[11]).open(side, hand.open);
	}

	/** What is so with the thing now: {@link #HAND}, {@link #GONE} or {@link #LAID}. */
	static int thing(Motion m) {
		List<Moment> moments = ALL.get(m.act);

		if (moments == null || !things(m)) {
			return HAND;
		}

		int thing = moments.getFirst().time == 0.0F ? moments.getFirst().thing : HAND;

		for (Moment moment : moments) {
			if (moment.time <= m.age) {
				thing = moment.thing;
			}
		}

		return thing;
	}

	/** What the thing has become by now (a book that is shut), or "". */
	static String swapped(Motion m) {
		String swap = "";

		for (Moment moment : ALL.getOrDefault(m.act, List.of())) {
			if (moment.time <= m.age) {
				swap = moment.swap;
			}
		}

		return swap;
	}
}
