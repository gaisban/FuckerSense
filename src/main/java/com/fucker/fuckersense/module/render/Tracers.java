package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.event.EventRender3D;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.RenderUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.awt.*;

public class Tracers extends Module {

    private final Setting<Boolean> players = new Setting<>("Players", "Trace players", true);
    private final Setting<Boolean> animals = new Setting<>("Animals", "Trace animals", false);
    private final Setting<Boolean> mobs = new Setting<>("Mobs", "Trace mobs", true);
    private final Setting<Float> lineWidth = new Setting<>("LineWidth", "Line width", 1.5f, 0.5f, 5.0f);
    private final Setting<Boolean> fade = new Setting<>("Fade", "Fade by distance", true);
    private final Setting<Float> maxDist = new Setting<>("MaxDist", "Maximum distance", 100.0f, 10.0f, 500.0f);

    public Tracers() {
        super("Tracers", "Draws lines to entities", Category.RENDER);
        addSetting(players);
        addSetting(animals);
        addSetting(mobs);
        addSetting(lineWidth);
        addSetting(fade);
        addSetting(maxDist);
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        if (mc.world == null) return;

        Vec3d playerPos = mc.player.getCameraPosVec(mc.getTickDelta());

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;
            if (!entity.isAlive()) continue;

            if (entity instanceof PlayerEntity && !players.getValue()) continue;
            if (entity instanceof AnimalEntity && !animals.getValue()) continue;
            if (entity instanceof HostileEntity && !mobs.getValue()) continue;

            double dist = mc.player.distanceTo(entity);
            if (dist > maxDist.getValue()) continue;

            Color color = getEntityColor(entity);
            if (fade.getValue()) {
                float alpha = 1.0f - (float) (dist / maxDist.getValue());
                color = new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (alpha * 255));
            }

            RenderUtil.drawTracer(event.getMatrices(), playerPos, entity.getPos().add(0, entity.getHeight() / 2, 0), color, lineWidth.getValue());
        }
    }

    private Color getEntityColor(Entity entity) {
        if (entity instanceof PlayerEntity player) {
            if (mc.player.isTeammate(player)) return new Color(0, 255, 100);
            return new Color(255, 50, 50);
        }
        if (entity instanceof HostileEntity) return new Color(255, 150, 0);
        return new Color(100, 200, 255);
    }
}
