package cl.itstuki.tukigames.game.games;

import cl.itstuki.tukigames.game.GameManager;
import cl.itstuki.tukigames.game.Minigame;
import cl.itstuki.tukigames.registry.ModBlocks;
import cl.itstuki.tukigames.registry.ModSounds;
import cl.itstuki.tukigames.util.Fx;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Base para los juegos de "adivina en el chat": un escenario frente a los jugadores,
 * rondas con tiempo, pistas y 3/2/1 puntos para los primeros en acertar.
 */
public abstract class QuizGame extends Minigame {
	protected interface Question {
		String answer();

		List<String> accepted();

		void show();

		void update(int elapsed, int total);

		void hide();

		/** Texto del actionbar (pistas). */
		Component hint(int elapsed, int total);
	}

	private static final int PAUSE = 20 * 4;
	protected final int rounds;
	protected final int roundTicks;
	protected Vec3 stage;
	private Question current;
	private int round;
	private int roundStart;
	private boolean paused = true;
	private int pauseUntil;
	private final List<UUID> correct = new ArrayList<>();

	protected QuizGame(GameManager gm, ServerLevel level, BlockPos origin, List<UUID> players, int param, int defaultRounds, int roundSeconds) {
		super(gm, level, origin, players, param);
		this.rounds = param <= 0 ? defaultRounds : Math.max(1, Math.min(50, param));
		this.roundTicks = roundSeconds * 20;
		this.timeLimit = 0;
	}

	/** null si ya no quedan preguntas. */
	protected abstract Question nextQuestion();

