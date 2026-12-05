package cl.itstuki.tukigames.entity;

import cl.itstuki.tukigames.registry.ModSounds;
import cl.itstuki.tukigames.util.Fx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Pingüinini Tostadorini: pingüino con cuerpo de tostadora que grita su nombre y te dispara pan tostado. */
public class PinguininiEntity extends BrainrotMob {
	public PinguininiEntity(EntityType<? extends PinguininiEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.22);
	}

	@Override
	protected String shoutName() {
		return "PINGÜININI TOSTADORINI";
	}

	@Override
	protected ChatFormatting shoutColor() {
		return ChatFormatting.GOLD;
	}

	@Override
	protected void onShout(ServerLevel level, Player near) {
		// ¡Pop! Sale una tostada volando hacia el jugador.
		Vec3 from = this.position().add(0, this.getBbHeight() * 0.9, 0);
		Vec3 dir = near.getEyePosition().subtract(from).normalize();
		ItemEntity toast = new ItemEntity(level, from.x, from.y, from.z, new ItemStack(Items.BREAD));
		toast.setDeltaMovement(dir.x * 0.45, 0.45, dir.z * 0.45);
		toast.setPickUpDelay(10);
		level.addFreshEntity(toast);
		Fx.worldSound(level, from, ModSounds.TOAST_POP, 1F, 1F);
		Fx.particles(level, ParticleTypes.SMOKE, from, 8, 0.15, 0.02);
		if (this.onGround()) {
			this.setDeltaMovement(this.getDeltaMovement().add(0, 0.35, 0));
		}
	}
}
