package cl.itstuki.tukigames.util;

import java.text.Normalizer;
import java.util.Collection;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Utilidades de mensajes, títulos, sonidos y partículas. */
public final class Fx {
	public static final MutableComponent PREFIX = Component.literal("[").withStyle(ChatFormatting.DARK_GRAY)
		.append(Component.literal("TukiGames").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
		.append(Component.literal("] ").withStyle(ChatFormatting.DARK_GRAY));

	public static Component prefixed(Component msg) {
		return PREFIX.copy().append(msg);
	}

	public static Component text(String s, ChatFormatting... fmt) {
		return Component.literal(s).withStyle(fmt);
	}

	public static void msg(ServerPlayer p, String s, ChatFormatting... fmt) {
		p.sendSystemMessage(prefixed(text(s, fmt)));
	}

	public static void msg(Collection<ServerPlayer> ps, String s, ChatFormatting... fmt) {
		for (ServerPlayer p : ps) {
			msg(p, s, fmt);
		}
	}

	public static void msg(Collection<ServerPlayer> ps, Component c) {
		for (ServerPlayer p : ps) {
			p.sendSystemMessage(prefixed(c));
		}
	}

	public static void actionbar(ServerPlayer p, Component c) {
		p.sendOverlayMessage(c);
	}

	public static void title(ServerPlayer p, Component title, Component subtitle, int fadeIn, int stay, int fadeOut) {
		p.connection.send(new ClientboundSetTitlesAnimationPacket(fadeIn, stay, fadeOut));
		p.connection.send(new ClientboundSetSubtitleTextPacket(subtitle == null ? Component.empty() : subtitle));
		p.connection.send(new ClientboundSetTitleTextPacket(title == null ? Component.empty() : title));
	}

	public static void title(Collection<ServerPlayer> ps, Component title, Component subtitle) {
		for (ServerPlayer p : ps) {
			title(p, title, subtitle, 5, 40, 10);
		}
	}

	/** Sonido que sólo escucha este jugador. */
	public static void sound(ServerPlayer p, SoundEvent sound, float volume, float pitch) {
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.MASTER,
			p.getX(), p.getY(), p.getZ(), volume, pitch, p.getRandom().nextLong()));
	}

	public static void sound(Collection<ServerPlayer> ps, SoundEvent sound, float volume, float pitch) {
		for (ServerPlayer p : ps) {
			sound(p, sound, volume, pitch);
		}
	}

	/** Sonido en el mundo, lo escuchan todos los que estén cerca. */
	public static void worldSound(ServerLevel level, Vec3 pos, SoundEvent sound, float volume, float pitch) {
		level.playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.PLAYERS, volume, pitch);
	}

	public static <T extends ParticleOptions> void particles(ServerLevel level, T particle, Vec3 pos, int count, double spread, double speed) {
		level.sendParticles(particle, pos.x, pos.y, pos.z, count, spread, spread, spread, speed);
	}

	/** Cambia la velocidad de una entidad y se la manda al cliente (para jugadores es obligatorio). */
	public static void launch(Entity e, Vec3 velocity) {
		e.setDeltaMovement(velocity);
		e.needsSync = true;
		if (e instanceof ServerPlayer sp) {
			sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
		}
	}

	public static String time(int ticks) {
		int s = Math.max(0, ticks / 20);
		return String.format("%d:%02d", s / 60, s % 60);
	}

	/** Normaliza texto para comparar respuestas: minúsculas, sin tildes ni espacios extra. */
	public static String normalize(String s) {
		String n = Normalizer.normalize(s.toLowerCase(java.util.Locale.ROOT).trim(), Normalizer.Form.NFD);
		n = n.replaceAll("\\p{M}", "");
		n = n.replaceAll("[^a-z0-9ñ ]", "").replaceAll("\\s+", " ").trim();
		return n;
	}

	public static int levenshtein(String a, String b) {
		int[] prev = new int[b.length() + 1];
		int[] cur = new int[b.length() + 1];
		for (int j = 0; j <= b.length(); j++) {
			prev[j] = j;
		}
		for (int i = 1; i <= a.length(); i++) {
			cur[0] = i;
			for (int j = 1; j <= b.length(); j++) {
				int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
				cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
			}
			int[] t = prev;
			prev = cur;
			cur = t;
		}
		return prev[b.length()];
	}

	private Fx() {
	}
}
