package com.phiro.sabercraft.test.preview;

import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL33;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.planet.AirFrame;

/**
 * Development tool: paints the air of the planet over a picture of {@link PlanetPreview} with the very
 * shader and numbers of the game (it needs a screen, xvfb-run will do).
 */
final class AirPreview {
	private AirPreview() {
	}

	static int[] paint(int[] picture, float[] depth, int w, int h, Vec3 eye, double yaw, double pitch, double fov, double hour, double tide, double[] air) throws Exception {
		Path root = Path.of(System.getProperty("preview.root", ".")).resolve("src/client/resources/assets/sabercraft");
		String shader = Files.readString(root.resolve("shaders/core/osmara_air.fsh"));
		AirFrame frame = new AirFrame();
		frame.x = eye.x;
		frame.y = eye.y;
		frame.z = eye.z;
		frame.hour = hour;
		frame.tide = (float) Math.max(0.0, tide);
		frame.weather = (float) air[0];
		frame.seconds = air.length > 1 ? air[1] : 100.0;
		frame.wind = frame.seconds * 9.0;
		frame.pixel = (float) (2.0 * Math.tan(Math.toRadians(fov) / 2.0) / h);
		test(frame, air);

		if (!SurgePreview.pool()) {
			frame.surges.addAll(SurgePreview.waves());
		}

		fill(frame);
		Matrix4f view = view(yaw, pitch);
		Matrix4f projection = projection(fov, w, h);
		frame.camera(new Matrix4f(projection).mul(view), (float) w / h);
		return paint(picture, depth, w, h, shader, projection, AirFrame.BYTES, frame::write);
	}

	/** Only the space over the planet, from a place in the arena. */
	static int[] space(int w, int h, Vec3 eye, double yaw, double pitch, double fov, double seconds) throws Exception {
		return space(w, h, eye, yaw, pitch, 0.0, fov, seconds);
	}

	static int[] space(int w, int h, Vec3 eye, double yaw, double pitch, double roll, double fov, double seconds) throws Exception {
		Path root = Path.of(System.getProperty("preview.root", ".")).resolve("src/client/resources/assets/sabercraft");
		var frame = new com.phiro.sabercraft.client.voyage.flight.SpaceSky.Frame();
		frame.x = eye.x;
		frame.y = eye.y;
		frame.z = eye.z;
		frame.seconds = seconds;
		frame.pixel = (float) (2.0 * Math.tan(Math.toRadians(fov) / 2.0) / h);
		Matrix4f projection = projection(fov, w, h);
		frame.camera(new Matrix4f(projection).rotateZ((float) Math.toRadians(roll)).mul(view(yaw, pitch)));
		return paint(new int[w * h], new float[w * h], w, h, Files.readString(root.resolve("shaders/core/osmara_space.fsh")), projection, com.phiro.sabercraft.client.voyage.flight.SpaceSky.Frame.BYTES, frame::write);
	}

	private static Matrix4f view(double yaw, double pitch) {
		double a = Math.toRadians(yaw);
		double p = Math.toRadians(pitch);
		Vec3 ahead = new Vec3(-Math.sin(a) * Math.cos(p), -Math.sin(p), Math.cos(a) * Math.cos(p));
		Vec3 right = new Vec3(-Math.cos(a), 0.0, -Math.sin(a));
		Vec3 up = right.cross(ahead);
		return new Matrix4f((float) right.x, (float) up.x, (float) -ahead.x, 0.0F, (float) right.y, (float) up.y, (float) -ahead.y, 0.0F,
				(float) right.z, (float) up.z, (float) -ahead.z, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F);
	}

	/** (Depth as the game has it: 1 near, 0 far.) */
	private static Matrix4f projection(double fov, int w, int h) {
		return new Matrix4f().setPerspective((float) Math.toRadians(fov), (float) w / h, 1024.0F, 0.05F, true);
	}

