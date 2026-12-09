package mod.wl114514.tower.entity.bomb;

import mod.wl114514.tower.Method_114514;
import mod.wl114514.tower.entity.father.BuffTowerEntity;
import mod.wl114514.tower.entity.father.TowerEntity;
import mod.wl114514.tower.init.TowerModEntities;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;

import java.util.Comparator;
import java.util.List;

public class MortarBombEntity extends Projectile {
    // 数据同步定义
    private static final EntityDataAccessor<Float> DATA_GRAVITY = SynchedEntityData.defineId(MortarBombEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_HAS_TARGET = SynchedEntityData.defineId(MortarBombEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_TARGET_X = SynchedEntityData.defineId(MortarBombEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TARGET_Y = SynchedEntityData.defineId(MortarBombEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TARGET_Z = SynchedEntityData.defineId(MortarBombEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_EXPLOSION_RADIUS = SynchedEntityData.defineId(MortarBombEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(MortarBombEntity.class, EntityDataSerializers.FLOAT);

    // 抛物线计算相关
    private Vec3 launchVelocity;
    private double gravity = 0.02D;
    private double airResistance = 1D;
    private int fuseTime = 10000;
    private int age = 0;
    private boolean hasHitGround = false;

    // 目标位置
    private Vec3 targetPos;
    private boolean isGuided = false;

    // 地面检测相关
    private int groundCheckCooldown = 0;
    private static final int GROUND_CHECK_INTERVAL = 2;

    // 爆炸相关
    private boolean causeFire = false; // 是否引起火灾
    private boolean blockDamage = true; // 是否破坏方块
    private Explosion.BlockInteraction explosionType = Explosion.BlockInteraction.NONE; // 爆炸类型

    public MortarBombEntity(EntityType<? extends MortarBombEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(false);
        initData();
    }

    public MortarBombEntity(Level level, LivingEntity shooter) {
        this(TowerModEntities.MORTAR_BOMB.get(), level);
        this.setOwner(shooter);
    }

    public MortarBombEntity(Level level, double x, double y, double z) {
        this(TowerModEntities.MORTAR_BOMB.get(), level);
        this.setPos(x, y, z);
    }

    public MortarBombEntity(PlayMessages.SpawnEntity spawnEntity, Level level) {
        this(TowerModEntities.MORTAR_BOMB.get(), level);
    }

    private void initData() {
        this.entityData.set(DATA_GRAVITY, 0.05F);
        this.entityData.set(DATA_HAS_TARGET, false);
        this.entityData.set(DATA_TARGET_X, 0F);
        this.entityData.set(DATA_TARGET_Y, 0F);
        this.entityData.set(DATA_TARGET_Z, 0F);
        this.entityData.set(DATA_EXPLOSION_RADIUS, 4.0F);
        this.entityData.set(DATA_DAMAGE, 10.0F);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_GRAVITY, 0.05F);
        this.entityData.define(DATA_HAS_TARGET, false);
        this.entityData.define(DATA_TARGET_X, 0F);
        this.entityData.define(DATA_TARGET_Y, 0F);
        this.entityData.define(DATA_TARGET_Z, 0F);
        this.entityData.define(DATA_EXPLOSION_RADIUS, 4.0F);
        this.entityData.define(DATA_DAMAGE, 10.0F);
    }

    // ========== 发射方法 ==========

    public void launchToPosition(LivingEntity shooter, double targetX, double targetY, double targetZ, float power) {
        this.setOwner(shooter);
        this.targetPos = new Vec3(targetX, targetY, targetZ);

        this.entityData.set(DATA_HAS_TARGET, true);
        this.entityData.set(DATA_TARGET_X, (float)targetX);
        this.entityData.set(DATA_TARGET_Y, (float)targetY);
        this.entityData.set(DATA_TARGET_Z, (float)targetZ);

        calculateParabolicTrajectory(targetX, targetY, targetZ, power);
    }

    public void launchWithVelocity(LivingEntity shooter, double velocityX, double velocityY, double velocityZ) {
        this.setOwner(shooter);
        this.setDeltaMovement(velocityX, velocityY, velocityZ);
        this.launchVelocity = this.getDeltaMovement();
    }

    public void launchToEntity(LivingEntity shooter, Entity target, float power) {
        double predictX = target.getX() + target.getDeltaMovement().x * 20;
        double predictY = target.getY();
        double predictZ = target.getZ() + target.getDeltaMovement().z * 20;

        this.launchToPosition(shooter, predictX, predictY, predictZ, power);
        this.isGuided = true;
    }

    // ========== 抛物线轨迹计算 ==========

    private void calculateParabolicTrajectory(double targetX, double targetY, double targetZ, float power) {
        double dx = targetX - this.getX();
        double dy = targetY - this.getY();
        double dz = targetZ - this.getZ();

        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);

        double launchAngle = Math.PI / 4;
        double g = this.gravity;

        double requiredVelocity = Math.sqrt((g * horizontalDistance) / Math.sin(2 * launchAngle));
        requiredVelocity *= power;

        double velocityY = requiredVelocity * Math.sin(launchAngle);
        double horizontalVelocity = requiredVelocity * Math.cos(launchAngle);

        double dirX = dx / horizontalDistance;
        double dirZ = dz / horizontalDistance;

        double velocityX = dirX * horizontalVelocity;
        double velocityZ = dirZ * horizontalVelocity;

        this.setDeltaMovement(velocityX, velocityY, velocityZ);
        this.launchVelocity = this.getDeltaMovement();
    }

    // ========== 实体更新逻辑 ==========

    @Override
    public void tick() {
        super.tick();
        this.age++;

        if (this.age >= fuseTime) {
            explode();
            return;
        }

        if (hasHitGround) {
            explode();
            return;
        }

        updateParabolicMotion();

        if (isGuided && targetPos != null && this.age < fuseTime - 20) {
            adjustTrajectory();
        }

        checkGroundCollision();

        checkEntityCollision();

        updateRotation();

        if (this.level.isClientSide && this.age % 2 == 0) {
            spawnTrailParticles();
        }
    }

    private void updateParabolicMotion() {
        Vec3 motion = this.getDeltaMovement();
        double newMotionY = motion.y - gravity;
        double newMotionX = motion.x * airResistance;
        double newMotionZ = motion.z * airResistance;

        this.setDeltaMovement(newMotionX, newMotionY, newMotionZ);

        this.setPos(
                this.getX() + this.getDeltaMovement().x,
                this.getY() + this.getDeltaMovement().y,
                this.getZ() + this.getDeltaMovement().z
        );
    }

    private void checkGroundCollision() {
        if (groundCheckCooldown > 0) {
            groundCheckCooldown--;
            return;
        }

        groundCheckCooldown = GROUND_CHECK_INTERVAL;

        BlockPos currentPos = new BlockPos(
                (int)Math.floor(this.getX()),
                (int)Math.floor(this.getY()),
                (int)Math.floor(this.getZ())
        );

        BlockPos belowPos = currentPos.below();

        if (!this.level.isEmptyBlock(belowPos)) {
            if (isSolidGround(belowPos)) {
                markAsHitGround();
                return;
            }
        }

        if (this.getDeltaMovement().y < 0) {
            double nextY = this.getY() + this.getDeltaMovement().y;
            BlockPos nextPos = new BlockPos(
                    (int)Math.floor(this.getX()),
                    (int)Math.floor(nextY),
                    (int)Math.floor(this.getZ())
            );

            if (!this.level.isEmptyBlock(nextPos)) {
                markAsHitGround();
                return;
            }

            for (int i = 1; i <= 3; i++) {
                BlockPos checkPos = currentPos.below(i);
                if (!this.level.isEmptyBlock(checkPos)) {
                    double distanceToGround = this.getY() - checkPos.getY();
                    double timeToHit = distanceToGround / Math.abs(this.getDeltaMovement().y);

                    if (timeToHit < 2.0) {
                        markAsHitGround();
                        return;
                    }
                    break;
                }
            }
        }
    }

    private boolean isSolidGround(BlockPos pos) {
        return true;
    }

    private void markAsHitGround() {
        if (!hasHitGround) {
            hasHitGround = true;
        }
    }

    private void checkEntityCollision() {
        if (!this.level.isClientSide) {
            AABB boundingBox = this.getBoundingBox().inflate(0.3);

            for (Entity entity : this.level.getEntities(this, boundingBox)) {
                if (entity != this.getOwner() && !(entity instanceof MortarBombEntity)) {
                    onHitEntity(entity);
                    break;
                }
            }
        }
    }

    private void onHitEntity(Entity entity) {
        float damage = this.entityData.get(DATA_DAMAGE);
        if (damage > 0 && entity instanceof LivingEntity livingEntity) {
            livingEntity.hurt(DamageSource.GENERIC, damage);
        }

        explode();
    }

    private void adjustTrajectory() {
        if (targetPos == null) return;

        Vec3 toTarget = targetPos.subtract(this.position());
        double distanceToTarget = toTarget.length();

        if (distanceToTarget < 10.0) {
            Vec3 desiredDirection = toTarget.normalize();
            Vec3 currentVelocity = this.getDeltaMovement();

            double turnRate = 0.1;
            Vec3 newVelocity = currentVelocity.scale(1.0 - turnRate)
                    .add(desiredDirection.scale(currentVelocity.length() * turnRate));

            newVelocity = newVelocity.normalize().scale(currentVelocity.length());

            this.setDeltaMovement(newVelocity);
        }
    }

    protected void updateRotation() {
        Vec3 motion = this.getDeltaMovement();
        if (motion.length() > 0.001) {
            float yaw = (float) Math.toDegrees(Math.atan2(motion.x, motion.z));
            double horizontalSpeed = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            float pitch = (float) Math.toDegrees(Math.atan2(motion.y, horizontalSpeed));

            this.setYRot(yaw);
            this.setXRot(pitch);

            this.yRotO = yaw;
            this.xRotO = pitch;
        }
    }

    // ========== 爆炸效果（改为使用 level.explode()） ==========

    /**
     * 爆炸方法 - 使用 level.explode()
     */
    private void explode() {
        if (!this.level.isClientSide) {
            float radius = this.entityData.get(DATA_EXPLOSION_RADIUS);
            boolean fire = false;
            // 使用 level.explode() 创建原版爆炸
            this.level.explode(
                    this, // 爆炸源
                    this.getX(), this.getY(), this.getZ(), // 爆炸位置
                    radius, // 爆炸半径
                    fire, // 是否引起火灾
                    this.explosionType // 爆炸类型
            );
            final Vec3 _center0 = new Vec3(this.getX(),this.getY(),this.getZ());
            List<Entity> _entfound0 = this.getLevel().getEntitiesOfClass(Entity.class, new AABB(_center0, _center0).inflate(8.5d / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center0))).toList();
            for (Entity entityiterator : _entfound0) {
                if(!(entityiterator instanceof Player) && !(entityiterator instanceof TowerEntity) && !(entityiterator instanceof BuffTowerEntity) && entityiterator instanceof LivingEntity)
                    entityiterator.hurt(DamageSource.GENERIC,12.5f);
            }
            // 移除实体
            Method_114514.entity_use_command(this,"/particle minecraft:smoke ~ ~ ~ 0.1 0.1 0.1 0.18 250");
            Method_114514.entity_use_command(this,"/particle minecraft:flame ~ ~ ~ 0.1 0.1 0.1 0.17 450");
            Method_114514.entity_use_command(this,"/particle minecraft:cloud ~ ~ ~ 0.21 0.52 0.21 0.15 200");
            Method_114514.entity_use_command(this,"/particle minecraft:flash");
            this.discard();
        }
    }

    // ========== 简化版视觉效果（只保留轨迹粒子） ==========

    private void spawnTrailParticles() {
        // 只保留简单的烟雾轨迹
        this.level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE,
                this.getX(),
                this.getY(),
                this.getZ(),
                0, 0.01, 0);
    }

    // ========== 数据保存和读取 ==========

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Gravity", this.entityData.get(DATA_GRAVITY));
        tag.putBoolean("HasTarget", this.entityData.get(DATA_HAS_TARGET));
        tag.putFloat("TargetX", this.entityData.get(DATA_TARGET_X));
        tag.putFloat("TargetY", this.entityData.get(DATA_TARGET_Y));
        tag.putFloat("TargetZ", this.entityData.get(DATA_TARGET_Z));
        tag.putFloat("ExplosionRadius", this.entityData.get(DATA_EXPLOSION_RADIUS));
        tag.putFloat("Damage", this.entityData.get(DATA_DAMAGE));
        tag.putInt("FuseTime", this.fuseTime);
        tag.putInt("Age", this.age);
        tag.putBoolean("IsGuided", this.isGuided);
        tag.putBoolean("HasHitGround", this.hasHitGround);
        tag.putBoolean("CauseFire", this.causeFire);
        tag.putBoolean("BlockDamage", this.blockDamage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Gravity")) {
            this.entityData.set(DATA_GRAVITY, tag.getFloat("Gravity"));
            this.gravity = tag.getFloat("Gravity");
        }
        if (tag.contains("HasTarget")) {
            this.entityData.set(DATA_HAS_TARGET, tag.getBoolean("HasTarget"));
        }
        if (tag.contains("TargetX")) {
            this.entityData.set(DATA_TARGET_X, tag.getFloat("TargetX"));
        }
        if (tag.contains("TargetY")) {
            this.entityData.set(DATA_TARGET_Y, tag.getFloat("TargetY"));
        }
        if (tag.contains("TargetZ")) {
            this.entityData.set(DATA_TARGET_Z, tag.getFloat("TargetZ"));
        }
        if (tag.contains("ExplosionRadius")) {
            this.entityData.set(DATA_EXPLOSION_RADIUS, tag.getFloat("ExplosionRadius"));
        }
        if (tag.contains("Damage")) {
            this.entityData.set(DATA_DAMAGE, tag.getFloat("Damage"));
        }
        if (tag.contains("FuseTime")) {
            this.fuseTime = tag.getInt("FuseTime");
        }
        if (tag.contains("Age")) {
            this.age = tag.getInt("Age");
        }
        if (tag.contains("IsGuided")) {
            this.isGuided = tag.getBoolean("IsGuided");
        }
        if (tag.contains("HasHitGround")) {
            this.hasHitGround = tag.getBoolean("HasHitGround");
        }
        if (tag.contains("CauseFire")) {
            this.causeFire = tag.getBoolean("CauseFire");
        }
        if (tag.contains("BlockDamage")) {
            this.blockDamage = tag.getBoolean("BlockDamage");
            this.explosionType = Explosion.BlockInteraction.NONE;
        }

        if (this.entityData.get(DATA_HAS_TARGET)) {
            this.targetPos = new Vec3(
                    this.entityData.get(DATA_TARGET_X),
                    this.entityData.get(DATA_TARGET_Y),
                    this.entityData.get(DATA_TARGET_Z)
            );
        }
    }

    // ========== 配置方法 ==========

    public void setGravity(double gravity) {
        this.gravity = gravity;
        this.entityData.set(DATA_GRAVITY, (float) gravity);
    }

    public void setExplosionRadius(float radius) {
        this.entityData.set(DATA_EXPLOSION_RADIUS, radius);
    }

    public void setDamage(float damage) {
        this.entityData.set(DATA_DAMAGE, damage);
    }

    public void setFuseTime(int fuseTime) {
        this.fuseTime = fuseTime;
    }

    public void setGuided(boolean guided) {
        this.isGuided = guided;
    }

    public void setCauseFire(boolean causeFire) {
        this.causeFire = causeFire;
    }

    public void setBlockDamage(boolean blockDamage) {
        this.blockDamage = blockDamage;
        this.explosionType = Explosion.BlockInteraction.NONE;
    }

    public void setExplosionType(Explosion.BlockInteraction type) {
        this.explosionType = type;
    }

    public float getExplosionRadius() {
        return this.entityData.get(DATA_EXPLOSION_RADIUS);
    }

    public float getDamage() {
        return this.entityData.get(DATA_DAMAGE);
    }

    // 重写父类方法
    @Override
    protected void onHit(net.minecraft.world.phys.HitResult result) {
        // 不调用父类方法
    }

    public boolean hasHitGround() {
        return hasHitGround;
    }

    public double getHeightAboveGround() {
        for (int i = 0; i < 10; i++) {
            BlockPos checkPos = new BlockPos(
                    (int)Math.floor(this.getX()),
                    (int)Math.floor(this.getY()) - i,
                    (int)Math.floor(this.getZ())
            );
            if (!this.level.isEmptyBlock(checkPos)) {
                return i;
            }
        }
        return this.getY();
    }
}