package mod.wl114514.tower.event;

import mod.wl114514.tower.entity.father.BuffTowerEntity;
import mod.wl114514.tower.entity.father.TowerEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class TowerForgeEvents {
    @SubscribeEvent
    public static void spawn(LivingSpawnEvent event){
        if(event.getEntity() != null){
            Mob m = event.getEntity();
            if(!(m instanceof TowerEntity) && !(m instanceof BuffTowerEntity)) {
                m.targetSelector.addGoal(3, new NearestAttackableTargetGoal(m, TowerEntity.class, true, false));
                m.targetSelector.addGoal(2, new NearestAttackableTargetGoal(m, BuffTowerEntity.class, true, false));
            }
        }
    }

    @SubscribeEvent
    public static void hurt(LivingAttackEvent event){
        if(event == null || event.getEntity() == null){
            return;
        }
        if(event.getEntity() instanceof TowerEntity || event.getEntity() instanceof Player || event.getEntity() instanceof BuffTowerEntity){
            DamageSource source = event.getSource();
            Entity damageSourceEntity = source.getEntity();
            if (damageSourceEntity instanceof TowerEntity) {
                if(isProjectileDamage(source)){
                    if(event.isCancelable()) {
                        event.setCanceled(true);
                    }
                    event.getEntity().playSound(SoundEvents.SHIELD_BLOCK, 0.6F, 0.8F + event.getEntity().getRandom().nextFloat() * 0.4F);
                }
            }
        }
    }
    private static boolean isProjectileDamage(DamageSource source) {
        if (source.getDirectEntity() instanceof Projectile) {
            return true;
        }
        if (source.getEntity() instanceof Projectile) {
            return true;
        }
        if (source.isProjectile()) {
            return true;
        }
        return source.getMsgId().equals("arrow") || source.getMsgId().equals("fireworks") || source.getMsgId().contains("projectile");
    }
}
