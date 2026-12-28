package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.area.tech.TechKit;
import com.phiro.sabercraft.planet.prop.TechProps;

/**
 * Phase 34: the small technology of the harbours that one can try out: a projector that shows its next picture, displays, drinks machines, the harbour radio at the
 * terminals, water from a condenser, signposts, the bell beside a door whose lamp says that it is shut.
 *
 * <p>Nothing is listed here: whatever of these stands on the map ({@link TechProps}) works, wherever it is, as long as it has power. What is read or heard stands in
 * {@code voyage/devices.txt}; nothing of it is kept.
 */
public final class Devices implements Feature {
	/** How near one must be for a thing to be laid out. */
	private static final double NEAR = 7.0;
	private static final int PRICE = 2;
	/** Rooms in which just anybody may live who answers the bell. */
	private static final java.util.regex.Pattern HOMES = java.util.regex.Pattern.compile("in\\.(upper\\.|mist\\.)?house\\d.*");
	private static final String[] PICTURES = {"globe", "ship", "chart", "news", "fish", "prices", "warning", "routes"};

	private enum Kind {
		TURN, LOOK, VEND, RADIO, TAP, GUIDE, RING
	}

	/** One of them: where the hand goes, the cell its prop hangs on, its picture or number, what other pictures it has. */
	private record Device(Kind kind, String id, Vec3 at, BlockPos cell, int number, List<String> others) {
	}

	/** What this session did with them. */
	private static final class Used {
		/** Which picture a projector shows (0: its own). */
		final Map<String, Integer> turned = new HashMap<>();
		/** The texts told last, by the beginning of their keys: none comes twice in a row. */
		final Map<String, Integer> told = new HashMap<>();
		final Set<String> laid = new HashSet<>();
		/** Something still runs (a drink is poured, somebody comes to the door). */
		long busy;
	}

	private static @Nullable OsmaraMap of;
	private static List<Device> all = List.of();

	// --- What there is ----------------------------------------------------------------------------------------------

	private static synchronized List<Device> all() {
		OsmaraMap map = OsmaraMap.get();

		if (of != map && map.ready()) {
			List<Device> found = new ArrayList<>();
			map.allProps().stream().flatMap(Collection::stream).filter(prop -> prop.overlay() == null && (prop.variant() & TechProps.DARK) == 0).forEach(prop -> {
				Device device = device(map, prop);

				if (device != null) {
					found.add(device);
				}
			});
			all = List.copyOf(found);
			of = map;
		}

		return all;
	}

	private static @Nullable Device device(OsmaraMap map, OsmaraMap.Prop prop) {
		int v = prop.variant();
		return switch (prop.type().id) {
			case "holo_pad", "holo_stand" -> picture(map, prop, v & 7);
			case "vending" -> device(Kind.VEND, prop, 0.0, 1.3, 0.35, 0, List.of());
			case "terminal" -> device(Kind.RADIO, prop, 0.0, 1.2, 0.2, 0, List.of());
			case "condenser" -> device(Kind.TAP, prop, 0.0, 0.8, 0.4, 0, List.of());
			case "guide_post" -> device(Kind.GUIDE, prop, 0.0, 1.8, 0.0, v % TechProps.GUIDES.size(), List.of());
			case "door_frame" -> bell(map, prop, v);
			default -> null;
		};
	}

	private static String name(Kind kind) {
		return kind.name().toLowerCase(java.util.Locale.ROOT);
	}

	/** A thing at {@code side} to the right, {@code up} and {@code front} before a prop's foot, as the prop is turned. */
	private static Device device(Kind kind, OsmaraMap.Prop prop, double side, double up, double front, int number, List<String> others) {
		double turn = Math.toRadians(prop.yaw());
		Vec3 at = new Vec3(prop.x() + Math.cos(turn) * side - Math.sin(turn) * front, prop.y() + up, prop.z() + Math.sin(turn) * side + Math.cos(turn) * front);
		return new Device(kind, "dev." + name(kind) + "." + (int) prop.x() + "." + (int) prop.z(), at, BlockPos.of(prop.cell()), number, others);
	}

	private static Device picture(OsmaraMap map, OsmaraMap.Prop prop, int which) {
		List<String> others = new ArrayList<>();

		while (map.overlays().contains(TechKit.turned(prop.x(), prop.z(), others.size() + 1))) {
			others.add(TechKit.turned(prop.x(), prop.z(), others.size() + 1));
		}

		boolean pad = prop.type().id.equals("holo_pad");
		return device(others.isEmpty() ? Kind.LOOK : Kind.TURN, prop, 0.0, pad ? 0.9 : 1.15, pad ? 0.0 : 0.15, which, others);
	}

	/** The panel at a door that is shut (amber), if it leads into somebody's home. */
	private static @Nullable Device bell(OsmaraMap map, OsmaraMap.Prop prop, int v) {
		int lamp = v >> 1 & 3;
		int panel = v >> 3 & 3;
		double turn = Math.toRadians(prop.yaw());
		OsmaraMap.Zone room = map.zone(new Vec3(prop.x() + Math.sin(turn) * 1.6, prop.y() + 1.0, prop.z() - Math.cos(turn) * 1.6), "in.");

		if (lamp != 0 || panel == 0 || room == null || !HOMES.matcher(room.name()).matches()) {
			return null;
		}

		double half = (v & 1) == 0 ? 0.5 : 1.0;
		return device(Kind.RING, prop, (panel == 1 ? -1 : 1) * (half + 0.11), 1.25, -0.33, Math.floorMod(Long.hashCode(prop.cell()), 97), List.of());
	}

	// --- In the world -------------------------------------------------------------------------------------------------

