package mod.wl114514.tower.main;

import mod.wl114514.tower.entity.father.BuffTowerEntity;
import mod.wl114514.tower.entity.father.TowerEntity;
import mod.wl114514.tower.event.FireBallTrailRenderer;
import mod.wl114514.tower.event.MortarTrailRenderer;
import mod.wl114514.tower.init.TowerModEntities;
import mod.wl114514.tower.init.TowerModItems;
import mod.wl114514.tower.init.TowerModSounds;
import mod.wl114514.tower.init.TowerModTabs;
import net.minecraft.client.animation.definitions.WardenAnimation;
import net.minecraft.client.model.WardenModel;
import net.minecraft.client.renderer.entity.WardenRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

@Mod("tower")
public class TowerMod {
    public static final Logger LOGGER = LogManager.getLogger(TowerMod.class);
    public static final String MODID = "tower";
    private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue();
    private static final String PROTOCOL_VERSION = "1";
    public TowerMod() {
        MinecraftForge.EVENT_BUS.register(this);
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        TowerModEntities.REGISTRY.register(bus);
        TowerModItems.REGISTRY.register(bus);
        TowerModTabs.load();
        TowerModSounds.REGISTRY.register(bus);
        /*
        MinecraftForge.EVENT_BUS.register(new FireBallTrailRenderer());
        MinecraftForge.EVENT_BUS.register(new MortarTrailRenderer());
         */
    }

    public static void queueServerWork(int tick, Runnable action) {
        workQueue.add(new AbstractMap.SimpleEntry(action, tick));
    }

    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event) {
        if (event.phase == Phase.END) {
            List<AbstractMap.SimpleEntry<Runnable, Integer>> actions = new ArrayList();
            workQueue.forEach((work) -> {
                work.setValue(work.getValue() - 1);
                if (work.getValue() == 0) {
                    actions.add(work);
                }
            });
            actions.forEach((e) -> e.getKey().run());
            workQueue.removeAll(actions);
        }
    }

    @SubscribeEvent
    public void onExplosion(ExplosionEvent.Detonate event) {
        List<Entity> affectedEntities = event.getAffectedEntities();
        affectedEntities.removeIf(entity -> entity instanceof TowerEntity || entity instanceof BuffTowerEntity);
    }
}