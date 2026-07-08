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

public class Coords extends Module {

    private final Setting<Boolean> nether = new Setting<>("Nether", "Show nether coords", true);
    private final Setting<Boolean> direction = new Setting<>("Direction", "Show facing direction", true);
    private final Setting<Boolean> biome = new Setting<>("Biome", "Show biome", false);
    private final Setting<Float> scale = new Setting<>("Scale", "Text scale", 1.0f, 0.5f, 2.0f);

    public Coords() {
        super("Coords", "Shows coordinates on screen", Category.RENDER);
        addSetting(nether);
        addSetting(direction);
        addSetting(biome);
        addSetting(scale);
    }

    @EventTarget
    public void onRender2D(EventRender2D event) {
        if (mc.player == null) return;

        DrawContext context = event.getContext();
        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        int x = 4;
        int y = screenHeight - 40;

        String coords = String.format("X: %.1f Y: %.1f Z: %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
        FuckerFont.drawString(context, coords, x, y, new Color(200, 200, 200), scale.getValue());

        if (nether.getValue()) {
            String netherCoords = String.format("[ %.1f %.1f %.1f ]", mc.player.getX() / 8, mc.player.getY(), mc.player.getZ() / 8);
            FuckerFont.drawString(context, netherCoords, x, y + 12, new Color(150, 100, 255), 0.8f * scale.getValue());
        }

        if (direction.getValue()) {
            String dir = getDirection();
            FuckerFont.drawString(context, dir, x, y + (nether.getValue() ? 24 : 12), new Color(255, 200, 100), 0.8f * scale.getValue());
        }
    }

    private String getDirection() {
        float yaw = mc.player.getYaw() % 360;
        if (yaw < 0) yaw += 360;

        if (yaw >= 315 || yaw < 45) return "South (+Z)";
        if (yaw >= 45 && yaw < 135) return "West (-X)";
        if (yaw >= 135 && yaw < 225) return "North (-Z)";
        return "East (+X)";
    }
}
