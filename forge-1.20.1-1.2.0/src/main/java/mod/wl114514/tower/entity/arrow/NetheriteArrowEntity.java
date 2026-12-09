package mod.wl114514.tower.entity.arrow;

import mod.wl114514.tower.Method_114514;
import mod.wl114514.tower.entity.father.BuffTowerEntity;
import mod.wl114514.tower.entity.father.TowerEntity;
import mod.wl114514.tower.init.TowerModEntities;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class NetheriteArrowEntity extends AbstractArrow {
    private float customDamage = 4.0f;
    public NetheriteArrowEntity(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }
    public NetheriteArrowEntity(Level level, LivingEntity shooter) {
        super(TowerModEntities.NETHERITE_ARROW.get(), shooter, level);
    }
    public NetheriteArrowEntity(Level level, double x, double y, double z) {
        super(TowerModEntities.NETHERITE_ARROW.get(), x, y, z, level);
    }
    public NetheriteArrowEntity(PlayMessages.SpawnEntity spawnEntity, Level level) {
        this(TowerModEntities.NETHERITE_ARROW.get(), level);
    }

    @Override
    protected void doPostHurtEffects(LivingEntity entity) {
        super.doPostHurtEffects(entity);
        if (!this.level.isClientSide) {
            this.playSound(SoundEvents.STONE_HIT,2f,1f);
            Method_114514.entity_use_command(this,"/execute at @s run particle minecraft:item minecraft:netherite_block ^ ^ ^ 0 0 0 0.1 50");
            final Vec3 _center0 = new Vec3(this.getX(),this.getY(),this.getZ());
            List<Entity> _entfound0 = this.level.getEntitiesOfClass(Entity.class, new AABB(_center0, _center0).inflate(8.5d / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center0))).toList();
            if(Math.random() > 0.8){
                this.level.explode(null,this.getX(),this.getY(),this.getZ(),3, Level.ExplosionInteraction.NONE);
            }
            for (Entity entityiterator : _entfound0) {
                if(!(entityiterator instanceof Player) && !(entityiterator instanceof TowerEntity) && !(entityiterator instanceof BuffTowerEntity) && entityiterator instanceof LivingEntity)
               entityiterator.hurt(this.damageSources().generic(),4.5f);
            }
        }
    }
    @Override
    public void onHitEntity(EntityHitResult entityHitResult) {
        super.onHitEntity(entityHitResult);this.discard();
        this.playSound(SoundEvents.STONE_HIT,2f,1f);
        Method_114514.entity_use_command(this,"/execute at @s run particle minecraft:item minecraft:netherite_block ^ ^ ^ 0 0 0 0.1 50");
        final Vec3 _center0 = new Vec3(this.getX(),this.getY(),this.getZ());
        if(Math.random() > 0.8){
            this.level.explode(null,this.getX(),this.getY(),this.getZ(),3, Level.ExplosionInteraction.NONE);
        }
        List<Entity> _entfound0 = this.level.getEntitiesOfClass(Entity.class, new AABB(_center0, _center0).inflate(8.5d / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center0))).toList();
        for (Entity entityiterator : _entfound0) {
            if(!(entityiterator instanceof Player) && !(entityiterator instanceof TowerEntity) && !(entityiterator instanceof BuffTowerEntity) && entityiterator instanceof LivingEntity)
               entityiterator.hurt(this.damageSources().generic(),4.5f);
        }
    }

    @Override
    public void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        this.discard();
        this.playSound(SoundEvents.STONE_HIT,2f,1f);
        Method_114514.entity_use_command(this,"/execute at @s run particle minecraft:item minecraft:netherite_block ^ ^ ^ 0 0 0 0.1 50");
    }
    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(Items.COBBLESTONE);
    }
    
    @Override
    protected float getWaterInertia() {
        return 0.6f;
    }
    
    // 设置自定义伤害
    public void setCustomDamage(float damage) {
        this.customDamage = damage;
    }
    
    // 获取基础伤害
    @Override
    public double getBaseDamage() {
        return this.customDamage;
    }
}