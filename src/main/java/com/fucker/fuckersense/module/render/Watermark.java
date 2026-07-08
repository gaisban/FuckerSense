package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.FuckerSense;
import com.fucker.fuckersense.event.EventRender2D;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.FuckerFont;
import com.fucker.fuckersense.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

import java.awt.*;

public class Watermark extends Module {

    private final Setting<Float> x = new Setting<>("X", "X position", 4.0f, 0.0f, 100.0f);
    private final Setting<Float> y = new Setting<>("Y", "Y position", 4.0f, 0.0f, 100.0f);
    private final Setting<Float> scale = new Setting<>("Scale", "Text scale", 1.0f, 0.5f, 2.0f);
    private final Setting<Boolean> showFPS = new Setting<>("FPS", "Show FPS", true);
    private final Setting<Boolean> showPing = new Setting<>("Ping", "Show ping", true);
    private final Setting<Boolean> showTime = new Setting<>("Time", "Show time", true);
    private final Setting<Boolean> showServer = new Setting<>("Server", "Show server IP", true);
    private final Setting<Boolean> showUser = new Setting<>("User", "Show username", true);
    private final Setting<Boolean> showVersion = new Setting<>("Version", "Show client version", true);
    private final Setting<Boolean> rounded = new Setting<>("Rounded", "Rounded background", true);
    private final Setting<Boolean> glow = new Setting<>("Glow", "Glow effect", true);
    private final Setting<Boolean> blur = new Setting<>("Blur", "Blur background", true);
    private final Setting<String> style = new Setting<>("Style", "Watermark style", "Fucker", new String[]{"Fucker", "NL", "Minimal", "Fatality"});

    public Watermark() {
        super("Watermark", "FuckerSense watermark overlay", Category.RENDER);
        addSetting(x);
        addSetting(y);
        addSetting(scale);
        addSetting(showFPS);
        addSetting(showPing);
        addSetting(showTime);
        addSetting(showServer);
        addSetting(showUser);
        addSetting(showVersion);
        addSetting(rounded);
        addSetting(glow);
        addSetting(blur);
        addSetting(style);
    }

    @EventTarget
    public void onRender2D(EventRender2D event) {
        DrawContext context = event.getContext();

        StringBuilder watermark = new StringBuilder();

        switch (style.getValue()) {
            case "Fucker" -> watermark.append("FuckerSense");
            case "NL" -> watermark.append("NL");
            case "Minimal" -> watermark.append("FS");
            case "Fatality" -> watermark.append("FATALITY");
        }

        if (showVersion.getValue() && !style.getValue().equals("NL")) {
            watermark.append(" ").append(FuckerSense.VERSION);
        }

        String mainText = watermark.toString();

        // Build info string
        StringBuilder info = new StringBuilder();
        if (showUser.getValue() && mc.player != null) {
            info.append(mc.player.getName().getString());
        }
        if (showFPS.getValue()) {
            if (info.length() > 0) info.append(" | ");
            info.append(mc.getCurrentFps()).append(" fps");
        }
        if (showPing.getValue() && mc.getNetworkHandler() != null && mc.player != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) {
                if (info.length() > 0) info.append(" | ");
                info.append(entry.getLatency()).append(" ms");
            }
        }
        if (showTime.getValue()) {
            if (info.length() > 0) info.append(" | ");
            info.append(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
        }
        if (showServer.getValue() && mc.getCurrentServerEntry() != null) {
            if (info.length() > 0) info.append(" | ");
            info.append(mc.getCurrentServerEntry().address);
        }

        String infoText = info.toString();

        int mainWidth = FuckerFont.getStringWidth(mainText, scale.getValue());
        int infoWidth = FuckerFont.getStringWidth(infoText, 0.8f * scale.getValue());
        int totalWidth = Math.max(mainWidth, infoWidth) + 16;
        int totalHeight = infoText.isEmpty() ? 22 : 36;

        int drawX = (int) x.getValue();
        int drawY = (int) y.getValue();

        // Background with blur and rounded corners (NeverLose style)
        if (rounded.getValue()) {
            RenderUtil.drawRoundedRect(context, drawX, drawY, totalWidth, totalHeight, 8, 
                    new Color(12, 12, 20, blur.getValue() ? 200 : 240));
            if (glow.getValue()) {
                RenderUtil.drawGlow(context, drawX, drawY, totalWidth, totalHeight, 
                        new Color(255, 107, 138, 30), 10);
            }
            // Top accent line
            RenderUtil.drawRoundedRect(context, drawX + 4, drawY + 2, totalWidth - 8, 2, 1, 
                    new Color(255, 107, 138, 200));
        } else {
            RenderUtil.drawRect(context, drawX, drawY, totalWidth, totalHeight, 
                    new Color(12, 12, 20, 240));
        }

        // Main text with gradient effect
        Color pink = new Color(255, 107, 138);
        Color blue = new Color(74, 90, 240);

        if (style.getValue().equals("NL")) {
            // NL style: bold white text
            FuckerFont.drawString(context, mainText, drawX + 8, drawY + 6, new Color(240, 240, 255), scale.getValue());
        } else {
            // Gradient text effect
            FuckerFont.drawGradientString(context, mainText, drawX + 8, drawY + 6, pink, blue, scale.getValue());
        }

        // Info text
        if (!infoText.isEmpty()) {
            FuckerFont.drawString(context, infoText, drawX + 8, drawY + 20, new Color(180, 180, 200), 0.8f * scale.getValue());
        }
    }
}
