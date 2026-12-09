package mod.wl114514.tower.entity.tower.tower;

import mod.wl114514.tower.Method_114514;
import mod.wl114514.tower.entity.father.TowerEntity;
import mod.wl114514.tower.init.TowerModEntities;
import mod.wl114514.tower.init.TowerModItems;
import mod.wl114514.tower.util.lightningbolt.Lightningchain;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;

public class CopperTowerEntity extends TowerEntity {
    private boolean placed = false;

    public CopperTowerEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setItemSlot(EquipmentSlot.MAINHAND, Items.BOW.getDefaultInstance());
        this.setNoAi(false);
    }

    public CopperTowerEntity(PlayMessages.SpawnEntity packet, Level world) {
        this(TowerModEntities.COPPER_TOWER.get(), world);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 30D)
                .add(Attributes.ARMOR, 15.0D);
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
        if (itemStack.getItem() == Items.COPPER_INGOT && this.getHealth() != this.getMaxHealth()) {
            return handleStickInteraction(this, player);
        } else {
            if(itemStack.getItem() instanceof PickaxeItem){
                this.discard();this.playSound(SoundEvents.ITEM_PICKUP);
                if (!this.level.isClientSide()) {
                    ItemEntity entityToSpawn = new ItemEntity(this.level, this.getX(), this.getY(),this.getZ(), new ItemStack(TowerModItems.COPPER_TOWER_SPAWN_EGG.get()));
                    entityToSpawn.setPickUpDelay(10);
                    entityToSpawn.setUnlimitedLifetime();
                    this.level.addFreshEntity(entityToSpawn);
                }
            }
        }
        return null;
    }

    private InteractionResult handleStickInteraction(Entity entity, Player player) {
        this.playSound(SoundEvents.COPPER_BREAK, 2.0F, 1.0F);
        player.sendSystemMessage(Component.literal("§a" + Component.translatable("entity.tower.copper_tower").getString() + " + " + (int)(this.getMaxHealth() * 0.05) + " HP"));

        player.getMainHandItem().shrink(1);
        this.heal((float) (this.getMaxHealth() * 0.05)); Method_114514.entity_use_command(this,"/particle minecraft:heart ~ ~2 ~");
        return InteractionResult.SUCCESS;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        if (!level.isClientSide() && this.getTarget() != null) {
            /*
            if(this.getHealth() < this.getMaxHealth() * 0.5) {
                ServerLevel server = (ServerLevel) this.level;
                Vec3 from = this.getBoundingBox().getCenter();
                Vec3 to = target.getEyePosition();

                AABB box = target.getBoundingBox().inflate(0.05);
                Vec3 end = box.clip(from, to).orElse(to);

                Vec3 d = end.subtract(from);
                double len = d.length();

                Vec3 dir = d.scale(1.0 / len);

                Vec3 any = Math.abs(dir.y) < 0.99 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);
                Vec3 u = dir.cross(any).normalize();
                Vec3 v = dir.cross(u).normalize();

                double steps = Mth.clamp((len * 6.0), 6, 72);
                double step = len / steps;

                final int stride = 1;
                int phase = 0;
                RandomSource r = this.getRandom();
                Random random1 = new Random();
                for (int i = phase; i <= steps; i += stride) {
                    double t = (i * step) / len;
                    double R = 0.05 + 0.20 * t;
                    double ang = r.nextDouble() * (Math.PI * 2);
                    double rad = R * Math.sqrt(r.nextDouble());
                    Vec3 off = u.scale(Math.cos(ang) * rad).add(v.scale(Math.sin(ang) * rad));

                    Vec3 p = from.add(dir.scale(i * step)).add(off);

                    double vx = dir.x * 0.02 + off.x * 0.10;
                    double vy = dir.y * 0.02 + off.y * 0.10;
                    double vz = dir.z * 0.02 + off.z * 0.10;
                    int fx = random1.nextInt(4);
                    if (fx == 0)
                        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 1, vx, vy, vz, 0.0);
                    else if (fx == 1) {
                        server.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, vx, vy, vz, 0.0);
                    } else if (fx == 2) {
                        server.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 1, vx, vy, vz, 0.0);
                    } else {
                        server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 1, vx, vy, vz, 0.0);
                    }
                }
                Method_114514.entity_use_command(this, "/particle minecraft:explosion ~ ~2 ~");
                target.hurt(DamageSource.GENERIC, 10);
                this.playSound(SoundEvents.LIGHTNING_BOLT_IMPACT);
            }
            else {
             */
            /*
            Vec3 turretPos = this.getEyePosition();
            Vec3 targetPos = target.getEyePosition();
            Vec3 direction = targetPos.subtract(turretPos);

            double spread = 0.02;
            direction = direction.add(
                    (this.random.nextDouble() - 0.5) * spread,
                    (this.random.nextDouble() - 0.5) * spread,
                    (this.random.nextDouble() - 0.5) * spread
            );

            CopperArrowEntity projectile = new CopperArrowEntity(TowerModEntities.COPPER_ARROW.get(), level);
            projectile.setOwner(this);
            projectile.setBaseDamage(4.0);
            projectile.setKnockback(0);

            if(Math.random() > 0.15){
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
                        CopperArrowEntity projectile2 = new CopperArrowEntity(TowerModEntities.COPPER_ARROW.get(), level);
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
            projectile.shoot(direction.x, direction.y, direction.z, velocity * 7.5F, 0);
            level.addFreshEntity(projectile);
            /*
            Vec3 turretPos = this.getEyePosition();
            Vec3 targetPos = target.getEyePosition();
            Vec3 direction = targetPos.subtract(turretPos);

            double spread = 0.02;
            direction = direction.add(
                    (this.random.nextDouble() - 0.5) * spread,
                    (this.random.nextDouble() - 0.5) * spread,
                    (this.random.nextDouble() - 0.5) * spread
            );

            CopperArrowEntity projectile = new CopperArrowEntity(TowerModEntities.COPPER_ARROW.get(), level);
            projectile.setOwner(this);
            projectile.setBaseDamage(4.0);
            projectile.setKnockback(0);

            if(Math.random() > 0.15){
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
                        CopperArrowEntity projectile2 = new CopperArrowEntity(TowerModEntities.COPPER_ARROW.get(), level);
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
            projectile.shoot(direction.x, direction.y, direction.z, velocity * 7.5F, 0);
            level.addFreshEntity(projectile);

             */
            Lightningchain.triggerManualLightningChain(this,this);
        }
    }

    private static class TurretRangedAttackGoal extends RangedBowAttackGoal<CopperTowerEntity> {
        public TurretRangedAttackGoal(CopperTowerEntity turret) {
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
        this.setCustomName(Component.literal("§4" + Component.translatable("entity.tower.copper_tower").getString() + " | " + (int)this.getHealth() + " / " + (int)this.getMaxHealth()));
        if (this.placed) {
            this.setDeltaMovement(0, 0, 0);
        }

        if (this.tickCount % 20 == 0 && !this.level.isClientSide) {
            this.updateTargeting();
            this.clearFire();
        }

        if (this.tickCount % 85 == 0 && !this.level.isClientSide && !(this.getHealth() == this.getMaxHealth())) {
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
            ItemEntity entityToSpawn = new ItemEntity(this.level, this.getX(), this.getY(), this.getZ(), new ItemStack(Items.LIGHTNING_ROD));
            entityToSpawn.setPickUpDelay(10);
            entityToSpawn.setUnlimitedLifetime();
            this.level.addFreshEntity(entityToSpawn);
        }
        if (!this.level.isClientSide()) {
            ItemEntity entityToSpawn = new ItemEntity(this.level, this.getX(), this.getY(), this.getZ(), new ItemStack(Items.COPPER_INGOT));
            entityToSpawn.setPickUpDelay(10);
            entityToSpawn.setUnlimitedLifetime();
            this.level.addFreshEntity(entityToSpawn);
        }
        super.die(source);
    }
}