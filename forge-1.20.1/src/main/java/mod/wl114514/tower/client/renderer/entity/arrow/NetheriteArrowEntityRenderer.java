package mod.wl114514.tower.client.renderer.entity.arrow;

import mod.wl114514.tower.client.model.ModelStoneArrow;
import mod.wl114514.tower.entity.arrow.NetheriteArrowEntity;
import mod.wl114514.tower.entity.arrow.StoneArrowEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class NetheriteArrowEntityRenderer extends ArrowRenderer<NetheriteArrowEntity> {
    public static final ResourceLocation TEXTURE = new ResourceLocation(TowerMod.MODID, "textures/entities/netherite_arrow.png");
    private final EntityRendererProvider.Context context;
    private final ModelStoneArrow<StoneArrowEntity> model;
    public NetheriteArrowEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.context = context;
        this.model = new ModelStoneArrow<>(context.bakeLayer(ModelStoneArrow.LAYER_LOCATION));
    }

    @Override
    public ResourceLocation getTextureLocation(NetheriteArrowEntity entity) {
        return TEXTURE;
    }
}

