package cl.itstuki.tukigames.entity;

import cl.itstuki.tukigames.util.Fx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Sapito Sandiatti: sapo de sandía con sombrero de copa que baila cuando te acercas. */
public class SapitoSandiattiEntity extends BrainrotMob {
	private static final EntityDataAccessor<Boolean> DANCING = SynchedEntityData.defineId(SapitoSandiattiEntity.class, EntityDataSerializers.BOOLEAN);
	private static final float[] MELODY = {0.75F, 0.94F, 1.12F, 0.94F, 1.26F, 1.12F, 0.94F, 0.84F};
	private int note;
	private int giftCooldown;

	public SapitoSandiattiEntity(EntityType<? extends SapitoSandiattiEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.25);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DANCING, false);
	}

	public boolean isDancing() {
		return this.entityData.get(DANCING);
	}

	@Override
	protected String shoutName() {
		return "SAPITO SANDIATTI";
	}

	@Override
	protected ChatFormatting shoutColor() {
		return ChatFormatting.GREEN;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (giftCooldown > 0) {
			giftCooldown--;
		}
		Player near = level.getNearestPlayer(this, 8);
		boolean dance = near != null && !near.isSpectator();
		if (dance != isDancing()) {
			this.entityData.set(DANCING, dance);
		}
		if (dance) {
			this.getNavigation().stop();
			this.getLookControl().setLookAt(near, 30F, 30F);
			if (this.tickCount % 6 == 0) {
				float pitch = MELODY[note++ % MELODY.length];
				Fx.worldSound(level, this.position(), SoundEvents.NOTE_BLOCK_BIT.value(), 0.7F, pitch);
				level.sendParticles(ParticleTypes.NOTE, this.getX(), this.getY() + 1.0, this.getZ(), 1, 0, 0, 0, (pitch - 0.5) / 1.5);
			}
			if (this.tickCount % 24 == 0 && this.onGround()) {
				this.setDeltaMovement(this.getDeltaMovement().add(0, 0.38, 0));
			}
		}
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (this.level() instanceof ServerLevel sl && giftCooldown == 0) {
			giftCooldown = 600;
			this.spawnAtLocation(sl, new ItemStack(Items.MELON_SLICE, 1 + random.nextInt(3)));
			shout(sl);
			Fx.particles(sl, ParticleTypes.HEART, this.position().add(0, 0.8, 0), 4, 0.3, 0.05);
		}
		return InteractionResult.SUCCESS;
	}
}
