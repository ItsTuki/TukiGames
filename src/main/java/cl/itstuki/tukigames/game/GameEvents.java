package cl.itstuki.tukigames.game;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;

/** Conecta los eventos de Fabric con el minijuego activo. */
public final class GameEvents {
	public static void init() {
		ServerTickEvents.END_SERVER_TICK.register(server -> GameManager.get(server).tick());

		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			GameManager gm = GameManager.getIfPresent();
			if (gm != null) {
				gm.stop(false);
			}
		});

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> GameManager.get(server).onJoin(handler.player));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> GameManager.get(server).onLeave(handler.player));

		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (entity instanceof ServerPlayer p) {
				GameManager gm = GameManager.get(p.level().getServer());
				if (gm.isInGame(p)) {
					Minigame g = gm.runningGame();
					return g != null && g.isAlive(p) && g.allowDamage(p, source, amount);
				}
			}
			return true;
		});

		ServerPlayerEvents.ALLOW_DEATH.register((player, source, amount) -> {
			GameManager gm = GameManager.get(player.level().getServer());
			if (!gm.isInGame(player)) {
				return true;
			}
			player.setHealth(player.getMaxHealth());
			Minigame g = gm.runningGame();
			if (g != null && g.isAlive(player)) {
				g.onDeath(player, source);
			}
			return false;
		});

		ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
			GameManager gm = GameManager.get(sender.level().getServer());
			Minigame g = gm.runningGame();
			if (g == null) {
				return true;
			}
			synchronized (gm) {
				return !g.onChat(sender, message.signedContent());
			}
		});

		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, be) -> {
			if (player instanceof ServerPlayer sp) {
				GameManager gm = GameManager.get(sp.level().getServer());
				if (gm.isInGame(sp)) {
					Minigame g = gm.runningGame();
					return g != null && g.allowBreak(sp, pos, state);
				}
			}
			return true;
		});

		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (player instanceof ServerPlayer sp) {
				GameManager gm = GameManager.get(sp.level().getServer());
				if (gm.isInGame(sp)) {
					Minigame g = gm.runningGame();
					return g == null ? InteractionResult.FAIL : g.onUseBlock(sp, hit, sp.getItemInHand(hand));
				}
			}
			return InteractionResult.PASS;
		});

		AttackEntityCallback.EVENT.register((player, level, hand, target, hit) -> {
			if (player instanceof ServerPlayer sp) {
				GameManager gm = GameManager.get(sp.level().getServer());
				if (gm.isInGame(sp)) {
					Minigame g = gm.runningGame();
					return g == null ? InteractionResult.FAIL : g.onAttack(sp, target);
				}
			}
			return InteractionResult.PASS;
		});
	}

	private GameEvents() {
	}
}
