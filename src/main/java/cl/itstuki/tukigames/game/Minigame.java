package cl.itstuki.tukigames.game;

import cl.itstuki.tukigames.util.Fx;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Base de todos los minijuegos. El {@link GameManager} se encarga de la cuenta atrás, los snapshots,
 * el HUD y la restauración; cada juego sólo implementa sus reglas.
 */
public abstract class Minigame {
	protected final GameManager gm;
	protected final ServerLevel level;
	protected final BlockPos origin;
	protected final Arena arena;
	protected final List<UUID> participants;
	protected final Set<UUID> alive = new LinkedHashSet<>();
	protected final Map<UUID, Integer> scores = new HashMap<>();
	protected final RandomSource random = RandomSource.create();
	/** Parámetro opcional del comando (radio, minutos, rondas...). 0 = valor por defecto. */
	protected final int param;
	protected int ticks;
	protected int timeLimit = 20 * 60 * 5;
	private boolean finished;

	protected Minigame(GameManager gm, ServerLevel level, BlockPos origin, List<UUID> participants, int param) {
		this.gm = gm;
		this.level = level;
		this.origin = origin;
		this.arena = new Arena(level);
		this.participants = new ArrayList<>(participants);
		this.alive.addAll(participants);
		this.param = param;
		for (UUID id : participants) {
			scores.put(id, 0);
		}
	}

	// ---------------------------------------------------------------- definición

	public abstract String displayName();

	/** Una línea que se muestra al empezar. */
	public abstract String howToPlay();

	/** Construye la arena, teletransporta y equipa. Se llama antes de la cuenta atrás. */
	public abstract void setup();

	/** Se llama cuando termina la cuenta atrás. */
	public void onStart() {
	}

	/** Cada tick mientras el juego está en marcha. */
	public abstract void tick();

	/** Antes de restaurar la arena. */
	public void cleanup() {
	}

	public boolean freezeDuringCountdown() {
		return true;
	}

