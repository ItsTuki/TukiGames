package cl.itstuki.tukigames.entity;

import cl.itstuki.tukigames.registry.ModSounds;
import cl.itstuki.tukigames.util.Fx;
import java.util.ArrayDeque;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * El Duplicado: una copia "corrupta" del jugador más cercano que repite cada uno de sus movimientos
 * con dos segundos de retraso. Se lleva el mismo ítem en la mano y su nombre está... casi bien.
 */
public class GlitchDoubleEntity extends PathfinderMob {
	private record Frame(Vec3 pos, float yRot, float xRot) {
	}

	private static final int DELAY = 40;
	private final ArrayDeque<Frame> frames = new ArrayDeque<>();
	private UUID target;
	private int nextGlitch = 100;
	private int lifetime = -1;

	/** Hace que copie a este jugador durante cierta cantidad de ticks (lo usa el Espejo Cursed). */
	public void bind(Player player, int ticks) {
		this.target = player.getUUID();
		this.lifetime = ticks;
		this.setCustomName(Component.literal(corrupt(player.getScoreboardName())));
		this.setCustomNameVisible(true);
	}

	public GlitchDoubleEntity(EntityType<? extends GlitchDoubleEntity> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
		this.noPhysics = true;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.3);
	}

	@Override
	protected void registerGoals() {
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distSqr) {
		return false;
	}

	/** Cambia algunas letras del nombre para que se vea "casi" igual. */
	private String corrupt(String name) {
		StringBuilder sb = new StringBuilder(name);
		String swaps = "IlOo0Ee3Aa4Ss5Tt7";
		for (int i = 0; i < sb.length(); i++) {
			int idx = swaps.indexOf(sb.charAt(i));
			if (idx >= 0 && random.nextInt(3) == 0) {
				int pair = idx % 2 == 0 ? idx + 1 : idx - 1;
				if (pair < swaps.length()) {
					sb.setCharAt(i, swaps.charAt(pair));
				}
			}
		}
		return sb.toString().equals(name) ? name + "_" : sb.toString();
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (lifetime > 0 && --lifetime == 0) {
			glitchAway(level);
			return;
		}
		Player player = target == null ? null : level.getPlayerByUUID(target);
		if (player == null || player.isSpectator() || player.distanceTo(this) > 64) {
			Player nearest = level.getNearestPlayer(this, 32);
			if (nearest == null) {
				return;
			}
			if (target != null) {
				glitchAway(level);
				return;
			}
			target = nearest.getUUID();
			player = nearest;
			this.setCustomName(Component.literal(corrupt(player.getScoreboardName())));
			this.setCustomNameVisible(true);
		}

		frames.addLast(new Frame(player.position(), player.getYRot(), player.getXRot()));
		if (frames.size() > DELAY) {
			Frame f = frames.pollFirst();
			this.setPos(f.pos().x, f.pos().y, f.pos().z);
			this.setYRot(f.yRot());
			this.setYHeadRot(f.yRot());
			this.setYBodyRot(f.yRot());
			this.setXRot(f.xRot());
		}
		if (this.tickCount % 10 == 0) {
			this.setItemSlot(EquipmentSlot.MAINHAND, player.getMainHandItem().copyWithCount(1));
		}

		if (--nextGlitch <= 0) {
			nextGlitch = 80 + random.nextInt(200);
			Fx.particles(level, ParticleTypes.REVERSE_PORTAL, this.position().add(0, 1, 0), 30, 0.3, 0.05);
			Fx.worldSound(level, this.position(), ModSounds.GLITCH, 0.8F, 0.8F + random.nextFloat() * 0.5F);
			this.setPos(this.getX() + random.nextGaussian() * 0.8, this.getY(), this.getZ() + random.nextGaussian() * 0.8);
		}
	}

	private void glitchAway(ServerLevel level) {
		Fx.particles(level, ParticleTypes.REVERSE_PORTAL, this.position().add(0, 1, 0), 60, 0.4, 0.1);
		Fx.worldSound(level, this.position(), ModSounds.GLITCH, 1.2F, 0.6F);
		this.discard();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return super.hurtServer(level, source, damage);
		}
		if (source.getEntity() instanceof Player) {
			glitchAway(level);
			return true;
		}
		return false;
	}
}
