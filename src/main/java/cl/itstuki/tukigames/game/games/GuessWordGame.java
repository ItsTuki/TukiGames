package cl.itstuki.tukigames.game.games;

import cl.itstuki.tukigames.game.GameManager;
import cl.itstuki.tukigames.game.Minigame;
import cl.itstuki.tukigames.registry.ModBlocks;
import cl.itstuki.tukigames.registry.ModSounds;
import cl.itstuki.tukigames.util.Fx;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Adivina la Palabra: por turnos, un jugador construye una palabra secreta y los demás la adivinan en el chat.
 * Las letras se van revelando con el tiempo. Puntos para quien adivina rápido y para el constructor.
 */
public class GuessWordGame extends Minigame {
	private static final int HALF = 7;
	private static final int PAUSE = 20 * 5;
	private final int roundTicks;
	private final List<UUID> order = new ArrayList<>();
	private final List<String> words = new ArrayList<>();
	private final Set<UUID> guessed = new HashSet<>();
	private BoundingBox plot;
	private int round = -1;
	private int roundStart;
	private boolean paused = true;
	private int pauseUntil;
	private UUID builder;
	private String word = "";
	private boolean[] revealed = new boolean[0];

	public GuessWordGame(GameManager gm, ServerLevel level, BlockPos origin, List<UUID> players, int param) {
		super(gm, level, origin, players, param);
		this.roundTicks = 20 * (param <= 0 ? 90 : Math.max(30, Math.min(300, param)));
		this.timeLimit = 0;
		order.addAll(players);
		Collections.shuffle(order, new java.util.Random(random.nextLong()));
		while (order.size() > 8) {
			order.remove(order.size() - 1);
		}
		words.addAll(WordLists.BUILD_WORDS);
		Collections.shuffle(words, new java.util.Random(random.nextLong()));
	}

	@Override
	public String displayName() {
		return "Adivina la Palabra";
	}

	@Override
	public String howToPlay() {
		return "Por turnos, uno construye una palabra secreta. Los demás escriben en el chat lo que creen que es. "
			+ "¡Mientras más rápido adivines, más puntos!";
	}

	@Override
	public void setup() {
		int x = origin.getX();
		int y = origin.getY();
		int z = origin.getZ();
		plot = new BoundingBox(x - HALF, y + 1, z - HALF, x + HALF, y + 16, z + HALF);
		arena.snapshot(plot);
		BlockState floor = Blocks.CONCRETE.pick(net.minecraft.world.item.DyeColor.WHITE).defaultBlockState();
		BlockState walk = ModBlocks.ARENA_BLOCK.defaultBlockState();
		BlockState barrier = Blocks.BARRIER.defaultBlockState();
		for (int dx = -12; dx <= 12; dx++) {
			for (int dz = -12; dz <= 12; dz++) {
				int cheb = Math.max(Math.abs(dx), Math.abs(dz));
				if (cheb <= HALF) {
					arena.set(x + dx, y, z + dz, floor);
				} else if (cheb == HALF + 1) {
					arena.set(x + dx, y, z + dz, Blocks.GOLD_BLOCK.defaultBlockState());
					for (int h = 1; h <= 3; h++) {
						arena.set(x + dx, y + h, z + dz, barrier);
					}
				} else if (cheb <= 12) {
					arena.set(x + dx, y, z + dz, walk);
					if (cheb == 12) {
						for (int h = 1; h <= 2; h++) {
							arena.set(x + dx, y + h, z + dz, barrier);
						}
					}
				}
			}
		}
		List<ServerPlayer> ps = players();
		for (int i = 0; i < ps.size(); i++) {
			teleport(ps.get(i), ringSpot(i, ps.size()), 0);
		}
	}

	private Vec3 ringSpot(int i, int n) {
		double a = Math.PI * 2 * i / Math.max(1, n);
		return new Vec3(origin.getX() + 0.5 + Math.cos(a) * 10.5, origin.getY() + 1, origin.getZ() + 0.5 + Math.sin(a) * 10.5);
	}

	@Override
	public void onStart() {
		pauseUntil = ticks + 20;
	}

