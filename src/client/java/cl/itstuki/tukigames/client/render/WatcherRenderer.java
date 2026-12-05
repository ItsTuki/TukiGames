package cl.itstuki.tukigames.client.render;

import cl.itstuki.tukigames.TukiGames;
import cl.itstuki.tukigames.client.TukiGamesClient;
import cl.itstuki.tukigames.entity.WatcherEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** El Vigía: humanoide estirado (más alto y flaco) con ojos que brillan en la oscuridad. */
public class WatcherRenderer extends HumanoidMobRenderer<WatcherEntity, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
	private static final Identifier TEXTURE = TukiGames.id("textures/entity/watcher.png");
	private static final RenderType EYES = RenderTypes.eyes(TukiGames.id("textures/entity/watcher_eyes.png"));

	public WatcherRenderer(EntityRendererProvider.Context context) {
		super(context, new HumanoidModel<>(context.bakeLayer(TukiGamesClient.WATCHER_LAYER)), 0.4F);
		this.addLayer(new EyesLayer<>(this) {
			@Override
			public RenderType renderType() {
				return EYES;
			}
		});
	}

	@Override
	public HumanoidRenderState createRenderState() {
		return new HumanoidRenderState();
	}

	@Override
	protected void scale(HumanoidRenderState state, PoseStack poseStack) {
		poseStack.scale(0.92F, 1.33F, 0.92F);
	}

	@Override
	public Identifier getTextureLocation(HumanoidRenderState state) {
		return TEXTURE;
	}
}
