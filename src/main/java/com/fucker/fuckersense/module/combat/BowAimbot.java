package com.fucker.fuckersense.module.combat;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.RotationUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class BowAimbot extends Module {

    private final Setting<Double> range = new Setting<>("Range", "Aim range", 50.0, 10.0, 100.0);
    private final Setting<Boolean> predict = new Setting<>("Predict", "Predict movement", true);

    public BowAimbot() {
        super("BowAimbot", "Aimbot for bows", Category.COMBAT, -1);
        addSetting(range);
        addSetting(predict);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || !mc.player.isUsingItem()) return;

        Entity target = null;
        double closestDist = range.getValue() * range.getValue();

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;
            if (!(entity instanceof LivingEntity living)) continue;
            if (!living.isAlive()) continue;

            double dist = mc.player.squaredDistanceTo(entity);
            if (dist < closestDist) {
                closestDist = dist;
                target = entity;
            }
        }

        if (target != null) {
            Vec3d targetPos = predict.getValue() ? target.getPos().add(target.getVelocity()) : target.getPos();
            float[] rot = RotationUtil.getRotationTo(targetPos.add(0, target.getHeight() / 2, 0));
            mc.player.setYaw(rot[0]);
            mc.player.setPitch(rot[1]);
        }
    }
}