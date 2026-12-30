package com.phiro.sabercraft.client.menu;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.state.gui.PanoramaRenderState;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import com.phiro.sabercraft.SaberCraft;

/**
 * Phase 34: what stands behind the main menu: the harbour town of the second chapter in the evening light, all round,
 * turned slowly like the game's own panorama (as fast as the game's accessibility options say). The six pictures
 * were taken in the game itself, from a point over the roofs (the test command {@code around}), so nothing of the menu
 * and no person's name is in them.
 */
public final class TitlePanorama {
	public static final Identifier PLACE = Identifier.fromNamespaceAndPath(SaberCraft.MOD_ID, "textures/gui/title/town");
	/** How high the picture reaches (degrees): less than the game's 85, so that houses at its edges are not drawn out. */
	public static final float VIEW = 68.0F;
	/** How far it looks down. */
	private static final float DOWN = 7.0F;
	/** Degrees in a tick. */
	private static final float SPEED = 0.08F;
	private static @Nullable CubeMap cube;
	/** How far it has turned (degrees), and how much further a test wants to look. */
	private static float turned;
	private static float ahead;
	private static int drawn;

	private TitlePanorama() {
	}

	/** With the game's own panorama: its pictures belong to the textures that are loaded before the menu is shown. */
	public static void register(TextureManager textures) {
		if (cube == null) {
			cube = new CubeMap(PLACE);
		}

		cube.registerTextures(textures);
	}

	/** A frame of a menu: it turns a little further, one and a half degrees in a second, faster or slower as the player has set it. */
	public static void extract() {
		Minecraft client = Minecraft.getInstance();
		turned = Mth.wrapDegrees(turned + (float) (client.getDeltaTracker().getRealtimeDeltaTicks() * client.gameRenderer.gameRenderState().optionsRenderState.panoramaSpeed) * SPEED);
		client.gameRenderer.gameRenderState().guiRenderState.panoramaRenderState = new PanoramaRenderState(-turned);
	}

	/** Draws it in place of the game's; false: the game's own is wanted. */
	public static boolean draw(float spin) {
		if (cube == null || !TitleStyle.enabled()) {
			return false;
		}

		cube.render(DOWN, spin + ahead);
		drawn++;
		return true;
	}

	public static void close() {
		if (cube != null) {
			cube.close();
			cube = null;
		}
	}

	/** For the tests: turned so far on (degrees). */
	public static void aheadForTest(float degrees) {
		ahead = degrees;
	}

	/** For the tests: how often it was drawn, and how far it had turned (degrees). */
	public static float[] toldForTest() {
		return new float[] {drawn, turned};
	}
}
