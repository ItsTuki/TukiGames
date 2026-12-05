package cl.itstuki.tukigames.entity;

import cl.itstuki.tukigames.util.Fx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Mobs cursed: no hacen daño, sólo incomodan. */
public final class CursedMobs {

	static boolean isWatchedBy(Player p, net.minecraft.world.entity.Entity e) {
		Vec3 toMe = e.getEyePosition().subtract(p.getEyePosition()).normalize();
		return p.getLookAngle().dot(toMe) > 0.9 && p.hasLineOfSight(e);
	}

	/** Pollo Estirado: te sigue en silencio y se congela cuando lo miras. */
	public static class StretchedChicken extends PathfinderMob {
		private int nextNoise = 100;

		public StretchedChicken(EntityType<? extends StretchedChicken> type, Level level) {
			super(type, level);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 12.0).add(Attributes.MOVEMENT_SPEED, 0.28)
				.add(Attributes.FOLLOW_RANGE, 32.0);
		}

		@Override
		protected void registerGoals() {
			this.goalSelector.addGoal(0, new FloatGoal(this));
		}

		@Override
		public boolean removeWhenFarAway(double distSqr) {
			return false;
		}

		@Override
		protected void customServerAiStep(ServerLevel level) {
			super.customServerAiStep(level);
			Player p = level.getNearestPlayer(this, 24);
			if (p == null || p.isSpectator()) {
				return;
			}
			this.getLookControl().setLookAt(p, 90F, 90F);
			if (isWatchedBy(p, this)) {
				this.getNavigation().stop();
				this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
			} else if (this.distanceTo(p) > 2.5F) {
				this.getNavigation().moveTo(p, 1.0);
			} else {
				this.getNavigation().stop();
			}
			if (--nextNoise <= 0) {
				nextNoise = 120 + random.nextInt(200);
				Fx.worldSound(level, this.position(), cl.itstuki.tukigames.registry.ModSounds.CHICKEN_SCREAM, 0.6F, 0.4F);
			}
		}
	}

	/** Cubo Sonriente: rebota hacia ti, se ríe y te oscurece la vista. */
	public static class GrinCube extends PathfinderMob {
		private int hopCooldown = 20;
		private int laughCooldown;

		public GrinCube(EntityType<? extends GrinCube> type, Level level) {
			super(type, level);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.MOVEMENT_SPEED, 0.25);
		}

		@Override
		protected void registerGoals() {
			this.goalSelector.addGoal(0, new FloatGoal(this));
		}

		@Override
		public boolean removeWhenFarAway(double distSqr) {
			return false;
		}

		@Override
		protected void customServerAiStep(ServerLevel level) {
			super.customServerAiStep(level);
			if (laughCooldown > 0) {
				laughCooldown--;
			}
			Player p = level.getNearestPlayer(this, 16);
			if (p == null || p.isSpectator()) {
				return;
			}
			this.getLookControl().setLookAt(p, 30F, 30F);
			float yaw = (float) Math.toDegrees(Math.atan2(-(p.getX() - getX()), p.getZ() - getZ()));
			this.setYRot(yaw);
			this.setYBodyRot(yaw);
			if (--hopCooldown <= 0 && this.onGround() && this.distanceTo(p) > 1.8F) {
				hopCooldown = 25 + random.nextInt(20);
				Vec3 dir = p.position().subtract(this.position()).multiply(1, 0, 1).normalize();
				this.setDeltaMovement(dir.x * 0.35, 0.5, dir.z * 0.35);
				Fx.worldSound(level, this.position(), SoundEvents.SLIME_JUMP, 0.8F, 0.6F);
			}
			if (laughCooldown == 0 && this.distanceTo(p) < 2.5F) {
				laughCooldown = 140;
				p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0));
				Fx.worldSound(level, this.position(), SoundEvents.WITCH_CELEBRATE, 1.2F, 0.55F);
				Fx.particles(level, ParticleTypes.SMOKE, this.position().add(0, 0.6, 0), 12, 0.3, 0.02);
				if (p instanceof ServerPlayer sp) {
					Fx.actionbar(sp, Fx.text("je... je... je...", ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
				}
			}
		}
	}

	private CursedMobs() {
	}
}
