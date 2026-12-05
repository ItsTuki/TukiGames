package cl.itstuki.tukigames.registry;

import cl.itstuki.tukigames.TukiGames;
import cl.itstuki.tukigames.entity.ChileMobs;
import cl.itstuki.tukigames.entity.CursedMobs;
import cl.itstuki.tukigames.entity.GlitchDoubleEntity;
import cl.itstuki.tukigames.entity.PinguininiEntity;
import cl.itstuki.tukigames.entity.SapitoSandiattiEntity;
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
	public static final EntityType<PinguininiEntity> PINGUININI = register("pinguinini",
		EntityType.Builder.of(PinguininiEntity::new, MobCategory.CREATURE).sized(0.7F, 1.15F).eyeHeight(1.0F).clientTrackingRange(10));
	public static final EntityType<SapitoSandiattiEntity> SAPITO_SANDIATTI = register("sapito_sandiatti",
		EntityType.Builder.of(SapitoSandiattiEntity::new, MobCategory.CREATURE).sized(0.6F, 0.75F).eyeHeight(0.4F).clientTrackingRange(10));

	public static final EntityType<CursedMobs.StretchedChicken> STRETCHED_CHICKEN = register("stretched_chicken",
		EntityType.Builder.of(CursedMobs.StretchedChicken::new, MobCategory.MONSTER).sized(0.5F, 1.6F).eyeHeight(1.45F).clientTrackingRange(10));
	public static final EntityType<CursedMobs.GrinCube> GRIN_CUBE = register("grin_cube",
		EntityType.Builder.of(CursedMobs.GrinCube::new, MobCategory.MONSTER).sized(0.7F, 0.7F).eyeHeight(0.45F).clientTrackingRange(10));

	public static final EntityType<ChileMobs.Quiltro> QUILTRO = register("quiltro",
		EntityType.Builder.of(ChileMobs.Quiltro::new, MobCategory.CREATURE).sized(0.6F, 0.85F).eyeHeight(0.7F).clientTrackingRange(10));
	public static final EntityType<ChileMobs.Pudu> PUDU = register("pudu",
		EntityType.Builder.of(ChileMobs.Pudu::new, MobCategory.CREATURE).sized(0.5F, 0.8F).eyeHeight(0.7F).clientTrackingRange(10));

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, TukiGames.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(WATCHER, WatcherEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GLITCH_DOUBLE, GlitchDoubleEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SCREAMING_CHICKEN, ScreamingChickenEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(PINGUININI, PinguininiEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SAPITO_SANDIATTI, SapitoSandiattiEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(STRETCHED_CHICKEN, CursedMobs.StretchedChicken.createAttributes());
		FabricDefaultAttributeRegistry.register(GRIN_CUBE, CursedMobs.GrinCube.createAttributes());
		FabricDefaultAttributeRegistry.register(QUILTRO, ChileMobs.Quiltro.createAttributes());
		FabricDefaultAttributeRegistry.register(PUDU, ChileMobs.Pudu.createAttributes());
	}

	private ModEntities() {
	}
}
