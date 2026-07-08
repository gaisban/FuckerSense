package com.fucker.fuckersense.module.movement;

import com.fucker.fuckersense.event.EventMotion;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.util.math.MathHelper;

public class Speed extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "Speed mode", "Strafe", new String[]{"Strafe", "YPort", "Bhop", "OnGround", "Vanilla", "布吉岛", "Heypixel"});
    private final Setting<Float> speed = new Setting<>("Speed", "Movement speed", 1.2f, 1.0f, 3.0f);
    private final Setting<Boolean> timer = new Setting<>("Timer", "Use timer boost", false);

    private int stage = 0;
    private double moveSpeed = 0;

    public Speed() {
        super("Speed", "Increases movement speed", Category.MOVEMENT, org.lwjgl.glfw.GLFW.GLFW_KEY_V);
        addSetting(mode);
        addSetting(speed);
        addSetting(timer);
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (!event.isPre()) return;
        if (mc.player == null) return;
        if (mc.player.isSneaking() || mc.player.isClimbing() || mc.player.isTouchingWater()) return;

        switch (mode.getValue()) {
            case "Strafe" -> {
                if (mc.player.isOnGround() && isMoving()) {
                    mc.player.jump();
                    moveSpeed = getBaseSpeed() * speed.getValue();
                } else if (isMoving()) {
                    moveSpeed = Math.max(moveSpeed * 0.98, getBaseSpeed());
                }

                if (isMoving()) {
                    setMotion(moveSpeed);
                }
            }
            case "Bhop" -> {
                if (mc.player.isOnGround() && isMoving()) {
                    mc.player.jump();
                    moveSpeed = getBaseSpeed() * speed.getValue();
                } else {
                    moveSpeed = Math.max(moveSpeed * 0.98, getBaseSpeed());
                }
                setMotion(moveSpeed);
            }
            case "YPort" -> {
                if (mc.player.isOnGround() && isMoving()) {
                    mc.player.jump();
                    moveSpeed = getBaseSpeed() * speed.getValue();
                } else if (!mc.player.isOnGround() && mc.player.getVelocity().y > 0) {
                    mc.player.setVelocity(mc.player.getVelocity().x, -0.1, mc.player.getVelocity().z);
                }
                setMotion(moveSpeed);
            }
            case "OnGround" -> {
                if (isMoving()) {
                    mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(
                            mc.player.getX(), mc.player.getY() + 0.4, mc.player.getZ(), false));
                    mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(
                            mc.player.getX(), mc.player.getY(), mc.player.getZ(), false));
                    moveSpeed = getBaseSpeed() * speed.getValue();
                    setMotion(moveSpeed);
                }
            }
            case "Vanilla" -> {
                if (isMoving()) {
                    setMotion(getBaseSpeed() * speed.getValue());
                }
            }
            case "布吉岛" -> {
                // 布吉岛 bypass - subtle speed increase
                if (mc.player.isOnGround() && isMoving()) {
                    mc.player.jump();
                    moveSpeed = getBaseSpeed() * 1.08;
                } else {
                    moveSpeed = Math.max(moveSpeed * 0.99, getBaseSpeed());
                }
                setMotion(moveSpeed);
            }
            case "Heypixel" -> {
                // Heypixel bypass - very subtle
                if (mc.player.isOnGround() && isMoving()) {
                    moveSpeed = getBaseSpeed() * 1.05;
                } else {
                    moveSpeed = getBaseSpeed();
                }
                setMotion(moveSpeed);
            }
        }
    }

    private double getBaseSpeed() {
        double base = 0.2873;
        if (mc.player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.SPEED)) {
            base *= 1.0 + 0.2 * (mc.player.getStatusEffect(net.minecraft.entity.effect.StatusEffects.SPEED).getAmplifier() + 1);
        }
        return base;
    }

    private boolean isMoving() {
        return mc.player.input.movementForward != 0 || mc.player.input.movementSideways != 0;
    }

    private void setMotion(double speed) {
        double forward = mc.player.input.movementForward;
        double strafe = mc.player.input.movementSideways;
        float yaw = mc.player.getYaw();

        if (forward == 0 && strafe == 0) {
            mc.player.setVelocity(0, mc.player.getVelocity().y, 0);
            return;
        }

        if (forward != 0) {
            if (strafe > 0) yaw += forward > 0 ? -45 : 45;
            else if (strafe < 0) yaw += forward > 0 ? 45 : -45;
            strafe = 0;
            if (forward > 0) forward = 1;
            else if (forward < 0) forward = -1;
        }

        double mx = Math.cos(Math.toRadians(yaw + 90)) * forward + Math.cos(Math.toRadians(yaw)) * strafe;
        double mz = Math.sin(Math.toRadians(yaw + 90)) * forward + Math.sin(Math.toRadians(yaw)) * strafe;

        mc.player.setVelocity(mx * speed, mc.player.getVelocity().y, mz * speed);
    }

    @Override
    public void onDisable() {
        moveSpeed = 0;
    }
}
