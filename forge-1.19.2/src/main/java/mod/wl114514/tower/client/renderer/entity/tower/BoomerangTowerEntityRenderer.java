package mod.wl114514.tower.client.renderer.entity.tower;

import mod.wl114514.tower.client.model.ModelTower;
import mod.wl114514.tower.entity.tower.tower.BoomerangTowerEntity;
import mod.wl114514.tower.entity.tower.tower.CopperTowerEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BoomerangTowerEntityRenderer extends MobRenderer<BoomerangTowerEntity, ModelTower<BoomerangTowerEntity>> {

    private final EntityRendererProvider.Context context;
    public BoomerangTowerEntityRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new ModelTower<>(pContext.bakeLayer(ModelTower.LAYER_LOCATION)), 0.0f);
        this.context = pContext;
    }

    @Override
    public ResourceLocation getTextureLocation(BoomerangTowerEntity boomerangTowerEntity) {
        return new ResourceLocation(TowerMod.MODID,"textures/entities/boomerang_tower.png");
    }
}