	private static int[] paint(int[] picture, float[] depth, int w, int h, String shader, Matrix4f projection, int bytes, java.util.function.Consumer<ByteBuffer> write) throws Exception {
		Path root = Path.of(System.getProperty("preview.root", ".")).resolve("src/client/resources/assets/sabercraft");
		if (!GLFW.glfwInit()) {
			throw new IllegalStateException("no screen: xvfb-run -a ...");
		}

		GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE);
		GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 3);
		GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 3);
		GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE);
		long window = GLFW.glfwCreateWindow(64, 64, "air", 0L, 0L);
		GLFW.glfwMakeContextCurrent(window);
		GL.createCapabilities();
		int program = GL33.glCreateProgram();
		attach(program, GL33.GL_VERTEX_SHADER, "#version 330\nout vec2 texCoord; void main() { vec2 uv = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);"
				+ " gl_Position = vec4(uv * 2.0 - 1.0, 0.0, 1.0); texCoord = uv; }");
		attach(program, GL33.GL_FRAGMENT_SHADER, shader);
		GL33.glLinkProgram(program);

		if (GL33.glGetProgrami(program, GL33.GL_LINK_STATUS) == 0) {
			throw new IllegalStateException(GL33.glGetProgramInfoLog(program));
		}

		int target = GL33.glGenTextures();
		GL33.glBindTexture(GL33.GL_TEXTURE_2D, target);
		ByteBuffer pixels = BufferUtils.createByteBuffer(w * h * 4);
		FloatBuffer depths = BufferUtils.createFloatBuffer(w * h);

		for (int y = h - 1; y >= 0; y--) {
			for (int x = 0; x < w; x++) {
				int c = picture[x + y * w];
				pixels.put((byte) (c >> 16)).put((byte) (c >> 8)).put((byte) c).put((byte) 255);
				float inv = depth[x + y * w];
				depths.put(inv <= 0.0F ? 0.0F : Math.max(1.0E-6F, (projection.m22() * (-1.0F / inv) + projection.m32()) * inv));
			}
		}

		GL33.glTexImage2D(GL33.GL_TEXTURE_2D, 0, GL33.GL_RGBA8, w, h, 0, GL33.GL_RGBA, GL33.GL_UNSIGNED_BYTE, pixels.flip());
		filter(GL33.GL_NEAREST, GL33.GL_NEAREST);
		int frameBuffer = GL33.glGenFramebuffers();
		GL33.glBindFramebuffer(GL33.GL_FRAMEBUFFER, frameBuffer);
		GL33.glFramebufferTexture2D(GL33.GL_FRAMEBUFFER, GL33.GL_COLOR_ATTACHMENT0, GL33.GL_TEXTURE_2D, target, 0);
		GL33.glActiveTexture(GL33.GL_TEXTURE0);
		GL33.glBindTexture(GL33.GL_TEXTURE_2D, GL33.glGenTextures());
		GL33.glTexImage2D(GL33.GL_TEXTURE_2D, 0, GL33.GL_R32F, w, h, 0, GL33.GL_RED, GL33.GL_FLOAT, depths.flip());
		filter(GL33.GL_NEAREST, GL33.GL_NEAREST);
		GL33.glActiveTexture(GL33.GL_TEXTURE1);
		GL33.glBindTexture(GL33.GL_TEXTURE_2D, GL33.glGenTextures());
		BufferedImage noise = ImageIO.read(root.resolve("textures/planet/air_noise.png").toFile());
		ByteBuffer grains = BufferUtils.createByteBuffer(noise.getWidth() * noise.getHeight() * 4);

		for (int c : noise.getRGB(0, 0, noise.getWidth(), noise.getHeight(), null, 0, noise.getWidth())) {
			grains.put((byte) (c >> 16)).put((byte) (c >> 8)).put((byte) c).put((byte) 255);
		}

		GL33.glTexImage2D(GL33.GL_TEXTURE_2D, 0, GL33.GL_RGBA8, noise.getWidth(), noise.getHeight(), 0, GL33.GL_RGBA, GL33.GL_UNSIGNED_BYTE, grains.flip());
		GL33.glGenerateMipmap(GL33.GL_TEXTURE_2D);
		filter(GL33.GL_LINEAR_MIPMAP_LINEAR, GL33.GL_LINEAR);
		GL33.glUseProgram(program);
		GL33.glUniform1i(GL33.glGetUniformLocation(program, "DepthSampler"), 0);
		GL33.glUniform1i(GL33.glGetUniformLocation(program, "NoiseSampler"), 1);
		ByteBuffer block = BufferUtils.createByteBuffer(bytes);
		write.accept(block);
		int size = GL33.glGetActiveUniformBlocki(program, GL33.glGetUniformBlockIndex(program, "Air"), GL33.GL_UNIFORM_BLOCK_DATA_SIZE);

		if (size != bytes || block.position() != size) {
			throw new IllegalStateException("the block is " + size + " bytes in the shader, " + bytes + " / " + block.position() + " in AirFrame");
		}

		int buffer = GL33.glGenBuffers();
		GL33.glBindBuffer(GL33.GL_UNIFORM_BUFFER, buffer);
		GL33.glBufferData(GL33.GL_UNIFORM_BUFFER, block.flip(), GL33.GL_STATIC_DRAW);
		GL33.glUniformBlockBinding(program, GL33.glGetUniformBlockIndex(program, "Air"), 0);
		GL33.glBindBufferBase(GL33.GL_UNIFORM_BUFFER, 0, buffer);
		GL33.glBindVertexArray(GL33.glGenVertexArrays());
		GL33.glViewport(0, 0, w, h);
		GL33.glEnable(GL33.GL_BLEND);
		GL33.glBlendFunc(GL33.GL_ONE, GL33.GL_ONE_MINUS_SRC_ALPHA);
		long start = System.nanoTime();
		GL33.glDrawArrays(GL33.GL_TRIANGLES, 0, 3);
		ByteBuffer result = BufferUtils.createByteBuffer(w * h * 4);
		GL33.glReadPixels(0, 0, w, h, GL33.GL_RGBA, GL33.GL_UNSIGNED_BYTE, result);
		System.out.printf("air %.0f ms%n", (System.nanoTime() - start) / 1.0E6);
		int[] done = new int[w * h];

		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int i = (x + (h - 1 - y) * w) * 4;
				done[x + y * w] = (result.get(i) & 255) << 16 | (result.get(i + 1) & 255) << 8 | result.get(i + 2) & 255;
			}
		}

		GLFW.glfwDestroyWindow(window);
		return done;
	}

	/** Phase 34: the planet whose rooms and lamps the air knows (null: neither). */
	static com.phiro.sabercraft.planet.OsmaraMap map;

	/** The rooms and lamps next to the eye, chosen as the game chooses them (OsmaraAir, FogSea). */
	private static void fill(AirFrame frame) {
		if (map == null) {
			return;
		}

		Vec3 eye = new Vec3(frame.x, frame.y, frame.z);
		var rooms = map.zones().stream().filter(com.phiro.sabercraft.planet.OsmaraMap.Zone::indoors).map(com.phiro.sabercraft.planet.OsmaraMap.Zone::box).toList();
		rooms.stream().filter(b -> b.distanceToSqr(eye) < 6400.0).sorted(java.util.Comparator.comparingDouble(b -> b.distanceToSqr(eye))).limit(6)
				.forEach(b -> frame.rooms.add(new AirFrame.Room(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ)));
		java.util.List<AirFrame.Lamp> lamps = new java.util.ArrayList<>();

		for (int x = (int) eye.x - 62; x <= eye.x + 62; x++) {
			for (int z = (int) eye.z - 62; z <= eye.z + 62; z++) {
				for (int y = 40; y <= 110; y++) {
					int light = map.at(x, y, z).getLightEmission();
					Vec3 at = new Vec3(x + 0.5, y + 0.5, z + 0.5);

					if (light >= 9 && at.distanceTo(eye) < 62.0 && rooms.stream().noneMatch(b -> b.contains(at))
							&& lamps.stream().noneMatch(l -> Math.abs(l.x() - at.x) + Math.abs(l.y() - at.y) + Math.abs(l.z() - at.z) < 3.2)) {
						float fade = (float) Math.clamp((62.0 - at.distanceTo(eye)) / 14.0, 0.0, 1.0);
						lamps.add(new AirFrame.Lamp(at.x, at.y, at.z, light / 15.0F * 0.55F * fade, 0xFFC47A, 0.0F, 0.0F, 0.0F, 0.0F));
					}
				}
			}
		}

		lamps.stream().sorted(java.util.Comparator.comparingDouble(l -> new Vec3(l.x(), l.y(), l.z()).distanceTo(eye))).limit(14).forEach(frame.lamps::add);
	}

	/** Some lamps and a swimmer to look at: --air weather,seconds,1. */
	private static void test(AirFrame frame, double[] air) {
		if (air.length < 3) {
			return;
		}

		frame.lamps.add(new AirFrame.Lamp(frame.x + 6.0, frame.y + 1.0, frame.z + 9.0, 1.0F, 0xFFC070, 0.0F, 0.0F, 0.0F, 0.0F));
		frame.lamps.add(new AirFrame.Lamp(frame.x - 9.0, frame.y + 1.5, frame.z + 14.0, 1.0F, 0xFFC070, 0.0F, 0.0F, 0.0F, 0.0F));
		frame.lamps.add(new AirFrame.Lamp(frame.x - 1.0, frame.y + 0.5, frame.z + 6.0, 2.0F, 0xFFE8C0, 14.0F, 0.6F, 0.0F, 0.8F));
		frame.beasts.add(new AirFrame.Beast(frame.x + 10.0, frame.tide - 9.0, frame.z + 60.0, 28.0F, 70.0F, 0.6F, 1.0F));
	}

	private static void filter(int small, int large) {
		GL33.glTexParameteri(GL33.GL_TEXTURE_2D, GL33.GL_TEXTURE_MIN_FILTER, small);
		GL33.glTexParameteri(GL33.GL_TEXTURE_2D, GL33.GL_TEXTURE_MAG_FILTER, large);
	}

	private static void attach(int program, int kind, String text) {
		int shader = GL33.glCreateShader(kind);
		GL33.glShaderSource(shader, text);
		GL33.glCompileShader(shader);

		if (GL33.glGetShaderi(shader, GL33.GL_COMPILE_STATUS) == 0) {
			throw new IllegalStateException(GL33.glGetShaderInfoLog(shader));
		}

		GL33.glAttachShader(program, shader);
	}
}
