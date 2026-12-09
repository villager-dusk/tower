package mod.wl114514.tower.entity.father;

import mod.wl114514.tower.entity.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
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
        if (target.getType() == EntityType.IRON_GOLEM || target.getType() == EntityType.SNOW_GOLEM || target.getType() == EntityType.VILLAGER || target instanceof TowerEntity || target instanceof WaterAnimal) {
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
}
