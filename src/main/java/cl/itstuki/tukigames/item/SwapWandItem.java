package cl.itstuki.tukigames.item;

import cl.itstuki.tukigames.util.Fx;
import cl.itstuki.tukigames.util.Raycast;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Varita de Intercambio: cambias de lugar con el mob o jugador que estés mirando (hasta 40 bloques). */
public class SwapWandItem extends TooltipItem {
	public SwapWandItem(Properties properties) {
		super(properties, "item.tukigames.swap_wand.desc");
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(level instanceof ServerLevel sl) || !(player instanceof ServerPlayer sp)) {
			return InteractionResult.SUCCESS;
		}
		Raycast.Hit hit = Raycast.look(player, 40);
		LivingEntity target = hit.entity();
		Raycast.trail(sl, ParticleTypes.REVERSE_PORTAL, player.getEyePosition().add(player.getLookAngle()), hit.end(), 0.4);
		if (target == null) {
			Fx.sound(sp, SoundEvents.FIRE_EXTINGUISH, 0.6F, 1.6F);
			return InteractionResult.FAIL;
		}
		Vec3 a = player.position();
		Vec3 b = target.position();
		float aYaw = player.getYRot();
		float bYaw = target.getYRot();
		sp.teleportTo(sl, b.x, b.y, b.z, Set.of(), bYaw, player.getXRot(), true);
		if (target instanceof ServerPlayer tp) {
			tp.teleportTo(sl, a.x, a.y, a.z, Set.of(), aYaw, tp.getXRot(), true);
		} else {
			target.teleportTo(a.x, a.y, a.z);
		}
		player.resetFallDistance();
		target.resetFallDistance();
		Fx.particles(sl, ParticleTypes.PORTAL, a.add(0, 1, 0), 40, 0.4, 0.4);
		Fx.particles(sl, ParticleTypes.PORTAL, b.add(0, 1, 0), 40, 0.4, 0.4);
		Fx.worldSound(sl, a, SoundEvents.ENDERMAN_TELEPORT, 1F, 1.2F);
		Fx.worldSound(sl, b, SoundEvents.ENDERMAN_TELEPORT, 1F, 0.8F);
		player.getCooldowns().addCooldown(stack, 100);
		return InteractionResult.SUCCESS_SERVER;
	}
}
