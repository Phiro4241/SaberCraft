package com.phiro.sabercraft.planet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Phase 34: the planet's own building materials. Nothing is registered: a material is a state of
 * a vanilla block nobody builds with there, and the mod's client draws it with the planet's own
 * textures, only in the planet's dimension (see {@code OsmaraModels}). Full cubes are states of
 * the note block ({@link Cube}); stairs, slabs, walls, fences and doors come from vanilla families
 * drawn anew ({@link Family}). Without the mod's client one simply sees those vanilla blocks.
 */
public final class OsmaraBlocks {
	private static final List<Cube> CUBES = new ArrayList<>();
	private static final List<Family> FAMILIES = new ArrayList<>();
	private static final Map<Block, Family> BY_BLOCK = new HashMap<>();

	private OsmaraBlocks() {
	}

	/**
	 * A full cube: its textures ({@code textures/block/osmara/<name>.png}, or {@code <name>_1.png}..
	 * with {@code variants} above 1, chosen by the place), with a texture of its own for top and
	 * bottom ({@code <name>_top.png}) or a glowing part (each picture's name with {@code _glow}) if it says so.
	 */
	public record Cube(int index, String name, int variants, boolean top, boolean glow, BlockState state) {
	}

	private static Cube cube(String name, int variants, boolean top, boolean glow) {
		int index = CUBES.size();
		NoteBlockInstrument[] instruments = NoteBlockInstrument.values();
		// (Powered: a note block placed by hand never has these states by itself.)
		BlockState state = Blocks.NOTE_BLOCK.defaultBlockState().setValue(NoteBlock.INSTRUMENT, instruments[index / 25]).setValue(NoteBlock.NOTE, index % 25)
				.setValue(NoteBlock.POWERED, true);
		Cube cube = new Cube(index, name, variants, top, glow, state);
		CUBES.add(cube);
		return cube;
	}

	private static Cube cube(String name, int variants) {
		return cube(name, variants, false, false);
	}

	private static Cube cube(String name) {
		return cube(name, 1, false, false);
	}

	/** Pictures that are not all as frequent as each other (else each is): a mended wall is not a wall of mends. The numbers add up to the shares of the first ones. */
	private static final Map<String, float[]> SHARES = Map.of("plaster_sand", new float[] {0.62F, 0.94F}, "plaster_blue", new float[] {0.62F, 0.94F}, "plaster_rose", new float[] {0.64F},
			"masonry", new float[] {0.46F, 0.74F, 0.975F});
	/** Which pictures of the families there are several of. */
	private static final Map<String, Integer> SEVERAL = Map.of("masonry", 4);

	/** How many pictures there are of one of a family's textures ({@code <name>_1.png}.. if more than one). */
	public static int pictures(String own) {
		return SEVERAL.getOrDefault(own, 1);
	}

	/** Which picture (from 0) a cell shows of a texture that has {@code count} (map space). */
	public static int picture(String name, int count, int x, int y, int z) {
		if (count <= 1) {
			return 0;
		}

		float r = Noise.hash(x, y, z, 5);
		float[] shares = SHARES.get(name);

		if (shares == null) {
			return (int) (r * count);
		}

		int v = 0;

		while (v < shares.length && v < count - 1 && r >= shares[v]) {
			v++;
		}

		return v;
	}

	/** The same for a block of a family (its stairs and slabs show none that would be cut). */
	public static int picture(String name, int count, BlockState state, int x, int y, int z) {
		int v = picture(name, count, x, y, z);
		Family family = familyOf(state.getBlock());
		return v == count - 1 && family != null && state.getBlock() != family.block ? 0 : v;
	}

	public static List<Cube> cubes() {
		return Collections.unmodifiableList(CUBES);
	}

