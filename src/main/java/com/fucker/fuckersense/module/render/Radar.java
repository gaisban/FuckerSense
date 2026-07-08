package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.event.EventRender2D;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

import java.awt.*;

public class Radar extends Module {

    private final Setting<Float> x = new Setting<>("X", "X position", 4.0f, 0.0f, 200.0f);
    private final Setting<Float> y = new Setting<>("Y", "Y position", 4.0f, 0.0f, 200.0f);
    private final Setting<Float> size = new Setting<>("Size", "Radar size", 80.0f, 40.0f, 200.0f);
    private final Setting<Float> range = new Setting<>("Range", "Radar range", 64.0f, 16.0f, 256.0f);
    private final Setting<Boolean> players = new Setting<>("Players", "Show players", true);
    private final Setting<Boolean> mobs = new Setting<>("Mobs", "Show mobs", false);

    public Radar() {
        super("Radar", "Mini map radar", Category.RENDER);
        addSetting(x);
        addSetting(y);
        addSetting(size);
        addSetting(range);
        addSetting(players);
        addSetting(mobs);
    }

    @EventTarget
    public void onRender2D(EventRender2D event) {
        if (mc.player == null || mc.world == null) return;

        DrawContext context = event.getContext();
        int radarX = (int) x.getValue();
        int radarY = (int) y.getValue();
        int radarSize = (int) size.getValue();
        int centerX = radarX + radarSize / 2;
        int centerY = radarY + radarSize / 2;

        // Background
        RenderUtil.drawRoundedRect(context, radarX, radarY, radarSize, radarSize, 8, new Color(15, 15, 25, 200));
        RenderUtil.drawRoundedRectOutline(context, radarX, radarY, radarSize, radarSize, 8, new Color(255, 107, 138, 100), 1.0f);

        // Crosshair
        RenderUtil.drawRect(context, centerX - 1, radarY + 4, 2, radarSize - 8, new Color(60, 60, 60, 100));
        RenderUtil.drawRect(context, radarX + 4, centerY - 1, radarSize - 8, 2, new Color(60, 60, 60, 100));

        // Player dot
        RenderUtil.drawCircle(context, centerX, centerY, 3, new Color(0, 255, 100));

        // Entity dots
        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;
            if (entity instanceof PlayerEntity && !players.getValue()) continue;
            if (!(entity instanceof PlayerEntity) && !mobs.getValue()) continue;

            double dx = entity.getX() - mc.player.getX();
            double dz = entity.getZ() - mc.player.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);

            if (dist > range.getValue()) continue;

            float yaw = (float) Math.toRadians(mc.player.getYaw());
            double relX = dx * Math.cos(yaw) + dz * Math.sin(yaw);
            double relZ = -dx * Math.sin(yaw) + dz * Math.cos(yaw);

            int dotX = centerX + (int) (relX / range.getValue() * (radarSize / 2 - 6));
            int dotY = centerY + (int) (relZ / range.getValue() * (radarSize / 2 - 6));

            Color color = entity instanceof PlayerEntity ? new Color(255, 50, 50) : new Color(255, 200, 50);
            RenderUtil.drawCircle(context, dotX, dotY, 2, color);
        }
    }
}
