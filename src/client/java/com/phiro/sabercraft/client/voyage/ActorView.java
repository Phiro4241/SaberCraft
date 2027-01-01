package com.phiro.sabercraft.client.voyage;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.network.VoyageActorsPayload;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Show;

/**
 * Phase 34: an actor as it is drawn in one frame: between the server's last two words of it. Its
 * position is relative to the corner of the place ({@link ActorScene#origin}).
 */
public final class ActorView {
	private static final Actor.Pose[] POSES = Actor.Pose.values();

	public final int id;
	/** Who it is (told again when it is called something else). */
	public VoyageActorsPayload.Def def;
	/** The model's name and what stands after its colon. */
	public final String model;
	public final String variant;
	VoyageActorsPayload.Snap last;
	VoyageActorsPayload.Snap now;
	long lastAt;
	long nowAt;
	/** The position drawn. */
	public double x;
	public double y;
	public double z;
	public float yaw;
	public float head;
	public float headPitch;
	public float pitch;
	public float roll;
	/** How fast it goes (blocks a tick, smoothed) and how far its legs have gone (blocks walked). */
	public float speed;
	public float walked;
	/** Seconds of the frame clock (the same for all). */
	public float time;
	/** How long the animation and the reaction have gone on (ticks, fractions too). */
	public float actAge;
	public float reactAge;
	/** How long the actor has held this pose, 0 to 1 in the first half second (to blend into it), and the one before. */
	public float poseIn = 1.0F;
	public Actor.Pose pose = Actor.Pose.STAND;
	public Actor.Pose poseBefore = Actor.Pose.STAND;
	/** A value of its own for each model to keep something from frame to frame. */
	public final float[] memory = new float[16];
	/** Whatever its model keeps of it from frame to frame (gone when the actor is). */
	public @Nullable Object kept;
	/** Distance to the camera (blocks). */
	public double distance;

	ActorView(VoyageActorsPayload.Def def, VoyageActorsPayload.Snap snap, long at) {
		this.id = def.id();
		this.def = def;
		int colon = def.look().indexOf(':');
		this.model = colon < 0 ? def.look() : def.look().substring(0, colon);
		this.variant = colon < 0 ? "" : def.look().substring(colon + 1);
		this.last = snap;
		this.now = snap;
		this.lastAt = at;
		this.nowAt = at;
		this.pose = POSES[Math.floorMod(snap.pose(), POSES.length)];
		this.poseBefore = this.pose;
	}

	/** How far it has really got of late and how far its legs would have gone (blocks a tick, both fading alike), and where it was in the last frame. */
	private double gotX;
	private double gotY;
	private double gotZ;
	private double went;
	private double wasX = Double.NaN;
	private double wasY;
	private double wasZ;

	/**
	 * How fast its legs are to go: as fast as it is said to go, but not where it gets no further (held up by somebody, to and fro before a gap), nor when no
	 * word of it has come for a while ({@code silent}): nobody walks on the spot. {@code passed}: ticks since the last frame.
	 */
	float legs(float told, float passed, boolean silent) {
		double dx = this.x - this.wasX;
		double dy = this.y - this.wasY;
		double dz = this.z - this.wasZ;
		boolean jumped = Double.isNaN(this.wasX) || dx * dx + dy * dy + dz * dz > 2.25;
		this.wasX = this.x;
		this.wasY = this.y;
		this.wasZ = this.z;

		if (jumped || passed <= 0.0F) {
			return silent ? 0.0F : told;
		}

		double fade = Math.min(1.0, passed * 0.12);
		this.gotX += (dx / passed - this.gotX) * fade;
		this.gotY += (dy / passed - this.gotY) * fade;
		this.gotZ += (dz / passed - this.gotZ) * fade;
		this.went += (told - this.went) * fade;

		if (silent) {
			return 0.0F;
		}

		if (this.went < 0.008) {
			return told;
		}

		double share = Math.sqrt(this.gotX * this.gotX + this.gotY * this.gotY + this.gotZ * this.gotZ) / this.went;
		double legs = Math.clamp((share - 0.22) / 0.40, 0.0, 1.0);
		return told * (float) (legs * legs * (3.0 - 2.0 * legs));
	}

