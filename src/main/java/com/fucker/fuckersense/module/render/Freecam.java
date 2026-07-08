package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.event.EventMotion;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.util.math.Vec3d;

public class Freecam extends Module {

    private final Setting<Float> speed = new Setting<>("Speed", "Fly speed", 0.5f, 0.1f, 2.0f);

    private Vec3d pos;
    private float yaw, pitch;

    public Freecam() {
        super("Freecam", "Free camera mode", Category.RENDER);
        addSetting(speed);
    }

    @Override
    public void onEnable() {
        if (mc.player != null) {
            pos = mc.player.getPos();
            yaw = mc.player.getYaw();
            pitch = mc.player.getPitch();
        }
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (!event.isPre()) return;

        mc.player.setVelocity(0, 0, 0);
        mc.player.setOnGround(false);

        double s = speed.getValue();
        if (mc.options.jumpKey.isPressed()) pos = pos.add(0, s, 0);
        if (mc.options.sneakKey.isPressed()) pos = pos.add(0, -s, 0);

        double yawRad = Math.toRadians(mc.player.getYaw());
        if (mc.options.forwardKey.isPressed()) {
            pos = pos.add(-Math.sin(yawRad) * s, 0, Math.cos(yawRad) * s);
        }
        if (mc.options.backKey.isPressed()) {
            pos = pos.add(Math.sin(yawRad) * s, 0, -Math.cos(yawRad) * s);
        }
        if (mc.options.leftKey.isPressed()) {
            pos = pos.add(Math.cos(yawRad) * s, 0, Math.sin(yawRad) * s);
        }
        if (mc.options.rightKey.isPressed()) {
            pos = pos.add(-Math.cos(yawRad) * s, 0, -Math.sin(yawRad) * s);
        }

        mc.player.setPos(pos.x, pos.y, pos.z);
    }

    @Override
    public void onDisable() {
        if (mc.player != null && pos != null) {
            mc.player.setPos(pos.x, pos.y, pos.z);
        }
    }
}
