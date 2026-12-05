package cl.itstuki.tukigames.game;

import cl.itstuki.tukigames.util.Fx;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class GameCommands {
	public static void init() {
		CommandRegistrationCallback.EVENT.register((dispatcher, ctx, selection) -> register(dispatcher));
	}

	private static void register(CommandDispatcher<CommandSourceStack> d) {
		LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("tg")
			.executes(GameCommands::help)
			.then(Commands.literal("ayuda").executes(GameCommands::help))
			.then(Commands.literal("juegos").executes(GameCommands::list))
			.then(Commands.literal("iniciar")
				.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
				.then(Commands.argument("juego", StringArgumentType.word())
					.suggests((c, b) -> SharedSuggestionProvider.suggest(GameRegistry.GAMES.keySet(), b))
					.executes(c -> start(c, StringArgumentType.getString(c, "juego"), 0))
					.then(Commands.argument("parametro", IntegerArgumentType.integer(1, 500))
						.executes(c -> start(c, StringArgumentType.getString(c, "juego"), IntegerArgumentType.getInteger(c, "parametro"))))))
			.then(Commands.literal("aleatorio")
				.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
				.executes(c -> {
					List<String> ids = new ArrayList<>(GameRegistry.GAMES.keySet());
					return start(c, ids.get(c.getSource().getLevel().getRandom().nextInt(ids.size())), 0);
				}))
			.then(Commands.literal("detener")
				.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
				.executes(c -> {
					GameManager gm = GameManager.get(c.getSource().getServer());
					if (gm.game() == null) {
						c.getSource().sendFailure(Component.literal("No hay ninguna partida en curso."));
						return 0;
					}
					gm.stop(true);
					return 1;
				}))
			.then(Commands.literal("puntos")
				.executes(c -> {
					GameManager gm = GameManager.get(c.getSource().getServer());
					if (gm.tournament().isEmpty()) {
						c.getSource().sendSuccess(() -> Fx.prefixed(Component.literal("Todavía no hay puntos en el torneo.")), false);
					} else {
						gm.showTournament(List.of(c.getSource().getPlayerOrException()));
					}
					return 1;
				})
				.then(Commands.literal("reiniciar")
					.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
					.executes(c -> {
						GameManager.get(c.getSource().getServer()).resetTournament();
						c.getSource().sendSuccess(() -> Fx.prefixed(Component.literal("Torneo reiniciado.")), true);
						return 1;
					}))
				.then(Commands.literal("ocultar")
					.executes(c -> {
						GameManager.get(c.getSource().getServer()).hideSidebar();
						return 1;
					})))
			.then(Commands.literal("excluir")
				.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
				.then(Commands.argument("jugador", EntityArgument.player())
					.executes(c -> exclude(c, true))))
			.then(Commands.literal("incluir")
				.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
				.then(Commands.argument("jugador", EntityArgument.player())
					.executes(c -> exclude(c, false))));
		d.register(root);
		d.register(Commands.literal("minijuegos").redirect(d.getRoot().getChild("tg")));
	}

	private static int start(CommandContext<CommandSourceStack> c, String id, int param) throws CommandSyntaxException {
		// Desde un jugador: él es el anfitrión. Desde la consola o un bloque de comandos: el jugador más cercano.
		ServerPlayer host = c.getSource().getPlayer();
		if (host == null) {
			var pos = c.getSource().getPosition();
			host = c.getSource().getLevel().players().stream()
				.min(java.util.Comparator.comparingDouble(p -> p.distanceToSqr(pos)))
				.orElse(null);
		}
		if (host == null) {
			c.getSource().sendFailure(Fx.prefixed(Component.literal("No hay jugadores conectados para iniciar la partida.")));
			return 0;
		}
		String error = GameManager.get(c.getSource().getServer()).start(id.toLowerCase(java.util.Locale.ROOT), host, param);
		if (error != null) {
			c.getSource().sendFailure(Fx.prefixed(Component.literal(error)));
			return 0;
		}
		return 1;
	}

	private static int exclude(CommandContext<CommandSourceStack> c, boolean exclude) throws CommandSyntaxException {
		ServerPlayer p = EntityArgument.getPlayer(c, "jugador");
		GameManager gm = GameManager.get(c.getSource().getServer());
		if (exclude) {
			gm.excluded().add(p.getUUID());
		} else {
			gm.excluded().remove(p.getUUID());
		}
		String msg = p.getScoreboardName() + (exclude ? " no jugará (modo cámara)." : " vuelve a jugar.");
		c.getSource().sendSuccess(() -> Fx.prefixed(Component.literal(msg)), true);
		return 1;
	}

	private static int list(CommandContext<CommandSourceStack> c) {
		CommandSourceStack s = c.getSource();
		s.sendSuccess(() -> Fx.prefixed(Component.literal("Minijuegos disponibles:").withStyle(ChatFormatting.GOLD)), false);
		for (GameRegistry.Info gi : GameRegistry.GAMES.values()) {
			Component line = Component.literal(" • ").withStyle(ChatFormatting.DARK_GRAY)
				.append(Component.literal(gi.id()).withStyle(ChatFormatting.AQUA))
				.append(Component.literal(" — " + gi.name()).withStyle(ChatFormatting.WHITE))
				.append(Component.literal(" (mín. " + gi.minPlayers() + ", parámetro: " + gi.paramHelp() + ")").withStyle(ChatFormatting.GRAY));
			s.sendSuccess(() -> line, false);
		}
		return 1;
	}

	private static int help(CommandContext<CommandSourceStack> c) {
		String[] lines = {
			"/tg juegos — lista de minijuegos",
			"/tg iniciar <juego> [parámetro] — empieza una partida",
			"/tg aleatorio — empieza un minijuego al azar",
			"/tg detener — corta la partida y restaura todo",
			"/tg puntos [reiniciar|ocultar] — tabla del torneo",
			"/tg excluir <jugador> — modo cámara (no juega)",
			"/tg incluir <jugador> — vuelve a jugar"
		};
		c.getSource().sendSuccess(() -> Fx.prefixed(Component.literal("Comandos:").withStyle(ChatFormatting.GOLD)), false);
		for (String l : lines) {
			c.getSource().sendSuccess(() -> Component.literal("  " + l).withStyle(ChatFormatting.YELLOW), false);
		}
		return 1;
	}

	private GameCommands() {
	}
}
