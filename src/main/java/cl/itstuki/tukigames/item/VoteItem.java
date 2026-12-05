package cl.itstuki.tukigames.item;

import cl.itstuki.tukigames.game.GameManager;
import cl.itstuki.tukigames.game.games.BuildBattleGame;
import cl.itstuki.tukigames.util.Fx;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Ítems de votación del Build Battle (1 = caca, 5 = legendario). */
public class VoteItem extends TooltipItem {
	private final int tier;

	public VoteItem(Properties properties, int tier) {
		super(properties, "item.tukigames.vote.desc");
		this.tier = tier;
	}

	public int tier() {
		return tier;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
			GameManager gm = GameManager.get(sl.getServer());
			if (gm.runningGame() instanceof BuildBattleGame bb && bb.isParticipant(sp)) {
				bb.vote(sp, tier);
			} else {
				Fx.msg(sp, "Estos ítems sirven para votar en el Build Battle.", ChatFormatting.GRAY);
			}
		}
		return InteractionResult.SUCCESS;
	}
}
