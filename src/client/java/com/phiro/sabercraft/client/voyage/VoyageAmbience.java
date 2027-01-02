package com.phiro.sabercraft.client.voyage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.ImmersionConfig;
import com.phiro.sabercraft.client.planet.OsmaraClient;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: what the planet sounds like where one stands. Loops ({@link #LAYERS}) lie over each
 * other, each as loud as its place is near, the hour, the fog, the weather and the walls make it;
 * they move smoothly while one walks. In between come single sounds from somewhere around
 * ({@link #CALLS}), the birds ({@link VoyageBirds}) and the bells of the tower. It listens where the camera is, so films have the
 * sound of what they show.
 *
 * <p>Nobody is to hear that anything goes round: nothing one would know again is in a loop (a glass,
 * a laugh, a hammer, a call are single sounds, from where somebody is, with pauses nobody can
 * count); a place full of people has two beds of different lengths; the wind is there twice, at two
 * speeds; and each bed swells and sinks in its own time ({@link Layer#sway}).
 *
 * <p>One more: a line in {@link #LAYERS} or {@link #CALLS} and the sound's name in sounds.json. A zone
 * or spot the map does not have simply stays silent.
 */
public final class VoyageAmbience {
	/** Never more loops at once than this (the loudest). */
	private static final int MOST = 10;
	/** Below this a loop is not worth a voice. */
	private static final float FAINT = 0.015F;
	/** How much of its full loudness a loop may change in a tick. */
	private static final float STEP = 0.02F;
	/** The settings' usual ambience volume (0.5) stands for a little less than all there is. */
	private static final float GAIN = 1.7F;

	/** Everything that decides, once every few ticks. All places in map space. */
	static final class Around {
		Vec3 at = Vec3.ZERO;
		double y;
		float hour;
		/** The height of the fog, 0: none. */
		float tide;
		float weather;
		/** 1: under the sky, 0: in a room. */
		float open = 1.0F;
		/** 1: in a room of a house (not in a cave or a fort). */
		float house;
		/** 1: nothing special; 0: people are not about (a fight, the fog in the streets). */
		float peace = 1.0F;
		/** 1: down in the great canyon. */
		float canyon;

		/** 1 in the middle of these hours, softly 0 outside. */
		float day(double from, double to) {
			return (float) (Mth.clamp((this.hour - from) / 0.8 + 0.5, 0.0, 1.0) * Mth.clamp((to - this.hour) / 0.8 + 0.5, 0.0, 1.0));
		}

		float night() {
			return 1.0F - this.day(6.2, 19.2);
		}

		float near(double full, double none, String... names) {
			return VoyagePlaces.near(this.at, full, none, names);
		}

		/** How much of what is outside gets to the ear. */
		float outside(float through) {
			return through + (1.0F - through) * this.open;
		}
	}

	private interface Level {
		float of(Around a);
	}

	/**
	 * A loop: its sound, how loud (0 to 1) it is here, where it comes from (null: from all around),
	 * by how much of that it swells and sinks by itself, how fast it plays a second time over
	 * itself (0: only once), and by how much both go faster and slower all the time.
	 */
	private record Layer(String sound, Level level, @Nullable Function<Around, @Nullable Vec3> from, float sway, float twin, float bend) {
		Layer(String sound, Level level, @Nullable Function<Around, @Nullable Vec3> from) {
			this(sound, level, from, 0.0F, 0.0F, 0.0F);
		}
	}

	private static float square(float x) {
		return x * x;
	}

	private static Function<Around, @Nullable Vec3> zone(String... names) {
		return a -> VoyagePlaces.nearest(a.at, names);
	}

	private static Function<Around, @Nullable Vec3> spot(double within, String... names) {
		return a -> {
			OsmaraMap.Mark mark = VoyagePlaces.mark(a.at, within, names);
			return mark == null ? null : mark.at();
		};
	}

	private static float spotNear(Around a, double full, double none, String... names) {
		OsmaraMap.Mark mark = VoyagePlaces.mark(a.at, none, names);
		return mark == null ? 0.0F : VoyagePlaces.share(mark.at().distanceTo(a.at), full, none);
	}

	/** Out of a bar (or from outside, dull and far): how much of it is heard here. */
	private static float bar(Around a, float outside) {
		float in = 0.0F;

		for (String name : VoyageCrowd.BARS) {
			in = Math.max(in, VoyagePlaces.in(a.at, name) ? 1.0F : square(a.near(0.0, 14.0, name)) * outside);
		}

		return in * a.peace;
	}

	private static float market(Around a) {
		return square(a.near(0.0, 42.0, "quarter.market")) * a.day(7.0, 19.0) * a.outside(0.12F) * a.peace;
	}

	private static float dock(Around a) {
		return square(a.near(0.0, 52.0, "quarter.dock")) * a.day(6.5, 18.5) * a.outside(0.15F) * a.peace;
	}

	private static float children(Around a) {
		return a.near(2.0, 34.0, "quarter.houses", "area.uppertown") * a.day(8.5, 17.5) * a.outside(0.1F) * a.peace;
	}

	private static float machines(Around a, VoyageMachines.Kind kind, double full, double none) {
		return VoyageMachines.share(a.at, kind, full, none);
	}

	private static Function<Around, @Nullable Vec3> machine(VoyageMachines.Kind kind, double within) {
		return a -> VoyageMachines.nearest(a.at, kind, within);
	}

	private static final List<Layer> LAYERS = List.of(
			// The air: over the land, on the plain, in the canyon, the fog itself, the salt in a storm, the weather behind a wall.
			new Layer("wind_high", a -> a.open * (1.0F - a.canyon) * (float) (0.12 + 0.55 * Mth.clamp((a.y - 82.0) / 34.0, 0.0, 1.0) + 0.45 * a.weather), null, 0.35F, 0.83F, 0.06F),
			new Layer("wind_plain", a -> a.open * (1.0F - a.canyon) * (float) Mth.clamp((88.0 - a.y) / 14.0, 0.0, 1.0) * (0.55F + 0.4F * a.weather), null, 0.35F, 0.86F, 0.06F),
			new Layer("wind_canyon", a -> a.outside(0.3F) * a.canyon * 0.75F, null, 0.35F, 0.81F, 0.06F),
			new Layer("fog_wind", a -> a.outside(0.1F) * (a.tide < 42.0F ? 0.0F : (float) Mth.clamp((a.tide + 16.0 - a.y) / 16.0, 0.0, 1.0)) * 0.85F, null, 0.35F, 0.79F, 0.06F),
			new Layer("salt_rain", a -> a.outside(0.15F) * Mth.clamp((a.weather - 0.15F) / 0.6F, 0.0F, 1.0F), null, 0.3F, 0.89F, 0.06F),
			new Layer("wind_inside", a -> a.house * (0.45F + 0.55F * a.weather), null, 0.4F, 0.82F, 0.06F),
			new Layer("kelp_hum", a -> Math.max(a.near(0.0, 24.0, "area.choir") * 0.8F, a.canyon * 0.55F), null, 0.4F, 0.749F, 0.01F),
			// The town: heard from where it is, muffled behind walls.
			new Layer("town_inside", a -> a.house * a.near(0.0, 12.0, "area.keelhaven", "area.uppertown") * a.day(6.5, 21.0) * a.peace, null, 0.3F, 0.84F, 0.02F),
			new Layer("market_crowd", a -> market(a) * 0.85F * VoyageCrowd.voices(), zone("quarter.market"), 0.25F, 0.0F, 0.0F),
			new Layer("market_talk", a -> market(a) * 0.85F * a.near(0.0, 20.0, "quarter.market") * VoyageCrowd.voices(), zone("quarter.market"), 0.5F, 0.0F, 0.0F),
			new Layer("cantina_murmur", a -> bar(a, 0.3F) * VoyageCrowd.full() * VoyageCrowd.voices(), zone(VoyageCrowd.BARS), 0.2F, 0.0F, 0.0F),
			new Layer("cantina_talk", a -> bar(a, 0.05F) * (0.25F + 0.75F * VoyageCrowd.full()) * VoyageCrowd.there() * VoyageCrowd.voices() * 0.9F, zone(VoyageCrowd.BARS), 0.45F, 0.0F, 0.0F),
			new Layer("dock_work", a -> dock(a) * 0.85F, zone("quarter.dock"), 0.3F, 0.0F, 0.0F),
			new Layer("steps_town", a -> Math.max(a.near(0.0, 12.0, "quarter.market"), Math.max(a.near(0.0, 8.0, "quarter.quay") * 0.6F, a.near(0.0, 8.0, "quarter.houses") * 0.5F))
					* a.day(7.0, 20.0) * a.open * a.peace * 0.7F, zone("quarter.market", "quarter.quay", "quarter.houses"), 0.4F, 0.0F, 0.0F),
			new Layer("mill_turn", a -> square(spotNear(a, 3.0, 34.0, "spin.wind.")) * a.outside(0.2F), spot(34.0, "spin.wind.")),
			new Layer("fire_loop", a -> square(spotNear(a, 1.0, 13.0, "ribs.fire", "light.stove")) * 0.8F, spot(13.0, "ribs.fire", "light.stove"), 0.3F, 0.87F, 0.06F),
			new Layer("imp_air", a -> a.near(0.0, 3.0, "in.dusk", "in.fort", "in.gauge") * 0.9F, null, 0.15F, 0.0F, 0.0F),
			// The machines of the harbours, each from where it stands: only what is near is heard, and softly.
			new Layer("tech_hum", a -> square(machines(a, VoyageMachines.Kind.POWER, 1.0, 11.0)) * 0.8F, machine(VoyageMachines.Kind.POWER, 11.0)),
			new Layer("tech_light", a -> square(machines(a, VoyageMachines.Kind.LIGHT, 1.0, 9.0)) * 0.9F, machine(VoyageMachines.Kind.LIGHT, 9.0)),
			new Layer("tech_mast", a -> square(machines(a, VoyageMachines.Kind.MAST, 3.0, 20.0)) * (0.35F + 0.65F * a.weather) * a.outside(0.1F), machine(VoyageMachines.Kind.MAST, 20.0)),
			new Layer("tech_drives", a -> square(a.near(0.0, 60.0, "quarter.dock")) * a.outside(0.15F) * a.peace * 0.6F, zone("quarter.dock")));

	/**
	 * A single sound now and then: how likely and loud it is here (0: not at all), the pause (ticks),
	 * where from. {@code people}: somebody's own, the rarer the fewer are there, and none of them
	 * cuts in while somebody speaks to the player.
	 */
	private record Call(String sound, float volume, int least, int most, Level level, Function<Around, @Nullable Vec3> from, boolean people) {
		Call(String sound, float volume, int least, int most, Level level, Function<Around, @Nullable Vec3> from) {
			this(sound, volume, least, most, level, from, false);
		}
	}

	private static final RandomSource RANDOM = RandomSource.create();

	/** Somewhere around the ear. */
	private static Function<Around, @Nullable Vec3> around(double from, double to, double below, double above) {
		return a -> {
			double turn = RANDOM.nextDouble() * Math.PI * 2.0;
			double far = from + (to - from) * RANDOM.nextDouble();
			return a.at.add(Math.cos(turn) * far, -below + (above + below) * RANDOM.nextDouble(), Math.sin(turn) * far);
		};
	}

	/** From one of the people there, or else from somewhere around. */
	private static Function<Around, @Nullable Vec3> from(Function<RandomSource, @Nullable Vec3> somebody, @Nullable Function<Around, @Nullable Vec3> else_) {
		return a -> {
			Vec3 at = somebody.apply(RANDOM);
			return at != null || else_ == null ? at : else_.apply(a);
		};
	}

	/** Somewhere in the nearest of those places. */
	private static Function<Around, @Nullable Vec3> over(double spread, String... names) {
		return a -> {
			Vec3 at = VoyagePlaces.nearest(a.at, names);
			return at == null ? null : at.add((RANDOM.nextDouble() - 0.5) * spread, 1.5, (RANDOM.nextDouble() - 0.5) * spread);
		};
	}

	private static final List<Call> CALLS = List.of(
			// People in a bar.
			new Call("cantina_glass", 0.75F, 24, 260, a -> bar(a, 0.12F) * VoyageCrowd.there(), from(VoyageCrowd::drinker, null), true),
			new Call("cantina_voice", 0.7F, 60, 420, a -> bar(a, 0.2F) * VoyageCrowd.full(), from(VoyageCrowd::drinker, null), true),
			new Call("cantina_laugh", 0.75F, 160, 900, a -> bar(a, 0.25F) * VoyageCrowd.full(), from(VoyageCrowd::drinker, null), true),
			new Call("cantina_chair", 0.6F, 160, 1100, a -> bar(a, 0.1F) * VoyageCrowd.there(), from(VoyageCrowd::drinker, null), true),
			// The market, the dock, the children of the upper lanes.
			new Call("market_voice", 0.8F, 70, 460, a -> market(a), from(VoyageCrowd::passer, over(16.0, "quarter.market")), true),
			new Call("market_ware", 0.7F, 50, 380, a -> market(a) * a.near(0.0, 18.0, "quarter.market"), over(14.0, "quarter.market")),
			new Call("dock_sound", 0.9F, 90, 620, a -> dock(a), over(18.0, "quarter.dock")),
			new Call("child_call", 0.8F, 60, 700, a -> children(a), from(VoyageCrowd::child, over(24.0, "quarter.houses", "area.uppertown")), true),
			new Call("rope_creak", 0.8F, 160, 560, a -> a.open * Math.max(a.near(0.0, 16.0, "quarter.quay", "quarter.dock"), a.near(0.0, 8.0, "area.mistwharf", "area.oldquay")),
					around(4.0, 12.0, 1.0, 4.0)),
			new Call("cloth_flap", 0.7F, 160, 480, a -> a.open * Math.max(a.near(0.0, 10.0, "quarter.market", "area.mistwharf"), a.near(0.0, 6.0, "area.uppertown", "area.farms") * 0.7F),
					around(4.0, 14.0, -1.0, 5.0)),
			new Call("water_drip", 0.7F, 40, 170, a -> Math.max(a.near(0.0, 2.0, "quarter.tunnels", "in.ruin", "in.skullcave", "in.gauge"), a.canyon * 0.4F), around(3.0, 11.0, 1.0, 3.0)),
			new Call("house_creak", 0.75F, 260, 900, a -> Math.max(a.near(0.0, 1.0, "in.house", "in.wreck", "in.light", "in.names"), a.near(0.0, 1.0, VoyageCrowd.BARS) * (1.0F - VoyageCrowd.full())), around(3.0, 9.0, 1.0, 4.0)),
			new Call("steam", 0.5F, 260, 900, a -> a.near(0.0, 8.0, "quarter.dock") * a.day(6.5, 18.5) * a.peace * a.open, around(9.0, 22.0, 1.0, 3.0)),
			new Call("strider_call", 0.8F, 800, 2400, a -> a.open * a.day(5.5, 20.0) * spotNear(a, 40.0, 110.0, "herd."), spot(110.0, "herd.")),
			new Call("ray_song", 0.7F, 700, 2400, a -> a.open * a.night() * (a.tide > 50.0F && a.y < 92.0 ? 0.9F : 0.0F), around(24.0, 44.0, -4.0, 16.0)),
			// A relay, a motor, two machines that tell each other something: long rests between them.
			new Call("tech_relay", 0.5F, 240, 900, a -> machines(a, VoyageMachines.Kind.POWER, 2.0, 11.0), machine(VoyageMachines.Kind.POWER, 11.0)),
			new Call("tech_servo", 0.4F, 500, 1700, a -> machines(a, VoyageMachines.Kind.MOTOR, 4.0, 18.0) * a.outside(0.2F), machine(VoyageMachines.Kind.MOTOR, 18.0)),
			new Call("tech_code", 0.35F, 600, 2200, a -> machines(a, VoyageMachines.Kind.SCREEN, 2.0, 10.0), machine(VoyageMachines.Kind.SCREEN, 10.0)),
			new Call("tech_vent", 0.35F, 700, 2400, a -> machines(a, VoyageMachines.Kind.VENT, 3.0, 14.0) * a.outside(0.2F), machine(VoyageMachines.Kind.VENT, 14.0)),
			// The great ones, far out in the fog.
			new Call("singer_deep", 1.0F, 1500, 4600, a -> a.night() * (a.tide > 55.0F ? a.outside(0.25F) : 0.0F) * (1.0F - a.near(0.0, 1.0, "in.dusk", "in.fort")), around(90.0, 130.0, 10.0, 0.0)),
			new Call("singer_call", 0.9F, 2000, 5600, a -> a.night() * (a.tide > 55.0F ? a.outside(0.2F) : 0.0F) * (1.0F - a.near(0.0, 1.0, "in.dusk", "in.fort")), around(100.0, 150.0, 10.0, 0.0)));

	/** A sound that comes a moment later. */
	private record Later(long at, String sound, float volume, Vec3 from, float pitch) {
		Later(long at, String sound, float volume, Vec3 from) {
			this(at, sound, volume, from, 1.0F);
		}
	}

	private static final Map<String, Loop> LOOPS = new HashMap<>();
	private static final Map<String, Integer> PAUSES = new HashMap<>();
	private static final List<Later> LATER = new ArrayList<>();
	private static final Around AROUND = new Around();
	private static final VoyageBirds BIRDS = new VoyageBirds(RANDOM);
	private static long time;
	private static float hourBefore = -1.0F;
	private static long hushedUntil;
	private static float volume;
	/** For the tests: the last single sounds. */
	private static final List<String> HEARD = new ArrayList<>();

	private VoyageAmbience() {
	}

	static void clear() {
		LOOPS.values().forEach(loop -> loop.target = 0.0F);
		PAUSES.clear();
		LATER.clear();
		BIRDS.arrive();
		VoyageCrowd.clear();
		hourBefore = -1.0F;
		hushedUntil = 0;
	}

	/** The world falls silent (or finds its voice again): no ambience for as long. */
	static void hush(int ticks) {
		hushedUntil = time + ticks;
	}

	static void tick(Minecraft client) {
		time++;
		ImmersionConfig config = ImmersionConfig.get();
		volume = config.planetAmbient ? config.planetAmbientVolume * GAIN : 0.0F;
		boolean here = VoyageClient.active() && client.level != null && client.player != null && OsmaraClient.active() && VoyagePlaces.known()
				&& VoyageClient.state().getStringOr("place", "").equals(Where.PLANET);

		if (client.isPaused()) {
			return;
		}

		if (!here || volume <= 0.0F || time < hushedUntil) {
			LOOPS.values().forEach(loop -> loop.target = 0.0F);
			LATER.clear();
			hourBefore = -1.0F;

			if (!here) {
				BIRDS.arrive();
			}

			tidy(client);
			return;
		}

		look(client);

		if (time % 4 == 0) {
			mix(client);
		}

		VoyageCrowd.tick(client, AROUND.at, time);
		calls(client);
		bells();
		later(client);
		tidy(client);
	}

	/** Where the ear is, on the map. */
	static Vec3 ear() {
		return AROUND.at;
	}

	/** How much of what is up in the sky gets to the ear: all of it in the open, very little in a house, nothing further in or down. */
	static float sky() {
		return Math.max(AROUND.open, AROUND.house * 0.1F);
	}

	/** Takes in where the ear is and how things are there. */
	private static void look(Minecraft client) {
		Vec3 eye = client.gameRenderer.mainCamera().position();
		Around a = AROUND;
		a.at = Osmara.toMap(eye);
		a.y = eye.y;
		a.hour = (float) OsmaraClient.hour(1.0F);
		a.tide = OsmaraClient.tide(1.0F);
		a.weather = OsmaraClient.weather(1.0F);

		if (time % 4 == 0) {
			boolean room = VoyagePlaces.indoors(a.at);
			boolean cave = room && (VoyagePlaces.in(a.at, "in.ruin") || VoyagePlaces.in(a.at, "in.skullcave") || VoyagePlaces.in(a.at, "in.gauge") || VoyagePlaces.in(a.at, "in.dusk")
					|| VoyagePlaces.in(a.at, "in.fort") || VoyagePlaces.in(a.at, "in.cove") || VoyagePlaces.in(a.at, "quarter.tunnels")
					|| VoyagePlaces.in(a.at, "in.choir") || VoyagePlaces.in(a.at, "in.mine"));
			// Under a roof that is no room one still hears most of it.
			float sky = room ? 0.0F : client.level.canSeeSky(BlockPos.containing(eye)) ? 1.0F : 0.6F;
			boolean deep = a.y < 54.0 && VoyagePlaces.in(a.at, "area.trench") || VoyagePlaces.in(a.at, "area.choir");
			boolean people = !VoyageMusic.fighting() && a.tide < 84.0F;
			a.open = Mth.approach(a.open, sky, 0.1F);
			a.house = Mth.approach(a.house, room && !cave ? 1.0F : 0.0F, 0.1F);
			a.canyon = Mth.approach(a.canyon, deep ? 1.0F : 0.0F, 0.04F);
			a.peace = Mth.approach(a.peace, people ? 1.0F : 0.0F, people ? 0.01F : 0.05F);
		}
	}

	private record Wish(Layer layer, float level) {
	}

	/** Decides how loud each loop is to be; the loudest get a voice (and their second one). */
	private static void mix(Minecraft client) {
		float share = volume * (FilmPlayer.running() ? 0.7F : 1.0F) * VoyageVoices.surroundings();
		List<Wish> wishes = new ArrayList<>();

		for (Layer layer : LAYERS) {
			float level = Mth.clamp(layer.level().of(AROUND) * share, 0.0F, 1.0F);

			if (level > FAINT) {
				wishes.add(new Wish(layer, level));
			} else {
				quiet(layer);
			}
		}

		wishes.sort(Comparator.comparingDouble(wish -> -wish.level()));

		for (int i = 0; i < wishes.size(); i++) {
			Layer layer = wishes.get(i).layer();
			float level = wishes.get(i).level();

			if (i >= MOST) {
				quiet(layer);
			} else if (layer.twin() == 0.0F) {
				voice(client, layer.sound(), layer, 1.0F, level);
			} else {
				// (Two that know nothing of each other are together as loud as one.)
				voice(client, layer.sound(), layer, 1.0F, level * 0.71F);
				voice(client, layer.sound() + "+", layer, layer.twin(), level * 0.71F);
			}
		}
	}

	private static void quiet(Layer layer) {
		for (String name : layer.twin() == 0.0F ? List.of(layer.sound()) : List.of(layer.sound(), layer.sound() + "+")) {
			if (LOOPS.get(name) instanceof Loop loop) {
				loop.target = 0.0F;
			}
		}
	}

	private static void voice(Minecraft client, String name, Layer layer, float pitch, float level) {
		Loop loop = LOOPS.get(name);
		boolean anew = loop == null || loop.isStopped() || loop.age > 40 && !client.getSoundManager().isActive(loop);

		if (anew) {
			// New, or the sound engine dropped it.
			loop = new Loop(layer, pitch);
			LOOPS.put(name, loop);
		}

		loop.target = Math.max(FAINT * 0.5F, Math.min(1.0F, level * loop.sway()));

		if (anew) {
			loop.move();
			client.getSoundManager().play(loop);
		}
	}

	private static void tidy(Minecraft client) {
		LOOPS.values().removeIf(loop -> loop.isStopped() || loop.target <= 0.0F && loop.age > 40 && !client.getSoundManager().isActive(loop));
	}

	private static void calls(Minecraft client) {
		for (Call call : CALLS) {
			int pause = PAUSES.computeIfAbsent(call.sound(), unused -> call.least() / 2 + RANDOM.nextInt(call.most()));

			if (pause > 0) {
				PAUSES.put(call.sound(), pause - 1);
				continue;
			}

			// (Asked for again a second later while it does not belong here.)
			float level = call.level().of(AROUND);
			Vec3 from = level > 0.08F ? call.from().apply(AROUND) : null;

			if (from == null) {
				PAUSES.put(call.sound(), 20 + RANDOM.nextInt(40));
				continue;
			}

			if (call.people() && VoyageCrowd.hushed()) {
				// (Not into the middle of a sentence.)
				PAUSES.put(call.sound(), 30 + RANDOM.nextInt(60));
				continue;
			}

			// No two alike: now near and clear, now hardly more than a hint of it.
			float loud = call.volume() * (0.4F + 0.6F * Math.min(1.0F, level)) * (call.people() ? 0.45F + 0.55F * RANDOM.nextFloat() : 1.0F);
			play(client, call.sound(), loud, from, 0.94F + 0.12F * RANDOM.nextFloat());
			float often = call.people() ? Math.max(0.3F, Math.min(1.0F, level)) : 1.0F;
			// (Many short pauses, a few long ones.)
			float share = RANDOM.nextFloat() * RANDOM.nextFloat();
			PAUSES.put(call.sound(), (int) ((call.least() + share * (call.most() - call.least())) / often));
		}

		for (VoyageBirds.Voice bird : BIRDS.tick(AROUND, VoyageBirds.quiet(client), VoyageBirds.seen(ActorScene.eye()))) {
			LATER.add(new Later(time + bird.after(), bird.sound(), bird.volume(), AROUND.at.add(bird.way()), bird.pitch()));
		}

		if (time % 20 == 0 && RANDOM.nextInt(16) == 0) {
			strokes();
		}

		if (time % 20 == 10 && RANDOM.nextInt(28) == 0) {
			stones();
		}
	}

	/** Somebody works at the bench: a few strokes of a hammer. */
	private static void strokes() {
		OsmaraMap.Mark bench = VoyagePlaces.mark(AROUND.at, 26.0, "town.workshop.bench");

		if (bench != null && AROUND.day(8.0, 18.0) * AROUND.peace > 0.5F && LATER.isEmpty()) {
			int count = 3 + RANDOM.nextInt(4);
			float loud = VoyagePlaces.in(AROUND.at, "in.workshop") ? 0.6F : 0.35F;

			for (int i = 0; i < count; i++) {
				LATER.add(new Later(time + 1 + i * 11 + RANDOM.nextInt(2), "hammer", loud * (0.8F + 0.2F * RANDOM.nextFloat()), bench.at()));
			}
		}
	}

	/** The ring of stones is never quite silent: one answers, very softly. */
	private static void stones() {
		if (AROUND.near(0.0, 1.0, "area.choir") > 0.0F && !VoyageMusic.fighting()) {
			int stone = 1 + RANDOM.nextInt(5);
			OsmaraMap.Mark pillar = VoyagePlaces.mark(AROUND.at, 80.0, "choir.pillar." + stone);

			if (pillar != null) {
				LATER.add(new Later(time + 1, "stone_" + stone, 0.16F, pillar.at().add(0.0, 3.0, 0.0)));
			}
		}
	}

	/** The bells of the tower: twice in the morning, three times when the fog comes in, and after them one more. */
	private static void bells() {
		float before = hourBefore;
		float now = AROUND.hour;
		hourBefore = now;

		if (before < 0.0F || now < before || now - before > 0.2F || FilmPlayer.running() || VoyageMusic.fighting() || OsmaraClient.shown("town.tower.fallen")) {
			return;
		}

		boolean morning = before < 6.3F && now >= 6.3F;
		boolean evening = before < 18.7F && now >= 18.7F;
		OsmaraMap.Mark tower = morning || evening ? VoyagePlaces.mark(AROUND.at, 420.0, "town.tower.bell") : null;

		if (tower == null) {
			return;
		}

		float loud = AROUND.outside(0.4F);

		for (int i = 0; i < (evening ? 3 : 2); i++) {
			LATER.add(new Later(time + 1 + i * 62, "bell", 0.9F * loud, tower.at()));
		}

		if (evening) {
			LATER.add(new Later(time + 290, "bell_extra", 0.8F * loud, tower.at()));
		}
	}

	private static void later(Minecraft client) {
		for (Iterator<Later> all = LATER.iterator(); all.hasNext();) {
			Later one = all.next();

			if (one.at() <= time) {
				all.remove();
				play(client, one.sound(), one.volume(), one.from(), one.pitch());
			}
		}
	}

	/** Plays a sound at a place of the map; what is far away is brought nearer, so that it is still heard, softly, from there. */
	private static void play(Minecraft client, String sound, float loud, Vec3 at, float pitch) {
		Vec3 way = at.subtract(AROUND.at);
		double far = way.length();
		double heard = far > 60.0 ? 60.0 + (far - 60.0) * 0.12 : far;
		Vec3 from = client.gameRenderer.mainCamera().position().add(far < 0.01 ? Vec3.ZERO : way.scale(heard / far));
		float gain = Math.min(1.0F, loud * Math.min(1.0F, volume));

		if (HEARD.size() >= 12) {
			HEARD.removeFirst();
		}

		HEARD.add(sound + " " + Math.round(gain * 100.0F) + " at " + Math.round(far));
		client.getSoundManager().play(new SimpleSoundInstance(SaberCraft.id("voyage." + sound), SoundSource.AMBIENT, gain, pitch, another(client, sound), false, 0,
				SoundInstance.Attenuation.LINEAR, from.x, from.y, from.z, false));
	}

	/** The takes of a sound that have not been heard since all of them were. */
	private static final Map<String, List<Integer>> TAKES = new HashMap<>();

	/** A roll of the dice by which the sound engine takes one it has not taken for longest (it would take the same one twice in a row). */
	private static RandomSource another(Minecraft client, String sound) {
		WeighedSoundEvents all = client.getSoundManager().getSoundEvent(SaberCraft.id("voyage." + sound));
		int count = all == null ? 0 : all.getWeight();

		if (count < 2) {
			return SoundInstance.createUnseededRandom();
		}

		List<Integer> left = TAKES.computeIfAbsent(sound, unused -> new ArrayList<>());

		if (left.isEmpty()) {
			for (int i = 0; i < count; i++) {
				left.add(i);
			}
		}

		// (The last one of a round stays out of the first half of the next.)
		int take = left.remove(RANDOM.nextInt(left.size() == count ? Math.max(1, count - 1) : left.size()));

		if (left.isEmpty()) {
			for (int i = 0; i < count; i++) {
				if (i != take) {
					left.add(i);
				}
			}

			left.add(take);
		}

		for (int i = 0; i < 400; i++) {
			long seed = RANDOM.nextLong();

			if (RandomSource.create(seed).nextInt(count) == take) {
				return RandomSource.create(seed);
			}
		}

		return SoundInstance.createUnseededRandom();
	}

	/** For the tests: the loops playing now and how loud each is, and the last single sounds (how loud, how far). */
	public static String describe() {
		StringBuilder text = new StringBuilder();
		LOOPS.forEach((name, loop) -> text.append(text.isEmpty() ? "" : ", ").append(name).append(' ').append(Math.round(loop.getVolume() * 100.0F)));
		return text + "; " + VoyageCrowd.describe() + "; heard " + HEARD;
	}

	/** One loop while it plays: follows its target, comes from its place. */
	private static final class Loop extends AbstractTickableSoundInstance {
		private final Layer layer;
		private float target;
		private int age;
		private final float speed;
		/** Where in its own swell it is. */
		private final double slow = RANDOM.nextDouble() * 100.0;
		private final double slower = RANDOM.nextDouble() * 100.0;

		Loop(Layer layer, float pitch) {
			super(net.minecraft.sounds.SoundEvent.createVariableRangeEvent(SaberCraft.id("voyage." + layer.sound())), SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
			this.layer = layer;
			this.looping = true;
			this.delay = 0;
			this.attenuation = SoundInstance.Attenuation.NONE;
			this.relative = true;
			this.volume = 0.0F;
			// (A hair off, so that two of them never fall into step.)
			this.speed = pitch * (0.985F + 0.03F * RANDOM.nextFloat());
			this.pitch = this.speed;
		}

		/** How much of its loudness it has by itself just now: it swells and sinks over half a minute and more, never the same way. */
		private float sway() {
			double t = this.age / 20.0;
			double wave = 0.6 * Math.sin(t / 5.9 + this.slower) + 0.4 * Math.sin(t / 2.3 + this.slow) * Math.sin(t / 17.0 + this.slower);
			return 1.0F + this.layer.sway() * (float) wave;
		}

		@Override
		public void tick() {
			this.age++;
			this.volume = Mth.approach(this.volume, this.target, STEP * Math.max(0.25F, Math.max(this.target, this.volume)));
			this.pitch = this.speed * (1.0F + this.layer.bend() * (float) Math.sin(this.age / 20.0 / 7.3 + this.slow) * (float) Math.sin(this.age / 20.0 / 23.0 + this.slower));

			if (this.target <= 0.0F && this.volume <= 0.001F && this.age > 10) {
				this.stop();
			} else {
				this.move();
			}
		}

		/** Only the direction counts (the loudness is worked out here); near by it comes from everywhere. */
		void move() {
			if (this.layer.from() == null) {
				return;
			}

			Vec3 at = this.layer.from().apply(AROUND);

			if (at != null) {
				Vec3 way = at.subtract(AROUND.at);
				this.relative = false;
				Vec3 eye = Minecraft.getInstance().gameRenderer.mainCamera().position();
				this.x = eye.x + way.x;
				this.y = eye.y + 5.0;
				this.z = eye.z + way.z;
			}
		}

		@Override
		public boolean canStartSilent() {
			return true;
		}
	}
}