	@Override
	public void setup() {
		int x = origin.getX();
		int y = origin.getY();
		int z = origin.getZ();
		for (int dx = -6; dx <= 6; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				boolean edge = Math.abs(dx) == 6 || Math.abs(dz) == 3;
				arena.set(x + dx, y, z + dz, edge ? Blocks.GOLD_BLOCK.defaultBlockState() : ModBlocks.ARENA_BLOCK.defaultBlockState());
				if (edge) {
					for (int h = 1; h <= 3; h++) {
						arena.set(x + dx, y + h, z + dz, Blocks.BARRIER.defaultBlockState());
					}
				}
			}
		}
		for (int dx = -6; dx <= 6; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				arena.set(x + dx, y + 4, z + dz, Blocks.BARRIER.defaultBlockState());
			}
		}
		stage = new Vec3(x + 0.5, y + 3.5, z - 18.5);
		List<ServerPlayer> ps = players();
		for (int i = 0; i < ps.size(); i++) {
			int col = i % 9 - 4;
			int row = i / 9 % 3;
			teleport(ps.get(i), new Vec3(x + 0.5 + col, y + 1, z + 0.5 + row), 180F);
		}
	}

	@Override
	public void onStart() {
		pauseUntil = ticks + 10;
	}

	private void startRound() {
		if (round >= rounds) {
			finish(rankingByScore(), "¡Fin del quiz!");
			return;
		}
		current = nextQuestion();
		if (current == null) {
			finish(rankingByScore(), "¡Se acabaron las preguntas!");
			return;
		}
		round++;
		correct.clear();
		paused = false;
		roundStart = ticks;
		current.show();
		Fx.title(audience(), Fx.text("Ronda " + round + "/" + rounds, ChatFormatting.YELLOW, ChatFormatting.BOLD), Fx.text("¡Escribe tu respuesta en el chat!", ChatFormatting.GRAY));
		Fx.sound(audience(), SoundEvents.NOTE_BLOCK_PLING.value(), 1F, 1F);
	}

	private void endRound(String reason) {
		paused = true;
		pauseUntil = ticks + PAUSE;
		if (current != null) {
			Fx.msg(audience(), Component.literal(reason + " Respuesta: ").withStyle(ChatFormatting.YELLOW)
				.append(Component.literal(current.answer()).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
			current.hide();
		}
		Fx.sound(audience(), SoundEvents.NOTE_BLOCK_BELL.value(), 1F, 0.8F);
	}

	@Override
	public void tick() {
		for (ServerPlayer p : players()) {
			if (p.getY() < origin.getY() - 3) {
				teleport(p, new Vec3(origin.getX() + 0.5, origin.getY() + 1, origin.getZ() + 0.5), 180F);
			}
		}
		if (paused) {
			if (ticks >= pauseUntil) {
				startRound();
			}
			return;
		}
		int elapsed = ticks - roundStart;
		current.update(elapsed, roundTicks);
		if (ticks % 10 == 0) {
			for (ServerPlayer p : players()) {
				Fx.actionbar(p, correct.contains(p.getUUID())
					? Fx.text("✔ ¡Correcto! " + current.answer(), ChatFormatting.GREEN)
					: current.hint(elapsed, roundTicks));
			}
		}
		if (!players().isEmpty() && correct.size() >= players().size()) {
			endRound("¡Todos acertaron!");
		} else if (elapsed >= roundTicks) {
			endRound("¡Tiempo!");
		}
	}

	@Override
	public boolean onChat(ServerPlayer player, String message) {
		if (paused || current == null) {
			return false;
		}
		String guess = Fx.normalize(message);
		if (guess.isEmpty()) {
			return false;
		}
		boolean hit = false;
		boolean near = false;
		for (String a : current.accepted()) {
			String ans = Fx.normalize(a);
			if (ans.equals(guess)) {
				hit = true;
				break;
			}
			if (Fx.levenshtein(ans, guess) <= (ans.length() > 6 ? 2 : 1)) {
				near = true;
			}
		}
		if (correct.contains(player.getUUID())) {
			return hit;
		}
		if (hit) {
			correct.add(player.getUUID());
			int place = correct.size();
			int pts = place == 1 ? 3 : place == 2 ? 2 : 1;
			addScore(player, pts);
			gm.server().execute(() -> {
				Fx.msg(audience(), Component.literal("✔ " + player.getScoreboardName() + " acertó #" + place + " (+" + pts + ")").withStyle(ChatFormatting.GREEN));
				Fx.sound(player, ModSounds.CORRECT, 1F, 1F);
			});
			return true;
		}
		if (near) {
			gm.server().execute(() -> Fx.msg(player, "¡Casi! Revisa cómo lo escribiste.", ChatFormatting.YELLOW));
			return true;
		}
		return false;
	}

	@Override
	public void cleanup() {
		if (current != null) {
			current.hide();
		}
	}

	@Override
	public Component bossbarText() {
		if (paused || current == null) {
			return Component.literal(displayName() + "  ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
				.append(Component.literal(round >= rounds ? "¡Última ronda terminada!" : "Siguiente ronda...").withStyle(ChatFormatting.WHITE));
		}
		return Component.literal(displayName() + " · Ronda " + round + "/" + rounds + "  ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
			.append(Component.literal("⏱ " + Fx.time(roundTicks - (ticks - roundStart))).withStyle(ChatFormatting.WHITE));
	}

	@Override
	public float bossbarProgress() {
		return paused ? 1F : 1F - (ticks - roundStart) / (float) roundTicks;
	}

	/** Pista estándar: guiones con algunas letras reveladas según el tiempo. */
	protected static String letterHint(String answer, int elapsed, int total) {
		int reveal = elapsed > total * 3 / 4 ? 2 : elapsed > total / 2 ? 1 : 0;
		StringBuilder sb = new StringBuilder();
		int shown = 0;
		for (int i = 0; i < answer.length(); i++) {
			char c = answer.charAt(i);
			if (c == ' ') {
				sb.append("  ");
				continue;
			}
			boolean show = shown < reveal && (i == 0 || answer.charAt(i - 1) == ' ');
			if (show) {
				shown++;
			}
			sb.append(show ? Character.toUpperCase(c) : '_').append(' ');
		}
		return sb.toString().trim();
	}
}
