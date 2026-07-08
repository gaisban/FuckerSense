package com.fucker.fuckersense.module.misc;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.util.Timer;

public class SkinBlinker extends Module {

    private final Timer timer = new Timer();
    private boolean showSkin = true;

    public SkinBlinker() {
        super("SkinBlinker", "Blink skin layers", Category.MISC, -1);
    }

    @Override
    public void onTick() {
        if (mc.player != null && timer.hasTimeElapsed(1000)) {
            showSkin = !showSkin;
            // 1.21.4: setSkinOverlayVisible doesn't exist on ClientPlayerEntity
            // Use network handler to update skin layers instead
            // Or use player model parts
            mc.options.setPlayerModelPart(net.minecraft.client.option.GameOptions.PlayerModelPart.HAT, showSkin);
            mc.options.setPlayerModelPart(net.minecraft.client.option.GameOptions.PlayerModelPart.JACKET, showSkin);
            mc.options.setPlayerModelPart(net.minecraft.client.option.GameOptions.PlayerModelPart.LEFT_PANTS_LEG, showSkin);
            mc.options.setPlayerModelPart(net.minecraft.client.option.GameOptions.PlayerModelPart.RIGHT_PANTS_LEG, showSkin);
            mc.options.setPlayerModelPart(net.minecraft.client.option.GameOptions.PlayerModelPart.LEFT_SLEEVE, showSkin);
            mc.options.setPlayerModelPart(net.minecraft.client.option.GameOptions.PlayerModelPart.RIGHT_SLEEVE, showSkin);
            timer.reset();
        }
    }
}