package cl.itstuki.tukigames.entity;

import cl.itstuki.tukigames.registry.ModSounds;
import cl.itstuki.tukigames.util.Fx;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Base de los mobs brainrot originales: deambulan y gritan su propio nombre. */
public abstract class BrainrotMob extends PathfinderMob {
	private int nextShout = 60;

	protected BrainrotMob(EntityType<? extends BrainrotMob> type, Level level) {
		super(type, level);
	}

	/** El nombre que grita, en mayúsculas. */
	protected abstract String shoutName();

	protected abstract ChatFormatting shoutColor();

	/** Se llama justo después de gritar (para tirar pan, bailar, etc.). */
	protected void onShout(ServerLevel level, Player near) {
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	@Override
	public boolean removeWhenFarAway(double distSqr) {
		return false;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (--nextShout > 0) {
			return;
		}
		Player near = level.getNearestPlayer(this, 12);
		if (near == null || near.isSpectator()) {
			nextShout = 40;
			return;
		}
		nextShout = 160 + random.nextInt(200);
		shout(level);
		onShout(level, near);
	}

	protected void shout(ServerLevel level) {
		Component text = Component.literal("🗣 ¡" + shoutName() + "!").withStyle(shoutColor(), ChatFormatting.BOLD);
		for (ServerPlayer p : level.players()) {
			if (p.distanceTo(this) < 16) {
				Fx.actionbar(p, text);
			}
		}
		Fx.worldSound(level, this.position(), ModSounds.BRAINROT_JINGLE, 1F, 0.9F + random.nextFloat() * 0.25F);
	}
}
