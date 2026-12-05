package cl.itstuki.tukigames.item;

import cl.itstuki.tukigames.game.GameManager;
import cl.itstuki.tukigames.registry.ModItems;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Efectos de los ítems al golpear (funcionan aunque el minijuego anule el daño). */
public final class ItemHooks {
	public static void init() {
		AttackEntityCallback.EVENT.register((player, level, hand, target, hit) -> {
			if (!(player instanceof ServerPlayer sp) || !(target instanceof LivingEntity living) || player.isSpectator()) {
				return InteractionResult.PASS;
			}
			GameManager gm = GameManager.get(sp.level().getServer());
			if (gm.isInGame(sp) && gm.runningGame() == null) {
				return InteractionResult.PASS;
			}
			ItemStack stack = sp.getMainHandItem();
			if (stack.is(ModItems.KNOCKBACK_STICK)) {
				float charge = sp.getAttackStrengthScale(0.5F);
				KnockbackStickItem.push(sp, living, 0.6 + 1.6 * charge);
			} else if (stack.is(ModItems.BONK_HAMMER)) {
				BonkHammerItem.bonk(sp, stack, living);
			}
			return InteractionResult.PASS;
		});
	}

	private ItemHooks() {
	}
}
