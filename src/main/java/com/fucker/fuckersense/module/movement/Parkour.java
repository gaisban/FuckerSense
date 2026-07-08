package com.fucker.fuckersense.module.movement;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;

public class Parkour extends Module {
    public Parkour() {
        super("Parkour", "Automatically jumps at edges", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (mc.player.isOnGround() && !mc.player.isSneaking() && !mc.options.sneakKey.isPressed()) {
            if (mc.world.isSpaceEmpty(mc.player.getBoundingBox().offset(0, -0.5, 0))) {
                mc.player.jump();
            }
        }
    }
}
