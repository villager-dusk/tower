package mod.wl114514.tower.mixin;

import mod.wl114514.tower.entity.father.BuffTowerEntity;
import mod.wl114514.tower.entity.father.TowerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Comparator;
import java.util.List;

@Mixin(SmallFireball.class)
public class SmallFireBallMixin {
    @Inject(
            method = "onHit",
            at = @At("HEAD"),
            cancellable = true
    )
    public void hit(HitResult p_37218_, CallbackInfo ci){
        SmallFireball largeFireball = (SmallFireball)(Object) this;
        if (!largeFireball.level.isClientSide) {
            final Vec3 _center0 = new Vec3(largeFireball.getX(),largeFireball.getY(),largeFireball.getZ());
            List<Entity> _entfound0 = largeFireball.level.getEntitiesOfClass(Entity.class, new AABB(_center0, _center0).inflate(2.5d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center0))).toList();
            for (Entity entityiterator : _entfound0) {
                if(!(entityiterator instanceof Player) && !(entityiterator instanceof TowerEntity) && !(entityiterator instanceof BuffTowerEntity) && entityiterator instanceof LivingEntity) {
                    entityiterator.hurt(entityiterator.damageSources().generic(), 8.5f);
                    entityiterator.setSecondsOnFire(5);
                }
            }
            largeFireball.discard();
        }
    }
    @Inject(
            method = "onHitEntity",
            at = @At("HEAD"),
            cancellable = true
    )
    public void hit2(EntityHitResult p_37386_, CallbackInfo ci){
        SmallFireball largeFireball = (SmallFireball)(Object) this;
        if (!largeFireball.level.isClientSide) {
            final Vec3 _center0 = new Vec3(largeFireball.getX(),largeFireball.getY(),largeFireball.getZ());
            List<Entity> _entfound0 = largeFireball.level.getEntitiesOfClass(Entity.class, new AABB(_center0, _center0).inflate(2.5d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center0))).toList();
            for (Entity entityiterator : _entfound0) {
                if(!(entityiterator instanceof Player) && !(entityiterator instanceof TowerEntity) && !(entityiterator instanceof BuffTowerEntity) && entityiterator instanceof LivingEntity) {
                    entityiterator.hurt(entityiterator.damageSources().generic(), 8.5f);
                    entityiterator.setSecondsOnFire(5);
                }
            }
            largeFireball.discard();
        }
    }
    @Inject(
            method = "onHitBlock",
            at = @At("HEAD"),
            cancellable = true
    )
    public void hit3(BlockHitResult p_37384_, CallbackInfo ci){
        SmallFireball largeFireball = (SmallFireball)(Object) this;
        if (!largeFireball.level.isClientSide) {
            final Vec3 _center0 = new Vec3(largeFireball.getX(),largeFireball.getY(),largeFireball.getZ());
            List<Entity> _entfound0 = largeFireball.level.getEntitiesOfClass(Entity.class, new AABB(_center0, _center0).inflate(2.5d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center0))).toList();
            for (Entity entityiterator : _entfound0) {
                if(!(entityiterator instanceof Player) && !(entityiterator instanceof TowerEntity) && !(entityiterator instanceof BuffTowerEntity) && entityiterator instanceof LivingEntity) {
                    entityiterator.hurt(entityiterator.damageSources().generic(), 8.5f);
                    entityiterator.setSecondsOnFire(5);
                }
            }
            largeFireball.discard();
        }
        ci.cancel();
    }
}
