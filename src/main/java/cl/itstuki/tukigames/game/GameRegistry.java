package cl.itstuki.tukigames.game;

import cl.itstuki.tukigames.game.games.BuildBattleGame;
import cl.itstuki.tukigames.game.games.GuessBlockGame;
import cl.itstuki.tukigames.game.games.GuessMobGame;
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

	public record Info(String id, String name, int minPlayers, Placement placement, String paramHelp, String description, Factory factory) {
	}

	public static final Map<String, Info> GAMES = new LinkedHashMap<>();

	static {
		add(new Info("tntrun", "TNT Run", 1, Placement.SKY, "capas (1-5)", "El suelo se cae bajo tus pies. Último en pie gana.", TntRunGame::new));
		add(new Info("sumo", "Sumo", 2, Placement.SKY, "radio de la plataforma", "Empuja a todos fuera con el Palo Empujador.", SumoGame::new));
		add(new Info("parkour", "Carrera Parkour", 1, Placement.SKY, "cantidad de saltos", "Carrera con checkpoints. Primero en la meta gana.", ParkourGame::new));
		add(new Info("escondite", "Escondite (Prop Hunt)", 2, Placement.LOCAL, "radio de la zona", "Disfrázate de bloque. Se juega donde estás parado.", PropHuntGame::new));
		add(new Info("adivinapalabra", "Adivina la Palabra", 2, Placement.SKY, "segundos por ronda", "Uno construye una palabra secreta, el resto adivina.", GuessWordGame::new));
		add(new Info("buildbattle", "Build Battle", 1, Placement.SKY, "minutos para construir", "Construyan un tema y voten la mejor obra.", BuildBattleGame::new));
		add(new Info("murder", "Murder Mystery", 2, Placement.LOCAL, "radio de la zona", "Asesino secreto, detective y monedas. Se juega donde estás.", MurderMysteryGame::new));
		add(new Info("adivinabloque", "Adivina el Bloque", 1, Placement.SKY, "cantidad de rondas", "Un bloque gigante se va alejando. ¿Cuál es?", GuessBlockGame::new));
		add(new Info("adivinamob", "Adivina el Mob", 1, Placement.SKY, "cantidad de rondas", "Silueta, sonido y revelación. ¿Qué mob es?", GuessMobGame::new));
	}

	private static void add(Info info) {
		GAMES.put(info.id(), info);
	}

	private GameRegistry() {
	}
}