	@Override
	public void tick(VoyageSession s) {
		if (s.time() % 10 != 3) {
			return;
		}

		Used used = s.data(Used.class, Used::new);
		boolean open = s.on(Where.PLANET) && !s.filming();
		Set<String> now = new HashSet<>();

		if (open) {
			for (Device device : all()) {
				if (s.near(device.at, NEAR) && this.powered(s, used, device)) {
					now.add(device.id);

					if (used.laid.add(device.id)) {
						s.asQuest("", () -> s.spot(device.id, device.at).text("dev." + name(device.kind)).radius(device.kind == Kind.TURN || device.kind == Kind.LOOK ? 0.6F : 0.4F)
								.reach(3.2F).secret().then(x -> use(x, device)));
					}
				}
			}
		}

		used.laid.removeIf(id -> {
			if (now.contains(id)) {
				return false;
			}

			s.unspot(id);
			return true;
		});
	}

	/** Whether it stands there as it was built (the story puts lamps out, burns houses down, turns pictures off). */
	private boolean powered(VoyageSession s, Used used, Device device) {
		if (used.turned.getOrDefault(device.id, 0) > 0) {
			if (s.has("w.town.lamps.out") || s.has("tmp.w.town.lamps.out")) {
				turn(s, used, device, 0);
				return false;
			}

			return true;
		}

		BlockPos cell = device.cell.offset(s.origin(Where.PLANET));
		return OsmaraBlocks.anchor(s.level(Where.PLANET).getBlockState(cell));
	}

	private static void turn(VoyageSession s, Used used, Device device, int to) {
		int before = used.turned.getOrDefault(device.id, 0);

		if (before > 0) {
			s.showNow(device.others.get(before - 1), false);
		}

		if (to > 0) {
			s.showNow(device.others.get(to - 1), true);
		}

		used.turned.put(device.id, to);
	}

	private static void use(VoyageSession s, Device device) {
		Used used = s.data(Used.class, Used::new);

		if (s.time() < used.busy) {
			return;
		}

		used.busy = s.time() + 12;

		switch (device.kind) {
			case TURN -> {
				int to = (used.turned.getOrDefault(device.id, 0) + 1) % (device.others.size() + 1);
				s.sound("voyage.tech_holo", device.at, 0.6F, 1.0F);
				s.after(4, () -> turn(s, used, device, to));
				s.after(12, () -> tell(s, used, "dev." + PICTURES[shows(device, to)]));
			}
			case LOOK -> {
				s.sound("voyage.tech_code", device.at, 0.4F, 1.1F);
				tell(s, used, "dev." + PICTURES[device.number]);
			}
			case VEND -> {
				if (s.count("credits") < PRICE) {
					s.sound("voyage.tech_code", device.at, 0.5F, 0.7F);
					s.hint("dev.vend.poor");
					return;
				}

				used.busy = s.time() + 50;
				s.give(-PRICE);
				s.sound("voyage.tech_vend", device.at, 0.7F, 1.0F);
				s.after(42, () -> {
					// (Warm from inside, like the ones in the bar, only less of it.)
					s.player().setHealth(Math.min(s.player().getMaxHealth(), s.player().getHealth() + 6.0F));
					tell(s, used, "dev.vend");
				});
			}
			case RADIO -> {
				used.busy = s.time() + 110;
				s.sound("voyage.tech_radio", device.at, 0.7F, 1.0F);
				s.after(18, () -> tell(s, used, "dev.radio"));
			}
			case TAP -> {
				used.busy = s.time() + 40;
				s.sound("voyage.tech_tap", device.at, 0.6F, 1.0F);
				s.after(26, () -> tell(s, used, "dev.tap"));
			}
			case GUIDE -> s.hint("dev.guide." + device.number);
			case RING -> ring(s, used, device);
		}
	}

	/** What is to be seen when a projector shows its n-th picture (0: its own). */
	private static int shows(Device device, int n) {
		return n == 0 ? device.number : other(device, n);
	}

	private static int other(Device device, int n) {
		for (List<OsmaraMap.Prop> props : OsmaraMap.get().allProps()) {
			for (OsmaraMap.Prop prop : props) {
				// (The projector itself keeps its number: the picture over it tells.)
				if (!prop.type().id.equals("holo_pad") && device.others.get(n - 1).equals(prop.overlay())) {
					return prop.variant() & 7;
				}
			}
		}

		return device.number;
	}

	private static void ring(VoyageSession s, Used used, Device device) {
		used.busy = s.time() + 70;
		s.sound("voyage.tech_ring", device.at, 0.6F, 0.94F + device.number % 7 * 0.02F);
		boolean night = s.hour() < 6.0 || s.hour() > 21.5;
		boolean none = (device.number + s.time() / 24000) % 4 == 0;
		s.after(none ? 50 : 34, () -> {
			if (!none) {
				s.sound("voyage.tech_answer", device.at, 0.55F, 0.9F + device.number % 5 * 0.05F);
			}

			tell(s, used, none ? "dev.ring.none" : night ? "dev.ring.night" : "dev.ring");
		});
	}

	/** One of the texts that begin like that ({@code key.1}, {@code key.2}, ...), another one than last time. */
	private static void tell(VoyageSession s, Used used, String key) {
		int n = 0;

		while (Script.has(key + "." + (n + 1))) {
			n++;
		}

		int last = used.told.getOrDefault(key, 0);
		int next = n < 2 ? 1 : 1 + s.random.nextInt(n - (last > 0 ? 1 : 0));

		if (last > 0 && n > 1 && next >= last) {
			next++;
		}

		used.told.put(key, next);
		s.hint(key + "." + next);
	}
}
