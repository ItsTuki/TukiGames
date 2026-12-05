package cl.itstuki.tukigames.entity;

import cl.itstuki.tukigames.registry.ModSounds;
import cl.itstuki.tukigames.util.Fx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * El Vigía: una figura alta y oscura de ojos celestes. Te observa desde lejos, susurra cosas
 * y desaparece en cuanto lo miras directo. No ataca... sólo mira.
 */
public class WatcherEntity extends PathfinderMob {
	private static final String[] WHISPERS = {
		"...te estoy mirando...", "...no voltees...", "...¿escuchaste eso?...", "...sigo aquí...",
		"...detrás de ti...", "...no estás solo...", "...este mundo no es tuyo...", "...ya casi..."
	};
	private int stareTicks;
	private int nextEvent = 200;

	public WatcherEntity(EntityType<? extends WatcherEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, 40.0)
			.add(Attributes.MOVEMENT_SPEED, 0.2)
			.add(Attributes.FOLLOW_RANGE, 80.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 80F, 1F));
		this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
	}

	@Override
	public boolean removeWhenFarAway(double distSqr) {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		Player nearest = level.getNearestPlayer(this, 80);
		if (nearest == null || nearest.isSpectator()) {
			return;
		}
		this.getLookControl().setLookAt(nearest, 30F, 30F);

		// ¿El jugador me está mirando directo?
		Vec3 toMe = this.getEyePosition().subtract(nearest.getEyePosition()).normalize();
		double dot = nearest.getLookAngle().dot(toMe);
		if (dot > 0.985 && nearest.hasLineOfSight(this)) {
			stareTicks++;
			if (stareTicks == 1 && nearest instanceof ServerPlayer sp) {
				Fx.sound(sp, ModSounds.WATCHER_AMBIENT, 0.6F, 0.6F);
			}
			if (stareTicks >= 14) {
				vanish(level, nearest);
			}
		} else {
			stareTicks = Math.max(0, stareTicks - 1);
		}

		if (this.distanceTo(nearest) < 5 && dot < 0.5) {
			relocate(level, nearest);
		}

		if (--nextEvent <= 0) {
			nextEvent = 300 + random.nextInt(600);
			if (nearest instanceof ServerPlayer sp) {
				int roll = random.nextInt(3);
				if (roll == 0) {
					Fx.actionbar(sp, Component.literal(WHISPERS[random.nextInt(WHISPERS.length)]).withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
					Fx.sound(sp, ModSounds.WATCHER_AMBIENT, 0.8F, 0.8F + random.nextFloat() * 0.3F);
				} else if (roll == 1) {
					// Deja una antorcha de almas cerca del jugador.
					BlockPos base = nearest.blockPosition().offset(random.nextInt(9) - 4, 0, random.nextInt(9) - 4);
					for (int dy = 2; dy >= -2; dy--) {
						BlockPos p = base.offset(0, dy, 0);
						if (level.getBlockState(p).isAir() && level.getBlockState(p.below()).isSolidRender()) {
							level.setBlockAndUpdate(p, Blocks.SOUL_TORCH.defaultBlockState());
							break;
						}
					}
				} else {
					Fx.sound(sp, ModSounds.WATCHER_AMBIENT, 1F, 0.5F);
					relocate(level, nearest);
				}
			}
		}
	}

	private void vanish(ServerLevel level, Player looker) {
		stareTicks = 0;
		Fx.particles(level, ParticleTypes.LARGE_SMOKE, this.position().add(0, 1.2, 0), 40, 0.3, 0.02);
		Fx.particles(level, ParticleTypes.SOUL, this.position().add(0, 1.6, 0), 10, 0.3, 0.02);
		Fx.worldSound(level, this.position(), ModSounds.WATCHER_VANISH, 1F, 1F);
		if (random.nextInt(4) == 0) {
			this.discard();
		} else {
			relocate(level, looker);
		}
	}

	/** Aparece en otro lugar, lejos y fuera de la vista del jugador. */
	private void relocate(ServerLevel level, Player target) {
		for (int tries = 0; tries < 12; tries++) {
			double yaw = Math.toRadians(target.getYRot() + 180 + (random.nextDouble() - 0.5) * 140);
			double dist = 18 + random.nextDouble() * 14;
			int x = (int) Math.floor(target.getX() - Math.sin(yaw) * dist);
			int z = (int) Math.floor(target.getZ() + Math.cos(yaw) * dist);
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
			if (Math.abs(y - target.getY()) < 20 && level.getBlockState(new BlockPos(x, y - 1, z)).isSolidRender()) {
				this.teleportTo(x + 0.5, y, z + 0.5);
				return;
			}
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		// /kill y el vacío siempre funcionan.
		if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return super.hurtServer(level, source, damage);
		}
		if (source.getEntity() instanceof Player p && p.getAbilities().instabuild) {
			return super.hurtServer(level, source, 1000F);
		}
		if (source.getEntity() instanceof Player p) {
			vanish(level, p);
			return false;
		}
		return false;
	}
}
