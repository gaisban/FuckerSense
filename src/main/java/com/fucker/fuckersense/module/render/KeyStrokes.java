package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.event.EventRender2D;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.FuckerFont;
import com.fucker.fuckersense.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

public class KeyStrokes extends Module {

    private final Setting<Float> x = new Setting<>("X", "X position", 4.0f, 0.0f, 200.0f);
    private final Setting<Float> y = new Setting<>("Y", "Y position", 200.0f, 0.0f, 400.0f);
    private final Setting<Float> scale = new Setting<>("Scale", "Key size", 1.0f, 0.5f, 2.0f);
    private final Setting<Boolean> mouse = new Setting<>("Mouse", "Show mouse buttons", true);
    private final Setting<Boolean> cps = new Setting<>("CPS", "Show CPS", true);
    private final Setting<Boolean> rounded = new Setting<>("Rounded", "Rounded keys", true);

    public KeyStrokes() {
        super("KeyStrokes", "Shows pressed keys on screen", Category.RENDER);
        addSetting(x);
        addSetting(y);
        addSetting(scale);
        addSetting(mouse);
        addSetting(cps);
        addSetting(rounded);
    }

    @EventTarget
    public void onRender2D(EventRender2D event) {
        DrawContext context = event.getContext();
        int baseX = (int) x.getValue();
        int baseY = (int) y.getValue();
        int size = (int) (26 * scale.getValue());
        int gap = 2;

        // W
        drawKey(context, baseX + size + gap, baseY, size, "W", mc.options.forwardKey.isPressed());
        // A
        drawKey(context, baseX, baseY + size + gap, size, "A", mc.options.leftKey.isPressed());
        // S
        drawKey(context, baseX + size + gap, baseY + size + gap, size, "S", mc.options.backKey.isPressed());
        // D
        drawKey(context, baseX + (size + gap) * 2, baseY + size + gap, size, "D", mc.options.rightKey.isPressed());

        if (mouse.getValue()) {
            int mouseY = baseY + (size + gap) * 2 + 4;
            drawKey(context, baseX, mouseY, (int) (size * 1.5f), "LMB", mc.options.attackKey.isPressed());
            drawKey(context, baseX + (int) (size * 1.5f) + gap, mouseY, (int) (size * 1.5f), "RMB", mc.options.useKey.isPressed());
        }
    }

    private void drawKey(DrawContext context, int x, int y, int size, String text, boolean pressed) {
        Color bg = pressed ? new Color(255, 107, 138, 200) : new Color(20, 20, 30, 180);
        Color textColor = pressed ? new Color(255, 255, 255) : new Color(180, 180, 180);

        if (rounded.getValue()) {
            RenderUtil.drawRoundedRect(context, x, y, size, size, 4, bg);
        } else {
            RenderUtil.drawRect(context, x, y, size, size, bg);
        }

        FuckerFont.drawCenteredString(context, text, x + size / 2, y + size / 2 - 4, textColor, 0.8f);
    }
}
