package mod.wl114514.tower.entity.boomerang;

import mod.wl114514.tower.Method_114514;
import mod.wl114514.tower.entity.father.BuffTowerEntity;
import mod.wl114514.tower.entity.father.TowerEntity;
import mod.wl114514.tower.init.TowerModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;

public class BoomerangEntity extends Projectile {
    // 数据同步
    private static final EntityDataAccessor<Boolean> DATA_IS_RETURNING = SynchedEntityData.defineId(BoomerangEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(BoomerangEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_HIT_COUNT = SynchedEntityData.defineId(BoomerangEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_TICKS_IN_AIR = SynchedEntityData.defineId(BoomerangEntity.class, EntityDataSerializers.INT);

    // 配置参数
    private float damage = 8.0f;
    private float maxRange = 30.0f;        // 最大飞行距离
    private float forwardSpeed = 1.2f;     // 前进速度
    private float returnSpeed = 1.5f;      // 返回速度
    private int maxHits = 5;               // 最大击中次数
    private float rotationSpeed = 45.0f;   // 旋转速度（度/帧）

    // 状态变量
    private Vec3 launchPos;                // 发射位置
    private Vec3 targetDirection;          // 目标方向
    private LivingEntity owner;            // 发射者
    private Set<Integer> hitEntities = new HashSet<>(); // 已击中实体

    // 内部状态
    private int currentHits = 0;
    private float currentRotation = 0.0f;
    private boolean hasReachedMaxRange = false;
    private int stuckTicks = 0;
    private final int maxStuckTicks = 40;  // 最大卡住时间

    public BoomerangEntity(EntityType<? extends BoomerangEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);           // 关闭重力
        initData();
    }

    public BoomerangEntity(Level level, LivingEntity thrower) {
        this(TowerModEntities.BOOMERANG.get(), level);
        this.owner = thrower;
        this.launchPos = thrower.position();
    }

    public BoomerangEntity(Level level, double x, double y, double z) {
        this(TowerModEntities.BOOMERANG.get(), level);
        this.setPos(x, y, z);
        this.launchPos = new Vec3(x, y, z);
    }

    public BoomerangEntity(PlayMessages.SpawnEntity spawnEntity, Level level) {
        this(TowerModEntities.BOOMERANG.get(), level);
    }

    private void initData() {
        this.entityData.set(DATA_IS_RETURNING, false);
        this.entityData.set(DATA_DAMAGE, damage);
        this.entityData.set(DATA_HIT_COUNT, 0);
        this.entityData.set(DATA_TICKS_IN_AIR, 0);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_IS_RETURNING, false);
        this.entityData.define(DATA_DAMAGE, 8.0f);
        this.entityData.define(DATA_HIT_COUNT, 0);
        this.entityData.define(DATA_TICKS_IN_AIR, 0);
    }

    // ========== 发射方法 ==========

    /**
     * 发射回旋镖到指定方向
     */
    public void launch(LivingEntity shooter, float yaw, float pitch, float power) {
        this.owner = shooter;
        this.launchPos = shooter.position();

        // 计算发射方向
        float yawRad = yaw * ((float)Math.PI / 180f);
        float pitchRad = pitch * ((float)Math.PI / 180f);

        // 水平发射：X和Z方向
        double dirX = -Math.sin(yawRad) * Math.cos(pitchRad);
        double dirY = -Math.sin(pitchRad);
        double dirZ = Math.cos(yawRad) * Math.cos(pitchRad);

        this.targetDirection = new Vec3(dirX, 0, dirZ).normalize(); // 只取水平方向

        // 设置初始速度（power影响速度）
        float speedMultiplier = 1.0f + power * 0.5f;
        Vec3 initialMotion = this.targetDirection.scale(forwardSpeed * speedMultiplier);
        this.setDeltaMovement(initialMotion);

        // 设置初始位置（在发射者前方）
        Vec3 offset = this.targetDirection.scale(1.0);
        this.setPos(
                shooter.getX() + offset.x,
                shooter.getEyeY() - 0.2, // 稍低于眼睛
                shooter.getZ() + offset.z
        );

        this.hasReachedMaxRange = false;
        this.currentHits = 0;
        this.hitEntities.clear();
    }

    /**
     * 简单发射方法（使用玩家朝向）
     */
    public void launchFromPlayer(LivingEntity shooter, float power) {
        launch(shooter, shooter.getYRot(), 0, power); // 俯仰角设为0，水平发射
    }

    // ========== 更新逻辑 ==========

    @Override
    public void tick() {
        super.tick();

        // 更新计时器
        int ticks = this.entityData.get(DATA_TICKS_IN_AIR) + 1;
        this.entityData.set(DATA_TICKS_IN_AIR, ticks);

        // 更新旋转
        currentRotation += rotationSpeed;
        if (currentRotation >= 360.0f) {
            currentRotation -= 360.0f;
        }

        // 超时消失（安全机制）
        if (ticks > 460) {
            this.discard();
            return;
        }

        // 检查是否应该返回
        if (!this.entityData.get(DATA_IS_RETURNING)) {
            checkShouldReturn();
        }

        // 更新运动
        updateMovement();

        // 更新旋转显示
        updateRotation();

        // 碰撞检测
        checkCollisions();
    }

    /**
     * 检查是否应该开始返回
     */
    private void checkShouldReturn() {
        // 计算飞行距离
        if(launchPos == null){
            return;
        }
        double distanceTraveled = this.position().distanceTo(launchPos);

        // 条件1：达到最大射程
        if (distanceTraveled >= maxRange) {
            startReturning();
            return;
        }

        // 条件2：达到最大击中次数
        if (currentHits >= maxHits) {
            startReturning();
            return;
        }

        // 条件3：速度过低（卡住了）
        if (this.getDeltaMovement().lengthSqr() < 0.01) {
            stuckTicks++;
            if (stuckTicks > maxStuckTicks) {
                startReturning();
            }
        } else {
            stuckTicks = 0;
        }
    }

    /**
     * 开始返回
     */
    private void startReturning() {
        if (!this.entityData.get(DATA_IS_RETURNING)) {
            this.entityData.set(DATA_IS_RETURNING, true);
            this.hasReachedMaxRange = true;
            this.hitEntities.clear(); // 返回时可以重新击中
        }
    }

    /**
     * 更新运动
     */
    private void updateMovement() {
        Vec3 currentMotion = this.getDeltaMovement();
        Vec3 newMotion;

        if (this.entityData.get(DATA_IS_RETURNING)) {
            // 返回模式：飞向发射者
            if (owner == null || !owner.isAlive()) {
                this.discard();
                return;
            }

            // 计算返回方向
            Vec3 toOwner = owner.getEyePosition().subtract(this.position());
            double distance = toOwner.length();

            // 如果很近，直接回收
            if (distance < 1.0) {
                retrieveBoomerang();
                return;
            }

            // 归一化方向
            Vec3 returnDir = toOwner.normalize();

            // 返回速度（距离越远速度越快）
            float speed = returnSpeed * (float)Math.min(1.0 + distance * 0.1, 2.0) + 1.5f;
            newMotion = returnDir.scale(speed);

        } else {
            // 前进模式
            if (targetDirection == null) {
                targetDirection = new Vec3(1, 0, 0); // 默认方向
            }

            // 轻微减速模拟空气阻力
            double speed = currentMotion.length();
            if (speed > 0.1) {
                newMotion = currentMotion.scale(0.98); // 轻微减速
            } else {
                newMotion = currentMotion;
            }
        }

        // 更新位置
        this.setDeltaMovement(newMotion);
        this.setPos(
                this.getX() + newMotion.x,
                this.getY() + newMotion.y,
                this.getZ() + newMotion.z
        );
    }

    /**
     * 更新旋转（只水平旋转）
     */
    protected void updateRotation() {
        this.setYRot(currentRotation);
        this.yRotO = this.getYRot();

        // 固定X轴旋转为0，不上下翻转
        this.setXRot(0);
        this.xRotO = 0;
    }

    /**
     * 碰撞检测
     */
    private void checkCollisions() {
        if (this.level.isClientSide) return;

        // 检测实体碰撞
        AABB collisionBox = this.getBoundingBox().inflate(0.5);
        for (LivingEntity entity : this.level.getEntitiesOfClass(LivingEntity.class, collisionBox)) {
            if (entity != owner && !hitEntities.contains(entity.getId()) && entity.isAlive()) {
                onHitEntity(entity);
                break; // 一次只击中一个实体
            }
        }

        // 检测方块碰撞（简化版）
        if (!this.level.isEmptyBlock(this.blockPosition())) {
            onHitBlock();
        }
    }

    /**
     * 击中实体
     */
    private void onHitEntity(@NotNull LivingEntity target) {
        // 造成伤害
        // 轻微击退
        if(!(target instanceof Player) && !(target instanceof TowerEntity) && !(target instanceof BuffTowerEntity) && target instanceof LivingEntity) {
            float damageAmount = this.entityData.get(DATA_DAMAGE);
            target.hurt(DamageSource.thrown(this,target), damageAmount);
            Method_114514.entity_use_command(target,"/particle minecraft:crit ~ ~1.2 ~ 0.1 0.1 0.1 0.5 100");
            Vec3 knockback = this.getDeltaMovement().normalize().scale(0.3);
            target.setDeltaMovement(target.getDeltaMovement().add(knockback));
        }

        // 记录击中
        hitEntities.add(target.getId());
        currentHits++;
        this.entityData.set(DATA_HIT_COUNT, currentHits);

        // 播放音效
        this.playSound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_CRIT,
                0.8f, 1.0f + this.random.nextFloat() * 0.3f);

        // 弹射效果
        if (!this.entityData.get(DATA_IS_RETURNING)) {
            bounceOffEntity(target);
        }
    }

