package com.fucker.fuckersense.module.movement;

import com.fucker.fuckersense.event.EventMotion;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;

public class Strafe extends Module {

    private final Setting<Float> speed = new Setting<>("Speed", "Strafe speed", 1.0f, 0.1f, 2.0f);

    public Strafe() {
        super("Strafe", "Strafe in air", Category.MOVEMENT);
        addSetting(speed);
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (!event.isPre()) return;
        if (mc.player.isOnGround()) return;
        if (mc.player.input.movementForward == 0 && mc.player.input.movementSideways == 0) return;

        double yaw = Math.toRadians(mc.player.getYaw());
        double forward = mc.player.input.movementForward;
        double strafe = mc.player.input.movementSideways;

        if (forward != 0) {
            if (strafe > 0) yaw += forward > 0 ? -Math.PI / 4 : Math.PI / 4;
            else if (strafe < 0) yaw += forward > 0 ? Math.PI / 4 : -Math.PI / 4;
            strafe = 0;
            if (forward > 0) forward = 1;
            else if (forward < 0) forward = -1;
        }

        double mx = (forward * Math.cos(yaw) + strafe * Math.sin(yaw)) * speed.getValue() * 0.2873;
        double mz = (forward * Math.sin(yaw) - strafe * Math.cos(yaw)) * speed.getValue() * 0.2873;

        mc.player.setVelocity(mx, mc.player.getVelocity().y, mz);
    }
}
