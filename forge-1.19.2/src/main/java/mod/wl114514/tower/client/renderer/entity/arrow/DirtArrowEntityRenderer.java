package mod.wl114514.tower.client.renderer.entity.arrow;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.jetbrains.annotations.NotNull;

public class DirtArrowEntityRenderer<T extends AbstractArrow> extends EntityRenderer<T> {
    public static final ResourceLocation TEXTURE = new ResourceLocation(TowerMod.MODID, "textures/entities/dirt_arrow.png");

    public DirtArrowEntityRenderer(EntityRendererProvider.Context p_174008_) {
        super(p_174008_);
    }

    @Override
    public void render(@NotNull T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Vector3f.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.mulPose(Vector3f.ZP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
        poseStack.translate(0.0D, -0.15D, 0.0D);
        poseStack.scale(0.25f,0.25f,0.25f);
        renderCube(poseStack, buffer, packedLight);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(T t) {
        return TEXTURE;
    }

    private void renderCube(PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        VertexConsumer vertexconsumer = buffer.getBuffer(RenderType.entityCutout(TEXTURE));
        PoseStack.Pose pose = poseStack.last();
        float x = -1.0F;
        float y = -1.0F;
        float z = -1.0F;
        float width = 2.0F;
        float height = 2.0F;
        float depth = 2.0F;
        addVertex(pose, vertexconsumer, x, y + height, z, 0.25F, 0.5F, packedLight);
        addVertex(pose, vertexconsumer, x + width, y + height, z, 0.5F, 0.5F, packedLight);
        addVertex(pose, vertexconsumer, x + width, y, z, 0.5F, 0.25F, packedLight);
        addVertex(pose, vertexconsumer, x, y, z, 0.25F, 0.25F, packedLight);
        addVertex(pose, vertexconsumer, x, y, z + depth, 0.75F, 0.25F, packedLight);
        addVertex(pose, vertexconsumer, x + width, y, z + depth, 1.0F, 0.25F, packedLight);
        addVertex(pose, vertexconsumer, x + width, y + height, z + depth, 1.0F, 0.5F, packedLight);
        addVertex(pose, vertexconsumer, x, y + height, z + depth, 0.75F, 0.5F, packedLight);
        addVertex(pose, vertexconsumer, x + width, y + height, z, 0.5F, 0.5F, packedLight);
        addVertex(pose, vertexconsumer, x + width, y + height, z + depth, 0.75F, 0.5F, packedLight);
        addVertex(pose, vertexconsumer, x + width, y, z + depth, 0.75F, 0.25F, packedLight);
        addVertex(pose, vertexconsumer, x + width, y, z, 0.5F, 0.25F, packedLight);
        addVertex(pose, vertexconsumer, x, y + height, z + depth, 0.0F, 0.5F, packedLight);
        addVertex(pose, vertexconsumer, x, y + height, z, 0.25F, 0.5F, packedLight);
        addVertex(pose, vertexconsumer, x, y, z, 0.25F, 0.25F, packedLight);
        addVertex(pose, vertexconsumer, x, y, z + depth, 0.0F, 0.25F, packedLight);
        addVertex(pose, vertexconsumer, x, y + height, z + depth, 0.25F, 0.0F, packedLight);
        addVertex(pose, vertexconsumer, x + width, y + height, z + depth, 0.5F, 0.0F, packedLight);
        addVertex(pose, vertexconsumer, x + width, y + height, z, 0.5F, 0.25F, packedLight);
        addVertex(pose, vertexconsumer, x, y + height, z, 0.25F, 0.25F, packedLight);
        addVertex(pose, vertexconsumer, x, y, z, 0.25F, 0.75F, packedLight);
        addVertex(pose, vertexconsumer, x + width, y, z, 0.5F, 0.75F, packedLight);
        addVertex(pose, vertexconsumer, x + width, y, z + depth, 0.5F, 1.0F, packedLight);
        addVertex(pose, vertexconsumer, x, y, z + depth, 0.25F, 1.0F, packedLight);
    }

    private void addVertex(PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z, float u, float v, int packedLight) {
        consumer.vertex(pose.pose(), x, y, z).color(255, 255, 255, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(pose.normal(), 0, 1, 0).endVertex();
    }
}