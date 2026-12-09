package mod.wl114514.tower.entity.arrow;

import mod.wl114514.tower.Method_114514;
import mod.wl114514.tower.entity.father.BuffTowerEntity;
import mod.wl114514.tower.entity.father.TowerEntity;
import mod.wl114514.tower.entity.tower.tower.DirtTowerEntity;
import mod.wl114514.tower.init.TowerModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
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

public class DirtArrowEntity extends AbstractArrow {
    // 添加数据同步定义
    private static final EntityDataAccessor<Float> DATA_BASE_DAMAGE = SynchedEntityData.defineId(DirtArrowEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_SHOOTER_LEVEL = SynchedEntityData.defineId(DirtArrowEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_ARROW_SCALE = SynchedEntityData.defineId(DirtArrowEntity.class, EntityDataSerializers.FLOAT);

    // 伤害参数
    private float customDamage = 0.5f; // 默认伤害
    private int shooterLevel = 1; // 发射者等级
    private float arrowScale = 1.0f; // 箭矢缩放

    public DirtArrowEntity(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
        this.entityData.set(DATA_BASE_DAMAGE, 0.5f);
        this.entityData.set(DATA_SHOOTER_LEVEL, 1);
        this.entityData.set(DATA_ARROW_SCALE, 1.0f);
    }

    public DirtArrowEntity(Level level, LivingEntity shooter) {
        super(TowerModEntities.DIRT_ARROW.get(), shooter, level);
        initFromShooter(shooter);
    }

    public DirtArrowEntity(Level level, double x, double y, double z) {
        super(TowerModEntities.DIRT_ARROW.get(), x, y, z, level);
        this.entityData.set(DATA_BASE_DAMAGE, 0.5f);
        this.entityData.set(DATA_SHOOTER_LEVEL, 1);
        this.entityData.set(DATA_ARROW_SCALE, 1.0f);
    }

    public DirtArrowEntity(PlayMessages.SpawnEntity spawnEntity, Level level) {
        this(TowerModEntities.DIRT_ARROW.get(), level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_BASE_DAMAGE, 0.5f);
        this.entityData.define(DATA_SHOOTER_LEVEL, 1);
        this.entityData.define(DATA_ARROW_SCALE, 1.0f);
    }

    // 从发射者初始化数据
    private void initFromShooter(LivingEntity shooter) {
        if (shooter instanceof DirtTowerEntity dirtTower) {
            // 从塔获取等级和缩放
            int level = dirtTower.getTLevel();
            float scale = dirtTower.getScale();

            this.shooterLevel = level;
            this.arrowScale = scale;

            // 计算伤害：基础伤害 + (等级-1) * 每级伤害增量
            float baseDamage = 0.5f; // 基础伤害
            float damagePerLevel = 0.1f; // 每级增加的伤害
            this.customDamage = baseDamage + (level - 1) * damagePerLevel;

            // 设置数据
            this.entityData.set(DATA_BASE_DAMAGE, this.customDamage);
            this.entityData.set(DATA_SHOOTER_LEVEL, level);
            this.entityData.set(DATA_ARROW_SCALE, scale);

            // 设置箭矢属性
            this.setBaseDamage(this.customDamage);

            // 根据等级设置击退
            if (level > 5) {
                this.setKnockback(Math.min(2, level / 5));
            }
        }
    }

    @Override
    public void tick() {
        super.tick();

        // 根据等级更新箭矢属性
        if (!this.level.isClientSide) {
            // 更新伤害
            this.setBaseDamage(this.customDamage);
/*
            // 根据缩放调整碰撞箱
            if (this.arrowScale > 1.0f) {
                double size = 0.5 * this.arrowScale;
                this.setBoundingBox(new AABB(
                        -size, -size, -size,
                        size, size, size
                ).move(this.position()));
            }

 */

            // 高等级箭矢的特殊效果
            if (this.shooterLevel >= 10 && this.tickCount % 5 == 0) {
                // 精英级箭矢粒子效果
                this.level.addParticle(net.minecraft.core.particles.ParticleTypes.CRIT,
                        this.getX(), this.getY(), this.getZ(),
                        0, 0, 0);
            }
        }
    }

    @Override
    protected void doPostHurtEffects(LivingEntity entity) {
        super.doPostHurtEffects(entity);

        if (!this.level.isClientSide) {
            this.playSound(SoundEvents.ROOTED_DIRT_HIT, 2f, 1f);
            Method_114514.entity_use_command(this, "/execute at @s run particle minecraft:item minecraft:dirt ^ ^ ^ 0 0 0 0.1 50");

            // 根据等级计算爆炸范围
            float explosionRadius = 4.25f; // 基础范围
            if (this.shooterLevel > 5) {
                explosionRadius += (this.shooterLevel - 5) * 0.5f; // 5级以上每级增加0.5格范围
            }

            // 根据等级计算爆炸伤害
            float explosionDamage = 0.5f;
            if (this.shooterLevel > 3) {
                explosionDamage += (this.shooterLevel - 3) * 0.1f; // 3级以上每级增加0.1伤害
            }

            final Vec3 center = new Vec3(this.getX(), this.getY(), this.getZ());
            List<Entity> entities = this.level().getEntitiesOfClass(Entity.class,
                            new AABB(center, center).inflate(explosionRadius), e -> true)
                    .stream().sorted(Comparator.comparingDouble(e -> e.distanceToSqr(center)))
                    .toList();

            for (Entity target : entities) {
                if (!(target instanceof Player) &&
                        !(target instanceof TowerEntity) &&
                        !(target instanceof BuffTowerEntity) &&
                        target instanceof LivingEntity) {

                    // 距离衰减伤害
                    double distance = target.distanceTo(this);
                    float distanceFactor = (float) Math.max(0, 1.0 - (distance / explosionRadius));
                    float finalDamage = explosionDamage * distanceFactor;

                    if (finalDamage > 0) {
                        target.hurt(this.damageSources().generic(), finalDamage);

                        // 高等级箭矢添加击退效果
                        if (this.shooterLevel > 8) {
                            Vec3 knockback = target.position().subtract(this.position()).normalize()
                                    .scale(0.1 * (this.shooterLevel - 7));
                            target.setDeltaMovement(target.getDeltaMovement().add(knockback));
                        }
                    }
                }
            }

            // 高等级箭矢的特殊效果
            if (this.shooterLevel >= 15) {
                // 15级以上箭矢产生额外效果
                Method_114514.entity_use_command(this,
                        "/execute at @s run particle minecraft:dust 0.8 0.6 0.2 1 ^ ^ ^ 1 1 1 0 20");

                // 对击中的实体施加缓慢效果（可选）
                if (entity != null) {
                    entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,
                            this.shooterLevel * 10, // 持续时间随等级增加
                            0
                    ));
                }
            }
        }
    }