    /**
     * 弹射效果
     */
    private void bounceOffEntity(@NotNull Entity target) {
        // 计算反射方向
        Vec3 incoming = this.getDeltaMovement().normalize();
        Vec3 normal = this.position().subtract(target.position()).normalize();

        // 水平反射（忽略Y分量）
        incoming = new Vec3(incoming.x, 0, incoming.z).normalize();
        normal = new Vec3(normal.x, 0, normal.z).normalize();

        Vec3 reflected = incoming.subtract(normal.scale(2 * incoming.dot(normal)));

        // 反射后速度减半
        double newSpeed = this.getDeltaMovement().length() * 0.7;
        this.setDeltaMovement(reflected.normalize().scale(newSpeed));

        // 更新目标方向
        this.targetDirection = reflected.normalize();
    }

    /**
     * 击中方块
     */
    private void onHitBlock() {
        // 简单反弹
        Vec3 motion = this.getDeltaMovement();
        if (motion.lengthSqr() > 0.01) {
            // 水平反弹
            Vec3 newMotion = new Vec3(-motion.x * 0.5, 0, -motion.z * 0.5);
            this.setDeltaMovement(newMotion);
            this.targetDirection = newMotion.normalize();

            // 播放音效
            this.playSound(net.minecraft.sounds.SoundEvents.ITEM_FRAME_BREAK,
                    0.3f, 1.0f + this.random.nextFloat() * 0.2f);
        } else {
            // 速度太低，开始返回
            startReturning();
        }
    }

