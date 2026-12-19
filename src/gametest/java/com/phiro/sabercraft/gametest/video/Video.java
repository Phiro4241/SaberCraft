package com.phiro.sabercraft.gametest.video;

import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;

/**
 * Promo video recording for the project's short (test-only, never part of the mod's JAR).
 *
 * <p>A virtual clock replaces the game's time source while a video session runs: every rendered
 * frame advances it by exactly 1/60 s while a clip is being captured (three frames per game tick,
 * at partial ticks 0, 1/3 and 2/3) and by one tick otherwise. However slowly the software renderer
 * draws a frame, the game, its films, animations and sounds see a steady 60 frames per second.
 * Each captured frame is read back from the main render target and piped into ffmpeg; the sounds
 * the game starts are logged with their frame so the clip's audio can be rebuilt in sync.
 */
public final class Video {
	private Video() {
	}

	// --- The clock -------------------------------------------------------------------------------------

	private static volatile boolean clockOn;
	private static volatile long nanos;
	private static volatile boolean sixty;
	/** Which of the three frames of a tick this one is (0 = the frame that ticks). */
	private static int phase;

	public static void installClock() {
		nanos = System.nanoTime() / 1_000_000L * 1_000_000L;
		phase = 0;
		Util.setTimeSource(() -> nanos);
		clockOn = true;
	}

	public static void uninstallClock() {
		clockOn = false;
		sixty = false;
		Util.setTimeSource(System::nanoTime);
	}

	public static boolean clockOn() {
		return clockOn;
	}

	public static long nanos() {
		return nanos;
	}

	/** At the start of each frame (render thread). */
	public static void beginFrame() {
		if (!clockOn) {
			return;
		}

		if (sixty) {
			phase = (phase + 1) % 3;
			nanos += phase == 0 ? 16_666_666L : 16_666_667L;
		} else {
			phase = 0;
			nanos += 50_000_000L;
		}

		Consumer<Double> director = Video.director;

		if (director != null) {
			director.accept((nanos - directorStart) / 1.0E9);
		}
	}

	/** Ticks this frame (instead of the wall clock's). */
	public static int ticksThisFrame() {
		return phase == 0 ? 1 : 0;
	}

	public static float partialThisFrame() {
		return phase / 3.0F;
	}

	public static float deltaTicks() {
		return sixty ? 1.0F / 3.0F : 1.0F;
	}

	// --- The director: things done every frame (smooth looks, camera paths) ---------------------------------

	public record Pose(Vec3 position, float yaw, float pitch, float roll, float fov) {
	}

	public interface Shot {
		@Nullable Pose at(double seconds, float partial);
	}

	private static volatile @Nullable Shot camera;
	private static volatile @Nullable Consumer<Double> director;
	private static volatile long pathStart;
	private static volatile long directorStart;
	public static volatile boolean hideScreens;
	/** A field of view for every frame (degrees), 0 = the game's own (a film's camera keeps its place but sees wider). */
	public static volatile float fovOverride;
	public static volatile boolean hideFilmScreen = true;

	public static void camera(@Nullable Shot path) {
		pathStart = nanos;
		camera = path;
	}

	public static void director(@Nullable Consumer<Double> what) {
		directorStart = nanos;
		director = what;
	}

	public static void restartPathTime() {
		pathStart = nanos;
	}

	public static double pathTime() {
		return (nanos - pathStart) / 1.0E9;
	}

	public static @Nullable Pose cameraPose(float partial) {
		Shot path = camera;
		return path == null ? null : path.at(pathTime(), partial);
	}

	// --- Capture -----------------------------------------------------------------------------------------------

	private static @Nullable Process ffmpeg;
	private static @Nullable OutputStream pipe;
	private static @Nullable BufferedWriter frameLog;
	private static @Nullable BufferedWriter soundLog;
	private static volatile boolean recording;
	private static long frame;
	private static int width;
	private static int height;
	private static byte @Nullable [] row;
	private static @Nullable Path clipDir;

	public static boolean recording() {
		return recording;
	}

	public static long frame() {
		return frame;
	}

