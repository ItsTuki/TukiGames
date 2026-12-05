package cl.itstuki.tukigames.smoketest;

import cl.itstuki.tukigames.game.GameManager;
import cl.itstuki.tukigames.game.GameRegistry;
import cl.itstuki.tukigames.game.Minigame;
import cl.itstuki.tukigames.game.games.BuildBattleGame;
import cl.itstuki.tukigames.game.games.MurderMysteryGame;
import cl.itstuki.tukigames.game.games.PropHuntGame;
import cl.itstuki.tukigames.registry.ModEntities;
import cl.itstuki.tukigames.registry.ModItems;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Prueba automática: juega cada minijuego con jugadores simulados y revisa que no explote nada. */
public class SmokeTest implements ModInitializer {
	private static final Logger LOG = LoggerFactory.getLogger("SmokeTest");
	private final List<ServerPlayer> players = new ArrayList<>();
	private final List<String> games = new ArrayList<>(GameRegistry.GAMES.keySet());
	private int tick;
	private int gameIndex = -1;
	private int gameTick;
	private int failures;
	private BlockPos checkPos;

	@Override
	public void onInitialize() {
		ServerTickEvents.END_SERVER_TICK.register(this::onTick);
	}

	private void onTick(MinecraftServer server) {
		tick++;
		try {
			step(server);
		} catch (Throwable t) {
			failures++;
			LOG.error("SMOKE FALLÓ en {} (tick {})", gameIndex >= 0 && gameIndex < games.size() ? games.get(gameIndex) : "setup", gameTick, t);
			GameManager.get(server).stop(false);
			gameTick = 10_000;
		}
	}

	private void step(MinecraftServer server) {
		ServerLevel level = server.overworld();
		if (tick == 40) {
			for (int i = 0; i < 4; i++) {
				GameProfile profile = new GameProfile(UUID.randomUUID(), "Tester" + i);
				CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
				ServerPlayer p = new ServerPlayer(server, level, profile, cookie.clientInformation());
				Connection connection = new Connection(PacketFlow.SERVERBOUND);
				new EmbeddedChannel(connection);
				server.getPlayerList().placeNewPlayer(connection, p, cookie);
				p.teleportTo(level, 0.5 + i, -60, 0.5, Set.of(), 0, 0, true);
				players.add(p);
			}
			LOG.info("SMOKE: {} jugadores simulados listos", players.size());
			testItemsAndMobs(level);
			return;
		}
		if (tick == 110) {
			// Los mobs ya se probaron; se eliminan para que el pollo no le robe ítems a los testers.
			int n = 0;
			for (Entity e : level.getAllEntities()) {
				if (net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals("tukigames")) {
					LOG.info("SMOKE: mob {} siguió vivo 70 ticks en {}", e.getType(), e.blockPosition());
					e.discard();
					n++;
				}
			}
			LOG.info("SMOKE: {} mobs retirados", n);
		}
		if (tick < 120) {
			return;
		}
		GameManager gm = GameManager.get(server);
		if (gameIndex < 0 || gameTick >= 10_000 || (gameTick > 60 && gm.game() == null)) {
			if (gameIndex >= 0) {
				verifyRestored(level);
			}
			gameIndex++;
			gameTick = 0;
			if (gameIndex >= games.size()) {
				LOG.info("SMOKE TERMINADO: {} fallas", failures);
				LOG.info(failures == 0 ? "SMOKE TEST OK" : "SMOKE TEST CON ERRORES");
				server.halt(false);
				return;
			}
			String id = games.get(gameIndex);
			for (ServerPlayer p : players) {
				p.teleportTo(level, 0.5 + players.indexOf(p), -60, 0.5, Set.of(), 0, 0, true);
				p.getInventory().setItem(0, new ItemStack(Blocks.DIAMOND_BLOCK));
			}
			String err = gm.start(id, players.get(0), id.equals("buildbattle") ? 1 : 0);
			if (err != null) {
				failures++;
				LOG.error("SMOKE: no se pudo iniciar {}: {}", id, err);
				gameTick = 10_000;
				return;
			}
			BlockPos under = players.get(0).blockPosition().below();
			boolean sky = GameRegistry.GAMES.get(id).placement() == GameRegistry.Placement.SKY;
			checkPos = sky && !level.getBlockState(under).isAir() ? under.immutable() : null;
			if (sky && checkPos == null) {
				failures++;
				LOG.error("SMOKE: {} no generó arena bajo el jugador", id);
			}
			LOG.info("SMOKE: iniciado {} (bloque de control {})", id, checkPos);
			return;
		}
		gameTick++;
		Minigame g = gm.game();
		if (g == null) {
			return;
		}
		String id = games.get(gameIndex);
		if (gm.phase() == GameManager.Phase.RUNNING) {
			simulate(id, g, level, gameTick);
		}
		if (gameTick == 420 && gm.phase() == GameManager.Phase.RUNNING) {
			g.finish(g.rankingByScore(), "Prueba");
		}
		if (gameTick > 800) {
			failures++;
			LOG.error("SMOKE: {} no terminó a tiempo (fase {})", id, gm.phase());
			gm.stop(false);
			gameTick = 10_000;
		}
	}

