package mod.wl114514.tower.entity.tower.tower;

import mod.wl114514.tower.Method_114514;
import mod.wl114514.tower.entity.arrow.DirtArrowEntity;
import mod.wl114514.tower.entity.father.TowerEntity;
import mod.wl114514.tower.init.TowerModEntities;
import mod.wl114514.tower.init.TowerModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;

import javax.annotation.Nullable;

public class DirtTowerEntity extends TowerEntity {
    private boolean placed = false;

    // 添加数据同步定义
    private static final EntityDataAccessor<Integer> DATA_LEVEL = SynchedEntityData.defineId(DirtTowerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_SCALE = SynchedEntityData.defineId(DirtTowerEntity.class, EntityDataSerializers.FLOAT);

    // 基础尺寸（塔的基础大小）
    private static final float BASE_WIDTH = 0.85F;
    private static final float BASE_HEIGHT = 2.4F;

    // 缩放参数
    private float scalePerLevel = 0.18F; // 每级增加18%
    private int maxLevel = 400; // 最大等级
    private float baseDamage = 0.2F; // 基础攻击力
    private float damagePerLevel = 0.1F; // 每级增加的攻击力

    // 自动升级相关变量
    private int ticksSinceLastUpgrade = 0;
    private int upgradeTickInterval = 600; // 600 tick = 20秒 (20 tick/秒)
    private boolean canAutoUpgrade = true; // 是否允许自动升级
    private int autoUpgradeMaxLevel = 400; // 自动升级的最大等级

    public DirtTowerEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setItemSlot(EquipmentSlot.MAINHAND, Items.BOW.getDefaultInstance());
        this.setNoAi(false);
        // 初始化等级和缩放
        this.entityData.set(DATA_LEVEL, 1);
        this.entityData.set(DATA_SCALE, 1.0F);
    }

    public DirtTowerEntity(PlayMessages.SpawnEntity packet, Level world) {
        this(TowerModEntities.DIRT_TOWER.get(), world);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        // 注册数据
        this.entityData.define(DATA_LEVEL, 1);
        this.entityData.define(DATA_SCALE, 1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 10D)
                .add(Attributes.ARMOR, 1.0D);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.placed) {
            this.setDeltaMovement(0, 0, 0);
            return;
        }
        super.travel(travelVector);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new TurretRangedAttackGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(
                this,
                LivingEntity.class,
                40,
                true,
                false,
                this::shouldAttackTarget
        ));
        this.targetSelector.addGoal(1, new RangedBowAttackGoal<>(this,2,2,2));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
        SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        this.playSound(SoundEvents.ROOTED_DIRT_PLACE,2f,1f);
        return retval;
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount){
        // 根据等级减少伤害
        float scale = this.getScale();
        amount = amount / scale; // 等级越高，受到的伤害越少

        if(damageSource.getEntity() instanceof Projectile){
            return false;
        }
        if(damageSource.is(DamageTypes.MAGIC)){
            return false;
        }

        if(damageSource.is(DamageTypes.FALL)){
            return false;
        }

        if(damageSource.is(DamageTypes.ON_FIRE)){
            return false;
        }

        if(damageSource.is(DamageTypes.IN_FIRE)){
            return false;
        }
        return super.hurt(damageSource, amount);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemStack = player.getMainHandItem();
        if (this.level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (itemStack.getItem() == Items.DIRT && this.getHealth() != this.getMaxHealth()) {
            return handleStickInteraction(this, player);
        } else {
            if(itemStack.getItem() instanceof PickaxeItem){
                this.discard();this.playSound(SoundEvents.ITEM_PICKUP);
                if (!this.level().isClientSide()) {
                    ItemEntity entityToSpawn = new ItemEntity(this.level(), this.getX(), this.getY(),this.getZ(), new ItemStack(TowerModItems.DIRT_TOWER_SPAWN_EGG.get()));
                    entityToSpawn.setPickUpDelay(10);
                    entityToSpawn.setUnlimitedLifetime();
                    this.level().addFreshEntity(entityToSpawn);
                }
            }
        }
        return null;
    }

    // 棍子交互：切换自动升级状态
    private InteractionResult handleStickInteraction(Entity entity, Player player) {
        this.playSound(SoundEvents.ROOTED_DIRT_BREAK, 2.0F, 1.0F);
        player.sendSystemMessage(Component.literal("§6" + Component.translatable("entity.tower.dirt_tower").getString() + " + " + (int)(this.getMaxHealth() * 0.05) + " HP"));

        player.getMainHandItem().shrink(1);
        this.heal((float) (this.getMaxHealth() * 0.05)); Method_114514.entity_use_command(this,"/particle minecraft:heart ~ ~2 ~");
        return InteractionResult.SUCCESS;
    }


    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        if (!level.isClientSide() && this.getTarget() != null) {
            Vec3 turretPos = this.getEyePosition();
            Vec3 targetPos = target.getEyePosition();
            Vec3 direction = targetPos.subtract(turretPos);

            double spread = 0.02;
            // 等级越高，精准度越高
            int level = this.getTLevel();
            spread = Math.max(0.005, spread - (level * 0.0005));

            direction = direction.add(
                    (this.random.nextDouble() - 0.5) * spread,
                    (this.random.nextDouble() - 0.5) * spread,
                    (this.random.nextDouble() - 0.5) * spread
            );

            DirtArrowEntity projectile = new DirtArrowEntity(TowerModEntities.DIRT_ARROW.get(), this.level());
            projectile.setOwner(this);
            float damage = baseDamage + (level - 1) * damagePerLevel;
            projectile.setBaseDamage(damage);
            projectile.setKnockback(0);

            this.playSound(
                    SoundEvents.ARROW_SHOOT,
                    2.0F,
                    0.8F + this.random.nextFloat() * 0.4F
            );
            projectile.setPos(this.getX(), this.getY() + this.getEyeHeight() * 1.2, this.getZ());

            // 等级越高，射速越快
            float speedMultiplier = 1.0F + (level - 1) * 0.05F;
            projectile.shoot(direction.x, direction.y, direction.z, velocity * 4.0F * speedMultiplier, 0);
            this.level().addFreshEntity(projectile);
        }
    }

    // ========== 等级和缩放系统 ==========

    // ... 其他代码保持不变 ...

