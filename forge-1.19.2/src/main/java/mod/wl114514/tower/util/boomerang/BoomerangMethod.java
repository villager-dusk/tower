package mod.wl114514.tower.util.boomerang;

import mod.wl114514.tower.entity.boomerang.BoomerangEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

public class BoomerangMethod {
    public static void launchBoomerang(Level level, LivingEntity entity, float power, Entity target,float velocity) {
        Vec3 turretPos = entity.getEyePosition();
        Vec3 targetPos = target.getEyePosition();
        Vec3 direction = targetPos.subtract(turretPos);
        double spread = 0.02;
        Random random = new Random();
        direction = direction.add((random.nextDouble() - 0.5) * spread, (random.nextDouble() - 0.5) * spread, (random.nextDouble() - 0.5) * spread);
        entity.playSound(SoundEvents.ARROW_SHOOT,2,1);
        BoomerangEntity boomerang = new BoomerangEntity(level, entity);
        boomerang.setDamage(6.0f + power * 4.0f); // 6-10点伤害
        boomerang.setMaxRange(20.0f + power * 60.0f); // 20-40格射程
        boomerang.setForwardSpeed(0.5f + power * 0.5f); // 1.0-1.5速度
        boomerang.setReturnSpeed((0.5f + power * 0.5f) * 2);
        boomerang.setMaxHits(5);
        boomerang.setRotationSpeed(40.0f + power * 20.0f); // 40-60度/帧
        boomerang.launchFromPlayer(entity, power);
        boomerang.setPos(entity.getX(), entity.getEyeY() + 0.2, entity.getZ());
        boomerang.shoot(direction.x, direction.y, direction.z, velocity * 2.0F, 0);
        level.addFreshEntity(boomerang);
    }
}
