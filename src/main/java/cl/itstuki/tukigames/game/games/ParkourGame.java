package cl.itstuki.tukigames.game.games;

import cl.itstuki.tukigames.game.GameManager;
import cl.itstuki.tukigames.game.Minigame;
import cl.itstuki.tukigames.registry.ModBlocks;
import cl.itstuki.tukigames.registry.ModSounds;
import cl.itstuki.tukigames.util.Fx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Carrera Parkour: un recorrido generado al azar con checkpoints. Gana el primero en llegar a la meta. */
public class ParkourGame extends Minigame {
	private static final Block[] COLORS = {
		Blocks.CONCRETE.pick(net.minecraft.world.item.DyeColor.LIME), Blocks.CONCRETE.pick(net.minecraft.world.item.DyeColor.LIGHT_BLUE), Blocks.CONCRETE.pick(net.minecraft.world.item.DyeColor.YELLOW), Blocks.CONCRETE.pick(net.minecraft.world.item.DyeColor.ORANGE),
		Blocks.CONCRETE.pick(net.minecraft.world.item.DyeColor.MAGENTA), Blocks.CONCRETE.pick(net.minecraft.world.item.DyeColor.RED), Blocks.CONCRETE.pick(net.minecraft.world.item.DyeColor.PURPLE), Blocks.CONCRETE.pick(net.minecraft.world.item.DyeColor.CYAN)
	};
	private final int jumps;
	private final Map<BlockPos, Integer> checkpointIndex = new HashMap<>();
	private final List<Vec3> checkpointSpawns = new ArrayList<>();
	private final Map<UUID, Integer> progress = new HashMap<>();
	private final Map<UUID, Integer> falls = new HashMap<>();
	private final List<UUID> finished = new ArrayList<>();
	private int lowestY;
	private int firstFinishTick = -1;
	private int totalCheckpoints;

	public ParkourGame(GameManager gm, ServerLevel level, BlockPos origin, List<UUID> players, int param) {
		super(gm, level, origin, players, param);
		this.jumps = param <= 0 ? 24 : Math.max(6, Math.min(80, param));
		this.timeLimit = 20 * 60 * 5;
	}

	@Override
	public String displayName() {
		return "Carrera Parkour";
	}

	@Override
	public String howToPlay() {
		return "¡Llega primero a la meta dorada! Los bloques celestes son checkpoints: si te caes, vuelves al último.";
	}