// ========== 等级和缩放系统 ==========

    public int getTLevel() {
        return this.entityData.get(DATA_LEVEL);
    }

    public void setLevel(int level) {
        level = Math.max(1, Math.min(maxLevel, level));
        this.entityData.set(DATA_LEVEL, level);

        // 只在等级小于4时更新缩放
        if (level < 4) {
            this.updateScaleFromLevel();
            this.updateAttributesFromLevel();
        } else {
            // 等级>=4时保持最大缩放（3级时的缩放）
            this.updateAttributesFromLevel(); // 仍然更新属性，但不更新缩放
        }

        // 更新NBT数据，让渲染器也能访问
        this.getPersistentData().putDouble("level", level);
        this.getPersistentData().putDouble("scale", this.getScale());
    }

    public void levelUp() {
        int newLevel = this.getTLevel() + 1;
        if (newLevel <= maxLevel) {
            this.setLevel(newLevel);

            // 升级特效
            if (!this.level.isClientSide) {
                for (int i = 0; i < 10; i++) {
                    this.level.addParticle(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER,
                            this.getX() + (this.random.nextDouble() - 0.5) * 2,
                            this.getY() + this.random.nextDouble() * 3,
                            this.getZ() + (this.random.nextDouble() - 0.5) * 2,
                            0, 0.1, 0);
                }
            }
        }
    }

    public float getScale() {
        // 获取当前等级
        int level = this.getTLevel();

        // 如果等级>=4，返回3级时的缩放
        if (level >= 4) {
            // 计算3级时的缩放：1.0F + (3-1) * scalePerLevel
            return 1.0F + 2 * scalePerLevel;
        }

        // 等级<4时正常计算
        return this.entityData.get(DATA_SCALE);
    }

    private void setScale(float scale) {
        int level = this.getTLevel();

        // 只在等级小于4时设置缩放
        if (level < 4) {
            scale = Math.max(0.5F, Math.min(5.0F, scale)); // 限制0.5-5倍
            this.entityData.set(DATA_SCALE, scale);
            this.refreshDimensions();
        }
        // 等级>=4时不更新缩放，保持3级的大小
    }

    private void updateScaleFromLevel() {
        int level = this.getTLevel();

        // 只在等级小于4时更新缩放
        if (level < 4) {
            float newScale = 1.0F + (level - 1) * scalePerLevel;
            this.setScale(newScale);
        }
        // 等级>=4时不更新缩放
    }

    private void updateAttributesFromLevel() {
        int level = this.getTLevel();

        // 更新血量（无论等级多少都更新）
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0 * (1.0F + (level - 1) * 0.1F)); // 每级增加10%血量

        // 满血恢复
        this.setHealth(this.getMaxHealth());

        // 更新攻击范围（无论等级多少都更新）
        this.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(10.0 * (1.0F + (level - 1) * 0.1F));

        // 更新护甲（无论等级多少都更新）
        this.getAttribute(Attributes.ARMOR).setBaseValue(1.0 + (level - 1) * 0.5);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        int level = this.getTLevel();

        if (level < 4) {
            // 等级<4时根据缩放计算尺寸
            float currentScale = this.getScale();
            return EntityDimensions.scalable(
                    BASE_WIDTH * currentScale,
                    BASE_HEIGHT * currentScale
            );
        } else {
            // 等级>=4时返回3级时的尺寸
            float level3Scale = 1.0F + 2 * scalePerLevel;
            return EntityDimensions.scalable(
                    BASE_WIDTH * level3Scale,
                    BASE_HEIGHT * level3Scale
            );
        }
    }

    @Override
    public void refreshDimensions() {
        super.refreshDimensions();

        int level = this.getTLevel();

        // 只在等级小于4时更新碰撞箱
        if (level < 4) {
            // 确保碰撞箱正确更新
            float currentScale = this.getScale();
            if (currentScale != 1.0F) {
                // 重新计算并设置碰撞箱
                double newWidth = this.getBbWidth() * currentScale;
                double newHeight = this.getBbHeight() * currentScale;

                AABB newBoundingBox = new AABB(
                        -newWidth / 2.0D, 0.0D, -newWidth / 2.0D,
                        newWidth / 2.0D, newHeight, newWidth / 2.0D
                ).move(this.position());

                this.setBoundingBox(newBoundingBox);
            }
        } else {
            // 等级>=4时设置3级时的碰撞箱
            float level3Scale = 1.0F + 2 * scalePerLevel;
            double newWidth = BASE_WIDTH * level3Scale;
            double newHeight = BASE_HEIGHT * level3Scale;

            AABB newBoundingBox = new AABB(
                    -newWidth / 2.0D, 0.0D, -newWidth / 2.0D,
                    newWidth / 2.0D, newHeight, newWidth / 2.0D
            ).move(this.position());

            this.setBoundingBox(newBoundingBox);
        }
    }

    // 修改获取显示名称的方法
    @Override
    public void tick() {
        super.tick();
        this.setCustomNameVisible(true);

        // 更新显示名称，包含等级信息和大小状态
        int level = this.getTLevel();
        String sizeStatus = level < 4 ? "§a成长中" : "§6已定型";

        this.setCustomName(Component.literal("§6" + Component.translatable("entity.tower.dirt_tower").getString() +
                " Lv." + level + " | " + (int)this.getHealth() + "/" + (int)this.getMaxHealth()));

        if (this.placed) {
            this.setDeltaMovement(0, 0, 0);
        }

        // 自动回血（每400 tick）
        if (this.tickCount % 400 == 0 && !this.level.isClientSide && !(this.getHealth() == this.getMaxHealth())) {
            this.heal((float) (this.getMaxHealth() * 0.025));
            this.playSound(SoundEvents.ITEM_PICKUP, 2.0F, 1.0F);
            Method_114514.entity_use_command(this,"/particle minecraft:heart ~ ~2 ~");
        }

        // 自动升级（每800 tick）
        if (canAutoUpgrade) {
            ticksSinceLastUpgrade++;

            if (ticksSinceLastUpgrade >= upgradeTickInterval && this.getTLevel() < autoUpgradeMaxLevel) {
                this.performAutoUpgrade();
                ticksSinceLastUpgrade = 0; // 重置计时器
            }
        }

        // 每秒执行一次的其他逻辑
        if (this.tickCount % 20 == 0 && !this.level.isClientSide) {
            this.updateTargeting();
            this.clearFire();
        }
    }

    // 修改升级特效方法
    private void performAutoUpgrade() {
        int currentLevel = this.getTLevel();
        int newLevel = currentLevel + 1;

        if (newLevel <= autoUpgradeMaxLevel) {
            this.setLevel(newLevel);

            // 升级特效
            if (!this.level.isClientSide) {
                // 播放升级音效
                this.playSound(SoundEvents.PLAYER_LEVELUP, 1.0F, 0.8F + this.random.nextFloat() * 0.4F);

                // 粒子效果
                for (int i = 0; i < 15; i++) {
                    double offsetX = (this.random.nextDouble() - 0.5) * 2.0;
                    double offsetY = this.random.nextDouble() * 3.0;
                    double offsetZ = (this.random.nextDouble() - 0.5) * 2.0;

                    this.level.addParticle(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER,
                            this.getX() + offsetX,
                            this.getY() + offsetY,
                            this.getZ() + offsetZ,
                            0, 0.1, 0);
                }
                Method_114514.entity_use_command(this, "/particle minecraft:totem_of_undying ~ ~1 ~ 0.5 0.5 0.5 0.1 30");

                // 升级到4级时额外特效
                if (newLevel == 4) {
                    Method_114514.entity_use_command(this,
                            "/particle minecraft:dragon_breath ~ ~2 ~ 1 1 1 0.3 100");
                    this.playSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
                }
            }
        }
    }