    @Override
    public void onHitEntity(EntityHitResult entityHitResult) {
        // 计算最终伤害（考虑等级加成）
        Entity target = entityHitResult.getEntity();
        if (target instanceof LivingEntity livingTarget) {
            // 等级越高，伤害加成越高
            float damageMultiplier = 1.0f + (this.shooterLevel - 1) * 0.05f;
            float finalDamage = this.customDamage * damageMultiplier;

            // 设置伤害
            this.setBaseDamage(finalDamage);

            // 高等级箭矢的穿透效果（10级以上）
            if (this.shooterLevel >= 10 && this.random.nextFloat() < 0.3f) {
                // 有30%几率不销毁箭矢，继续飞行
                this.setPierceLevel((byte) 1);
            }
        }

        super.onHitEntity(entityHitResult);this.discard();

        if (!this.level.isClientSide) {
            this.playSound(SoundEvents.ROOTED_DIRT_HIT, 2f, 1f);
            Method_114514.entity_use_command(this, "/execute at @s run particle minecraft:item minecraft:dirt ^ ^ ^ 0 0 0 0.1 50");

            // 爆炸效果（与doPostHurtEffects相同）
            float explosionRadius = 4.25f;
            if (this.shooterLevel > 5) {
                explosionRadius += (this.shooterLevel - 5) * 0.5f;
            }

            float explosionDamage = 0.5f;
            if (this.shooterLevel > 3) {
                explosionDamage += (this.shooterLevel - 3) * 0.1f;
            }

            final Vec3 center = new Vec3(this.getX(), this.getY(), this.getZ());
            List<Entity> entities = this.level().getEntitiesOfClass(Entity.class,
                            new AABB(center, center).inflate(explosionRadius), e -> true)
                    .stream().sorted(Comparator.comparingDouble(e -> e.distanceToSqr(center)))
                    .toList();

            for (Entity entityiterator : entities) {
                if(!(entityiterator instanceof Player) &&
                        !(entityiterator instanceof TowerEntity) &&
                        !(entityiterator instanceof BuffTowerEntity) &&
                        entityiterator instanceof LivingEntity) {

                    double distance = entityiterator.distanceTo(this);
                    float distanceFactor = (float) Math.max(0, 1.0 - (distance / explosionRadius));
                    float finalDamage = explosionDamage * distanceFactor;

                    if (finalDamage > 0) {
                        entityiterator.hurt(this.damageSources().generic(), finalDamage);
                    }
                }
            }
        }
    }

