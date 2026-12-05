package cl.itstuki.tukigames.item;

import cl.itstuki.tukigames.TukiGames;
import cl.itstuki.tukigames.util.Fx;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Traje de huaso y de huasa (armaduras) y el pañuelo para bailar cueca. */
public final class HuasoItems {
	private static Map<ArmorType, Integer> defense(int boots, int legs, int chest, int helm) {
		Map<ArmorType, Integer> m = new EnumMap<>(ArmorType.class);
		m.put(ArmorType.BOOTS, boots);
		m.put(ArmorType.LEGGINGS, legs);
		m.put(ArmorType.CHESTPLATE, chest);
		m.put(ArmorType.HELMET, helm);
		m.put(ArmorType.BODY, chest);
		return m;
	}

	private static ResourceKey<EquipmentAsset> asset(String name) {
		return ResourceKey.create(EquipmentAssets.ROOT_ID, TukiGames.id(name));
	}

	/** Defensa parecida a la de cuero: es ropa, no armadura de verdad. */
	public static final ArmorMaterial HUASO = new ArmorMaterial(8, defense(1, 2, 3, 1), 15, SoundEvents.ARMOR_EQUIP_LEATHER,
		0F, 0F, ItemTags.WOOL, asset("huaso"));
	public static final ArmorMaterial HUASA = new ArmorMaterial(8, defense(1, 2, 3, 1), 15, SoundEvents.ARMOR_EQUIP_LEATHER,
		0F, 0F, ItemTags.WOOL, asset("huasa"));

	/** Cuenta cuántas piezas de traje típico lleva puestas. */
	public static int outfitPieces(Player p) {
		int n = 0;
		for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
			String path = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(p.getItemBySlot(slot).getItem()).getPath();
			if (path.startsWith("huaso_") || path.startsWith("huasa_") || path.equals("chupalla")) {
				n++;
			}
		}
		return n;
	}

	/** Pañuelo de cueca: clic derecho para zapatear y agitar el pañuelo. */
	public static class Panuelo extends TooltipItem {
		private static final float[] RIFF = {1.0F, 1.19F, 1.33F, 1.5F, 1.33F, 1.19F};

		public Panuelo(Properties properties) {
			super(properties, "item.tukigames.panuelo.desc");
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			ItemStack stack = player.getItemInHand(hand);
			if (level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
				Vec3 p = player.getEyePosition().add(player.getLookAngle().scale(0.8)).add(0, 0.2, 0);
				// Rasgueo: un acorde de guitarra que va cambiando en cada clic.
				int step = (player.tickCount / 4) % RIFF.length;
				for (int i = 0; i < 3; i++) {
					Fx.worldSound(sl, player.position(), SoundEvents.NOTE_BLOCK_GUITAR.value(), 0.7F, RIFF[(step + i * 2) % RIFF.length]);
				}
				Fx.particles(sl, ParticleTypes.CLOUD, p, 6, 0.25, 0.02);
				Fx.particles(sl, ParticleTypes.NOTE, p.add(0, 0.4, 0), 4, 0.4, 0.5);
				int pieces = outfitPieces(player);
				if (pieces >= 3) {
					// Con el traje puesto, la cueca da energía de Fiestas Patrias.
					sp.addEffect(new MobEffectInstance(MobEffects.SPEED, 100, 0));
					sp.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 100, 0));
					Fx.actionbar(sp, Fx.text("💃 ¡Tiqui tiqui ti! ¡Viva Chile!", ChatFormatting.RED, ChatFormatting.BOLD));
				} else {
					Fx.actionbar(sp, Fx.text("¡A bailar cueca! (con el traje puesto es mejor)", ChatFormatting.WHITE));
				}
				player.getCooldowns().addCooldown(stack, 20);
			}
			return InteractionResult.SUCCESS;
		}
	}

	private HuasoItems() {
	}
}
