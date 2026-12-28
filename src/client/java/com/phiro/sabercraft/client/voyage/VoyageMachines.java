package com.phiro.sabercraft.client.voyage;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.voyage.Actor;

/**
 * Phase 34: what one hears of the droids close by: wheels, fans, brushes while they move or work, a joint
 * when one turns its head, now and then a small tone to itself. All of it is soft and ends a few steps away,
 * each kind sounds of its own work, and never do several begin at the same moment. They say nothing by
 * themselves in films and while somebody speaks.
 */
final class VoyageMachines {
	/** From where on one hears nothing of them (blocks), and so many of them run on at a time at most. */
	private static final double NEAR = 13.0;
	private static final int LOOPS = 3;

	/**
	 * A kind: how high it speaks, the sound of its going (empty: none) with loudness and pitch, how much of that is
	 * there while it stands, the sound of its steps (its length in blocks), what one hears of its work and how often
	 * (ticks), and with which acts.
	 */
	private record Kind(float voice, String goes, float loud, float pitch, float idle, String steps, float step, String work, int every, String acts) {
	}

	private static final Map<String, Kind> KINDS = Map.of(
			"r2v7", new Kind(1.25F, "roll", 0.7F, 1.22F, 0.0F, "", 0.0F, "servo", 34, " open count repair tinker "),
			"m31", new Kind(1.75F, "roll", 0.3F, 1.7F, 0.0F, "", 0.0F, "servo", 40, " write read count "),
			"lifter", new Kind(0.62F, "roll", 1.0F, 0.82F, 0.0F, "", 0.0F, "lift", 80, " haul hoist count open "),
			"brush", new Kind(1.5F, "brush", 0.7F, 1.0F, 0.0F, "", 0.0F, "servo", 70, " think "),
			"courier", new Kind(1.35F, "roll", 0.7F, 1.45F, 0.0F, "", 0.0F, "servo", 45, " knock trade read think "),
			"fogeye", new Kind(1.1F, "fan", 0.9F, 1.0F, 0.75F, "", 0.0F, "servo", 60, " lookout think write "),
			"salvor", new Kind(0.72F, "", 0.0F, 1.0F, 0.0F, "tap", 0.34F, "winch", 90, " haul tinker repair count hoist "),
			"clerk", new Kind(0.86F, "", 0.0F, 1.0F, 0.0F, "", 0.0F, "stamp", 95, " write "),
			"lamper", new Kind(1.0F, "", 0.0F, 1.0F, 0.0F, "", 0.0F, "tink", 75, " light tinker repair trade "),
			"repair", new Kind(1.6F, "", 0.0F, 1.0F, 0.0F, "", 0.0F, "servo", 48, " repair tinker hammer weld hoist "));

	/** What is kept of one of them from tick to tick. */
	private static final class Ear {
		private final RandomSource random;
		private float head;
		private float turned;
		private float walked = Float.NaN;
		private float gone;
		private int servo;
		private int work;
		private int word;
		private int bell;
		private int seen;
		private @Nullable Run run;

		Ear(int seed) {
			this.random = RandomSource.create(seed * 31L + 7L);
			this.word = 60 + this.random.nextInt(400);
			this.work = 10 + this.random.nextInt(40);
			this.bell = 80 + this.random.nextInt(300);
		}
	}

	private static final Map<Integer, Ear> EARS = new HashMap<>();
	private static int time;
	/** When the last small sound of any of them began. */
	private static int last;

	private VoyageMachines() {
	}

	static void clear() {
		EARS.values().forEach(ear -> {
			if (ear.run != null) {
				ear.run.want = 0.0F;
			}
		});
		EARS.clear();
	}

