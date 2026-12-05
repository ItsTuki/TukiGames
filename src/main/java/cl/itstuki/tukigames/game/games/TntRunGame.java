package cl.itstuki.tukigames.game.games;

import cl.itstuki.tukigames.game.GameManager;
import cl.itstuki.tukigames.game.Minigame;
import cl.itstuki.tukigames.registry.ModBlocks;
import cl.itstuki.tukigames.util.Fx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** TNT Run: el suelo desaparece bajo tus pies. Varias capas; el último que no cae gana. */
public class TntRunGame extends Minigame {
	private static final int RADIUS = 13;
	private static final int GAP = 8;
	private static final int DELAY = 7;
	private final int layers;
	private final Map<BlockPos, Integer> pending = new HashMap<>();
	private final List<UUID> eliminationOrder = new ArrayList<>();

	public TntRunGame(GameManager gm, ServerLevel level, BlockPos origin, List<UUID> players, int param) {
		super(gm, level, origin, players, param);
		this.layers = param <= 0 ? 3 : Math.min(5, param);
		this.timeLimit = 20 * 60 * 5;
	}

	@Override
	public String displayName() {
		return "TNT Run";
	}

	@Override
	public String howToPlay() {
		return "¡No te detengas! El suelo se cae bajo tus pies. Hay " + layers + " capas; gana el último que no caiga.";
	}

	@Override
	public void setup() {
		BlockState floor = ModBlocks.FRAGILE_BLOCK.defaultBlockState();
		BlockState rim = Blocks.BARRIER.defaultBlockState();
		for (int i = 0; i < layers; i++) {
			int y = origin.getY() - i * GAP;
			for (int dx = -RADIUS - 1; dx <= RADIUS + 1; dx++) {
				for (int dz = -RADIUS - 1; dz <= RADIUS + 1; dz++) {
					double d = Math.sqrt(dx * dx + dz * dz);
					if (d <= RADIUS) {
						arena.set(origin.getX() + dx, y, origin.getZ() + dz, floor);
					} else if (i == 0 && d <= RADIUS + 1.2) {
						for (int h = 1; h <= 3; h++) {
							arena.set(origin.getX() + dx, y + h, origin.getZ() + dz, rim);
						}
					}
				}
			}
		}
		List<ServerPlayer> ps = players();
		for (int i = 0; i < ps.size(); i++) {
			double a = Math.PI * 2 * i / ps.size();
			Vec3 pos = new Vec3(origin.getX() + 0.5 + Math.cos(a) * 7, origin.getY() + 1, origin.getZ() + 0.5 + Math.sin(a) * 7);
			float yaw = (float) Math.toDegrees(Math.atan2(-(origin.getX() + 0.5 - pos.x), origin.getZ() + 0.5 - pos.z));
			teleport(ps.get(i), pos, yaw);
		}
	}

	@Override
	public void tick() {
		int bottom = origin.getY() - (layers - 1) * GAP - 6;
		for (ServerPlayer p : alivePlayers()) {
			if (p.getY() < bottom) {
				eliminationOrder.add(p.getUUID());
				eliminate(p, "se cayó al vacío");
				teleport(p, new Vec3(origin.getX() + 0.5, origin.getY() + 10, origin.getZ() + 0.5), 0);
				continue;
			}
			if (ticks % 20 == 0) {
				addScore(p, 1);
			}
			// Marca los bloques que están bajo el jugador (aunque esté saltando, se cae lo de abajo).
			AABB box = p.getBoundingBox();
			int y = (int) Math.floor(box.minY - 0.3);
			for (double x : new double[]{box.minX + 0.01, box.maxX - 0.01}) {
				for (double z : new double[]{box.minZ + 0.01, box.maxZ - 0.01}) {
					for (int dy = 0; dy <= 1; dy++) {
						BlockPos pos = BlockPos.containing(x, y - dy, z);
						if (level.getBlockState(pos).is(ModBlocks.FRAGILE_BLOCK) && !pending.containsKey(pos)) {
							pending.put(pos.immutable(), ticks + DELAY);
							break;
						}
					}
				}
			}
		}
		Iterator<Map.Entry<BlockPos, Integer>> it = pending.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<BlockPos, Integer> e = it.next();
			if (ticks >= e.getValue()) {
				BlockPos pos = e.getKey();
				if (level.getBlockState(pos).is(ModBlocks.FRAGILE_BLOCK)) {
					arena.set(pos, Blocks.AIR.defaultBlockState());
					Fx.particles(level, new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.FRAGILE_BLOCK.defaultBlockState()),
						Vec3.atCenterOf(pos), 4, 0.3, 0.05);
				}
				it.remove();
			}
		}
		if (participants.size() > 1) {
			checkLastStanding(eliminationOrder);
		} else if (alive.isEmpty()) {
			finish(new ArrayList<>(participants), "Duraste " + scores.values().stream().findFirst().orElse(0) + " segundos");
		}
	}

	@Override
	public void onDeath(ServerPlayer player, DamageSource source) {
		eliminationOrder.add(player.getUUID());
		eliminate(player, "murió");
	}

	@Override
	protected void onTimeUp() {
		List<UUID> ranking = new ArrayList<>(alive);
		List<UUID> rev = new ArrayList<>(eliminationOrder);
		java.util.Collections.reverse(rev);
		ranking.addAll(rev);
		finish(ranking, "¡Sobrevivieron al tiempo!");
	}
}
