package cl.itstuki.tukigames.game.games;

import cl.itstuki.tukigames.game.GameManager;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Adivina el Bloque: un bloque gigante aparece muy de cerca (sólo se ven sus píxeles)
 * y se va alejando y girando hasta que se reconoce. El primero en escribirlo gana más puntos.
 */
public class GuessBlockGame extends QuizGame {
	private record Entry(Block block, String name, String... aliases) {
	}

	private static final List<Entry> BLOCKS = List.of(
		new Entry(Blocks.STONE, "Piedra"),
		new Entry(Blocks.GRASS_BLOCK, "Bloque de pasto", "pasto", "cesped", "bloque de cesped", "tierra con pasto"),
		new Entry(Blocks.DIRT, "Tierra"),
		new Entry(Blocks.COBBLESTONE, "Roca", "piedra labrada", "adoquin", "cobblestone"),
		new Entry(Blocks.OAK_PLANKS, "Tablones de roble", "madera", "tablas de roble", "tablones", "madera de roble"),
		new Entry(Blocks.OAK_LOG, "Tronco de roble", "tronco"),
		new Entry(Blocks.SAND, "Arena"),
		new Entry(Blocks.GRAVEL, "Grava"),
		new Entry(Blocks.GOLD_BLOCK, "Bloque de oro", "oro"),
		new Entry(Blocks.IRON_BLOCK, "Bloque de hierro", "hierro"),
		new Entry(Blocks.DIAMOND_BLOCK, "Bloque de diamante", "diamante"),
		new Entry(Blocks.EMERALD_BLOCK, "Bloque de esmeralda", "esmeralda"),
		new Entry(Blocks.REDSTONE_BLOCK, "Bloque de redstone", "redstone"),
		new Entry(Blocks.LAPIS_BLOCK, "Bloque de lapislázuli", "lapislazuli", "lapiz lazuli", "lapis"),
		new Entry(Blocks.COAL_ORE, "Mena de carbón", "carbon", "mineral de carbon"),
		new Entry(Blocks.DIAMOND_ORE, "Mena de diamante", "mineral de diamante"),
		new Entry(Blocks.IRON_ORE, "Mena de hierro", "mineral de hierro"),
		new Entry(Blocks.GOLD_ORE, "Mena de oro", "mineral de oro"),
		new Entry(Blocks.TNT, "TNT", "dinamita"),
		new Entry(Blocks.BOOKSHELF, "Librería", "libreria", "estanteria", "biblioteca", "librero"),
		new Entry(Blocks.CRAFTING_TABLE, "Mesa de trabajo", "mesa de crafteo", "mesa de crafteo"),
		new Entry(Blocks.FURNACE, "Horno"),
		new Entry(Blocks.PUMPKIN, "Calabaza", "zapallo"),
		new Entry(Blocks.MELON, "Sandía", "melon"),
		new Entry(Blocks.HAY_BLOCK, "Fardo de heno", "heno", "paja", "fardo de paja"),
		new Entry(Blocks.GLOWSTONE, "Piedra luminosa", "glowstone"),
		new Entry(Blocks.NETHERRACK, "Netherrack", "roca del nether"),
		new Entry(Blocks.SOUL_SAND, "Arena de almas"),
		new Entry(Blocks.OBSIDIAN, "Obsidiana"),
		new Entry(Blocks.END_STONE, "Piedra del End", "end stone"),
		new Entry(Blocks.ICE, "Hielo"),
		new Entry(Blocks.PACKED_ICE, "Hielo compacto"),
		new Entry(Blocks.BLUE_ICE, "Hielo azul"),
		new Entry(Blocks.SNOW_BLOCK, "Bloque de nieve", "nieve"),
		new Entry(Blocks.CLAY, "Arcilla"),
		new Entry(Blocks.BRICKS, "Ladrillos", "ladrillo"),
		new Entry(Blocks.STONE_BRICKS, "Ladrillos de piedra"),
		new Entry(Blocks.MOSSY_COBBLESTONE, "Roca musgosa", "piedra musgosa", "roca con musgo"),
		new Entry(Blocks.SPONGE, "Esponja"),
		new Entry(Blocks.SLIME_BLOCK, "Bloque de slime", "slime"),
		new Entry(Blocks.HONEY_BLOCK, "Bloque de miel", "miel"),
		new Entry(Blocks.SEA_LANTERN, "Linterna marina", "farol marino", "sea lantern"),
		new Entry(Blocks.PRISMARINE, "Prismarina"),
		new Entry(Blocks.MAGMA_BLOCK, "Bloque de magma", "magma"),
		new Entry(Blocks.BONE_BLOCK, "Bloque de hueso", "hueso"),
		new Entry(Blocks.NOTE_BLOCK, "Bloque musical", "bloque de notas"),
		new Entry(Blocks.JUKEBOX, "Tocadiscos", "rocola", "jukebox"),
		new Entry(Blocks.TARGET, "Diana", "objetivo", "blanco"),
		new Entry(Blocks.MYCELIUM, "Micelio"),
		new Entry(Blocks.PODZOL, "Podzol"),
		new Entry(Blocks.QUARTZ_BLOCK, "Bloque de cuarzo", "cuarzo"),
		new Entry(Blocks.PURPUR_BLOCK, "Bloque de púrpur", "purpur"),
		new Entry(Blocks.AMETHYST_BLOCK, "Bloque de amatista", "amatista"),
		new Entry(Blocks.COPPER_BLOCK.weathering().unaffected(), "Bloque de cobre", "cobre"),
		new Entry(Blocks.DEEPSLATE, "Pizarra profunda", "deepslate"),
		new Entry(Blocks.TUFF, "Toba", "tuff"),
		new Entry(Blocks.CALCITE, "Calcita"),
		new Entry(Blocks.MOSS_BLOCK, "Bloque de musgo", "musgo"),
		new Entry(Blocks.MUD, "Barro", "lodo"),
		new Entry(Blocks.SCULK, "Sculk"),
		new Entry(Blocks.CHERRY_PLANKS, "Tablones de cerezo", "madera de cerezo"),
		new Entry(Blocks.CRYING_OBSIDIAN, "Obsidiana llorosa", "obsidiana llorona"),
		new Entry(Blocks.ANCIENT_DEBRIS, "Escombros ancestrales", "ancient debris", "netherite"),
		new Entry(Blocks.WOOL.pick(net.minecraft.world.item.DyeColor.WHITE), "Lana blanca", "lana"),
		new Entry(Blocks.WOOL.pick(net.minecraft.world.item.DyeColor.RED), "Lana roja"),
		new Entry(Blocks.BEDROCK, "Piedra base", "bedrock", "lecho de roca"),
		new Entry(Blocks.REDSTONE_LAMP, "Lámpara de redstone"),
		new Entry(Blocks.OBSERVER, "Observador"),
		new Entry(Blocks.DISPENSER, "Dispensador"),
		new Entry(Blocks.BARREL, "Barril"),
		new Entry(Blocks.SMOKER, "Ahumador"),
		new Entry(Blocks.BLAST_FURNACE, "Alto horno"),
		new Entry(Blocks.SHROOMLIGHT, "Luz de hongo", "shroomlight", "hongo luminoso", "luz fungica"),
		new Entry(Blocks.NETHER_WART_BLOCK, "Bloque de verruga del Nether", "verruga del nether"),
		new Entry(Blocks.DRIED_KELP_BLOCK, "Bloque de algas secas", "algas secas", "kelp"),
		new Entry(Blocks.CACTUS, "Cactus"),
		new Entry(Blocks.BEE_NEST, "Nido de abejas", "colmena"),
		new Entry(Blocks.SMOOTH_STONE, "Piedra lisa"),
		new Entry(Blocks.SANDSTONE, "Arenisca"),
		new Entry(Blocks.TERRACOTTA, "Terracota", "arcilla cocida"),
		new Entry(Blocks.GLASS, "Vidrio", "cristal"));

