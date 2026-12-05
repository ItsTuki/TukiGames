package cl.itstuki.tukigames.game.games;

import cl.itstuki.tukigames.game.GameManager;
import cl.itstuki.tukigames.game.Minigame;
import cl.itstuki.tukigames.registry.ModItems;
import cl.itstuki.tukigames.util.Fx;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Murder Mystery: un asesino secreto con cuchillo, un detective con revólver y el resto inocentes
 * que juntan Monedas Tuki (10 monedas = un revólver).
 */
public class MurderMysteryGame extends Minigame {
	private static final int KNIFE_DELAY = 20 * 10;
	private static final int COINS_FOR_GUN = 10;
	private final int radius;
	private UUID murderer;
	private UUID detective;
	private UUID hero;
	private int murdererKills;
	private final List<UUID> deadOrder = new ArrayList<>();

	public MurderMysteryGame(GameManager gm, ServerLevel level, BlockPos origin, List<UUID> players, int param) {
		super(gm, level, origin, players, param);
		this.radius = param <= 0 ? 45 : Math.max(12, Math.min(150, param));
		this.timeLimit = 20 * 60 * 5;
	}

	@Override
	public String displayName() {
		return "Murder Mystery";
	}

	@Override
	public String howToPlay() {
		return "Hay un asesino entre ustedes. Inocentes: junten " + COINS_FOR_GUN + " Monedas Tuki para conseguir un revólver. "
			+ "Detective: encuentra al asesino. Si disparas a un inocente, mueres tú también.";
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
		murderer = shuffled.get(0);
		detective = shuffled.size() > 1 ? shuffled.get(1) : null;
		for (ServerPlayer p : players()) {
			Vec3 spot = randomSpot(8);
			teleport(p, spot, random.nextFloat() * 360F);
		}
	}

	@Override
	public void onStart() {
		for (ServerPlayer p : players()) {
			UUID id = p.getUUID();
			if (id.equals(murderer)) {
				Fx.title(p, Fx.text("Eres el ASESINO", ChatFormatting.RED, ChatFormatting.BOLD),
					Fx.text("Recibes el cuchillo en 10 segundos. ¡Que no te descubran!", ChatFormatting.GRAY), 5, 100, 10);
			} else if (id.equals(detective)) {
				Fx.title(p, Fx.text("Eres el DETECTIVE", ChatFormatting.AQUA, ChatFormatting.BOLD),
					Fx.text("Encuentra al asesino y dispárale.", ChatFormatting.GRAY), 5, 100, 10);
				give(p, new ItemStack(ModItems.REVOLVER));
			} else {
				Fx.title(p, Fx.text("Eres INOCENTE", ChatFormatting.GREEN, ChatFormatting.BOLD),
					Fx.text("Sobrevive y junta monedas.", ChatFormatting.GRAY), 5, 100, 10);
			}
		}
	}

	private boolean isMurderer(ServerPlayer p) {
		return p.getUUID().equals(murderer);
	}

	/** Busca un lugar para pararse cerca del centro (o de la superficie si no hay). */
	private Vec3 randomSpot(int maxDist) {
		for (int tries = 0; tries < 20; tries++) {
			int x = origin.getX() + random.nextInt(maxDist * 2 + 1) - maxDist;
			int z = origin.getZ() + random.nextInt(maxDist * 2 + 1) - maxDist;
			for (int y = origin.getY() + 4; y >= origin.getY() - 6; y--) {
				BlockPos p = new BlockPos(x, y, z);
				if (level.getBlockState(p.below()).isSolidRender() && level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) {
					return Vec3.atBottomCenterOf(p);
				}
			}
		}
		int x = origin.getX() + random.nextInt(maxDist * 2 + 1) - maxDist;
		int z = origin.getZ() + random.nextInt(maxDist * 2 + 1) - maxDist;
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		return new Vec3(x + 0.5, y, z + 0.5);
	}

