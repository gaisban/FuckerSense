package com.fucker.fuckersense.module.movement;

import com.fucker.fuckersense.event.EventMotion;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.block.FluidBlock;

public class Jesus extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "Jesus mode", "Solid", new String[]{"Solid", "Dolphin", "布吉岛"});

    public Jesus() {
        super("Jesus", "Walk on water", Category.MOVEMENT);
        addSetting(mode);
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (!event.isPre()) return;

        boolean inWater = mc.world.getBlockState(mc.player.getBlockPos()).getBlock() instanceof FluidBlock;

        if (inWater) {
            switch (mode.getValue()) {
                case "Solid" -> {
                    mc.player.setVelocity(mc.player.getVelocity().x, 0.1, mc.player.getVelocity().z);
                    if (mc.player.isOnGround()) mc.player.jump();
                }
                case "Dolphin" -> {
                    if (mc.player.isOnGround()) {
                        mc.player.setVelocity(mc.player.getVelocity().x, 0.5, mc.player.getVelocity().z);
                    }
                }
                case "布吉岛" -> {
                    mc.player.setVelocity(mc.player.getVelocity().x, 0.05, mc.player.getVelocity().z);
                }
            }
        }
    }
}
