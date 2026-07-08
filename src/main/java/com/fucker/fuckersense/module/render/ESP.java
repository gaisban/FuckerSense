package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.event.EventRender3D;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;

import java.awt.*;

public class ESP extends Module {

    private final Setting<Boolean> players = new Setting<>("Players", "Show players", true);
    private final Setting<Boolean> animals = new Setting<>("Animals", "Show animals", false);
    private final Setting<Boolean> monsters = new Setting<>("Monsters", "Show monsters", true);
    private final Setting<Boolean> items = new Setting<>("Items", "Show items", true);
    private final Setting<Boolean> box = new Setting<>("Box", "Draw box", true);
    private final Setting<Boolean> outline = new Setting<>("Outline", "Draw outline", true);
    private final Setting<Boolean> health = new Setting<>("Health", "Show health", true);
    private final Setting<Boolean> tracer = new Setting<>("Tracer", "Draw tracer", false);
    private final Setting<Double> range = new Setting<>("Range", "ESP range", 64.0, 16.0, 256.0);
    private final Setting<String> colorMode = new Setting<>("ColorMode", "Color mode", "Team", new String[]{"Team", "Health", "Static"});
    private final Setting<Color> staticColor = new Setting<>("Color", "Static color", new Color(255, 255, 255), null, null);

    public ESP() {
        super("ESP", "See entities through walls", Category.RENDER, -1);
        addSetting(players);
        addSetting(animals);
        addSetting(monsters);
        addSetting(items);
        addSetting(box);
        addSetting(outline);
        addSetting(health);
        addSetting(tracer);
        addSetting(range);
        addSetting(colorMode);
        addSetting(staticColor);
    }

    public void onRender3D(EventRender3D event) {
        if (mc.world == null || mc.player == null) return;

        MatrixStack matrices = event.getMatrices();
        Camera camera = event.getCamera();
        float tickDelta = event.getTickDelta();

        matrices.push();

        Vec3d camPos = camera.getPos();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        for (Entity entity : mc.world.getEntities()) {
            if (!isValidEntity(entity)) continue;
            if (mc.player.squaredDistanceTo(entity) > range.getValue() * range.getValue()) continue;

            double x = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
            double y = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY());
            double z = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());

            Vec3d renderPos = new Vec3d(x, y, z);
            Color color = getColor(entity);

            if (box.getValue()) {
                drawEntityBox(matrices, entity, renderPos, color);
            }

            if (outline.getValue()) {
                drawEntityOutline(matrices, entity, renderPos, color);
            }
        }

        matrices.pop();
    }

    private boolean isValidEntity(Entity entity) {
        if (entity == mc.player) return false;
        if (!entity.isAlive()) return false;
        if (entity.isRemoved()) return false;

        if (entity instanceof PlayerEntity && players.getValue()) return true;
        if (entity instanceof HostileEntity && monsters.getValue()) return true;
        if (entity instanceof PassiveEntity && animals.getValue()) return true;
        if (entity instanceof ItemEntity && items.getValue()) return true;

        return false;
    }

    private Color getColor(Entity entity) {
        String cm = colorMode.getValue();

        if (cm.equals("Static")) {
            return staticColor.getValue();
        } else if (cm.equals("Health") && entity instanceof LivingEntity living) {
            float hp = living.getHealth() / living.getMaxHealth();
            if (hp > 0.5f) {
                return new Color((int)((1 - (hp - 0.5f) * 2) * 255), 255, 0);
            } else {
                return new Color(255, (int)(hp * 2 * 255), 0);
            }
        } else {
            if (entity instanceof PlayerEntity player) {
                if (mc.player.isTeammate(player)) {
                    return new Color(0, 255, 0);
                } else {
                    return new Color(255, 0, 0);
                }
            }
            return new Color(255, 255, 255);
        }
    }

    private void drawEntityBox(MatrixStack matrices, Entity entity, Vec3d pos, Color color) {
        float minX = (float) (pos.x - entity.getWidth() / 2);
        float minY = (float) pos.y;
        float minZ = (float) (pos.z - entity.getWidth() / 2);
        float maxX = (float) (pos.x + entity.getWidth() / 2);
        float maxY = (float) (pos.y + entity.getHeight());
        float maxZ = (float) (pos.z + entity.getWidth() / 2);

        drawBox(matrices, minX, minY, minZ, maxX, maxY, maxZ, color);
    }

    private void drawEntityOutline(MatrixStack matrices, Entity entity, Vec3d pos, Color color) {
        float minX = (float) (pos.x - entity.getWidth() / 2);
        float minY = (float) pos.y;
        float minZ = (float) (pos.z - entity.getWidth() / 2);
        float maxX = (float) (pos.x + entity.getWidth() / 2);
        float maxY = (float) (pos.y + entity.getHeight());
        float maxZ = (float) (pos.z + entity.getWidth() / 2);

        drawOutline(matrices, minX, minY, minZ, maxX, maxY, maxZ, color);
    }

    private void drawBox(MatrixStack matrices, float minX, float minY, float minZ, 
                         float maxX, float maxY, float maxZ, Color color) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        float r = color.getRed() / 255f;
        float g = color.getGreen() / 255f;
        float b = color.getBlue() / 255f;
        float a = 0.2f;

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

    private void drawOutline(MatrixStack matrices, float minX, float minY, float minZ,
                             float maxX, float maxY, float maxZ, Color color) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        float r = color.getRed() / 255f;
        float g = color.getGreen() / 255f;
        float b = color.getBlue() / 255f;
        float a = 0.8f;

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
}