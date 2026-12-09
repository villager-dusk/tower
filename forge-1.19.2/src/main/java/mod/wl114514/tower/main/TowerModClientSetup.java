package mod.wl114514.tower.main;

import mod.wl114514.tower.event.FireBallTrailRenderer;
import mod.wl114514.tower.event.MortarTrailRenderer;
import mod.wl114514.tower.event.VulcanTrailRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = TowerMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class TowerModClientSetup {
    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        MinecraftForge.EVENT_BUS.register(new FireBallTrailRenderer());
        MinecraftForge.EVENT_BUS.register(new MortarTrailRenderer());
        MinecraftForge.EVENT_BUS.register(new VulcanTrailRenderer());
    }
}