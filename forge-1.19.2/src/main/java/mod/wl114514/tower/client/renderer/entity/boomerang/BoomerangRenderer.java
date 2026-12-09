package mod.wl114514.tower.client.renderer.entity.boomerang;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import mod.wl114514.tower.client.model.ModelBoomerangEntity;
import mod.wl114514.tower.entity.boomerang.BoomerangEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class BoomerangRenderer extends EntityRenderer<BoomerangEntity> {
    private final ModelBoomerangEntity model;

    public BoomerangRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ModelBoomerangEntity(context.bakeLayer(ModelBoomerangEntity.LAYER_LOCATION));
    }

    @Override
    public void render(BoomerangEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        float rotationYaw = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
        poseStack.mulPose(Vector3f.YP.rotationDegrees(rotationYaw));
        float swing = 0;
        if (!entity.isReturning()) {
            swing = Mth.sin((entity.tickCount + partialTicks) * 0.3F) * 8.0F;
            poseStack.mulPose(Vector3f.ZP.rotationDegrees(swing)); // 绕Z轴轻微摆动
        }
        poseStack.translate(0.0F, -1.1F, 0.0F);
        VertexConsumer vertexConsumer = bufferSource.getBuffer(this.model.renderType(getTextureLocation(entity)));
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(BoomerangEntity entity) {
        return new ResourceLocation("tower", "textures/entities/boomerang_entity.png");
    }
}