	/** What walking on the planet's materials sounds like. */
	public static net.minecraft.world.level.block.SoundType sound(BlockState state) {
		Cube cube = cubeOf(state);

		if (cube == null) {
			return state.getSoundType();
		}

		String name = cube.name();

		if (name.startsWith("hull") || name.startsWith("imp_") || name.startsWith("machine") || name.equals("grating") || name.startsWith("deck") || name.equals("portholes") || name.equals("liner_wall") || name.equals("liner_low") || name.equals("gauge_low") || name.equals("gauge_high")) {
			return net.minecraft.world.level.block.SoundType.COPPER;
		}

		if (name.startsWith("salt_turf") || name.equals("heath") || name.equals("shelf_moss")) {
			return net.minecraft.world.level.block.SoundType.GRASS;
		}

		if (name.startsWith("salt")) {
			return net.minecraft.world.level.block.SoundType.CALCITE;
		}

		if (name.equals("seafloor") || name.equals("ripple_sand") || name.equals("deep_silt")) {
			return net.minecraft.world.level.block.SoundType.SAND;
		}

		if (name.equals("shell_grit") || name.equals("algae_crust") || name.equals("road")) {
			return net.minecraft.world.level.block.SoundType.GRAVEL;
		}

		if (name.equals("dried_mud")) {
			return net.minecraft.world.level.block.SoundType.PACKED_MUD;
		}

		if (name.startsWith("leviathan")) {
			return net.minecraft.world.level.block.SoundType.BONE_BLOCK;
		}

		return name.startsWith("choir") ? net.minecraft.world.level.block.SoundType.DEEPSLATE_TILES : net.minecraft.world.level.block.SoundType.STONE;
	}

	/** The cube a state is, or null. */
	public static @Nullable Cube cubeOf(BlockState state) {
		if (!state.is(Blocks.NOTE_BLOCK) || !state.getValue(NoteBlock.POWERED)) {
			return null;
		}

		int index = state.getValue(NoteBlock.INSTRUMENT).ordinal() * 25 + state.getValue(NoteBlock.NOTE);
		return index < CUBES.size() ? CUBES.get(index) : null;
	}

	/**
	 * A family of vanilla blocks drawn with the planet's textures: which vanilla texture (without
	 * {@code block/}) becomes which of the planet's ({@code block/osmara/...}).
	 */
	public static final class Family {
		public final String name;
		public final Block block;
		public final @Nullable Block stairs;
		public final @Nullable Block slab;
		public final @Nullable Block wall;
		public final @Nullable Block fence;
		public final @Nullable Block gate;
		public final @Nullable Block door;
		public final @Nullable Block trapdoor;
		public final Map<String, String> textures;

		Family(String name, Map<String, String> textures, Block block, @Nullable Block stairs, @Nullable Block slab, @Nullable Block wall, @Nullable Block fence,
				@Nullable Block gate, @Nullable Block door, @Nullable Block trapdoor, Block... more) {
			this.name = name;
			this.textures = textures;
			this.block = block;
			this.stairs = stairs;
			this.slab = slab;
			this.wall = wall;
			this.fence = fence;
			this.gate = gate;
			this.door = door;
			this.trapdoor = trapdoor;
			FAMILIES.add(this);

			for (Block b : new Block[] {block, stairs, slab, wall, fence, gate, door, trapdoor}) {
				if (b != null) {
					BY_BLOCK.put(b, this);
				}
			}

			for (Block b : more) {
				BY_BLOCK.put(b, this);
			}
		}

		public BlockState full() {
			return this.block.defaultBlockState();
		}

		/** Stairs whose high side lies towards {@code high}. */
		public BlockState stairs(Direction high) {
			return this.stairs(high, false);
		}

		public BlockState stairs(Direction high, boolean upsideDown) {
			return this.stairs.defaultBlockState().setValue(StairBlock.FACING, high).setValue(StairBlock.HALF, upsideDown ? Half.TOP : Half.BOTTOM);
		}

		public BlockState slab() {
			return this.slab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
		}

		public BlockState topSlab() {
			return this.slab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
		}

