package cl.itstuki.tukigames;

/** Puentes que el lado cliente rellena (el código común no puede tocar clases del cliente). */
public final class TukiGamesHooks {
	/** Abre el menú de TukiGames. En el servidor no hace nada. */
	public static Runnable openMenu = () -> {
	};

	private TukiGamesHooks() {
	}
}
