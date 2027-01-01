package com.phiro.sabercraft.client.voyage.fight;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.ability.SaberAbilityClient;
import com.phiro.sabercraft.client.combat.FirstPersonPose;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.lang.KeyNames;
import com.phiro.sabercraft.client.planet.OsmaraSky;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageHud;

/**
 * Phase 34: what the Force shows of the world: the light on what it can move, on ledges the leap
 * reaches, the shimmer of a place that remembers, the grey while one listens to it.
 */
final class ForceScene {
	/** Something marked in the world: its kind ({@code lever ledge echo}), where, whether it is meant now. */
	private record Mark(String kind, Vec3 at, int value) {
	}

	private static final int PALE = 0xCFE4F4;
	private static final int ECHO = 0xBFE6E0;

	private static final List<Mark> MARKS = new ArrayList<>();
	private static CompoundTag told = new CompoundTag();
	private static @Nullable Vec3 ledge;
	/** How long that ledge has been looked at (0..1). */
	private static float ledgeIn;
	private static boolean listening;
	private static float grey;
	private static float greyBefore;
	private static float raised;
	private static float raisedBefore;
	private static float shine;
	private static int age;
	private static @Nullable Loop loop;

	private ForceScene() {
	}

	static void init() {
		VoyageClient.on("force", tag -> {
			told = tag;
			MARKS.clear();
			ListTag marks = tag.getListOrEmpty("marks");

			for (int i = 0; i < marks.size(); i++) {
				CompoundTag mark = marks.getCompoundOrEmpty(i);
				Vec3 at = VoyageClient.at(mark);

				if (at != null) {
					MARKS.add(new Mark(mark.getStringOr("kind", ""), at, mark.getIntOr("value", 0)));
				}
			}
		});
		VoyageClient.on("echo", tag -> {
			listening = tag.getBooleanOr("on", false);
			FightFx.flash(0xE8F4F0, listening ? 0.35F : 0.18F, 16);
		});
		ActorScene.layer(ForceScene::draw);
	}

	static void clear() {
		MARKS.clear();
		told = new CompoundTag();
		listening = false;
		grey = 0.0F;
		greyBefore = 0.0F;
		raised = 0.0F;
		raisedBefore = 0.0F;
		ledge = null;
		OsmaraSky.grey(0.0F);
	}

	static boolean leapWaits() {
		return told.getIntOr("leap", 0) > 0;
	}

	static @Nullable Vec3 ledge() {
		return ledge;
	}

	/** How heavy what the player holds with it looks (0: nothing, 0.2: a crate, 1: a stone as big as a gate). */
	static float weight() {
		ActorView actor = told.getBooleanOr("held", false) ? ActorScene.actor(told.getIntOr("aim", 0)) : null;
		return actor == null ? 0.0F : Mth.clamp(actor.def.radius() * actor.def.height() * actor.def.scale() * 0.4F, 0.15F, 1.0F);
	}

	static void shone() {
		shine = 1.0F;
	}

	static void tick(Minecraft client) {
		age++;
		LocalPlayer player = client.player;
		greyBefore = grey;
		grey = Mth.approach(grey, listening ? 1.0F : 0.0F, 0.07F);
		raisedBefore = raised;
		raised = Mth.approach(raised, FightClient.lamp() >= 0 ? 1.0F : 0.0F, 0.17F);
		shine *= 0.94F;

		if (!FilmPlayer.running() && (grey > 0.0F || greyBefore > 0.0F)) {
			OsmaraSky.grey(grey * 0.72F);
		}

		// The ledge meant: the one nearest to where one looks, if the leap carries that far.
		Vec3 eye = player.getEyePosition();
		Vec3 look = player.getLookAngle();
		boolean far = VoyageClient.has("up.leap2");
		Vec3 best = null;
		double nearest = 0.94;
		Vec3 echo = null;

		for (Mark mark : MARKS) {
			if (mark.kind.equals("ledge")) {
				Vec3 to = mark.at.subtract(player.position());

				if (Math.hypot(to.x, to.z) < (far ? 11.0 : 9.0) && to.y < (far ? 5.4 : 4.5) && to.y > -7.0 && to.lengthSqr() > 2.0) {
					double meant = mark.at.add(0.0, 0.4, 0.0).subtract(eye).normalize().dot(look);

					if (meant > nearest) {
						nearest = meant;
						best = mark.at;
					}
				}
			} else if (mark.kind.equals("echo") && (echo == null || mark.at.distanceToSqr(eye) < echo.distanceToSqr(eye))) {
				echo = mark.at;
			}
		}

		ledgeIn = best != null && best.equals(ledge) ? Math.min(1.0F, ledgeIn + 0.16F) : best == null ? Math.max(0.0F, ledgeIn - 0.1F) : 0.0F;
		ledge = best;

		if (echo != null && echo.distanceToSqr(eye) < 24.0 * 24.0) {
			if (loop == null || loop.isStopped() || !loop.at.equals(echo)) {
				loop = new Loop(echo);
				client.getSoundManager().play(loop);
			}
		} else {
			loop = null;
		}
	}

