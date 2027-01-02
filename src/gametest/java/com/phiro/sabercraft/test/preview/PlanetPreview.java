package com.phiro.sabercraft.test.preview;

import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import javax.imageio.ImageIO;

import org.jspecify.annotations.Nullable;

import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.TechTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.client.voyage.flight.FlightPreview;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Development tool (Phase 34, not part of the mod): draws pictures of the planet without the game,
 * in seconds: the same map, the same block models and props, a plain light. For building and
 * looking again quickly; the last look is always in the game.
 *
 * <pre>
 * --map out.png [x0,z0,x1,z1]            the land from above
 * --cam x,y,z,yaw,pitch[,fov] out.png    a view (map space, as a player looks)
 * --at mark[,back,up] out.png            the view from a named place (optionally from behind it)
 * --prop id[,variant] out.png            a prop, from two sides
 * --model class#method out.png           a static method(MeshBuilder), from two sides
 * --tilt t                               how far from above the next props are seen (0.55; 1: steep)
 * --backs                                shows faces seen from behind in magenta (what is inside out or one-sided)
 * --sample area class#method             first builds a static method(Canvas) into an area (to try something out)
 * --actor "look,act,held,pose,age,speed[,yaw] [key=value..]" out.png   an actor (a strip: age 0-2/8), see {@link ActorSheet}
 * --drive picture [file]      where a speeder can go (grey) and wait (green), red: heights over it that it cannot reach; file: written anew
 * --stand "look,act,held,pose,age,x,y,z,yaw[,pitch,head,headpitch,progress,state]"   an actor in the views after it ("-": none any more)
 * --actors [columns] file out.png        many of them, a line each (a picture is an eighth as wide, half as high as --size)
 * --who key look,act,held,...            somebody who stands there like --stand, and whom a film may follow (key -: the player)
 * --film id[,shot,shot] out              the shots of a film, each at its beginning and its end: out_03_a.png, out_03_b.png
 * --bench look,look,...                  how long they take to draw
 * --hour h  --radius r  --size WxH  --tide y  --no-fog   for the pictures after them
 * --show overlay[,overlay]               shows these overlays in the pictures after it ("-": none)
 * --zoom f                               models f times as large
 * --air weather[,seconds]                the air as the game paints it (needs a screen: xvfb-run -a pv.sh ...)
 * --space x,y,z,yaw,pitch[,fov] out     the space over the planet
 * --marks file                           writes every mark: name x y z yaw
 * --check                                builds everything, reports, looks for faults
 * --scout                                what is to be found with the field glass over the fort: whether it can be seen from there (see ScoutCheck)
 * --scout-floor y x0 z0 x1 z1            where somebody on that floor could be seen from there
 * --settle out.txt left.txt              measures how far things have to move until they touch what they stand on or hang from (with -Dsabercraft.unsettled=true;
 *                                        the first file is assets/sabercraft/planet/settle.txt); the second: what it finds no place for
 * --leaps                                goes and jumps the way up the lighthouse as an ordinary player, with and without gusts
 * --acts out.txt                         whether what people pull at, push or work on in their days and rounds is there (see WorkCheck)
 * --planes out.txt places.txt            surfaces of resting crafts in one plane with blocks or props, which flicker (see CraftPlanes)
 * --loose out.txt                        which parts of the models hang together with nothing, by model
 * --mark-loose                           paints such parts magenta in the pictures of props after it
 * --look x,y,z[,far] out.png             the same, from wherever one sees that point well
 * --cells x0 y0 z0 x1 y1 z1              prints what is in these cells, floor by floor from above (north up)
 * --floats out.txt [x0 z0 x1 z1]         what stands on nothing, hovers, juts out (all of the map or a part of it)
 * --after out.txt [overlay]              what hangs in the air once an overlay has changed the world
 * --fit out.txt kind ...                 the declared boxes of these kinds without the air in them
 * --tight                                named places where whoever stands there stands in something
 * --lost                                 the named places that lose their floor or their chair to each overlay
 * --plan x0,z0,x1,z1,feet                a floor plan in letters, the things and named places on it (see PlanetPlan)
 * --sizes out.txt                        how much room every kind of prop takes (assets/sabercraft/planet/sizes.txt, see PropRoom)
 * --clash out.txt [x0 z0 x1 z1]          technology that sticks in something else
 * --open                                 the ways that have to stay open (see PastCheck)
 * --blocks list.txt out.txt              the blocks round what was moved out of a wall (run with and without -Dsabercraft.unfreed=true): none of them may be gone
 * --past list.txt ways.txt               whether one still gets past what was moved out of a wall (see TreadCheck; run with and without -Dsabercraft.unfreed=true)
 * --free out.txt left.txt                moves what sticks in a wall out of it (planet/out.txt)
 * --inside out.txt [x0 z0 x1 z1]         props that stick in a wall, a roof or a ceiling
 * --ghosts out.txt [x0 z0 x1 z1]         where one bumps into the air, and what one walks through
 * --ship star_destroyer|falcon views.txt out.png   the rooms inside a ship, a view a line (see ShipPreview)
 * --seen convoy,gate,wreck,relay,turret  whether the pictures of these fights in space miss anything one would see
 * </pre>
 */
public final class PlanetPreview {
	private static int width = 1280;
	private static int height = 720;
	private static int radius = 112;
	private static double hour = 11.0;
	private static double tide = -1.0;
	private static boolean fog = true;
	private static double tilt = 0.55;
	private static double zoom = 1.0;
	private static boolean markLoose;
	/** The quads of the prop being drawn that hang together with nothing. */
	private static List<float[]> loose = List.of();
	private static double @Nullable [] air;
	/** The overlays shown (without --show: none, but all their props where an anchor stands). */
	static @Nullable List<String> shown;
	private static final List<String> STANDS = new ArrayList<>();
	private static BlockQuads quads;
	private static BlockQuads.Texture atlas;
	/** The sheets a prop's tiles are on (MeshBuilder#atlasU): the great one, the machines', one moment of the one that moves. */
	private static final BlockQuads.Texture[] SHEETS = new BlockQuads.Texture[3];

	private PlanetPreview() {
	}