	/** Starts a clip (client thread, in a tick's tasks): from this frame on every frame is kept. */
	public static void startClip(Minecraft client, Path dir, String name) {
		if (recording) {
			stopClip(client);
		}

		try {
			Files.createDirectories(dir);
			RenderTarget target = client.gameRenderer.mainRenderTarget();
			width = target.width;
			height = target.height;
			clipDir = dir;
			ProcessBuilder builder = new ProcessBuilder("nice", "-n", "5", "ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgba", "-s",
					width + "x" + height, "-framerate", "60", "-i", "-", "-vf", "vflip", "-c:v", "libx264", "-preset", "faster", "-crf", "12", "-pix_fmt",
					"yuv420p", "-g", "30", dir.resolve(name + ".mkv").toString());
			builder.redirectErrorStream(true);
			builder.redirectOutput(dir.resolve(name + ".ffmpeg.log").toFile());
			ffmpeg = builder.start();
			pipe = new BufferedOutputStream(ffmpeg.getOutputStream(), 1 << 22);
			frameLog = Files.newBufferedWriter(dir.resolve(name + ".frames.tsv"), StandardCharsets.UTF_8);
			soundLog = Files.newBufferedWriter(dir.resolve(name + ".sounds.jsonl"), StandardCharsets.UTF_8);
			frame = 0;
			sixty = true;
			recording = true;
			SoundLog.clipStarted(client);
			SaberCraft.LOGGER.info("VIDEO clip {} started ({}x{})", name, width, height);
		} catch (IOException error) {
			throw new UncheckedIOException(error);
		}
	}

	/** Ends the clip (client thread): the frames still on their way are written, ffmpeg finishes. */
	public static void stopClip(Minecraft client) {
		if (!recording) {
			return;
		}

		recording = false;
		sixty = false;
		phase = 0;

		try {
			for (int i = 0; i < 400 && pending > 0; i++) {
				RenderSystem.executePendingTasks();

				if (pending > 0) {
					Thread.sleep(5L);
				}
			}

			pipe.close();
			ffmpeg.waitFor();
			frameLog.close();
			soundLog.close();
			SaberCraft.LOGGER.info("VIDEO clip ended: {} frames, ffmpeg exit {}", frame, ffmpeg.exitValue());
		} catch (IOException error) {
			throw new UncheckedIOException(error);
		} catch (InterruptedException error) {
			Thread.currentThread().interrupt();
		} finally {
			pipe = null;
			ffmpeg = null;
			frameLog = null;
			soundLog = null;
		}
	}

	private static volatile int pending;

	/** After the frame was drawn, before it is shown (render thread). */
	public static void captureFrame(Minecraft client) {
		if (!recording) {
			return;
		}

		RenderTarget target = client.gameRenderer.mainRenderTarget();
		GpuTexture texture = target.getColorTexture();

		if (texture == null || target.width != width || target.height != height) {
			SaberCraft.LOGGER.warn("VIDEO frame {} skipped: target {}x{}", frame, target.width, target.height);
			return;
		}

		Camera camera = client.gameRenderer.mainCamera();
		Vec3 pos = camera.position();
		long index = frame++;
		writeFrameLine(String.format(Locale.ROOT, "%d\t%.4f\t%.4f\t%.4f\t%.3f\t%.3f%n", index, pos.x, pos.y, pos.z, camera.yRot(), camera.xRot()));
		int block = texture.getFormat().blockSize();
		GpuBuffer buffer = RenderSystem.getDevice().createBuffer(() -> "Video frame", GpuBuffer.USAGE_MAP_READ | GpuBuffer.USAGE_COPY_DST,
				(long) width * height * block);
		pending++;
		RenderSystem.getDevice().createCommandEncoder().copyTextureToBuffer(texture, buffer, 0L, () -> {
			try (GpuBufferSlice.MappedView view = buffer.map(true, false)) {
				ByteBuffer data = view.data();
				int stride = width * 4;

				if (row == null || row.length != stride * height) {
					row = new byte[stride * height];
				}

				if (block == 4) {
					data.get(0, row, 0, stride * height);
				}

				OutputStream out = pipe;

				if (out != null) {
					out.write(row);
				}
			} catch (IOException error) {
				SaberCraft.LOGGER.error("VIDEO frame lost", error);
			} finally {
				buffer.close();
				pending--;
			}
		}, 0);
	}

	private static void writeFrameLine(String line) {
		try {
			if (frameLog != null) {
				frameLog.write(line);
			}
		} catch (IOException error) {
			throw new UncheckedIOException(error);
		}
	}

	static void writeSound(String json) {
		try {
			if (soundLog != null && recording) {
				soundLog.write(json);
				soundLog.write('\n');
			}
		} catch (IOException error) {
			throw new UncheckedIOException(error);
		}
	}

	public static @Nullable Path clipDir() {
		return clipDir;
	}
}
