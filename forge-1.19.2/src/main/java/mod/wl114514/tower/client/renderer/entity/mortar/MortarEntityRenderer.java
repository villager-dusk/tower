package mod.wl114514.tower.client.renderer.entity.mortar;

import mod.wl114514.tower.client.model.ModelMortar;
import mod.wl114514.tower.entity.tower.mortar.MortarEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MortarEntityRenderer extends MobRenderer<MortarEntity, ModelMortar<MortarEntity>> {

    private final EntityRendererProvider.Context context;
    public MortarEntityRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new ModelMortar<>(pContext.bakeLayer(ModelMortar.LAYER_LOCATION)), 0.0f);
        this.context = pContext;
    }

    @Override
    public ResourceLocation getTextureLocation(MortarEntity mortarEntity) {
        return new ResourceLocation(TowerMod.MODID,"textures/entities/mortar.png");
    }
}
