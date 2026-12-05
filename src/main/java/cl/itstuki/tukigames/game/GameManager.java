package cl.itstuki.tukigames.game;

import cl.itstuki.tukigames.TukiGames;
import cl.itstuki.tukigames.util.Fx;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

/** Controla la partida activa, el HUD, el torneo y la restauración de jugadores. */
public final class GameManager {
	public enum Phase { IDLE, COUNTDOWN, RUNNING, ENDING }

	private static GameManager instance;

	private final MinecraftServer server;
	private Minigame game;
	private GameRegistry.Info info;
	private Phase phase = Phase.IDLE;
	private int phaseTicks;
	private final Map<UUID, PlayerSnapshot> snapshots = new HashMap<>();
	private final Map<UUID, String> previousTeams = new HashMap<>();
	private final Map<UUID, Vec3> freezePositions = new HashMap<>();
	private final Set<UUID> excluded = new HashSet<>();
	private final Map<UUID, Integer> tournament = new LinkedHashMap<>();
	private final Map<UUID, String> names = new HashMap<>();
	private final Set<String> sidebarHolders = new HashSet<>();
	private List<UUID> lastRanking = List.of();
	private ServerBossEvent bossbar;

	private GameManager(MinecraftServer server) {
		this.server = server;
	}

	public static GameManager get(MinecraftServer server) {
		if (instance == null || instance.server != server) {
			instance = new GameManager(server);
		}
		return instance;
	}

	public static GameManager getIfPresent() {
		return instance;
	}

	public MinecraftServer server() {
		return server;
	}

	public Minigame game() {
		return game;
	}

	public Phase phase() {
		return phase;
	}

	/** El juego sólo recibe eventos cuando está en marcha (no en la cuenta atrás ni al final). */
	public Minigame runningGame() {
		return phase == Phase.RUNNING ? game : null;
	}

	public boolean isInGame(ServerPlayer p) {
		return game != null && phase != Phase.IDLE && game.isParticipant(p);
	}

	public String nameOf(UUID id) {
		ServerPlayer p = server.getPlayerList().getPlayer(id);
		if (p != null) {
			names.put(id, p.getScoreboardName());
		}
		return names.getOrDefault(id, "???");
	}

	public Set<UUID> excluded() {
		return excluded;
	}

	public Map<UUID, Integer> tournament() {
		return tournament;
	}

	// ------------------------------------------------------------------ iniciar

	public synchronized String start(String id, ServerPlayer host, int param) {
		if (game != null) {
			return "Ya hay una partida en curso (" + info.name() + "). Usa /tg detener primero.";
		}
		GameRegistry.Info gi = GameRegistry.GAMES.get(id);
		if (gi == null) {
			return "No existe el juego '" + id + "'. Usa /tg juegos para ver la lista.";
		}
		List<UUID> players = new ArrayList<>();
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			if (!excluded.contains(p.getUUID()) && p.level() == host.level()) {
				players.add(p.getUUID());
				names.put(p.getUUID(), p.getScoreboardName());
			}
		}
		if (players.size() < gi.minPlayers()) {
			return gi.name() + " necesita al menos " + gi.minPlayers() + " jugadores (hay " + players.size() + ").";
		}
		ServerLevel level = host.level();
		BlockPos origin = host.blockPosition();
		if (gi.placement() == GameRegistry.Placement.SKY) {
			int y = Math.min(level.getMaxY() - 45, Math.max(origin.getY() + 60, level.getMinY() + 80));
			origin = new BlockPos(origin.getX(), y, origin.getZ());
		}

		this.info = gi;
		this.game = gi.factory().create(this, level, origin, players, param);
		for (ServerPlayer p : game.players()) {
			preparePlayer(p);
		}
		setupTeam();
		try {
			game.setup();
		} catch (RuntimeException e) {
			TukiGames.LOGGER.error("Error preparando " + gi.id(), e);
			stop(false);
			return "Error preparando el juego: " + e.getMessage();
		}
		freezePositions.clear();
		for (ServerPlayer p : game.players()) {
			freezePositions.put(p.getUUID(), p.position());
		}
		phase = Phase.COUNTDOWN;
		phaseTicks = 0;
		createBossbar();
		resetSidebar(game.scoreboardTitle());

