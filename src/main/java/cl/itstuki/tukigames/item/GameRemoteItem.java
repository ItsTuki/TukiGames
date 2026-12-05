package cl.itstuki.tukigames.item;

import cl.itstuki.tukigames.TukiGamesHooks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Control TukiGames: clic derecho abre el menú de minijuegos (igual que la tecla G). */
public class GameRemoteItem extends TooltipItem {
	public GameRemoteItem(Properties properties) {
		super(properties, "item.tukigames.game_remote.desc");
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level.isClientSide()) {
			TukiGamesHooks.openMenu.run();
		}
		return InteractionResult.SUCCESS;
	}
}
