package cl.itstuki.tukigames.item;

import cl.itstuki.tukigames.util.Fx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Tótem Trucho: hace toda la animación de "me salvé de morir"... sin hacer absolutamente nada.
 * Perfecto para trollear en los videos.
 */
public class FakeTotemItem extends TooltipItem {
	public FakeTotemItem(Properties properties) {
		super(properties, "item.tukigames.fake_totem.desc");
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level instanceof ServerLevel sl) {
			sl.broadcastEntityEvent(player, EntityEvent.PROTECTED_FROM_DEATH);
			Fx.particles(sl, ParticleTypes.TOTEM_OF_UNDYING, player.position().add(0, 1, 0), 60, 0.5, 0.6);
			Fx.worldSound(sl, player.position(), SoundEvents.VILLAGER_NO, 1F, 0.7F);
			if (!player.getAbilities().instabuild) {
				stack.shrink(1);
			}
			player.getCooldowns().addCooldown(stack, 40);
		}
		return InteractionResult.SUCCESS;
	}
}