    /**
     * 回收回旋镖
     */
    private void retrieveBoomerang() {
        this.discard();
    }

    // ========== 视觉效果 ==========

    /**
     * 生成轨迹粒子
     */
    private void spawnTrailParticles() {
        if (this.tickCount % 2 == 0) {
            // 主轨迹粒子
            for (int i = 0; i < 2; i++) {
                double offsetX = (this.random.nextDouble() - 0.5) * 0.3;
                double offsetY = (this.random.nextDouble() - 0.5) * 0.3;
                double offsetZ = (this.random.nextDouble() - 0.5) * 0.3;

                this.level.addParticle(
                        this.entityData.get(DATA_IS_RETURNING) ?
                                net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER :
                                net.minecraft.core.particles.ParticleTypes.CRIT,
                        this.getX() + offsetX,
                        this.getY() + offsetY,
                        this.getZ() + offsetZ,
                        0, 0.02, 0
                );
            }

            // 旋转特效粒子
            if (this.tickCount % 3 == 0) {
                double angle = Math.toRadians(currentRotation);
                double radius = 0.4;
                double particleX = this.getX() + Math.cos(angle) * radius;
                double particleZ = this.getZ() + Math.sin(angle) * radius;

                this.level.addParticle(
                        net.minecraft.core.particles.ParticleTypes.ENCHANT,
                        particleX,
                        this.getY() + 0.1,
                        particleZ,
                        0, 0.01, 0
                );
            }
        }
    }

    // ========== 配置方法 ==========

    public void setDamage(float damage) {
        this.damage = damage;
        this.entityData.set(DATA_DAMAGE, damage);
    }

    public void setMaxRange(float range) {
        this.maxRange = range;
    }

    public void setForwardSpeed(float speed) {
        this.forwardSpeed = speed;
    }

    public void setReturnSpeed(float speed) {
        this.returnSpeed = speed;
    }

    public void setMaxHits(int hits) {
        this.maxHits = hits;
    }