	private void startRound() {
		round++;
		if (round >= order.size() || words.isEmpty()) {
			finish(rankingByScore(), "¡Fin de las rondas!");
			return;
		}
		builder = order.get(round);
		ServerPlayer b = gm.server().getPlayerList().getPlayer(builder);
		if (b == null) {
			startRound();
			return;
		}
		word = words.remove(0);
		revealed = new boolean[word.length()];
		for (int i = 0; i < word.length(); i++) {
			revealed[i] = word.charAt(i) == ' ';
		}
		guessed.clear();
		paused = false;
		roundStart = ticks;
		arena.clear(plot);

		b.setGameMode(GameType.CREATIVE);
		b.getInventory().clearContent();
		teleport(b, new Vec3(origin.getX() + 0.5, origin.getY() + 1, origin.getZ() + 0.5), 0);
		Fx.title(b, Fx.text(word.toUpperCase(), ChatFormatting.GOLD, ChatFormatting.BOLD), Fx.text("¡Constrúyelo! No escribas la palabra", ChatFormatting.GRAY), 5, 70, 10);
		Fx.sound(b, SoundEvents.NOTE_BLOCK_PLING.value(), 1F, 1.2F);
		List<ServerPlayer> ps = players();
		for (int i = 0; i < ps.size(); i++) {
			ServerPlayer p = ps.get(i);
			if (p != b) {
				p.setGameMode(GameType.ADVENTURE);
				teleport(p, ringSpot(i, ps.size()), p.getYRot());
				Fx.title(p, Fx.text("Ronda " + (round + 1) + "/" + order.size(), ChatFormatting.YELLOW, ChatFormatting.BOLD),
					Fx.text(b.getScoreboardName() + " está construyendo... ¡adivina en el chat!", ChatFormatting.GRAY), 5, 60, 10);
			}
		}
	}

