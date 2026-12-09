package mod.wl114514.tower.entity.tower.tower;

import mod.wl114514.tower.Method_114514;
import mod.wl114514.tower.entity.father.TowerEntity;
import mod.wl114514.tower.init.TowerModEntities;
import mod.wl114514.tower.init.TowerModItems;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;

import java.util.Random;

public class FireTowerEntity extends TowerEntity {
    private boolean placed = false;

    public FireTowerEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setItemSlot(EquipmentSlot.MAINHAND, Items.BOW.getDefaultInstance());
        this.setNoAi(false);
    }

    public FireTowerEntity(PlayMessages.SpawnEntity packet, Level world) {
        this(TowerModEntities.FIRE_TOWER.get(), world);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 20D)
                .add(Attributes.ARMOR, 1D);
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
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemStack = player.getMainHandItem();
        if (this.level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (itemStack.getItem() == Items.LAVA_BUCKET && this.getHealth() != this.getMaxHealth()) {
            return handleStickInteraction(this, player);
        } else {
            if(itemStack.getItem() instanceof PickaxeItem){
                this.discard();this.playSound(SoundEvents.ITEM_PICKUP);
                if (!this.level.isClientSide()) {
                    ItemEntity entityToSpawn = new ItemEntity(this.level, this.getX(), this.getY(),this.getZ(), new ItemStack(TowerModItems.FIRE_TOWER_SPAWN_EGG.get()));
                    entityToSpawn.setPickUpDelay(10);
                    entityToSpawn.setUnlimitedLifetime();
                    this.level.addFreshEntity(entityToSpawn);
                }
            }
        }
        return null;
    }

    private InteractionResult handleStickInteraction(Entity entity, Player player) {
        this.playSound(SoundEvents.LAVA_POP, 2.0F, 1.0F);
        this.playSound(SoundEvents.ITEM_PICKUP);
        player.sendSystemMessage(Component.literal("§a" + Component.translatable("entity.tower.fire_tower").getString() + " + " + (this.getMaxHealth()) + " HP"));
        player.setItemSlot(EquipmentSlot.MAINHAND,Items.BUCKET.getDefaultInstance());
        this.heal(this.getMaxHealth()); Method_114514.entity_use_command(this,"/particle minecraft:heart ~ ~2 ~");
        return InteractionResult.SUCCESS;
    }
    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        if (!level.isClientSide() && this.getTarget() != null) {
            /*
            Vec3 turretPos = this.getEyePosition();
            Vec3 targetPos = target.getEyePosition();
            Vec3 direction = targetPos.subtract(turretPos);
            double $$5 = target.getX();
            double $$6 = target.getY();
            double $$7 = target.getZ();
            this.playSound(SoundEvents.BLAZE_SHOOT);
            LargeFireball $$8 = new LargeFireball(this.level, this, $$5, $$6, $$7,1);
            $$8.setPos(this.getX(), this.getY() + 2.2, this.getZ());
            $$8.shoot(direction.x, direction.y, direction.z, velocity * 3.0F, 0);
            target.hurt(target.damageSources().generic(),2);
            TowerMod.queueServerWork(3,() -> {
                target.setSecondsOnFire(5);
                final Vec3 _center0 = new Vec3(this.getX(),this.getY(),this.getZ());
                List<Entity> _entfound0 = this.level.getEntitiesOfClass(Entity.class, new AABB(_center0, _center0).inflate(5d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center0))).toList();
                for (Entity entityiterator : _entfound0) {
                    if(!(entityiterator instanceof Player) && !(entityiterator instanceof TowerEntity)) {
                        entityiterator.hurt(target.damageSources().generic(), 10.5f);
                        entityiterator.setSecondsOnFire(5);
                    }
                }
            });
            this.level.addFreshEntity($$8);
            
             */
            LivingEntity $$0 = this.getTarget();
            double $$3 = $$0.getX() - this.getX();
            double $$4 = $$0.getY(0.5) - this.getY(0.5);
            double $$5 = $$0.getZ() - this.getZ();
            double $$2 = this.distanceToSqr($$0);
            double $$6 = Math.sqrt(Math.sqrt($$2)) * 0.5;
            Random random1 = new Random();
            int j = random1.nextInt(25) + 3;
            for(int i = 0; i < j; i++) {
                TowerMod.queueServerWork((int) (i * 1.5),() -> {
                    this.playSound(SoundEvents.BLAZE_SHOOT);
                    SmallFireball $$8 = new SmallFireball(this.level(),this,this.getRandom().triangle($$3, 2.297 * $$6), $$4,this.getRandom().triangle($$5, 2.297 * $$6));
                    $$8.setPos($$8.getX(),this.getY() + 2.2, $$8.getZ());
                    this.level().addFreshEntity($$8);
                });
            }
        }
    }

    private static class TurretRangedAttackGoal extends RangedBowAttackGoal<FireTowerEntity> {
        public TurretRangedAttackGoal(FireTowerEntity turret) {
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
                    float pullPower = 1.1f;
                    this.performRangedAttack(target, pullPower);
                    this.attackTime = 0;
                }

            } else {
                this.attackTime = -1;
            }

        }

        protected int getAttackInterval() {
            return 60;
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
        this.setCustomName(Component.literal( "§4" + Component.translatable("entity.tower.fire_tower").getString() + " | " + (int)this.getHealth() + " / " + (int)this.getMaxHealth()));
        if (this.placed) {
            this.setDeltaMovement(0, 0, 0);
        }

        if (this.tickCount % 20 == 0 && !this.level.isClientSide) {
            this.setSecondsOnFire(2);
            this.updateTargeting();
        }

        if(this.tickCount % 55 == 0 && !this.level.isClientSide){
            this.playSound(SoundEvents.FIRE_AMBIENT);
        }

        if (this.tickCount % 100 == 0 && !this.level.isClientSide && !(this.getHealth() == this.getMaxHealth())) {
            this.heal(1f);
           this.playSound(SoundEvents.ITEM_PICKUP, 2.0F, 1.0F);
            Method_114514.entity_use_command(this,"/particle minecraft:heart ~ ~2 ~");
        }
    }


    private boolean canSee(LivingEntity target) {
        return this.getSensing().hasLineOfSight(target);
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level.isClientSide) {
            this.level.explode(
                    this,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    2.0F,
                    Level.ExplosionInteraction.NONE
            );
        }
        if (!this.level.isClientSide()) {
            for (int i = 0;i < 2;i++) {
                ItemEntity entityToSpawn = new ItemEntity(this.level, this.getX(), this.getY(), this.getZ(), new ItemStack(Items.MAGMA_BLOCK));
                entityToSpawn.setPickUpDelay(10);
                entityToSpawn.setUnlimitedLifetime();
                this.level.addFreshEntity(entityToSpawn);
            }
        }
        super.die(source);
    }
}