	private BlockPos findArenaBlock(ServerLevel level, BlockPos near) {
		for (BlockPos p : BlockPos.betweenClosed(near.offset(-3, 40, -3), near.offset(3, 90, 3))) {
			if (!level.getBlockState(p).isAir()) {
				return p.immutable();
			}
		}
		return null;
	}

	private void verifyRestored(ServerLevel level) {
		String id = games.get(gameIndex);
		if (checkPos != null && !level.getBlockState(checkPos).isAir()) {
			failures++;
			LOG.error("SMOKE: {} no restauró la arena en {} ({})", id, checkPos, level.getBlockState(checkPos));
		} else {
			LOG.info("SMOKE: {} OK, arena restaurada{}", id, checkPos != null ? " (verificado en " + checkPos.toShortString() + ")" : "");
		}
		for (ServerPlayer p : players) {
			if (p.getInventory().getItem(0).getItem() != Blocks.DIAMOND_BLOCK.asItem()) {
				failures++;
				LOG.error("SMOKE: {} no devolvió el inventario de {}", id, p.getScoreboardName());
			}
		}
	}

	private void simulate(String id, Minigame g, ServerLevel level, int t) {
		ServerPlayer a = players.get(0);
		ServerPlayer b = players.get(1);
		ServerPlayer c = players.get(2);
		switch (id) {
			case "tntrun", "sumo" -> {
				if (t == 200) {
					b.teleportTo(level, b.getX(), b.getY() - 40, b.getZ(), Set.of(), 0, 0, true);
				}
				if (t == 260) {
					c.teleportTo(level, c.getX(), c.getY() - 40, c.getZ(), Set.of(), 0, 0, true);
				}
				if (id.equals("sumo") && t == 150) {
					ModItems.KNOCKBACK_STICK.getDefaultInstance();
				}
			}
			case "parkour" -> {
				if (t == 150) {
					a.teleportTo(level, a.getX(), a.getY() - 60, a.getZ(), Set.of(), 0, 0, true);
				}
			}
			case "escondite" -> {
				if (t == 50 && g instanceof PropHuntGame hunt) {
					for (ServerPlayer p : players) {
						hunt.disguise(p, Blocks.OAK_PLANKS.defaultBlockState());
					}
				}
				if (t == 200 && g instanceof PropHuntGame hunt) {
					hunt.onDeath(b, level.damageSources().playerAttack(a));
				}
			}
			case "murder" -> {
				if (t == 250 && g instanceof MurderMysteryGame murder) {
					murder.onShot(a, b);
					murder.onKnifeHit(c, a);
				}
			}
			case "buildbattle" -> {
				if (t == 100 && g instanceof BuildBattleGame bb) {
					bb.vote(a, 5);
				}
			}
			default -> {
				if (t % 60 == 30) {
					for (ServerPlayer p : players) {
						g.onChat(p, t % 120 == 30 ? "piedra" : "casa");
						g.onChat(p, "zombi");
					}
				}
			}
		}
	}

	private void testItemsAndMobs(ServerLevel level) {
		ServerPlayer a = players.get(0);
		for (var item : new net.minecraft.world.item.Item[]{ModItems.SWAP_WAND, ModItems.FAKE_TOTEM, ModItems.REVOLVER, ModItems.MURDER_KNIFE,
			ModItems.VOTE_EPIC, ModItems.GAME_REMOTE, ModItems.SLIME_TOY, ModItems.POP_IT, ModItems.BUBBLE_WRAP, ModItems.CURSED_MIRROR,
			ModItems.PANUELO, ModItems.FIDGET_SPINNER, ModItems.ASMR_KEYBOARD, ModItems.VOLANTIN, ModItems.TROMPO}) {
			a.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
			item.use(level, a, InteractionHand.MAIN_HAND);
			item.onUseTick(level, a, a.getMainHandItem(), 72000 - 200);
			a.stopUsingItem();
			LOG.info("SMOKE: ítem {} usado sin errores", item);
		}
		for (var food : new net.minecraft.world.item.Item[]{ModItems.CURSED_COOKIE, ModItems.COMPLETO, ModItems.EMPANADA, ModItems.SOPAIPILLA, ModItems.MOTE_CON_HUESILLO}) {
			food.finishUsingItem(new ItemStack(food), level, a);
			LOG.info("SMOKE: comida {} consumida sin errores", food);
		}
		List<EntityType<?>> types = new ArrayList<>();
		for (EntityType<?> t : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE) {
			if (net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(t).getNamespace().equals("tukigames")) {
				types.add(t);
			}
		}
		for (EntityType<?> type : types) {
			Entity e = type.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
			if (e == null) {
				failures++;
				LOG.error("SMOKE: no se pudo crear {}", type);
				continue;
			}
			e.snapTo(a.getX() + 3, a.getY(), a.getZ() + 3);
			level.addFreshEntity(e);
			LOG.info("SMOKE: mob {} creado", type);
		}
		a.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
	}
}