	private void endRound(String reason) {
		paused = true;
		pauseUntil = ticks + PAUSE;
		Fx.msg(audience(), Component.literal(reason + " La palabra era: ").withStyle(ChatFormatting.YELLOW)
			.append(Component.literal(word.toUpperCase()).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
		Fx.sound(audience(), SoundEvents.NOTE_BLOCK_BELL.value(), 1F, 0.8F);
		ServerPlayer b = builder == null ? null : gm.server().getPlayerList().getPlayer(builder);
		if (b != null) {
			b.setGameMode(GameType.ADVENTURE);
			b.getInventory().clearContent();
			teleport(b, ringSpot(0, 1), 0);
		}
	}

	private String hint() {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < word.length(); i++) {
			char c = word.charAt(i);
			sb.append(c == ' ' ? "   " : revealed[i] ? Character.toUpperCase(c) + " " : "_ ");
		}
		return sb.toString().trim();
	}

	private void revealRandomLetter() {
		List<Integer> hidden = new ArrayList<>();
		for (int i = 0; i < revealed.length; i++) {
			if (!revealed[i]) {
				hidden.add(i);
			}
		}
		if (hidden.size() > 1) {
			revealed[hidden.get(random.nextInt(hidden.size()))] = true;
		}
	}

	@Override
	public void tick() {
		if (paused) {
			if (ticks >= pauseUntil) {
				startRound();
			}
			return;
		}
		int elapsed = ticks - roundStart;
		if (elapsed == roundTicks / 2 || elapsed == roundTicks * 3 / 4) {
			revealRandomLetter();
			Fx.sound(audience(), SoundEvents.NOTE_BLOCK_CHIME.value(), 0.7F, 1.5F);
		}
		ServerPlayer b = gm.server().getPlayerList().getPlayer(builder);
		if (b == null) {
			endRound("El constructor se fue.");
			return;
		}
		// Mantiene al constructor dentro de su parcela y al resto fuera.
		if (Math.abs(b.getX() - origin.getX() - 0.5) > HALF + 0.5 || Math.abs(b.getZ() - origin.getZ() - 0.5) > HALF + 0.5
			|| b.getY() > origin.getY() + 17 || b.getY() < origin.getY()) {
			teleport(b, new Vec3(origin.getX() + 0.5, origin.getY() + 1, origin.getZ() + 0.5), b.getYRot());
		}
		List<ServerPlayer> ps = players();
		for (int i = 0; i < ps.size(); i++) {
			ServerPlayer p = ps.get(i);
			if (p == b) {
				if (ticks % 10 == 0) {
					Fx.actionbar(p, Fx.text("Construye: " + word.toUpperCase() + "   ⏱ " + Fx.time(roundTicks - elapsed), ChatFormatting.GOLD));
				}
				continue;
			}
			if ((Math.abs(p.getX() - origin.getX() - 0.5) < HALF + 1.5 && Math.abs(p.getZ() - origin.getZ() - 0.5) < HALF + 1.5)
				|| p.getY() < origin.getY() - 3) {
				teleport(p, ringSpot(i, ps.size()), p.getYRot());
			}
			if (ticks % 10 == 0) {
				Component bar = guessed.contains(p.getUUID())
					? Fx.text("✔ ¡Adivinaste! " + word.toUpperCase(), ChatFormatting.GREEN)
					: Fx.text(hint() + "   (" + word.replace(" ", "").length() + " letras)", ChatFormatting.WHITE);
				Fx.actionbar(p, bar);
			}
		}
		int guessers = Math.max(0, players().size() - 1);
		if (guessers > 0 && guessed.size() >= guessers) {
			endRound("¡Todos adivinaron!");
		} else if (elapsed >= roundTicks) {
			endRound("¡Se acabó el tiempo!");
		}
	}

	@Override
	public boolean onChat(ServerPlayer player, String message) {
		if (paused || word.isEmpty()) {
			return false;
		}
		String guess = Fx.normalize(message);
		String answer = Fx.normalize(word);
		if (player.getUUID().equals(builder)) {
			if (guess.contains(answer)) {
				Fx.msg(player, "¡No puedes escribir la palabra!", ChatFormatting.RED);
				return true;
			}
			return false;
		}
		if (guessed.contains(player.getUUID())) {
			// Los que ya adivinaron no pueden soplar la respuesta.
			return guess.contains(answer);
		}
		if (guess.equals(answer)) {
			guessed.add(player.getUUID());
			int points = Math.max(1, 5 - guessed.size() + 1);
			addScore(player, points);
			ServerPlayer b = gm.server().getPlayerList().getPlayer(builder);
			if (b != null) {
				addScore(b, 2);
			}
			gm.server().execute(() -> {
				Fx.msg(audience(), Component.literal("✔ " + player.getScoreboardName() + " adivinó la palabra (+" + points + ")").withStyle(ChatFormatting.GREEN));
				Fx.sound(player, ModSounds.CORRECT, 1F, 1F);
			});
			return true;
		}
		int dist = Fx.levenshtein(guess, answer);
		if (dist <= (answer.length() > 6 ? 2 : 1)) {
			gm.server().execute(() -> Fx.msg(player, "¡Casi! \"" + message + "\" está muy cerca.", ChatFormatting.YELLOW));
			return true;
		}
		return false;
	}

	private boolean insidePlot(BlockPos pos) {
		return plot != null && plot.isInside(pos);
	}

	@Override
	public InteractionResult onUseBlock(ServerPlayer player, BlockHitResult hit, ItemStack held) {
		if (player.getUUID().equals(builder) && !paused) {
			BlockPos target = hit.getBlockPos().relative(hit.getDirection());
			return insidePlot(target) || insidePlot(hit.getBlockPos()) ? InteractionResult.PASS : InteractionResult.FAIL;
		}
		return InteractionResult.FAIL;
	}

	@Override
	public boolean allowBreak(ServerPlayer player, BlockPos pos, BlockState state) {
		return player.getUUID().equals(builder) && !paused && insidePlot(pos);
	}

	@Override
	public Component bossbarText() {
		if (paused || builder == null) {
			return Component.literal("Adivina la Palabra  ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
				.append(Component.literal("Preparando la siguiente ronda...").withStyle(ChatFormatting.WHITE));
		}
		return Component.literal("Ronda " + (round + 1) + "/" + order.size() + "  ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
			.append(Component.literal("Construye " + nameOf(builder) + " · ⏱ " + Fx.time(roundTicks - (ticks - roundStart))).withStyle(ChatFormatting.WHITE));
	}

	@Override
	public float bossbarProgress() {
		return paused ? 1F : 1F - (ticks - roundStart) / (float) roundTicks;
	}
}