	static void tick(Minecraft client) {
		if (client.isPaused()) {
			return;
		}

		time++;

		if (client.level == null || !VoyageClient.active()) {
			clear();
			return;
		}

		Vec3 eye = ActorScene.eye();
		boolean film = FilmPlayer.running();
		boolean talk = film || VoyageHud.speaking() || client.gui.screen() instanceof TalkScreen;

		for (ActorView a : ActorScene.actors()) {
			Kind kind = KINDS.get(a.model);

			if (kind == null || eye.distanceToSqr(a.x, a.y + 0.5, a.z) > NEAR * NEAR) {
				continue;
			}

			Ear ear = EARS.computeIfAbsent(a.id, Ear::new);
			boolean first = Float.isNaN(ear.walked);
			float went = first ? 0.0F : Math.abs(a.walked - ear.walked);
			float turn = first ? 0.0F : Math.abs(Mth.wrapDegrees(a.head + a.yaw - ear.head));
			ear.head = a.head + a.yaw;
			ear.walked = a.walked;
			ear.seen = time;

			if (a.pose == Actor.Pose.DOWN || a.pose == Actor.Pose.LIE) {
				silence(ear);
				continue;
			}

			String act = " " + a.act() + " ";
			boolean works = !a.act().isEmpty() && kind.acts.contains(act);
			goes(client, a, kind, ear, Mth.clamp(a.speed * 11.0F, 0.0F, 1.0F));

			if (kind.step > 0.0F && (ear.gone += went) > kind.step) {
				ear.gone = 0.0F;
				play(a, kind.steps, 0.5F, 0.94F + 0.12F * ear.random.nextFloat());
			}

			if (film) {
				continue;
			}

			// (A head that has turned a good way, or a whole droid on the spot.)
			ear.turned = Math.max(0.0F, ear.turned * 0.86F + turn);

			if (ear.turned > 22.0F && time > ear.servo && free(5)) {
				ear.servo = time + 26 + ear.random.nextInt(50);
				ear.turned = 0.0F;
				play(a, "servo", 0.4F, Mth.sqrt(kind.voice) * (0.94F + 0.12F * ear.random.nextFloat()));
			}

			if (works && !kind.work.isEmpty() && --ear.work <= 0 && free(4)) {
				ear.work = (int) (kind.every * (0.7F + 0.8F * ear.random.nextFloat()));
				play(a, kind.work, 0.62F, (kind.work.equals("servo") ? Mth.sqrt(kind.voice) : 1.0F) * (0.93F + 0.14F * ear.random.nextFloat()));
			}

			if (a.model.equals("courier") && went > 0.05F && --ear.bell <= 0 && !talk && free(20)) {
				ear.bell = 260 + ear.random.nextInt(700);
				play(a, "bell", 0.5F, 1.0F);
			}

			if (!talk && --ear.word <= 0 && free(30)) {
				ear.word = 420 + ear.random.nextInt(1100);
				play(a, "chirp", 0.5F, kind.voice * (0.95F + 0.1F * ear.random.nextFloat()));
			}
		}

		EARS.values().removeIf(ear -> {
			if (time - ear.seen < 4) {
				return false;
			}

			silence(ear);
			return ear.run == null || ear.run.isStopped();
		});
	}

	/** Whether nothing small of any of them has begun these last ticks (and then it is taken). */
	private static boolean free(int ticks) {
		if (time - last < ticks) {
			return false;
		}

		last = time;
		return true;
	}

	private static void silence(Ear ear) {
		if (ear.run != null) {
			ear.run.want = 0.0F;
		}
	}

	private static void play(ActorView a, String sound, float volume, float pitch) {
		VoyageSounds.play("voyage.machine_" + sound, volume, Mth.clamp(pitch, 0.5F, 2.0F), at(a));
	}

	private static Vec3 at(ActorView a) {
		return Vec3.atLowerCornerOf(ActorScene.origin()).add(a.x, a.y + Math.min(1.2, a.def.height() * 0.6), a.z);
	}

	/** The sound of its going: there while it goes, higher the faster. */
	private static void goes(Minecraft client, ActorView a, Kind kind, Ear ear, float speed) {
		if (kind.goes.isEmpty()) {
			return;
		}

		boolean sweeps = a.model.equals("brush") && (a.act().equals("sweep") || a.act().equals("scrub"));
		float want = kind.loud * Math.max(Math.max(kind.idle, sweeps ? 1.0F : 0.0F), speed);

		if (ear.run != null && ear.run.isStopped()) {
			ear.run = null;
		}

		if (ear.run == null && want > 0.05F && EARS.values().stream().filter(other -> other.run != null).count() < LOOPS) {
			ear.run = new Run("voyage.machine_" + kind.goes, at(a));
			client.getSoundManager().play(ear.run);
		}

		if (ear.run != null) {
			ear.run.want = want;
			ear.run.high = kind.pitch * (0.86F + 0.2F * speed);
			ear.run.at = at(a);
		}
	}

	private static final class Run extends AbstractTickableSoundInstance {
		private Vec3 at;
		private float want;
		private float high = 1.0F;
		private int still;

		Run(String id, Vec3 at) {
			super(SoundEvent.createVariableRangeEvent(SaberCraft.id(id)), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
			this.looping = true;
			this.delay = 0;
			this.volume = 0.001F;
			this.at = at;
			this.x = at.x;
			this.y = at.y;
			this.z = at.z;
		}

		@Override
		public void tick() {
			this.volume = Mth.approach(this.volume, this.want, 0.07F);
			this.pitch = Mth.approach(this.pitch, this.high, 0.03F);
			this.x = this.at.x;
			this.y = this.at.y;
			this.z = this.at.z;
			this.still = this.volume <= 0.002F ? this.still + 1 : 0;

			// (Runs on without a sound for a while: it will go on soon.)
			if (this.still > 50) {
				this.stop();
			}
		}

		@Override
		public boolean canStartSilent() {
			return true;
		}
	}
}
