package com.phiro.sabercraft.voyage.fight;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

/**
 * Phase 34: a kind of fighter or beast: how it is made, how it gets about, what it sees, what it
 * shoots with and which blows it knows. <b>All its numbers are here</b>; a light stroke of the
 * player takes 5, a full one 10, a bolt sent back 10.
 *
 * @param health how much it stands (points)
 * @param walk   on its round, and {@code run}: in a fight (blocks a second)
 * @param sight  how far it sees by day
 * @param near   nearer than this it does not want the player, {@code far}: further off neither (a gun's distances)
 * @param rest   the pause between two blows (ticks), and as much again by chance
 * @param poise  how much it stands before it staggers (points; a stroke counts its damage)
 */
public record FoeKind(String id, String look, String held, float health, float radius, float height, double walk, double run, double sight, @Nullable Gun gun, double near, double far,
		List<Blow> blows, int rest, float poise) {
	private static final Map<String, FoeKind> ALL = new LinkedHashMap<>();

	private static final Blow BUTT = new Blow("bash", 13, 2.3, 50.0, 3.0F, 0.12F, 0.55, 26);
	private static final Blow KICK = new Blow("kick", 12, 2.3, 45.0, 2.5F, 0.12F, 0.8, 26);

	static {
		add(new FoeKind("storm", "storm", "rifle", 20.0F, 0.35F, 1.85F, 1.5, 4.0, 26.0, Gun.RIFLE, 5.0, 13.0, List.of(BUTT), 30, 5.0F));
		add(new FoeKind("officer", "officer", "pistol", 20.0F, 0.35F, 1.85F, 1.4, 4.0, 28.0, Gun.PISTOL, 7.0, 15.0, List.of(KICK), 30, 5.0F));
		add(new FoeKind("shock", "shock", "staff", 34.0F, 0.36F, 1.9F, 1.5, 4.9, 24.0, null, 0.0, 3.0, List.of(
				new Blow("sweep", 13, 3.2, 85.0, 4.0F, 0.15F, 0.45, 20, Blow.CLASH),
				new Blow("thrust", 11, 3.8, 32.0, 4.0F, 0.14F, 0.35, 20),
				new Blow("overhead", 17, 3.4, 42.0, 6.0F, 0.24F, 0.6, 30, Blow.CLASH)), 14, 12.0F));
		add(new FoeKind("heavy", "heavy", "repeater", 46.0F, 0.42F, 1.98F, 1.2, 2.6, 24.0, Gun.RAPID, 4.0, 16.0, List.of(
				new Blow("bash", 15, 2.6, 60.0, 4.5F, 0.23F, 1.1, 34)), 30, 24.0F));
		add(new FoeKind("scout", "scout", "longrifle", 14.0F, 0.34F, 1.85F, 1.5, 4.8, 56.0, Gun.LONG, 16.0, 44.0, List.of(KICK), 40, 4.0F));
		add(new FoeKind("elite", "elite", "baton", 34.0F, 0.37F, 1.9F, 1.5, 4.6, 26.0, Gun.PISTOL, 0.0, 3.0, List.of(
				new Blow("sweep", 13, 3.0, 70.0, 4.0F, 0.15F, 0.4, 20, Blow.CLASH),
				new Blow("bash", 15, 2.6, 50.0, 4.0F, 0.26F, 1.1, 28)), 18, 16.0F));
		add(new FoeKind("thug", "man", "wrench", 16.0F, 0.35F, 1.85F, 1.4, 4.4, 20.0, null, 0.0, 2.2, List.of(
				new Blow("swing", 14, 2.6, 60.0, 3.0F, 0.12F, 0.4, 24),
				new Blow("kick", 12, 2.3, 45.0, 2.0F, 0.12F, 0.7, 22)), 22, 4.0F));
		add(new FoeKind("gunman", "man", "pistol", 16.0F, 0.35F, 1.85F, 1.4, 4.2, 22.0, Gun.OLD, 5.0, 12.0, List.of(KICK), 30, 4.0F));
		// Those who go with the player ({@code Companions}): with a gun, with their hands, from afar.
		add(new FoeKind("friend", "rebel", "pistol", 60.0F, 0.34F, 1.82F, 1.6, 4.6, 26.0, Gun.REBEL, 4.0, 14.0, List.of(KICK), 40, 8.0F));
		add(new FoeKind("friend.strong", "rorrak", "", 90.0F, 0.42F, 2.15F, 1.7, 4.8, 26.0, null, 0.0, 3.0, List.of(
				new Blow("swing", 13, 2.8, 70.0, 7.0F, 0.0F, 0.6, 26),
				new Blow("bash", 14, 2.6, 60.0, 8.0F, 0.0F, 1.0, 30)), 26, 20.0F));
		add(new FoeKind("friend.long", "tamsin", "longrifle", 55.0F, 0.33F, 1.78F, 1.6, 4.8, 40.0, Gun.MARKSMAN, 6.0, 30.0, List.of(KICK), 40, 8.0F));
		add(new FoeKind("probe", "probe", "", 12.0F, 0.4F, 0.9F, 1.8, 4.4, 24.0, Gun.PROBE, 5.0, 11.0, List.of(), 0, 4.0F));
		add(new FoeKind("fogjaw", "fogjaw", "", 14.0F, 0.42F, 0.95F, 1.4, 6.4, 22.0, null, 0.0, 2.5, List.of(
				new Blow("lunge", 14, 2.1, 60.0, 3.5F, 0.14F, 0.5, 26),
				new Blow("snap", 12, 1.9, 60.0, 2.5F, 0.09F, 0.25, 22)), 40, 4.0F));
		add(new FoeKind("limecrab", "crab", "", 30.0F, 0.75F, 1.15F, 0.8, 2.6, 6.0, null, 0.0, 2.5, List.of(
				new Blow("slam", 17, 2.7, 60.0, 5.0F, 0.24F, 0.9, 34),
				new Blow("snap", 13, 2.3, 45.0, 3.5F, 0.14F, 0.4, 26)), 26, 20.0F));
	}

	private static void add(FoeKind kind) {
		ALL.put(kind.id, kind);
	}

	public static FoeKind of(String id) {
		FoeKind kind = ALL.get(id);

		if (kind == null) {
			throw new IllegalArgumentException("No fighter of the kind " + id + ", only " + ALL.keySet());
		}

		return kind;
	}

	public static Map<String, FoeKind> all() {
		return ALL;
	}
}
