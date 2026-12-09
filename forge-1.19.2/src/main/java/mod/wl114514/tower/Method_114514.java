package mod.wl114514.tower;

import com.mojang.authlib.GameProfile;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.List;

public class Method_114514 {
    //以下皆为哔哩哔哩@玩了114514分钟mc所写的一些简化部分操作的方法 最后更新日期 () -> 2025/11/28/21:48:07

    //例如：
    //Method_114514.add_entity(new GreenVillagerCavalryEntity(TowerModEntities.GREEN_VILLAGER_CAVALRY.get(), (Level) world),world,x,y,z);

    public static void add_entity(Entity entity, Level level,double x,double y,double z){
        if (level instanceof ServerLevel _level) {
            entity.moveTo(x, y, z, level.getRandom().nextFloat() * 360F, 0);
            if (entity instanceof Mob _mobToSpawn)
                _mobToSpawn.finalizeSpawn(_level, level.getCurrentDifficultyAt(entity.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
            level.addFreshEntity(entity);
        }
    }
    //例如：
    //Method_114514.entity_use_command(entity,"/weather clear");
    //要加斜杠
    public static void entity_use_command(Entity entity,String command){
        try {
            if (!entity.level.isClientSide() && entity.getServer() != null && entity.level.getServer() != null) {
                entity.getServer().getCommands().performPrefixedCommand(new CommandSourceStack(CommandSource.NULL, entity.position(), entity.getRotationVector(), entity.level instanceof ServerLevel ? (ServerLevel) entity.level : null, 4, entity.getName().getString(), entity.getDisplayName(), entity.level.getServer(), entity), command);
            }
        } catch (Exception e){
            TowerMod.LOGGER.error(entity.getDisplayName().getString() + " was failed to use command : " + command + " , err in : " + e);
        }
    }
    //爆炸(没什么卵用)
    public static void boom(Level level,double x,double y,double z,float value,Explosion.BlockInteraction type){
        level.explode(null, x, y, z, value, type);
    }
    //指定路径播放声音(modid + sound-name)
    public static void play_sound(LevelAccessor level,double x,double y,double z,String soundpath){
        try {
            if (level instanceof Level _level) {
                if (!_level.isClientSide()) {
                    _level.playSound(null, new BlockPos(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(soundpath)), SoundSource.NEUTRAL, 1, 1);
                } else {
                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(soundpath)), SoundSource.NEUTRAL, 1, 1, false);
                }
            }
        } catch (Exception e){
            System.err.println("failed to playsonund : " + soundpath + " , err in : " + e);
        }
    }
    
