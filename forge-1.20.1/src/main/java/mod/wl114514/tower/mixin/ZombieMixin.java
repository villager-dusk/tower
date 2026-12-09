// ZombieMixin.java
package mod.wl114514.tower.mixin;

import mod.wl114514.tower.entity.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Zombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Zombie.class)
public abstract class ZombieMixin {
    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void onRegisterGoals(CallbackInfo ci) {
        Zombie monster = (Zombie) (Object)this;
        monster.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(
                monster,
                StoneTowerEntity.class,
                true
        ));
        monster.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(
                monster,
                WoodenTowerEntity.class,
                true
        ));
        monster.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(
                monster,
                DiamondTowerEntity.class,
                true
        ));
        monster.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(
                monster,
                NetheriteTowerEntity.class,
                true
        ));
        monster.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(
                monster,
                GoldTowerEntity.class,
                true
        ));

        monster.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(
                monster,
                IronTowerEntity.class,
                true
        ));
    }

    @Inject(method = "isSunSensitive", at = @At("HEAD"), cancellable = true)
    private void onIsSunBurnTick(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}