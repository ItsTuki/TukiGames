package cl.itstuki.tukigames.client;

import cl.itstuki.tukigames.game.GameRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Menú de TukiGames: inicia minijuegos, detiene la partida, muestra el torneo y activa el modo cámara
 * sin escribir comandos. Por dentro manda los mismos comandos /tg, así que respeta los permisos del servidor.
 */
public class TukiGamesMenuScreen extends Screen {
	private static boolean cameraMode;
	private EditBox paramBox;

	public TukiGamesMenuScreen() {
		super(Component.literal("TukiGames"));
	}

	@Override
	protected void init() {
		int cols = 3;
		int bw = 124;
		int bh = 20;
		int gap = 6;
		int totalW = cols * bw + (cols - 1) * gap;
		int left = (this.width - totalW) / 2;
		int top = Math.max(36, this.height / 2 - 100);

		List<GameRegistry.Info> games = new ArrayList<>(GameRegistry.GAMES.values());
		for (int i = 0; i < games.size(); i++) {
			GameRegistry.Info gi = games.get(i);
			int x = left + (i % cols) * (bw + gap);
			int y = top + (i / cols) * (bh + gap);
			Component tip = Component.literal(gi.name()).withStyle(ChatFormatting.GOLD)
				.append(Component.literal("\n" + gi.description()).withStyle(ChatFormatting.WHITE))
				.append(Component.literal("\nMín. " + gi.minPlayers() + " jugadores · parámetro: " + gi.paramHelp()).withStyle(ChatFormatting.GRAY));
			this.addRenderableWidget(Button.builder(Component.literal(gi.name()), b -> startGame(gi.id()))
				.bounds(x, y, bw, bh).tooltip(Tooltip.create(tip)).build());
		}

		int rowY = top + 3 * (bh + gap) + 8;
		paramBox = new EditBox(this.font, left, rowY, bw, bh, Component.literal("Parámetro"));
		paramBox.setHint(Component.literal("Parámetro (opcional)").withStyle(ChatFormatting.DARK_GRAY));
		paramBox.setMaxLength(3);
		paramBox.setTooltip(Tooltip.create(Component.literal("Número opcional: capas, radio, minutos o rondas según el juego.")));
		this.addRenderableWidget(paramBox);
		this.addRenderableWidget(Button.builder(Component.literal("🎲 Aleatorio"), b -> run("tg aleatorio"))
			.bounds(left + bw + gap, rowY, bw, bh).tooltip(Tooltip.create(Component.literal("Empieza un minijuego al azar"))).build());
		this.addRenderableWidget(Button.builder(Component.literal("⏹ Detener partida"), b -> run("tg detener"))
			.bounds(left + 2 * (bw + gap), rowY, bw, bh).tooltip(Tooltip.create(Component.literal("Corta la partida y restaura todo"))).build());

		int row2 = rowY + bh + gap;
		this.addRenderableWidget(Button.builder(Component.literal("🏆 Ver torneo"), b -> run("tg puntos"))
			.bounds(left, row2, bw, bh).build());
		this.addRenderableWidget(Button.builder(cameraLabel(), b -> {
			cameraMode = !cameraMode;
			String me = Minecraft.getInstance().player != null ? Minecraft.getInstance().player.getScoreboardName() : "@s";
			sendCommand((cameraMode ? "tg excluir " : "tg incluir ") + me);
			b.setMessage(cameraLabel());
		}).bounds(left + bw + gap, row2, bw, bh)
			.tooltip(Tooltip.create(Component.literal("Modo cámara: no participas en las partidas (ideal para grabar)"))).build());
		this.addRenderableWidget(Button.builder(Component.literal("♻ Reiniciar torneo"), b -> run("tg puntos reiniciar"))
			.bounds(left + 2 * (bw + gap), row2, bw, bh).build());

		this.addRenderableWidget(Button.builder(Component.literal("Cerrar"), b -> this.onClose())
			.bounds(this.width / 2 - 50, row2 + bh + gap + 6, 100, bh).build());
	}

	private static Component cameraLabel() {
		return Component.literal("🎥 Modo cámara: " + (cameraMode ? "SÍ" : "NO"));
	}

	private void startGame(String id) {
		String p = paramBox == null ? "" : paramBox.getValue().trim();
		run("tg iniciar " + id + (p.matches("\\d{1,3}") ? " " + p : ""));
	}

	private void run(String command) {
		sendCommand(command);
		this.onClose();
	}

	private static void sendCommand(String command) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.getConnection() != null) {
			mc.getConnection().sendCommand(command);
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractRenderState(graphics, mouseX, mouseY, a);
		int top = Math.max(36, this.height / 2 - 100);
		graphics.centeredText(this.font, "★ TukiGames ★", this.width / 2, top - 26, 0xFFFFC107);
		graphics.centeredText(this.font, "Elige un minijuego · pasa el mouse para ver de qué se trata", this.width / 2, top - 13, 0xFFBBBBBB);
		graphics.centeredText(this.font, "Iniciar y detener requieren ser OP · tecla G para abrir este menú", this.width / 2,
			this.height - 14, 0xFF888888);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
