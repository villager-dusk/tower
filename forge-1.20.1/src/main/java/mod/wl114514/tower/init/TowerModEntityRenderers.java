package mod.wl114514.tower.init;

import mod.wl114514.tower.client.renderer.entity.arrow.*;
import mod.wl114514.tower.client.renderer.entity.tower.*;
import mod.wl114514.tower.entity.GoldTowerEntity;
import mod.wl114514.tower.entity.NetheriteTowerEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class TowerModEntityRenderers {
	@SubscribeEvent
	public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(TowerModEntities.STONE_TOWER.get(), StoneTowerEntityRenderer::new);
		event.registerEntityRenderer(TowerModEntities.WOODEN_TOWER.get(), WoodenTowerEntityRenderer::new);
		event.registerEntityRenderer(TowerModEntities.IRON_TOWER.get(), IronTowerEntityRenderer::new);
		event.registerEntityRenderer(TowerModEntities.GOLD_TOWER.get(), GoldTowerEntityRenderer::new);
		event.registerEntityRenderer(TowerModEntities.DIAMOND_TOWER.get(), DiamondTowerEntityRenderer::new);
		event.registerEntityRenderer(TowerModEntities.NETHERITE_TOWER.get(), NetheriteTowerEntityRenderer::new);

		event.registerEntityRenderer(TowerModEntities.STONE_ARROW.get(), StoneArrowEntityRenderer::new);
		event.registerEntityRenderer(TowerModEntities.IRON_ARROW.get(), IronArrowEntityRenderer::new);
		event.registerEntityRenderer(TowerModEntities.GOLD_ARROW.get(), GoldArrowEntityRenderer::new);
		event.registerEntityRenderer(TowerModEntities.DIAMOND_ARROW.get(), DiamondArrowEntityRenderer::new);
		event.registerEntityRenderer(TowerModEntities.NETHERITE_ARROW.get(), NetheriteArrowEntityRenderer::new);
	}
}
