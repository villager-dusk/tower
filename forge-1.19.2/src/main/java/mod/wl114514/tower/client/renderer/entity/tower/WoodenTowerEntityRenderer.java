package mod.wl114514.tower.client.renderer.entity.tower;

import mod.wl114514.tower.client.model.ModelTower;
import mod.wl114514.tower.entity.tower.tower.WoodenTowerEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class WoodenTowerEntityRenderer extends MobRenderer<WoodenTowerEntity, ModelTower<WoodenTowerEntity>> {
    private final EntityRendererProvider.Context context;
    public WoodenTowerEntityRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new ModelTower<>(pContext.bakeLayer(ModelTower.LAYER_LOCATION)), 0.0f);
        this.context = pContext;
    }

    @Override
    public ResourceLocation getTextureLocation(WoodenTowerEntity stoneTowerEntity) {
        return new ResourceLocation(TowerMod.MODID,"textures/entities/wooden_tower.png");
    }
/*
    @Override
    public void render(WoodenTowerEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int light) {
        super.render(entity,yaw,partialTicks,poseStack,buffer,light);

        // 如果实体需要显示圆形
        //if (entity.shouldShowCircle()) {
            // 添加临时圆形（显示5tick）
            TempCircleManager.addCircle(
                    entity.position(),
                    5,
                    0.0f, 1.0f, 0.0f, 0.6f  // 绿色
            );

            // 标记实体已显示
         //   entity.markCircleShown();
        //}
    }

 */
}
