package mod.wl114514.tower.client.renderer.entity.arrow;

import mod.wl114514.tower.client.model.ModelStoneArrow;
import mod.wl114514.tower.entity.arrow.IronArrowEntity;
import mod.wl114514.tower.entity.arrow.StoneArrowEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class IronArrowEntityRenderer extends ArrowRenderer<IronArrowEntity> {
    public static final ResourceLocation TEXTURE = new ResourceLocation(TowerMod.MODID, "textures/entities/iron_arrow.png");
    private final EntityRendererProvider.Context context;
    private final ModelStoneArrow<StoneArrowEntity> model;
    public IronArrowEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.context = context;
        this.model = new ModelStoneArrow<>(context.bakeLayer(ModelStoneArrow.LAYER_LOCATION));
    }

    @Override
    public ResourceLocation getTextureLocation(IronArrowEntity entity) {
        return TEXTURE;
    }
}