	/** Texto del bossbar. Por defecto: nombre y tiempo restante. */
	public Component bossbarText() {
		return Component.literal(displayName() + "  ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
			.append(Component.literal("⏱ " + Fx.time(timeLimit - ticks)).withStyle(ChatFormatting.WHITE));
	}

	public float bossbarProgress() {
		return timeLimit <= 0 ? 1F : Math.max(0F, 1F - (float) ticks / timeLimit);
	}

	/** Título de la tabla lateral. */
	public String scoreboardTitle() {
		return displayName();
	}

	// ---------------------------------------------------------------- eventos (devuelven true si se permite)

	public boolean allowDamage(ServerPlayer victim, DamageSource source, float amount) {
		return false;
	}

	/** El jugador iba a morir. La muerte real siempre se cancela; aquí decides qué pasa. */
	public void onDeath(ServerPlayer player, DamageSource source) {
		eliminate(player, "murió");
	}

	/** true = el mensaje se consumió y no aparece en el chat. */
	public boolean onChat(ServerPlayer player, String message) {
		return false;
	}

	public boolean allowBreak(ServerPlayer player, BlockPos pos, BlockState state) {
		return false;
	}

	public InteractionResult onUseBlock(ServerPlayer player, BlockHitResult hit, ItemStack held) {
		return InteractionResult.PASS;
	}

	public InteractionResult onAttack(ServerPlayer player, Entity target) {
		return InteractionResult.PASS;
	}

	public void onLeave(ServerPlayer player) {
		alive.remove(player.getUUID());
	}

	// ---------------------------------------------------------------- utilidades

	public List<ServerPlayer> players() {
		List<ServerPlayer> list = new ArrayList<>();
		for (UUID id : participants) {
			ServerPlayer p = gm.server().getPlayerList().getPlayer(id);
			if (p != null) {
				list.add(p);
			}
		}
		return list;
	}

	public List<ServerPlayer> alivePlayers() {
		List<ServerPlayer> list = new ArrayList<>();
		for (UUID id : alive) {
			ServerPlayer p = gm.server().getPlayerList().getPlayer(id);
			if (p != null) {
				list.add(p);
			}
		}
		return list;
	}

	/** Todos los que están conectados y viendo (participantes + cámaras/excluidos). */
	public List<ServerPlayer> audience() {
		return new ArrayList<>(gm.server().getPlayerList().getPlayers());
	}

	public boolean isParticipant(Player p) {
		return participants.contains(p.getUUID());
	}

	public boolean isAlive(Player p) {
		return alive.contains(p.getUUID());
	}

	public Map<UUID, Integer> scores() {
		return scores;
	}

	public void addScore(ServerPlayer p, int amount) {
		scores.merge(p.getUUID(), amount, Integer::sum);
	}

	public String nameOf(UUID id) {
		return gm.nameOf(id);
	}

	public void teleport(ServerPlayer p, Vec3 pos, float yRot) {
		p.teleportTo(level, pos.x, pos.y, pos.z, Set.of(), yRot, 0F, true);
		p.resetFallDistance();
		Fx.launch(p, Vec3.ZERO);
	}

	public void teleport(ServerPlayer p, BlockPos pos) {
		teleport(p, Vec3.atBottomCenterOf(pos), p.getYRot());
	}

	public void give(ServerPlayer p, ItemStack stack) {
		p.getInventory().add(stack);
		p.inventoryMenu.broadcastChanges();
	}

	/** Saca a un jugador de la ronda y lo pone de espectador. */
	public void eliminate(ServerPlayer p, String reason) {
		if (!alive.remove(p.getUUID())) {
			return;
		}
		p.setGameMode(GameType.SPECTATOR);
		p.setHealth(p.getMaxHealth());
		Fx.title(p, Fx.text("¡Eliminado!", ChatFormatting.RED, ChatFormatting.BOLD), Fx.text(reason, ChatFormatting.GRAY), 5, 40, 10);
		Fx.msg(audience(), Component.literal(p.getScoreboardName()).withStyle(ChatFormatting.YELLOW)
			.append(Component.literal(" " + reason + ". ").withStyle(ChatFormatting.GRAY))
			.append(Component.literal("Quedan " + alive.size()).withStyle(ChatFormatting.WHITE)));
		Fx.sound(audience(), net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_THUNDER, 0.4F, 1.6F);
	}

	/** Ranking por puntaje (mayor primero). */
	public List<UUID> rankingByScore() {
		List<UUID> list = new ArrayList<>(participants);
		list.sort(Comparator.comparingInt((UUID id) -> scores.getOrDefault(id, 0)).reversed());
		return list;
	}

	/** Termina la partida. ranking[0] es el ganador. */
	public void finish(List<UUID> ranking, String headline) {
		if (finished) {
			return;
		}
		finished = true;
		gm.endGame(ranking, headline);
	}

	public boolean isFinished() {
		return finished;
	}

	/** Llamado por el manager cada tick de juego. */
	void tickInternal() {
		ticks++;
		tick();
		if (!finished && timeLimit > 0 && ticks >= timeLimit) {
			onTimeUp();
		}
	}

	/** Por defecto, al acabarse el tiempo gana quien tenga más puntos. */
	protected void onTimeUp() {
		finish(rankingByScore(), "¡Se acabó el tiempo!");
	}

	/** Si sólo queda uno vivo, gana. Útil para juegos de eliminación. */
	protected void checkLastStanding(List<UUID> eliminationOrder) {
		if (alive.size() <= 1 && participants.size() > 1) {
			List<UUID> ranking = new ArrayList<>(alive);
			List<UUID> rev = new ArrayList<>(eliminationOrder);
			java.util.Collections.reverse(rev);
			for (UUID id : rev) {
				if (!ranking.contains(id)) {
					ranking.add(id);
				}
			}
			for (UUID id : participants) {
				if (!ranking.contains(id)) {
					ranking.add(id);
				}
			}
			finish(ranking, alive.isEmpty() ? "¡Nadie sobrevivió!" : "¡Último en pie!");
		} else if (alive.isEmpty()) {
			finish(new ArrayList<>(participants), "¡Nadie sobrevivió!");
		}
	}
}
