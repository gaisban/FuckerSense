package com.fucker.fuckersense.util;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.awt.*;

public class RenderUtil {

    public static void drawRoundedRect(DrawContext context, int x, int y, int width, int height, int radius, Color color) {
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

        GL11.glEnable(GL11.GL_STENCIL_TEST);
        GL11.glClearStencil(0);
        GL11.glStencilMask(0xFF);
        GL11.glClear(GL11.GL_STENCIL_BUFFER_BIT);

        GL11.glStencilFunc(GL11.GL_ALWAYS, 1, 0xFF);
        GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_REPLACE);

        drawRoundedRectRaw(matrix, x, y, width, height, radius);

        GL11.glStencilFunc(GL11.GL_EQUAL, 1, 0xFF);
        GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);

        drawRectRaw(matrix, x, y, x + width, y + height, color.getRGB());

        GL11.glDisable(GL11.GL_STENCIL_TEST);
    }

    public static void drawGlass(DrawContext context, int x, int y, int width, int height, int radius, Color color) {
        applyBlur(context, x, y, width, height, radius, 12);
        drawRoundedRect(context, x, y, width, height, radius, 
            new Color(color.getRed(), color.getGreen(), color.getBlue(), 180));
    }

    private static void applyBlur(DrawContext context, int x, int y, int width, int height, int radius, int blurRadius) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

        float a = 0.3f;

        buffer.vertex(matrix, x, y + height, 0).color(0.1f, 0.1f, 0.15f, a);
        buffer.vertex(matrix, x + width, y + height, 0).color(0.1f, 0.1f, 0.15f, a);
        buffer.vertex(matrix, x + width, y, 0).color(0.1f, 0.1f, 0.15f, a);
        buffer.vertex(matrix, x, y, 0).color(0.1f, 0.1f, 0.15f, a);

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableDepthTest();
    }

    private static void drawRoundedRectRaw(Matrix4f matrix, int x, int y, int width, int height, int radius) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION);

        int cx = x + width / 2;
        int cy = y + height / 2;
        buffer.vertex(matrix, cx, cy, 0);

        int segments = 16;
        for (int i = 0; i <= segments * 4; i++) {
            float angle = (float) (i * Math.PI * 2 / (segments * 4));
            float rx = width / 2f;
            float ry = height / 2f;
            float px = cx + MathHelper.cos(angle) * rx;
            float py = cy + MathHelper.sin(angle) * ry;
            buffer.vertex(matrix, px, py, 0);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private static void drawRectRaw(Matrix4f matrix, int x1, int y1, int x2, int y2, int color) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        float a = ((color >> 24) & 0xFF) / 255.0f;
        float r = ((color >> 16) & 0xFF) / 255.0f;
        float g = ((color >> 8) & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        buffer.vertex(matrix, x1, y2, 0).color(r, g, b, a);
        buffer.vertex(matrix, x2, y2, 0).color(r, g, b, a);
        buffer.vertex(matrix, x2, y1, 0).color(r, g, b, a);
        buffer.vertex(matrix, x1, y1, 0).color(r, g, b, a);

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableDepthTest();
    }

    public static void drawRect(DrawContext context, int x, int y, int width, int height, Color color) {
        drawRectRaw(context.getMatrices().peek().getPositionMatrix(), x, y, x + width, y + height, color.getRGB());
    }

    public static void drawRoundedRectOutline(DrawContext context, int x, int y, int width, int height, int radius, Color color, float thickness) {
        GL11.glEnable(GL11.GL_STENCIL_TEST);
        GL11.glClearStencil(0);
        GL11.glStencilMask(0xFF);
        GL11.glClear(GL11.GL_STENCIL_BUFFER_BIT);

        GL11.glStencilFunc(GL11.GL_ALWAYS, 1, 0xFF);
        GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_REPLACE);
        drawRoundedRectRaw(context.getMatrices().peek().getPositionMatrix(), x, y, width, height, radius);

        GL11.glStencilFunc(GL11.GL_EQUAL, 1, 0xFF);
        GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);

        drawRectRaw(context.getMatrices().peek().getPositionMatrix(), x, y, x + width, y + (int)thickness, color.getRGB());
        drawRectRaw(context.getMatrices().peek().getPositionMatrix(), x, y + height - (int)thickness, x + width, y + height, color.getRGB());
        drawRectRaw(context.getMatrices().peek().getPositionMatrix(), x, y, x + (int)thickness, y + height, color.getRGB());
        drawRectRaw(context.getMatrices().peek().getPositionMatrix(), x + width - (int)thickness, y, x + width, y + height, color.getRGB());

        GL11.glDisable(GL11.GL_STENCIL_TEST);
    }

    public static void drawGlow(DrawContext context, int x, int y, int width, int height, Color color, int intensity) {
        for (int i = intensity; i > 0; i--) {
            int alpha = (int) (color.getAlpha() * 0.05);
            drawRoundedRect(context, x - i, y - i, width + i * 2, height + i * 2, 6 + i, 
                new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
        }
    }

    public static void drawCircle(DrawContext context, int x, int y, int radius, Color color) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

        buffer.vertex(matrix, x, y, 0).color(color.getRed()/255f, color.getGreen()/255f, color.getBlue()/255f, color.getAlpha()/255f);

        for (int i = 0; i <= 360; i += 10) {
            float angle = (float) Math.toRadians(i);
            float px = x + MathHelper.cos(angle) * radius;
            float py = y + MathHelper.sin(angle) * radius;
            buffer.vertex(matrix, px, py, 0).color(color.getRed()/255f, color.getGreen()/255f, color.getBlue()/255f, color.getAlpha()/255f);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    public static void drawGradientRect(DrawContext context, int x, int y, int width, int height, Color color1, Color color2) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        buffer.vertex(matrix, x + width, y, 0).color(color2.getRed()/255f, color2.getGreen()/255f, color2.getBlue()/255f, color2.getAlpha()/255f);
        buffer.vertex(matrix, x, y, 0).color(color1.getRed()/255f, color1.getGreen()/255f, color1.getBlue()/255f, color1.getAlpha()/255f);
        buffer.vertex(matrix, x, y + height, 0).color(color1.getRed()/255f, color1.getGreen()/255f, color1.getBlue()/255f, color1.getAlpha()/255f);
        buffer.vertex(matrix, x + width, y + height, 0).color(color2.getRed()/255f, color2.getGreen()/255f, color2.getBlue()/255f, color2.getAlpha()/255f);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    // Block rendering methods for BlockOverlay and ChinaHat
    public static void drawBlockFill(MatrixStack matrices, net.minecraft.util.math.BlockPos pos, Color color) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        float minX = pos.getX();
        float minY = pos.getY();
        float minZ = pos.getZ();
        float maxX = pos.getX() + 1;
        float maxY = pos.getY() + 1;
        float maxZ = pos.getZ() + 1;

        float r = color.getRed() / 255f;
        float g = color.getGreen() / 255f;
        float b = color.getBlue() / 255f;
        float a = color.getAlpha() / 255f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        // Bottom
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);

        // Top
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);

        // Sides
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);

        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);

        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);

        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.enableDepthTest();
    }

    public static void drawBlockOutline(MatrixStack matrices, net.minecraft.util.math.BlockPos pos, Color color, float lineWidth) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        float minX = pos.getX();
        float minY = pos.getY();
        float minZ = pos.getZ();
        float maxX = pos.getX() + 1;
        float maxY = pos.getY() + 1;
        float maxZ = pos.getZ() + 1;

        float r = color.getRed() / 255f;
        float g = color.getGreen() / 255f;
        float b = color.getBlue() / 255f;
        float a = 0.8f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        // Bottom
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);

        // Top
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);

        // Vertical
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.enableDepthTest();
    }

    public static void drawChinaHat(MatrixStack matrices, Vec3d pos, float radius, Color color, int segments) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        float r = color.getRed() / 255f;
        float g = color.getGreen() / 255f;
        float b = color.getBlue() / 255f;
        float a = color.getAlpha() / 255f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        // Center top
        buffer.vertex(matrix, (float)pos.x, (float)pos.y + radius, (float)pos.z).color(r, g, b, a);

        for (int i = 0; i <= segments; i++) {
            float angle = (float) (i * Math.PI * 2 / segments);
            float px = (float) (pos.x + Math.cos(angle) * radius);
            float pz = (float) (pos.z + Math.sin(angle) * radius);
            buffer.vertex(matrix, px, (float)pos.y, pz).color(r, g, b, a * 0.5f);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.enableDepthTest();
    }
}