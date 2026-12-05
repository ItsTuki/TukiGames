package cl.itstuki.tukigames.registry;

import cl.itstuki.tukigames.TukiGames;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModTab {
	public static final CreativeModeTab TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TukiGames.id("main"),
		FabricCreativeModeTab.builder()
			.title(Component.translatable("itemGroup.tukigames.main"))
			.icon(() -> new ItemStack(ModItems.BONK_HAMMER))
			.displayItems((params, output) -> {
				output.accept(ModItems.KNOCKBACK_STICK);
				output.accept(ModItems.BONK_HAMMER);
				output.accept(ModItems.SWAP_WAND);
				output.accept(ModItems.FAKE_TOTEM);
				output.accept(ModItems.MURDER_KNIFE);
				output.accept(ModItems.REVOLVER);
				output.accept(ModItems.DISGUISE_WAND);
				output.accept(ModItems.TUKI_COIN);
				for (var vote : ModItems.VOTES) {
					output.accept(vote);
				}
				output.accept(ModItems.WATCHER_SPAWN_EGG);
				output.accept(ModItems.GLITCH_DOUBLE_SPAWN_EGG);
				output.accept(ModItems.SCREAMING_CHICKEN_SPAWN_EGG);
				output.accept(ModBlocks.FRAGILE_BLOCK);
				output.accept(ModBlocks.CHECKPOINT_BLOCK);
				output.accept(ModBlocks.FINISH_BLOCK);
				output.accept(ModBlocks.ARENA_BLOCK);
			})
			.build());

	public static void init() {
	}

	private ModTab() {
	}
}
