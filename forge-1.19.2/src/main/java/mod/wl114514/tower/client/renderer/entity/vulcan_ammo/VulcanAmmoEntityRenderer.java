package mod.wl114514.tower.client.renderer.entity.vulcan_ammo;

import mod.wl114514.tower.entity.vulcan_ammo.VulcanAmmoEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class VulcanAmmoEntityRenderer extends ArrowRenderer<VulcanAmmoEntity> {
    public static final ResourceLocation TEXTURE = new ResourceLocation(TowerMod.MODID, "textures/entities/vulcan_ammo.png");
    public VulcanAmmoEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(VulcanAmmoEntity entity) {
        return TEXTURE;
    }
}

