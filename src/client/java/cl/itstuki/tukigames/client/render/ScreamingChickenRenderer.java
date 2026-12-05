package cl.itstuki.tukigames.client.render;

import cl.itstuki.tukigames.TukiGames;
import cl.itstuki.tukigames.client.TukiGamesClient;
import cl.itstuki.tukigames.client.model.ScreamingChickenModel;
import cl.itstuki.tukigames.entity.ScreamingChickenEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class ScreamingChickenRenderer extends MobRenderer<ScreamingChickenEntity, LivingEntityRenderState, ScreamingChickenModel> {
	private static final Identifier TEXTURE = TukiGames.id("textures/entity/screaming_chicken.png");

	public ScreamingChickenRenderer(EntityRendererProvider.Context context) {
		super(context, new ScreamingChickenModel(context.bakeLayer(TukiGamesClient.SCREAMING_CHICKEN_LAYER)), 0.35F);
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return TEXTURE;
	}
}
