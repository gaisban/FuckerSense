package com.fucker.fuckersense.module.combat;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.RotationUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class AimAssist extends Module {

    private final Setting<Double> range = new Setting<>("Range", "Aim range", 4.0, 1.0, 8.0);
    private final Setting<Double> speed = new Setting<>("Speed", "Aim speed", 0.3, 0.1, 1.0);
    private final Setting<Boolean> players = new Setting<>("Players", "Aim at players", true);
    private final Setting<Boolean> mobs = new Setting<>("Mobs", "Aim at mobs", false);

    public AimAssist() {
        super("AimAssist", "Assist aiming", Category.COMBAT, -1);
        addSetting(range);
        addSetting(speed);
        addSetting(players);
        addSetting(mobs);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        Entity target = null;
        double closestDist = range.getValue() * range.getValue();

        // 1.21.4: getEntities() returns Iterable, not Streamable
        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;
            if (!(entity instanceof LivingEntity living)) continue;
            if (!living.isAlive()) continue;

            if (entity instanceof PlayerEntity && !players.getValue()) continue;
            if (!(entity instanceof PlayerEntity) && !mobs.getValue()) continue;

            double dist = mc.player.squaredDistanceTo(entity);
            if (dist < closestDist) {
                closestDist = dist;
                target = entity;
            }
        }

        if (target != null) {
            float[] rot = RotationUtil.getRotationTo(target.getPos().add(0, target.getHeight() / 2, 0));
            mc.player.setYaw(MathHelper.lerp(speed.getValue().floatValue(), mc.player.getYaw(), rot[0]));
            mc.player.setPitch(MathHelper.lerp(speed.getValue().floatValue(), mc.player.getPitch(), rot[1]));
        }
    }
}