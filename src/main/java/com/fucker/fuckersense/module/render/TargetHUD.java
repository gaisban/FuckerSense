package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.event.EventRender2D;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.module.combat.KillAura;
import com.fucker.fuckersense.util.FuckerFont;
import com.fucker.fuckersense.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.awt.*;

public class TargetHUD extends Module {

    private final Setting<Float> x = new Setting<>("X", "X position", 0.5f, 0.0f, 1.0f);
    private final Setting<Float> y = new Setting<>("Y", "Y position", 0.3f, 0.0f, 1.0f);
    private final Setting<Float> scale = new Setting<>("Scale", "HUD scale", 1.0f, 0.5f, 2.0f);
    private final Setting<Boolean> armor = new Setting<>("Armor", "Show armor", true);
    private final Setting<Boolean> health = new Setting<>("Health", "Show health bar", true);
    private final Setting<Boolean> ping = new Setting<>("Ping", "Show ping", true);
    private final Setting<Boolean> rounded = new Setting<>("Rounded", "Rounded corners", true);

    public TargetHUD() {
        super("TargetHUD", "Shows info about current target", Category.RENDER);
        addSetting(x);
        addSetting(y);
        addSetting(scale);
        addSetting(armor);
        addSetting(health);
        addSetting(ping);
        addSetting(rounded);
    }

    @EventTarget
    public void onRender2D(EventRender2D event) {
        KillAura killAura = (KillAura) com.fucker.fuckersense.FuckerSense.INSTANCE.getModuleManager().getModule("KillAura");
        if (killAura == null) return;

        LivingEntity target = (LivingEntity) killAura.getTarget();
        if (target == null || !target.isAlive()) return;

        DrawContext context = event.getContext();
        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        int hudX = (int) (screenWidth * x.getValue());
        int hudY = (int) (screenHeight * y.getValue());
        int hudWidth = 140;
        int hudHeight = 50;

        // Background with rounded corners and blur effect
        if (rounded.getValue()) {
            RenderUtil.drawRoundedRect(context, hudX, hudY, hudWidth, hudHeight, 8, new Color(20, 20, 30, 200));
            RenderUtil.drawRoundedRectOutline(context, hudX, hudY, hudWidth, hudHeight, 8, new Color(255, 107, 138, 180), 1.5f);
        } else {
            RenderUtil.drawRect(context, hudX, hudY, hudWidth, hudHeight, new Color(20, 20, 30, 200));
        }

        // Name
        String name = target.getName().getString();
        FuckerFont.drawString(context, name, hudX + 8, hudY + 6, new Color(255, 255, 255), 1.0f * scale.getValue());

        // Health bar
        if (health.getValue()) {
            float healthPercent = target.getHealth() / target.getMaxHealth();
            int barWidth = hudWidth - 16;
            int barHeight = 6;
            int barX = hudX + 8;
            int barY = hudY + 26;

            RenderUtil.drawRoundedRect(context, barX, barY, barWidth, barHeight, 3, new Color(40, 40, 50));

            Color healthColor = healthPercent > 0.5f ? new Color(100, 255, 100) : 
                               healthPercent > 0.25f ? new Color(255, 200, 50) : new Color(255, 50, 50);
            RenderUtil.drawRoundedRect(context, barX, barY, (int) (barWidth * healthPercent), barHeight, 3, healthColor);

            String healthText = String.format("%.1f / %.1f", target.getHealth(), target.getMaxHealth());
            FuckerFont.drawCenteredString(context, healthText, barX + barWidth / 2, barY - 1, new Color(255, 255, 255), 0.7f * scale.getValue());
        }

        // Distance
        float dist = mc.player.distanceTo(target);
        FuckerFont.drawString(context, String.format("%.1fm", dist), hudX + 8, hudY + 36, new Color(200, 200, 200), 0.8f * scale.getValue());

        // Ping for players
        if (ping.getValue() && target instanceof PlayerEntity) {
            int pingValue = mc.getNetworkHandler() != null ? mc.getNetworkHandler().getPlayerListEntry(target.getUuid()).getLatency() : 0;
            FuckerFont.drawString(context, pingValue + "ms", hudX + hudWidth - 40, hudY + 6, new Color(150, 255, 150), 0.8f * scale.getValue());
        }
    }
}
