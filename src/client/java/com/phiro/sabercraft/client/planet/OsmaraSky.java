package com.phiro.sabercraft.client.planet;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;

/**
 * Phase 34: the light of the planet by its own clock: the game asks for the colours of sky, fog,
 * clouds and light as "environment attributes", and on the planet the answers come from here. Its
 * days are pale gold, its evenings coral, its nights blue-green; a salt storm and the fog of the
 * tide close in on all of it.
 */
public final class OsmaraSky {
	/** One moment of the day. Colours are RGB; cloud and dawn carry an alpha. */
	private record Moment(double hour, int sky, int fog, int light, float strength, int ambient, int cloud, float stars, int dawn) {
	}

	private static final Moment[] DAY = {
			new Moment(0.0, 0x0B1420, 0x16262E, 0x8FB4D8, 0.34F, 0x11161D, 0x50303C48, 0.90F, 0x00000000),
			new Moment(4.6, 0x101C2A, 0x203039, 0x93B2D4, 0.34F, 0x11161D, 0x50343F4A, 0.80F, 0x00000000),
			new Moment(6.0, 0x4A6078, 0xC79A86, 0xFFD2B0, 0.62F, 0x100F11, 0x90E8B8A0, 0.25F, 0xC0FFA070),
			new Moment(7.6, 0x6E98AE, 0xE6C9A8, 0xFFEAD2, 0.92F, 0x0C0C0D, 0xB0FFEAD6, 0.0F, 0x50FFB080),
			new Moment(10.0, 0x6FA2BA, 0xE2D6BC, 0xFFFAF0, 1.0F, 0x0C0D10, 0xB0FFF8EC, 0.0F, 0x00FFB080),
			new Moment(15.0, 0x6B9DB6, 0xE4D4B4, 0xFFF6E6, 1.0F, 0x0C0D10, 0xB0FFF6E4, 0.0F, 0x00FF9A58),
			new Moment(17.6, 0x5F86A0, 0xE8B98A, 0xFFDDB4, 0.90F, 0x0D0C0D, 0xB0FFD8B0, 0.0F, 0x60FF9A58),
			new Moment(19.0, 0x3E5872, 0xD08468, 0xFFB98C, 0.64F, 0x100F13, 0xA0E89878, 0.08F, 0xD0FF7848),
			new Moment(20.3, 0x1B2A3E, 0x5A4E62, 0xB8A8D0, 0.42F, 0x12141C, 0x70786880, 0.5F, 0x40C06070),
			new Moment(21.6, 0x0C1622, 0x18282F, 0x90B4D8, 0.34F, 0x11161D, 0x50303C48, 0.9F, 0x00C06070),
			new Moment(24.0, 0x0B1420, 0x16262E, 0x8FB4D8, 0.34F, 0x11161D, 0x50303C48, 0.9F, 0x00000000)};

	/** An override for films and set pieces ("the light goes out of the world"): 0 none .. 1 full. */
	private static volatile float grey;

	private OsmaraSky() {
	}

	public static void grey(float amount) {
		grey = amount;
	}

	static float grey() {
		return grey;
	}

	/** What the game shall see for an attribute, or null: its own answer. */
	public static @Nullable Object value(EnvironmentAttribute<?> attribute, float partial) {
		if (!OsmaraClient.active()) {
			return null;
		}

		double hour = OsmaraClient.hour(partial);

		if (attribute == EnvironmentAttributes.SUN_ANGLE || attribute == EnvironmentAttributes.STAR_ANGLE) {
			return sun(hour);
		}

		if (attribute == EnvironmentAttributes.MOON_ANGLE) {
			return sun(hour) + 172.0F;
		}

		if (attribute == EnvironmentAttributes.SUNRISE_SUNSET_COLOR) {
			return fade(argb(hour, 5), 1.0F - Math.max(OsmaraClient.weather(partial), inFog(partial)));
		}

		if (attribute == EnvironmentAttributes.SKY_COLOR) {
			return 0xFF000000 | muted(lerp(closed(partial), rgb(hour, 0), fog(hour, partial)));
		}

		if (attribute == EnvironmentAttributes.FOG_COLOR) {
			return 0xFF000000 | muted(fog(hour, partial));
		}

		if (attribute == EnvironmentAttributes.SKY_LIGHT_COLOR) {
			return 0xFF000000 | muted(lerp(inFog(partial) * 0.6F, rgb(hour, 2), 0xBFD8D8));
		}

		if (attribute == EnvironmentAttributes.AMBIENT_LIGHT_COLOR) {
			return 0xFF000000 | rgb(hour, 3);
		}

		if (attribute == EnvironmentAttributes.SKY_LIGHT_FACTOR) {
			return number(hour, 0) * (1.0F - 0.25F * OsmaraClient.weather(partial)) * (1.0F - 0.4F * grey);
		}

		// (Where the air is painted over the picture, its own stars and clouds are in it. Out in space there are none, whatever draws the sky there.)
		if (attribute == EnvironmentAttributes.STAR_BRIGHTNESS) {
			return OsmaraAir.painting() ? 0.0F : number(hour, 1) * (1.0F - closed(partial));
		}

		if (attribute == EnvironmentAttributes.CLOUD_COLOR) {
			return OsmaraAir.painting() || OsmaraClient.space() ? 0 : fade(argb(hour, 4), 1.0F - 0.9F * closed(partial));
		}

		if (attribute == EnvironmentAttributes.FOG_START_DISTANCE) {
			return mix(inFog(partial), mix(OsmaraClient.weather(partial), 40.0F, 4.0F), 1.0F);
		}

		if (attribute == EnvironmentAttributes.FOG_END_DISTANCE) {
			return mix(inFog(partial), mix((float) Math.sqrt(OsmaraClient.weather(partial)), 720.0F, 58.0F), 40.0F);
		}

		if (attribute == EnvironmentAttributes.SKY_FOG_END_DISTANCE) {
			return mix(closed(partial), 420.0F, 40.0F);
		}

		return null;
	}

