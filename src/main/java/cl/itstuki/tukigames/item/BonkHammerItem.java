package cl.itstuki.tukigames.item;

import cl.itstuki.tukigames.registry.ModSounds;
import cl.itstuki.tukigames.util.Fx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Martillo Bonk: lanza al objetivo hacia el cielo con un "BONK". Recarga de 3 s. */
public class BonkHammerItem extends TooltipItem {
	public BonkHammerItem(Properties properties) {
		super(properties, "item.tukigames.bonk_hammer.desc");
	}

	public static void bonk(Player attacker, ItemStack stack, LivingEntity target) {
		if (attacker.getCooldowns().isOnCooldown(stack)) {
			return;
		}
		attacker.getCooldowns().addCooldown(stack, 60);
		Fx.launch(target, new Vec3(target.getDeltaMovement().x * 0.2, 1.75, target.getDeltaMovement().z * 0.2));
		if (target.level() instanceof ServerLevel sl) {
			Fx.worldSound(sl, target.position(), ModSounds.BONK, 1.6F, 0.9F + sl.getRandom().nextFloat() * 0.2F);
			Fx.particles(sl, ParticleTypes.CRIT, target.position().add(0, target.getBbHeight(), 0), 25, 0.4, 0.3);
			Fx.particles(sl, ParticleTypes.EXPLOSION, target.position().add(0, 0.2, 0), 1, 0, 0);
		}
	}
}
