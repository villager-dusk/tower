package mod.wl114514.tower.util.lightningbolt;

import mod.wl114514.tower.entity.father.BuffTowerEntity;
import mod.wl114514.tower.entity.father.TowerEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Lightningchain {
    private static final Map<UUID, List<ChainEntry>> playerAttackChains = new ConcurrentHashMap<>();
    private static final int MAX_CHAIN_TARGETS = 10;
    private static final double CHAIN_RANGE = 40.0;
    private static final int CHAIN_DURATION = 40;
    private static final float BASE_DAMAGE = 8.0f; // 基础伤害8点

    private static class ChainEntry {
        public final LivingEntity entity;
        public final long timestamp;

        public ChainEntry(LivingEntity entity) {
            this.entity = entity;
            this.timestamp = System.currentTimeMillis();
        }

        public boolean isValid() {
            return entity != null && entity.isAlive() &&
                    (System.currentTimeMillis() - timestamp) < CHAIN_DURATION * 100L && !(entity instanceof TowerEntity) && !(entity instanceof BuffTowerEntity);
        }
    }

    public Lightningchain() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void triggerLightningChain(LivingEntity player, List<ChainEntry> chainEntries) {
        Level level = player.level;
        if (!(level instanceof ServerLevel serverLevel)) return;

        serverLevel.getServer().execute(() -> {
            List<LivingEntity> validTargets = new ArrayList<>();

            // 首先将玩家添加到链的开始（用于视觉效果）
            validTargets.add(player);

            // 添加所有有效目标
            for (ChainEntry entry : chainEntries) {
                if (entry.isValid() && entry.entity != player && entry.entity.isAlive() && !(entry.entity instanceof Player) && !(entry.entity instanceof BuffTowerEntity) && !(entry.entity instanceof TowerEntity)) {
                    validTargets.add(entry.entity);
                }
            }

            // 对所有有效目标（除了玩家）造成10点伤害
            for (LivingEntity target : validTargets) {
                if (target != player && target.isAlive() && !(target instanceof TowerEntity) && !(target instanceof Player) && !(target instanceof BuffTowerEntity)) {
                    // 造成10点伤害
                    //      Method_114514.entity_use_command(target,"/summon minecraft:lightning_bolt");
                    serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(),
                            SoundEvents.LIGHTNING_BOLT_IMPACT,
                            SoundSource.WEATHER, 2.5f, 1.0f);
                    target.hurt(target.damageSources().lightningBolt(), (float) (BASE_DAMAGE + target.getMaxHealth() * 0.03));

                    // 使目标着火3秒
                    target.setSecondsOnFire(3);

                    // 播放被雷击中的音效
                    serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(),
                            SoundEvents.LIGHTNING_BOLT_THUNDER,
                            SoundSource.WEATHER, 0.5f, 1.0f);
                }
            }

            // 在目标之间创建闪电连接（包括从玩家开始）
            for (int i = 0; i < validTargets.size() - 1; i++) {
                LivingEntity from = validTargets.get(i);
                LivingEntity to = validTargets.get(i + 1);

                if (from.isAlive() && to.isAlive() &&
                        from.distanceToSqr(to) <= CHAIN_RANGE * CHAIN_RANGE) {

                    // 创建闪电视觉效果，使用完整的强度（1.0f）
                    createLightningBetween(serverLevel, from, to, 1.0f);

                    // 添加击退效果（不对玩家造成击退）
                    if (i > 0 && to != player) {
                        Vec3 knockbackDir = to.position().subtract(from.position()).normalize();
                        to.push(knockbackDir.x * 0.3, 0.1, knockbackDir.z * 0.3);
                    }
                }
            }

            // 播放闪电击中地面的音效
            if (validTargets.size() > 1) {
                LivingEntity firstTarget = validTargets.get(1); // 跳过玩家，取第一个目标
                Vec3 soundPos = firstTarget.position();

                serverLevel.playSound(null, soundPos.x, soundPos.y, soundPos.z,
                        SoundEvents.LIGHTNING_BOLT_IMPACT,
                        SoundSource.PLAYERS, 0.8f, 1.5f);
            }

            // 播放闪电音效
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.LIGHTNING_BOLT_IMPACT,
                    SoundSource.WEATHER, 1.0f, 0.8f);

            // 在玩家位置也创建一些粒子效果
            spawnLightningEffectAtPoint(serverLevel, player.position());
        });
    }

    private void createLightningBetween(ServerLevel level, LivingEntity from, LivingEntity to, float intensity) {
        Vec3 start = from.getEyePosition().subtract(0, from == to ? 0 : 0.1, 0); // 如果是玩家自己，不降低高度
        Vec3 end = to.getEyePosition().subtract(0, to == from ? 0 : 0.1, 0);
        Vec3 direction = end.subtract(start);
        double distance = direction.length();

        if (distance > CHAIN_RANGE) return;

        int segments = Math.max(3, (int)(distance * 1.5));
        RandomSource random = level.getRandom();

        List<Vec3> pathPoints = new ArrayList<>();
        pathPoints.add(start);

        for (int i = 1; i < segments; i++) {
            float t = (float)i / segments;
            Vec3 idealPoint = start.add(direction.scale(t));

            float curve = (float)Math.sin(t * Math.PI);
            float maxOffset = 0.6f * intensity * curve;

            Vec3 offset = new Vec3(
                    (random.nextFloat() - 0.5f) * maxOffset,
                    (random.nextFloat() - 0.5f) * maxOffset * 0.6f,
                    (random.nextFloat() - 0.5f) * maxOffset
            );

            pathPoints.add(idealPoint.add(offset));
        }
        pathPoints.add(end);

        for (int i = 0; i < pathPoints.size() - 1; i++) {
            Vec3 p1 = pathPoints.get(i);
            Vec3 p2 = pathPoints.get(i + 1);

            spawnLightningParticles(level, p1, p2, ParticleTypes.ELECTRIC_SPARK, 20);

            // 随机创建分支效果
            if (random.nextFloat() < 0.5f * intensity) {
                Vec3 midPoint = p1.add(p2.subtract(p1).scale(0.5));
                Vec3 branchDir = new Vec3(
                        random.nextFloat() - 0.5f,
                        random.nextFloat() - 0.5f,
                        random.nextFloat() - 0.5f
                ).normalize().scale(0.8f);
                Vec3 branchEnd = midPoint.add(branchDir);

                // 生成分支粒子
                spawnLightningParticles(level, midPoint, branchEnd,
                        ParticleTypes.ELECTRIC_SPARK, 8);
            }
        }

        // 在起点和终点生成额外的粒子效果
        spawnLightningEffectAtPoint(level, start);
        spawnLightningEffectAtPoint(level, end);
    }

    private void spawnLightningParticles(ServerLevel level, Vec3 from, Vec3 to,
                                         net.minecraft.core.particles.ParticleOptions particle,
                                         int density) {
        Vec3 step = to.subtract(from).scale(1.0 / density);
        RandomSource random = level.getRandom();

        for (int i = 0; i <= density; i++) {
            Vec3 pos = from.add(step.scale(i));

            Vec3 jitter = new Vec3(
                    (random.nextFloat() - 0.5f) * 0.1f,
                    (random.nextFloat() - 0.5f) * 0.1f,
                    (random.nextFloat() - 0.5f) * 0.1f
            );

            level.sendParticles(particle,
                    pos.x + jitter.x, pos.y + jitter.y, pos.z + jitter.z,
                    2, 0.02, 0.02, 0.02, 0.05);
        }
    }

    private void spawnLightningEffectAtPoint(ServerLevel level, Vec3 point) {
        RandomSource random = level.getRandom();

        // 生成少量粒子效果
        for (int i = 0; i < 5; i++) {
            Vec3 offset = new Vec3(
                    (random.nextFloat() - 0.5f) * 0.3f,
                    random.nextFloat() * 0.5f,
                    (random.nextFloat() - 0.5f) * 0.3f
            );
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    point.x + offset.x, point.y + offset.y, point.z + offset.z,
                    1, 0, 0, 0, 0.1);
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) return;

        if (event.getServer().getTickCount() % 100 == 0) {
            int removed = 0;
            for (Map.Entry<UUID, List<ChainEntry>> entry : playerAttackChains.entrySet()) {
                int before = entry.getValue().size();
                entry.getValue().removeIf(chainEntry -> !chainEntry.isValid());
                removed += (before - entry.getValue().size());
                if (entry.getValue().isEmpty()) {
                    playerAttackChains.remove(entry.getKey());
                }
            }
        }
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        playerAttackChains.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player) {
            playerAttackChains.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public void onPlayerChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        playerAttackChains.remove(event.getEntity().getUUID());
    }

    public static void triggerManualLightningChain(LivingEntity player, LivingEntity primaryTarget) {
        if (player.level.isClientSide) return;

        UUID playerId = player.getUUID();
        List<ChainEntry> chain = new ArrayList<>();

        // 首先添加玩家作为链的起点（不造成伤害）
        // chain.add(new ChainEntry(player)); // 不添加玩家到伤害链，只用于视觉效果

        // 添加主目标
        chain.add(new ChainEntry(primaryTarget));

        // 查找附近的敌人（从玩家位置开始查找）
        List<LivingEntity> nearby = player.level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(CHAIN_RANGE * 1.5), // 扩大搜索范围
                e -> e.isAlive() &&
                        e != player &&
                        e != primaryTarget &&
                        !e.isAlliedTo(player) &&
                        !(e instanceof TowerEntity) && !(e instanceof BuffTowerEntity)
        );

        // 按距离排序（从玩家到目标的距离）
        nearby.sort(Comparator.comparingDouble(e -> e.distanceToSqr(player)));

        // 添加到链中（最多MAX_CHAIN_TARGETS个，包括主目标）
        for (int i = 0; i < Math.min(MAX_CHAIN_TARGETS - 1, nearby.size()); i++) {
            chain.add(new ChainEntry(nearby.get(i)));
        }

        if (!chain.isEmpty()) { // 只需要至少一个目标
            playerAttackChains.put(playerId, chain);
            Lightningchain instance = new Lightningchain();
            instance.triggerLightningChain(player, chain);
        }
    }

    /**
     * 从玩家开始创建闪电链，寻找多个目标
     * @param player 起始玩家
     * @param maxTargets 最大目标数量
     */
    public static void triggerLightningChainFromPlayer(LivingEntity player, int maxTargets) {
        if (player.level.isClientSide) return;

        UUID playerId = player.getUUID();
        List<ChainEntry> chain = new ArrayList<>();

        // 查找玩家附近的敌人
        List<LivingEntity> nearby = player.level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(CHAIN_RANGE),
                e -> e.isAlive() &&
                        e != player &&
                        !e.isAlliedTo(player) &&
                        !(e instanceof TowerEntity)
        );

        // 按距离排序
        nearby.sort(Comparator.comparingDouble(e -> e.distanceToSqr(player)));

        // 添加到链中
        for (int i = 0; i < Math.min(maxTargets, nearby.size()); i++) {
            chain.add(new ChainEntry(nearby.get(i)));
        }

        if (!chain.isEmpty()) {
            playerAttackChains.put(playerId, chain);
            Lightningchain instance = new Lightningchain();
            instance.triggerLightningChain(player, chain);
        }
    }

    /**
     * 手动触发闪电链并造成10点伤害
     * @param player 触发玩家
     * @param targets 目标实体列表（每个都会受到10点伤害）
     */
    public static void triggerManualLightningChainWithDamage(LivingEntity player, List<LivingEntity> targets) {
        if (player.level.isClientSide) return;

        UUID playerId = player.getUUID();
        List<ChainEntry> chain = new ArrayList<>();

        // 添加所有目标到链中
        for (LivingEntity target : targets) {
            if (target != player && target.isAlive()) {
                chain.add(new ChainEntry(target));
            }
        }

        if (!chain.isEmpty()) {
            playerAttackChains.put(playerId, chain);
            Lightningchain instance = new Lightningchain();
            instance.triggerLightningChain(player, chain);
        }
    }

    /**
     * 从玩家到指定目标创建闪电链
     * @param player 起始玩家
     * @param targets 目标列表（按顺序连锁）
     */
    public static void createLightningChainFromPlayer(LivingEntity player, List<LivingEntity> targets) {
        if (player.level.isClientSide) return;

        if (targets.isEmpty()) return;

        // 确保玩家不在目标列表中
        List<LivingEntity> filteredTargets = new ArrayList<>();
        for (LivingEntity target : targets) {
            if (target != player && target.isAlive()) {
                filteredTargets.add(target);
            }
        }

        if (filteredTargets.isEmpty()) return;

        // 触发闪电链
        triggerManualLightningChainWithDamage(player, filteredTargets);
    }


    public static void clearPlayerChain(Player player) {
        playerAttackChains.remove(player.getUUID());
    }

    public static int getChainSize(Player player) {
        List<ChainEntry> chain = playerAttackChains.get(player.getUUID());
        return chain != null ? chain.size() : 0;
    }

    public static boolean isTargetInChain(Player player, LivingEntity target) {
        List<ChainEntry> chain = playerAttackChains.get(player.getUUID());
        if (chain == null) return false;
        return chain.stream().anyMatch(entry -> entry.entity == target);
    }
}