	/** The soft sound of such a place while one is near it. */
	private static final class Loop extends AbstractTickableSoundInstance {
		private final Vec3 at;

		Loop(Vec3 at) {
			super(SoundEvent.createVariableRangeEvent(SaberCraft.id("voyage.echo_loop")), SoundSource.AMBIENT, RandomSource.create());
			this.at = at;
			this.x = at.x;
			this.y = at.y + 1.0;
			this.z = at.z;
			this.looping = true;
			this.volume = 0.05F;
			this.attenuation = SoundInstance.Attenuation.LINEAR;
		}

		@Override
		public void tick() {
			if (loop != this || !VoyageClient.active()) {
				this.volume -= 0.05F;

				if (this.volume <= 0.0F) {
					this.stop();
				}
			} else {
				this.volume = Math.min(listening ? 0.35F : 0.8F, this.volume + 0.03F);
			}
		}

		@Override
		public boolean canStartSilent() {
			return true;
		}
	}

	// --- The hand ---------------------------------------------------------------------------------------------------

	/** The blade held up as a lamp ({@code SaberCombat} asks for each frame). */
	static FirstPersonPose hand(FirstPersonPose pose, float partial) {
		float in = Mth.lerp(partial, raisedBefore, raised);

		if (in <= 0.0F) {
			return pose;
		}

		in = in * in * (3.0F - 2.0F * in);
		float tremble = Mth.sin((age + partial) * 0.5F) * 0.008F;
		return pose.copy().lerpTo(new FirstPersonPose(0.42F + tremble, -0.62F, 0.12F, 86.0F, 4.0F, 0.0F), in);
	}

	// --- In the world -------------------------------------------------------------------------------------------------

	private static void draw(MeshBuilder b, float partial, Vec3 eye, Frustum frustum) {
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		float time = age + partial;

		for (Mark mark : MARKS) {
			Vec3 at = mark.at.subtract(corner);
			double off = at.distanceTo(eye);

			switch (mark.kind) {
				case "echo" -> echo(b, at, eye, time, Mth.clamp((float) (40.0 - off) / 16.0F, 0.0F, 1.0F) * (mark.value > 0 ? 0.4F : 1.0F));
				case "ledge" -> {
					boolean meant = mark.at.equals(ledge);
					float much = 0.1F * Mth.clamp((float) (18.0 - off) / 8.0F, 0.0F, 1.0F) + (meant ? 0.75F * ledgeIn : 0.0F);
					ledge(b, at, eye, time, much);
				}
				case "lever" -> {
					float much = Mth.clamp((float) (22.0 - off) / 8.0F, 0.0F, 1.0F) * (mark.value > 0 ? 1.0F : 0.45F);
					float size = (mark.value > 0 ? 0.3F : 0.2F) * (0.9F + 0.1F * Mth.sin(time * 0.15F));
					FightScene.star(b, at.add(eye.subtract(at).normalize().scale(0.35)), eye, size, Math.round(much * 200.0F) << 24 | PALE);
				}
				default -> {
				}
			}
		}

		ActorView aimed = ActorScene.actor(told.getIntOr("aim", 0));

		if (aimed != null) {
			boolean held = told.getBooleanOr("held", false);
			brackets(b, aimed, eye, held ? 0.55F + 0.2F * Mth.sin(time * 0.3F) : 0.8F, held ? 0.5F : 0.22F);

			if (held) {
				tether(b, aimed, partial, eye, time, 1.0F);
			}
		} else if (FilmPlayer.running() && VoyageClient.count(com.phiro.sabercraft.voyage.Force.HAND) > 1) {
			// (In a film as well: between the hand that is stretched out and the stone it stopped.)
			ActorView slab = ActorScene.actor("m5.slab");

			if (slab != null) {
				tether(b, slab, partial, eye, time, 0.6F);
			}
		}

		if (shine > 0.02F && Minecraft.getInstance().player != null) {
			Vec3 up = Minecraft.getInstance().player.getEyePosition(partial).subtract(corner).add(Minecraft.getInstance().player.getViewVector(partial).scale(1.5)).add(0.0, 0.75, 0.0);
			FightScene.star(b, up, eye, 0.4F * shine, Math.round(shine * 200.0F) << 24 | 0xFFF6DC);
		}
	}