    //添加在tab栏显示的玩家
    public static void add_fakeplayer(Entity entity){
        LevelAccessor world = entity.getLevel();
        entity.setCustomName(Component.literal(entity.getDisplayName().getString()));
        entity.setCustomNameVisible(true);
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        ServerLevel overworld = server.getLevel(ServerLevel.OVERWORLD);
        GameProfile profile = new GameProfile(entity.getUUID(), entity.getDisplayName().getString());
        ServerPlayer fakePlayer = FakePlayerFactory.get(overworld, profile);
        if(ModList.get().isLoaded("buxin")) {
            if (!world.isClientSide() && world.getServer() != null) world.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("tooltip.buxin.chat.join", entity.getDisplayName().getString()).withStyle(ChatFormatting.YELLOW), false);
        }
        ClientboundPlayerInfoPacket addPacket = new ClientboundPlayerInfoPacket(ClientboundPlayerInfoPacket.Action.ADD_PLAYER, new ServerPlayer[]{fakePlayer});
        server.getPlayerList().broadcastAll(addPacket);
    }
    
    //删除在tab栏显示的玩家
    public static void del_fakeplayer(Entity entity){
        LevelAccessor world = entity.getLevel();
        GameProfile profile = new GameProfile(entity.getUUID(), entity.getDisplayName().getString());
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        ServerLevel overworld = server.getLevel(ServerLevel.OVERWORLD);
        ServerPlayer fakePlayer = FakePlayerFactory.get(overworld, profile);
        ClientboundPlayerInfoPacket removePacket = new ClientboundPlayerInfoPacket(
        ClientboundPlayerInfoPacket.Action.REMOVE_PLAYER, fakePlayer);
        if(ModList.get().isLoaded("buxin")) {
            if (!world.isClientSide() && world.getServer() != null) world.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("tooltip.buxin.chat.left", entity.getDisplayName().getString()).withStyle(ChatFormatting.YELLOW), false);
        }
        server.getPlayerList().broadcastAll(removePacket);
    }


    //空间距离
    public static double entity1_distance_to_entity2_xyz(Entity entity1, Entity entity2){
        float deltaX = (float)(entity1.getX() - entity2.getX());
        float deltaY = (float)(entity1.getY() - entity2.getY());
        float deltaZ = (float)(entity1.getZ() - entity2.getZ());
        float squared_deltaX = deltaX * deltaX;
        float squared_deltaY = deltaY * deltaY;
        float squared_deltaZ = deltaZ * deltaZ;
        return Math.sqrt(squared_deltaX + squared_deltaY + squared_deltaZ);
    }

    //平面距离
    public static double entity1_distance_to_entity2_xy(Entity entity1, Entity entity2){
        float deltaX = (float)(entity1.getX() - entity2.getX());
        float deltaZ = (float)(entity1.getZ() - entity2.getZ());
        float squared_deltaX = deltaX * deltaX;
        float squared_deltaZ = deltaZ * deltaZ;
        return Math.sqrt(squared_deltaX + squared_deltaZ);
    }


    public static void send_message_to_all_over_the_world(Level world,String message){
        if (!world.isClientSide() && world.getServer() != null)
            world.getServer().getPlayerList().broadcastSystemMessage(Component.literal(message), false);
    }

    public static void send_message_to_all_over_the_world_by_sb_self(Entity entity,Level world,String message,boolean enable_translate){
        String send_message = "<" + entity.getDisplayName().getString() + "> " + message;
        if(enable_translate) {
            if (!world.isClientSide() && world.getServer() != null)
                world.getServer().getPlayerList().broadcastSystemMessage(Component.literal(send_message), false);
        } else {
            if (!world.isClientSide() && world.getServer() != null)
                world.getServer().getPlayerList().broadcastSystemMessage(Component.translatable(send_message), false);
        }
    }

    public static Entity NearestEntity(Entity sourceEntity, double searchRadius) {
        /*if (sourceEntity.level.isClientSide()) {
            return sourceEntity;
        }
         */
        List<Entity> nearbyEntities = sourceEntity.level.getEntities(sourceEntity, sourceEntity.getBoundingBox().inflate(searchRadius), entity -> entity != sourceEntity && entity.isAlive());
        Entity nearestEntity = null;
        double nearestDistance = Double.MAX_VALUE;

        for (Entity entity : nearbyEntities) {
            double distance = sourceEntity.distanceToSqr(entity);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearestEntity = entity;
                if(nearestEntity instanceof Projectile projectile){
                    nearestEntity = projectile.getOwner();
                }
            }
        }
        return nearestEntity;
    }

    public static void setMaxHealth(LivingEntity entity, double maxHealth) {
        AttributeInstance maxHealthAttribute = entity.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttribute != null) {
            maxHealthAttribute.setBaseValue(maxHealth);
            entity.setHealth(entity.getMaxHealth());
        }
    }

    public static void throweffect_up(LivingEntity entity,Potion potion){
        Vec3 $$2 = entity.getDeltaMovement();
        double $$3 = entity.getX() + $$2.x - entity.getX();
        double $$4 = entity.getEyeY() - 1.100000023841858 - entity.getY();
        double $$5 = entity.getZ() + $$2.z - entity.getZ();
        double d = Math.sqrt($$3 * $$3 + $$5 * $$5);
        ThrownPotion $$8 = new ThrownPotion(entity.getLevel(), entity);
        $$8.setItem(PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), potion));
        $$8.setXRot($$8.getXRot() - -20.0F);
        $$8.shoot($$3, $$4 + d * 0.2 , $$5, 0.45F, 4.0F);
        if (!entity.isSilent()) {
            entity.level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.WITCH_THROW, entity.getSoundSource(), 1.0F, 0.8F + entity.getRandom().nextFloat() * 0.4F);
        }
        entity.level.addFreshEntity($$8);
    }
}
