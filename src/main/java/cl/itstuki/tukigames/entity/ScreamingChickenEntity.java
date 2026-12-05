package cl.itstuki.tukigames.entity;

import cl.itstuki.tukigames.registry.ModItems;
import cl.itstuki.tukigames.registry.ModSounds;
import cl.itstuki.tukigames.util.Fx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Pollo Dorado Gritón: grita como loco cuando te acercas, huye y, si lo dejas tocarte,
 * te roba lo que tengas en la mano. Para recuperarlo hay que atraparlo.
 */
public class ScreamingChickenEntity extends PathfinderMob {
	private int screamCooldown;
	private int stealCooldown = 60;
	private int nextCoin = 2400;

	public ScreamingChickenEntity(EntityType<? extends ScreamingChickenEntity> type, Level level) {
		super(type, level);
		this.setDropChance(EquipmentSlot.MAINHAND, 0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.32);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 2.2));
		this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 6F, 1.6, 2.0) {
			@Override
			public boolean canUse() {
				return !ScreamingChickenEntity.this.getMainHandItem().isEmpty() && super.canUse();
			}
		});
		this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8F));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		// Cae lento como una gallina.
		Vec3 v = this.getDeltaMovement();
		if (!this.onGround() && v.y < 0.0) {
			this.setDeltaMovement(v.multiply(1.0, 0.6, 1.0));
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (screamCooldown > 0) {
			screamCooldown--;
		}
		if (stealCooldown > 0) {
			stealCooldown--;
		}
		Player near = level.getNearestPlayer(this, 7);
		if (near != null && !near.isSpectator() && screamCooldown == 0) {
			scream(level);
			screamCooldown = 50 + random.nextInt(80);
		}
		if (near instanceof ServerPlayer sp && !sp.getAbilities().instabuild && stealCooldown == 0
			&& this.getMainHandItem().isEmpty() && this.distanceTo(sp) < 1.4 && !sp.getMainHandItem().isEmpty()) {
			ItemStack stolen = sp.getMainHandItem().split(1);
			this.setItemSlot(EquipmentSlot.MAINHAND, stolen);
			sp.inventoryMenu.broadcastChanges();
			stealCooldown = 200;
			scream(level);
			this.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 1));
			Fx.actionbar(sp, Component.literal("🐔 ¡El Pollo Gritón te robó ").withStyle(ChatFormatting.GOLD)
				.append(stolen.getHoverName().copy().withStyle(ChatFormatting.YELLOW))
				.append(Component.literal("! Atrápalo.").withStyle(ChatFormatting.GOLD)));
		}
		if (--nextCoin <= 0) {
			nextCoin = 2400 + random.nextInt(3600);
			this.spawnAtLocation(level, new ItemStack(ModItems.TUKI_COIN));
			Fx.worldSound(level, this.position(), ModSounds.CHICKEN_SCREAM, 0.6F, 1.6F);
		}
	}

	private void scream(ServerLevel level) {
		Fx.worldSound(level, this.position(), ModSounds.CHICKEN_SCREAM, 1.2F, 0.85F + random.nextFloat() * 0.4F);
		Fx.particles(level, ParticleTypes.NOTE, this.position().add(0, 0.9, 0), 3, 0.3, 0.5);
		this.setJumping(true);
		if (this.onGround()) {
			this.setDeltaMovement(this.getDeltaMovement().add(0, 0.42, 0));
		}
	}

	@Override
	public void die(DamageSource source) {
		if (this.level() instanceof ServerLevel sl && !this.getMainHandItem().isEmpty()) {
			this.spawnAtLocation(sl, this.getMainHandItem().copy());
			this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
		}
		super.die(source);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		boolean hurt = super.hurtServer(level, source, damage);
		if (hurt) {
			Fx.worldSound(level, this.position(), ModSounds.CHICKEN_SCREAM, 1.5F, 1.3F + random.nextFloat() * 0.3F);
		}
		return hurt;
	}
}
