package cl.itstuki.tukigames.client.render;

import cl.itstuki.tukigames.TukiGames;
import cl.itstuki.tukigames.client.TukiGamesClient;
import cl.itstuki.tukigames.entity.GlitchDoubleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

/** El Duplicado: humanoide con textura "corrupta" que salta entre dos versiones (parpadeo glitch). */
public class GlitchDoubleRenderer extends HumanoidMobRenderer<GlitchDoubleEntity, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
	private static final Identifier TEXTURE = TukiGames.id("textures/entity/glitch_double.png");
	private static final Identifier TEXTURE_ALT = TukiGames.id("textures/entity/glitch_double_alt.png");

	public GlitchDoubleRenderer(EntityRendererProvider.Context context) {
		super(context, new HumanoidModel<>(context.bakeLayer(TukiGamesClient.GLITCH_DOUBLE_LAYER)), 0.5F);
	}

	@Override
	public HumanoidRenderState createRenderState() {
		return new HumanoidRenderState();
	}

	@Override
	protected void scale(HumanoidRenderState state, PoseStack poseStack) {
		// Pequeño "temblor" de vez en cuando.
		int t = (int) state.ageInTicks;
		if (t % 37 < 2) {
			poseStack.translate(Math.sin(state.ageInTicks * 9) * 0.06, 0, 0);
			poseStack.scale(1.04F, 0.97F, 1.04F);
		}
		poseStack.scale(0.9375F, 0.9375F, 0.9375F);
	}

	@Override
	public Identifier getTextureLocation(HumanoidRenderState state) {
		int t = (int) state.ageInTicks;
		return t % 53 < 3 || t % 97 < 2 ? TEXTURE_ALT : TEXTURE;
	}
}
