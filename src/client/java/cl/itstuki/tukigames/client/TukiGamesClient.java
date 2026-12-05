package cl.itstuki.tukigames.client;

import cl.itstuki.tukigames.TukiGames;
import cl.itstuki.tukigames.TukiGamesHooks;
import cl.itstuki.tukigames.client.model.MemeModels;
import cl.itstuki.tukigames.client.model.ScreamingChickenModel;
import cl.itstuki.tukigames.client.render.GlitchDoubleRenderer;
import cl.itstuki.tukigames.client.render.MemeRenderers;
import cl.itstuki.tukigames.client.render.ScreamingChickenRenderer;
import cl.itstuki.tukigames.client.render.WatcherRenderer;
import cl.itstuki.tukigames.registry.ModEntities;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

public class TukiGamesClient implements ClientModInitializer {
	public static final ModelLayerLocation WATCHER_LAYER = layer("watcher");
	public static final ModelLayerLocation GLITCH_DOUBLE_LAYER = layer("glitch_double");
	public static final ModelLayerLocation SCREAMING_CHICKEN_LAYER = layer("screaming_chicken");
	public static final ModelLayerLocation PINGUININI_LAYER = layer("pinguinini");
	public static final ModelLayerLocation SAPITO_LAYER = layer("sapito_sandiatti");
	public static final ModelLayerLocation STRETCHED_CHICKEN_LAYER = layer("stretched_chicken");
	public static final ModelLayerLocation GRIN_CUBE_LAYER = layer("grin_cube");
	public static final ModelLayerLocation QUILTRO_LAYER = layer("quiltro");
	public static final ModelLayerLocation PUDU_LAYER = layer("pudu");

	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(TukiGames.id("main"));
	private static KeyMapping openMenuKey;

	private static ModelLayerLocation layer(String name) {
		return new ModelLayerLocation(TukiGames.id(name), "main");
	}

	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(WATCHER_LAYER,
			() -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0F), 64, 64));
		ModelLayerRegistry.registerModelLayer(GLITCH_DOUBLE_LAYER,
			() -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0F), 64, 64));
		ModelLayerRegistry.registerModelLayer(SCREAMING_CHICKEN_LAYER, ScreamingChickenModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(PINGUININI_LAYER, MemeModels.Pinguinini::createLayer);
		ModelLayerRegistry.registerModelLayer(SAPITO_LAYER, MemeModels.Sapito::createLayer);
		ModelLayerRegistry.registerModelLayer(STRETCHED_CHICKEN_LAYER, MemeModels.StretchedChicken::createLayer);
		ModelLayerRegistry.registerModelLayer(GRIN_CUBE_LAYER, MemeModels.GrinCube::createLayer);
		ModelLayerRegistry.registerModelLayer(QUILTRO_LAYER, MemeModels.Quiltro::createLayer);
		ModelLayerRegistry.registerModelLayer(PUDU_LAYER, MemeModels.Pudu::createLayer);

		EntityRendererRegistry.register(ModEntities.WATCHER, WatcherRenderer::new);
		EntityRendererRegistry.register(ModEntities.GLITCH_DOUBLE, GlitchDoubleRenderer::new);
		EntityRendererRegistry.register(ModEntities.SCREAMING_CHICKEN, ScreamingChickenRenderer::new);
		EntityRendererRegistry.register(ModEntities.PINGUININI, MemeRenderers.Pinguinini::new);
		EntityRendererRegistry.register(ModEntities.SAPITO_SANDIATTI, MemeRenderers.Sapito::new);
		EntityRendererRegistry.register(ModEntities.STRETCHED_CHICKEN, MemeRenderers.StretchedChicken::new);
		EntityRendererRegistry.register(ModEntities.GRIN_CUBE, MemeRenderers.GrinCube::new);
		EntityRendererRegistry.register(ModEntities.QUILTRO, MemeRenderers.Quiltro::new);
		EntityRendererRegistry.register(ModEntities.PUDU, MemeRenderers.Pudu::new);

		// Menú: tecla G (configurable en Opciones > Controles) o el ítem "Control TukiGames".
		openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.tukigames.menu", InputConstants.KEY_G, CATEGORY));
		TukiGamesHooks.openMenu = () -> Minecraft.getInstance().gui.setScreen(new TukiGamesMenuScreen());
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (openMenuKey.consumeClick()) {
				if (mc.gui.screen() == null && mc.player != null) {
					mc.gui.setScreen(new TukiGamesMenuScreen());
				}
			}
		});
	}
}
