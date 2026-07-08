package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.event.EventRender2D;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

import java.awt.*;

public class ArmorHUD extends Module {

    private final Setting<Boolean> durability = new Setting<>("Durability", "Show durability", true);
    private final Setting<Boolean> percentage = new Setting<>("Percentage", "Show percentage", true);

    public ArmorHUD() {
        super("ArmorHUD", "Show armor status", Category.RENDER, -1);
        addSetting(durability);
        addSetting(percentage);
    }

    public void onRender2D(EventRender2D event) {
        if (mc.player == null) return;

        DrawContext context = event.getContext();
        int x = 2;
        int y = mc.getWindow().getScaledHeight() - 60;

        for (int i = 3; i >= 0; i--) {
            ItemStack stack = mc.player.getInventory().getArmorStack(i);
            if (!stack.isEmpty()) {
                // 1.21.4: drawItemInSlot may have different signature, use drawItem instead
                context.drawItem(stack, x, y);
                if (durability.getValue() && stack.isDamageable()) {
                    int dmg = stack.getMaxDamage() - stack.getDamage();
                    String text = percentage.getValue() ? (dmg * 100 / stack.getMaxDamage()) + "%" : String.valueOf(dmg);
                    context.drawTextWithShadow(mc.textRenderer, text, x + 18, y + 8, Color.WHITE.getRGB());
                }
                x += 20;
            }
        }
    }
}