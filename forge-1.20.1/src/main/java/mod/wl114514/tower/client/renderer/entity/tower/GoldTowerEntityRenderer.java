package mod.wl114514.tower.client.renderer.entity.tower;

import mod.wl114514.tower.client.model.ModelTower;
import mod.wl114514.tower.entity.GoldTowerEntity;
import mod.wl114514.tower.entity.StoneTowerEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GoldTowerEntityRenderer extends MobRenderer<GoldTowerEntity, ModelTower<GoldTowerEntity>> {

    private final EntityRendererProvider.Context context;
    public GoldTowerEntityRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new ModelTower<>(pContext.bakeLayer(ModelTower.LAYER_LOCATION)), 0.0f);
        this.context = pContext;
    }

    @Override
    public ResourceLocation getTextureLocation(GoldTowerEntity stoneTowerEntity) {
        return new ResourceLocation(TowerMod.MODID,"textures/entities/gold_tower.png");
    }
}
