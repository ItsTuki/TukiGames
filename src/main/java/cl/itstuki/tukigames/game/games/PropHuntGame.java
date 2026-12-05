package cl.itstuki.tukigames.game.games;

import cl.itstuki.tukigames.game.GameManager;
import cl.itstuki.tukigames.game.Minigame;
import cl.itstuki.tukigames.registry.ModItems;
import cl.itstuki.tukigames.util.Fx;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Escondite / Prop Hunt: los escondidos se disfrazan de bloques con la Varita de Disfraz.
 * Los cazadores los buscan; cada escondido encontrado se convierte en cazador.
 */
public class PropHuntGame extends Minigame {
	private static final int HIDE_TIME = 20 * 40;
	private static final int STILL_TIME = 50;
	private final int radius;
	private final Set<UUID> hunters = new HashSet<>();
	private final Map<UUID, Display.BlockDisplay> disguises = new HashMap<>();
	private final Map<UUID, Vec3> lastPos = new HashMap<>();
	private final Map<UUID, Integer> stillTicks = new HashMap<>();
	private final Map<UUID, Vec3> hunterWait = new HashMap<>();
	private final List<UUID> foundOrder = new ArrayList<>();

	public PropHuntGame(GameManager gm, ServerLevel level, BlockPos origin, List<UUID> players, int param) {
		super(gm, level, origin, players, param);
		this.radius = param <= 0 ? 40 : Math.max(12, Math.min(150, param));
		this.timeLimit = HIDE_TIME + 20 * 60 * 4;
	}

	@Override
	public String displayName() {
		return "Escondite";
	}

	@Override
	public String howToPlay() {
		return "Escondidos: clic derecho con la Varita de Disfraz en un bloque para convertirte en él; quédate quieto para fijarte. "
			+ "Cazadores: encuéntrenlos. Zona de juego: " + radius + " bloques a la redonda.";
	}

	@Override
	public boolean freezeDuringCountdown() {
		return false;
	}

	@Override
	public void setup() {
		gm.setNametagsVisible(false);
		List<UUID> shuffled = new ArrayList<>(participants);
		Collections.shuffle(shuffled, new java.util.Random(random.nextLong()));
		int hunterCount = Math.max(1, Math.round(participants.size() / 4F));
		for (int i = 0; i < hunterCount; i++) {
			hunters.add(shuffled.get(i));
		}
		for (ServerPlayer p : players()) {
			teleport(p, Vec3.atBottomCenterOf(origin), p.getYRot());
			if (hunters.contains(p.getUUID())) {
				Fx.title(p, Fx.text("Eres CAZADOR", ChatFormatting.RED, ChatFormatting.BOLD), Fx.text("Espera mientras se esconden...", ChatFormatting.GRAY), 5, 80, 10);
			} else {
				Fx.title(p, Fx.text("Eres ESCONDIDO", ChatFormatting.GREEN, ChatFormatting.BOLD), Fx.text("¡Disfrázate y escóndete!", ChatFormatting.GRAY), 5, 80, 10);
			}
		}
	}