	private final List<Entry> pool = new ArrayList<>(BLOCKS);

	public GuessBlockGame(GameManager gm, ServerLevel level, BlockPos origin, List<UUID> players, int param) {
		super(gm, level, origin, players, param, 10, 30);
		Collections.shuffle(pool, new java.util.Random(random.nextLong()));
	}

	@Override
	public String displayName() {
		return "Adivina el Bloque";
	}

	@Override
	public String howToPlay() {
		return "Un bloque gigante aparece muy de cerca y se va alejando. Escribe en el chat qué bloque es. "
			+ "Primero: 3 puntos, segundo: 2, el resto: 1.";
	}

	@Override
	protected Question nextQuestion() {
		if (pool.isEmpty()) {
			return null;
		}
		return new BlockQuestion(pool.remove(0));
	}

	private class BlockQuestion implements Question {
		private final Entry entry;
		private Display.BlockDisplay display;
		private final float yaw = random.nextFloat() * 360F;

		BlockQuestion(Entry entry) {
			this.entry = entry;
		}

		@Override
		public String answer() {
			return entry.name();
		}

		@Override
		public List<String> accepted() {
			List<String> list = new ArrayList<>(Arrays.asList(entry.aliases()));
			list.add(entry.name());
			list.add(BuiltInRegistries.BLOCK.getKey(entry.block()).getPath().replace('_', ' '));
			return list;
		}

		@Override
		public void show() {
			display = EntityTypes.BLOCK_DISPLAY.create(level, EntitySpawnReason.COMMAND);
			if (display == null) {
				return;
			}
			display.snapTo(stage.x, stage.y, stage.z);
			display.setBlockState(entry.block().defaultBlockState());
			display.setViewRange(4F);
			display.setTransformation(transform(30F, 0F));
			level.addFreshEntity(display);
		}

		private Transformation transform(float scale, float angleDeg) {
			Quaternionf rot = new Quaternionf().rotateY((float) Math.toRadians(angleDeg)).rotateX((float) Math.toRadians(angleDeg * 0.35F));
			Vector3f offset = rot.transform(new Vector3f(scale / 2F, scale / 2F, scale / 2F)).negate();
			return new Transformation(offset, rot, new Vector3f(scale, scale, scale), null);
		}

		@Override
		public void update(int elapsed, int total) {
			if (display == null || elapsed % 20 != 0) {
				return;
			}
			float t = Math.min(1F, (elapsed + 20F) / (total * 0.8F));
			float eased = 1F - (1F - t) * (1F - t);
			float scale = 30F - eased * 25F;
			float angle = t < 0.4F ? 0F : (t - 0.4F) / 0.6F * (yaw % 90F + 25F);
			display.setTransformationInterpolationDelay(0);
			display.setTransformationInterpolationDuration(20);
			display.setTransformation(transform(scale, angle));
		}

		@Override
		public void hide() {
			if (display != null) {
				display.discard();
				display = null;
			}
		}

		@Override
		public Component hint(int elapsed, int total) {
			return Component.literal(letterHint(entry.name(), elapsed, total)).withStyle(ChatFormatting.WHITE)
				.append(Component.literal("   (" + entry.name().replace(" ", "").length() + " letras)").withStyle(ChatFormatting.GRAY));
		}
	}
}