		/** A shut door's half ({@code facing}: the way one looks when walking in from outside). */
		public BlockState door(Direction facing, boolean upper, boolean open) {
			return this.door.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing)
					.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, upper ? net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER
							: net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER)
					.setValue(BlockStateProperties.OPEN, open);
		}
	}

	public static List<Family> families() {
		return Collections.unmodifiableList(FAMILIES);
	}

	/** The family a vanilla block is drawn as on the planet, or null (then it looks as always). */
	public static @Nullable Family familyOf(Block block) {
		return BY_BLOCK.get(block);
	}

	/** Every vanilla block that is drawn anew as part of a family. */
	public static java.util.Set<Block> reskinned() {
		return Collections.unmodifiableSet(BY_BLOCK.keySet());
	}

	// --- The land ----------------------------------------------------------------------------------

	/** The rock of the old shelf: pale, warm, in layers. */
	public static final Cube SHELFSTONE = cube("shelfstone", 3);
	public static final Cube SHELFSTONE_BAND = cube("shelfstone_band", 2);
	public static final Cube SHELFSTONE_DARK = cube("shelfstone_dark", 2);
	/** Rock below the old waterline, grown over with dead barnacles. */
	public static final Cube BARNACLE_STONE = cube("barnacle_stone", 2);
	/** Turf of short grey-gold salt grass on earth (its side shows the earth). */
	public static final Cube SALT_TURF = cube("salt_turf", 3, true, false);
	/** The same earth under heather, and under damp moss. */
	public static final Cube HEATH = cube("heath", 2, true, false);
	public static final Cube SHELF_MOSS = cube("shelf_moss", 2, true, false);
	public static final Cube ROAD = cube("road", 2);
	/** The salt pans: smooth, cracked, dirty; the grey silt of the sea floor; broken shells. */
	public static final Cube SALT = cube("salt", 3);
	public static final Cube SALT_CRACKED = cube("salt_cracked", 2);
	public static final Cube SALT_DIRTY = cube("salt_dirty", 2);
	public static final Cube SEAFLOOR = cube("seafloor", 3);
	public static final Cube SHELL_GRIT = cube("shell_grit", 2);
	/** More of the sea floor: pale rippled sand, red-brown mud in dry flakes, a crust of dead algae. */
	public static final Cube RIPPLE_SAND = cube("ripple_sand", 3);
	public static final Cube DRIED_MUD = cube("dried_mud", 2);
	public static final Cube ALGAE_CRUST = cube("algae_crust", 2);
	/** The rock of the deep, blue-black, with veins that glow faintly. */
	public static final Cube ABYSS_STONE = cube("abyss_stone", 3);
	public static final Cube ABYSS_VEIN = cube("abyss_vein", 2, false, true);
	public static final Cube ABYSS_BAND = cube("abyss_band", 2);
	public static final Cube DEEP_SILT = cube("deep_silt", 2);
	/** The bones of the great singers, old and porous. */
	public static final Cube BONE = cube("leviathan_bone", 2);
	/** Kelp turned to stone, with its light still in it. */
	public static final Cube KELPSTONE = cube("kelpstone", 2, true, false);
	public static final Cube KELPSTONE_LIT = cube("kelpstone_lit", 2, true, true);
	/** Coral skeletons, faded. */
	public static final Cube CORAL_ROSE = cube("coral_rose");
	public static final Cube CORAL_OCHRE = cube("coral_ochre");
	public static final Cube CORAL_TEAL = cube("coral_teal");

	// --- The harbour -------------------------------------------------------------------------------

	/** Great worn blocks of the quay walls; cobbles with salt between them. */
	public static final Cube QUAY_BLOCK = cube("quay_block", 2);
	public static final Cube COBBLES = cube("cobbles", 3);
	public static final Cube COBBLES_WET = cube("cobbles_wet", 2);
	/** Ship plates, riveted, painted long ago. */
	public static final Cube HULL_WHITE = cube("hull_white", 3);
	public static final Cube HULL_RUST = cube("hull_rust", 3);
	public static final Cube HULL_TEAL = cube("hull_teal", 3);
	public static final Cube HULL_RED = cube("hull_red", 2);
	public static final Cube HULL_GREY = cube("hull_grey", 3);
	public static final Cube HULL_YELLOW = cube("hull_yellow", 2);
	/** Plates with rows of small round windows, lit from inside. */
	public static final Cube PORTHOLES = cube("portholes", 1, false, true);
	public static final Cube GRATING = cube("grating");
	public static final Cube DECK_PLATE = cube("deck_plate", 2);
	/** Plaster over stone, crumbling; tiles made of glazed clay. */
	public static final Cube PLASTER_SAND = cube("plaster_sand", 3);
	public static final Cube PLASTER_BLUE = cube("plaster_blue", 3);
	public static final Cube PLASTER_ROSE = cube("plaster_rose", 2);
	public static final Cube TILES_SEA = cube("tiles_sea", 2);
	public static final Cube TILES_FLOOR = cube("tiles_floor", 2);
	/** Machine housings, a panel of switches, a cable duct. */
	public static final Cube MACHINE = cube("machine", 3);
	public static final Cube MACHINE_LIT = cube("machine_lit", 2, false, true);
	public static final Cube LAMP_WARM = cube("lamp_warm", 1, false, true);
	public static final Cube NAME_WALL = cube("name_wall", 3);

	// --- The Empire --------------------------------------------------------------------------------

	public static final Cube IMP_PANEL = cube("imp_panel", 3);
	public static final Cube IMP_PANEL_DARK = cube("imp_panel_dark", 2);
	public static final Cube IMP_STRIP = cube("imp_strip", 1, false, true);
	public static final Cube IMP_FLOOR = cube("imp_floor", 2);
	public static final Cube IMP_LIGHT = cube("imp_light", 1, false, true);
	public static final Cube IMP_HAZARD = cube("imp_hazard");
	public static final Cube FORT_CONCRETE = cube("fort_concrete", 3);
	public static final Cube FORT_CONCRETE_STAINED = cube("fort_concrete_stained", 2);
	public static final Cube WARD_TILE = cube("ward_tile", 2);
	public static final Cube WARD_TILE_STRIPE = cube("ward_tile_stripe", 1);
	public static final Cube CORE_GLASS = cube("core_glass", 1, false, true);

	// --- The Choir ---------------------------------------------------------------------------------

	public static final Cube CHOIR_STONE = cube("choir_stone", 3);
	public static final Cube CHOIR_RELIEF = cube("choir_relief", 3);
	public static final Cube CHOIR_SCRIPT = cube("choir_script", 2, false, true);
	public static final Cube CHOIR_FLOOR = cube("choir_floor", 3);
	public static final Cube CHOIR_INLAY = cube("choir_inlay", 1, false, true);
	public static final Cube CHOIR_PILLAR = cube("choir_pillar", 1, true, false);
	public static final Cube CHOIR_PILLAR_LIT = cube("choir_pillar_lit", 1, true, true);

	// --- Whole -------------------------------------------------------------------------------------

	/** Plaster without a single damaged spot (the first variant alone): houses as they were when they were new. */
	public static final Cube PLASTER_SAND_WHOLE = cube("plaster_sand_1");
	public static final Cube PLASTER_BLUE_WHOLE = cube("plaster_blue_1");

	// --- Salt flats, the great wreck, the tide gauge -------------------------------------------------

	/** Coloured crusts round the pools of the salt flats; halite in clear cubes. */
	public static final Cube SALT_ROSE = cube("salt_rose", 2);
	public static final Cube SALT_OCHRE = cube("salt_ochre", 2);
	public static final Cube SALT_GREEN = cube("salt_green");
	public static final Cube SALT_CRYSTAL = cube("salt_crystal", 2);
	/** A passenger ship from inside: cream panels over sea green ones; floor cloth in large checks. */
	public static final Cube LINER_WALL = cube("liner_wall", 3);
	public static final Cube LINER_LOW = cube("liner_low", 2);
	public static final Cube LINER_FLOOR = cube("liner_floor", 2);
	/** An old station's oil paint: bottle green below, cream above; red rubber with studs. */
	public static final Cube GAUGE_LOW = cube("gauge_low", 2);
	public static final Cube GAUGE_HIGH = cube("gauge_high", 2);
	public static final Cube GAUGE_FLOOR = cube("gauge_floor");

	// --- Families ----------------------------------------------------------------------------------

	/** Shelfstone as masonry. */
	public static final Family MASONRY = new Family("masonry", Map.of("end_stone_bricks", "masonry", "end_stone", "masonry_smooth"), Blocks.END_STONE_BRICKS,
			Blocks.END_STONE_BRICK_STAIRS, Blocks.END_STONE_BRICK_SLAB, Blocks.END_STONE_BRICK_WALL, null, null, null, null, Blocks.END_STONE);
	/** The quay's dark, wet stone. */
	public static final Family QUAY = new Family("quay", Map.of("nether_bricks", "quay_bricks", "cracked_nether_bricks", "quay_bricks_cracked",
			"chiseled_nether_bricks", "quay_bricks_carved"), Blocks.NETHER_BRICKS, Blocks.NETHER_BRICK_STAIRS, Blocks.NETHER_BRICK_SLAB, Blocks.NETHER_BRICK_WALL,
			Blocks.NETHER_BRICK_FENCE, null, null, null, Blocks.CRACKED_NETHER_BRICKS, Blocks.CHISELED_NETHER_BRICKS);
	/** Clay roof tiles in sea green. */
	public static final Family ROOF_SEA = new Family("roof_sea", Map.of("dark_prismarine", "roof_sea"), Blocks.DARK_PRISMARINE, Blocks.DARK_PRISMARINE_STAIRS,
			Blocks.DARK_PRISMARINE_SLAB, null, null, null, null, null);
	/** Clay roof tiles in burnt orange. */
	public static final Family ROOF_CLAY = new Family("roof_clay", Map.of("red_nether_bricks", "roof_clay"), Blocks.RED_NETHER_BRICKS,
			Blocks.RED_NETHER_BRICK_STAIRS, Blocks.RED_NETHER_BRICK_SLAB, Blocks.RED_NETHER_BRICK_WALL, null, null, null, null);
	/** Driftwood, silver grey. */
	public static final Family DRIFTWOOD = new Family("driftwood", Map.ofEntries(Map.entry("crimson_planks", "driftwood"), Map.entry("crimson_stem", "driftwood_log"),
			Map.entry("crimson_stem_top", "driftwood_log_top"), Map.entry("stripped_crimson_stem", "driftwood_beam"),
			Map.entry("stripped_crimson_stem_top", "driftwood_log_top"), Map.entry("crimson_door_bottom", "driftwood_door_bottom"),
			Map.entry("crimson_door_top", "driftwood_door_top"), Map.entry("crimson_trapdoor", "driftwood_trapdoor"),
			Map.entry("crimson_shelf", "driftwood_shelf")), Blocks.CRIMSON_PLANKS, Blocks.CRIMSON_STAIRS, Blocks.CRIMSON_SLAB, null, Blocks.CRIMSON_FENCE,
			Blocks.CRIMSON_FENCE_GATE, Blocks.CRIMSON_DOOR, Blocks.CRIMSON_TRAPDOOR, Blocks.CRIMSON_STEM, Blocks.STRIPPED_CRIMSON_STEM, Blocks.CRIMSON_HYPHAE,
			Blocks.STRIPPED_CRIMSON_HYPHAE, Blocks.CRIMSON_BUTTON, Blocks.CRIMSON_PRESSURE_PLATE);
	/** Boat timber: tarred, with remains of teal paint. */
	public static final Family BOATWOOD = new Family("boatwood", Map.ofEntries(Map.entry("warped_planks", "boatwood"), Map.entry("warped_stem", "boatwood_log"),
			Map.entry("warped_stem_top", "boatwood_log_top"), Map.entry("stripped_warped_stem", "boatwood_beam"),
			Map.entry("stripped_warped_stem_top", "boatwood_log_top"), Map.entry("warped_door_bottom", "boatwood_door_bottom"),
			Map.entry("warped_door_top", "boatwood_door_top"), Map.entry("warped_trapdoor", "boatwood_trapdoor"),
			Map.entry("warped_shelf", "boatwood_shelf")), Blocks.WARPED_PLANKS, Blocks.WARPED_STAIRS, Blocks.WARPED_SLAB, null, Blocks.WARPED_FENCE,
			Blocks.WARPED_FENCE_GATE, Blocks.WARPED_DOOR, Blocks.WARPED_TRAPDOOR, Blocks.WARPED_STEM, Blocks.STRIPPED_WARPED_STEM, Blocks.WARPED_HYPHAE,
			Blocks.STRIPPED_WARPED_HYPHAE, Blocks.WARPED_BUTTON, Blocks.WARPED_PRESSURE_PLATE);
	/** Ship steel, for stairs, rails and walkways. */
	public static final Family STEEL = new Family("steel", Map.of("quartz_block_side", "steel", "quartz_block_top", "steel", "quartz_block_bottom", "steel"),
			Blocks.QUARTZ_BLOCK, Blocks.QUARTZ_STAIRS, Blocks.QUARTZ_SLAB, null, null, null, null, null);
	/** The stone of the Choir. */
	public static final Family CHOIR = new Family("choir", Map.of("purpur_block", "choir_stone_1", "purpur_pillar", "choir_pillar", "purpur_pillar_top",
			"choir_pillar_top"), Blocks.PURPUR_BLOCK, Blocks.PURPUR_STAIRS, Blocks.PURPUR_SLAB, null, null, null, null, null, Blocks.PURPUR_PILLAR);
	/** Imperial concrete. */
	public static final Family FORT = new Family("fort", Map.of("red_sandstone", "fort_concrete_1", "red_sandstone_top", "fort_concrete_1",
			"red_sandstone_bottom", "fort_concrete_1", "cut_red_sandstone", "fort_concrete_2", "chiseled_red_sandstone", "fort_concrete_2"), Blocks.RED_SANDSTONE,
			Blocks.RED_SANDSTONE_STAIRS, Blocks.RED_SANDSTONE_SLAB, Blocks.RED_SANDSTONE_WALL, null, null, null, null, Blocks.SMOOTH_RED_SANDSTONE,
			Blocks.CUT_RED_SANDSTONE, Blocks.CHISELED_RED_SANDSTONE, Blocks.SMOOTH_RED_SANDSTONE_STAIRS, Blocks.SMOOTH_RED_SANDSTONE_SLAB,
			Blocks.CUT_RED_SANDSTONE_SLAB);

	/** Something to climb that shows nothing itself: nets, rope ladders and rungs stand before it as props. */
	public static final Family CLIMB = new Family("climb", Map.of("twisting_vines_plant", "clear", "twisting_vines", "clear"), Blocks.TWISTING_VINES_PLANT, null, null,
			null, null, null, null, null, Blocks.TWISTING_VINES);
	/** Salt drifted deep and loose: one falls softly into it. */
	public static final Family SOFT_SALT = new Family("soft_salt", Map.of("hay_block_side", "salt_soft", "hay_block_top", "salt_soft"), Blocks.HAY_BLOCK, null, null,
			null, null, null, null, null);

	/**
	 * A thin layer on top of a cube, 1 to 7 eighths high: ground that rises gently instead of in
	 * steps. It is vanilla snow; the mod's client draws it with the texture of the cube below it
	 * (on other blocks it stays snow, that is: salt that drifted there).
	 */
	public static BlockState layer(int eighths) {
		return Blocks.SNOW.defaultBlockState().setValue(BlockStateProperties.LAYERS, Math.clamp(eighths, 1, 8));
	}

	/** The cell a prop hangs on: a block one walks through and that shows nothing itself (the mod's client draws the prop there). */
	public static final BlockState ANCHOR = Blocks.SCULK_VEIN.defaultBlockState().setValue(BlockStateProperties.DOWN, true).setValue(BlockStateProperties.UP, true)
			.setValue(BlockStateProperties.NORTH, true);
	/** An anchor in water. */
	public static final BlockState ANCHOR_WET = ANCHOR.setValue(BlockStateProperties.WATERLOGGED, true);

	public static boolean anchor(BlockState state) {
		return state == ANCHOR || state == ANCHOR_WET;
	}
}