	@Override
	public void tick() {
		if (ticks == KNIFE_DELAY) {
			ServerPlayer m = gm.server().getPlayerList().getPlayer(murderer);
			if (m != null && isAlive(m)) {
				m.getInventory().setItem(1, new ItemStack(ModItems.MURDER_KNIFE));
				m.inventoryMenu.broadcastChanges();
				Fx.actionbar(m, Fx.text("🔪 ¡Ya tienes el cuchillo! (clic derecho para lanzarlo)", ChatFormatting.RED));
				Fx.sound(m, SoundEvents.WITHER_SPAWN, 0.4F, 1.6F);
			}
			Fx.msg(audience(), "¡El asesino ya tiene su cuchillo!", ChatFormatting.RED);
		}
		if (ticks % 120 == 0) {
			int coins = Math.min(4, 1 + players().size() / 3);
			for (int i = 0; i < coins; i++) {
				Vec3 spot = randomSpot(Math.max(8, radius - 4));
				ItemEntity coin = new ItemEntity(level, spot.x, spot.y + 0.3, spot.z, new ItemStack(ModItems.TUKI_COIN));
				coin.setDeltaMovement(Vec3.ZERO);
				level.addFreshEntity(coin);
			}
		}
		for (ServerPlayer p : alivePlayers()) {
			keepInside(p);
			Inventory inv = p.getInventory();
			int coins = count(inv, ModItems.TUKI_COIN.getDefaultInstance());
			scores.put(p.getUUID(), coins + (p.getUUID().equals(hero) ? 10 : 0));
			if (isMurderer(p)) {
				// El asesino no puede usar revólveres.
				for (int i = 0; i < inv.getContainerSize(); i++) {
					if (inv.getItem(i).is(ModItems.REVOLVER)) {
						ItemStack gun = inv.removeItemNoUpdate(i);
						dropGun(p.position(), gun);
						Fx.actionbar(p, Fx.text("El asesino no puede usar el revólver.", ChatFormatting.GRAY));
					}
				}
				continue;
			}
			if (coins >= COINS_FOR_GUN && count(inv, ModItems.REVOLVER.getDefaultInstance()) == 0) {
				removeCoins(inv, COINS_FOR_GUN);
				give(p, new ItemStack(ModItems.REVOLVER));
				Fx.title(p, Component.empty(), Fx.text("¡Conseguiste un revólver!", ChatFormatting.AQUA), 0, 40, 10);
				Fx.sound(p, SoundEvents.ARMOR_EQUIP_IRON.value(), 1F, 1F);
			}
		}
		checkWin();
	}

