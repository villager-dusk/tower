package mod.wl114514.tower.client.renderer.entity.arrow;

import mod.wl114514.tower.client.model.ModelStoneArrow;
import mod.wl114514.tower.entity.arrow.CopperArrowEntity;
import mod.wl114514.tower.entity.arrow.DiamondArrowEntity;
import mod.wl114514.tower.entity.arrow.StoneArrowEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class CopperArrowEntityRenderer extends ArrowRenderer<CopperArrowEntity> {
    public static final ResourceLocation TEXTURE = new ResourceLocation(TowerMod.MODID, "textures/entities/copper_arrow.png");
    private final EntityRendererProvider.Context context;
    private final ModelStoneArrow<StoneArrowEntity> model;
    public CopperArrowEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.context = context;
        this.model = new ModelStoneArrow<>(context.bakeLayer(ModelStoneArrow.LAYER_LOCATION));
    }

    @Override
    public ResourceLocation getTextureLocation(CopperArrowEntity entity) {
        return TEXTURE;
    }
}