		List<ServerPlayer> all = game.audience();
		Fx.msg(all, Component.literal("▶ " + gi.name()).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
		Fx.msg(all, game.howToPlay(), ChatFormatting.YELLOW);
		return null;
	}

	private void preparePlayer(ServerPlayer p) {
		snapshots.put(p.getUUID(), PlayerSnapshot.of(p));
		p.stopRiding();
		p.removeAllEffects();
		p.getInventory().clearContent();
		p.setGameMode(GameType.ADVENTURE);
		p.setHealth(p.getMaxHealth());
		p.getFoodData().setFoodLevel(20);
		p.addEffect(new MobEffectInstance(MobEffects.SATURATION, MobEffectInstance.INFINITE_DURATION, 0, false, false));
		p.inventoryMenu.broadcastChanges();
	}

	private void setupTeam() {
		Scoreboard sb = server.getScoreboard();
		PlayerTeam team = sb.getPlayerTeam("tukigames");
		if (team == null) {
			team = sb.addPlayerTeam("tukigames");
		}
		team.setNameTagVisibility(Team.Visibility.ALWAYS);
		team.setCollisionRule(Team.CollisionRule.NEVER);
		team.setAllowFriendlyFire(true);
		team.setSeeFriendlyInvisibles(false);
		for (ServerPlayer p : game.players()) {
			PlayerTeam prev = sb.getPlayersTeam(p.getScoreboardName());
			if (prev != null && prev != team) {
				previousTeams.put(p.getUUID(), prev.getName());
			}
			sb.addPlayerToTeam(p.getScoreboardName(), team);
		}
	}

	/** Oculta o muestra los nombres sobre la cabeza (escondite, murder). */
	public void setNametagsVisible(boolean visible) {
		PlayerTeam team = server.getScoreboard().getPlayerTeam("tukigames");
		if (team != null) {
			team.setNameTagVisibility(visible ? Team.Visibility.ALWAYS : Team.Visibility.NEVER);
		}
	}

	// ------------------------------------------------------------------ tick

	public synchronized void tick() {
		if (game == null) {
			return;
		}
		phaseTicks++;
		switch (phase) {
			case COUNTDOWN -> tickCountdown();
			case RUNNING -> {
				game.tickInternal();
				if (phase == Phase.RUNNING && phaseTicks % 10 == 0) {
					updateHud();
				}
			}
			case ENDING -> {
				if (phaseTicks % 10 == 0 && !lastRanking.isEmpty()) {
					ServerPlayer winner = server.getPlayerList().getPlayer(lastRanking.get(0));
					if (winner != null) {
						Fx.particles(winner.level(), ParticleTypes.TOTEM_OF_UNDYING, winner.position().add(0, 1, 0), 20, 0.6, 0.4);
					}
				}
				if (phaseTicks >= 160) {
					finishAndRestore();
				}
			}
			default -> {
			}
		}
	}

	private void tickCountdown() {
		int total = 100;
		if (game.freezeDuringCountdown()) {
			for (ServerPlayer p : game.players()) {
				Vec3 f = freezePositions.get(p.getUUID());
				if (f != null && p.position().distanceToSqr(f) > 0.25) {
					p.teleportTo(p.level(), f.x, f.y, f.z, Set.of(), p.getYRot(), p.getXRot(), false);
				}
			}
		}
		if (phaseTicks % 20 == 0 && phaseTicks < total) {
			int n = (total - phaseTicks) / 20;
			ChatFormatting color = n <= 1 ? ChatFormatting.RED : n <= 2 ? ChatFormatting.GOLD : ChatFormatting.YELLOW;
			for (ServerPlayer p : game.audience()) {
				Fx.title(p, Fx.text(String.valueOf(n), color, ChatFormatting.BOLD), Fx.text(info.name(), ChatFormatting.GRAY), 0, 22, 0);
			}
			Fx.sound(game.audience(), SoundEvents.NOTE_BLOCK_HAT.value(), 1F, 1F);
		}
		bossbar.setName(Component.literal(info.name() + " · empieza en " + Math.max(0, (total - phaseTicks) / 20 + 1)).withStyle(ChatFormatting.YELLOW));
		bossbar.setProgress(Math.max(0F, 1F - phaseTicks / (float) total));
		if (phaseTicks >= total) {
			phase = Phase.RUNNING;
			phaseTicks = 0;
			for (ServerPlayer p : game.audience()) {
				Fx.title(p, Fx.text("¡YA!", ChatFormatting.GREEN, ChatFormatting.BOLD), Fx.text(info.name(), ChatFormatting.GRAY), 0, 20, 10);
			}
			Fx.sound(game.audience(), SoundEvents.PLAYER_LEVELUP, 1F, 1.4F);
			game.onStart();
			updateHud();
		}
	}

