package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.event.EventRender3D;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.RenderUtil;
import net.minecraft.util.math.Vec3d;

import java.awt.*;

public class ChinaHat extends Module {

    private final Setting<Color> color = new Setting<>("Color", "Hat color", new Color(255, 100, 150, 180));
    private final Setting<Float> height = new Setting<>("Height", "Hat height", 0.5f, 0.1f, 2.0f);
    private final Setting<Float> radius = new Setting<>("Radius", "Hat radius", 0.8f, 0.1f, 2.0f);
    private final Setting<Integer> segments = new Setting<>("Segments", "Circle segments", 32, 8, 64);

    public ChinaHat() {
        super("ChinaHat", "Cool hat above your head", Category.RENDER);
        addSetting(color);
        addSetting(height);
        addSetting(radius);
        addSetting(segments);
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        if (mc.player == null) return;

        Vec3d pos = mc.player.getPos().add(0, mc.player.getHeight() + height.getValue(), 0);
        RenderUtil.drawChinaHat(event.getMatrices(), pos, radius.getValue(), color.getValue(), segments.getValue());
    }
}