	@Override
	public void setup() {
		lowestY = origin.getY();
		BlockState base = ModBlocks.ARENA_BLOCK.defaultBlockState();
		platform(origin, 2, base);
		checkpointSpawns.add(Vec3.atBottomCenterOf(origin.above()));

		BlockPos cur = origin.offset(2, 0, 0);
		int section = 0;
		Block color = COLORS[random.nextInt(COLORS.length)];
		for (int i = 1; i <= jumps; i++) {
			boolean hard = i > jumps / 2;
			int dy = random.nextInt(4) == 0 ? 1 : random.nextInt(4) == 0 ? -1 : 0;
			if (cur.getY() - origin.getY() > 10) {
				dy = Math.min(dy, 0);
			}
			if (cur.getY() - origin.getY() < -5) {
				dy = Math.max(dy, 0);
			}
			int dx = dy > 0 ? 2 + random.nextInt(2) : 2 + random.nextInt(hard ? 3 : 2);
			int dz = random.nextInt(3) - 1;
			cur = cur.offset(dx, dy, dx >= 4 ? 0 : dz);
			lowestY = Math.min(lowestY, cur.getY());

			if (i % 6 == 0 && i < jumps) {
				section++;
				platform(cur, 1, base);
				arena.set(cur, ModBlocks.CHECKPOINT_BLOCK.defaultBlockState());
				checkpointIndex.put(cur.immutable(), section);
				checkpointSpawns.add(Vec3.atBottomCenterOf(cur.above()));
				color = COLORS[random.nextInt(COLORS.length)];
				cur = cur.offset(1, 0, 0);
			} else {
				BlockState s = color.defaultBlockState();
				if (hard && random.nextInt(5) == 0) {
					s = Blocks.GLASS.defaultBlockState();
				}
				arena.set(cur, s);
			}
		}
		totalCheckpoints = section;
		BlockPos finish = cur.offset(4, 0, 0);
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				arena.set(finish.offset(dx, 0, dz), ModBlocks.FINISH_BLOCK.defaultBlockState());
			}
		}
		arena.set(finish.offset(0, 1, 0), Blocks.BEACON.defaultBlockState());

		int i = 0;
		for (ServerPlayer p : players()) {
			int ox = (i % 3) - 1;
			int oz = (i / 3 % 3) - 1;
			teleport(p, new Vec3(origin.getX() + 0.5 + ox, origin.getY() + 1, origin.getZ() + 0.5 + oz), -90F);
			progress.put(p.getUUID(), 0);
			i++;
		}
	}

	private void platform(BlockPos center, int r, BlockState s) {
		for (int dx = -r; dx <= r; dx++) {
			for (int dz = -r; dz <= r; dz++) {
				arena.set(center.offset(dx, 0, dz), s);
			}
		}
	}

	@Override
	public void tick() {
		for (ServerPlayer p : players()) {
			UUID id = p.getUUID();
			if (finished.contains(id)) {
				continue;
			}
			int prog = progress.getOrDefault(id, 0);
			if (p.getY() < lowestY - 6) {
				falls.merge(id, 1, Integer::sum);
				Vec3 back = checkpointSpawns.get(prog);
				teleport(p, back, -90F);
				Fx.sound(p, SoundEvents.ENDERMAN_TELEPORT, 0.6F, 1.4F);
				continue;
			}
			BlockPos below = p.blockPosition().below();
			BlockState st = level.getBlockState(below);
			if (st.is(ModBlocks.CHECKPOINT_BLOCK)) {
				Integer idx = checkpointIndex.get(below);
				if (idx != null && idx > prog) {
					progress.put(id, idx);
					scores.put(id, idx);
					Fx.title(p, Component.empty(), Fx.text("Checkpoint " + idx + "/" + totalCheckpoints, ChatFormatting.AQUA), 0, 25, 5);
					Fx.sound(p, SoundEvents.NOTE_BLOCK_PLING.value(), 1F, 1.6F);
					Fx.particles(level, ParticleTypes.HAPPY_VILLAGER, p.position().add(0, 1, 0), 15, 0.4, 0.1);
				}
			} else if (st.is(ModBlocks.FINISH_BLOCK)) {
				finished.add(id);
				int place = finished.size();
				scores.put(id, totalCheckpoints + 10 - place);
				Fx.msg(audience(), Component.literal("🏁 " + p.getScoreboardName() + " llegó a la meta en el puesto #" + place
					+ " (" + Fx.time(ticks) + ", " + falls.getOrDefault(id, 0) + " caídas)").withStyle(ChatFormatting.GOLD));
				Fx.title(p, Fx.text("¡Meta! #" + place, ChatFormatting.GOLD, ChatFormatting.BOLD), Fx.text(Fx.time(ticks), ChatFormatting.WHITE), 0, 50, 10);
				Fx.sound(audience(), ModSounds.CORRECT, 1F, 1F);
				if (firstFinishTick < 0 && participants.size() > 1) {
					firstFinishTick = ticks;
					Fx.msg(audience(), "¡Quedan 45 segundos para llegar a la meta!", ChatFormatting.RED);
				}
			}
		}
		boolean allDone = finished.size() >= participants.size() || finished.size() >= players().size();
		boolean graceOver = firstFinishTick >= 0 && ticks - firstFinishTick > 20 * 45;
		if (allDone || graceOver) {
			finish(ranking(), allDone ? "¡Todos llegaron a la meta!" : "¡Se acabó el tiempo extra!");
		}
	}

	private List<UUID> ranking() {
		List<UUID> rest = new ArrayList<>(participants);
		rest.removeAll(finished);
		rest.sort((a, b) -> progress.getOrDefault(b, 0) - progress.getOrDefault(a, 0));
		List<UUID> r = new ArrayList<>(finished);
		r.addAll(rest);
		return r;
	}

	@Override
	public void onDeath(ServerPlayer player, DamageSource source) {
		teleport(player, checkpointSpawns.get(progress.getOrDefault(player.getUUID(), 0)), -90F);
	}

	@Override
	protected void onTimeUp() {
		finish(ranking(), "¡Se acabó el tiempo!");
	}

	@Override
	public net.minecraft.network.chat.Component bossbarText() {
		return Component.literal("Carrera Parkour  ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
			.append(Component.literal(finished.size() + " en la meta · ⏱ " + Fx.time(timeLimit - ticks)).withStyle(ChatFormatting.WHITE));
	}
}
