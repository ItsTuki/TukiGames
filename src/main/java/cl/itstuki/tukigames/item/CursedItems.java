package cl.itstuki.tukigames.item;

import cl.itstuki.tukigames.entity.GlitchDoubleEntity;
import cl.itstuki.tukigames.registry.ModEntities;
import cl.itstuki.tukigames.registry.ModSounds;
import cl.itstuki.tukigames.util.Fx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Objetos cursed: inofensivos, pero raros. */
public final class CursedItems {

	/** Galleta Cursed: al comerla te pasa algo random. */
	public static class CursedCookie extends TooltipItem {
		private static final String[] MESSAGES = {
			"Esa galleta tenía un sabor... a lunes.", "Sientes que alguien te mira desde la galleta.",
			"La galleta se comió un poco de ti también.", "¿Por qué la galleta estaba tibia?",
			"Masticaste algo que hizo crunch adentro de tu cabeza."
		};

		public CursedCookie(Properties properties) {
			super(properties, "item.tukigames.cursed_cookie.desc");
		}

		@Override
		public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
			ItemStack result = super.finishUsingItem(stack, level, entity);
			if (level instanceof ServerLevel sl) {
				switch (entity.getRandom().nextInt(5)) {
					case 0 -> entity.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200, 0));
					case 1 -> entity.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 50, 0));
					case 2 -> entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 400, 0));
					case 3 -> {
						entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 3));
						entity.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 200, 2));
					}
					default -> entity.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0));
				}
				Fx.worldSound(sl, entity.position(), ModSounds.GLITCH, 0.8F, 0.5F);
				Fx.particles(sl, ParticleTypes.SQUID_INK, entity.position().add(0, 1, 0), 15, 0.3, 0.02);
				if (entity instanceof ServerPlayer sp) {
					Fx.actionbar(sp, Fx.text(MESSAGES[entity.getRandom().nextInt(MESSAGES.length)], ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
				}
			}
			return result;
		}
	}

	/** Espejo Cursed: tu reflejo se sale del espejo y te sigue un rato. */
	public static class CursedMirror extends TooltipItem {
		public CursedMirror(Properties properties) {
			super(properties, "item.tukigames.cursed_mirror.desc");
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			ItemStack stack = player.getItemInHand(hand);
			if (level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
				GlitchDoubleEntity copy = ModEntities.GLITCH_DOUBLE.create(sl, EntitySpawnReason.TRIGGERED);
				if (copy != null) {
					Vec3 front = player.position().add(player.getLookAngle().multiply(1, 0, 1).normalize().scale(2));
					copy.snapTo(front.x, player.getY(), front.z, player.getYRot() + 180F, 0F);
					copy.bind(player, 20 * 20);
					sl.addFreshEntity(copy);
				}
				Fx.worldSound(sl, player.position(), net.minecraft.sounds.SoundEvents.GLASS_BREAK, 1F, 0.6F);
				Fx.particles(sl, ParticleTypes.REVERSE_PORTAL, front(player), 40, 0.3, 0.05);
				Fx.actionbar(sp, Fx.text("Tu reflejo salió del espejo...", ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
				player.getCooldowns().addCooldown(stack, 20 * 30);
			}
			return InteractionResult.SUCCESS;
		}

		private static Vec3 front(Player p) {
			return p.getEyePosition().add(p.getLookAngle().scale(1.5));
		}
	}

	private CursedItems() {
	}
}
