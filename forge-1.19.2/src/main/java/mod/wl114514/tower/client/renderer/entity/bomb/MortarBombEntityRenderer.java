package mod.wl114514.tower.client.renderer.entity.bomb;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mod.wl114514.tower.client.model.ModelStoneArrow;
import mod.wl114514.tower.entity.bomb.MortarBombEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.Projectile;

public class MortarBombEntityRenderer <T extends Projectile> extends EntityRenderer<T> {
    public static final ResourceLocation TEXTURE = new ResourceLocation(TowerMod.MODID, "textures/entities/netherite_arrow.png");
    private final EntityModel<MortarBombEntity> model;
    public MortarBombEntityRenderer(EntityRendererProvider.Context p_174008_) {
        super(p_174008_);
        this.model = new ModelStoneArrow(p_174008_.bakeLayer(ModelStoneArrow.LAYER_LOCATION));
    }
    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.scale(1.8f, 1.8f, 1.8f);
        poseStack.translate(0,-1.35d,0);
        //poseStack.mulPose(Vector3f.YP.rotationDegrees(90.0F));
      //  poseStack.mulPose(Vector3f.XP.rotationDegrees(180.0F));
        VertexConsumer vertexConsumer = bufferSource.getBuffer(this.model.renderType(getTextureLocation(entity)));
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(T t) {
        return TEXTURE;
    }
}
