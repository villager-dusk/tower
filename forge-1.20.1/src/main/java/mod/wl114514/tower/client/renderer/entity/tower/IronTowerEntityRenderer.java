package mod.wl114514.tower.client.renderer.entity.tower;

import mod.wl114514.tower.client.model.ModelTower;
import mod.wl114514.tower.entity.IronTowerEntity;
import mod.wl114514.tower.entity.StoneTowerEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class IronTowerEntityRenderer extends MobRenderer<IronTowerEntity, ModelTower<IronTowerEntity>> {

    private final EntityRendererProvider.Context context;
    public IronTowerEntityRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new ModelTower<>(pContext.bakeLayer(ModelTower.LAYER_LOCATION)), 0.0f);
        this.context = pContext;
    }

    @Override
    public ResourceLocation getTextureLocation(IronTowerEntity stoneTowerEntity) {
        return new ResourceLocation(TowerMod.MODID,"textures/entities/iron_tower.png");
    }
}
