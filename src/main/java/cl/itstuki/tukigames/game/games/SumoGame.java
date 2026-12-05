package cl.itstuki.tukigames.game.games;

import cl.itstuki.tukigames.game.GameManager;
import cl.itstuki.tukigames.game.Minigame;
import cl.itstuki.tukigames.registry.ModBlocks;
import cl.itstuki.tukigames.registry.ModItems;
import cl.itstuki.tukigames.util.Fx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Sumo: todos con el Palo Empujador sobre una plataforma que se achica. El último arriba gana. */
public class SumoGame extends Minigame {
	private final int radius;
	private int currentRadius;
	private final List<UUID> eliminationOrder = new ArrayList<>();
	private final Map<UUID, UUID> lastHitBy = new HashMap<>();

	public SumoGame(GameManager gm, ServerLevel level, BlockPos origin, List<UUID> players, int param) {
		super(gm, level, origin, players, param);
		this.radius = param <= 0 ? Math.max(7, Math.min(14, 5 + players.size())) : Math.max(4, Math.min(25, param));
		this.currentRadius = radius;
		this.timeLimit = 20 * 60 * 4;
	}

	@Override
	public String displayName() {
		return "Sumo";
	}

	@Override
	public String howToPlay() {
		return "Empuja a todos fuera de la plataforma con el Palo Empujador. Al minuto la plataforma empieza a achicarse.";
	}

	@Override
	public void setup() {
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz);
				if (d <= radius) {
					var state = d <= 2 ? Blocks.GOLD_BLOCK.defaultBlockState()
						: ((int) d) % 2 == 0 ? ModBlocks.ARENA_BLOCK.defaultBlockState() : Blocks.CONCRETE.pick(net.minecraft.world.item.DyeColor.WHITE).defaultBlockState();
					arena.set(origin.getX() + dx, origin.getY(), origin.getZ() + dz, state);
				}
			}
		}
		List<ServerPlayer> ps = players();
		double r = Math.max(2, radius - 2);
		for (int i = 0; i < ps.size(); i++) {
			double a = Math.PI * 2 * i / ps.size();
			Vec3 pos = new Vec3(origin.getX() + 0.5 + Math.cos(a) * r, origin.getY() + 1, origin.getZ() + 0.5 + Math.sin(a) * r);
			float yaw = (float) Math.toDegrees(Math.atan2(-(origin.getX() + 0.5 - pos.x), origin.getZ() + 0.5 - pos.z));
			teleport(ps.get(i), pos, yaw);
		}
	}

	@Override
	public void onStart() {
		for (ServerPlayer p : players()) {
			give(p, new ItemStack(ModItems.KNOCKBACK_STICK));
		}
	}

	@Override
	public void tick() {
		// Después del primer minuto la plataforma pierde un anillo cada 10 segundos.
		if (ticks > 20 * 60 && ticks % 200 == 0 && currentRadius > 2) {
			for (int dx = -currentRadius; dx <= currentRadius; dx++) {
				for (int dz = -currentRadius; dz <= currentRadius; dz++) {
					double d = Math.sqrt(dx * dx + dz * dz);
					if (d > currentRadius - 1 && d <= currentRadius) {
						BlockPos pos = new BlockPos(origin.getX() + dx, origin.getY(), origin.getZ() + dz);
						arena.set(pos, Blocks.AIR.defaultBlockState());
						Fx.particles(level, ParticleTypes.POOF, Vec3.atCenterOf(pos), 1, 0.2, 0.01);
					}
				}
			}
			currentRadius--;
			Fx.sound(audience(), SoundEvents.ANVIL_LAND, 0.4F, 1.5F);
			Fx.msg(audience(), "¡La plataforma se achica!", ChatFormatting.RED);
		}
		for (ServerPlayer p : alivePlayers()) {
			if (p.getY() < origin.getY() - 4) {
				eliminationOrder.add(p.getUUID());
				UUID killer = lastHitBy.get(p.getUUID());
				if (killer != null && alive.contains(killer)) {
					ServerPlayer k = gm.server().getPlayerList().getPlayer(killer);
					if (k != null) {
						addScore(k, 1);
					}
				}
				eliminate(p, killer != null ? "fue empujado por " + nameOf(killer) : "se cayó");
				teleport(p, new Vec3(origin.getX() + 0.5, origin.getY() + 8, origin.getZ() + 0.5), 0);
			}
		}
		if (participants.size() > 1) {
			checkLastStanding(eliminationOrder);
		} else if (alive.isEmpty()) {
			finish(new ArrayList<>(participants), "Fin del entrenamiento");
		}
	}

	@Override
	public InteractionResult onAttack(ServerPlayer player, Entity target) {
		if (target instanceof ServerPlayer tp && isAlive(tp)) {
			lastHitBy.put(tp.getUUID(), player.getUUID());
		}
		return InteractionResult.PASS;
	}

	@Override
	public void onDeath(ServerPlayer player, DamageSource source) {
		eliminationOrder.add(player.getUUID());
		eliminate(player, "murió");
	}

	@Override
	protected void onTimeUp() {
		List<UUID> ranking = new ArrayList<>(alive);
		ranking.sort((a, b) -> scores.getOrDefault(b, 0) - scores.getOrDefault(a, 0));
		List<UUID> rev = new ArrayList<>(eliminationOrder);
		java.util.Collections.reverse(rev);
		ranking.addAll(rev);
		finish(ranking, "¡Tiempo! Gana quien empujó más");
	}
}
