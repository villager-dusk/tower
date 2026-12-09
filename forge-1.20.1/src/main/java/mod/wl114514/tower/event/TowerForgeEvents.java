package mod.wl114514.tower.event;

import mod.wl114514.tower.entity.father.TowerEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class TowerForgeEvents {
    @SubscribeEvent
    public static void spawn(MobSpawnEvent.FinalizeSpawn event){
        if(event.getEntity() != null){
            Mob m = event.getEntity();
            if(!(m instanceof TowerEntity))
                m.targetSelector.addGoal(3, new NearestAttackableTargetGoal(m, TowerEntity.class,true,false));
        }
    }
}