	@Override
	public void onStart() {
		for (ServerPlayer p : players()) {
			if (hunters.contains(p.getUUID())) {
				hunterWait.put(p.getUUID(), p.position());
				p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, HIDE_TIME + 40, 0, false, false));
				p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, HIDE_TIME, 9, false, false));
			} else {
				makeHider(p);
			}
		}
	}

	private void makeHider(ServerPlayer p) {
		p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, MobEffectInstance.INFINITE_DURATION, 0, false, false));
		p.getInventory().setItem(8, new ItemStack(ModItems.DISGUISE_WAND));
		p.getInventory().setSelectedSlot(8);
		p.connection.send(new ClientboundSetHeldSlotPacket(8));
		p.inventoryMenu.broadcastChanges();
		BlockState start = level.getBlockState(p.blockPosition().below());
		if (start.isAir() || start.getRenderShape() != RenderShape.MODEL) {
			start = net.minecraft.world.level.block.Blocks.HAY_BLOCK.defaultBlockState();
		}
		disguise(p, start);
	}

	private void makeHunter(ServerPlayer p) {
		hunters.add(p.getUUID());
		removeDisguise(p.getUUID());
		p.removeAllEffects();
		p.addEffect(new MobEffectInstance(MobEffects.SATURATION, MobEffectInstance.INFINITE_DURATION, 0, false, false));
		p.getInventory().clearContent();
		p.getInventory().setItem(0, new ItemStack(Items.IRON_SWORD));
		p.getInventory().setSelectedSlot(0);
		p.connection.send(new ClientboundSetHeldSlotPacket(0));
		ItemStack helmet = new ItemStack(Items.LEATHER_HELMET);
		helmet.set(DataComponents.DYED_COLOR, new DyedItemColor(0xC0392B));
		ItemStack chest = new ItemStack(Items.LEATHER_CHESTPLATE);
		chest.set(DataComponents.DYED_COLOR, new DyedItemColor(0xC0392B));
		p.setItemSlot(EquipmentSlot.HEAD, helmet);
		p.setItemSlot(EquipmentSlot.CHEST, chest);
		p.setHealth(p.getMaxHealth());
		p.inventoryMenu.broadcastChanges();
	}

	/** Lo llama la Varita de Disfraz. */
	public void disguise(ServerPlayer p, BlockState state) {
		if (hunters.contains(p.getUUID()) || !isAlive(p)) {
			Fx.msg(p, "Sólo los escondidos pueden disfrazarse.", ChatFormatting.GRAY);
			return;
		}
		if (state.isAir() || state.getRenderShape() != RenderShape.MODEL) {
			Fx.msg(p, "No te puedes disfrazar de eso. Prueba con un bloque sólido.", ChatFormatting.GRAY);
			return;
		}
		Display.BlockDisplay d = disguises.get(p.getUUID());
		if (d == null || d.isRemoved()) {
			d = EntityTypes.BLOCK_DISPLAY.create(level, EntitySpawnReason.COMMAND);
			if (d == null) {
				return;
			}
			d.setPosRotInterpolationDuration(2);
			d.snapTo(p.getX() - 0.5, p.getY(), p.getZ() - 0.5);
			level.addFreshEntity(d);
			disguises.put(p.getUUID(), d);
		}
		d.setBlockState(state);
		d.setTransformation(new Transformation(new Vector3f(0, 0, 0), null, new Vector3f(1F, 1F, 1F), null));
		stillTicks.put(p.getUUID(), 0);
		Fx.particles(level, ParticleTypes.CLOUD, p.position().add(0, 0.5, 0), 12, 0.3, 0.02);
		Fx.sound(p, SoundEvents.ILLUSIONER_MIRROR_MOVE, 1F, 1.2F);
		Fx.actionbar(p, Component.literal("Ahora eres: ").withStyle(ChatFormatting.GREEN).append(state.getBlock().getName().copy().withStyle(ChatFormatting.WHITE)));
		// Esconde la varita de la mano para que no se vea flotando.
		p.getInventory().setSelectedSlot(0);
		p.connection.send(new ClientboundSetHeldSlotPacket(0));
	}

	private void removeDisguise(UUID id) {
		Display.BlockDisplay d = disguises.remove(id);
		if (d != null) {
			d.discard();
		}
	}

	@Override
	public void tick() {
		boolean seeking = ticks >= HIDE_TIME;
		if (ticks == HIDE_TIME) {
			for (ServerPlayer p : players()) {
				if (hunters.contains(p.getUUID())) {
					p.removeEffect(MobEffects.BLINDNESS);
					p.removeEffect(MobEffects.SLOWNESS);
					makeHunter(p);
				}
			}
			Fx.title(audience(), Fx.text("¡A buscar!", ChatFormatting.RED, ChatFormatting.BOLD), Fx.text("Los cazadores salieron", ChatFormatting.GRAY));
			Fx.sound(audience(), SoundEvents.RAID_HORN.value(), 0.8F, 1F);
		}
		if (!seeking) {
			for (ServerPlayer p : players()) {
				Vec3 wait = hunterWait.get(p.getUUID());
				if (wait != null && p.position().distanceToSqr(wait) > 1) {
					teleport(p, wait, p.getYRot());
				}
			}
		}

		for (ServerPlayer p : alivePlayers()) {
			keepInside(p);
			if (hunters.contains(p.getUUID())) {
				continue;
			}
			Display.BlockDisplay d = disguises.get(p.getUUID());
			if (d == null) {
				continue;
			}
			Vec3 pos = p.position();
			Vec3 prev = lastPos.put(p.getUUID(), pos);
			boolean moved = prev == null || prev.distanceToSqr(pos) > 0.0004;
			int still = moved ? 0 : stillTicks.merge(p.getUUID(), 1, Integer::sum);
			if (moved) {
				stillTicks.put(p.getUUID(), 0);
				d.snapTo(pos.x - 0.5, pos.y, pos.z - 0.5);
			} else if (still == STILL_TIME) {
				// Se fija a la grilla: parece un bloque más del mapa.
				BlockPos bp = BlockPos.containing(pos.x, pos.y + 0.1, pos.z);
				d.snapTo(bp.getX(), bp.getY(), bp.getZ());
				teleport(p, Vec3.atBottomCenterOf(bp), p.getYRot());
				lastPos.put(p.getUUID(), p.position());
				Fx.actionbar(p, Fx.text("🔒 Fijado como bloque. Si te mueves, te sueltas.", ChatFormatting.AQUA));
				Fx.sound(p, SoundEvents.STONE_PLACE, 0.5F, 1.2F);
			}
			if (seeking && ticks % 20 == 0) {
				addScore(p, 1);
			}
			// Pista para los cazadores cada 45 segundos.
			if (seeking && (ticks - HIDE_TIME) % (20 * 45) == 20 * 44) {
				Fx.worldSound(level, pos, SoundEvents.FIREWORK_ROCKET_TWINKLE, 1.5F, 1F);
				Fx.particles(level, ParticleTypes.FIREWORK, pos.add(0, 1.2, 0), 25, 0.2, 0.08);
			}
		}

		if (seeking) {
			boolean anyHider = false;
			for (UUID id : alive) {
				if (!hunters.contains(id)) {
					anyHider = true;
					break;
				}
			}
			if (!anyHider) {
				List<UUID> ranking = new ArrayList<>(participants);
				ranking.sort((a, b) -> scores.getOrDefault(b, 0) - scores.getOrDefault(a, 0));
				finish(ranking, "¡Los cazadores encontraron a todos!");
			}
		}
	}

	private void keepInside(ServerPlayer p) {
		double dx = p.getX() - (origin.getX() + 0.5);
		double dz = p.getZ() - (origin.getZ() + 0.5);
		double dist = Math.sqrt(dx * dx + dz * dz);
		if (dist > radius) {
			double k = (radius - 1.5) / dist;
			Vec3 back = new Vec3(origin.getX() + 0.5 + dx * k, p.getY(), origin.getZ() + 0.5 + dz * k);
			teleport(p, back, p.getYRot());
			Fx.actionbar(p, Fx.text("⚠ No puedes salir de la zona de juego", ChatFormatting.RED));
		}
	}

	@Override
	public boolean allowDamage(ServerPlayer victim, DamageSource source, float amount) {
		if (ticks < HIDE_TIME) {
			return false;
		}
		if (source.getEntity() instanceof ServerPlayer attacker) {
			boolean ok = hunters.contains(attacker.getUUID()) && !hunters.contains(victim.getUUID());
			if (ok) {
				victim.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, false, false));
				Fx.particles(level, ParticleTypes.DAMAGE_INDICATOR, victim.position().add(0, 1, 0), 6, 0.3, 0.1);
			}
			return ok;
		}
		return false;
	}

	@Override
	public void onDeath(ServerPlayer player, DamageSource source) {
		if (hunters.contains(player.getUUID())) {
			return;
		}
		foundOrder.add(player.getUUID());
		if (source.getEntity() instanceof ServerPlayer hunter) {
			addScore(hunter, 5);
		}
		Fx.msg(audience(), Component.literal("🔎 " + player.getScoreboardName() + " fue encontrado"
			+ (source.getEntity() instanceof ServerPlayer h ? " por " + h.getScoreboardName() : "") + " y ahora es cazador.").withStyle(ChatFormatting.YELLOW));
		Fx.sound(audience(), SoundEvents.FIREWORK_ROCKET_BLAST, 1F, 1F);
		Fx.title(player, Fx.text("¡Te encontraron!", ChatFormatting.RED, ChatFormatting.BOLD), Fx.text("Ahora eres cazador", ChatFormatting.GRAY), 5, 50, 10);
		makeHunter(player);
	}

	@Override
	public void onLeave(ServerPlayer player) {
		super.onLeave(player);
		removeDisguise(player.getUUID());
	}

	@Override
	protected void onTimeUp() {
		List<UUID> ranking = new ArrayList<>();
		for (UUID id : participants) {
			if (alive.contains(id) && !hunters.contains(id)) {
				ranking.add(id);
			}
		}
		ranking.sort((a, b) -> scores.getOrDefault(b, 0) - scores.getOrDefault(a, 0));
		List<UUID> rest = new ArrayList<>(participants);
		rest.removeAll(ranking);
		rest.sort((a, b) -> scores.getOrDefault(b, 0) - scores.getOrDefault(a, 0));
		ranking.addAll(rest);
		finish(ranking, "¡Los escondidos sobrevivieron!");
	}

	@Override
	public void cleanup() {
		for (UUID id : new ArrayList<>(disguises.keySet())) {
			removeDisguise(id);
		}
		gm.setNametagsVisible(true);
	}

	@Override
	public Component bossbarText() {
		if (ticks < HIDE_TIME) {
			return Component.literal("Escondite  ").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)
				.append(Component.literal("¡Escóndanse! Los cazadores salen en " + Fx.time(HIDE_TIME - ticks)).withStyle(ChatFormatting.WHITE));
		}
		long hiders = alive.stream().filter(id -> !hunters.contains(id)).count();
		return Component.literal("Escondite  ").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
			.append(Component.literal(hiders + " escondidos · ⏱ " + Fx.time(timeLimit - ticks)).withStyle(ChatFormatting.WHITE));
	}
}
