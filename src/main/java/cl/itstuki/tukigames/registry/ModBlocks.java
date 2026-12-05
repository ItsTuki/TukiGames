package cl.itstuki.tukigames.registry;

import cl.itstuki.tukigames.TukiGames;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
	/** Suelo de TNT Run: desaparece cuando lo pisas. */
	public static final Block FRAGILE_BLOCK = register("fragile_block",
		Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.3F).sound(SoundType.GLASS));
	/** Punto de control del parkour. */
	public static final Block CHECKPOINT_BLOCK = register("checkpoint_block",
		Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(1.5F).lightLevel(s -> 10));
	/** Meta del parkour. */
	public static final Block FINISH_BLOCK = register("finish_block",
		Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.5F).lightLevel(s -> 15));
	/** Piso de las arenas (sumo, parcelas, plataformas). */
	public static final Block ARENA_BLOCK = register("arena_block",
		Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1.5F));

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, TukiGames.id(name));
		Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(props.setId(key)));
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, TukiGames.id(name));
		Registry.register(BuiltInRegistries.ITEM, itemKey,
			new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
		return block;
	}

	public static void init() {
	}

	private ModBlocks() {
	}
}
