package mod.wl114514.tower.client.model;// Made with Blockbench 4.9.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;


public class ModelMortar<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("tower", "modelmortar"), "main");
	private final ModelPart bone;

	public ModelMortar(ModelPart root) {
		this.bone = root.getChild("bone");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition bone = partdefinition.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition bone2 = bone.addOrReplaceChild("bone2", CubeListBuilder.create().texOffs(0, 0).addBox(-6.8F, -7.0F, -7.2F, 14.0F, 7.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition bone5 = bone.addOrReplaceChild("bone5", CubeListBuilder.create().texOffs(70, 12).addBox(-4.0F, -1.4F, -3.6F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.0F))
				.texOffs(0, 25).addBox(-1.7F, -3.8F, 1.8F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(0, 8).addBox(1.0F, -3.8F, 1.8F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(6, 10).addBox(-1.7F, -3.8F, -3.6F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(6, 2).addBox(-4.4F, -3.8F, -3.6F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(0, 4).addBox(-4.4F, -3.8F, -0.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(0, 0).addBox(1.0F, -3.8F, -0.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(6, 6).addBox(1.0F, -3.8F, -3.6F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(0, 21).addBox(-4.4F, -3.8F, 1.8F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.6F, -17.4F, 0.0F));

		PartDefinition bone6 = bone.addOrReplaceChild("bone6", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.75F, 0.0F, 0.0436F, 0.0F));

		PartDefinition bone8 = bone6.addOrReplaceChild("bone8", CubeListBuilder.create(), PartPose.offsetAndRotation(1.2F, 5.4F, -3.6F, 0.0F, -2.0071F, 0.0F));

		PartDefinition cube_r1 = bone8.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 33).addBox(-4.852F, -0.808F, -7.92F, 10.0F, 4.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(70, 0).addBox(-3.352F, -0.008F, -10.32F, 7.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.168F, -22.968F, 0.0F, 0.0F, 1.2654F, 0.0F));

		PartDefinition cube_r2 = bone8.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(28, 37).addBox(-4.852F, -0.808F, -7.92F, 10.0F, 4.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(78, 6).addBox(-3.352F, -0.008F, -10.32F, 7.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.168F, -22.968F, 0.0F, 0.0F, 2.3998F, 0.0F));

		PartDefinition cube_r3 = bone8.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(42, 0).addBox(-4.852F, -0.808F, -7.92F, 10.0F, 4.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(78, 50).addBox(-3.352F, -0.008F, -10.32F, 7.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.168F, -22.968F, 0.0F, 0.0F, -2.7489F, 0.0F));

		PartDefinition cube_r4 = bone8.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(84, 39).addBox(-3.352F, -0.008F, -10.32F, 7.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(0, 45).addBox(-4.852F, -0.808F, -7.92F, 10.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.168F, -22.968F, 0.0F, 0.0F, -1.6144F, 0.0F));

		PartDefinition cube_r5 = bone8.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(84, 56).addBox(-3.352F, -0.008F, -10.32F, 7.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(32, 25).addBox(-4.852F, -0.808F, -7.92F, 10.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.168F, -22.968F, 0.0F, 0.0F, -0.48F, 0.0F));

		PartDefinition cube_r6 = bone8.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(84, 62).addBox(-2.552F, -0.008F, -10.92F, 5.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(48, 13).addBox(-3.652F, -0.808F, -9.12F, 7.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.168F, -22.968F, 0.0F, 0.0F, 0.3927F, 0.0F));

		PartDefinition bone7 = bone6.addOrReplaceChild("bone7", CubeListBuilder.create().texOffs(68, 50).addBox(5.0132F, -47.0526F, -3.0056F, 2.0F, 19.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 10.1F, -0.75F));

		PartDefinition cube_r7 = bone7.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(16, 57).addBox(5.0132F, -47.0526F, -3.0056F, 2.0F, 19.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0908F, 0.0F));

		PartDefinition cube_r8 = bone7.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(52, 49).addBox(5.0132F, -47.0489F, -3.0056F, 2.0F, 21.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.9635F, 0.0F));

		PartDefinition cube_r9 = bone7.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(36, 49).addBox(5.0132F, -47.047F, -3.0056F, 2.0F, 22.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.0543F, 0.0F));

		PartDefinition cube_r10 = bone7.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(0, 57).addBox(5.0132F, -47.0489F, -3.0056F, 2.0F, 21.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -2.138F, 0.0F));

		PartDefinition cube_r11 = bone7.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(68, 25).addBox(5.0132F, -47.0526F, -3.0056F, 2.0F, 19.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0472F, 0.0F));

		PartDefinition bone3 = bone6.addOrReplaceChild("bone3", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cube_r12 = bone3.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(0, 21).addBox(-10.618F, -20.024F, -5.4F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.42F, 0.0F, -0.0873F, 0.3054F));

		PartDefinition bone9 = bone.addOrReplaceChild("bone9", CubeListBuilder.create().texOffs(84, 21).addBox(12.7126F, -41.0316F, -2.6618F, 2.0F, 13.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-8.25F, 23.7F, 0.0F));

		PartDefinition cube_r13 = bone9.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(77, 75).addBox(4.2109F, -41.0316F, -2.6618F, 2.0F, 13.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(8.5018F, 0.0F, 0.0F, 0.0F, 1.0908F, 0.0F));

		PartDefinition cube_r14 = bone9.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(63, 75).addBox(4.2109F, -41.8511F, -2.6618F, 2.0F, 14.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(8.5018F, 0.0F, 0.0F, 0.0F, 2.1817F, 0.0F));

		PartDefinition cube_r15 = bone9.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(47, 76).addBox(4.2109F, -41.4952F, -2.6618F, 2.0F, 14.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(8.5018F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition cube_r16 = bone9.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(27, 77).addBox(4.2109F, -41.8511F, -2.6618F, 2.0F, 14.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(8.5018F, 0.0F, 0.0F, 0.0F, -2.138F, 0.0F));

		PartDefinition cube_r17 = bone9.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(11, 82).addBox(4.2109F, -41.0316F, -2.6618F, 2.0F, 13.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(8.5018F, 0.0F, 0.0F, 0.0F, -1.0472F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}


	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		bone.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}