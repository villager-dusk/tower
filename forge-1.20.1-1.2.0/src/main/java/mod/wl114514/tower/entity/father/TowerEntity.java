package mod.wl114514.tower.entity.father;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

public class TowerEntity extends PathfinderMob implements RangedAttackMob {
    protected TowerEntity(EntityType<? extends PathfinderMob> p_21683_, Level p_21684_) {
        super(p_21683_, p_21684_);
    }

    @Override
    public void performRangedAttack(LivingEntity livingEntity, float v) {
    }

    @Override
    public void awardKillScore(Entity entity, int score, DamageSource damageSource) {
        super.awardKillScore(entity, score, damageSource);
        updateTargeting();
    }

    @Override
    public boolean removeWhenFarAway(double p_21542_) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount){
        if(damageSource.getEntity() instanceof Projectile){
            return false;
        }
        if(damageSource.is(DamageTypes.MAGIC)){
            return false;
        }

        if(damageSource.is(DamageTypes.FALL)){
            return false;
        }

        if(damageSource.is(DamageTypes.IN_FIRE)){
            return false;
        }

        if(damageSource.is(DamageTypes.ON_FIRE)){
            return false;
        }

        if(damageSource.is(DamageTypes.LAVA)){
            return false;
        }

        if(damageSource.is(DamageTypes.WITHER)){
            return false;
        }
        return super.hurt(damageSource, amount);
    }

    protected boolean shouldAttackTarget(LivingEntity target) {
        if (target == this) return false;
        if (target instanceof Player) return false;
        if (!target.isAlive()) return false;
        if (target instanceof TowerEntity || target instanceof WaterAnimal || target instanceof BuffTowerEntity) {
            return false;
        }
        return true;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
        SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        this.playSound(SoundEvents.STONE_BREAK);
        return retval;
    }

    protected void spawnCircleParticles(int segments, double radius, ParticleOptions particleTypes) {
        Vec3 center = position();

        for (int i = 0; i < segments; i++) {
            double angle = i * 2 * Math.PI / segments;
            double x = center.x + radius * Math.cos(angle);
            double z = center.z + radius * Math.sin(angle);

            level.addParticle(particleTypes,
                    x, center.y, z, 0, 0, 0);
        }
    }

    private boolean canSee(LivingEntity target) {
        return this.getSensing().hasLineOfSight(target);
    }

    protected void updateTargeting() {
        LivingEntity currentTarget = this.getTarget();

        if (currentTarget == null || !currentTarget.isAlive() || !this.canSee(currentTarget)) {

            LivingEntity newTarget = this.findNearestTarget();
            if (newTarget != null) {
                this.setTarget(newTarget);
            }
        }
    }

    protected LivingEntity findNearestTarget() {
        double range = this.getAttributeValue(Attributes.FOLLOW_RANGE);

        for (LivingEntity entity : this.level.getEntitiesOfClass(
                LivingEntity.class,
                this.getBoundingBox().inflate(range),
                this::shouldAttackTarget
        )) {
            if (this.canSee(entity)) {
                return entity;
            }
        }

        return null;
    }
}
