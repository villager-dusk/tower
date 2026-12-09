package mod.wl114514.tower.entity.tower.bufftower;

import mod.wl114514.tower.Method_114514;
import mod.wl114514.tower.entity.father.BuffTowerEntity;
import mod.wl114514.tower.entity.father.TowerEntity;
import mod.wl114514.tower.init.TowerModEntities;
import mod.wl114514.tower.init.TowerModItems;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

public class HealTowerEntity extends BuffTowerEntity {
    private boolean placed = false;

    public HealTowerEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setNoAi(false);
    }

    public HealTowerEntity(PlayMessages.SpawnEntity packet, Level world) {
        this(TowerModEntities.FIRE_TOWER.get(), world);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 10.0D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.ARMOR, 20.0D);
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
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemStack = player.getMainHandItem();
        if (this.level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if(itemStack.getItem() instanceof PickaxeItem){
            this.discard();this.playSound(SoundEvents.ITEM_PICKUP);
            this.playSound(SoundEvents.BEACON_ACTIVATE, 2.0F, 1.0F);
            if (!this.getLevel().isClientSide()) {
                ItemEntity entityToSpawn = new ItemEntity(this.getLevel(), this.getX(), this.getY(),this.getZ(), new ItemStack(TowerModItems.HEAL_TOWER_SPAWN_EGG.get()));
                entityToSpawn.setPickUpDelay(10);
                entityToSpawn.setUnlimitedLifetime();
                this.getLevel().addFreshEntity(entityToSpawn);
            }
        }
        return null;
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
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
        SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        this.playSound(SoundEvents.BEACON_ACTIVATE);
        return retval;
    }

    @Override
    public void tick() {
        super.tick();
        this.setCustomNameVisible(true);
        spawnCircleParticles(180,10, ParticleTypes.TOTEM_OF_UNDYING,0,0,0);
        this.setCustomName(Component.literal( "§4" + Component.translatable("entity.tower.heal_tower").getString() + " | " + (int)this.getHealth() + " / " + (int)this.getMaxHealth()));

        if (this.tickCount % 20 == 0 && !this.level.isClientSide) {
            this.clearFire();
        }

        if (this.placed) {
            this.setDeltaMovement(0, 0, 0);
        }

        if(this.tickCount % 60 == 0 && !this.level.isClientSide){
            final Vec3 _center0 = new Vec3(this.getX(),this.getY(),this.getZ());
            List<Entity> _entfound0 = this.level.getEntitiesOfClass(Entity.class, new AABB(_center0, _center0).inflate(10d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center0))).toList();
            for (Entity entityiterator : _entfound0) {
                if(entityiterator instanceof Player || entityiterator instanceof TowerEntity || entityiterator instanceof BuffTowerEntity) {
                    if(!(((LivingEntity) entityiterator).getHealth() == ((LivingEntity) entityiterator).getMaxHealth())) {
                        ((LivingEntity) entityiterator).heal((float) (((LivingEntity) entityiterator).getMaxHealth() * 0.05 + 2.5f));
                        for (int i = 0; i < (((LivingEntity) entityiterator).getMaxHealth() * 0.05 + 2.5f); i++) {
                            TowerMod.queueServerWork(i * 2,() -> {
                                Method_114514.entity_use_command(entityiterator, "/particle minecraft:heart ~ ~2 ~");
                            });
                        }
                        if(entityiterator instanceof Player p){
                            p.giveExperiencePoints((int) p.getHealth());
                        }
                        this.playSound(SoundEvents.BEACON_POWER_SELECT, 2.0F, 1.0F);
                        entityiterator.playSound(SoundEvents.ITEM_PICKUP, 2.0F, 1.0F);
                    }
                }
            }
        }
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
                    Explosion.BlockInteraction.NONE
            );
        }
        if (!this.getLevel().isClientSide()) {
            ItemEntity entityToSpawn = new ItemEntity(this.getLevel(), this.getX(), this.getY(), this.getZ(), new ItemStack(Items.BEACON));
            entityToSpawn.setPickUpDelay(10);
            entityToSpawn.setUnlimitedLifetime();
            this.getLevel().addFreshEntity(entityToSpawn);
        }
        super.die(source);
    }
}