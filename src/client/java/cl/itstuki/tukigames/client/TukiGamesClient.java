package cl.itstuki.tukigames.client;

import cl.itstuki.tukigames.TukiGames;
import cl.itstuki.tukigames.client.model.ScreamingChickenModel;
import cl.itstuki.tukigames.client.render.GlitchDoubleRenderer;
import cl.itstuki.tukigames.client.render.ScreamingChickenRenderer;
import cl.itstuki.tukigames.client.render.WatcherRenderer;
import cl.itstuki.tukigames.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

public class TukiGamesClient implements ClientModInitializer {
	public static final ModelLayerLocation WATCHER_LAYER = new ModelLayerLocation(TukiGames.id("watcher"), "main");
	public static final ModelLayerLocation GLITCH_DOUBLE_LAYER = new ModelLayerLocation(TukiGames.id("glitch_double"), "main");
	public static final ModelLayerLocation SCREAMING_CHICKEN_LAYER = new ModelLayerLocation(TukiGames.id("screaming_chicken"), "main");

	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(WATCHER_LAYER,
			() -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0F), 64, 64));
		ModelLayerRegistry.registerModelLayer(GLITCH_DOUBLE_LAYER,
			() -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0F), 64, 64));
		ModelLayerRegistry.registerModelLayer(SCREAMING_CHICKEN_LAYER, ScreamingChickenModel::createBodyLayer);

		EntityRendererRegistry.register(ModEntities.WATCHER, WatcherRenderer::new);
		EntityRendererRegistry.register(ModEntities.GLITCH_DOUBLE, GlitchDoubleRenderer::new);
		EntityRendererRegistry.register(ModEntities.SCREAMING_CHICKEN, ScreamingChickenRenderer::new);
	}
}
