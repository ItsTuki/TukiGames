package cl.itstuki.tukigames.game;

import cl.itstuki.tukigames.game.games.BuildBattleGame;
import cl.itstuki.tukigames.game.games.GuessBlockGame;
import cl.itstuki.tukigames.game.games.GuessModGame;
import cl.itstuki.tukigames.game.games.GuessWordGame;
import cl.itstuki.tukigames.game.games.MurderMysteryGame;
import cl.itstuki.tukigames.game.games.ParkourGame;
import cl.itstuki.tukigames.game.games.PropHuntGame;
import cl.itstuki.tukigames.game.games.SumoGame;
import cl.itstuki.tukigames.game.games.TntRunGame;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public final class GameRegistry {
	public interface Factory {
		Minigame create(GameManager gm, ServerLevel level, BlockPos origin, List<UUID> players, int param);
	}

	/** SKY = la arena se genera en el cielo sobre quien lo inicia. LOCAL = se juega donde estás parado. */
	public enum Placement { SKY, LOCAL }

	public record Info(String id, String name, int minPlayers, Placement placement, String paramHelp, Factory factory) {
	}

	public static final Map<String, Info> GAMES = new LinkedHashMap<>();

	static {
		add(new Info("tntrun", "TNT Run", 1, Placement.SKY, "capas (1-5)", TntRunGame::new));
		add(new Info("sumo", "Sumo", 2, Placement.SKY, "radio de la plataforma", SumoGame::new));
		add(new Info("parkour", "Carrera Parkour", 1, Placement.SKY, "cantidad de saltos", ParkourGame::new));
		add(new Info("escondite", "Escondite (Prop Hunt)", 2, Placement.LOCAL, "radio de la zona", PropHuntGame::new));
		add(new Info("adivinapalabra", "Adivina la Palabra", 2, Placement.SKY, "segundos por ronda", GuessWordGame::new));
		add(new Info("buildbattle", "Build Battle", 1, Placement.SKY, "minutos para construir", BuildBattleGame::new));
		add(new Info("murder", "Murder Mystery", 2, Placement.LOCAL, "radio de la zona", MurderMysteryGame::new));
		add(new Info("adivinabloque", "Adivina el Bloque", 1, Placement.SKY, "cantidad de rondas", GuessBlockGame::new));
		add(new Info("adivinamod", "Adivina el Mod", 1, Placement.SKY, "cantidad de rondas", GuessModGame::new));
	}

	private static void add(Info info) {
		GAMES.put(info.id(), info);
	}

	private GameRegistry() {
	}
}
