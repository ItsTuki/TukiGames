package cl.itstuki.tukigames.client.render;

import cl.itstuki.tukigames.TukiGames;
import cl.itstuki.tukigames.client.TukiGamesClient;
import cl.itstuki.tukigames.client.model.MemeModels;
import cl.itstuki.tukigames.entity.ChileMobs;
import cl.itstuki.tukigames.entity.CursedMobs;
import cl.itstuki.tukigames.entity.PinguininiEntity;
import cl.itstuki.tukigames.entity.SapitoSandiattiEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public final class MemeRenderers {

	public static class Pinguinini extends MobRenderer<PinguininiEntity, LivingEntityRenderState, MemeModels.Pinguinini> {
		private static final Identifier TEXTURE = TukiGames.id("textures/entity/pinguinini.png");

		public Pinguinini(EntityRendererProvider.Context ctx) {
			super(ctx, new MemeModels.Pinguinini(ctx.bakeLayer(TukiGamesClient.PINGUININI_LAYER)), 0.45F);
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

	public static class Sapito extends MobRenderer<SapitoSandiattiEntity, MemeModels.DancingState, MemeModels.Sapito> {
		private static final Identifier TEXTURE = TukiGames.id("textures/entity/sapito_sandiatti.png");

		public Sapito(EntityRendererProvider.Context ctx) {
			super(ctx, new MemeModels.Sapito(ctx.bakeLayer(TukiGamesClient.SAPITO_LAYER)), 0.35F);
		}

		@Override
		public MemeModels.DancingState createRenderState() {
			return new MemeModels.DancingState();
		}

		@Override
		public void extractRenderState(SapitoSandiattiEntity entity, MemeModels.DancingState state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.dancing = entity.isDancing();
		}

		@Override
		protected void scale(MemeModels.DancingState state, PoseStack poseStack) {
			poseStack.scale(1.2F, 1.2F, 1.2F);
		}

		@Override
		public Identifier getTextureLocation(MemeModels.DancingState state) {
			return TEXTURE;
		}
	}

	public static class StretchedChicken extends MobRenderer<CursedMobs.StretchedChicken, LivingEntityRenderState, MemeModels.StretchedChicken> {
		private static final Identifier TEXTURE = TukiGames.id("textures/entity/stretched_chicken.png");

		public StretchedChicken(EntityRendererProvider.Context ctx) {
			super(ctx, new MemeModels.StretchedChicken(ctx.bakeLayer(TukiGamesClient.STRETCHED_CHICKEN_LAYER)), 0.3F);
		}

		@Override
		public LivingEntityRenderState createRenderState() {
			return new LivingEntityRenderState();
		}

		@Override
		protected void scale(LivingEntityRenderState state, PoseStack poseStack) {
			poseStack.scale(1.1F, 1.1F, 1.1F);
		}

		@Override
		public Identifier getTextureLocation(LivingEntityRenderState state) {
			return TEXTURE;
		}
	}

	public static class GrinCube extends MobRenderer<CursedMobs.GrinCube, LivingEntityRenderState, MemeModels.GrinCube> {
		private static final Identifier TEXTURE = TukiGames.id("textures/entity/grin_cube.png");

		public GrinCube(EntityRendererProvider.Context ctx) {
			super(ctx, new MemeModels.GrinCube(ctx.bakeLayer(TukiGamesClient.GRIN_CUBE_LAYER)), 0.4F);
		}

		@Override
		public LivingEntityRenderState createRenderState() {
			return new LivingEntityRenderState();
		}

		@Override
		protected void scale(LivingEntityRenderState state, PoseStack poseStack) {
			// Se aplasta un poco al estar en el suelo, como si respirara.
			float squash = 1F + net.minecraft.util.Mth.sin(state.ageInTicks * 0.2F) * 0.04F;
			poseStack.scale(1.1F / squash, 1.1F * squash, 1.1F / squash);
		}

		@Override
		public Identifier getTextureLocation(LivingEntityRenderState state) {
			return TEXTURE;
		}
	}

	public static class Quiltro extends MobRenderer<ChileMobs.Quiltro, LivingEntityRenderState, MemeModels.Quiltro> {
		private static final Identifier TEXTURE = TukiGames.id("textures/entity/quiltro.png");

		public Quiltro(EntityRendererProvider.Context ctx) {
			super(ctx, new MemeModels.Quiltro(ctx.bakeLayer(TukiGamesClient.QUILTRO_LAYER)), 0.4F);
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

	public static class Pudu extends MobRenderer<ChileMobs.Pudu, LivingEntityRenderState, MemeModels.Pudu> {
		private static final Identifier TEXTURE = TukiGames.id("textures/entity/pudu.png");

		public Pudu(EntityRendererProvider.Context ctx) {
			super(ctx, new MemeModels.Pudu(ctx.bakeLayer(TukiGamesClient.PUDU_LAYER)), 0.3F);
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

	private MemeRenderers() {
	}
}
