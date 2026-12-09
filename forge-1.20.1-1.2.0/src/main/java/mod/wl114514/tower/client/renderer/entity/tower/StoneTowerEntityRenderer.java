package mod.wl114514.tower.client.renderer.entity.tower;

import mod.wl114514.tower.client.model.ModelTower;
import mod.wl114514.tower.entity.tower.tower.StoneTowerEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class StoneTowerEntityRenderer extends MobRenderer<StoneTowerEntity, ModelTower<StoneTowerEntity>> {

    private final EntityRendererProvider.Context context;
    public StoneTowerEntityRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new ModelTower<>(pContext.bakeLayer(ModelTower.LAYER_LOCATION)), 0.0f);
        this.context = pContext;
    }

    @Override
    public ResourceLocation getTextureLocation(StoneTowerEntity stoneTowerEntity) {
        return new ResourceLocation(TowerMod.MODID,"textures/entities/stone_tower.png");
    }
}
