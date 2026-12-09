package mod.wl114514.tower.entity.tower.mortar;

import mod.wl114514.tower.Method_114514;
import mod.wl114514.tower.entity.bomb.MortarBombEntity;
import mod.wl114514.tower.entity.father.BuffTowerEntity;
import mod.wl114514.tower.entity.father.TowerEntity;
import mod.wl114514.tower.init.TowerModEntities;
import mod.wl114514.tower.init.TowerModItems;
import mod.wl114514.tower.init.TowerModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;

public class MortarEntity extends TowerEntity {
    private boolean placed = false;
    private float explosionRadius = 4.0F;
    private float shellDamage = 20.0F;
    private int reloadTime = 60;
    private int currentReload = 0;
    private static final double MIN_ATTACK_RANGE = 10.0D; // 最小攻击距离10格

    public MortarEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setItemSlot(EquipmentSlot.MAINHAND, Items.BOW.getDefaultInstance());
        this.setNoAi(false);
    }

    public MortarEntity(PlayMessages.SpawnEntity packet, Level world) {
        this(TowerModEntities.MORTAR.get(), world);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 135.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 120D)
                .add(Attributes.ARMOR, 30.0D);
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

        // 修改目标选择逻辑：只选择10格以外的敌人
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(
                this,
                LivingEntity.class,
                10, // 搜索范围10格
                true,
                false,
                entity -> shouldAttackTarget(entity) && isInRange(entity)
        ));

        this.goalSelector.addGoal(2, new RangedBowAttackGoal<>(this, 2.0D, this.reloadTime, 25.0F));
    }

    // 判断目标是否在攻击范围内（10格以外，120格以内）
    private boolean isInRange(LivingEntity target) {
        if (target == null) return false;

        double distance = this.distanceTo(target);
        return distance > MIN_ATTACK_RANGE && distance <= this.getAttributeValue(Attributes.FOLLOW_RANGE);
    }

    // 修改shouldAttackTarget方法，增加距离判断
    protected boolean shouldAttackTarget(LivingEntity target) {
        if (target == this) return false;
        if (target instanceof Player) return false;
        if (!target.isAlive()) return false;
        if (target instanceof TowerEntity || target instanceof BuffTowerEntity || target instanceof WaterAnimal) {
            return false;
        }
        return isInRange(target);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemStack = player.getMainHandItem();
        if (this.level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (itemStack.getItem() == Items.IRON_INGOT && this.getHealth() != this.getMaxHealth()) {
            return handleStickInteraction(this, player);
        } else {
            if(itemStack.getItem() instanceof PickaxeItem){
                this.discard();
                this.playSound(SoundEvents.ITEM_PICKUP);
                if (!this.getLevel().isClientSide()) {
                    ItemEntity entityToSpawn = new ItemEntity(this.getLevel(), this.getX(), this.getY(),this.getZ(), new ItemStack(TowerModItems.MORTAR_SPAWN_EGG.get()));
                    entityToSpawn.setPickUpDelay(10);
                    entityToSpawn.setUnlimitedLifetime();
                    this.getLevel().addFreshEntity(entityToSpawn);
                }
            }
        }
        return InteractionResult.PASS;
    }

    private InteractionResult handleStickInteraction(Entity entity, Player player) {
        this.playSound(SoundEvents.STONE_PLACE, 2.0F, 1.0F);
        player.sendSystemMessage(Component.literal("§a" + Component.translatable("entity.tower.mortar").getString() + " + " + (int)(this.getMaxHealth() * 0.05) + " HP"));
        player.getMainHandItem().shrink(1);
        this.heal((float) (this.getMaxHealth() * 0.05));
        Method_114514.entity_use_command(this,"/particle minecraft:heart ~ ~2 ~");
        return InteractionResult.SUCCESS;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        if (!level.isClientSide() && target != null && currentReload <= 0) {
            // 再次检查距离（防止目标跑近）
            double distance = this.distanceTo(target);
            if (distance > MIN_ATTACK_RANGE) {
                launchMortarShell(target);
                currentReload = reloadTime;
            } else {
                // 目标太近，取消攻击并重置目标
                this.setTarget(null);
            }
        }
    }

    private void launchMortarShell(LivingEntity target) {
        MortarBombEntity shell = new MortarBombEntity(this.level, this);
        shell.setPos(this.getX(), this.getY() + this.getBbHeight() * 0.8, this.getZ());
        shell.setExplosionRadius(explosionRadius);
        shell.setDamage(shellDamage);
        shell.setFuseTime(1000); // 引信时间
        shell.launchToEntity(this, target, 1.0F);
        this.level.addFreshEntity(shell);
        this.playSound(TowerModSounds.MORTAR_FIRE.get(), 2.0F, 0.8F + this.random.nextFloat() * 0.4F);
        Method_114514.entity_use_command(this,"/particle minecraft:explosion ~ ~2 ~");
        Method_114514.entity_use_command(this,"/particle minecraft:smoke ~ ~2.3 ~ 0.1 0.1 0.1 0.18 80");
        Method_114514.entity_use_command(this,"/particle minecraft:flame ~ ~2.3 ~ 0.1 0.1 0.1 0.07 65");
    }

    private static class TurretRangedAttackGoal extends RangedBowAttackGoal<MortarEntity> {
        public TurretRangedAttackGoal(MortarEntity turret) {
            super(turret, 0.0D, turret.reloadTime, 25.0F);
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.mob.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }

            // 检查目标是否在有效攻击距离内
            double distance = this.mob.distanceTo(target);
            return distance > MortarEntity.MIN_ATTACK_RANGE && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.mob.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }

            // 如果目标跑得太近，停止攻击
            double distance = this.mob.distanceTo(target);
            if (distance <= MortarEntity.MIN_ATTACK_RANGE) {
                this.mob.setTarget(null);
                return false;
            }

            return super.canContinueToUse();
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
    public void tick() {
        super.tick();
        this.setCustomNameVisible(true);

        // 装填计时
        if (currentReload > 0) {
            currentReload--;
        }

        // 显示血条和名称
        //this.setCustomName(Component.literal("§0" + Component.translatable("entity.tower.mortar").getString() + " | " + (int)this.getHealth() + " / " + (int)this.getMaxHealth()));
        this.setCustomName(Component.literal("§0" + Component.translatable("entity.tower.mortar").getString() + " | " + (int)this.getHealth() + " / " + (int)this.getMaxHealth()));

        if (this.placed) {
            this.setDeltaMovement(0, 0, 0);
        }

        // 每秒钟更新一次目标
        if (this.tickCount % 20 == 0 && !this.level.isClientSide) {
            updateThisTargeting();
            this.clearFire();
        }

        // 自动恢复生命值
        if (this.tickCount % 140 == 0 && !this.level.isClientSide && this.getHealth() < this.getMaxHealth()) {
            this.heal(1f);
            this.playSound(SoundEvents.ITEM_PICKUP, 2.0F, 1.0F);
            Method_114514.entity_use_command(this,"/particle minecraft:heart ~ ~2 ~");
        }

        // 检查当前目标是否太近
        LivingEntity currentTarget = this.getTarget();
        if (currentTarget != null && this.distanceTo(currentTarget) <= MIN_ATTACK_RANGE) {
            this.setTarget(null);
           // currentReload = 0; // 重置装填
        }
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        if (!this.level.isClientSide) {
            this.level.explode(
                    this,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    2.0F,
                    Explosion.BlockInteraction.NONE
            );
        }
        if (!this.getLevel().isClientSide()) {
            for (int i = 0; i < 2; i++) {
                ItemEntity entityToSpawn = new ItemEntity(this.getLevel(), this.getX(), this.getY(), this.getZ(), new ItemStack(Items.IRON_INGOT));
                entityToSpawn.setPickUpDelay(10);
                entityToSpawn.setUnlimitedLifetime();
                this.getLevel().addFreshEntity(entityToSpawn);
            }
        }
        super.die(source);
    }

    // 重命名方法以匹配调用
    protected void updateTargeting() {
        updateThisTargeting();
    }

    protected void updateThisTargeting() {
        LivingEntity currentTarget = this.getTarget();

        // 如果当前目标无效或太近，寻找新目标
        if (currentTarget == null || !currentTarget.isAlive() || !this.canSee(currentTarget) ||
                this.distanceTo(currentTarget) <= MIN_ATTACK_RANGE) {

            LivingEntity newTarget = this.findNearestTarget();
            if (newTarget != null) {
                this.setTarget(newTarget);
            } else {
                this.setTarget(null);
            }
        }
    }

    // 重命名方法以匹配调用
    protected LivingEntity findNearestTarget() {
        return findThisNearestTarget();
    }

    protected LivingEntity findThisNearestTarget() {
        double range = this.getAttributeValue(Attributes.FOLLOW_RANGE);

        // 只搜索10格以外的目标
        for (LivingEntity entity : this.level.getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(range), this::shouldAttackTarget)) {

            if (this.canSee(entity) && this.distanceTo(entity) > MIN_ATTACK_RANGE) {
                return entity;
            }
        }

        return null;
    }
}