package cl.itstuki.tukigames.registry;

import cl.itstuki.tukigames.TukiGames;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
	public static final SoundEvent CHICKEN_SCREAM = register("chicken_scream");
	public static final SoundEvent WATCHER_AMBIENT = register("watcher_ambient");
	public static final SoundEvent WATCHER_VANISH = register("watcher_vanish");
	public static final SoundEvent GLITCH = register("glitch");
	public static final SoundEvent BONK = register("bonk");
	public static final SoundEvent REVOLVER_SHOT = register("revolver_shot");
	public static final SoundEvent CORRECT = register("correct");

	private static SoundEvent register(String name) {
		Identifier id = TukiGames.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void init() {
	}

	private ModSounds() {
	}
}
