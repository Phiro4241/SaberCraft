package com.phiro.sabercraft.client.voyage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.ImmersionConfig;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Voices;

/**
 * Phase 34: the spoken lines of the second chapter ({@link Voices}): in the language the game is set to, one at a time,
 * and never longer than their scene: a film that ends or is skipped, a memory that fades, a death, the way out of the
 * world all end them. They stand still while the game does (as everything on Minecraft's slider for voices), and music and
 * surroundings make room for them.
 */
public final class VoyageVoices {
	/** How fast a voice goes that is not wanted any more (ticks). */
	private static final int OUT = 4;
	/** How far one hears somebody who stands there (blocks): a memory is quiet, but clear all over its place. */
	private static final float REACH = 34.0F;
	/** So little of a line has been heard that it can begin once more without getting in the way of the next (ticks). */
	private static final int HARDLY = 24;

	private static @Nullable Voice now;
	/** What was being said as the language changed: it is said once more in the new one, as soon as the game goes on. */
	private static @Nullable Voice anew;
	private static float room;
	/** Who spoke last (0: nobody who is here): whoever has said it stops talking with the hands. */
	private static int spoke;

	private VoyageVoices() {
	}

	/** A line of the film that runs. */
	static void film(Film.Line line) {
		say(line.key(), null, true);
		ActorView who = ActorScene.actor(line.speaker());

		if (now != null && who != null) {
			now.nods = who.id;
			spoke = who.id;
		}
	}

	/** A line said by somebody who is there (their number), or by nobody in sight (0). */
	static void line(String key, int actor) {
		ActorView who = actor == 0 ? null : ActorScene.actor(actor);
		say(key, who, false);
	}

	/**
	 * A line of a conversation: whoever spoke before it falls silent, whether this one has a recording or not. (The same
	 * line shown once more, because another screen came in between, goes on being said.)
	 */
	static void talk(String key, int actor) {
		if (now != null && !now.goes && now.talk && now.key.equals(key)) {
			return;
		}

		stop();
		spoke = 0;
		say(key, actor == 0 ? null : ActorScene.actor(actor), false);

		if (now != null) {
			now.talk = true;
		}
	}

	/** The conversation is over, or goes on without whoever just spoke. */
	static void talked() {
		if (now != null && now.talk) {
			stop();
		}
	}

	/** A line that is listened to again in the book (empty: enough of it). */
	public static void again(String key) {
		if (key.isEmpty()) {
			talked();
		} else {
			talk(key, 0);
		}
	}