	/** Pale threads that rise and pass, over a faint ring on the ground. */
	private static void echo(MeshBuilder b, Vec3 at, Vec3 eye, float time, float much) {
		if (much <= 0.02F) {
			return;
		}

		for (int i = 0; i < 16; i++) {
			float own = i * 2.399F;
			float turn = time * (0.006F + (i % 5) * 0.0016F) + own;
			float r = 0.35F + 0.62F * Mth.frac(i * 0.618F);
			float rise = Mth.frac(time * (0.0035F + (i % 4) * 0.001F) + i * 0.37F);
			float strength = Mth.sin(rise * Mth.PI);
			strength *= strength * (0.55F + 0.45F * Mth.sin(time * 0.05F + own * 3.0F));
			double x = at.x + Mth.cos(turn) * r;
			double z = at.z + Mth.sin(turn) * r;
			double y = at.y + 0.1 + rise * 1.9;
			float length = 0.25F + 0.4F * Mth.frac(i * 0.77F);
			int alpha = Math.round(170.0F * strength * much);

			if (alpha > 3) {
				Vec3 low = new Vec3(x, y, z);
				Vec3 high = new Vec3(x + Mth.sin(time * 0.03F + own) * 0.06, y + length, z + Mth.cos(time * 0.03F + own) * 0.06);
				FightScene.streak(b, low, high, eye, 0.045F, alpha / 4 << 24 | ECHO);
				FightScene.streak(b, low, high, eye, 0.012F, alpha << 24 | 0xF0FFFC);
			}
		}

		float breath = 0.5F + 0.5F * Mth.sin(time * 0.045F);
		FightScene.ring(b, at, 0.85F + 0.12F * breath, 0.05F, Math.round((60.0F + 60.0F * breath) * much) << 24 | ECHO);
	}

	/** The edge one can leap to: a short line of light and what rises from it. */
	private static void ledge(MeshBuilder b, Vec3 at, Vec3 eye, float time, float much) {
		if (much <= 0.02F) {
			return;
		}

		FightScene.ring(b, at, 0.62F, 0.045F, Math.round(200.0F * much) << 24 | PALE);
		FightScene.ring(b, at, 0.4F, 0.4F, Math.round(46.0F * much) << 24 | PALE);

		for (int i = 0; i < 8; i++) {
			float a = i * Mth.PI / 4.0F + time * 0.01F;
			float rise = Mth.frac(time * 0.018F + i * 0.37F);
			Vec3 from = at.add(Mth.cos(a) * 0.62, 0.05 + rise * 0.7, Mth.sin(a) * 0.62);
			FightScene.streak(b, from, from.add(0.0, 0.22, 0.0), eye, 0.014F, Math.round(220.0F * much * (1.0F - rise)) << 24 | PALE);
		}
	}

	/** Corners of light round what can be taken hold of. */
	private static void brackets(MeshBuilder b, ActorView actor, Vec3 eye, float much, float share) {
		double r = actor.def.radius() * actor.def.scale() + 0.04;
		double h = actor.def.height() * actor.def.scale() + 0.04;
		AABB box = new AABB(actor.x - r, actor.y - 0.02, actor.z - r, actor.x + r, actor.y + h, actor.z + r);
		int argb = Math.round(much * 230.0F) << 24 | PALE;

		for (int i = 0; i < 8; i++) {
			Vec3 at = new Vec3((i & 1) == 0 ? box.minX : box.maxX, (i & 2) == 0 ? box.minY : box.maxY, (i & 4) == 0 ? box.minZ : box.maxZ);
			double x = (box.maxX - box.minX) * share * ((i & 1) == 0 ? 1.0 : -1.0);
			double y = (box.maxY - box.minY) * share * ((i & 2) == 0 ? 1.0 : -1.0);
			double z = (box.maxZ - box.minZ) * share * ((i & 4) == 0 ? 1.0 : -1.0);
			FightScene.streak(b, at, at.add(x, 0.0, 0.0), eye, 0.014F, argb);
			FightScene.streak(b, at, at.add(0.0, y, 0.0), eye, 0.014F, argb);
			FightScene.streak(b, at, at.add(0.0, 0.0, z), eye, 0.014F, argb);
		}
	}