	private void updateHud() {
		if (bossbar != null && game != null) {
			bossbar.setName(game.bossbarText());
			bossbar.setProgress(Math.max(0F, Math.min(1F, game.bossbarProgress())));
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				bossbar.addPlayer(p);
			}
		}
		if (game != null) {
			Map<String, Integer> lines = new LinkedHashMap<>();
			for (UUID id : game.participants) {
				lines.put(nameOf(id), game.scores().getOrDefault(id, 0));
			}
			setSidebar(lines);
		}
	}

	// ------------------------------------------------------------------ fin

	/** Lo llama el minijuego al terminar. */
	public void endGame(List<UUID> ranking, String headline) {
		if (game == null || phase == Phase.ENDING) {
			return;
		}
		phase = Phase.ENDING;
		phaseTicks = 0;
		lastRanking = new ArrayList<>(ranking);
		List<ServerPlayer> all = game.audience();
		String winner = ranking.isEmpty() ? "nadie" : nameOf(ranking.get(0));

		for (ServerPlayer p : all) {
			Fx.title(p, Fx.text("🏆 " + winner, ChatFormatting.GOLD, ChatFormatting.BOLD), Fx.text(headline, ChatFormatting.YELLOW), 5, 80, 20);
		}
		Fx.sound(all, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1F, 1F);
		Fx.msg(all, Component.literal("━━━ " + info.name() + ": " + headline + " ━━━").withStyle(ChatFormatting.GOLD));
		String[] medals = {"🥇", "🥈", "🥉"};
		int[] reward = {3, 2, 1};
		for (int i = 0; i < ranking.size() && i < 3; i++) {
			UUID id = ranking.get(i);
			tournament.merge(id, reward[i], Integer::sum);
			Fx.msg(all, Component.literal(medals[i] + " " + nameOf(id)).withStyle(ChatFormatting.WHITE)
				.append(Component.literal("  (" + game.scores().getOrDefault(id, 0) + " pts · +" + reward[i] + " torneo)").withStyle(ChatFormatting.GRAY)));
		}
		for (UUID id : game.participants) {
			tournament.putIfAbsent(id, 0);
		}
		if (bossbar != null) {
			bossbar.setName(Component.literal("Ganador: " + winner).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
			bossbar.setProgress(1F);
			bossbar.setColor(BossEvent.BossBarColor.YELLOW);
		}
	}

	private void finishAndRestore() {
		stop(false);
		showTournament(server.getPlayerList().getPlayers());
	}

	/** Detiene todo y devuelve a cada jugador su estado anterior. */
	public synchronized void stop(boolean announce) {
		if (game == null) {
			return;
		}
		Minigame g = game;
		try {
			g.cleanup();
		} catch (RuntimeException e) {
			TukiGames.LOGGER.error("Error limpiando el minijuego", e);
		}
		g.arena.restore();
		Scoreboard sb = server.getScoreboard();
		PlayerTeam team = sb.getPlayerTeam("tukigames");
		for (UUID id : g.participants) {
			ServerPlayer p = server.getPlayerList().getPlayer(id);
			if (p != null) {
				restorePlayer(p);
				if (team != null) {
					sb.removePlayerFromTeam(p.getScoreboardName());
				}
				String prev = previousTeams.remove(id);
				if (prev != null && sb.getPlayerTeam(prev) != null) {
					sb.addPlayerToTeam(p.getScoreboardName(), sb.getPlayerTeam(prev));
				}
			}
		}
		if (bossbar != null) {
			bossbar.removeAllPlayers();
			bossbar = null;
		}
		if (announce) {
			Fx.msg(server.getPlayerList().getPlayers(), "Partida detenida. Todo volvió a la normalidad.", ChatFormatting.YELLOW);
		}
		game = null;
		info = null;
		phase = Phase.IDLE;
		showTournamentSidebar();
	}

	private void restorePlayer(ServerPlayer p) {
		PlayerSnapshot snap = snapshots.remove(p.getUUID());
		if (snap != null) {
			snap.restore(p);
		}
	}

	/** Si alguien se desconectó en medio de una partida, se le restaura al volver. */
	public void onJoin(ServerPlayer p) {
		if ((game == null || !game.isParticipant(p)) && snapshots.containsKey(p.getUUID())) {
			restorePlayer(p);
		}
		if (bossbar != null) {
			bossbar.addPlayer(p);
		}
	}

	public synchronized void onLeave(ServerPlayer p) {
		if (game != null && game.isParticipant(p)) {
			game.onLeave(p);
		}
	}

	// ------------------------------------------------------------------ HUD

	private void createBossbar() {
		bossbar = new ServerBossEvent(UUID.randomUUID(), Component.literal(info.name()), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			bossbar.addPlayer(p);
		}
	}

	private Objective objective() {
		Scoreboard sb = server.getScoreboard();
		Objective o = sb.getObjective("tukigames");
		if (o == null) {
			o = sb.addObjective("tukigames", ObjectiveCriteria.DUMMY, Component.literal("TukiGames"), ObjectiveCriteria.RenderType.INTEGER, true, null);
		}
		return o;
	}

	private void resetSidebar(String title) {
		Objective o = objective();
		o.setDisplayName(Component.literal("★ " + title + " ★").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
		server.getScoreboard().setDisplayObjective(DisplaySlot.SIDEBAR, o);
		setSidebar(Map.of());
	}

	private void setSidebar(Map<String, Integer> lines) {
		Scoreboard sb = server.getScoreboard();
		Objective o = objective();
		for (String old : new ArrayList<>(sidebarHolders)) {
			if (!lines.containsKey(old)) {
				sb.resetSinglePlayerScore(ScoreHolder.forNameOnly(old), o);
				sidebarHolders.remove(old);
			}
		}
		for (Map.Entry<String, Integer> e : lines.entrySet()) {
			sb.getOrCreatePlayerScore(ScoreHolder.forNameOnly(e.getKey()), o).set(e.getValue());
			sidebarHolders.add(e.getKey());
		}
	}

	public void showTournamentSidebar() {
		if (tournament.isEmpty()) {
			server.getScoreboard().setDisplayObjective(DisplaySlot.SIDEBAR, null);
			return;
		}
		resetSidebar("Torneo");
		Map<String, Integer> lines = new LinkedHashMap<>();
		for (Map.Entry<UUID, Integer> e : tournament.entrySet()) {
			lines.put(nameOf(e.getKey()), e.getValue());
		}
		setSidebar(lines);
	}

	public void hideSidebar() {
		server.getScoreboard().setDisplayObjective(DisplaySlot.SIDEBAR, null);
	}

	public void showTournament(List<ServerPlayer> to) {
		if (tournament.isEmpty()) {
			return;
		}
		List<Map.Entry<UUID, Integer>> list = new ArrayList<>(tournament.entrySet());
		list.sort(Map.Entry.<UUID, Integer>comparingByValue(Comparator.reverseOrder()));
		Fx.msg(to, Component.literal("━━━ Tabla del torneo ━━━").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
		int i = 1;
		for (Map.Entry<UUID, Integer> e : list) {
			Fx.msg(to, Component.literal(i++ + ". " + nameOf(e.getKey())).withStyle(ChatFormatting.WHITE)
				.append(Component.literal("  " + e.getValue() + " pts").withStyle(ChatFormatting.GOLD)));
		}
	}

	public void resetTournament() {
		tournament.clear();
		showTournamentSidebar();
	}
}
