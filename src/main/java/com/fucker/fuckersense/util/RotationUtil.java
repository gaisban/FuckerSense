package com.fucker.fuckersense.util;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class RotationUtil {

    public static float[] getRotationTo(Vec3d target) {
        net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();
        if (mc.player == null) return new float[]{0, 0};

        double diffX = target.x - mc.player.getX();
        double diffY = target.y - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
        double diffZ = target.z - mc.player.getZ();

        double distXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float yaw = (float) (Math.atan2(diffZ, diffX) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float) (-(Math.atan2(diffY, distXZ) * 180.0 / Math.PI));

        return new float[]{MathHelper.wrapDegrees(yaw), MathHelper.clamp(pitch, -90, 90)};
    }

    public static float[] getRotationToEntity(net.minecraft.entity.Entity entity) {
        return getRotationTo(entity.getBoundingBox().getCenter());
    }

    public static float smoothRotate(float current, float target, float speed) {
        float diff = MathHelper.wrapDegrees(target - current);
        return current + diff * speed;
    }
}