	/** The air between the hand and what it holds. */
	private static void tether(MeshBuilder b, ActorView actor, float partial, Vec3 eye, float time, float much) {
		LocalPlayer player = Minecraft.getInstance().player;
		Vec3 look = player.getViewVector(partial);
		Vec3 side = new Vec3(-look.z, 0.0, look.x).normalize().scale(player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1.0 : -1.0);
		boolean own = Minecraft.getInstance().options.getCameraType().isFirstPerson() && !FilmPlayer.running();
		// (Before one's own eyes where the hand of the view is, from outside where the arm of the figure ends.)
		Vec3 hand = own ? eye.add(look.scale(0.7)).add(side.scale(-0.45)).subtract(0.0, 0.4, 0.0)
				: player.getPosition(partial).subtract(Vec3.atLowerCornerOf(ActorScene.origin())).add(0.0, 1.36, 0.0).add(side.scale(-0.32)).add(look.scale(0.72));
		Vec3 to = new Vec3(actor.x, actor.y + actor.def.height() * actor.def.scale() * 0.5, actor.z);
		Vec3 up = new Vec3(0.0, 1.0, 0.0);

		for (int thread = 0; thread < 3; thread++) {
			// (Not strings out of the palm: they begin and end as nothing, beside one another.)
			double off = thread * Math.PI * 2.0 / 3.0 + time * 0.04;
			Vec3 from = hand.add(side.scale(Math.cos(off) * 0.16)).add(up.scale(Math.sin(off) * 0.16));
			Vec3 last = from;

			for (int i = 1; i <= 12; i++) {
				float t = i / 12.0F;
				float wave = Mth.sin(t * Mth.PI) * 0.2F;
				Vec3 next = from.lerp(to, t).add(side.scale(Mth.sin(time * 0.35F + t * 7.0F + thread * 2.1F) * wave)).add(up.scale(Mth.cos(time * 0.28F + t * 6.0F + thread * 2.1F) * wave));
				FightScene.streak(b, last, next, eye, 0.006F, Math.round(58.0F * much * Mth.sin((t - 0.5F / 12.0F) * Mth.PI)) << 24 | PALE);
				last = next;
			}
		}
	}

	// --- On the screen ----------------------------------------------------------------------------------------------------

	static void hud(GuiGraphicsExtractor graphics, Minecraft client, Font font, int width, int height, float partial) {
		float veil = Mth.lerp(partial, greyBefore, grey);

		if (veil > 0.01F) {
			graphics.fill(0, 0, width, height, Math.round(veil * 34.0F) << 24 | 0x9FB4B8);
			int edge = Math.round(veil * 150.0F) << 24 | 0x1A2428;
			graphics.fillGradient(0, 0, width, height / 4, edge, 0x001A2428);
			graphics.fillGradient(0, height - height / 4, width, height, 0x001A2428, edge);
		}

		boolean held = told.getBooleanOr("held", false);
		boolean lever = lever();

		if (!labels()) {
			return;
		}

		int y = height / 2 - 4;

		if (!held && VoyageClient.has("skill.pull")) {
			row(graphics, font, width, y, KeyNames.of(SaberAbilityClient.PULL_KEY), VoyageClient.text("use.force_pull"));
			y += 13;
		}

		if (VoyageClient.has("skill.push") && !(lever && !held)) {
			row(graphics, font, width, y, KeyNames.of(SaberAbilityClient.PUSH_KEY), VoyageClient.text(held ? "use.force_throw" : "use.force_push"));
		}
	}

	private static boolean lever() {
		boolean lever = false;

		for (Mark mark : MARKS) {
			lever |= mark.kind.equals("lever") && mark.value > 0;
		}

		return lever;
	}

	/** Whether it stands beside the crosshair what the Force can do there now. */
	public static boolean labels() {
		return told.getBooleanOr("held", false) || told.getIntOr("aim", 0) != 0 || lever();
	}

	private static void row(GuiGraphicsExtractor graphics, Font font, int width, int y, Component key, Component words) {
		int keyWide = font.width(key) + 6;
		// Beside the crosshair, clear of what the use key does.
		int x = width / 2 + 40;
		graphics.fill(x - 3, y - 2, x + keyWide + 7 + font.width(words), y + 10, 0x6C0A1018);
		graphics.outline(x, y - 1, keyWide, 10, 0xC0000000 | PALE);
		graphics.text(font, key, x + 3, y, 0xFF000000 | PALE);
		graphics.text(font, words, x + keyWide + 4, y, 0xFF000000 | VoyageHud.TEXT);
	}
}
