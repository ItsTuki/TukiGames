package cl.itstuki.tukigames.item;

import cl.itstuki.tukigames.game.GameManager;
import cl.itstuki.tukigames.game.games.MurderMysteryGame;
import cl.itstuki.tukigames.registry.ModSounds;
import cl.itstuki.tukigames.util.Fx;
import cl.itstuki.tukigames.util.Raycast;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Revólver del Detective: disparo instantáneo con recarga de 2 s. */
public class RevolverItem extends TooltipItem {
	public RevolverItem(Properties properties) {
		super(properties, "item.tukigames.revolver.desc");
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(level instanceof ServerLevel sl) || !(player instanceof ServerPlayer sp)) {
			return InteractionResult.SUCCESS;
		}
		if (player.getCooldowns().isOnCooldown(stack)) {
			return InteractionResult.FAIL;
		}
		player.getCooldowns().addCooldown(stack, 40);
		Raycast.Hit hit = Raycast.look(player, 60);
		Raycast.trail(sl, ParticleTypes.CRIT, player.getEyePosition().add(player.getLookAngle()), hit.end(), 0.5);
		Fx.particles(sl, ParticleTypes.SMOKE, player.getEyePosition().add(player.getLookAngle()), 5, 0.05, 0.02);
		Fx.worldSound(sl, player.position(), ModSounds.REVOLVER_SHOT, 2F, 0.95F + sl.getRandom().nextFloat() * 0.1F);

		GameManager gm = GameManager.get(sl.getServer());
		if (gm.runningGame() instanceof MurderMysteryGame murder && murder.isParticipant(sp)) {
			murder.onShot(sp, hit.entity());
		} else if (hit.entity() != null) {
			hit.entity().hurtServer(sl, sl.damageSources().playerAttack(player), 10F);
		}
		return InteractionResult.SUCCESS_SERVER;
	}
}
