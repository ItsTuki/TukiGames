package cl.itstuki.tukigames.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** Modelos propios de los mobs brainrot y cursed. */
public final class MemeModels {

	/** Estado de render con el flag "bailando" del Sapito. */
	public static class DancingState extends LivingEntityRenderState {
		public boolean dancing;
	}

	// ------------------------------------------------------------------ Pingüinini Tostadorini

	public static class Pinguinini extends EntityModel<LivingEntityRenderState> {
		private final ModelPart body;
		private final ModelPart head;
		private final ModelPart leftFlipper;
		private final ModelPart rightFlipper;
		private final ModelPart leftFoot;
		private final ModelPart rightFoot;

		public Pinguinini(ModelPart root) {
			super(root);
			body = root.getChild("body");
			head = root.getChild("head");
			leftFlipper = root.getChild("left_flipper");
			rightFlipper = root.getChild("right_flipper");
			leftFoot = root.getChild("left_foot");
			rightFoot = root.getChild("right_foot");
		}

		public static LayerDefinition createLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition body = root.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-5F, -9F, -3.5F, 10F, 9F, 7F), PartPose.offset(0F, 22F, 0F));
			body.addOrReplaceChild("lever", CubeListBuilder.create().texOffs(34, 0).addBox(5F, -6F, -1F, 1F, 3F, 2F), PartPose.ZERO);
			PartDefinition head = root.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 16).addBox(-3F, -6F, -3F, 6F, 6F, 6F), PartPose.offset(0F, 13F, 0F));
			head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(24, 16).addBox(-1F, -3F, -5F, 2F, 2F, 2F), PartPose.ZERO);
			root.addOrReplaceChild("left_flipper", CubeListBuilder.create().texOffs(32, 16).addBox(0F, 0F, -1.5F, 1F, 6F, 3F),
				PartPose.offset(5F, 14F, 0F));
			root.addOrReplaceChild("right_flipper", CubeListBuilder.create().texOffs(32, 16).mirror().addBox(-1F, 0F, -1.5F, 1F, 6F, 3F),
				PartPose.offset(-5F, 14F, 0F));
			CubeListBuilder foot = CubeListBuilder.create().texOffs(0, 28).addBox(-1.5F, 0F, -3F, 3F, 2F, 4F);
			root.addOrReplaceChild("left_foot", foot, PartPose.offset(2.5F, 22F, 0F));
			root.addOrReplaceChild("right_foot", foot, PartPose.offset(-2.5F, 22F, 0F));
			return LayerDefinition.create(mesh, 64, 64);
		}

		@Override
		public void setupAnim(LivingEntityRenderState s) {
			super.setupAnim(s);
			head.yRot = s.yRot * Mth.DEG_TO_RAD;
			head.xRot = s.xRot * Mth.DEG_TO_RAD;
			float w = s.walkAnimationPos;
			float sp = s.walkAnimationSpeed;
			body.zRot = Mth.cos(w * 0.9F) * 0.12F * sp;
			head.zRot = body.zRot;
			leftFoot.xRot = Mth.cos(w * 0.9F) * 1.1F * sp;
			rightFoot.xRot = -leftFoot.xRot;
			float flap = 0.15F + Math.abs(Mth.sin(s.ageInTicks * 0.3F)) * 0.25F + sp * 0.6F;
			leftFlipper.zRot = -flap;
			rightFlipper.zRot = flap;
		}
	}

	// ------------------------------------------------------------------ Sapito Sandiatti

	public static class Sapito extends EntityModel<DancingState> {
		private final ModelPart body;
		private final ModelPart head;
		private final ModelPart leftArm;
		private final ModelPart rightArm;
		private final ModelPart leftLeg;
		private final ModelPart rightLeg;

		public Sapito(ModelPart root) {
			super(root);
			body = root.getChild("body");
			head = root.getChild("head");
			leftArm = root.getChild("left_arm");
			rightArm = root.getChild("right_arm");
			leftLeg = root.getChild("left_leg");
			rightLeg = root.getChild("right_leg");
		}

		public static LayerDefinition createLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -4F, -4F, 7F, 5F, 8F),
				PartPose.offset(0F, 22F, 0F));
			PartDefinition head = root.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 13).addBox(-3.5F, -3F, -6F, 7F, 3F, 6F), PartPose.offset(0F, 19F, 1F));
			head.addOrReplaceChild("eyes", CubeListBuilder.create().texOffs(30, 0).addBox(-3F, -5F, -4F, 2F, 2F, 2F)
				.texOffs(30, 0).addBox(1F, -5F, -4F, 2F, 2F, 2F), PartPose.ZERO);
			head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(38, 0).addBox(-1.5F, -8F, -3F, 3F, 4F, 3F)
				.texOffs(38, 7).addBox(-2.5F, -4F, -4F, 5F, 1F, 5F), PartPose.ZERO);
			CubeListBuilder leg = CubeListBuilder.create().texOffs(26, 13).addBox(-1.5F, -1F, -1F, 3F, 2F, 5F);
			root.addOrReplaceChild("left_leg", leg, PartPose.offset(3F, 23F, 1F));
			root.addOrReplaceChild("right_leg", leg, PartPose.offset(-3F, 23F, 1F));
			CubeListBuilder arm = CubeListBuilder.create().texOffs(42, 13).addBox(-1F, 0F, -1F, 2F, 3F, 2F);
			root.addOrReplaceChild("left_arm", arm, PartPose.offset(3F, 20F, -3F));
			root.addOrReplaceChild("right_arm", arm, PartPose.offset(-3F, 20F, -3F));
			return LayerDefinition.create(mesh, 64, 32);
		}

		@Override
		public void setupAnim(DancingState s) {
			super.setupAnim(s);
			head.yRot = s.yRot * Mth.DEG_TO_RAD;
			float t = s.ageInTicks;
			if (s.dancing) {
				float sway = Mth.sin(t * 0.55F);
				body.zRot = sway * 0.3F;
				head.zRot = sway * 0.35F;
				head.y = 19F - Math.abs(Mth.cos(t * 0.55F)) * 1.2F;
				leftArm.xRot = -2.4F + Mth.sin(t * 1.1F) * 0.6F;
				rightArm.xRot = -2.4F - Mth.sin(t * 1.1F) * 0.6F;
				leftArm.zRot = -0.4F;
				rightArm.zRot = 0.4F;
				leftLeg.zRot = Math.max(0F, sway) * 0.5F;
				rightLeg.zRot = Math.min(0F, sway) * 0.5F;
			} else {
				body.zRot = 0F;
				head.zRot = 0F;
				head.y = 19F;
				leftArm.zRot = 0F;
				rightArm.zRot = 0F;
				float w = s.walkAnimationPos;
				float sp = s.walkAnimationSpeed;
				leftArm.xRot = Mth.cos(w * 0.66F) * sp;
				rightArm.xRot = -leftArm.xRot;
				leftLeg.zRot = 0F;
				rightLeg.zRot = 0F;
				leftLeg.xRot = Mth.cos(w * 0.66F + Mth.PI) * sp;
				rightLeg.xRot = -leftLeg.xRot;
			}
		}
	}

	// ------------------------------------------------------------------ Pollo Estirado (cursed)

	public static class StretchedChicken extends EntityModel<LivingEntityRenderState> {
		private final ModelPart neck;
		private final ModelPart rightLeg;
		private final ModelPart leftLeg;

		public StretchedChicken(ModelPart root) {
			super(root);
			neck = root.getChild("neck");
			rightLeg = root.getChild("right_leg");
			leftLeg = root.getChild("left_leg");
		}

		public static LayerDefinition createLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 9).addBox(-3F, -4F, -3F, 6F, 8F, 6F),
				PartPose.offsetAndRotation(0F, 16F, 0F, Mth.HALF_PI, 0F, 0F));
			PartDefinition neck = root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(46, 0).addBox(-1F, -12F, -1F, 2F, 12F, 2F),
				PartPose.offset(0F, 13F, -3F));
			PartDefinition head = neck.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -6F, -2F, 4F, 6F, 3F), PartPose.offset(0F, -11F, 0F));
			head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(14, 0).addBox(-2F, -4F, -4F, 4F, 2F, 2F), PartPose.ZERO);
			CubeListBuilder leg = CubeListBuilder.create().texOffs(34, 0).addBox(-1F, 0F, -3F, 3F, 5F, 3F);
			root.addOrReplaceChild("right_leg", leg, PartPose.offset(-2F, 19F, 1F));
			root.addOrReplaceChild("left_leg", leg, PartPose.offset(1F, 19F, 1F));
			return LayerDefinition.create(mesh, 64, 32);
		}

		@Override
		public void setupAnim(LivingEntityRenderState s) {
			super.setupAnim(s);
			neck.yRot = s.yRot * Mth.DEG_TO_RAD;
			neck.xRot = s.xRot * Mth.DEG_TO_RAD * 0.5F;
			// Una leve torcedura de cuello que nunca termina de estar bien.
			neck.zRot = Mth.sin(s.ageInTicks * 0.05F) * 0.25F;
			float w = s.walkAnimationPos;
			float sp = s.walkAnimationSpeed;
			rightLeg.xRot = Mth.cos(w * 0.66F) * 1.4F * sp;
			leftLeg.xRot = Mth.cos(w * 0.66F + Mth.PI) * 1.4F * sp;
		}
	}

	// ------------------------------------------------------------------ Cubo Sonriente (cursed)

	public static class GrinCube extends EntityModel<LivingEntityRenderState> {
		private final ModelPart cube;

		public GrinCube(ModelPart root) {
			super(root);
			cube = root.getChild("cube");
		}

		public static LayerDefinition createLayer() {
			MeshDefinition mesh = new MeshDefinition();
			mesh.getRoot().addOrReplaceChild("cube", CubeListBuilder.create().texOffs(0, 0).addBox(-5F, -10F, -5F, 10F, 10F, 10F),
				PartPose.offset(0F, 24F, 0F));
			return LayerDefinition.create(mesh, 64, 32);
		}

		@Override
		public void setupAnim(LivingEntityRenderState s) {
			super.setupAnim(s);
			cube.yRot = s.yRot * Mth.DEG_TO_RAD;
			cube.zRot = Mth.sin(s.ageInTicks * 0.15F) * 0.06F;
		}
	}

	// ------------------------------------------------------------------ Quiltro (Chile)

	public static class Quiltro extends EntityModel<LivingEntityRenderState> {
		private final ModelPart head;
		private final ModelPart tail;
		private final ModelPart leftEar;
		private final ModelPart rightEar;
		private final ModelPart[] legs = new ModelPart[4];

		public Quiltro(ModelPart root) {
			super(root);
			head = root.getChild("head");
			tail = root.getChild("tail");
			leftEar = head.getChild("left_ear");
			rightEar = head.getChild("right_ear");
			legs[0] = root.getChild("leg0");
			legs[1] = root.getChild("leg1");
			legs[2] = root.getChild("leg2");
			legs[3] = root.getChild("leg3");
		}

		public static LayerDefinition createLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -3F, -5F, 6F, 6F, 10F),
				PartPose.offset(0F, 15F, 0F));
			PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 0).addBox(-3F, -4F, -5F, 6F, 6F, 5F),
				PartPose.offset(0F, 13F, -5F));
			head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(32, 11).addBox(-1.5F, -1F, -8F, 3F, 3F, 3F), PartPose.ZERO);
			head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(44, 11).addBox(0F, 0F, -0.5F, 2F, 2F, 1F),
				PartPose.offset(1F, -4F, -2.5F));
			head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(44, 11).mirror().addBox(-2F, 0F, -0.5F, 2F, 2F, 1F),
				PartPose.offset(-1F, -4F, -2.5F));
			root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(50, 11).addBox(-1F, -6F, -1F, 2F, 6F, 2F),
				PartPose.offsetAndRotation(0F, 13F, 5F, 0.7F, 0F, 0F));
			CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 16).addBox(-1F, 0F, -1F, 2F, 6F, 2F);
			root.addOrReplaceChild("leg0", leg, PartPose.offset(-2F, 18F, 4F));
			root.addOrReplaceChild("leg1", leg, PartPose.offset(2F, 18F, 4F));
			root.addOrReplaceChild("leg2", leg, PartPose.offset(-2F, 18F, -4F));
			root.addOrReplaceChild("leg3", leg, PartPose.offset(2F, 18F, -4F));
			return LayerDefinition.create(mesh, 64, 32);
		}

		@Override
		public void setupAnim(LivingEntityRenderState s) {
			super.setupAnim(s);
			head.yRot = s.yRot * Mth.DEG_TO_RAD;
			head.xRot = s.xRot * Mth.DEG_TO_RAD;
			float w = s.walkAnimationPos;
			float sp = s.walkAnimationSpeed;
			legs[0].xRot = Mth.cos(w * 0.6662F) * 1.4F * sp;
			legs[1].xRot = Mth.cos(w * 0.6662F + Mth.PI) * 1.4F * sp;
			legs[2].xRot = Mth.cos(w * 0.6662F + Mth.PI) * 1.4F * sp;
			legs[3].xRot = Mth.cos(w * 0.6662F) * 1.4F * sp;
			// Mueve la cola feliz y las orejas caídas se bambolean.
			tail.yRot = Mth.sin(s.ageInTicks * 0.6F) * 0.5F;
			leftEar.zRot = 0.5F + Mth.sin(s.ageInTicks * 0.2F) * 0.1F;
			rightEar.zRot = -leftEar.zRot;
		}
	}

	// ------------------------------------------------------------------ Pudú (Chile)

	public static class Pudu extends EntityModel<LivingEntityRenderState> {
		private final ModelPart head;
		private final ModelPart[] legs = new ModelPart[4];

		public Pudu(ModelPart root) {
			super(root);
			head = root.getChild("head");
			for (int i = 0; i < 4; i++) {
				legs[i] = root.getChild("leg" + i);
			}
		}

		public static LayerDefinition createLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -2.5F, -4F, 5F, 5F, 8F),
				PartPose.offset(0F, 16.5F, 0F));
			PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(26, 0).addBox(-2F, -4F, -2F, 4F, 4F, 4F),
				PartPose.offset(0F, 14.5F, -4.5F));
			head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(42, 0).addBox(-1F, -2F, -4F, 2F, 2F, 2F), PartPose.ZERO);
			head.addOrReplaceChild("ears", CubeListBuilder.create().texOffs(42, 4).addBox(2F, -4F, 0F, 2F, 1F, 1F)
				.texOffs(42, 4).addBox(-4F, -4F, 0F, 2F, 1F, 1F), PartPose.ZERO);
			head.addOrReplaceChild("antlers", CubeListBuilder.create().texOffs(50, 0).addBox(-1.5F, -6F, 0F, 1F, 2F, 1F)
				.texOffs(50, 0).addBox(0.5F, -6F, 0F, 1F, 2F, 1F), PartPose.ZERO);
			CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 13).addBox(-1F, 0F, -1F, 2F, 5F, 2F);
			root.addOrReplaceChild("leg0", leg, PartPose.offset(-1.5F, 19F, 3F));
			root.addOrReplaceChild("leg1", leg, PartPose.offset(1.5F, 19F, 3F));
			root.addOrReplaceChild("leg2", leg, PartPose.offset(-1.5F, 19F, -3F));
			root.addOrReplaceChild("leg3", leg, PartPose.offset(1.5F, 19F, -3F));
			return LayerDefinition.create(mesh, 64, 32);
		}

		@Override
		public void setupAnim(LivingEntityRenderState s) {
			super.setupAnim(s);
			head.yRot = s.yRot * Mth.DEG_TO_RAD;
			head.xRot = s.xRot * Mth.DEG_TO_RAD;
			float w = s.walkAnimationPos;
			float sp = s.walkAnimationSpeed;
			legs[0].xRot = Mth.cos(w * 0.8F) * 1.2F * sp;
			legs[1].xRot = Mth.cos(w * 0.8F + Mth.PI) * 1.2F * sp;
			legs[2].xRot = Mth.cos(w * 0.8F + Mth.PI) * 1.2F * sp;
			legs[3].xRot = Mth.cos(w * 0.8F) * 1.2F * sp;
		}
	}

	private MemeModels() {
	}
}
