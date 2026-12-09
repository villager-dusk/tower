package mod.wl114514.tower.entity.arrow;

import mod.wl114514.tower.Method_114514;
import mod.wl114514.tower.entity.father.BuffTowerEntity;
import mod.wl114514.tower.entity.father.TowerEntity;
import mod.wl114514.tower.init.TowerModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;

import java.util.Comparator;
import java.util.List;

public class CopperArrowEntity extends AbstractArrow {
    private float customDamage = 4.0f;
    public CopperArrowEntity(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }
    public CopperArrowEntity(Level level, LivingEntity shooter) {
        super(TowerModEntities.COPPER_ARROW.get(), shooter, level);
    }
    public CopperArrowEntity(Level level, double x, double y, double z) {
        super(TowerModEntities.COPPER_ARROW.get(), x, y, z, level);
    }
    public CopperArrowEntity(PlayMessages.SpawnEntity spawnEntity, Level level) {
        this(TowerModEntities.COPPER_ARROW.get(), level);
    }

    @Override
    protected void doPostHurtEffects(LivingEntity entity) {
        super.doPostHurtEffects(entity);
        if (!this.level.isClientSide) {
            this.playSound(SoundEvents.COPPER_BREAK,2f,1f);
            Method_114514.entity_use_command(this,"/execute at @s run particle minecraft:item minecraft:copper_block ^ ^ ^ 0 0 0 0.1 50");
            final Vec3 _center0 = new Vec3(this.getX(),this.getY(),this.getZ());
            List<Entity> _entfound0 = this.level.getEntitiesOfClass(Entity.class, new AABB(_center0, _center0).inflate(8.5d / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center0))).toList();
            for (Entity entityiterator : _entfound0) {
                if(!(entityiterator instanceof Player) && !(entityiterator instanceof TowerEntity) && !(entityiterator instanceof BuffTowerEntity) && entityiterator instanceof LivingEntity)
               entityiterator.hurt(this.damageSources().generic(),2f);
            }
            LightningBolt entityToSpawn = EntityType.LIGHTNING_BOLT.create(this.level);
            if(entityToSpawn != null) {
                entityToSpawn.moveTo(Vec3.atBottomCenterOf(new BlockPos((int) this.getX(), (int) (this.getY() - 2), (int) this.getZ())));
                entityToSpawn.setVisualOnly(true);
                entityToSpawn.setCustomName(Component.literal("b"));
                this.level.addFreshEntity(entityToSpawn);
            }
        }
    }
    @Override
    public void onHitEntity(EntityHitResult entityHitResult) {
        super.onHitEntity(entityHitResult);this.discard();
        this.playSound(SoundEvents.COPPER_BREAK,2f,1f);
        Method_114514.entity_use_command(this,"/execute at @s run particle minecraft:item minecraft:copper_block ^ ^ ^ 0 0 0 0.1 50");
        final Vec3 _center0 = new Vec3(this.getX(),this.getY(),this.getZ());
        List<Entity> _entfound0 = this.level.getEntitiesOfClass(Entity.class, new AABB(_center0, _center0).inflate(8.5d / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center0))).toList();
        for (Entity entityiterator : _entfound0) {
            if(!(entityiterator instanceof Player) && !(entityiterator instanceof TowerEntity) && !(entityiterator instanceof BuffTowerEntity) && entityiterator instanceof LivingEntity)
               entityiterator.hurt(this.damageSources().generic(),2f);
        }
        LightningBolt entityToSpawn = EntityType.LIGHTNING_BOLT.create(this.level);
        if(entityToSpawn != null) {
            entityToSpawn.moveTo(Vec3.atBottomCenterOf(new BlockPos((int) this.getX(), (int) (this.getY() - 2), (int) this.getZ())));
            entityToSpawn.setVisualOnly(true);
            entityToSpawn.setCustomName(Component.literal("b"));
            this.level.addFreshEntity(entityToSpawn);
        }
    }

    @Override
    public void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        this.discard();
        this.playSound(SoundEvents.COPPER_BREAK,2f,1f);
        Method_114514.entity_use_command(this,"/execute at @s run particle minecraft:item minecraft:copper_block ^ ^ ^ 0 0 0 0.1 50");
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