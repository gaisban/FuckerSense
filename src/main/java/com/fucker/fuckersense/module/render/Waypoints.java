package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.event.EventRender3D;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.RenderUtil;
import net.minecraft.util.math.BlockPos;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class Waypoints extends Module {

    private final Setting<Boolean> death = new Setting<>("Death", "Show death point", true);
    private final Setting<Boolean> coords = new Setting<>("Coords", "Show coordinates", true);
    private final Setting<Float> scale = new Setting<>("Scale", "Text scale", 1.0f, 0.5f, 2.0f);

    private BlockPos deathPoint = null;
    private final Map<String, BlockPos> customPoints = new HashMap<>();

    public Waypoints() {
        super("Waypoints", "Shows waypoints in world", Category.RENDER);
        addSetting(death);
        addSetting(coords);
        addSetting(scale);
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        if (death.getValue() && deathPoint != null) {
            RenderUtil.drawWaypoint(event.getMatrices(), deathPoint, "Death", new Color(255, 0, 0), scale.getValue());
        }

        for (Map.Entry<String, BlockPos> entry : customPoints.entrySet()) {
            RenderUtil.drawWaypoint(event.getMatrices(), entry.getValue(), entry.getKey(), new Color(0, 255, 100), scale.getValue());
        }
    }

    public void setDeathPoint(BlockPos pos) {
        deathPoint = pos;
    }

    public void addWaypoint(String name, BlockPos pos) {
        customPoints.put(name, pos);
    }

    public void removeWaypoint(String name) {
        customPoints.remove(name);
    }
}
