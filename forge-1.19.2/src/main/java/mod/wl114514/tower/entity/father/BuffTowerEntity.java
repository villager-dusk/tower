package mod.wl114514.tower.entity.father;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class BuffTowerEntity extends PathfinderMob implements RangedAttackMob {
    protected BuffTowerEntity(EntityType<? extends PathfinderMob> p_21683_, Level p_21684_) {
        super(p_21683_, p_21684_);
    }
    @Override
    public void performRangedAttack(LivingEntity target, float v) {
    }

    @Override
    public boolean removeWhenFarAway(double p_21542_) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount){
        if(damageSource.getEntity() instanceof Projectile projectile && projectile.getOwner() instanceof TowerEntity){
            return false;
        }
        if(damageSource == DamageSource.MAGIC){
            return false;
        }

        if(damageSource == DamageSource.FALL){
            return false;
        }

        if(damageSource == DamageSource.IN_FIRE){
            return false;
        }

        if(damageSource == DamageSource.ON_FIRE){
            return false;
        }

        if(damageSource == DamageSource.LAVA){
            return false;
        }

        if(damageSource == DamageSource.WITHER){
            return false;
        }
        return super.hurt(damageSource, amount);
    }

    protected boolean shouldAttackTarget(LivingEntity target) {
        return false;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
        SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        this.playSound(SoundEvents.BEACON_ACTIVATE);
        return retval;
    }

    protected void spawnCircleParticles(int segments, double radius, ParticleOptions particleTypes,double addX,double addY,double addZ) {
        Vec3 center = position();
        for (int i = 0; i < segments; i++) {
            double angle = i * 2 * Math.PI / segments;
            double x = center.x + radius * Math.cos(angle) * Math.sin(Math.PI / 2);
            double z = center.z + radius * Math.sin(angle) * Math.sin(Math.PI / 2);
            level.addParticle(particleTypes, x + addX, center.y + addY, z + addZ, 0, 0, 0);
        }
    }
}