    public void setRotationSpeed(float speed) {
        this.rotationSpeed = speed;
    }

    public float getDamage() {
        return this.entityData.get(DATA_DAMAGE);
    }

    public boolean isReturning() {
        return this.entityData.get(DATA_IS_RETURNING);
    }

    public int getHitCount() {
        return this.entityData.get(DATA_HIT_COUNT);
    }

    public int getTicksInAir() {
        return this.entityData.get(DATA_TICKS_IN_AIR);
    }

    // ========== 数据保存和读取 ==========

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("IsReturning", this.entityData.get(DATA_IS_RETURNING));
        tag.putFloat("Damage", this.entityData.get(DATA_DAMAGE));
        tag.putInt("HitCount", this.entityData.get(DATA_HIT_COUNT));
        tag.putInt("TicksInAir", this.entityData.get(DATA_TICKS_IN_AIR));
        tag.putFloat("MaxRange", maxRange);
        tag.putFloat("ForwardSpeed", forwardSpeed);
        tag.putFloat("ReturnSpeed", returnSpeed);
        tag.putInt("MaxHits", maxHits);
        tag.putFloat("RotationSpeed", rotationSpeed);
        tag.putFloat("CurrentRotation", currentRotation);
        tag.putBoolean("HasReachedMaxRange", hasReachedMaxRange);
        tag.putInt("StuckTicks", stuckTicks);

        // 保存发射位置
        if (launchPos != null) {
            tag.putDouble("LaunchX", launchPos.x);
            tag.putDouble("LaunchY", launchPos.y);
            tag.putDouble("LaunchZ", launchPos.z);
        }

        // 保存方向
        if (targetDirection != null) {
            tag.putDouble("DirX", targetDirection.x);
            tag.putDouble("DirY", targetDirection.y);
            tag.putDouble("DirZ", targetDirection.z);
        }

        // 保存已击中实体
        int[] hitArray = hitEntities.stream().mapToInt(Integer::intValue).toArray();
        tag.putIntArray("HitEntities", hitArray);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        // 读取基本数据
        if (tag.contains("IsReturning")) {
            this.entityData.set(DATA_IS_RETURNING, tag.getBoolean("IsReturning"));
        }
        if (tag.contains("Damage")) {
            this.entityData.set(DATA_DAMAGE, tag.getFloat("Damage"));
            this.damage = tag.getFloat("Damage");
        }
        if (tag.contains("HitCount")) {
            this.entityData.set(DATA_HIT_COUNT, tag.getInt("HitCount"));
            this.currentHits = tag.getInt("HitCount");
        }
        if (tag.contains("TicksInAir")) {
            this.entityData.set(DATA_TICKS_IN_AIR, tag.getInt("TicksInAir"));
        }

        // 读取配置
        if (tag.contains("MaxRange")) maxRange = tag.getFloat("MaxRange");
        if (tag.contains("ForwardSpeed")) forwardSpeed = tag.getFloat("ForwardSpeed");
        if (tag.contains("ReturnSpeed")) returnSpeed = tag.getFloat("ReturnSpeed");
        if (tag.contains("MaxHits")) maxHits = tag.getInt("MaxHits");
        if (tag.contains("RotationSpeed")) rotationSpeed = tag.getFloat("RotationSpeed");
        if (tag.contains("CurrentRotation")) currentRotation = tag.getFloat("CurrentRotation");
        if (tag.contains("HasReachedMaxRange")) hasReachedMaxRange = tag.getBoolean("HasReachedMaxRange");
        if (tag.contains("StuckTicks")) stuckTicks = tag.getInt("StuckTicks");

        // 读取位置和方向
        if (tag.contains("LaunchX")) {
            launchPos = new Vec3(
                    tag.getDouble("LaunchX"),
                    tag.getDouble("LaunchY"),
                    tag.getDouble("LaunchZ")
            );
        }

        if (tag.contains("DirX")) {
            targetDirection = new Vec3(
                    tag.getDouble("DirX"),
                    tag.getDouble("DirY"),
                    tag.getDouble("DirZ")
            );
        }

        // 读取已击中实体
        hitEntities.clear();
        if (tag.contains("HitEntities")) {
            int[] hitArray = tag.getIntArray("HitEntities");
            for (int id : hitArray) {
                hitEntities.add(id);
            }
        }
    }

    @Override
    protected void onHit(@NotNull HitResult result) {
        // 使用自定义碰撞检测，不调用父类方法
    }
}