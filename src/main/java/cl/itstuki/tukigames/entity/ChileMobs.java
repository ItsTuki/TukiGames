package cl.itstuki.tukigames.entity;

import cl.itstuki.tukigames.registry.ModItems;
import cl.itstuki.tukigames.registry.ModSounds;
import cl.itstuki.tukigames.util.Fx;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Mobs chilenos. */
public final class ChileMobs {

	/** Quiltro: perrito callejero. Dale un completo y será tu amigo para siempre. */
	public static class Quiltro extends PathfinderMob {
		private static final String[] NAMES = {"Cachupín", "Firulais", "Chocolo", "Canela", "Pelusa", "Tobi", "Manchas", "Chascón", "Bigote", "Pulga"};
		private UUID owner;
		private int barkCooldown;

		public Quiltro(EntityType<? extends Quiltro> type, Level level) {
			super(type, level);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.TEMPT_RANGE, 10.0);
		}

		@Override
		protected void registerGoals() {
			this.goalSelector.addGoal(0, new FloatGoal(this));
			this.goalSelector.addGoal(2, new TemptGoal(this, 1.15, s -> s.is(ModItems.COMPLETO), false));
			this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9));
			this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8F));
			this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		}

		@Override
		public boolean removeWhenFarAway(double distSqr) {
			return false;
		}

		@Override
		protected void customServerAiStep(ServerLevel level) {
			super.customServerAiStep(level);
			if (barkCooldown > 0) {
				barkCooldown--;
			}
			Player friend = owner == null ? null : level.getPlayerByUUID(owner);
			if (friend != null && !friend.isSpectator()) {
				double d = this.distanceTo(friend);
				if (d > 24) {
					this.teleportTo(friend.getX(), friend.getY(), friend.getZ());
				} else if (d > 4) {
					this.getNavigation().moveTo(friend, d > 10 ? 1.4 : 1.1);
				}
			}
			// Le ladra a los monstruos que se acercan.
			if (barkCooldown == 0 && !level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(10), m -> m instanceof Enemy).isEmpty()) {
				bark(level);
				barkCooldown = 60;
			}
		}

		private void bark(ServerLevel level) {
			Fx.worldSound(level, this.position(), ModSounds.BARK, 1F, 0.9F + random.nextFloat() * 0.3F);
		}

		@Override
		protected InteractionResult mobInteract(Player player, InteractionHand hand) {
			ItemStack held = player.getItemInHand(hand);
			if (held.is(ModItems.COMPLETO) && this.level() instanceof ServerLevel sl) {
				if (!player.getAbilities().instabuild) {
					held.shrink(1);
				}
				this.heal(8F);
				Fx.particles(sl, ParticleTypes.HEART, this.position().add(0, 0.8, 0), 6, 0.3, 0.05);
				bark(sl);
				if (!player.getUUID().equals(owner)) {
					owner = player.getUUID();
					this.setPersistenceRequired();
					if (!this.hasCustomName()) {
						this.setCustomName(Component.literal(NAMES[random.nextInt(NAMES.length)]));
					}
					if (player instanceof ServerPlayer sp) {
						Fx.actionbar(sp, Component.literal("🐶 ¡" + this.getCustomName().getString() + " ahora es tu amigo! Te seguirá a todas partes.")
							.withStyle(ChatFormatting.GOLD));
					}
				}
				return InteractionResult.SUCCESS;
			}
			return super.mobInteract(player, hand);
		}

		@Override
		protected void addAdditionalSaveData(ValueOutput output) {
			super.addAdditionalSaveData(output);
			if (owner != null) {
				output.store("TukiOwner", UUIDUtil.CODEC, owner);
			}
		}

		@Override
		protected void readAdditionalSaveData(ValueInput input) {
			super.readAdditionalSaveData(input);
			Optional<UUID> o = input.read("TukiOwner", UUIDUtil.CODEC);
			owner = o.orElse(null);
		}
	}

	/** Pudú: el ciervo más chico del mundo. Tímido: arranca si lo persigues. */
	public static class Pudu extends PathfinderMob {
		public Pudu(EntityType<? extends Pudu> type, Level level) {
			super(type, level);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.3);
		}

		@Override
		protected void registerGoals() {
			this.goalSelector.addGoal(0, new FloatGoal(this));
			this.goalSelector.addGoal(1, new PanicGoal(this, 2.0));
			this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 7F, 1.2, 1.7));
			this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
			this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8F));
			this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		}
	}

	private ChileMobs() {
	}
}
