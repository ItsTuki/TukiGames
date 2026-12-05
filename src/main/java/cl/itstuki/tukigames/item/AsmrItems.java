package cl.itstuki.tukigames.item;

import cl.itstuki.tukigames.registry.ModSounds;
import cl.itstuki.tukigames.util.Fx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Objetos meme / ASMR: no sirven para nada útil, pero suenan increíble. */
public final class AsmrItems {
	private static Vec3 handPos(LivingEntity e) {
		return e.getEyePosition().add(e.getLookAngle().scale(0.6)).add(0, -0.35, 0);
	}

	/** Base para ítems que se mantienen presionados (clic derecho sostenido). */
	public abstract static class HoldItem extends TooltipItem {
		protected HoldItem(Properties properties, String descKey) {
			super(properties, descKey);
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			player.startUsingItem(hand);
			return InteractionResult.CONSUME;
		}

		@Override
		public int getUseDuration(ItemStack stack, LivingEntity user) {
			return 72000;
		}

		@Override
		public ItemUseAnimation getUseAnimation(ItemStack stack) {
			return ItemUseAnimation.NONE;
		}

		@Override
		public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
			if (level instanceof ServerLevel sl) {
				holdTick(sl, user, getUseDuration(stack, user) - remaining);
			}
		}

		protected abstract void holdTick(ServerLevel level, LivingEntity user, int held);
	}

	/** Fidget Spinner: mantenlo presionado y gira cada vez más rápido. */
	public static class FidgetSpinner extends HoldItem {
		public FidgetSpinner(Properties properties) {
			super(properties, "item.tukigames.fidget_spinner.desc");
		}

		@Override
		protected void holdTick(ServerLevel level, LivingEntity user, int held) {
			int period = Math.max(2, 8 - held / 30);
			if (held % period == 0) {
				float pitch = Math.min(2F, 0.7F + held / 120F);
				Fx.worldSound(level, user.position(), ModSounds.SPINNER, 0.5F, pitch);
				Vec3 p = handPos(user);
				double a = held * 0.9;
				level.sendParticles(ParticleTypes.CRIT, p.x + Math.cos(a) * 0.25, p.y, p.z + Math.sin(a) * 0.25, 1, 0, 0, 0, 0);
			}
			if (held == 200 && user instanceof ServerPlayer sp) {
				Fx.actionbar(sp, Fx.text("🌀 ¡SPINNER LEGENDARIO! Velocidad desbloqueada", ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
				sp.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 1));
				Fx.particles(level, ParticleTypes.END_ROD, user.position().add(0, 1, 0), 30, 0.5, 0.1);
			}
		}
	}

	/** Teclado ASMR: mantenlo presionado para teclear sin parar. */
	public static class AsmrKeyboard extends HoldItem {
		public AsmrKeyboard(Properties properties) {
			super(properties, "item.tukigames.asmr_keyboard.desc");
		}

		@Override
		protected void holdTick(ServerLevel level, LivingEntity user, int held) {
			if (held % 2 == 0 || user.getRandom().nextInt(3) == 0) {
				Fx.worldSound(level, user.position(), ModSounds.KEY_CLICK, 0.6F, 0.8F + user.getRandom().nextFloat() * 0.5F);
			}
			if (held % 40 == 39 && user instanceof ServerPlayer sp) {
				String[] words = {"asdfghjkl", "gg ez", "clack clack", "lol", "uwu", "¡TECLAS!", "qwerty", "brrr"};
				Fx.actionbar(sp, Fx.text("⌨ " + words[user.getRandom().nextInt(words.length)], ChatFormatting.AQUA));
			}
		}
	}

	/** Ítem de un clic con sonido y partículas. */
	public static class ClickItem extends TooltipItem {
		private final SoundEvent sound;
		private final float minPitch;
		private final float pitchRange;
		private final int cooldown;
		private final boolean slime;

		public ClickItem(Properties properties, String descKey, SoundEvent sound, float minPitch, float pitchRange, int cooldown, boolean slime) {
			super(properties, descKey);
			this.sound = sound;
			this.minPitch = minPitch;
			this.pitchRange = pitchRange;
			this.cooldown = cooldown;
			this.slime = slime;
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			ItemStack stack = player.getItemInHand(hand);
			if (level instanceof ServerLevel sl) {
				Fx.worldSound(sl, player.position(), sound, 0.8F, minPitch + player.getRandom().nextFloat() * pitchRange);
				Vec3 p = handPos(player);
				if (slime) {
					Fx.particles(sl, ParticleTypes.ITEM_SLIME, p, 10, 0.15, 0.05);
				} else {
					Fx.particles(sl, ParticleTypes.POOF, p, 2, 0.05, 0.01);
				}
				if (stack.isDamageableItem()) {
					stack.hurtAndBreak(1, player, hand);
					if (stack.isEmpty() && player instanceof ServerPlayer sp) {
						Fx.actionbar(sp, Fx.text("¡Reventaste todas las burbujas! 😌", ChatFormatting.GREEN));
					}
				}
				player.getCooldowns().addCooldown(stack, cooldown);
			}
			return InteractionResult.SUCCESS;
		}
	}

	private AsmrItems() {
	}
}
