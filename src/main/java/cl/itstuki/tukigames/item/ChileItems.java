package cl.itstuki.tukigames.item;

import cl.itstuki.tukigames.registry.ModSounds;
import cl.itstuki.tukigames.util.Fx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Cosas chilenas: comida típica, volantín y trompo. */
public final class ChileItems {

	public static FoodProperties food(int nutrition, float saturation) {
		return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
	}

	/** Comida chilena: al terminar de comerla aplica un efecto y muestra un mensaje. */
	public static class ChileanFood extends TooltipItem {
		public enum Kind { COMPLETO, EMPANADA, SOPAIPILLA, MOTE }

		private final Kind kind;

		public ChileanFood(Properties properties, Kind kind, String descKey) {
			super(properties, descKey);
			this.kind = kind;
		}

		@Override
		public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
			ItemStack result = super.finishUsingItem(stack, level, entity);
			if (level instanceof ServerLevel sl) {
				String msg;
				switch (kind) {
					case COMPLETO -> {
						entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 20 * 30, 0));
						msg = "🌭 ¡Completo italiano! Palta, tomate y harta mayo.";
					}
					case EMPANADA -> {
						entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 6, 0));
						boolean olive = entity.getRandom().nextInt(5) == 0;
						msg = olive ? "🥟 ¡Venía la aceituna con cuesco! Cuidado con los dientes." : "🥟 Empanada de pino recién salida del horno... ¡quema!";
						Fx.particles(sl, ParticleTypes.SMOKE, entity.getEyePosition(), 6, 0.1, 0.02);
					}
					case SOPAIPILLA -> {
						entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 20 * 15, 0));
						msg = "🟠 Sopaipilla con pebre. Día de lluvia perfecto.";
					}
					default -> {
						entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 45, 0));
						msg = "🍑 Mote con huesillo bien heladito. ¡Qué refrescante!";
					}
				}
				if (entity instanceof ServerPlayer sp) {
					Fx.actionbar(sp, Fx.text(msg, ChatFormatting.GOLD));
				}
			}
			return result;
		}
	}

	/** Trompo: mantenlo presionado para hacerlo bailar. */
	public static class Trompo extends AsmrItems.HoldItem {
		public Trompo(Properties properties) {
			super(properties, "item.tukigames.trompo.desc");
		}

		@Override
		protected void holdTick(ServerLevel level, LivingEntity user, int held) {
			if (held % 6 == 0) {
				Fx.worldSound(level, user.position(), ModSounds.SPINNER, 0.4F, 0.55F + Math.min(0.5F, held / 300F));
				Vec3 p = user.position().add(user.getLookAngle().multiply(1, 0, 1).normalize().scale(1.2));
				double a = held * 0.7;
				level.sendParticles(ParticleTypes.CRIT, p.x + Math.cos(a) * 0.3, p.y + 0.1, p.z + Math.sin(a) * 0.3, 1, 0, 0, 0, 0);
			}
			if (held == 120 && user instanceof ServerPlayer sp) {
				Fx.actionbar(sp, Fx.text("🌀 ¡El trompo está bailando de lujo!", ChatFormatting.YELLOW, ChatFormatting.BOLD));
			}
		}
	}

	/** Volantín: con clic sostenido planeas en la dirección que miras. */
	public static class Volantin extends AsmrItems.HoldItem {
		public Volantin(Properties properties) {
			super(properties, "item.tukigames.volantin.desc");
		}

		@Override
		protected void holdTick(ServerLevel level, LivingEntity user, int held) {
			user.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 15, 0, false, false));
			if (!user.onGround() && held % 4 == 0) {
				Vec3 look = user.getLookAngle().multiply(1, 0, 1).normalize();
				Fx.launch(user, new Vec3(look.x * 0.55, -0.04, look.z * 0.55));
				user.resetFallDistance();
			}
			if (held % 5 == 0) {
				Fx.particles(level, ParticleTypes.CLOUD, user.position().add(0, 2.6, 0), 1, 0.2, 0.01);
			}
			if (held % 30 == 0) {
				Fx.worldSound(level, user.position(), net.minecraft.sounds.SoundEvents.ELYTRA_FLYING, 0.25F, 1.4F);
			}
		}
	}

	private ChileItems() {
	}
}
