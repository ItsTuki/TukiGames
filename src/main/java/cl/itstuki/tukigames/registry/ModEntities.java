package cl.itstuki.tukigames.registry;

import cl.itstuki.tukigames.TukiGames;
import cl.itstuki.tukigames.entity.GlitchDoubleEntity;
import cl.itstuki.tukigames.entity.ScreamingChickenEntity;
import cl.itstuki.tukigames.entity.WatcherEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
	public static final EntityType<WatcherEntity> WATCHER = register("watcher",
		EntityType.Builder.of(WatcherEntity::new, MobCategory.MONSTER).sized(0.6F, 2.4F).eyeHeight(2.15F).clientTrackingRange(16));
	public static final EntityType<GlitchDoubleEntity> GLITCH_DOUBLE = register("glitch_double",
		EntityType.Builder.of(GlitchDoubleEntity::new, MobCategory.MISC).sized(0.6F, 1.8F).eyeHeight(1.62F).clientTrackingRange(10));
	public static final EntityType<ScreamingChickenEntity> SCREAMING_CHICKEN = register("screaming_chicken",
		EntityType.Builder.of(ScreamingChickenEntity::new, MobCategory.CREATURE).sized(0.5F, 0.8F).eyeHeight(0.7F).clientTrackingRange(10));

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, TukiGames.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(WATCHER, WatcherEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GLITCH_DOUBLE, GlitchDoubleEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SCREAMING_CHICKEN, ScreamingChickenEntity.createAttributes());
	}

	private ModEntities() {
	}
}
