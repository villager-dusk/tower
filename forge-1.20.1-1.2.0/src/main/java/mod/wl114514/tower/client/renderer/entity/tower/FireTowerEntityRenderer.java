package mod.wl114514.tower.client.renderer.entity.tower;

import com.mojang.blaze3d.vertex.PoseStack;
import mod.wl114514.tower.client.model.ModelTower;
import mod.wl114514.tower.entity.tower.tower.FireTowerEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class FireTowerEntityRenderer extends MobRenderer<FireTowerEntity, ModelTower<FireTowerEntity>> {

    private final EntityRendererProvider.Context context;
    public FireTowerEntityRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new ModelTower<>(pContext.bakeLayer(ModelTower.LAYER_LOCATION)), 0.0f);
        this.context = pContext;
    }

    @Override
    public ResourceLocation getTextureLocation(FireTowerEntity fireTowerEntity) {
        return new ResourceLocation(TowerMod.MODID,"textures/entities/fire_tower.png");
    }

    @Override
    public void render(FireTowerEntity entity, float pEntityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int light) {
        super.render(entity, pEntityYaw, partialTicks, poseStack, buffer, 15728880);
    }
}
