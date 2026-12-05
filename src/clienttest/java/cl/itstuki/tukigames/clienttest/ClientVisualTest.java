package cl.itstuki.tukigames.clienttest;

import cl.itstuki.tukigames.client.TukiGamesMenuScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;

/**
 * Prueba visual del cliente: abre un mundo, dibuja todos los mobs, los trajes, los ítems en mano,
 * el menú y un par de minijuegos, y guarda capturas en run-clienttest/screenshots.
 * Si algo no tiene renderer o falla al dibujarse, el juego se cae y la prueba falla.
 */
public class ClientVisualTest implements FabricClientGameTest {
	private static final String[] MOBS = {"watcher", "glitch_double", "screaming_chicken", "pinguinini", "sapito_sandiatti",
		"stretched_chicken", "grin_cube", "quiltro", "pudu"};

	@Override
	public void runTest(ClientGameTestContext ctx) {
		try (TestSingleplayerContext world = ctx.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			server.runCommand("gamerule advance_time false");
			server.runCommand("gamerule spawn_mobs false");
			server.runCommand("time set noon");
			server.runCommand("weather clear");
			server.runCommand("gamemode creative @a");
			server.runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 15");
			ctx.waitTicks(40);

			// 1) Todos los mobs en fila frente a la cámara.
			for (int i = 0; i < MOBS.length; i++) {
				int x = (i - MOBS.length / 2) * 2;
				server.runCommand("execute as @a at @s run summon tukigames:" + MOBS[i] + " ~" + x + " ~ ~7 {NoAI:1b,Rotation:[180f,0f]}");
			}
			ctx.waitTicks(60);
			ctx.takeScreenshot("tukigames-mobs");

			// 2) Ítems en la barra de acceso rápido.
			String[] hotbar = {"fidget_spinner", "trompo", "completo", "empanada", "volantin", "panuelo", "game_remote", "cursed_mirror", "pop_it"};
			for (int i = 0; i < hotbar.length; i++) {
				server.runCommand("item replace entity @a hotbar." + i + " with tukigames:" + hotbar[i]);
			}
			ctx.waitTicks(10);
			ctx.takeScreenshot("tukigames-hotbar");

			// 3) Traje de huaso visto en tercera persona.
			server.runCommand("kill @e[type=!player]");
			ctx.waitTicks(30);
			int left = server.computeOnServer(srv -> {
				int n = 0;
				for (var e : srv.overworld().getAllEntities()) {
					if (e.isAlive() && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals("tukigames")) {
						n++;
					}
				}
				return n;
			});
			if (left > 0) {
				throw new AssertionError("/kill no eliminó " + left + " mobs de TukiGames");
			}
			server.runCommand("item replace entity @a armor.head with tukigames:chupalla");
			server.runCommand("item replace entity @a armor.chest with tukigames:huaso_manta");
			server.runCommand("item replace entity @a armor.legs with tukigames:huaso_pantalon");
			server.runCommand("item replace entity @a armor.feet with tukigames:huaso_botas");
			ctx.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			ctx.waitTicks(20);
			ctx.takeScreenshot("tukigames-huaso");

			// 4) Traje de huasa.
			server.runCommand("item replace entity @a armor.head with minecraft:air");
			server.runCommand("item replace entity @a armor.chest with tukigames:huasa_vestido");
			server.runCommand("item replace entity @a armor.legs with tukigames:huasa_falda");
			server.runCommand("item replace entity @a armor.feet with tukigames:huasa_zapatos");
			ctx.waitTicks(20);
			ctx.takeScreenshot("tukigames-huasa");
			ctx.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));

			// 5) Menú.
			ctx.setScreen(TukiGamesMenuScreen::new);
			ctx.waitTicks(10);
			ctx.takeScreenshot("tukigames-menu");
			ctx.setScreen(() -> null);

			// 6) Minijuegos con visuales especiales.
			server.runCommand("tg iniciar adivinamob 2");
			ctx.waitTicks(5);
			if (server.computeOnServer(srv -> cl.itstuki.tukigames.game.GameManager.get(srv).game() == null)) {
				throw new AssertionError("Adivina el Mob no se inició");
			}
			ctx.waitTicks(100 + 60);
			ctx.takeScreenshot("tukigames-adivinamob-silueta");
			ctx.waitTicks(400);
			ctx.takeScreenshot("tukigames-adivinamob-revelado");
			server.runCommand("tg detener");
			ctx.waitTicks(20);

			server.runCommand("tg iniciar adivinabloque 1");
			ctx.waitTicks(100 + 100);
			ctx.takeScreenshot("tukigames-adivinabloque");
			server.runCommand("tg detener");
			ctx.waitTicks(20);

			server.runCommand("tg iniciar tntrun");
			ctx.waitTicks(120);
			ctx.takeScreenshot("tukigames-tntrun");
			server.runCommand("tg detener");
			ctx.waitTicks(20);
		}
	}
}
