package cl.itstuki.tukigames;

import cl.itstuki.tukigames.game.GameCommands;
import cl.itstuki.tukigames.game.GameEvents;
import cl.itstuki.tukigames.registry.ModBlocks;
import cl.itstuki.tukigames.registry.ModEntities;
import cl.itstuki.tukigames.registry.ModItems;
import cl.itstuki.tukigames.registry.ModSounds;
import cl.itstuki.tukigames.registry.ModTab;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TukiGames implements ModInitializer {
	public static final String MOD_ID = "tukigames";
	public static final Logger LOGGER = LoggerFactory.getLogger("TukiGames");

	@Override
	public void onInitialize() {
		ModSounds.init();
		ModBlocks.init();
		ModEntities.init();
		ModItems.init();
		ModTab.init();
		cl.itstuki.tukigames.item.ItemHooks.init();
		GameCommands.init();
		GameEvents.init();
		LOGGER.info("TukiGames cargado: 9 minijuegos listos.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
