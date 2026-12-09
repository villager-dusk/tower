package mod.wl114514.tower.client.renderer.entity.tower;

import com.mojang.blaze3d.vertex.PoseStack;
import mod.wl114514.tower.client.model.ModelTower;
import mod.wl114514.tower.entity.tower.tower.CopperTowerEntity;
import mod.wl114514.tower.entity.tower.tower.DirtTowerEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.GiantMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Giant;
import org.jetbrains.annotations.NotNull;

public class DirtTowerEntityRenderer extends MobRenderer<DirtTowerEntity, ModelTower<DirtTowerEntity>> {

    private final EntityRendererProvider.Context context;
    public DirtTowerEntityRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new ModelTower<>(pContext.bakeLayer(ModelTower.LAYER_LOCATION)), 0.0f);
        this.context = pContext;
    }

    @Override
    public ResourceLocation getTextureLocation(DirtTowerEntity copperTowerEntity) {
        return new ResourceLocation(TowerMod.MODID,"textures/entities/dirt_tower.png");
    }

    @Override
    protected void scale(DirtTowerEntity entity, PoseStack poseStack, float partialTickTime) {
        float scale = entity.getScale();
        poseStack.scale(scale, scale, scale);
        this.shadowRadius = 0.5f * scale;
    }
}
