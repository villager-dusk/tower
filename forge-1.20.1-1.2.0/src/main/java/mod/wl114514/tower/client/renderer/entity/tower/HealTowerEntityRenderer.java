package mod.wl114514.tower.client.renderer.entity.tower;

import com.mojang.blaze3d.vertex.PoseStack;
import mod.wl114514.tower.client.model.ModelTower;
import mod.wl114514.tower.entity.tower.bufftower.HealTowerEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class HealTowerEntityRenderer extends MobRenderer<HealTowerEntity, ModelTower<HealTowerEntity>> {

    private final EntityRendererProvider.Context context;
    public HealTowerEntityRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new ModelTower<>(pContext.bakeLayer(ModelTower.LAYER_LOCATION)), 0.0f);
        this.context = pContext;
    }

    @Override
    public ResourceLocation getTextureLocation(HealTowerEntity fireTowerEntity) {
        return new ResourceLocation(TowerMod.MODID,"textures/entities/heal_tower.png");
    }
}
