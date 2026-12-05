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
				output.accept(ModItems.GAME_REMOTE);
				output.accept(ModItems.KNOCKBACK_STICK);
				output.accept(ModItems.BONK_HAMMER);
				output.accept(ModItems.SWAP_WAND);
				output.accept(ModItems.FAKE_TOTEM);
				output.accept(ModItems.MURDER_KNIFE);
				output.accept(ModItems.REVOLVER);
				output.accept(ModItems.DISGUISE_WAND);
				output.accept(ModItems.TUKI_COIN);
				output.accept(ModItems.FIDGET_SPINNER);
				output.accept(ModItems.ASMR_KEYBOARD);
				output.accept(ModItems.SLIME_TOY);
				output.accept(ModItems.POP_IT);
				output.accept(ModItems.BUBBLE_WRAP);
				output.accept(ModItems.CURSED_COOKIE);
				output.accept(ModItems.CURSED_MIRROR);
				output.accept(ModItems.COMPLETO);
				output.accept(ModItems.EMPANADA);
				output.accept(ModItems.SOPAIPILLA);
				output.accept(ModItems.MOTE_CON_HUESILLO);
				output.accept(ModItems.VOLANTIN);
				output.accept(ModItems.TROMPO);
				output.accept(ModItems.CHUPALLA);
				output.accept(ModItems.HUASO_MANTA);
				output.accept(ModItems.HUASO_PANTALON);
				output.accept(ModItems.HUASO_BOTAS);
				output.accept(ModItems.HUASA_VESTIDO);
				output.accept(ModItems.HUASA_FALDA);
				output.accept(ModItems.HUASA_ZAPATOS);
				output.accept(ModItems.PANUELO);
				for (var vote : ModItems.VOTES) {
					output.accept(vote);
				}
				output.accept(ModItems.WATCHER_SPAWN_EGG);
				output.accept(ModItems.GLITCH_DOUBLE_SPAWN_EGG);
				output.accept(ModItems.SCREAMING_CHICKEN_SPAWN_EGG);
				output.accept(ModItems.PINGUININI_SPAWN_EGG);
				output.accept(ModItems.SAPITO_SANDIATTI_SPAWN_EGG);
				output.accept(ModItems.STRETCHED_CHICKEN_SPAWN_EGG);
				output.accept(ModItems.GRIN_CUBE_SPAWN_EGG);
				output.accept(ModItems.QUILTRO_SPAWN_EGG);
				output.accept(ModItems.PUDU_SPAWN_EGG);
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
