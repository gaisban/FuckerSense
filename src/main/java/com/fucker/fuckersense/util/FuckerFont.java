package com.fucker.fuckersense.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

public class FuckerFont {

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static void drawString(DrawContext context, String text, int x, int y, Color color, float scale) {
        TextRenderer renderer = mc.textRenderer;
        context.getMatrices().push();
        context.getMatrices().scale(scale, scale, 1.0f);
        context.drawTextWithShadow(renderer, text, (int)(x / scale), (int)(y / scale), color.getRGB());
        context.getMatrices().pop();
    }

    public static void drawGradientString(DrawContext context, String text, int x, int y, Color color1, Color color2, float scale) {
        TextRenderer renderer = mc.textRenderer;
        context.getMatrices().push();
        context.getMatrices().scale(scale, scale, 1.0f);

        int textWidth = renderer.getWidth(text);
        for (int i = 0; i < text.length(); i++) {
            float ratio = (float) i / text.length();
            int r = (int) (color1.getRed() * (1 - ratio) + color2.getRed() * ratio);
            int g = (int) (color1.getGreen() * (1 - ratio) + color2.getGreen() * ratio);
            int b = (int) (color1.getBlue() * (1 - ratio) + color2.getBlue() * ratio);
            Color charColor = new Color(r, g, b);

            String ch = String.valueOf(text.charAt(i));
            int charWidth = renderer.getWidth(ch);
            context.drawTextWithShadow(renderer, ch, (int)(x / scale), (int)(y / scale), charColor.getRGB());
            x += charWidth * scale;
        }

        context.getMatrices().pop();
    }

    public static int getStringWidth(String text, float scale) {
        return (int) (mc.textRenderer.getWidth(text) * scale);
    }
}