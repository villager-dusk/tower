package mod.wl114514.tower.entity;

import mod.wl114514.tower.Method_114514;
import mod.wl114514.tower.entity.arrow.DiamondArrowEntity;
import mod.wl114514.tower.entity.father.TowerEntity;
import mod.wl114514.tower.init.TowerModEntities;
import mod.wl114514.tower.init.TowerModItems;
import mod.wl114514.tower.main.TowerMod;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;

public class DiamondTowerEntity extends TowerEntity {
    private boolean placed = false;

    public DiamondTowerEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setItemSlot(EquipmentSlot.MAINHAND, Items.BOW.getDefaultInstance());
        this.setNoAi(false);
    }

    public DiamondTowerEntity(PlayMessages.SpawnEntity packet, Level world) {
        this(TowerModEntities.DIAMOND_TOWER.get(), world);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 160.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 19D)
                .add(Attributes.ARMOR, 50.0D);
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
        if (itemStack.getItem() == Items.DIAMOND && this.getHealth() != this.getMaxHealth()) {
            return handleStickInteraction(this, player);
        } else {
            if(itemStack.getItem() instanceof PickaxeItem){
                this.discard();this.playSound(SoundEvents.ITEM_PICKUP);
                if (!this.level.isClientSide()) {
                    ItemEntity entityToSpawn = new ItemEntity(this.level, this.getX(), this.getY(),this.getZ(), new ItemStack(TowerModItems.DIAMOND_TOWER_SPAWN_EGG.get()));
                    entityToSpawn.setPickUpDelay(10);
                    entityToSpawn.setUnlimitedLifetime();
                    this.level.addFreshEntity(entityToSpawn);
                }
            }
        }
        if(itemStack.getItem() == Items.NETHERITE_INGOT){
            return handleStickInteraction2(this,player);
        }
        return null;
    }

    private InteractionResult handleStickInteraction(Entity entity, Player player) {
       this.playSound(SoundEvents.STONE_PLACE, 2.0F, 1.0F);
        player.sendSystemMessage(Component.literal("§a" + Component.translatable("entity.tower.diamond_tower").getString() + " + " + (int)(this.getMaxHealth() * 0.05) + " HP"));
        player.getMainHandItem().shrink(1);
        this.heal((float) (this.getMaxHealth() * 0.05)); Method_114514.entity_use_command(this,"/particle minecraft:heart ~ ~2 ~");
        return InteractionResult.SUCCESS;
    }

    private InteractionResult handleStickInteraction2(Entity entity, Player player) {
        this.playSound(SoundEvents.NETHER_ORE_BREAK, 2.0F, 1.0F);
        player.sendSystemMessage(Component.translatable("message.tower.update_to_netherite"));
        Method_114514.entity_use_command(this,"/summon tower:netherite_tower");
        if (!this.level.isClientSide()) {
            for (int i = 0;i < 7;i++) {
                ItemEntity entityToSpawn = new ItemEntity(this.level, this.getX(), this.getY(), this.getZ(), new ItemStack(Items.DIAMOND));
                entityToSpawn.setPickUpDelay(10);
                entityToSpawn.setUnlimitedLifetime();
                this.level.addFreshEntity(entityToSpawn);
            }
        }
        player.getMainHandItem().shrink(1);
        this.discard();
        return InteractionResult.SUCCESS;
    }
    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        if (!level.isClientSide() && this.getTarget() != null) {
            Vec3 turretPos = this.getEyePosition();
            Vec3 targetPos = target.getEyePosition();
            Vec3 direction = targetPos.subtract(turretPos);

            double spread = 0.02;
            direction = direction.add((this.random.nextDouble() - 0.5) * spread, (this.random.nextDouble() - 0.5) * spread, (this.random.nextDouble() - 0.5) * spread);

            DiamondArrowEntity projectile = new DiamondArrowEntity(TowerModEntities.DIAMOND_ARROW.get(), level);
            projectile.setOwner(this);
            projectile.setBaseDamage(5);
            projectile.setKnockback(0);

            if(Math.random() > 0.3){
                projectile.setCritArrow(true);
                this.playSound(
                        SoundEvents.CROSSBOW_SHOOT,
                        2.0F,
                        0.8F + this.random.nextFloat() * 0.4F
                );
            } else {
                this.playSound(
                        SoundEvents.ARROW_SHOOT,
                        2.0F,
                        0.8F + this.random.nextFloat() * 0.4F
                );
                if(Math.random() > 0.5){
                    Vec3 finalDirection = direction;
                    TowerMod.queueServerWork(5,() -> {
                        DiamondArrowEntity projectile2 = new DiamondArrowEntity(TowerModEntities.DIAMOND_ARROW.get(), level);
                        projectile2.setOwner(this);
                        projectile2.setBaseDamage(4.0);
                        projectile2.setKnockback(1);
                        projectile2.setPos(this.getX(), this.getEyeY() + 0.2, this.getZ());
                        projectile2.shoot(finalDirection.x, finalDirection.y, finalDirection.z, velocity * 2.0F, 0);
                        level.addFreshEntity(projectile2);
                    });
                }
            }

            projectile.setPos(this.getX(), this.getEyeY() + 0.2, this.getZ());
            projectile.shoot(direction.x, direction.y, direction.z, velocity * 2.0F, 0);
            level.addFreshEntity(projectile);
        }
    }

    private static class TurretRangedAttackGoal extends RangedBowAttackGoal<DiamondTowerEntity> {
        public TurretRangedAttackGoal(DiamondTowerEntity turret) {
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
            return 40;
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
        this.setCustomName(Component.literal( "§b" + Component.translatable("entity.tower.diamond_tower").getString() + " | " + (int)this.getHealth() + " / " + (int)this.getMaxHealth()));
        if (this.placed) {
            this.setDeltaMovement(0, 0, 0);
        }

        if (this.tickCount % 20 == 0 && !this.level.isClientSide) {
            this.updateTargeting();
        }

        if (this.tickCount % 100 == 0 && !this.level.isClientSide && !(this.getHealth() == this.getMaxHealth())) {
            this.heal(1f);
           this.playSound(SoundEvents.ITEM_PICKUP, 2.0F, 1.0F);
            Method_114514.entity_use_command(this,"/particle minecraft:heart ~ ~2 ~");
        }
    }

    private void updateTargeting() {
        LivingEntity currentTarget = this.getTarget();

        if (currentTarget == null || !currentTarget.isAlive() ||
                !this.canSee(currentTarget)) {

            LivingEntity newTarget = this.findNearestTarget();
            if (newTarget != null) {
                this.setTarget(newTarget);
            }
        }
    }

    private LivingEntity findNearestTarget() {
        double range = this.getAttributeValue(Attributes.FOLLOW_RANGE);

        for (LivingEntity entity : this.level.getEntitiesOfClass(
                LivingEntity.class,
                this.getBoundingBox().inflate(range),
                this::shouldAttackTarget
        )) {
            if (this.canSee(entity)) {
                return entity;
            }
        }

        return null;
    }

    private boolean canSee(LivingEntity target) {
        return this.getSensing().hasLineOfSight(target);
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
                    Level.ExplosionInteraction.NONE
            );
        }
        if (!this.level.isClientSide()) {
            for (int i = 0;i < 2;i++) {
                ItemEntity entityToSpawn = new ItemEntity(this.level, this.getX(), this.getY(), this.getZ(), new ItemStack(Items.DIAMOND));
                entityToSpawn.setPickUpDelay(10);
                entityToSpawn.setUnlimitedLifetime();
                this.level.addFreshEntity(entityToSpawn);
            }
        }
        super.die(source);
    }
}