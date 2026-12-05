package cl.itstuki.tukigames.item;

import cl.itstuki.tukigames.util.Fx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Palo Empujador: cada golpe manda a volar al objetivo. El empuje se aplica desde ItemHooks. */
public class KnockbackStickItem extends TooltipItem {
	public KnockbackStickItem(Properties properties) {
		super(properties, "item.tukigames.knockback_stick.desc");
	}

	public static void push(Entity attacker, LivingEntity target, double strength) {
		Vec3 dir = target.position().subtract(attacker.position());
		dir = new Vec3(dir.x, 0, dir.z);
		if (dir.lengthSqr() < 1.0E-4) {
			dir = attacker.getLookAngle();
		}
		dir = dir.normalize();
		Fx.launch(target, new Vec3(dir.x * strength, 0.42 + strength * 0.12, dir.z * strength));
		if (target.level() instanceof ServerLevel sl) {
			Fx.particles(sl, ParticleTypes.CLOUD, target.position().add(0, 1, 0), 8, 0.3, 0.05);
			Fx.worldSound(sl, target.position(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1F, 0.9F + sl.getRandom().nextFloat() * 0.3F);
		}
	}
}