    @Override
    public void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);

        // 高等级箭矢有几率不立即消失（5级以上）
        if (this.shooterLevel >= 5 && this.random.nextFloat() < 0.2f) {
            // 20%几率弹起
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x * 0.7, -motion.y * 0.5, motion.z * 0.7);
            return;
        }

        this.discard();
        this.playSound(SoundEvents.ROOTED_DIRT_HIT, 2f, 1f);
        Method_114514.entity_use_command(this, "/execute at @s run particle minecraft:item minecraft:dirt ^ ^ ^ 0 0 0 0.1 50");

        // 高等级箭矢击中地面产生更大范围效果
        if (this.shooterLevel >= 8 && !this.level.isClientSide) {
            // 产生冲击波粒子
            for (int i = 0; i < this.shooterLevel * 2; i++) {
                double angle = Math.PI * 2 * i / (this.shooterLevel * 2);
                double dx = Math.cos(angle) * this.shooterLevel * 0.2;
                double dz = Math.sin(angle) * this.shooterLevel * 0.2;

                this.level.addParticle(net.minecraft.core.particles.ParticleTypes.CLOUD,
                        this.getX(), this.getY() + 0.5, this.getZ(),
                        dx, 0.1, dz);
            }
        }
    }

    @Override
    protected ItemStack getPickupItem() {
        // 高等级箭矢有几率不掉落
        if (this.shooterLevel > 10 && this.random.nextFloat() < 0.3f) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(Items.DIRT);
    }

    @Override
    protected float getWaterInertia() {
        // 等级越高，水中阻力越小
        float baseInertia = 0.6f;
        if (this.shooterLevel > 5) {
            return Math.max(0.3f, baseInertia - (this.shooterLevel - 5) * 0.05f);
        }
        return baseInertia;
    }

    // ========== 数据保存和读取 ==========

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("CustomDamage", this.customDamage);
        tag.putInt("ShooterLevel", this.shooterLevel);
        tag.putFloat("ArrowScale", this.arrowScale);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("CustomDamage")) {
            this.customDamage = tag.getFloat("CustomDamage");
            this.entityData.set(DATA_BASE_DAMAGE, this.customDamage);
            this.setBaseDamage(this.customDamage);
        }
        if (tag.contains("ShooterLevel")) {
            this.shooterLevel = tag.getInt("ShooterLevel");
            this.entityData.set(DATA_SHOOTER_LEVEL, this.shooterLevel);
        }
        if (tag.contains("ArrowScale")) {
            this.arrowScale = tag.getFloat("ArrowScale");
            this.entityData.set(DATA_ARROW_SCALE, this.arrowScale);
        }
    }

    // ========== 获取方法 ==========

    public float getCustomDamage() {
        return this.customDamage;
    }

    public void setCustomDamage(float damage) {
        this.customDamage = damage;
        this.entityData.set(DATA_BASE_DAMAGE, damage);
        this.setBaseDamage(damage);
    }

    public int getShooterLevel() {
        return this.entityData.get(DATA_SHOOTER_LEVEL);
    }

    public void setShooterLevel(int level) {
        this.shooterLevel = level;
        this.entityData.set(DATA_SHOOTER_LEVEL, level);
    }

    public float getArrowScale() {
        return this.entityData.get(DATA_ARROW_SCALE);
    }

    public void setArrowScale(float scale) {
        this.arrowScale = scale;
        this.entityData.set(DATA_ARROW_SCALE, scale);
    }

    // 获取基础伤害（重写）
    @Override
    public double getBaseDamage() {
        return this.customDamage;
    }

    // 设置基础伤害（重写）
    @Override
    public void setBaseDamage(double damage) {
        this.customDamage = (float) damage;
        this.entityData.set(DATA_BASE_DAMAGE, this.customDamage);
        super.setBaseDamage(damage);
    }
}