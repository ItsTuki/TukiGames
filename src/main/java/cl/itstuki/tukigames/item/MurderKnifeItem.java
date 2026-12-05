package cl.itstuki.tukigames.item;

import cl.itstuki.tukigames.game.GameManager;
import cl.itstuki.tukigames.game.games.MurderMysteryGame;
import cl.itstuki.tukigames.util.Fx;
import cl.itstuki.tukigames.util.Raycast;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Cuchillo del Asesino: golpe mortal en Murder Mystery. Clic derecho lo lanza (recarga de 6 s). */
public class MurderKnifeItem extends TooltipItem {
	public MurderKnifeItem(Properties properties) {
		super(properties, "item.tukigames.murder_knife.desc");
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
		player.getCooldowns().addCooldown(stack, 120);
		Raycast.Hit hit = Raycast.look(player, 24);
		Raycast.trail(sl, ParticleTypes.SWEEP_ATTACK, player.getEyePosition().add(player.getLookAngle()), hit.end(), 1.2);
		Fx.worldSound(sl, player.position(), SoundEvents.TRIDENT_THROW.value(), 1F, 1.4F);

		GameManager gm = GameManager.get(sl.getServer());
		if (gm.runningGame() instanceof MurderMysteryGame murder && murder.isParticipant(sp)) {
			murder.onKnifeHit(sp, hit.entity());
		} else if (hit.entity() != null) {
			hit.entity().hurtServer(sl, sl.damageSources().playerAttack(player), 8F);
		}
		return InteractionResult.SUCCESS_SERVER;
	}
}
