package com.phiro.sabercraft.voyage;

import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.OsmaraWorld;
import com.phiro.sabercraft.voyage.fight.Healing;

/**
 * Phase 34: the hand lamp, the lamps of the coast and what fears them.
 *
 * <p>A lamp of the coast is known by its mark ({@code lamp.3}, {@code town.lamp.7}). The seven old
 * ones ({@code lamp.1} to {@code lamp.7}) can be lit by whoever finds them and burn for good; the
 * others belong to the story: {@link #put} makes one that can be lit, {@link #light} and {@link #out}
 * change it, {@link #lit} asks.
 *
 * <p>The hand lamp ({@code has.lamp}) burns while {@code tmp.lamp} is set, as long as its ember
 * lasts; near any burning lamp it glows up again, slowly even in the pocket.
 */
public final class Lamps implements Feature {
	private static final int OLD = 7;
	private static final double NEAR = 70.0;
	/** How far a lamp keeps the creatures of the fog away. */
	private static final double HAND = 7.0;
	private static final double POST = 9.0;
	/** Light of lamps built into the world that does the same. */
	private static final int BRIGHT = 11;
	/** How long the ember lasts (ticks). */
	private static final int EMBER = 20 * 150;

	/** The lamps of a session, and the one in the hand. */
	private static final class Lit {
		/** Lamps by their mark: where they shine. */
		final Map<String, Vec3> heads = new HashMap<>();
		/** The marks of those that are the story's. */
		final java.util.Set<String> posts = new java.util.LinkedHashSet<>();
		float ember = Float.NaN;
		boolean on;
		boolean warned;
	}

	private static Lit of(VoyageSession s) {
		return s.data(Lit.class, Lit::new);
	}

	// --- For the story and the creatures -----------------------------------------------------------------------

	/** Whether a lamp keeps creatures away from that point (the space of the player's place). */
	public static boolean safe(VoyageSession session, Vec3 at) {
		if (session.has("tmp.lamp") && session.near(at, session.has("up.lamp2") ? HAND + 3.0 : HAND)) {
			return true;
		}

		for (Map.Entry<String, Vec3> lamp : of(session).heads.entrySet()) {
			if (lit(session, lamp.getKey()) && lamp.getValue().distanceToSqr(at) < POST * POST) {
				return true;
			}
		}

		if (!session.on(Where.PLANET)) {
			return false;
		}

		BlockPos pos = BlockPos.containing(session.world(at.add(0.0, 0.6, 0.0)));
		return session.level().getBrightness(LightLayer.BLOCK, pos) >= BRIGHT;
	}

	/** Whether a lamp burns ({@code id}: its mark). */
	public static boolean lit(VoyageSession session, String id) {
		return session.has("lit." + id);
	}

	/** How many of the marks with that beginning burn ({@code town.lamp.}). */
	public static int lit(VoyageSession session, String prefix, int most) {
		int n = 0;

		for (int i = 1; i <= most; i++) {
			n += lit(session, prefix + i) ? 1 : 0;
		}

		return n;
	}

	/**
	 * A lamp of the story at a mark: if none is built there, an iron post is set up. Dark, one lights
	 * it by holding the use key.
	 */
	public static void put(VoyageSession session, String id, boolean burns) {
		if (!Where.known(id)) {
			return;
		}

		of(session).posts.add(id);
		head(session, id);
		session.set("lit." + id, burns);
		lay(session, id);
	}

	/** Lights a lamp ({@code quiet}: without a flare). */
	public static void light(VoyageSession session, String id, boolean quiet) {
		if (lit(session, id) || !Where.known(id)) {
			return;
		}

		session.set("lit." + id);
		Vec3 head = head(session, id);

		if (!quiet && session.on(Where.PLANET)) {
			session.sound("voyage.lamp_on", head, 1.0F, 1.0F);
			session.effect("lampflare", head, 1.0);
			session.after(6, () -> session.effect("embers", head, 0.6));
		}

		lay(session, id);
	}

	/** Puts a lamp out. */
	public static void out(VoyageSession session, String id) {
		if (!lit(session, id)) {
			return;
		}

		session.unset("lit." + id);

		if (session.on(Where.PLANET)) {
			session.sound("voyage.lamp_out", head(session, id), 0.9F, 1.0F);
		}

		lay(session, id);
	}

	/** The lamps the story put up are gone again. */
	public static void clear(VoyageSession session, String prefix) {
		Lit lit = of(session);

		for (String id : java.util.List.copyOf(lit.posts)) {
			if (id.startsWith(prefix)) {
				lit.posts.remove(id);
				lit.heads.remove(id);
				session.unset("lit." + id);
				session.unspot("light." + id);
				Actor actor = session.actor("lamp." + id);

				if (actor != null) {
					session.remove(actor);
				}

				shine(session, Where.of(id).at(), false);
			}
		}
	}

