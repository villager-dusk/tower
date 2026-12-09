package mod.wl114514.tower.client.renderer.entity.tower;

import com.mojang.blaze3d.vertex.PoseStack;
import mod.wl114514.tower.client.model.ModelVulcanTower;
import mod.wl114514.tower.entity.tower.vulcan.VulcanTowerEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class VulcanTowerEntityRenderer extends MobRenderer<VulcanTowerEntity, ModelVulcanTower<VulcanTowerEntity>> {

    private final EntityRendererProvider.Context context;
    public VulcanTowerEntityRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new ModelVulcanTower<>(pContext.bakeLayer(ModelVulcanTower.LAYER_LOCATION)), 0.0f);
        this.context = pContext;
    }

    @Override
    public ResourceLocation getTextureLocation(VulcanTowerEntity vulcanTowerEntity) {
        return new ResourceLocation(TowerMod.MODID,"textures/entities/vulcan_tower.png");
    }

    @Override
    protected void scale(VulcanTowerEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(2f, 2f, 2f);
    }
/*
    @Override
    public void render(VulcanTowerEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource multiBufferSource, int light) {
        poseStack.pushPose();
        Entity target = entity.getTarget();
        Vec3 targetPos = target.getEyePosition();
    }

 */
}
