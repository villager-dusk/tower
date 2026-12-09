package mod.wl114514.tower.client.model;// Made with Blockbench 4.9.4
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;


public class ModelVulcanTower<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("tower", "vulcan_tower"), "main");
	public final ModelPart all;
	public final ModelPart bone22;
	public final ModelPart bone23;

	public ModelVulcanTower(ModelPart root) {
		this.all = root.getChild("all");
		this.bone22 = root.getChild("bone22");
		this.bone23 = root.getChild("bone23");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition all = partdefinition.addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 23.25F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition vulcan = all.addOrReplaceChild("vulcan", CubeListBuilder.create(), PartPose.offset(2.0F, -12.5F, 0.0F));

		PartDefinition bone = vulcan.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -16.0F, -6.0F, 18.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, 11.0F, 3.0F));

		PartDefinition bone2 = vulcan.addOrReplaceChild("bone2", CubeListBuilder.create(), PartPose.offset(-3.0F, 11.0F, 3.25F));

		PartDefinition bone5 = bone2.addOrReplaceChild("bone5", CubeListBuilder.create().texOffs(0, 39).addBox(9.5F, -16.0F, 1.0F, 4.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition bone6 = bone2.addOrReplaceChild("bone6", CubeListBuilder.create().texOffs(38, 24).addBox(9.5F, -19.0F, 1.0F, 4.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 6.0F, 0.0F));

		PartDefinition bone10 = bone2.addOrReplaceChild("bone10", CubeListBuilder.create().texOffs(26, 35).addBox(7.75F, -15.75F, 0.25F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition bone3 = vulcan.addOrReplaceChild("bone3", CubeListBuilder.create().texOffs(0, 11).addBox(13.5F, -17.0F, -6.25F, 2.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 0).addBox(13.5F, -17.0F, 0.25F, 2.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(12, 43).addBox(13.5F, -17.0F, -5.75F, 2.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(43, 0).addBox(13.5F, -12.0F, -5.75F, 2.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, 11.0F, 3.0F));

		PartDefinition bone4 = vulcan.addOrReplaceChild("bone4", CubeListBuilder.create().texOffs(26, 35).addBox(1.0F, -17.5F, -6.5F, 1.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(0, 35).addBox(1.0F, -12.0F, -6.5F, 1.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(36, 35).addBox(1.0F, -17.25F, 1.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(27, 11).addBox(1.0F, -17.25F, -7.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, 11.25F, 3.0F));

		PartDefinition bone7 = vulcan.addOrReplaceChild("bone7", CubeListBuilder.create(), PartPose.offset(-3.0F, 11.0F, -4.25F));

		PartDefinition bone8 = bone7.addOrReplaceChild("bone8", CubeListBuilder.create().texOffs(38, 20).addBox(9.5F, -16.0F, 1.0F, 4.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition bone9 = bone7.addOrReplaceChild("bone9", CubeListBuilder.create().texOffs(30, 11).addBox(9.5F, -19.0F, 1.0F, 4.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 6.0F, 0.0F));

		PartDefinition bone11 = bone7.addOrReplaceChild("bone11", CubeListBuilder.create().texOffs(0, 35).addBox(7.75F, -15.75F, 0.5F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.25F));

		PartDefinition bone12 = vulcan.addOrReplaceChild("bone12", CubeListBuilder.create().texOffs(17, 27).addBox(-2.75F, -3.75F, -3.0F, 6.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, -2.0F, 1.0F));

		PartDefinition bone13 = vulcan.addOrReplaceChild("bone13", CubeListBuilder.create().texOffs(0, 19).addBox(-8.5209F, -16.9544F, -6.0F, 10.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.5F, 11.25F, 3.0F, 0.0F, 0.0F, 0.1745F));

		PartDefinition cube_r1 = bone13.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(36, 35).addBox(0.7727F, -2.2233F, -4.0F, 2.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-11.0F, -15.0F, -2.0F, 0.0F, 0.0F, -0.4363F));

		PartDefinition cube_r2 = bone13.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(27, 12).addBox(-3.2679F, -2.4689F, -3.0F, 5.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-7.0F, -15.0F, -3.0F, 0.0F, 0.0F, 0.2618F));

		PartDefinition bone14 = vulcan.addOrReplaceChild("bone14", CubeListBuilder.create().texOffs(0, 11).addBox(-8.0F, 10.0F, -6.0F, 10.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, -11.0F, 3.0F));

		PartDefinition cube_r3 = bone14.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(41, 20).addBox(-7.738F, 3.0354F, -3.0F, 2.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 11.0F, -3.0F, 0.0F, 0.0F, 0.4363F));

		PartDefinition cube_r4 = bone14.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(0, 27).addBox(-7.0884F, -1.5782F, -3.0F, 5.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 11.0F, -3.0F, 0.0F, 0.0F, -0.2618F));

		PartDefinition bone15 = vulcan.addOrReplaceChild("bone15", CubeListBuilder.create().texOffs(10, 35).addBox(-3.0F, -4.5F, -2.0F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.0F, 0.0F, 6.0F));

		PartDefinition bone16 = vulcan.addOrReplaceChild("bone16", CubeListBuilder.create().texOffs(27, 20).addBox(-3.0F, -4.5F, -2.0F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.0F, 0.0F, -2.0F));

		PartDefinition bone17 = vulcan.addOrReplaceChild("bone17", CubeListBuilder.create(), PartPose.offset(8.0F, 0.0F, 0.0F));

		PartDefinition bone18 = bone17.addOrReplaceChild("bone18", CubeListBuilder.create().texOffs(22, 44).addBox(-1.0F, -5.0F, -2.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(44, 17).addBox(-1.0F, -5.0F, -0.75F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(44, 15).addBox(-1.0F, -5.0F, 0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(44, 13).addBox(-1.0F, -5.0F, 1.75F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition bone19 = bone17.addOrReplaceChild("bone19", CubeListBuilder.create().texOffs(44, 11).addBox(-1.0F, -5.0F, -2.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 44).addBox(-1.0F, -5.0F, -0.75F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(43, 43).addBox(-1.0F, -5.0F, 0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(41, 32).addBox(-1.0F, -5.0F, 1.75F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 1.25F, 0.0F));

		PartDefinition bone20 = bone17.addOrReplaceChild("bone20", CubeListBuilder.create().texOffs(41, 30).addBox(-1.0F, -5.0F, -2.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(41, 28).addBox(-1.0F, -5.0F, -0.75F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(10, 39).addBox(-1.0F, -5.0F, 0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(27, 24).addBox(-1.0F, -5.0F, 1.75F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.5F, 0.0F));

		PartDefinition bone21 = vulcan.addOrReplaceChild("bone21", CubeListBuilder.create().texOffs(16, 34).addBox(1.0F, -17.25F, -6.5F, 1.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(31, 26).addBox(1.0F, -12.25F, -6.5F, 1.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(0, 27).addBox(1.0F, -17.25F, 1.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 19).addBox(1.0F, -17.25F, -7.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(2.75F, 11.0F, 3.0F));

		PartDefinition down_side = all.addOrReplaceChild("down_side", CubeListBuilder.create(), PartPose.offset(-1.25F, 0.0F, 0.0F));

		PartDefinition cube_r5 = down_side.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(24, 48).addBox(-6.0F, -3.5F, -12.5F, 10.0F, 6.0F, 10.0F, new CubeDeformation(0.0F))
				.texOffs(24, 48).addBox(-6.0F, -11.25F, -19.5F, 10.0F, 6.0F, 10.0F, new CubeDeformation(0.0F))
				.texOffs(24, 48).addBox(-6.0F, 4.0F, -19.5F, 10.0F, 6.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));

		PartDefinition bone22 = partdefinition.addOrReplaceChild("bone22", CubeListBuilder.create(), PartPose.offset(-1.25F, 21.5F, 0.0F));

		PartDefinition cube_r6 = bone22.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(24, 48).addBox(4.5F, -5.0F, -10.5F, 10.0F, 6.0F, 10.0F, new CubeDeformation(0.0F))
				.texOffs(24, 48).addBox(-11.0F, -5.0F, -10.5F, 10.0F, 6.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));

		PartDefinition bone23 = partdefinition.addOrReplaceChild("bone23", CubeListBuilder.create().texOffs(3, 66).addBox(-10.5F, -5.0F, -8.0F, 22.0F, 5.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 100, 100);
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		all.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
		bone22.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
		bone23.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

	public ModelPart getmodel(){
		return this.all;
	}
}