	public static void main(String[] args) throws Exception {
		System.setProperty("java.awt.headless", "true");
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		Path root = Path.of(System.getProperty("preview.root", "."));
		Path jar = Path.of(System.getProperty("preview.client"));
		quads = new BlockQuads(jar, List.of(root.resolve("src/client/resources"), root.resolve("src/main/resources")));
		atlas = quads.texture("sabercraft:interior/atlas");
		SHEETS[0] = atlas;
		BlockQuads.Texture tech = quads.texture("sabercraft:interior/tech");
		SHEETS[1] = new BlockQuads.Texture("tech atlas", tech.w(), tech.h(), tech.argb(), true);
		SHEETS[2] = moment(quads.texture("sabercraft:interior/live"), Integer.getInteger("sabercraft.preview.moment", 5));
		int code = 0;

		for (int i = 0; i < args.length; i++) {
			long start = System.nanoTime();

			switch (args[i]) {
				case "--ship" -> code |= ShipPreview.run(args[++i], args[++i], args[++i], width, height, atlas);
				case "--escape" -> code |= FilmPreview.run(args[++i], args[++i], args[++i], width, height, atlas);
				case "--hour" -> hour = Double.parseDouble(args[++i]);
				case "--tide" -> tide = Double.parseDouble(args[++i]);
				case "--radius" -> radius = Integer.parseInt(args[++i]);
				case "--no-fog" -> fog = false;
				case "--backs" -> Raster.backs = true;
				case "--show" -> shown = args[++i].equals("-") ? List.of() : List.of(args[i].split(","));
				case "--tilt" -> tilt = Double.parseDouble(args[++i]);
				case "--zoom" -> zoom = Double.parseDouble(args[++i]);
				case "--air" -> air = Arrays.stream(args[++i].split(",")).mapToDouble(Double::parseDouble).toArray();
				case "--fight" -> {
					// --fight what,ticks[,ticks...] out.png: a fight in space played by itself for so long.
					SpacePreview.fight(args[++i], width, height, atlas, args[++i]);
					done(args[i], start);
				}
				case "--space" -> {
					double[] c = Arrays.stream(args[++i].split(",")).mapToDouble(Double::parseDouble).toArray();
					int[] done = AirPreview.space(width, height, new Vec3(c[0], c[1], c[2]), c[3], c[4], c.length > 5 ? c[5] : 70.0, 40.0);
					var image = new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_RGB);
					image.setRGB(0, 0, width, height, done, 0, width);
					javax.imageio.ImageIO.write(image, "png", new java.io.File(args[++i]));
				}
				case "--size" -> {
					String[] s = args[++i].split("x");
					width = Integer.parseInt(s[0]);
					height = Integer.parseInt(s[1]);
				}
				case "--map" -> {
					String out = args[++i];
					int[] box = {-64, -64, 832, 832};

					if (i + 1 < args.length && !args[i + 1].startsWith("--")) {
						box = Arrays.stream(args[++i].split(",")).mapToInt(Integer::parseInt).toArray();
					}

					map(out, box);
					done(out, start);
				}
				case "--cam" -> {
					double[] c = Arrays.stream(args[++i].split(",")).mapToDouble(Double::parseDouble).toArray();
					view(new Vec3(c[0], c[1], c[2]), c[3], c[4], c.length > 5 ? c[5] : 75.0, args[++i]);
					done(args[i], start);
				}
				case "--look" -> {
					double[] c = Arrays.stream(args[++i].split(",")).mapToDouble(Double::parseDouble).toArray();
					Vec3 at = new Vec3(c[0], c[1], c[2]);
					Vec3 eye = eye(at, c.length > 3 ? c[3] : 4.5);
					Vec3 to = at.subtract(eye);
					view(eye, Math.toDegrees(Math.atan2(-to.x, to.z)), -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())), 70.0, args[++i]);
					done(args[i], start);
				}
				case "--aboard" -> {
					// (In the space of the ship's plot, see Aboard: people with --stand.)
					double[] c = Arrays.stream(args[++i].split(",")).mapToDouble(Double::parseDouble).toArray();
					aboard(new Vec3(c[0], c[1], c[2]), c[3], c[4], c.length > 5 ? c[5] : 75.0, args[++i]);
					done(args[i], start);
				}
				case "--sits" -> {
					for (String look : args[++i].split(",")) {
						ActorSheet.sits(look);
					}
				}
				case "--at" -> {
					String[] parts = args[++i].split(",");
					OsmaraMap.Mark mark = OsmaraMap.get().mark(parts[0]);
					double back = parts.length > 1 ? Double.parseDouble(parts[1]) : 0.0;
					double up = parts.length > 2 ? Double.parseDouble(parts[2]) : 0.0;
					double a = Math.toRadians(mark.yaw());
					Vec3 eye = mark.at().add(Math.sin(a) * back, 1.62 + up, -Math.cos(a) * back);
					view(eye, mark.yaw(), Math.toDegrees(Math.atan2(up, Math.max(back, 1.0))), 75.0, args[++i]);
					done(args[i], start);
				}
				case "--icons" -> {
					// The small pictures of the ships and the droids in the menus: into that directory (gui/sprites).
					for (com.phiro.sabercraft.ship.ShipType ship : com.phiro.sabercraft.ship.ShipType.ALL) {
						float small = 5.0F / ship.handling().modelRadius();
						icon(b -> com.phiro.sabercraft.client.ship.ShipHulls.draw(b.scale(small, small, small), ship, new com.phiro.sabercraft.client.ship.ShipHulls.Pose(1.0F, 30.0F, 0.0F), 0.6F, false, 1.0F), 64, args[i + 1] + "/ship/" + ship.id() + ".png");
					}

					for (com.phiro.sabercraft.droid.DroidType droid : com.phiro.sabercraft.droid.DroidType.values()) {
						icon(b -> com.phiro.sabercraft.client.voyage.ShipFolk.picture(b, droid.id(), (byte) 0, 0.0F, 0.0F, 100.0), 64, args[i + 1] + "/droid/" + droid.id() + ".png");
					}

					done(args[++i], start);
				}
				case "--prop" -> {
					String[] parts = args[++i].split(",");
					PropModels.Model model = PropModels.of(parts[0]);

					if (model == null) {
						throw new IllegalArgumentException("No model for prop " + parts[0]);
					}

					int variant = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
					loose = markLoose ? PlanetFloats.loose(parts[0], variant) : List.of();
					sheet(b -> model.draw(b, variant), args[++i]);
					loose = List.of();
					done(args[i], start);
				}
				case "--model" -> {
					String[] parts = args[++i].split("#");
					Method method = Class.forName(parts[0]).getDeclaredMethod(parts[1], MeshBuilder.class);
					method.setAccessible(true);
					sheet(b -> {
						try {
							method.invoke(null, b);
						} catch (ReflectiveOperationException e) {
							throw new IllegalStateException(e);
						}
					}, args[++i]);
					done(args[i], start);
				}
				case "--sample" -> {
					// Builds something into an area's work after the area is done: --sample town package.Class#method (static, takes a Canvas).
					String id = args[++i];
					String[] parts = args[++i].split("#");
					sample(id, Class.forName(parts[0]).getMethod(parts[1], com.phiro.sabercraft.planet.Canvas.class));
				}
				case "--actor" -> {
					ActorSheet.draw(List.of(args[++i]), args[++i], width / 8, height / 2, 0, quads, atlas);
					done(args[i], start);
				}
				case "--stand" -> {
					if (args[++i].equals("-")) {
						STANDS.clear();
					} else {
						STANDS.add(args[i]);
					}
				}
				case "--surge" -> STANDS.add(SurgePreview.run(args[++i].split(","), tide));
				case "--who" -> {
					String key = args[++i].equals("-") ? "" : args[i];
					String[] parts = args[++i].split(",");
					STANDS.add(args[i]);
					WHO.put(key, java.util.stream.IntStream.range(5, 9).mapToDouble(n -> Double.parseDouble(parts[n])).toArray());
				}
				case "--film" -> film(args[++i].split(","), args[++i]);
				case "--actors" -> {
					int columns = 0;

					if (args[i + 1].matches("\\d+")) {
						columns = Integer.parseInt(args[++i]);
					}

					ActorSheet.draw(ActorSheet.lines(args[++i]), args[++i], width / 8, height / 2, columns, quads, atlas);
					done(args[i], start);
				}
				case "--bench" -> ActorSheet.bench(args[++i].split(","), 400);
				case "--marks" -> {
					List<String> lines = new java.util.ArrayList<>();

					for (OsmaraMap.Mark mark : OsmaraMap.get().marks()) {
						lines.add(String.format(java.util.Locale.ROOT, "%s %.1f %.1f %.1f %.0f", mark.name(), mark.x(), mark.y(), mark.z(), mark.yaw()));
					}

					java.util.Collections.sort(lines);
					java.nio.file.Files.write(java.nio.file.Path.of(args[++i]), lines);
				}
				case "--tight" -> code |= PlanetCheck.tight();
				case "--check" -> code = PlanetCheck.run();
				case "--scout" -> code = ScoutCheck.run();
				case "--story" -> code = com.phiro.sabercraft.voyage.StoryCheck.run(args[++i]);
				case "--scout-floor" -> ScoutCheck.floor(Integer.parseInt(args[++i]), Integer.parseInt(args[++i]), Integer.parseInt(args[++i]), Integer.parseInt(args[++i]), Integer.parseInt(args[++i]));
				case "--cells" -> {
					int[] at = new int[6];

					for (int k = 0; k < 6; k++) {
						at[k] = Integer.parseInt(args[++i]);
					}

					PlanetFloats.cells(at);
				}
				case "--seen" -> code |= FlightPreview.seen(args[++i]);
				case "--settle" -> code = PlanetFloats.settle(args[++i], args[++i]);
				case "--loose" -> code = PlanetFloats.loose(args[++i]);
				case "--mark-loose" -> markLoose = true;
				case "--floats" -> {
					code = PlanetFloats.run(args[i + 1], java.util.Arrays.copyOfRange(args, i + 2, args.length));
					i = args.length;
				}
				case "--way" -> {
					code = TreadCheck.way(args[i + 1], args[i + 2], args[i + 3]);
					i += 3;
				}
				case "--ways" -> code = TreadCheck.ways(args[++i]);
				case "--blocks" -> {
					// (To compare: run with and without -Dsabercraft.unfreed=true.)
					java.util.TreeSet<String> cells = new java.util.TreeSet<>();
					OsmaraMap.get().buildAll();

					for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of(args[++i]))) {
						String[] w = line.split(" ");

						for (int k = 0; k < 2; k++) {
							int x = (int) Math.floor(Double.parseDouble(w[1]) + k * Double.parseDouble(w[4]));
							int y = (int) Math.floor(Double.parseDouble(w[2]) + k * Double.parseDouble(w[5]));
							int z = (int) Math.floor(Double.parseDouble(w[3]) + k * Double.parseDouble(w[6]));

							for (net.minecraft.core.BlockPos at : net.minecraft.core.BlockPos.betweenClosed(x - 3, y - 2, z - 3, x + 3, y + 4, z + 3)) {
								cells.add(at.getX() + " " + at.getY() + " " + at.getZ() + " " + OsmaraMap.get().at(at.getX(), at.getY(), at.getZ()));
							}
						}
					}

					java.nio.file.Files.write(java.nio.file.Path.of(args[++i]), cells);
				}
				case "--open" -> code = com.phiro.sabercraft.voyage.PastCheck.all(System.out::println);
				case "--past" -> code = TreadCheck.past(args[++i], args[++i]);
				case "--hollow" -> code = TreadCheck.hollow(args[++i]);
				case "--drive" -> code |= drive(args[++i], i + 1 < args.length && !args[i + 1].startsWith("--") ? args[++i] : "");
				case "--treads" -> {
					code = TreadCheck.run(args[i + 1], java.util.Arrays.copyOfRange(args, i + 2, args.length));
					i = args.length;
				}
				case "--apart" -> code = PlanetFlicker.apart(args[++i]);
				case "--flicker" -> {
					code = PlanetFlicker.run(args[i + 1], java.util.Arrays.copyOfRange(args, i + 2, args.length));
					i = args.length;
				}
				case "--after" -> code |= PlanetFloats.after(args[++i], i + 1 < args.length && !args[i + 1].startsWith("--") ? args[++i] : "");
				case "--seats" -> {
					code = SeatCheck.run(args[i + 1], java.util.Arrays.copyOfRange(args, i + 2, args.length));
					i = args.length;
				}
				case "--fit" -> {
					code = PlanetGhosts.fit(args[i + 1], java.util.Arrays.asList(args).subList(i + 2, args.length));
					i = args.length;
				}
				case "--ghosts" -> {
					code = PlanetGhosts.run(args[i + 1], java.util.Arrays.copyOfRange(args, i + 2, args.length));
					i = args.length;
				}
				case "--films" -> code = PlanetCheck.films();
				// (Every line of the films with whoever says it: tools/voice_lines.py wants them.)
				case "--lines" -> PlanetCheck.lines();
				case "--leaps" -> code = LeapCheck.run();
				case "--acts" -> code = WorkCheck.run(args[++i]);
				case "--gestures" -> code = com.phiro.sabercraft.voyage.ShowCheck.run();
				// (Whose body cuts into itself: a look, and how much of it nobody minds.)
				case "--poses" -> com.phiro.sabercraft.client.voyage.figure.PoseCheck.run(args[++i], Float.parseFloat(args[++i]));
				// (Whose clothes lie in one plane with each other and flicker: looks, or all.)
				case "--skins" -> code = com.phiro.sabercraft.client.voyage.figure.SkinCheck.run(args[++i]);
				case "--planes" -> code = CraftPlanes.run(quads, args[++i], args[++i]);
				case "--reach" -> code = PitFinder.reach(args[++i]);
				// (Where one has to duck to get on.)
				case "--brows" -> code = PlanetBrows.run();
				case "--thin" -> code = PlanetThin.run();
				case "--piled" -> code = PlanetPiled.run();
				case "--lost" -> PlanetCheck.lost();
				case "--hanging" -> PlanetCheck.hanging();
				case "--stairs" -> {
					code = PlanetStairs.run(java.util.Arrays.copyOfRange(args, i + 1, args.length));
					i = args.length;
				}
				case "--shelves" -> {
					code = PlanetShelves.run(java.util.Arrays.copyOfRange(args, i + 1, args.length));
					i = args.length;
				}
				case "--ladders" -> {
					code = PlanetStairs.ladders(java.util.Arrays.copyOfRange(args, i + 1, args.length));
					i = args.length;
				}
				case "--hulls" -> {
					// (With a file: written anew from the models; "check": compared with them.)
					if (args[++i].equals("check")) {
						code = com.phiro.sabercraft.client.voyage.craft.Hulls.check().size();
					} else {
						com.phiro.sabercraft.client.voyage.craft.Hulls.write(java.nio.file.Path.of(args[i]));
					}
				}
				case "--props" -> {
					// (Every thing with its place, to compare before and after a change.)
					OsmaraMap map = OsmaraMap.get();
					map.buildAll();
					Files.write(Path.of(args[++i]), map.allProps().stream().flatMap(List::stream)
							.map(p -> String.format(java.util.Locale.ROOT, "%s v%d %s %.2f %.2f yaw %.0f y %.3f", p.type().id, p.variant(), p.overlay(), p.x(), p.z(), p.yaw(), p.y())).sorted().toList());
				}
				case "--gone" -> {
					// (What each overlay takes away of the things of the base, to compare before and after things were moved.)
					OsmaraMap map = OsmaraMap.get();
					map.buildAll();
					java.util.List<String> gone = new java.util.ArrayList<>();
					java.util.List<OsmaraMap.Prop> base = map.allProps().stream().flatMap(List::stream).filter(p -> p.overlay() == null).toList();

					for (String overlay : map.overlays()) {
						for (OsmaraMap.Prop p : base) {
							net.minecraft.core.BlockPos cell = net.minecraft.core.BlockPos.of(p.cell());

							if (map.overlaid(overlay, cell.getX(), cell.getY(), cell.getZ()) instanceof net.minecraft.world.level.block.state.BlockState then
									&& !OsmaraBlocks.anchor(then) && !then.is(net.minecraft.world.level.block.Blocks.SNOW)) {
								gone.add(String.format(java.util.Locale.ROOT, "%s %s v%d %.2f %.2f %.2f", overlay, p.type().id, p.variant(), p.x(), p.y(), p.z()));
							}
						}
					}

					Files.write(Path.of(args[++i]), gone.stream().sorted().toList());
				}
				case "--veils" -> {
					// (Every kind of thing with wide veils of light or mist: a shader pack gets those thinner, see OsmaraModels#veil.)
					OsmaraMap map = OsmaraMap.get();
					map.buildAll();
					java.util.Map<String, float[]> veils = new java.util.TreeMap<>();

					for (OsmaraMap.Prop prop : map.allProps().stream().flatMap(List::stream).toList()) {
						String kind = prop.type().id;
						float[] most = veils.computeIfAbsent(kind, k -> new float[4]);
						most[0]++;

						if (most[0] > 60) {
							continue;
						}

						PropModels.draw(new MeshBuilder((layer, q, nx, ny, nz, colours, lightMode, fixedLight, anim, samples) -> {
							float size = com.phiro.sabercraft.client.planet.OsmaraModels.shining(layer, q, lightMode);
							int alpha = java.util.Arrays.stream(colours).map(c -> c >>> 24).max().orElse(0);
							int at = com.phiro.sabercraft.client.planet.OsmaraModels.veil(layer, q, colours, lightMode) ? 1 : 2;

							if (size > most[at] && (at == 1 || alpha < 128)) {
								most[at] = size;
							}
						}).sheets(), prop);
					}

					Files.write(Path.of(args[++i]), veils.entrySet().stream().filter(e -> e.getValue()[1] > 0.0F || e.getValue()[2] > 1.0F)
							.map(e -> String.format(java.util.Locale.ROOT, "%s: %.0f of them, left out up to %.1f square, thin ones that stay up to %.1f", e.getKey(), e.getValue()[0], e.getValue()[1], e.getValue()[2])).toList());
				}
				case "--hullwalk" -> {
					// (A craft's name or "all", then from how many cells on a place is told.)
					String craft = args[++i];
					java.util.List<String> told = com.phiro.sabercraft.client.voyage.craft.Hulls.walk(craft.equals("all") ? "" : craft, Double.parseDouble(args[++i]));
					told.forEach(System.out::println);
					code |= told.isEmpty() ? 0 : 1;
				}
				case "--plan" -> {
					int[] at = Arrays.stream(args[++i].split(",")).mapToInt(Integer::parseInt).toArray();
					PlanetPlan.run(at[0], at[1], at[2], at[3], at[4]);
				}
				case "--sizes" -> code = PropRoom.sizes(args[++i]);
				case "--views" -> code = TechRoom.views(args[++i]);
				case "--clash" -> {
					String out = args[++i];
					code = PropRoom.clash(out, i + 4 < args.length && !args[i + 1].startsWith("--") ? new String[] {args[++i], args[++i], args[++i], args[++i]} : new String[0]);
				}
				case "--inside" -> {
					String out = args[++i];
					code = PropRoom.inside(out, i + 4 < args.length && !args[i + 1].startsWith("--") ? new String[] {args[++i], args[++i], args[++i], args[++i]} : new String[0]);
				}
				case "--free" -> code = PropRoom.free(args[++i], args[++i]);
				case "--feet" -> code = PlanetCheck.feet(java.nio.file.Path.of(args[++i]));
				default -> throw new IllegalArgumentException(args[i]);
			}
		}

		System.exit(code);
	}

	private static void sample(String id, Method method) throws ReflectiveOperationException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();

		for (int i = 0; i < map.areas().size(); i++) {
			if (map.areas().get(i).id().equals(id)) {
				Method built = OsmaraMap.class.getDeclaredMethod("built", int.class);
				built.setAccessible(true);
				Object own = built.invoke(map, i);
				var maker = com.phiro.sabercraft.planet.Canvas.class.getDeclaredConstructors()[0];
				maker.setAccessible(true);
				method.invoke(null, maker.newInstance(map, own, map.areas().get(i)));
				// The names were gathered before: gather them again, now with the sample's props.
				var names = OsmaraMap.class.getDeclaredField("names");
				names.setAccessible(true);
				names.set(map, null);
				return;
			}
		}

		throw new IllegalArgumentException("No area " + id);
	}

	/** Where one sees a point best from: a free place round it, about so far away and a little above. */
	private static Vec3 eye(Vec3 at, double far) {
		Vec3 best = at.add(0.0, 1.0, far);
		double most = -1.0E9;

		for (int turn = 0; turn < 24; turn++) {
			for (double up : new double[] {18, 5, 35, -12, 55}) {
				for (double part : new double[] {1.0, 0.75, 0.5, 1.4}) {
					double a = Math.toRadians(turn * 15);
					double e = Math.toRadians(up);
					Vec3 eye = at.add(Math.sin(a) * Math.cos(e) * far * part, Math.sin(e) * far * part, Math.cos(a) * Math.cos(e) * far * part);
					double score = -Math.abs(up - 18) * 0.004 - Math.abs(part - 1.0) * 0.4;

					for (double[] o : new double[][] {{0, 0.15, 0}, {0, 0.7, 0}, {0, -0.3, 0}, {0.5, 0.2, 0}, {-0.5, 0.2, 0}, {0, 0.2, 0.5}, {0, 0.2, -0.5}}) {
						score += free(eye, at.add(o[0], o[1], o[2])) ? 1.0 : 0.0;
					}

					if (score > most && free(eye, eye)) {
						most = score;
						best = eye;
					}
				}
			}
		}

		return best;
	}

	private static boolean free(Vec3 from, Vec3 to) {
		int steps = Math.max(1, (int) (from.distanceTo(to) / 0.15));

		for (int i = 0; i <= steps; i++) {
			Vec3 at = from.lerp(to, i / (double) steps);
			BlockState state = OsmaraMap.get().at((int) Math.floor(at.x), (int) Math.floor(at.y), (int) Math.floor(at.z));

			// (What it hangs on or stands in may hide the last bit.)
			if (state.blocksMotion() && !state.is(Blocks.BARRIER) && at.distanceTo(to) > 0.35) {
				return false;
			}
		}

		return true;
	}

	private static void done(String out, long start) {
		System.out.printf("%s (%.1f s)%n", out, (System.nanoTime() - start) / 1.0E9);
	}

	private static void save(int[] pixels, int w, int h, String out) throws Exception {
		BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		image.setRGB(0, 0, w, h, pixels, 0, w);
		File file = new File(out);

		if (file.getParentFile() != null) {
			Files.createDirectories(file.getParentFile().toPath());
		}

		ImageIO.write(image, out.endsWith(".jpg") ? "jpg" : "png", file);
	}

	// --- From above --------------------------------------------------------------------------------

	private static void map(String out, int[] box) throws Exception {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		int w = box[2] - box[0];
		int h = box[3] - box[1];
		int[] tops = new int[w * h];
		int[] pixels = new int[w * h];
		IntStream.range(0, h).parallel().forEach(j -> {
			for (int i = 0; i < w; i++) {
				int x = box[0] + i;
				int z = box[1] + j;
				int y = 230;

				// (Thin layers are drawn with the ground below them.)
				while (y > 0 && (map.at(x, y, z).isAir() || map.at(x, y, z).is(Blocks.SNOW))) {
					y--;
				}

				tops[i + j * w] = y;
				pixels[i + j * w] = average(map.at(x, y, z), Noise.hash(x, y, z, 1));
			}
		});
		int[] shaded = new int[w * h];

		for (int j = 0; j < h; j++) {
			for (int i = 0; i < w; i++) {
				int y = tops[i + j * w];
				int west = i > 0 ? tops[i - 1 + j * w] : y;
				int north = j > 0 ? tops[i + (j - 1) * w] : y;
				double slope = Math.max(-1.0, Math.min(1.0, ((y - west) + (y - north)) * 0.16));
				double light = 0.80 + slope * 0.35 + (y - 70) * 0.0022;
				shaded[i + j * w] = scale(pixels[i + j * w], light);

				if ((box[0] + i) % 100 == 0 && ((box[1] + j) % 10) < 2 || (box[1] + j) % 100 == 0 && (box[0] + i) % 10 < 2) {
					shaded[i + j * w] = 0xFF4040;
				}
			}
		}

		save(shaded, w, h, out);
	}

	private static int drive(String picture, String file) throws java.io.IOException {
		com.phiro.sabercraft.voyage.vehicle.Drive drive = com.phiro.sabercraft.voyage.vehicle.Drive.reckon();
		int size = com.phiro.sabercraft.planet.Osmara.SIZE;
		short[] roofs = OsmaraMap.get().roofs();
		BufferedImage image = new BufferedImage(size * 2, size * 2, BufferedImage.TYPE_INT_RGB);

		for (int z = 0; z < size; z++) {
			for (int x = 0; x < size; x++) {
				int y = Math.max(OsmaraMap.get().surface(x, z), roofs[z * size + x]);
				int next = Math.max(OsmaraMap.get().surface(Math.min(size - 1, x + 1), z), roofs[z * size + Math.min(size - 1, x + 1)]);
				int grey = Math.clamp(40 + y + (y - next) * 12, 0, 255);
				int kind = drive.kind(x, z);
				int colour = kind == 2 ? grey / 2 << 16 | Math.min(255, grey + 40) << 8 | grey / 2 : kind == 1 ? Math.min(255, grey + 50) << 16 | Math.min(255, grey + 50) << 8 | grey / 2 : grey / 2 << 16 | grey / 2 << 8 | grey * 2 / 3;

				for (int i = 0; i < 4; i++) {
					image.setRGB(x * 2 + i % 2, z * 2 + i / 2, colour);
				}
			}
		}

		for (OsmaraMap.Mark mark : OsmaraMap.get().marks()) {
			if (mark.name().startsWith("travel.")) {
				var at = drive.places(mark.at(), 3.0, 60.0, 1);
				System.out.printf(java.util.Locale.ROOT, "%-28s %6.1f %5.1f %6.1f %s waits at %s%n", mark.name(), mark.x(), mark.y(), mark.z(), drive.on(mark.at()) ? "on the road" : "off it     ", at);
			}
		}

		ImageIO.write(image, "png", new java.io.File(picture));
		ImageIO.write(image.getSubimage(440, 380, 320, 420), "png", new java.io.File(picture.replace(".png", "_town.png")));

		if (!file.isEmpty()) {
			try (var out = java.nio.file.Files.newOutputStream(java.nio.file.Path.of(file))) {
				drive.write(out);
			}

			return 0;
		}

		int off = drive.differs(com.phiro.sabercraft.voyage.vehicle.Drive.get());
		System.out.println("cells that differ from the file: " + off);
		return off > 0 ? 1 : 0;
	}

	private static int average(BlockState state, float hash) {
		List<List<BlockQuads.Quad>> all = quads.of(state);
		List<BlockQuads.Quad> list = all.get((int) (hash * all.size()));

		for (BlockQuads.Quad quad : list) {
			if (quad.face == Direction.UP) {
				return tint(mean(quad.texture), state, quad.tint);
			}
		}

		return list.isEmpty() ? 0x707070 : tint(mean(list.getFirst().texture), state, list.getFirst().tint);
	}

	private static int mean(BlockQuads.Texture t) {
		long r = 0;
		long g = 0;
		long b = 0;
		long n = 0;

		for (int c : t.argb()) {
			if (c >>> 24 > 30) {
				r += c >> 16 & 255;
				g += c >> 8 & 255;
				b += c & 255;
				n++;
			}
		}

		return n == 0 ? 0x808080 : (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
	}

	private static int scale(int c, double f) {
		int r = (int) Math.min(255, (c >> 16 & 255) * f);
		int g = (int) Math.min(255, (c >> 8 & 255) * f);
		int b = (int) Math.min(255, (c & 255) * f);
		return r << 16 | g << 8 | b;
	}

	/** The planet's colours for grass and leaves (as the client has them). */
	private static int tint(int c, BlockState state, int index) {
		if (index < 0) {
			return c;
		}

		int t = state.is(Blocks.WATER) ? 0x5FA8A6 : state.is(Blocks.REDSTONE_WIRE) ? 0xB02010 : 0xB7A777;
		return (c >> 16 & 255) * (t >> 16 & 255) / 255 << 16 | (c >> 8 & 255) * (t >> 8 & 255) / 255 << 8 | (c & 255) * (t & 255) / 255;
	}

	// --- A view ------------------------------------------------------------------------------------

	/** The lamp on people in the films. */
	private static int lamp;
	private static final java.util.Map<String, double[]> WHO = new java.util.HashMap<>();

	/** The camera of a film, without the game: whoever it follows is where {@code --who} has put them. */
	private static void film(String[] which, String out) throws Exception {
		com.phiro.sabercraft.voyage.Film film = com.phiro.sabercraft.voyage.Films.all().stream().filter(one -> one.id.equals(which[0])).findFirst().orElseThrow();
		List<String> only = Arrays.asList(which).subList(1, which.length);
		com.phiro.sabercraft.voyage.Point.Stage stage = new com.phiro.sabercraft.voyage.Point.Stage() {
			@Override
			public Vec3 feet(String key) {
				double[] at = WHO.getOrDefault(key, WHO.get(""));
				return at == null ? Vec3.ZERO : new Vec3(at[0], at[1], at[2]);
			}

			@Override
			public float yaw(String key) {
				double[] at = WHO.getOrDefault(key, WHO.get(""));
				return at == null ? 0.0F : (float) at[3];
			}
		};

		for (int n = 0; n < film.shots().size(); n++) {
			com.phiro.sabercraft.voyage.Film.Shot shot = film.shots().get(n);

			if (shot.black || shot.eyes || !only.isEmpty() && !only.contains(String.valueOf(n))) {
				continue;
			}

			for (int end = 0; end < 2; end++) {
				long start = System.nanoTime();
				Vec3 eye = (end == 0 ? shot.camera : shot.cameraEnd).in(stage);
				Vec3 way = (end == 0 ? shot.look : shot.lookEnd).in(stage).subtract(eye);
				String file = String.format(java.util.Locale.ROOT, "%s_%02d_%s.png", out, n, end == 0 ? "a" : "b");
				lamp = shot.light;
				view(eye, Math.toDegrees(Math.atan2(-way.x, way.z)), -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())), 70.0 * (end == 0 ? shot.fov : shot.fovEnd), file);
				done(file, start);
			}
		}
	}

	private static final List<BlockQuads.Quad> ROOMS = new ArrayList<>();

	/** The Falcon's rooms with the people in them ({@code --stand}). */
	private static void aboard(Vec3 eye, double yaw, double pitch, double fov, String out) throws Exception {
		if (ROOMS.isEmpty()) {
			com.phiro.sabercraft.client.interior.AboardPeek.rooms(new MeshBuilder(sink(ROOMS, 0.0, 0.0, 0.0, 0.0F)), 3.0F);
		}

		Raster raster = new Raster(width, height, eye, yaw, pitch, fov, new Sky(13.0, -1.0, false));

		for (BlockQuads.Quad quad : ROOMS) {
			float shade = quad.bright ? 1.0F : shade(quad) * 0.85F;
			raster.quad(quad.xyz, quad.uv, quad.texture, quad.tint, new float[] {shade, shade, shade, shade}, quad.bright, !quad.shade);
		}

		for (String stand : STANDS) {
			ActorSheet.stand(stand, raster, atlas, eye, at -> 0.95);
		}

		save(raster.finish(), width, height, out);
	}

	private static void view(Vec3 eye, double yaw, double pitch, double fov, String out) throws Exception {
		OsmaraMap map = OsmaraMap.get();
		int r = radius;
		int x0 = (int) Math.floor(eye.x) - r;
		int z0 = (int) Math.floor(eye.z) - r;
		// Blocks behind the eye are not needed: the box is moved ahead a little.
		double a = Math.toRadians(yaw);
		x0 += (int) Math.round(-Math.sin(a) * r * 0.55 * Math.cos(Math.toRadians(pitch)));
		z0 += (int) Math.round(Math.cos(a) * r * 0.55 * Math.cos(Math.toRadians(pitch)));
		x0 = Math.floorDiv(x0, 16) * 16;
		z0 = Math.floorDiv(z0, 16) * 16;
		int n = Math.floorDiv(r * 2 + 31, 16) * 16;
		Cells cells = new Cells(map, x0, z0, n);
		Raster raster = new Raster(width, height, eye, yaw, pitch, fov, new Sky(hour, tide, fog && air == null));
		cells.draw(raster, eye);

		for (String stand : STANDS) {
			ActorSheet.stand(stand, raster, atlas, eye, at -> cells.at(raster, at));
		}

		if (SurgePreview.pool()) {
			com.phiro.sabercraft.client.planet.SurgePeek.paint(ActorSheet.flat(raster, atlas), SurgePreview.surge, SurgePreview.surface, SurgePreview::wet);
		}

		int[] pixels = raster.finish();
		AirPreview.map = map;
		save(air == null ? pixels : AirPreview.paint(pixels, raster.depth(), width, height, eye, yaw, pitch, fov, hour, tide, air), width, height, out);
	}

	/** A model on a neutral floor, seen from its front right and its back left. */
	/** One thing from the front and above, cut out, so many pixels wide and high. */
	private static void icon(java.util.function.Consumer<MeshBuilder> model, int pixels, String out) throws Exception {
		List<BlockQuads.Quad> list = new ArrayList<>();
		model.accept(new MeshBuilder(sink(list, 0.0, 0.0, 0.0, 0.0F)).sheets());
		float[] lo = {1.0E9F, 1.0E9F, 1.0E9F};
		float[] hi = {-1.0E9F, -1.0E9F, -1.0E9F};

		for (BlockQuads.Quad quad : list) {
			for (int i = 0; i < 12; i++) {
				lo[i % 3] = Math.min(lo[i % 3], quad.xyz[i]);
				hi[i % 3] = Math.max(hi[i % 3], quad.xyz[i]);
			}
		}

		Vec3 middle = new Vec3((lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2, (lo[2] + hi[2]) / 2);
		double size = Math.max(hi[0] - lo[0], Math.max(hi[1] - lo[1], hi[2] - lo[2]));
		int big = pixels * 8;
		double angle = Math.toRadians(145.0);
		double back = size * 4.0;
		Vec3 eye = middle.add(Math.sin(angle) * back, back * 0.55, -Math.cos(angle) * back);
		Raster raster = new Raster(big, big, eye, 145.0, Math.toDegrees(Math.atan2(0.55, 1.0)), 15.0, new Sky(13.0, -1.0, false));
		float[] before = raster.depth().clone();

		for (BlockQuads.Quad quad : list) {
			if (!quad.bright) {
				float shade = Math.min(1.0F, shade(quad) * 1.15F);
				raster.quad(quad.xyz, quad.uv, quad.texture, quad.tint, new float[] {shade, shade, shade, shade}, false, !quad.shade);
			}
		}

		float[] depth = raster.depth();
		int[] drawn = raster.finish();
		int x0 = big;
		int y0 = big;
		int x1 = 0;
		int y1 = 0;

		for (int i = 0; i < depth.length; i++) {
			if (depth[i] != before[i]) {
				x0 = Math.min(x0, i % big);
				x1 = Math.max(x1, i % big + 1);
				y0 = Math.min(y0, i / big);
				y1 = Math.max(y1, i / big + 1);
			}
		}

		// (As large as it fits, in the middle.)
		double step = Math.max(x1 - x0, y1 - y0) * 1.04 / pixels;
		double left = (x0 + x1) / 2.0 - step * pixels / 2.0;
		double top = (y0 + y1) / 2.0 - step * pixels / 2.0;
		java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(pixels, pixels, java.awt.image.BufferedImage.TYPE_INT_ARGB);

		for (int y = 0; y < pixels; y++) {
			for (int x = 0; x < pixels; x++) {
				double r = 0.0;
				double g = 0.0;
				double bl = 0.0;
				int hit = 0;
				int all = 0;

				for (int sy = (int) Math.round(top + y * step); sy < Math.round(top + (y + 1) * step); sy++) {
					for (int sx = (int) Math.round(left + x * step); sx < Math.round(left + (x + 1) * step); sx++) {
						all++;

						if (sx >= 0 && sy >= 0 && sx < big && sy < big && depth[sy * big + sx] != before[sy * big + sx]) {
							int c = drawn[sy * big + sx];
							r += c >> 16 & 255;
							g += c >> 8 & 255;
							bl += c & 255;
							hit++;
						}
					}
				}

				if (hit > 0) {
					image.setRGB(x, y, (int) Math.round(255.0 * hit / all) << 24 | (int) (r / hit) << 16 | (int) (g / hit) << 8 | (int) (bl / hit));
				}
			}
		}

		java.io.File file = new java.io.File(out);
		file.getParentFile().mkdirs();
		javax.imageio.ImageIO.write(image, "png", file);
	}

	private static void sheet(java.util.function.Consumer<MeshBuilder> model, String out) throws Exception {
		List<BlockQuads.Quad> list = new ArrayList<>();
		model.accept(new MeshBuilder(sink(list, 0.0, 0.0, 0.0, 0.0F)).sheets());
		float[] lo = {1.0E9F, 1.0E9F, 1.0E9F};
		float[] hi = {-1.0E9F, -1.0E9F, -1.0E9F};

		for (BlockQuads.Quad quad : list) {
			for (int i = 0; i < 12; i++) {
				lo[i % 3] = Math.min(lo[i % 3], quad.xyz[i]);
				hi[i % 3] = Math.max(hi[i % 3], quad.xyz[i]);
			}
		}

		System.out.printf("%d quads, x %.2f..%.2f, y %.2f..%.2f, z %.2f..%.2f%n", list.size(), lo[0], hi[0], lo[1], hi[1], lo[2], hi[2]);
		double size = Math.max(0.5, Math.max(hi[0] - lo[0], Math.max(hi[1] - lo[1], hi[2] - lo[2])));
		Vec3 middle = new Vec3((lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2, (lo[2] + hi[2]) / 2);
		int w = width / 2;
		int[] both = new int[width * height];
		BlockQuads.Texture floor = quads.texture("minecraft:block/light_gray_concrete");

		for (int side = 0; side < 2; side++) {
			double yaw = side == 0 ? 145.0 : -35.0;
			double angle = Math.toRadians(yaw);
			double back = (size * 1.3 + 0.35) / zoom;
			Vec3 eye = middle.add(Math.sin(angle) * back, size * tilt / zoom, -Math.cos(angle) * back);
			double pitch = Math.toDegrees(Math.atan2(size * tilt / zoom, back));
			Raster raster = new Raster(w, height, eye, yaw, pitch, 50.0, new Sky(13.0, -1.0, false));

			for (int x = -8; x < 8; x++) {
				for (int z = -8; z < 8; z++) {
					BlockQuads.Quad quad = new BlockQuads.Quad();
					float fx = x + (float) Math.floor(middle.x);
					float fz = z + (float) Math.floor(middle.z);
					float y = Math.min(0.0F, lo[1]);
					System.arraycopy(new float[] {fx, y, fz, fx, y, fz + 1, fx + 1, y, fz + 1, fx + 1, y, fz}, 0, quad.xyz, 0, 12);
					System.arraycopy(new float[] {0, 0, 0, 1, 1, 1, 1, 0}, 0, quad.uv, 0, 8);
					quad.texture = floor;
					float shade = (x + z & 1) == 0 ? 0.50F : 0.56F;
					raster.quad(quad.xyz, quad.uv, floor, 0xFFFFFF, new float[] {shade, shade, shade, shade}, false);
				}
			}

			for (BlockQuads.Quad quad : list) {
				float shade = quad.bright ? 1.0F : shade(quad);
				boolean marked = !loose.isEmpty() && loose.stream().anyMatch(q -> Arrays.equals(q, quad.xyz));
				raster.quad(quad.xyz, quad.uv, marked ? quads.texture("minecraft:block/magenta_concrete") : quad.texture, marked ? 0xFFFFFF : quad.tint, new float[] {shade, shade, shade, shade}, quad.bright || marked, !quad.shade);
			}

			int[] pixels = raster.finish();

			for (int j = 0; j < height; j++) {
				System.arraycopy(pixels, j * w, both, j * width + side * w, w);
			}
		}

		save(both, width, height, out);
	}

	/** How bright a quad is by the way it faces, as the game shades. */
	static float shade(BlockQuads.Quad q) {
		float ux = q.xyz[3] - q.xyz[0];
		float uy = q.xyz[4] - q.xyz[1];
		float uz = q.xyz[5] - q.xyz[2];
		float vx = q.xyz[9] - q.xyz[0];
		float vy = q.xyz[10] - q.xyz[1];
		float vz = q.xyz[11] - q.xyz[2];
		float nx = uy * vz - uz * vy;
		float ny = uz * vx - ux * vz;
		float nz = ux * vy - uy * vx;
		float l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);

		if (l < 1.0E-9F) {
			return 1.0F;
		}

		nx /= l;
		ny /= l;
		nz /= l;
		return nx * nx * 0.6F + ny * ny * (ny > 0 ? 1.0F : 0.5F) + nz * nz * 0.8F;
	}

	/** One picture of the sheet that moves (four lie beside each other). */
	private static BlockQuads.Texture moment(BlockQuads.Texture all, int i) {
		int w = TechTiles.LIVE_ROW * 64;
		int h = TechTiles.LIVE_ROWS * 64;
		int[] argb = new int[w * h];

		for (int y = 0; y < h; y++) {
			System.arraycopy(all.argb(), (i / 4 * h + y) * all.w() + i % 4 * w, argb, y * w, w);
		}

		return new BlockQuads.Texture("live atlas", w, h, argb, true);
	}

	/** Collects a model's quads, moved and turned to a place. */
	static MeshBuilder.Sink sink(List<BlockQuads.Quad> out, double x, double y, double z, float yaw) {
		float cos = (float) Math.cos(Math.toRadians(yaw));
		float sin = (float) Math.sin(Math.toRadians(yaw));
		return (layer, p, nx, ny, nz, colours, lightMode, fixedLight, anim, samples) -> {
			if (layer == MeshBuilder.Layer.LIGHT) {
				// (Added light cannot be shown here.)
				return;
			}

			BlockQuads.Quad quad = new BlockQuads.Quad();
			int sheet = Math.min(2, (int) (p[3] * 0.5F));

			for (int i = 0; i < 4; i++) {
				float px = p[i * 5];
				float pz = p[i * 5 + 2];
				quad.xyz[i * 3] = (float) (x + px * cos - pz * sin);
				quad.xyz[i * 3 + 1] = (float) (y + p[i * 5 + 1]);
				quad.xyz[i * 3 + 2] = (float) (z + px * sin + pz * cos);
				quad.uv[i * 2] = p[i * 5 + 3] - sheet * 2;
				quad.uv[i * 2 + 1] = p[i * 5 + 4];
			}

			quad.texture = SHEETS[sheet];
			quad.tint = colours[0];
			quad.bright = lightMode == 1 || layer == MeshBuilder.Layer.GLOW || layer == MeshBuilder.Layer.HOLO || layer == MeshBuilder.Layer.LIGHT;
			quad.cull = null;
			// (Which of the layers are drawn see-through is kept in the face, a preview's shortcut.)
			quad.shade = layer == MeshBuilder.Layer.SOLID;
			out.add(quad);
		};
	}

	/** The cells round the eye, with their light. */
	private static final class Cells {
		private static final int H = 224;
		private final OsmaraMap map;
		private final int x0;
		private final int z0;
		private final int n;
		private final BlockState[] cells;
		private final byte[] sky;
		private final byte[] block;

		Cells(OsmaraMap map, int x0, int z0, int n) {
			this.map = map;
			this.x0 = x0;
			this.z0 = z0;
			this.n = n;
			this.cells = new BlockState[n * n * H];
			this.sky = new byte[n * n * H];
			this.block = new byte[n * n * H];
			map.buildAll();
			List<String> overlays = shown == null ? List.of() : shown;
			IntStream.range(0, (n / 16) * (n / 16)).parallel().forEach(i -> map.chunk((x0 >> 4) + i % (n / 16), (z0 >> 4) + i / (n / 16), overlays,
					(x, y, z, state) -> {
						if (y < H) {
							this.cells[this.at(x - x0, y, z - z0)] = state.isAir() ? null : state;
						}
					}));
			this.light();
		}

		private int at(int i, int y, int k) {
			return (i + k * this.n) * H + y;
		}

		/** How light it is at a point. */
		float at(Raster raster, Vec3 p) {
			int i = (int) Math.floor(p.x) - this.x0;
			int y = (int) Math.floor(p.y);
			int k = (int) Math.floor(p.z) - this.z0;
			return this.in(i, y, k) ? raster.sky.light(this.sky[this.at(i, y, k)], (byte) Math.max(lamp, this.block[this.at(i, y, k)])) : 0.1F;
		}

		private boolean in(int i, int y, int k) {
			return i >= 0 && k >= 0 && i < this.n && k < this.n && y >= 0 && y < H;
		}

		private void light() {
			int[] queue = new int[1 << 22];
			int head = 0;
			int tail = 0;

			for (int i = 0; i < this.n; i++) {
				for (int k = 0; k < this.n; k++) {
					for (int y = H - 1; y >= 0; y--) {
						int c = this.at(i, y, k);
						BlockState s = this.cells[c];

						if (s != null && !s.propagatesSkylightDown()) {
							break;
						}

						this.sky[c] = 15;
					}
				}
			}

			for (int i = 1; i < this.n - 1; i++) {
				for (int k = 1; k < this.n - 1; k++) {
					for (int y = 0; y < H; y++) {
						int c = this.at(i, y, k);

						if (this.sky[c] == 15 && (this.dark(i + 1, y, k) || this.dark(i - 1, y, k) || this.dark(i, y, k + 1) || this.dark(i, y, k - 1)) && tail < queue.length) {
							queue[tail++] = c;
						}
					}
				}
			}

			this.spread(this.sky, queue, head, tail);
			tail = 0;

			for (int c = 0; c < this.cells.length; c++) {
				BlockState s = this.cells[c];

				if (s != null && s.getLightEmission() > 0) {
					this.block[c] = (byte) s.getLightEmission();
					queue[tail++] = c;
				}
			}

			this.spread(this.block, queue, 0, tail);
		}

		private boolean dark(int i, int y, int k) {
			int c = this.at(i, y, k);
			return this.sky[c] == 0 && (this.cells[c] == null || !this.cells[c].isSolidRender());
		}

		private void spread(byte[] light, int[] queue, int head, int tail) {
			int mask = queue.length - 1;
			long h = head;
			long t = tail;

			while (h < t) {
				int c = queue[(int) (h++ & mask)];
				int y = c % H;
				int col = c / H;
				int i = col % this.n;
				int k = col / this.n;
				int level = light[c];

				for (Direction d : Direction.values()) {
					int ii = i + d.getStepX();
					int yy = y + d.getStepY();
					int kk = k + d.getStepZ();

					if (!this.in(ii, yy, kk)) {
						continue;
					}

					int o = this.at(ii, yy, kk);
					BlockState s = this.cells[o];
					int next = level - Math.max(1, s == null ? 0 : s.getLightDampening());

					if (next > light[o] && t - h < mask) {
						light[o] = (byte) next;
						queue[(int) (t++ & mask)] = o;
					}
				}
			}
		}

		private boolean opaque(int i, int y, int k) {
			if (!this.in(i, y, k)) {
				return false;
			}

			BlockState s = this.cells[this.at(i, y, k)];
			return s != null && s.isSolidRender();
		}

		/** The light at a corner of a face: the mean of the open cells round it, darker the more are solid. */
		private float corner(Raster raster, float x, float y, float z, Direction d) {
			float sky = 0;
			float block = 0;
			int open = 0;
			int solid = 0;

			for (int m = 0; m < 4; m++) {
				float e = 0.25F;
				float da = (m & 1) == 0 ? -e : e;
				float db = (m & 2) == 0 ? -e : e;
				float px = x + d.getStepX() * 0.3F + (d.getAxis() == Direction.Axis.X ? 0 : da);
				float py = y + d.getStepY() * 0.3F + (d.getAxis() == Direction.Axis.Y ? 0 : d.getAxis() == Direction.Axis.X ? da : db);
				float pz = z + d.getStepZ() * 0.3F + (d.getAxis() == Direction.Axis.Z ? 0 : db);
				int i = (int) Math.floor(px);
				int yy = (int) Math.floor(py);
				int k = (int) Math.floor(pz);

				if (!this.in(i, yy, k)) {
					sky += 15;
					open++;
				} else if (this.opaque(i, yy, k)) {
					solid++;
				} else {
					int c = this.at(i, yy, k);
					sky += this.sky[c];
					block += this.block[c];
					open++;
				}
			}

			if (open == 0) {
				return 0.02F;
			}

			return raster.sky.light(sky / open, block / open) * (1.0F - solid * 0.17F);
		}

		void draw(Raster raster, Vec3 eye) {
			int threads = 4;
			List<List<Runnable>> none = List.of();
			IntStream.range(0, threads).parallel().forEach(part -> {
				float[] xyz = new float[12];
				float[] light = new float[4];

				for (int k = part; k < this.n; k += threads) {
					for (int i = 0; i < this.n; i++) {
						if (!raster.column(this.x0 + i, this.z0 + k)) {
							continue;
						}

						for (int y = 1; y < H; y++) {
							BlockState s = this.cells[this.at(i, y, k)];

							if (s == null) {
								continue;
							}

							this.block(raster, s, i, y, k, xyz, light);
						}
					}
				}
			});
		}

		private void block(Raster raster, BlockState s, int i, int y, int k, float[] xyz, float[] light) {
			int x = this.x0 + i;
			int z = this.z0 + k;

			// (Props hang on anchors and on thin layers.)
			if (OsmaraBlocks.anchor(s) || s.is(Blocks.SNOW)) {
				int c = this.at(i, y, k);
				float l = raster.sky.light(this.sky[c], this.block[c]);

				for (OsmaraMap.Prop prop : this.map.props(x, y, z)) {
					if (shown != null && prop.overlay() != null && !shown.contains(prop.overlay())) {
						continue;
					}

					List<BlockQuads.Quad> list = new ArrayList<>();

					if (!PropModels.draw(new MeshBuilder(sink(list, prop.x(), prop.y(), prop.z(), prop.yaw())).sheets(), prop)) {
						System.err.println("No model for prop " + prop.type().id);
						continue;
					}

					for (BlockQuads.Quad q : list) {
						Arrays.fill(light, q.bright ? 1.0F : l * shade(q));
						raster.quad(q.xyz, q.uv, q.texture, q.tint, light, q.bright, !q.shade);
					}
				}

				if (!s.is(Blocks.SNOW) && s.getFluidState().isEmpty()) {
					return;
				}
			}

			boolean hidden = this.opaque(i + 1, y, k) && this.opaque(i - 1, y, k) && this.opaque(i, y + 1, k) && this.opaque(i, y - 1, k)
					&& this.opaque(i, y, k + 1) && this.opaque(i, y, k - 1);

			if (hidden) {
				return;
			}

			if (!s.getFluidState().isEmpty()) {
				BlockState above = y + 1 < H ? this.cells[this.at(i, y + 1, k)] : null;

				if (above == null || above.getFluidState().isEmpty()) {
					float t = y + 0.88F;
					float[] p = {x, t, z, x, t, z + 1, x + 1, t, z + 1, x + 1, t, z};
					float l = this.corner(raster, i + 0.5F, y + 0.9F, k + 0.5F, Direction.UP);
					raster.quad(p, new float[] {0, 0, 0, 1, 1, 1, 1, 0}, quads.texture("minecraft:block/water_still"), 0x5FA8A6, new float[] {l, l, l, l}, false);
				}
			}

			if (!s.getFluidState().isEmpty() && (s.is(Blocks.WATER) || OsmaraBlocks.anchor(s))) {
				return;
			}

			List<List<BlockQuads.Quad>> variants = quads.of(s);
			List<BlockQuads.Quad> list = variants.size() == 1 ? variants.getFirst() : variants.get(BlockQuads.pick(s, variants.size(), x, y, z));

			if (s.is(Blocks.SNOW) && y > 0 && this.cells[this.at(i, y - 1, k)] != null) {
				OsmaraBlocks.Cube below = OsmaraBlocks.cubeOf(this.cells[this.at(i, y - 1, k)]);

				if (below != null) {
					list = quads.layer(below, s.getValue(net.minecraft.world.level.block.SnowLayerBlock.LAYERS) / 8.0F);
				}
			}

			for (BlockQuads.Quad q : list) {
				if (q.cull != null) {
					int ii = i + q.cull.getStepX();
					int yy = y + q.cull.getStepY();
					int kk = k + q.cull.getStepZ();

					if (this.opaque(ii, yy, kk)) {
						continue;
					}

					if (this.in(ii, yy, kk)) {
						BlockState other = this.cells[this.at(ii, yy, kk)];

						if (other != null && other.getBlock() == s.getBlock() && !s.isSolidRender() && q.texture.translucent()) {
							continue;
						}
					}
				}

				for (int v = 0; v < 4; v++) {
					xyz[v * 3] = x + q.xyz[v * 3];
					xyz[v * 3 + 1] = y + q.xyz[v * 3 + 1];
					xyz[v * 3 + 2] = z + q.xyz[v * 3 + 2];
				}

				float shade = q.shade ? shade(q) : 1.0F;

				for (int v = 0; v < 4; v++) {
					light[v] = q.bright ? 1.0F : shade * this.corner(raster, i + q.xyz[v * 3], y + q.xyz[v * 3 + 1], k + q.xyz[v * 3 + 2], q.face);
				}

				raster.quad(xyz, q.uv, q.texture, q.tint >= 0 ? tint(0xFFFFFF, s, q.tint) : 0xFFFFFF, light, q.bright);
			}
		}
	}
}
