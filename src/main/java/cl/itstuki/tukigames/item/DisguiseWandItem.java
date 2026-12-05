package cl.itstuki.tukigames.item;

import cl.itstuki.tukigames.game.GameManager;
import cl.itstuki.tukigames.game.games.PropHuntGame;
import cl.itstuki.tukigames.util.Fx;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

/** Varita de Disfraz: en el Escondite, haz clic derecho en un bloque para convertirte en él. */
public class DisguiseWandItem extends TooltipItem {
	public DisguiseWandItem(Properties properties) {
		super(properties, "item.tukigames.disguise_wand.desc");
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		if (!(ctx.getLevel() instanceof ServerLevel sl) || !(ctx.getPlayer() instanceof ServerPlayer sp)) {
			return InteractionResult.SUCCESS;
		}
		BlockState state = sl.getBlockState(ctx.getClickedPos());
		GameManager gm = GameManager.get(sl.getServer());
		if (gm.runningGame() instanceof PropHuntGame hunt && hunt.isParticipant(sp)) {
			hunt.disguise(sp, state);
		} else {
			Fx.msg(sp, "Esta varita sólo funciona en el Escondite (/tg iniciar escondite).", ChatFormatting.GRAY);
		}
		return InteractionResult.SUCCESS_SERVER;
	}
}