	/** How long the recording of a line is that would be heard now (ticks; 0: it is only read). */
	public static int heard(String key) {
		return ImmersionConfig.get().voiceVolume <= 0.0F || Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.VOICE) <= 0.0F ? 0 : Voices.ticks(key, german());
	}

	private static void say(String key, @Nullable ActorView who, boolean film) {
		boolean german = german();
		anew = null;

		if (Voices.ticks(key, german) == 0 || ImmersionConfig.get().voiceVolume <= 0.0F) {
			return;
		}

		stop();
		spoke = who == null ? 0 : who.id;
		now = new Voice("voice." + (german ? "de" : "en") + "." + key, key, who, film, Voices.ticks(key, german));
		Minecraft.getInstance().getSoundManager().play(now);
	}

	static boolean german() {
		return com.phiro.sabercraft.client.lang.SaberLanguage.effective().startsWith("de");
	}

	/**
	 * The language may be another now: nobody goes on in the old one. What is said in a conversation begins once more, in a
	 * memory only if it has hardly begun: films and memories do not wait, and the next line is in the new one.
	 */
	public static void turned() {
		Voice was = now;

		if (was != null && was.german != german()) {
			Minecraft.getInstance().getSoundManager().stop(was);
			now = null;
			anew = was.talk || !was.film && was.age <= HARDLY ? was : null;
		}
	}

	private static void anew() {
		Voice was = anew;

		if (was != null && !Minecraft.getInstance().isPaused()) {
			say(was.key, was.who, false);
			VoyageHud.anew(was.key);

			if (now != null) {
				now.talk = was.talk;
			}
		}
	}

	/** Whoever speaks falls silent. */
	static void stop() {
		anew = null;

		if (now != null) {
			now.goes = true;
			now = null;
		}
	}

	static void clear() {
		if (now != null) {
			Minecraft.getInstance().getSoundManager().stop(now);
			now = null;
		}

		anew = null;
		spoke = 0;
		room = 0.0F;
	}

	/** How far the head of whoever speaks goes with the words (degrees down). */
	static float nod(ActorView who, float partial) {
		Voice voice = now;

		if (voice == null || voice.nods != who.id || voice.goes) {
			return 0.0F;
		}

		return (0.45F - Voices.beat(voice.key, voice.german, voice.age + partial)) * -9.0F;
	}

	/** Whether that one has just said a line that was spoken, to its end. */
	static boolean said(int actor) {
		return actor == spoke && now == null;
	}

	static void tick() {
		if (now != null && (now.isStopped() || now.age > 5 && !Minecraft.getInstance().getSoundManager().isActive(now))) {
			now = null;
		}

		anew();
		room = Mth.approach(room, now == null ? 0.0F : 1.0F, now == null ? 0.06F : 0.16F);
	}

	/** How much of the music is left while somebody speaks. */
	public static float music() {
		return 1.0F - 0.48F * room;
	}

	/** How much of the sounds of the place. */
	static float surroundings() {
		return 1.0F - 0.4F * room;
	}

	/** For the tests: the line being spoken, and how far it is. */
	public static List<String> saysForTest() {
		List<String> says = new ArrayList<>();

		if (now != null && !now.isStopped()) {
			says.add(now.id + " " + now.age + "/" + now.lasts);
		}

		return says;
	}

	private static final class Voice extends AbstractTickableSoundInstance {
		private final String id;
		private final String key;
		private final @Nullable ActorView who;
		private final boolean film;
		private final int lasts;
		private final boolean german;
		private int nods;
		private int age;
		private boolean talk;
		private boolean goes;
		private float share = 1.0F;

		Voice(String id, String key, @Nullable ActorView who, boolean film, int lasts) {
			super(SoundEvent.createFixedRangeEvent(SaberCraft.id(id), REACH), SoundSource.VOICE, SoundInstance.createUnseededRandom());
			this.id = id;
			this.key = key;
			this.german = id.startsWith("voice.de.");
			this.nods = who == null ? 0 : who.id;
			this.who = who;
			this.film = film;
			this.lasts = lasts;
			this.looping = false;
			this.delay = 0;
			this.volume = ImmersionConfig.get().voiceVolume;
			this.pitch = 1.0F;
			this.relative = who == null;
			this.attenuation = who == null ? SoundInstance.Attenuation.NONE : SoundInstance.Attenuation.LINEAR;
			this.follow();
		}

		private void follow() {
			if (this.who != null) {
				Vec3 at = Vec3.atLowerCornerOf(ActorScene.origin()).add(this.who.x, this.who.y + this.who.face(), this.who.z);
				this.x = at.x;
				this.y = at.y;
				this.z = at.z;
			}
		}

		@Override
		public void tick() {
			this.age++;

			// (The film is over or was skipped; whoever said it is not there any more.)
			if (this.film && !FilmPlayer.running() || this.who != null && ActorScene.actor(this.who.key()) == null) {
				this.goes = true;
			}

			this.follow();

			if (this.goes) {
				this.share -= 1.0F / OUT;
			}

			this.volume = Math.max(0.0F, this.share) * ImmersionConfig.get().voiceVolume;

			if (this.share <= 0.0F || this.age > this.lasts + 20) {
				this.stop();
			}
		}
	}
}