	/** Great opponents show what a blow does to them in ways of their own. */
	private static final java.util.Set<String> GREAT = java.util.Set.of("stroud", "crabmother", "oldtooth", "jorin", "warden");
	/** For so long whoever was hurt is red (ticks), as every creature of the game. */
	private static final int RED = 9;
	private long hurtAt = -1000L;

	/** Whether it has just lost health. */
	public boolean hurt() {
		return this.nowAt - this.hurtAt < RED && !GREAT.contains(this.model);
	}

	void receive(VoyageActorsPayload.Snap snap, long at) {
		if (snap.health() < this.now.health() - 0.01F) {
			this.hurtAt = at;
		}

		this.last = this.now;
		this.lastAt = this.nowAt;
		this.now = snap;
		this.nowAt = at;
		Actor.Pose next = POSES[Math.floorMod(snap.pose(), POSES.length)];

		if (next != this.pose) {
			this.poseBefore = this.pose;
			this.pose = next;
			this.poseIn = 0.0F;
		}
	}

	/** Whether it is so large that the least jump of it is seen: it goes by an even clock. */
	boolean heavy() {
		return this.model.equals("singer");
	}

	public String key() {
		return this.def.key();
	}

	/** What the server has said of it last: middle (x, y, z), yaw, pitch. For what goes on by ticks and not by pictures. */
	public double[] told() {
		return new double[] {this.now.x(), this.now.y(), this.now.z(), this.now.yaw(), this.now.pitch()};
	}

	public String act() {
		String act = this.now.act();

		if (act.startsWith("talk") && (Speech.said(this.id) || VoyageVoices.said(this.id))) {
			return "listen";
		}

		return act.startsWith(Show.MARK) ? act.substring(Show.MARK.length()) : act;
	}

	/** Whether that is a gesture made once, from its beginning. */
	public boolean shows() {
		return this.now.act().startsWith(Show.MARK);
	}

	/** How high the face is, as they stand, sit or kneel just now. */
	public double face() {
		Actor.Pose posture = this.pose != Actor.Pose.STAND ? this.pose : switch (this.act()) {
			case "sit_floor" -> Actor.Pose.GROUND;
			case "pray", "scrub", "kneelhurt" -> Actor.Pose.KNEEL;
			case "cower" -> Actor.Pose.CROUCH;
			default -> Actor.Pose.STAND;
		};

		double height = this.def.height() * this.def.scale();

		if (posture == Actor.Pose.SIT) {
			// (Every seat is as high, for a child too.)
			return com.phiro.sabercraft.client.voyage.figure.Moves.SEAT + height * 0.44;
		}

		return height * switch (posture) {
			case KNEEL, DOWN -> 0.62;
			case CROUCH -> 0.7;
			case GROUND -> 0.52;
			case LIE -> 0.2;
			default -> 0.86;
		};
	}

	public String held() {
		return this.now.held();
	}

	public int state() {
		return this.now.state();
	}

	public float progress() {
		return this.last.progress() + (this.now.progress() - this.last.progress()) * net.minecraft.util.Mth.clamp(this.share, 0.0F, 1.0F);
	}

	public int react() {
		return this.now.react();
	}

	/** From where the reaction came (world yaw). */
	public float reactYaw() {
		return this.now.reactYaw();
	}

	public float health() {
		return this.now.health();
	}

	public boolean flag(int bit) {
		return (this.now.flags() & bit) != 0;
	}

	public int mark() {
		return this.now.mark();
	}

	/** A number from the variant ({@code docker:12} is 12), else from its id: the same for the same person. */
	public int seed() {
		try {
			return this.variant.isEmpty() ? this.def.key().hashCode() : Integer.parseInt(this.variant);
		} catch (NumberFormatException e) {
			return this.variant.hashCode();
		}
	}

	float share;
}
