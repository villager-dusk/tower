package mod.wl114514.tower.entity.tower.vulcan;

import mod.wl114514.tower.Method_114514;
import mod.wl114514.tower.entity.arrow.IronArrowEntity;
import mod.wl114514.tower.entity.father.TowerEntity;
import mod.wl114514.tower.entity.vulcan_ammo.VulcanAmmoEntity;
import mod.wl114514.tower.init.TowerModEntities;
import mod.wl114514.tower.init.TowerModItems;
import mod.wl114514.tower.init.TowerModSounds;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;

import java.util.Random;

public class VulcanTowerEntity extends TowerEntity {
    private boolean placed = false;
    public VulcanTowerEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setItemSlot(EquipmentSlot.MAINHAND, Items.BOW.getDefaultInstance());
        this.setNoAi(false);
    }

    public VulcanTowerEntity(PlayMessages.SpawnEntity packet, Level world) {
        this(TowerModEntities.VULCAN_TOWER.get(), world);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 145.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 45D)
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
        if (itemStack.getItem() == Items.IRON_INGOT && this.getHealth() != this.getMaxHealth()) {
            return handleStickInteraction(this, player);
        } else {
            if(itemStack.getItem() instanceof PickaxeItem){
                this.discard();this.playSound(SoundEvents.ITEM_PICKUP);
                if (!this.getLevel().isClientSide()) {
                    ItemEntity entityToSpawn = new ItemEntity(this.getLevel(), this.getX(), this.getY(),this.getZ(), new ItemStack(TowerModItems.IRON_TOWER_SPAWN_EGG.get()));
                    entityToSpawn.setPickUpDelay(10);
                    entityToSpawn.setUnlimitedLifetime();
                    this.getLevel().addFreshEntity(entityToSpawn);
                }
            }
        }
        return null;
    }

    private InteractionResult handleStickInteraction(Entity entity, Player player) {
       this.playSound(SoundEvents.STONE_PLACE, 2.0F, 1.0F);
        player.sendSystemMessage(Component.literal("§a" + Component.translatable("entity.tower.vulcan_tower").getString() + " + " + (int)(this.getMaxHealth() * 0.05) + " HP"));
        
        player.getMainHandItem().shrink(1);
        this.heal((float) (this.getMaxHealth() * 0.05)); Method_114514.entity_use_command(this,"/particle minecraft:heart ~ ~2 ~");
        return InteractionResult.SUCCESS;
    }
    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        double maxAttackY = 3.0d;
        double ys = this.getY();
        double yt = this.getTarget() != null ? this.getTarget().getY() : 0.0d;
        double absYs = Math.abs(ys);
        double absYt = Math.abs(yt);
        double value = absYs - absYt;
        boolean canAttack = value < maxAttackY;
        if (!level.isClientSide() && this.getTarget() != null && canAttack) {
            Vec3 turretPos = this.getEyePosition();
            Vec3 targetPos = target.getEyePosition();
            double spread = 0.05;
            Random random1 = new Random();
            for (int i = 0; i < 7 + random1.nextInt(6); i++) {
                int finalI = i;
                TowerMod.queueServerWork(i,() -> {
                    Vec3 direction2 = targetPos.subtract(turretPos);
                    direction2 = direction2.add((this.random.nextDouble() - 0.5) * spread * finalI, (this.random.nextDouble() - 0.5) * spread, (this.random.nextDouble() - 0.5) * spread * finalI);
                    this.playSound(TowerModSounds.VULCAN.get(), 2.0F, 1F);
                    VulcanAmmoEntity projectile = new VulcanAmmoEntity(TowerModEntities.VULCAN_AMMO.get(), level);
                    projectile.setOwner(this);
                    projectile.lookAt(EntityAnchorArgument.Anchor.EYES,targetPos);
                    projectile.setBaseDamage(3.5);
                    projectile.setKnockback(0);
                    projectile.setPos(this.getX(), this.getEyeY() + 0.05, this.getZ());
                    projectile.shoot(direction2.x, direction2.y, direction2.z, velocity * 5.0F, finalI * 2);
                    level.addFreshEntity(projectile);
                });
            }
        }
    }

    private static class TurretRangedAttackGoal extends RangedBowAttackGoal<VulcanTowerEntity> {
        public TurretRangedAttackGoal(VulcanTowerEntity turret) {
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
        this.setCustomName(Component.literal("§f" + Component.translatable("entity.tower.vulcan_tower").getString() + " | " + (int)this.getHealth() + " / " + (int)this.getMaxHealth()));
        if (this.placed) {
            this.setDeltaMovement(0, 0, 0);
        }

        if (this.tickCount % 20 == 0 && !this.level.isClientSide) {
            this.updateTargeting();
            this.clearFire();
        }

        if (this.tickCount % 140 == 0 && !this.level.isClientSide && !(this.getHealth() == this.getMaxHealth())) {
            this.heal(1f);
           this.playSound(SoundEvents.ITEM_PICKUP, 2.0F, 1.0F);
            Method_114514.entity_use_command(this,"/particle minecraft:heart ~ ~2 ~");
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
            for (int i = 0;i < 2;i++) {
                ItemEntity entityToSpawn = new ItemEntity(this.getLevel(), this.getX(), this.getY(), this.getZ(), new ItemStack(Items.IRON_INGOT));
                entityToSpawn.setPickUpDelay(10);
                entityToSpawn.setUnlimitedLifetime();
                this.getLevel().addFreshEntity(entityToSpawn);
            }
        }
        super.die(source);
    }
}