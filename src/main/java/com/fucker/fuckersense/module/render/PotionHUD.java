package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.event.EventRender2D;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.FuckerFont;
import com.fucker.fuckersense.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.awt.*;
import java.util.Collection;

public class PotionHUD extends Module {

    private final Setting<Float> x = new Setting<>("X", "X position", 2.0f, 0.0f, 50.0f);
    private final Setting<Float> y = new Setting<>("Y position", 100.0f, 0.0f, 300.0f);
    private final Setting<Float> scale = new Setting<>("Scale", "Text scale", 1.0f, 0.5f, 2.0f);
    private final Setting<Boolean> background = new Setting<>("Background", "Show background", true);
    private final Setting<Boolean> rounded = new Setting<>("Rounded", "Rounded corners", true);

    public PotionHUD() {
        super("PotionHUD", "Shows active potion effects", Category.RENDER);
        addSetting(x);
        addSetting(y);
        addSetting(scale);
        addSetting(background);
        addSetting(rounded);
    }

    @EventTarget
    public void onRender2D(EventRender2D event) {
        if (mc.player == null) return;

        Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
        if (effects.isEmpty()) return;

        DrawContext context = event.getContext();
        int drawX = (int) x.getValue();
        int drawY = (int) y.getValue();
        int lineHeight = 12;

        for (StatusEffectInstance effect : effects) {
            StatusEffect type = effect.getEffectType().value();
            String name = type.getName().getString();
            int duration = effect.getDuration() / 20;
            int minutes = duration / 60;
            int seconds = duration % 60;
            String time = String.format("%d:%02d", minutes, seconds);

            String text = name + " " + (effect.getAmplifier() + 1) + " " + time;
            int textWidth = FuckerFont.getStringWidth(text, scale.getValue());

            if (background.getValue()) {
                if (rounded.getValue()) {
                    RenderUtil.drawRoundedRect(context, drawX, drawY, textWidth + 8, lineHeight, 3, 
                            new Color(15, 15, 25, 180));
                } else {
                    RenderUtil.drawRect(context, drawX, drawY, textWidth + 8, lineHeight, 
                            new Color(15, 15, 25, 180));
                }
            }

            Color color = new Color(type.getColor());
            FuckerFont.drawString(context, text, drawX + 4, drawY + 1, color, scale.getValue());

            drawY += lineHeight + 2;
        }
    }
}
