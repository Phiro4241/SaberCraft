package com.phiro.sabercraft.gametest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

import com.phiro.sabercraft.client.interior.ArrivalFilm;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.FilmPlayer;

/**
 * Six square pictures of the world from one point, one for every side of a cube: what the main menu turns round slowly.
 * As the game takes them for its own menu ({@code Minecraft.grabPanoramixScreenshot}), but from any point of the map, in
 * any size, and every side in frames of its own: what is to be seen from there has to be found and built first. The
 * clock of the world stands still meanwhile, so that their edges fit.
 */
final class Around {
	private final ClientGameTestContext context;
	private final Clock clock;

	/** Stops and starts the world's clock. */
	interface Clock {
		void freeze(boolean still);
	}

	Around(ClientGameTestContext context, Clock clock) {
		this.context = context;
		this.clock = clock;
	}

	/** {@code size}: of a picture as drawn; {@code smaller}: so many of its dots make one of the file. */
	void take(Vec3 map, float yaw, int size, int smaller, String name) {
		Vec3 at = map.add(ActorScene.origin().getX(), 0.0, ActorScene.origin().getZ());
		int[] window = this.context.computeOnClient(client -> new int[] {client.getWindow().getWidth(), client.getWindow().getHeight()});
		Sparse.full(true);

		try {
			// (Small at first: in the size of the pictures that would take minutes.)
			this.context.runOnClient(client -> this.wide(client, true, 256, 256));

			for (int i = 0; i < 6; i++) {
				this.look(at, yaw, i, 30);
			}

			this.clock.freeze(true);
			this.context.waitTicks(4);

			for (int i = 0; i < 6; i++) {
				String file = "around_" + name + "_" + i + ".png";
				this.context.runOnClient(client -> this.wide(client, true, 256, 256));
				this.look(at, yaw, i, 10);
				this.context.runOnClient(client -> this.wide(client, true, size, size));
				this.context.waitTicks(3);
				this.context.runOnClient(client -> Screenshot.grab(client.gameDirectory, file, client.gameRenderer.mainRenderTarget(), smaller, message -> {
				}));
				this.context.waitTicks(2);
			}
		} finally {
			this.clock.freeze(false);
			this.context.runOnClient(client -> {
				FilmPlayer.cameraForTest(null);
				this.wide(client, false, window[0], window[1]);
			});
			Sparse.full(false);
		}
	}

	private void look(Vec3 at, float yaw, int side, int ticks) {
		float round = yaw + (side < 4 ? side * 90.0F : 0.0F);
		float down = side == 4 ? -90.0F : side == 5 ? 90.0F : 0.0F;
		this.context.runOnClient(client -> FilmPlayer.cameraForTest(new ArrivalFilm.Shot(at, round, down)));
		this.context.waitTicks(ticks);
	}

	private void wide(Minecraft client, boolean on, int width, int height) {
		if (on) {
			client.gameRenderer.mainCamera().enablePanoramicMode();
		} else {
			client.gameRenderer.mainCamera().disablePanoramicMode();
		}

		client.player.setInvisible(on);
		client.gameRenderer.setRenderBlockOutline(!on);
		client.getWindow().setWidth(width);
		client.getWindow().setHeight(height);
		client.gameRenderer.mainRenderTarget().resize(width, height);
	}
}