	/** Where a lamp shines: in the lamp built nearest to its mark, else a man's height over it. */
	private static Vec3 head(VoyageSession session, String id) {
		return of(session).heads.computeIfAbsent(id, name -> {
			Built built = built(Where.of(name).at());
			return built != null ? built.head : Where.of(name).at().add(0.0, 2.6, 0.0);
		});
	}

	private record Built(String kind, Vec3 head) {
	}

	private static @Nullable Built built(Vec3 at) {
		Built best = null;
		double nearest = 3.6;

		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				for (int dy = -2; dy <= 3; dy++) {
					for (OsmaraMap.Prop prop : OsmaraMap.get().props((int) Math.floor(at.x) + dx, (int) Math.floor(at.y) + dy, (int) Math.floor(at.z) + dz)) {
						String kind = prop.type().id;

						if (!kind.contains("lamp")) {
							continue;
						}

						double off = Math.hypot(prop.x() - at.x, prop.z() - at.z);

						double[] shine = off < nearest ? shine(kind.replace("_off", "")) : null;

						if (shine != null) {
							double turn = Math.toRadians(prop.yaw());
							nearest = off;
							best = new Built(kind, new Vec3(prop.x() - Math.sin(turn) * shine[1], prop.y() + shine[0], prop.z() + Math.cos(turn) * shine[1]));
						}
					}
				}
			}
		}

		return best;
	}

	/** How large the lantern is that the flame stands in, beside the one on a cairn. */
	private static float scale(Vec3 at) {
		Built built = built(at);
		return built == null ? 1.0F : built.kind.startsWith("lamp_street") ? 1.18F : built.kind.startsWith("lamp_crook") ? 0.95F : 1.0F;
	}

	private static double @Nullable [] shine(String kind) {
		if (kind.equals("cairn_lamp")) {
			// (Its flame stands behind the glass; the light of the map may begin lower.)
			return new double[] {1.72, 0.0, 12};
		}

		try {
			return Building.shine(kind);
		} catch (IllegalArgumentException none) {
			return null;
		}
	}

	// --- In the world ----------------------------------------------------------------------------------------------

	@Override
	public void begin(VoyageSession session) {
		if (!OsmaraMap.get().ready()) {
			return;
		}

		for (int i = 1; i <= OLD; i++) {
			if (Where.known("lamp." + i)) {
				head(session, "lamp." + i);
			}
		}
	}

	/** What stands and can be used at a lamp near the player. */
	private static void lay(VoyageSession s, String id) {
		if (!s.on(Where.PLANET)) {
			return;
		}

		Vec3 head = head(s, id);
		Where mark = Where.of(id);
		boolean burns = lit(s, id);
		boolean near = s.near(head, NEAR);
		String key = "lamp." + id;
		Actor actor = s.actor(key);

		if (!near) {
			if (actor != null) {
				s.remove(actor);
			}

			s.unspot("light." + id);
			s.unspot("rest." + id);
			return;
		}

		boolean own = built(mark.at()) == null;

		if (actor == null) {
			// (A lamp that is built there only needs its flame.)
			Actor fresh = new Actor(key, own ? "lamp:0" : "find:flame", own ? mark : new Where(Where.PLANET, head, mark.yaw()));
			fresh.attentive = false;
			fresh.radius = 0.2F;
			fresh.height = own ? 3.6F : 0.4F;
			fresh.scale = own ? 1.0F : scale(mark.at());
			fresh.state = burns ? 1 : 2;
			s.asQuest("", () -> s.add(fresh));
		} else {
			actor.state = burns ? 1 : 2;
		}

		shine(s, head, burns);

		if (burns) {
			s.unspot("light." + id);

			if (id.startsWith("lamp.") && s.spot("rest." + id) == null) {
				s.asQuest("", () -> Healing.place(s, id, mark));
			}
		} else if (s.spot("light." + id) == null && s.near(head, 12.0)) {
			Vec3 hand = new Vec3(head.x, Math.min(head.y, mark.at().y + 1.7), head.z);
			s.asQuest("", () -> s.spot("light." + id, hand).text("lamp").hold(30).radius(0.8F).reach(3.8F).then(x -> lightUp(x, id)));
		}
	}

	private static void lightUp(VoyageSession s, String id) {
		light(s, id, false);

		if (of(s).posts.contains(id)) {
			return;
		}

		// One of the old lamps of the coast.
		s.set("got." + id);
		s.after(24, () -> s.resonance(3));
		s.after(60, () -> {
			int n = lit(s, "lamp.", OLD);
			Finds.say(s, "lamp.lit." + Math.clamp(n, 1, OLD));
		});
		s.safe(Where.of(id));
		fill(s, 1.0F);
	}

	/** Real light in the cell where it shines. */
	private static void shine(VoyageSession s, Vec3 head, boolean on) {
		ServerLevel level = s.level(Where.PLANET);
		BlockPos cell = BlockPos.containing(head.add(Vec3.atLowerCornerOf(s.origin(Where.PLANET))));

		if (level.getChunkSource().getChunkNow(cell.getX() >> 4, cell.getZ() >> 4) == null) {
			return;
		}

		for (int up = 0; up < 3; up++) {
			BlockPos at = cell.above(up);
			BlockState there = level.getBlockState(at);

			if (on && there.isAir()) {
				level.setBlock(at, Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 14), OsmaraWorld.QUIET);
				return;
			}

			if (there.is(Blocks.LIGHT)) {
				if (!on) {
					level.setBlock(at, Blocks.AIR.defaultBlockState(), OsmaraWorld.QUIET);
				}

				return;
			}
		}
	}

	@Override
	public void tick(VoyageSession s) {
		if (s.time() % 20 == 9 && s.on(Where.PLANET) && !s.filming()) {
			for (String id : java.util.List.copyOf(of(s).heads.keySet())) {
				lay(s, id);
			}
		}

		this.hand(s);
	}

	// --- The hand lamp --------------------------------------------------------------------------------------------------

	private static int most(VoyageSession s) {
		return EMBER * (s.has("up.lamp2") ? 3 : s.has("up.lamp") ? 2 : 1);
	}

	/** How much of the ember is left (0..1). */
	public static float ember(VoyageSession s) {
		Lit lit = of(s);

		if (Float.isNaN(lit.ember)) {
			lit.ember = s.progress().counts.containsKey("lamp.ember") ? s.count("lamp.ember") / 1000.0F : 1.0F;
		}

		return lit.ember;
	}

	/** Gives it more to burn. */
	public static void fill(VoyageSession s, float share) {
		of(s).ember = Math.min(1.0F, ember(s) + share);
		tell(s);
	}

	private void hand(VoyageSession s) {
		Lit lit = of(s);
		boolean on = s.has("tmp.lamp");
		float ember = ember(s);

		if (on != lit.on) {
			lit.on = on;
			lit.warned = false;

			if (on && ember < 0.05F) {
				// (Lit by the story: it does not go out at once.)
				lit.ember = 0.5F;
			}

			s.sound(on ? "voyage.lamp_on" : "voyage.lamp_out", null, 0.55F, on ? 1.25F : 1.1F);
			tell(s);
		}

		boolean near = s.time() % 10 == 0 && this.warm(s);

		if (near && ember < 1.0F) {
			lit.ember = Math.min(1.0F, ember + 0.05F);
		} else if (on && !s.filming() && !s.talking() && !s.has("tmp.lamp.full")) {
			lit.ember = Math.max(0.0F, ember - 1.0F / most(s));

			if (lit.ember < 0.2F && !lit.warned) {
				lit.warned = true;
				s.sound("voyage.lamp_low", null, 0.7F, 1.0F);
				s.hint("lamp.low");
			}

			if (lit.ember <= 0.0F) {
				s.unset("tmp.lamp");
				s.hint("lamp.gone");
			}
		} else if (!on && s.time() % 20 == 0 && ember < 1.0F) {
			lit.ember = Math.min(1.0F, ember + 0.004F);
		}

		if ((on || near) && s.time() % 20 == 0) {
			tell(s);
		}

		if (s.time() % 100 == 50 && s.has("has.lamp")) {
			s.progress().counts.put("lamp.ember", Math.round(lit.ember * 1000.0F));
		}
	}

	/** Whether a lamp of the coast burns within reach. */
	private boolean warm(VoyageSession s) {
		if (!s.on(Where.PLANET)) {
			return true;
		}

		return s.level().getBrightness(LightLayer.BLOCK, BlockPos.containing(s.world(s.pos().add(0.0, 1.0, 0.0)))) >= BRIGHT;
	}

	private static void tell(VoyageSession s) {
		CompoundTag tag = new CompoundTag();
		tag.putBoolean("on", s.has("tmp.lamp"));
		tag.putFloat("ember", ember(s));
		tag.putBoolean("far", s.has("up.lamp2"));
		s.cue("lamp", tag);
	}

	@Override
	public boolean action(VoyageSession session, String action, String text, CompoundTag data) {
		if (!action.equals("lamp")) {
			return false;
		}

		if (!session.has("has.lamp")) {
			session.hint("lamp.none");
		} else if (session.has("tmp.lamp")) {
			session.unset("tmp.lamp");
		} else if (ember(session) < 0.05F) {
			session.hint("lamp.empty");
			session.sound("voyage.lamp_out", null, 0.4F, 1.4F);
		} else if (!session.filming() && !session.talking()) {
			session.set("tmp.lamp");
		}

		return true;
	}

	@Override
	public void state(VoyageSession session, CompoundTag state) {
		state.putFloat("ember", ember(session));
	}
}
