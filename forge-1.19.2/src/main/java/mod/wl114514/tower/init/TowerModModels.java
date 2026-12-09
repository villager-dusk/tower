package mod.wl114514.tower.init;

import mod.wl114514.tower.client.model.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = {Dist.CLIENT})
public class TowerModModels {
	@SubscribeEvent
	public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(ModelTower.LAYER_LOCATION, ModelTower::createBodyLayer);
		event.registerLayerDefinition(ModelStoneArrow.LAYER_LOCATION, ModelStoneArrow::createBodyLayer);
		event.registerLayerDefinition(ModelMortar.LAYER_LOCATION, ModelMortar::createBodyLayer);
		event.registerLayerDefinition(ModelBoomerangEntity.LAYER_LOCATION, ModelBoomerangEntity::createBodyLayer);
		event.registerLayerDefinition(ModelVulcanTower.LAYER_LOCATION, ModelVulcanTower::createBodyLayer);
	}
}