	/** The sun's angle: 0 at noon, 90 when it sets (degrees). */
	static float sun(double hour) {
		return (float) ((hour - 12.7) * 15.0 * (hour > 5.0 && hour < 20.4 ? 0.93 : 0.95));
	}

	/** 0..1: how far the eye is below the top of the fog (0 in a room: the fog stays out of it). */
	static float inFog(float partial) {
		float tide = OsmaraClient.tide(partial);

		if (tide <= 0.0F) {
			return 0.0F;
		}

		double eye = Minecraft.getInstance().gameRenderer.mainCamera().position().y;
		return (float) Math.clamp((tide - eye) / 5.0 + 0.2, 0.0, 1.0) * Weather.outside(partial);
	}

	private static float closed(float partial) {
		return Math.max(OsmaraClient.weather(partial), inFog(partial));
	}

	/** The colour of the fog of the tide: milky by day, with a light of its own at night. */
	public static int tideColour(double hour) {
		float day = number(hour, 0);
		return lerp(Math.clamp((day - 0.34F) / 0.6F, 0.0F, 1.0F), 0x24474E, 0xC6CEC6);
	}

	static int fog(double hour, float partial) {
		int c = rgb(hour, 1);
		float storm = OsmaraClient.weather(partial);

		if (storm > 0.0F) {
			float day = 0.25F + 0.75F * number(hour, 0);
			c = lerp(storm, c, scale(0xC2B296, day));
		}

		return lerp(inFog(partial), c, tideColour(hour));
	}

	private static int muted(int c) {
		return muted(c, grey);
	}

	static int muted(int c, float grey) {
		if (grey <= 0.0F) {
			return c;
		}

		int l = ((c >> 16 & 255) * 3 + (c >> 8 & 255) * 6 + (c & 255)) / 10;
		return lerp(grey, c, l << 16 | l << 8 | l);
	}

	// --- Between the moments -----------------------------------------------------------------------

	private static int at(double hour) {
		int i = 0;

		while (i < DAY.length - 2 && DAY[i + 1].hour <= hour) {
			i++;
		}

		return i;
	}

	private static float between(int i, double hour) {
		float t = (float) Math.clamp((hour - DAY[i].hour) / (DAY[i + 1].hour - DAY[i].hour), 0.0, 1.0);
		return t * t * (3.0F - 2.0F * t);
	}

	private static int colour(Moment m, int what) {
		return switch (what) {
			case 0 -> m.sky;
			case 1 -> m.fog;
			case 2 -> m.light;
			case 3 -> m.ambient;
			case 4 -> m.cloud;
			default -> m.dawn;
		};
	}

	/** A colour of the hour; what: 0 sky, 1 fog, 2 light, 3 light in the dark, 4 clouds, 5 dawn. */
	static int rgb(double hour, int what) {
		int i = at(hour);
		return lerp(between(i, hour), colour(DAY[i], what), colour(DAY[i + 1], what));
	}

	static int argb(double hour, int what) {
		int i = at(hour);
		float t = between(i, hour);
		int a = colour(DAY[i], what);
		int b = colour(DAY[i + 1], what);
		return Math.round(mix(t, a >>> 24, b >>> 24)) << 24 | lerp(t, a & 0xFFFFFF, b & 0xFFFFFF);
	}

	/** 0: how strong the light of the sky is, 1: the stars. */
	static float number(double hour, int what) {
		int i = at(hour);
		float t = between(i, hour);
		return what == 0 ? mix(t, DAY[i].strength, DAY[i + 1].strength) : mix(t, DAY[i].stars, DAY[i + 1].stars);
	}

	static float mix(float t, float a, float b) {
		return a + (b - a) * t;
	}

	static int lerp(float t, int a, int b) {
		int r = Math.round(mix(t, a >> 16 & 255, b >> 16 & 255));
		int g = Math.round(mix(t, a >> 8 & 255, b >> 8 & 255));
		int bl = Math.round(mix(t, a & 255, b & 255));
		return r << 16 | g << 8 | bl;
	}

	static int scale(int c, float f) {
		return lerp(f, 0, c);
	}

	private static int fade(int c, float f) {
		return Math.round((c >>> 24) * Math.clamp(f, 0.0F, 1.0F)) << 24 | c & 0xFFFFFF;
	}
}
