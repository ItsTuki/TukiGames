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

/** Modelo propio del Pollo Dorado Gritón: cuerpo redondo, cresta en punta, pico enorme abierto. */
public class ScreamingChickenModel extends EntityModel<LivingEntityRenderState> {
	private final ModelPart head;
	private final ModelPart beakLower;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;
	private final ModelPart rightWing;
	private final ModelPart leftWing;

	public ScreamingChickenModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.beakLower = head.getChild("beak_lower");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
		this.rightWing = root.getChild("right_wing");
		this.leftWing = root.getChild("left_wing");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition head = root.addOrReplaceChild("head",
			CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -6F, -2F, 4F, 6F, 3F),
			PartPose.offset(0F, 15F, -4F));
		head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(14, 0).addBox(-2F, -4.5F, -4F, 4F, 2F, 2F), PartPose.ZERO);
		head.addOrReplaceChild("beak_lower", CubeListBuilder.create().texOffs(14, 4).addBox(-1F, 0F, -2F, 2F, 1F, 2F),
			PartPose.offset(0F, -2.5F, -2F));
		head.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(26, 0).addBox(-0.5F, -9F, -1F, 1F, 3F, 3F), PartPose.ZERO);
		root.addOrReplaceChild("body",
			CubeListBuilder.create().texOffs(0, 9).addBox(-3F, -4F, -3F, 6F, 8F, 6F),
			PartPose.offsetAndRotation(0F, 16F, 0F, (float) Math.PI / 2F, 0F, 0F));
		CubeListBuilder leg = CubeListBuilder.create().texOffs(34, 0).addBox(-1F, 0F, -3F, 3F, 5F, 3F);
		root.addOrReplaceChild("right_leg", leg, PartPose.offset(-2F, 19F, 1F));
		root.addOrReplaceChild("left_leg", leg, PartPose.offset(1F, 19F, 1F));
		root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(24, 13).addBox(0F, 0F, -3F, 1F, 4F, 6F),
			PartPose.offset(-4F, 13F, 0F));
		root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(24, 13).mirror().addBox(-1F, 0F, -3F, 1F, 4F, 6F),
			PartPose.offset(4F, 13F, 0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void setupAnim(LivingEntityRenderState state) {
		super.setupAnim(state);
		head.xRot = state.xRot * ((float) Math.PI / 180F);
		head.yRot = state.yRot * ((float) Math.PI / 180F);
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		rightLeg.xRot = Mth.cos(pos * 0.6662F) * 1.4F * speed;
		leftLeg.xRot = Mth.cos(pos * 0.6662F + (float) Math.PI) * 1.4F * speed;
		// Aletea como loco cuando corre y abre el pico (está gritando).
		float flap = (Mth.sin(state.ageInTicks * 1.6F) + 1F) * (0.25F + speed * 1.2F);
		rightWing.zRot = flap;
		leftWing.zRot = -flap;
		beakLower.xRot = 0.25F + Math.abs(Mth.sin(state.ageInTicks * 0.9F)) * 0.6F;
	}
}