// ... 其他代码保持不变 ...

    // ========== tick方法 ==========


    // ========== NBT保存和读取 ==========

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("EntityLevel", this.getTLevel());
        tag.putFloat("EntityScale", this.getScale());
        tag.putInt("UpgradeTicks", this.ticksSinceLastUpgrade);
        tag.putInt("UpgradeInterval", this.upgradeTickInterval);
        tag.putInt("AutoUpgradeMaxLevel", this.autoUpgradeMaxLevel);
        tag.putBoolean("CanAutoUpgrade", this.canAutoUpgrade);
        tag.putFloat("ScalePerLevel", this.scalePerLevel);
        tag.putInt("MaxLevel", this.maxLevel);
        tag.putFloat("BaseDamage", this.baseDamage);
        tag.putFloat("DamagePerLevel", this.damagePerLevel);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("EntityLevel")) {
            this.setLevel(tag.getInt("EntityLevel"));
        }
        if (tag.contains("EntityScale")) {
            this.setScale(tag.getFloat("EntityScale"));
        }
        if (tag.contains("UpgradeTicks")) {
            this.ticksSinceLastUpgrade = tag.getInt("UpgradeTicks");
        }
        if (tag.contains("UpgradeInterval")) {
            this.upgradeTickInterval = tag.getInt("UpgradeInterval");
        }
        if (tag.contains("AutoUpgradeMaxLevel")) {
            this.autoUpgradeMaxLevel = tag.getInt("AutoUpgradeMaxLevel");
        }
        if (tag.contains("CanAutoUpgrade")) {
            this.canAutoUpgrade = tag.getBoolean("CanAutoUpgrade");
        }
        if (tag.contains("ScalePerLevel")) {
            this.scalePerLevel = tag.getFloat("ScalePerLevel");
        }
        if (tag.contains("MaxLevel")) {
            this.maxLevel = tag.getInt("MaxLevel");
        }
        if (tag.contains("BaseDamage")) {
            this.baseDamage = tag.getFloat("BaseDamage");
        }
        if (tag.contains("DamagePerLevel")) {
            this.damagePerLevel = tag.getFloat("DamagePerLevel");
        }
    }

    // ========== 其他方法 ==========

    private static class TurretRangedAttackGoal extends RangedBowAttackGoal<DirtTowerEntity> {
        public TurretRangedAttackGoal(DirtTowerEntity turret) {
            super(turret, 0.0D, 40, 25.0F);
        }

        @Override
        public boolean canUse() {
            return this.mob.getTarget() != null &&
                    this.mob.getTarget().isAlive() &&
                    super.canUse();
        }

        protected void performRangedAttack(LivingEntity target, float velocity) {
            this.mob.performRangedAttack(target, velocity);
        }

        @Override
        public void tick() {
            LivingEntity target = this.mob.getTarget();
            if (target == null) return;

            this.mob.getLookControl().setLookAt(
                    target,
                    30.0F,
                    30.0F
            );

            double distanceSqr = this.mob.distanceToSqr(target);
            boolean canSee = this.mob.getSensing().hasLineOfSight(target);

            if (canSee) {
                this.seeTime++;
            } else {
                this.seeTime = 0;
            }

            if (this.seeTime >= 20) {
                this.attackTime++;

                if (this.attackTime >= this.getAttackInterval()) {
                    if (canSee) {
                        float pullPower = 1.1f;
                        this.performRangedAttack(target, pullPower);
                        this.attackTime = 0;
                    }
                }

            } else {
                this.attackTime = -1;
            }

        }

        protected int getAttackInterval() {
            // 根据等级调整攻击间隔（等级越高攻击越快）
            int level = this.mob.getTLevel();
            int baseInterval = 60;
            return Math.max(20, baseInterval - (level * 2)); // 每级减少2tick，最少20tick
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double renderDistance = 64.0 * 64.0;
        return distance < renderDistance;
    }

    public void place(Level level, double x, double y, double z) {
        this.setPos(x, y, z);
        this.placed = true;
        this.setDeltaMovement(0, 0, 0);
    }

    public boolean isPlaced() {
        return this.placed;
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        if (!this.level().isClientSide()) {
            // 根据等级掉落更多物品
            int level = this.getTLevel();
            int dirtCount = 2 + (level / 3); // 每3级多掉一个泥土z

            for (int i = 0; i < dirtCount; i++) {
                ItemEntity entityToSpawn = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), new ItemStack(Items.DIRT));
                entityToSpawn.setPickUpDelay(10);
                entityToSpawn.setUnlimitedLifetime();
                this.level().addFreshEntity(entityToSpawn);
            }
        }
        super.die(source);
    }
}