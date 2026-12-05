package cl.itstuki.tukigames.util;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class Raycast {
	public record Hit(LivingEntity entity, Vec3 end) {
	}

	/** Busca la primera entidad viva que el jugador está mirando, respetando paredes. */
	public static Hit look(Entity shooter, double range) {
		Vec3 from = shooter.getEyePosition();
		Vec3 dir = shooter.getLookAngle();
		Vec3 to = from.add(dir.scale(range));
		HitResult block = shooter.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter));
		if (block.getType() != HitResult.Type.MISS) {
			to = block.getLocation();
		}
		AABB area = shooter.getBoundingBox().expandTowards(to.subtract(from)).inflate(1.0);
		EntityHitResult ehr = ProjectileUtil.getEntityHitResult(shooter, from, to, area,
			e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && e != shooter && e.isPickable(), from.distanceToSqr(to));
		if (ehr != null && ehr.getEntity() instanceof LivingEntity le) {
			return new Hit(le, ehr.getLocation());
		}
		return new Hit(null, to);
	}

	/** Dibuja una línea de partículas (estela de disparo). */
	public static void trail(ServerLevel level, ParticleOptions particle, Vec3 from, Vec3 to, double step) {
		Vec3 delta = to.subtract(from);
		double len = delta.length();
		if (len < 0.01) {
			return;
		}
		Vec3 dir = delta.scale(1.0 / len);
		for (double d = 0; d < len; d += step) {
			Vec3 p = from.add(dir.scale(d));
			level.sendParticles(particle, p.x, p.y, p.z, 1, 0, 0, 0, 0);
		}
	}

	private Raycast() {
	}
}
