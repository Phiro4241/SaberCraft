package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.droid.DroidType;
import com.phiro.sabercraft.story.Story;

/** Phase 34: the second chapter's answers to what the rest of the mod asks a story (see {@code Stories}). */
public final class VoyageLinks {
	private VoyageLinks() {
	}

	private static @Nullable VoyageSession at(BlockPos origin) {
		for (VoyageSession session : Voyage.sessions()) {
			if (session.falcon.equals(origin)) {
				return session;
			}
		}

		return null;
	}

	public static boolean holds(BlockPos origin) {
		return at(origin) != null;
	}

	/** The lightsaber is not dropped. */
	public static boolean keepSaber(ServerPlayer player, ItemStack stack) {
		if (!Voyage.playing(player) || stack.isEmpty() || !stack.is(Items.NETHERITE_SWORD) || !player.isAlive()) {
			return false;
		}

		Inventory inventory = player.getInventory();

		if (inventory.getSelectedItem().isEmpty()) {
			inventory.setItem(inventory.getSelectedSlot(), stack.copy());
		} else if (!inventory.add(stack.copy())) {
			return false;
		}

		player.inventoryMenu.sendAllDataToRemote();
		return true;
	}

	/** Down the Falcon's ramp: out onto the planet where she stands, when the story lets one. */
	public static boolean exit(ServerPlayer player) {
		VoyageSession session = Voyage.session(player);

		if (session == null) {
			return false;
		}

		for (Quest.Stage stage : session.stages()) {
			if (stage.uses.get("falcon.ramp") != null) {
				session.asQuest(stage.quest.id, () -> stage.uses.get("falcon.ramp").accept(session));
				return true;
			}
		}

		if (session.has("falcon.landed") && Where.known("falcon.outside") && !session.filming() && session.every("tmp.ramp", 60)) {
			session.travel(Where.of("falcon.outside"), null);
		}

		return true;
	}

	/** The people aboard, for the doors that open for them. */
	public static void figuresAt(BlockPos origin, Story.FigureSink out) {
		VoyageSession session = at(origin);

		if (session == null) {
			return;
		}

		Vec3 corner = Vec3.atLowerCornerOf(origin);

		for (Actor actor : session.actors()) {
			if (Where.FALCON.equals(actor.place) && !actor.hidden && !actor.down()) {
				List<Vec3> intent = new ArrayList<>();
				actor.ahead(4.0).forEach(point -> intent.add(point.add(corner)));
				out.accept("voyage." + actor.id, actor.pos().add(corner), intent, false);
			}
		}
	}

	public static @Nullable Component sitterAt(BlockPos origin, Vec3 at) {
		VoyageSession session = at(origin);

		if (session == null) {
			return null;
		}

		Vec3 corner = Vec3.atLowerCornerOf(origin);

		for (Actor actor : session.actors()) {
			if (Where.FALCON.equals(actor.place) && actor.pose == Actor.Pose.SIT && !actor.hidden) {
				Vec3 where = actor.pos().add(corner);

				if (Math.abs(where.x - at.x) < 0.7 && Math.abs(where.z - at.z) < 0.7 && Math.abs(where.y - at.y) < 1.2) {
					return Component.translatable(Script.PREFIX + actor.name);
				}
			}
		}

		return null;
	}

	/** The guard and the dash are the saber's own; the Force is this chapter's (its features take the key). */
	public static boolean allows(ServerPlayer player, String ability) {
		VoyageSession session = Voyage.session(player);

		if (session == null || "guard".equals(ability) || "dash".equals(ability)) {
			return session == null || !session.filming() && !session.talking();
		}

		session.action("force", ability, new net.minecraft.nbt.CompoundTag());
		return false;
	}

	public static @Nullable Component droidAbility(ServerPlayer player, DroidType type) {
		VoyageSession session = Voyage.session(player);

		if (session != null) {
			session.action("droid", type.id(), new net.minecraft.nbt.CompoundTag());
		}

		return null;
	}
}
