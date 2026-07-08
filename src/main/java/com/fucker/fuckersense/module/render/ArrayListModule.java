package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.event.EventRender2D;
import com.fucker.fuckersense.gui.clickgui.ClickGui;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.FuckerFont;
import com.fucker.fuckersense.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ArrayListModule extends Module {

    private final Setting<Boolean> animation = new Setting<>("Animation", "Enable animation", true);
    private final Setting<Boolean> rainbow = new Setting<>("Rainbow", "Rainbow color", false);
    private final Setting<Double> rainbowSpeed = new Setting<>("RainbowSpeed", "Rainbow speed", 2.0, 0.1, 10.0);
    private final Setting<Boolean> background = new Setting<>("Background", "Draw background", true);
    private final Setting<Boolean> rounded = new Setting<>("Rounded", "Rounded corners", true);
    private final Setting<String> sort = new Setting<>("Sort", "Sort mode", "Length", new String[]{"Length", "Alphabetical"});
    private final Setting<String> align = new Setting<>("Align", "Alignment", "Right", new String[]{"Left", "Right"});

    private final java.util.Map<Module, Float> animationMap = new java.util.HashMap<>();
    private final java.util.Map<Module, Long> enableTime = new java.util.HashMap<>();

    public ArrayListModule() {
        super("ArrayList", "Show enabled modules", Category.RENDER, -1);
        addSetting(animation);
        addSetting(rainbow);
        addSetting(rainbowSpeed);
        addSetting(background);
        addSetting(rounded);
        addSetting(sort);
        addSetting(align);
    }

    public void onRender2D(EventRender2D event) {
        if (mc.player == null) return;

        DrawContext context = event.getContext();
        List<Module> enabledModules = new ArrayList<>();

        for (Module module : com.fucker.fuckersense.FuckerSense.INSTANCE != null ? 
                com.fucker.fuckersense.FuckerSense.INSTANCE.getModuleManager().getModules() : new ArrayList<>()) {
            if (module.isEnabled() && !module.isHidden()) {
                enabledModules.add(module);
            }
        }

        String s = sort.getValue();
        enabledModules.sort((a, b) -> {
            int cmp = Integer.compare(FuckerFont.getStringWidth(b.getDisplayName(), 0.9f), 
                                     FuckerFont.getStringWidth(a.getDisplayName(), 0.9f));
            return s.equals("Length") ? cmp : a.getName().compareToIgnoreCase(b.getName());
        });

        int y = 2;
        boolean right = align.getValue().equals("Right");

        for (Module module : enabledModules) {
            String name = module.getDisplayName();
            int textWidth = FuckerFont.getStringWidth(name, 0.9f);
            int boxWidth = textWidth + 8;
            int boxHeight = 12;

            // Animation
            float anim = 1.0f;
            if (animation.getValue()) {
                if (!animationMap.containsKey(module)) {
                    animationMap.put(module, 0.0f);
                    enableTime.put(module, System.currentTimeMillis());
                }
                long elapsed = System.currentTimeMillis() - enableTime.getOrDefault(module, 0L);
                anim = Math.min(1.0f, elapsed / 200.0f);
                animationMap.put(module, anim);
            }

            int offsetX = right ? (int)((mc.getWindow().getScaledWidth() - boxWidth - 2) * anim) : 2;
            int drawX = right ? mc.getWindow().getScaledWidth() - boxWidth - 2 + (int)((boxWidth + 2) * (1 - anim)) : offsetX;

            Color color = rainbow.getValue() ? getRainbowColor(y) : ClickGui.getTheme().accent1;

            if (background.getValue()) {
                if (rounded.getValue()) {
                    RenderUtil.drawRoundedRect(context, drawX, y, boxWidth, boxHeight, 4, 
                        new Color(0, 0, 0, 140));
                } else {
                    RenderUtil.drawRect(context, drawX, y, boxWidth, boxHeight, 
                        new Color(0, 0, 0, 140));
                }
                // Accent line
                RenderUtil.drawRect(context, right ? drawX + boxWidth - 1 : drawX, y, 1, boxHeight, color);
            }

            FuckerFont.drawString(context, name, drawX + 4, y + 2, color, 0.9f);

            y += boxHeight + 1;
        }

        // Cleanup disabled modules
        animationMap.keySet().removeIf(m -> !m.isEnabled());
        enableTime.keySet().removeIf(m -> !m.isEnabled());
    }

    private Color getRainbowColor(int offset) {
        float speed = rainbowSpeed.getValue().floatValue();
        float hue = (System.currentTimeMillis() % (int)(10000 / speed)) / (10000.0f / speed);
        hue = (hue + offset * 0.01f) % 1.0f;
        return Color.getHSBColor(hue, 0.8f, 1.0f);
    }
}