	private static int count(Inventory inv, ItemStack like) {
		int n = 0;
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack s = inv.getItem(i);
			if (s.is(like.getItem())) {
				n += s.getCount();
			}
		}
		return n;
	}

	private static void removeCoins(Inventory inv, int amount) {
		for (int i = 0; i < inv.getContainerSize() && amount > 0; i++) {
			ItemStack s = inv.getItem(i);
			if (s.is(ModItems.TUKI_COIN)) {
				int take = Math.min(amount, s.getCount());
				s.shrink(take);
				amount -= take;
			}
		}
	}

	private void keepInside(ServerPlayer p) {
		double dx = p.getX() - (origin.getX() + 0.5);
		double dz = p.getZ() - (origin.getZ() + 0.5);
		double dist = Math.sqrt(dx * dx + dz * dz);
		if (dist > radius) {
			double k = (radius - 1.5) / dist;
			teleport(p, new Vec3(origin.getX() + 0.5 + dx * k, p.getY(), origin.getZ() + 0.5 + dz * k), p.getYRot());
			Fx.actionbar(p, Fx.text("⚠ No puedes salir de la zona de juego", ChatFormatting.RED));
		}
	}

	private void dropGun(Vec3 pos, ItemStack gun) {
		ItemEntity e = new ItemEntity(level, pos.x, pos.y + 0.5, pos.z, gun);
		e.setGlowingTag(true);
		e.setPickUpDelay(40);
		level.addFreshEntity(e);
	}

	private void kill(ServerPlayer victim, ServerPlayer killer, String how) {
		if (!isAlive(victim)) {
			return;
		}
		Inventory inv = victim.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			if (inv.getItem(i).is(ModItems.REVOLVER)) {
				dropGun(victim.position(), inv.removeItemNoUpdate(i));
				Fx.msg(audience(), "¡Alguien soltó un revólver! Búscalo brillando en el suelo.", ChatFormatting.AQUA);
				break;
			}
		}
		deadOrder.add(victim.getUUID());
		Fx.particles(level, ParticleTypes.DAMAGE_INDICATOR, victim.position().add(0, 1, 0), 15, 0.3, 0.2);
		Fx.worldSound(level, victim.position(), SoundEvents.PLAYER_DEATH, 1F, 1F);
		if (killer != null && isMurderer(killer)) {
			murdererKills++; // se revela al final para no delatar al asesino en la tabla
		}
		eliminate(victim, how);
		victim.getInventory().clearContent();
	}

	@Override
	public InteractionResult onAttack(ServerPlayer player, Entity target) {
		if (isMurderer(player) && player.getMainHandItem().is(ModItems.MURDER_KNIFE)
			&& target instanceof ServerPlayer victim && isAlive(victim)) {
			kill(victim, player, "fue asesinado");
		}
		return InteractionResult.FAIL;
	}

	/** Lo llama el cuchillo al lanzarse. */
	public void onKnifeHit(ServerPlayer thrower, LivingEntity target) {
		if (isMurderer(thrower) && target instanceof ServerPlayer victim && isAlive(victim) && isAlive(thrower)) {
			kill(victim, thrower, "fue asesinado (cuchillo lanzado)");
		}
	}

	/** Lo llama el revólver al disparar. */
	public void onShot(ServerPlayer shooter, LivingEntity target) {
		if (!(target instanceof ServerPlayer victim) || !isAlive(victim) || !isAlive(shooter)) {
			return;
		}
		if (isMurderer(victim)) {
			hero = shooter.getUUID();
			kill(victim, shooter, "era el ASESINO y cayó");
			Fx.msg(audience(), Component.literal("🔫 " + shooter.getScoreboardName() + " le disparó al asesino. ¡Héroe!").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
		} else if (isMurderer(shooter)) {
			kill(victim, shooter, "fue asesinado");
		} else {
			kill(victim, shooter, "recibió un disparo por error");
			kill(shooter, null, "disparó a un inocente y pagó el precio");
		}
	}

	@Override
	public boolean allowDamage(ServerPlayer victim, DamageSource source, float amount) {
		return false;
	}

	@Override
	public void onDeath(ServerPlayer player, DamageSource source) {
		kill(player, null, "murió");
	}

	private void checkWin() {
		if (isFinished()) {
			return;
		}
		if (murderer == null || !alive.contains(murderer)) {
			finish(innocentRanking(), "¡Los inocentes atraparon al asesino!");
			return;
		}
		if (alive.size() == 1 && participants.size() > 1) {
			List<UUID> ranking = new ArrayList<>();
			ranking.add(murderer);
			List<UUID> rev = new ArrayList<>(deadOrder);
			Collections.reverse(rev);
			for (UUID id : rev) {
				if (!ranking.contains(id)) {
					ranking.add(id);
				}
			}
			scores.put(murderer, murdererKills * 3);
			finish(ranking, "¡El asesino eliminó a todos!");
		}
	}

	private List<UUID> innocentRanking() {
		scores.put(murderer, murdererKills * 3);
		List<UUID> ranking = new ArrayList<>();
		if (hero != null) {
			ranking.add(hero);
		}
		List<UUID> rest = new ArrayList<>(participants);
		rest.remove(murderer);
		rest.removeAll(ranking);
		rest.sort((a, b) -> {
			int alive1 = alive.contains(a) ? 1 : 0;
			int alive2 = alive.contains(b) ? 1 : 0;
			if (alive1 != alive2) {
				return alive2 - alive1;
			}
			return scores.getOrDefault(b, 0) - scores.getOrDefault(a, 0);
		});
		ranking.addAll(rest);
		ranking.add(murderer);
		return ranking;
	}

	@Override
	protected void onTimeUp() {
		finish(innocentRanking(), "¡Los inocentes sobrevivieron!");
	}

	@Override
	public void cleanup() {
		Fx.msg(audience(), Component.literal("El asesino era: ").withStyle(ChatFormatting.GRAY)
			.append(Component.literal(nameOf(murderer)).withStyle(ChatFormatting.RED, ChatFormatting.BOLD))
			.append(Component.literal(detective != null ? "  ·  Detective: " : "").withStyle(ChatFormatting.GRAY))
			.append(Component.literal(detective != null ? nameOf(detective) : "").withStyle(ChatFormatting.AQUA)));
		AABB box = new AABB(origin).inflate(radius + 16, 64, radius + 16);
		for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, box,
			e -> e.getItem().is(ModItems.TUKI_COIN) || e.getItem().is(ModItems.REVOLVER) || e.getItem().is(ModItems.MURDER_KNIFE))) {
			e.discard();
		}
		gm.setNametagsVisible(true);
	}

	@Override
	public Component bossbarText() {
		long innocents = alive.stream().filter(id -> !id.equals(murderer)).count();
		return Component.literal("Murder Mystery  ").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)
			.append(Component.literal(innocents + " inocentes vivos · ⏱ " + Fx.time(timeLimit - ticks)).withStyle(ChatFormatting.WHITE));
	}

	@Override
	public String scoreboardTitle() {
		return "Murder Mystery";
	}
}
