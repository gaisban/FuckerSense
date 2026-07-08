package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.event.EventRender3D;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.RenderUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;

import java.awt.*;

public class ItemESP extends Module {

    private final Setting<Float> range = new Setting<>("Range", "Render range", 64.0f, 8.0f, 128.0f);
    private final Setting<String> mode = new Setting<>("Mode", "ESP mode", "Box", new String[]{"Box", "Outline", "Glow"});
    private final Setting<Boolean> name = new Setting<>("Name", "Show item name", true);
    private final Setting<Float> lineWidth = new Setting<>("LineWidth", "Line width", 1.5f, 0.5f, 5.0f);

    public ItemESP() {
        super("ItemESP", "Highlights dropped items", Category.RENDER);
        addSetting(range);
        addSetting(mode);
        addSetting(name);
        addSetting(lineWidth);
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        if (mc.world == null) return;

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof ItemEntity item)) continue;
            if (mc.player.distanceTo(entity) > range.getValue()) continue;

            Color color = new Color(0, 255, 255);

            switch (mode.getValue()) {
                case "Box" -> RenderUtil.drawEntityBox(event.getMatrices(), entity, color, lineWidth.getValue());
                case "Outline" -> RenderUtil.drawEntityOutline(event.getMatrices(), entity, color, lineWidth.getValue());
                case "Glow" -> RenderUtil.drawEntityGlow(event.getMatrices(), entity, color);
            }

            if (name.getValue()) {
                RenderUtil.drawItemName(event.getMatrices(), item, entity.getPos().add(0, 0.5, 0));
            }
        }
    }
}
