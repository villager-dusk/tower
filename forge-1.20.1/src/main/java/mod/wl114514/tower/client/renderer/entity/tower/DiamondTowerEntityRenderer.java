package mod.wl114514.tower.client.renderer.entity.tower;

import mod.wl114514.tower.client.model.ModelTower;
import mod.wl114514.tower.entity.DiamondTowerEntity;
import mod.wl114514.tower.entity.StoneTowerEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class DiamondTowerEntityRenderer extends MobRenderer<DiamondTowerEntity, ModelTower<DiamondTowerEntity>> {

    private final EntityRendererProvider.Context context;
    public DiamondTowerEntityRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new ModelTower<>(pContext.bakeLayer(ModelTower.LAYER_LOCATION)), 0.0f);
        this.context = pContext;
    }

    @Override
    public ResourceLocation getTextureLocation(DiamondTowerEntity stoneTowerEntity) {
        return new ResourceLocation(TowerMod.MODID,"textures/entities/diamond_tower.png");
    }
}
