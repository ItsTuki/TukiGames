package cl.itstuki.tukigames.game;

import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Estado del jugador antes de la partida, para devolvérselo intacto al final. */
public record PlayerSnapshot(ServerLevel level, Vec3 pos, float yRot, float xRot, GameType gameType, ItemStack[] items,
	float health, int food) {

	public static PlayerSnapshot of(ServerPlayer p) {
		Inventory inv = p.getInventory();
		ItemStack[] items = new ItemStack[inv.getContainerSize()];
		for (int i = 0; i < items.length; i++) {
			items[i] = inv.getItem(i).copy();
		}
		return new PlayerSnapshot(p.level(), p.position(), p.getYRot(), p.getXRot(), p.gameMode(), items,
			p.getHealth(), p.getFoodData().getFoodLevel());
	}

	public void restore(ServerPlayer p) {
		p.removeAllEffects();
		p.setInvisible(false);
		p.setGlowingTag(false);
		p.stopRiding();
		Inventory inv = p.getInventory();
		inv.clearContent();
		for (int i = 0; i < items.length && i < inv.getContainerSize(); i++) {
			inv.setItem(i, items[i].copy());
		}
		p.setGameMode(gameType);
		p.teleportTo(level, pos.x, pos.y, pos.z, Set.of(), yRot, xRot, true);
		p.setHealth(Math.max(1F, health));
		p.getFoodData().setFoodLevel(food);
		p.resetFallDistance();
		p.inventoryMenu.broadcastChanges();
	}
}
