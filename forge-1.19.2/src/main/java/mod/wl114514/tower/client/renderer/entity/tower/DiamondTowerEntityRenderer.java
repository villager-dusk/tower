package mod.wl114514.tower.client.renderer.entity.tower;

import mod.wl114514.tower.client.model.ModelTower;
import mod.wl114514.tower.entity.tower.tower.DiamondTowerEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class DiamondTowerEntityRenderer extends MobRenderer<DiamondTowerEntity, ModelTower<DiamondTowerEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(TowerMod.MODID,"textures/entities/diamond_tower.png");
    private final EntityRendererProvider.Context context;
    private static ModelTower modeltower;
    public DiamondTowerEntityRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new ModelTower<>(pContext.bakeLayer(ModelTower.LAYER_LOCATION)), 0.0f);
        this.context = pContext;
        ModelPart model = context.bakeLayer(ModelTower.LAYER_LOCATION);
        modeltower = new ModelTower<>(model);
    }

    @Override
    public ResourceLocation getTextureLocation(DiamondTowerEntity stoneTowerEntity) {
        return TEXTURE;
    }
/*
    @Override
    public void render(DiamondTowerEntity entity, float pEntityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int light) {
        super.render(entity, pEntityYaw, partialTicks, poseStack, buffer, light);
        VertexConsumer towermodel = ItemRenderer.getFoilBuffer(buffer, RenderType.entityCutoutNoCull(TEXTURE), true, true);
        rendertowermodel(poseStack,towermodel,light,entity);
    }
    private void rendertowermodel(PoseStack poseStack, VertexConsumer buffer, int packedLightIn, DiamondTowerEntity entity) {
        if(entity.getPersistentData().getBoolean("enchant")){
            poseStack.pushPose();
            poseStack.mulPose(Vector3f.XP.rotationDegrees(180.0F));
            poseStack.translate(0.0D, -1.5D, 0.0D); // y + 2.4d
            modeltower.renderToBuffer(poseStack, buffer, packedLightIn, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
            poseStack.popPose();
        }
    }

 */
}
