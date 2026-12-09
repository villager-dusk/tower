package mod.wl114514.tower.entity.vulcan_ammo;

import mod.wl114514.tower.Method_114514;
import mod.wl114514.tower.entity.father.BuffTowerEntity;
import mod.wl114514.tower.entity.father.TowerEntity;
import mod.wl114514.tower.init.TowerModEntities;
import net.minecraft.commands.arguments.EntityAnchorArgument;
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
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;

import java.util.Comparator;
import java.util.List;

public class VulcanAmmoEntity extends AbstractArrow {
    private float customDamage = 4.0f;
    public VulcanAmmoEntity(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }
    public VulcanAmmoEntity(Level level, LivingEntity shooter) {
        super(TowerModEntities.VULCAN_AMMO.get(), shooter, level);
    }
    public VulcanAmmoEntity(Level level, double x, double y, double z) {
        super(TowerModEntities.VULCAN_AMMO.get(), x, y, z, level);
    }
    public VulcanAmmoEntity(PlayMessages.SpawnEntity spawnEntity, Level level) {
        this(TowerModEntities.VULCAN_AMMO.get(), level);
    }

    private void explode(){
        if (!this.level.isClientSide) {
            float radius = 2;
            boolean fire = false;
            // 使用 level.explode() 创建原版爆炸
            this.level.explode(this, this.getX(), this.getY(), this.getZ(), 1f, fire, Explosion.BlockInteraction.NONE);
            final Vec3 _center0 = new Vec3(this.getX(),this.getY(),this.getZ());
            List<Entity> _entfound0 = this.getLevel().getEntitiesOfClass(Entity.class, new AABB(_center0, _center0).inflate(5.5d / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center0))).toList();
            for (Entity entityiterator : _entfound0) {
                if(!(entityiterator instanceof Player) && !(entityiterator instanceof TowerEntity) && !(entityiterator instanceof BuffTowerEntity) && entityiterator instanceof LivingEntity)
                    entityiterator.hurt(DamageSource.GENERIC,5.5f);
            }
            Method_114514.entity_use_command(this,"/particle minecraft:flame ~ ~ ~ 0.1 0.1 0.1 0.04 15");
            Method_114514.entity_use_command(this,"/particle minecraft:explosion");
            this.discard();
        }
    }

    @Override
    protected void doPostHurtEffects(LivingEntity entity) {
        super.doPostHurtEffects(entity);
        explode();
    }
    @Override
    public void onHitEntity(EntityHitResult entityHitResult) {
        super.onHitEntity(entityHitResult);this.discard();
        explode();
    }

    @Override
    public void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
         explode();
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